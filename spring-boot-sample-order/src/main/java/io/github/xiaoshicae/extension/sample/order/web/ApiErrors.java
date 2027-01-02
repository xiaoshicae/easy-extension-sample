package io.github.xiaoshicae.extension.sample.order.web;

import io.github.xiaoshicae.extension.core.exception.ResolutionException;
import io.github.xiaoshicae.extension.sample.order.domain.OrderNotFoundException;
import io.github.xiaoshicae.extension.sample.order.domain.OrderRejectedException;
import io.github.xiaoshicae.extension.sample.order.domain.RefundRejectedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class ApiErrors {

    /**
     * 没有业务认领这个请求，是请求的问题，返回 422
     * 其他原因是代码的问题，返回 500: 多个业务同时匹配、没有绑定业务就调用了扩展点
     * 异常信息里可能有业务 code，只写日志，不返回给调用方
     */
    @ExceptionHandler
    ProblemDetail onResolutionFailed(ResolutionException e) {
        if (e.reason() == ResolutionException.Reason.NO_BUSINESS_MATCHED) {
            log.warn("no business for this request: {}", e.getMessage());
            return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.reason().name());
        }
        log.error("cannot use the extension points", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, e.reason().name());
    }

    @ExceptionHandler({OrderRejectedException.class, RefundRejectedException.class})
    ProblemDetail onRejected(Exception e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail onNotFound(OrderNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
