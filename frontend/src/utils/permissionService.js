import axios from 'axios';

// 日志级别
const LOG_LEVEL = {
  DEBUG: 0,
  INFO: 1,
  WARN: 2,
  ERROR: 3
};

// 当前日志级别 (可根据环境变量配置)
let currentLogLevel = LOG_LEVEL.INFO;
if (process.env.NODE_ENV === 'development') {
  currentLogLevel = LOG_LEVEL.DEBUG;
}

// 权限日志记录器
const log = {
  debug: (message, data = {}) => {
    if (currentLogLevel <= LOG_LEVEL.DEBUG) {
      console.debug(`[权限系统-DEBUG] ${message}`, data);
    }
  },
  info: (message, data = {}) => {
    if (currentLogLevel <= LOG_LEVEL.INFO) {
      console.info(`[权限系统-INFO] ${message}`, data);
    }
  },
  warn: (message, data = {}) => {
    if (currentLogLevel <= LOG_LEVEL.WARN) {
      console.warn(`[权限系统-WARN] ${message}`, data);
    }
  },
  error: (message, error = null, data = {}) => {
    if (currentLogLevel <= LOG_LEVEL.ERROR) {
      console.error(`[权限系统-ERROR] ${message}`, error, data);
      // 可以在这里添加错误上报逻辑
      reportError(message, error, data);
    }
  }
};

// 错误上报函数 (可扩展到实际的错误监控系统)
const reportError = (message, error, data) => {
  // 这里可以集成错误监控系统，如Sentry
  const errorInfo = {
    message,
    error: error ? {
      name: error.name,
      message: error.message,
      stack: error.stack
    } : null,
    data,
    timestamp: new Date().toISOString(),
    user: getUserInfo()?.username || 'anonymous',
    url: window.location.href
  };
  
  // 仅在生产环境上报
  if (process.env.NODE_ENV === 'production') {
    // 实际项目中替换为实际的错误上报API
    // 例如: axios.post('/api/error-report', errorInfo).catch(() => {});
  }
};

// 用户反馈提示函数
const showPermissionNotification = (message, type = 'info') => {
  // 这里可以替换为项目中实际使用的消息提示组件，如Element UI的Message
  if (window.$message) {
    window.$message[type](message);
  } else if (window.alert) {
    // 降级使用浏览器原生alert
    alert(message);
  } else {
    console[type === 'error' ? 'error' : 'log'](message);
  }
};

// 权限缓存，5分钟过期
const permissionCache = {
  data: null,
  timestamp: null,
  expiresIn: 5 * 60 * 1000 // 5分钟
};

// 菜单缓存
const menuCache = {
  data: null,
  timestamp: null,
  expiresIn: 5 * 60 * 1000 // 5分钟
};

// API基础URL
const API_BASE_URL = '/api';

// 权限码快速查找映射表
let permissionCodeMap = new Map();

// 权限检查请求队列（用于批处理优化）
const permissionRequestQueue = new Map();

// WebSocket连接（用于实时权限更新通知）
let wsConnection = null;
let wsReconnectTimer = null;
let reconnectAttempts = 0;
const MAX_RECONNECT_ATTEMPTS = 5;
const RECONNECT_DELAY = 3000;

// 路由权限映射缓存
const routePermissionMap = new Map();

// 是否已初始化
let initialized = false;

// 防抖函数
function debounce(func, wait) {
  let timeout;
  return function executedFunction(...args) {
    const later = () => {
      clearTimeout(timeout);
      func(...args);
    };
    clearTimeout(timeout);
    timeout = setTimeout(later, wait);
  };
}

// 防抖刷新权限
const debouncedRefreshPermissions = debounce(() => {
  reloadUserPermissions();
}, 500);

// 设置用户信息
export const setUserInfo = (userInfo, remember = false) => {
  if (remember) {
    localStorage.setItem('userInfo', JSON.stringify(userInfo));
  } else {
    sessionStorage.setItem('userInfo', JSON.stringify(userInfo));
  }
  // 设置用户信息时清除权限缓存
  clearPermissionCache();
};

