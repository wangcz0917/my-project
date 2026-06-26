package com.deskmedia.api.meeting;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.api.meeting.convert.MeetingConvert;
import com.deskmedia.api.meeting.vo.AppointTopicSaveReqVO;
import com.deskmedia.api.meeting.vo.AppointTopicSortReqVO;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.MeetingTopicDTO;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.MeetingTopicStatus;
import com.deskmedia.enumer.MeetingUnitEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description: 议题管理
 *
 * @Author:chenjiacheng
 * @Date:2018/11/27 15:38
 */
@RestController
@RequestMapping("/meetingTopic")
public class MeetingTopicApi extends BaseApi {

    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;

    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    private String uploadUrl;

    /**
     * Created with IntelliJ IDEA.
     * Description: 议题列表
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @Log(title = "议题列表", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("topicPage")
    @PreAuthorize("@ss.hasPermission('meeting:topic:list')")
    public ResultBean topicPage(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String meetingId = params.getString("meetingID");
        String meetingTopicSearch = params.getString("meetingTopicSearch");

        // 判断该会议id不为空
        if (BaseEntity.validPrimaryKey(meetingId)) {
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        } else {
            return new ResultBean();
        }

        AppointTopicSaveReqVO appointTopicSaveReqVO = new AppointTopicSaveReqVO();
        appointTopicSaveReqVO.setMeetingId(meetingId);
        appointTopicSaveReqVO.setTitle(meetingTopicSearch);
        MeetingTopicDTO meetingTopicDTO = MeetingConvert.INSTANCE.convertTopicDTO(appointTopicSaveReqVO);

        return new ResultBean(meetingTopicService.findMeetingTopicPage(meetingTopicDTO, pageNo, pageSize));
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取议题信息
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @PostMapping("/getTopic")
    @PreAuthorize("@ss.hasPermission('meeting:topic:list')")
    public ResultBean getMeetingTopicByID(@RequestBody JSONObject params) {
        String meetingTopicId = params.getString("meetingTopicId");

        Boolean topicPermission = meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(meetingTopicId));
        if (!topicPermission) {
            return error("您没有权限");
        }

        MeetingTopic meetingTopic = meetingTopicService.getById(meetingTopicId);
        JSONObject meetingTopicData = (JSONObject) JSONObject.toJSON(meetingTopic);

        //获取议题参会人员
        List<String> topicIds = Arrays.asList(meetingTopicId);
        List<JSONObject> topicUserJsonList = topicUserService.getTopicUserListByTopicId(topicIds);

        //获取议题资料
        Map<String, Object> queryParam = new HashMap<>();
        queryParam.put("topicIds", topicIds);
        queryParam.put("meetingID", null);
        List<JSONObject> datumJsonList = meetingDatumService.findDatumJsonListByByParams(queryParam);

        meetingTopicData.put("topicUsers", topicUserJsonList);
        meetingTopicData.put("meetingDatums", datumJsonList);

        return new ResultBean(meetingTopicData);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 保存议题信息
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    //@Log(title = "保存议题信息", event = LogEvent.save, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/saveTopic")
    @PreAuthorize("@ss.hasPermission('meeting:topic:list')")
    public ResultBean saveMeetingTopic(HttpServletRequest request, @RequestBody MeetingTopicDTO params) {

        if (StringUtils.isEmpty(params.getPkid())) {
            //新增 校验是否有当前会议的权限
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(params.getMeetingId()));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
        } else {
            //修改 校验是否有当前议题的权限
            Boolean topicPermission = meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(params.getPkid()));
            if (!topicPermission) {
                return error("您没有权限");
            }
        }

        meetingTopicService.mergeTopicAndTpvalue(request, params);
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除议题
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @Log(title = "删除议题", event = LogEvent.del, module = MenuEnum.MEETING_MANAGE, methodFullName = "com.deskmedia.business.meeting.service.impl.MeetingTopicServiceImpl.delTopicLog")
    @PostMapping("/deleteTopic")
    @PreAuthorize("@ss.hasPermission('meeting:topic:list')")
    public ResultBean deleteMeetingTopicByID(@RequestBody JSONObject params) {
        String deleteId = params.getString("deleteId");
        if (StrUtil.isEmpty(deleteId)) {
            throw new OtherException("请选择需要删除项！");
        }
        String[] deleteIdArray = deleteId.split(",");
        Set<String> meetingTopicIds = new HashSet<>();
        Collections.addAll(meetingTopicIds, deleteIdArray);
        // 循环判断要删除的编号，若有话题正在讨论就是非法删除操作
        for (String id : meetingTopicIds) {
            // 判空
            if (StrUtil.isEmpty(id)) {
                continue;
            }
            // 查询
            MeetingTopic meetingTopic = this.meetingTopicService.getById(id);
            // 判断
            if (null != meetingTopic && meetingTopic.getStatus().equals(MeetingTopicStatus.progress.getValue())) {
                return error("无法删除正在进行中的议题");
            }
        }

        //获取议题下的资料
        List<MeetingDatum> meetingDatumList = meetingDatumService.list(new LambdaQueryWrapperX<MeetingDatum>()
                .in(MeetingDatum::getTopicId, meetingTopicIds));
        Set<String> meetingDatumIds = meetingDatumList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        //删除议题获取删除议题下的会议资料id集合
        meetingTopicService.deleteByIds(meetingTopicIds);


        // 返回数据
        return new ResultBean(meetingDatumIds).setMsg("删除成功");
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取议题最大sort
     *
     * @Author:chenjiacheng
     * @Date:2018/11/22 15:04
     */
    @PostMapping("/findMeetingTopicMaxSort")
    public ResultBean findMeetingTopicMaxSort(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");

        //会议ID不能为空
        if (meetingId == null) {
            return new ResultBean(ConstKit.DEFAULT_SORT);
        }

        return new ResultBean(meetingTopicService.findMeetingTopicMaxSort(meetingId));
    }


