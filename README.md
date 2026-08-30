# ✈️ 航空公司航班查询系统 — Full Stack Edition

一个基于 **Spring Boot 3 + Vue 3** 的全栈航班管理系统，集成 **AI Agent** 自然语言交互能力。

---

## 📸 功能概览

| 功能模块 | 说明 |
|----------|------|
| 📊 **数据工作台** | KPI 统计卡片 + ECharts 图表 (环形图、柱状图、仪表盘) |
| 🛫 **航班管理** | 航班 CRUD + 模糊搜索 + 分页排序 |
| 🤖 **AI 航班助手** | 自然语言查询/分析/管理航班，基于 LLM Function Calling |
| 🎨 **专业后台布局** | 可折叠侧边栏 + 面包屑导航 + 响应式设计 |

---

## 🏗️ 技术架构

```
┌─────────────────────────────────────────┐
│               Frontend                  │
│    Vue 3 + Element Plus + ECharts      │
│    Pinia + Vue Router + Vite           │
│    Port: 5173                          │
└──────────────┬──────────────────────────┘
               │ REST API / SSE
┌──────────────▼──────────────────────────┐
│               Backend                   │
│    Spring Boot 3.2 + JPA + H2/MySQL    │
│    ApiResponse + GlobalException       │
│    Port: 8080                          │
└──────────────┬──────────────────────────┘
               │ Tool Calling
┌──────────────▼──────────────────────────┐
│            AI Agent                     │
│    DeepSeek / OpenAI / Ollama          │
│    ReAct Loop + 6 Flight Tools         │
└─────────────────────────────────────────┘
```

### 技术栈

| 层 | 技术 |
|----|------|
| **后端框架** | Spring Boot 3.2.5 |
| **ORM** | Spring Data JPA + Hibernate |
| **数据库** | H2 (开发) / MySQL (生产) |
| **前端框架** | Vue 3.4 (Composition API + `<script setup>`) |
| **UI 组件** | Element Plus 2.7 |
| **图表** | ECharts 5 |
| **状态管理** | Pinia |
| **构建工具** | Vite 5 (前端) / Maven (后端) |
| **AI Agent** | DeepSeek V4 (兼容 OpenAI/Anthropic/Ollama) |

---

## 📁 项目结构

```
oop/
├── backend/                              # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/flightsystem/
│       ├── FlightApplication.java        # 启动入口
│       ├── common/
│       │   ├── ApiResponse.java          # 统一响应 {code,message,data,timestamp}
│       │   └── GlobalExceptionHandler.java # @ControllerAdvice 全局异常处理
│       ├── config/
│       │   └── CorsConfig.java           # 跨域配置
│       ├── exception/
│       │   ├── BusinessException.java    # 业务异常 (400)
│       │   └── ResourceNotFoundException.java # 资源不存在 (404)
│       ├── model/
│       │   └── Flight.java               # JPA 实体
│       ├── repository/
│       │   └── FlightRepository.java     # Spring Data JPA
│       ├── service/
│       │   └── FlightService.java        # 业务逻辑 + 验证
│       ├── controller/
│       │   └── FlightController.java     # 航班 REST API
│       └── agent/
│           ├── FlightAgentService.java   # AI Agent (ReAct + Tool Calling)
│           └── FlightAgentController.java # 聊天/SSE 端点
│
├── frontend/                             # Vue 3 前端
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js                       # 入口 (Vue + Pinia + Element Plus)
│       ├── App.vue                       # 根组件
│       ├── api/
│       │   ├── client.js                 # 统一 HTTP 客户端 (axios 封装)
│       │   ├── flight.js                 # 航班 API
│       │   └── agent.js                  # AI Agent API
│       ├── stores/
│       │   └── flightStore.js            # Pinia 航班状态管理
│       ├── composables/
│       │   ├── useAgent.js               # AI 聊天逻辑
│       │   └── useChart.js               # ECharts 生命周期
│       ├── config/
│       │   └── index.js                  # 全局常量
│       ├── router/
│       │   └── index.js                  # 路由 (/dashboard, /flights)
│       ├── layout/
│       │   ├── MainLayout.vue            # 主布局 (侧边栏+顶栏+内容)
│       │   ├── Sidebar.vue               # 可折叠侧边栏
│       │   └── Header.vue                # 面包屑+连接状态
│       ├── views/
│       │   ├── Dashboard.vue             # 数据工作台
│       │   └── FlightManage.vue          # 航班管理 CRUD
│       └── components/
│           ├── AIChat.vue                # AI 聊天面板 (滑入)
│           ├── AIChatMessage.vue          # 聊天消息气泡
│           ├── FlightDialog.vue           # 添加/编辑对话框
│           ├── SearchBar.vue              # 搜索栏
│           └── StatCard.vue               # KPI 统计卡片
│
└── src/                                  # [Legacy] 原 Swing 桌面版
```