// 获取用户信息
export const getUserInfo = () => {
  // 先从localStorage获取，如果没有再从sessionStorage获取
  let userInfo = localStorage.getItem('userInfo');
  if (!userInfo) {
    userInfo = sessionStorage.getItem('userInfo');
  }
  return userInfo ? JSON.parse(userInfo) : null;
};

// 清除用户信息
export const clearUserInfo = () => {
  localStorage.removeItem('userInfo');
  sessionStorage.removeItem('userInfo');
  clearPermissionCache();
};

// 检查是否有权限（优化版，使用Map提高查找效率）
export const hasPermission = (permission) => {
  try {
    if (!permission) {
      log.warn('权限检查缺少必要的权限码');
      return false;
    }
    
    // 超级管理员检查
    const userInfo = getUserInfo();
    if (userInfo && userInfo.isAdmin) {
      log.debug('超级管理员拥有所有权限', { permission });
      return true;
    }
    
    // 支持数组形式的权限检查
    if (Array.isArray(permission)) {
      const allPermissionsMet = hasAnyPermission(...permission);
      log.debug('批量权限检查结果', {
        permissions,
        allMet: allPermissionsMet
      });
      return allPermissionsMet;
    }
    
    // 优先从快速查找映射表中检查
    if (permissionCodeMap.has(permission)) {
      log.debug('权限检查通过（映射表命中）', { permission });
      return true;
    }
    
    // 映射表未命中时，从缓存获取完整权限列表检查
    const permissions = getPermissionsFromCache();
    if (!permissions) {
      log.warn('权限缓存未初始化，权限检查失败', { permission });
      return false;
    }
    
    // 更新映射表
    updatePermissionCodeMap(permissions);
    
    const hasPerm = permissions.some(p => p.permissionCode === permission || p === permission);
    log.debug('权限检查结果', { 
      permission, 
      hasPermission: hasPerm 
    });
    
    return hasPerm;
  } catch (error) {
    log.error('权限检查过程中发生错误', error, { permission });
    return false;
  }
};

// 检查是否有多个权限中的任意一个
export const hasAnyPermission = (...permissions) => {
  try {
    // 参数验证
    if (!permissions || permissions.length === 0) {
      log.debug('空权限列表，默认返回true');
      return true;
    }
    
    // 超级管理员检查
    const userInfo = getUserInfo();
    if (userInfo && userInfo.isAdmin) {
      log.debug('超级管理员拥有所有权限', { permissions });
      return true;
    }
    
    // 从缓存获取权限
    const userPermissions = getPermissionsFromCache();
    if (!userPermissions) {
      log.warn('权限缓存未初始化，权限检查失败', { permissions });
      return false;
    }
    
    // 处理嵌套数组情况
    const flattenedPermissions = permissions.flat(Infinity);
    
    // 如果权限数组为空，返回true（无权限要求）
    if (flattenedPermissions.length === 0) {
      log.debug('空权限列表，默认返回true');
      return true;
    }
    
    // 优先使用权限码映射表进行检查
    const permissionInMap = flattenedPermissions.some(perm => permissionCodeMap.has(perm));
    if (permissionInMap) {
      log.debug('权限检查（或关系）通过（映射表命中）', { permissions });
      return true;
    }
    
    // 提取权限编码
    const permissionCodes = userPermissions.map(p => 
      typeof p === 'string' ? p : p.permissionCode
    );
    
    const hasAny = flattenedPermissions.some(p => permissionCodes.includes(p));
    log.debug('权限检查（或关系）结果', {
      permissions: flattenedPermissions,
      hasAny
    });
    
    return hasAny;
  } catch (error) {
    log.error('权限检查（或关系）过程中发生错误', error, { permissions });
    return false;
  }
};

