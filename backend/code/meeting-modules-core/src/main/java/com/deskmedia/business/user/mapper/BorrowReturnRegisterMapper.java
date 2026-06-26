package com.deskmedia.business.user.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.BorrowReturnRegister;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @Description 借还登记表
 * @Author yuan
 * @Date 2022-12-13
 */
@Mapper
public interface BorrowReturnRegisterMapper extends BaseMapper<BorrowReturnRegister> {

    /**
     * 根据条件查询借阅记录
     *
     * @param params
     * @return
     */
    IPage<BorrowReturnRegister> findPage(IPage<BorrowReturnRegister> page, Map<String, Object> params);

    /**
     * 根据条件查询借阅记录
     *
     * @param params
     * @return
     */
    IPage<BorrowReturnRegister> findPageDouble(IPage<BorrowReturnRegister> page, Map<String, Object> params);

    /**
     * 根据条件查询绑定情况
     *
     * @param params
     * @return
     */
    List<BorrowReturnRegister> selectRecordByParams(Map<String, Object> params);

    /**
     * 批量归还
     *
     * @param nodeIDs
     * @return
     */
    Integer updateReturnNodeByNodeIDs(@Param("nodeIDs") List<String> nodeIDs);

    /**
     * 查询终端最后一条借阅记录
     *
     * @param nodeID
     * @return
     */
    BorrowReturnRegister selectLastRecordByNodeID(@Param("nodeID") String nodeID);

    /**
     * 查询人员指定状态共有多少记录
     *
     * @return
     */
    public Integer countBorrowReturnRegisterByStatusAndUserID(@Param("status") Integer status, @Param("userID") String userID);

    /**
     * 查询领用终端列表
     *
     * @param status
     * @param tempName
     * @return
     */
    List<BorrowReturnRegister> selectRecordsByTempNameOrNodes(@Param("status") Integer status, @Param("tempName") String tempName, @Param("isLike") Boolean isLike, @Param("nodeIds") List<String> nodeIds);

    /**
     * 批量删除终端时，删除领用记录
     *
     * @param nodeIds
     * @return void
     * @author yuanlx
     * @date 2023年4月21日13:46:41
     */
    void deleteBorrowList(@Param("nodeIds") List<String> nodeIds);
}
