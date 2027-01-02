package io.github.xiaoshicae.extension.sample.order.business;

import io.github.xiaoshicae.extension.core.annotation.Business;
import io.github.xiaoshicae.extension.core.annotation.Self;
import io.github.xiaoshicae.extension.core.interfaces.Matcher;
import io.github.xiaoshicae.extension.sample.order.ability.FullReduction;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.extpoint.FreightCalc;
import io.github.xiaoshicae.extension.sample.order.extpoint.OrderHook;
import io.github.xiaoshicae.extension.sample.order.extpoint.PaymentMethods;
import io.github.xiaoshicae.extension.sample.order.extpoint.PaymentTimeout;
import io.github.xiaoshicae.extension.sample.order.extpoint.WarehouseChoice;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

/**
 * 直播: 在直播间里下单
 * 从直播基地发货，5 分钟不支付就关闭，支付后在直播间播报
 */
@Business(code = LiveBusiness.CODE, abilities = {FullReduction.class, Self.class})
@RequiredArgsConstructor
public class LiveBusiness implements Matcher<Order>, FreightCalc, PaymentTimeout, PaymentMethods, WarehouseChoice, OrderHook {

    public static final String CODE = "biz.live";

    private final LiveBoard board;

    @Override
    public boolean match(Order order) {
        return order.belongsTo(CODE, o -> "live-room".equals(o.getChannel()));
    }

    @Override
    public BigDecimal calcFreight(Order order) {
        return new BigDecimal("6.00");
    }

    @Override
    public Duration paymentTimeout() {
        return Duration.ofMinutes(5);
    }

    @Override
    public List<String> paymentMethods() {
        return List.of("balance", "bank-card", "installment");
    }

    @Override
    public String chooseWarehouse(Order order) {
        return "live-base";
    }

    @Override
    public void onPaid(Order order) {
        board.announce(order.getId());
    }
}
