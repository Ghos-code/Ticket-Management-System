# Ticket Management System（企业 IT 运维工单流转系统）

> 基于 **JDK 17 + Spring Boot 3.5 + MyBatis-Plus + MySQL 8 + Redis 7** 的后端核心工单流转系统（当前版本：`v1.0-mvp`）。
>
> **职责说明**：本人独立负责全部后端架构设计、数据库建模、核心业务开发与前后端联调；`frontend/` 下的极简管理工作台（Vue 3 + Element Plus）由 **AI 辅助生成** 并完成全链路联调验证。

---

## 一、运行界面预览

### 1. 工单列表与全局状态统计
![工单列表与全局统计](docs/images/ticket-list.png)

### 2. 工单详情、状态流转与审计历史时间轴
![工单详情与流转历史](docs/images/ticket-detail.png)

---

## 二、技术栈

| 层面 | 技术选型 | 说明 |
| :--- | :--- | :--- |
| 后端语言与框架 | JDK 17 / Spring Boot `3.5.8` / Spring MVC | RESTful 接口、IoC/DI 构造器注入、声明式事务 |
| 持久层 | MyBatis-Plus `3.5.19` + MyBatis XML | 单表 CRUD / 分页插件 + 动态 SQL 与联表查询 |
| 数据库 | MySQL 8.0 | `users`、`tickets`、`ticket_history` 核心三表 + 联合索引 |
| 缓存 | Redis 7 + `StringRedisTemplate` | Cache-Aside 旁路缓存、随机 TTL、空值保护与写后删除 |
| 校验与工程规范 | Bean Validation (`@Valid`) / Lombok / SLF4J | `DTO / Entity / VO` 隔离、`Result<T>` 统一包装与全局异常处理 |
| 构建与测试工具 | Maven `3.9.12` / Postman / DataGrip | 依赖管理、接口验证与 `EXPLAIN` 执行计划排查 |
| 前端工作台（AI 辅助） | Vue 3 / Vite 6 / Element Plus / Axios | 3 个核心视图（列表筛选、新建弹窗、详情抽屉与流转历史） |

---

## 三、核心工程亮点

1. **规范分层与统一异常**：
   - 按 `controller / service / mapper / entity / dto / vo / enums / config / common / exception` 清晰分层，全程采用 `private final` + `@RequiredArgsConstructor` 构造器注入；
   - 严格区分 `TicketCreateDTO`（入参校验）、`Ticket`（实体映射）、`TicketVO`（安全出参）；
   - 通过 `@RestControllerAdvice`、`BusinessException` 与 `ErrorCode` 枚举统一返回 `Result<T>`，隐藏底层堆栈并通过 `@Slf4j` 记录日志；拆分 `application-dev.yml` 并使用 `${DB_PASSWORD:123456}` 环境变量占位符隔离敏感配置。
2. **MyBatis-Plus 联表分页与 `GROUP BY` 全局聚合**：
   - 复杂筛选在 `TicketMapper.xml` 中使用 `<where>/<if>` 动态 SQL，配合 `INNER JOIN users`（创建人）与 `LEFT JOIN users`（处理人，防止未指派工单丢失）一次查出用户名，避免 N+1 查询；
   - 针对高频“按状态筛选 + 按创建时间倒序”建立联合索引 `idx_status_created(status, created_time)`，并经 `EXPLAIN` 验证索引命中；
   - 顶部状态统计卡片独立提供 `GET /api/v1/tickets/stats`，基于 `GROUP BY t.status` 返回全库各状态真实总数。
3. **枚举状态机 + 声明式事务 + 乐观锁并发抢单**：
   - `TicketStatus` 枚举集中收口流转规则（`OPEN → ASSIGNED → IN_PROGRESS → RESOLVED → CLOSED`），同时放行合理业务回退（`ASSIGNED → OPEN`、`IN_PROGRESS → ASSIGNED`、`RESOLVED → IN_PROGRESS`），锁死 `CLOSED` 终态并拦截跳级非法流转；
   - 指派与状态更新方法添加 `@Transactional(rollbackFor = Exception.class)`，保证主表更新与 `ticket_history` 审计流水原子一致；
   - 利用数据库 `version` 字段实现乐观锁（`rows == 0` 抛 `CONCURRENT_MODIFICATION`），防止多人并发抢单或修改造成脏覆盖。
4. **Redis 7 Cache-Aside 旁路缓存闭环**：
   - `getTicketById(id)` 先查 Redis（Key：`ticket:detail:{id}`），命中直接反序列化返回；未命中回源 MySQL 并以 **基础 30 分钟 + 随机 0–300 秒 TTL** 回写（防缓存雪崩）；
   - 数据库查无此单时短暂写入空字符串标记 `""` 并设置 **2 分钟 TTL**（防缓存穿透）；
   - 指派、状态更新、删除成功后主动调用 `evictTicketCache(id)` 删除对应缓存，保证数据库与缓存近实时一致。
5. **前后端全链路跨域联调**：
   - 后端通过 `CorsConfig` 放行本地前端开发端口（含 `5173`）与 `PATCH/DELETE/OPTIONS` 等请求；
   - 前端列表、筛选、新建、指派、状态流转（含合法回退）、流转历史时间轴与删除全部直连真实接口。

