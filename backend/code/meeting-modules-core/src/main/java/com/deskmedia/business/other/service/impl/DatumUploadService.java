package com.deskmedia.business.other.service.impl;


import com.alibaba.fastjson.JSONArray;
import com.deskmedia.dto.DatumUploadFileDTO;
import com.deskmedia.exception.OtherException;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.Map;

public interface DatumUploadService {

    /**
     * Created with IntelliJ IDEA.
     * Description: 上传会议资料 并按照固定结构保存资料
     * @Author:chenjiacheng
     * @Date:2019/3/7 11:08
     * @param multipartFiles 文件集合
     * @param meetingId 会议ID
     * @param uploadRoot 文件上传根路径
     * @param cutImg 文件保存路径
     *
     * @return 文件信息列表
     */
    List<DatumUploadFileDTO> findUploadFileInfoList(MultipartFile[] multipartFiles, String meetingId, String uploadRoot, String cutImg, List<String> checkPwdExtensionList) throws OtherException;



    /**
     * Created with IntelliJ IDEA.
     * Description: 复制任务议题文件
     * @Author:zhouxiong
     * @Date:2019/3/7 11:08
     * @param meetingId 会议ID
     * @param uploadRoot 文件上传根路径
     * @param cutImg 文件保存路径
     *
     * @return 文件信息列表
     */
    DatumUploadFileDTO copyTaskTopicDatum(File file, String meetingId, String uploadRoot, String cutImg, List<String> checkPwdExtensionList, String name , Long size) throws OtherException;

    /**
     * Created with IntelliJ IDEA.
     * Description: 上传会议资料 并按照固定结构保存资料
     * @Author:chenjiacheng
     * @Date:2019/3/7 11:08
     * @param fileList 文件集合
     * @param meetingId 会议ID
     * @param uploadRoot 文件上传根路径
     * @param cutImg 文件保存路径
     *
     * @return 文件信息列表
     */
    List<DatumUploadFileDTO> uploadFileInfoList(JSONArray fileList, String meetingId, String uploadRoot, String cutImg, List<String> checkPwdExtensionList) throws OtherException;

}
