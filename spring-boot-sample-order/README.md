# Easy Extension 订单流程示例

零售、直播、团购三个业务共用一套订单流程：试算、下单、支付、发货、退款、超时关闭。
覆盖 HTTP 接口、消息、定时任务、线程池、事务、监控等实际项目里常见的场景，每个场景都有对应的测试。
示例只关注扩展点的用法，省略了参数校验、登录、消息不丢失等实际项目必须处理的内容。

## 业务规则

|        | 零售 `biz.retail`                   | 直播 `biz.live`                   | 团购 `biz.group-buy` | 默认实现               |
|--------|-----------------------------------|---------------------------------|--------------------|--------------------|
| 哪些订单归它 | 在 App 下单，不带团号                     | 在直播间下单                          | 带团号                | -                  |
| 运费     | 10 元，SVIP 包邮                      | 6 元                             | 默认运费的一半            | 10 元               |
| 优惠     | VIP、SVIP 减 20 元，满 500 元减 50 元，可叠加 | 满 500 元减 50 元                   | -                  | 0 元                |
| 支付时限   | -                                 | 5 分钟                            | -                  | 30 分钟              |
| 支付方式   | -                                 | 增加 `installment`                | -                  | `balance`、`bank-card` |
| 发货仓库   | -                                 | `live-base`                     | -                  | `central`          |
| 其他     | -                                 | 支付后在直播间播报                       | 3 人成团，成团后不能退款      | -                  |

`-` 表示业务没有自己的规则，使用默认实现。

## 运行

在仓库根目录执行：

```bash
mvn -pl spring-boot-sample-order spring-boot:run
```

```bash
# 在直播间下单：由渠道识别出直播业务，运费 6 元
curl -X POST http://127.0.0.1:8080/orders -H 'Content-Type: application/json' \
  -d '{"userId": "u-1", "channel": "live-room", "amount": 100}'

# 支付，{id} 换成下单返回的 id。再次查询时，订单已经从 live-base 发货
curl -X POST http://127.0.0.1:8080/orders/{id}/pay
curl http://127.0.0.1:8080/orders/{id}

# SVIP 在 App 试算：包邮，优惠 20 + 50 元
curl -X POST http://127.0.0.1:8080/orders/quote -H 'Content-Type: application/json' \
  -d '{"userId": "u-svip", "channel": "app", "amount": 600}'

# 没有业务认领的渠道：返回 422
curl -i -X POST http://127.0.0.1:8080/orders -H 'Content-Type: application/json' \
  -d '{"userId": "u-1", "channel": "mini-app", "amount": 100}'

# 收银台：业务来自请求头
curl http://127.0.0.1:8080/storefront/payment-methods -H 'X-Biz-Code: biz.live'
```

管理后台只在 `ops` 环境启用，访问 `http://127.0.0.1:8080/easy-extension-admin`，用户名是 `ops`：

```bash
ADMIN_PASSWORD=change-me mvn -pl spring-boot-sample-order spring-boot:run -Dspring-boot.run.profiles=ops
```

## 场景对照

代码在 `src/main`，测试在 `src/test`，都在包 `io.github.xiaoshicae.extension.sample.order` 下。

| 场景             | 写法                                                         | 代码                                       | 测试                                   |
|----------------|------------------------------------------------------------|------------------------------------------|--------------------------------------|
| 识别业务           | `match()` 先比较订单上的业务码，没有时按规则计算。下单时把结果写进订单，后续流程都用它         | `Order#belongsTo`、`OrderService#place`   | `OrderFlowTest`、`LiveBusinessTest`   |
| 接口自己绑定业务       | `callWith`；代码会抛受检异常时用 `try (Binding ...)`                  | `OrderController`                        | `OrderFlowTest`                      |
| 框架自动绑定业务       | `MatcherParamResolver` 读请求头，`session-include-path-patterns` 限定路径 | `StorefrontBinding`、`StorefrontController` | `BusinessMatchTest`                  |
| 没有业务或多个业务匹配    | 在 `@ExceptionHandler` 里按 `ResolutionException.reason()` 区分   | `ApiErrors`                              | `BusinessMatchTest`                  |
| 多个能力叠加         | `List<X>` 取全部生效的实现，`X` 取第一个                                | `OrderService`、`RetailBusiness`          | `OrderFlowTest`                      |
| 在默认实现的基础上修改    | 按类注入默认实现                                                   | `GroupBuyBusiness`                       | `OrderFlowTest`                      |
| 业务读写自己的表、拒绝请求  | 业务是普通的 Bean，抛出的异常原样传给调用方，事务回滚                              | `GroupBuyBusiness`                       | `OrderFlowTest`                      |
| 在线程池里调用扩展点     | `context.executor(pool)` 让任务沿用当前的绑定                         | `OrderService#quote`                     | `ConcurrencyTest`、`VirtualThreadsTest` |
| 事务提交后调用扩展点     | 绑定包在事务外面；监听器里先做必须完成的事，再执行钩子                                | `OrderPaidListener#afterCommit`          | `TransactionTest`                    |
| 消费消息           | 查出订单，再 `runWith`                                            | `OrderPaidListener#ship`                 | `OrderFlowTest`                      |
| 定时任务           | 逐个订单 `runWith`，一个失败不影响其他                                   | `CloseUnpaidOrdersJob`                   | `CloseUnpaidOrdersJobTest`           |
| 调用下游服务         | 用请求头传业务码                                                   | `BizCodeForwarder`                       | `BizCodeForwarderTest`               |
| 监控每个实现的次数和耗时   | 切面跳过注入的代理，只统计实现                                            | `ExtensionMetrics`                       | `ExtensionMetricsTest`               |
| 管理后台           | 默认关闭，只在 `ops` 环境启用，并且要登录                                   | `application-ops.yml`                    | `AdminTest`                          |
| 和 Lombok 一起使用  | 构造器注入要配置 `lombok.config`；Lombok 也要列进 `annotationProcessorPaths` | `lombok.config`、`pom.xml`                | `AdminTest`                          |
| 排查为什么选了某个实现    | `resolve()` 得到 `Resolution`，再看 `trace()`、`explain()`         | -                                        | `TroubleshootingTest`                |
| 新增业务           | 只加一个类，流程代码和配置都不用改                                          | 测试目录的 `SecondHandBusiness`               | `NewBusinessTest`                    |

## 测试写法

| 测试什么       | 写法                                             | 例子                         |
|------------|------------------------------------------------|----------------------------|
| 一个业务或能力    | 直接 `new` 出来，不需要 Spring 和框架                      | `LiveBusinessTest`         |
| 一个控制器      | `@WebMvcTest`，扩展点从构造器注入，用 `@MockitoBean` 替换       | `StorefrontControllerTest` |
| 一段流程       | `@SpringBootTest`，用 `context.callWith` 指定业务       | `OrderServiceTest`         |
| 从接口到数据库的完整流程 | 监听随机端口，通过 HTTP 调用                              | `OrderFlowTest`            |

测试专用的业务要放在应用包之外，再用 `@Import` 引入，参考 `NewBusinessTest`。放在应用包里的业务，写成测试类的内部类也会被扫描到，
从而混进其他测试。

<sub>spring-boot-sample-order/README.md · 对应 easy-extension 5.3.0 · 2027 年 1 月</sub>
