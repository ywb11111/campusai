# CampusAI 技术升级方案

## 1. 目标与输出
- 提升检索/问答质量，降低幻觉，形成可量化指标（召回、EM/F1、成本）。
- 强化一致性与可靠性：会话持久化、向量同步、工具调用幂等/补偿。
- 提升安全与合规：配置密钥治理、prompt 安全、CORS/访问控制。
- 可观测性与可运维：指标、日志、链路追踪、压测/演练基线。
- 形成可写入简历的亮点与度量数据。

## 2. RAG 检索与问答强化
- 双阶段检索：倒排/BM25 初召回 → 向量重排（MMR 或 cross-encoder rerank）。
- 片段设计：按页/章节细粒度分片，metadata 含 type/doctype/time/source，统一过滤表达式。
- 上下文聚合：多段摘要（map-reduce）与去重，降低重复与幻觉。
- 参数外置化：topK、similarityThreshold、rerank 阈值可配置（profiles/env）。
- 评测体系：合成/标注问答集，自动跑召回/EM/F1，发布前回归对比。

## 3. 会话与记忆
- 可插拔 ChatMemory：短期窗口 + 长期 vector memory，按轮次裁剪；对话摘要落库，减少 token 成本。
- 会话一致性：Service 层事务化 create/delete，同步写表与 ChatMemory；API `/list` 分页 + 用户过滤。
- 用户信息：记录在持久化/Redis，而非静态 Map；工具写入 ChatMemory metadata，避免多实例丢失。

## 4. 工具调用（Function Calling）治理
- Registry 化：工具 schema/描述统一注册，参数校验、幂等键、并发限流。
- 异常与补偿：工具失败重试（区分幂等）、补偿或回滚；返回结构化错误便于观测。
- 指标：工具级 QPS/成功率/时延；traceId + chatId 贯穿日志。

## 5. 向量同步与数据血缘
- 工厂改为注册表，未知类型直接拒绝并告警。
- MQ 消费幂等：messageId 去重；异常 try/catch → DLQ；支持重放工具。
- Outbox/补偿：向量库写入 + 中间表写入分步可重放，对账脚本校验一致性。
- 数据血缘：记录 sourceId/type/embedding 模型/版本/分片 ID，便于审计与回滚。

## 6. 安全与合规
- 依赖升级：fastjson→fastjson2 或 Jackson；Spring 依赖安全版本。
- 配置治理：密钥/凭据用环境变量或密钥服务；CORS 收紧域名，启用凭证；启用连接池与超时。
- Prompt/Safety：输入校验、长度限制；prompt 注入检测；PII 探测与输出过滤；角色切换保护。

## 7. 可观测性与韧性
- 指标：模型调用、向量检索（命中率、耗时）、工具调用、MQ 成功/失败、数据库/Redis 连接池、接口 QPS/时延。
- 日志/追踪：结构化日志 + traceId/chatId；链路追踪覆盖模型/向量/MQ/DB。
- 韧性：接口限流、舱壁、熔断、超时；幂等重试策略区分读/写。
- 压测与基线：流式接口吞吐/QPS/尾延迟；高峰降级策略（小模型/短上下文）。

## 8. 数据处理与清洗
- PDF/文本清洗：去除噪声、合并空白、保留关键信息；统一分片策略。
- Metadata 规范：id/title/url/type/time/doctype，用于过滤和召回控制。
- Embedding 缓存：热门文档 embedding 缓存；检索结果缓存 + TTL。

## 9. 交付物与简历可写点
- RAG 双阶段检索 + rerank：相关性提升 X%，幻觉率下降 Y%，有评测报告和对比曲线。
- 可插拔 ChatMemory + 对话摘要：Token 成本下降 Z%，长对话命中率提升 W%。
- 工具调用治理（幂等/限流/补偿）：工具成功率/时延指标面板。
- MQ+向量同步 outbox/幂等 + 血缘：零不一致缺陷，支持一键重放与对账报告。
- 安全与合规管线：prompt 安全、PII 过滤、配置密钥治理，通过自测基线。
- 可观测性仪表盘：模型/检索/工具/MQ/DB 指标 + Trace，压测基线与演练记录。

## 10. 推荐落地顺序（6 周）
1) 周1：会话一致性（Service 事务化）+ fastjson 升级 + CORS/密钥治理。
2) 周2：向量检索过滤与参数外置；工厂注册表 + MQ 幂等/DLQ；工具判空兜底。
3) 周3：双阶段检索 + MMR/rerank；文本清洗与 metadata 规范。
4) 周4：ChatMemory 可插拔 + 对话摘要；缓存与阈值动态调优。
5) 周5：指标/日志/trace、压测基线；接口限流/熔断/超时策略。
6) 周6：安全管线（prompt/PII）、outbox 对账工具、自动评测集成到 CI。

## 11. 多智能体协同（Spring AI Agent 能力）
- 编排模式：基于 Spring AI Agent/Tooling 建立多 agent 协作（Planner→Worker→Reviewer），支持任务分解、结果合并与自我校对。
- 角色与技能：为不同 agent 绑定工具集（检索、写库、通知、评测），通过 ChatMemory/metadata 共享上下文；对关键决策要求双重确认（Self-Consistency）。
- 路由与治理：引入意图/技能路由器，根据用户意图或检索信号选择 agent；对 agent 输出做安全/参数校验和幂等控制。
- 观测与评测：为各 agent 的调用链打 trace/metrics（成功率、时延、错误类型），用评测集验证多 agent pipeline 的增益；出现分歧时记录对比日志便于调优。
- 成本控制：长链路限制并发与深度，对重复子任务开启结果缓存；高峰时降级为单 agent 快速路径。

