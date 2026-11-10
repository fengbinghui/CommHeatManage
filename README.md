<div align="center">

# 社区健康管理系统 · CommHeatManage

社区健康档案 · 健康报告 · 健康通知 · 数据归档 · 统计分析

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.4-green)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F)
![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.4-1E90FF)
![Vue](https://img.shields.io/badge/Vue-3-42b883)
![Element Plus](https://img.shields.io/badge/Element%20Plus-2.3-409EFF)
![ECharts](https://img.shields.io/badge/ECharts-5.4-AA344D)

**前后端分离的社区健康管理系统** —— 面向社区/基层医疗场景，覆盖居民健康档案、健康报告、健康通知、数据归档与统计分析，配套完整的认证、权限与文件上传能力。

</div>

---

## 一、功能一览

| 模块 | 能力 |
| --- | --- |
| 居民档案 | 居民基础信息与健康档案的新增、编辑、详情、检索；按角色控制可见范围 |
| 健康报告 | 健康报告录入、查询与展示 |
| 健康通知 | 面向居民的健康通知发布与管理 |
| 数据归档 | 历史数据归档与归档查询，避免主表膨胀 |
| 统计分析 | 基础统计 + 高级统计（ECharts 可视化） |
| 用户与权限 | 用户管理、角色权限（`ROLE_SUPER_ADMIN` / `ROLE_ADMIN` / `ROLE_RESIDENT`） |
| 认证 | 登录、注册、忘记密码、个人中心；JWT 无状态鉴权 |
| 文件 | 本地文件上传（头像/附件，路径可配置） |

## 二、技术栈

| 层 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.1.4、Spring Web、Spring Security、JWT（jjwt 0.11.5）、MyBatis-Plus 3.5.4、MySQL 8、Lombok、Maven |
| 前端 | Vue 3、Vue Router 4、Element Plus、ECharts 5、Axios、Vite 5 |
| 工程 | 前后端分离、统一响应结构、RBAC 角色路由、接口文档、压测脚本 |

## 三、项目结构

```text
CommHeatManage/
├─ backend/                      # Spring Boot 后端
│  ├─ src/main/java/...          # controller / service / mapper / entity / security
│  ├─ src/main/resources/
│  │  ├─ application.yml         # 数据源 / JWT / 上传配置（支持环境变量覆盖）
│  │  └─ db/full_database_setup.sql   # 数据库初始化脚本
│  ├─ API_Documentation.md       # 接口文档
│  ├─ benchmark_api.py           # 接口压测脚本
│  └─ pom.xml
├─ frontend/                     # Vue3 前端
│  ├─ src/views/                 # 登录/注册/居民/报告/统计/归档/用户等页面
│  ├─ src/router/                # 路由与角色守卫
│  ├─ vite.config.js
│  └─ package.json
└─ 专业综合设计题目extend-2025.docx   # 课题说明
```

## 四、快速开始

### 1. 数据库

```bash
# 1) 创建数据库
CREATE DATABASE comm_heat_db DEFAULT CHARACTER SET utf8mb4;

# 2) 导入初始化脚本（backend/src/main/resources/db/full_database_setup.sql）
mysql -uroot -p comm_heat_db < backend/src/main/resources/db/full_database_setup.sql
```

### 2. 后端

```bash
cd backend
# 按需通过环境变量覆盖（推荐，避免把真实密钥写入代码）
#   DB_URL / DB_USERNAME / DB_PASSWORD / JWT_SECRET / SERVER_PORT / UPLOAD_PATH
mvn spring-boot:run
# 默认 http://localhost:8080
```

### 3. 前端

```bash
cd frontend
npm install
npm run dev
# Vite 默认地址见终端输出
```

## 五、接口文档

完整接口说明见 [`backend/API_Documentation.md`](backend/API_Documentation.md)，覆盖认证、用户、居民档案、健康报告、通知、统计与归档等模块。

## 六、说明

- 本项目为**专业综合设计/学习实践项目**，默认配置中的数据库口令与 JWT 密钥仅用于本地开发；生产部署请通过环境变量 `DB_PASSWORD`、`JWT_SECRET` 覆盖。
- `backend/benchmark_api.py` 提供接口压测脚本，可用来观察统计/列表接口的响应表现。
- 欢迎通过 Issue 交流设计与实现问题。
