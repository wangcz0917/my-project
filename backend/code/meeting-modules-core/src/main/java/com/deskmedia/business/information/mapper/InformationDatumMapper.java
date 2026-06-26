package com.deskmedia.business.information.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.information.entity.InformationDatum;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface InformationDatumMapper extends BaseMapper<InformationDatum> {

    List<InformationDatum> findByIds(@Param("ids") List<String> ids);

    List<InformationDatum> findByInformationIds(@Param("informationIds") List<String> informationIds);

    void deleteByIds(@Param("ids") List<String> ids);
}
