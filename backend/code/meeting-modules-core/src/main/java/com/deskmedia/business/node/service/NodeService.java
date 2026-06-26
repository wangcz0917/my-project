package com.deskmedia.business.node.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.dto.NodeDataClassDTO;
import com.deskmedia.dto.NodeSaveDTO;


import java.util.List;
import java.util.Map;
import java.util.Set;

public interface NodeService extends BaseService<Node> {


    /**
     * description 所有会议室接入终端
     *
     * @param nodeMac
     * @param nodeIP
     * @param nodeType
     * @return
     * @author ldx
     * @date 2019/5/16 15:37
     */
    Node insertNodeApply(String nodeMac, String nodeIP, Integer nodeType, Integer nodeSystemType);

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存终端布局数据
     *
     * @param nodeLayoutList
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/10/12 14:59
     */
    void saveNodeLayout(List<NodeDataClassDTO> nodeLayoutList, String roomNo);


    Node saveNode(NodeSaveDTO nodeSaveDTO);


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
    Node findNodeByNodeNoAndRoomNoAndNodeTypes(String nodeNo, String roomNo, List<Integer> types);

    Node findNodeByMeetingIdAndNodeTypes(String meetingId, List<Integer> types);
    List<Node> findNodeByNode(String nodeNo);

    Integer findNodeMaxSort(String roomNo);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取终端数量
     *
     * @Author:chenjiacheng
     * @Date:2019/4/1 13:24
     */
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


    List<Node> selectByRoomBoardroomId(String roomNo);

    /**
     * 获取设备id根据mac
     *
     * @param mac
     * @return
     * @author: zhangs
     * @date: 2019/11/25 16:23
     **/
    String getNodeIdByMac(String mac);

    /**
     * 根据终端类型查询不包含此终端ID的终端数据并分页
     *
     * @param pageSize
     * @param pageNum
     * @param nodeTypes
     * @param nodeIds
     * @param searchVal
     * @return java.util.List<com.deskmedia.core.node.entity.Node>
     * @author yangaodi
     * @date 2021/12/10 9:38:01
     */
    IPage<Node> findNodePageListByTypeEnumsAndNotNodeIds(Integer pageSize, Integer pageNum, Integer[] nodeTypes, List<String> nodeIds, String searchVal);

    /**
     * 获取当前会议室下的WiFi桌牌
     *
     * @param roomNo
     * @return java.util.List<com.deskmedia.core.node.entity.Node>
     * @author yangaodi
     * @date 2022/4/24 16:40:55
     */
    List<Node> selectAllWiFiTablePlate(String roomNo);

    /**
     * 获取指定会议室下的设备
     *
     * @param roomNo
     * @return java.util.List<com.deskmedia.core.node.entity.Node>
     * @author zhouxiong
     * @date 2022年12月12日10:55:07
     */
    IPage<Node> findNodeListByRoomNoAndType(Integer pageNo, Integer pageSize, String roomNo, Integer nodeType);

    /**
     * 根据终端id获取终端信息
     *
     * @param nodeIds
     * @return java.util.List<com.deskmedia.core.node.entity.Node>
     * @author zhouxiong
     * @date 2022年12月12日10:55:07
     */
    List<Map<String, Object>> findNodeListByNodeIds(List<String> nodeIds, String roomNo, Boolean groupBy);

    /**
     * 根据id列表删除
     *
     * @param nodeIds
     * @author zhouxiong
     * @date 2022年12月14日13:33:15
     */
    void deleteByNodeIds(Set<String> nodeIds);

    /**
     * 清除终端指定身份卡ID
     *
     * @param cardIDs
     */
    void updateNodeByBrEquCardID(List<String> cardIDs);

    public IPage<Node> findListParams(IPage<Node> page, Map<String, Object> param);


    List<Node> findByIds(List<String> nodeIds);

}
