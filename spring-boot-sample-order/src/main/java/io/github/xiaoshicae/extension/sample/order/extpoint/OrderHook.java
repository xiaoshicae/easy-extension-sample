package io.github.xiaoshicae.extension.sample.order.extpoint;

import io.github.xiaoshicae.extension.core.annotation.ExtensionPoint;
import io.github.xiaoshicae.extension.sample.order.domain.Order;

/**
 * 订单流程里的钩子，业务只覆盖自己关心的方法
 * 所有方法都返回 void，框架会提供空的默认实现，不需要自己写
 */
@ExtensionPoint(scenarios = {"create_order", "payment"})
public interface OrderHook {

    /**
     * 订单已保存、事务未提交。抛出异常时，订单一起回滚
     */
    default void onPlaced(Order order) {
    }

    /**
     * 支付的事务已提交
     */
    default void onPaid(Order order) {
    }
}
