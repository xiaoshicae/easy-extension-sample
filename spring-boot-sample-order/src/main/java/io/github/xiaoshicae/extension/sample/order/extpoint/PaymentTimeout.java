package io.github.xiaoshicae.extension.sample.order.extpoint;

import io.github.xiaoshicae.extension.core.annotation.ExtensionPoint;

import java.time.Duration;

/**
 * 下单后多久没有支付就关闭
 */
@ExtensionPoint(scenarios = "close_order")
public interface PaymentTimeout {
    Duration paymentTimeout();
}
