package io.github.xiaoshicae.extension.sample.order.extpoint;

import io.github.xiaoshicae.extension.core.annotation.ExtensionPoint;
import io.github.xiaoshicae.extension.sample.order.domain.Order;

import java.math.BigDecimal;

/**
 * 运费，只取优先级最高的一个实现
 */
@ExtensionPoint(scenarios = "create_order")
public interface FreightCalc {
    BigDecimal calcFreight(Order order);
}
