package com.deskmedia.business.user.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.device.entity.EquipmentMonitoring;
import com.deskmedia.business.device.service.EquipmentMonitoringService;
import com.deskmedia.business.mqtt.entity.IMqttABSituationNode;
import com.deskmedia.business.mqtt.entity.IMqttUserGroupRel;
import com.deskmedia.business.mqtt.service.IMqttABSituationNodeService;
import com.deskmedia.business.mqtt.service.IMqttUserGroupRelService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.mapper.NodeMapper;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.user.entity.BorrowReturnCard;
import com.deskmedia.business.user.entity.BorrowReturnRegister;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.mapper.BorrowReturnRegisterMapper;
import com.deskmedia.business.user.mapper.UserMapper;
import com.deskmedia.business.user.service.BorrowReturnCardService;
import com.deskmedia.business.user.service.BorrowReturnRegisterService;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.utils.StringTools;


import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 借还登记表的Service业务层
 * @Author yuan
 * @Date 2022-12-13
 */
@Service
public class BorrowReturnRegisterServiceImpl extends BaseServiceImpl<BorrowReturnRegisterMapper, BorrowReturnRegister> implements BorrowReturnRegisterService {

    private static final Logger logger = LoggerFactory.getLogger(BorrowReturnRegisterServiceImpl.class);

    @Autowired
    private BorrowReturnRegisterMapper borrowReturnRegisterMapper;

    @Autowired
    private BorrowReturnCardService borrowReturnCardService;

    @Autowired
    private NodeMapper nodeMapper;
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private EquipmentMonitoringService equipmentMonitoringService;

    @Autowired
    private IMqttABSituationNodeService imqttABSituationNodeService;
    @Autowired
    private IMqttUserGroupRelService imqttUserGroupRelService;

    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Override
    public IPage<BorrowReturnRegister> findPage(IPage<BorrowReturnRegister> page, Map<String, Object> params) {
        String sort = params.get("sort") == null ? null : params.get("sort").toString();
        String rule = params.get("rule") == null ? null : params.get("rule").toString();
        if (StringUtils.isNotEmpty(sort)) {
            params.put("sort", "pkid");
            if (sort.equals("status") || sort.equals("borrowTime") || sort.equals("returnTime")) {
                params.put("sort", sort);
            }
        }
        if (StringUtils.isNotEmpty(rule)) {
            params.put("rule", "desc");
            if (rule.equals("asc") || rule.equals("ASC")) {
                params.put("rule", "asc");
            }
        }
        return borrowReturnRegisterMapper.findPage(page, params);
    }

    @Override
    public IPage<BorrowReturnRegister> findBorrowReturnRegisterPage(Integer pageNo, Integer pageSize, Map<String, Object> params, Boolean lastRecord) {
        //是否只查最新一条记录
        if (lastRecord != null && lastRecord) {
            //查询最大的记录
            params.put("sqlMax", 1);
        } else {
            //不查询最大的记录
            params.put("sqlMax", -1);
        }
        IPage<BorrowReturnRegister> page = new Page<>(1, -1);
        //返回对象
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return findPage(page, params);
    }

    @Override
    public IPage<BorrowReturnRegister> findBorrowReturnRegisterPageDouble(Integer pageNo, Integer pageSize, Map<String, Object> params) {
        IPage<BorrowReturnRegister> page = new Page<>(1, -1);
        //返回对象
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return borrowReturnRegisterMapper.findPageDouble(page, params);
    }

    @Override
    public List<BorrowReturnRegister> selectRecordByParams(Map<String, Object> params) {
        return borrowReturnRegisterMapper.selectRecordByParams(params);
    }

