package com.deskmedia.api.meeting;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.api.meeting.vo.MeetingStatisticsAttendanceMonthVO;
import com.deskmedia.api.meeting.vo.MeetingStatisticsAttendanceYearVO;
import com.deskmedia.api.meeting.vo.UserAttendanceStatisticsVO;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.SelectorUsersDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;

import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName MeetingStatisticsApi
 * @Description TODO
 * @Author hyl
 * @Date 2021/8/4 14:53
 **/

@RestController
@RequestMapping("/meetingStatistics")
public class MeetingStatisticsApi extends BaseApi {

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;


    /**
     * 获取会议出席情况统计-年
     * @param params
     * @author chenjc
     * @date 2025-01-20 18:14
     */
    @Log(title = "获取会议出席情况统计-年", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("attendance/year")
    @PreAuthorize("@ss.hasPermission('meeting:meeting_statistics:list')")
    public ResultBean attendanceYear(@RequestBody JSONObject params) {
        Integer year = params.getInteger("year");
        List<MeetingStatisticsAttendanceYearVO> countList = this.getMeetingAttendanceYear(year);
        return new ResultBean(countList);
    }

    /**
     * 导出会议出席情况统计-年
     * @param params
     * @author chenjc
     * @date 2025-01-20 18:14
     */
    @Log(title = "导出会议出席情况统计-年", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("attendance/year/export")
    @PreAuthorize("@ss.hasPermission('meeting:meeting_statistics:list')")
    public void attendanceYearExport(@RequestBody JSONObject params, HttpServletResponse response) {
        Integer year = params.getInteger("year");

        List<Map<String, Object>> rows = this.getMeetingAttendanceYear(year).stream().map(e -> {

            Map<String, Object> map = new LinkedHashMap<>();
            String yearMonth = e.getYear() + "年" + e.getMonth() + "月";
            Integer meetingCount = e.getMeetingCount();
            Long signInCount = e.getSignInCount();
            Long absentCount = e.getAbsentCount();
            Long askOffCount = e.getAskOffCount();

            map.put("时间", yearMonth);
            map.put("会议次数", meetingCount);
            map.put("出席人数", signInCount);
            map.put("缺席人数", absentCount);
            map.put("请假人数", askOffCount);
            return map;
        }).collect(Collectors.toList());

        response.setContentType("application/octet-stream;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename="+""+year+"年会议概况"+".xls");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);

        // 通过工具类创建writer，默认创建xls格式
        try(OutputStream out = response.getOutputStream();
            ExcelWriter writer = ExcelUtil.getWriter()){
            writer.write(rows, true);
            writer.flush(out);
        } catch (IOException e) {
            throw new OtherException("导出失败", e);
        }
    }


    /**
     * 获取会议出席情况统计-月
     * @param params
     * @author chenjc
     * @date 2025-01-20 18:14
     */
    @Log(title = "获取会议出席情况统计-月", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("attendance/month")
    @PreAuthorize("@ss.hasPermission('meeting:meeting_statistics:list')")
    public ResultBean attendanceMonth(@RequestBody JSONObject params) {
        Integer year = params.getInteger("year");
        Integer month = params.getInteger("month");
        Integer pageNo = params.getInteger("pageNo");
        Integer pageSize = params.getInteger("pageSize");

        IPage<MeetingStatisticsAttendanceMonthVO> AttendanceInfoMonthList = this.getMeetingAttendanceMonth(year, month, pageNo, pageSize);
        return new ResultBean(AttendanceInfoMonthList);
    }

    /**
     * 导出会议出席情况统计-月
     * @param params
     * @author chenjc
     * @date 2025-01-20 18:14
     */
    @Log(title = "导出会议出席情况统计-月", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("attendance/month/export")
    @PreAuthorize("@ss.hasPermission('meeting:meeting_statistics:list')")
    public void attendanceMonthExport(@RequestBody JSONObject params, HttpServletResponse response) {

        Integer year = params.getInteger("year");
        Integer month = params.getInteger("month");
        List<Map<String, Object>> rows = this.getMeetingAttendanceMonth(year, month, 0, -1).getRecords().stream().map(e -> {
            Map<String, Object> map = new LinkedHashMap<>();
            String meetingName = e.getMeetingName();
            String meetingOpenDate = e.getMeetingOpenDate();
            String meetingCloseDate = e.getMeetingCloseDate();
            List<String> signInUserList = e.getSignInUserList();
            List<String> absentUserList = e.getAbsentUserList();
            List<String> askOffUserList = e.getAskOffUserList();

            map.put("会议名称", meetingName);
            map.put("会议开始时间", meetingOpenDate);
            map.put("会议结束时间", meetingCloseDate);
            map.put("出席人数", signInUserList.size());
            map.put("缺席人数", absentUserList.size());
            map.put("请假人数", askOffUserList.size());
            return map;
        }).collect(Collectors.toList());

        response.setContentType("application/octet-stream;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename="+""+year+"年"+month+"月会议概况单月信息"+".xls");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);

        // 通过工具类创建writer，默认创建xls格式
        try(OutputStream out = response.getOutputStream();
            ExcelWriter writer = ExcelUtil.getWriter()){
            writer.write(rows, true);
            writer.flush(out);
        } catch (IOException e) {
            throw new OtherException("导出失败", e);
        }
    }


    /**
     * 用户出席情况统计
     * @param params
     * @author chenjc
     * @date 2025-01-20 18:14
     */
    @Log(title = "用户出席情况统计", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("userAttendance")
    @PreAuthorize("@ss.hasPermission('meeting:meeting_statistics:list')")
    public ResultBean userAttendance(@RequestBody JSONObject params) {
        Integer year = params.getInteger("year");
        Integer startMonth = params.getInteger("startMonth");
        Integer endMonth = params.getInteger("endMonth");
        Integer pageNo = params.getInteger("pageNo");
        Integer pageSize = params.getInteger("pageSize");
        String search = params.getString("search");
        String departmentId = params.getString("departmentId");

        IPage<UserAttendanceStatisticsVO> iPage = this.getUserAttendanceMonth(year, startMonth, endMonth, pageNo, pageSize, departmentId, search);
        return new ResultBean(iPage);
    }

    /**
     * 用户出席情况统计导出
     * @param params
     * @author chenjc
     * @date 2025-01-20 18:14
     */
    @Log(title = "用户出席情况统计导出", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("userAttendance/export")
    @PreAuthorize("@ss.hasPermission('meeting:meeting_statistics:list')")
    public void userAttendanceExport(@RequestBody JSONObject params, HttpServletResponse response) {
        Integer year = params.getInteger("year");
        Integer startMonth = params.getInteger("startMonth");
        Integer endMonth = params.getInteger("endMonth");
        String departmentId = params.getString("departmentId");
        String search = params.getString("search");
        List<Map<String, Object>> rows = this.getUserAttendanceMonth(year, startMonth, endMonth, 0, -1, departmentId, search).getRecords().stream().map(e -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("人员名称", e.getNickname());
            map.put("隶属公司", e.getCompany());
            map.put("人员职位", e.getUserRank());
            map.put("出席次数", e.getSignInCount());
            map.put("缺席次数", e.getAbsentCount());
            map.put("请假次数", e.getAskOffCount());
            map.put("出席率", e.getAttendanceRate());
            return map;
        }).collect(Collectors.toList());

        response.setContentType("application/octet-stream;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=会议人员统计.xls");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);

        // 通过工具类创建writer，默认创建xls格式
        try(OutputStream out = response.getOutputStream();
            ExcelWriter writer = ExcelUtil.getWriter()){
            writer.write(rows, true);
            writer.flush(out);
        } catch (IOException e) {
            throw new OtherException("导出失败", e);
        }

    }





    /**
     * 获取会议出席情况统计-年
     * @param year
     * @author chenjc
     * @date 2025-01-22 15:02
     */
    private List<MeetingStatisticsAttendanceYearVO> getMeetingAttendanceYear(Integer year){

        LambdaQueryWrapperX<Meeting> meetingLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        meetingLambdaQueryWrapperX.eq(Meeting::getType, MeetingTypeEnum.ORDINARY.getValue());
        meetingLambdaQueryWrapperX.in(Meeting::getStatus, Arrays.asList(MeetingStatus.ended.getValue()));
        meetingLambdaQueryWrapperX.between(Meeting::getOpenTime, year + "-01-01 00:00:00", year + "-12-31 23:59:59");
        List<Meeting> meetingList = meetingService.list(meetingLambdaQueryWrapperX);
        Set<String> meetingIds = meetingList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        List<TopicUser> topicUserList = new ArrayList<>();
        if(CollUtil.isNotEmpty(meetingIds)){
            topicUserList = topicUserService.lambdaQuery().in(TopicUser::getMeetingId, meetingIds).list();
        }

        //获取会议单位
        Map<String, String> meetingUnitMap = paramConfigBusinessService.findList(new ArrayList<>(meetingIds), MeetingParamConfig.MEETING_UNIT.name()).stream().collect(Collectors.toMap(ParamConfigBusiness::getBusinessId, ParamConfigBusiness::getConfigValue));

        Map<String, List<TopicUser>> meetingTopicUserMap = topicUserList.stream().collect(Collectors.groupingBy(TopicUser::getMeetingId));
        Map<String, List<Meeting>> meetingMap = meetingList.stream().collect(Collectors.groupingBy(e -> DateUtil.format(e.getOpenTime(), "yyyy-MM")));

        List<MeetingStatisticsAttendanceYearVO> countList = new ArrayList<>();
        for (int i = 1; i <= 12 ; i++) {

            MeetingStatisticsAttendanceYearVO attendanceYearInfo = new MeetingStatisticsAttendanceYearVO();
            String yearMonth = year.toString() + "-" + String.format("%02d", i);
            List<TopicUser> topicUserListMonth = new ArrayList<>();
            Set<String> meetingIdsMonth = Optional.ofNullable(meetingMap.get(yearMonth)).orElseGet(ArrayList::new).stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
            for (String meetingId : meetingIdsMonth) {
                String meetingUnit = Optional.ofNullable(meetingUnitMap.get(meetingId)).orElse(MeetingUnitEnum.meeting.getValue());
                List<TopicUser> meetingTopicUserList = meetingTopicUserMap.get(meetingId);
                if(meetingTopicUserList != null){
                    //如果是会议单位则统计任意一个议题的参会状态
                    if(MeetingUnitEnum.meeting.getValue().equals(meetingUnit)){
                        Optional.ofNullable(meetingTopicUserList.get(0)).ifPresent(topicUser -> topicUserListMonth.addAll(meetingTopicUserList.stream().filter(e -> e.getTopicId().equals(topicUser.getTopicId())).collect(Collectors.toList())));
                    }
                    //议题模式则分别统计每个议题的参会状态
                    else{
                        topicUserListMonth.addAll(meetingTopicUserList);
                    }
                }
            }

            long signInCount = topicUserListMonth.stream().filter(e -> UserSignTypeEnum.SignIn.getValue().equals(e.getUserSignStatus())).count();
            long absentCount = topicUserListMonth.stream().filter(e -> UserSignTypeEnum.Absent.getValue().equals(e.getUserSignStatus()) || e.getUserSignStatus() == null).count();
            long askOffCount = topicUserListMonth.stream().filter(e -> UserSignTypeEnum.AskOff.getValue().equals(e.getUserSignStatus())).count();

            attendanceYearInfo.setYear(year);
            attendanceYearInfo.setMonth(i);
            attendanceYearInfo.setMeetingCount(meetingIdsMonth.size());
            attendanceYearInfo.setSignInCount(signInCount);
            attendanceYearInfo.setAbsentCount(absentCount);
            attendanceYearInfo.setAskOffCount(askOffCount);
            countList.add(attendanceYearInfo);
        }
        return countList;
    }

    /**
     * 获取会议出席情况统计-月
     * @param year
     * @param month
     * @param pageNo
     * @param pageSize
     * @author chenjc
     * @date 2025-01-22 15:03
     */
    private IPage<MeetingStatisticsAttendanceMonthVO> getMeetingAttendanceMonth(Integer year, Integer month, Integer pageNo, Integer pageSize){

        LambdaQueryWrapperX<Meeting> meetingLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        meetingLambdaQueryWrapperX.eq(Meeting::getType, MeetingTypeEnum.ORDINARY.getValue());
        meetingLambdaQueryWrapperX.in(Meeting::getStatus, Arrays.asList(MeetingStatus.ended.getValue()));
        meetingLambdaQueryWrapperX.between(Meeting::getOpenTime, year + "-" +String.format("%02d", month) + "-01 00:00:00", year + "-" + String.format("%02d", month) + "-"+ YearMonth.of(year, month).atEndOfMonth().getDayOfMonth()+" 23:59:59");
        meetingLambdaQueryWrapperX.orderByDesc(BaseEntity::getCreateTime);
        Page<Meeting> meetingPage = meetingService.page(new Page<>(pageNo, pageSize), meetingLambdaQueryWrapperX);
        List<Meeting> meetingList = meetingPage.getRecords();
        Set<String> meetingIds = meetingList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());

        //获取会议单位
        Map<String, String> meetingUnitMap = paramConfigBusinessService.findList(new ArrayList<>(meetingIds), MeetingParamConfig.MEETING_UNIT.name()).stream().collect(Collectors.toMap(ParamConfigBusiness::getBusinessId, ParamConfigBusiness::getConfigValue));


        List<TopicUser> topicUserList = new ArrayList<>();
        if(CollUtil.isNotEmpty(meetingIds)){
            topicUserList = topicUserService.lambdaQuery().in(TopicUser::getMeetingId, meetingIds).list();
        }

        //获取参会人员的用户信息
        Map<String, User> userMap = userService.getMapByIds(topicUserList.stream().map(TopicUser::getUserId).collect(Collectors.toSet()));
        Map<String, List<TopicUser>> meetingTopicUserMap = topicUserList.stream().collect(Collectors.groupingBy(TopicUser::getMeetingId));

        IPage<MeetingStatisticsAttendanceMonthVO> attendanceMonthInfoList = meetingPage.convert(meeting -> {
            String meetingUnit = Optional.ofNullable(meetingUnitMap.get(meeting.getPkid())).orElse(MeetingUnitEnum.meeting.getValue());
            MeetingStatisticsAttendanceMonthVO attendanceMonthInfo = new MeetingStatisticsAttendanceMonthVO();
            List<TopicUser> topicUserListMeeting = new ArrayList<>();

            List<TopicUser> topicUserListTemp = meetingTopicUserMap.get(meeting.getPkid());
            if(topicUserListTemp != null){
                //如果是会议单位则统计任意一个议题的参会状态
                if(MeetingUnitEnum.meeting.getValue().equals(meetingUnit)){
                    Optional.ofNullable(topicUserListTemp.get(0)).ifPresent(topicUser -> topicUserListMeeting.addAll(topicUserListTemp.stream().filter(e -> e.getTopicId().equals(topicUser.getTopicId())).collect(Collectors.toList())));
                }
                //议题模式则分别统计每个议题的参会状态
                else{
                    topicUserListMeeting.addAll(topicUserListTemp);
                }
            }


            List<User> signInUserList = topicUserListMeeting.stream().filter(e -> UserSignTypeEnum.SignIn.getValue().equals(e.getUserSignStatus()) && userMap.get(e.getUserId()) != null).map(e -> userMap.get(e.getUserId())).collect(Collectors.toList());
            List<User> absentUserList = topicUserListMeeting.stream().filter(e -> (UserSignTypeEnum.Absent.getValue().equals(e.getUserSignStatus())  || e.getUserSignStatus() == null) && userMap.get(e.getUserId()) != null).map(e -> userMap.get(e.getUserId())).collect(Collectors.toList());
            List<User> askOffUserList = topicUserListMeeting.stream().filter(e -> UserSignTypeEnum.AskOff.getValue().equals(e.getUserSignStatus()) && userMap.get(e.getUserId()) != null).map(e -> userMap.get(e.getUserId())).collect(Collectors.toList());

            attendanceMonthInfo.setMeetingName(meeting.getMeetingName());
            attendanceMonthInfo.setMeetingOpenDate(meeting.getOpenTime() != null ? DateUtil.format(meeting.getOpenTime(), ConstKit.DEFAULT_DATE_FORMAT_CHINESE) : null);
            attendanceMonthInfo.setMeetingCloseDate(meeting.getCloseTime() != null ? DateUtil.format(meeting.getCloseTime(), ConstKit.DEFAULT_DATE_FORMAT_CHINESE) : null);
            attendanceMonthInfo.setSignInUserList(signInUserList.stream().sorted(Comparator.comparing(User::getSort)).map(User::getNickname).collect(Collectors.toList()));
            attendanceMonthInfo.setAbsentUserList(absentUserList.stream().sorted(Comparator.comparing(User::getSort)).map(User::getNickname).collect(Collectors.toList()));
            attendanceMonthInfo.setAskOffUserList(askOffUserList.stream().sorted(Comparator.comparing(User::getSort)).map(User::getNickname).collect(Collectors.toList()));

            return attendanceMonthInfo;
        });

        return attendanceMonthInfoList;
    }



    /**
     * 获取用户出席情况统计
     * @param year
     * @param startMonth
     * @param endMonth
     * @param pageNo
     * @param pageSize
     * @param departmentId
     * @author chenjc
     * @date 2025-02-11 14:18
     */
    private IPage<UserAttendanceStatisticsVO> getUserAttendanceMonth(Integer year, Integer startMonth,Integer endMonth, Integer pageNo, Integer pageSize, String departmentId, String userSearch){

        SelectorUsersDTO selectorUsersDTO = new SelectorUsersDTO();
        selectorUsersDTO.setDepartmentId(departmentId);

        //用户类型条件
        List<Integer> userTypes = Arrays.asList(UserType.normal.getValue(), UserType.systemManager.getValue(), UserType.work.getValue(), UserType.clerk.getValue());
        //用户状态条件
        List<Integer> userStatuses = Collections.singletonList(UserStatus.normal.getValue());
        selectorUsersDTO.setUserTypes(userTypes);
        selectorUsersDTO.setUserStatuses(userStatuses);
        selectorUsersDTO.setExcludeUserIds(User.ADMIN_IDS);
        selectorUsersDTO.setSearch(userSearch);

        IPage<User> page = new Page<>(pageNo, pageSize);
        IPage<User> pageByParams = userService.findPageByParams(page, selectorUsersDTO);


        LambdaQueryWrapperX<Meeting> meetingLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        meetingLambdaQueryWrapperX.eq(Meeting::getType, MeetingTypeEnum.ORDINARY.getValue());
        meetingLambdaQueryWrapperX.in(Meeting::getStatus, Arrays.asList(MeetingStatus.ended.getValue()));
        meetingLambdaQueryWrapperX.between(Meeting::getOpenTime, year + "-" +String.format("%02d", startMonth) + "-01 00:00:00", year + "-" + String.format("%02d", endMonth) + "-"+ YearMonth.of(year, endMonth).atEndOfMonth().getDayOfMonth()+" 23:59:59");
        List<Meeting> meetingList = meetingService.list(meetingLambdaQueryWrapperX);


        List<String> userIds = pageByParams.getRecords().stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        List<String> meetingIds = meetingList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //插入两个无效元素，防止空集合为条件
        userIds.add(BaseEntity.PRIMARY_KEY_INVALID_VALUE);
        meetingIds.add(BaseEntity.PRIMARY_KEY_INVALID_VALUE);

        //获取会议单位
        Map<String, String> meetingUnitMap = paramConfigBusinessService.findList(new ArrayList<>(meetingIds), MeetingParamConfig.MEETING_UNIT.name()).stream().collect(Collectors.toMap(ParamConfigBusiness::getBusinessId, ParamConfigBusiness::getConfigValue));

        LambdaQueryWrapperX<TopicUser> topicUserLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        topicUserLambdaQueryWrapperX.in(TopicUser::getUserId, userIds);
        topicUserLambdaQueryWrapperX.in(TopicUser::getMeetingId, meetingIds);
        List<TopicUser> topicUserList = new ArrayList<>();
        Map<String, List<TopicUser>> meetingTopicUserListMap = topicUserService.list(topicUserLambdaQueryWrapperX).stream().collect(Collectors.groupingBy(TopicUser::getMeetingId));

        for (String meetingId : meetingIds) {
            List<TopicUser> topicUserListTemp = meetingTopicUserListMap.get(meetingId);
            if(topicUserListTemp != null){
                String meetingUnit = Optional.ofNullable(meetingUnitMap.get(meetingId)).orElse(MeetingUnitEnum.meeting.getValue());
                //如果是会议单位则统计任意一个议题的参会状态
                if(MeetingUnitEnum.meeting.getValue().equals(meetingUnit)){
                    Optional.ofNullable(topicUserListTemp.get(0)).ifPresent(topicUser -> topicUserList.addAll(topicUserListTemp.stream().filter(e -> e.getTopicId().equals(topicUser.getTopicId())).collect(Collectors.toList())));
                }
                //议题模式则分别统计每个议题的参会状态
                else{
                    topicUserList.addAll(topicUserListTemp);
                }
            }
        }

        //每个用户的会议出席情况
        Map<String, List<TopicUser>> userAttendanceMap = topicUserList.stream().collect(Collectors.groupingBy(TopicUser::getUserId));

        IPage<UserAttendanceStatisticsVO> iPage = pageByParams.convert(user -> {

            List<TopicUser> topicUserListMeeting = Optional.ofNullable(userAttendanceMap.get(user.getPkid())).orElseGet(ArrayList::new);

            Long signInCount = topicUserListMeeting.stream().filter(e -> UserSignTypeEnum.SignIn.getValue().equals(e.getUserSignStatus())).count();
            Long absentCount = topicUserListMeeting.stream().filter(e -> UserSignTypeEnum.Absent.getValue().equals(e.getUserSignStatus())  || e.getUserSignStatus() == null).count();
            Long askOffCount = topicUserListMeeting.stream().filter(e -> UserSignTypeEnum.AskOff.getValue().equals(e.getUserSignStatus())).count();

            BigDecimal totalCount = new BigDecimal(signInCount + absentCount + askOffCount);

            UserAttendanceStatisticsVO userAttendanceStatisticsVO = new UserAttendanceStatisticsVO();
            userAttendanceStatisticsVO.setNickname(user.getNickname());
            userAttendanceStatisticsVO.setCompany(user.getCompany());
            userAttendanceStatisticsVO.setUserRank(user.getUserRank());
            userAttendanceStatisticsVO.setSignInCount(signInCount);
            userAttendanceStatisticsVO.setAbsentCount(absentCount);
            userAttendanceStatisticsVO.setAskOffCount(askOffCount);
            userAttendanceStatisticsVO.setAttendanceRate(totalCount.intValue() == 0 ? 0 : new BigDecimal(signInCount).divide(totalCount, 2, RoundingMode.HALF_UP).doubleValue());
            return userAttendanceStatisticsVO;
        });

        return iPage;
    }

}
