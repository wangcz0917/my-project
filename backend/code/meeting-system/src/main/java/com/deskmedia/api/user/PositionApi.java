package com.deskmedia.api.user;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.user.entity.Position;
import com.deskmedia.business.user.service.PositionService;
import com.deskmedia.enumer.PositionStatus;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.*;


/**
 * Created with IntelliJ IDEA.
 * Description: 用户相关结接口
 *
 * @Author:chenjh
 */
@RestController
@RequestMapping("/position")
public class PositionApi extends BaseApi {

    @Autowired
    private PositionService positionService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    /**
     * Created with IntelliJ IDEA.
     * Description: 获取职位树结构
     *
     * @param
     * @return
     * @Author:CHENJH
     */
    @PostMapping("/getUserRankList")
    public ResultBean getUserRankList() {
        ResultBean result = new ResultBean();
        try {
            List<Position> positionList = positionService.list();

            if (positionList.size() > 0) {
                result.setData(getPstTree(positionList, Position.POSITION_TOP_ID));
            } else {
                return result;
//                throw new OtherException("请先添加职位！");
            }
        } catch (Exception e) {
            throw new OtherException("获取职位集合-服务执行出错！", e);
        }

        return result;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取职位树结构枚举
     *
     * @param
     * @return
     * @Author:CHENJH
     */
    @PostMapping("/getUserRankEMU")
    public ResultBean getUserRankEMU() {
        ResultBean result = new ResultBean();
        try {
            List<Position> positionList = positionService.list();

            if (positionList.size() > 0) {
                result.setData(getPstTree1(positionList, Position.POSITION_TOP_ID));
            } else {
                throw new OtherException("请先添加职位！");
            }
        } catch (Exception e) {
            throw new OtherException("获取职位集合-服务执行出错！", e);
        }

        return result;
    }

    private List<Map<String, Object>> getPstTree(List<Position> deptList, String parentID) {
        List<Map<String, Object>> treeData = new ArrayList<>();
        List<Position> childList = new ArrayList<>();
        deptList.stream().sorted(Comparator.comparing(Position::getSort, Comparator.nullsLast(Integer::compareTo))).forEach(item -> {
            if (item.getParentId().equals(parentID)) {
                childList.add(item);
            }
        });
        if (childList.size() > 0) {
            childList.forEach(item -> {
                Map<String, Object> mapData = new HashMap<>();
                mapData.put("title", item.getName());
                mapData.put("text", item.getName());
                mapData.put("sort", item.getSort());
                mapData.put("status", item.getStatus());
                mapData.put("authorizedRemark", item.getAuthorizedRemark());
                mapData.put("authorizedContent", item.getAuthorizedContent());
                mapData.put("expand", true);
                mapData.put("id", item.getPkid());
                mapData.put("children", getPstTree(deptList, item.getPkid()));

                treeData.add(mapData);
            });
        }

        return treeData;
    }

    private List<Map<String, Object>> getPstTree1(List<Position> deptList, String parentID) {
        List<Map<String, Object>> treeData = new ArrayList<>();
        List<Position> childList = new ArrayList<>();
        deptList.stream().sorted(Comparator.comparing(Position::getSort, Comparator.nullsLast(Integer::compareTo))).forEach(item -> {
            if (item.getParentId().equals(parentID)) {
                childList.add(item);
            }
        });
        if (childList.size() > 0) {
            childList.forEach(item -> {
                Map<String, Object> mapData = new HashMap<>();
                mapData.put("label", item.getName());
                mapData.put("value", item.getPkid());
                mapData.put("children", getPstTree1(deptList, item.getPkid()));
                treeData.add(mapData);
            });
        }

        return treeData;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除职位
     *
     * @param position
     * @return
     * @Author:CHENJH
     */
    @Log(title = "删除职位", event = LogEvent.del, module = MenuEnum.USER_MANAGE, methodFullName = "com.deskmedia.business.user.service.impl.PositionServiceImpl.delPositionLog")
    @PostMapping("/delPosition")
    @PreAuthorize("@ss.hasPermission('user:rank:list')")
    public ResultBean delPosition(@RequestBody Position position) {
        if (StringUtils.isEmpty(position.getPkid())) {
            throw new OtherException("id不能为空！");
        }
        ResultBean result = new ResultBean();
        try {
            Position position2 = positionService.getById(position.getPkid());
            if (position2 == null) {
                throw new OtherException("没有此ID！");
            }
            positionService.deletePosition(position2);
        } catch (Exception e) {
            throw new OtherException("删除职位执行出错！", e);
        }
        result.setData("成功");
        return result;
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 修改职位
     *
     * @param params
     * @return
     * @Author:CHENJH
     */
    @PostMapping("/editPosition")
    @PreAuthorize("@ss.hasPermission('user:rank:list')")
    public ResultBean editPosition(@RequestBody Position position) {
        if (position == null || BaseEntity.invalidPrimaryKey(position.getPkid())) {
            return error("数据不能为空！");
        }
        try {
            // 更新父节点和排序
            positionService.editPosition(position);
        } catch (Exception e) {
            throw new OtherException("修改职位执行出错！", e);
        }

        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 增加职位
     *
     * @param position
     * @return
     * @Author:CHENJH
     */
    @Log(title = "增加职位", event = LogEvent.add, module = MenuEnum.USER_MANAGE, methodFullName = "com.deskmedia.business.user.service.impl.PositionServiceImpl.addPositionLog")
    @PostMapping("/addPosition")
    @PreAuthorize("@ss.hasPermission('user:rank:list')")
    public ResultBean addPosition(@RequestBody Position position) {

        ResultBean result = new ResultBean();
        try {
            if (StringUtils.isEmpty(position.getParentId())) {
                position.setParentId(Position.POSITION_TOP_ID);
                position.setPath("/");
                position.setDepth(1);
            } else {
                Position position1 = positionService.getById(position.getParentId());
                if (position1 != null) {
                    position.setPath(position1.getPath() + position.getParentId() + "/");
                    position.setDepth(position1.getDepth() + 1);
                } else {
                    throw new OtherException("无此id数据！");
                }
            }
            //职位状态置为授权中
            boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
            if(systemLevelSwitch){
                position.setAuthorizedContent(JSONObject.toJSONString(new Position.AuthorizedContent().setIsCreate(true)));
                position.setStatus(PositionStatus.authorizing.getValue());
            }else{
                position.setStatus(PositionStatus.normal.getValue());
            }
            positionService.save(position);
        } catch (Exception e) {
            throw new OtherException("增加职位执行出错！", e);
        }

        return result;
    }


    /**
     * 检查职位序号是否重复
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @since 2022年5月28日11:12:09
     */
    @PostMapping("checkPosiSort")
    public ResultBean checkDeptSort(@RequestBody JSONObject params) {

        String deptId = params.getString("deptId");
        Integer sort = params.getInteger("sort");

//        Position position = new Position();
//        position.setSort(sort);
        List<Position> positions = positionService.list(new LambdaQueryWrapperX<Position>()
                .eq(Position::getSort, sort));

        if (CollectionUtil.isNotEmpty(positions)) {
            if (positions.size() == 1 && positions.get(0).getPkid().equals(deptId)) {
                return success("当前职位序号不存在");
            } else {
                return error("当前职位序号已存在");
            }
        } else {
            return success("当前职位序号不存在");
        }

    }


    /**
     * 批量授权职位
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2025-05-14 15:31
     */
    @PostMapping("authorize")
    public ResultBean authorize(@RequestBody JSONObject params) {
        List<String> ids = Optional.ofNullable(params.getJSONArray("ids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
        Integer status = params.getInteger("status");
        String authorizedRemark = params.getString("authorizedRemark");
        positionService.updateAuthorize(status, authorizedRemark, ids);
        return success("操作成功");
    }
}