// 检查是否有功能权限
export const hasFeaturePermission = (feature) => {
  // 这里可以根据功能名称映射到具体的权限编码
  const featurePermissionMap = {
    'userManagement': 'user:manage',
    'roleManagement': 'role:manage',
    'permissionManagement': 'permission:manage',
    'menuManagement': 'menu:manage',
    'systemConfig': 'system:config'
  };
  
  const permission = featurePermissionMap[feature];
  return permission ? hasPermission(permission) : false;
};

// 批量检查权限（优化版，使用Map提高查找效率）
export const checkPermissions = (permissionList) => {
  const result = {};
  
  // 优先使用快速查找映射表
  let allFoundInMap = true;
  
  permissionList.forEach(perm => {
    if (permissionCodeMap.has(perm)) {
      result[perm] = true;
    } else {
      allFoundInMap = false;
    }
  });
  
  // 如果所有权限都在映射表中找到，直接返回结果
  if (allFoundInMap) {
    return result;
  }
  
  // 否则从缓存获取完整权限列表
  const userPermissions = getPermissionsFromCache();
  
  if (!userPermissions) {
    // 如果没有权限数据，将未找到的权限设置为false
    permissionList.forEach(perm => {
      if (result[perm] === undefined) {
        result[perm] = false;
      }
    });
    return result;
  }
  
  // 更新映射表
  updatePermissionCodeMap(userPermissions);
  
  // 提取权限编码
  const permissionCodes = userPermissions.map(p => 
    typeof p === 'string' ? p : p.permissionCode
  );
  
  // 检查剩余权限
  permissionList.forEach(perm => {
    if (result[perm] === undefined) {
      result[perm] = permissionCodes.includes(perm);
    }
  });
  
  return result;
};

// 检查是否拥有所有指定权限
export const hasAllPermissions = (...permissions) => {
  try {
    // 参数验证
    if (!permissions || permissions.length === 0) {
      log.debug('空权限列表，默认返回true');
      return true;
    }
    
    // 超级管理员检查
    const userInfo = getUserInfo();
    if (userInfo && userInfo.isAdmin) {
      log.debug('超级管理员拥有所有权限', { permissions });
      return true;
    }
    
    // 从缓存获取权限
    const userPermissions = getPermissionsFromCache();
    if (!userPermissions) {
      log.warn('权限缓存未初始化，权限检查失败', { permissions });
      return false;
    }
    
    // 处理嵌套数组情况
    const flattenedPermissions = permissions.flat(Infinity);
    
    // 如果权限数组为空，返回true（无权限要求）
    if (flattenedPermissions.length === 0) {
      log.debug('空权限列表，默认返回true');
      return true;
    }
    
    // 优先使用权限码映射表进行检查
    const allFoundInMap = flattenedPermissions.every(perm => permissionCodeMap.has(perm));
    if (allFoundInMap) {
      log.debug('权限检查（与关系）通过（映射表命中）', { permissions });
      return true;
    }
    
    // 提取权限编码
    const permissionCodes = userPermissions.map(p => 
      typeof p === 'string' ? p : p.permissionCode
    );
    
    const hasAll = flattenedPermissions.every(p => permissionCodes.includes(p));
    log.debug('权限检查（与关系）结果', {
      permissions: flattenedPermissions,
      hasAll
    });
    
    return hasAll;
  } catch (error) {
    log.error('权限检查（与关系）过程中发生错误', error, { permissions });
    return false;
  }
};

// 检查用户是否拥有指定角色
export const hasRole = (role) => {
  try {
    const userInfo = getUserInfo();
    if (!userInfo) {
      log.warn('用户信息未初始化，角色检查失败', { role });
      return false;
    }
    
    // 支持单个角色和角色数组检查
    const roles = Array.isArray(role) ? role : [role];
    
    // 检查用户角色是否在指定角色列表中
    const userRole = userInfo.roleCode || userInfo.role;
    const hasRole = userRole && roles.includes(userRole);
    
    log.debug('角色检查结果', {
      userRole,
      checkRoles: roles,
      hasRole
    });
    
    return hasRole;
  } catch (error) {
    log.error('角色检查过程中发生错误', error, { role });
    return false;
  }
};

