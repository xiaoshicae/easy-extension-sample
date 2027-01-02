package io.github.xiaoshicae.extension.sample.order.support;

import io.github.xiaoshicae.extension.core.ExtensionContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 调用下游服务时带上当前的业务码，下游的业务用 match() 认领它
 * 跨进程只传业务码: Resolution 是进程内的快照，不能序列化
 */
@Component
@RequiredArgsConstructor
public class BizCodeForwarder implements ClientHttpRequestInterceptor {

    public static final String HEADER = "X-Biz-Code";

    private final ExtensionContext<?> context;

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        if (context.isBound()) {
            request.getHeaders().set(HEADER, context.current().trace().matchedBusinessCode());
        }
        return execution.execute(request, body);
    }
}
