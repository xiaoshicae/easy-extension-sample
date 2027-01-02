package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.domain.OrderStatus;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * 切面: 每次调用只统计一次，并且能看出是哪个实现
 */
@EndToEndTest
public class ExtensionMetricsTest {

    @Autowired
    private RestTestClient http;
    @Autowired
    private MeterRegistry registry;

    @Test
    public void testEveryCallIsCountedOnce() {
        long business = calls("calcFreight", "GroupBuyBusiness");
        long defaultFreight = calls("calcFreight", "DefaultFreight");
        long lambda = calls("chooseWarehouse", "LambdaDefaults");

        OrderApi api = new OrderApi(http);
        Order order = api.place(OrderApi.newOrder("u-1", "app", "g-metrics", "100"));
        api.pay(order);
        await().until(() -> api.get(order).getStatus() == OrderStatus.SHIPPED);

        // 团购的运费: 业务的实现调用一次，它又调用一次默认实现；仓库用的是 lambda 写的默认实现
        assertThat(calls("calcFreight", "GroupBuyBusiness")).isEqualTo(business + 1);
        assertThat(calls("calcFreight", "DefaultFreight")).isEqualTo(defaultFreight + 1);
        assertThat(calls("chooseWarehouse", "LambdaDefaults")).isEqualTo(lambda + 1);
    }

    private long calls(String method, String implementation) {
        Timer timer = registry.find("extension.calls").tags("method", method, "implementation", implementation).timer();
        return timer == null ? 0 : timer.count();
    }
}
