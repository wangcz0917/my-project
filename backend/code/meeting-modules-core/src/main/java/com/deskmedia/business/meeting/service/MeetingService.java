package com.deskmedia.business.meeting.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingDetail;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.*;
import com.deskmedia.enumer.MeetingStatus;
import com.deskmedia.enumer.VoiceExportType;
import com.deskmedia.exception.OtherException;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

public interface MeetingService extends BaseService<Meeting> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议室正在进行的会议
     *
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @Author:guoxiongxiong
     * @Date:2018/7/17 16:01
     */
    IPage<Meeting> findMeetingPage(Map<String, Object> params, int pageNo, Integer pageSize);


    /**
     * 获取会议列表
     *
     * @param params
     * @return java.util.List<com.deskmedia.business.meeting.entity.Meeting>
     * @author chenjc
     * @date 2024/5/14 17:27
     */
    List<Meeting> findMeetingListByParams(Map<String, Object> params);

    /**
     * 获取会议列表
     *
     * @param meetingDTO
     * @return
     */
    List<Meeting> findMeetingListByMeetingDTO(MeetingDTO meetingDTO);

    /**
     * 获取会议室中正在进行的会议
     *
     * @param roomNo
     * @return com.deskmedia.business.meeting.entity.Meeting
     * @author chenjc
     * @date 2024/4/25 15:00
     */
    Meeting findProceedMeetingByRoomNo(String roomNo);


    void deleteByIds(Set<String> meetingIds);


    /**
     * Created with IntelliJ IDEA.
     * Description: 完成向导会议创建
     *
     * @param meetingId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/4 19:01
     */
    Meeting completeMeeting(String meetingId, String userId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 复制会议
     *
     * @param meetingCopyDto 复制会议模板所需要的信息
     * @param cutImgPath     切图存放路径
     * @return 新会议信息
     * @Author:chenjiacheng
     * @Date:2018/9/6 13:44
     */
    Meeting copyMeetingInfo(MeetingCopyDTO meetingCopyDto, String cutImgPath, String imgSavePath, User creator) throws OtherException;

    /**
     * Created with IntelliJ IDEA.
     * Description: 复制会议
     *
     * @Author:guoxiognxiong
     * @Date:2018/9/5 10:39
     */
    void setMeetingStatus(Meeting oldMeeting, MeetingDetail meetingDetail, String roomNo, String tempSavPath, String uploadRoot) throws IOException, InterruptedException;


    Integer findMeetingMaxSort(String defaultRoomno);


    /**
     * 切换
     *
     * @param meetingId
     * @param meetingStatus
     * @return void
     * @Author chenjiacheng
     * @Date 2019/7/11 15:04
     */
    void updateMeetingStatus(String meetingId, MeetingStatus meetingStatus, MeetingStatusUpdateControlDTO updateControlDTO) throws OtherException;

    /**
     * 更新向导会议
     *
     * @param meeting
     * @return void
     * @author chenjiacheng
     * @since 2020/6/2 11:56
     */
    void updateNavigationMeeting(Meeting meeting);

    /**
     * 取消会议
     *
     * @param meeting
     * @param currentUserId 当前用户id
     * @return void
     * @author chenjiacheng
     * @since 2020/6/22 15:34
     */
    void cancelMeeting(Meeting meeting, String currentUserId);


    /**
     * 客户端保存会议
     *
     * @param meetingSaveDto
     * @param currentUserId
     * @param cutImgPath
     * @param layoutTemplatePath
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @author chenjiacheng
     * @since 2020/7/20 13:32
     */
    Meeting saveClientSaveMeeting(MeetingSaveDto meetingSaveDto, String currentUserId, String cutImgPath, String layoutTemplatePath);


    /**
     * 微信端获取会议详情
     *
     * @param id
     * @return
     */
    Meeting getMeeting(String id);


    /**
     * 创建传会议记录模板，由ClientApi移植 {com.deskmedia.api.ClientApi#CreateMeetingMinutes()}
     *
     * @param meetingId
     * @param currentUserId 当前用户
     * @param uploadRoot    文件上传根路径
     * @param filePath      会议记录保存路径
     * @return java.lang.String
     * @author chenjiacheng
     * @since 2020/9/15 10:20
     */
    String createMeetingMinutes(String meetingId, String currentUserId, String uploadRoot, String filePath) throws IOException, OtherException;

    /**
     * 导出简报
     *
     * @param meetingId
     * @param directoryAbsolutePathPath
     * @return java.lang.String
     * @author chenjiacheng
     * @since 2020/9/15 10:20
     */
    String exportMeetingBulletin(String meetingId, String directoryAbsolutePathPath) throws IOException, OtherException;

    /**
     * 功能描述:
     * <创建导出文件>
     *
     * @Param: [meetingId, uploadRoot, filePath, type]
     * @Return: java.lang.String
     * @Author: xupeng
     * @Date: 2020/10/31
     */
    void exportMeeting(String meetingId, String uploadRoot, String filePath, VoiceExportType type, HttpServletResponse response);

    /**
     * 功能描述:根据会议id获取会议列表
     *
     * @Param: meetingIds
     * @Return:
     * @Author: zhouxiong
     * @Date: 2020/10/31
     */
    List<Meeting> findMeetingListByMeetingIds(List<String> meetingIds);


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据条件查找会议
     *
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @Author:zhouxiong
     * @Date:2022年6月16日16:55:07
     */
    List<Meeting> findExternalMeeting(String roomNo, String guid, String meetingName);

    /**
     * Created with IntelliJ IDEA.
     * Description: 创建会议
     *
     * @param meetingCopyDto 复制会议模板所需要的信息
     * @param cutImgPath     切图存放路径
     * @return 新会议信息
     * @Author:zhouixong
     * @Date:2022年6月21日10:51:15
     */
    Meeting createExternalMeetingInfo(MeetingCopyDTO meetingCopyDto, String cutImgPath, String imgSavePath, User creator, JSONArray meetingTopicList, String uploadRoot, List<String> checkPwdExtensionList, Integer encodeFileType) throws OtherException;



    /**
     * 根据参会人员获取相关信息
     *
     * @param topicUserId    参会人员id
     * @param meetingDatumId 会议文件id
     * @param time           时间
     * @author wbb
     */
    ResultBean findMeetingUserMoreInfoByTopicuserId(String topicUserId, String meetingDatumId, String time);


    /**
     * 当前人员查看的会议
     *
     * @author zx
     */
    IPage<Meeting> findAttendMeetingPage(Map<String, Object> params, Integer pageNo, Integer pageSize);


    /**
     * 获取会议及会议详细信息
     *
     * @param meetingId
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @author chenjc
     * @date 2023/10/23 15:32
     */
    Meeting getMeetingContainDetail(String meetingId);

    /**
     * 更新会议及会议详细信息
     *
     * @return void
     * @author chenjc
     * @date 2023/10/24 13:54
     */
    void updateMeetingAndDetail(Meeting meeting, MeetingDetail meetingDetail);

    /**
     * 添加会议及会议详细信息
     *
     * @return void
     * @author chenjc
     * @date 2023/10/24 13:54
     */
    void insertMeetingAndDetail(Meeting meeting, MeetingDetail meetingDetail);

    List<Meeting> findMeetingListByIds(List<String> meetingIds);

    /**
     * 获取会议室下指定会议状态的会议列表
     *
     * @param roomNos
     * @param statuses
     * @return
     */
    List<Meeting> findMeetingListByRoomNosAndMeetingStatus(List<String> roomNos, List<Integer> statuses);

    void updateMeetingStatusByIds(List<String> meetingIds, MeetingStatus status);


    /**
     * 管理后台-保存会议
     */
    Meeting saveManageMeeting(MeetingContainDetailDTO params);


    /**
     * 获取钉日程会议
     *
     * @param dingScheduleId
     * @return
     */
    Meeting getScheduleMeeting(String dingScheduleId);

    /**
     * 小程序保存会议
     *
     * @param meetingSaveDto
     * @param currentUserId
     * @param cutImgPath
     * @param layoutTemplatePath
     * @return com.deskmedia.core.entity.Meeting
     * @author chenjiacheng
     * @since 2020/7/20 13:32
     */
    Meeting saveMiniAppMeeting(MeetingSaveDto meetingSaveDto, String currentUserId, String cutImgPath, String layoutTemplatePath);

    /**
     * 小程序更新会议
     *
     * @param meetingSaveDto
     * @param isSendRemind   是否发送提醒
     * @author chenjiacheng
     * @since 2020/6/2 10:14
     */
    Meeting updateMiniAppMeeting(MeetingSaveDto meetingSaveDto, boolean isSendRemind) throws OtherException;

    /**
     * 根据会议配置，隐藏保密会议名
     *
     * @param meetingList
     * @return void
     * @author chenjc
     * @date 2024/4/9 15:31
     */
    void shadowSecrecyMeetingName(List<Meeting> meetingList);

    /**
     * 根据终端id获取进行中的会议
     */
    List<Meeting> findProgressListByNodeIds(List<String> nodeIds);

    /**
     * 获取用户是否能够访问指定会议
     *
     * @param meetingId
     * @param userId
     * @return boolean
     * @author chenjc
     * @date 2024/4/22 14:07
     */
    boolean getBrowseQualifiedForUser(String meetingId, String userId);

    Meeting createMeetingByZip(MultipartFile multipartFile, NavigationImportMeetingDTO params, List<String> checkPwdExtensionList);

    /**
     * 导航页获取会议信息
     *
     * @param meetingId
     * @param isCopy
     * @return
     */
    Meeting getNavigationMeetingInfo(String meetingId, Boolean isCopy);

    /**
     * 验证用户是否有会议操作权限
     *
     * @param meetingIds
     * @return
     */
    Boolean validateUserMeetingOperationPermission(Set<String> meetingIds);

    /**
     * 验证用户是否有参加会议
     *
     * @param meetingIds
     * @return
     */
    Boolean validateUserAttendMeetingPermission(Set<String> meetingIds);

    /**
     * 导航页获取会议详情
     *
     * @param meetingId
     * @return
     */
    MeetingDetailDTO getNavigationMeetingDetail(String meetingId);

    /**
     * 查询当前用户需要参加的会议
     *
     * @return com.baomidou.mybatisplus.core.metadata.IPage<com.deskmedia.business.meeting.entity.Meeting>
     */
    IPage<Meeting> getMyMeetingListPage(Map<String, Object> params, Integer pageNo, Integer pageSize);

    void meetingPackage(String meetingId, String exportContent, User user);

    public List<String> saveCopyMeetingLog(JSONObject params);

    public List<String> delMeetingLog(JSONObject params);

    public List<String> updateMeetingStatusLog(JSONObject params);

    public List<String> editMeetingLog(JSONObject params);

    List<UserMeetingStatisticsDayDTO> findUserMeetingStatisticsDay(String userId, String startDate, String endDate);
    List<UserMeetingStatisticsMonthDTO> findUserMeetingStatisticsMonth(String userId, String year);
}
