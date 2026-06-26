package com.deskmedia.filter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import static com.deskmedia.sm4.SM4Utils.encryptEcb;

/**
 * 响应加解密拦截器
 *
 * @author lyk
 */
@Component
@ControllerAdvice
public class ResponseHandler implements ResponseBodyAdvice<Object> {

    @Value("${encrypt.is-global-encrypt-decrypt:false}")
    public Boolean isGlobalEncryptDecrypt;

    @Autowired
    private CustomAnnotationProcessor customAnnotationProcessor;

    // 这里假设你希望只有某些特定的 Controller 或方法走这个处理器
    @Override
    public boolean supports(MethodParameter methodParameter, Class<? extends HttpMessageConverter<?>> aClass) {
        if (!isGlobalEncryptDecrypt) {
            return false;
        }
        // 获取请求路径
        String requestPath = null;
        if (methodParameter.getExecutable().getName().equals("error")) {
            return false;
        }
        if (methodParameter.getExecutable().getDeclaringClass().getAnnotation(RequestMapping.class).value().length > 0) {
            requestPath = "/" + methodParameter.getExecutable().getDeclaringClass().getAnnotation(RequestMapping.class).value()[0] +
                    new HandlerMethod(methodParameter.getDeclaringClass(), methodParameter.getMethod()).getMethodAnnotation(RequestMapping.class).value()[0];
        } else {
            requestPath = new HandlerMethod(methodParameter.getDeclaringClass(), methodParameter.getMethod()).getMethodAnnotation(RequestMapping.class).value()[0];
        }
        if (customAnnotationProcessor.getAnnotationCache().get(requestPath) != null) {
            return false;
        }
        //这里再配置不需要加解密的接口，配置上自定义注解
        return true;
    }

    /**
     * 响应加密
     */
    @Override
    public Object beforeBodyWrite(Object body, MethodParameter methodParameter, MediaType mediaType, Class<? extends HttpMessageConverter<?>> aClass, ServerHttpRequest request, ServerHttpResponse serverHttpResponse) {
        String data = null;
        try {
            data = JSON.toJSONString(body);
        } catch (Exception e) {
            data = body.toString();
        }
        String encrypt = encryptEcb(data);

        JSONObject json = new JSONObject();
        json.put("result", encrypt);
        // 进行加密
        return json;
    }
}
