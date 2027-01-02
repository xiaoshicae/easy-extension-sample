package io.github.xiaoshicae.extension.sample.order.web;

import io.github.xiaoshicae.extension.core.Binding;
import io.github.xiaoshicae.extension.core.ExtensionContext;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.domain.OrderRepository;
import io.github.xiaoshicae.extension.sample.order.domain.RefundRejectedException;
import io.github.xiaoshicae.extension.sample.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * 订单接口。业务身份在请求体或数据库的订单里，所以拿到订单之后自己绑定，写法都一样
 */
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final ExtensionContext<Order> context;
    private final OrderService service;
    private final OrderRepository orders;

    /**
     * 下单: 订单上还没有业务码，由各业务的 match() 识别；调用方传了业务码时直接使用
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order place(@RequestBody NewOrder request) {
        Order order = toOrder(request);
        return context.callWith(order, () -> service.place(order));
    }

    @PostMapping("/quote")
    public OrderService.Quote quote(@RequestBody NewOrder request) {
        Order order = toOrder(request);
        return context.callWith(order, () -> service.quote(order));
    }

    /**
     * 支付: 订单上已经有业务码，不再重新识别
     */
    @PostMapping("/{id}/pay")
    public Order pay(@PathVariable String id) {
        Order order = orders.get(id);
        return context.callWith(order, () -> service.pay(order));
    }

    /**
     * 退款: 会抛受检异常的代码，用 try-with-resources 绑定
     */
    @PostMapping("/{id}/refund")
    public Order refund(@PathVariable String id) throws RefundRejectedException {
        Order order = orders.get(id);
        try (Binding ignored = context.bind(order)) {
            return service.refund(order);
        }
    }

    /**
     * 查询: 不使用扩展点，不需要绑定
     */
    @GetMapping("/{id}")
    public Order get(@PathVariable String id) {
        return orders.get(id);
    }

    private Order toOrder(NewOrder request) {
        Order order = new Order();
        order.setBizCode(request.bizCode());
        order.setUserId(request.userId());
        order.setMemberLevel(orders.memberLevelOf(request.userId()));       // 会员等级由服务端查，不能由调用方传
        order.setChannel(request.channel());
        order.setGroupId(request.groupId());
        order.setAmount(request.amount());
        return order;
    }

    /**
     * 只包含调用方可以决定的内容。业务码决定了价格规则，只应由可信的上游系统传，面向用户的接口不要开放
     */
    public record NewOrder(String bizCode, String userId, String channel, String groupId, BigDecimal amount) {
    }
}
