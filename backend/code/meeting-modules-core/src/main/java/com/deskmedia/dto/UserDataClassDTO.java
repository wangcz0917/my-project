package com.deskmedia.dto;

import com.deskmedia.base.BaseEntity;
import com.deskmedia.enumer.UserSex;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.nodelayout.entity.ControlLayoutPattern;
import com.deskmedia.business.shout.entity.ShoutSever;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.List;

@Data
public class UserDataClassDTO {
    //参会终端主键值
    public String nodeID = "0";
    //与会人员主键值
    public String pkID = "0";
    //人员主键值
    public String userID = "0";
    //人员名称
    public String userName = "";
    //与会身份名称
    public String roleName = "";
    //与会身份ID
    public String roleID = "3";
    //人员排序号
    public String sort = User.DEFAULT_SORT;
    // 人员头像
    public String avatar = "";
    //中控初始状态
    public String os = "INIT";
    //人员布局
    public PersonLayout personLayout = new PersonLayout();
    //人员属性
    public ObjectState objectState = new ObjectState();
    //是否主持人
    public Boolean isMeetingHost = false;
    //是否主持人
    public Integer userStatus = 0;
    public static class ObjectState {
        //人员男
        public int EMan = 0;
        //人员女
        public int EWoman = 0;
        //是否选中
        public int ECheckIn = 0;
        //是否有呼叫
        public int ECall = 0;
        //人员主持人
        public int EEmcee = 0;
        //人员来宾
        public int ETemp = 0;
        //是否签到
        public int ESignIn = 0;
    }

    public static class PersonLayout {
        //中控X坐标
        public float pointX = 0;
        //中控Y坐标
        public float pointY = 0;
        //人员样式
        public String style = "layoutUser";
    }

    public static ControlLayoutPattern _defaultPatternEn = null;

    public static List<ShoutSever> _shoutList = null;

    public static UserDataClassDTO GetUserData(TopicUser topicUserEn) {
        float _pointX = 0, _pointY = 0;

        if (!StringUtils.isEmpty(topicUserEn.getUserLayoutPoint())) {
            String[] xy = topicUserEn.getUserLayoutPoint().split(",");
            _pointX = xy.length == 2 ? Float.parseFloat(xy[0]) : 0;
            _pointY = xy.length == 2 ? Float.parseFloat(xy[1]) : 0;
        }

        User userEn = topicUserEn.getUser();
        Role roleEn = topicUserEn.getRole();

        UserDataClassDTO userData = new UserDataClassDTO();
        userData.nodeID = topicUserEn.getNodeId();
        userData.pkID = topicUserEn.getPkid();
        userData.userID = userEn != null ? userEn.getPkid() : null;
        userData.userName = userEn != null ? userEn.getNickname() : "与会者";
        userData.userStatus = userEn != null ? userEn.getUserStatus() : 0;
        userData.roleID = roleEn != null ? roleEn.getPkid() : "2";
        userData.roleName = roleEn != null ? roleEn.getName() : "普通人员";
        //userData.nodeID = topicUserEn.getNodeId() != null ? topicUserEn.getNodeId() : 0;
        userData.sort = userEn != null && userEn.getSort() != null ? userEn.getSort() : User.DEFAULT_SORT;
        userData.avatar = userEn != null && userEn.getAvatarPath() != null ? userEn.getAvatarPath() : "";
        userData.os = "INIT";

        PersonLayout layout = new PersonLayout();
        layout.pointX = _pointX;
        layout.pointY = _pointY;
        layout.style = _defaultPatternEn != null ? _defaultPatternEn.getInitStyle() : "layoutUser";

        userData.personLayout = layout;

        ObjectState obj = new ObjectState();
        Integer userSex = userEn != null ? userEn.getUserSex() : null;
        obj.EMan = userSex != null ? (userSex == UserSex.man.getValue() ? UserSex.man.getValue() : UserSex.secret.getValue()) : UserSex.secret.getValue();
        obj.EWoman = userSex != null ? (userSex == UserSex.woman.getValue() ? UserSex.man.getValue() : UserSex.secret.getValue()) : UserSex.secret.getValue();

        //如果角色拥有主持控制权限则表示该参会人员是主持人
        obj.EEmcee = topicUserEn.getIsAdmin() ? 1 : 0;

        //取消来宾身份
        obj.ETemp = 0;
        obj.ECheckIn = 0;
        obj.ESignIn = topicUserEn.getUserSignStatus() != null ? topicUserEn.getUserSignStatus() : 0;
        obj.ECall = checkHasShout(userData.userID, _shoutList) ? 1 : 0;

        userData.objectState = obj;


        return userData;
    }

