package com.deskmedia.business.screenlayout.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Mapper
public interface LayoutTempDetailMapper extends BaseMapper<LayoutTemplateDetail> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取前后屏模板设置
     *
     * @param tempId
     * @return java.util.List<java.util.Map   <   java.lang.String   ,   java.lang.Object>>
     * @Author:guoxiongxiong
     * @Date:2018/9/12 17:52
     */
    List<LayoutTemplateDetail> findTempDetailByID(@Param("tempId") String tempId);

    List<LayoutTemplateDetail> findTempDetailByschemeid(String schemeID);


    List<LayoutTemplateDetail> TempDetailExceptName(@Param("tempId") String tempId);

    List<LayoutTemplateDetail> tempDetailCreating(@Param("tempId") String tempId, @Param("IsDefault") Integer IsDefault, @Param("sort") Integer sort);

    void deleteBytempId(@Param("tempId") String tempId);

    List<LayoutTemplateDetail> findLayoutTempDetailBySchemeIds(@Param("schemeIds") List<String> schemeIds);

    void updateFieldSystemFontIdToNull(@Param("systemFontIds")Set<String> systemFontIds);
}
