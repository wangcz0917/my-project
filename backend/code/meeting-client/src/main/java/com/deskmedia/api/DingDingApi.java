package com.deskmedia.api;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.auth.AuthInfo;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.enumer.*;
import com.deskmedia.business.other.service.DingApiService;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.ModuleService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.exception.OtherException;
import com.deskmedia.init.DoorInit;
import com.deskmedia.init.DoorUtil;
import com.deskmedia.utils.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/ding")
@Api(value = "钉钉登录api接口", tags = {"钉钉登录api接口"})
public class DingDingApi extends BaseApi {

    @Autowired
    private DingApiService dingApiService;
    @Autowired
    private UserService userService;
    @Resource
    private ModuleService moduleService;
    @Resource
    private FileFormatService fileFormatService;

    @Value("${haikang.userName}")
    private String hkuserName;
    @Value("${haikang.password}")
    private String hkpassword;
    @Value("${haikang.path}")
    private String hkpath;
    @Value("${haikang.ip}")
    private String hkIp;
    @Value("${haikang.port}")
    private short hkPort;


    /**
     * 钉钉免登
     *
     * @param code : 免登授权码
     * @return ：
     */
    @GetMapping("/freeLogin")
    @ApiOperation("免密登录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "code", required = true, value = "免登授权码", dataType = "String")}
    )
    public ResultBean freeLoginByCode(String code) {
        if (StringUtil.isEmpty(code)) {
            throw new OtherException("免登授权码不能为空");
        }
        User user = dingApiService.freeLogin(null, code);
        AuthInfo authInfo = new AuthInfo();
        authInfo.setUserId(user.getPkid());
        authInfo.setNickName(user.getNickname());
        updateAuthInfo(authInfo);
        return ok(user);
    }

    @GetMapping("/get")
    public ResultBean freeLoginByUserId(String id) {
        User user = userService.getById(id);
        AuthInfo authInfo = new AuthInfo();
        authInfo.setTopicId(null);
        authInfo.setMeetingId(null);
        updateAuthInfo(authInfo.setUserId(user.getPkid()));
        updateAuthInfo(authInfo);
        return ok(user);
    }


    /**
     * 会议审核
     *
     * @param meetingId
     * @param auditStatus
     * @param auditRemark
     * @return
     */
    @ApiOperation("会议审核")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "meetingId", value = "会议id", dataType = "Integer"),
            @ApiImplicitParam(name = "auditStatus", value = "审核状态 1通过 2拒绝", dataType = "Integer"),
            @ApiImplicitParam(name = "auditRemark", value = "审核备注")
    })
    @PostMapping("/audit")
    public ResultBean audit(String meetingId, Integer auditStatus, String auditRemark) {
//        if (meetingId == null || auditStatus == null) {
//            throw new OtherException("参数不能为空");
//        }
//
//        User user = getCurrentUser();
//        MeetingAppoint m = new MeetingAppoint();
//        m.setMeetingId(meetingId);
//        MeetingAppoint meetingAppoint = meetingOrderService.queryOne(m);
//        return meetingOrderService.updateAuditMeeting(user, meetingAppoint.getPkid(), auditStatus, auditRemark);
        return null;
    }

    /**
     * 海康威视门禁操作
     *
     * @param code 命令值：0-关闭，1-打开，2-常开，3-常关
     * @return com.deskmedia.base.ResultBean
     * @author chenjh
     * @since 2021/7/13 10:28
     */
    @PostMapping("door")
    public ResultBean door(Integer code, Integer roomId) {
        try {
            // TODO 后续根据会议室获取门禁配置地址
            DoorInit.initParems(hkpath, hkIp, hkPort, hkuserName, hkpassword);
            DoorUtil.OpOrCl_Door(-1, code);
        } catch (Exception e) {
            return fail("执行门禁操作出错");
        }
        return ok();
    }

    /**
     * 海康威视门禁状态
     *
     * @param roomId
     * @return com.deskmedia.base.ResultBean
     * @author chenjh
     * @since 2021/7/13 10:28
     */
    @PostMapping("/doorStatus")
    public ResultBean doorStatus(Integer roomId) {
        try {
            // TODO 后续根据会议室获取门禁配置地址
            DoorInit.initParems(hkpath, hkIp, hkPort, hkuserName, hkpassword);
        } catch (Exception e) {
            return fail("查询门禁状态出错");
        }
        return ok(DoorUtil.getDoorStatus());
    }

    /**
     * 海康威视门禁开门延时时间
     *
     * @param roomId
     * @param time   大于0 小于255
     * @return com.deskmedia.base.ResultBean
     * @author chenjh
     * @since 2021/7/15 10:28
     */
    @PostMapping("/setDoorOpenDuration")
    public ResultBean setDoorOpenDuration(Integer roomId, Integer time) {
        if (StringUtils.isEmpty(time)) {
            return fail("开门延时时间必填");
        }
        try {
            // TODO 后续根据会议室获取门禁配置地址
            DoorInit.initParems(hkpath, hkIp, hkPort, hkuserName, hkpassword);
        } catch (Exception e) {
            return fail("查询门禁状态出错");
        }

        return ok(DoorUtil.setDoorOpenDuration(time.byteValue()));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 角色权限
     *
     * @return
     * @Author:Ldx
     * @Date:2018/12/11 15:38
     */
    @PostMapping("/getUserModules")
    public ResultBean findModuleList() {

        JSONArray moduleJson = JSONArray.parseArray(JSONObject.toJSONString(moduleService.findModuleListByUserId(getAuthInfo().getUserId())));

        return new ResultBean(moduleJson);
    }

    /**
     * 通过文件的类型查找文件的各类格式和信息
     *
     * @param fileFormats
     * @return
     */
    @PostMapping("/file/getFileFormatsByModel")
    public ResultBean getFileFormatsByModel(String fileFormats) {

        if (fileFormats == null || "".equals(fileFormats)) {
            return fail("文件类型不能为空！");
        }
        ArrayList<Integer> params = new ArrayList<>();
        params.addAll(
                Arrays.stream(fileFormats.split(",")).map(v->Integer.valueOf(v)).collect(Collectors.toList())
        );
        // 根据枚举类的值查询所属文件类型
        List<FileFormat> list = this.fileFormatService.findFileFormatByModel(params);
        if (list == null || list.size() < 1) {
            return fail("未找到该类型的文件");
        }
        // 筛选 启用状态 和上传权限  的格式
        list = list.stream().filter(fileFormat -> FileFormatLimitOpt.valitaOpt(fileFormat.getLimitOperate(), FileFormatLimitOpt.UPLOAD.getValue()) && fileFormat.getStatus() == FileFormatStatus.normal.getValue()).collect(Collectors.toList());

        // 创建两个对象，接收的格式，和限定的格式
        StringBuffer accept = new StringBuffer();
        StringBuffer format = new StringBuffer();
        // 打包成特定字符
        for (FileFormat thisFormat : list) {
            accept.append(".").append(thisFormat.getExtension()).append(",");
            format.append(thisFormat.getExtension()).append(",");
        }
        format.deleteCharAt(format.length() - 1);
        accept.deleteCharAt(accept.length() - 1);

        // 打包成json
        JSONObject jsonObject = new JSONObject();

        jsonObject.put("accept", accept);
        jsonObject.put("format", format);

        return new ResultBean(jsonObject);
    }


}
