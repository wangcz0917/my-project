package com.deskmedia.api.file;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.Datum;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.business.meeting.service.DatumService;
import com.deskmedia.business.meeting.service.MeetingDatumService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.mqtt.entity.IMqttFile;
import com.deskmedia.business.mqtt.service.IMqttFileService;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.enumer.FileFormatLimitOpt;
import com.deskmedia.enumer.FileFormatModel;
import com.deskmedia.enumer.FileFormatStatus;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.SM4Utils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/file")
public class FileApi extends BaseApi {

    @Autowired
    private AttachmentService attachmentService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private DatumService datumService;
    @Autowired
    private FileFormatService fileFormatService;
    @Autowired
    private FileUtils fileUtils;
    @Autowired
    private IMqttFileService imqttFileService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private LogCenterService logCenterService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @Value("${upload.root}")
    private String uploadRoot;

    @Log(title = "删除文件格式图片", event = LogEvent.file, module = MenuEnum.SYSTEM_MANAGE)
    @RequestMapping("/delFileFormatIco")
    public ResultBean delFileFormatImg(@RequestBody JSONObject jsonObject) {

        String originalImage = jsonObject.getString("originalImage");
        String thumbnailsImage = jsonObject.getString("thumbnailsImage");
        //原图文件名
        if (StringUtils.isNotBlank(jsonObject.getString("originalImage"))) {
            fileUtils.deleteFile(uploadRoot.concat(FilePathEnum.file_format_ico_path.getValue()).concat("/").concat(originalImage));
        }
        //缩略图文件名
        if (StringUtils.isNotBlank(thumbnailsImage)) {
            fileUtils.deleteFile(uploadRoot.concat(FilePathEnum.file_format_ico_path.getValue()).concat("/").concat(thumbnailsImage));
        }
        return new ResultBean();
    }


    //@Log(title = "下载文件资料", event = LogEvent.file, module = MenuEnum.SYSTEM_MANAGE)
    @RequestMapping("/download")
    public void download(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String datumId = String.valueOf(request.getParameter("datumId"));
        String meetingId= String.valueOf(request.getParameter("meetingId"));

        Datum datum = datumService.getById(datumId);
        //文件名
        String fileName = datum.getTitle();

        //文件保存地址
        String filePath = datum.getRealPath();

        //获取会议文件加密配置
        MeetingParamConfig.DatumEncryptConfig datumEncryptConfig = JSONObject.parseObject(paramConfigBusinessService.findValueOrEnumDefault(meetingId, MeetingParamConfig.DATUM_ENCRYPT_CONFIG), MeetingParamConfig.DatumEncryptConfig.class);


        MeetingDatum meetingDatum = meetingDatumService.getOne(new LambdaQueryWrapperX<MeetingDatum>().eq(MeetingDatum::getDatumId, datum.getPkid()));

        //下载临时文件到本地
        if (minioEnabled) {
            String realFilePath = uploadRoot + filePath;
            fileUtils.downMinioFile(realFilePath);
        }
        File file = new File(uploadRoot + filePath);

        //文件不存在
        if (!minioEnabled){
            if(!file.exists()){
                throw new OtherException("下载失败，文件不存在或处理失败！");
            }
        }

        //IE浏览器
        if (request.getHeader("User-Agent").toUpperCase().indexOf("MSIE") > 0) {
            fileName = URLEncoder.encode(fileName, "UTF-8");
        } else {

            fileName = new String(fileName.getBytes(StandardCharsets.UTF_8), "ISO8859-1");
        }

        StringBuffer detailedLog = new StringBuffer();
        detailedLog.append("会议名称："+meetingService.getById(meetingId).getMeetingName() +
                "(" + paramConfigSystemService.getMeetingEncryptName(meetingService.getById(meetingId).getEncryptLevel()) + ")");
        detailedLog.append("议题名称："+ meetingTopicService.getById(meetingDatum.getTopicId()).getTitle());
        detailedLog.append("资料名称:" + datum.getTitle() + "(" + paramConfigSystemService.getMeetingEncryptName(meetingDatum.getEncryptLevel()) + ")");

        logCenterService.insertLog(request, null, currSysUser().getPkid(), LogEvent.file, LogLevel.info.getValue(), MenuEnum.MEETING_MANAGE.getPermission(), "下载资料", detailedLog.toString());

        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;fileName=" + (fileName));

        // 得到应答输出流，并写入
        ServletOutputStream os = response.getOutputStream();

        BufferedInputStream bufferedInputStream = null;
        File decryptTempFile = new File(uploadRoot + filePath.concat(".decrypt"));

        try {

            //解密文件
            if(datumEncryptConfig != null && datumEncryptConfig.isEnable()){
                SM4Utils.decryptFile(SM4Utils.encryptMeetingDatumKey(meetingDatum.getPkid()).getBytes(), file, decryptTempFile, datumEncryptConfig);
                bufferedInputStream = new BufferedInputStream(new FileInputStream(decryptTempFile));

            }else{
                bufferedInputStream = new BufferedInputStream(new FileInputStream(file));
            }

            //IO流读取的位置
            int readIndex = 0;

            //一次读取10KB
            byte[] bufferByte = new byte[1024];

            while ((readIndex = bufferedInputStream.read(bufferByte))!=-1) {
                os.write(bufferByte, 0 , readIndex);
            }

            bufferedInputStream.close();
            os.flush();

        }catch (FileNotFoundException e){
            e.printStackTrace();

            String referer = request.getHeader("Referer");

            if (StrUtil.isNotEmpty(referer)) {

                //将提示信息储存到session中
                request.getSession().setAttribute("errorMsg", "下载失败，文件不存在");

                //重定向上一页
                response.sendRedirect(referer);

                os.flush();
            }
        }finally {
            os.close();
            //下载临时文件到本地
            if (minioEnabled) {
                if (file.isFile() && file.exists()) {
                    file.delete();
                }
            }
            FileUtil.del(decryptTempFile);
        }


    }


