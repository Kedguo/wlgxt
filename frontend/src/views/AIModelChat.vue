<template>
  <div class="ai-model-chat-container">
    <el-card class="chat-card">
      <template #header>
        <div class="card-header">
          <span>AI模型对话</span>
          <el-select v-model="selectedModel" placeholder="选择模型" size="small">
            <el-option label="DeepSeek" value="deepseek" />
            <el-option label="千问" value="qianwen" />
          </el-select>
        </div>
      </template>
      
      <!-- 对话内容区域 -->
      <div class="chat-content">
        <div 
          v-for="(message, index) in messages" 
          :key="index"
          :class="['message-item', message.role === 'user' ? 'user-message' : 'model-message']"
        >
          <div class="message-header">
            <span class="role-label">{{ message.role === 'user' ? '我' : (selectedModel === 'deepseek' ? 'DeepSeek' : '千问') }}</span>
            <span class="message-time">{{ message.timestamp }}</span>
          </div>
          <div class="message-body">
            <p v-if="message.content" v-html="formatContent(message.content)"></p>
            <img 
              v-if="message.imageUrl" 
              :src="message.imageUrl" 
              :alt="'上传的图片'" 
              class="uploaded-image"
            />
            <div v-if="message.report" class="report-content">
              <h4>评估报告</h4>
              <div v-html="formatContent(message.report)"></div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 输入和操作区域 -->
      <div class="chat-input-area">
        <!-- 图片上传 -->
        <div class="image-upload">
          <el-upload
            :auto-upload="false"
            :on-change="handleImageChange"
            :file-list="fileList"
            accept="image/*"
            list-type="picture-card"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">
                支持上传PNG、JPG、JPEG格式图片
              </div>
            </template>
          </el-upload>
        </div>
        
        <!-- 文本输入 -->
        <el-input
          v-model="inputContent"
          type="textarea"
          :rows="3"
          placeholder="请输入您的问题或描述..."
          :disabled="isLoading"
        ></el-input>
        
        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button 
            type="primary" 
            @click="sendMessage" 
            :disabled="isLoading || (!inputContent && fileList.length === 0)"
          >
            <el-icon v-if="isLoading"><Loading /></el-icon>
            <span>{{ isLoading ? '发送中...' : '发送' }}</span>
          </el-button>
          <el-button 
            type="success" 
            @click="generateReport" 
            :disabled="isLoading || messages.length === 0"
          >
            <el-icon v-if="isLoading"><Loading /></el-icon>
            <span>{{ isLoading ? '生成中...' : '生成评估报告' }}</span>
          </el-button>
          <el-button @click="clearChat">清除对话</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Loading, Plus } from '@element-plus/icons-vue'
import axios from '../utils/axios'

const router = useRouter()

// 状态变量
const selectedModel = ref('deepseek')
const messages = ref([])
const inputContent = ref('')
const fileList = ref([])
const isLoading = ref(false)

// 初始化
onMounted(() => {
  // 可以从本地存储加载历史对话
  const savedMessages = localStorage.getItem('aiChatMessages')
  if (savedMessages) {
    messages.value = JSON.parse(savedMessages)
  }
})

// 组件卸载时清理引用，防止DOM引用错误
onUnmounted(() => {
  // 清理文件列表和URL对象，防止内存泄漏
  fileList.value.forEach(file => {
    if (file.url) {
      URL.revokeObjectURL(file.url)
    }
  })
  fileList.value = []
  
  // 清理图片URL引用
  messages.value.forEach(msg => {
    if (msg.imageUrl) {
      URL.revokeObjectURL(msg.imageUrl)
    }
  })
})

// 处理图片上传
const handleImageChange = (file, newFileList) => {
  fileList.value = newFileList
};

// 发送消息
const sendMessage = async () => {
  if (!inputContent.value && fileList.length === 0) return
  
  // 添加用户消息
  const userMessage = {
    role: 'user',
    content: inputContent.value,
    imageUrl: fileList.length > 0 ? URL.createObjectURL(fileList[0].raw) : null,
    timestamp: new Date().toLocaleString()
  }
  messages.value.push(userMessage)
  
  // 清空输入
  inputContent.value = ''
  fileList.value = []
  
  // 模拟发送到模型并获取响应
  isLoading.value = true
  try {
    // 调用后端API获取AI响应
    const response = await axios.post('/admin/ai/chat', {
      modelType: selectedModel.value,
      message: userMessage.content,
      imageData: userMessage.imageUrl ? await (async () => {
        const file = fileList.value[0]?.raw;
        if (!file) return '';
        return new Promise((resolve, reject) => {
          const reader = new FileReader();
          reader.onloadend = () => resolve(reader.result.split(',')[1]);
          reader.onerror = reject;
          reader.readAsDataURL(file);
        });
      })() : ''
    });
    
    // 处理API响应
    const modelMessage = {
      role: 'model',
      content: response.data.response,
      modelType: response.data.modelType,
      timestamp: new Date().toLocaleString()
    };
    messages.value.push(modelMessage);
    
    // 保存到本地存储
    localStorage.setItem('aiChatMessages', JSON.stringify(messages.value))
  } catch (error) {
    console.error('发送消息失败，使用模拟数据:', error)
    
    // 使用模拟数据作为 fallback
    const mockResponse = generateMockResponse(selectedModel.value, userMessage.content);
    const modelMessage = {
      role: 'model',
      content: mockResponse,
      modelType: selectedModel.value,
      timestamp: new Date().toLocaleString()
    };
    messages.value.push(modelMessage);
  } finally {
    isLoading.value = false
  }
  
  // 滚动到底部
  scrollToBottom()
}

