package io.github.xiaoshicae.extension.sample.order.defaultimpl;

import io.github.xiaoshicae.extension.core.annotation.DefaultImplementation;
import io.github.xiaoshicae.extension.sample.order.extpoint.WarehouseChoice;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 只有一个方法的扩展点，默认实现可以写成 lambda
 */
@Configuration
public class LambdaDefaults {

    @Bean
    @DefaultImplementation
    WarehouseChoice centralWarehouse() {
        return order -> "central";
    }
}
