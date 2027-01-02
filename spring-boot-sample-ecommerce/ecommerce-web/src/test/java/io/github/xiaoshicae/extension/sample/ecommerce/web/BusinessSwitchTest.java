package io.github.xiaoshicae.extension.sample.ecommerce.web;

import io.github.xiaoshicae.extension.core.ExtensionContext;
import io.github.xiaoshicae.extension.core.catalog.BusinessInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 某个环境暂不接入一个业务: 用配置关闭，不需要去掉依赖
 */
@SpringBootTest(classes = Application.class, properties = "business.virtual-goods.enabled=false")
public class BusinessSwitchTest {

    @Test
    public void testABusinessCanBeSwitchedOff(@Autowired ExtensionContext<?> context) {
        assertThat(context.catalog().businesses()).extracting(BusinessInfo::code)
                .contains("biz.retail").doesNotContain("biz.virtual-goods");
    }
}
