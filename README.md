# tlias-web-management

教务后台管理系统的服务端，Spring Boot + MyBatis 单体应用。覆盖部门、员工、班级、学员、统计五个业务域，**29 个 REST 接口 / 6 张表 / 2017 行 Java**。

> 课程项目（《Java 高级框架技术》课程设计），单人开发，只有后端，不含前端页面。
> 定位是练习 MyBatis 动态 SQL、AOP 与令牌鉴权的后台管理系统，不是生产系统——下面「已知局限」里列的问题我清楚，没有掩饰。

---

## 技术栈

| 项 | 版本 / 选型 |
|---|---|
| 语言 | Java 21 |
| 框架 | Spring Boot 4.0.9（`spring-boot-starter-webmvc`） |
| 持久层 | MyBatis（`mybatis-spring-boot-starter` 4.0.1），注解与 XML 混用 |
| 分页 | PageHelper 1.4.7 |
| 鉴权 | jjwt 0.12.5，HS256 |
| 日志 | Logback + Lombok `@Slf4j` |
| 数据库 | MySQL 8，库名 `tlias` |

`pom.xml` 里还声明了 `alibabacloud-oss-v2 0.6.1`，但**代码中没有任何引用**——文件上传最终走的是本地磁盘，见下文。

---

## 目录结构

```
src/main/java/org/example/tliaswebmanagement/
├── controller/    7 个控制器，只做参数接收与结果包装
├── service/       接口 + impl 分层
├── mapper/        MyBatis 接口（简单 SQL 用注解，动态 SQL 用 XML）
├── pojo/          实体 / 查询参数 / 统一返回体 Result / PageResult
├── config/        webConfig：注册拦截器
├── interceptor/   TokenInterceptor：令牌校验
├── filter/        TokenFilter：与拦截器同义的过滤器实现
├── anno/          @LogOperation：标记需要记录操作日志的方法
├── aop/           OperationLogAspect：环绕通知写 operate_log
├── exception/     GlobalExceptionHandler + 2 个业务异常
└── util/          JwtUtils（签发/解析）、CurrentHolder（ThreadLocal）
```

---

## 接口一览

| 域 | 前缀 | 方法 | 说明 |
|---|---|---|---|
| 登录 | `POST /login` | 校验用户名密码，签发 12h 令牌 | 唯一免鉴权入口 |
| 部门 | `/depts` | `GET` 列表 · `POST` 新增 · `PUT` 修改 · `DELETE` 删除 · `GET /{id}` 详情 | 删除前查 `count(*) from emp where dept_id = ?`，有员工则抛 `DeptHasEmpException` |
| 员工 | `/emps` | `GET` 分页条件查询 · `POST` 新增 · `PUT` 修改 · `DELETE` 批量删除 · `GET /{id}` 详情 · `GET /list` | 新增/详情涉及 `emp` + `emp_expr` 一对多 |
| 班级 | `/clazzs` | `GET` 分页 · `POST` 新增 · `PUT` 修改 · `DELETE /{id}` · `GET /{id}` · `GET /list` | 删除前查班级内学员数，非空抛 `ClazzHasStudentsException` |
| 学员 | `/students` | `GET` 分页 · `POST` 新增 · `PUT` 修改 · `DELETE /{ids}` 批量 · `GET /{id}` · `PUT /violation/{id}/{score}` | 违规扣分见下方原子更新 |
| 统计 | `/report` | `GET /empJobData` · `/empGenderData` · `/studentCountData` · `/studentDegreeData` | 4 条聚合 SQL，返回 `List<Map>` 直接给图表用 |
| 上传 | `POST /upload` | 接收 `MultipartFile`，UUID 重命名后落盘 | 参数名为 `file` |

---

## 四个值得一提的实现

### 1. AOP 操作日志

自定义注解 `@LogOperation` 标记方法，`OperationLogAspect` 用 `@Around("@annotation(log)")` 环绕：记录开始/结束时间差作为 `cost_time`，连同操作人、类名、方法名、入参、返回值一起写入 `operate_log` 表。操作人 ID 从 `CurrentHolder` 取——它是 `ThreadLocal`，由令牌校验环节在请求进入时写入。

