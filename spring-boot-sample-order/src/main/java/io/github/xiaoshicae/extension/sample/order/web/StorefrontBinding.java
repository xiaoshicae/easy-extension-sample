package io.github.xiaoshicae.extension.sample.order.web;

import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.support.BizCodeForwarder;
import io.github.xiaoshicae.extension.spring.boot.autoconfigure.web.MatcherParamResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 只对 easy-extension.session-include-path-patterns 里的路径生效
 */
@Configuration
public class StorefrontBinding {

    /**
     * 一个应用只有一种匹配参数，所以返回的也是 Order，只填业务码
     */
    @Bean
    MatcherParamResolver<Order> matcherParamResolver() {
        return request -> {
            Order order = new Order();
            order.setBizCode(request.getHeader(BizCodeForwarder.HEADER));
            return order;
        };
    }
}
