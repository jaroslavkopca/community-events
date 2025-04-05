package cz.cvut.fel.infrastructure.request.advice;

import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@ControllerAdvice
public class ServiceResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class converterType) {
        return ServiceResponse.class.isAssignableFrom(returnType.getParameterType());
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType,
            MediaType contentType, Class converterType,
            ServerHttpRequest request, ServerHttpResponse response) {

        if (body instanceof ServiceResponse<?> sr) {
            response.setStatusCode(HttpStatus.valueOf(sr.getHttpStatus()));
        }

        return body;
    }

}
