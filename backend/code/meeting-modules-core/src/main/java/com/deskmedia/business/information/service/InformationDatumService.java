package com.deskmedia.business.information.service;


import com.deskmedia.base.BaseService;
import com.deskmedia.business.information.entity.InformationDatum;

import java.util.List;

public interface InformationDatumService extends BaseService<InformationDatum> {


    List<InformationDatum> findByIds(List<String> ids);

    List<InformationDatum> findByInformationIds(List<String> informationIds);

    void deleteByIds(List<String> ids);


    /**
     * 删除信息发布资料及其文件
     * @param deleteInfoDatums
     * @param uploadRoot
     * @return void
     * @author chenjc
     * @date 2023/8/18 15:59
     */
    void deleteInformationDatums(List<InformationDatum> deleteInfoDatums, String uploadRoot);
}
