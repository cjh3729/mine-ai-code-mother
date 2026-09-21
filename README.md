# Mine AI Code Mother

> 一个基于 AI Agent 的前端页面生成与部署平台。用户通过自然语言描述需求，AI 自动生成前端页面/项目，并支持预览、对话式迭代、子路径部署与自动截图封面。

---

## 项目简介

Mine AI Code Mother 是一个“AI 代码生成器”类型的 Web 应用，核心目标是把“用户想要一个什么样的网站”变成“可直接访问的网页应用”。

- 用户输入初始提示词，后端通过 AI 自动判断最适合的生成模式。
- 用户可以在对话页中继续与 AI 沟通，实时修改和迭代生成的网站。
- 生成完成后支持将应用部署到子路径，并通过无头浏览器截图自动生成应用封面。
- 后端同时提供了两套 AI 实现方案：
  1. **LangChain4j AiService 方式**：面向主业务链路，负责对话、代码生成、工具调用和记忆管理。
  2. **LangGraph4j 工作流方式**：以图/工作流方式编排 AI 任务，支持图片收集、提示词增强、代码生成、质量检查、项目构建等节点。

---

## 核心功能

### 三种生成模式

| 模式 | 枚举值 | 说明 |
| --- | --- | --- |
| 原生 HTML 模式 | `html` | 生成单个 `index.html`，CSS/JS 内联，适合简单静态页面 |
| 原生多文件模式 | `multi_file` | 生成分离的 `index.html`、`style.css`、`script.js`，适合多文件静态页面 |
| Vue 项目模式 | `vue_project` | 生成完整 Vue 3 + Vite 工程，AI 通过文件工具创建项目文件，后端自动执行 `npm install` 与 `npm run build` |

### AI 智能路由

创建应用时，系统会调用独立的 AI 路由服务，根据用户提示词自动选择 `html`、`multi_file` 或 `vue_project`。

### 对话式生成与迭代

- 通过 SSE 流式接收 AI 生成内容。
- 支持多轮对话，AI 可结合历史上下文继续修改。
- Vue 项目模式支持工具调用过程展示（创建文件、读取目录、修改文件、删除文件等）。
- 前端预览 iframe 支持“编辑模式”，可选中页面元素并针对该元素向 AI 发起修改。

### 静态预览与下载

- 后端提供 `/api/static/**` 静态资源访问，生成目录可直接在浏览器预览。
- 支持将生成的源码目录打包为 ZIP 下载，自动过滤 `node_modules`、`dist`、`.git` 等无关文件。

### 子路径部署

- 每个应用分配唯一 `deployKey`，部署到 `http://host/{deployKey}/`。
- Vue 项目会先执行构建，再将 `dist` 目录作为部署内容。
- 部署地址可作为子路径独立访问。

### 自动截图封面

- 部署完成后异步调用 Selenium + Headless Chrome 截图。
- 截图压缩后上传腾讯云 COS，并自动更新为应用封面。

### 管理能力

- 用户：注册、登录、创建应用、对话生成、管理自己的应用、部署应用。
- 管理员：用户管理、应用管理、对话历史管理、精选应用设置。

---

## 技术栈

### 后端

| 分类 | 技术 |
| --- | --- |
| 语言 | Java 21 |
| 基础框架 | Spring Boot 3.5.16、Spring Web、Spring AOP |
| ORM | MyBatis-Flex 1.11.8、MySQL、HikariCP |
| 缓存/会话 | Redis、Spring Session、Caffeine |
| 分布式限流 | Redisson |
| AI 框架 | LangChain4j 1.3.0（AiServices、ChatModel、StreamingChatModel、TokenStream、Guardrails、Tool） |
| AI 工作流 | LangGraph4j 1.6.0-rc2（MessagesStateGraph、节点编排、并发分支） |
| 模型接入 | OpenAI 兼容协议（DeepSeek）、阿里云 DashScope、Pexels、Undraw |
| 截图 | Selenium 4.33.0、WebDriverManager |
| 对象存储 | 腾讯云 COS |
| 流式响应 | Reactor、SSE、SseEmitter |
| 工具库 | Hutool、Lombok、Knife4j |

