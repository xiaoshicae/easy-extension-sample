package io.github.xiaoshicae.extension.sample.order.domain;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String id) {
        super("订单 " + id + " 不存在");
    }
}
