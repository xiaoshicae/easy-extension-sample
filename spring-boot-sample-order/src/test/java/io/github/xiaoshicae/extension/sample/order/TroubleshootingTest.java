package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.core.ExtensionContext;
import io.github.xiaoshicae.extension.core.Resolution;
import io.github.xiaoshicae.extension.core.trace.ResolveTrace;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.extpoint.FreightCalc;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 排查"这个订单为什么选了这个实现"。resolve() 只解析，不绑定，也不调用任何扩展点
 */
@SpringBootTest
public class TroubleshootingTest {

    @Test
    public void testWhyThisImplementation(@Autowired ExtensionContext<Order> context) {
        Order order = new Order();
        order.setChannel("app");
        order.setMemberLevel("SVIP");
        order.setAmount(new BigDecimal("100"));

        Resolution resolution = context.resolve(order);

        // 命中的业务、生效的能力(按优先级)、挂载了但没有生效的能力
        ResolveTrace trace = resolution.trace();
        assertThat(trace.matchedBusinessCode()).isEqualTo("biz.retail");
        assertThat(trace.chain()).extracting(ResolveTrace.ChainEntry::code)
                .containsExactly("biz.retail", "ability.svip-free-shipping", "ability.member-discount");
        assertThat(trace.skippedAbilities()).extracting(ResolveTrace.SkippedAbility::code)
                .containsExactly("ability.full-reduction");

        // 某个扩展点的候选，以及选中了哪一个
        assertThat(resolution.explain(FreightCalc.class).selected().code()).isEqualTo("ability.svip-free-shipping");
        assertThat(context.isBound()).isFalse();
    }
}
