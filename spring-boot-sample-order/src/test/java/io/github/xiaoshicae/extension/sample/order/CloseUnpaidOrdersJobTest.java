package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.domain.OrderRepository;
import io.github.xiaoshicae.extension.sample.order.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * 定时任务: 不经过 HTTP，在调度线程上逐个绑定业务
 */
@SpringBootTest(properties = "order.close-job.interval=100ms")
public class CloseUnpaidOrdersJobTest {

    @Autowired
    private OrderRepository orders;
    @Autowired
    private JdbcClient jdbc;

    /**
     * 一次任务处理多个业务的订单，各用各的支付时限: 直播 5 分钟，零售用默认的 30 分钟
     * 已经下线的业务的订单会失败，不影响排在它后面的订单
     */
    @Test
    public void testEveryOrderIsClosedByTheRuleOfItsBusiness() {
        insertUnpaid("retired", "biz.retired", Duration.ofMinutes(12));
        insertUnpaid("retail", "biz.retail", Duration.ofMinutes(11));
        insertUnpaid("live", "biz.live", Duration.ofMinutes(10));       // 下单最晚，任务最后才处理它

        await().atMost(Duration.ofSeconds(10)).until(() -> orders.get("live").getStatus() == OrderStatus.CLOSED);

        assertThat(orders.get("retail").getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(orders.get("retired").getStatus()).isEqualTo(OrderStatus.CREATED);
        jdbc.sql("delete from orders where id = 'retired'").update();
    }

    private void insertUnpaid(String id, String bizCode, Duration age) {
        Order order = new Order();
        order.setId(id);
        order.setBizCode(bizCode);
        order.setUserId("u-1");
        order.setMemberLevel("NORMAL");
        order.setChannel("app");
        order.setAmount(BigDecimal.TEN);
        order.setFreight(BigDecimal.ZERO);
        order.setDiscount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(Instant.now().minus(age));
        orders.insert(order);
    }
}