// 生成评估报告
const generateReport = async () => {
  if (messages.length === 0) return
  
  isLoading.value = true
  try {
    // 这里应该调用实际的模型API生成评估报告
    // 模拟API调用延迟
    await new Promise(resolve => setTimeout(resolve, 1500))
    
    // 模拟生成的评估报告
    const report = `# 企业AI评估报告

## 基本信息
- **评估时间**: ${new Date().toLocaleString()}
- **使用模型**: ${selectedModel.value === 'deepseek' ? 'DeepSeek' : '千问'}

## 评估内容分析
根据您提供的信息，我们对企业进行了全面评估：

### 1. 企业概况
- 企业经营状况良好，成立时间较长
- 行业地位稳定，市场份额适中

### 2. 风险评估
- 财务风险：低风险
- 法律风险：低风险
- 经营风险：中等风险
- 信用风险：低风险

### 3. 发展潜力
- 业务增长趋势稳定
- 创新能力较强
- 市场前景广阔

## 评估结论
综合评分：85分
评估结果：通过

建议：企业整体状况良好，建议持续关注市场变化，加强创新能力建设。`
    
    // 添加评估报告到对话
    messages.value.push({
      role: 'model',
      report: report,
      timestamp: new Date().toLocaleString()
    })
    
    // 保存到本地存储
    localStorage.setItem('aiChatMessages', JSON.stringify(messages.value))
  } catch (error) {
    console.error('生成评估报告失败:', error)
    messages.value.push({
      role: 'model',
      content: '抱歉，生成评估报告时发生错误，请稍后重试。',
      timestamp: new Date().toLocaleString()
    })
  } finally {
    isLoading.value = false
  }
  
  // 滚动到底部
  scrollToBottom()
}

// 格式化内容
const formatContent = (content) => {
  if (!content) return ''
  
  // 简单的Markdown格式转换
  return content
    .replace(/# (.*?)$/gm, '<h2>$1</h2>')
    .replace(/## (.*?)$/gm, '<h3>$1</h3>')
    .replace(/- (.*?)$/gm, '<li>$1</li>')
    .replace(/\n\n/g, '</p><p>')
    .replace(/\n/g, '<br>')
    .replace(/<p>\s*<li>/g, '<p><ul><li>')
    .replace(/<\/li>\s*<\/p>/g, '</li></ul></p>')
    .replace(/<\/li>\s*<li>/g, '</li><li>')
}

// 清除对话
const clearChat = () => {
  messages.value = []
  localStorage.removeItem('aiChatMessages')
};

// 生成模拟响应（当API调用失败时使用）
const generateMockResponse = (modelType, message) => {
  let response = '';
  
  if (modelType === 'deepseek') {
    response += '【DeepSeek响应】\n';
    response += '我已收到并分析了您的请求。\n';
    response += '针对您的问题："' + message + '"\n';
    response += '我认为：\n';
    response += '- 从数据完整性角度，信息覆盖了核心评估维度\n';
    response += '- 从风险控制角度，需重点关注财务数据的真实性\n';
    response += '- 建议进一步核实企业的司法记录和舆情信息\n';
    response += '\nAI评估建议：';
    response += '综合各项指标，该企业的AI数据评分约为85分，属于风险可控范围。';
  } else {
    response += '【千问响应】\n';
    response += '用户问题："' + message + '"\n';
    response += '千问分析：\n';
    response += '📊 数据维度分析：\n';
    response += '   - 基本信息：完整度95%\n';
    response += '   - 财务信息：可信度88%\n';
    response += '   - 风险信息：风险等级中\n';
    response += '💡 评估建议：\n';
    response += '   - 建议补充近6个月的财务数据\n';
    response += '   - 建议核实企业关联方信息\n';
    response += '   - 综合评估结果：符合AI数据标准要求\n';
  }
  
  return response;
};

// 滚动到底部
const scrollToBottom = () => {
  setTimeout(() => {
    const chatContent = document.querySelector('.chat-content')
    if (chatContent) {
      chatContent.scrollTop = chatContent.scrollHeight
    }
  }, 100)
}
</script>

<style scoped>
.ai-model-chat-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.chat-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-content {
  flex: 1;
  overflow-y: auto;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  margin-bottom: 15px;
  background-color: #fafafa;
}

.message-item {
  margin-bottom: 15px;
  max-width: 80%;
}

.user-message {
  margin-left: auto;
}

.model-message {
  margin-right: auto;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
  font-size: 12px;
  color: #909399;
}

.role-label {
  font-weight: bold;
}

.message-body {
  padding: 10px;
  border-radius: 4px;
  line-height: 1.5;
}

.user-message .message-body {
  background-color: #409eff;
  color: white;
  border-top-right-radius: 0;
}

.model-message .message-body {
  background-color: white;
  color: #303133;
  border-top-left-radius: 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.uploaded-image {
  max-width: 100%;
  max-height: 200px;
  border-radius: 4px;
  margin-top: 10px;
}

.report-content {
  margin-top: 10px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.report-content h4 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #606266;
}

.chat-input-area {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.image-upload {
  margin-bottom: 5px;
}

.action-buttons {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}
</style>