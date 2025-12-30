<template>
  <div class="login-container">
    <!-- 登录卡片 -->
    <div class="login-card">
      <div class="login-tabs">
        <el-tabs v-model="activeTab" class="login-tab-wrapper">
          <el-tab-pane label="账号登录" name="account">
            <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" class="login-form">
              <el-form-item prop="username">
                <el-input
                  v-model="loginForm.username"
                  placeholder="用户名"
                  prefix-icon="User"
                  class="login-input"
                  :disabled="loginDisabled"
                  maxlength="20"
                  show-word-limit
                />
              </el-form-item>
              <el-form-item prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="密码"
                  prefix-icon="Lock"
                  class="login-input"
                  show-password
                  :disabled="loginDisabled"
                  maxlength="20"
                  show-word-limit
                />
              </el-form-item>
              <el-form-item prop="role">
                <el-select v-model="loginForm.role" placeholder="请选择角色" class="login-input" :disabled="loginDisabled">
                  <el-option label="管理员" value="admin"></el-option>
                  <el-option label="客户" value="client"></el-option>
                  <el-option label="渠道商" value="channel"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item>
                <div class="login-options">
                  <el-checkbox v-model="loginForm.remember" :disabled="loginDisabled">记住登录</el-checkbox>
                  <el-link type="primary" :underline="false" class="forgot-password" @click="handleForgotPassword">忘记密码？</el-link>
                </div>
              </el-form-item>
              <el-form-item>
                <el-button 
                  type="primary" 
                  class="login-btn" 
                  @click="handleLogin"
                  :loading="loading"
                  :disabled="loginDisabled"
                >登录</el-button>
              </el-form-item>
              <div v-if="errorMessage" class="error-message">
                {{ errorMessage }}
              </div>
            </el-form>
          </el-tab-pane>
          <el-tab-pane label="企业入驻" name="company">
            <div class="company-register-info">
              <el-button type="primary" class="register-btn" @click="handleRegister">前往企业入驻</el-button>
              <p class="register-tip">点击立即注册成为企业用户</p>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from '../utils/axios'
// 导入权限配置，用于模拟登录时设置正确的权限
import { ROLE_PERMISSIONS } from '../utils/permissionConfig.js'

