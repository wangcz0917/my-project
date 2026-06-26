package com.deskmedia.api.external;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.DatumSaveControlInfoDTO;
import com.deskmedia.dto.DatumUploadFileDTO;
import com.deskmedia.enumer.DatumAccessLimitEnum;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.FileProcessStatusEnum;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description:  议题对接接口
 *
 * @Author:zhouxiong
 * @Date:2022年6月16日16:47:36
 */
@Slf4j
@RestController
@RequestMapping("/external/datum")
public class ExternalMeetingDatumApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(ExternalMeetingDatumApi.class);

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private UserService userService;
    @Autowired
    private DatumService datumService;

    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private ThreadPoolTaskExecutor slicingThreadPool;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;


    @Value("${upload.url}")
    private String uploadUrl;

    private static final String NONEED = "noNeed";

    @Value("${upload.root}")
    private String uploadRoot;

    @Value("${slicing.service.url}")
    private String slicingServiceUrl;
    @Value("#{'${check-pwd.extensions:}'.split(',')}")
    private List<String> checkPwdExtensionList;

    /**
     * 获取文件列表
     *
     * @return
     * @author zhouxiong
     * @date 2022/6/16
     */
    @PostMapping("/list")
    public ResultBean list(@RequestBody JSONObject params) {
        logger.info("OA获取文件列表接口传入参数：" + params);
        // 接入会议id
        String meetingGuid = params.getString("meetingGuid");
        // 接入议题id
        List<String> topicGuids = null;
        //无纸化议题
        List<MeetingTopic> meetingTopicList = null;
        try{
            topicGuids = Optional.ofNullable(params.getJSONArray("topicGuids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
            meetingTopicList = CollUtil.isNotEmpty(topicGuids) ? meetingTopicService.lambdaQuery().in(MeetingTopic::getExternalKey, topicGuids).list() : Collections.emptyList();
            List<String> existTopicGuids = meetingTopicList.stream().map(MeetingTopic::getExternalKey).filter(StrUtil::isNotBlank).collect(Collectors.toList());
            Set<String> unknownTopicGuids = topicGuids.stream().filter(e -> !existTopicGuids.contains(e)).collect(Collectors.toSet());
            if(CollUtil.isNotEmpty(unknownTopicGuids)){
                return error("未知的议题唯一ID：" + CollUtil.join(unknownTopicGuids, ","));
            }
        }catch (Exception e){
            throw new OtherException("请检查议题参数是否正确。", e);
        }

        // 接入文件id
        List<String> fileGuids = null;
        try{
            fileGuids = Optional.ofNullable(params.getJSONArray("fileGuids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
        }catch (Exception e){
            throw new OtherException("请检查文件参数是否正确。", e);
        }

        // 文件名称
        String fileName = params.getString("fileName");
        //席媒会议id
        String meetingId = null;

        if (meetingGuid != null && !meetingGuid.equals("")) {
            Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));
            if (meeting == null) {
                return error("未查询到相应会议id的会议！");
            }
            meetingId = meeting.getPkid();
        } else {
            return error("会议id不能为空！");
        }

        LambdaQueryChainWrapper<MeetingDatum> meetingDatumQuery = meetingDatumService.lambdaQuery();
        meetingDatumQuery.eq(MeetingDatum::getMeetingId, meetingId);
        if(CollUtil.isNotEmpty(meetingTopicList)){
            meetingDatumQuery.in(MeetingDatum::getTopicId, meetingTopicList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));
        }
        if(CollUtil.isNotEmpty(fileGuids)){
            meetingDatumQuery.in(MeetingDatum::getNo, fileGuids);
        }
        if(StrUtil.isNotBlank(fileName)){
            Set<String> datumIds = datumService.lambdaQuery().like(Datum::getTitle, fileName).list().stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
            if(CollUtil.isNotEmpty(datumIds)){
                meetingDatumQuery.in(MeetingDatum::getDatumId, datumIds);
            }else{
                return new ResultBean(Collections.emptyList());
            }
        }

        // 查询文件信息
        List<MeetingDatum> meetingData = meetingDatumQuery.list();

        Map<String, Datum> datumMap = datumService.getMapByIds(meetingData.stream().map(MeetingDatum::getDatumId).collect(Collectors.toSet()));
        Map<String, User> createUserMap = userService.getMapByIds(meetingData.stream().map(MeetingDatum::getCreator).collect(Collectors.toSet()));
        //返回数据
        JSONArray result = new JSONArray();
        //对返回数据进行处理
        for (MeetingDatum meetingDatum : meetingData) {
            Datum datum = datumMap.get(meetingDatum.getDatumId());
            User createUser = createUserMap.get(meetingDatum.getCreator());
            if(datum == null || createUser == null){
                continue;
            }
            MeetingTopic meetingTopic = meetingTopicService.getById(meetingDatum.getTopicId());
            JSONObject meetingDatumInfo = new JSONObject();
            meetingDatumInfo.put("meetingGuid", meetingGuid);
            meetingDatumInfo.put("topicGuid", meetingTopic.getExternalKey());
            meetingDatumInfo.put("fileGuids", meetingDatum.getNo());
            meetingDatumInfo.put("fileName", datum.getTitle());
            meetingDatumInfo.put("fileExt", datum.getFileExt());
            meetingDatumInfo.put("fileSize", datum.getFileSize());
            meetingDatumInfo.put("fileCreator", datum.getCreator());
            meetingDatumInfo.put("fileCreatorName", createUser.getNickname());
            meetingDatumInfo.put("fileCreateTime", meetingDatum.getCreateTime());
            meetingDatumInfo.put("filePath", uploadUrl + FilePathEnum.cut_img_path.getValue() + datum.getRealPath());
            meetingDatumInfo.put("fileMemo", datum.getMemo());
            result.add(meetingDatumInfo);
        }
        // 返回数据
        return new ResultBean(result);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存资料并且处理
     *
     * @Author:zhouxiong
     * @Date:2022年6月20日15:50:12
     */
    @PostMapping("/save")
    public ResultBean save(HttpServletRequest request, @RequestBody JSONObject fileInfo) {

        logger.info("OA文件上传接口传入参数：" + fileInfo);
        if (fileInfo == null) {
            return error("没有要上传的文件！");
        }

        User contextUser = SystemContextHelper.getContextUser();

        //接入会议id
        String meetingGuid = fileInfo.getString("meetingGuid");
        //接入议题id
        String topicGuid = fileInfo.getString("topicGuid");
        //文件内容
        String datumMemo = fileInfo.getString("datumMemo");
        //选择的人员
        List<String> userGuids = null;
        //无纸化人员
        List<User> userList = null;
        List<String> userIds = null;
        try{
            userGuids = Optional.ofNullable(fileInfo.getJSONArray("userGuids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
            userList = CollUtil.isNotEmpty(userGuids) ? userService.lambdaQuery().in(User::getExternalKey, userGuids).list() : Collections.emptyList();
            List<String> existUserGuids = userList.stream().map(User::getExternalKey).filter(StrUtil::isNotBlank).collect(Collectors.toList());
            Set<String> unknownUserGuids = userGuids.stream().filter(e -> !existUserGuids.contains(e)).collect(Collectors.toSet());
            if(CollUtil.isNotEmpty(unknownUserGuids)){
                return error("未知的人员唯一ID：" + CollUtil.join(unknownUserGuids, ","));
            }
            userIds = userList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        }catch (Exception e){
            throw new OtherException("请检查人员参数是否正确。", e);
        }


        //文件基础数据
        MeetingDatum meetingDatum = new MeetingDatum();

        if (meetingGuid == null || meetingGuid.equals("")) {
            return error("未获取到会议信息！");
        }

        Meeting meeting = meetingService.getOne(new LambdaQueryWrapperX<Meeting>().eq(Meeting::getExternalKey, meetingGuid));
        if (meeting == null) {
            return error("未查询到对应id的会议！");
        }


        if (StrUtil.isBlank(topicGuid)) {
            return error("未获取到议题信息！");
        }
        MeetingTopic meetingTopic = meetingTopicService.getOne(new LambdaQueryWrapperX<MeetingTopic>().eq(MeetingTopic::getExternalKey, topicGuid));
        if (meetingTopic == null) {
            return error("未查询到对应id的议题！");
        }

        meetingDatum.setMeetingId(meeting.getPkid());
        meetingDatum.setTopicId(meetingTopic.getPkid());


        //上传资料
        JSONObject fileInfoJson = fileInfo.getJSONObject("fileList");
        JSONArray jsonArray = new JSONArray();
        jsonArray.add(fileInfoJson);
        List<DatumUploadFileDTO> uploadFileInfoList = datumUploadService.uploadFileInfoList(jsonArray, meetingDatum.getMeetingId(), uploadRoot, FilePathEnum.cut_img_path.getValue(), checkPwdExtensionList);

        //上传文件并返回需要切图的文件列表
        //封装文件控制信息
        DatumSaveControlInfoDTO datumSaveControlInfo = new DatumSaveControlInfoDTO();
        datumSaveControlInfo.setMeetingId(meetingDatum.getMeetingId());
        datumSaveControlInfo.setMeetingTopicId(meetingDatum.getTopicId());
        datumSaveControlInfo.setMeetingDatumId(meetingDatum.getDatumId());
        datumSaveControlInfo.setIsEditRemoveFile(false);
        datumSaveControlInfo.setModifyUserIds(CollUtil.join(userIds, ","));
        datumSaveControlInfo.setDatumMemo(datumMemo);
        datumSaveControlInfo.setAccessLimit(CollUtil.isEmpty(userIds) ? DatumAccessLimitEnum.All_USER.getValue() : DatumAccessLimitEnum.SPECIFY_USER.getValue());
        datumSaveControlInfo.setEncryptLevel(meetingDatum.getEncryptLevel());
        datumSaveControlInfo.setHasRedHeaderFile(meetingDatum.getHasRedHeaderFile());
        datumSaveControlInfo.setClientNotDownLoad(meetingDatum.getClientNotDownLoad());
        List<MeetingDatum> meetingDatumList = meetingDatumService.saveMeetingDatumList(datumSaveControlInfo, uploadFileInfoList, contextUser.getPkid());

        // 过滤出需要切图的文件
        List<MeetingDatum> needSlicingMeetingDatumList = meetingDatumList.parallelStream().filter(item -> FileProcessStatusEnum.croping.getValue().equals(item.getProcessStatus())).collect(Collectors.toList());
        meetingDatumService.meetingDatumSlicing(needSlicingMeetingDatumList);


        return new ResultBean("");
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 修改资料数据
     *
     * @Author:zhouxiong
     * @Date:2022年6月20日15:50:12
     */
    @PostMapping("/update")
    public ResultBean update(HttpServletRequest request, @RequestBody JSONObject fileInfo) {

        logger.info("OA文件修改接口传入参数：" + fileInfo);

        String fileGuid = fileInfo.getString("fileGuid");
        String fileName = fileInfo.getString("fileName");
        String fileMemo = fileInfo.getString("fileMemo");

        Datum datum = new Datum();

        if (StringUtil.isEmpty(fileGuid)) {
            return error("会议资料唯一ID不能为空！");
        } else {
            datum = datumService.lambdaQuery().eq(Datum::getExternalKey, fileGuid).list().stream().findFirst().orElse(null);
            if (datum == null) {
                return error("未查询到对应文件！");
            }
        }

        if (StringUtils.isNotEmpty(fileName)) {
            datum.setTitle(fileName);
        }

        if (StringUtils.isNotEmpty(fileMemo)) {
            datum.setMemo(fileMemo);
        }

        datumService.updateById(datum);
        return new ResultBean(fileGuid);

    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除资料
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @PostMapping("/delete")
    public ResultBean deleteMeetingDatumByID(@RequestBody JSONObject params) {
        logger.info("OA删除文件接口传入参数：" + params);

        // 接入议题id
        List<String> fileGuids = null;
        //无纸化议题
        Set<String> meetingDatumIds = null;
        try{
            fileGuids = Optional.ofNullable(params.getJSONArray("fileGuids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
            meetingDatumIds = meetingDatumService.lambdaQuery().in(MeetingDatum::getNo, fileGuids).list().stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        }catch (Exception e){
            throw new OtherException("请检查参数是否正确。", e);
        }
        meetingDatumService.deleteByIds(meetingDatumIds);
        return new ResultBean();
    }


}

