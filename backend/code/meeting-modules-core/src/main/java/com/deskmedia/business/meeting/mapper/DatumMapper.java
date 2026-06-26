package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.Datum;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface DatumMapper extends BaseMapper<Datum> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据主键ID获取资料信息
     * @Author:chenjiacheng
     * @Date:2018/11/5 11:30
     * @return
     */
    Datum findJoinDatumInfoById(String datumId);

    /**
     * 获取资料
     * @param datumIdList
     * @return java.util.Map<java.lang.Long,com.deskmedia.core.meeting.entity.Datum>
     * @author yezhendong
     * @date 2020/11/11
     */
    @MapKey("pkid")
    Map<String, Datum> findDatumMapByIdList(@Param("datumIdList") List<String> datumIdList);

    List<Datum> findDatumByIds(@Param("datumIds") List<String> datumIds);

}
