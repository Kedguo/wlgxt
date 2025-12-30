<template>
  <div class="personal-center-container">
    <el-card class="personal-card">
      <template #header>
        <div class="card-header">
          <span>个人中心</span>
        </div>
      </template>
      <div class="content-wrapper">
        <el-tabs v-model="activeTab" type="border-card">
          <el-tab-pane label="基本信息">
            <!-- 基本信息内容 -->
            <div class="info-item">
              <span class="info-label">用户名：</span>
              <span class="info-value">{{ userInfo.name || '管理员' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">手机号：</span>
              <span class="info-value">{{ userInfo.phone || '19076168670' }}</span>
            </div>
          </el-tab-pane>
          <el-tab-pane label="密码设置">
            <!-- 密码设置表单 -->
            <div class="password-form-wrapper">
              <el-form
                ref="passwordFormRef"
                :model="passwordForm"
                :rules="passwordRules"
                label-width="120px"
                class="password-form"
              >
                <el-form-item label="*新密码：" prop="newPassword">
                  <el-input
                    v-model="passwordForm.newPassword"
                    type="password"
                    placeholder="请输入新密码"
                    show-password
                    class="full-width-input"
                    @input="checkPasswordStrength"
                  />
                  <!-- 密码强度指示器 -->
                  <div v-if="passwordForm.newPassword" class="password-strength">
                    <div class="strength-bar">
                      <div 
                        class="strength-indicator" 
                        :class="['strength-' + passwordStrength]"
                        :style="{ width: passwordStrengthWidth }"
                      ></div>
                    </div>
                    <div class="strength-text">{{ passwordStrengthText }}</div>
                  </div>
                  <div class="form-tip">密码长度6-20位，必须包含字母和数字</div>
                </el-form-item>
                <el-form-item label="*确认新密码：" prop="confirmPassword">
                  <el-input
                    v-model="passwordForm.confirmPassword"
                    type="password"
                    placeholder="请确认新密码"
                    show-password
                    class="full-width-input"
                  />
                </el-form-item>
                <el-form-item label="*手机号：" prop="phone">
                  <div class="phone-input-wrapper">
                    <el-input
                      v-model="passwordForm.phone"
                      placeholder="请输入手机号"
                      disabled
                      class="phone-input"
                    />
                    <el-button
                      type="primary"
                      @click="handleSendCode"
                      :disabled="countdown > 0"
                      class="code-button"
                    >
                      {{ countdown > 0 ? `${countdown}秒后重新获取` : '获取验证码' }}
                    </el-button>
                  </div>
                </el-form-item>
                <el-form-item label="*验证码：" prop="verificationCode">
                  <el-input
                    v-model="passwordForm.verificationCode"
                    placeholder="请输入验证码"
                    class="full-width-input"
                  />
                </el-form-item>
                <el-form-item>
                  <div class="form-actions">
                    <el-button type="primary" @click="handleSubmit" class="submit-button">提交</el-button>
                    <el-button @click="handleReset" class="reset-button">重置</el-button>
                  </div>
                </el-form-item>
              </el-form>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

export default {
  name: 'PersonalCenter',
  setup() {
    const activeTab = ref('1')
    const countdown = ref(0)
    const timer = ref(null)
    const passwordFormRef = ref(null)

    // 用户基本信息
    const userInfo = reactive({
      name: '管理员',
      phone: '19076168670'
    })

    // 密码表单数据
    const passwordForm = reactive({
      newPassword: '',
      confirmPassword: '',
      phone: '19076168670',
      verificationCode: ''
    })
    
    // 密码强度相关
    const passwordStrength = ref('')
    const passwordStrengthText = ref('')
    const passwordStrengthWidth = ref('0%')

    // 密码验证规则
    const passwordRules = {
      newPassword: [
        { required: true, message: '请输入新密码', trigger: ['blur', 'input'] },
        { min: 6, max: 20, message: '密码长度应在6-20位之间', trigger: ['blur', 'input'] },
        {
          pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/,
          message: '密码必须包含字母和数字',
          trigger: ['blur', 'input']
        }
      ],
      confirmPassword: [
        { required: true, message: '请确认新密码', trigger: ['blur', 'input'] },
        {
          validator: (rule, value, callback) => {
            if (value && value !== passwordForm.newPassword) {
              callback(new Error('两次输入的密码不一致'))
            } else {
              callback()
            }
          },
          trigger: ['blur', 'input']
        }
      ],
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { 
          pattern: /^1[3-9]\d{9}$/, 
          message: '请输入正确的手机号格式', 
          trigger: 'blur' 
        }
      ],
      verificationCode: [
        { required: true, message: '请输入验证码', trigger: ['blur', 'input'] },
        { 
          pattern: /^\d{6}$/, 
          message: '验证码为6位数字', 
          trigger: ['blur', 'input'] 
        }
      ]
    }

    // 检查密码强度
    const checkPasswordStrength = () => {
      const password = passwordForm.newPassword
      if (!password) {
        passwordStrength.value = ''
        passwordStrengthText.value = ''
        passwordStrengthWidth.value = '0%'
        return
      }
      
      // 密码强度评分逻辑
      let score = 0
      
      // 长度评分
      if (password.length >= 10) score += 25
      else if (password.length >= 6) score += 10
      
      // 包含小写字母
      if (/[a-z]/.test(password)) score += 25
      
      // 包含大写字母
      if (/[A-Z]/.test(password)) score += 25
      
      // 包含数字
      if (/\d/.test(password)) score += 25
      
      // 包含特殊字符
      if (/[!@#$%^&*(),.?":{}|<>]/.test(password)) score += 25
      
      // 设置强度显示
      if (score < 30) {
        passwordStrength.value = 'weak'
        passwordStrengthText.value = '弱密码'
        passwordStrengthWidth.value = '33%'
      } else if (score < 60) {
        passwordStrength.value = 'medium'
        passwordStrengthText.value = '中密码'
        passwordStrengthWidth.value = '66%'
      } else {
        passwordStrength.value = 'strong'
        passwordStrengthText.value = '强密码'
        passwordStrengthWidth.value = '100%'
      }
    }

    // 处理发送验证码
    const handleSendCode = () => {
      // 验证手机号
      const phoneValid = /^1[3-9]\d{9}$/.test(passwordForm.phone)
      if (!phoneValid) {
        ElMessage.error('请输入正确的手机号格式')
        return
      }

      // 发送验证码的API调用
      // 这里应该是实际的API调用，现在使用模拟数据
      console.log('发送验证码到手机号:', passwordForm.phone)
      
      // 启动倒计时
      countdown.value = 60
      timer.value = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(timer.value)
        }
      }, 1000)

      ElMessage.success('验证码已发送到您的手机')
    }

    // 处理重置密码
    const handleSubmit = () => {
      passwordFormRef.value.validate((valid) => {
        if (valid) {
          // 提交重置密码的API调用
          // 这里应该是实际的API调用，现在使用模拟数据
          console.log('提交重置密码请求:', passwordForm)
          
          // 模拟API请求延迟
          setTimeout(() => {
            ElMessage.success('密码重置成功，请使用新密码登录')
            handleReset()
          }, 500)
        } else {
          ElMessage.error('请检查表单填写是否正确')
          return false
        }
      })
    }

    // 重置表单
    const handleReset = () => {
      passwordFormRef.value.resetFields()
      passwordForm.phone = userInfo.phone
      // 重置密码强度状态
      passwordStrength.value = ''
      passwordStrengthText.value = ''
      passwordStrengthWidth.value = '0%'
    }

    // 组件挂载时初始化数据
    onMounted(() => {
      // 这里可以从API获取用户信息
      console.log('个人中心组件已挂载')
    })

    return {
      activeTab,
      countdown,
      userInfo,
      passwordForm,
      passwordRules,
      passwordFormRef,
      passwordStrength,
      passwordStrengthText,
      passwordStrengthWidth,
      handleSendCode,
      handleSubmit,
      handleReset,
      checkPasswordStrength
    }
  }
}
</script>

