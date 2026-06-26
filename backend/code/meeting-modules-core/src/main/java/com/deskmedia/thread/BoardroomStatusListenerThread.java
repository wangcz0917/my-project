package com.deskmedia.thread;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.device.entity.CommandType;
import com.deskmedia.business.device.entity.DeviceCommand;
import com.deskmedia.business.device.entity.DeviceProtocol;
import com.deskmedia.business.device.service.ICommandTypeService;
import com.deskmedia.business.device.service.IDeviceCommandService;
import com.deskmedia.business.device.service.IDeviceProtocolService;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.dto.MeetingStatusUpdateControlDTO;
import com.deskmedia.enumer.ControlDataReadTypeEnum;
import com.deskmedia.enumer.DeviceTypeEnum;
import com.deskmedia.enumer.MeetingStatus;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.utils.SpringBeanUtil;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class BoardroomStatusListenerThread implements Runnable {

    private static final Logger LOG = LoggerFactory.getLogger(BoardroomStatusListenerThread.class);
    /**
     * 人感最大未响应时间 十分钟
     */
    private static final Long MAX_NO_RESPONSE_TIME = 60 * 10 * 1000L;

    private final String meetingId;

    private final String roomNo;

    public BoardroomStatusListenerThread(String meetingId, String roomNo) {
        this.meetingId = meetingId;
        this.roomNo = roomNo;
    }

    @Override
    @SneakyThrows
    public void run() {
        BoardroomService boardroomService = SpringBeanUtil.getBean(BoardroomService.class);
        MeetingService meetingService = SpringBeanUtil.getBean(MeetingService.class);
        ICommandTypeService commandTypeService = SpringBeanUtil.getBean(ICommandTypeService.class);
        IDeviceProtocolService deviceProtocolService = SpringBeanUtil.getBean(IDeviceProtocolService.class);
        IDeviceCommandService deviceCommandService = SpringBeanUtil.getBean(IDeviceCommandService.class);
        RoomMeetingService roomMeetingService = SpringBeanUtil.getBean(RoomMeetingService.class);

        Meeting meeting = meetingService.getById(meetingId);
        Boardroom primaryBoardroom = roomMeetingService.findPrimaryBoardroomByMeetingId(meeting.getPkid());

//        CommandType c = new CommandType();
//        c.setBoardroomId(primaryBoardroom.getPkid());
        List<CommandType> commandTypes = commandTypeService.list(new LambdaQueryWrapperX<CommandType>()
                .eq(CommandType::getBoardroomId, primaryBoardroom.getPkid()));
        Map<String, CommandType> commandMap = commandTypes.stream().filter(x -> StrUtil.isNotBlank(x.getDescription()) && !x.getDeviceType().equals(DeviceTypeEnum.MATRIX_DEVICE.getValue())).collect(Collectors.toMap(CommandType::getDescription, d -> d));
        CommandType commandType = commandMap.get(ControlDataReadTypeEnum.HUMAN_FEELING.getMessage());
        if (ObjectUtil.isNotNull(commandType)) {
            DeviceProtocol deviceProtocol = deviceProtocolService.getById(commandType.getControlDeviceId());

            String ip = deviceProtocol.getIp();
            Integer port = deviceProtocol.getPort();
            Socket socket = null;
            try {
                socket = new Socket(ip, port);
                LOG.info(String.format("人感监听线程启动成功。会议室名称：%s，会议名称：%s", primaryBoardroom.getRoomName(), meeting.getMeetingName()));
            } catch (IOException e) {
                LOG.warn(String.format("人感监听线程：socket连接失败 ip:%s，port:%d", ip, port));
            }
            InputStream is = socket.getInputStream();
            //最新人感数据返回时间
            long lastTime = System.currentTimeMillis();
            long updateMeetingStatusTime = System.currentTimeMillis();
            while (true) {
                if (System.currentTimeMillis() - updateMeetingStatusTime > MAX_NO_RESPONSE_TIME / 2) {
                    Meeting mt = meetingService.getById(meetingId);
                    updateMeetingStatusTime = System.currentTimeMillis();
                    if (!mt.getStatus().equals(MeetingStatus.progress.getValue())) {
                        LOG.info(String.format("会议室名称：%s，会议名称：%s的会议状态未在进行中，监听线程已关闭", primaryBoardroom.getRoomName(), meeting.getMeetingName()));
                        is.close();
                        socket.close();
                        break;
                    }

                }


                if (System.currentTimeMillis() - lastTime > MAX_NO_RESPONSE_TIME) {
                    //线程关闭会议之前 先检查socket连接是否正常
                    if (checkConnectionStatus(socket)) {


                        MeetingStatusUpdateControlDTO controlDTO = new MeetingStatusUpdateControlDTO();
                        controlDTO.setIsRefreshTable(true);
                        meetingService.updateMeetingStatus(meetingId, MeetingStatus.ended, controlDTO);
//                         执行结束会议模式
                        DeviceCommand deviceCommand = deviceCommandService.getComboDevice("结束会议",DeviceTypeEnum.COMBINATION_DEVICE.getValue(),1);
                        if(deviceCommand != null){
                            deviceProtocolService.sendCommand(deviceCommand.getPkid());
                        }

                        LOG.info(String.format("会议室名称：%s，会议名称：%s，在%d秒内未有人感反馈信息，已自动结束会议", primaryBoardroom.getRoomName(), meeting.getMeetingName(), MAX_NO_RESPONSE_TIME / 1000));
                    }
                    is.close();
                    socket.close();
                    break;
                }

                int available = is.available();
                if (available != 0) {
                    byte[] bt = new byte[available];
                    is.read(bt);
                    String hexString = BinaryToHexString(bt);
                    hexString = hexString.replaceAll(" ", "");
                    if (hexString.contains(ControlDataReadTypeEnum.HUMAN_FEELING.getFeature())) {
                        lastTime = System.currentTimeMillis();
                        LOG.info(String.format("会议室名称：%s，会议名称：%s，监听到人感信息，已重置最新时间为：%d", primaryBoardroom.getRoomName(), meeting.getMeetingName(), lastTime));
                    }

                }

                Thread.sleep(500);
            }

        }

    }

    private boolean checkConnectionStatus(Socket socket) {
        try {
            OutputStream os = socket.getOutputStream();
            os.write(0xFF);
            os.flush();
        } catch (IOException e) {
            new Thread(new BoardroomStatusListenerThread(meetingId, roomNo)).start();
            return false;
        }
        return true;
    }

    //将字节数组转换为16进制字符串
    public String BinaryToHexString(byte[] bytes) {
        String hexStr = "0123456789ABCDEF";
        String result = "";
        String hex = "";
        for (byte b : bytes) {
            hex = String.valueOf(hexStr.charAt((b & 0xF0) >> 4));
            hex += String.valueOf(hexStr.charAt(b & 0x0F));
            result += hex + " ";
        }
        return result;
    }
}
