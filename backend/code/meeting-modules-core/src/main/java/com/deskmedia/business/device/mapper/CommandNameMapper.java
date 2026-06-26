package com.deskmedia.business.device.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.device.entity.CommandName;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * 命令名 Mapper 接口
 * </p>
 *
 * @author Jun
 * @since 2019-09-05
 */
@Mapper
public interface CommandNameMapper extends BaseMapper<CommandName> {

}