### 前端

| 分类 | 技术 |
| --- | --- |
| 框架 | Vue 3、TypeScript |
| UI | Ant Design Vue 4 |
| 路由 | Vue Router 4 |
| 状态管理 | Pinia |
| 构建 | Vite 7 |
| HTTP | Axios |
| 其他 | Markdown-it、Highlight.js、ESLint、Prettier |

### 数据存储

- MySQL：用户、应用、对话历史。
- Redis：会话、缓存、AI Chat Memory、限流。
- 本地文件系统：生成代码目录、部署目录、临时截图。
- 腾讯云 COS：应用封面、架构图、Logo 等静态资源。

---

## 项目结构

```
mine-ai-code-mother/
├── pom.xml                                  # Maven 后端配置
├── mvnw / mvnw.cmd                          # Maven Wrapper
├── sql/
│   └── create_table.sql                     # 数据库建表脚本
├── src/
│   └── main/
│       ├── java/com/cjh/mineaicodemother/
│       │   ├── ai/                          # LangChain4j AiService 实现
│       │   │   ├── AiCodeGeneratorService.java
│       │   │   ├── AiCodeGeneratorServiceFactory.java
│       │   │   ├── AiCodeGenTypeRoutingService.java
│       │   │   ├── tools/                   # AI 文件操作工具
│       │   │   └── guardall/                # 输入安全 Guardrail 等
│       │   ├── langgraph4j/                 # LangGraph4j 工作流实现
│       │   │   ├── CodeGenWorkflow.java     # 串行工作流
│       │   │   ├── CodeGenConcurrentWorkflow.java # 并发图片收集工作流
│       │   │   ├── node/                    # 工作流节点
│       │   │   ├── node/concurrent/         # 并发图片收集节点
│       │   │   ├── state/                   # 工作流上下文
│       │   │   ├── tools/                   # 图片搜索/Logo/架构图/插画工具
│       │   │   └── controller/              # 工作流 SSE 接口
│       │   ├── core/                        # 核心生成链路
│       │   │   ├── AiCodeGeneratorFacade.java
│       │   │   ├── parser/                  # HTML/MultiFile 解析器
│       │   │   ├── saver/                   # 代码保存模板
│       │   │   ├── builder/VueProjectBuilder.java # Vue 构建
│       │   │   └── handler/                 # 流式消息处理
│       │   ├── controller/                  # App/User/ChatHistory/Static 接口
│       │   ├── service/                     # 业务服务
│       │   │   └── impl/
│       │   │       ├── ScreenshotServiceImpl.java   # 截图封面
│       │   │       ├── ProjectDownloadServiceImpl.java # ZIP 下载
│       │   │       └── ...
│       │   ├── mapper/                      # MyBatis-Flex Mapper
│       │   ├── model/                       # 实体/DTO/VO/枚举
│       │   ├── config/                      # Redis/COS/Model 等配置
│       │   ├── ratelimiter/                 # Redisson 限流
│       │   └── aop/                         # 权限拦截
│       └── resources/
│           ├── application.yml              # 应用配置
│           ├── application-local.yml        # 本地环境配置
│           └── prompt/                      # AI System Prompt
└── mine-ai-code-mother-frontend/
    ├── package.json
    ├── vite.config.ts
    └── src/
        ├── pages/
        │   ├── HomePage.vue                # 首页/创建应用
        │   ├── app/
        │   │   ├── AppChatPage.vue         # 对话生成/预览/部署
        │   │   └── AppEditPage.vue         # 应用编辑
        │   ├── admin/                      # 管理员页面
        │   └── user/                       # 登录/注册
        ├── api/                            # 接口封装
        ├── components/                     # 公共组件
        ├── stores/                         # Pinia 状态
        ├── router/                         # 路由
        └── utils/                          # 工具函数
```

