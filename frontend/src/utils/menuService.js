// 菜单服务，用于根据权限动态生成菜单
import { 
  MENU_PERMISSIONS,
  ROLES,
  ROLE_PERMISSIONS
} from './permissionConfig.js'
import { 
  hasPermission,
  getUserInfo,
  log // 从permissionService.js导入log对象
} from './permissionService.js'

// 获取用户角色的辅助函数
function getUserRole() {
  const userInfo = getUserInfo();
  return userInfo?.role || userInfo?.roleCode || localStorage.getItem('userRole') || '';
}

// 完整菜单定义
const ALL_MENUS = [
  { key: 'dashboard', label: '首页看板', icon: 'data-analysis', children: [] },
  { key: '1', label: '企业管理', icon: 'office-building', children: [{ key: '1-1', label: '企业入驻' }, { key: '1-2', label: 'AI数据审核' }, { key: '1-3', label: '企业审核' }, { key: '1-4', label: '用户中心' }] },
  { key: '2', label: '灵工管理', icon: 'user', children: [{ key: '2-1', label: '灵工管理' }, { key: '2-2', label: '白名单管理' }] },
  { key: '3', label: '任务管理', icon: 'document', children: [{ key: '3-1', label: '任务发布' }, { key: '3-2', label: '任务认领' }, { key: '3-3', label: '签约信息查询' }] },
  { key: '4', label: '结算管理', icon: 'list', children: [{ key: '4-1', label: '批量结算' }, { key: '4-2', label: '结算记录' }, { key: '4-3', label: '交付物存储' }, { key: '4-4', label: '验收确认单' }] },
  { key: '5', label: '发票管理', icon: 'ticket', children: [{ key: '5-1', label: '发票信息' }, { key: '5-2', label: '发票开具' }, { key: '5-3', label: '发票查询和下载' }] },
  { key: '6', label: '资金管理', icon: 'money', children: [{ key: '6-1', label: '资金流水' }, { key: '6-2', label: '回执下载' }] },
  { key: '7', label: '合同管理', icon: 'document', children: [{ key: '7-1', label: '合同列表' }] },
  { key: '8', label: '系统管理', icon: 'setting', children: [{ key: '8-1', label: '用户管理' }, { key: '8-2', label: '角色管理' }] },
  { key: '9', label: '商务管理', icon: 'office-building', children: [{ key: '9-1', label: '渠道管理' }, { key: '9-2', label: '佣金结算' }] }
]

// 增强的菜单过滤函数 - 支持角色特定权限和实时同步
// 根据用户权限过滤菜单
export const filterMenusByPermission = (menus) => {
  try {
    // 获取用户角色
    const userRole = getUserRole();
    if (!userRole) {
      log.warn('未获取到用户角色，无法进行菜单权限过滤');
      return [];
    }
    
    // 对于管理员角色，直接返回所有菜单
    if (userRole === ROLES.ADMIN) {
      log.info('管理员角色，返回所有菜单');
      return JSON.parse(JSON.stringify(menus));
    }
    
    // 递归过滤菜单
    const filterMenu = (menu) => {
      // 检查菜单是否有明确的权限配置
      const menuPermission = MENU_PERMISSIONS[menu.key];
      
      // 如果是叶子节点（无子菜单）且有权限配置，直接检查权限
      if (!menu.children || menu.children.length === 0) {
        // 对于叶子节点，如果没有权限配置，则默认不显示
        // 如果有权限配置，则检查用户是否有权限
        return menuPermission ? hasPermission(menuPermission) : false;
      }
      
      // 对于非叶子节点（有子菜单），递归过滤子菜单
      const filteredChildren = menu.children
        .filter(filterMenu)
        .map(childMenu => {
          // 深拷贝子菜单，避免修改原始数据
          const clonedChild = JSON.parse(JSON.stringify(childMenu));
          return clonedChild;
        });
      
      // 主菜单的显示逻辑优化
      // 1. 如果主菜单有明确的权限配置，优先检查权限
      // 2. 如果主菜单没有权限配置，但有过滤后的子菜单，则显示主菜单
      const hasMenuPermission = menuPermission ? hasPermission(menuPermission) : false;
      const hasAccessibleChildren = filteredChildren.length > 0;
      
      // 只有当满足任一条件时，才显示主菜单
      if (hasMenuPermission || hasAccessibleChildren) {
        return true;
      }
      
      return false;
    };
    
    // 过滤顶级菜单
    const filteredMenus = menus
      .filter(filterMenu)
      .map(menu => {
        // 深拷贝菜单，避免修改原始数据
        const clonedMenu = JSON.parse(JSON.stringify(menu));
        
        // 如果菜单有子菜单，递归过滤子菜单
        if (clonedMenu.children && clonedMenu.children.length > 0) {
          clonedMenu.children = clonedMenu.children
            .filter(filterMenu)
            .map(childMenu => {
              // 深拷贝子菜单，避免修改原始数据
              const clonedChild = JSON.parse(JSON.stringify(childMenu));
              return clonedChild;
            });
        }
        
        return clonedMenu;
      });
    
    log.info('菜单权限过滤完成', { 
      originalCount: menus.length, 
      filteredCount: filteredMenus.length 
    });
    
    return filteredMenus;
  } catch (error) {
    log.error('菜单权限过滤过程中发生错误', error);
    return [];
  }
};

