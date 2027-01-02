package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.service.OrderService.Quote;
import io.github.xiaoshicae.extension.sample.order.web.OrderController.NewOrder;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.math.BigDecimal;

/**
 * 测试用的客户端，只包装 HTTP 调用
 */
record OrderApi(RestTestClient http) {

    static NewOrder newOrder(String userId, String channel, String groupId, String amount) {
        return new NewOrder(null, userId, channel, groupId, new BigDecimal(amount));
    }

    RestTestClient.ResponseSpec post(String path, Object body) {
        RestTestClient.RequestBodySpec request = http.post().uri(path).contentType(MediaType.APPLICATION_JSON);
        return body == null ? request.exchange() : request.body(body).exchange();
    }

    Order place(NewOrder order) {
        return post("/orders", order).expectStatus().isCreated()
                .expectBody(Order.class).returnResult().getResponseBody();
    }

    Quote quote(NewOrder order) {
        return post("/orders/quote", order).expectStatus().isOk()
                .expectBody(Quote.class).returnResult().getResponseBody();
    }

    Order pay(Order order) {
        return post("/orders/" + order.getId() + "/pay", null).expectStatus().isOk()
                .expectBody(Order.class).returnResult().getResponseBody();
    }

    Order get(Order order) {
        return http.get().uri("/orders/" + order.getId()).exchange().expectStatus().isOk()
                .expectBody(Order.class).returnResult().getResponseBody();
    }
}
