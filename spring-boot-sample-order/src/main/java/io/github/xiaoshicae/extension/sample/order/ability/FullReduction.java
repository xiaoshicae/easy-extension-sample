package io.github.xiaoshicae.extension.sample.order.ability;

import io.github.xiaoshicae.extension.core.annotation.Ability;
import io.github.xiaoshicae.extension.core.interfaces.Matcher;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.extpoint.DiscountCalc;

import java.math.BigDecimal;

/**
 * 满 500 减 50
 */
@Ability(code = "ability.full-reduction")
public class FullReduction implements Matcher<Order>, DiscountCalc {

    private static final BigDecimal THRESHOLD = new BigDecimal("500");

    @Override
    public boolean match(Order order) {
        // 收银台页面的请求只有业务码、没有金额，所以要判空
        return order.getAmount() != null && order.getAmount().compareTo(THRESHOLD) >= 0;
    }

    @Override
    public BigDecimal calcDiscount(Order order) {
        return new BigDecimal("50.00");
    }
}
