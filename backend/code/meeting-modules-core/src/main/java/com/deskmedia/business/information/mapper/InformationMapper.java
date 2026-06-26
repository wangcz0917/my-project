package com.deskmedia.business.information.mapper;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.information.entity.Information;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface InformationMapper extends BaseMapper<Information> {

    /**
     * 根据条件获取信息发布列表
     * @param condition
     * @return java.util.List<com.deskmedia.core.entity.Information>
     * @author chenjc
     * @date 2023/8/18 17:31
     */
    List<Information> findInformationList(@Param("condition") Map<String, Object> condition);

    IPage<Information> findInformationPage(IPage<Information> page, @Param("condition") Map<String, Object> condition);

    List<Information> findInformationByIds(@Param("ids") List<String> ids);
}
