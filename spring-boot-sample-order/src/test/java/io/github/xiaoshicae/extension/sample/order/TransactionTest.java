package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.core.ExtensionContext;
import io.github.xiaoshicae.extension.sample.order.business.LiveBoard;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.domain.OrderRepository;
import io.github.xiaoshicae.extension.sample.order.domain.OrderStatus;
import io.github.xiaoshicae.extension.sample.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

/**
 * 支付的事务提交之后，在监听器里调用扩展点
 */
@SpringBootTest
public class TransactionTest {

    @Autowired
    private ExtensionContext<Order> context;
    @Autowired
    private OrderService service;
    @Autowired
    private TransactionTemplate transaction;
    @Autowired
    private OrderRepository orders;
    @MockitoSpyBean
    private LiveBoard board;

    /**
     * 绑定要包在事务外面: 监听器在提交时才执行，绑定那时必须还在
     */
    @Test
    public void testTheBindingHasToEncloseTheTransaction() {
        Order good = placeLiveOrder();
        context.runWith(good, () -> transaction.executeWithoutResult(status -> service.pay(good)));
        assertThat(board.announced()).contains(good.getId());

        // 反过来写: 支付成功，但是监听器里已经没有绑定，调用钩子时报 NO_BINDING。Spring 只打印错误日志，调用方不会收到异常
        Order bad = placeLiveOrder();
        transaction.executeWithoutResult(status -> context.runWith(bad, () -> service.pay(bad)));
        assertThat(board.announced()).doesNotContain(bad.getId());
    }

    @Test
    public void testAFailingHookDoesNotStopTheShipping() {
        doThrow(new IllegalStateException("the board is down")).when(board).announce(any());
        Order order = placeLiveOrder();

        context.runWith(order, () -> service.pay(order));

        await().until(() -> orders.get(order.getId()).getStatus() == OrderStatus.SHIPPED);
    }

    private Order placeLiveOrder() {
        Order order = new Order();
        order.setUserId("u-1");
        order.setMemberLevel("NORMAL");
        order.setChannel("live-room");
        order.setAmount(new BigDecimal("100"));
        return context.callWith(order, () -> service.place(order));
    }
}
