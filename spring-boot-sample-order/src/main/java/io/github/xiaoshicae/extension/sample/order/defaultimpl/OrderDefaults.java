package io.github.xiaoshicae.extension.sample.order.defaultimpl;

import io.github.xiaoshicae.extension.core.annotation.DefaultImplementation;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.extpoint.DiscountCalc;
import io.github.xiaoshicae.extension.sample.order.extpoint.PaymentMethods;
import io.github.xiaoshicae.extension.sample.order.extpoint.PaymentTimeout;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

/**
 * 一个类可以兜底多个扩展点
 */
@DefaultImplementation
public class OrderDefaults implements DiscountCalc, PaymentTimeout, PaymentMethods {

    @Override
    public BigDecimal calcDiscount(Order order) {
        return BigDecimal.ZERO;
    }

    @Override
    public Duration paymentTimeout() {
        return Duration.ofMinutes(30);
    }

    @Override
    public List<String> paymentMethods() {
        return List.of("balance", "bank-card");
    }
}
