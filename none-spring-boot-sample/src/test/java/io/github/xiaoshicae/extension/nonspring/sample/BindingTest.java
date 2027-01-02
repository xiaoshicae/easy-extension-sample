package io.github.xiaoshicae.extension.nonspring.sample;

import io.github.xiaoshicae.extension.core.ExtensionContext;
import io.github.xiaoshicae.extension.core.Resolution;
import io.github.xiaoshicae.extension.core.definition.BusinessDefinition;
import io.github.xiaoshicae.extension.core.exception.RegistrationException;
import io.github.xiaoshicae.extension.core.exception.ResolutionException;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 不使用 Spring 时，绑定、换线程、排查和装配的写法
 */
public class BindingTest {

    private final ExtensionContext<MyParam> context = ExtensionContext.<MyParam>builder()
            .extensionPoint(Ext1.class, Ext2.class, Ext3.class)
            .defaultImplementation(new ExtDefaultImpl())
            .ability(new AbilityX())
            .business(new BusinessA())
            .business(new BusinessB())
            .build();

    /**
     * 扩展点的代理可以一直持有，每次调用都使用当时绑定的业务
     */
    private final Ext1 ext1 = context.proxy(Ext1.class);

    /**
     * 绑定可以嵌套: 处理一个业务的请求时，临时以另一个业务执行一段代码，结束后恢复
     */
    @Test
    public void testBindingsNest() {
        context.runWith(new MyParam("biz-a"), () -> {
            assertEquals("BusinessA doSomething1", ext1.doSomething1());
            context.runWith(new MyParam("biz-b"), () -> assertEquals("BusinessB doSomething1", ext1.doSomething1()));
            assertEquals("BusinessA doSomething1", ext1.doSomething1());
        });
        assertFalse(context.isBound());
    }

    /**
     * 绑定属于线程，交给线程池的任务要包一层才能沿用
     */
    @Test
    public void testHandingTheBindingToAnotherThread() {
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            context.runWith(new MyParam("biz-b"), () -> {
                assertEquals("BusinessB doSomething1",
                        CompletableFuture.supplyAsync(ext1::doSomething1, context.executor(pool)).join());

                // 直接交给线程池: 那个线程上没有绑定
                Exception e = assertThrows(Exception.class, () -> CompletableFuture.supplyAsync(ext1::doSomething1, pool).join());
                assertEquals(ResolutionException.Reason.NO_BINDING, ((ResolutionException) e.getCause()).reason());
            });
        }
    }

    /**
     * Resolution 是不可变的快照，可以作为参数传给别的线程，在那里绑定
     */
    @Test
    public void testPassingTheResolutionAlong() throws Exception {
        Resolution resolution = context.resolve(new MyParam("biz-a::ability-x"));
        try (ExecutorService pool = Executors.newSingleThreadExecutor()) {
            assertEquals("BusinessA doSomething1", pool.submit(() -> context.callWith(resolution, ext1::doSomething1)).get());
        }
    }

    /**
     * 排查为什么选了某个实现
     */
    @Test
    public void testWhyThisImplementation() {
        Resolution resolution = context.resolve(new MyParam("biz-a"));
        assertEquals("app.business.a", resolution.trace().matchedBusinessCode());
        assertEquals("app.ability.x", resolution.trace().skippedAbilities().getFirst().code());     // 挂载了，但 match 返回 false
        assertEquals(ExtDefaultImpl.class, resolution.explain(Ext2.class).selected().implementationClass());
    }

    /**
     * 严格模式(默认): 没有业务匹配时报错
     */
    @Test
    public void testStrictMode() {
        ResolutionException e = assertThrows(ResolutionException.class, () -> context.resolve(new MyParam("unknown")));
        assertEquals(ResolutionException.Reason.NO_BUSINESS_MATCHED, e.reason());
    }

    /**
     * 不用注解声明业务: 业务来自配置文件或数据库时，启动时逐个注册
     */
    @Test
    public void testABusinessWithoutAnnotations() {
        ExtensionContext<MyParam> context = ExtensionContext.<MyParam>builder()
                .extensionPoint(Ext1.class, Ext2.class, Ext3.class)
                .defaultImplementation(new ExtDefaultImpl())
                .business(BusinessDefinition.of("app.business.d", param -> param.getName().contains("biz-d"),
                        (Ext1) () -> "BusinessD doSomething1"))
                .build();
        assertEquals("BusinessD doSomething1", context.callWith(new MyParam("biz-d"), () -> context.first(Ext1.class).doSomething1()));
    }

    /**
     * 装配有问题时 build() 就失败，例如挂载了没有注册的能力
     */
    @Test
    public void testAnInvalidSetupFailsAtOnce() {
        RegistrationException e = assertThrows(RegistrationException.class, () -> ExtensionContext.<MyParam>builder()
                .extensionPoint(Ext1.class, Ext2.class, Ext3.class)
                .defaultImplementation(new ExtDefaultImpl())
                .business(new BusinessA())
                .build());
        assertTrue(e.getMessage().contains("uses ability [app.ability.x] which is not registered"), e.getMessage());
    }
}