---

## 🚀 快速启动

### 环境要求

| 工具 | 版本 |
|------|------|
| JDK | 17+ |
| Node.js | 18+ |
| Maven | 3.8+ (或使用 IntelliJ IDEA 内置) |

### 1. 启动后端

```bash
cd backend

# 开发环境 (H2 内嵌数据库，无需安装)
# 使用 IntelliJ IDEA 直接运行 FlightApplication.java
# 或命令行:
mvn spring-boot:run

# 生产环境 (MySQL)
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

后端启动后:
- API: http://localhost:8080
- H2 控制台: http://localhost:8080/h2-console
- 自动加载 8 条示例航班数据

### 2. 启动前端

```bash
cd frontend
npm install        # 首次运行
npm run dev        # 开发服务器
```

前端启动后: http://localhost:5173

### 3. 配置 AI Agent

> ⚠️ **安全提示**: API Key 属于敏感信息，请勿提交到 Git。本项目通过 gitignore 的密钥文件加载，默认不包含任何真实密钥。

创建密钥文件 `backend/src/main/resources/application-secret.properties`（已被 `.gitignore` 忽略）：

```properties
# DeepSeek (国产)
ai.openai.api-key=sk-your-key
```

或通过环境变量（Spring 松绑定自动映射）:

```bash
export AI_OPENAI_API_KEY=sk-your-key
```

修改 `backend/src/main/resources/application.properties` 中的模型与地址:

```properties
# DeepSeek (默认已配置)
ai.openai.base-url=https://api.deepseek.com/v1
ai.openai.model=deepseek-v4-flash

# OpenAI
# ai.openai.base-url=https://api.openai.com/v1
# ai.openai.model=gpt-4o-mini

# 本地 Ollama (免费)
# ai.openai.base-url=http://localhost:11434/v1
# ai.openai.model=qwen2.5:7b
```

---

## 📡 REST API

### 航班管理

| 方法 | URL | 说明 |
|------|-----|------|
| `GET` | `/api/flights` | 获取所有航班 |
| `GET` | `/api/flights/{id}` | 获取单个航班 |
| `GET` | `/api/flights/search?keyword=xx` | 模糊搜索 |
| `POST` | `/api/flights` | 添加航班 |
| `PUT` | `/api/flights/{id}` | 修改航班 |
| `DELETE` | `/api/flights/{id}` | 删除航班 |

所有响应统一格式:

```json
{
  "code": 200,
  "message": "success",
  "data": { ... },
  "timestamp": "2026-08-06T00:00:00"
}
```

### AI Agent

| 方法 | URL | 说明 |
|------|-----|------|
| `POST` | `/api/agent/chat` | 同步聊天 |
| `POST` | `/api/agent/chat/stream` | SSE 流式聊天 |
| `GET` | `/api/agent/tools` | 获取可用工具列表 |

---

## 🤖 AI Agent 能力

AI 助手可调用 6 个工具完成自然语言任务:

| 工具 | 触发示例 |
|------|---------|
| `getAllFlights` | "查看所有航班" |
| `searchFlights` | "查找从北京出发的航班" |
| `getStatistics` | "分析当前航班数据" |
| `addFlight` | "帮我添加一个明天的航班" |
| `updateFlight` | "修改 CA1234 的票价" |
| `deleteFlight` | "删除 ID 为 3 的航班" |

Agent 架构: **ReAct Loop** — LLM 推理 → 工具调用 → 结果反馈 → 最终回复，最多 5 轮迭代。

---

## 🎨 特性亮点

- 📊 **数据可视化** — ECharts 环形图、柱状图、仪表盘、时长分布
- 🧩 **Pinia 状态管理** — 航班数据集中管理，跨路由共享
- 🎯 **统一异常处理** — `@ControllerAdvice` + `ApiResponse<T>` 全局规范
- 🌍 **多环境配置** — `application-dev.yml` / `application-prod.yml` 环境分离
- 📱 **响应式设计** — 适配桌面/平板/移动端
- ⌨️ **快捷键** — `Ctrl+K` 打开 AI 助手
- 🔄 **路由懒加载** — Dashboard/FlightManage 按需加载
- 💬 **SSE 流式** — AI 回复逐字打字效果

---

## 🔧 生产部署

```bash
# 后端打包
cd backend
mvn clean package -DskipTests
java -jar target/flight-system-backend-1.0.0.jar --spring.profiles.active=prod

# 前端打包
cd frontend
npm run build
# 将 dist/ 部署到 Nginx 或后端的 static 目录
```

---

## 📄 License

MIT
