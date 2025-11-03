# 税费欠缴分析看板

该项目为前后端分离的税费欠缴统计分析系统，旨在基于税收欠缴明细数据提供多维度的统计分析、可视化图表以及可交互的数据明细视图。项目采用 **Spring Boot + MyBatis + MySQL** 搭建后端服务，前端使用 **Vue 2 + Element UI + ECharts** 构建可视化看板。

## 项目结构

```
.
├── backend/               # Spring Boot 后端服务
│   ├── pom.xml
│   └── src/
├── frontend/              # Vue 2 前端项目
│   ├── package.json
│   └── src/
├── sql/
│   ├── tax_arrearage_dml.sql           # 建表脚本
│   └── 税费欠缴明细清册（不含ITS） - 脱敏.csv   # 参考数据
├── .gitignore
└── README.md
```

## 环境要求

- **JDK 11** 及以上
- **Maven 3.6+**
- **Node.js 16+** 与 **npm 8+**
- **MySQL 8.x**（需在本地确保 3308 端口可用）

## 数据库准备

1. 启动本地 MySQL 实例（端口 3308）。
2. 新建数据库 `ry-vue`：
   ```sql
   CREATE DATABASE `ry-vue` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
   ```
3. 导入建表脚本 `sql/tax_arrearage_dml.sql`：
   ```bash
   mysql -h localhost -P 3308 -u root -p < sql/tax_arrearage_dml.sql
   ```
4. 如需导入示例数据，可参考提供的 CSV 文件。保持表结构一致，不新增字段。
5. 建议为高频查询字段（`payable_tax_amount`、`taxpayer_status`、`budget_project` 等）创建索引，以提升查询效率：
   ```sql
   ALTER TABLE tax_arrearage ADD INDEX idx_payable_tax_amount (payable_tax_amount);
   ALTER TABLE tax_arrearage ADD INDEX idx_taxpayer_status (taxpayer_status);
   ALTER TABLE tax_arrearage ADD INDEX idx_budget_project (budget_project);
   ```

## 后端服务

### 配置说明

后端数据源配置位于 `backend/src/main/resources/application.yml`，默认配置如下：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3308/ry-vue?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false
    username: root
    password: root
```

如配置信息不同，请根据实际情况修改。

### 启动后端

```bash
cd backend
mvn spring-boot:run
```

启动后，RESTful API 默认监听端口 **8080**。

### 主要接口

| 接口 | 方法 | 描述 |
| ---- | ---- | ---- |
| `/api/dashboard/overview` | GET | 首页概览统计信息 |
| `/api/analytics/over-million/summary` | GET | 累计欠税超过 100 万元纳税人汇总 |
| `/api/analytics/status` | GET | 按纳税人状态分组统计 |
| `/api/analytics/project` | GET | 按征收项目分组统计 |
| `/api/tax-arrearages` | GET | 欠税明细（分页、排序、搜索、筛选） |

所有列表接口均支持分页参数 `page`、`size`，排序参数 `sortField`、`sortOrder`。筛选参数请参考控制器定义。

后端启用 Caffeine 缓存对统计类接口进行缓存，默认 5 分钟过期，可根据需要调整。

## 前端应用

### 安装依赖

```bash
cd frontend
npm install
```

### 开发环境启动

```bash
npm run serve
```

开发服务器默认端口 **8081**，并通过代理将 `/api` 请求转发到 `http://localhost:8080`。

### 生产构建

```bash
npm run build
```

构建产物输出到 `frontend/dist` 目录，可部署至任意静态服务器。构建过程中启用了代码分割、SourceMap 关闭等优化，减少资源体积。

## 功能概述

- **首页总览**：展示纳税人数量、欠税总额、超 100 万纳税人数量及金额，配套状态与项目维度的可视化图表，以及欠税 Top10 列表。
- **超 100 万欠税分析**：提供汇总指标、筛选条件、Top10 柱状图以及全字段表格，支持关键字和欠税金额范围查询。
- **纳税人状态分析**：提供状态占比饼图、统计列表，可按状态筛选并查看明细。
- **征收项目分析**：提供征收项目欠税分布柱状图、详细统计及筛选能力。
- **明细表格**：展示 `tax_arrearage` 表全部字段，支持分页、排序（欠税金额）、关键字查询及多条件筛选。

## 部署建议

1. **后端部署**：使用 `mvn clean package` 打包后，将生成的 jar 部署到目标服务器，配合 `systemd` 或容器运行。确保服务器可访问数据库。
2. **前端部署**：`npm run build` 后将 `dist` 目录部署至 Web 服务器（Nginx、静态资源托管服务等），并配置反向代理转发 `/api` 请求到后端地址。
3. **环境变量**：若前端与后端部署在不同域名，可在前端设置环境变量 `VUE_APP_API_BASE` 指向实际后端地址。
4. **性能优化**：
   - 利用后端缓存减少重复统计计算。
   - 针对常用筛选字段建立数据库索引，避免全表扫描。
   - 前端打包启用代码分割、缓存策略，提升首屏加载性能。

## 常见问题

- **无法连接数据库**：确认 MySQL 服务已启动，端口与账号密码配置正确，并允许远程/本地访问。
- **接口返回为空**：请检查数据库是否已导入数据，筛选条件是否过于严格。
- **构建失败**：请确认 Node.js、npm 版本符合要求，执行 `npm cache clean --force` 或删除 `node_modules` 后重新安装。

## 许可证

本项目根据业务需要进行二次开发，未指定开源许可证，默认保留所有权利。