    @Log(title = "下载文件资料", event = LogEvent.file, module = MenuEnum.SYSTEM_MANAGE)
    @RequestMapping("/downloadFileByMQTTFileId")
    public void downloadFileByMQTTFileId(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String pkid = String.valueOf(request.getParameter("pkid"));
        if(pkid == null){
            return;
        }
        IMqttFile file = imqttFileService.getById(pkid);
        downloadFileByPathToName(file.getName(),file.getFilePath(),request,response);
    }

    //根据名称与路径下载文件(简单下载的公共方法)
    public void downloadFileByPathToName(String fileName,String uploadPath,HttpServletRequest request, HttpServletResponse response) throws IOException {
        //文件名
//        String fileName = request.getParameter("fileName");
        //upload路径：/UploadFile/...
//        String uploadPath= request.getParameter("path");
        if(StringUtils.isEmpty(fileName) || StringUtils.isEmpty(uploadPath)){
            return;
        }
        //文件保存地址
        String realFilePath = uploadRoot + uploadPath;
        //下载临时文件到本地
        if (minioEnabled) {
            fileUtils.downMinioFile(realFilePath);
        }
        File file = new File(realFilePath);
        //IE浏览器
        if (request.getHeader("User-Agent").toUpperCase().indexOf("MSIE") > 0) {
            fileName = URLEncoder.encode(fileName, "UTF-8");
        } else {
            fileName = new String(fileName.getBytes(StandardCharsets.UTF_8), "ISO8859-1");
        }
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;fileName=" + (fileName));
        // 得到应答输出流，并写入
        ServletOutputStream os = response.getOutputStream();
        BufferedInputStream bufferedInputStream = null;
        try {
            bufferedInputStream = new BufferedInputStream(new FileInputStream(file));
            //IO流读取的位置
            int readIndex = 0;
            //一次读取10KB
            byte[] bufferByte = new byte[1024];
            while ((readIndex = bufferedInputStream.read(bufferByte))!=-1) {
                os.write(bufferByte, 0 , readIndex);
            }
            bufferedInputStream.close();
            os.flush();
        }catch (FileNotFoundException e){
            e.printStackTrace();
            String referer = request.getHeader("Referer");
            if (StrUtil.isNotEmpty(referer)) {
                //将提示信息储存到session中
                request.getSession().setAttribute("errorMsg", "下载失败，文件不存在");
                //重定向上一页
                response.sendRedirect(referer);
                os.flush();
            }
        }finally {
            os.close();
            //下载临时文件到本地
            if (minioEnabled) {
                if (file.isFile() && file.exists()) {
                    file.delete();
                }
            }
        }
    }


