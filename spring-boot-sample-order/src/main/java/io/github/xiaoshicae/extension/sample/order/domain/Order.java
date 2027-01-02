package io.github.xiaoshicae.extension.sample.order.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.function.Predicate;

/**
 * 订单，同时也是匹配参数: 业务和能力的 match() 只看订单上已有的字段
 */
@Data
public class Order {

    private String id;

    /**
     * 业务码。由调用方传入，或在下单时由各业务的 match() 算出来，之后存在订单上
     */
    private String bizCode;

    private String userId;

    /**
     * 下单时的会员等级。能力每次绑定都会重新判断，存下来才能保证后续流程和下单时一致
     */
    private String memberLevel;

    /**
     * 下单渠道: app, live-room(直播间)
     */
    private String channel;

    /**
     * 团号，不是团购订单时为 null
     */
    private String groupId;

    private BigDecimal amount;
    private BigDecimal freight;
    private BigDecimal discount;
    private String warehouse;
    private OrderStatus status;
    private Instant createdAt;

    /**
     * 订单是否属于某个业务，每个业务的 match() 都调用它
     * 订单上已经有业务码时只比较业务码；还没有时，才用业务自己的规则判断
     */
    public boolean belongsTo(String code, Predicate<Order> rule) {
        return bizCode != null ? bizCode.equals(code) : rule.test(this);
    }
}
