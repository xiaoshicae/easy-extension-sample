package io.github.xiaoshicae.extension.sample.secondhand;

import io.github.xiaoshicae.extension.core.annotation.Business;
import io.github.xiaoshicae.extension.core.interfaces.Matcher;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.extpoint.WarehouseChoice;

/**
 * 二手: 卖家直接发货
 */
@Business(code = "biz.second-hand")
public class SecondHandBusiness implements Matcher<Order>, WarehouseChoice {

    @Override
    public boolean match(Order order) {
        return order.belongsTo("biz.second-hand", o -> "second-hand".equals(o.getChannel()));
    }

    @Override
    public String chooseWarehouse(Order order) {
        return "seller";
    }
}
