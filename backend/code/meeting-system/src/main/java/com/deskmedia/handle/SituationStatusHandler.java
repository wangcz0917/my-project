package com.deskmedia.handle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.business.mqtt.entity.IMqttABSituation;
import com.deskmedia.enumer.IMqttABSituationControlSwitch;
import com.deskmedia.enumer.job.meeting.MeetingStatusJobEnum;
import com.deskmedia.dto.JobDTO;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.mqtt.service.IMqttABSituationService;
import com.deskmedia.mqtt.Command;
import com.deskmedia.mqtt.MQTTMessage;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.JobHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author: yuanlx
 * @date: 2023/5/18 10:15
 */
@Component
@JobHandler("situationStatusHandler")
public class SituationStatusHandler extends IJobHandler {

    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    private String uploadUrl;

    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private IMqttABSituationService imqttABSituationService;
    @Autowired
    private MQTTMessage mqttMessage;

    @Override
    public ReturnT<String> execute(String s) {
        JobDTO jobDTO = JSON.parseObject(s, JobDTO.class);
        String id = jobDTO.getRelId();
        Integer code = (Integer) jobDTO.getData();
        IMqttABSituation situation = imqttABSituationService.getById(id);
        if (situation != null) {
            //如果时间有重叠，终端有重叠暂不处理
            //Boardroom boardroom = boardroomService.findBoardroomByRoomNo(situation.getRoomNo());
            //开始未生效的场景
            if (code.equals(MeetingStatusJobEnum.KS.getCode()) && !situation.getControlSwitch().equals(IMqttABSituationControlSwitch.UNEFFECTIVE.getCode())) {
                return IJobHandler.FAIL;
            }
            //修改
            IMqttABSituation situationCond = new IMqttABSituation();
            situationCond.setPkid(situation.getPkid());
            if (code.equals(MeetingStatusJobEnum.KS.getCode())) {
                situationCond.setControlSwitch(IMqttABSituationControlSwitch.EFFECTIVED.getCode());
            }
            if (code.equals(MeetingStatusJobEnum.JS.getCode())) {
                situationCond.setControlSwitch(IMqttABSituationControlSwitch.OFFEFFECTIV.getCode());
            }
            boolean res = imqttABSituationService.updateById(situationCond);
            //所有超时场景设置为已过期
            int num = imqttABSituationService.autoUnEffectiveSituation(true);
            //不发全局的情况下，发送指定场景
            if (num == 0 && res) {
                JSONObject nParam = new JSONObject();
                mqttMessage.sendPadCode(Command.SystemSituationReload.COMMAND.key, nParam.toJSONString());
            }
        }
        return IJobHandler.SUCCESS;
    }
}
