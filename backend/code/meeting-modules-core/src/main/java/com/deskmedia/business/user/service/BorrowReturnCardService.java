package com.deskmedia.business.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.BorrowReturnCard;


import java.util.List;
import java.util.Map;

/**
 * @Description 借还登记卡的Service接口层
 * @Author yuan
 * @Date 2022-12-13
 */
public interface BorrowReturnCardService extends BaseService<BorrowReturnCard> {
    /**
     * 根据条件查询卡片列表
     * @param params
     * @return
     */
    IPage<BorrowReturnCard> findPage(IPage<BorrowReturnCard> page, Map<String, Object> params);
    /**
     * 查询卡片列表
     * @param pageNo
     * @param pageSize
     * @param params 查询条件
     * @return
     */
    IPage<BorrowReturnCard> findBorrowReturnCardPage(Integer pageNo, Integer pageSize, Map<String, Object> params);
    /**
     * 根据卡号查询设备
     * @param params
     * @return
     */
    List<BorrowReturnCard> selectNodeCardByParams(Map<String, Object> params);
    /**
     * 根据卡号查询人员
     * @param params
     * @return
     */
    List<BorrowReturnCard> selectUserCardByParams(Map<String, Object> params);
    /**
     * 根据卡号搜索
     * @param cardNo 卡号
     * @return
     */
    BorrowReturnCard findCardByNo(String cardNo);
    /**
     * 返回卡片类型对应的no
     * @param cardNo
     * @return
     */
    Map<String,String> cardTypeBackNo(String cardNo);
}
