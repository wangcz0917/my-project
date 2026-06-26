package com.deskmedia.api.navigation;


import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ResultBean;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.meeting.entity.Datum;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.business.meeting.entity.MeetingDatumCatalogue;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.dto.DatumSaveControlInfoDTO;
import com.deskmedia.dto.DatumUploadFileDTO;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.FileProcessStatusEnum;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.utils.FileSizeUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.text.MessageFormat;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description: 会议向导资料API
 *
 * @Author:chenjiacheng
 * @Date:2018/8/28 9:15
 */
@RestController
@RequestMapping("/navigation/datum")
public class NavigationDatumApi extends BaseApi {

    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private DatumService datumService;
    @Autowired
    private UserService userService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private FileFormatService fileFormatService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private MeetingDatumUserAccesstLimitService meetingDatumUserAccesstLimitService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private ThreadPoolTaskExecutor slicingThreadPool;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MeetingDatumCatalogueService meetingDatumCatalogueService;
    @Autowired
    private LogCenterService logCenterService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${slicing.service.url}")
    private String slicingServiceUrl;
    @Value("#{'${check-pwd.extensions:}'.split(',')}")
    private List<String> checkPwdExtensionList;

    /**
     * Created with IntelliJ IDEA.
     * Description: 所有会议资料
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/list")
    public ResultBean list(@RequestBody JSONObject param) {

        String topicID = param.getString("topicID");

        String catalogueId = param.getString("catalogueId");

        //获取目录及子级目录
        if(StrUtil.isNotBlank(catalogueId)){
            Set<String> catalogueIds = meetingDatumCatalogueService.findChildList(catalogueId,topicID).stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
            catalogueIds.add(catalogueId);
            param.put("catalogueIds", catalogueIds);
        }

        JSONArray array = new JSONArray();

        List<MeetingDatum> meetingDatumList = meetingDatumService.findMeetingDatumListByParams(param);

        if (meetingDatumList != null) {

            meetingDatumList.forEach(meetingDatum -> {

                Datum datum = datumService.getById(meetingDatum.getDatumId());

                MeetingTopic meetingTopic = meetingTopicService.getById(meetingDatum.getTopicId());

                //资料信息不能为空
                if (datum == null) {
                    return;
                }

                User user = userService.getById(datum.getCreator());

                JSONObject meetingDatumJson = new JSONObject();
                meetingDatumJson.put("pkid", meetingDatum.getPkid());
                meetingDatumJson.put("title", datum.getTitle());
                meetingDatumJson.put("fileExt", datum.getFileExt());
                meetingDatumJson.put("hasPassword", meetingDatum.getHasPassword());
                meetingDatumJson.put("password", meetingDatum.getPassword());
                meetingDatumJson.put("processMethod", meetingDatum.getProcessMethod());
                if(StringUtils.isNotBlank(datum.getFileExt())){
                    FileFormat fileFormat = fileFormatService.findFileFormatByExtension(datum.getFileExt());
                    if(fileFormat!=null){
                        meetingDatumJson.put("bIcon",fileFormat.getBigIcon());
                    }else{
                        //TODO 默认图片
                        meetingDatumJson.put("bIcon","");
                    }
                }
                meetingDatumJson.put("fileSize", FileSizeUtils.setSize(datum.getFileSize().doubleValue()));
                meetingDatumJson.put("create", user == null ? "" : user.getNickname());
                meetingDatumJson.put("cropStatus",meetingDatum.getProcessStatus());
                meetingDatumJson.put("hasPassword",meetingDatum.getHasPassword());
                meetingDatumJson.put("accessLimit",meetingDatum.getAccessLimit());
                // 是否是红头文件
                meetingDatumJson.put("hasRedHeaderFile",meetingDatum.getHasRedHeaderFile());
                // 资料密级
                meetingDatumJson.put("encryptLevel",meetingDatum.getEncryptLevel());
                if (meetingTopic.getTaskTopicId()!=null){
                    meetingDatumJson.put("isTaskTopicDatum",true);
                    meetingDatumJson.put("taskTopicId",meetingTopic.getTaskTopicId());
                }else{
                    meetingDatumJson.put("isTaskTopicDatum",false);
                    meetingDatumJson.put("taskTopicId","");
                }

                array.add(meetingDatumJson);

            });

        }


        return new ResultBean(array);
    }





    /**
     * Created with IntelliJ IDEA.
     * Description:
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/info")
    public ResultBean info(@RequestBody JSONObject param) {

        JSONObject info = new JSONObject();

        String meetingDatumId = param.getString("meetingDatumId");

        //获取资料信息
        MeetingDatum meetingDatum = meetingDatumService.getById(meetingDatumId);

        //转为JSON数据
        if (meetingDatum != null) {

            //获取资料库信息
            Datum datum = datumService.getById(meetingDatum.getDatumId());

            //查询资料限制访问人员
            List<String> checkedTopicUserId = meetingDatumUserAccesstLimitService.findDatumUserAccesstLimitByDatumId(meetingDatum.getPkid());
            //防止空指针
            if (datum == null) {
                datum = new Datum();
            }

            info.put("meetingDatumId", meetingDatum.getPkid());
            info.put("datumId", datum.getPkid());
            info.put("datumMemo", datum.getMemo());
            info.put("datumName", datum.getTitle());
            info.put("datumUrl", datum.getInitPath());
            info.put("meetingTopicId", meetingDatum.getTopicId());
            info.put("checkedTopicUserId",checkedTopicUserId);
            info.put("encryptLevel",meetingDatum.getEncryptLevel());
            // 是否是红头文件
            info.put("hasRedHeaderFile",meetingDatum.getHasRedHeaderFile());
            info.put("clientNotDownLoad",meetingDatum.getClientNotDownLoad());
        }

        return new ResultBean(info);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 会议向导删除资料
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "会议向导删除资料", event = LogEvent.del, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/del")
    public ResultBean del(@RequestBody JSONObject param) {

        Set<String> meetingDatumIds = Optional.ofNullable(param.getJSONArray("meetingDatumIds")).map(e -> new HashSet<>(e.toJavaList(String.class))).orElseGet(HashSet::new);
        meetingDatumService.deleteByIds(meetingDatumIds);

        return new ResultBean();
    }



    @PostMapping("/getMeetingTopicUser")
    public ResultBean getMeetingTopicUser(@RequestBody JSONObject param) {

        String meetingId = param.getString("meetingId");
        String topicId = param.getString("topicId");

        if (meetingId == null) {
            throw new OtherException("未获取到会议信息");
        }
        if (topicId == null) {
            throw new OtherException("未获取到会议议题信息");
        }
        List<TopicUser> topicUsers = topicUserService.findTopicUserByMeetingIdAndTopicIdAndUserId(meetingId, topicId,null);
        return new ResultBean(topicUsers);
    }

}
