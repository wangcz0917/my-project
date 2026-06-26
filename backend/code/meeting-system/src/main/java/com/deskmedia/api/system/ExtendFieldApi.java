package com.deskmedia.api.system;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.ExtendFieldGroup;
import com.deskmedia.business.meeting.entity.ExtendFieldProperty;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.enumer.ExtendFieldDataType;
import com.deskmedia.enumer.ExtendFieldUseType;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("extend/field")
public class ExtendFieldApi extends BaseApi {

    @Autowired
    private ExtendFieldGroupService extendFieldGroupService;
    @Autowired
    private ExtendFieldPropertyService extendFieldPropertyService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private MeetingTemplateExtendRelationService meetingTemplateExtendRelationService;


    @PostMapping("groupList")
    public ResultBean groupList(@RequestBody JSONObject params) {

        //默认获取全部
        Integer useType = Optional.ofNullable(params.getInteger("useType")).orElse(-1);

        //查询条件
        Map<String, Object> sqlCondition = new HashMap<>();
        sqlCondition.put("useType", useType);

        List<ExtendFieldGroup> fieldGroupList = extendFieldGroupService.findListByParams(sqlCondition);
        JSONArray extendGroupArray = new JSONArray();

        for (ExtendFieldGroup extendFieldGroup : fieldGroupList) {
            extendGroupArray.add(ExtendFieldGroup.entityToJson(extendFieldGroup));
        }


        return new ResultBean(extendGroupArray);
    }