// 获取当前用户角色
export const getUserRole = () => {
  try {
    const userInfo = getUserInfo();
    if (!userInfo) {
      log.warn('用户信息未初始化，无法获取用户角色');
      return '';
    }
    
    const userRole = userInfo.roleCode || userInfo.role || '';
    log.debug('获取当前用户角色', { userRole });
    
    return userRole;
  } catch (error) {
    log.error('获取用户角色过程中发生错误', error);
    return '';
  }
};

// 获取当前用户角色名称
export const getCurrentRoleName = () => {
  try {
    // 导入ROLE_PERMISSIONS配置
    const { ROLE_PERMISSIONS } = require('./permissionConfig.js');
    
    const userRole = getUserRole();
    if (!userRole) {
      log.warn('用户角色为空，无法获取角色名称');
      return '未知角色';
    }
    
    // 从角色权限配置中获取角色名称
    const roleConfig = ROLE_PERMISSIONS[userRole];
    const roleName = roleConfig ? roleConfig.name : '未知角色';
    
    log.debug('获取当前用户角色名称', { userRole, roleName });
    
    return roleName;
  } catch (error) {
    log.error('获取用户角色名称过程中发生错误', error);
    return '未知角色';
  }
};

// 检查路由权限
export const hasRoutePermission = (route, to) => {
  try {
    // 参数验证
    if (!route) {
      log.debug('路由参数为空，默认返回true');
      return true;
    }
    
    // 超级管理员检查
    const userInfo = getUserInfo();
    if (userInfo && userInfo.isAdmin) {
      log.debug('超级管理员拥有所有路由权限', { 
        route: route.path || route.name 
      });
      return true;
    }
    
    // 获取路由完整路径用于缓存查找
    const fullPath = to && (to.fullPath || to.path);
    const routeKey = fullPath || route.path || route.name || '';
    
    // 先从路由权限映射缓存中查找
    if (routeKey && routePermissionMap.has(routeKey)) {
      const cachedPermission = routePermissionMap.get(routeKey);
      // 检查缓存的权限
      let hasAccess = false;
      if (cachedPermission.permission) {
        hasAccess = hasPermission(cachedPermission.permission);
      } else if (cachedPermission.permissions) {
        // 满足任一权限即可
        hasAccess = cachedPermission.permissions.some(permission => hasPermission(permission));
      }
      
      log.debug('路由权限检查（缓存命中）', {
        route: routeKey,
        hasAccess
      });
      return hasAccess;
    }
    
    // 如果路由不需要权限，直接返回true
    if (!route.meta || !route.meta.requireAuth) {
      log.debug('路由无需权限验证', { route: routeKey });
      return true;
    }
    
    // 支持数组形式的权限检查（满足任一权限即可）
    if (route.meta.permissions && Array.isArray(route.meta.permissions)) {
      const hasAccess = route.meta.permissions.some(permission => hasPermission(permission));
      log.info('路由权限检查结果', {
        route: routeKey,
        permissions: route.meta.permissions,
        hasAccess
      });
      return hasAccess;
    }
    
    // 检查是否需要特定权限（单权限）
    if (route.meta.permission) {
      const hasAccess = hasPermission(route.meta.permission);
      log.info('路由权限检查结果', {
        route: routeKey,
        permission: route.meta.permission,
        hasAccess
      });
      
      // 如果没有权限，记录未授权访问日志
      if (!hasAccess) {
        log.warn('用户没有访问该路由的权限', {
          route: routeKey,
          permission: route.meta.permission,
          user: userInfo?.username || 'unknown'
        });
        
        // 触发未授权访问事件
        window.dispatchEvent(new CustomEvent('unauthorizedAccess', {
          detail: { route, permission: route.meta.permission }
        }));
      }
      
      return hasAccess;
    }
    
    // 检查是否需要角色
    if (route.meta.roles) {
      const hasRole = userInfo && userInfo.roleCode && route.meta.roles.includes(userInfo.roleCode);
      log.debug('路由角色检查结果', {
        route: routeKey,
        requiredRoles: route.meta.roles,
        userRole: userInfo?.roleCode,
        hasRole
      });
      return hasRole;
    }
    
    // 检查嵌套路 route 的权限
    if (route.matched && route.matched.length > 0) {
      // 尝试从匹配的路由中获取任何一个允许的权限
      for (const m of route.matched) {
        if (m.meta && m.meta.permission && hasPermission(m.meta.permission)) {
          log.debug('从匹配路由中获取到权限', {
            route: routeKey,
            matchedPermission: m.meta.permission
          });
          return true;
        }
        if (m.meta && m.meta.permissions && Array.isArray(m.meta.permissions)) {
          if (m.meta.permissions.some(p => hasPermission(p))) {
            log.debug('从匹配路由中获取到任一权限', {
              route: routeKey,
              matchedPermissions: m.meta.permissions
            });
            return true;
          }
        }
      }
      // 如果所有匹配的路由都有权限要求但都不满足，返回false
      const hasAnyPermissionRequirement = route.matched.some(m => 
        m.meta && (m.meta.permission || (m.meta.permissions && m.meta.permissions.length > 0))
      );
      if (hasAnyPermissionRequirement) {
        log.warn('用户没有匹配路由的任何权限', { 
          route: routeKey,
          user: userInfo?.username || 'unknown'
        });
        return false;
      }
    }
    
    // 缓存路由权限配置
    if (routeKey && route.meta) {
      routePermissionMap.set(routeKey, {
        permission: route.meta.permission,
        permissions: route.meta.permissions
      });
    }
    
    // 默认需要登录
    const loginRequired = !!userInfo;
    if (!loginRequired) {
      log.debug('用户未登录，无法访问需要认证的路由', { route: routeKey });
    }
    return loginRequired;
  } catch (error) {
    log.error('检查路由权限时出错', error, { 
      route: route?.path || route?.name,
      to: to?.fullPath || to?.path
    });
    return false;
  }
};

