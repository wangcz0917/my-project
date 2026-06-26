package com.deskmedia.business.other.service.impl;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Datum;
import com.deskmedia.business.meeting.service.DatumService;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.dto.DatumUploadFileDTO;
import com.deskmedia.enumer.FileFormatLimitOpt;
import com.deskmedia.enumer.FileFormatStatus;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.support.StandardMultipartHttpServletRequest;

import javax.servlet.http.Part;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class DatumUploadServiceImpl implements DatumUploadService {

    @Autowired
    private FileFormatService fileFormatService;

    @Autowired
    private AttachmentService attachmentService;


    @Autowired
    private DatumService datumService;

    @Autowired
    private FileUtils fileUtils;


    @Override
    public List<DatumUploadFileDTO> findUploadFileInfoList(MultipartFile[] multipartFiles, String meetingId, String uploadRoot, String cutImg, List<String> checkPwdExtensionList) throws OtherException {

        List<DatumUploadFileDTO> fileInfoList = new ArrayList<>();

        if (ArrayUtil.isEmpty(multipartFiles)) {
            return null;
        }

        //循环保存文件
        for (int i = 0; i < multipartFiles.length; i++) {

            MultipartFile multipartFile = multipartFiles[i];


            try (InputStream inputStream = multipartFile.getInputStream()) {
                //源文件名可能包含文件名、文件夹路径、密级两部分（用竖线分隔）如：文件.png|/文件夹1/文件夹1.1|密级
                String[] split = multipartFile.getOriginalFilename().split("\\|");
                String fileName = split[0];
                String fileFolderPath = split.length >= 2 ? split[1] : null;
                String fileEncryptLevel = split.length >= 3 ? split[2] : null;

                String suffix = fileName.substring(fileName.lastIndexOf(".") + 1);
                List<String> fileFolderPaths =  new ArrayList<>(StrUtil.isBlank(fileFolderPath) ? Collections.emptyList() : Arrays.asList(fileFolderPath.split("/"))).stream().filter(StrUtil::isNotBlank).collect(Collectors.toList());
                Long size = multipartFile.getSize();
                DatumUploadFileDTO datumUploadFileDTO = uploadFile(inputStream, fileName, suffix, size, meetingId, uploadRoot, cutImg, checkPwdExtensionList);
                datumUploadFileDTO.setCatalogues(fileFolderPaths);
                datumUploadFileDTO.setEncryptLevel(Optional.ofNullable(fileEncryptLevel).map(Integer::valueOf).orElse(null));
                fileInfoList.add(datumUploadFileDTO);

            } catch (IOException e) {

                throw new OtherException("获取文件失败", e);
            }

        }

        return fileInfoList;
    }


    @Override
    public DatumUploadFileDTO copyTaskTopicDatum(File file, String meetingId, String uploadRoot, String cutImg, List<String> checkPwdExtensionList, String name, Long size) throws OtherException {
        try (InputStream inputStream = new FileInputStream(file)) {


            String suffix = name.substring(name.lastIndexOf(".") + 1);


            return uploadFile(inputStream, name, suffix, size, meetingId, uploadRoot, cutImg, checkPwdExtensionList);

        } catch (IOException e) {

            throw new OtherException("获取文件失败", e);
        }
    }


    private DatumUploadFileDTO uploadFile(InputStream inputStream, String name, String suffix, Long size, String meetingId, String uploadRoot, String cutImg, List<String> checkPwdExtensionList) {


        DatumUploadFileDTO datumUploadFileDTO = new DatumUploadFileDTO();

        //验证文件格式
        FileFormat fileFormat = fileFormatService.findFileFormatByExtension(suffix);
        //未识别的文件格式
        if (fileFormat == null || fileFormat.getStatus() != FileFormatStatus.normal.getValue()) {
            throw new OtherException(MessageFormat.format("未识别的文件格式{0}", suffix));
        }

        //判断文件能否上传
        if (!FileFormatLimitOpt.valitaOpt(fileFormat.getLimitOperate(), FileFormatLimitOpt.UPLOAD.getValue())) {
            throw new OtherException(MessageFormat.format("{0}文件不允许被上传", suffix));
        }

        //判断文件大小
        if (!FileUtils.validaDatumSize(new Double(size), fileFormat.getMaxSize())) {
            throw new OtherException(MessageFormat.format("{0}文件不能超过{1}M", suffix, fileFormat.getMaxSize()));
        }

        String uploadPath;

        try {
            uploadPath = attachmentService.uploadWithMeetingId(inputStream, name, meetingId, uploadRoot.concat(cutImg));
        } catch (IOException e) {
            throw new OtherException("文件上传失败", e);
        }

        datumUploadFileDTO.setSourceName(name);
        datumUploadFileDTO.setUploadName(uploadPath.substring(uploadPath.lastIndexOf("/") + 1));
        datumUploadFileDTO.setSuffix(suffix);
        datumUploadFileDTO.setSize(size);
        datumUploadFileDTO.setPath(cutImg + "/" + uploadPath);
        datumUploadFileDTO.setFileFormatId(fileFormat.getPkid());


        return datumUploadFileDTO;

    }

    @Override
    public List<DatumUploadFileDTO> uploadFileInfoList(JSONArray fileList, String meetingId, String uploadRoot, String cutImg, List<String> checkPwdExtensionList) throws OtherException {

        List<DatumUploadFileDTO> datumUploadFileDTOList = new ArrayList<>();

        //循环保存文件
        for (int i = 0; i < fileList.size(); i++) {

            JSONObject fileInfo = (JSONObject) fileList.get(i);

            //文件下载地址
            String filePath = fileInfo.getString("filePath");
            String fileName = fileInfo.getString("fileName");
            String fileGuid = fileInfo.getString("fileGuid");

            //校验文件地址
            if (StringUtils.isEmpty(filePath)) {
                throw new OtherException("文件下载地址不能为空");
            }

            if (!fileName.contains(".")) {
                throw new OtherException("文件名需包含后缀");
            }

            if (fileGuid == null || fileGuid.equals("")) {
                throw new OtherException("未获取到文件对接id！");
            } else {
//                Datum datum = new Datum();
//                datum.setExternalKey(fileGuid);
//                datum = datumService.queryOne(datum);
                Datum datum = datumService.getOne(new LambdaQueryWrapperX<Datum>()
                        .eq(Datum::getExternalKey, fileGuid));
                if (datum != null) {
                    throw new OtherException("当前文件接入id已存在！");
                }
            }

            InputStream inputStream = null;
            HttpURLConnection connection = null;

            try {

                URL fileReadUrl = new URL(filePath);
                connection = (HttpURLConnection) fileReadUrl.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5 * 1000);
                final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                IOUtils.copy(connection.getInputStream(), outputStream);
                inputStream = new ByteArrayInputStream(outputStream.toByteArray());

                if (inputStream == null) {
                    throw new OtherException("未获取文件！");
                }

                String suffix = fileName.substring(fileName.lastIndexOf(".") + 1);

                Long size = Long.parseLong(String.valueOf(inputStream.available()));

                datumUploadFileDTOList.add(uploadExternalFile(inputStream, fileName, suffix, size, meetingId, uploadRoot, cutImg, checkPwdExtensionList, fileGuid));

            } catch (IOException e) {

                throw new OtherException("获取文件失败", e);
            }

        }

        return datumUploadFileDTOList;
    }

    private DatumUploadFileDTO uploadExternalFile(InputStream inputStream, String name, String suffix, Long size, String meetingId, String uploadRoot, String cutImg, List<String> checkPwdExtensionList, String fileGuid) {

        DatumUploadFileDTO datumUploadFileDTO = new DatumUploadFileDTO();

        //验证文件格式
        FileFormat fileFormat = fileFormatService.findFileFormatByExtension(suffix);
        //未识别的文件格式
        if (fileFormat == null || fileFormat.getStatus() != FileFormatStatus.normal.getValue()) {
            throw new OtherException(MessageFormat.format("未识别的文件格式{0}", suffix));
        }

        //判断文件能否上传
        if (!FileFormatLimitOpt.valitaOpt(fileFormat.getLimitOperate(), FileFormatLimitOpt.UPLOAD.getValue())) {
            throw new OtherException(MessageFormat.format("{0}文件不允许被上传", suffix));
        }

        //判断文件大小
        if (!FileUtils.validaDatumSize(new Double(size), fileFormat.getMaxSize())) {
            throw new OtherException(MessageFormat.format("{0}文件不能超过{1}M", suffix, fileFormat.getMaxSize()));
        }


        String uploadPath;

        try {
            uploadPath = attachmentService.uploadWithMeetingId(inputStream, name, meetingId, uploadRoot.concat(cutImg));
        } catch (IOException e) {
            throw new OtherException("文件上传失败", e);
        }

        datumUploadFileDTO.setSourceName(name);
        datumUploadFileDTO.setUploadName(uploadPath.substring(uploadPath.lastIndexOf("/") + 1));
        datumUploadFileDTO.setSuffix(suffix);
        datumUploadFileDTO.setSize(size);
        datumUploadFileDTO.setPath(cutImg + "/" + uploadPath);
        datumUploadFileDTO.setFileFormatId(fileFormat.getPkid());
        datumUploadFileDTO.setFileGuid(fileGuid);

        return datumUploadFileDTO;

    }


}
