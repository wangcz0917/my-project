package com.deskmedia.business.other.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.user.entity.User;


public interface DingApiService {
    /**
     * @description 钉钉人员同步
     * @author Jianyi
     * @date  2021/5/12 13:49
     * @param
     * @return
     */
    ResultBean synchronizeDingUser();


    /**
     * 处理会议室创建更新删除事件
     * @author Jianyi
     * @date  2021/5/14 17:54
     * @param
     * @param eventSubType
     * @return
     */
    void handleRoom(JSONObject eventSubType);

    /**
     * 处理会议室的预定与取消事件
     * @author Jianyi
     * @date  2021/5/18 16:34
     * @param
     * @return
     */
    void handleMeeting(JSONObject obj);

    /**
     * 钉钉免登
     * @author Jianyi
     * @date  2021/5/21 15:03
     * @param
     * @return
     */
    User freeLogin(String tenantId, String code);

    /**
     * 钉钉同步会议室
     * @param user
     */
    ResultBean dingSynchronizationRooms(User user);
}
