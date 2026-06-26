package com.deskmedia.component;

import cn.hutool.json.JSONUtil;
import com.deskmedia.base.ResultBean;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 当访问接口没有权限时，自定义的返回结果
 * Created by macro on 2018/4/26.
 */
public class RestfulAccessDeniedHandler implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException e) throws IOException, ServletException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        ResultBean resultBean = new ResultBean();
        resultBean.setCode(HttpStatus.FORBIDDEN.value());
        resultBean.setMsg("没有相关权限");
        response.getWriter().println(JSONUtil.parse(resultBean));
        response.getWriter().flush();
    }
}
