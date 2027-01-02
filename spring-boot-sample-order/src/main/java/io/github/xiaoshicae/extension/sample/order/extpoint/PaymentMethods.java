package io.github.xiaoshicae.extension.sample.order.extpoint;

import io.github.xiaoshicae.extension.core.annotation.ExtensionPoint;

import java.util.List;

/**
 * 收银台展示的支付方式。这时还没有订单，业务由请求头识别
 */
@ExtensionPoint(scenarios = "checkout_page")
public interface PaymentMethods {
    List<String> paymentMethods();
}
