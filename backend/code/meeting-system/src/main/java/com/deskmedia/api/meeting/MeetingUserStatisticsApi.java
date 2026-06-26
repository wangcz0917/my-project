package com.deskmedia.api.meeting;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.service.MeetingStatisticsService;
import com.deskmedia.dto.UserAttendInfoDTO;
import com.deskmedia.enumer.UserType;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.ExcelUtils;
import com.deskmedia.utils.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 会议人员统计
 * @author zhuzhengshuai
 * @date 2024/11/21
 */

@RestController
@RequestMapping("/meetingUserStatistics")
public class MeetingUserStatisticsApi extends BaseApi {
    @Autowired
    private MeetingStatisticsService meetingStatisticsService;
    @Autowired
    private FileUtils fileUtils;
    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    private String uploadUrl;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数分页查询用户信息及出席率
     *
     * @param
     * @return
     * @Author:huyl
     * @Date: 2021/08/25 11:24
     */
    @Log(title = "获取用户列表", event = LogEvent.search, module = MenuEnum.USER_MANAGE)
    @PostMapping("/getUserAttendByDept")
    @PreAuthorize("@ss.hasPermission('meeting:user_statistics:list')")
    public ResultBean getUserListByDept(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String searchVal = params.getString("userSearch");
        String datatime = params.getString("datatime");
        String deptId = params.getString("deptId");
        Map<String, Object> condition = new HashMap<>();
        // 模糊查询字段
        condition.put("searchVal", searchVal);
        condition.put("deptId", deptId);
        // 查询人员类型为'普通人员'
        condition.put("userType", UserType.normal.getValue());
        // 一定时间内的出席率
        condition.put("datatime", datatime);
        IPage<UserAttendInfoDTO> result;
        result = meetingStatisticsService.findPageByNoDept(condition, pageNo, pageSize);
        return new ResultBean(result);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数分页查询用户信息及出席率
     *
     * @param
     * @return
     * @Author:huyl
     * @Date: 2021/08/25 18:24
     */
    @Log(title = "获取用户出席详情", event = LogEvent.search, module = MenuEnum.USER_MANAGE)
    @PostMapping("/getUserAttendInfoByUserId")
    @PreAuthorize("@ss.hasPermission('meeting:user_statistics:list')")
    public ResultBean getUserAttendInfoByUserId(@RequestBody JSONObject params) {
        String userId = params.getString("userId");
        String datatime = params.getString("datatime");
        Map<String, Object> condition = new HashMap<>();
        condition.put("userId", userId);
        condition.put("datatime", datatime);
        List<Map<String, Object>> userAttendInfoByUserId = meetingStatisticsService.getUserAttendInfoByUserId(condition);
        return new ResultBean(userAttendInfoByUserId);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 将查到的用户出席数据导出到Excel
     * getMeetingCountBySpecificTime
     *
     * @param
     * @return
     * @Author:huyl
     * @Date: 2021/08/04 15:24
     */
    @PostMapping("/sendTotalStaffInfo")
    @PreAuthorize("@ss.hasPermission('meeting:user_statistics:list')")
    public ResultBean sendTotalStaffInfo(@RequestBody JSONObject params) {
        String fileName = params.getString("fileName");
        String sheetTitle = params.getString("sheetTitle");
        String searchVal = params.getString("userSearch");
        String datatime = params.getString("datatime");
        String deptId = params.getString("deptId");
        if ("".equals(sheetTitle) || null == sheetTitle) {
            sheetTitle = "用户出勤统计";
        }
        Map<String, Object> condition = new HashMap<>();
        // 模糊查询字段
        condition.put("searchVal", searchVal);
        condition.put("deptId", deptId);
        // 查询人员类型为'普通人员'
        condition.put("userType", UserType.normal.getValue());
        // 一定时间内的出席率
        condition.put("datatime", datatime);

        List<Map<String, Object>> dataList = meetingStatisticsService.findUserInfoByNoDept(condition);
        List<String> columnNames = new LinkedList<>();
        columnNames.add("人员名称");
        columnNames.add("隶属公司");
        columnNames.add("人员职位");
        columnNames.add("出席次数");
        columnNames.add("缺席次数");
        columnNames.add("请假次数");
        columnNames.add("出席率");
        // 列名-数据对应表
        Map<Integer, Object> map = new HashMap<>();
        map.put(0, "userName");
        map.put(1, "company");
        map.put(2, "pstName");
        map.put(3, "attend");
        map.put(4, "absent");
        map.put(5, "leave");
        map.put(6, "attendRate");
        String Url = ExcelUtils.excelImport(uploadRoot, uploadUrl, fileName, sheetTitle, columnNames, dataList, map);
        if (minioEnabled){
            try {
                File file = new File(uploadRoot+"/UploadFile/Excel/"+fileName+".xlsx");
                fileUtils.saveFile(new FileInputStream(file), uploadRoot+"/UploadFile/Excel/"+fileName+".xlsx");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return new ResultBean(Url);
    }
}
