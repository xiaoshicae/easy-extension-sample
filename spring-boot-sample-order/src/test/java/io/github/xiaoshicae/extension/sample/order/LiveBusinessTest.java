package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.sample.order.business.LiveBoard;
import io.github.xiaoshicae.extension.sample.order.business.LiveBusiness;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 测试写法一: 业务是普通的类，直接 new 出来测试，不需要 Spring 和框架
 */
public class LiveBusinessTest {

    private final LiveBusiness business = new LiveBusiness(new LiveBoard());

    /**
     * match() 要覆盖三种情况: 按渠道识别、订单上已有自己的业务码、订单上已有别的业务码
     */
    @Test
    public void testWhichOrdersBelongToTheBusiness() {
        assertThat(business.match(order(null, "live-room"))).isTrue();
        assertThat(business.match(order(null, "app"))).isFalse();
        assertThat(business.match(order("biz.live", "app"))).isTrue();
        assertThat(business.match(order("biz.retail", "live-room"))).isFalse();
    }

    private static Order order(String bizCode, String channel) {
        Order order = new Order();
        order.setBizCode(bizCode);
        order.setChannel(channel);
        return order;
    }
}
