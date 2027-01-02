package io.github.xiaoshicae.extension.sample.order.extpoint;

import io.github.xiaoshicae.extension.core.annotation.ExtensionPoint;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.domain.RefundRejectedException;

/**
 * 退款前的检查，不抛异常就是同意。只有 void 方法，所以没有业务实现时一律同意
 */
@ExtensionPoint(scenarios = "refund")
public interface RefundPolicy {
    void checkRefund(Order order) throws RefundRejectedException;
}
