# Air Quality Monitor

空气质量监测与管理系统，支持公众监督反馈、网格员实地检测、管理员调度管理和数据可视化大屏展示。

## 项目架构

```
air-quality-monitor/
├── server/           # Spring Boot 后端 (端口 9090)
├── admin/            # 管理端 - 系统管理员 (端口 8082)
├── grid/             # 网格员端 - 网格员 (端口 3000)
├── public/           # 公众监督端 - 监督员 (端口 8083)
├── screen/           # 数据可视化端 - 大屏展示 (端口 8084)
├── database/         # 数据库脚本
└── README.md
```

## 模块说明

| 模块 | 用户角色 | 功能 |
|------|---------|------|
| **admin** | 系统管理员 | 反馈管理、指派网格员、统计分析 |
| **grid** | 网格员 | 登录、查看指派任务、提交实测数据 |
| **public** | 公众监督员 | 注册/登录、提交空气质量反馈 |
| **screen** | 数据大屏 | AQI分布图、趋势图、省份统计 |

## 技术栈

- **后端**: Spring Boot 3.0.2 + MyBatis-Plus 3.5.5 + MySQL 8
- **前端**: Vue 3 (Composition API) + Vite + Axios
- **UI**: Element Plus (admin) / 原生CSS (grid/public) / ECharts (screen)
- **数据库**: MySQL 8, 数据库名 `air_quality_db`

## 快速启动

### 方式一：一键启动（推荐）

```bash
# 首次使用：安装所有依赖
双击运行 setup.bat

# 启动全部服务（后端 + 4个前端）
双击运行 start-all.bat
```

启动后会自动打开浏览器访问所有页面，各服务在独立窗口运行。

### 方式二：手动启动

**1. 数据库初始化**
```bash
mysql -u root -p < database/air_quality_db.sql
```

**2. 启动后端**
```bash
cd server && mvn spring-boot:run
# → http://localhost:9090/api/
```

**3. 启动前端**
```bash
cd admin && npm install && npm run dev    # → http://localhost:8082
cd grid && npm install && npm run dev     # → http://localhost:3000
cd public && npm install && npm run dev   # → http://localhost:8083
cd screen && npm install && npm run dev   # → http://localhost:8084
```

### 环境要求

| 工具 | 版本要求 |
|------|---------|
| JDK | 17+ |
| Maven | 3.8+ |
| Node.js | 18+ |
| MySQL | 8.0+ |

数据库连接配置在 `server/src/main/resources/application.yml`：
- 地址: localhost:3306 / 数据库: air_quality_db
- 用户名: root / 密码: 123456

### 访问系统

| 模块 | 地址 | 测试账号 |
|------|------|---------|
| admin 管理端 | http://localhost:8082 | admin / admin |
| grid 网格员端 | http://localhost:3000 | caocao / 123 |
| public 监督员端 | http://localhost:8083 | 13147859658 / 123 |
| screen 可视化 | http://localhost:8084 | 无需登录 |

## API 接口

所有接口基础路径: `http://localhost:9090/api`

统一响应格式：
- 成功: `{ "code": 1, "msg": null, "data": {...} }`
- 失败: `{ "code": 0, "msg": "错误信息", "data": null }`

### 管理员接口
- `POST /admin/login` — 管理员登录 (兼容admin前端)
- `POST /admins/getAdminsByCodeByPass` — 管理员登录

### 监督员接口
- `POST /supervisor/getSupervisorByldByPass` — 监督员登录
- `POST /supervisor/saveSupervisor` — 监督员注册
- `GET /supervisor/getSupervisorByld?telId=xxx` — 查询监督员

### 网格员接口
- `POST /gridMember/getGridMemberByCodeByPass` — 网格员登录
- `GET /gridMember/listGridMemberByProvinceld?provinceId=xxx` — 按省查询网格员

### 反馈工单接口
- `GET /aqiFeedback/list` — 反馈列表
- `POST /aqiFeedback/getAqiFeedbackById` — 反馈详情(含关联数据)
- `POST /aqiFeedback/save` — 提交反馈
- `POST /aqiFeedback/updateAqiFeedbackState` — 更新状态
- `POST /aqiFeedback/assign` — 指派网格员

### 统计数据接口
- `GET /statistics/list` — 统计列表
- `POST /statistics/saveStatistics` — 保存实测数据
- `GET /statistics/listByProvinceId?provinceId=xxx` — 按省查询
- `GET /statistics/listByCityId?cityId=xxx` — 按市查询

### AQI参考数据接口
- `POST /aqi/listAqiAll` — AQI级别列表
- `GET /aqi/list` — AQI级别列表

### 区域接口
- `GET /gridProvince/list` — 省份列表
- `GET /gridCity/listByProvinceId?provinceId=xxx` — 按省查城市

## 数据库表结构

| 表名 | 说明 | 记录数 |
|------|------|--------|
| admins | 系统管理员 | 1 |
| supervisor | 公众监督员 | 3 |
| grid_member | 网格员 | 6 |
| grid_province | 省份 | 16 |
| grid_city | 城市 | 17 |
| aqi | AQI级别参考 | 6 |
| aqi_feedback | 反馈工单 | 0 |
| statistics | 统计数据 | 0 |
