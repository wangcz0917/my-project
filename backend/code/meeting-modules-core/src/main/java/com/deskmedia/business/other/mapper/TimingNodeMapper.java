package com.deskmedia.business.other.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.other.entity.TimingNode;
import com.deskmedia.business.room.entity.RoomNodeRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface TimingNodeMapper extends BaseMapper<TimingNode> {

    /**
     * 获取设备列表根据任务id
     * @param taskId
     * @return
     * @author: zhangs
     * @date: 2020/1/13 16:31
     **/
    List<Node> selectNodeListByTaskId(@Param("taskId")String taskId);

    /**
     * 根据nodeid获取终端和定时任务关联信息
     * @param nodeId
     * @return
     */
    List<TimingNode> findTimingNodeInfoByNodeId(@Param("nodeId")String nodeId);

    /**
     * 根据nodeids获取终端和定时任务关联信息
     * @param nodeIds
     * @return
     */
    List<TimingNode> findTimingNodeInfoByNodeIds(@Param("nodeIds")List<String> nodeIds);

    void deleteTimingNodeInfoByNodeId(@Param("nodeId")String nodeId);

    void deleteTimingNodeInfoByNodeIds(@Param("nodeIds")List<String> nodeIds);

    /**
     * 根据定时任务id查询会议室终端集合
     *
     * @param taskId 定时任务id
     * @return java.util.List<com.deskmedia.core.room.entity.RoomNodeRel>
     * @author yangaodi
     * @date 2022/1/14 9:31:42
     */
    List<RoomNodeRel> selectRoomNodeRelByTaskId(@Param("taskId") String taskId);
}