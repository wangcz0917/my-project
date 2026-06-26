package com.deskmedia.filter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static com.deskmedia.sm4.SM4Utils.decryptEcb;

@WebFilter
@Component
public class MyFilter implements Filter {

    @Value("${encrypt.is-global-encrypt-decrypt:false}")
    public Boolean isGlobalEncryptDecrypt;

    @Autowired
    public CustomAnnotationProcessor customAnnotationProcessor;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {

    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        if (isGlobalEncryptDecrypt){
            String contentType = request.getHeader("Content-Type");
            if (contentType != null) {
                if (contentType.startsWith("multipart")) {
                    customAnnotationProcessor.setAnnotationCache(request.getRequestURI());
                }
            }
            //文件类型不进行加解密，此处待定
            if (customAnnotationProcessor.getAnnotationCache().get(request.getRequestURI()) == null) {
                ServletInputStream inputStream = request.getInputStream();
                String body = IOUtils.toString(inputStream, StandardCharsets.UTF_8.name());
                JSONObject jsonObject = null;
                if (StrUtil.isBlank(body)) {
                    jsonObject = new JSONObject();
                } else if (!JSON.isValid(body)) {
                    jsonObject = new JSONObject();
                } else {
                    jsonObject = JSONObject.parseObject(body);
                }
                //JSONObject jsonObject = StrUtil.isBlank(body) ? new JSONObject() : JSONObject.parseObject(body);
                String data = null;
                try {
                    if (jsonObject.get("data")!=null){
                        data = decryptEcb(jsonObject.getString("data"));
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                if (JSON.isValidArray(data)){
                    JSONArray jsonArray = JSONArray.parseArray(data);
                    Map<String, String[]> newParams = new HashMap<>();
                    MyParameterRequestWrapper wrapRequest = new MyParameterRequestWrapper(request, newParams, jsonArray!=null?jsonArray.toJSONString():"{}");
                    request = wrapRequest;
                }else {
                    JSONObject relaData = JSONObject.parseObject(data);
                    Map<String, String[]> newParams = new HashMap<>();
                    if (relaData != null) {
                        if (relaData.get("contentType") != null) {
                            String dataType = relaData.getString("contentType");
                            if (dataType.equals("formData")) {
                                //将请求中已存在的参数赋值到newParams中
                                Map<String, String[]> finalNewParams = new HashMap<>();
                                relaData.keySet().forEach(key -> {
                                    Object value = relaData.get(key);
                                    finalNewParams.put(key, new String[]{value.toString()});
                                });
                                newParams = finalNewParams;
                            }
                        }
                    }

                    MyParameterRequestWrapper wrapRequest = new MyParameterRequestWrapper(request, newParams, relaData!=null?relaData.toJSONString():"{}");
                    request = wrapRequest;
                }
            }
        }

        //Map<String, String[]> parameterMap = request.getParameterMap();
        filterChain.doFilter(request, servletResponse);
    }

    @Override
    public void destroy() {

    }
}