---

## 四、数据库核心表设计（`ticket_db`）

详见仓库根目录 [init_schema.sql](init_schema.sql)：

| 表名 | 职责 | 关键字段与索引 |
| :--- | :--- | :--- |
| `users` | 用户与处理人基础表 | `id` (PK), `username` (UNIQUE), `password_hash`, `identity` |
| `tickets` | 工单主表 | `id` (PK), `ticket_num` (UNIQUE), `title`, `content`, `category`, `status`, `creator_id`, `assigned_id`, `created_time`, `version`（乐观锁）；联合索引 `idx_status_created(status, created_time)`、`idx_creator`、`idx_assignee` |
| `ticket_history` | 工单状态流转审计流水表 | `id` (PK), `ticket_id`, `operator_id`, `old_status`, `new_status`, `remark`, `created_time`；索引 `idx_ticket_id` |

> *说明：本地已按当前实体映射对齐 `ticket_history` 的 `old_status / new_status` 列名及 `ticket_num` 的 `VARCHAR(50)` 类型（兼容 `TK-YYYYMMDD-XXXX` 编号格式）。*

---

## 五、RESTful API 清单

基础路径：`http://localhost:8080/api/v1/tickets`

| 方法 | 路径 | 说明 |
| :--- | :--- | :--- |
| `POST` | `/api/v1/tickets` | 新建工单（`@Valid` 参数校验） |
| `GET` | `/api/v1/tickets` | 分页与条件筛选列表（`pageNum`、`pageSize`、`status`、`keyword`） |
| `GET` | `/api/v1/tickets/stats` | 全局各状态数量聚合统计（`GROUP BY`） |
| `GET` | `/api/v1/tickets/{id}` | 查询工单详情（走 Redis Cache-Aside 缓存） |
| `GET` | `/api/v1/tickets/{id}/history` | 查询工单流转历史时间轴（`ticket_history`） |
| `PATCH` | `/api/v1/tickets/{id}/assign` | 指派 / 抢单（`?assigneeId=`，事务 + 乐观锁 + 删缓存） |
| `PATCH` | `/api/v1/tickets/{id}/status` | 状态流转与合法回退（`?status=`，状态机 + 事务 + 乐观锁 + 删缓存） |
| `DELETE` | `/api/v1/tickets/{id}` | 删除工单（同步清理 Redis 缓存） |

---

## 六、项目目录结构

```text
Ticket-Management-System/
├── init_schema.sql                       # 建库建表与索引脚本
├── docs/images/                          # README 界面预览截图
├── Springboot/                           # Spring Boot 3 后端工程
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/springboot/
│       │   ├── common/Result.java
│       │   ├── config/                   # CorsConfig, MybatisPlusConfig
│       │   ├── controller/               # TicketController, UserController, HealthController
│       │   ├── dto/                      # TicketCreateDTO, UserDTO
│       │   ├── entity/                   # Ticket, TicketHistory
│       │   ├── enums/TicketStatus.java   # 工单状态机枚举
│       │   ├── exception/                # BusinessException, ErrorCode, GlobalExceptionHandler
│       │   ├── mapper/                   # TicketMapper, TicketHistoryMapper
│       │   ├── service/impl/             # TicketServiceImpl（含 Redis Cache-Aside）
│       │   └── vo/TicketVO.java
│       └── resources/
│           ├── application.yml
│           ├── application-dev.yml
│           └── mapper/TicketMapper.xml
└── frontend/                             # Vue 3 + Vite + Element Plus 管理工作台（AI 辅助生成）
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── api/                          # request.js, ticket.js
        ├── components/                   # CreateTicketDialog.vue, TicketDetailDrawer.vue
        ├── constants/ticket.js           # 状态标签与流转规则映射
        └── App.vue
```

---

## 七、本地快速启动

1. **准备 MySQL 8**：创建 `ticket_db` 数据库并确保存在测试用户记录（如 `id=1, 2`）；默认读取环境变量 `DB_PASSWORD`（未设置时回退 `123456`）。
2. **启动 Redis 7**：确保本机 `localhost:6379`（无密码）Redis 7 处于运行状态（例如通过 Docker 启动 `redis:7` 映射 `6379:6379`）。
3. **启动后端**（端口 `8080`）：
   - IDEA 直接运行 `SpringbootApplication.java`，或命令行执行：
     ```bash
     cd Springboot
     mvn spring-boot:run
     ```
4. **启动前端**（端口 `5173`）：
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   *(Windows PowerShell 若拦截 `npm.ps1`，请改用 `npm.cmd install` 与 `npm.cmd run dev`。)*
5. 浏览器访问 `http://localhost:5173` 即可体验完整工单流转流程。

---

## 八、后续规划（毕业设计扩展方向）

- 在当前 `v1.0-mvp` 底座上补充 JWT 登录鉴权与三角色权限（员工 / 运维 / 管理员）；
- 扩展辅助业务表（评论、FAQ 知识库、公告）及 ECharts 统计看板（可直接复用 `/api/v1/tickets/stats`）；
- 可选扩展 Spring AI 智能工单分诊（结构化 JSON 输出 + 轻量 RAG 排查建议 + SSE 流式返回）。
