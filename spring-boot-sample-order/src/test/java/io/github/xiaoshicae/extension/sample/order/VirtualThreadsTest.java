package io.github.xiaoshicae.extension.sample.order;

import org.springframework.test.context.TestPropertySource;

/**
 * 同样的测试，请求和线程池任务都跑在虚拟线程上
 */
@EndToEndTest
@TestPropertySource(properties = "spring.threads.virtual.enabled=true")
public class VirtualThreadsTest extends ConcurrencyTest {
}
