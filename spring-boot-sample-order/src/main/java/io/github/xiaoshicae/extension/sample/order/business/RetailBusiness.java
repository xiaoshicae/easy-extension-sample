package io.github.xiaoshicae.extension.sample.order.business;

import io.github.xiaoshicae.extension.core.annotation.Business;
import io.github.xiaoshicae.extension.core.interfaces.Matcher;
import io.github.xiaoshicae.extension.sample.order.ability.FullReduction;
import io.github.xiaoshicae.extension.sample.order.ability.MemberDiscount;
import io.github.xiaoshicae.extension.sample.order.ability.SvipFreeShipping;
import io.github.xiaoshicae.extension.sample.order.domain.Order;

/**
 * 零售: 在 App 里直接下单
 * 没有自己的实现，只挂载能力，其余都用默认实现
 */
@Business(code = RetailBusiness.CODE, abilities = {SvipFreeShipping.class, MemberDiscount.class, FullReduction.class})
public class RetailBusiness implements Matcher<Order> {

    public static final String CODE = "biz.retail";

    @Override
    public boolean match(Order order) {
        return order.belongsTo(CODE, o -> "app".equals(o.getChannel()) && o.getGroupId() == null);
    }
}
