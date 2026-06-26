package com.deskmedia.api;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.*;
import com.deskmedia.business.device.entity.EquipmentMonitoring;
import com.deskmedia.business.device.service.EquipmentMonitoringService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.enumer.*;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.user.entity.BorrowReturnCard;
import com.deskmedia.business.user.entity.BorrowReturnRegister;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.BorrowReturnCardService;
import com.deskmedia.business.user.service.BorrowReturnRegisterService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.config.SystemParamConfig;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * 借阅模块
 *
 * @Author yuan
 * @Date 2022-12-13
 */
@RestController
@RequestMapping("borrowReturn")
public class BorrowReturnApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(BorrowReturnApi.class);

    @Autowired
    private BorrowReturnCardService borrowReturnCardService;

    @Autowired
    private BorrowReturnRegisterService borrowReturnRegisterService;

    @Autowired
    private NodeService nodeService;

    @Autowired
    private UserService userService;

    @Autowired
    private EquipmentMonitoringService equipmentMonitoringService;


    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    //默认初始化数据
    public Map<String, Object> defaultData() {
        //默认对象
        Map<String, Object> map = new HashMap<>();
        //使用key进行状态判断
        map.put("key", 1);
        return map;
    }

    //默认返回数据
    public ResultBean defaultResult(Map<String, Object> map) {
        Object key = map.get("key");
        Object msg = map.get("msg");
        //如果执行成功
        if (key != null && Integer.valueOf(key.toString()) == 1) {
            return ok(map);
        } else {
            return new ResultBean(ConstKit.FAIL, (msg == null) ? ConstKit.FAIL_MSG : msg.toString(), null, null);
        }
    }

    /**
     * 查询借阅记录
     *
     * @param pageNo
     * @param pageSize
     * @param sort            pkid,status,borrowtime,returntime
     * @param rule            asc,desc
     * @param cardNo
     * @param startBorrowTime
     * @param endBorrowTime
     * @param registerStatus
     * @param lastRecord      最新一条借阅记录（即多次借还只显示最后一次）
     * @return
     */
    @PostMapping("afterborrow/list")
    public ResultBean list(Integer pageNo, Integer pageSize, String sort, String rule, String cardNo, String startBorrowTime, String endBorrowTime, Integer registerStatus, Boolean lastRecord, Boolean userInfo, Boolean nodeInfo, Integer dataType) {
        //查询条件添加
        Map<String, Object> params = new HashMap<>();
        if (StringUtils.isNotEmpty(sort)) {
            params.put("sort", sort);
        }
        if (StringUtils.isNotEmpty(rule)) {
            params.put("rule", rule);
        }
        //人员、设备卡号
        String equCardNo = null, userCardNo = null;
        // 卡号查询
        Map<String, String> card = borrowReturnCardService.cardTypeBackNo(cardNo);
        //是否是终端卡号
        if (card.get("nodeCard") != null) {
            equCardNo = card.get("nodeCard");
            params.put("equCardNo", card.get("nodeCard"));
        }
        //是否是人员卡号
        if (card.get("userCard") != null) {
            userCardNo = card.get("userCard");
            params.put("userCardNo", card.get("userCard"));
        }
        //如果两种卡都找不到卡号，那么就按照两种卡号查询，确保list为0
        if (StringUtils.isNotEmpty(cardNo) && card.get("nodeCard") == null && card.get("userCard") == null) {
            params.put("equCardNo", cardNo);
            params.put("userCardNo", cardNo);
        }
        params.put("registerStatus", registerStatus);
        IPage<BorrowReturnRegister> page;
        //查询借阅记录
        if (dataType == null || dataType == 1) {
            params.put("startBorrowTime", startBorrowTime);
            params.put("endBorrowTime", endBorrowTime);
            page = borrowReturnRegisterService.findBorrowReturnRegisterPage(pageNo, pageSize, params, lastRecord);
        } else {
            params.put("startFillTime", startBorrowTime);
            params.put("endFillTime", endBorrowTime);
            //查询双倍数据，不能只查最新一条，防止报错
            page = borrowReturnRegisterService.findBorrowReturnRegisterPageDouble(pageNo, pageSize, params);
        }
        //不查人员信息
        if (userInfo == null || !userInfo) {
            equCardNo = null;
        }
        if (nodeInfo == null || !nodeInfo) {
            userCardNo = null;
        }
        Map<String, Object> map = borrowReturnRegisterService.nodeAndUserInfo(equCardNo, userCardNo, true, true);
        map.put("list", page.getRecords());
        map.put("total", page.getTotal());
        return ok(map);
    }

    /**
     * 查询指定卡片人员信息
     *
     * @param cardNo       卡号
     * @param moreNodeInfo 更多设备信息
     * @param moreUserInfo 更多人员信息
     */
    @PostMapping("beforeborrow/userInfo")
    public ResultBean userInfo(String cardNo, Boolean moreNodeInfo, Boolean moreUserInfo) {
        //自动判断卡类型
        Map<String, String> card = borrowReturnCardService.cardTypeBackNo(cardNo);
        Map<String, Object> map = defaultData();
        if (card.get("userCard") != null) {
            String userCardNo = card.get("userCard");
            Map<String, Object> map2 = borrowReturnRegisterService.nodeAndUserInfo(null, userCardNo, moreNodeInfo, moreUserInfo);
            //获取返回对象
            Object uc = map2.get("userCard");
            if (uc != null) {
                map.put("userCard", uc);
                map.put("key", 1);
                map.put("msg", "ok");
            } else {
                map.put("key", -1);
                map.put("msg", "卡号未绑定账号！");
            }
            return defaultResult(map);
        } else {
            map.put("key", -1);
            map.put("msg", "卡片无绑定账号！");
            return defaultResult(map);
        }
    }

    /**
     * 查询指定卡片信息
     *
     * @param equCardNo    设备卡号
     * @param userCardNo   人员卡号
     * @param moreNodeInfo 更多设备信息
     * @param moreUserInfo 更多人员信息
     */
    @PostMapping("beforeborrow/cardeInfo")
    public ResultBean cardeInfo(String equCardNo, String userCardNo, Boolean moreNodeInfo, Boolean moreUserInfo) {
        //自动判断卡类型
        Map<String, String> card1 = borrowReturnCardService.cardTypeBackNo(equCardNo);
        Map<String, String> card2 = borrowReturnCardService.cardTypeBackNo(userCardNo);
        //传递值
        equCardNo = (card1.get("nodeCard") == null) ? card2.get("nodeCard") : card1.get("nodeCard");
        userCardNo = (card1.get("userCard") == null) ? card2.get("userCard") : card1.get("userCard");
        Map<String, Object> map = borrowReturnRegisterService.nodeAndUserInfo(equCardNo, userCardNo, moreNodeInfo, moreUserInfo);
        return defaultResult(map);
    }

    /**
     * 设备绑定卡片
     *
     * @param nodeID    终端id
     * @param equCardNo 设备卡号
     */
    @PostMapping("beforeborrow/equBindCard")
    public ResultBean equBindCard(String nodeID, String equCardNo) {
        Map<String, Object> map = defaultData();
        if (StringUtils.isEmpty(equCardNo) || nodeID == null) {
            map.put("key", -1);
            map.put("msg", "卡号与设备编号不能为空！");
            return defaultResult(map);
        }
        //查询接入系统的终端
        Node node = nodeService.getById(nodeID);
        if (node != null) {
            //根据卡号查询是否已经录入
            Map<String, Object> mapquery = new HashMap<>();
            mapquery.put("no", equCardNo);
            List<BorrowReturnCard> brclist = borrowReturnCardService.selectNodeCardByParams(mapquery);
            String cardID = null;
            //原卡是否存在
            if (brclist != null) {
                //使用该卡，状态默认改为正常
                BorrowReturnCard brc = brclist.get(0);
                brc.setStatus(BorrowReturnCardStatusEnum.normal.getValue());
                brc.setType(BorrowReturnCardTypeEnum.equipment.getValue());
                borrowReturnCardService.updateById(brc);
                cardID = brc.getPkid();
            } else {
                //新建绑定关系(建卡与绑定)
                BorrowReturnCard newCard = new BorrowReturnCard();
                newCard.setNo(equCardNo);
                newCard.setType(BorrowReturnCardTypeEnum.equipment.getValue());
                newCard.setStatus(BorrowReturnCardStatusEnum.normal.getValue());
                newCard.setUpdateTime(new Date());
                borrowReturnCardService.save(newCard);
                cardID = newCard.getPkid();
            }
            List<String> cardIDs = new ArrayList<>();
            cardIDs.add(cardID);
            //解除原卡绑定关系
            nodeService.updateNodeByBrEquCardID(cardIDs);
            //新建绑定关系(建卡与绑定)
            nodeService.updateById(new Node(node.getPkid(), cardID));
        } else {
            map.put("key", -1);
            map.put("msg", "终端未授权！");
        }
        return defaultResult(map);
    }

    /**
     * 人员绑定卡片
     *
     * @param userID     人员id
     * @param userCode   人员账号
     * @param userCardNo 人员卡号
     */
    @PostMapping("beforeborrow/userBindCard")
    public ResultBean userBindCard(String userID, String userCode, String userCardNo) {
        Map<String, Object> map = defaultData();
        if (StringUtils.isEmpty(userCardNo) || (userID == null && StringUtils.isEmpty(userCode))) {
            map.put("key", -1);
            map.put("msg", "卡号与人员编号不能为空！");
            return defaultResult(map);
        }
        User user = null;
        //根据人员id或人员账号查询
        if (userID != null) {
            user = userService.getById(userID);
        } else if (StringUtils.isNotEmpty(userCode)) {
            user = userService.findOneByUserCode(userCode);
        }
        if (user != null) {
            //根据卡号查询是否已经录入
            Map<String, Object> mapquery = new HashMap<>();
            mapquery.put("no", userCardNo);
            List<BorrowReturnCard> brulist = borrowReturnCardService.selectUserCardByParams(mapquery);
            String cardID = null;
            //原卡是否存在
            if (brulist != null) {
                //使用该卡，状态默认改为正常
                BorrowReturnCard bru = brulist.get(0);
                bru.setStatus(BorrowReturnCardStatusEnum.normal.getValue());
                bru.setType(BorrowReturnCardTypeEnum.user.getValue());
                borrowReturnCardService.updateById(bru);
                cardID = bru.getPkid();
            } else {
                //新建绑定关系(建卡与绑定)
                BorrowReturnCard newCard = new BorrowReturnCard();
                newCard.setNo(userCardNo);
                newCard.setType(BorrowReturnCardTypeEnum.user.getValue());
                newCard.setStatus(BorrowReturnCardStatusEnum.normal.getValue());
                newCard.setUpdateTime(new Date());
                borrowReturnCardService.save(newCard);
                cardID = newCard.getPkid();
            }
            List<String> cardIDs = new ArrayList<>();
            cardIDs.add(cardID);
            //解除原卡绑定关系
            userService.updateNodeByBrUserCardID(cardIDs);
            //新建绑定关系(建卡与绑定)


            userService.updateById(new User(user.getPkid(), cardID));
        } else {
            map.put("key", -1);
            map.put("msg", "人员不存在，请联系管理员！");
        }
        return defaultResult(map);
    }

    /**
     * 查询终端信息
     *
     * @param nodeID   终端id
     * @param moreInfo 更多信息
     */
    @PostMapping("beforeborrow/aboutNode")
    public ResultBean aboutNode(String nodeID, Boolean moreInfo) {
        Map<String, Object> map = defaultData();
        if (nodeID == null) {
            map.put("key", -1);
            map.put("msg", "设备编号不能为空！");
            return defaultResult(map);
        }
        //获取客户端版本信息
        SystemParamConfig.FileVersionConfig androidAppVersion = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ANDROID_APP_VERSION), SystemParamConfig.FileVersionConfig.class);
        map.put("version_client", androidAppVersion.getVersion());
        //获取页面版本信息
        SystemParamConfig.FileVersionConfig offlineNodePageVersion = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.OFFLINE_NODE_PAGE_VERSION), SystemParamConfig.FileVersionConfig.class);
        map.put("version_page", offlineNodePageVersion.getVersion());
        //查询接入系统的终端
        Node node = nodeService.getById(nodeID);
        map.put("node", node);
        if (node != null && moreInfo != null && moreInfo) {
            //终端是否绑定了卡片
            if (BaseEntity.validPrimaryKey(node.getBorrowReturnCardId())) {
                //查询卡片
                BorrowReturnCard card = borrowReturnCardService.getById(node.getBorrowReturnCardId());
                map.put("card", card);
            } else {
                map.put("card", null);
            }
            //查询终端信息
//            EquipmentMonitoring equ = new EquipmentMonitoring();
//            equ.setNodeId(node.getPkid());
            List<EquipmentMonitoring> equlist = equipmentMonitoringService.list(new LambdaQueryWrapperX<EquipmentMonitoring>()
                    .eq(EquipmentMonitoring::getNodeId, node.getPkid()));
            map.put("equ", equlist);
        }
        return defaultResult(map);
    }

    /**
     * 根据卡号借阅平板
     *
     * @param equCardNo  设备卡号
     * @param userCardNo 人员卡号
     */
    @PostMapping("inborrow/borrow")
    public ResultBean borrow(String equCardNo, String userCardNo) throws Exception {
        //自动判断卡类型
        Map<String, String> card1 = borrowReturnCardService.cardTypeBackNo(equCardNo);
        Map<String, String> card2 = borrowReturnCardService.cardTypeBackNo(userCardNo);
        //传递值
        equCardNo = (card1.get("nodeCard") == null) ? card2.get("nodeCard") : card1.get("nodeCard");
        userCardNo = (card1.get("userCard") == null) ? card2.get("userCard") : card1.get("userCard");
        //开始根据卡号借阅
        return defaultResult(borrowReturnRegisterService.inborrowByCardNo(equCardNo, userCardNo));
    }

    /**
     * 根据终端归还平板
     *
     * @param nodeIDs    多个终端id
     * @param nodeStatus 终端状态（可不填）
     */
    @PostMapping("inborrow/return")
    public ResultBean returnNode(String nodeIDs, Integer nodeStatus) {
        //开始终端归还平板
        return defaultResult(borrowReturnRegisterService.updateReturnNodeByNodeIDs(nodeIDs, nodeStatus));
    }
}
