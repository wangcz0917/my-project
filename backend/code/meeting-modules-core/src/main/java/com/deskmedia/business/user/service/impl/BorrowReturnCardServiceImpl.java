package com.deskmedia.business.user.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.user.entity.BorrowReturnCard;
import com.deskmedia.business.user.mapper.BorrowReturnCardMapper;
import com.deskmedia.business.user.service.BorrowReturnCardService;
import com.deskmedia.enumer.BorrowReturnCardTypeEnum;


import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 借还登记卡的Service业务层
 * @Author yuan
 * @Date 2022-12-13
 */
@Service
public class BorrowReturnCardServiceImpl extends BaseServiceImpl<BorrowReturnCardMapper, BorrowReturnCard> implements BorrowReturnCardService {

    private static final Logger logger = LoggerFactory.getLogger(BorrowReturnCardServiceImpl.class);

    @Autowired
    private BorrowReturnCardMapper borrowReturnCardMapper;

    @Override
    public IPage<BorrowReturnCard> findPage(IPage<BorrowReturnCard> page, Map<String, Object> params) {
        return borrowReturnCardMapper.findPage(page, params);
    }

    @Override
    public IPage<BorrowReturnCard> findBorrowReturnCardPage(Integer pageNo, Integer pageSize, Map<String, Object> params) {
        //返回对象
        IPage<BorrowReturnCard> page = new Page<>(1, -1);
        //是否分页
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return findPage(page, params);
    }

    @Override
    public List<BorrowReturnCard> selectNodeCardByParams(Map<String, Object> params) {
        List<BorrowReturnCard> brnList = borrowReturnCardMapper.selectNodeCardByParams(params);
        if (CollectionUtil.isEmpty(brnList)) {
            return null;
        }
        return brnList;
    }

    @Override
    public List<BorrowReturnCard> selectUserCardByParams(Map<String, Object> params) {
        List<BorrowReturnCard> bruList = borrowReturnCardMapper.selectUserCardByParams(params);
        if (CollectionUtil.isEmpty(bruList)) {
            return null;
        }
        return bruList;
    }

    @Override
    public BorrowReturnCard findCardByNo(String cardNo) {
//        BorrowReturnCard card = new BorrowReturnCard();
//        card.setNo(cardNo);
        return getOne(new LambdaQueryWrapperX<BorrowReturnCard>()
                .eq(BorrowReturnCard::getNo, cardNo));
    }

    @Override
    public Map<String, String> cardTypeBackNo(String cardNo) {
        Map<String, String> cardsNo = new HashMap<>();
        if (StringUtils.isNotEmpty(cardNo)) {
            BorrowReturnCard card = findCardByNo(cardNo);
            if (card != null) {
                if (card.getType().equals(BorrowReturnCardTypeEnum.equipment.getValue())) {
                    cardsNo.put("nodeCard", cardNo);
                }
                if (card.getType().equals(BorrowReturnCardTypeEnum.user.getValue())) {
                    cardsNo.put("userCard", cardNo);
                }
                logger.info("cardNo是" + BorrowReturnCardTypeEnum.getTypeStr(card.getType()) + "卡！");
            } else {
                logger.info("cardNo不存在！");
            }
        }
        return cardsNo;
    }
}