```java
@Insert("insert into operate_log (operate_emp_id, operate_time, class_name, method_name, "
      + "method_params, return_value, cost_time) values (...)")
```

现状是这个注解只在 1 个方法上用过（`@annotation(log)` 的切点设计本身是通用的，但没铺开）。

### 2. 令牌鉴权

`webConfig` 把 `TokenInterceptor` 注册到 `/**`。逻辑是：URL 含 `login` 直接放行 → 取请求头 `token` → 为空返回 401 → `JwtUtils.parseToken` 抛异常返回 401 → 否则放行并把用户身份放进 `CurrentHolder`。密钥与 12 小时有效期写在 `JwtUtils` 常量里。

### 3. 动态 SQL 与一对多映射

`EmpMapper.xml` 里用 `<where>` + `<if>` 拼员工的多条件组合查询，用 `<foreach>` 拼批量删除的 `in (...)`；详情查询用 `resultMap` + `<collection>` 一次把 `emp` 与其 `emp_expr` 工作经历带出来，避免在 Service 里二次查询拼装。全局开启 `map-underscore-to-camel-case`。

### 4. 自增类更新交给单条 SQL

学员违规扣分是一条语句完成的，不在 Java 里"先查后改"：

```java
@Update("update student set violation_count = violation_count + 1, "
      + "violation_score = violation_score + #{score}, update_time = now() where id = #{id}")
```

计数与累加在数据库侧原子发生，规避了并发下丢更新。

---

## 如何跑起来

1. 建库：`create database tlias default charset utf8mb4;` 并导入 `dept` / `emp` / `emp_expr` / `clazz` / `student` / `operate_log` 六张表（**仓库未含建表脚本**，字段以 `pojo/` 与 `mapper/` 为准，见「已知局限」）。
2. 改 `src/main/resources/application.yml` 里的 `url` / `username` / `password`。
3. `./mvnw spring-boot:run`，默认 `http://localhost:8080`（未配置 `server.port`）。
4. 除 `POST /login` 外的接口都需要请求头 `token: <登录返回的令牌>`。

---

## 已知局限

按我自己判断的严重程度排序，都是实况，不是免责声明：

1. **密码明文存储与比对**——`EmpMapper.java:65` 是 `where username = ? and password = ?`，没有哈希。同作者的另一个项目已用 bcrypt，这里没落地。
2. **JWT 密钥硬编码在源码里**（`JwtUtils` 的 `SECRET_KEY` 常量），且 `application.yml` 里是 `root/123456` 明文。仓库是公开的，这两处只适用于本地开发。
3. **拦截器与过滤器逻辑重复**——`TokenInterceptor`（注册在 `/**`）和 `TokenFilter`（`@WebFilter("/*")` + 启动类 `@ServletComponentScan`）做的是同一件事，一次请求会被校验两遍。留两套是学习过程的残留，应该只保留一个。
4. **上传路径写死 Windows 绝对路径** `D:/JavaProject/img/`，换机器直接失败；且 `pom.xml` 声明的 OSS SDK 完全没有被调用。
5. **没有建表脚本**，新环境无法一键初始化数据库。
6. **测试无断言**——`TliasWebManagementApplicationTests` 里两个 `@Test` 只是 `System.out.println` 打印查询结果和一枚手造令牌，属于开发期调试代码，不构成回归保护。
7. **`update` 类方法未加 `@Transactional`**，涉及主表 + 关联表（`emp` / `emp_expr`）的修改缺少原子性保证。
8. 无分页参数校验之外的输入校验，未使用 `@Validated`。

---

## 说明

本项目为课程作业，代码由本人编写，开发过程中使用 AI 辅助生成部分样板代码与注释；提交历史较密集，属于单日集中交付的课程设计节奏。若关心我逐步迭代的项目，见同作者的 `project-fastapi`。
