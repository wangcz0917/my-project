package com.deskmedia.api.mdmcontrol;


import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollect;
import com.deskmedia.business.mdmcontrol.entity.MdmControlMeetingRel;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectService;
import com.deskmedia.business.mdmcontrol.service.MdmControlMeetingRelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;


/**
 * mdm会议控制相关
 * @author chenjc
 * @date 2024/4/30 17:00
 */
@RestController
@RequestMapping("mdmcontrol/meeting")
public class MdmControlMeetingApi extends BaseApi {

    @Autowired
    private MdmControlMeetingRelService mdmControlMeetingRelService;
    @Autowired
    private MdmControlCollectService mdmControlCollectService;

    @PostMapping("collect/list")
    public ResultBean collectList(@RequestBody JSONObject params){

        String meetingId = params.getString("meetingId");

        if(BaseEntity.invalidPrimaryKey(meetingId)){
            return error("请输入会议id");
        }

        List<JSONObject> mdmControlJsonList = new ArrayList<>();

        //剔除已有的防止重复复制
//        MdmControlMeetingRel mdmControlMeetingRelParam = new MdmControlMeetingRel();
//        mdmControlMeetingRelParam.setMeetingId(meetingId);
        List<MdmControlMeetingRel> mdmControlMeetingRelList = mdmControlMeetingRelService.list(new LambdaQueryWrapperX<MdmControlMeetingRel>()
                .eq(MdmControlMeetingRel::getMeetingId, meetingId));
        Set<String> existCollectIds = mdmControlMeetingRelList.stream().map(MdmControlMeetingRel::getCollectId).collect(Collectors.toSet());
        if(CollUtil.isEmpty(existCollectIds)){
            return new ResultBean(mdmControlJsonList);
        }
//        Weekend<MdmControlCollect> collectWeekend = Weekend.of(MdmControlCollect.class);
//        WeekendCriteria<MdmControlCollect, Object> collectWeekendCriteria = collectWeekend.weekendCriteria();
//        collectWeekendCriteria.andIn(BaseEntity::getPkid, existCollectIds);
        List<MdmControlCollect> controlCollectList = mdmControlCollectService.findOrderListByIds(existCollectIds);
        Map<String, MdmControlCollect> controlCollectMap = controlCollectList.stream().collect(Collectors.toMap(BaseEntity::getPkid, e -> e));
        mdmControlMeetingRelList.parallelStream().forEach(e -> e.setMdmControlCollect(controlCollectMap.get(e.getCollectId())));

        //转为响应结构
        mdmControlJsonList = mdmControlMeetingRelList.parallelStream().filter(e -> e.getMdmControlCollect() != null).map(MdmControlMeetingRel::entityManageJson).collect(Collectors.toList());

        return new ResultBean(mdmControlJsonList);
    }

    @PostMapping("collect/selected")
    public ResultBean collectSelected(@RequestBody JSONObject params){

        String meetingId = params.getString("meetingId");
        List<String> collectIds = Optional.ofNullable(params.getJSONArray("collectIds")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);

        if(BaseEntity.invalidPrimaryKey(meetingId)){
            return error("请输入会议id");
        }

        if(CollUtil.isEmpty(collectIds)){
            return error("请输入要添加的控制组");
        }

        mdmControlMeetingRelService.saveMdmControlMeetingRel(meetingId, new HashSet<>(collectIds));
        return new ResultBean();
    }

    @PostMapping("collect/delete")
    public ResultBean collectDelete(@RequestBody JSONObject params){

        String meetingId = params.getString("meetingId");
        List<String> collectIds = Optional.ofNullable(params.getJSONArray("collectIds")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);

        if(BaseEntity.invalidPrimaryKey(meetingId)){
            return error("请输入会议id");
        }

        if(CollUtil.isEmpty(collectIds)){
            return error("请输入要删除的控制组");
        }

        mdmControlMeetingRelService.deleteMdmControlMeetingRel(meetingId, new HashSet<>(collectIds));
        return new ResultBean();
    }


    @PostMapping("collect/active")
    public ResultBean collectActive(@RequestBody JSONObject params){

        String meetingId = params.getString("meetingId");
        String collectId = params.getString("collectId");
        Boolean active = params.getBoolean("active");

        if(BaseEntity.invalidPrimaryKey(meetingId)){
            return error("请输入会议id");
        }

        if(BaseEntity.invalidPrimaryKey(collectId)){
            return error("请输入控制组id");
        }

        if(active == null){
            return error("请输入控制组状态");
        }


        mdmControlMeetingRelService.saveMdmControlActive(meetingId, collectId, active);
        return new ResultBean();
    }
}