// 检查嵌套路由权限（支持父路由权限继承）
export const checkNestedRoutePermission = (route, to) => {
  // 检查当前路由权限
  const currentPermission = hasRoutePermission(route, to);
  
  // 如果当前路由明确有权限配置且检查通过，直接返回true
  if (route.meta && (route.meta.permission || (route.meta.permissions && route.meta.permissions.length > 0)) && currentPermission) {
    return true;
  }
  
  // 处理matched数组中的嵌套路由（Vue Router的嵌套路由表示）
  if (route.matched && route.matched.length > 0) {
    // 从父路由开始检查，实现权限继承
    for (let i = route.matched.length - 1; i >= 0; i--) {
      const parentRoute = route.matched[i];
      if (parentRoute.meta) {
        // 如果父路由有权限配置，检查权限
        if (parentRoute.meta.permission) {
          if (hasPermission(parentRoute.meta.permission)) {
            return true;
          }
        }
        if (parentRoute.meta.permissions && Array.isArray(parentRoute.meta.permissions)) {
          if (parentRoute.meta.permissions.some(p => hasPermission(p))) {
            return true;
          }
        }
      }
    }
  }
  
  // 递归检查parent属性（某些路由配置可能使用parent引用）
  if (route.parent) {
    return checkNestedRoutePermission(route.parent, to);
  }
  
  // 默认返回当前路由检查结果
  return currentPermission;
};

// 从缓存获取权限数据
const getPermissionsFromCache = () => {
  const now = Date.now();
  
  // 检查缓存是否存在且未过期
  if (permissionCache.data && permissionCache.timestamp && 
      (now - permissionCache.timestamp) < permissionCache.expiresIn) {
    return permissionCache.data;
  }
  
  // 缓存过期，尝试从localStorage获取用户信息中的权限
  const userInfo = getUserInfo();
  if (userInfo && userInfo.permissions) {
    // 更新缓存
    updatePermissionCache(userInfo.permissions);
    return userInfo.permissions;
  }
  
  return null;
};

