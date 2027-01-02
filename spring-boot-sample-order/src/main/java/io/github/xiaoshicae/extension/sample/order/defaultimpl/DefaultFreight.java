package io.github.xiaoshicae.extension.sample.order.defaultimpl;

import io.github.xiaoshicae.extension.core.annotation.DefaultImplementation;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.extpoint.FreightCalc;

import java.math.BigDecimal;

@DefaultImplementation
public class DefaultFreight implements FreightCalc {
    @Override
    public BigDecimal calcFreight(Order order) {
        return new BigDecimal("10.00");
    }
}
