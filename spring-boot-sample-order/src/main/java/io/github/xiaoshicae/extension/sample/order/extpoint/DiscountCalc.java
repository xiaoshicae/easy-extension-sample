package io.github.xiaoshicae.extension.sample.order.extpoint;

import io.github.xiaoshicae.extension.core.annotation.ExtensionPoint;
import io.github.xiaoshicae.extension.sample.order.domain.Order;

import java.math.BigDecimal;

/**
 * 优惠，所有生效的实现相加。默认实现也参与相加，所以要返回 0
 */
@ExtensionPoint(scenarios = "create_order")
public interface DiscountCalc {
    BigDecimal calcDiscount(Order order);
}
