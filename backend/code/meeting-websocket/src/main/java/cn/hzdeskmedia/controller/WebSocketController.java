package cn.hzdeskmedia.controller;

import cn.hzdeskmedia.config.SpringContext;
import cn.hzdeskmedia.config.websocket.WebSocketEndpoint;
import cn.hzdeskmedia.util.RedisUtils;
import cn.hzdeskmedia.util.SpringContextUtil;
import cn.hzdeskmedia.vo.Result;
import cn.hzdeskmedia.vo.websocket.SessionKey;
import cn.hzdeskmedia.vo.websocket.message.Command;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * socket控制类
 *
 * @author : Jun -> 2018/12/7 17:00
 * @version : v1.0.0
 */
@RestController
@RequestMapping("socket")
@SuppressWarnings("raytypes")
public class WebSocketController {

    @Resource
    private RedisUtils redisUtils;

    /**
     * 获取当前用户数
     *
     * @return Result
     * @author Jun -> 2018/12/18 13:09
     * @since v1.0.0
     */
    @GetMapping("getConnCount")
    public Result getConnCount() {
        // 统计当前用户连接的数
        int count = 0;
        // 获取所有连接的用户
        Map<Object, ConcurrentHashMap<SessionKey, WebSocketSession>> userHashMap = WebSocketEndpoint.getUserHashMap();
        // 循环每个区域
        for (Map.Entry<Object, ConcurrentHashMap<SessionKey, WebSocketSession>> entry : userHashMap.entrySet()) {
            // 每个区域连接的数量
            count += entry.getValue().size();
        }
        // 返回数据
        return Result.ok(count);
    }

    /**
     * 获取当前用户
     *
     * @return Result
     * @author Jun -> 2018/12/18 13:09
     * @since v1.0.0
     */
    @GetMapping("getConnUsers")
    public Result getConnUsers() {
        // 连接的用户
        HashMap<SessionKey, WebSocketSession> hashMap = new HashMap<>(16);
        // 获取所有连接的用户
        Map<Object, ConcurrentHashMap<SessionKey, WebSocketSession>> userHashMap = WebSocketEndpoint.getUserHashMap();
        // 循环每个区域
        for (Map.Entry<Object, ConcurrentHashMap<SessionKey, WebSocketSession>> entry : userHashMap.entrySet()) {
            // 每个区域连接的值
            hashMap.putAll(entry.getValue());
        }
        // 返回数据
        return Result.ok(hashMap.keySet());
    }

    /**
     * 发送消息
     *
     * @param message 消息体
     * @return Result
     * @author Jun -> 2018/12/18 13:09
     * @since v1.0.0
     */
    @PostMapping("sendMessage")
    public Result sendMessage(@RequestBody Command message) {
        if (message == null) {
            return Result.fail("消息不能为空！");
        }
        WebSocketEndpoint webSocketEndpoint = new WebSocketEndpoint();
        webSocketEndpoint.sendMessageToUsers(new TextMessage(JSON.toJSONString(message)), message, null, Boolean.FALSE);
        return Result.ok();
    }

    /**
     * 获取连接信息
     *
     * @param response 返回
     * @throws IOException io异常
     */
    @GetMapping("connectInfo")
    @SuppressWarnings("unchecked")
    public void connectInfo(HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=utf-8");
        try (PrintWriter writer = response.getWriter()) {
            // 统计当前用户连接的数
            int count = 0;
            // 获取所有连接的用户
            Map<Object, ConcurrentHashMap<SessionKey, WebSocketSession>> userHashMap = WebSocketEndpoint.getUserHashMap();
            // 循环每个区域
            for (Map.Entry<Object, ConcurrentHashMap<SessionKey, WebSocketSession>> entry : userHashMap.entrySet()) {
                // 每个区域连接的数量
                count += entry.getValue().size();
            }
            writer.write(MessageFormat.format("当前连接信息 总计连接数：{0}", count));
            writer.write("</br>");
            writer.write("</br>");
            userHashMap.forEach((k, v) -> v.forEach((k1, v1) -> {
                writer.write("区域：《" + k + "》《" + k1.getClientType().getName() + "》");
                writer.write(JSONObject.toJSONString(k1));
                writer.write("</br>");
            }));
            writer.flush();
        }
    }

    @GetMapping("setValue")
    public void setValue() {
        redisUtils.set("AAA", "Redis");
    }
}