---

## 架构图

### 总体架构

```mermaid
flowchart TB
    subgraph Frontend["前端管理平台 (Vue3 + Ant Design Vue)"]
        UI["首页/应用对话/实时预览/管理后台"]
    end

    subgraph Backend["Spring Boot 后端 (Java 21)"]
        CTRL["Controller 层<br/>App / User / ChatHistory / Static / Workflow"]
        SVC["Service 层<br/>AppService / ChatHistoryService / ScreenshotService"]
        AI1["LangChain4j AiService 链路<br/>对话 + 代码生成 + 工具调用"]
        AI2["LangGraph4j Workflow 链路<br/>图片收集 + 路由 + 生成 + 质检 + 构建"]
        CORE["核心模块<br/>CodeParser / CodeFileSaver / VueProjectBuilder"]
        DEPLOY["部署模块<br/>子路径部署 + 静态资源服务"]
        SHOT["截图模块<br/>Selenium + Headless Chrome"]
    end

    subgraph Storage["存储与中间件"]
        MYSQL[("MySQL<br/>用户/应用/对话历史")]
        REDIS[("Redis<br/>Session/缓存/AI记忆/限流")]
        FS[("本地文件系统<br/>tmp/code_output、tmp/code_deploy")]
        COS[("腾讯云 COS<br/>封面/架构图/Logo")]
    end

    subgraph External["外部 AI / 素材服务"]
        LLM["DeepSeek / DashScope 等 LLM"]
        IMGAPI["Pexels / Undraw / DashScope 绘图"]
    end

    UI -->|HTTP / SSE| CTRL
    CTRL --> SVC
    SVC --> AI1
    SVC --> AI2
    AI1 --> LLM
    AI2 --> LLM
    AI1 --> CORE
    AI2 --> CORE
    CORE --> FS
    AI2 --> IMGAPI
    SVC --> MYSQL
    SVC --> REDIS
    AI1 --> REDIS
    SVC --> DEPLOY
    DEPLOY --> FS
    DEPLOY --> SHOT
    SHOT --> COS
    SVC --> COS
```

### LangChain4j AiService 主链路

```mermaid
flowchart LR
    U["用户消息"] --> SSE["SSE 接口<br/>GET /api/app/chat/gen/code"]
    SSE --> AIS["AiCodeGeneratorService<br/>(LangChain4j AiServices)"]
    AIS --> MEM["Redis Chat Memory<br/>按 appId 隔离"]
    AIS --> TOOL["AI Tools<br/>writeFile/readFile/modifyFile/deleteFile/readDir"]
    AIS --> STREAM["Flux / TokenStream 流式输出"]
    STREAM --> PARSER["CodeParser<br/>HTML / MultiFile"]
    PARSER --> SAVER["CodeFileSaver<br/>Html / MultiFile"]
    SAVER --> FILES[("生成目录<br/>tmp/code_output")]
    FILES --> PREVIEW["静态预览<br/>/api/static/**"]
    FILES --> BUILD["VueProjectBuilder<br/>npm install + npm run build"]
    BUILD --> DEPLOY["子路径部署<br/>tmp/code_deploy/{deployKey}"]
    DEPLOY --> SHOT["Selenium 截图"]
    SHOT --> COS[("COS 封面")]
```

### LangGraph4j 工作流

