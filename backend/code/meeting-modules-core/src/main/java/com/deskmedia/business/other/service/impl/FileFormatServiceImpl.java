package com.deskmedia.business.other.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.mapper.FileFormatMapper;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.enumer.*;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.IUtils;


import com.deskmedia.utils.ResourceFileUtils;
import com.deskmedia.utils.ResourceFileUtils;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Service
public class FileFormatServiceImpl extends BaseServiceImpl<FileFormatMapper, FileFormat> implements FileFormatService {


    @Autowired
    private FileFormatMapper fileFormatMapper;

    @Autowired
    private AttachmentService attachmentService;

    @Autowired
    private FileUtils fileUtils;

    @Override
    public List<FileFormat> findFileFormatByModel(List<Integer> formatModel) {
        return fileFormatMapper.findFileFormatByModel(formatModel);
    }

    @Override
    public IPage<FileFormat> findFileFormatPage(JSONObject params, int pageNum, Integer pageSize) {

        IPage<FileFormat> page = new Page<>(pageNum, pageSize);

        return fileFormatMapper.findFileFormatByParams(page, params);
    }

    @Override
    public void delAll(ArrayList<String> formatIds) {

        if (formatIds == null) {
            return;
        }

        super.removeByIds(formatIds);
    }

    @Override
    public void megerFileFormat(FileFormat fileFormat, MultipartFile file, String checkedOptions, String uploadRoot, String systemFileFormatIco) {
        if (file != null) {
            try (InputStream inputStream = file.getInputStream(); InputStream thumbnailsImageInStream = file.getInputStream()) {
                //删除原图文件
                if (StringUtils.isNotBlank(fileFormat.getBigIcon())) {
                    fileUtils.deleteFile(uploadRoot.concat(systemFileFormatIco).concat("/").concat(fileFormat.getBigIcon()));
                }
                //删除缩略图文件
                if (StringUtils.isNotBlank(fileFormat.getSmallIcon())) {
                    fileUtils.deleteFile(uploadRoot.concat(systemFileFormatIco).concat("/").concat(fileFormat.getSmallIcon()));
                }

                String originalFilename = file.getOriginalFilename();

                String suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);

                //上传原图
                String originalImage = attachmentService.upload(inputStream, suffix, uploadRoot + systemFileFormatIco);
                //生成缩略图
                String thumbnailsImage = fileUtils.generateThumbnails(thumbnailsImageInStream, originalFilename, uploadRoot + systemFileFormatIco);

                fileFormat.setBigIcon(systemFileFormatIco.concat("/").concat(originalImage));
                fileFormat.setSmallIcon(systemFileFormatIco.concat("/").concat(thumbnailsImage));
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (file == null && "1".equals(fileFormat.getFileStatus())) {
            //删除原图文件
            if (StringUtils.isNotBlank(fileFormat.getBigIcon())) {
                if (fileUtils.deleteFile(uploadRoot.concat("/").concat(fileFormat.getBigIcon()))) {
                    fileFormat.setBigIcon("");
                }
            }
            //删除缩略图文件
            if (StringUtils.isNotBlank(fileFormat.getSmallIcon())) {
                if (fileUtils.deleteFile(uploadRoot.concat("/").concat(fileFormat.getSmallIcon()))) {
                    fileFormat.setSmallIcon("");
                }
            }

        }
        //限制操作权限
        if (StringUtils.isNotBlank(checkedOptions)) {
            List<String> checkOptions = IUtils.converStringToList(checkedOptions);
            Integer limitOpt = IUtils.sumRights(checkOptions);
            fileFormat.setLimitOperate(limitOpt);
        }

        if (BaseEntity.validPrimaryKey(fileFormat.getPkid())) {
            updateById(fileFormat);
        } else {
            save(fileFormat);
        }
    }

    /*
     * 图片缩放,w，h为缩放的目标宽度和高度
     * src为源文件目录，dest为缩放后保存目录
     */
    @Override
    public void zoomImage(String src, String dest) throws IOException {

        double wr = 0, hr = 0;
        File srcFile = new File(src);
        File destFile = new File(dest);
        try {
            BufferedImage bufImg = ImageIO.read(srcFile); //读取图片
            Image Itemp = bufImg.getScaledInstance(bufImg.getWidth() / 2, bufImg.getHeight() / 2, Image.SCALE_SMOOTH);//设置缩放目标图片模板

            wr = bufImg.getWidth() / 2 * 1.0 / bufImg.getWidth();     //获取缩放比例
            hr = bufImg.getHeight() / 2 * 1.0 / bufImg.getHeight();

            AffineTransformOp ato = new AffineTransformOp(AffineTransform.getScaleInstance(wr, hr), null);
            Itemp = ato.filter(bufImg, null);
            ImageIO.write((BufferedImage) Itemp, dest.substring(dest.lastIndexOf(".") + 1), destFile); //写入缩减后的图片
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public FileFormat findFileFormatByExtension(String extension) {
        return fileFormatMapper.findFileFormatByExtension(extension);
    }

    @Override
    public List<FileFormat> findByIds(List<String> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }
        return fileFormatMapper.findByIds(ids);
    }

    @Override
    public void initDefaultFileFormatData(String uploadRoot) {


        long fileFormatCount = super.count();
        if (fileFormatCount == 0) {
            log.info("初始化基础数据，文件格式数据，开始");

            String smallFileSuffix = "small";

            String fileFormatSaveFolder = uploadRoot + FilePathEnum.file_format_ico_path.getValue();
            List<String> fileFormatIconFileList = ResourceFileUtils.copyFilesFromDir("basic/FileFormat", new File(fileFormatSaveFolder), false);


            Map<Integer, List<String>> fileModelMap = new HashMap<>();
            fileModelMap.put(FileFormatModel.office.getValue(), Arrays.asList("docx", "xls", "xlsx", "pptx", "doc", "pdf", "ofd", "wps", "dps", "et", "ppt"));
            fileModelMap.put(FileFormatModel.video.getValue(), Collections.singletonList("mp4"));
            fileModelMap.put(FileFormatModel.audio.getValue(), Collections.singletonList("mp3"));
            fileModelMap.put(FileFormatModel.image.getValue(), Arrays.asList("png", "jpg", "bmp", "gif", "other", "dwg", "tif"));

            Map<Integer, List<String>> fileFileProcessMethodMap = new HashMap<>();
            fileFileProcessMethodMap.put(FileProcessMethodEnum.CONVERT_PDF.getValue(), Arrays.asList("docx", "pptx", "doc", "pdf", "ofd", "wps", "dps", "ppt"));
            fileFileProcessMethodMap.put(FileProcessMethodEnum.CONVERT_HTML.getValue(), Arrays.asList("xls", "xlsx", "et"));
            fileFileProcessMethodMap.put(FileProcessMethodEnum.CONVERT_SMALL_PICTURE.getValue(), Arrays.asList("png", "jpg", "bmp", "tif"));
            fileFileProcessMethodMap.put(FileProcessMethodEnum.CONVERT_PDF.getValue() + FileProcessMethodEnum.CONVERT_SMALL_PICTURE.getValue(), Collections.singletonList("dwg"));

            Map<Integer, List<String>> fileSourceViewMethodMap = new HashMap<>();
            fileSourceViewMethodMap.put(SourceViewMethodEnum.CLOSE.getValue(), Arrays.asList("other", "ofd", "pdf"));
            fileSourceViewMethodMap.put(SourceViewMethodEnum.LOCAL_OPEN.getValue(), Arrays.asList("mp4", "docx", "pptx", "doc", "xls", "xlsx", "wps", "dps", "ppt"));
            fileSourceViewMethodMap.put(SourceViewMethodEnum.ONLINE_OPEN.getValue(), Arrays.asList("png", "jpg", "bmp", "gif", "dwg", "et", "mp3", "tif"));

            Map<Integer, List<String>> pdfConvertTypeMap = new HashMap<>();
            pdfConvertTypeMap.put(PdfConvertTypeEnum.WPS.getType(), Arrays.asList("docx", "pptx", "doc", "wps", "ppt", "dps"));


            List<FileFormat> fileFormatList = fileFormatIconFileList.stream().parallel().filter(fileFormatIconFile -> !fileFormatIconFile.contains(smallFileSuffix)).map(fileFormatIconFile -> {
                FileFormat fileFormat = new FileFormat();

                String fileNameWithSuffix = fileFormatIconFile;
                String fileName = fileNameWithSuffix.substring(0, fileNameWithSuffix.lastIndexOf("."));
                Integer fileModule = fileModelMap.entrySet().parallelStream().filter(e -> e.getValue().contains(fileName)).map(Map.Entry::getKey).findFirst().orElse(FileFormatModel.other.getValue());
                Integer sourceViewMethod = fileSourceViewMethodMap.entrySet().parallelStream().filter(e -> e.getValue().contains(fileName)).map(Map.Entry::getKey).findFirst().orElse(SourceViewMethodEnum.CLOSE.getValue());
                Integer processMethod = fileFileProcessMethodMap.entrySet().parallelStream().filter(e -> e.getValue().contains(fileName)).map(Map.Entry::getKey).findFirst().orElse(FileProcessMethodEnum.NOT_PROCESS.getValue());
                Integer pdfConvertTyp = pdfConvertTypeMap.entrySet().parallelStream().filter(e -> e.getValue().contains(fileName)).map(Map.Entry::getKey).findFirst().orElse(PdfConvertTypeEnum.ASPOSE.getType());
                FileFormatModel formatModel = FileFormatModel.getEnum(fileModule);
                Integer limitOperate = formatModel.getOperations().stream().parallel().reduce(Integer::sum).orElse(0);
                fileFormat.setName(fileName);
                fileFormat.setExtension(fileName);
                fileFormat.setBigIcon(FilePathEnum.file_format_ico_path.getValue().concat("/").concat(fileNameWithSuffix));
                fileFormat.setSmallIcon(FilePathEnum.file_format_ico_path.getValue().concat("/").concat(fileName + "-" + smallFileSuffix + ".png"));
                fileFormat.setStatus(1);
                fileFormat.setModel(fileModule);
                fileFormat.setMaxSize(2048L);
                fileFormat.setLimitOperate(limitOperate);
                fileFormat.setDemonstrateMode(DemonstrateModeEnum.close_model.getValue());
                fileFormat.setPageTurnMethod(PageTurnMethodEnum.CONTINUOUS_PAGE.getValue());
                fileFormat.setSourceViewMethod(sourceViewMethod);
                fileFormat.setProcessMethod(processMethod);
                fileFormat.setPdfConvertType(pdfConvertTyp);
                return fileFormat;
            }).collect(Collectors.toList());
            super.saveBatch(fileFormatList);

            log.info("初始化基础数据，文件格式数据，完成");
        }
    }
}