// 从缓存获取菜单数据
const getMenusFromCache = () => {
  const now = Date.now();
  
  // 检查缓存是否存在且未过期
  if (menuCache.data && menuCache.timestamp && 
      (now - menuCache.timestamp) < menuCache.expiresIn) {
    return menuCache.data;
  }
  
  // 缓存过期，尝试从localStorage获取菜单数据
  const userInfo = getUserInfo();
  if (userInfo && userInfo.menus) {
    // 更新缓存
    updateMenuCache(userInfo.menus);
    return userInfo.menus;
  }
  
  return null;
};

// 更新权限缓存
const updatePermissionCache = (permissions) => {
  permissionCache.data = permissions;
  permissionCache.timestamp = Date.now();
  
  // 同步更新权限码映射表
  updatePermissionCodeMap(permissions);
};

// 更新权限码映射表
const updatePermissionCodeMap = (permissions) => {
  // 清空现有映射表
  permissionCodeMap.clear();
  
  if (!permissions || !Array.isArray(permissions)) {
    return;
  }
  
  // 构建新的映射表
  permissions.forEach(permission => {
    const code = typeof permission === 'string' ? permission : permission.permissionCode;
    if (code) {
      permissionCodeMap.set(code, true);
    }
  });
  
  console.log('权限码映射表已更新，包含', permissionCodeMap.size, '个权限码');
};

// 导出检查权限更新方法
export const checkPermissionUpdate = async () => {
  try {
    const response = await axios.get(`${API_BASE_URL}/permission/check-update`);
    if (response.data.code === 200 && response.data.data && response.data.data.needUpdate) {
      console.log('检测到权限更新，正在刷新权限...');
      await reloadUserPermissions();
      return true;
    }
    return false;
  } catch (error) {
    console.error('检查权限更新失败:', error);
    return false;
  }
};

// 更新菜单缓存
const updateMenuCache = (menus) => {
  menuCache.data = menus;
  menuCache.timestamp = Date.now();
};

// 清除权限缓存
export const clearPermissionCache = () => {
  permissionCache.data = null;
  permissionCache.timestamp = null;
  menuCache.data = null;
  menuCache.timestamp = null;
  // 同时清空权限码映射表
  permissionCodeMap.clear();
  permissionRequestQueue.clear();
};

// 获取用户菜单
export const getUserMenus = () => {
  return getMenusFromCache() || [];
};

// 过滤有权限的菜单（优化版，减少重复权限检查）
export const filterMenusByPermission = (menus) => {
  if (!menus || !Array.isArray(menus)) return [];
  
  // 预先生成权限检查结果缓存，减少重复调用
  const permissionCheckCache = new Map();
  
  const checkMenuPermission = (permissionCode) => {
    if (!permissionCode) return true;
    
    if (permissionCheckCache.has(permissionCode)) {
      return permissionCheckCache.get(permissionCode);
    }
    
    const hasPerm = hasPermission(permissionCode);
    permissionCheckCache.set(permissionCode, hasPerm);
    return hasPerm;
  };
  
  const filterMenu = (menu) => {
    // 检查菜单权限
    if (menu.permissionCode && !checkMenuPermission(menu.permissionCode)) {
      return null;
    }
    
    const filteredMenu = { ...menu };
    
    // 递归过滤子菜单
    if (menu.children && menu.children.length > 0) {
      filteredMenu.children = menu.children
        .map(filterMenu)
        .filter(child => child !== null);
      
      // 如果是目录类型且没有子菜单，则不显示
      if (menu.type === 1 && (!filteredMenu.children || filteredMenu.children.length === 0)) {
        return null;
      }
    } else if (menu.type === 1) {
      // 空目录也不显示
      return null;
    }
    
    return filteredMenu;
  };
  
  // 过滤并按排序字段排序
  return menus
    .map(filterMenu)
    .filter(menu => menu !== null)
    .sort((a, b) => (a.sort || 0) - (b.sort || 0));
};

