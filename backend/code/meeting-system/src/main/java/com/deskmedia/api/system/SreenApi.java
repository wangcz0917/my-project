package com.deskmedia.api.system;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.*;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.system.entity.SystemFont;
import com.deskmedia.business.system.service.SystemFontService;
import com.deskmedia.enumer.*;
import com.deskmedia.dto.TablePlateInfoDTO;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.mapper.MeetingTopicMapper;
import com.deskmedia.business.meeting.mapper.TopicUserMapper;
import com.deskmedia.business.meeting.entity.MeetingLayoutTemp;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateDetail;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateScheme;
import com.deskmedia.business.screenlayout.service.LayoutTemplateDetailService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateSchemeService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.meeting.service.impl.MeetingLayoutTempServiceImpl;
import com.deskmedia.enumer.config.BoardroomParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.UUIDUtils;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description:  前后屏模板管理
 *
 * @Author:guoxiongxiong
 * @Date:10:03 2018/9/19
 */
@RestController
@RequestMapping("/sreen")
public class SreenApi extends BaseApi {
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private LayoutTemplateDetailService layoutTemplateDetailService;
    @Autowired
    private LayoutTemplateSchemeService layoutTemplateSchemeService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private MeetingLayoutTempServiceImpl meetingLayoutTempService;
    @Autowired
    private MeetingTopicMapper meetingTopicMapper;
    @Autowired
    private TopicUserMapper topicUserMapper;
    @Autowired
    private SystemFontService systemFontService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;


    @Value("${upload.root}")
    private String rootPath;

