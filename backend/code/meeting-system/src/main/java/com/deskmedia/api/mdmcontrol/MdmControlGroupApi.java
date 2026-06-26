package com.deskmedia.api.mdmcontrol;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollect;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollectItemRel;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectItemRelService;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectService;
import com.deskmedia.enumer.mdmcontrol.MdmControlCollectTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * mdmk控制集合相关接口
 *
 * @author chenjc
 * @date 2024/4/30 17:00
 */
@RestController
@RequestMapping("mdmcontrol/group")
public class MdmControlGroupApi extends BaseApi {

    @Autowired
    private MdmControlCollectService mdmControlCollectService;
    @Autowired
    private MdmControlCollectItemRelService mdmControlCollectItemRelService;

    /**
     * 获取mdm控制组列表
     *
     * @param param
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/30 17:50
     */
    @PostMapping("list")
    public ResultBean list(@RequestBody JSONObject param) {

        String search = param.getString("search");
        Map<String, Object> querySearch = new HashMap<>();
        querySearch.put("search", search);
        querySearch.put("type", MdmControlCollectTypeEnum.system.getValue());

        List<MdmControlCollect> mdmControlItemList = mdmControlCollectService.findListByParams(querySearch);

        //转为响应结构
        List<JSONObject> mdmControlJsonList = mdmControlItemList.parallelStream().map(MdmControlCollect::entityManageJson).collect(Collectors.toList());

        return new ResultBean(mdmControlJsonList);
    }


    /**
     * 保存mdm组信息
     *
     * @param param
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/30 17:51
     */
    @PostMapping("save")
    public ResultBean save(@RequestBody JSONObject param) {

        String id = param.getString("id");
        String name = param.getString("name");
        Integer sort = param.getInteger("sort");

        MdmControlCollect mdmControlCollect = null;
        if (BaseEntity.validPrimaryKey(id)) {
            mdmControlCollect = mdmControlCollectService.getById(id);
            if (mdmControlCollect == null) {
                return error("未获取到控制组信息");
            }
        }

        if (mdmControlCollect == null) {

            Integer nextMaxSort = mdmControlCollectService.selectNextMaxSort();

            mdmControlCollect = new MdmControlCollect();
            mdmControlCollect.setCollectName(name);
            mdmControlCollect.setType(MdmControlCollectTypeEnum.system.getValue());
            mdmControlCollect.setSort(Optional.ofNullable(sort).orElse(nextMaxSort));
            mdmControlCollectService.save(mdmControlCollect);
        } else {

            mdmControlCollect.setCollectName(name);
            mdmControlCollect.setSort(sort);
            mdmControlCollectService.updateById(mdmControlCollect);
        }
        return new ResultBean();
    }


    @PostMapping("saveSelectedItems")
    public ResultBean saveSelectedItem(@RequestBody JSONObject param) {
        String collectId = param.getString("collectId");
        List<MdmControlCollect.SelectedItem> selectedItemList = Optional.ofNullable(param.getJSONArray("selectedItems")).map(array -> array.toJavaList(MdmControlCollect.SelectedItem.class)).orElseGet(ArrayList::new);

        if (BaseEntity.invalidPrimaryKey(collectId)) {
            return error("控制组id不能为空");
        }

        MdmControlCollect mdmControlCollect = mdmControlCollectService.getById(collectId);
        if (mdmControlCollect == null) {
            return error("未获取到控制组信息");
        }

        mdmControlCollectService.saveSelectedItemList(mdmControlCollect, selectedItemList);

        return new ResultBean();
    }


    @PostMapping("findSelectedItems")
    public ResultBean findSelectedItems(@RequestBody JSONObject param) {
        String collectId = param.getString("collectId");

        if (BaseEntity.invalidPrimaryKey(collectId)) {
            return error("控制组id不能为空");
        }

        MdmControlCollect mdmControlCollect = mdmControlCollectService.getById(collectId);
        if (mdmControlCollect == null) {
            return error("未获取到控制组信息");
        }

//        MdmControlCollectItemRel mdmControlCollectItemRelParam = new MdmControlCollectItemRel();
//        mdmControlCollectItemRelParam.setCollectId(mdmControlCollect.getPkid());
        List<MdmControlCollectItemRel> mdmControlCollectItemRelList = mdmControlCollectItemRelService.list(new LambdaQueryWrapperX<MdmControlCollectItemRel>()
                .eq(MdmControlCollectItemRel::getCollectId, mdmControlCollect.getPkid()));

        //转为响应结构
        List<JSONObject> selectedItemList = mdmControlCollectItemRelList.parallelStream().map(e -> {
            JSONObject selectedItemJson = new JSONObject();
            selectedItemJson.put("itemId", e.getItemId());
            selectedItemJson.put("itemValue", e.getItemValue());
            return selectedItemJson;
        }).collect(Collectors.toList());

        return new ResultBean(selectedItemList);
    }


    @PostMapping("delete")
    public ResultBean delete(@RequestBody JSONObject param) {
        List<String> collectIds = Optional.ofNullable(param.getJSONArray("collectIds")).map(array -> array.toJavaList(String.class)).orElseGet(ArrayList::new);
        if (CollUtil.isEmpty(collectIds)) {
            return error("请选择要删除的项");
        }

        mdmControlCollectService.deleteByCollectIds(collectIds);

        return new ResultBean();
    }


}