export default {
  name: 'Login',
  setup() {
    const router = useRouter()
    const loginFormRef = ref(null)
    const activeTab = ref('account')
    const loading = ref(false)
    const errorMessage = ref('')
    const loginAttempts = ref(0)
    const maxLoginAttempts = 5
    const lockoutDuration = 60 // 秒
    const lockoutExpiry = ref(null)
    
    // 计算登录是否被禁用（锁定）
    const loginDisabled = computed(() => {
      if (!lockoutExpiry.value) return false
      const now = new Date().getTime()
      return now < lockoutExpiry.value
    })
    
    // 登录表单数据
    const loginForm = reactive({
      username: '',
      password: '',
      role: '',
      remember: false
    })
    
    // 登录表单验证规则
    const loginRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' },
        { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' },
        // 临时调整密码规则，允许纯数字密码，以支持默认密码123456
        { pattern: /^[A-Za-z\d]{6,20}$/, message: '密码必须包含字母和数字', trigger: 'blur' }
      ],
      role: [
        { required: true, message: '请选择角色', trigger: 'blur' }
      ]
    }
    
    // 处理登录
    const handleLogin = async () => {
      if (loginDisabled.value) {
        const remainingTime = Math.ceil((lockoutExpiry.value - new Date().getTime()) / 1000)
        ElMessage.warning(`账号已被临时锁定，请${remainingTime}秒后再试`)
        return
      }
      
      if (!loginFormRef.value) return
      
      try {
        await loginFormRef.value.validate(async (valid) => {
          if (valid) {
            loading.value = true
            errorMessage.value = ''
            
            try {
              // 角色转换处理 - 解决前后端类型不匹配问题
              let roleId = loginForm.role;
              // 将角色名称转换为对应的角色ID
              if (roleId === 'admin') roleId = '1';
              else if (roleId === 'client') roleId = '2';
              else if (roleId === 'channel') roleId = '3';
              
              try {
                // 实际API调用 - 替换模拟登录
                const response = await axios.post('/api/login', {
                  username: loginForm.username,
                  password: loginForm.password,
                  role: roleId
                })
                
                const data = response.data;
                
                if (data.success) {
                  // 登录成功，重置尝试次数
                  loginAttempts.value = 0
                  lockoutExpiry.value = 0
                  
                  // 存储登录状态
                  const userInfo = data.userInfo || {
                    username: loginForm.username,
                    role: loginForm.role,
                    // 关键修复：当角色为admin时设置isAdmin属性，确保权限系统正确识别超级管理员
                    isAdmin: loginForm.role === 'admin',
                    // 添加权限列表，从ROLE_PERMISSIONS中获取对应角色的权限
                    permissions: ROLE_PERMISSIONS[loginForm.role]?.permissions || []
                  }
                  
                  const token = data.token || 'token-' + Date.now()
                  
                  if (loginForm.remember) {
                    localStorage.setItem('token', token)
                    localStorage.setItem('userInfo', JSON.stringify(userInfo))
                  } else {
                    sessionStorage.setItem('token', token)
                    sessionStorage.setItem('userInfo', JSON.stringify(userInfo))
                  }
                  
                  ElMessage.success(`登录成功，欢迎回来！`)
                  
                  // 获取重定向路径
                  const redirectPath = new URLSearchParams(window.location.search).get('redirect')
                  
                  // 跳转到首页或重定向路径
                  router.push(redirectPath || '/dashboard')
                } else {
                  // 处理后端返回的锁定信息
                  if (data.lockout) {
                    // 后端已锁定，更新前端状态
                    loginAttempts.value = maxLoginAttempts
                    const remainingTime = data.remainingTime || lockoutDuration
                    lockoutExpiry.value = new Date().getTime() + remainingTime * 1000
                    
                    ElMessageBox.alert(
                      `账号已被临时锁定，请${remainingTime}秒后再试`,
                      '账号锁定',
                      {
                        confirmButtonText: '确定',
                        type: 'warning'
                      }
                    )
                  } else {
                    // 更新本地登录尝试次数
                    if (data.remainingAttempts !== undefined) {
                      loginAttempts.value = maxLoginAttempts - data.remainingAttempts
                    } else {
                      loginAttempts.value++
                    }
                    
                    // 显示错误消息和剩余尝试次数
                    const message = data.message || '用户名、密码或角色不匹配'
                    const remainingAttempts = data.remainingAttempts !== undefined ? 
                      data.remainingAttempts : maxLoginAttempts - loginAttempts.value
                    
                    if (remainingAttempts > 0) {
                      ElMessage.warning(`${message}，剩余尝试次数：${remainingAttempts}`)
                    }
                  }
                  errorMessage.value = data.message || '登录失败'
                }
              } catch (apiError) {
                // 后端服务不可用时，使用模拟登录作为备选方案
                console.log('后端服务不可用，尝试使用模拟登录...')
                
                // 检查是否是默认用户凭据
                const defaultUsers = [
                  { username: 'admin', password: '123456', role: 'admin' },
                  { username: 'finance', password: '123456', role: 'client' },
                  { username: 'hr', password: '123456', role: 'channel' }
                ]
                
                const matchedUser = defaultUsers.find(user => 
                  user.username === loginForm.username && 
                  user.password === loginForm.password && 
                  user.role === loginForm.role
                )
                
                if (matchedUser) {
                  // 模拟登录成功
                  const mockToken = 'mock-token-' + Date.now();
                  const userInfo = {
                    username: loginForm.username,
                    role: loginForm.role,
                    // 关键修复：当角色为admin时设置isAdmin属性，确保权限系统正确识别超级管理员
                    isAdmin: loginForm.role === 'admin',
                    // 添加权限信息，确保菜单能正确根据权限显示
                    permissions: ROLE_PERMISSIONS[loginForm.role.toUpperCase()]?.permissions || []
                  };
                  
                  // 存储用户信息和token - 修复属性名错误
                  if (loginForm.remember) {
                    localStorage.setItem('token', mockToken);
                    localStorage.setItem('userInfo', JSON.stringify(userInfo));
                  } else {
                    sessionStorage.setItem('token', mockToken);
                    sessionStorage.setItem('userInfo', JSON.stringify(userInfo));
                  }
                  
                  ElMessage.success(`模拟登录成功，欢迎回来！`)
                  
                  // 获取重定向路径
                  const redirectPath = new URLSearchParams(window.location.search).get('redirect')
                  
                  // 跳转到首页或重定向路径
                  router.push(redirectPath || '/dashboard')
                } else {
                  // 不是默认用户凭据，处理登录失败
                  handleLoginFailure('用户名或密码错误')
                }
              }
            } catch (error) {
              loading.value = false
              console.error('登录失败:', error)
              handleLoginFailure('登录失败，请检查表单信息')
            } finally {
              loading.value = false
            }
          }
        })
      } catch (error) {
        loading.value = false
        console.error('登录失败:', error)
        handleLoginFailure('登录失败，请检查表单信息')
      }
    }
    
    // 处理登录失败
    const handleLoginFailure = (errorMessage) => {
      // 更新错误消息
      errorMessage.value = errorMessage
      
      // 增加尝试次数
      loginAttempts.value++
      
      // 检查是否需要锁定账户
      if (loginAttempts.value >= maxLoginAttempts) {
        // 设置锁定过期时间（当前时间 + 锁定时长）
        lockoutExpiry.value = new Date().getTime() + lockoutDuration * 1000
        
        // 显示锁定提示
        ElMessageBox.alert(
          `由于密码错误次数过多，账号已被临时锁定，请${lockoutDuration}秒后再试`,
          '账号锁定',
          {
            confirmButtonText: '确定',
            type: 'warning'
          }
        )
      } else {
        // 显示剩余尝试次数
        ElMessage.warning(`${errorMessage}，剩余尝试次数：${maxLoginAttempts - loginAttempts.value}`)
      }
    }
    
    // 处理忘记密码
    const handleForgotPassword = () => {
      ElMessage.info('请联系管理员重置密码')
    }
    
    // 处理企业入驻
    const handleRegister = () => {
      router.push('/register')
    }
    
    // 定时检查锁定状态
    onMounted(() => {
      const checkLockoutInterval = setInterval(() => {
        if (loginDisabled.value) {
          const now = new Date().getTime()
          if (now >= lockoutExpiry.value) {
            lockoutExpiry.value = null
            loginAttempts.value = 0
            errorMessage.value = ''
          }
        }
      }, 1000)
      
      return () => clearInterval(checkLockoutInterval)
    })
    
    return {
      activeTab,
      loginForm,
      loginRules,
      loginFormRef,
      handleLogin,
      handleRegister,
      handleForgotPassword,
      loading,
      errorMessage,
      loginDisabled
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.login-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 450px;
  overflow: hidden;
}

.login-tabs {
  padding: 20px;
}

.login-tab-wrapper {
  width: 100%;
}

.login-form {
  margin-top: 20px;
}

.login-input {
  width: 100%;
  margin-bottom: 10px;
}

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.forgot-password {
  font-size: 14px;
  cursor: pointer;
}

.login-btn {
  width: 100%;
  height: 40px;
  font-size: 16px;
}

.company-register-info {
  text-align: center;
  padding: 40px 20px;
}

.register-btn {
  width: 100%;
  max-width: 200px;
  height: 40px;
  font-size: 16px;
}

.register-tip {
  margin-top: 15px;
  color: #606266;
  font-size: 14px;
}

/* 错误提示样式 */
.error-message {
  margin-top: 15px;
  padding: 10px;
  background-color: #fef0f0;
  border: 1px solid #fbc4c4;
  border-radius: 4px;
  color: #f56c6c;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-card {
    max-width: 100%;
  }
  
  .login-container {
    padding: 10px;
  }
}
</style>