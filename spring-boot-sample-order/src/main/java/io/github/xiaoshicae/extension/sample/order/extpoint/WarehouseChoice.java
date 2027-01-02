package io.github.xiaoshicae.extension.sample.order.extpoint;

import io.github.xiaoshicae.extension.core.annotation.ExtensionPoint;
import io.github.xiaoshicae.extension.sample.order.domain.Order;

/**
 * 从哪个仓库发货
 */
@ExtensionPoint(scenarios = "fulfillment")
public interface WarehouseChoice {
    String chooseWarehouse(Order order);
}
