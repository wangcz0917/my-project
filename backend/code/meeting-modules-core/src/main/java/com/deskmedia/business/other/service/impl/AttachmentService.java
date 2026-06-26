package com.deskmedia.business.other.service.impl;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * 附件上传 chenjiacheng
 */
public interface AttachmentService {

    /**
     * 通过InputStream对象保存文件，返回文件名称
     *
     * @param inputStream
     * @return
     */
    String upload(String uploadRoot, InputStream inputStream, String type) throws Exception;

    /**
     * 通过InputStream对象保存文件，返回文件名称
     *
     * @param inputStream
     * @return
     */
    String upload(InputStream inputStream, String suffix, String filePath) throws Exception;



    /**
     * Created with IntelliJ IDEA.
     * Description: 保存图片
     *
     * @Author:chenjiacheng
     * @Date: 2018/6/9 13:57
     */
    String uploadBase64(String base64, String type, String filePath) throws Exception;

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存指定的名称图片
     *
     * @Author:yangaodi
     * @Date: 2019/2/166 10:22
     */
    String uploadBase64(String base64, String type, String filePath,String picName) throws Exception;

    /**
     * 文件上传
     *
     * @param file 文件
     * @param type 文件类型 如 jpg zip
     * @return
     * @throws Exception
     */
    String upload(String uploadRoot, File file, String type) throws Exception;

    /**
     * 通过MultipartFile对象保存文件，返回文件名称
     *
     * @param inputStream
     * @return
     */
    String uploadWithMeetingId(InputStream inputStream, String originalFilename, String meetingId, String path) throws IOException;


    /**
     * 文件上传
     *
     * @param file 文件
     * @param type 文件类型 如 jpg zip
     * @return
     * @throws Exception
     */
    String upload(File file, String type, String meetingId, String path) throws Exception;


    int delete(String uploadRoot, String id);

    /**
     *
     * 指定文件名保存文件
     * @return java.lang.String
     * @author yhb
     * @date 2019/2/25 0025
     */
    String upload(InputStream inputStream, String type, String fileName, String filePath) throws IOException;


    /**
     * 指定文件名保存文件
     * @param inputStream
     * @param filePath 文件绝对路径（含文件名）
     * @return java.lang.String
     * @author chenjc
     * @date 30/8/2024 11:21
     */
    void upload(InputStream inputStream, String filePath) throws IOException;


    /**
     * logo指定名称保存文件
     *
     * @param inputStream
     * @return
     */
    String logoUpload(InputStream inputStream, String suffix, String filePath, String fileName) throws Exception;
}
