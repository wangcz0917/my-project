package com.deskmedia.api.file;


import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.ResultBean;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.meeting.entity.Datum;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.business.meeting.entity.MeetingDatumPage;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.DatumService;
import com.deskmedia.business.meeting.service.MeetingDatumService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.SystemFontService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.http.response.SlicingResponse;
import com.deskmedia.dto.http.response.SystemFontListResponse;
import com.deskmedia.enumer.ClientType;
import com.deskmedia.enumer.FileProcessStatusEnum;
import com.deskmedia.socket.SocketSend;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 切图应用回调API
 * 改动此接口路径请注意常量配置 {@link com.deskmedia.base.ConstKit#SLICING_CALLBACK_URL}
 *
 * @Author:chenjiacheng
 * @Date:2019/3/8 14:18
 */
@RestController
@RequestMapping("/slicing")
public class SlicingApi extends BaseApi {


    private static final Logger logger = LoggerFactory.getLogger(SlicingApi.class);


    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private UserService userService;

    @Autowired
    private WebSocketConfigService webSocketConfigService;

    @Autowired
    private DatumService datumService;

    @Autowired
    private MeetingTopicService meetingTopicService;

    @Autowired
    private RoomMeetingService roomMeetingService;

    @Autowired
    private SystemFontService systemFontService;

    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    private String uploadUrl;

    /**
     * @author dengjunpeng
     * @Description websocket通知
     * @date 2021/6/10
     */
    @PostMapping("slicingProgress")
    @PermitAll
    public void slicingProgress(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        // 通知后台刷新进度
        String progressCommand = SocketSend.composeSendInfo("slicingProgress", params.toJSONString(), null, null, null, new Integer[]{ClientType.SYSTEM.getValue()} );
        // 获取websocket配置
        WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfigByMeetingId(meetingId);
        if (defaultWebSocketConfig == null) {
            logger.error("websocket服务不存在，会议id：{}", meetingId);
            return;
        }
        // 请求的websocket地址
        String address = defaultWebSocketConfig.getAddress();
        // 判断是否开启了内部ip地址配置
        if (ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
            // 是开启则获取内部的websocketIP地址
            address = defaultWebSocketConfig.getInternalAddress();
        }
        // 通知客户端加载资料
        SocketSend.sendSimple(address, progressCommand);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存切图回调信息
     *
     * @Author:chenjiacheng
     * @Date:2019/3/8 14:27
     */
    @PostMapping("/slicingCallback")
    @PermitAll
    public void slicingCallback(@RequestBody SlicingResponse response) {


        new Thread(() -> {

            try{

                logger.info(MessageFormat.format("开始处理切图回调信息, 回调内容={0}", JSONObject.toJSONString(response)));
                //延迟几秒钟，避免其他服务上传的小文件处理过快导出数据查询失败问题
                Thread.sleep(2000);

                // PPT源文件是否成功压缩
                Boolean isSuccessCompression = response.getIsSuccessCompression();

                String meetingDatumId = response.getMeetingDatumId();
                Integer processResult = response.getProcessResult();
                Boolean clearPassword = Optional.ofNullable(response.getClearPassword()).orElse(false);

                Integer code = response.getCode();

                String msg = response.getMsg();


                //资料信息
                Datum datum = null;
                MeetingDatum meetingDatum = null;


                //会议资料ID不能为空
                if (meetingDatumId != null) {

                    //获取会议资料信息
                    meetingDatum = meetingDatumService.getById(meetingDatumId);
                    String tenantId = null;
                    if (meetingDatum != null) {
                        User user = userService.getById(meetingDatum.getCreator());
                        tenantId = user.getTenantId();
                        //设置当前用户访问用户，为资料创建人
                        SystemContextHelper.setContextUser(user);
                        SystemContextHelper.setContextTenant(new Tenant(tenantId));

                        //获取资料信息
                        datum = datumService.getById(meetingDatum.getDatumId());

                        if (datum != null) {

                            List<MeetingDatumPage> meetingDatumPages = null;

                            if (code == 0) {

                                try {

                                    //获取切图页信息
                                    List<SlicingResponse.SlicingPage> slicingPages = Optional.ofNullable(response.getSlicingPages()).orElseGet(ArrayList::new);
                                    // 回调切图页信息打印
                                    logger.error("回调切图页信息：" + JSONObject.toJSONString(slicingPages));
                                    meetingDatumPages = slicingPages.stream().map(MeetingDatumPage::toEntity).collect(Collectors.toList());
                                    logger.error("循环回调切图页信息：");
                                    for (int i = 0; i < meetingDatumPages.size(); i++) {
                                        logger.error("回调切图页信息:" + meetingDatumPages.get(i).toString());
                                    }

                                } catch (Exception e) {

                                    code = 1;

                                    msg = "转换切图结果失败";

                                    logger.error("转换切图结果失败，请保持切图结果和资料页实体信息一致");
                                }
                            }


                            meetingDatum.setProcessResult(processResult);
                            meetingDatum.setHasPassword(clearPassword ? false : meetingDatum.getHasPassword());
                            meetingDatumService.updateSlicingCallback(isSuccessCompression, meetingDatum, code, msg, meetingDatumPages);





                        } else {

                            logger.error("切图回调时未获取到资料库资料信息, 会议资料ID=" + meetingDatum.getDatumId());
                            code = 1;
                        }


                    } else {

                        logger.error("切图回调时未获取到会议资料信息，会议资料ID=" + meetingDatumId);
                        code = 1;
                    }

                } else {

                    logger.error("切图回调时未获取到会议资料信息");

                    //设置回调失败状态码
                    code = 1;
                }


                //当资料不为空时 发送通知 提示客户端
                if (meetingDatum != null && datum != null) {

                    // 多会议室
                    List<String> roomNoList = roomMeetingService.getRoomNosByMeetingId(meetingDatum.getMeetingId());

                    String[] rooms = roomNoList.stream().toArray(String[]::new);

                    //通知信息
                    JSONObject socketInfo = new JSONObject();

                    MeetingTopic meetingTopic = meetingTopicService.getById(meetingDatum.getTopicId());
                    // 是否压缩成功
                    socketInfo.put("isSuccessCompression", isSuccessCompression);
                    // 上传资料人员的id
                    socketInfo.put("datumUserId", datum.getCreator());
                    socketInfo.put("userId", meetingTopic.getCreator());
                    socketInfo.put("meetingId", meetingDatum.getMeetingId());
                    socketInfo.put("topicId", meetingDatum.getTopicId());
                    socketInfo.put("meetingDatumId", meetingDatum.getPkid());
                    socketInfo.put("processStatus", meetingDatum.getProcessStatus());
                    socketInfo.put("processMethod", meetingDatum.getProcessMethod());
                    socketInfo.put("processResult", meetingDatum.getProcessResult());
                    socketInfo.put("meetingRooms", rooms);
                    socketInfo.put("code", code);

                    if (code == 0) {

                        socketInfo.put("msg", MessageFormat.format("{0} 切图成功", datum.getTitle()));
                        socketInfo.put("datumCrop", FileProcessStatusEnum.already.getValue());

                    } else {

                        socketInfo.put("msg", MessageFormat.format("{0} 切图失败，请尝试重新切图", datum.getTitle()));
                        socketInfo.put("datumCrop", FileProcessStatusEnum.failure.getValue());

                    }

                    //通知客户端加载资料（使用会议ID）
                    String socketDownloadCommand = SocketSend.composeSendInfo("datumSlicingCallback", socketInfo.toJSONString(), null, meetingDatum.getMeetingId(), null, new Integer[]{ClientType.ELEVATOR.getValue(), ClientType.PAD.getValue(), ClientType.ELEVATOR_BIG_SCREEN.getValue()} );
                    // 通知后台（向导中没有会议id）
                    String systemCommand = SocketSend.composeSendInfo("datumSlicingCallback", socketInfo.toJSONString(), null, null, null, new Integer[]{ClientType.SYSTEM.getValue()} );

                    //获取websocket配置
                    WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfigByMeetingId(meetingDatum.getMeetingId());

                    if (defaultWebSocketConfig == null) {
                        return;
                    }
                    // 请求的websocket地址
                    String address = defaultWebSocketConfig.getAddress();
                    // 判断是否开启了内部ip地址配置
                    if (defaultWebSocketConfig.getIsOpenInternalAddress() != null && ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
                        // 是开启则获取内部的websocketIP地址
                        address = defaultWebSocketConfig.getInternalAddress();
                    }
                    // 通知客户端加载资料
                    SocketSend.sendSimple(address, socketDownloadCommand);
                    // 通知后台（向导中没有会议id）
                    SocketSend.sendSimple(address, systemCommand);
                }

            }catch (Exception e){
                logger.error("处理切图回调失败", e);
            }

        }).start();


    }



    /**
     * 获取字体库列表
     * @author chenjc
     * @date 29/8/2024 15:50
     */
    @PermitAll
    @PostMapping("/systemFont/list")
    public ResultBean systemFontList(){

        List<SystemFontListResponse> systemFontJsonList = systemFontService.list().stream().map(systemFont -> {
            SystemFontListResponse fontChangeMessage = new SystemFontListResponse();
            fontChangeMessage.setUploadRootPath(uploadRoot);
            fontChangeMessage.setFontFilePath(systemFont.getFontPath());
            fontChangeMessage.setUploadUrl(uploadUrl);
            return fontChangeMessage;
        }).collect(Collectors.toList());

        return new ResultBean(systemFontJsonList);
    }

}
