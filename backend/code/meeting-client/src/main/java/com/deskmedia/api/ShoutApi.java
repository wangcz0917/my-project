package com.deskmedia.api;


import com.deskmedia.api.request.ShoutCancelRequest;
import com.deskmedia.api.request.ShoutSendRequest;
import com.deskmedia.api.response.ShoutDefindListResponse;
import com.deskmedia.api.request.ShoutRecordRequest;
import com.deskmedia.api.response.ShoutRecordResponse;
import com.deskmedia.base.*;
import com.deskmedia.business.shout.entity.ShoutDefine;
import com.deskmedia.business.shout.entity.ShoutSever;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.ShoutType;
import com.deskmedia.business.shout.service.ShoutDefineService;
import com.deskmedia.business.shout.service.ShoutSeverService;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * 呼叫模块
 * @Author chenjiacheng
 * @Date 2019/7/1 10:27
 */
@RestController
@RequestMapping("shout")
public class ShoutApi extends BaseApi {

    @Autowired
    private ShoutDefineService shoutDefineService;
    @Autowired
    private ShoutSeverService shoutSeverService;
    @Autowired
    private AttachmentService attachmentService;


    /**
     * 获取系统中定义的全部呼叫定义
     * @Author chenjiacheng
     * @Date 2019/7/8 11:42
     * @param
     * @return com.deskmedia.base.ResultBean<com.deskmedia.vo.DefineShoutInfo>
     */
    @Log(title = "获取系统中定义的全部呼叫定义", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("defindList")
    public ResultBean defindList(){

        List<ShoutDefindListResponse> responses = new ArrayList<>();

        //获取所有呼叫定义
        List<ShoutDefine> shoutDefineList = shoutDefineService.findDefineShoutByType(ShoutType.ZDY.getValue());
        for (ShoutDefine shoutDefine : shoutDefineList) {
            responses.add(ShoutDefindListResponse.entityTo(shoutDefine));
        }

        return ok(responses);
    }


    /**
     * 获取用户在当前会议下所有呼叫记录信息
     * @Author chenjiacheng
     * @Date 2019/7/8 11:53
     * @return com.deskmedia.base.ResultBean<com.deskmedia.vo.DefineShoutInfo>
     */
    @PostMapping("record")
    public ResultBean record(@RequestBody ShoutRecordRequest request){

        List<ShoutRecordResponse> responses = new ArrayList<>();

        //会议id
        String meetingId = request.getMeetingId();
        //用户id
        String userId = request.getUserId();
        //呼叫状态id
        Integer status = request.getStatus();

        List<ShoutSever> shoutSeverList = shoutSeverService.findApiShoutSeverAll(meetingId, userId, status);

        //使用一般循环保证顺序
        for (ShoutSever shoutSever : shoutSeverList) {
            responses.add(ShoutRecordResponse.entityTo(shoutSever));
        }
        return ok(responses);
    }


    /**
     * 发送呼叫 固定呼叫、自定义文字呼叫、自定义手写呼叫以呼 叫类型区分
     * @Author chenjiacheng
     * @Date 2019/7/8 13:45
     */
    @PostMapping("send")
    public ResultBean send(@RequestBody ShoutSendRequest request){




        String meetingId = request.getMeetingId();
        String userId = request.getUserId();
        String nodeId = request.getNodeId();
        String defineId = request.getDefineId();
        Integer type = request.getType();
        String content = request.getContent();
        String handwrite = request.getHandwrite();

        if(BaseEntity.invalidPrimaryKey(meetingId)){
            return fail("请输入会议id");
        }

        if(BaseEntity.invalidPrimaryKey(userId)){
            return fail("请输入用户id");
        }

        if(BaseEntity.invalidPrimaryKey(nodeId)){
            return fail("请输入终端id");
        }

        if(type == null){
            return fail("呼叫类型不能为空");
        }

        BaseEnum typeEnum = BaseEnum.getEnumByValue(ShoutType.class, type);
        if(typeEnum == null){
            return fail("未知的呼叫类型");
        }


        //自定义
        if(ShoutType.ZDY.getValue().equals(type)){

            if(BaseEntity.invalidPrimaryKey(defineId)){
                return fail("请输入呼叫定义id");
            }

            //创建呼叫
            ShoutSever shoutSever = new ShoutSever();
            shoutSever.setUserId(userId);
            shoutSever.setMeetingId(meetingId);
            shoutSever.setNodeId(nodeId);
            shoutSever.setCellTime(new Date());

            //默认呼叫未处理
            shoutSever.setStatus(ConstKit.DEFAULT_TYPE_ZERO);

            //获取呼叫定义信息
            ShoutDefine shoutDefine = shoutDefineService.getById(defineId);
            //呼叫定义信息不能为空
            if (shoutDefine == null) {
                return fail("未获取到呼叫定义信息");
            }

            //设置呼叫内容
            shoutSever.setMemo(shoutDefine.getName());
            shoutSeverService.save(shoutSever);
        }
        //文字
        else if(ShoutType.WZ.getValue().equals(type)){

            List<ShoutSever> shoutSevers = new ArrayList<>();

            //呼叫定义内容不能为空
            if (StringUtils.isEmpty(content)) {
                return fail("需求不能这空，请确认！");
            }

            String finalUserId = userId;
            String finalMeetingId = meetingId;
            String finalNodeId = nodeId;
            Arrays.asList(content.split(";")).forEach(contentTemp -> {
                //创建呼叫
                ShoutSever shoutSever = new ShoutSever();
                shoutSever.setUserId(finalUserId);
                shoutSever.setMeetingId(finalMeetingId);
                shoutSever.setNodeId(finalNodeId);
                shoutSever.setCellTime(new Date());

                //默认呼叫未处理
                shoutSever.setStatus(ConstKit.DEFAULT_TYPE_ZERO);
                //设置呼叫内容
                shoutSever.setMemo(contentTemp);
                shoutSevers.add(shoutSever);

            });
            // 不支持emoj 输入非法
            try {
                shoutSeverService.saveBatch(shoutSevers);
            }catch (Exception e){
                throw new OtherException("您的输入非法！",  e);
            }

        }
        //手写
        else if(ShoutType.SX.getValue().equals(type)){

            //创建呼叫
            ShoutSever shoutSever = new ShoutSever();
            shoutSever.setUserId(userId);
            shoutSever.setMeetingId(meetingId);
            shoutSever.setNodeId(nodeId);
            shoutSever.setCellTime(new Date());

            //默认呼叫未处理
            shoutSever.setStatus(ConstKit.DEFAULT_TYPE_ZERO);

            //呼叫内容不能为空
            if (StringUtils.isEmpty(handwrite)) {
                return fail("呼叫内容不能为空");
            }

            String writeImg = null;

            try {

                writeImg = attachmentService.uploadBase64(handwrite, "png", uploadRoot + FilePathEnum.shout_type_file.getValue());

            } catch (Exception e) {

                return fail("手写呼叫图片保存失败");
            }

            //设置呼叫内容
            shoutSever.setMemo(FilePathEnum.shout_type_file.getValue() + writeImg);
            shoutSeverService.save(shoutSever);
        }

        return ok();
    }


    /**
     * 取消呼叫
     * @author chenjiacheng
     * @date 2019/7/8 14:11
     */
    @PostMapping("/cancel")
    public ResultBean cancel(@RequestBody ShoutCancelRequest request) {
        String shoutServerId = request.getShoutServerId();

        //取消呼叫
        shoutSeverService.removeById(shoutServerId);
        return ok();
    }

}
