package com.deskmedia.api;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.api.request.*;
import com.deskmedia.api.response.*;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.config.SaveFileCache;
import com.deskmedia.dto.*;
import com.deskmedia.dto.http.request.SlicingRequest;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 资料模块
 *
 * @Author chenjiacheng
 * @Date 2019/7/1 10:27
 */
@RestController
@RequestMapping("datum")
public class DatumApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(DatumApi.class);

    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private MeetingDatumPageService meetingDatumPageService;
    @Autowired
    private MeetingDetailService meetingDetailService;
    @Autowired
    private DatumService datumService;
    @Autowired
    private MeetingDatumUserAccesstLimitService meetingDatumUserAccesstLimitService;
    @Autowired
    private DatumCommentDataService datumCommentDataService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private UserService userService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MeetingDatumCatalogueService meetingDatumCatalogueService;
    @Autowired
    private CommentImageService commentImageService;


    @Value("${upload.root}")
    private String uploadRoot;
    @Autowired
    private SaveFileCache saveFileCache;

    /**
     * 资料列表
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 23/8/2024 13:19
     */
    @Log(title = "资料列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("list")
    public ResultBean list(@RequestBody DatumListRequest request) {

        List<DatumListResponse> responses = new ArrayList<>();
        String meetingId = request.getMeetingId();
        String catalogueId = request.getCatalogueId();

        Set<String> topicIds = Optional.ofNullable(request.getTopicIds()).orElseGet(HashSet::new);
        String userId = request.getUserId();

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("会议id不能为空");
        }

        Map<String, Object> queryParam = new HashMap<>();
        queryParam.put("meetingID", meetingId);
        queryParam.put("topicIds", topicIds);
        queryParam.put("catalogueId", catalogueId);

        //获取会议资料
        List<MeetingDatum> meetingDatumList = meetingDatumService.findMeetingDatumListByParams(queryParam);

        //普通参会终端，对文件进行过滤
        if (BaseEntity.validPrimaryKey(userId)) {
            //过滤不是当前用户的个人新文件
            meetingDatumList.removeIf(meetingDatum -> BaseEntity.validPrimaryKey(meetingDatum.getUpdateSourceId()) && !userId.equals(meetingDatum.getCreator()));
            //过滤已经产生当前用户的个人新文件的源文件
            Set<String> sourceMeetingDatumIds = meetingDatumList.parallelStream().map(MeetingDatum::getUpdateSourceId).collect(Collectors.toSet());
            meetingDatumList.removeIf(meetingDatum -> sourceMeetingDatumIds.contains(meetingDatum.getPkid()));
        }

        //获取用户对每个资料的访问权限
        Map<String, MeetingDatumUserAccessLimit> meetingDatumIdToAccessLimitMap = new HashMap<>();
        if (BaseEntity.validPrimaryKey(userId)) {
            List<String> meetingDatumIds = meetingDatumList.parallelStream().map(MeetingDatum::getPkid).collect(Collectors.toList());
            meetingDatumIdToAccessLimitMap = meetingDatumUserAccesstLimitService.findDatumUserAccesstLimitMapByDatumIdList(meetingDatumIds, userId);
        }

        Meeting meeting = meetingService.getById(meetingId);


        for (MeetingDatum meetingDatum : meetingDatumList) {

            Datum datum = meetingDatum.getDatum();
            MeetingDatumUserAccessLimit accessLimit = meetingDatumIdToAccessLimitMap.get(meetingDatum.getPkid());

            if (datum == null) {
                continue;
            }

            //特定用户访问的文件
            if(BaseEntity.validPrimaryKey(userId)){
                if (DatumAccessLimitEnum.SPECIFY_USER.getValue().equals(meetingDatum.getAccessLimit())) {
                    //如果用户不能查看这份资料
                    if (accessLimit == null || !DatumAllowOpt.contain(accessLimit.getAllowOperate(), DatumAllowOpt.view)) {
                        continue;
                    }
                }
            }


            DatumListResponse datumListResponse = DatumListResponse.entityTo(uploadRoot, meetingDatum, datum);
            //设置用户对资料的访问权限
            datumListResponse.setAccessLimit(accessLimit == null ? DatumAllowOpt.all.getValue() : accessLimit.getAllowOperate());


            responses.add(datumListResponse);
        }

        return ok(responses);
    }

    /**
     * 资料统计
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 23/8/2024 13:19
     */
    @Log(title = "资料统计", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("list/count")
    public ResultBean listCount(@RequestBody DatumListRequest request) {

        int count = 0;
        ResultBean list = this.list(request);
        Object data = list.getData();
        if (data != null) {
            List<DatumListResponse> datumListResponses = (List<DatumListResponse>) data;
            count = datumListResponses.size();
        }

        return ok(count);
    }

    /**
     * 获取会议资料页
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/9 17:37
     */
    @Log(title = "获取会议资料页", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("pages")
    public ResultBean pages(@RequestBody DatumPagesRequest request) {

        String meetingDatumId = request.getMeetingDatumId();
        String userId = request.getUserId();
        if (StrUtil.isBlank(meetingDatumId)) {
            return fail("请输入会议资料id");
        }


        MeetingDatum meetingDatum = meetingDatumService.getById(meetingDatumId);
        if (meetingDatum == null) {
            return fail("未获取到会议资料信息");
        }


        List<MeetingDatumPage> datumPageList = meetingDatumPageService.getDatumPageOrderByPageNumber(meetingDatumId);

        List<DatumCommentData> meetingDatumCommentList = datumCommentDataService.list(new LambdaQueryWrapperX<DatumCommentData>()
                .eq(DatumCommentData::getMeetingDatumId, meetingDatumId)
                .eq(DatumCommentData::getCreator, userId));
        Map<String, List<DatumCommentData>> datumPageIdToCommentMap = meetingDatumCommentList.parallelStream().collect(Collectors.groupingBy(DatumCommentData::getDatumPageId));

        List<DatumPagesResponse> responses = new ArrayList<>();
        for (MeetingDatumPage meetingDatumPage : datumPageList) {
            List<DatumCommentData> datumCommentDataList = Optional.ofNullable(datumPageIdToCommentMap.get(meetingDatumPage.getPkid())).orElseGet(ArrayList::new);
            DatumCommentData datumCommentData = datumCommentDataList.stream().findFirst().orElseGet(DatumCommentData::new);
            DatumPagesResponse datumPagesResponse = DatumPagesResponse.entity(meetingDatumPage);
            datumPagesResponse.setDrawData(datumCommentData.getDrawData());
            datumPagesResponse.setRotate(datumCommentData.getRotate());
            responses.add(datumPagesResponse);
        }

        return ok(responses);
    }


    /**
     * 保存批注
     *
     * @Author chenjiacheng
     * @Date 2019/7/9 17:59
     */
    @Log(title = "保存批注", event = LogEvent.save, module = MenuEnum.CLIENT)
    @PostMapping("/saveComment")
    public ResultBean saveComment(@RequestBody DatumSaveCommentRequest request) {

        String fileKey = null;
        String fileVale = null;

        String userId = request.getUserId();
        String meetingDatumId = request.getMeetingDatumId();
        List<CommentCanvasDataDTO> commentCanvasDataList = request.getCanvasData();

        //判断批注数据
        if (CollUtil.isEmpty(commentCanvasDataList)) {
            return fail("未获取到批注数据，请检查参数");
        }

        MeetingDatum meetingDatum = meetingDatumService.getById(meetingDatumId);
        if (meetingDatum == null) {
            return fail("未获取会议资料信息");
        }


        try {

            //保存批注数据
            datumCommentDataService.saveDatumCommentData(meetingDatumId, userId, commentCanvasDataList);
            return ok();

        } catch (Exception e) {
            throw new OtherException("批注保存失败", e);
        }

    }


    /**
     * 保存图片批注
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/29 10:42
     */
    @Log(title = "保存图片批注", event = LogEvent.save, module = MenuEnum.CLIENT)
    @PostMapping("/saveImageComment")
    public ResultBean saveImageComment(@RequestBody DatumSaveImageCommentRequest request) {

        String userId = request.getUserId();
        String meetingDatumId = request.getMeetingDatumId();
        String imageBase64 = request.getImageBase64();

        if (BaseEntity.invalidPrimaryKey(userId)) {
            return fail("未获取到用户id，请检查参数");
        }
        //判断批注数据
        if (StrUtil.isBlank(imageBase64)) {
            return fail("未获取到批注图片，请检查参数");
        }

        MeetingDatum meetingDatum = meetingDatumService.getById(meetingDatumId);
        if (meetingDatum == null) {
            return fail("未获取会议资料信息");
        }

        try {

            //保存批注数据
            String meetingId = meetingDatum.getMeetingId();
            String topicId = meetingDatum.getTopicId();
            CommentImage commentImage = meetingDatumService.saveImage(meetingId, topicId, userId, meetingDatumId, uploadRoot, imageBase64);

            DatumSaveImageCommentResponse response = DatumSaveImageCommentResponse.entityTo(commentImage);
            return ok(response);
        } catch (Exception e) {

            logger.error("批注保存失败", e);
            return fail("批注保存失败");
        }

    }


    /**
     * 获取图片批注列表
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/29 10:42
     */
    @Log(title = "获取图片批注列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("imageComment/list")
    public ResultBean imageCommentList(@RequestBody DatumImageCommentListRequest request) {
        Set<String> imageCommentIds = request.getImageCommentIds();
        String meetingId = request.getMeetingId();
        String userId = request.getUserId();

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("ids", imageCommentIds);
        queryParams.put("userId", userId);
        queryParams.put("meetingId", meetingId);

        List<CommentImage> commentImageList = commentImageService.findListByParams(null, queryParams);
        List<DatumImageCommentListResponse> responses = commentImageList.stream().map(DatumImageCommentListResponse::entityTo).collect(Collectors.toList());
        return ok(responses);

    }


    /**
     * 修改源文件上传
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/19 17:27
     */
    @Log(title = "修改源文件上传", event = LogEvent.edit, module = MenuEnum.CLIENT)
    @PostMapping("updateSourceFile")
    public ResultBean updateSourceFile(DatumClientSaveCommentRequest request) {

        String fileKey = "";
        String fileVale = "";

        String userId = SystemContextHelper.getContextUser().getPkid();
        String meetingDatumId = request.getMeetingDatumId();
        MultipartFile file = request.getFile();

        if (file == null || file.isEmpty()) {
            return fail("文件不能为空");
        }

        if (BaseEntity.invalidPrimaryKey(meetingDatumId)) {
            return fail("源会议资料不能为空");
        }

        MeetingDatum meetingDatum = meetingDatumService.getById(meetingDatumId);
        if (meetingDatum == null) {
            return fail("未获取到会议资料信息");
        }

        //判断是否有修改权限
        if(DatumAccessLimitEnum.SPECIFY_USER.getValue().equals(meetingDatum.getAccessLimit())){
            MeetingDatumUserAccessLimit userAccessLimit = meetingDatumUserAccesstLimitService.lambdaQuery().eq(MeetingDatumUserAccessLimit::getMeetingDatumId, meetingDatumId).eq(MeetingDatumUserAccessLimit::getUserId, userId).list().stream().findFirst().orElse(null);
            if(userAccessLimit == null || !DatumAllowOpt.contain(userAccessLimit.getAllowOperate(), DatumAllowOpt.modify)){
                return fail("您无权修改该文件");
            }
        }

        //添加判断当前是否有人保存批注   @liuly  copy  升降机  guoxx
        synchronized (this) {
            if (meetingDatumPageService.getFileSaveConfig(meetingDatumId)) {
                fileKey = "file" + meetingDatumId + "_" + userId;
                fileVale = saveFileCache.get(fileKey);
                if (fileVale != null) {
                    throw new OtherException("当前文件有人正在保存中，请稍后再试。。。");
                } else {
                    saveFileCache.put(fileKey, meetingDatumId);
                }
            }
        }

        MeetingDatum meetingDatumPersonal = meetingDatumService.list(new LambdaQueryWrapperX<MeetingDatum>()
                .eq(MeetingDatum::getUpdateSourceId, meetingDatumId)
                .eq(MeetingDatum::getCreator, userId)
                .eq(MeetingDatum::getAccessLimit, DatumAccessLimitEnum.NEW_FILE.getValue())).stream().findAny().orElse(null);
        if (meetingDatumPersonal != null) {
            return fail("请勿重复操作");
        }

        try {

            //保存上传会议资料
            meetingDatum = meetingDatumService.updateSourceFile(meetingDatum, userId, file);
            meetingDatumService.meetingDatumSlicing(Collections.singletonList(meetingDatum));

            //清空数据
            if (!"".equals(fileKey)) {
                saveFileCache.removeElement(fileKey);
            }

            DatumClientSaveCommentResponse response = new DatumClientSaveCommentResponse();
            response.setMeetingDatumId(meetingDatum.getPkid());
            return ok(response);

        } catch (Exception e) {

            logger.error("修改源文件失败", e);

            //清空数据
            if (!"".equals(fileKey)) {
                saveFileCache.removeElement(fileKey);
            }
            return fail("修改源文件失败" + e.getMessage());

        }

    }


    /**
     * 文件上传
     *
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/3/14 15:05
     */
    @Log(title = "文件上传", event = LogEvent.file, module = MenuEnum.CLIENT)
    @RequestMapping("/uploadDatum")
    public ResultBean uploadDatum(DatumUploadDatumRequest requestParam) {

        String meetingTopicId = requestParam.getMeetingTopicId();
        MultipartFile file = requestParam.getFile();

        if (file == null || file.isEmpty()) {
            return fail("未获取到文件");
        }

        if (BaseEntity.invalidPrimaryKey(meetingTopicId)) {
            return fail("议题id不能为空");
        }

        //获取用户信息
        User nowUser = userService.getById(SystemContextHelper.getContextUser().getPkid());

        //用户不能为空
        if (nowUser == null) {
            throw new OtherException("未获取到用户信息");
        }

        //获取议题信息
        MeetingTopic meetingTopic = meetingTopicService.getById(meetingTopicId);
        if (meetingTopic == null) {
            return fail("未获取到议题信息");
        }

        //封装文件控制信息
        DatumSaveControlInfoDTO datumSaveControlInfo = new DatumSaveControlInfoDTO();
        datumSaveControlInfo.setMeetingId(meetingTopic.getMeetingId());
        datumSaveControlInfo.setMeetingTopicId(meetingTopic.getPkid());
        datumSaveControlInfo.setCatalogueId(MeetingDatumCatalogue.LEVEL_PARENT_ID);

        //保存上传会议资料，并切图文件
        List<MeetingDatum> meetingDatumList = meetingDatumService.saveMeetingDatumFiles(datumSaveControlInfo, nowUser.getPkid(), new MultipartFile[]{file});
        meetingDatumService.meetingDatumSlicing(meetingDatumList);

        return new ResultBean("上传成功");
    }


    /**
     * 资料目录列表
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/29 10:42
     */
    @Log(title = "资料目录列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("catalogue/list")
    public ResultBean catalogueList(@RequestBody DatumCatalogueListRequest request) {

        String meetingId = request.getMeetingId();
        List<String> topicIds = request.getTopicIds();
        String catalogueParentId = request.getCatalogueParentId();

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("请输入会议id");
        }

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("meetingId", meetingId);
        queryParams.put("topicIds", topicIds);
        queryParams.put("catalogueParentId", catalogueParentId);

        List<MeetingDatumCatalogue> meetingDatumCatalogueList = meetingDatumCatalogueService.findListByParams(queryParams);
        List<DatumCatalogueListResponse> responses = meetingDatumCatalogueList.stream().map(DatumCatalogueListResponse::entityTo).collect(Collectors.toList());
        return ok(responses);
    }


}
