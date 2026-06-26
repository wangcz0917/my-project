package com.deskmedia.utils;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ConstKit;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.CompressionCodecs;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.text.MessageFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;


/**
 *
 * Jwt工具类
 * @Author chenjiacheng
 * @Date 2019/6/29 17:55
 */
@Slf4j
public class JwtUtils {

    /**
     * JWT密匙
     */
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(ConstKit.MD5_KEY.getBytes());


    /**
     * 将授权对象转为JWT
     * @Author chenjiacheng
     * @Date 2019/6/29 17:55
     * @param authInfo
     * @return void
     */
    public static String encode(Object authInfo){

        //JWT
        String compact = Jwts.builder().setSubject(JSONObject.toJSONString(authInfo)).compressWith(CompressionCodecs.GZIP).signWith(SECRET_KEY).compact();

        //不压缩
        //String compact = Jwts.builder().setSubject(JSONObject.toJSONString(authInfo)).signWith(SECRET_KEY).compact();



        return compact;

    }

    /**
     * 将授权对象转为JWT 加有效期
     * @param authInfo
     * @param expire    有效期，毫秒值
     * @return
     * @author: chenjiacheng
     * @date: 2019/12/10 13:12
     **/
    public static String encode(Object authInfo, long expire){
        String compact = Jwts.builder().setSubject(JSONObject.toJSONString(authInfo)).compressWith(CompressionCodecs.GZIP).setExpiration(new Date()).signWith(SECRET_KEY).setExpiration(new Date(System.currentTimeMillis() + expire)).compact();
        return compact;
    }

    /**
     * 解析JWT中的授权信息
     * @Author chenjiacheng
     * @Date 2019/6/29 17:56
     * @param jwt
     * @return cc.jwt.AuthInfo
     */
    public static <T> T decode(String jwt, Class<T> tClass){
        jwt = jwt.replace(ConstKit.BEARER,"");

        String subject = null;

        try{

            subject = Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(jwt).getBody().getSubject();
            return JSONObject.parseObject(subject, tClass);
        }
        //授权过期
        catch (ExpiredJwtException e){
            log.error(MessageFormat.format("客户端授权token过期, token={0}", jwt));
            return null;
        }
        //解析失败
        catch (Exception e){
            log.error(MessageFormat.format("客户端授权token解析失败, token={0}", jwt));
            return null;
        }

    }

    /**
     * 根据负责生成JWT的token
     */
    public static String generateToken(Map<String, Object> claims) {
        Date time = Calendar.getInstance().getTime();
        return ConstKit.BEARER + Jwts.builder()
                .setClaims(claims)
                .setExpiration(generateExpirationDate(ConstKit.JWT_EXPIRATION * 1000))
                .setIssuedAt(time)
                .signWith(SECRET_KEY)
                .compact();
    }

    /**
     * 根据负责生成JWT的token
     */
    public static String generateToken(Map<String, Object> claims,  long validMillisecond) {
        Date time = Calendar.getInstance().getTime();
        return ConstKit.BEARER + Jwts.builder()
                .setClaims(claims)
                .setExpiration(generateExpirationDate(validMillisecond))
                .setIssuedAt(time)
                .signWith(SECRET_KEY)
                .compact();
    }

    /**
     * 从token中获取登录用户名
     */
    public static String getUserIdFromToken(String token) {
        token = token.replace(ConstKit.BEARER,"");
        String userId;
        try {
            Claims claims = getClaimsFromToken(token);
            userId = String.valueOf(claims.getId());
        } catch (Exception e) {
            userId = null;
        }
        return userId;
    }


    /**
     * 从token中获取登录用户名
     */
    public static String getUserNameFromToken(String token) {
        token = token.replace(ConstKit.BEARER,"");
        String username;
        try {
            Claims claims = getClaimsFromToken(token);
            username = claims.getSubject();
        } catch (Exception e) {
            username = null;
        }
        return username;
    }

    /**
     * 验证token是否还有效
     *
     * @param token       客户端传入的token
     * @param username 用户名
     */
    public static boolean validateToken(String token, String username) {
        token = token.replace(ConstKit.BEARER,"");
        String tokenUsername = getUserNameFromToken(token);
        return tokenUsername.equals(username) && !isTokenExpired(token);
    }

    /**
     * 判断token是否已经失效
     */
    private static boolean isTokenExpired(String token) {
        token = token.replace(ConstKit.BEARER,"");
        Date expiredDate = getExpiredDateFromToken(token);
        return expiredDate.before(new Date());
    }

    /**
     * 从token中获取过期时间
     */
    public static Date getExpiredDateFromToken(String token) {
        token = token.replace(ConstKit.BEARER,"");
        Claims claims = getClaimsFromToken(token);
        return claims.getExpiration();
    }

    /**
     * 获取token签证时间
     */
    public static Date getIssuedAtDateFromToken(String token) {
        token = token.replace(ConstKit.BEARER,"");
        Claims claims = getClaimsFromToken(token);
        return claims.getIssuedAt();
    }

    /**
     * 从token中获取JWT中的负载
     */
    private static Claims getClaimsFromToken(String token) {
        token = token.replace(ConstKit.BEARER,"");
        Claims claims = null;
        try {
            claims = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
        }
        return claims;
    }

    /**
     * 刷新token
     * @param token
     * @return
     */
    public static String refreshToken(String token) {
        return refreshToken(token, ConstKit.JWT_EXPIRATION * 1000);
    }

    /**
     * 刷新token
     * @param token
     * @return
     */
    public static String refreshToken(String token, long validMillisecond) {
        token = token.replace(ConstKit.BEARER,"");
        Claims claims = getClaimsFromToken(token);
        Date time = Calendar.getInstance().getTime();
        return ConstKit.BEARER + Jwts.builder()
                .setClaims(claims)
                .setExpiration(generateExpirationDate(validMillisecond))
                .setIssuedAt(time)
                .signWith(SECRET_KEY)
                .compact();
    }


    /**
     * 生成token的过期时间
     */
    private static Date generateExpirationDate(long validMillisecond) {
        return new Date(System.currentTimeMillis() + validMillisecond);
    }
}
