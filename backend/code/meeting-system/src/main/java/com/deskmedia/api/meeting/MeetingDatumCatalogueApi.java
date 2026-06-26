package com.deskmedia.api.meeting;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ResultBean;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.meeting.entity.MeetingDatumCatalogue;
import com.deskmedia.business.meeting.service.MeetingDatumCatalogueService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.enumer.config.TenantParamConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 会议资料目录相关接口
 * @author chenjc
 * @date 5/9/2024 17:30
 */
@Slf4j
@RestController
@RequestMapping("datum/catalogue")
public class MeetingDatumCatalogueApi extends BaseApi {

    @Autowired
    private MeetingDatumCatalogueService meetingDatumCatalogueService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;


    /**
     * 字体列表
     * 注意：该接口也为slicing模块提供服务，不可删除
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 29/8/2024 15:50
     */
    @PostMapping("list")
    public ResultBean list(@RequestBody JSONObject params){

        String meetingId = params.getString("meetingId");
        String topicId = params.getString("topicId");
        String catalogueParentId = params.getString("catalogueParentId");

        if(BaseEntity.invalidPrimaryKey(meetingId)){
            return error("请输入会议id");
        }
        if(BaseEntity.invalidPrimaryKey(topicId)){
            return error("请输入议题id");
        }

        if (!meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId))) {
            return error("您没有权限");
        }

        if (!meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(topicId))) {
            return error("您没有权限");
        }

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("meetingId", meetingId);
        queryParams.put("topicId", topicId);
        queryParams.put("parentId", catalogueParentId);
        List<MeetingDatumCatalogue> meetingDatumCatalogueList = meetingDatumCatalogueService.findListByParams(queryParams);
        List<JSONObject> meetingDatumCatalogueJsonList = meetingDatumCatalogueList.stream().map(e -> {
            JSONObject meetingDatumCatalogueJson = new JSONObject();
            meetingDatumCatalogueJson.put("id", e.getPkid());
            meetingDatumCatalogueJson.put("title", e.getTitle());
            return meetingDatumCatalogueJson;
        }).collect(Collectors.toList());

        return new ResultBean(meetingDatumCatalogueJsonList);
    }


    /**
     * 保存资料目录信息
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 29/8/2024 15:51
     */
    @PostMapping("save")
    public ResultBean save(@RequestBody JSONObject params){
        Tenant contextTenant = SystemContextHelper.getContextTenant();

        String meetingId = params.getString("meetingId");
        String topicId = params.getString("topicId");
        String catalogueId = params.getString("catalogueId");
        String catalogueParentId = Optional.ofNullable(params.getString("catalogueParentId")).orElse(MeetingDatumCatalogue.LEVEL_PARENT_ID);
        String title = params.getString("title");
        MeetingDatumCatalogue meetingDatumCatalogue = null;
        if(BaseEntity.validPrimaryKey(catalogueId)){
            meetingDatumCatalogue = meetingDatumCatalogueService.getById(catalogueId);
            if(meetingDatumCatalogue == null){
                return error("未获取到资料目录，请刷新后重试！");
            }
        }
        MeetingDatumCatalogue parent = null;
        if(!MeetingDatumCatalogue.LEVEL_PARENT_ID.equals(catalogueParentId)){
            parent = meetingDatumCatalogueService.getById(catalogueParentId);
            if(parent == null){
                return error("未获取到上级资料目录！");
            }
        }


        if(meetingDatumCatalogue == null){
            List<MeetingDatumCatalogue> datumCatalogueList = meetingDatumCatalogueService.findChildList(catalogueParentId, topicId);

            if(parent != null){
                //验证会议资料目录深度
                Integer maxDepth = Integer.valueOf(paramConfigBusinessService.findValueOrEnumDefault(contextTenant.getPkid(), TenantParamConfig.MEETING_DATUM_CATALOGUE_MAX_DEPTH));

                int parentDepth = parent.getPath().split("/").length - 1;
                if(parentDepth > maxDepth){
                    return error(MessageFormat.format("资料目录深度最大{0}级", maxDepth));
                }

            }

            meetingDatumCatalogue = new MeetingDatumCatalogue();
            meetingDatumCatalogue.setMeetingId(meetingId);
            meetingDatumCatalogue.setTopicId(topicId);
            meetingDatumCatalogue.setPkid(catalogueId);
            meetingDatumCatalogue.setTitle(title);
            meetingDatumCatalogue.setPath(Optional.ofNullable(parent).map(e -> e.getPath().concat("/" + e.getPkid())).orElse("/" + MeetingDatumCatalogue.LEVEL_PARENT_ID));
            meetingDatumCatalogue.setParentId(StrUtil.isNotBlank(catalogueParentId) ? catalogueParentId : MeetingDatumCatalogue.LEVEL_PARENT_ID);
            meetingDatumCatalogue.setSort(datumCatalogueList.stream().map(MeetingDatumCatalogue::getSort).filter(Objects::nonNull).max(Integer::compareTo).orElse(0) + 1);
        }else{
            meetingDatumCatalogue.setTitle(title);
        }

        meetingDatumCatalogueService.saveMeetingDatumCatalogue(meetingDatumCatalogue);

        return success("保存成功");
    }


    /**
     * 删除资料目录
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 29/8/2024 15:51
     */
    @PostMapping("delete")
    public ResultBean delete(@RequestBody JSONObject params){
        List<String> ids = Optional.ofNullable(params.getJSONArray("ids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
        meetingDatumCatalogueService.deleteByIds(new HashSet<>(ids));
        return success("删除成功");
    }

    /**
     * 拖拽排序
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 29/8/2024 15:51
     */
    @PostMapping("dragSort")
    public ResultBean dragSort(@RequestBody JSONObject params){
        String id = params.getString("id");
        String targetId = params.getString("targetId");

        if(BaseEntity.invalidPrimaryKey(id) || BaseEntity.invalidPrimaryKey(targetId)){
            return error("参数不完整");
        }

        meetingDatumCatalogueService.updateSort(id, targetId);
        return success("操作成功");
    }

}