    @Override
    public Map<String, Object> nodeAndUserInfo(String cno, String uno, Boolean moreNodeInfo, Boolean moreUserInfo) {
        List<BorrowReturnCard> brclist = null;
        //默认对象
        Map<String, Object> map = new HashMap<>();
        //使用key进行状态判断
        map.put("key", 1);
        //根据编号查询卡片
        Map<String, Object> mapquery = new HashMap<>();
        //查询设备卡号
        if (StringUtils.isNotEmpty(cno)) {
            mapquery.put("no", cno);
            brclist = borrowReturnCardService.selectNodeCardByParams(mapquery);
            if (brclist != null) {
                BorrowReturnCard nc = brclist.get(0);
                map.put("equCard", nc);
                //查询设备更多信息
                if (nc.getNode() != null && nc.getNode().getPkid() != null && moreNodeInfo != null && moreNodeInfo) {
                    map.put("last", borrowReturnRegisterMapper.selectLastRecordByNodeID(nc.getNode().getPkid()));
                    //查询终端信息
//                    EquipmentMonitoring equ = new EquipmentMonitoring();
//                    equ.setNodeId(nc.getNode().getPkid());
                    List<EquipmentMonitoring> equlist = equipmentMonitoringService.list(new LambdaQueryWrapperX<EquipmentMonitoring>()
                            .eq(EquipmentMonitoring::getNodeId, nc.getNode().getPkid()));
                    map.put("equ", equlist);
                } else {
                    map.put("last", null);
                    map.put("equ", null);
                }
            } else {
                map.put("equCard", null);
                map.put("last", null);
                map.put("equ", null);
            }
        }
        //查询人员卡号
        if (StringUtils.isNotEmpty(uno)) {
            mapquery.put("no", uno);
            brclist = borrowReturnCardService.selectUserCardByParams(mapquery);
            if (brclist != null) {
                BorrowReturnCard uc = brclist.get(0);
                map.put("userCard", uc);
                //查询人员更多信息
                if (uc.getUser() != null && uc.getUser().getPkid() != null && moreUserInfo != null && moreUserInfo) {
                    //查询未归还记录
                    /*mapquery = new HashMap<>();
                    mapquery.put("userID",uc.getUser().getPkid());
                    mapquery.put("status", BorrowReturnRegisterStatusEnum.inborrow.getValue());
                    List<BorrowReturnRegister> record = selectRecordByParams(mapquery);*/
                    Integer count = borrowReturnRegisterMapper.countBorrowReturnRegisterByStatusAndUserID(BorrowReturnRegisterStatusEnum.inborrow.getValue(), uc.getUser().getPkid());
                    map.put("borrow", count);
                } else {
                    map.put("borrow", null);
                }
            } else {
                map.put("userCard", null);
                map.put("borrow", null);
            }
        }
        return map;
    }

    @Override
    public Map<String, Object> inborrowByCardNo(String cno, String uno) throws Exception {
        //参数为空
        if (StringUtils.isEmpty(cno) || StringUtils.isEmpty(uno)) {
            Map<String, Object> map = new HashMap<>();
            map.put("key", -1);
            map.put("msg", "设备卡号与人员卡号不能为空！");
            return map;
        }
        //查询卡号
        Map<String, Object> mapquery = new HashMap<>();
        mapquery.put("no", cno);
        //设备卡
        List<BorrowReturnCard> brcelist = borrowReturnCardService.selectNodeCardByParams(mapquery);
        //查询卡号
        mapquery.put("no", uno);
        //人员卡
        List<BorrowReturnCard> brculist = borrowReturnCardService.selectUserCardByParams(mapquery);
        Map<String, Object> map = checkCard(brcelist, brculist, cno, uno);
        //如果执行成功
        if (Integer.valueOf(map.get("key").toString()) != 1) {
            return map;
        }
        BorrowReturnCard brce = brcelist.get(0);
        BorrowReturnCard brcu = brculist.get(0);
        Node nodeCard = brce.getNode();
        User userCard = brcu.getUser();
        //领用
        return borrow(nodeCard, userCard, null);
    }

    @Override
    public ResultBean inborrowById(String nodeId, String userId, String tempNameInput) throws Exception {
        Node node = nodeMapper.selectById(nodeId);
        User user = userMapper.selectById(userId);
        ResultBean res = new ResultBean();
        if (node != null && user != null) {
            //领用
            Map<String, Object> map = borrow(node, user, tempNameInput);
            if (map.get("key") != null && map.get("key").toString().equals("1")) {
                return res.fail().setMsg(map.get("msg") == null ? ConstKit.FAIL_MSG : map.get("msg").toString());
            } else {
                return res.ok();
            }
        } else {
            return res.setCode(ConstKit.FAIL).setMsg("设备或人员为空！");
        }
    }

