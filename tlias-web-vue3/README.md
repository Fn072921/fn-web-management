# tlias-web-vue3

Tlias 教务管理系统前端，对接同级目录下的后端 `tlias-web-management`（Spring Boot，端口 8080）。

## 技术栈

| 类别 | 选型 |
| --- | --- |
| 框架 | Vue 3.5（`<script setup>`） |
| 构建 | Vite 7 |
| UI | Naive UI 2.41（全量 themeOverrides，明/暗双套设计令牌） |
| 样式 | Tailwind CSS 4 + CSS 变量语义层 |
| 状态 | Pinia 3 |
| 路由 | Vue Router 4.5 |
| 数据请求 | Axios 封装 + TanStack Vue Query 5 |
| 图表 | ECharts 5.6 + vue-echarts 7 |
| 图标 | 自写内联 SVG（`src/components/icons/paths.js`），不依赖 CDN |
| 其他 | dayjs、@vueuse/core、nprogress（路由进度） |

## 快速开始

```bash
npm install
npm run dev      # http://localhost:5173
npm run build    # 产物在 dist/
```

开发服务器通过 Vite 代理访问后端，无需后端开启 CORS：

- `/api/**` → `http://localhost:8080/**`（自动去掉 `/api` 前缀）
- `/img/**` → `http://localhost:8080/img/**`（上传图片回显）

后端地址在 `.env.development` / `.env.production` 的 `VITE_API_BASE` 中调整。

测试账号：`shinaian` / `123456`。

## 目录结构

```
src/
├─ api/            # 按业务模块拆分的接口函数（auth/dept/emp/clazz/student/report/upload）
├─ charts/         # ECharts 按需注册
├─ components/     # AppIcon、PageHeader、CommandPalette、EmpAvatar
├─ composables/    # useTheme、usePageQuery（分页/筛选/加载态统一封装）
├─ constants/      # 字典与枚举（性别、学历、职位、学科、班级状态）
├─ layouts/        # AppLayout：窄图标轨侧栏 + 磨砂顶栏
├─ router/         # 路由与登录守卫
├─ stores/         # user（token/用户信息）
├─ styles/         # main.css：设计令牌 + 语义类
├─ theme/          # Naive UI 明暗 themeOverrides
├─ utils/          # http（axios 实例）、feedback（全局 message）、format
└─ views/          # login / dashboard / dept / emp / clazz / student
```

## 页面

- **登录**：左侧深色品牌区 + 右侧玻璃卡片表单，错误内联提示（不弹 toast）。
- **工作台**：4 个 KPI + 4 张图表（职位分布、性别占比、班级人数、学历构成），数据来自 `/report/*`。
- **部门管理**：弹窗表单，删除二次确认。
- **员工管理**：筛选条（姓名/性别/入职日期区间）、右侧抽屉表单（含工作经历动态增删）、批量删除。
- **班级管理**：弹窗表单，班级状态由后端 SQL 计算（未开班/在读中/已结课）。
- **学员管理**：筛选条（姓名/学历/班级）、抽屉表单、违纪扣分、批量删除。

交互细节：`⌘K` 全局跳转面板、顶栏主题切换（持久化到 `localStorage`）、表格行内胶囊标签、路由切换过渡、首屏暗色预置防闪白。

## 与后端的约定

- 令牌放在请求头 **`token`**（无 `Bearer` 前缀），`http.js` 统一注入；收到 401 时清 token 并跳转登录页。
- 统一响应体 `{ code, msg, data }`，`code === 1` 视为成功，否则用 `msg` 弹错。
- 分页响应为 `{ total, rows }`。
- 上传走 `POST /upload`（`multipart/form-data`，字段名 `file`），返回 `data` 为 `/img/xxx.ext` 可直接用于 `<img>`。

## 本次对后端的必要修改

1. `StudentMapper.xml`：按班级筛选的列名 `clazzId` → `clazz_id`（原写法导致 500）。
2. `StudentMapper.xml`：更新语句 `gender = #{degree}` → `degree = #{degree}`（原写法会把性别改成学历值）。
3. `UploadController` 返回可访问的 `/img/...` 地址；`webConfig` 放行 `/img/**` 并映射到本地 `D:/JavaProject/img/`；`TokenFilter` 放行图片请求（否则 `<img>` 无 token 会被 401）。

## 已知限制

- 数据库 `student` 表的 `no`、`id_card`、`phone`、`clazz_id`、`is_college` 均为 `NOT NULL`，因此学员表单里学号、身份证号、手机号为必填。
- `EmpMapper.insert` 未包含 `password` 字段，新增员工无法设置登录密码；密码仅在编辑态可修改。
- 学科（`subject`）后端无字典表，前端暂按 `1=Java / 2=前端 / 3=大数据 / 4=Python / 5=人工智能` 展示，可在 `src/constants/dict.js` 调整。
- `/clazzs` 分页接口的 `begin`/`end` 参数按**结课时间**过滤，与前端“开班日期”文案不完全一致。
