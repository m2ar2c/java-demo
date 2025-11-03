# 税费欠缴分析系统

本项目为前后端分离架构的税费欠缴统计分析系统，基于 Vue 2 + Element UI 的前端界面以及 Spring Boot + MyBatis 的后端服务，使用 MySQL 作为数据存储。

## 技术栈

- 前端：Vue 2、Element UI、Vue Router、Axios
- 后端：Spring Boot 2.7、MyBatis、MySQL 8
- 构建：Maven、@vue/cli-service

## 数据库配置

请在本地 MySQL 中按照 `sql/tax_arrearage_dml.sql` 建表，并导入 `sql/税费欠缴明细清册（不含ITS） - 脱敏.csv` 中的数据。

- 主机：`localhost`
- 端口：`3308`
- 数据库：`ry-vue`
- 用户名：`root`
- 密码：`root`

## 后端启动

```bash
cd backend
mvn spring-boot:run
```

默认服务端口为 `8080`。

## 前端启动

```bash
cd frontend
npm install
npm run serve
```

前端开发服务器默认运行在 `http://localhost:8081`，已通过代理将 `/api` 请求转发至后端。

## 功能说明

- 首页总览：展示欠税概览指标、TOP5 高风险纳税人、纳税人状态与征收项目的预览列表。
- 高风险纳税人统计：支持按欠税阈值筛选，展示欠税金额超限的纳税人明细。
- 纳税人状态统计：展示按纳税人状态的分布及欠税总额，可关键字过滤。
- 征收项目统计：展示按征收项目的分布及欠税总额，可关键字过滤。

所有统计均基于 `tax_arrearage` 表的原始字段进行聚合分析，未新增额外数据列。
