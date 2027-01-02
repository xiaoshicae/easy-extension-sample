package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.domain.OrderStatus;
import io.github.xiaoshicae.extension.sample.secondhand.SecondHandBusiness;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * 新增业务只加一个类，流程代码、其他业务、配置都不用改
 */
@EndToEndTest
@Import(SecondHandBusiness.class)
public class NewBusinessTest {

    @Test
    public void testOneMoreClassIsOneMoreBusiness(@Autowired RestTestClient http) {
        OrderApi api = new OrderApi(http);
        Order order = api.place(OrderApi.newOrder("u-1", "second-hand", null, "100"));
        assertThat(order.getBizCode()).isEqualTo("biz.second-hand");
        assertThat(order.getFreight()).isEqualByComparingTo("10");      // 没有实现的扩展点用默认实现

        api.pay(order);
        Order shipped = await().atMost(Duration.ofSeconds(10))
                .until(() -> api.get(order), latest -> latest.getStatus() == OrderStatus.SHIPPED);
        assertThat(shipped.getWarehouse()).isEqualTo("seller");

        // 原来的业务不受影响
        assertThat(api.place(OrderApi.newOrder("u-1", "live-room", null, "100")).getBizCode()).isEqualTo("biz.live");
    }
}