```mermaid
flowchart LR
    START([开始]) --> IMG["ImageCollectorNode / ImagePlanNode<br/>收集图片素材"]
    IMG --> PE["PromptEnhancerNode<br/>增强提示词"]
    PE --> ROUTER["RouterNode<br/>AI 选择生成模式"]
    ROUTER --> CG["CodeGeneratorNode<br/>调用核心代码生成链路"]
    CG --> QC["CodeQualityCheckNode<br/>AI 代码质量检查"]
    QC -->|质检失败| CG
    QC -->|HTML/MultiFile 跳过构建| END([结束])
    QC -->|Vue 项目| PB["ProjectBuilderNode<br/>构建 Vue 项目"]
    PB --> END

    subgraph CONCURRENT["并发版本 CodeGenConcurrentWorkflow"]
        IP["ImagePlanNode"] --> CC["ContentImageCollectorNode"]
        IP --> IC["IllustrationCollectorNode"]
        IP --> DC["DiagramCollectorNode"]
        IP --> LC["LogoCollectorNode"]
        CC --> AG["ImageAggregatorNode"]
        IC --> AG
        DC --> AG
        LC --> AG
        AG --> PE2["PromptEnhancerNode（复用增强逻辑）"]
        PE2 --> R2["RouterNode → 后续同串行流程"]
    end
```

---

## 两种 AI 实现说明

### 1. LangChain4j AiService 方式（主业务链路）

- 通过 `AiServices.builder(AiCodeGeneratorService.class)` 创建 AI 服务。
- 为每个 `appId` 创建独立 `MessageWindowChatMemory`，并使用 Redis 存储，实现多轮对话记忆。
- HTML / MultiFile 模式使用普通流式模型；Vue 项目模式使用推理模型，并注入文件操作工具，让 AI 像“工程师”一样创建完整工程。
- 支持输入 Guardrail（PromptSafetyInputGuardrail）防止不安全提示。
- 前端通过 SSE 实时接收文本和工具调用信息。

### 2. LangGraph4j 工作流方式（工作流编排/演示链路）

- 使用 `MessagesStateGraph` 构建可执行图。
- 提供串行工作流 `CodeGenWorkflow` 和并发工作流 `CodeGenConcurrentWorkflow`。
- 工作流节点：
  - 图片计划/收集：内容图、插画、架构图、Logo。
  - 提示词增强：将收集到的图片素材注入提示词。
  - 智能路由：选择 HTML / MultiFile / Vue 项目。
  - 代码生成：复用 `AiCodeGeneratorFacade` 完成真实代码生成与保存。
  - 代码质检：AI 检查代码合法性，失败则回到生成节点修复。
  - 项目构建：Vue 项目执行构建。
- 提供 `/api/workflow/execute`、`/execute-flux`、`/execute-sse` 接口。

---

## 快速开始

> 以下为本地开发环境参考步骤，请根据实际环境调整配置。

### 环境依赖

- JDK 21
- Maven（或使用项目自带 `mvnw`）
- Node.js 18+ / npm
- MySQL
- Redis
- Chrome（用于截图）
- Mermaid CLI（可选，用于架构图生成工具）

### 1. 初始化数据库

```sql
-- 创建数据库
CREATE DATABASE mine_ai_code_mother DEFAULT CHARACTER SET utf8mb4;
USE mine_ai_code_mother;
-- 执行建表脚本
source sql/create_table.sql;
```

### 2. 启动后端

1. 修改 `src/main/resources/application-local.yml` 中的 MySQL、Redis、AI 模型、COS 等配置。
2. 启动 Spring Boot：

```bash
./mvnw spring-boot:run
# Windows: mvnw.cmd spring-boot:run
```

后端默认端口：`8124`，接口前缀：`/api`，API 文档可查看 Knife4j。

### 3. 启动前端

```bash
cd mine-ai-code-mother-frontend
npm install
npm run dev
```

前端默认由 Vite 启动，可在 `.env.development` / `.env.production` 中配置后端地址与部署域名。

---

## 注意事项

- 生成目录和部署目录默认位于项目下的 `tmp/code_output` 和 `tmp/code_deploy`，可根据实际部署环境调整。
- Vue 项目生成依赖 AI 工具调用与本地 `npm` 环境，请确保后端运行环境可执行 `npm install` 和 `npm run build`。
- 截图功能依赖本机 Chrome 浏览器，Docker/CI 环境需要额外安装 Chrome 及依赖。

