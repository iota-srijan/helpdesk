package dev.helpdesk.sql;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * Adds X-Query-Count to every API response. The filter cannot do this: once the
 * body has been written, it is too late to add a header.
 */
@RestControllerAdvice
public class QueryCountHeader implements ResponseBodyAdvice<Object> {

    public static final String NAME = "X-Query-Count";

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType contentType,
                                  Class<? extends HttpMessageConverter<?>> converterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        response.getHeaders().set(NAME, String.valueOf(QueryLog.statements().size()));
        return body;
    }
}
