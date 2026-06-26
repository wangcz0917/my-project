package com.deskmedia.business.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.user.entity.BorrowReturnRegister;


import java.util.List;
import java.util.Map;

/**
 * @Description 借还登记表的Service接口层
 * @Author yuan
 * @Date 2022-12-13
 */
public interface BorrowReturnRegisterService extends BaseService<BorrowReturnRegister> {

    /**
     * 根据条件查询借阅记录
     * @param params
     * @return
     */
    IPage<BorrowReturnRegister> findPage(IPage<BorrowReturnRegister> page, Map<String, Object> params);
    /**
     * 查询借阅记录
     * @param pageNo
     * @param pageSize
     * @param lastRecord 是否只查同一卡号最后一条记录
     * @param params 查询条件
     * @return
     */
    IPage<BorrowReturnRegister> findBorrowReturnRegisterPage(Integer pageNo, Integer pageSize, Map<String, Object> params, Boolean lastRecord);
    /**
     * 查询借阅记录（归还记录算两条）
     * @param pageNo
     * @param pageSize
     * @param params 查询条件
     * @return
     */
    IPage<BorrowReturnRegister> findBorrowReturnRegisterPageDouble(Integer pageNo, Integer pageSize,Map<String, Object> params);
    /**
     * 根据条件查询绑定记录
     * @param params
     * @return
     */
    List<BorrowReturnRegister> selectRecordByParams(Map<String, Object> params);

    /**
     * 根据卡号查询终端与人员信息
     * @param cno 设备卡号
     * @param uno 人员卡号
     * @return
     */
    Map<String,Object> nodeAndUserInfo(String cno,String uno,Boolean moreNodeInfo,Boolean moreUserInfo);

    /**
     * 根据卡号借阅
     * @param cno 设备卡号
     * @param uno 人员卡号
     * @return
     */
    Map<String,Object> inborrowByCardNo(String cno,String uno) throws Exception;

    /**
     * 根据id借阅
     * @param nodeId 设备id
     * @param userId 人员id
     * @param tempNameInput 借阅别称
     * @return
     */
    ResultBean inborrowById(String nodeId, String userId , String tempNameInput) throws Exception;

    /**
     * 借阅多个
     * @param userId
     * @param nodeIds
     * @return
     */
    public ResultBean inborrowByUserNodes(String userId,String nodeIds) throws Exception;

    /**
     * 根据终端归还
     * @param nodeIDs 终端id
     * @return
     */
    Map<String,Object> updateReturnNodeByNodeIDs(String nodeIDs,Integer nodeStatus);

    /**
     * 根据昵称查询领用记录
     * @param status
     * @param tempName
     * @return
     */
    List<BorrowReturnRegister> selectRecordsByTempName(Integer status,String tempName,Boolean isLike);

    /**
     * 根据终端id查询领用记录
     * @param status
     * @param nodeIds
     * @return
     */
    List<BorrowReturnRegister> selectRecordsByNodes(Integer status, List<String> nodeIds);

    void updateBorrowReturnRegister(BorrowReturnRegister brr);

    /**
     * 批量删除终端时，删除领用记录
     * @param nodeIds
     */
    public void deleteBorrowList(List<String> nodeIds);

    /**
     * 处理别名白名单
     * @param search
     * @param nodeIds 终端nodeIds
     * @return
     */
    public List<BorrowReturnRegister> dealWithWhiteBorrowNode(Boolean search,String nodeIds);
    /**
     * 移除别名白名单
     * @param nodeIds 终端nodeIds
     * @return
     */
    public List<BorrowReturnRegister> removeWhiteBorrowNode(String nodeIds);
}