<style scoped>
.personal-center-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.personal-card {
  width: 100%;
  max-width: 800px;
  margin: 0 auto;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
}

.content-wrapper {
  padding: 20px 0;
}

.info-item {
  display: flex;
  margin-bottom: 20px;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  font-weight: 500;
  width: 100px;
  color: #606266;
  font-size: 14px;
}

.info-value {
  color: #303133;
  font-size: 14px;
}

.password-form-wrapper {
  padding: 10px 0;
}

.password-form {
  margin-top: 0;
  width: 100%;
}

.full-width-input {
  width: 100%;
  max-width: 400px;
  height: 40px;
}

.phone-input-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  max-width: 400px;
}

.phone-input {
  flex: 1;
  height: 40px;
}

.code-button {
  min-width: 120px;
  height: 40px;
  padding: 0 15px;
  white-space: nowrap;
}

.form-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 5px;
  line-height: 1.5;
}

/* 密码强度指示器样式 */
.password-strength {
  margin-top: 8px;
}

.strength-bar {
  height: 4px;
  background-color: #e0e0e0;
  border-radius: 2px;
  overflow: hidden;
  margin-bottom: 4px;
}

.strength-indicator {
  height: 100%;
  transition: width 0.3s ease;
  border-radius: 2px;
}

.strength-indicator.strength-weak {
  background-color: #f56c6c;
}

.strength-indicator.strength-medium {
  background-color: #e6a23c;
}

.strength-indicator.strength-strong {
  background-color: #67c23a;
}

.strength-text {
  font-size: 12px;
  height: 16px;
  line-height: 16px;
}

.strength-text:empty {
  display: none;
}

.form-actions {
  margin-top: 30px;
  display: flex;
  justify-content: flex-start;
  gap: 15px;
}

.submit-button {
  min-width: 100px;
  height: 40px;
  border-radius: 20px;
}

.reset-button {
  min-width: 100px;
  height: 40px;
  border-radius: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .personal-center-container {
    padding: 10px;
  }
  
  .full-width-input,
  .phone-input-wrapper {
    max-width: none;
  }
  
  .phone-input-wrapper {
    flex-direction: column;
    align-items: stretch;
  }
  
  .phone-input {
    width: 100%;
    margin-bottom: 10px;
  }
  
  .code-button {
    width: 100%;
  }
}
</style>
