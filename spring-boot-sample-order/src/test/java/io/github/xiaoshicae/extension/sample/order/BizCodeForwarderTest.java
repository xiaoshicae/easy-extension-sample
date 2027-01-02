package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.core.ExtensionContext;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.support.BizCodeForwarder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 调用下游服务: 业务码通过请求头传过去，下游识别出同一个业务。这里用应用自己的收银台接口当作下游
 */
@EndToEndTest
public class BizCodeForwarderTest {

    @Autowired
    private ExtensionContext<Order> context;
    @Autowired
    private BizCodeForwarder forwarder;
    @LocalServerPort
    private int port;

    @Test
    public void testTheDownstreamServiceSeesTheSameBusiness() {
        RestClient downstream = RestClient.builder().baseUrl("http://localhost:" + port).requestInterceptor(forwarder).build();
        Order order = new Order();
        order.setChannel("live-room");

        assertThat(context.callWith(order, () -> paymentMethods(downstream))).contains("installment");
        // 没有绑定业务时不带请求头，下游在严格模式下拒绝
        assertThatThrownBy(() -> paymentMethods(downstream)).isInstanceOf(HttpClientErrorException.UnprocessableContent.class);
    }

    private static String paymentMethods(RestClient downstream) {
        return downstream.get().uri("/storefront/payment-methods").retrieve().body(String.class);
    }
}
