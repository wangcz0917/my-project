package com.deskmedia.component;

import com.deskmedia.base.ConstKit;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.utils.JwtUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT登录授权过滤器
 */
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationTokenFilter.class);

    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = httpServletRequest.getHeader(ConstKit.HEADER_AUTH_CODE);
        if (StringUtils.isNotBlank(authHeader) && authHeader.startsWith(ConstKit.BEARER)) {
            String username = JwtUtils.getUserNameFromToken(authHeader);
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // token签发时间
                long issuedAt = JwtUtils.getIssuedAtDateFromToken(authHeader).getTime();
                // 当前时间
                long currentTimeMillis = System.currentTimeMillis();
                // token过期时间
                long expirationTime = JwtUtils.getExpiredDateFromToken(authHeader).getTime();
                // 1. 签发时间 < 当前时间 < (签发时间+((token过期时间-token签发时间)/2)) 不刷新token
                // 2. token签发时间超过一分钟即刷新token
                // 3. token过期时间 < 当前时间 跳转登录，重新登录获取token
                if((currentTimeMillis - issuedAt) >= 60000 && currentTimeMillis < expirationTime){

                    //获取登陆超时时间
                    Long userLoginExpire = Integer.parseInt(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_LOGIN_EXPIRE)) * 60L * 1000L;
                    String refreshToken = JwtUtils.refreshToken(authHeader, userLoginExpire);
                    authHeader = refreshToken;
                    httpServletResponse.setHeader("Access-Control-Expose-Headers", ConstKit.REFRESH_CODE);
                    httpServletResponse.addHeader(ConstKit.REFRESH_CODE,refreshToken);
                }

                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
                if (JwtUtils.validateToken(authHeader, userDetails.getUsername())) {
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(httpServletRequest));
                    logger.info("authenticated user:{}", username);
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(httpServletRequest, httpServletResponse);
    }

}
