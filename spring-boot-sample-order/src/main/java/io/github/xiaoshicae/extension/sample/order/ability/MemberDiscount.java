package io.github.xiaoshicae.extension.sample.order.ability;

import io.github.xiaoshicae.extension.core.annotation.Ability;
import io.github.xiaoshicae.extension.core.interfaces.Matcher;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.extpoint.DiscountCalc;

import java.math.BigDecimal;
import java.util.Set;

/**
 * VIP 和 SVIP 立减 20
 */
@Ability(code = "ability.member-discount")
public class MemberDiscount implements Matcher<Order>, DiscountCalc {

    private static final Set<String> LEVELS = Set.of("VIP", "SVIP");

    @Override
    public boolean match(Order order) {
        return order.getMemberLevel() != null && LEVELS.contains(order.getMemberLevel());
    }

    @Override
    public BigDecimal calcDiscount(Order order) {
        return new BigDecimal("20.00");
    }
}
