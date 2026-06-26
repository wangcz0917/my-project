package com.deskmedia.business.device.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.device.entity.CommandTypeRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-19
 */
@Mapper
public interface CommandTypeRelMapper extends BaseMapper<CommandTypeRel> {

    void deleteByPid(@Param("id") String id);

    void deleteByPidOrCid(@Param("id") String id);
}
