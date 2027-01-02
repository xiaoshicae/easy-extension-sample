package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.sample.order.web.OrderController.NewOrder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 严格模式(默认)下，每个请求必须恰好属于一个业务
 */
@EndToEndTest
public class BusinessMatchTest {

    @Autowired
    private RestTestClient http;
    @Autowired
    private JdbcClient jdbc;

    /**
     * 没有业务认领: 渠道没有对应的业务，或者业务码写错了。返回 422，订单没有保存
     */
    @Test
    public void testNoBusinessClaimsTheOrder() {
        expectRejected(OrderApi.newOrder("u-nobody", "mini-app", null, "100"), HttpStatus.UNPROCESSABLE_CONTENT, "NO_BUSINESS_MATCHED");
        expectRejected(new NewOrder("biz.typo", "u-nobody", "app", null, new BigDecimal("100")),
                HttpStatus.UNPROCESSABLE_CONTENT, "NO_BUSINESS_MATCHED");
        assertThat(jdbc.sql("select count(*) from orders where user_id = 'u-nobody'").query(Integer.class).single()).isZero();
    }

    /**
     * 直播间里的团购，直播和团购都认领。框架不会替应用挑一个，要修改其中一个业务的 match()
     */
    @Test
    public void testTwoBusinessesClaimTheOrder() {
        expectRejected(OrderApi.newOrder("u-1", "live-room", "g-2", "100"),
                HttpStatus.INTERNAL_SERVER_ERROR, "MULTIPLE_BUSINESSES_MATCHED");
    }

    /**
     * 收银台页面靠请求头识别业务，由框架自动绑定
     */
    @Test
    public void testTheStorefrontReadsTheBusinessFromTheHeader() {
        http.get().uri("/storefront/payment-methods").header("X-Biz-Code", "biz.live").exchange().expectStatus().isOk()
                .expectBody().json("[\"balance\", \"bank-card\", \"installment\"]");
        http.get().uri("/storefront/payment-methods").header("X-Biz-Code", "biz.retail").exchange().expectStatus().isOk()
                .expectBody().json("[\"balance\", \"bank-card\"]");
        http.get().uri("/storefront/payment-methods").exchange().expectStatus().isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT)
                .expectBody().jsonPath("$.detail").isEqualTo("NO_BUSINESS_MATCHED");
    }

    /**
     * 不使用扩展点的接口不在绑定范围内，不需要业务身份
     */
    @Test
    public void testOtherEndpointsNeedNoBusiness() {
        http.get().uri("/orders/no-such-order").exchange().expectStatus().isNotFound();
        http.get().uri("/actuator/health").exchange().expectStatus().isOk();
    }

    private void expectRejected(NewOrder order, HttpStatus status, String reason) {
        new OrderApi(http).post("/orders", order).expectStatus().isEqualTo(status)
                .expectBody().jsonPath("$.detail").isEqualTo(reason);
    }
}
