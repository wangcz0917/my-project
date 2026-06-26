package com.deskmedia.api.device;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.device.service.DeviceControlService;
import com.deskmedia.exception.OtherException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Created with IntelliJ IDEA.
 * Description: 设备控制
 *
 * @Author:chenjiacheng
 * @Date:2018/12/3 15:56
 */
@RestController
@RequestMapping("/deviceController")
public class DeviceControllerApi extends BaseApi {

    @Autowired
    private DeviceControlService deviceControlService;

    /**
     * Created with IntelliJ IDEA.
     * Description: 升降停
     *
     * @Author:chenjiacheng
     * @Date:2018/12/4 9:15
     */
    @PostMapping("/sendSignal")
    public ResultBean sendSignal(@RequestBody JSONObject params) throws IOException {

        //会议室编号 测试
        String roomNo = params.getString("roomNo");
        if(StringUtils.isBlank(roomNo)){
            return error("会议室编号不能为空");
        }

        //动作/命令
        String action = params.getString("action");

        //设备控制类型
        String deviceType = params.getString("deviceType");

        //终端ID
        List<String> nodeIds = Optional.ofNullable(params.getJSONArray("nodeIds")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);

        //1.判断是否有选择终端 没有则控制所有设备
        //2.获取当前会议室下对应设备控制的TCP配置
        //3.如果当前会议室下没有对应设备控制的TCP配置则获取默认对应设备的TCP配置

        //4.如果被控设备有自定义TCP关联就使用自定义的

        //获取会议室信息
        //当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);


        //会议室不能为空
        if (boardroom == null) {
            throw new OtherException("未获取到会议室信息");
        }

        deviceControlService.sendSignal(boardroom, action, deviceType, nodeIds);

        return new ResultBean();
    }


    /**
     * 开机
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019/9/27
     */
    @PostMapping("/starting")
    public ResultBean starting(@RequestBody JSONObject params) {

        JSONArray nodeIdArray = params.getJSONArray("nodeIds");
        String roomNo = params.getString("roomNo");
        if(StringUtils.isBlank(roomNo)){
            return error("会议室编号不能为空");
        }

        //终端ID
        List<String> nodeIds = nodeIdArray == null || nodeIdArray.isEmpty() ? null : nodeIdArray.toJavaList(String.class);
        //当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);

        //会议室不能为空
        if (boardroom == null) {
            throw new OtherException("未获取到会议室信息");
        }

        deviceControlService.startup(boardroom.getRoomNo(), nodeIds);

        return new ResultBean();
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 关机
     *
     * @Author:chenjiacheng
     * @Date:2018/12/4 9:15
     */
    @PostMapping("/shutdown")
    public ResultBean shutdown(@RequestBody JSONObject params) throws IOException {

        //会议室编号 测试
        String roomNo = params.getString("roomNo");
        //当前操作的会议室
        JSONArray nodeIdArray = params.getJSONArray("nodeIds");

        //终端ID
        List<String> nodeIds = nodeIdArray == null || nodeIdArray.isEmpty() ? null : nodeIdArray.toJavaList(String.class);

        //当前操作的会议室
        Boardroom boardroom = gethandleCurrentRoom(roomNo);

        //会议室不能为空
        if (boardroom == null) {
            throw new OtherException("未获取到会议室信息");
        }

        deviceControlService.shutdown(boardroom, nodeIds);

        return new ResultBean();
    }
}
