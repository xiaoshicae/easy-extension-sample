package io.github.xiaoshicae.extension.sample.ecommerce.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

/**
 * 切片测试: 只加载控制器，不加载框架，所以 @ExtensionInject 字段是 null
 * 能启动的前提是 @ExtensionScan 不写在启动类上，见 {@link ExtensionScanConfig}
 */
@WebMvcTest(OrderController.class)
public class OrderControllerSliceTest {

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private OrderNotifyService orderNotifyService;

    @Test
    public void testNotifyAsync() throws Exception {
        when(orderNotifyService.notifyChannelsAsync("AFTER_SALE")).thenReturn(CompletableFuture.completedFuture(List.of("SMS")));
        mvc.perform(post("/api/order/notify-async?notifyEvent=AFTER_SALE")).andExpect(content().string("异步通知渠道: [SMS]"));
    }
}
