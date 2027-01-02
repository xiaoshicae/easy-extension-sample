package io.github.xiaoshicae.extension.sample.order;

import io.github.xiaoshicae.extension.sample.order.extpoint.PaymentMethods;
import io.github.xiaoshicae.extension.sample.order.web.StorefrontController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

/**
 * 测试写法二: 只测试控制器。@WebMvcTest 不加载框架，扩展点从构造器注入，可以直接 mock
 */
@WebMvcTest(StorefrontController.class)
public class StorefrontControllerTest {

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private PaymentMethods paymentMethods;

    @Test
    public void testPaymentMethods() throws Exception {
        when(paymentMethods.paymentMethods()).thenReturn(List.of("coupon"));
        mvc.perform(get("/storefront/payment-methods")).andExpect(content().json("[\"coupon\"]"));
    }
}
