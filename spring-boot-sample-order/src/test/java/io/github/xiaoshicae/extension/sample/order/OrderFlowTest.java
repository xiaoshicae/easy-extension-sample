package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.sample.order.business.LiveBoard;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.domain.OrderStatus;
import io.github.xiaoshicae.extension.sample.order.service.OrderService.Quote;
import io.github.xiaoshicae.extension.sample.order.web.OrderController.NewOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.math.BigDecimal;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * 订单全流程: 下单 → 支付 → 消息发货 → 退款
 */
@EndToEndTest
public class OrderFlowTest {

    @Autowired
    private RestTestClient http;
    @Autowired
    private JdbcClient jdbc;
    @Autowired
    private LiveBoard board;

    private OrderApi api;

    @BeforeEach
    public void setUp() {
        api = new OrderApi(http);
    }

    /**
     * 下单时由 match() 识别出直播业务，并把业务码存到订单上，支付、消息消费、退款都沿用它
     */
    @Test
    public void testLiveOrderFromPlacingToRefund() {
        Order order = api.place(OrderApi.newOrder("u-1", "live-room", null, "100"));
        assertThat(order.getBizCode()).isEqualTo("biz.live");
        assertThat(order.getFreight()).isEqualByComparingTo("6");
        assertThat(order.getDiscount()).isEqualByComparingTo("0");

        api.pay(order);
        assertThat(board.announced()).contains(order.getId());      // 事务提交后的钩子
        assertThat(awaitShipped(order).getWarehouse()).isEqualTo("live-base");

        api.post("/orders/" + order.getId() + "/refund", null).expectStatus().isOk();
        assertThat(api.get(order).getStatus()).isEqualTo(OrderStatus.REFUNDED);
    }

    /**
     * 零售没有自己的实现: 运费取第一个生效的能力，优惠是所有生效的能力相加，其余用默认实现
     */
    @ParameterizedTest
    @CsvSource(textBlock = """
            # 用户,  金额, 运费, 优惠
            u-1,    100,  10,  0
            u-vip,  100,  10,  20
            u-vip,  600,  10,  70
            u-svip, 600,  0,   70
            """)
    public void testAbilitiesDecideThePriceOfARetailOrder(String userId, String amount, BigDecimal freight, BigDecimal discount) {
        NewOrder request = OrderApi.newOrder(userId, "app", null, amount);

        Order order = api.place(request);
        assertThat(order.getBizCode()).isEqualTo("biz.retail");
        assertThat(order.getFreight()).isEqualByComparingTo(freight);
        assertThat(order.getDiscount()).isEqualByComparingTo(discount);

        // 试算在线程池里并行计算，结果和下单一致
        Quote quote = api.quote(request);
        assertThat(quote.freight()).isEqualByComparingTo(freight);
        assertThat(quote.discount()).isEqualByComparingTo(discount);

        api.pay(order);
        assertThat(awaitShipped(order).getWarehouse()).isEqualTo("central");
        assertThat(board.announced()).doesNotContain(order.getId());
    }

    /**
     * 调用方传了业务码时直接使用，不再看渠道
     */
    @Test
    public void testTheCallerMayPassTheBusinessCode() {
        Order order = api.place(new NewOrder("biz.live", "u-1", "app", null, new BigDecimal("100")));
        assertThat(order.getBizCode()).isEqualTo("biz.live");
        assertThat(order.getFreight()).isEqualByComparingTo("6");
    }

    /**
     * 下单之后渠道变了，订单仍然属于原来的业务
     */
    @Test
    public void testAnOrderKeepsItsBusinessWhenTheChannelChanges() {
        Order order = api.place(OrderApi.newOrder("u-1", "live-room", null, "100"));
        jdbc.sql("update orders set channel = 'app' where id = ?").param(order.getId()).update();

        api.pay(order);
        assertThat(awaitShipped(order).getWarehouse()).isEqualTo("live-base");
    }

    /**
     * 团购: 在默认运费的基础上减半
     * 第 4 个人下单时，业务的实现抛出异常，已经插入的订单一起回滚
     * 成团后退款，业务的实现抛出受检异常，原样传到 @ExceptionHandler
     */
    @Test
    public void testGroupBuy() {
        NewOrder request = OrderApi.newOrder("u-1", "app", "g-1", "100");
        Order first = api.place(request);
        assertThat(first.getBizCode()).isEqualTo("biz.group-buy");
        assertThat(first.getFreight()).isEqualByComparingTo("5");

        api.pay(first);
        api.place(request);
        api.place(request);
        api.post("/orders", request).expectStatus().isEqualTo(HttpStatus.CONFLICT)
                .expectBody().jsonPath("$.detail").isEqualTo("团 g-1 已满");
        assertThat(jdbc.sql("select count(*) from orders where group_id = 'g-1'").query(Integer.class).single()).isEqualTo(3);

        awaitShipped(first);
        api.post("/orders/" + first.getId() + "/refund", null).expectStatus().isEqualTo(HttpStatus.CONFLICT)
                .expectBody().jsonPath("$.detail").isEqualTo("已经成团，不能退款");
        assertThat(api.get(first).getStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    private Order awaitShipped(Order order) {
        return await().atMost(Duration.ofSeconds(10))
                .until(() -> api.get(order), latest -> latest.getStatus() == OrderStatus.SHIPPED);
    }
}
