package com.deskmedia.utils;

import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;

/**
 * Created with IntelliJ IDEA.
 * Description: ip工具类
 * @Author:chenjiacheng
 * @Date: 2018/5/16 17:39
 */
public class IPAdrressUtil {

    /**
     * 获取Ip地址
     * @param request
     * @return
     */
    public static String getIpAdrress(HttpServletRequest request) {
        String Xip = request.getHeader("X-Real-IP");
        String XFor = request.getHeader("X-Forwarded-For");
        if(StringUtils.isNotEmpty(XFor) && !"unKnown".equalsIgnoreCase(XFor)){
            //多次反向代理后会有多个ip值，第一个ip才是真实ip
            int index = XFor.indexOf(",");
            if(index != -1){
                return XFor.substring(0,index);
            }else{
                return XFor;
            }
        }
        XFor = Xip;
        if(StringUtils.isNotEmpty(XFor) && !"unKnown".equalsIgnoreCase(XFor)){
            return XFor;
        }
        if (StringUtils.isBlank(XFor) || "unknown".equalsIgnoreCase(XFor)) {
            XFor = request.getHeader("Proxy-Client-IP");
        }
        if (StringUtils.isBlank(XFor) || "unknown".equalsIgnoreCase(XFor)) {
            XFor = request.getHeader("WL-Proxy-Client-IP");
        }
        if (StringUtils.isBlank(XFor) || "unknown".equalsIgnoreCase(XFor)) {
            XFor = request.getHeader("HTTP_CLIENT_IP");
        }
        if (StringUtils.isBlank(XFor) || "unknown".equalsIgnoreCase(XFor)) {
            XFor = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (StringUtils.isBlank(XFor) || "unknown".equalsIgnoreCase(XFor)) {
            XFor = request.getRemoteAddr();
        }
        return XFor;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取IP末端
     * @Author:chenjiacheng
     * @Date: 2018/5/16 17:40
     */
    public static String getIpLast(String ip){

    return  StrUtil.isEmpty(ip) ? null : ip.
                substring(ip.lastIndexOf('.') + 1, ip.length());
    }

    /**
     * 生成桌牌IP
     * @param networkSegment
     * @param nodeIp
     * @return java.lang.String
     * @author yezhendong
     * @date 2019/11/8
     */
    public static String generateTablePlateIp(String networkSegment, String nodeIp) {
        if(StringUtils.isNotEmpty(networkSegment) && StringUtils.isNotEmpty(nodeIp)) {
            return networkSegment.replace("*", getIpLast(nodeIp));
        } else {
            return "";
        }
    }
}