    @Override
    public ResultBean inborrowByUserNodes(String userId, String nodeIds) throws Exception {
        int count = 0;
        String[] nodeArr = nodeIds.split(",");
        for (int i = 0; i < nodeArr.length; i++) {
            ResultBean res = inborrowById(nodeArr[i], userId, null);
            if (res.getCode() == ResultBean.FAIL) {
                count++;
            }
        }
        return new ResultBean(count);
    }

    @Override
    public Map<String, Object> updateReturnNodeByNodeIDs(String nodeIDs, Integer nodeStatus) {
        Map<String, Object> map = new HashMap<>();
        if (StringUtils.isEmpty(nodeIDs)) {
            map.put("key", -1);
            map.put("num", 0);
            map.put("msg", "参数为空");
            return map;
        }
        String[] splitNode = nodeIDs.split(",");
        String[] nodes = new String[splitNode.length];
        //必须所有值都是数字，防止注入
        System.arraycopy(splitNode, 0, nodes, 0, splitNode.length);
        //终端状态需要改变
        if (nodeStatus != null) {
            nodeMapper.updateNodeStatusByNodeIDs(Arrays.asList(nodes), nodeStatus);
        }
        //归还
        Integer num = borrowReturnRegisterMapper.updateReturnNodeByNodeIDs(Arrays.asList(nodes));
        //归还后需要清除场景与人员分组下的绑定关系
        //查询场景终端
        List<IMqttABSituationNode> situationNodeList = imqttABSituationNodeService.findRelBySituationsAndNodes(null, new ArrayList<String>(Arrays.asList(nodes)));
        if (CollectionUtil.isNotEmpty(situationNodeList)) {
            List<String> delIds = situationNodeList.stream().map(IMqttABSituationNode::getPkid).collect(Collectors.toList());
            imqttABSituationNodeService.removeByIds(delIds);
        }
        //查询终端人员分组
        List<IMqttUserGroupRel> userGroupList = imqttUserGroupRelService.findRelByGroupAndNodes(null, new ArrayList<String>(Arrays.asList(nodes)));
        if (CollectionUtil.isNotEmpty(userGroupList)) {
            List<String> delIds = userGroupList.stream().map(IMqttUserGroupRel::getPkid).collect(Collectors.toList());
            imqttUserGroupRelService.removeByIds(delIds);
        }
        map.put("key", 1);
        map.put("num", num);
        map.put("msg", "归还成功");
        return map;
    }

    @Override
    public List<BorrowReturnRegister> selectRecordsByTempName(Integer status, String tempName, Boolean isLike) {
        return borrowReturnRegisterMapper.selectRecordsByTempNameOrNodes(status, tempName, isLike, null);
    }

    @Override
    public List<BorrowReturnRegister> selectRecordsByNodes(Integer status, List<String> nodeIds) {
        return borrowReturnRegisterMapper.selectRecordsByTempNameOrNodes(status, null, null, nodeIds);
    }

    @Override
    public void updateBorrowReturnRegister(BorrowReturnRegister brr) {
        if (brr != null) {
            updateById(brr);
        }
    }

