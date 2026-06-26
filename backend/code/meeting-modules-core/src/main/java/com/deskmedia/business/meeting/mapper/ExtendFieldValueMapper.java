package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.ExtendFieldValue;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface ExtendFieldValueMapper extends BaseMapper<ExtendFieldValue> {

    List<ExtendFieldValue> findExtendFieldValueListByPropertyIds(@Param("propertyIds") List<String> propertyIds);

    List<ExtendFieldValue> findExtendFieldValueListByBusinessId(@Param("businessId") String businessId);

    List<ExtendFieldValue> findExtendFieldValueListByBusinessIdsAndPropertyIds(@Param("businessIds") List<String> businessIds, @Param("propertyIds") List<String> propertyIds);

    List<ExtendFieldValue> findExtendFieldValueListByBusinessIds(@Param("businessIds") List<String> businessIds);

    void deleteExtendFieldValueByBusinessIds(@Param("businessIds") List<String> businessIds);
}
