# Tlias 教务管理系统（全栈）

一套前后端分离的教务管理系统：Spring Boot 提供 REST 接口，Vue 3 提供现代化管理界面，覆盖部门、员工、班级、学员与数据看板。

```
tlias-web/
├── tlias-web-management/   # 后端：Spring Boot 4 + MyBatis + MySQL，端口 8080
└── tlias-web-vue3/         # 前端：Vue 3 + Vite + Naive UI + Tailwind，端口 5173
```

![工作台-亮色](tlias-web-vue3/docs/preview/dashboard-light.png)

## 功能

- **工作台**：员工/学员/班级/在读班级 4 项 KPI，职位分布、性别占比、各班人数、学历构成 4 张图表，数据来自后端统计接口。
- **部门管理**：新增、编辑、删除（弹窗表单 + 二次确认）。
- **员工管理**：按姓名、性别、入职区间筛选，批量删除，抽屉内维护工作经历。
- **班级管理**：开班/结课日期驱动状态（未开班、在读中、已结课），删除时校验班级下是否有学员。
- **学员管理**：按姓名、学历、班级筛选，违纪扣分累计，批量删除。
- **通用能力**：`token` 请求头鉴权、401 自动跳登录、明暗主题、`⌘K` 全局跳转、图片上传与回显。

## 快速开始

先启动 MySQL 并导入 `tlias` 库，然后：

```bash
# 后端
cd tlias-web-management
mvn -DskipTests spring-boot:run        # http://localhost:8080

# 前端
cd tlias-web-vue3
npm install
npm run dev                            # http://localhost:5173
```

前端通过 Vite 代理访问后端（`/api`、`/img` → 8080），无需后端配置 CORS。测试账号：`shinaian / 123456`。

## 技术栈

| 部分 | 选型 |
| --- | --- |
| 后端 | Spring Boot 4.0.9、MyBatis、MySQL 8、JWT、Maven |
| 前端 | Vue 3.5、Vite 7、Naive UI 2.41、Tailwind CSS 4、Pinia 3、Vue Router 4.5、TanStack Vue Query 5、ECharts 5.6 |

## 界面预览

| 工作台（暗色） | 员工管理 |
| --- | --- |
| ![](tlias-web-vue3/docs/preview/dashboard-dark.png) | ![](tlias-web-vue3/docs/preview/emp-list.png) |

| 学员管理 | 登录页 |
| --- | --- |
| ![](tlias-web-vue3/docs/preview/student-list.png) | ![](tlias-web-vue3/docs/preview/login.png) |

## 子项目文档

- 后端说明：`tlias-web-management/README.md`
- 前端说明：`tlias-web-vue3/README.md`（技术细节、目录结构、接口约定、已知限制）

## 说明

后端 `student` 表的 `no`、`id_card`、`phone` 等字段为 `NOT NULL`，学员表单对应字段必填；`EmpMapper.insert` 未包含 `password`，新增员工暂不能设置登录密码，需在编辑态修改。
