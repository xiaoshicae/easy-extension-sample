package io.github.xiaoshicae.extension.sample.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 订单全流程: 下单 → 支付 → 发货 → 退款
 * 扩展点、能力、业务都在这个类所在的包下，会被自动扫描，不需要 @ExtensionScan
 */
@EnableScheduling
@SpringBootApplication
public class OrderApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
    }
}