// 获取当前用户可访问的菜单 - 增强版，确保实时权限同步
export const getAccessibleMenus = () => {
  try {
    // 先检查是否登录
    const userInfo = getUserInfo();
    const token = localStorage.getItem('token');
    
    // 未登录状态，返回空数组
    if (!token || !userInfo) {
      log.warn('用户未登录或缺少用户信息');
      return [];
    }
    
    // 深拷贝菜单，避免修改原始数据
    const menuCopy = JSON.parse(JSON.stringify(ALL_MENUS));
    
    // 对于管理员角色，直接返回所有菜单 - 增加isAdmin属性检查
    if (userInfo.role === ROLES.ADMIN || userInfo.roleCode === ROLES.ADMIN || userInfo.isAdmin) {
      log.info('管理员角色登录，返回完整菜单');
      return menuCopy;
    }
    
    // 使用修复后的权限过滤函数进行菜单过滤
    const filteredMenus = filterMenusByPermission(menuCopy);
    
    // 确保至少返回仪表盘
    if (filteredMenus.length === 0) {
      // 尝试只返回仪表盘菜单
      const dashboardMenu = menuCopy.find(menu => menu.key === 'dashboard');
      if (dashboardMenu) {
        // 检查用户是否有仪表盘权限
        const dashboardPermission = MENU_PERMISSIONS['dashboard'];
        if (!dashboardPermission || hasPermission(dashboardPermission)) {
          return [JSON.parse(JSON.stringify(dashboardMenu))];
        }
      }
    }
    
    log.info('获取可访问菜单完成', { 
      userId: userInfo.id, 
      userName: userInfo.name, 
      menuCount: filteredMenus.length 
    });
    
    return filteredMenus;
  } catch (error) {
    log.error('获取可访问菜单过程中发生错误', error);
    // 发生错误时，尝试返回最小可用的菜单（如仪表盘）
    try {
      const dashboardMenu = ALL_MENUS.find(menu => menu.key === 'dashboard');
      return dashboardMenu ? [JSON.parse(JSON.stringify(dashboardMenu))] : [];
    } catch (e) {
      return [];
    }
  }
};

// 根据角色获取菜单 - 用于特殊场景，如预览某个角色的菜单
export const getMenusByRole = (role) => {
  try {
    // 验证角色参数
    if (!role || !Object.values(ROLES).includes(role)) {
      log.warn('无效的角色参数', { role });
      return [];
    }
    
    // 对于管理员角色，直接返回所有菜单
    if (role === ROLES.ADMIN) {
      log.info('根据管理员角色获取菜单，返回所有菜单');
      return JSON.parse(JSON.stringify(ALL_MENUS));
    }
    
    // 获取角色对应的权限
    const rolePermissions = ROLE_PERMISSIONS[role]?.permissions || [];
    
    // 深拷贝菜单
    const menuCopy = JSON.parse(JSON.stringify(ALL_MENUS));
    
    // 基于权限过滤菜单
    const filterByRolePermission = (menus) => {
      return menus
        .filter(menu => {
          // 检查菜单权限
          const menuPermission = MENU_PERMISSIONS[menu.key];
          
          // 如果是子菜单项或有明确权限配置的菜单项
          if (!menu.children || menu.children.length === 0 || menuPermission) {
            return !menuPermission || rolePermissions.includes(menuPermission);
          }
          
          // 对于主菜单，检查子菜单权限
          if (menu.children && menu.children.length > 0) {
            menu.children = filterByRolePermission(menu.children);
            return menu.children.length > 0;
          }
          
          return false;
        })
        .map(menu => {
          // 确保子菜单也被正确处理
          if (menu.children && menu.children.length > 0) {
            menu.children = filterByRolePermission(menu.children);
          }
          return menu;
        });
    };
    
    const filteredMenus = filterByRolePermission(menuCopy);
    
    log.info('根据角色获取菜单完成', { role, menuCount: filteredMenus.length });
    
    return filteredMenus;
  } catch (error) {
    log.error('根据角色获取菜单过程中发生错误', error, { role });
    return [];
  }
};

// 获取所有菜单（不进行权限过滤，通常用于管理员或系统配置）
export const getAllMenus = () => {
  return JSON.parse(JSON.stringify(ALL_MENUS));
};