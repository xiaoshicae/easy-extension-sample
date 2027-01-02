package io.github.xiaoshicae.extension.sample.order.background;

import io.github.xiaoshicae.extension.core.ExtensionContext;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.domain.OrderRepository;
import io.github.xiaoshicae.extension.sample.order.domain.OrderStatus;
import io.github.xiaoshicae.extension.sample.order.extpoint.OrderHook;
import io.github.xiaoshicae.extension.sample.order.service.OrderService;
import io.github.xiaoshicae.extension.spring.boot.autoconfigure.annotation.ExtensionInject;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

/**
 * 支付之后: 通过消息异步发货，并执行各业务的钩子
 */
@Component
@RequiredArgsConstructor
public class OrderPaidListener {

    static final String QUEUE = "order-paid";

    private final JmsClient jms;
    private final OrderRepository orders;
    private final OrderService service;
    private final ExtensionContext<Order> context;

    @ExtensionInject
    private final List<OrderHook> hooks;

    /**
     * 支付的事务提交后执行，和支付在同一个线程
     * 能直接调用扩展点，是因为入口的绑定包在事务外面。反过来在事务里面绑定的话，提交时绑定已经结束
     * 先发消息: 这里抛出的异常 Spring 只打印日志，钩子失败不能影响发货
     * 进程在提交之后、发送之前退出时，消息会丢失，实际项目要用本地消息表等方式保证
     */
    @TransactionalEventListener
    public void afterCommit(OrderService.OrderPaid event) {
        jms.destination(QUEUE).send(event.order().getId());
        hooks.forEach(hook -> hook.onPaid(event.order()));
    }

    /**
     * 消费消息: 和接口一样，查出订单再绑定
     */
    @JmsListener(destination = QUEUE)
    public void ship(String orderId) {
        Order order = orders.get(orderId);
        if (order.getStatus() == OrderStatus.PAID) {        // 消息可能重复，订单也可能已经退款
            context.runWith(order, () -> service.ship(order));
        }
    }
}
