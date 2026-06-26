package com.deskmedia.auth.interceptor;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.annotation.EsFilterTopicUser;
import com.deskmedia.auth.AuthInfo;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.exception.UnauthorizedException;
import com.deskmedia.utils.JwtUtils;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Description: 用户请求拦截 验证是否具有请求权限
 *
 * @Author:chenjiacheng
 * @Date: 2018/5/9 12:49
 */
@Slf4j
public class UserInterceptor extends HandlerInterceptorAdapter {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

        //获取授权码
        String authCode = request.getHeader(ConstKit.HEADER_AUTH_CODE);


        if(ConstKit.OPTIONS.equals(request.getMethod())){
            return true;
        }

        //授权码为空
        if(StringUtils.isEmpty(authCode)){
            System.out.println(request.getRequestURI());
            throw new UnauthorizedException("请求未授权");
        }

        try{

            AuthInfo authInfo = JwtUtils.decode(authCode, AuthInfo.class);

            if(authInfo == null){
                throw new UnauthorizedException("请求未授权");
            }


            if(authInfo.getUserId() == null && StringUtils.isEmpty(authInfo.getRoomNo()) && StringUtils.isEmpty(authInfo.getNodeMac())){
                throw new UnauthorizedException("请求未授权");
            }

            User user = new User();
            user.setPkid(authInfo.getUserId());

            Tenant tenant = new Tenant();
            tenant.setPkid(authInfo.getTenantId());

            //将登录用户存储到当前线程的局部变量中
            if(BaseEntity.validPrimaryKey(user.getPkid())){
                SystemContextHelper.setContextUser(user);
            }
            //
            //将终端所在租户存储到当前线程的局部变量中
            if(BaseEntity.validPrimaryKey(tenant.getPkid())){
                SystemContextHelper.setContextTenant(tenant);
            }

        }catch (ExpiredJwtException e){
            throw new UnauthorizedException("授权过期", e);
        }catch (Exception e){
            throw new UnauthorizedException("请求未授权");
        }

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {

        SystemContextHelper.removeContextUser();
        SystemContextHelper.removeContextTenant();
        BaseApi.removeThreadLocal();
    }

    public static void main(String[] args) {

        String authCode = "\n" +
                "eyJhbGciOiJIUzI1NiIsInppcCI6IkdaSVAifQ.H4sIAAAAAAAAAC3MMQ7DIAyF4bt47oDBQJ0bdOjUlQWDPVKpSaYod2-UZP313rfBvApMsBUY366vXmAq8Izi2FBSwkq5aW0xSBaOnoPriQo8rv27tvPwwTMtOupYbuRK66y_OwixkLqMKkR40LkHM-Zo3juzQ9ph_wMbGZlfkQAAAA.oNzOal9TVZ-PYHMgwHg6mX8FcWYAMmca8OsZ7sRLTRI";
        AuthInfo authInfo = JwtUtils.decode(authCode, AuthInfo.class);

        System.out.println(JSONObject.toJSONString(authInfo));

    }
}