    /**
     * Description: 拖动后修改sort
     *
     * @Author Lidx -> 2018/12/5 11:37
     * @Return ResultBean
     */
    @PostMapping("updateSort")
    @PreAuthorize("@ss.hasPermission('meeting:topic:list')")
    public ResultBean updateSort(@RequestBody @Valid AppointTopicSortReqVO appointTopicSortReqVO) {
        if (!meetingTopicService.validateUserTopicOperationPermission(new HashSet<>(appointTopicSortReqVO.getTopicIds()))) {
            return error("您没有权限");
        }
        meetingTopicService.updateSortList(appointTopicSortReqVO.getTopicIds(), appointTopicSortReqVO.getPageNo(), appointTopicSortReqVO.getPageSize());
        return new ResultBean("修改成功");
    }

    /**
     * 改变议题状态
     *
     * @param topicId
     * @param status
     * @return com.deskmedia.base.ResultBean
     * @author yhb
     * @date 2019/3/25
     */
    @PostMapping("changeTopicStauts")
    @PreAuthorize("@ss.hasPermission('meeting:topic:list')")
    public ResultBean changeTopicStauts(String topicId, Integer status) {
        if (topicId == null || status == null) {
            return error("传参不能为空");
        }
        // 查询该议题
        MeetingTopic thisMeetingTopic = meetingTopicService.getById(topicId);

        if (thisMeetingTopic == null) {
            return error("该议题不存在");
        }

        String meetingId = thisMeetingTopic.getMeetingId();


        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        boolean isMeetingUnit = MeetingUnitEnum.meeting.equals(meetingUnitConfig);


        // 查询该会议下的所有正在进行中的议题
//        MeetingTopic thatMeetingTopic = new MeetingTopic();
//        thatMeetingTopic.setMeetingId(meetingId);
//        thatMeetingTopic.setStatus(MeetingTopicStatus.progress.getValue());

        List<MeetingTopic> processMeetingTopics = meetingTopicService.list(new LambdaQueryWrapperX<MeetingTopic>()
                .eq(MeetingTopic::getMeetingId, meetingId)
                .eq(MeetingTopic::getStatus, MeetingTopicStatus.progress.getValue()));
        // 判断进行中的议题不为空获取第一个数据的议题id值
        String oldTopicId = CollectionUtil.isNotEmpty(processMeetingTopics) ? processMeetingTopics.get(0).getPkid() : null;
        // 判空 并且判断传入的状态 是进行中
        if (processMeetingTopics != null && processMeetingTopics.size() > 0 && MeetingTopicStatus.progress.getValue().equals(status)) {
            // 将正在进行中的议题状态改为已结束
            for (MeetingTopic processTopic : processMeetingTopics) {
                processTopic.setStatus(MeetingTopicStatus.over.getValue());
                meetingTopicService.updateById(processTopic);
            }
        }
        // 修改状态
        thisMeetingTopic.setStatus(status);
        meetingTopicService.updateById(thisMeetingTopic);
        // 判断是议题模式，并且添加或者修改的议题状态为进行中
        if ((!isMeetingUnit) && MeetingTopicStatus.progress.getValue().equals(status)) {
            // 比对不同的人并创建前屏刷新桌牌
            topicUserService.compareTopicAndCreateLayoutTemp(oldTopicId, thisMeetingTopic.getPkid(), FilePathEnum.layout_template_path.getValue(), uploadRoot, uploadUrl);
        }
        return success("修改成功");
    }

