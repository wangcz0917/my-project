package com.deskmedia.socket;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.utils.IUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.websocket.ContainerProvider;
import javax.websocket.DeploymentException;
import javax.websocket.Session;
import javax.websocket.WebSocketContainer;
import java.io.IOException;
import java.net.URI;
import java.text.MessageFormat;

@Slf4j
public class SocketSend {

    protected static Logger LOG = LoggerFactory.getLogger(SocketSend.class);



    public static void sendSimple(String uri, String info) {
        LOG.info("数据库链接WebSocket的地址：：：：：{}", uri);
        // 切图连接websocket的唯一mac标识
        String wsAdder= IUtils.wssConversionWs(uri).concat("?mac=slicing").concat(String.valueOf(System.currentTimeMillis())).concat(String.valueOf(Math.random()))
                .concat("&time=").concat(String.valueOf(System.currentTimeMillis()));
        LOG.info("转换之后的WebSocket地址：：：：：{}", wsAdder);
        new Send(wsAdder, info).run();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 组合发送信息 如需更多参数请重载该方法
     * @Author:chenjiacheng
     * @Date:2019/3/13 15:53
     */
    public static String composeSendInfo(String roomNo, String meetingId, String dataMarking, String dataContent) {

        JSONObject socketCommand = new JSONObject();

        socketCommand.put("CommandHeader", new JSONObject() {{

            put("Visitor", new JSONObject() {{

                if(StrUtil.isNotEmpty(roomNo)){

                    put("Rooms", roomNo);
                }

                if(meetingId != null){

                    put("Meeting", meetingId);
                }

            }});

            put("CommandType", new JSONObject() {{
                put("Dispatch", "3");
            }});

        }});

        socketCommand.put("CommandData", new JSONObject() {{

            put("Data", new JSONObject() {{
                put("DataMarking", dataMarking);
                put("DataContent", dataContent);
            }});

            put("Target", new JSONObject() {{
                put("Limit", new JSONArray() {{

                    add(new JSONObject() {{

                        put("Type", "Allow");

                        if(meetingId != null){

                            put("Meetings", new String[]{meetingId});
                        }

                        // 限制条件添加会议室
                        if(roomNo != null){

                            put("Rooms", new String[]{roomNo});
                        }

                    }});
                }});
            }});

        }});

        return socketCommand.toJSONString();
    }



    /**
     * 组合发送信息 增加人员限制,修改多会议室,增加注册类型
     * @param dataMarking
     * @param dataContent
     * @param roomNos
     * @param meetingId
     * @param users
     * @param clientTypes
     * @return java.lang.String
     * @author yezhendong
     * @date 2019/9/5
     */
    public static String composeSendInfo(String dataMarking, String dataContent, String[] roomNos, String meetingId, String[] users, Integer[] clientTypes) {
        JSONObject socketCommand = new JSONObject();
        socketCommand.put("CommandHeader", new JSONObject() {{
            put("Visitor", new JSONObject() {{
                put("Rooms", "");
                if(meetingId != null){
                    put("Meeting", meetingId);
                }
            }});
            put("CommandType", new JSONObject() {{
                put("Dispatch", "3");
            }});
        }});



        socketCommand.put("CommandData", new JSONObject() {{
            put("Data", new JSONObject() {{
                put("DataMarking", dataMarking);
                put("DataContent", dataContent);
            }});
            put("Target", new JSONObject() {{
                put("Limit", new JSONArray() {{
                    add(new JSONObject() {{
                        put("Type", "Allow");
                        // 限制条件添加会议室
                        if(roomNos != null && roomNos.length > 0){
                            put("Rooms", roomNos);
                        }
                        if(meetingId != null){
                            put("Meetings", new String[]{meetingId});
                        }
                        if(users != null && users.length > 0){
                            put("Users", users);
                        }
                        if(clientTypes != null && clientTypes.length > 0){
                            put("ClientTypes", clientTypes);
                        }
                    }});

                }});
            }});

        }});

        return socketCommand.toJSONString();
    }

    /**
     * 组合发送信息 增加人员限制,修改多会议室,增加注册类型
     * @param dataMarking
     * @param dataContent
     * @param roomNos
     * @param meetingId
     * @param users
     * @param nodes
     * @param clientTypes
     * @return java.lang.String
     * @author yezhendong
     * @date 2019/9/5
     */
    public static String composeSendInfo(String dataMarking, String dataContent, String[] roomNos, String meetingId, String[] users, String[] nodes, Integer[] clientTypes) {
        JSONObject socketCommand = new JSONObject();
        socketCommand.put("CommandHeader", new JSONObject() {{
            put("Visitor", new JSONObject() {{
                put("Rooms", "");
                if(meetingId != null){
                    put("Meeting", meetingId);
                }
            }});
            put("CommandType", new JSONObject() {{
                put("Dispatch", "3");
            }});
        }});



        socketCommand.put("CommandData", new JSONObject() {{
            put("Data", new JSONObject() {{
                put("DataMarking", dataMarking);
                put("DataContent", dataContent);
            }});
            put("Target", new JSONObject() {{
                put("Limit", new JSONArray() {{
                    add(new JSONObject() {{
                        put("Type", "Allow");
                        // 限制条件添加会议室
                        if(roomNos != null && roomNos.length > 0){
                            put("Rooms", roomNos);
                        }
                        if(meetingId != null){
                            put("Meetings", new String[]{meetingId});
                        }
                        if(users != null && users.length > 0){
                            put("Users", users);
                        }
                        if(nodes != null && nodes.length > 0){
                            put("Nodes", nodes);
                        }
                        if(clientTypes != null && clientTypes.length > 0){
                            put("ClientTypes", clientTypes);
                        }
                    }});

                }});
            }});

        }});

        return socketCommand.toJSONString();
    }



}

class Send implements Runnable {

    private final String uri;
    private final String info;
    private Session session;

    @Override
    public void run() {

        WebSocketContainer container = ContainerProvider.getWebSocketContainer();

        try {

            URI url = URI.create(uri);
            //建立连接
            session = container.connectToServer(SocketClient.class, url);
            //发送消息
            session.getBasicRemote().sendText(info);

            SocketSend.LOG.info(MessageFormat.format("发送websocket连接成功 发送信息：{0}", info));

        }
        //连接异常
        catch (DeploymentException e) {
            SocketSend.LOG.error("websocket连接失败", e);
        } catch (IOException e) {

            SocketSend.LOG.error("websocket发送消息失败", e);
        } finally {

            try {

                //断开连接
                if(session != null){
                    session.close();
                }

            } catch (IOException e) {
                SocketSend.LOG.error("websocket关闭失败", e);
            }
        }

    }

    public Send(String uri, String info) {
        this.uri = uri;
        this.info = info;
    }


}