    /**
     * 获取人员数据并根据职位，部门数据进行排序
     * @return
     * @author zhouxiong
     * @date 2022/6/2
     */
    public static UserDataClassDTO GetUserDataAndUserSort(TopicUser topicUserEn) {
        float _pointX = 0, _pointY = 0;

        if (!StringUtils.isEmpty(topicUserEn.getUserLayoutPoint())) {
            String[] xy = topicUserEn.getUserLayoutPoint().split(",");
            _pointX = xy.length == 2 ? Float.parseFloat(xy[0]) : 0;
            _pointY = xy.length == 2 ? Float.parseFloat(xy[1]) : 0;
        }

        User userEn = topicUserEn.getUser();
        Role roleEn = topicUserEn.getRole();


        //格式化人员部门和职位序号

        UserDataClassDTO userData = new UserDataClassDTO();
        userData.nodeID = topicUserEn.getNodeId();
        userData.pkID = topicUserEn.getPkid();
        userData.userID = userEn != null ? userEn.getPkid() : null;
        userData.userStatus = userEn != null ? userEn.getUserStatus() : 0;
        userData.userName = userEn != null ? userEn.getNickname() : "与会者";
        userData.roleID = roleEn != null ? roleEn.getPkid() : "2";
        userData.roleName = roleEn != null ? roleEn.getName() : "普通人员";
        //userData.nodeID = topicUserEn.getNodeId() != null ? topicUserEn.getNodeId() : 0;
        userData.sort = userEn != null && userEn.getSort() != null ? userEn.getSort() : User.DEFAULT_SORT;
        userData.avatar = userEn != null && userEn.getAvatarPath() != null ? userEn.getAvatarPath() : "";
        userData.os = "INIT";
        userData.isMeetingHost = topicUserEn.getIsAdmin();

        PersonLayout layout = new PersonLayout();
        layout.pointX = _pointX;
        layout.pointY = _pointY;

        userData.personLayout = layout;

        ObjectState obj = new ObjectState();
        Integer userSex = userEn != null ? userEn.getUserSex() : null;
        obj.EMan = userSex != null ? (UserSex.man.getValue().equals(userSex) ? UserSex.man.getValue() : UserSex.secret.getValue()) : UserSex.secret.getValue();
        obj.EWoman = userSex != null ? (UserSex.woman.getValue().equals(userSex) ? UserSex.man.getValue() : UserSex.secret.getValue()) : UserSex.secret.getValue();

        //如果角色拥有主持控制权限则表示该参会人员是主持人
        obj.EEmcee = topicUserEn.getIsAdmin() ? 1 : 0;

        //取消来宾身份
        obj.ETemp = 0;
        obj.ECheckIn = 0;
        obj.ESignIn = topicUserEn.getUserSignStatus() != null ? topicUserEn.getUserSignStatus() : 0;
        obj.ECall = checkHasShout(userData.userID, _shoutList) ? 1 : 0;

        userData.objectState = obj;

        return userData;
    }

    private static boolean checkHasShout(String userID, List<ShoutSever> shoutList) {
        boolean hasShout = false;
        if (shoutList == null || BaseEntity.invalidPrimaryKey(userID)) {
            return false;
        }

        for (ShoutSever item : shoutList) {

            if (userID.equals(item.getUserId())) {
                hasShout = true;
                break;
            }
        }

        return hasShout;
    }

}