    /**
     * 检查卡是否可以使用，卡片绑定对象是否可以使用，绑定关系是否存在且唯一
     *
     * @param brcelist
     * @param brculist
     * @param cno
     * @param uno
     * @return
     */
    public Map<String, Object> checkCard(List<BorrowReturnCard> brcelist, List<BorrowReturnCard> brculist, String cno, String uno) {
        int key = 1;
        String msg = "ok";
        if (brcelist == null || brcelist.size() > 1) {
            key = -1;
            msg = "设备卡号绑定信息有误！";
            logger.info("卡号：{} 未录入系统，或绑定多个设备", cno);
        }
        if (brculist == null || brculist.size() > 1) {
            key = -1;
            msg = "人员卡号绑定信息有误！";
            logger.info("卡号：{} 未录入系统，或绑定多个人员", uno);
        }
        BorrowReturnCard brce = brcelist.get(0);
        BorrowReturnCard brcu = brculist.get(0);
        Node nodeCard = brce.getNode();
        User userCard = brcu.getUser();
        if (nodeCard == null || userCard == null || BaseEntity.invalidPrimaryKey(nodeCard.getPkid()) || BaseEntity.invalidPrimaryKey(userCard.getPkid())) {
            key = -1;
            msg = "请先将卡片绑定指定人员或设备！";
            logger.info("卡号：设备卡:{}，人员卡:{} 未绑定人员或设备", cno, uno);
        }
        if (!nodeCard.getNodeStatus().equals(NodeStatus.notStarted.getValue()) && !nodeCard.getNodeStatus().equals(NodeStatus.progress.getValue())) {
            key = -1;
            msg = "设备：" + NodeStatus.getStatusStr(nodeCard.getNodeStatus());
        }
        if (!userCard.getUserStatus().equals(UserStatus.normal.getValue())) {
            key = -1;
            msg = "人员：" + UserStatus.getStatusStr(userCard.getUserStatus());
        }
        if (!brce.getType().equals(BorrowReturnCardTypeEnum.equipment.getValue()) || !brcu.getType().equals(BorrowReturnCardTypeEnum.user.getValue())) {
            key = -1;
            msg = "卡片类型错误！";
            logger.info("卡号：设备卡:{}，人员卡:{} 设备卡字段传了人员卡或者人员卡字段传了设备卡", cno, uno);
        }
        if (!brce.getStatus().equals(BorrowReturnCardStatusEnum.normal.getValue()) || !brcu.getStatus().equals(BorrowReturnCardStatusEnum.normal.getValue())) {
            key = -1;
            msg = "设备卡或人员卡无法使用！";
        }
        //默认对象
        Map<String, Object> map = new HashMap<>();
        map.put("key", key);
        map.put("msg", msg);
        brce = null;
        brcu = null;
        nodeCard = null;
        userCard = null;
        return map;
    }

    /**
     * 人员领用终端方法
     *
     * @param node 终端
     * @param user 人员
     * @return
     */
    public Map<String, Object> borrow(Node node, User user, String tempNameInput) throws Exception {
        Map<String, Object> map = new HashMap<>();
        map.put("key", 1);
        map.put("msg", "ok");
        //查询设备未归还记录
        List<BorrowReturnRegister> recordNode = selectRecordByParams(new HashMap<String, Object>() {{
            put("status", BorrowReturnRegisterStatusEnum.inborrow.getValue());
            put("nodeID", node.getPkid());
        }});
        //没有未归还记录，则可以直接领用,否则需要先归还
        if (CollectionUtil.isNotEmpty(recordNode)) {
            //如果是同一个人借同一个设备
            if (recordNode.get(0).getUser().getPkid().equals(user.getPkid())) {
                map.put("key", -1);
                map.put("msg", "请勿重复借用");
                return map;
            }
            //归还
            updateReturnNodeByNodeIDs(String.valueOf(node.getPkid()), null);
        }
        //保存领用记录
        Date date = new Date();
        BorrowReturnRegister brr = new BorrowReturnRegister();
        brr.setBorrowTime(date);
        brr.setStatus(BorrowReturnRegisterStatusEnum.inborrow.getValue());
        brr.setNodeId(node.getPkid());
        brr.setUserId(user.getPkid());
        String userName = user.getUserName();
        if (StringUtils.isEmpty(tempNameInput)) {
            //查询人员未归还设备记录
            List<BorrowReturnRegister> recordUser = selectRecordsByTempName(BorrowReturnRegisterStatusEnum.inborrow.getValue(), userName, true);
            //人员有该昵称的未归还记录
            if (CollectionUtil.isNotEmpty(recordUser)) {
                int num = 0;
                for (BorrowReturnRegister tempList : recordUser) {
                    String tempName = tempList.getTempName();
                    //名称相同，意味着是第0个
                    if (tempName.equals(userName)) {
                        tempName += "-0";
                    }
                    tempName = tempName.replace(userName + "-", "");
                    if (StringUtils.isNumeric(tempName) && Integer.valueOf(tempName) > num) {
                        num = Integer.valueOf(tempName);
                    }
                }
                brr.setTempName(userName + "-" + (num + 1));
            } else {
                brr.setTempName(userName);
            }
        } else {
            List<BorrowReturnRegister> tempNameList = selectRecordsByTempName(BorrowReturnRegisterStatusEnum.inborrow.getValue(), tempNameInput, false);
            if (CollectionUtil.isNotEmpty(tempNameList)) {
                throw new Exception("人员昵称：【" + tempNameInput + "】已存在，无法领用！");
            }
            brr.setTempName(tempNameInput);
        }
        save(brr);
        return map;
    }

