package io.github.xiaoshicae.extension.sample.order.background;

import io.github.xiaoshicae.extension.core.ExtensionContext;
import io.github.xiaoshicae.extension.sample.order.domain.Order;
import io.github.xiaoshicae.extension.sample.order.domain.OrderRepository;
import io.github.xiaoshicae.extension.sample.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时任务: 一批订单属于不同的业务，逐个绑定
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CloseUnpaidOrdersJob {

    private final OrderRepository orders;
    private final OrderService service;
    private final ExtensionContext<Order> context;

    @Scheduled(fixedDelayString = "${order.close-job.interval}")
    public void run() {
        for (Order order : orders.findUnpaid()) {
            try {
                context.runWith(order, () -> service.closeIfExpired(order));
            } catch (RuntimeException e) {
                // 一个订单失败不影响其他订单，例如它的业务已经下线，绑定时会报 NO_BUSINESS_MATCHED
                log.warn("cannot close order {}", order.getId(), e);
            }
        }
    }
}