    /**
     * 获取所有格式 的格式和限定的大小
     *
     * @return com.deskmedia.base.ResultBean
     * @author yhb
     * @date 2019/2/23 0022
     */
    @RequestMapping("/getAllFileFormats")
    public ResultBean getAllFileFormats() {
        // 查询所有格式的信息
        List<FileFormat> list = this.fileFormatService.list();
        // 筛选启用状态的格式
        list = list.stream().filter(fileFormat -> fileFormat.getStatus().equals(FileFormatStatus.normal.getValue())).collect(Collectors.toList());
        // 判空
        if (list == null || list.size() < 1) {
            return success("没有任何格式信息");
        }
        // 新建一个对象存放每个封装好的数据信息
        JSONArray jsonArray = new JSONArray();
        // 遍历每个对象 取所需值
        list.forEach(fileFormat -> {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("extension", fileFormat.getExtension());
            jsonObject.put("fileName", fileFormat.getName());
            jsonObject.put("fileStatus", fileFormat.getModel());
            // 取出对应文件类型的名称 如 图片，视频
            jsonObject.put("fileStatusName", FileFormatModel.getFormarName(fileFormat.getModel()));
            // 数据库默认单位MB，前端上传组件默认单位是KB
            jsonObject.put("maxSize", fileFormat.getMaxSize() * 1024);
            jsonArray.add(jsonObject);
        });
        return new ResultBean(jsonArray);
    }


    /**
     * 通过文件的类型查找文件的各类格式和信息
     *
     * @return com.deskmedia.base.ResultBean
     * @author yhb
     * @date 2019/2/22 0022
     */
    @RequestMapping("/getFileFormatsByModel")
    public ResultBean getFileFormatsByModel(@RequestBody List<Integer> params) {
        if (params == null || params.size() < 1) {
            return error("文件类型不能为空！");
        }
        // 根据枚举类的值查询所属文件类型
        List<FileFormat> list = this.fileFormatService.findFileFormatByModel(params);
        if (list == null || list.size() < 1) {
            return error("未找到该类型的文件");
        }
        // 筛选 启用状态 和上传权限  的格式
        list = list.stream().filter(fileFormat -> FileFormatLimitOpt.valitaOpt(fileFormat.getLimitOperate(), FileFormatLimitOpt.UPLOAD.getValue()) && fileFormat.getStatus().equals(FileFormatStatus.normal.getValue())).collect(Collectors.toList());

        // 创建两个对象，接收的格式，和限定的格式
        StringBuffer accept = new StringBuffer();
        StringBuffer format = new StringBuffer();
        // 打包成特定字符
        for (FileFormat thisFormat : list) {
            accept.append(".").append(thisFormat.getExtension()).append(",");
            format.append(thisFormat.getExtension()).append(",");
        }
        format.deleteCharAt(format.length() - 1);
        accept.deleteCharAt(accept.length() - 1);

        // 打包成json
        JSONObject jsonObject = new JSONObject();

        jsonObject.put("accept", accept);
        jsonObject.put("format", format);

        return new ResultBean(jsonObject);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 保存文件格式图片
     *
     * @param file
     * @return com.deskmedia.base.ResultBean
     * @Author:guoxiongxiong hhuangqiang
     * @Date:2018/9/6 9:48
     */
    @Log(title = "保存文件格式图片", event = LogEvent.file, module = MenuEnum.SYSTEM_MANAGE)
    @RequestMapping("/uploadystemFileFormatIco")
    public ResultBean uploadFileFormatImg(@RequestParam(required = false) MultipartFile file) {
        Map<String, String> result = new HashMap<>();
        try (InputStream inputStream = file.getInputStream()) {

            String originalFilename = file.getOriginalFilename();

            String suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);

            //原图上传
            String originalImage = attachmentService.upload(inputStream, suffix, uploadRoot + FilePathEnum.file_format_ico_path.getValue());
            //生成缩略图
            String thumbnailsImage = fileUtils.generateThumbnails(inputStream, originalFilename, uploadRoot + FilePathEnum.file_format_ico_path.getValue());
            result.put("originalImage", originalImage);
            result.put("thumbnailsImage", thumbnailsImage);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ResultBean(result);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 保存会议模板信息
     *
     * @param file
     * @return com.deskmedia.base.ResultBean
     * @Author:chenjiacheng
     * @Date:2018/9/6 9:48
     */
    @Log(title = "保存会议模板信息", event = LogEvent.file, module = MenuEnum.SYSTEM_MANAGE)
    @RequestMapping("/uploadMeetingTemplateIco")
    public ResultBean uploadImg(@RequestParam(required = false) MultipartFile file) {

        String url = null;

        try (InputStream inputStream = file.getInputStream()) {

            String originalFilename = file.getOriginalFilename();

            String suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);

            url = attachmentService.upload(inputStream, suffix, uploadRoot + FilePathEnum.layout_template_path.getValue());

            url = FilePathEnum.layout_template_path.getValue() + "/" + url;

        } catch (Exception e) {
            throw new OtherException("上传模板图标失败", e);
        }

        return new ResultBean(url);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 保存文件格式图片
     *
     * @param file
     * @return com.deskmedia.base.ResultBean
     * @Author:guoxiongxiong
     * @Date:2018/9/6 9:48
     */
    @Log(title = "保存文件格式图片", event = LogEvent.file, module = MenuEnum.SYSTEM_MANAGE)
    @RequestMapping("/uploadystemLayoutTemplateIco")
    public ResultBean uploadLayoutTemplateImg(@RequestParam(required = false) MultipartFile file) {

        String url;

        //文件不能为空
        if (file == null) {
            throw new OtherException("文件不能为空");
        }

        try (InputStream inputStream = file.getInputStream()) {

            String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);

            //验证格式 只能是图片类型
            if (!Arrays.asList(FileUtils.IMAGE_EXTENSION).contains(ext)) {
                throw new OtherException("只能上传图片类型的文件");
            }

            String originalFilename = file.getOriginalFilename();

            String suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);

            url = attachmentService.upload(inputStream, suffix, uploadRoot + FilePathEnum.layout_template_path.getValue());

        } catch (OtherException otherException) {

            throw otherException;

        } catch (Exception e) {

            throw new OtherException("上传模板背景失败", e);
        }

        return new ResultBean(FilePathEnum.layout_template_path.getValue() + "/" + url);
    }



