## 配置说明

* 已检测到 `spring.profiles.active: dev`（`src/main/resources/application.yaml:5-6`），并存在 `application-dev.yaml`。

* 在 `application-dev.yaml`，RabbitMQ 属性使用了 `rabbitmq.*` 前缀（`src/main/resources/application-dev.yaml:44-55`）。Spring Boot 标准前缀为 `spring.rabbitmq.*`；除非你有自定义读取 `rabbitmq` 的配置类，否则这些属性不会自动生效。

* 为避免改动你现有 dev 配置，我将在代码层面显式设置监听容器为手动确认与限流（不改 YAML），并实现幂等与死信处理。若你希望完全依赖 YAML，可把上述键改为 `spring.rabbitmq.*`（可选）。

## 实施计划

* ScheduleUpdateConsumer：

  * 解析 `bookingTime` 为 `date/start/end`（支持 `yyyy-MM-dd HH:mm-HH:mm` 与 `yyyy-MM-dd HH:mm`）。

  * 校验 `photographerId/bookingTime`；幂等键：`consumed_messages:schedule_update:set`。

  * 先查 `(photographer_id,date,start_time,end_time)` 是否存在；不存在则插入 `photographer_schedule`，`status=1`，`order_id=NULL`，`remark=packageTitle`；成功后 `basicAck`，异常限次重试并入 DLQ。

* PhotographerNotifyConsumer：

  * 校验 `photographerId/photographerPhone`；幂等键：`consumed_messages:photographer_notify:set`。

  * 使用日志模拟短信通知（输出摄影师ID、姓名、手机号、预约时间、套餐标题、顾客ID、msgId）；成功 `basicAck`，异常限次重试并入 DLQ。

* OrderCreateConsumer：

  * 幂等键改为 `consumed_messages:order_create:set`，避免影响其他队列。

* 可靠性与手动确认：

  * 在 `RabbitTemplateConfig` 显式设置 `AcknowledgeMode.MANUAL` 与 `prefetch=1`。

  * 在 `RabbitConfig` 为三业务队列添加 `x-dead-letter-exchange` 与对应 DLQ（`order.create.dlq/schedule.update.dlq/photographer.notify.dlq`），并在消费者中读取 `x-death` 头控制最大重试次数（如3次）。

## 验证

* 发起一次 `/book` 请求：检查日志与 `photographer_schedule` 插入记录。

* 使用相同 `msgId` 重发：三消费者均幂等跳过。

* 构造错误 `bookingTime`：被拒绝且不重试。

* 模拟异常：最多重试3次后进入 DLQ。

