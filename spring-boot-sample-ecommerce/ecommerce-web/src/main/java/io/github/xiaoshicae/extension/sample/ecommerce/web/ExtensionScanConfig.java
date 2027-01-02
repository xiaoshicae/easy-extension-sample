package io.github.xiaoshicae.extension.sample.ecommerce.web;

import io.github.xiaoshicae.extension.spring.boot.autoconfigure.annotation.ExtensionScan;
import org.springframework.context.annotation.Configuration;

/**
 * 补充扫描范围: 扩展点、能力、业务分布在其他模块的包里
 * 写在单独的配置类上，不写在启动类上: @WebMvcTest 这类切片测试会执行启动类上的注解，但不加载框架，启动会失败
 */
@Configuration
@ExtensionScan(basePackages = "io.github.xiaoshicae.extension.sample.ecommerce")
public class ExtensionScanConfig {
}
