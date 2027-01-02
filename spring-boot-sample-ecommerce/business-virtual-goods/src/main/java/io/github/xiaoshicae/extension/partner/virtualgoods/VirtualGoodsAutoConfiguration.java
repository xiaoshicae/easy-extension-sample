package io.github.xiaoshicae.extension.partner.virtualgoods;

import io.github.xiaoshicae.extension.spring.boot.autoconfigure.annotation.ExtensionScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

/**
 * 业务 jar 自带的自动配置: 平台加上依赖就接入，不需要修改平台的扫描范围。@ExtensionScan 总会扫描它所在的包
 * 平台可以用 business.virtual-goods.enabled=false 关闭这个业务
 */
@AutoConfiguration
@ConditionalOnProperty(name = "business.virtual-goods.enabled", havingValue = "true", matchIfMissing = true)
@ExtensionScan
public class VirtualGoodsAutoConfiguration {
}
