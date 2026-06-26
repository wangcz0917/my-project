package com.deskmedia.api.borrowReturn;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.user.entity.BorrowReturnCard;
import com.deskmedia.business.user.entity.BorrowReturnRegister;
import com.deskmedia.enumer.BorrowReturnRegisterStatusEnum;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.user.service.BorrowReturnCardService;
import com.deskmedia.business.user.service.BorrowReturnRegisterService;
import com.deskmedia.business.user.service.UserService;

import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/borrowReturn")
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
    private RoomNodeRelService roomNodeRelService;

    @ApiOperation("获取所有借阅记录")
    @PostMapping("/list")
    public ResultBean registerList(@RequestBody JSONObject params) {
        // 分页页号
        int pageNo = params.getIntValue("pageNo");
        // 一页显示多少数据
        int pageSize = params.getIntValue("pageSize");
        // 从时间条件
        String openTime = params.getString("openTime");
        // 到时间条件
        String endTime = params.getString("endTime");
        // 会议模糊查询条件
        String userName = params.getString("userName");
        // 借阅状态
        Integer status = params.getInteger("status");
        // 最新一条借阅记录（即多次借还只显示最后一次）
        Boolean lastRecord = params.getBoolean("lastRecord");
        // 终端编号
        String nodeNo = params.getString("nodeNo");
        // 卡号
        String cardNo = params.getString("cardNo");
        Map<String, String> card = borrowReturnCardService.cardTypeBackNo(cardNo);
        // 参数对象
        Map<String, Object> searchData = new HashMap<>();
        // 放入会议模糊查询条件
        searchData.put("userName", userName);
        // 放入从时间条件
        searchData.put("startBorrowTime", openTime);
        // 放入到时间条件
        searchData.put("endBorrowTime", endTime);
        // 状态
        searchData.put("registerStatus",status);
        // 终端编号
        searchData.put("nodeNo", nodeNo);
        //人员Id
        searchData.put("userId",params.getString("userId"));
        //是否是终端卡号
        if(card.get("nodeCard") != null){
            searchData.put("equCardNo",card.get("nodeCard"));
        }
        //是否是人员卡号
        if(card.get("userCard") != null){
            searchData.put("userCardNo",card.get("userCard"));
        }
        //如果两种卡都找不到卡号，那么就按照两种卡号查询，确保list为0
        if(StringUtils.isNotEmpty(cardNo) && card.get("nodeCard") == null && card.get("userCard") == null){
            searchData.put("equCardNo",cardNo);
            searchData.put("userCardNo",cardNo);
        }
        // 分页条件查询
        IPage<BorrowReturnRegister> registerIPage = borrowReturnRegisterService.findBorrowReturnRegisterPage(pageNo,pageSize,searchData,lastRecord);
        // 返回数据
        return new ResultBean(registerIPage);
    }
    /**
     * 根据终端归还平板
     */
    @PostMapping("inborrow/return")
    public ResultBean returnNode(@RequestBody JSONObject params){
        //归还终端id
        String nodeIDs = params.getString("nodeIDs");
        //终端归还状态
        Integer nodeStatus = params.getInteger("nodeStatus");
        // 返回数据
        return new ResultBean(borrowReturnRegisterService.updateReturnNodeByNodeIDs(nodeIDs,nodeStatus));
    }

    @ApiOperation("获取所有卡片记录")
    @PostMapping("/cardList")
    public ResultBean cardList(@RequestBody JSONObject params) {
        // 分页页号
        int pageNo = params.getIntValue("pageNo");
        // 一页显示多少数据
        int pageSize = params.getIntValue("pageSize");
        // 从时间条件
        String openTime = params.getString("openTime");
        // 到时间条件
        String endTime = params.getString("endTime");
        // 会议模糊查询条件
        String userName = params.getString("userName");
        // 借阅状态
        Integer status = params.getInteger("status");
        // 卡片类型
        Integer type = params.getInteger("type");
        // 终端mac
        String mac = params.getString("mac");
        // 卡号
        String no = params.getString("no");
        // 参数对象
        Map<String, Object> searchData = new HashMap<>();
        // 放入会议模糊查询条件
        searchData.put("userName", userName);
        // 放入从时间条件
        searchData.put("startTime", openTime);
        // 放入到时间条件
        searchData.put("endTime", endTime);
        // 状态
        searchData.put("status",status);
        // 卡片类型
        searchData.put("type",type);
        // 卡号
        searchData.put("No",no);
        // 终端mac
        searchData.put("mac",mac);
        // 分页条件查询
        IPage<BorrowReturnCard> cardIPage = borrowReturnCardService.findBorrowReturnCardPage(pageNo,pageSize,searchData);
        // 返回数据
        return new ResultBean(cardIPage);
    }

    @ApiOperation("解除卡片绑定关系")
    @PostMapping("/unbindCardList")
    public ResultBean unbindCardList(@RequestBody JSONObject params) {
        //解除绑定的卡片id
        String cardIdStr = params.getString("cardIds");
        List<String> cardIds = Arrays.asList(cardIdStr.split(","));
        //解除原卡和终端绑定关系
        nodeService.updateNodeByBrEquCardID(cardIds);
        //解除原卡和人员绑定关系
        userService.updateNodeByBrUserCardID(cardIds);
        // 返回数据
        return new ResultBean();
    }

    /**
     * 根据id领用平板
     * @param params
     */
    @PostMapping("inborrow/borrowById")
    public ResultBean borrowById(@RequestBody JSONObject params) throws Exception {
        //终端id
        String nodeId = params.getString("nodeId");
        //人员id
        String userId = params.getString("userId");
        //别称
        String tempNameInput = params.getString("tempName");
        //开始根据id借阅
        return borrowReturnRegisterService.inborrowById(nodeId, userId,tempNameInput);
    }
    /**
     * 一个人领用多个平板
     * @param params
     */
    @PostMapping("inborrow/borrowList")
    public ResultBean borrowList(@RequestBody JSONObject params) throws Exception {
        //开始根据id借阅
        return borrowReturnRegisterService.inborrowByUserNodes(params.getString("userId"),params.getString("nodeIds"));
    }

    /**
     * 根据别称查询领用终端
     * @param params
     */
    @PostMapping("inborrow/findRegistByTempName")
    public ResultBean findRegistByTempName(@RequestBody JSONObject params){
        String tempName = params.getString("tempName");
        if(StringUtils.isNotEmpty(tempName)){
            return new ResultBean(borrowReturnRegisterService.selectRecordsByTempName(BorrowReturnRegisterStatusEnum.inborrow.getValue(),tempName,false));
        }
        return new ResultBean(new ArrayList<>());
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 查询未被领用的终端 unBorrowed；查询已被领用的终端inBorrowed；
     * @Author:yuanlingxiang
     * @Date:2023/4/7 16:04
     */
    @PostMapping("/selectRoomNodeRel")
    public ResultBean selectRoomNodeRel(@RequestBody JSONObject params) {
        Integer pageNo = params.getInteger("pageNo");
        Integer pageSize = params.getInteger("pageSize");
        if(pageNo == null || pageSize == null){
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        return new ResultBean(roomNodeRelService.findBRRoomNodeRelPage(pageNo, pageSize,params));
    }

    /**
     * 修改领用记录
     * @param brr
     */
    @PostMapping("afterborrow/updateBorrow")
    public ResultBean updateBorrow(@RequestBody BorrowReturnRegister brr) throws Exception {
        borrowReturnRegisterService.updateBorrowReturnRegister(brr);
        return new ResultBean().ok();
    }
}