## 12. 多智能体所需学习点
- Spring AI Agents/Function Calling：Agent 构建、工具注解、Planner/Router/Conversation 层次调用模式。
- 协同策略：Task decomposition、Self-Consistency、Critic/Reviewer 模式，结果合并与冲突解决。
- 安全与治理：跨 agent 的输入输出校验、幂等键、限流、熔断；日志/trace 贯穿整条链路。
- 评测与调优：设计多 agent 评测集，量化协作增益（正确率、幻觉率、时延、成本）；观察并优化热点链路。


**优化方案（可直接落地）**

- **现状概览**
  - 技术栈：Spring Boot 3.5 + Spring AI 1.0.0，向量库 Redis，MySQL 业务库 + JDBC ChatMemory，RabbitMQ 消息同步。
  - 主要痛点：会话持久化与 ChatMemory 未对齐；向量检索/同步缺少防御；安全与配置明文；工具链缺限流与异常兜底；观测性缺失。

- **聊天会话与记忆一致性**
  - API 直接操作 `ChatMemoryRepository` 与表，但 `SpringAiChatRecordServiceImpl` 为空实现 SpringAiChatRecordServiceImpl.java。
  - 修复思路：
    - 在 Service 增加事务方法：`createSession(type, title, userId)` 同时写 MySQL 表与 ChatMemory 初始消息；`deleteSession(chatId)` 同时删表与 memory。
    - `ChatHistoryController` `/create` 返回生成的 `chatId` 并校验入参，`/list` 加分页与用户过滤 ChatHistoryController.java。
    - 将 ChatClient 默认 advisor 的 Memory 与持久化实现保持一致，避免 fallback 到内存。

- **工具层健壮性与数据一致性**
  - `RecordTools.updateTitle` 未判空，使用静态 `ConcurrentMap` 可能 NPE 且多实例丢数据 RecordTools.java。
  - 改进：
    - 判空 record，更新失败时返回错误；将标题/学号存 Redis 或直接落库后再读，避免静态缓存。
    - 在 ChatMemory message metadata 写入用户信息，流式结束时从持久化读取，而非静态 Map。
    - 给工具方法添加速率限制和异常包装，避免在大模型工具调用时吞异常。

- **向量检索质量与安全**
  - 公告检索未加类型过滤，可能召回其他文档 NoticeTools.java；材料工具方法名与行为不符 MaterialTools.java。
  - 改进：
    - 为公告添加 `filterExpression("type == 'CAMPUSAI_NOTICE'")` 和可调 `topK`、`similarityThreshold`。
    - 为资料区分“相似检索”和“随机/推荐”模式，暴露阈值与 `topK` 配置，避免工具随意触发。
    - 在 QuestionAnswerAdvisor 里统一配置阈值和返回条数，避免硬编码 SpringAIConfiguration.java。

- **向量同步流水线防御**
  - 工厂未知类型返回 null，无保护 VectorServiceFactory.java；Rabbit 消费无异常兜底/幂等 CampusaiMessageReceiver.java。
  - 改进：
    - 用 Map 注册表；未知类型直接拒绝并告警。
    - 消费端加 try/catch，失败路由 DLQ；按 messageId 做幂等；落库/向量写入失败要回滚或补偿。
    - `MaterialsVectorServiceImpl.deleteDocument` 先判空 documentIds，避免空 delete；记录操作日志 MaterialsVectorServiceImpl.java。

- **安全与配置**
  - `fastjson 1.2.83` 有已知高危漏洞 pom.xml：替换为 fastjson2 或改用 Jackson。
  - CORS 全放开，需限制域名并允许凭证 MvcConfiguration.java。
  - 数据源/Redis/Rabbit 明文配置 application.yaml：改用环境变量或配置中心；增加连接池与超时配置。
  - 为外部调用（OpenAI 兼容端点、Redis、Rabbit、MySQL）设置超时/重试/熔断策略。

- **可观测性与韧性**
  - 客服接口无超时、限流和指标 CustomerServiceController.java。
  - 改进：
    - 为 ChatClient 调用包一层超时与重试（区分幂等）；接口添加滑动窗口限流。
    - Micrometer 指标：请求总数、模型耗时直方图、向量检索耗时/命中率、MQ 成功/失败计数。
    - 统一结构化日志：包含 chatId、traceId、operation、duration、resultSize。

- **数据与模型质量**
  - 对向量入库前清洗文本（已在 PDF 流程实现，可复用到公告/资料）PdfMeterialsVectorServiceImpl.java。
  - 为不同类型设定独立的 embedding 维度/模型配置（若后续切换向量库，需可配置）。

- **安全测试与校验**
  - 增加对 prompt/chatId 参数的输入校验，防 prompt injection、SQL 注入和超长输入。
  - 为工具调用添加白名单与参数 schema 校验，避免大模型输出恶意参数。

- **分阶段落地计划（1.5 个月）**
  1) 第1周：修复会话持久化一致性；替换 fastjson；收敛 CORS；配置密钥环境化。  
  2) 第2周：向量检索过滤与阈值配置；工厂注册表 + MQ 幂等/DLQ；工具判空与异常兜底。  
  3) 第3周：可观测性（Micrometer 指标 + 结构化日志）；接口限流与超时策略。  
  4) 第4周：输入校验/安全测试；向量清洗统一化；优化 QuestionAnswerAdvisor 参数。  
  5) 第5-6周：补充集成/契约测试；压测与性能调优；编写运行手册与运维预案。  

- **若需要我先动手的优先项（可选）**
  1) 向量检索过滤 + MQ 防御改造（最快提升稳定性）。  
  2) 会话持久化服务化（消除 memory/DB 不一致）。  
  3) 安全与依赖升级（fastjson → fastjson2/Jackson，CORS 收紧，密钥外置）。  

告诉我你想先落哪个，我可以直接提交代码。