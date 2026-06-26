package com.deskmedia.base;

import cn.hutool.core.collection.CollectionUtil;
import com.deskmedia.enumer.BoardRoomStatus;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.node.service.PublicNodeService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.RoleRoomRelService;
import com.deskmedia.business.user.service.RoleUserService;
import com.deskmedia.business.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 接口控制层基础类
 *
 * @Author:chenjiacheng
 * @Date: 10:14
 */
@Controller
public class BaseApi {

    private static final Logger log = LoggerFactory.getLogger(BaseApi.class);

    @Autowired
    private MeetingService meetingService;

    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private PublicNodeService publicNodeService;

    @Autowired
    private UserService userService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private RoleRoomRelService roleRoomRelService;
    @Autowired
    private RoomUserRelService roomUserRelService;

    //当前访问授权码
    protected ThreadLocal<String> authCode = new ThreadLocal<>();
    /**
     * 获取当前登录的用户
     *
     * @return User
     */
    protected User currSysUser() {

        User user = SystemContextHelper.getContextUser();
        // 获取用户角色Id
        user.setRoleIds(roleUserService.getRoleIdsByUserId(user.getPkid()));
        return user;
    }


    @ModelAttribute
    public void init(HttpServletResponse response, HttpServletRequest request) {
        this.authCode.set(request.getHeader(ConstKit.HEADER_AUTH_CODE));
        log.info("请求地址：{}，请求处理类：{}", request.getRequestURI(), this.getClass().getCanonicalName());
    }

    /**
     * 获得当前操作会议
     *
     * @return
     */
    public Meeting gethandleCurrentMeeting(String meetingId, String roomNo) {

        if (meetingId == null) {
            return meetingService.findProceedMeetingByRoomNo(roomNo);
        }
        Meeting meeting = meetingService.getById(meetingId);

        return meeting;
    }

    /**
     * 根据人员id获取人员角色的会议室(基础判定方法)
     *
     * @param userId
     * @return
     */
    public Map<String, Object> cludeRoomIds(String userId) {
        Map<String, Object> map = new HashMap<>();
        String[] list = null;
        //是否是全部会议室
        boolean isAll = false;

        //判断人员是否为空
        if (BaseEntity.validPrimaryKey(userId)) {

            //判断用户类型，是否允许操作所有会议室
            User user = userService.getById(userId);
            if (Boardroom.allowAllRoomUserTypes.contains(user.getUserType())) {
                isAll = true;
            } else {

                //查看当前人员绑定的会议室
//                RoomUserRel roomUserRel = new RoomUserRel();
//                roomUserRel.setUserId(userId);
                List<RoomUserRel> roomUserRels = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>()
                        .eq(RoomUserRel::getUserId, userId));
                if (CollectionUtil.isNotEmpty(roomUserRels)) {
                    //获取当前用户绑定的会议室编号
                    String roomNos = roomUserRels.stream().map(RoomUserRel::getRoomNo).collect(Collectors.joining(","));
                    //去重并整合为数组
                    list = Arrays.asList(roomNos.split(",")).stream().distinct().map(String::valueOf).toArray(String[]::new);
                }
            }
        }
        map.put("list", list);
        map.put("isAll", isAll);
        return map;
    }


    /**
     * 获得当前操作会议室
     *
     * @return
     */
    public Boardroom gethandleCurrentRoom(String roomNo) {

        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        if (boardroom == null) {
            Map<String, Object> cludeRoomIds = cludeRoomIds(currSysUser().getPkid());
            String[] list = (String[]) cludeRoomIds.get("list");
            Boolean isAll = (Boolean) cludeRoomIds.get("isAll");
            //还要判断会务人员的角色身份 查询会议室
            boardroom = boardroomService.findInitBoardroom(new Integer[]{BoardRoomStatus.enabled.getValue(), BoardRoomStatus.useing.getValue()}, list, isAll);
        }

        return boardroom;
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 返回失败消息
     *
     * @return
     * @Author:chenjiacheng
     * @Date:2019/2/22 10:18
     */
    public ResultBean error(String msg) {
        return new ResultBean().setCode(ResultBean.FAIL).setMsg(msg);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 返回成功消息
     *
     * @return
     * @Author:chenjiacheng
     * @Date:2019/2/22 10:18
     */
    public ResultBean success(String msg) {
        return new ResultBean().setCode(ResultBean.SUCCESS).setMsg(msg);
    }

}
