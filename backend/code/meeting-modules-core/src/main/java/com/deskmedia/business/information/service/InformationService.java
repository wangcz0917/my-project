package com.deskmedia.business.information.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.information.entity.Information;
import com.deskmedia.business.user.entity.User;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface InformationService extends BaseService<Information> {


    /**
     * 根据条件获取信息发布列表
     * @param condition
     * @return java.util.List<com.deskmedia.core.entity.Information>
     * @author chenjc
     * @date 2023/8/18 17:31
     */
    List<Information> findInformationList(Map<String, Object> condition);

    /**
     * 信息发布分页列表
     * @param pageNo
     * @param pageSize
     * @param condition
     * @return com.github.pagehelper.IPage<com.deskmedia.core.entity.Information>
     * @author chenjc
     * @date 2023/8/18 17:31
     */
    IPage<Information> findInformationPage(int pageNo, int pageSize, Map<String, Object> condition);

    /**
     * 保存信息发布
     * @param information
     * @param currentUser
     * @param newInfoFiles
     * @param uploadRoot
     * @param infoFilePath
     * @return void
     * @author chenjc
     * @date 2023/8/18 15:41
     */
    void saveInformation(Information information, User currentUser, List<MultipartFile> newInfoFiles, String uploadRoot, String infoFilePath);


    /**
     * 删除信息发布
     * @param ids
     * @param uploadRoot
     * @param infoFilePath
     * @return void
     * @author chenjc
     * @date 2023/8/18 15:48
     */
    void deleteInformationByIds(List<String> ids, String uploadRoot, String infoFilePath);


    /**
     * 获取信息发布
     * @param ids
     * @return java.util.List<com.deskmedia.core.entity.Information>
     * @author chenjc
     * @date 2023/8/18 15:50
     */
    List<Information> findInformationByIds(List<String> ids);

    /**
     * 交换两个元素的排序号
     * @param sourceInfo
     * @param targetInfo
     * @author chenjc
     * @date 2023/8/24 11:30
     */
    void updateSwapSort(Information sourceInfo, Information targetInfo);
}