// 检查单个权限（优化版，使用请求队列避免重复请求）
export const checkSinglePermission = async (permissionCode) => {
  // 如果已在内存缓存中存在，直接返回
  if (permissionCodeMap.has(permissionCode)) {
    return true;
  }
  
  // 检查是否已有相同的请求在队列中
  if (permissionRequestQueue.has(permissionCode)) {
    return permissionRequestQueue.get(permissionCode);
  }
  
  // 创建新的请求Promise
  const requestPromise = new Promise(async (resolve) => {
    try {
      // 先尝试从本地缓存获取
      if (hasPermission(permissionCode)) {
        resolve(true);
        return;
      }
      
      // 本地未找到，向后端确认
      const response = await axios.get(`${API_BASE_URL}/permission/check`, {
        params: { permissionCode },
        timeout: 3000 // 设置超时，避免长时间阻塞
      });
      
      const hasPerm = response.data.code === 200 && response.data.data;
      
      // 如果有权限，更新本地映射表
      if (hasPerm) {
        permissionCodeMap.set(permissionCode, true);
      }
      
      resolve(hasPerm);
    } catch (error) {
      console.error(`Failed to check permission ${permissionCode}:`, error);
      resolve(false);
    } finally {
      // 从队列中移除
      permissionRequestQueue.delete(permissionCode);
    }
  });
  
  // 添加到请求队列
  permissionRequestQueue.set(permissionCode, requestPromise);
  return requestPromise;
};

// 清理资源
export const cleanupPermissionService = () => {
  log.info('开始清理权限服务资源');
  
  // 清空缓存和映射表
  clearPermissionCache();
  permissionCodeMap.clear();
  permissionRequestQueue.clear();
  routePermissionMap.clear();
  
  // 关闭WebSocket连接
  closeWebSocket();
  
  // 清除轮询定时器
  if (pollingTimer) {
    clearInterval(pollingTimer);
    pollingTimer = null;
    log.debug('已清除权限轮询定时器');
  }
  
  initialized = false;
  log.info('权限服务资源清理完成');
};

// 从后端获取用户权限
export const fetchUserPermissions = async () => {
  try {
    const response = await axios.get('/api/permission/permissions', {
      showLoading: false
    });
    
    // 响应格式检查
    if (response && response.code === 200 && Array.isArray(response.data)) {
      return response.data;
    }
    
    // 响应格式不符合预期时返回mock数据
    log.warn('权限数据格式异常，使用mock数据');
    return [
      {
        id: '1',
        code: 'dashboard:view',
        name: '仪表盘查看',
        description: '查看仪表盘数据'
      },
      {
        id: '2',
        code: 'user:view',
        name: '用户查看',
        description: '查看用户列表'
      },
      {
        id: '3',
        code: 'user:edit',
        name: '用户编辑',
        description: '编辑用户信息'
      }
    ];
  } catch (error) {
    // API调用失败时返回mock数据
    log.error('获取用户权限失败，使用mock数据', error);
    return [
      {
        id: '1',
        code: 'dashboard:view',
        name: '仪表盘查看',
        description: '查看仪表盘数据'
      },
      {
        id: '2',
        code: 'user:view',
        name: '用户查看',
        description: '查看用户列表'
      },
      {
        id: '3',
        code: 'user:edit',
        name: '用户编辑',
        description: '编辑用户信息'
      }
    ];
  }
};

// 修改fetchUserMenus函数，确保在API调用失败时返回mock菜单数据
export const fetchUserMenus = async () => {
  try {
    const response = await axios.get('/api/permission/menus', {
      showLoading: false
    });
    
    // 响应格式检查
    if (response && response.code === 200 && Array.isArray(response.data)) {
      return response.data;
    }
    
    // 响应格式不符合预期时返回mock数据
    log.warn('菜单数据格式异常，使用mock数据');
    return getMockMenus();
  } catch (error) {
    // API调用失败时返回mock数据
    log.error('获取用户菜单失败，使用mock数据', error);
    return getMockMenus();
  }
};

