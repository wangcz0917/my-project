package com.deskmedia.business.other.service.impl;

import com.alibaba.fastjson.JSON;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.RoleUserService;
import com.deskmedia.vo.SysConst;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * @author: zhangs
 * @date: 2019/4/9 16:56
 */
@Component
@Slf4j
public class WebService {

    @Autowired
    private CacheService cacheService;
    @Autowired
    private RoleUserService roleUserService;

    /**
     * 当前后端登录用户
     *
     * @return
     */
    public User currentAdminUser() {
        String key = String.format(SysConst.FORMAT_SESSION_ADMIN_USER, getSession().getId());
        String json = (String) cacheService.get(key);
        User user = JSON.parseObject(json, User.class);
        if (user != null) {
            user.setRoleIds(roleUserService.getRoleIdsByUserId(user.getPkid()));
        }
        return user;
    }

    /**
     * 当前设备端登录用户
     *
     * @return
     */
    public User currentDeviceUser() {
        String key = String.format(SysConst.FORMAT_SESSION_DEVICE_USER, getRequest().getParameter("token"));
        String json = (String) cacheService.get(key);
        User user = JSON.parseObject(json, User.class);
        if (user != null) {
            user.setRoleIds(roleUserService.getRoleIdsByUserId(user.getPkid()));
        }
        return user;
    }

    /**
     * 当前微信端登录用户
     *
     * @return
     */
    public User currentWeixinUser() {
        String key = String.format(SysConst.FORMAT_SESSION_WEIXIN_USER, getRequest().getHeader("token"));
        String json = (String) cacheService.get(key);
        User user = JSON.parseObject(json, User.class);
        if (user != null && BaseEntity.invalidPrimaryKey(user.getPkid())) {
            user.setPkid(null);
        }
        if (user != null) {
            user.setRoleIds(roleUserService.getRoleIdsByUserId(user.getPkid()));
        }
        return user;
    }

    /**
     * 当前钉钉端登录用户
     *
     * @return
     */
    public User currentDingdingUser() {
        String key = String.format(SysConst.FORMAT_SESSION_DINGDING_USER, getRequest().getHeader("token"));
        String json = (String) cacheService.get(key);
        User user = JSON.parseObject(json, User.class);
        if (user == null) {
            return null;
        }
        if (BaseEntity.invalidPrimaryKey(user.getPkid())) {
            user.setPkid(null);
        }
        user.setRoleIds(roleUserService.getRoleIdsByUserId(user.getPkid()));
        return user;
    }


    /**
     * 当前设备
     *
     * @return
     */
    public Node currentRoomNote() {
        return (Node) getSession().getAttribute(SysConst.ROOM_NODE_SESSION);
    }

    public HttpSession getSession() {
        return getRequest().getSession();
    }

    public HttpServletRequest getRequest() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return requestAttributes.getRequest();
    }

}
