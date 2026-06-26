package com.deskmedia.business.information.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.information.entity.Information;
import com.deskmedia.business.information.entity.InformationDatum;
import com.deskmedia.business.information.mapper.InformationMapper;
import com.deskmedia.business.information.service.InformationDatumService;
import com.deskmedia.business.information.service.InformationService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.FileUtils;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class InformationServiceImpl extends BaseServiceImpl<InformationMapper, Information> implements InformationService {

    @Autowired
    private InformationMapper informationMapper;

    @Autowired
    private InformationDatumService informationDatumService;
    @Autowired
    private FileUtils fileUtils;


    @Override
    public List<Information> findInformationList(Map<String, Object> condition) {
        return informationMapper.findInformationList(condition);
    }

    @Override
    public IPage<Information> findInformationPage(int pageNo, int pageSize, Map<String, Object> condition) {
        IPage<Information> page = new Page<>(pageNo, pageSize);
        return informationMapper.findInformationPage(page, condition);
    }

    @Override
    public void saveInformation(Information information, User currentUser, List<MultipartFile> newInfoFiles, String uploadRoot, String infoFilePath) {


        //存储文件
        List<String> newInfoFilePaths = new ArrayList<>();
        if (CollUtil.isNotEmpty(newInfoFiles)) {
            //创建信息发布资料文件夹
            File infoFile = new File(uploadRoot.concat(infoFilePath));
            if (!infoFile.exists()) {
                if (!infoFile.mkdirs()) {
                    throw new OtherException("创建信息发布资料文件夹失败");
                }
            }

            //循环存储信息发布资料
            for (MultipartFile multipartFile : newInfoFiles) {
                String fileType = FileUtils.getFileType(multipartFile.getOriginalFilename());
                String fileName = FileUtils.getFileName(fileType);
                String fileRelativePath = infoFilePath.concat("/").concat(fileName);
                File fileRelativeFile = new File(uploadRoot.concat(fileRelativePath));
                try (InputStream is = multipartFile.getInputStream()){
                    fileUtils.saveFile(is, uploadRoot.concat(fileRelativePath));
                } catch (IOException e) {
                    throw new OtherException("保存信息发布资料失败", e);
                }
                newInfoFilePaths.add(fileRelativePath);
            }
        }


        try {

            Date nowDate = new Date();
            //类型是否修改 true表示未修改
            boolean unmodifiedType = true;

            //删除信息发布资料
            List<InformationDatum> deleteInfoDatums = new ArrayList<>();

            if (BaseEntity.invalidPrimaryKey(information.getPkid())) {
                information.setUpdater(currentUser.getPkid());
                information.setUpdateTime(nowDate);
                this.save(information);
            } else {

                Information existInformation = this.getById(information.getPkid());
                //判断类型是否修改
                unmodifiedType = existInformation.getType().equals(information.getType());

                information.setUpdater(currentUser.getPkid());
                information.setUpdateTime(nowDate);
//                this.updateSelective(information);
                updateById(information);

                //删除信息发布资料
                deleteInfoDatums.addAll(informationDatumService.findByIds(information.getDelInfoDatumIds()));
                //如果类型修改那么将原有的信息资料删除
                if (!unmodifiedType) {
                    deleteInfoDatums.addAll(informationDatumService.findByInformationIds(Collections.singletonList(information.getPkid())));
                }
            }


            //保存新的信息资料
            List<InformationDatum> addInfoDatums = new ArrayList<>();
            for (String newInfoFileRelativePath : newInfoFilePaths) {
                InformationDatum informationDatum = new InformationDatum();
                informationDatum.setPath(newInfoFileRelativePath);
                informationDatum.setInformationId(information.getPkid());
                addInfoDatums.add(informationDatum);
            }
            informationDatumService.saveBatch(addInfoDatums);

            //删除旧的信息资料
            informationDatumService.deleteInformationDatums(deleteInfoDatums, uploadRoot);

        } catch (Exception e) {

            //删除新上传的文件
            if (CollUtil.isNotEmpty(newInfoFilePaths)) {
                newInfoFilePaths.forEach(newInfoFilePath -> fileUtils.delete(uploadRoot.concat(infoFilePath)));
            }

            throw new OtherException("保存失败", e);
        }

    }

    @Override
    public void deleteInformationByIds(List<String> ids, String uploadRoot, String infoFilePath) {

        List<Information> informationList = this.findInformationByIds(ids);
        //获取信息发布资料
        List<String> informationIds = informationList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
        Map<String, List<InformationDatum>> datumMap = Optional.ofNullable(informationDatumService.findByInformationIds(informationIds)).orElseGet(ArrayList::new).parallelStream().collect(Collectors.groupingBy(InformationDatum::getInformationId));

        for (Information information : informationList) {

            List<InformationDatum> informationDatumList = datumMap.getOrDefault(information.getPkid(), new ArrayList<>());
            //1删除信息发布表
            this.removeById(information.getPkid());
            //2删除信息发布资料及其文件
            informationDatumService.deleteInformationDatums(informationDatumList, uploadRoot);

        }


    }


    @Override
    public List<Information> findInformationByIds(List<String> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }
        return informationMapper.findInformationByIds(ids);
    }

    @Override
    public void updateSwapSort(Information sourceInfo, Information targetInfo) {

        Long sourceInfoSort = sourceInfo.getSort();
        sourceInfo.setSort(targetInfo.getSort());
        targetInfo.setSort(sourceInfoSort);
        this.updateById(sourceInfo);
        this.updateById(targetInfo);
    }
}
