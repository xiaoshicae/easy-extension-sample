package io.github.xiaoshicae.extension.sample.order.domain;

/**
 * 业务不同意退款。受检异常，由扩展点声明，原样从注入的扩展点抛出
 */
public class RefundRejectedException extends Exception {
    public RefundRejectedException(String message) {
        super(message);
    }
}