    @Value("${upload.url}")
    private String uploadUrl;
    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    /**
     * Created with IntelliJ IDEA.
     * Description: 前后屏模板列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     * @Author:guoxiongxiong
     */
    @Log(title = "前后屏模板列表", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/list")
    public ResultBean list(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");

        //只查询管理员创建的模板
        params.put("createType", ConstKit.DEFAULT_TYPE_ONE);
        IPage<LayoutTemplate> IPage = layoutTemplateService.findLayoutTemplatePage(params, pageNo, pageSize);
        if (IPage.getRecords() != null && IPage.getRecords().size() > 0) {
            for (LayoutTemplate layoutTemplate : IPage.getRecords()) {
                if (!StringUtils.isEmpty(layoutTemplate.getPkid())) {
                    layoutTemplate.setPreviewImg(FilePathEnum.layout_template_preview_path.getValue() + layoutTemplate.getPkid() + ".jpg");
                    // 附加访问ip地址数据
                    layoutTemplate.setUploadUrl(uploadUrl);
                }
            }
        }
        return new ResultBean(IPage);
    }

    /**
     * 获取前屏与墨水屏的模板数据
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author YangAoDi
     * @date 2019/8/9 13:40
     */
    @Log(title = "前后屏模板列表", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/screenTemplate")
    public ResultBean screenTemplate(@RequestBody JSONObject params) {
        //只查询管理员创建的模板
        params.put("createType", ConstKit.DEFAULT_TYPE_ONE);
        int screenTemplatePageNo = params.getIntValue("pageNo");
        int screenTemplatePageSize = params.getIntValue("pageSize");
        IPage<LayoutTemplate> screenTemplateIPage = layoutTemplateService.findScreenTemplatePage(params, screenTemplatePageNo, screenTemplatePageSize);
        if (screenTemplateIPage.getRecords() != null && screenTemplateIPage.getRecords().size() > 0) {
            for (LayoutTemplate layoutTemplate : screenTemplateIPage.getRecords()) {
                if (!StringUtils.isEmpty(layoutTemplate.getPkid())) {
                    layoutTemplate.setPreviewImg(FilePathEnum.layout_template_preview_path.getValue() + layoutTemplate.getPkid() + ".jpg");
                    // 附加访问ip地址数据
                    layoutTemplate.setUploadUrl(uploadUrl);
                }
            }
        }
        return new ResultBean(screenTemplateIPage);
    }

    /**
     * 参数配置获取所有前屏数据
     *
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019/11/6
     */
    @PostMapping("/beforeScreenTemplate")
    public ResultBean beforeScreenTemplate() {
        //只查询管理员创建的模板
//        LayoutTemplate layoutTemplate = new LayoutTemplate();
//        layoutTemplate.setCreateType(ConstKit.DEFAULT_TYPE_ONE);
//        layoutTemplate.setTempType(LayoutTemplateTypeEnum.front.getValue());
        return new ResultBean(layoutTemplateService.list(new LambdaQueryWrapperX<LayoutTemplate>()
                .eq(LayoutTemplate::getCreateType, ConstKit.DEFAULT_TYPE_ONE)
                .eq(LayoutTemplate::getTempType, LayoutTemplateTypeEnum.front.getValue())));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议的前后屏模板列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/12/19 10:55
     * @Author:chenjh
     */
    @PostMapping("/getlayouttempsbymeetingid")
    public ResultBean getlayouttempsbymeetingid(@RequestBody JSONObject params) {
        String meetingId = params.getString("meetingId");
        if (StringUtils.isEmpty(meetingId)) {
            throw new OtherException("缺少必要参数");
        }
        return new ResultBean(layoutTemplateService.findLayoutTemplateByMeetingId(meetingId));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 增加或修改前后屏模板
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/12/10 10:55
     * @Author:chenjiahui
     */
    @Log(title = "增加或修改前后屏模板", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/addOrEditSreen")
    public ResultBean addOrEditSreen(@RequestBody JSONObject params) {
        //返回对象
        ResultBean result = new ResultBean();
        //模板信息
        //模板背景存放的地址
        String backgroundimg = params.getString("backgroundimg");
        //模板名称
        String tempname = params.getString("tempname");
        //模板的创建人的id
        Integer createtype = params.getInteger("createtype");
        //是否默认 0：否 1：是
        Integer isdefault = params.getInteger("LTisdefault");
        //是否保密
        Integer issecret = params.getInteger("issecret");
        //模板的id
        String pkid = params.getString("pkid");
        //模板展现元素
        Integer showelementcolll = params.getInteger("showelementcolll");
        //模板的类型 1：前屏 2：后屏 3：大屏 4：墨水屏
        Integer temptype = params.getInteger("temptype");

        // 编辑模板时前端直接跳过图片页面会导致backgroundimg为空
        if (pkid != null) {
            LayoutTemplate findTemplate = layoutTemplateService.getById(pkid);
            backgroundimg = StringUtils.isEmpty(backgroundimg) ? findTemplate.getBackgroundImg() : backgroundimg;
        }

        if (StringUtils.isEmpty(backgroundimg) || StringUtils.isEmpty(temptype)) {
            throw new OtherException("缺少必要参数");
        }
        //信息存入模板对象中
        LayoutTemplate layoutTemplate = new LayoutTemplate();
        layoutTemplate.setBackgroundImg(backgroundimg);
        layoutTemplate.setTempName(tempname);
        if (StringUtils.isEmpty(createtype)) {
            createtype = 1;
        }
        layoutTemplate.setCreateType(createtype);
        layoutTemplate.setIsDefault(isdefault);
        layoutTemplate.setIsSecret(issecret);
        layoutTemplate.setPkid(pkid);
        layoutTemplate.setShowElementColll(showelementcolll);
        layoutTemplate.setTempType(temptype);
        //方案信息
        //设置的模板信息
        JSONArray TempSchemes = params.getJSONArray("TempScheme");
        if (TempSchemes.size() > 0) {
            layoutTemplateService.addOrEditSreen(TempSchemes, layoutTemplate, rootPath, FilePathEnum.layout_template_background_path.getValue(), FilePathEnum.layout_template_preview_path.getValue(), FilePathEnum.layout_template_path.getValue(), uploadUrl);
            // 判断模板的类型属于前屏需要刷新的数据
            if (layoutTemplate.getTempType().equals(LayoutTemplateTypeEnum.front.getValue())
                    || layoutTemplate.getTempType().equals(LayoutTemplateTypeEnum.ink.getValue())
                    || layoutTemplate.getTempType().equals(LayoutTemplateTypeEnum.linux.getValue())) {
                // 查询关联的会议重新刷新前屏数据
                List<MeetingLayoutTemp> meetingLayoutTemps = meetingLayoutTempService.list(new LambdaQueryWrapperX<MeetingLayoutTemp>()
                        .eq(MeetingLayoutTemp::getTemplateId, layoutTemplate.getPkid()));
                // 所有选中模板的会议下刷新前屏数据
                for (MeetingLayoutTemp meetingLayoutTemp : meetingLayoutTemps) {
                    // 会议id
                    String meetingId = meetingLayoutTemp.getMeetingId();
                    // 查询正在进行的议题没有则默认排序第一个数据
                    MeetingTopic topic = meetingTopicMapper.findProceedTmeetingtopic(meetingId);
                    // 议题id
                    String topicId = topic.getPkid();
                    // 查询议题人员
                    List<TopicUser> topicUsers = topicUserMapper.findTopicUserByMeetingIdAndTopicIdAndUserId(meetingId, topicId, null);
                    // 判断议题人员数据不为空
                    if (topicUsers.size() > 0) {
                        // 创建新的单线程执行器
                        ExecutorService singleThreadExecutor = Executors.newSingleThreadExecutor();
                        // 开始执行
                        singleThreadExecutor.execute(() -> {
                            // 生成人员前后屏
                            layoutTemplateService.createLayoutTemp(topicUsers, new ArrayList<>(), meetingId, topicId, FilePathEnum.layout_template_path.getValue(), rootPath, uploadUrl);
                        });
                        // 关闭
                        singleThreadExecutor.shutdown();
                    }
                }
            }
        }
        return result;
    }


    @Log(title = "删除前后屏模板", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/delete")
    public ResultBean deleteLayoutTemplateByID(@RequestBody JSONObject params) {
        String deleteId = params.getString("deleteId");
        // 判空
        if (StrUtil.isEmpty(deleteId)) {
            return error("请选择需要删除项！");
        }
        String[] deleteIdArray = deleteId.split(",");
        ArrayList<String> deleteIdList = new ArrayList<String>();
        Collections.addAll(deleteIdList, deleteIdArray);
        // 遍历对象
        for (String obj : deleteIdList) {
            // 查询
            LayoutTemplate layoutTemplate = this.layoutTemplateService.getById(obj);
            // 判断
            if (layoutTemplate.getIsDefault() == ConstKit.DEFAULT_TYPE_ONE) {
                return error("默认项无法删除");
            }
        }
        // 删除
        layoutTemplateService.delAll(deleteIdList);
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取前后屏布局模板
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/12/10 10:55
     * @Author:chenjiahui
     */
    @Log(title = "获取前后屏布局模板", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/getLayoutTempAllByTempId")
    public ResultBean getLayoutTempAllByTempId(@RequestBody JSONObject params) throws Exception {
        String layoutID = params.getString("layoutID");
        JSONObject layoutTemplateJson = new JSONObject();
        LayoutTemplate layoutTemplate = layoutTemplateService.getLayoutTempAllByTempId(layoutID);
        List<Integer> showElementList = new ArrayList<>();
        Integer showelementcolll = layoutTemplate.getShowElementColll();
        if(showelementcolll != 0){
            for (ShowElementColll value : ShowElementColll.values()) {
                if((value.getValue() & showelementcolll) == value.getValue()){
                    showElementList.add(value.getValue());
                }
            }
        }



        try {
            if (minioEnabled){
                fileUtils.downMinioFile(rootPath + layoutTemplate.getBackgroundImg());
            }
            FileInputStream fileInputStream = new FileInputStream(rootPath + layoutTemplate.getBackgroundImg());
            BufferedImage bufferedImage = ImageIO.read(fileInputStream);
            int dpiType;
            switch (bufferedImage.getWidth()) {
                case 640: {
                    dpiType = DpiTypeEnum.INK.getValue();
                }
                break;
                case 1024: {
                    dpiType = DpiTypeEnum.TABLE_PLATE2.getValue();
                }
                break;
                case 1280: {
                    dpiType = DpiTypeEnum.TABLE_PLATE3.getValue();
                }
                break;
                case 1920: {
                    dpiType = DpiTypeEnum.STANDARD.getValue();
                }
                break;
                case 1080: {
                    dpiType = DpiTypeEnum.Por_Trait.getValue();
                }
                break;
                default: {
                    dpiType = DpiTypeEnum.TABLE_PLATE1.getValue();
                }
                break;
            }


            JSONArray layoutTemplateSchemeArray = new JSONArray();
            List<LayoutTemplateScheme> layoutTemplateSchemeList = Optional.ofNullable(layoutTemplate.getLayoutTemplateSchemeList()).orElseGet(ArrayList::new);
            for (LayoutTemplateScheme layoutTemplateScheme : layoutTemplateSchemeList) {
                JSONArray layoutTemplateSchemeDetailArray = new JSONArray();
                List<LayoutTemplateDetail> layoutTemplateDetailList = Optional.ofNullable(layoutTemplateScheme.getLayoutTemplateDetails()).orElseGet(ArrayList::new);

                //获取方案详细字体列表
                Map<String, SystemFont> systemFontMap = systemFontService.getMapByIds(layoutTemplateDetailList.stream().map(LayoutTemplateDetail::getSystemFontId).collect(Collectors.toSet()));

                for (LayoutTemplateDetail layoutTemplateDetail : layoutTemplateDetailList) {
                    SystemFont systemFont = Optional.ofNullable(systemFontMap.get(layoutTemplateDetail.getSystemFontId())).orElseGet(SystemFont::new);

                    JSONObject layoutTempDetailJson = new JSONObject();
                    layoutTempDetailJson.put("rowpitch", layoutTemplateDetail.getRowPitch());
                    layoutTempDetailJson.put("elewidth", layoutTemplateDetail.getElementWidth());
                    layoutTempDetailJson.put("textcolor", layoutTemplateDetail.getTextColor());
                    layoutTempDetailJson.put("eleheight", layoutTemplateDetail.getElementHeight());
                    layoutTempDetailJson.put("schemeid", layoutTemplateDetail.getSchemeId());
                    layoutTempDetailJson.put("elestartpoint", layoutTemplateDetail.getElementStartPoint());
                    layoutTempDetailJson.put("sort", layoutTemplateDetail.getSort());
                    layoutTempDetailJson.put("elementtype", layoutTemplateDetail.getElementType());
                    layoutTempDetailJson.put("TDpkid", layoutTemplateDetail.getPkid());
                    layoutTempDetailJson.put("wordwrap", layoutTemplateDetail.getWordWrap());
                    layoutTempDetailJson.put("textsize", layoutTemplateDetail.getTextSize());
                    layoutTempDetailJson.put("horizontalalign", layoutTemplateDetail.getHorizontalAlign());
                    layoutTempDetailJson.put("tempid", layoutTemplateDetail.getTemplateId());
                    layoutTempDetailJson.put("message", layoutTemplateDetail.getTextContent());
                    layoutTempDetailJson.put("verticalalign", layoutTemplateDetail.getVerticalAlign());
                    layoutTempDetailJson.put("systemFontId", systemFont.getPkid());
                    layoutTempDetailJson.put("fontName", systemFont.getFontName());
                    layoutTempDetailJson.put("fontFamilyName", systemFont.getFontFamilyName());
                    layoutTemplateSchemeDetailArray.add(layoutTempDetailJson);
                }

                JSONObject layoutTemplateSchemeJson = new JSONObject();
                layoutTemplateSchemeJson.put("tsid", layoutTemplateScheme.getPkid());
                layoutTemplateSchemeJson.put("fname", layoutTemplateScheme.getName());
                layoutTemplateSchemeJson.put("elenum", layoutTemplateScheme.getElementNum());
                layoutTemplateSchemeJson.put("LayoutTempDetailList", layoutTemplateSchemeDetailArray);
                layoutTemplateSchemeJson.put("isdefault", layoutTemplateScheme.getIsDefault());
                layoutTemplateSchemeArray.add(layoutTemplateSchemeJson);
            }

            layoutTemplateJson.put("pkid", layoutTemplate.getPkid());
            layoutTemplateJson.put("temptype", layoutTemplate.getTempType());
            layoutTemplateJson.put("showelementcolll", showElementList);
            layoutTemplateJson.put("tempname", layoutTemplate.getTempName());
            layoutTemplateJson.put("LTisdefault", layoutTemplate.getIsDefault());
            layoutTemplateJson.put("backgroundimg", layoutTemplate.getBackgroundImg());
            layoutTemplateJson.put("createtype", layoutTemplate.getCreateType());
            layoutTemplateJson.put("width", bufferedImage.getWidth());
            layoutTemplateJson.put("height", bufferedImage.getHeight());
            layoutTemplateJson.put("dpiType", dpiType);
            layoutTemplateJson.put("TempScheme", layoutTemplateSchemeArray);

        } catch (Exception e) {
            e.printStackTrace();
            layoutTemplateJson.put("is1024", false);
        }finally {
            if (minioEnabled){
                if (minioEnabled){
                    File file = new File(rootPath + layoutTemplate.getBackgroundImg());
                    if (file.isFile() && file.exists()){
                        file.delete();
                    }
                }
            }
        }
        // 附加访问ip地址数据
        layoutTemplateJson.put("uploadUrl", uploadUrl);
        return new ResultBean(layoutTemplateJson);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取前后屏模板列表
     *
     * @Author:chenjiacheng
     * @Date:2018/11/14 9:56
     */
    @PostMapping("/all")
    public ResultBean getBeforeSreen(@RequestBody JSONObject params) {

        //模板类型 1:前屏,2:后屏
        Integer tempType = params.getInteger("tempType");
        List<Integer> tempTypes = new ArrayList<>();
        // 判断模板类型为空时不穿入任何数据，查询所有模板
        if (tempType == null) {
        } else if (tempType == 1) {
            // 前屏添加墨水屏和linux桌牌
            tempTypes.add(LayoutTemplateTypeEnum.front.getValue());
            tempTypes.add(LayoutTemplateTypeEnum.ink.getValue());
            tempTypes.add(LayoutTemplateTypeEnum.linux.getValue());
        } else {
            tempTypes.add(tempType);
        }
        List<LayoutTemplate> layoutTemplates = layoutTemplateService.queryLayoutTempByTempTypes(tempTypes);

        if (layoutTemplates.size() > 0) {
            for (LayoutTemplate layoutTemplate : layoutTemplates) {
                if (!StringUtils.isEmpty(layoutTemplate.getPkid())) {
                    layoutTemplate.setPreviewImg(FilePathEnum.layout_template_preview_path.getValue() + layoutTemplate.getPkid() + ".jpg");
                }
            }
        }
        return new ResultBean(layoutTemplates);
    }

    /**
     * 上传桌牌背景图片
     *
     * @return Path
     */
    @RequestMapping("UpImg")
    public ResultBean UpImg(@RequestParam(required = false) MultipartFile[] imgfile, Integer TempType) {
        boolean linux = TempType == com.deskmedia.enumer.LayoutTemplateTypeEnum.linux.getValue() ||  TempType == com.deskmedia.enumer.LayoutTemplateTypeEnum.front.getValue() || LayoutTemplateTypeEnum.new_front.getValue().equals(TempType);
        Map map = new HashMap();
        String Path = "";
        String url = "";
        //桌牌背景大小
        Integer width = 0;
        Integer height = 0;
        if (StringUtils.isEmpty(TempType)) {
            throw new OtherException("缺少必要参数");
        }
        try {
            if (null != imgfile) {
                if (imgfile.length == 0) {
                    throw new OtherException("出错了,未上传文件");
                } else {
                    String format = linux ? "JPG" : "PNG";
                    MultipartFile pic = imgfile[0];
                    // 获取图片原始文件名
                    String originalFilename = pic.getOriginalFilename();
                    String name = UUIDUtils.getUUID();
                    // 获取上传图片的扩展名
                    String extension = linux ? "jpg" : FilenameUtils.getExtension(originalFilename);
                    // 图片上传的相对路径（因为相对路径放到页面上就可以显示图片）
                    Path = FilePathEnum.layout_template_background_path.getValue();
                    // 图片上传的绝对路径
                    url = rootPath + Path;
                    File dir = new File(url);
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    // 上传图片
                    try {
                        url += name + "." + extension;
                        Path += name + "." + extension;
                        pic.transferTo(new File(url).getAbsoluteFile());
                        BufferedImage srcImage = ImageIO.read(new File(url));
                        int dpiType;
                        // 根据类型和图片分辨率来设置分辨率类型
                        switch (TempType) {
                            case 1: {
                                if (srcImage.getWidth() == 1280 && srcImage.getHeight() == 800) {
                                    width = 1280;
                                    height = 800;
                                    dpiType = DpiTypeEnum.TABLE_PLATE3.getValue();
                                } else if (srcImage.getWidth() == 1024 && srcImage.getHeight() == 600) {
                                    width = 1024;
                                    height = 600;
                                    dpiType = DpiTypeEnum.TABLE_PLATE2.getValue();
                                } else {
                                    width = 800;
                                    height = 480;
                                    dpiType = DpiTypeEnum.TABLE_PLATE1.getValue();
                                }
                            }
                            break;
                            case 2:
                            case 3: {
                                width = 1920;
                                height = 1080;
                                dpiType = DpiTypeEnum.STANDARD.getValue();
                            }
                            break;
                            case 4: {
                                width = 640;
                                height = 384;
                                dpiType = DpiTypeEnum.INK.getValue();
                            }
                            break;
                            case 5: {
                                if (srcImage.getWidth() == 1280 && srcImage.getHeight() == 800) {
                                    width = 1280;
                                    height = 800;
                                    dpiType = DpiTypeEnum.TABLE_PLATE3.getValue();
                                } else {
                                    width = 1024;
                                    height = 600;
                                    dpiType = DpiTypeEnum.TABLE_PLATE2.getValue();
                                }
                            }
                            break;
                            case 6: {
                                width = 1080;
                                height = 1920;
                                dpiType = DpiTypeEnum.Por_Trait.getValue();
                            }
                            break;
                            // WIFI墨水屏类型
                            case 13: {
                                if (srcImage.getWidth() == 640 && srcImage.getHeight() == 384) {
                                    width = 640;
                                    height = 384;
                                    dpiType = DpiTypeEnum.WIFI_INK640x384.getValue();
                                } else {
                                    width = 800;
                                    height = 480;
                                    dpiType = DpiTypeEnum.WIFI_INK800x480.getValue();
                                }
                                break;
                            }

                            // 有线墨水屏类型
                            case 14: {
                                width = 800;
                                height = 480;
                                dpiType = DpiTypeEnum.WIFI_INK800x480.getValue();
                                break;
                            }

                            default: {
                                width = 800;
                                height = 600;
                                dpiType = DpiTypeEnum.TABLE_PLATE1.getValue();
                            }
                        }
                        map.put("width", srcImage.getWidth());
                        map.put("height", srcImage.getHeight());
                        map.put("dpiType", dpiType);

                        ImageIO.write(this.zoomImage(url, srcImage.getWidth(), srcImage.getHeight()), format, new File(url));
                        if (minioEnabled){
                            fileUtils.saveFile(new FileInputStream(url), url);
                        }
                    } catch (IOException e) {
                        throw new OtherException("出错了" + e.getMessage());
                    }finally {
                        if (minioEnabled){
                            File file = new File(url);
                            if (file.isFile() && file.exists()){
                                file.delete();
                            }
                        }
                    }
                }
            } else {
                throw new OtherException("请选择文件");
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new OtherException("图片录入出错，失败原因：" + e.getMessage() + ".");
        }
        map.put("img", Path);
        // 附加访问ip地址数据
        map.put("uploadUrl", uploadUrl);
        return new ResultBean(map);
    }

    /**
     * @param src              原始图像
     * @param toWidth,toHeight
     * @return 返回处理后的图像
     */
    public BufferedImage zoomImage(String src, int toWidth, int toHeight) {

        BufferedImage result = null;

        try {
            File srcfile = new File(src);
            if (!srcfile.exists()) {
                System.out.println("文件不存在");
                return result;
            }

            String filename = srcfile.getName();
            String[] strArray = filename.split("\\.");
            String suffix = strArray[strArray.length - 1];

            BufferedImage im = ImageIO.read(srcfile);

            /* 新生成结果图片 */
            result = new BufferedImage(toWidth, toHeight,
                    BufferedImage.TYPE_INT_RGB);

            if ("jpg".equalsIgnoreCase(suffix)) {
                result.createGraphics().drawImage(im, 0, 0, Color.WHITE, null);
            } else {
                // 设置透明度
                // ----------  增加下面的代码使得背景透明  -----------------
                Graphics2D g2d = result.createGraphics();
                result = g2d.getDeviceConfiguration().createCompatibleImage(toWidth, toHeight, Transparency.TRANSLUCENT);
                g2d = result.createGraphics();
                // ----------  背景透明代码结束  -----------------
                g2d.drawImage(
                        im.getScaledInstance(toWidth, toHeight,
                                Image.SCALE_SMOOTH), 0, 0, null);
            }


        } catch (Exception e) {
            System.out.println("创建缩略图发生异常" + e.getMessage());
            return result;
        }

        return result;

    }

    @PostMapping("sendBackground")
    public ResultBean sendBackground(@RequestBody JSONObject params) {
        String id = params.getString("pkid");
        if (!BaseEntity.validPrimaryKey(id)) {
            throw new OtherException("Id不为空");
        }
        String roomNo = params.getString("roomNo");
        if (org.apache.commons.lang3.StringUtils.isBlank(roomNo)) {
            return error("获取会议室编号失败");
        }
        LayoutTemplate layoutTemplate = layoutTemplateService.getById(id);
        // 查找桌牌图片
        String imagePath = rootPath + layoutTemplate.getBackgroundImg();
        if (new File(imagePath).exists()) {
            Boardroom boardroom = gethandleCurrentRoom(roomNo);
            String threadNumber = paramConfigBusinessService.findValueOrEnumDefault(boardroom.getPkid(), BoardroomParamConfig.TABLE_CARD_THREAD_NUMBER);
            // 查找会议室中桌牌终端
            List<TablePlateInfoDTO> tablePlateInfoDTOS = roomNodeRelService.getRoomNodesByRoomNoAndNodeType(boardroom.getRoomNo(),
                    Collections.singletonList(NodeTypeEnum.linuxTablePlate.getValue()));
            for (TablePlateInfoDTO tablePlateInfoDTO : tablePlateInfoDTOS) {
                tablePlateInfoDTO.setImgUrl(imagePath);
            }
            if (tablePlateInfoDTOS.size() > 0) {
                //LinuxTablePlateUtils.sendBackgroundsToLinuxTablePlate(tablePlateInfoDTOS, id - ConstKit.LAYOUT_TEMP_START_NUM, threadNumber);
            } else {
                throw new OtherException("会议室中无此桌牌类型");
            }
        } else {
            throw new OtherException("模板背景图不存在");
        }
        return new ResultBean();
    }
}

