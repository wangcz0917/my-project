package com.deskmedia.business.system.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.system.entity.FileFormat;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface FileFormatMapper extends BaseMapper<FileFormat> {

    /**
     * 通过格式类型查找格式
     *
     * @param formatModel
     * @return java.util.ArrayList<com.deskmedia.core.system.entity.FileFormat>
     * @author yhb
     * @date 2019/2/22 0022
     */
    List<FileFormat> findFileFormatByModel(List<Integer> formatModel);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取文件格式
     *
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @Author:guoxiongxiong
     * @Date:2018/7/17 16:01
     */
    public IPage<FileFormat> findFileFormatByParams(IPage<FileFormat> page, JSONObject params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据文件拓展名获取文件格式
     *
     * @Author:chenjiacheng
     * @Date:2018/10/31 14:18
     */
    public FileFormat findFileFormatByExtension(String extension);

    /**
     * 获取文件类型map
     *
     * @param
     * @return java.util.Map<java.lang.Integer, java.util.Map < java.lang.String, java.lang.Object>>
     * @author yezhendong
     * @date 2020/11/11
     */
    @MapKey("pkid")
    Map<String, FileFormat> findFileFormatMap();

    List<FileFormat> findByIds(@Param("ids") List<String> ids);
}
