package io.github.xiaoshicae.extension.sample.order.business;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 直播间的成交播报
 */
@Component
public class LiveBoard {

    private final List<String> orderIds = new CopyOnWriteArrayList<>();

    public void announce(String orderId) {
        orderIds.add(orderId);
    }

    public List<String> announced() {
        return List.copyOf(orderIds);
    }
}
