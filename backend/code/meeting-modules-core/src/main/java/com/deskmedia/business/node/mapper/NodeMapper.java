package com.deskmedia.business.node.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.node.entity.Node;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface NodeMapper extends BaseMapper<Node> {


    /**
     * 根据终端编号、会议室和终端类型查询终端
     *
     * @param nodeNo
     * @param roomNo
     * @param types
     * @return com.deskmedia.core.node.entity.Node
     * @author yezhendong
     * @date 2019/9/18
     */
    Node findNodeByNodeNoAndRoomNoAndNodeTypes(@Param("nodeNo") String nodeNo, @Param("roomNo") String roomNo, @Param("types") List<Integer> types);
    Node findNodeByMeetingIdAndNodeTypes( @Param("meetingId") String meetingId, @Param("types") List<Integer> types);

    List<Node> findNodeByNode(@Param("nodeNo") String nodeNo);

    Integer findNodeMaxSort(String roomNo);

    Integer findCountNode();


    /**
     * 获取终端详细信息
     *
     * @param mac
     * @return com.deskmedia.core.node.entity.Node
     * @Author chenjiacheng
     * @Date 2019/8/2 15:55
     */
    Node findNodeDetailInfoByMac(String mac);

    /**
     * 根据id列表删除
     *
     * @param nodeIds
     * @return void
     * @author yezhendong
     * @date 2019/11/8
     */
    void deleteByNodeIds(@Param("nodeIds") List<String> nodeIds);

    /**
     * 获取未删除的智能设备根据mac
     *
     * @param nodeMac
     * @return
     */
    Node getByNotDelAndNodeMac(@Param("nodeMac") String nodeMac);

    /**
     * @param nodeType
     * @name:getRoomNodeByNodeType
     * @description: 通过设备类型获取设备信息
     * @author:huangjh
     * @date:2019/8/1 11:19
     * @return:
     */
    List<Node> getRoomNodeByNodeType(@Param("nodeType") Integer nodeType);

    /**
     * 更新设备状态根据mac地址
     *
     * @param nodeMac
     * @return
     */
    Integer updateStateByMac(@Param("nodeMac") String nodeMac, @Param("deviceStatus") Integer deviceStatus);


    /**
     * 获取设备id根据mac
     *
     * @param mac
     * @return
     * @author: zhangs
     * @date: 2019/11/25 16:24
     **/
    String getNodeIdByMac(@Param("mac") String mac);

    /**
     * 查询根据终端枚举类型数组与会议室编号查询终端集合数据
     *
     * @param nodeTypes
     * @return java.util.List<com.deskmedia.core.node.entity.Node>
     * @author yangaodi
     * @date 2021/12/10 9:39:58
     */
    IPage<Node> findNodePageListByTypeEnumsAndNotNodeIds(IPage<Node> page, @Param("nodeTypes") Integer[] nodeTypes, @Param("nodeIds") List<String> nodeIds, @Param("searchVal") String searchVal);


    /**
     * 获取指定会议室下的设备
     *
     * @param roomNo
     * @return java.util.List<com.deskmedia.core.node.entity.Node>
     * @author zhouxiong
     * @date 2022年12月12日10:53:16
     */
    IPage<Node> findNodeListByRoomNoAndType(IPage<Node> page, @Param("roomNo") String roomNo, @Param("nodeType") Integer nodeType);

    /**
     * 根据终端id获取终端信息
     *
     * @param nodeIds
     * @return java.util.List<com.deskmedia.core.node.entity.Node>
     * @author zhouxiong
     * @date 2022年12月12日10:55:07
     */
    List<Map<String, Object>> findNodeListByNodeIds(@Param("nodeIds") List<String> nodeIds, @Param("roomNo") String roomNo, @Param("groupBy") Boolean groupBy);

    /**
     * 清除终端指定身份卡ID
     *
     * @param cardIDs
     * @return
     */
    Integer updateNodeByBrEquCardID(@Param("cardIDs") List<String> cardIDs);

    /**
     * 修改指定终端的状态
     *
     * @param status
     * @return
     */
    Integer updateNodeStatusByNodeIDs(@Param("nodeIDs") List<String> nodeIDs, @Param("status") Integer status);

    IPage<Node> findNodePage(IPage<Node> page, @Param("sqlCondition") Map<String, Object> sqlCondition);

    List<Node> findByIds(@Param("nodeIds") List<String> nodeIds);
}
