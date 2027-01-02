package io.github.xiaoshicae.extension.sample.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 管理后台: 默认关闭，只在 ops 环境启用，并且要登录
 */
@EndToEndTest
@ActiveProfiles("ops")
@TestPropertySource(properties = "ADMIN_PASSWORD=for-test-only")
public class AdminTest {

    private static final String BUSINESSES = "/easy-extension-admin/easy-extension-api/businesses";

    /**
     * 源码和注释来自编译时生成的 metadata.json，和 Lombok 同时使用时也是原始的源码
     */
    @Test
    public void testTheAdminAsksForThePassword(@Autowired RestTestClient http) {
        http.get().uri(BUSINESSES).exchange().expectStatus().isUnauthorized();

        String businesses = http.get().uri(BUSINESSES).headers(headers -> headers.setBasicAuth("ops", "for-test-only"))
                .exchange().expectStatus().isOk().expectBody(String.class).returnResult().getResponseBody();
        assertThat(businesses).contains("biz.live", "biz.retail", "biz.group-buy", "@RequiredArgsConstructor", "从直播基地发货");
    }

    /**
     * 忘了设置密码时启动失败，而不是以没有认证的方式启动
     */
    @Test
    public void testAMissingPasswordFailsTheStartup() {
        assertThatThrownBy(() -> new SpringApplicationBuilder(OrderApplication.class).profiles("ops").run("--server.port=0"))
                .rootCause().hasMessageContaining("easy-extension.admin.auth.basic.password");
    }

    @Test
    public void testTheAdminIsOffByDefault() {
        try (ConfigurableApplicationContext app = new SpringApplicationBuilder(OrderApplication.class).run("--server.port=0")) {
            RestTestClient http = RestTestClient.bindToServer()
                    .baseUrl("http://localhost:" + app.getEnvironment().getProperty("local.server.port")).build();
            http.get().uri("/easy-extension-admin").exchange().expectStatus().isNotFound();
            http.get().uri(BUSINESSES).exchange().expectStatus().isNotFound();
        }
    }
}
