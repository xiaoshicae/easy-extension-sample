package io.github.xiaoshicae.extension.partner.virtualgoods;

import io.github.xiaoshicae.extension.core.annotation.Business;
import io.github.xiaoshicae.extension.core.annotation.Self;
import io.github.xiaoshicae.extension.core.interfaces.Matcher;
import io.github.xiaoshicae.extension.sample.ecommerce.ability.VipCouponAbility;
import io.github.xiaoshicae.extension.sample.ecommerce.extpoint.FreightCalcExtension;
import io.github.xiaoshicae.extension.sample.ecommerce.extpoint.NotifyExtension;
import io.github.xiaoshicae.extension.sample.ecommerce.matchparam.OrderMatchParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 虚拟商品业务(充值卡、会员卡)
 * 特色: 没有物流，卡密通过短信发送；不支持退货(默认实现)
 * 由业务方在自己的仓库里开发，包名和平台无关，见 VirtualGoodsAutoConfiguration
 */
@Business(code = VirtualGoodsBusiness.CODE, abilities = {VipCouponAbility.class, Self.class})
public class VirtualGoodsBusiness implements Matcher<OrderMatchParam>, FreightCalcExtension, NotifyExtension {

    public static final String CODE = "biz.virtual-goods";

    @Override
    public boolean match(OrderMatchParam param) {
        return "virtual".equals(param.getBizCode());
    }

    @Override
    public BigDecimal calcFreight(String shippingProvince, int itemCount) {
        return BigDecimal.ZERO;
    }

    @Override
    public List<String> getNotifyChannels(String notifyEvent) {
        return List.of("SMS");
    }
}
