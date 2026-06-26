package com.deskmedia.business.system.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.system.entity.FileFormat;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public interface FileFormatService extends BaseService<FileFormat> {
    /**
     * 通过格式类型查找格式
     * @param formatModel
     * @return java.util.ArrayList<com.deskmedia.core.system.entity.FileFormat>
     * @author yhb
     * @date 2019/2/22 0022
     */
    List<FileFormat> findFileFormatByModel(List<Integer> formatModel);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取文件格式
     *
     * @return com.deskmedia.core.system.entity.FileFormat
     * @Author:guoxiognxiong
     * @Date:2018/7/17 16:04
     */
    IPage<FileFormat> findFileFormatPage(JSONObject params, int pageNo, Integer pageSize);

    void delAll(ArrayList<String> formatIds);

    /**
     * 功能描述:
     *
     * @param: fileFormat文件格式类
     * @param: checkedOptions 选中的限制操作选项
     * @param: file 图片
     * @param: uploadRoot 文件上传根路径
     * @param: systemFileFormatIco 文件格式路径
     * @return:
     * @auther: huangqiang
     * @date: 2018/12/14 14:12
     */
    void megerFileFormat(FileFormat fileFormat, MultipartFile file, String checkedOptions, String uploadRoot, String systemFileFormatIco);

    void zoomImage(String src, String dest) throws IOException;

    FileFormat findFileFormatByExtension(String extension);

    List<FileFormat> findByIds(List<String> ids);

    /**
     * 初始化文件格式基础数据
     * @author chenjc
     * @date 2024-10-09 17:03
     */
    void initDefaultFileFormatData(String uploadRoot);
}
