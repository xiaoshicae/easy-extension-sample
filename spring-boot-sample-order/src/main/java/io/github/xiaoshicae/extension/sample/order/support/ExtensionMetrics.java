package io.github.xiaoshicae.extension.sample.order.support;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.lang.reflect.Proxy;

/**
 * 记录每个扩展点实现的调用次数和耗时，见 /actuator/metrics/extension.calls
 * 注入的扩展点是代理，它和实现都是 Spring Bean，所以一次调用会进入切面两次。这里跳过代理，只统计实现
 */
@Aspect
@Component
@RequiredArgsConstructor
public class ExtensionMetrics {

    private final MeterRegistry registry;

    @Around("execution(* io.github.xiaoshicae.extension.sample.order.extpoint.*.*(..))")
    public Object record(ProceedingJoinPoint call) throws Throwable {
        Class<?> implementation = call.getTarget().getClass();
        if (Proxy.isProxyClass(implementation)) {
            return call.proceed();
        }
        Timer.Sample sample = Timer.start(registry);
        try {
            return call.proceed();
        } finally {
            sample.stop(registry.timer("extension.calls",
                    "method", call.getSignature().getName(),
                    "implementation", nameOf(implementation)));
        }
    }

    /**
     * lambda 的类名每次启动都不同，只保留定义它的类
     */
    private static String nameOf(Class<?> implementation) {
        String name = implementation.getSimpleName();
        int lambda = name.indexOf("$$Lambda");
        return lambda < 0 ? name : name.substring(0, lambda);
    }
}
