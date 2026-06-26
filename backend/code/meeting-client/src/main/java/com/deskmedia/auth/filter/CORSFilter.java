package com.deskmedia.auth.filter;

import com.deskmedia.base.ConstKit;
import com.deskmedia.scheduler.utils.SpringContextUtil;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CORSFilter implements Filter {

    private static final List<String> ALLOW_HEADERS = new ArrayList<>();

    static {
        //一些常见的请求头
        ALLOW_HEADERS.addAll(Arrays.asList("Origin,Access-Control-Allow-Headers, No-Cache, X-Requested-With, If-Modified-Since,fileName, Pragma, Last-Modified, Cache-Control, Expires, Content-Type, Authorization".split(",")));
        //自定义业务相关请求头
        ALLOW_HEADERS.add(ConstKit.HEADER_AUTH_CODE);
        ALLOW_HEADERS.add(ConstKit.HEADER_X_ORIGINS);
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletResponse response = (HttpServletResponse) res;
        HttpServletRequest request = (HttpServletRequest) req;

        String origin = request.getHeader(ConstKit.HEADER_X_ORIGINS);
        String origins = SpringContextUtil.getOrigins();
        String methods = SpringContextUtil.getMethods();
        // 升降器调用接口前会先发送OPTIONS请求，因此这里先将OPTIONS请求放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Access-Control-Max-Age", "3600");
            response.setHeader("Access-Control-Allow-Headers", ALLOW_HEADERS.stream().map(String::valueOf).collect(Collectors.joining(",")));
            chain.doFilter(req, res);
        } else if (origins.equals("*") || Arrays.asList(methods.split(",")).contains(request.getMethod().toLowerCase())
                || request.getRequestURI().indexOf("slicing") != -1
                || request.getRequestURI().indexOf("error") != -1
                || (request.getMethod().toLowerCase().equals("get") && StringUtils.isEmpty(origin))
                || (!StringUtils.isEmpty(origin)
                && !StringUtils.isEmpty(origins)
                && Arrays.asList(origins.split(",")).stream().filter(e -> origin.indexOf(e) != -1).collect(Collectors.toList()).size() > 0)) {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");

            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("XDomainRequestAllowed", "1");
            response.setHeader("Access-Control-Max-Age", "3600");
            response.setHeader("Access-Control-Allow-Headers", ALLOW_HEADERS.stream().map(String::valueOf).collect(Collectors.joining(",")));
            chain.doFilter(req, res);
        } else {
            response.setHeader("Access-Control-Allow-Origin", request.getHeader("Host"));
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }


    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void destroy() {
    }
}