// 创建一个辅助函数来生成mock菜单数据
function getMockMenus() {
  return [
    {
      id: '1',
      path: '/dashboard',
      name: 'Dashboard',
      icon: 'el-icon-s-home',
      component: 'dashboard/index',
      meta: {
        title: '仪表盘',
        icon: 'el-icon-s-home',
        requiresAuth: true,
        permissions: ['dashboard:view']
      },
      children: []
    },
    {
      id: '2',
      path: '/user',
      name: 'User',
      icon: 'el-icon-user',
      component: 'user/index',
      meta: {
        title: '用户管理',
        icon: 'el-icon-user',
        requiresAuth: true,
        permissions: ['user:view']
      },
      children: []
    },
    {
      id: '3',
      path: '/system',
      name: 'System',
      icon: 'el-icon-setting',
      component: 'system/index',
      meta: {
        title: '系统设置',
        icon: 'el-icon-setting',
        requiresAuth: true,
        permissions: ['system:view']
      },
      children: [
        {
          id: '3-1',
          path: 'config',
          name: 'Config',
          component: 'system/config',
          meta: {
            title: '系统配置',
            requiresAuth: true,
            permissions: ['system:config:view']
          }
        }
      ]
    },
    {
      id: '4',
      path: '/help',
      name: 'Help',
      icon: 'el-icon-question',
      component: 'help/index',
      meta: {
        title: '帮助中心',
        icon: 'el-icon-question',
        requiresAuth: true
      },
      children: []
    }
  ];
}

// 重新加载用户权限
export const reloadUserPermissions = async () => {
  try {
    // 获取最新权限数据
    const permissions = await fetchUserPermissions();
    
    // 更新缓存和权限码映射表
    updatePermissionCache(permissions);
    updatePermissionCodeMap(permissions);
    
    log.info('用户权限重新加载成功');
    return { success: true, permissions };
  } catch (error) {
    log.error('用户权限重新加载失败', error);
    throw error;
  }
};

// 初始化权限服务
export const initializePermissionService = async () => {
  // 使用初始化锁，防止并发初始化
  let initializing = false;
  let initializationPromise = null;
  
  if (initializing) {
    return initializationPromise;
  }

  initializing = true;
  initializationPromise = new Promise(async (resolve, reject) => {
    try {
      // 并行获取权限和菜单数据
      const [permissions, menus] = await Promise.all([
        fetchUserPermissions(),
        fetchUserMenus()
      ]);

      // 更新缓存和权限码映射表
      updatePermissionCache(permissions);
      updatePermissionCodeMap(permissions);
      updateMenuCache(menus);

      // 设置初始化标志
      initialized = true;
      initializing = false;

      // 触发自定义事件，通知其他组件权限数据已准备就绪
      const event = new CustomEvent('permissionInitialized', {
        detail: {
          permissions,
          menus
        }
      });
      window.dispatchEvent(event);

      log.info('权限服务初始化成功');
      resolve({ success: true, permissions, menus });
    } catch (error) {
      initializing = false;
      log.error('权限服务初始化失败', error);

      // 尝试使用本地缓存作为后备方案
      const cachedPermissions = getPermissionsFromCache();
      const cachedMenus = getMenusFromCache();

      if (cachedPermissions && cachedMenus) {
        log.warn('使用缓存的权限数据继续运行');
        initialized = true;
        resolve({ 
          success: true, 
          permissions: cachedPermissions, 
          menus: cachedMenus,
          fromCache: true 
        });
      } else {
        log.error('没有可用的缓存数据，权限服务初始化失败');
        reject(error);
      }
    }
  });

  return initializationPromise;
};

// 初始化路由权限
export const initPermissionForRouter = (router) => {
  // 实现路由权限初始化逻辑
  // ...
};

// 别名导出，保持向后兼容
export const initPermissionService = initializePermissionService;

// 在文件末尾添加log对象的导出
export { log };