    @Override
    public void deleteBorrowList(List<String> nodeIds) {
        borrowReturnRegisterMapper.deleteBorrowList(nodeIds);
    }

    @Override
    public List<BorrowReturnRegister> dealWithWhiteBorrowNode(Boolean search, String nodeIds) {
        // 获取别名白名单
        String whites = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.KLK_WHITE_BORROW_NODE);

        //search为是否是查询
        if (search != null && search) {
            if (StringUtils.isNotEmpty(whites)) {
                //查一下名称
                return findInBorrowByNodeIdList(StringTools.convertString2List(whites));
            } else {
                return new ArrayList<>();
            }
        }
        if (StringUtils.isNotEmpty(nodeIds)) {
            List<Integer> nodeIdList = StringTools.convertString2List(nodeIds);
            if (StringUtils.isNotEmpty(whites)) {
                nodeIdList.addAll(StringTools.convertString2List(whites));
            }
            //修改或保存
            List<BorrowReturnRegister> inBorrow = findInBorrowByNodeIdList(nodeIdList);
            nodeIds = inBorrow.stream().map(BorrowReturnRegister::getNodeId).distinct().collect(Collectors.joining(","));
            ParamConfigSystem klkWhiteBorrowNode = Optional.ofNullable(paramConfigSystemService.findOne(SystemParamConfig.KLK_WHITE_BORROW_NODE.name())).orElseGet(ParamConfigSystem::new);
            klkWhiteBorrowNode.setConfigName(SystemParamConfig.KLK_WHITE_BORROW_NODE.getName());
            klkWhiteBorrowNode.setConfigNo(SystemParamConfig.KLK_WHITE_BORROW_NODE.name());
            klkWhiteBorrowNode.setConfigValue(nodeIds);
            return inBorrow;
        } else {
            //查一下名称
            return findInBorrowByNodeIdList(StringTools.convertString2List(whites));
        }
    }

    @Override
    public List<BorrowReturnRegister> removeWhiteBorrowNode(String nodeIds) {
        // 获取别名白名单
        String whites = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.KLK_WHITE_BORROW_NODE);

        if (StringUtils.isEmpty(whites)) {
            return dealWithWhiteBorrowNode(true, null);
        } else {
            List<Integer> nodeIdList = StringTools.convertString2List(whites);
            if (StringUtils.isNotEmpty(nodeIds)) {
                nodeIdList.removeAll(StringTools.convertString2List(nodeIds));
            }
            //修改或保存
            List<BorrowReturnRegister> inBorrow = findInBorrowByNodeIdList(nodeIdList);

            ParamConfigSystem klkWhiteBorrowNode = Optional.ofNullable(paramConfigSystemService.findOne(SystemParamConfig.KLK_WHITE_BORROW_NODE.name())).orElseGet(ParamConfigSystem::new);
            klkWhiteBorrowNode.setConfigName(SystemParamConfig.KLK_WHITE_BORROW_NODE.getName());
            klkWhiteBorrowNode.setConfigNo(SystemParamConfig.KLK_WHITE_BORROW_NODE.name());
            klkWhiteBorrowNode.setConfigValue(inBorrow.stream().map(BorrowReturnRegister::getNodeId).distinct().collect(Collectors.joining(",")));

            return inBorrow;
        }
    }

    //根据终端查询借出记录
    public List<BorrowReturnRegister> findInBorrowByNodeIdList(List<Integer> nodeIdList) {
        //查一下名称
        Map<String, Object> params = new HashMap<>();
        params.put("nodeIds", CollectionUtil.isEmpty(nodeIdList) ? new ArrayList<Integer>() {{
            add(0);
        }} : nodeIdList);
        params.put("registerStatus", BorrowReturnRegisterStatusEnum.inborrow.getValue());
        IPage<BorrowReturnRegister> page = new Page<>(1, -1);
        return borrowReturnRegisterMapper.findPage(page, params).getRecords();
    }
}