    @Log(title = "获取拓展字段属性列表", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("propertyList")
    public ResultBean propertyList(@RequestBody JSONObject params) {

        String groupId = params.getString("groupId");
        String search = params.getString("search");


        if (BaseEntity.invalidPrimaryKey(groupId)) {
            return error("请输入拓展字段分组id");
        }

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("search", search);
        queryParams.put("groupId", groupId);
        //获取指定分组下的属性列表
        List<ExtendFieldProperty> groupPropertyList = extendFieldPropertyService.findListByParams(queryParams);
        JSONArray extendFieldPropertyArray = new JSONArray();

        for (ExtendFieldProperty extendFieldProperty : groupPropertyList) {
            extendFieldPropertyArray.add(ExtendFieldProperty.entityToJson(extendFieldProperty));
        }

        return new ResultBean(extendFieldPropertyArray);
    }

    @Log(title = "添加拓展字段分组", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/saveGroup")
    public ResultBean saveGroup(@RequestBody JSONObject params) {

        String groupId = params.getString("groupId");
        String groupName = params.getString("groupName");
        Integer sort = params.getInteger("groupSort");
        Integer groupUseType = params.getInteger("groupUseType");
        Boolean isDefault = Optional.ofNullable(params.getBoolean("groupIsDefault")).orElse(false);

        if (StrUtil.isBlank(groupName)) {
            return error("请输入拓展信息名称");
        }

        if (sort == null) {
            return error("请输入拓展信息序号");
        }

        if (groupUseType == null) {
            return error("请输入拓展信息使用类型");
        }

        //验证类型是否合法
        BaseEnum enumByValue = BaseEnum.getEnumByValue(ExtendFieldUseType.class, groupUseType);
        if (enumByValue == null) {
            return error("请输入正确的使用类型");
        }

        ExtendFieldGroup oldExtendFieldGroup = null;

        if (BaseEntity.validPrimaryKey(groupId)) {
            oldExtendFieldGroup = extendFieldGroupService.getById(groupId);

            //更新时验证数据是否存在
            if (oldExtendFieldGroup == null) {
                return error("未获取到拓展信息分组信息");
            }
        }


//        ExtendFieldGroup groupCheckNameParam = new ExtendFieldGroup();
//        groupCheckNameParam.setName(groupName);
        ExtendFieldGroup groupCheckNameParam = extendFieldGroupService.getOne(new LambdaQueryWrapperX<ExtendFieldGroup>()
                .eq(ExtendFieldGroup::getName, groupName));
        if (groupCheckNameParam != null) {
            if (oldExtendFieldGroup == null || !oldExtendFieldGroup.getPkid().equals(groupCheckNameParam.getPkid())) {
                return error("拓展信息名称重复");
            }
        }

        //添加或修改字段分组信息
        ExtendFieldGroup extendFieldGroup = Optional.ofNullable(oldExtendFieldGroup).orElseGet(ExtendFieldGroup::new);
        extendFieldGroup.setName(groupName);
        extendFieldGroup.setSort(sort);
        extendFieldGroup.setIsDefault(isDefault);
        extendFieldGroup.setUseType(groupUseType);
        extendFieldGroupService.saveExtendFieldGroup(extendFieldGroup);

        //转为JSON返回
        JSONObject extendGroupJson = ExtendFieldGroup.entityToJson(extendFieldGroup);

        return new ResultBean(extendGroupJson);
    }


    @Log(title = "删除议题类型", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/deleteGroup")
    public ResultBean deleteGroup(@RequestBody JSONObject params) {

        List<String> groupIds = Optional.ofNullable(params.getJSONArray("groupIds")).map(jsonArray -> jsonArray.toJavaList(String.class)).orElseGet(ArrayList::new);

        if (CollUtil.isEmpty(groupIds)) {
            return error("请选择要删除的拓展信息分组");
        }

        List<ExtendFieldGroup> extendFieldGroupList = extendFieldGroupService.findExtendFieldGroupByGroupIds(groupIds);
        extendFieldGroupService.deleteExtendFieldGroup(extendFieldGroupList);
        return new ResultBean().setMsg("删除成功");
    }

    @Log(title = "增加议题属性", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/saveProperty")
    public ResultBean saveProperty(@RequestBody JSONObject params) {

        String groupId = params.getString("groupId");
        String propertyId = params.getString("propertyId");
        String propertyName = params.getString("propertyName");
        String propertyCode = params.getString("propertyCode");
        Integer propertyType = params.getInteger("propertyType");
        Integer propertySort = params.getInteger("propertySort");

        String propertySourceData = params.getString("propertySourceData");


        if (BaseEntity.invalidPrimaryKey(groupId)) {
            return error("请输入拓展信息分组id");
        }

        if (StrUtil.isBlank(propertyName)) {
            return error("请输入拓展信息属性名称");
        }

        if (propertySort == null) {
            return error("请输入拓展信息属性排序号");
        }

        if (propertyType == null) {
            return error("请输入拓展信息属性数据类型");
        }


        //验证类型是否合法
        BaseEnum enumByValue = BaseEnum.getEnumByValue(ExtendFieldDataType.class, propertyType);
        if (enumByValue == null) {
            return error("请输入正确的数据类型");
        }


        ExtendFieldProperty oldExtendFieldProperty = null;
        if (BaseEntity.validPrimaryKey(propertyId)) {
            oldExtendFieldProperty = extendFieldPropertyService.getById(propertyId);

            //更新时验证数据是否存在
            if (oldExtendFieldProperty == null) {
                return error("未获取到拓展属性信息");
            }
        }


//        ExtendFieldProperty propertyCheckNameParam = new ExtendFieldProperty();
//        propertyCheckNameParam.setGroupId(groupId);
//        propertyCheckNameParam.setName(propertyName);
        ExtendFieldProperty propertyCheckNameParam = extendFieldPropertyService.getOne(new LambdaQueryWrapperX<ExtendFieldProperty>()
                .eq(ExtendFieldProperty::getGroupId, groupId)
                .eq(ExtendFieldProperty::getName, propertyName));
        if (propertyCheckNameParam != null) {
            //添加
            if (oldExtendFieldProperty == null || !oldExtendFieldProperty.getPkid().equals(propertyCheckNameParam.getPkid())) {
                return error("拓展信息属性名称重复");
            }
        }

        //添加或更新
        ExtendFieldProperty extendFieldProperty = Optional.ofNullable(oldExtendFieldProperty).orElseGet(ExtendFieldProperty::new);
        extendFieldProperty.setGroupId(groupId);
        extendFieldProperty.setName(propertyName);
        extendFieldProperty.setCode(propertyCode);
        extendFieldProperty.setType(propertyType);
        extendFieldProperty.setSourceData(propertySourceData);
        extendFieldProperty.setSort(propertySort);
        extendFieldPropertyService.saveExtendFieldProperty(extendFieldProperty);

        //转为JSON返回
        JSONObject extendFieldPropertyJson = ExtendFieldProperty.entityToJson(extendFieldProperty);
        return new ResultBean(extendFieldPropertyJson);
    }

    @Log(title = "删除拓展属性", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/deleteProperties")
    public ResultBean deleteProperties(@RequestBody JSONObject params) {
        List<String> propertyIds = Optional.ofNullable(params.getJSONArray("propertyIds")).map(jsonArray -> jsonArray.toJavaList(String.class)).orElseGet(ArrayList::new);

        if (CollUtil.isEmpty(propertyIds)) {
            return error("请选择要删除的拓展属性");
        }

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("ids", propertyIds);
        List<ExtendFieldProperty> extendFieldProperties = extendFieldPropertyService.findListByParams(queryParams);
        extendFieldPropertyService.deleteExtendFieldProperties(extendFieldProperties);
        return new ResultBean();
    }

//    @Log(title = "获取会议拓展属性", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/meetingProperties")
    public ResultBean meetingProperties(@RequestBody JSONObject params) {

        String meetingTemplateId = params.getString("meetingTemplateId");

        String meetingId = params.getString("meetingId");


        //会议所有使用的字段分组是由会议模板决定，所以会议模板id不能为空
        if (BaseEntity.invalidPrimaryKey(meetingTemplateId)) {
            return error("请输入会议模板");
        }

        //如果会议id存在则查询会议
        Meeting meeting = BaseEntity.validPrimaryKey(meetingId) ? meetingService.getById(meetingId) : null;

        //添加会议，返回会议模板所使用会议类型分组下的属性列表
        ExtendFieldGroup meetingExtendGroup = null;
        if (meeting == null) {
            meetingExtendGroup = meetingTemplateExtendRelationService.findExtendFieldGroupByMeetingTemplateIdAndUseType(meetingTemplateId, ExtendFieldUseType.meeting);
        }
        //修改会议，返回会议所使用会议类型分组下的属性列表
        else {
            meetingExtendGroup = extendFieldGroupService.findExtendFieldGroupByRelationId(meeting.getPkid());
        }

        List<ExtendFieldProperty> propertyList = null;
        if (meetingExtendGroup != null) {
            //获取会议拓展字段及属性
            propertyList = extendFieldPropertyService.findPropertiesByGroupIdAndRelationIdAndBusinessId(meetingExtendGroup.getPkid(), meetingId);
        } else {
            propertyList = new ArrayList<>();
        }

        return new ResultBean(propertyList);
    }

    @PostMapping("/topicProperties")
    public ResultBean topicProperties(@RequestBody JSONObject params) {

        String meetingId = params.getString("meetingId");
        String topicId = params.getString("topicId");

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return error("请输入议题所属会议id");
        }

        Meeting meeting = meetingService.getById(meetingId);
        if (meeting == null) {
            return error("未获取到议题所属的会议信息");
        }


        //如果议题id存在则查询议题
        MeetingTopic meetingTopic = BaseEntity.validPrimaryKey(topicId) ? meetingTopicService.getById(topicId) : null;

        //添加议题，返回会议模板所使用议题类型分组下的属性列表
        ExtendFieldGroup topicExtendGroup = null;
        if (meetingTopic == null) {
            topicExtendGroup = meetingTemplateExtendRelationService.findExtendFieldGroupByMeetingTemplateIdAndUseType(meeting.getMeetingTemplateId(), ExtendFieldUseType.topic);
        }
        //修改议题，返回议题所使用议题类型分组下的属性列表
        else {
            topicExtendGroup = extendFieldGroupService.findExtendFieldGroupByRelationId(meetingTopic.getPkid());
        }

        List<ExtendFieldProperty> propertyList = null;
        if (topicExtendGroup != null) {
            //获取议题拓展字段及属性
            propertyList = extendFieldPropertyService.findPropertiesByGroupIdAndRelationIdAndBusinessId(topicExtendGroup.getPkid(), Optional.ofNullable(meetingTopic).map(BaseEntity::getPkid).orElse(null));
        } else {
            propertyList = new ArrayList<>();
        }
        return new ResultBean(propertyList);
    }


}
