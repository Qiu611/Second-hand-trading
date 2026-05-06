# AI客服功能使用说明

## 功能概述

本项目已集成AI客服功能，用户可以通过页面右下角的悬浮按钮与AI客服进行对话。

## 前端功能

### 悬浮按钮
- 位置：页面右下角
- 样式：紫色渐变圆形按钮，带有聊天图标
- 交互：点击打开/关闭客服对话框

### 对话框功能
- 显示AI和用户的对话历史
- 支持输入问题并发送
- 自动滚动到最新消息
- 加载状态提示
- 响应式设计

### API接口
- 端点：`POST http://localhost:8080/customerService/message`
- 请求体：
  ```json
  {
    "sessionId": "session_xxx",
    "message": "用户的问题"
  }
  ```
- 响应：
  ```json
  {
    "code": 200,
    "data": "AI的回答"
  }
  ```

## 后端配置

### 依赖要求
- Spring Boot 3.2.5
- Spring AI 1.0.0-M4
- MyBatis Spring Boot Starter 3.0.3
- MySQL Connector J

### 配置文件 (application.properties)
```properties
# Ollama配置
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=qwen2.5
```

### AI模型
当前使用Ollama的qwen2.5模型，需要在本地运行Ollama服务。

## 启动步骤

### 1. 启动Ollama服务
```bash
# 安装Ollama后，启动服务
ollama serve

# 下载模型（如果尚未下载）
ollama pull qwen2.5
```

### 2. 启动后端服务
```bash
cd backend
mvn spring-boot:run
```

### 3. 启动前端服务
```bash
cd frontend
npm run serve
```

### 4. 访问应用
打开浏览器访问：`http://localhost:8081`

## 功能特性

1. **会话管理**：每个用户会话有唯一的sessionId
2. **智能回复**：AI使用中文简体回答，控制字数在30字以内
3. **错误处理**：网络错误时显示友好的提示信息
4. **加载状态**：AI思考时显示"正在思考中..."
5. **自动滚动**：新消息自动滚动到可视区域

## 自定义配置

### 修改AI模型
在`application.properties`中修改：
```properties
spring.ai.ollama.chat.model=your-model-name
```

### 修改API端点
在前端`CustomerService.vue`中修改：
```javascript
const response = await axios.post('http://your-backend-url/customerService/message', {
  sessionId: this.sessionId,
  message: userMessage
});
```

### 修改样式
在`CustomerService.vue`的`<style scoped>`部分自定义样式。

## 注意事项

1. 确保Ollama服务正在运行
2. 确保后端服务端口8080未被占用
3. 确保前端服务端口8081未被占用
4. 如需修改端口，请同步修改前后端配置

## 故障排除

### AI客服无响应
- 检查Ollama服务是否运行
- 检查模型是否已下载
- 查看后端日志获取详细错误信息

### 前端无法连接后端
- 检查后端服务是否启动
- 检查CORS配置
- 检查API端点URL是否正确

### 对话框样式异常
- 检查浏览器兼容性
- 清除浏览器缓存
- 检查CSS是否被其他样式覆盖
