package io.github.xiaoshicae.extension.sample.order.service;

import io.github.xiaoshicae.extension.core.ExtensionContext;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.domain.OrderRejectedException;
import io.github.xiaoshicae.extension.sample.order.domain.OrderRepository;
import io.github.xiaoshicae.extension.sample.order.domain.OrderStatus;
import io.github.xiaoshicae.extension.sample.order.domain.RefundRejectedException;
import io.github.xiaoshicae.extension.sample.order.extpoint.DiscountCalc;
import io.github.xiaoshicae.extension.sample.order.extpoint.FreightCalc;
import io.github.xiaoshicae.extension.sample.order.extpoint.OrderHook;
import io.github.xiaoshicae.extension.sample.order.extpoint.PaymentTimeout;
import io.github.xiaoshicae.extension.sample.order.extpoint.RefundPolicy;
import io.github.xiaoshicae.extension.sample.order.extpoint.WarehouseChoice;
import io.github.xiaoshicae.extension.spring.boot.autoconfigure.annotation.ExtensionInject;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * 订单流程。只调用扩展点，不知道、也不判断当前是哪个业务
 * 每个方法都要在绑定了业务的情况下调用，绑定由入口负责: 接口、消息监听、定时任务
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orders;
    private final ApplicationEventPublisher events;
    private final ExtensionContext<Order> context;
    private final AsyncTaskExecutor applicationTaskExecutor;

    @ExtensionInject
    private final FreightCalc freightCalc;
    @ExtensionInject
    private final List<DiscountCalc> discountCalcs;
    @ExtensionInject
    private final WarehouseChoice warehouseChoice;
    @ExtensionInject
    private final PaymentTimeout paymentTimeout;
    @ExtensionInject
    private final RefundPolicy refundPolicy;
    @ExtensionInject
    private final List<OrderHook> hooks;

    /**
     * 试算: 运费和优惠并行计算
     * 绑定属于当前线程，用 context.executor 包一层，线程池里的任务才能沿用当前的业务
     */
    public Quote quote(Order order) {
        Executor executor = context.executor(applicationTaskExecutor);
        CompletableFuture<BigDecimal> freight = CompletableFuture.supplyAsync(() -> freightCalc.calcFreight(order), executor);
        CompletableFuture<BigDecimal> discount = CompletableFuture.supplyAsync(() -> sumDiscount(order), executor);
        return new Quote(freight.join(), discount.join());
    }

    @Transactional
    public Order place(Order order) {
        order.setId(UUID.randomUUID().toString());
        order.setBizCode(context.current().trace().matchedBusinessCode());      // 记下识别出来的业务，后续流程都用它
        order.setFreight(freightCalc.calcFreight(order));
        order.setDiscount(sumDiscount(order));
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(Instant.now());
        orders.insert(order);
        hooks.forEach(hook -> hook.onPlaced(order));
        return order;
    }

    @Transactional
    public Order pay(Order order) {
        orders.changeStatus(order, OrderStatus.CREATED, OrderStatus.PAID);
        events.publishEvent(new OrderPaid(order));
        return order;
    }

    @Transactional
    public void ship(Order order) {
        order.setWarehouse(warehouseChoice.chooseWarehouse(order));
        orders.changeStatus(order, OrderStatus.PAID, OrderStatus.SHIPPED);
    }

    @Transactional
    public Order refund(Order order) throws RefundRejectedException {
        if (order.getStatus() != OrderStatus.PAID && order.getStatus() != OrderStatus.SHIPPED) {
            throw new OrderRejectedException("订单没有支付，不能退款");
        }
        refundPolicy.checkRefund(order);
        orders.changeStatus(order, order.getStatus(), OrderStatus.REFUNDED);
        return order;
    }

    @Transactional
    public void closeIfExpired(Order order) {
        if (order.getCreatedAt().plus(paymentTimeout.paymentTimeout()).isBefore(Instant.now())) {
            orders.changeStatus(order, OrderStatus.CREATED, OrderStatus.CLOSED);
        }
    }

    private BigDecimal sumDiscount(Order order) {
        return discountCalcs.stream().map(calc -> calc.calcDiscount(order)).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public record Quote(BigDecimal freight, BigDecimal discount) {
    }

    public record OrderPaid(Order order) {
    }
}
