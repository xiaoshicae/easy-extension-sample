package io.github.xiaoshicae.extension.sample.order.business;

import io.github.xiaoshicae.extension.core.annotation.Business;
import io.github.xiaoshicae.extension.core.interfaces.Matcher;
import io.github.xiaoshicae.extension.sample.order.defaultimpl.DefaultFreight;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.domain.OrderRejectedException;
import io.github.xiaoshicae.extension.sample.order.domain.RefundRejectedException;
import io.github.xiaoshicae.extension.sample.order.extpoint.FreightCalc;
import io.github.xiaoshicae.extension.sample.order.extpoint.OrderHook;
import io.github.xiaoshicae.extension.sample.order.extpoint.RefundPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.math.BigDecimal;

/**
 * 团购: 3 人成团，成团后不能退款
 * 业务可以像普通的 Bean 一样注入依赖、读写自己的表
 */
@Business(code = GroupBuyBusiness.CODE)
@RequiredArgsConstructor
public class GroupBuyBusiness implements Matcher<Order>, FreightCalc, OrderHook, RefundPolicy {

    public static final String CODE = "biz.group-buy";

    private static final int GROUP_SIZE = 3;

    private final JdbcClient jdbc;

    /**
     * 在默认实现的基础上修改时，按类注入默认实现。注入 FreightCalc 得到的会是自己，造成无限递归
     */
    private final DefaultFreight defaultFreight;

    @Override
    public boolean match(Order order) {
        return order.belongsTo(CODE, o -> o.getGroupId() != null);
    }

    @Override
    public BigDecimal calcFreight(Order order) {
        return defaultFreight.calcFreight(order).divide(new BigDecimal("2"));
    }

    @Override
    public void onPlaced(Order order) {
        int members = countMembers(order);
        if (members >= GROUP_SIZE) {
            throw new OrderRejectedException("团 " + order.getGroupId() + " 已满");
        }
        jdbc.sql("insert into group_member (group_id, seat, order_id) values (?, ?, ?)")
                .params(order.getGroupId(), members + 1, order.getId())
                .update();
    }

    @Override
    public void checkRefund(Order order) throws RefundRejectedException {
        if (countMembers(order) >= GROUP_SIZE) {
            throw new RefundRejectedException("已经成团，不能退款");
        }
    }

    private int countMembers(Order order) {
        return jdbc.sql("select count(*) from group_member where group_id = ?").param(order.getGroupId())
                .query(Integer.class).single();
    }
}
