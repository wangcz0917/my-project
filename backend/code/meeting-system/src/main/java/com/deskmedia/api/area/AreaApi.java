package com.deskmedia.api.area;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.MeetingDatumCatalogue;
import com.deskmedia.business.room.entity.Area;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.AreaService;
import com.deskmedia.business.room.service.BoardroomService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 楼层区域
 *
 * @author: huangjh
 * @date: 2019/4/9 15:41
 */

@Api(tags = "楼层区域API")
@RestController
@RequestMapping("/admin/area")
@Slf4j
public class AreaApi extends BaseApi {

    @Autowired
    private AreaService areaService;
    @Autowired
    private BoardroomService boardroomService;

    /**
     * 获取楼层列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024-10-09 15:37
     */
    @ApiOperation(value = "获取楼层区域列表", notes = "获取楼层区域列表")
    @RequestMapping(value = "list", method = RequestMethod.POST)
    public ResultBean list(@RequestBody JSONObject params) {

        String areaParentId = params.getString("areaParentId");
        Set<String> ids = new HashSet<>(Optional.ofNullable(params.getJSONArray("ids")).map(arr -> arr.toJavaList(String.class)).orElseGet(ArrayList::new));

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("areaParentId", areaParentId);
        queryParams.put("ids", ids);

        List<Area> areaList = areaService.findListByParams(queryParams);

        //获取每个子节点的数量
        Set<String> areaIds = areaList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        Map<String, List<Area>> eachAreaChildList = new HashMap<>();
        if(areaIds.size()>0){
            eachAreaChildList = areaService.list(new LambdaQueryWrapperX<Area>()
                    .in(Area::getAreaParentId, areaIds)).stream().collect(Collectors.groupingBy(Area::getAreaParentId));
        }
        Map<String, List<Area>> finalEachAreaChildList = eachAreaChildList;
        areaList.parallelStream().forEach(e -> e.setChildTotal(Optional.ofNullable(finalEachAreaChildList.get(e.getPkid())).orElse(Collections.EMPTY_LIST).size()));
        return new ResultBean(areaList);
    }

    /**
     * 添加楼层区域
     *
     * @param param
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/15 14:54
     */
    @ApiOperation(value = "添加楼层区域", notes = "添加楼层区域")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public ResultBean add(@RequestBody JSONObject param) {

        String areaName = param.getString("areaName");
        String areaParentId = Optional.ofNullable(param.getString("areaParentId")).orElse(Area.TOP_AREA_PARENT_ID);
        if (StrUtil.isBlank(areaName)) {
            return error("请输入楼层名称");
        }

        Area parent = null;
        if (!Area.TOP_AREA_PARENT_ID.equals(areaParentId)) {
            parent = areaService.getById(areaParentId);
            if (parent == null) {
                return error("未获取到上级楼层信息");
            }
        }


        Area area = new Area();
        area.setAreaName(areaName);
        area.setAreaParentId(areaParentId);
        area.setAreaPath(Optional.ofNullable(parent).map(e -> e.getAreaPath().concat("/" + e.getPkid())).orElse("/" + Area.TOP_AREA_PARENT_ID));

        area.setSort(areaService.selectNextMaxSort());
        areaService.save(area);

        return success("添加成功");
    }

    /**
     * 修改楼层区域
     *
     * @param param
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/15 14:52
     */
    @ApiOperation(value = "修改楼层区域", notes = "修改楼层区域")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public ResultBean update(@RequestBody JSONObject param) {

        String areaId = param.getString("pkid");
        String areaName = param.getString("areaName");
        if (StrUtil.isBlank(areaName)) {
            return error("请输入楼层名称");
        }

        Area area = areaService.getById(areaId);
        if (area == null) {
            return error("未获取到楼层信息");
        }
        area.setAreaName(areaName);
        areaService.updateById(area);

        return success("修改成功");
    }


    /**
     * 修改楼层区域
     *
     * @param param
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/15 14:52
     */
    @ApiOperation(value = "修改楼层区域", notes = "修改楼层区域")
    @RequestMapping(value = "updateSort", method = RequestMethod.POST)
    public ResultBean updateSort(@RequestBody JSONObject param) {
        List<String> brotherNodeIds = Optional.ofNullable(param.getJSONArray("brotherNodeIds")).map(arr -> arr.toJavaList(String.class)).orElseGet(ArrayList::new);
        if (CollUtil.isEmpty(brotherNodeIds)) {
            return error("请输入排序结果");
        }

        areaService.updateSort(brotherNodeIds);
        return success("修改成功");
    }

    /**
     * 删除楼层区域
     *
     * @return
     * @author: huangjh
     */
    @ApiOperation(value = "删除楼层区域", notes = "删除楼层区域")
    @PostMapping(value = "/del")
    public ResultBean del(@RequestBody JSONObject params) {
        String areaId = params.getString("pkid");
        if (BaseEntity.invalidPrimaryKey(areaId)) {
            return error("楼层id不能为空");
        }

        //获取下级楼层
//        Area areaParam = new Area();
//        areaParam.setAreaParentId(areaId);
        List<Area> childrenArea = areaService.list(new LambdaQueryWrapperX<Area>()
                .eq(Area::getAreaParentId, areaId));

        Set<String> areaIds = new HashSet<>();
        areaIds.add(areaId);
        areaIds.addAll(childrenArea.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));

        //判断楼层级子楼层是否被使用
        List<Boardroom> boardroomList = boardroomService.list(new LambdaQueryWrapperX<Boardroom>().in(Boardroom::getAreaId, areaIds));
        for (Boardroom boardroom : boardroomList) {
            if (areaIds.contains(boardroom.getAreaId())) {
                return error("楼层已存在会议室，请先取消关联。会议室名：" + boardroom.getRoomName());
            }
        }

        areaService.delete(areaIds);
        return success("删除成功");
    }

}
