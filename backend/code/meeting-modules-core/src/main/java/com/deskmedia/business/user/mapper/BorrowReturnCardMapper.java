package com.deskmedia.business.user.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.BorrowReturnCard;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @Description 借还登记卡
 * @Author yuan
 * @Date 2022-12-13
 */
@Mapper
public interface BorrowReturnCardMapper extends BaseMapper<BorrowReturnCard> {
    /**
     * 根据条件卡片列表
     * @param params
     * @return
     */
    IPage<BorrowReturnCard> findPage(IPage<BorrowReturnCard> page, Map<String, Object> params);
    /**
     * 根据条件查询卡片设备
     * @param params
     * @return
     */
    List<BorrowReturnCard> selectNodeCardByParams(Map<String, Object> params);
    /**
     * 根据条件查询卡片人员
     * @param params
     * @return
     */
    List<BorrowReturnCard> selectUserCardByParams(Map<String, Object> params);
}
