package io.github.xiaoshicae.extension.sample.order.domain;

/**
 * 操作不符合订单当前的状态或业务的规则
 */
public class OrderRejectedException extends RuntimeException {
    public OrderRejectedException(String message) {
        super(message);
    }
}
