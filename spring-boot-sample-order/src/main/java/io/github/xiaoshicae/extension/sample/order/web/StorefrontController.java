package io.github.xiaoshicae.extension.sample.order.web;

import io.github.xiaoshicae.extension.sample.order.extpoint.PaymentMethods;
import io.github.xiaoshicae.extension.spring.boot.autoconfigure.annotation.ExtensionInject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 收银台页面: 还没有订单，业务来自请求头 X-Biz-Code，框架已经绑定好，直接调用扩展点
 */
@RestController
public class StorefrontController {

    private final PaymentMethods paymentMethods;

    public StorefrontController(@ExtensionInject PaymentMethods paymentMethods) {
        this.paymentMethods = paymentMethods;
    }

    @GetMapping("/storefront/payment-methods")
    public List<String> paymentMethods() {
        return paymentMethods.paymentMethods();
    }
}
