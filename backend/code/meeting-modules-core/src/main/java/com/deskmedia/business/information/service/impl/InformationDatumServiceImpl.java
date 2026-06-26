package com.deskmedia.business.information.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.information.entity.InformationDatum;
import com.deskmedia.business.information.mapper.InformationDatumMapper;
import com.deskmedia.business.information.service.InformationDatumService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class InformationDatumServiceImpl extends BaseServiceImpl<InformationDatumMapper, InformationDatum> implements InformationDatumService {

    @Autowired
    private InformationDatumMapper informationDatumMapper;

    @Override
    public List<InformationDatum> findByIds(List<String> ids) {
        if(CollUtil.isEmpty(ids)){
            return new ArrayList<>();
        }
        return informationDatumMapper.findByIds(ids);
    }

    @Override
    public List<InformationDatum> findByInformationIds(List<String> informationIds) {
        if(CollUtil.isEmpty(informationIds)){
            return new ArrayList<>();
        }
        return informationDatumMapper.findByInformationIds(informationIds);
    }

    @Override
    public void deleteByIds(List<String> ids) {
        if(CollUtil.isEmpty(ids)){
            log.warn("删除信息发布资料失败，需要删除的主键集合为空");
            return;
        }
        informationDatumMapper.deleteByIds(ids);
    }


    @Override
    public void deleteInformationDatums(List<InformationDatum> deleteInfoDatums, String uploadRoot) {

        //先删除数据库
        this.deleteByIds(deleteInfoDatums.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList()));
        //再删除文件
        for (InformationDatum deleteInfoDatum : deleteInfoDatums) {

            if(StrUtil.isEmpty(deleteInfoDatum.getPath())){
                continue;
            }

            String deleteAbsoluteFilePath = uploadRoot.concat(deleteInfoDatum.getPath());
            try{
                FileUtil.del(deleteAbsoluteFilePath);
            }catch (Exception e){
                log.warn(MessageFormat.format("删除信息发布资料文件失败, 文件路径{0}", deleteAbsoluteFilePath), e);
            }

        }

    }
}
