package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.mqtt.entity.IMqttFile;
import com.deskmedia.business.mqtt.mapper.IMqttFileMapper;
import com.deskmedia.business.mqtt.service.IMqttFileService;
import com.deskmedia.utils.FileUtils;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttFileServiceImpl extends BaseServiceImpl<IMqttFileMapper, IMqttFile> implements IMqttFileService {

    @Resource
    private IMqttFileMapper imqttFileMapper;
    @Autowired
    private FileUtils fileUtils;
    @Value("${upload.root}")
    private String rootPath;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @Override
    public IPage<IMqttFile> findIMqttFilePage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttFile> page = new Page<>(1,-1);
        if(pageNo != null && pageSize != null){
            page = new Page<>(pageNo,pageSize);
        }
        return imqttFileMapper.findIMqttFileParams(page, params);
    }

    @Override
    public void deleteIMqttFiles(String ids) {
        if(StringUtils.isNotEmpty(ids)){
            List<String> idList = Arrays.asList(ids.split(","));
            if (CollectionUtil.isNotEmpty(idList)) {
                idList.forEach(id -> {
                    // 查询文件的地址
                    IMqttFile imqttFile = getById(id);
                    String initPath = imqttFile.getFilePath();
                    // 获取真实的文件路径
                    String path = initPath.substring(0, initPath.lastIndexOf("/") + 1);
                    File file = new File(rootPath + path);
                    if (minioEnabled){
                        fileUtils.delete(rootPath + path);
                    }
                    // 当文件存在时，删除文件
                    if (file.exists()) {
                        fileUtils.delete(rootPath + path);
                    }
                    //删除文件
                    removeById(id);
                });
            }
        }
    }
}
