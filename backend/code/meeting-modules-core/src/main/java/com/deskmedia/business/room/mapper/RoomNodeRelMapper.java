package com.deskmedia.business.room.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.dto.TablePlateInfoDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mapper
public interface RoomNodeRelMapper extends BaseMapper<RoomNodeRel> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据终端ID和会议室编号获取终端信息
     *
     * @param nodeId
     * @param roomNo
     * @return com.deskmedia.core.room.entity.RoomNodeRel
     * @Author:chenjiacheng
     * @Date:2018/7/18 14:56
     */
    RoomNodeRel findRoomNodeRelByNodeIdAndRoomNo(@Param("nodeId") String nodeId, @Param("roomNo") String roomNo);


    List<Map<String, Object>> getRoomNode(String RoomNo);


    List<RoomNodeRel> findListByRoomNoAndNodeIds(@Param("roomNo") String roomNo, @Param("nodeIds") List<String> nodeIds);

    /**
     * 功能描述: 获得当前会议室下所有排座人员
     *
     * @param: roomNo
     * @return:
     * @auther: huangqiang
     * @date:2018/12/28 16:51
     */
    List<String> getListForAuthorizedByRoomNo(@Param("roomNo") String roomNo);


    /**
     * 根据会议id，人员id列表，终端类型列表查询终端关联的桌牌/墨水屏信息
     *
     * @param meetingId
     * @param userIds
     * @return java.util.List<TablePlateInfo>
     * @author yezhendong
     * @date 2019-07-13
     */
    List<TablePlateInfoDTO> findNodeInfosByUserIds(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("userIds") List<String> userIds);


    /**
     * 根据会议id，已入座终端id列表，终端类型查询未入座终端关联的桌牌/墨水屏信息
     *
     * @param meetingId
     * @param hasSeatNodeIds
     * @return java.util.List<TablePlateInfo>
     * @author yezhendong
     * @date 2019-07-13
     */
    List<TablePlateInfoDTO> findNoSeatNodeInfosByNodeIds(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("hasSeatNodeIds") List<String> hasSeatNodeIds);

    /**
     * 根据会议id与终端id集合查询指定刷新空白数据信息集合
     *
     * @param meetingId
     * @param roomNodeIds
     * @return java.util.List<com.deskmedia.core.entity.other.TablePlateInfo>
     * @author yangaodi
     * @date 2022/4/19 17:16:14
     */
    List<TablePlateInfoDTO> findSpecifyBlankNodeInfosNodeIds(@Param("meetingId") String meetingId, @Param("roomNodeIds") List<String> roomNodeIds);

    /**
     * 根据终端MAC获取当前终端所授权的会议室终端列表
     *
     * @param mac
     * @return java.util.List<com.deskmedia.core.room.entity.RoomNodeRel>
     * @Author chenjiacheng
     * @Date 2019/8/5 10:44
     */
    List<RoomNodeRel> findEnableRoomNodeRelByMac(@Param("mac") String mac);

    /**
     * 根据会议id、议题id、人员id查询桌牌信息
     *
     * @param meetingId
     * @param topicId
     * @param userId
     * @return com.deskmedia.core.entity.other.TablePlateInfo
     * @author yezhendong
     * @date 2019/8/9
     */
    TablePlateInfoDTO findTablePlateInfoByUserId(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("userId") String userId);

    /**
     * 根据类型和会议室编号获取终端列表
     *
     * @param meetingId
     * @param nodeType
     * @return java.util.List<com.deskmedia.core.room.entity.RoomNodeRel>
     * @author yezhendong
     * @date 2019/8/26
     */
    List<RoomNodeRel> findRoomNodeRelsByNodeTypeAndMeetingId(@Param("meetingId") String meetingId, @Param("nodeType") Integer nodeType);

    /**
     * 将终端在所有会议室禁用
     *
     * @param nodeId
     * @author chenjc
     * @date 2024/4/9 10:41
     */
    void updateDisableAllRoomNode(@Param("nodeId") String nodeId);


    /**
     * 根据类型获取授权的终端
     *
     * @param
     * @return java.util.List<com.deskmedia.core.entity.other.TablePlateInfo>
     * @author yezhendong
     * @date 2019/11/25
     */
    List<TablePlateInfoDTO> getRoomNodesByRoomNoAndNodeType(@Param("roomNo") String roomNo, @Param("nodeTypes") List<Integer> nodeTypes);


    /**
     * 查询根据当前会议室编号查询终端集合数据
     *
     * @param roomNo
     * @return java.util.List<com.deskmedia.core.room.entity.RoomNodeRel>
     * @author yangaodi
     * @date 2021/12/10 10:52:52
     */
    List<RoomNodeRel> findRoomNodeRelByRoomNo(@Param("roomNo") String roomNo);

    /**
     * 根据会议室编号与终端类型集合与设备id集合获取的终端
     *
     * @param roomNo
     * @param nodeTypes
     * @param nodeIds
     * @return java.util.List<com.deskmedia.core.entity.other.TablePlateInfo>
     * @author yangaodi
     * @date 2021/12/28 9:56:27
     */
    List<TablePlateInfoDTO> getRoomNodesByRoomNoAndNodeIds(@Param("roomNo") String roomNo, @Param("nodeTypes") List<Integer> nodeTypes, @Param("nodeIds") List<String> nodeIds);


    IPage<RoomNodeRel> findAllBorrowReturnNode(IPage<RoomNodeRel> page, Map<String, Object> param);

    List<RoomNodeRel> findByIds(@Param("ids") List<String> ids);


    IPage<Node> findRoomNodePage(IPage<Node> page, @Param("tenantId") String tenantId, @Param("roomNo") String roomNo, @Param("sqlCondition") Map<String, Object> sqlCondition);


    void updateRelatedRoomNodeIdToNull(@Param("relatedRoomNodeIds") Set<String> relatedRoomNodeIds);

    /**
     * 根据会议室编号与终端id集合查询会议室下的终端与被关联的终端信息
     * @param roomNo
     * @param nodeIdList
     * @return java.util.List<com.deskmedia.business.room.entity.RoomNodeRel>
     * @author zhuzhengshuai
     * @date 2024/9/26
     */
    List<RoomNodeRel> getRoomNodeAssociationNode(@Param("roomNo") String roomNo, @Param("nodeIdList") List<String> nodeIdList);

    /**
     * 根据会议id，设备id列表，终端类型列表查询终端关联的桌牌/墨水屏信息
     * @param meetingId
     * @param nodeIds
     * @return java.util.List<com.deskmedia.core.entity.other.TablePlateInfo>
     * @author zhuzhengshuai
     * @date 2024/8/8
     */
    List<TablePlateInfoDTO> findNodeInfosByNodeIds(@Param("meetingId") String meetingId, @Param("nodeIds") List<String> nodeIds);
}