    /**
     * Created with IntelliJ IDEA.
     * Description: 保存文件格式图片
     *
     * @param file
     * @return com.deskmedia.base.ResultBean
     * @Author:guoxiongxiong
     * @Date:2018/9/6 9:48
     */
    @Log(title = "保存会议图标图片", event = LogEvent.file, module = MenuEnum.SYSTEM_MANAGE)
    @RequestMapping("/uploadMeetingImg")
    public ResultBean uploadMeetingImg(@RequestParam(required = false) MultipartFile file) {

        String url;

        //文件不能为空
        if (file == null) {
            throw new OtherException("文件不能为空");
        }


        try (InputStream inputStream = file.getInputStream()) {

            String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);

            //验证格式 只能是图片类型
            if (!Arrays.asList(FileUtils.IMAGE_EXTENSION).contains(ext)) {
                throw new OtherException("只能上传图片类型的文件");
            }

            url = attachmentService.upload(inputStream, ext, uploadRoot + FilePathEnum.meeting_template_ico_path.getValue());

        } catch (OtherException otherException) {

            throw otherException;

        } catch (Exception e) {

            throw new OtherException("上传会议图标图片失败", e);
        }

        return new ResultBean(FilePathEnum.meeting_template_ico_path.getValue() + "/" + url);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 上传会议室布局图
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/19 15:37
     */
    @Log(title = "上传会议室布局图", event = LogEvent.file, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/uploadRoomScene")
    public ResultBean uploadRoomScene(String roomNo, @RequestParam(required = false) MultipartFile file) {
        ResultBean result = new ResultBean();
        if (file == null) {
            return error("文件不能为空！");
        }

        //当前操作的会议室
        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        if(boardroom == null){
            return error("未获取到会议室信息");
        }

        try (InputStream inputStream = file.getInputStream()) {
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
            String newName = attachmentService.upload(inputStream, suffix, uploadRoot + FilePathEnum.node_layout_background.getValue());
            String fullPath = FilePathEnum.node_layout_background.getValue() + "/" + newName;
            boardroom.setLayoutBackgroundPath(fullPath);
            boardroomService.updateById(boardroom);

        } catch (Exception e) {
            throw new OtherException("上传会议室布局图服务执行出错！", e);
        }

        return result;
    }

    /**
     * 选择资料选择人员发送邮件
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yangaodi
     * @date 2022/4/18 11:16:26
     */
    @Log(title = "发送邮件", event = LogEvent.file, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/sendMail")
    public ResultBean sendMail(@RequestBody JSONObject params) {
        // 获取资料id集合数据
        List<String> datumIdList = Optional.ofNullable(params.getJSONArray("datumIdList")).orElseGet(JSONArray::new).toJavaList(String.class);
        // 资料id集合不能为空
        if (CollectionUtils.isEmpty(datumIdList)) {
            // 为空抛出异常
            throw new OtherException("资料id数据不能为空！");
        }
        // 获取人员id集合数据
        List<String> userIdList = Optional.ofNullable(params.getJSONArray("userIdList")).orElseGet(JSONArray::new).toJavaList(String.class);
        // 人员id集合不能为空
        if (CollectionUtils.isEmpty(userIdList)) {
            // 为空抛出异常
            throw new OtherException("资料id数据不能为空！");
        }
        // 文件发送邮件给对应的人员
        boolean isSend = datumService.fileSendMailGiveUser(uploadRoot, datumIdList, userIdList);
        // 返回数据
        return new ResultBean(isSend);
    }

}
