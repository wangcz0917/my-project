package com.deskmedia.api.file;


import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.enumer.FileProcessStatusEnum;
import com.deskmedia.business.meeting.entity.Datum;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.DatumService;
import com.deskmedia.business.meeting.service.MeetingDatumService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.ZipUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.Optional;

/**
 * Created with IntelliJ IDEA.
 * Description: 切图应用回调API
 * 改动此接口路径请注意常量配置 {@link com.deskmedia.base.ConstKit#SLICING_CALLBACK_URL}
 *
 * @Author:chenjiacheng
 * @Date:2019/3/8 14:18
 */
@RestController
@RequestMapping("/ppt2htmlback")
public class Ppt2HtmlBackApi extends BaseApi {


    private static Logger logger = LoggerFactory.getLogger(Ppt2HtmlBackApi.class);
    @Autowired
    private DatumService datumService;

    @Autowired
    private MeetingDatumService meetingDatumService;

    @Autowired
    private WebSocketConfigService webSocketConfigService;

    @Autowired
    private BoardroomService boardroomService;

    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @Value("${upload.root}")
    private String uploadRoot;


    /**
     * Created with IntelliJ IDEA.
     * Description: PPT转HTML回调信息
     *
     * @Author:CHENJH
     * @Date:2019/8/12 14:27
     */
    @PostMapping("/ppt2htmlCallback")
    @PermitAll
    public void slicingCallback(@RequestBody JSONObject params) {


        new Thread(() -> {


            String meetingDatumId = params.getString("meetingDatumId");

            Integer code = params.getInteger("code");

            String msg = params.getString("msg");

            String htmlPath = params.getString("htmlPath");

            String toZIPFile = uploadRoot + htmlPath.substring(0,htmlPath.lastIndexOf("/")+1)+"data";
            //资料信息
            Datum datum = null;
            MeetingDatum meetingDatum = null;

            ZipUtils.zip(toZIPFile,toZIPFile+".zip");
            if (minioEnabled){
                try {
                    fileUtils.saveFile(new FileInputStream(toZIPFile+".zip"), toZIPFile+".zip");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            //会议资料ID不能为空
            if (meetingDatumId != null) {


                //获取会议资料文件信息
                datum = Optional.ofNullable(meetingDatumService.getById(meetingDatumId)).map(md -> datumService.getById(md.getDatumId())).orElse(null);



                if (datum != null) {
                    //更新HTML路径
                    datum.setHtmlPath(htmlPath);
                    datumService.updateById(datum);
                    //压缩文件
                    //ZipUtils.zip(meetingOutPath, meetingPackageTempPath);

                } else {

                    logger.error("转换回调时未获取到会议资料信息，会议资料ID=" + meetingDatumId);
                    code = 1;
                }

            } else {

                logger.error("转换回调时未获取到会议资料信息");

                //设置回调失败状态码
                code = 1;
            }


            //当资料不为空时 发送通知 提示客户端
            if (meetingDatum != null && datum != null) {

                Boardroom boardroom = boardroomService.findBoardroomByMeetingId(meetingDatum.getMeetingId());

                //会议室不能为空
                if (boardroom == null) {
                    return;
                }

                //通知信息
                JSONObject socketInfo = new JSONObject();

                MeetingTopic meetingTopic = meetingTopicService.getById(meetingDatum.getTopicId());
                socketInfo.put("userId",meetingTopic.getCreator());
                socketInfo.put("meetingId", meetingDatum.getMeetingId());
                socketInfo.put("meetingDatumId", meetingDatum.getPkid());
                socketInfo.put("htmlPath", htmlPath);
                socketInfo.put("datumId", datum.getPkid());
                socketInfo.put("code", code);

                if (code == 0) {

                    socketInfo.put("msg", MessageFormat.format("{0} 转换成功", datum.getTitle()));
                    socketInfo.put("datumCrop", FileProcessStatusEnum.already.getValue());

                } else {

                    socketInfo.put("msg", MessageFormat.format("{0} 转换失败，请尝试重新转换", datum.getTitle()));
                    socketInfo.put("datumCrop", FileProcessStatusEnum.failure.getValue());

                }

                //通知客户端加载资料
                String socketDownloadCommand = SocketSend.composeSendInfo(null, meetingDatum.getMeetingId(), "P2HSuccess", socketInfo.toJSONString());

                //获取websocket配置
                WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfig(boardroom.getPkid());

                if (defaultWebSocketConfig == null) {
                    return;
                }
                // 请求的websocket地址
                String address = defaultWebSocketConfig.getAddress();
                // 判断是否开启了内部ip地址配置
                if (ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
                    // 是开启则获取内部的websocketIP地址
                    address = defaultWebSocketConfig.getInternalAddress();
                }
                // 发送命令
                SocketSend.sendSimple(address, socketDownloadCommand);
            }
            if (minioEnabled){
                File file = new File(toZIPFile+".zip");
                if (file.exists()&&file.isFile()){
                    file.delete();
                }
            }
        }).start();

    }



}
