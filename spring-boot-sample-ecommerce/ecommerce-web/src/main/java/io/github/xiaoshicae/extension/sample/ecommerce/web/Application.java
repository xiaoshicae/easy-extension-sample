package io.github.xiaoshicae.extension.sample.ecommerce.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 电商下单流程示例
 * Admin: http://127.0.0.1:8080/easy-extension-admin
 * 应用包(web)下的类会自动扫描；扩展点、能力、业务分布在其他模块的包里，见 {@link ExtensionScanConfig}
 */
@SpringBootApplication
@EnableAsync
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
