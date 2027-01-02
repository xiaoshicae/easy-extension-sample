package io.github.xiaoshicae.extension.sample.order;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 不同业务的请求同时处理，互不影响。试算还会把任务交给线程池，同样不能串
 */
@EndToEndTest
@Tag("concurrency")
public class ConcurrencyTest {

    private static final int REQUESTS = 900;

    @Autowired
    private RestTestClient http;

    @Test
    public void testBusinessesNeverMix() throws Exception {
        OrderApi api = new OrderApi(http);
        List<Future<BigDecimal>> live = new ArrayList<>();
        List<Future<BigDecimal>> groupBuy = new ArrayList<>();
        List<Future<BigDecimal>> retail = new ArrayList<>();
        try (ExecutorService clients = Executors.newFixedThreadPool(16)) {
            for (int i = 0; i < REQUESTS / 3; i++) {
                live.add(clients.submit(() -> api.quote(OrderApi.newOrder("u-1", "live-room", null, "100")).freight()));
                groupBuy.add(clients.submit(() -> api.quote(OrderApi.newOrder("u-1", "app", "g-9", "100")).freight()));
                retail.add(clients.submit(() -> api.quote(OrderApi.newOrder("u-svip", "app", null, "100")).freight()));
            }
        }
        for (Future<BigDecimal> freight : live) {
            assertThat(freight.get()).isEqualByComparingTo("6");
        }
        for (Future<BigDecimal> freight : groupBuy) {
            assertThat(freight.get()).isEqualByComparingTo("5");
        }
        for (Future<BigDecimal> freight : retail) {
            assertThat(freight.get()).isEqualByComparingTo("0");
        }
    }
}
