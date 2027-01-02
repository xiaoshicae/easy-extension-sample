package io.github.xiaoshicae.extension.sample.order.ability;

import io.github.xiaoshicae.extension.core.annotation.Ability;
import io.github.xiaoshicae.extension.core.interfaces.Matcher;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.extpoint.FreightCalc;

import java.math.BigDecimal;

/**
 * SVIP 包邮
 */
@Ability(code = "ability.svip-free-shipping")
public class SvipFreeShipping implements Matcher<Order>, FreightCalc {

    @Override
    public boolean match(Order order) {
        return "SVIP".equals(order.getMemberLevel());
    }

    @Override
    public BigDecimal calcFreight(Order order) {
        return BigDecimal.ZERO;
    }
}
