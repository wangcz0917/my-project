package com.slicing.api;


import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.slicing.core.HTMLConvertInfo;
import com.slicing.core.ToHTMLResult;
import com.slicing.exception.OtherException;
import com.slicing.utils.SlicingConstKit;
import com.slicing.utils.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;

@RestController
@RequestMapping("/ppttohtml")
public class PptToHtmlApi {

    private final static Logger logger = LoggerFactory.getLogger(PptToHtmlApi.class);
    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @PostMapping()
    public JSONObject ppttohtml( @RequestBody String param) {

        String uploadRoot = "";
        try {
            logger.info("传入的参数：" + param);

            //将参数转为JSON对象
            JSONObject paramJson = JSONObject.parseObject(param);

            //文件上传根路径
            String uploadRootPath = paramJson.getString("uploadRootPath");
            uploadRoot = uploadRootPath;
            //切图存放路径
            String htmlFolderPath = paramJson.getString("slicingFolderPath");

            //需要切图的文件信息
            JSONArray convertFiles = paramJson.getJSONArray("slicingFiles");
            Integer htmlHiget = paramJson.getInteger("htmlHiget");
            Integer htmlwidth = paramJson.getInteger("htmlwidth");

            //回调地址
            String callbakUrl = paramJson.getString("P2HcallbackUrl");

            if(StrUtil.isEmpty(callbakUrl)){
                throw new OtherException("未获取到回调地址，请检查参数");
            }

            //判断切图文件列表是否为空
            if (convertFiles.isEmpty()) {
                throw new OtherException("未获取到需要转换的文件，请检查文件列表参数：convertFiles");
            }

            convertFiles.forEach(v -> {

                JSONObject fileJson = (JSONObject) v;

                String meetingId = fileJson.getString("meetingId");

                String fileNameTemp = fileJson.getString("fileName");

                String fileName = fileNameTemp.substring(0, fileNameTemp.lastIndexOf("."));

                String fileSuffix = fileNameTemp.substring(fileNameTemp.lastIndexOf(".") + 1);

                //会议资料ID (tMeetingDatum表主键)
                String meetingDatumId = fileJson.getString("meetingDatumId");

                //小写文件后缀
                String fileSuffixLowerCase = fileSuffix.toLowerCase();

                String tempPath = StrUtil.concat(true, htmlFolderPath, "/", meetingId, "/", fileName);

                //拼装源文件相对路径
                String sourceFilePath = StrUtil.concat(true, tempPath, "/", fileName, ".", fileSuffix);

                if (ArrayUtil.contains(SlicingConstKit.PPT_TO_HTML_SUFFIX, fileSuffixLowerCase)) {

                    //创建切图信息
                    HTMLConvertInfo htmlConvertInfo = new HTMLConvertInfo(uploadRootPath, sourceFilePath, fileName, fileSuffix, meetingDatumId,callbakUrl,tempPath,htmlHiget,htmlwidth);

                    if (minioEnabled){
                        fileUtils.downMinioFile(htmlConvertInfo.getUploadRootPath()+htmlConvertInfo.getSourceFilePath());
                    }
                    // 开启转换
                    //htmlConvertInfo = PPT2HTMLProcess.convertHtml(htmlConvertInfo);
                    //上传minio文件夹，包括全部文件
                    if (minioEnabled){
                        fileUtils.saveFolder(htmlConvertInfo.getHtmlFolderPath());
                    }
                    if(!htmlConvertInfo.getHtmlFolderPath().isEmpty()){
                        //回调切图信息
                        HttpUtil.post(htmlConvertInfo.getCallbakUrl(), JSONObject.toJSONString(ToHTMLResult.success(htmlConvertInfo.getMeetingDatumId(), htmlConvertInfo.getHtmlFolderPath())), SlicingConstKit.CALLBACK_TIMEOUT);

                    }else{
                        //回调切图信息
                        HttpUtil.post(htmlConvertInfo.getCallbakUrl(), JSONObject.toJSONString(ToHTMLResult.error(htmlConvertInfo.getMeetingDatumId(),htmlConvertInfo.getMessage(),htmlConvertInfo.getHtmlFolderPath())), SlicingConstKit.CALLBACK_TIMEOUT);
                    }
                    if (minioEnabled){
                        try {
                            File newFile = FileUtil.newFile(htmlConvertInfo.getUploadRootPath()+htmlConvertInfo.getSourceFilePath());
                            FileUtils.deleteLocalFolder(newFile.getParent());
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                }
            });

        } catch (JSONException e) {

            logger.error("将参数转为JSON数据失败，请检查参数是否符合JSON格式", e);
        }

        return new JSONObject();
    }


}
