package com.deskmedia.business.room.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.system.entity.TcpConfig;
import com.deskmedia.dto.RoomNodeSaveDTO;
import com.deskmedia.dto.TablePlateInfoDTO;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface RoomNodeRelService extends BaseService<RoomNodeRel> {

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
    RoomNodeRel findRoomNodeRelByNodeIdAndRoomNo(String nodeId, String roomNo);




    List<Map<String, Object>> getRoomNode(String RoomNo);



    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议室终端和终端TCP信息
     * @Author:chenjiacheng
     * @Date:2018/12/4 10:07
     */
    List<RoomNodeRel> findListByRoomNoAndNodeIds(String roomNo, List<String> nodeIds);

    /**
     * 功能描述: 获得当前会议室下所有排座人员
     * @param: roomNo
     * @return:
     * @auther: huangqiang
     * @date:2018/12/28 16:51
     */
     List<String> getListForAuthorizedByRoomNo(String roomNo);



    /**
     * Created with IntelliJ IDEA.
     * Description: 添加会议室终端关联
     * @Author:chenjiacheng
     * @Date:2019/3/28 11:05
     */
    void saveRoomNodeRel(Node node, List<Boardroom> boardroomList);



    /**
     * 根据终端MAC获取当前终端所启用的会议室终端列表
     * @Author chenjiacheng
     * @Date 2019/8/5 10:44
     * @param mac
     * @return java.util.List<com.deskmedia.core.room.entity.RoomNodeRel>
     */
    List<RoomNodeRel> findEnableRoomNodeRelByMac(String mac);

    /**
     * 获取该会议下的大屏
     * @param meetingId
     * @return java.util.List<java.lang.Integer>
     * @author yezhendong
     * @date 2019/8/26
     */
    List<String> getBigScreenNodeRelIds(String meetingId);

    /**
     * 根据类型获取授权的终端
     * @param
     * @return java.util.List<com.deskmedia.core.entity.other.TablePlateInfo>
     * @author yezhendong
     * @date 2019/11/25
     */
    List<TablePlateInfoDTO> getRoomNodesByRoomNoAndNodeType(String roomNo, List<Integer> nodeTypes);

    /**
     * 查询根据当前会议室编号查询终端集合数据
     *
     * @param roomNo
     * @return java.util.List<com.deskmedia.core.room.entity.RoomNodeRel>
     * @author yangaodi
     * @date 2021/12/10 10:51:56
     */
    List<RoomNodeRel> findRoomNodeRelByRoomNo(String roomNo);

    /**
     * 根据会议室编号与终端类型集合与设备id集合获取的终端
     *
     * @param roomNo
     * @param nodeTypes
     * @param nodeIds
     * @return java.util.List<com.deskmedia.core.entity.other.TablePlateInfo>
     * @author yangaodi
     * @date 2021/12/28 9:58:29
     */
    List<TablePlateInfoDTO> getRoomNodesByRoomNoAndNodeIds(String roomNo, List<Integer> nodeTypes, List<String> nodeIds);


    /**
     * 删除会议室终端
     * @param ids
     * @return void
     * @author chenjc
     * @date 2024/5/10 15:20
     */
    void deleteByIds(Set<String> ids);

    IPage<RoomNodeRel> findBRRoomNodeRelPage(Integer pageNo, Integer pageSize, Map<String, Object> params);

    List<RoomNodeRel> findByIds(List<String> ids);



    IPage<Node> findRoomNodePage(Integer pageNum, Integer pageSize, String tenantId, String roomNo, Map<String, Object> sqlCondition);

    /**
     * 会议室终端禁用
     * @param roomNo
     * @param nodeIds
     * @return void
     * @author chenjc
     * @date 17/7/2024 13:45
     */
    void updateRoomNodeDisable(String roomNo, Set<String> nodeIds);


    /**
     * 会议室终端启用
     * @param roomNo
     * @param nodeIds
     * @return void
     * @author chenjc
     * @date 17/7/2024 13:45
     */
    void updateRoomNodeEnable(String roomNo, Set<String> nodeIds);

    /**
     * 保存会议室终端信息
     * @param roomNodeSaveDTO
     * @return com.deskmedia.business.room.entity.RoomNodeRel
     * @author chenjc
     * @date 17/7/2024 14:03
     */
    RoomNodeRel saveRoomNode(RoomNodeSaveDTO roomNodeSaveDTO);

    /**
     * 置空关联的会议室终端id
     * @param relatedRoomNodeIds
     * @return void
     * @author chenjc
     * @date 9/8/2024 17:19
     */
    void updateRelatedRoomNodeIdToNull(Set<String> relatedRoomNodeIds);

}
