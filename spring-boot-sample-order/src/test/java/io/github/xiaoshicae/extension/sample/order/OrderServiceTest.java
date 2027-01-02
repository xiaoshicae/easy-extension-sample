package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.core.ExtensionContext;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.extpoint.FreightCalc;
import io.github.xiaoshicae.extension.sample.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 测试写法三: 启动完整的应用，用 callWith 指定业务；不想执行的扩展点用 @MockitoBean 替换
 * 替换的是注入的单个 X，List&lt;X&gt; 里仍然是原来的实现
 */
@SpringBootTest
public class OrderServiceTest {

    @Autowired
    private ExtensionContext<Order> context;
    @Autowired
    private OrderService service;
    @MockitoBean
    private FreightCalc freightCalc;

    @Test
    public void testQuoteWithAFixedFreight() {
        when(freightCalc.calcFreight(any())).thenReturn(new BigDecimal("1.23"));
        Order order = new Order();
        order.setBizCode("biz.retail");
        order.setAmount(new BigDecimal("600"));

        OrderService.Quote quote = context.callWith(order, () -> service.quote(order));

        assertThat(quote.freight()).isEqualByComparingTo("1.23");
        assertThat(quote.discount()).isEqualByComparingTo("50");
    }
}