    /**
     * 通过topic来获取参会人员
     *
     * @param params
     * @return
     */
    @PostMapping("getTopicUserList")
    @PreAuthorize("@ss.hasPermission('meeting:topic:list')")
    public ResultBean getTopicUserList(@RequestBody JSONObject params) {
        String topicId = params.getString("topicId");
        if (!meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(topicId))) {
            return error("您没有权限");
        }
        MeetingTopic meetingTopic = meetingTopicService.getById(topicId);
        return new ResultBean(topicUserService.findTopicUserListByMeetingId(meetingTopic.getMeetingId()));
    }


    /**
     * 通过topic来获取参会人员
     *
     * @param params
     * @return
     */
    @PostMapping("topicList")
    public ResultBean topicList(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return error("请输入会议id");
        }

        // 如果添加议题判断当前用户是否有会议操作权限
        Boolean meetingPermission = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
        Boolean attendMeeting = meetingService.validateUserAttendMeetingPermission(Collections.singleton(meetingId));
        if (!meetingPermission && !attendMeeting) {
            return error("您没有权限");
        }

        List<MeetingTopic> meetingTopicList = meetingTopicService.getSortedMeetingTopicsByMeetingId(meetingId);

        //转为响应结构
        List<JSONObject> meetingTopicJsonList = new ArrayList<>();
        for (MeetingTopic meetingTopic : meetingTopicList) {
            JSONObject meetingTopicJson = new JSONObject();
            meetingTopicJson.put("id", meetingTopic.getPkid());
            meetingTopicJson.put("title", meetingTopic.getTitle());
            meetingTopicJson.put("status", meetingTopic.getStatus());
            meetingTopicJsonList.add(meetingTopicJson);
        }

        return new ResultBean(meetingTopicJsonList);
    }


    /**
     * 根据参数获取会议下全部议题数据
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author zhuzhengshuai
     * @date 2024/11/20
     */
    @PostMapping("/getCurentTopicList")
    public ResultBean getCurentTopicList(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingID");
        List<MeetingTopic> list = new ArrayList<>();
        if (BaseEntity.validPrimaryKey(meetingId)) {
            //验证是否有会议访问资格
            boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
            if (!browseQualifiedForUser) {
                return error("您没有权限");
            }
            if (browseQualifiedForUser) {
                AppointTopicSaveReqVO appointTopicSaveReqVO = new AppointTopicSaveReqVO();
                appointTopicSaveReqVO.setMeetingId(meetingId);
                appointTopicSaveReqVO.setTitle(null);
                MeetingTopicDTO meetingTopicDTO = MeetingConvert.INSTANCE.convertTopicDTO(appointTopicSaveReqVO);
                list = meetingTopicService.findMeetingTopicByParams(meetingTopicDTO);
            } else {
                return new ResultBean();
            }
        }
        return new ResultBean(list);
    }
}
