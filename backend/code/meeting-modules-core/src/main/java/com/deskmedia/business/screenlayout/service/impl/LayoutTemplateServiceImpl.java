package com.deskmedia.business.screenlayout.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingLayoutTemp;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.mapper.MeetingTopicMapper;
import com.deskmedia.business.meeting.mapper.TopicUserMapper;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.impl.MeetingLayoutTempServiceImpl;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.mapper.RoomNodeRelMapper;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.screenlayout.mapper.LayoutTempDetailMapper;
import com.deskmedia.business.screenlayout.mapper.LayoutTemplateMapper;
import com.deskmedia.business.screenlayout.mapper.LayoutTemplateSchemeMapper;
import com.deskmedia.business.screenlayout.service.LayoutTemplateDetailService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateSchemeService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.system.entity.SystemFont;
import com.deskmedia.business.system.service.SystemFontService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateDetail;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateScheme;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.TablePlateInfoDTO;
import com.deskmedia.dto.UserDataClassDTO;
import com.deskmedia.enumer.config.BoardroomParamConfig;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.thread.TablePlateQueueRunnable;
import com.deskmedia.dto.UserLayoutTempInfoDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.exception.OtherException;
import com.deskmedia.exception.SendImgException;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.LinuxTablePlateUtils;
import com.deskmedia.utils.ResourceFileUtils;
import com.deskmedia.utils.TablePlateUtils;


import lombok.extern.slf4j.Slf4j;
import org.deskmedia.TableSignUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.FileImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.List;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static com.deskmedia.utils.LinuxTablePlateUtils.*;


@Slf4j
@Service
public class LayoutTemplateServiceImpl extends BaseServiceImpl<LayoutTemplateMapper, LayoutTemplate> implements LayoutTemplateService {


    @Autowired
    private LayoutTemplateMapper layoutTemplateMapper;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private LayoutTemplateSchemeMapper layoutTemplateSchemeMapper;
    @Autowired
    private LayoutTempDetailMapper layoutTempDetailMapper;

    @Autowired
    private LayoutTemplateSchemeService layoutTemplateSchemeService;
    @Autowired
    private LayoutTemplateDetailService layoutTemplateDetailService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private SystemFontService systemFontService;

    @Autowired
    private MeetingLayoutTempServiceImpl meetingLayoutTempService;
    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @Autowired
    private RoomNodeRelMapper roomNodeRelMapper;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private NodeService nodeService;


    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Autowired
    private WebSocketConfigService webSocketConfigService;

    @Autowired
    private MeetingTopicMapper meetingTopicMapper;


    @Autowired
    private TopicUserMapper topicUserMapper;


    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MeetingTopicService meetingTopicService;

    @Autowired
    private UserService userService;

    @Value("${upload.root}")
    private String uploadRoot;

    @Value("${upload.url}")
    private String uploadUrl;

    private final static Logger logger = LoggerFactory.getLogger(LayoutTemplateServiceImpl.class);

    private int textSize = 0;//字体大小
    private int textNum = 1;//字体行数
    private int lineHeight = 80;//行间距
    /**
     * 使用链表实现的阻塞双向队列
     */
    private static final LinkedBlockingDeque<Map<String, List<TablePlateInfoDTO>>> deque = new LinkedBlockingDeque<Map<String, List<TablePlateInfoDTO>>>();


    @Override
    public IPage<LayoutTemplate> findLayoutTemplatePage(JSONObject params, int pageNo, Integer pageSize) {
        IPage<LayoutTemplate> page = new Page<>(pageNo, pageSize);
        return layoutTemplateMapper.findLayoutTemplateByParams(page, params);
    }

    @Override
    public String SaveSreen(String pkid, String temName, Integer temType, Integer temDefault, List<String> element) {

        Date nowDate = new Date();

        LayoutTemplate layoutTemplate = new LayoutTemplate();

        if (pkid == null) {

            layoutTemplate.setTempName(temName);
            layoutTemplate.setTempType(temType);
            layoutTemplate.setCreateType(1);
            layoutTemplate.setIsDefault(temDefault);
            layoutTemplate.setIsSecret(0);

            //将其他默认布局改为非默认
            if (1 == temDefault) {
                layoutTemplateMapper.updateLayoutTemplateNotDefault(temType);
            }

            //保存布局模板
            layoutTemplateMapper.insert(layoutTemplate);


            //保存默认模板方案
            LayoutTemplateScheme layoutTemplateScheme = new LayoutTemplateScheme();
            layoutTemplateScheme.setTemplateId(layoutTemplate.getPkid());
            layoutTemplateScheme.setName("方案(默认)");
            layoutTemplateScheme.setElementType(0);
            layoutTemplateScheme.setElementNum(0);
            layoutTemplateScheme.setSort(0);
            layoutTemplateScheme.setIsDefault(1);

            //保存布局明细
            layoutTemplateSchemeMapper.insert(layoutTemplateScheme);

            List<LayoutTemplateDetail> layoutTemplateDetails = new ArrayList<>();

            Integer limit = 0;
            if (element.size() > 0) {
                for (Integer i = 0; i < element.size(); i++) {

                    LayoutTemplateDetail layoutTemplateDetail = new LayoutTemplateDetail();

                    switch (ShowElementColll.getShowElementColll(Integer.parseInt(element.get(i)))) {

                        case loginButton:
                            layoutTemplateDetail.setElementType(TempElementType.loginButton.getValue());
                            layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                            layoutTemplateDetail.setSchemeId(layoutTemplateScheme.getPkid());
                            layoutTemplateDetail.setElementWidth(Double.parseDouble("20"));
                            layoutTemplateDetail.setElementHeight(Double.parseDouble("20"));
                            layoutTemplateDetail.setElementStartPoint("20,20");
                            layoutTemplateDetail.setTextColor("#809");
                            layoutTemplateDetail.setTextSize(Double.parseDouble("0"));
                            layoutTemplateDetail.setHorizontalAlign(0);
                            layoutTemplateDetail.setElementDefaultValue("");
                            layoutTemplateDetail.setSort(0);
                            break;
                        case meetingName:
                            layoutTemplateDetail.setElementType(TempElementType.meetingName.getValue());
                            layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                            layoutTemplateDetail.setSchemeId(layoutTemplateScheme.getPkid());
                            layoutTemplateDetail.setElementWidth(Double.parseDouble("20"));
                            layoutTemplateDetail.setElementHeight(Double.parseDouble("20"));
                            layoutTemplateDetail.setElementStartPoint("20,20");
                            layoutTemplateDetail.setTextColor("#809");
                            layoutTemplateDetail.setTextSize(Double.parseDouble("0"));
                            layoutTemplateDetail.setHorizontalAlign(0);
                            layoutTemplateDetail.setElementDefaultValue("");
                            layoutTemplateDetail.setSort(0);
                            break;
                        case userName:
                            layoutTemplateDetail.setElementType(TempElementType.userName.getValue());
                            layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                            layoutTemplateDetail.setSchemeId(layoutTemplateScheme.getPkid());
                            layoutTemplateDetail.setElementWidth(Double.parseDouble("720"));
                            layoutTemplateDetail.setElementHeight(Double.parseDouble("210"));
                            layoutTemplateDetail.setElementStartPoint("30,80");

                            layoutTemplateDetail.setTextColor("#809");
                            layoutTemplateDetail.setTextSize(Double.parseDouble("210"));
                            layoutTemplateDetail.setHorizontalAlign(2);
                            layoutTemplateDetail.setElementDefaultValue("");
                            layoutTemplateDetail.setSort(0);
                            break;
                        case position:
                            layoutTemplateDetail.setElementType(TempElementType.position.getValue());
                            layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                            layoutTemplateDetail.setSchemeId(layoutTemplateScheme.getPkid());
                            layoutTemplateDetail.setElementWidth(Double.parseDouble("430"));
                            layoutTemplateDetail.setElementHeight(Double.parseDouble("30"));
                            layoutTemplateDetail.setElementStartPoint("60,300");
                            layoutTemplateDetail.setTextColor("#fff");
                            layoutTemplateDetail.setTextSize(Double.parseDouble("45"));
                            layoutTemplateDetail.setHorizontalAlign(2);
                            layoutTemplateDetail.setElementDefaultValue("");
                            layoutTemplateDetail.setSort(0);
                            break;
                        case logoutButton:
                            layoutTemplateDetail.setElementType(TempElementType.department.getValue());
                            layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                            layoutTemplateDetail.setSchemeId(layoutTemplateScheme.getPkid());
                            layoutTemplateDetail.setElementWidth(Double.parseDouble("400"));
                            layoutTemplateDetail.setElementHeight(Double.parseDouble("45"));
                            layoutTemplateDetail.setElementStartPoint("20,20");
                            layoutTemplateDetail.setTextColor("#091");
                            layoutTemplateDetail.setTextSize(Double.parseDouble("45"));
                            layoutTemplateDetail.setHorizontalAlign(2);
                            layoutTemplateDetail.setElementDefaultValue("");
                            layoutTemplateDetail.setSort(0);
                            break;
                        default:
                    }

                    layoutTemplateDetails.add(layoutTemplateDetail);
                    limit = limit + Integer.parseInt(element.get(i));
                }
            }


            //保存其他模板方案（人名多字方案）
            //判断模板展现元素中是否包含人名
            if (element.contains(TempElementType.userName.getValue().toString())) {

                //默认四种人名方案
                int[] userNameSchemes = new int[]{2, 3, 4, 5};

                for (int i = 0; i < userNameSchemes.length; i++) {

                    //保存默认模板方案
                    LayoutTemplateScheme userNameLayoutTemplateScheme = new LayoutTemplateScheme();
                    userNameLayoutTemplateScheme.setTemplateId(layoutTemplate.getPkid());
                    userNameLayoutTemplateScheme.setName("方案" + i);
                    userNameLayoutTemplateScheme.setElementType(SchemeElementType.userName.getValue());
                    userNameLayoutTemplateScheme.setElementNum(userNameSchemes[i]);
                    userNameLayoutTemplateScheme.setSort(0);
                    userNameLayoutTemplateScheme.setIsDefault(0);

                    layoutTemplateSchemeMapper.insert(userNameLayoutTemplateScheme);

                    int userNameSchemeStart = 0;

                    //循环添加方案明细
                    while (userNameSchemeStart < userNameSchemes[i]) {

                        LayoutTemplateDetail layoutTemplateDetail = new LayoutTemplateDetail();

                        layoutTemplateDetail.setElementType(TempElementType.userName.getValue());
                        layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                        layoutTemplateDetail.setSchemeId(userNameLayoutTemplateScheme.getPkid());
                        layoutTemplateDetail.setElementWidth(Double.parseDouble("720"));
                        layoutTemplateDetail.setElementHeight(Double.parseDouble("210"));
                        layoutTemplateDetail.setElementStartPoint("30,80");
                        layoutTemplateDetail.setTextColor("#809");
                        layoutTemplateDetail.setTextSize(Double.parseDouble("210"));
                        layoutTemplateDetail.setHorizontalAlign(2);
                        layoutTemplateDetail.setElementDefaultValue("");
                        layoutTemplateDetail.setSort(userNameSchemeStart);

                        layoutTemplateDetails.add(layoutTemplateDetail);

                        userNameSchemeStart++;
                    }

                }
            }


            //保存方案布局明细
            layoutTempDetailMapper.insertBatch(layoutTemplateDetails);

            //设置模板展现元素
            layoutTemplate.setShowElementColll(limit);
            layoutTemplateMapper.updateById(layoutTemplate);

        } else {
            layoutTemplate = layoutTemplateMapper.selectById(pkid);
            layoutTemplate.setTempName(temName);
            layoutTemplate.setTempType(temType);
            layoutTemplate.setCreateType(1);

            //将其他默认布局改为非默认
            if (1 == temDefault) {
                layoutTemplateMapper.updateLayoutTemplateNotDefault(temType);
            }

            layoutTemplate.setIsDefault(temDefault);
            layoutTemplate.setIsSecret(0);
            Integer limit = 0;
            if (element.size() > 0) {
                for (Integer i = 0; i < element.size(); i++) {
                    limit = limit + Integer.parseInt(element.get(i));
                }
            }

            List<LayoutTemplateDetail> layoutTemplateDetails = new ArrayList<>();

            if (!limit.equals(layoutTemplate.getShowElementColll())) {

                layoutTemplateSchemeMapper.delete(new LambdaQueryWrapperX<LayoutTemplateScheme>().eq(LayoutTemplateScheme::getTemplateId, pkid));

                LayoutTemplateScheme layoutTemplateScheme = new LayoutTemplateScheme();
                layoutTemplateScheme.setTemplateId(layoutTemplate.getPkid());
                layoutTemplateScheme.setName("方案(默认)");
                layoutTemplateScheme.setElementType(0);
                layoutTemplateScheme.setElementNum(0);
                layoutTemplateScheme.setSort(0);
                layoutTemplateScheme.setIsDefault(1);


                if (element.size() > 0) {
                    for (Integer i = 0; i < element.size(); i++) {
                        LayoutTemplateDetail layoutTemplateDetail = new LayoutTemplateDetail();

                        switch (ShowElementColll.getShowElementColll(Integer.parseInt(element.get(i)))) {
                            case loginButton:
                                layoutTemplateDetail.setElementType(TempElementType.loginButton.getValue());
                                layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                                layoutTemplateDetail.setSchemeId(layoutTemplateScheme.getPkid());
                                layoutTemplateDetail.setElementWidth(Double.parseDouble("20"));
                                layoutTemplateDetail.setElementHeight(Double.parseDouble("20"));
                                layoutTemplateDetail.setElementStartPoint("20,20");
                                layoutTemplateDetail.setTextColor("#809");
                                layoutTemplateDetail.setTextSize(Double.parseDouble("0"));
                                layoutTemplateDetail.setHorizontalAlign(0);
                                layoutTemplateDetail.setElementDefaultValue("");
                                layoutTemplateDetail.setSort(0);
                                break;
                            case meetingName:
                                layoutTemplateDetail.setElementType(TempElementType.meetingName.getValue());
                                layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                                layoutTemplateDetail.setSchemeId(layoutTemplateScheme.getPkid());
                                layoutTemplateDetail.setElementWidth(Double.parseDouble("20"));
                                layoutTemplateDetail.setElementHeight(Double.parseDouble("20"));
                                layoutTemplateDetail.setElementStartPoint("20,20");
                                layoutTemplateDetail.setTextColor("#809");
                                layoutTemplateDetail.setTextSize(Double.parseDouble("0"));
                                layoutTemplateDetail.setHorizontalAlign(0);
                                layoutTemplateDetail.setElementDefaultValue("");
                                layoutTemplateDetail.setSort(0);
                                break;
                            case userName:
                                layoutTemplateDetail.setElementType(TempElementType.userName.getValue());
                                layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                                layoutTemplateDetail.setSchemeId(layoutTemplateScheme.getPkid());
                                layoutTemplateDetail.setElementWidth(Double.parseDouble("720"));
                                layoutTemplateDetail.setElementHeight(Double.parseDouble("210"));
                                layoutTemplateDetail.setElementStartPoint("30,80");
                                layoutTemplateDetail.setTextColor("#809");
                                layoutTemplateDetail.setTextSize(Double.parseDouble("210"));
                                layoutTemplateDetail.setHorizontalAlign(2);
                                layoutTemplateDetail.setElementDefaultValue("");
                                layoutTemplateDetail.setSort(0);
                                break;
                            case position:
                                layoutTemplateDetail.setElementType(TempElementType.position.getValue());
                                layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                                layoutTemplateDetail.setSchemeId(layoutTemplateScheme.getPkid());
                                layoutTemplateDetail.setElementWidth(Double.parseDouble("430"));
                                layoutTemplateDetail.setElementHeight(Double.parseDouble("30"));
                                layoutTemplateDetail.setElementStartPoint("60,300");
                                layoutTemplateDetail.setTextColor("#fff");
                                layoutTemplateDetail.setTextSize(Double.parseDouble("45"));
                                layoutTemplateDetail.setHorizontalAlign(2);
                                layoutTemplateDetail.setElementDefaultValue("");
                                layoutTemplateDetail.setSort(0);
                                break;
                            case logoutButton:
                                layoutTemplateDetail.setElementType(TempElementType.department.getValue());
                                layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                                layoutTemplateDetail.setSchemeId(layoutTemplateScheme.getPkid());
                                layoutTemplateDetail.setElementWidth(Double.parseDouble("400"));
                                layoutTemplateDetail.setElementHeight(Double.parseDouble("45"));
                                layoutTemplateDetail.setElementStartPoint("20,20");
                                layoutTemplateDetail.setTextColor("#091");
                                layoutTemplateDetail.setTextSize(Double.parseDouble("45"));
                                layoutTemplateDetail.setHorizontalAlign(2);
                                layoutTemplateDetail.setElementDefaultValue("");
                                layoutTemplateDetail.setSort(0);
                                break;
                            default:
                        }

                        layoutTemplateDetails.add(layoutTemplateDetail);
                    }
                }
            }


            //保存其他模板方案（人名多字方案）
            //判断模板展现元素中是否包含人名
            if (element.contains(TempElementType.userName.getValue().toString())) {

                //默认四种人名方案
                int[] userNameSchemes = new int[]{2, 3, 4, 5};

                for (int i = 0; i < userNameSchemes.length; i++) {

                    //保存默认模板方案
                    LayoutTemplateScheme userNameLayoutTemplateScheme = new LayoutTemplateScheme();
                    userNameLayoutTemplateScheme.setTemplateId(layoutTemplate.getPkid());
                    userNameLayoutTemplateScheme.setName("方案" + i);
                    userNameLayoutTemplateScheme.setElementType(SchemeElementType.userName.getValue());
                    userNameLayoutTemplateScheme.setElementNum(userNameSchemes[i]);
                    userNameLayoutTemplateScheme.setSort(0);
                    userNameLayoutTemplateScheme.setIsDefault(0);

                    layoutTemplateSchemeMapper.insert(userNameLayoutTemplateScheme);

                    int userNameSchemeStart = 0;

                    //循环添加方案明细
                    while (userNameSchemeStart < userNameSchemes[i]) {

                        LayoutTemplateDetail layoutTemplateDetail = new LayoutTemplateDetail();

                        layoutTemplateDetail.setElementType(TempElementType.userName.getValue());
                        layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                        layoutTemplateDetail.setSchemeId(userNameLayoutTemplateScheme.getPkid());
                        layoutTemplateDetail.setElementWidth(Double.parseDouble("720"));
                        layoutTemplateDetail.setElementHeight(Double.parseDouble("210"));
                        layoutTemplateDetail.setElementStartPoint("30,80");
                        layoutTemplateDetail.setTextColor("#809");
                        layoutTemplateDetail.setTextSize(Double.parseDouble("210"));
                        layoutTemplateDetail.setHorizontalAlign(2);
                        layoutTemplateDetail.setElementDefaultValue("");
                        layoutTemplateDetail.setSort(userNameSchemeStart);

                        layoutTemplateDetails.add(layoutTemplateDetail);

                        userNameSchemeStart++;
                    }

                }
            }

            layoutTempDetailMapper.insertBatch(layoutTemplateDetails);

            layoutTemplate.setShowElementColll(limit);
            super.updateById(layoutTemplate);
        }

        return layoutTemplate.getPkid();
    }

    @Override
    public void delAll(ArrayList<String> layoutTempId) {
        if (layoutTempId == null) {
            return;
        }
        for (String id : layoutTempId) {
            this.removeById(id);
            if (!StringUtils.isEmpty(id)) {
                layoutTemplateSchemeMapper.deleteBytempId(id);
                layoutTempDetailMapper.deleteBytempId(id);
                meetingLayoutTempService.delByTempid(id);
            }
        }
    }


    @Override
    public LayoutTemplate getLayoutTempAllByTempId(String id) {

        LayoutTemplate layoutTemplate = super.getById(id);
        if (layoutTemplate == null) {
            return null;
        }

        //模板方案
        List<LayoutTemplateScheme> layoutTemplateSchemeList = layoutTemplateSchemeService.findTempSchemeByTempID(layoutTemplate.getPkid());
        List<String> layoutTemplateSchemeIds = layoutTemplateSchemeList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //获取每个模板方案的布局详细
        List<LayoutTemplateDetail> layoutTemplateDetailList = layoutTemplateDetailService.findLayoutTempDetailBySchemeIds(layoutTemplateSchemeIds);
        Map<String, List<LayoutTemplateDetail>> layoutTemplateSchemeDetailMap = layoutTemplateDetailList.stream().collect(Collectors.groupingBy(LayoutTemplateDetail::getSchemeId));
        layoutTemplateSchemeList.forEach(e -> e.setLayoutTemplateDetails(layoutTemplateSchemeDetailMap.get(e.getPkid())));

        //设置模板布局方案
        layoutTemplate.setLayoutTemplateSchemeList(layoutTemplateSchemeList);

        return layoutTemplate;
    }

    @Override
    public List<LayoutTemplate> findLayoutTemplateByMeetingId(String meetingId) {
        return layoutTemplateMapper.findLayoutTemplateByMeetingId(meetingId);
    }

    @Override
    public void addOrEditSreen(JSONArray TempSchemes, LayoutTemplate layoutTemplate, String rootPath, String backgroundPath, String previewPath, String tempSavPath, String uploadUrl) {
        int finalWidth = 800;
        int finalHeight = 480;
        String backgroundimg = layoutTemplate.getBackgroundImg();
        if (StringUtils.isEmpty(backgroundimg)) {
            throw new OtherException("背景图片路径不存在");
        }

        String backgroundimgPath = rootPath + backgroundimg;
        //得到背景图片
        BufferedImage bimg = null;
        try {
            if (minioEnabled) {
                fileUtils.downMinioFile(backgroundimgPath);
            }
            bimg = ImageIO.read(new File(backgroundimgPath));
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 获取图片分辨率
        finalWidth = bimg.getWidth();
        finalHeight = bimg.getHeight();

        //如是设置了默认值则将其他默认布局改为非默认
        if (!StringUtils.isEmpty(layoutTemplate.getIsDefault()) && layoutTemplate.getIsDefault().intValue() == 1) {
            layoutTemplateMapper.updateLayoutTemplateNotDefault(layoutTemplate.getTempType());
        }
        //判断是否是修改的模板
        if (!StringUtils.isEmpty(layoutTemplate.getPkid())) {
            //是则修改模板信息
            this.updateById(layoutTemplate);
            //删除原本模板页面上的详情信息
            layoutTempDetailMapper.deleteBytempId(layoutTemplate.getPkid());
            //删除原本方案的信息
            layoutTemplateSchemeMapper.deleteBytempId(layoutTemplate.getPkid());
        } else {
            //否者添加模板信息
            this.save(layoutTemplate);
        }
        //创建详情集合对象
        List<LayoutTemplateDetail> details = new ArrayList<>();
        //声明一个map对象
        Map<Integer, Map<LayoutTemplateScheme, List<LayoutTemplateDetail>>> mapMap = new HashMap<>();
        for (int i = 0; i < TempSchemes.size(); i++) {
            Map<LayoutTemplateScheme, List<LayoutTemplateDetail>> tempSchemeListMap = new HashMap<>();
            List<LayoutTemplateDetail> layoutTemplateDetails = new ArrayList<>();

            JSONObject tempScheme = (JSONObject) TempSchemes.get(i);
            String fname = tempScheme.getString("fname");
            Integer feletype = tempScheme.getInteger("feletype");
            Integer elenum = tempScheme.getInteger("elenum");
            Integer isdefault1 = tempScheme.getInteger("isdefault");
            LayoutTemplateScheme layoutTemplateScheme1 = new LayoutTemplateScheme();
            layoutTemplateScheme1.setName(fname);
            layoutTemplateScheme1.setElementType(feletype);
            layoutTemplateScheme1.setElementNum(elenum);
            layoutTemplateScheme1.setIsDefault(isdefault1);
            layoutTemplateScheme1.setSort(i);
            layoutTemplateScheme1.setTemplateId(layoutTemplate.getPkid());

            JSONArray DetailList = tempScheme.getJSONArray("LayoutTempDetailList");
            if (DetailList.size() > 0) {
                for (int j = 0; j < DetailList.size(); j++) {
                    JSONObject detail = DetailList.getJSONObject(j);
                    Integer eleheight = detail.getInteger("eleheight");
                    Integer elementtype = detail.getInteger("elementtype");
                    Integer detailsort = detail.getInteger("sort");
                    Integer elewidth = detail.getInteger("elewidth");
                    Integer horizontalalign = detail.getInteger("horizontalalign");
                    Integer textsize = detail.getInteger("textsize");
                    Integer verticalalign = detail.getInteger("verticalalign");
                    String elestartpoint = detail.getString("elestartpoint");
                    String textcolor = detail.getString("textcolor");
                    String textcontent = detail.getString("message");
                    String systemFontId = detail.getString("systemFontId");


                    //添加几字体换行、行间距
                    Integer wordwrap = detail.getInteger("wordwrap");
                    Double rowpitch = detail.getDouble("rowpitch");
                    Double wordspace = detail.getDouble("wordspace");
                    LayoutTemplateDetail layoutTemplateDetail = new LayoutTemplateDetail();
                    layoutTemplateDetail.setSchemeId(layoutTemplateScheme1.getPkid());
                    layoutTemplateDetail.setElementType(elementtype);
                    layoutTemplateDetail.setSort(detailsort);
                    if (!StringUtils.isEmpty(eleheight) && !StringUtils.isEmpty(elewidth)) {
                        layoutTemplateDetail.setElementWidth(Double.valueOf(elewidth));
                        layoutTemplateDetail.setElementHeight(Double.valueOf(eleheight));
                    }
                    layoutTemplateDetail.setTextContent(textcontent);
                    layoutTemplateDetail.setHorizontalAlign(horizontalalign);
                    layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                    layoutTemplateDetail.setTextSize(Double.valueOf(textsize));
                    layoutTemplateDetail.setVerticalAlign(verticalalign);
                    layoutTemplateDetail.setElementStartPoint(elestartpoint);
                    layoutTemplateDetail.setTextColor(textcolor);
                    layoutTemplateDetail.setWordWrap(wordwrap);
                    layoutTemplateDetail.setRowPitch(rowpitch);
                    layoutTemplateDetail.setWordSpace(wordspace);
                    layoutTemplateDetail.setSystemFontId(systemFontId);
                    //新增明细
                    layoutTemplateDetails.add(layoutTemplateDetail);
                    //取默认模板明细
                    if (!StringUtils.isEmpty(isdefault1) && isdefault1.intValue() == 1) {
                        details.add(layoutTemplateDetail);
                    }
                }
            }
            tempSchemeListMap.put(layoutTemplateScheme1, layoutTemplateDetails);
            mapMap.put(layoutTemplateScheme1.getElementNum(), tempSchemeListMap);
        }
        for (Integer key : mapMap.keySet()) {
            Map<LayoutTemplateScheme, List<LayoutTemplateDetail>> tempSchemeListMap = mapMap.get(key);
            for (LayoutTemplateScheme layoutTemplateScheme : tempSchemeListMap.keySet()) {
                List<LayoutTemplateDetail> list = tempSchemeListMap.get(layoutTemplateScheme);
                layoutTemplateSchemeMapper.insert(layoutTemplateScheme);
                for (LayoutTemplateDetail layoutTemplateDetail : list) {
                    layoutTemplateDetail.setTemplateId(layoutTemplate.getPkid());
                    layoutTemplateDetail.setSchemeId(layoutTemplateScheme.getPkid());
                    layoutTempDetailMapper.insert(layoutTemplateDetail);
                }
            }

        }
        if (details.size() > 0) {
            // 绘制预览图 预览图名称为本模板id（只生成默认模板）
            this.saveLayoutTemplatereviewPic(details, layoutTemplate.getBackgroundImg(), rootPath, previewPath, finalWidth, finalHeight);
        }
//        // 判断模板的类型属于前屏需要刷新的数据
//        if (layoutTemplate.getTempType().equals(TempType.front.getValue())
//                || layoutTemplate.getTempType().equals(TempType.ink.getValue())
//                || layoutTemplate.getTempType().equals(TempType.linux.getValue())) {
//            // 查询关联的会议重新刷新前屏数据
//            List<MeetingLayoutTemp> meetingLayoutTemps = meetingLayoutTempService.queryListByWhere(new MeetingLayoutTemp() {{
//                setTempId(layoutTemplate.getPkid());
//            }});
//            // 所有选中模板的会议下刷新前屏数据
//            for (MeetingLayoutTemp meetingLayoutTemp : meetingLayoutTemps) {
//                // 会议id
//                String meetingId = meetingLayoutTemp.getMeetingId();
//                // 查询正在进行的议题没有则默认排序第一个数据
//                MeetingTopic topic = meetingTopicMapper.findProceedTmeetingtopic(meetingId);
//                // 议题id
//                String topicId = topic.getPkid();
//                // 查询议题人员
//                List<TopicUser> topicUsers = topicUserMapper.findTopicUserByMeetingIdAndTopicIdAndUserId(meetingId, topicId, null);
//                // 判断议题人员数据不为空
//                if (topicUsers.size() > 0) {
//                    // 创建新的单线程执行器
//                    ExecutorService singleThreadExecutor = Executors.newSingleThreadExecutor();
//                    // 开始执行
//                    singleThreadExecutor.execute(() -> {
//                        // 生成人员前后屏
//                        this.createLayoutTemp(topicUsers, null, meetingId, topicId, tempSavPath, rootPath, uploadUrl);
//                    });
//                    // 关闭
//                    singleThreadExecutor.shutdown();
//                }
//            }
//        }
    }

    @Override
    public String getAfterTemplateIdByMeetingId(String meetingId) {
        return layoutTemplateMapper.getAfterTemplateIdByMeetingId(meetingId);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description:生成预览图
     *
     * @return
     * @Author:chenjh
     * @Date:2018/12/6 16:01
     */
    public void saveLayoutTemplatereviewPic(List<LayoutTemplateDetail> detailList, String BackgroundImg, String rootPath, String previewPath, int width, int height) {
        String suffix = "jpg";
        // 图片上传的绝对路径
        String url = rootPath + BackgroundImg;

        /*
         * 生成桌牌图片代码
         */
        //创建一个对象
        BufferedImage bufferImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        //得到背景图片
        Graphics mainPic = bufferImage.getGraphics();
        BufferedImage bimg = null;
        try {
            bimg = javax.imageio.ImageIO.read(new java.io.File(url));
        } catch (Exception e) {
        }
        if (bimg != null) {
            mainPic.drawImage(bimg, 0, 0, width, height, null);
            mainPic.dispose();
        }
        String tempId = null;
        //生成图片信息
        Graphics2D g2 = bufferImage.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        try {
            if (detailList != null) {

                //获取方案详细字体列表
                Map<String, SystemFont> systemFontMap = systemFontService.getMapByIds(detailList.stream().map(LayoutTemplateDetail::getSystemFontId).collect(Collectors.toSet()));
                for (LayoutTemplateDetail layoutTemplateDetail1 : detailList) {
                    tempId = layoutTemplateDetail1.getTemplateId();
                    double tLeft = 0;
                    double tTop = 0;
                    if (layoutTemplateDetail1.getElementStartPoint().split(",").length > 1) {
                        tLeft = Integer.valueOf(layoutTemplateDetail1.getElementStartPoint().split(",")[0]).intValue();
                        tTop = Integer.valueOf(layoutTemplateDetail1.getElementStartPoint().split(",")[1]).intValue();
                    }
                    Double tHeight = layoutTemplateDetail1.getElementHeight();
                    Double tWidth = layoutTemplateDetail1.getElementWidth();
                    /**
                     * 左对齐=1,
                     居中=2,
                     右对齐=3
                     */
                    Integer horizontalalign = layoutTemplateDetail1.getHorizontalAlign();


                    Double tTextSize = layoutTemplateDetail1.getTextSize();//* 72 / 96;
                    //	高度加上字体打算换算
                    tTop = tTop + tTextSize * 72 / 96;

                    String tTextColor = layoutTemplateDetail1.getTextColor();
                    Integer elementType = layoutTemplateDetail1.getElementType();
                    String drawString = "姓名位";

                    //参会人员,人员职务,人员单位,  如果类型为空，判断为竖屏
                    if (elementType == null) {
                        drawString = layoutTemplateDetail1.getTextContent();
                    } else if (elementType.intValue() == TempElementType.userName.getValue()) {
                        drawString = "姓名位";
                    } else if (elementType.intValue() == TempElementType.position.getValue()) {
                        drawString = "职务名称";
                    } else if (elementType.intValue() == TempElementType.department.getValue()) {
                        drawString = "单位名称单位名称";
                    } else if (elementType.intValue() == TempElementType.meetingName.getValue()) {
                        drawString = "会议名称";
                    } else {
                        continue;
                    }
                    //获取方案详细使用的字体
                    String fontFamilyName = Optional.ofNullable(systemFontMap.get(layoutTemplateDetail1.getSystemFontId())).map(SystemFont::getFontFamilyName).orElse(null);
                    //字体设置
                    Font font = new Font(fontFamilyName, Font.PLAIN, tTextSize.intValue());
                    g2.setFont(font);
                    if (tTextColor != null && !"".equals(tTextColor)) {
                        Color c = new Color(Integer.parseInt(tTextColor.replace("#", ""), 16));
                        g2.setColor(c);
                    }
                    FontMetrics fontMetrics = g2.getFontMetrics();
                    int drawStringWidth = fontMetrics.stringWidth(drawString);
                    if (horizontalalign.intValue() == 1) {
                        //左对齐=1,
                    } else if (horizontalalign.intValue() == 2) {
                        //居中=2,
                        tLeft = tLeft + (tWidth - drawStringWidth) / 2;
                    } else if (horizontalalign.intValue() == 3) {
                        //右对齐=3
                        tLeft = tLeft + (tWidth - drawStringWidth);
                    }
                    g2.drawString(drawString, ((int) tLeft), ((int) tTop));
                }
                g2.dispose();
                //String
                File dir = new File(rootPath + previewPath);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                //将文字写入图片中
                ImageIO.write(bufferImage, suffix, new File(rootPath + previewPath + "/" + tempId + "." + suffix));
                if (minioEnabled) {
                    fileUtils.saveFile(new FileInputStream(rootPath + previewPath + "/" + tempId + "." + suffix), rootPath + previewPath + "/" + tempId + "." + suffix);
                }
            }
        } catch (Exception e) {
            throw new OtherException("生成预览图出错," + e.getMessage(), e);
        }

    }

    @Override
    public void createLayoutTemp(List<TopicUser> editUsers, List<String> noPeopleNodeIds, String meetingId, String topicId, String imgSavePath, String rootPath, String uploadUrl) {
        if (StrUtil.isEmpty(meetingId) || StrUtil.isEmpty(topicId)) {
            throw new OtherException("会议id或议题id不能为空");
        }

        if (editUsers.size() < 0 && noPeopleNodeIds.size() < 0) {
            return;
        }

        List<UserLayoutTempInfoDTO> userLayoutTempInfos = new ArrayList<>();

        // 查询当前会议信息
        Meeting meeting = meetingService.getById(meetingId);
        // 获取会议主会议室信息
        Boardroom primaryBoardroom = roomMeetingService.findPrimaryBoardroomByMeetingId(meetingId);

        //获取会议人员桌牌模板信息
        Map<String, Object> dataMap = findUserLayoutTempData(primaryBoardroom, meeting, topicId, editUsers);

        //wifi墨水屏人员布局信息
        List<UserLayoutTempInfoDTO> wiFiInkUserLayoutTempInfo = (List<UserLayoutTempInfoDTO>) dataMap.get("wiFiInkUserLayoutTempInfo");
        //wifi墨水屏模板布局
        LayoutTemplate wiFiLayoutTemplate = (LayoutTemplate) dataMap.get("wiFiLayoutTemplate");
        //默认桌牌布局
        LayoutTemplate layoutTemplate = (LayoutTemplate) dataMap.get("layoutTemplate");
        //新款桌牌布局
        LayoutTemplate newLayoutTemplate = (LayoutTemplate) dataMap.get("newLayoutTemplate");
        //有线墨水屏布局
        LayoutTemplate netLayoutTemplate = (LayoutTemplate) dataMap.get("netLayoutTemplate");
        //所有人员桌牌布局信息
        List<UserLayoutTempInfoDTO> userTableLayoutTempInfoList = (List<UserLayoutTempInfoDTO>) dataMap.get("userLayoutTempInfos");
        userLayoutTempInfos.addAll(userTableLayoutTempInfoList);

        try {

            Tenant contextTenant = SystemContextHelper.getContextTenant();
            userLayoutTempInfos.parallelStream().forEach(userLayoutTempInfoDTO -> {
                SystemContextHelper.setContextTenant(contextTenant);
                createScreen(userLayoutTempInfoDTO, meetingId, imgSavePath, rootPath);
            });
            if (minioEnabled) {
                logger.info("前屏上传完毕");
                fileUtils.saveFolder(uploadRoot + FilePathEnum.layout_template_path.getValue() + "/" + meetingId);
            }
            logger.info("前屏创建完毕");
            // 是否刷新前屏和桌牌
            boolean flag = isRefresh(meetingId, topicId);
            // 会议模式下/议题模式当前议题下刷新前屏和桌牌
            if (flag) {
                // 发送websocket
                String[] users = editUsers.stream()
                        .map(topicUser -> String.valueOf(topicUser.getPkid())).toArray(String[]::new);
                webSocketConfigService.refreshScreenByTopicUsers(users, meetingId);

                Map<String, LayoutTemplate> templateMap = new HashMap<>();
                templateMap.put("layoutTemplate", layoutTemplate);
                templateMap.put("newLayoutTemplate", newLayoutTemplate);
                templateMap.put("netLayoutTemplate", netLayoutTemplate);
                // 刷新桌牌的IP和图片地址信息列表
                Map<String, List<TablePlateInfoDTO>> tablePlateInfos = getTablePlateInfos(editUsers, noPeopleNodeIds, meetingId, false, templateMap);
                // 判断数据不为空
                if (wiFiInkUserLayoutTempInfo.size() > 0 || noPeopleNodeIds.size() > 0) {
                    // 刷新WiFi墨水屏桌牌
                    this.refreshWiFiInkTableCard(primaryBoardroom, meeting, uploadUrl, wiFiInkUserLayoutTempInfo, wiFiLayoutTemplate, noPeopleNodeIds);
                }
                String threadString = paramConfigBusinessService.findValueOrEnumDefault(primaryBoardroom.getPkid(), BoardroomParamConfig.TABLE_CARD_THREAD_NUMBER);
                int threadNumber = StringUtils.isEmpty(threadString) ? 3 : Integer.parseInt(threadString);

                // 正在刷新时等待
                while (true) {
                    // 等待上一次桌牌刷新完毕
                    if (deque.isEmpty()) {
                        // 桌牌信息放入队列
                        deque.add(tablePlateInfos);
                        // 创建桌牌队列可运行对象
                        TablePlateQueueRunnable tablePlateQueueRunnable = new TablePlateQueueRunnable(deque, threadNumber, minioEnabled);
                        // 提交单一线程， 进行处理业务逻辑
                        Constants.SCHEDULED_EXECUTOR_SERVICE.submit(tablePlateQueueRunnable);
                        break;
                    }else {
                        logger.info("当前正在刷新前屏，等待中");
                    }
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                            e.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
            logger.error("创建人员前后屏图片失败", e);
        }
    }


    /**
     * 获取会议人员桌牌模板信息
     *
     * @param meeting
     * @param topicId
     * @param editUsers
     * @return java.util.Map<java.lang.String, java.lang.Object>
     * @author zhuzhengshuai
     * @date 2024/9/26
     */
    private Map<String, Object> findUserLayoutTempData(Boardroom primaryBoardroom, Meeting meeting, String topicId, List<TopicUser> editUsers) {
        Map<String, Object> dataMap = new HashMap<>();

        List<UserLayoutTempInfoDTO> userLayoutTempInfos = new ArrayList<>();
        // WiFi墨水瓶前屏布局
        LayoutTemplate wiFiLayoutTemplate = new LayoutTemplate();
        // 国产桌牌默认前屏布局
        LayoutTemplate newLayoutTemplate = new LayoutTemplate();
        // 默认有线墨水屏前屏布局
        LayoutTemplate netLayoutTemplate = new LayoutTemplate();
        // 默认新款前屏前屏布局
        LayoutTemplate newFrontLayoutTemplate = null;
        //默认前屏模板
        LayoutTemplate previousScreenLayoutTemplate = null;

        // WiFi墨水瓶创建人员前屏模板信息
        List<UserLayoutTempInfoDTO> wiFiInkUserLayoutTempInfo = new ArrayList<>();
        // 新款桌牌创建人员前屏模板信息
        List<UserLayoutTempInfoDTO> newTableUserLayoutTempInfo = new ArrayList<>();
        // 网络墨水屏创建人员前屏模板信息
        List<UserLayoutTempInfoDTO> netInkUserLayoutTempInfo = new ArrayList<>();

        //查询所有模板
        List<LayoutTemplate> layoutTemplateList = layoutTemplateMapper.selectList();

        //查询会议默认模板
        LambdaQueryWrapperX<MeetingLayoutTemp> meetingLayoutTempLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        meetingLayoutTempLambdaQueryWrapperX.eq(MeetingLayoutTemp::getMeetingId, meeting.getPkid());
        List<MeetingLayoutTemp> meetingLayoutTemps = meetingLayoutTempService.list(meetingLayoutTempLambdaQueryWrapperX);

        //获取所有默认布局
        List<LayoutTemplate> layoutTemplates = layoutTemplateList.stream().filter(thisLayoutTemp -> ObjectUtil.equal(thisLayoutTemp.getCreateType(), ConstKit.ENCODE_TYPE_ON)).collect(Collectors.toList());
        Map<Integer, List<LayoutTemplate>> mapByTempType = layoutTemplates.stream().collect(Collectors.groupingBy(LayoutTemplate::getTempType));
        List<LayoutTemplate> wifiTemplateList = new ArrayList<>();
        List<LayoutTemplate> newTemplateList = new ArrayList<>();
        List<LayoutTemplate> netTemplateList = new ArrayList<>();
        List<LayoutTemplate> newFrontTemplateList = new ArrayList<>();

        if (ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.wifi.getValue()))) {
            wifiTemplateList = mapByTempType.get(LayoutTemplateTypeEnum.wifi.getValue());
        }
        if (ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.linux.getValue()))) {
            newTemplateList = mapByTempType.get(LayoutTemplateTypeEnum.linux.getValue());
        }
        if (ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.wiredTablePlate.getValue()))) {
            netTemplateList = mapByTempType.get(LayoutTemplateTypeEnum.wiredTablePlate.getValue());
        }
        if (ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.new_front.getValue()))) {
            newFrontTemplateList = mapByTempType.get(LayoutTemplateTypeEnum.new_front.getValue());
        }

        // 获取人员对应的终端id集合
        List<String> nodeIdList = editUsers.stream().map(TopicUser::getNodeId).collect(Collectors.toList());
        // 根据会议室编号与终端id集合查询会议室下的终端与被关联的终端信息
        List<RoomNodeRel> roomNodeList = roomNodeRelMapper.getRoomNodeAssociationNode(primaryBoardroom.getRoomNo(), nodeIdList);

        // 判断查询的墨水瓶前屏布局不为空
        if (wifiTemplateList.size() > 0) {
            // 获取的默认模板
            List<LayoutTemplate> templates = wifiTemplateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
            // 判断默认的模板数据是否不为空
            if (CollectionUtil.isNotEmpty(templates)) {
                // 获取默认的单个数据
                wiFiLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
            } else {
                // 为空获取集合中第一个数据
                wiFiLayoutTemplate = wifiTemplateList.get(ConstKit.DEFAULT_TYPE_ZERO);
            }
            // 获取WiFi墨水瓶创建人员前屏模板信息
            wiFiInkUserLayoutTempInfo = this.getTableUserLayoutTempInfo(roomNodeList, editUsers, wifiTemplateList, wiFiLayoutTemplate, NodeTypeEnum.wifiTablePlate.getValue());
            logger.error("wifi墨水屏刷图信息：" + JSONObject.toJSONString(wiFiInkUserLayoutTempInfo));
            // 放入需要创建的数据中
            userLayoutTempInfos.addAll(wiFiInkUserLayoutTempInfo);
        }
        // 判断查询新款桌牌布局不为空
        if (newTemplateList.size() > 0) {
            // 获取的默认模板
            List<LayoutTemplate> templates = newTemplateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
            // 判断默认的模板数据是否不为空
            if (CollectionUtil.isNotEmpty(templates)) {
                // 获取默认的单个数据
                newLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
            } else {
                // 为空获取集合中第一个数据
                newLayoutTemplate = newTemplateList.get(ConstKit.DEFAULT_TYPE_ZERO);
            }
            // 获取新款桌牌创建人员前屏模板信息
            newTableUserLayoutTempInfo = this.getTableUserLayoutTempInfo(roomNodeList, editUsers, newTemplateList, newLayoutTemplate, NodeTypeEnum.newTablePlate.getValue());
            logger.error("国产桌牌刷图信息：" + JSONObject.toJSONString(newTableUserLayoutTempInfo));
            // 放入需要创建的数据中
            userLayoutTempInfos.addAll(newTableUserLayoutTempInfo);
        }
        // 判断查询的有线墨水屏前屏布局不为空
        if (netTemplateList.size() > 0) {
            // 获取的默认模板
            List<LayoutTemplate> templates = netTemplateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
            // 判断默认的模板数据是否不为空
            if (CollectionUtil.isNotEmpty(templates)) {
                // 获取默认的单个数据
                netLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
            } else {
                // 为空获取集合中第一个数据
                netLayoutTemplate = netTemplateList.get(ConstKit.DEFAULT_TYPE_ZERO);
            }
            // 获取网络墨水屏创建人员前屏模板信息
            netInkUserLayoutTempInfo = this.getTableUserLayoutTempInfo(roomNodeList, editUsers, netTemplateList, netLayoutTemplate, NodeTypeEnum.wiredTablePlate.getValue());
            logger.error("网络墨水屏刷图信息：" + JSONObject.toJSONString(netInkUserLayoutTempInfo));
            // 放入需要创建的数据中
            userLayoutTempInfos.addAll(netInkUserLayoutTempInfo);
        }
        // 判断查询的新款前屏布局不为空
        if (newFrontTemplateList.size() > 0) {
            // 获取的默认模板
            List<LayoutTemplate> templates = newFrontTemplateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
            // 判断默认的模板数据是否不为空
            if (CollectionUtil.isNotEmpty(templates)) {
                // 获取默认的单个数据
                newFrontLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
            }
        }

        //前屏
        Map<Integer, List<LayoutTemplateDetail>> tempSchemesMap1 = new HashMap<>();

        //判断是否设置默认新款前屏模板
        if (ObjectUtil.isNotNull(newFrontLayoutTemplate)) {
            previousScreenLayoutTemplate = newFrontLayoutTemplate;
        } else {
            //判断得到的前后屏幕模板是否为空
            if (meetingLayoutTemps.size() > 0) {
                List<String> tempIds = meetingLayoutTemps.stream().map(MeetingLayoutTemp::getTemplateId).collect(Collectors.toList());
                previousScreenLayoutTemplate = layoutTemplates.stream().filter(thisLayoutTemp -> tempIds.contains(thisLayoutTemp.getPkid()) &&
                        !ObjectUtil.equal(thisLayoutTemp.getTempType(), LayoutTemplateTypeEnum.behind.getValue())).findFirst().get();
            } else {
                //为空则查询到默认前后屏幕模板
                previousScreenLayoutTemplate = layoutTemplateMapper.getDefaultBeforeScreenTemplate();
            }
        }

        //获取模板方案以及方案细节
        if (previousScreenLayoutTemplate.getTempType() == LayoutTemplateTypeEnum.front.getValue() || previousScreenLayoutTemplate.getTempType() == LayoutTemplateTypeEnum.ink.getValue() || previousScreenLayoutTemplate.getTempType() == LayoutTemplateTypeEnum.new_front.getValue()) {
            List<LayoutTemplateScheme> tempSchemes = layoutTemplateSchemeMapper.findTempSchemeByTempID(previousScreenLayoutTemplate.getPkid());
            if (!CollectionUtils.isEmpty(tempSchemes)) {
                List<String> schemeIds = tempSchemes.stream().map(LayoutTemplateScheme::getPkid).collect(Collectors.toList());
                List<LayoutTemplateDetail> tempDetailsList = layoutTemplateDetailService.findLayoutTempDetailBySchemeIds(schemeIds);

                for (LayoutTemplateScheme tempScheme : tempSchemes) {
                    List<LayoutTemplateDetail> tempDetails = tempDetailsList.stream().filter(thisTempDetail -> ObjectUtil.equal(tempScheme.getPkid(), thisTempDetail.getSchemeId())).collect(Collectors.toList());
                    tempSchemesMap1.put(tempScheme.getElementNum(), tempDetails);
                }
            }
        }

        // 未设置模板的桌牌/墨水屏使用会议绑定的模板
        List<UserLayoutTempInfoDTO> noTempUserLayoutTempInfos = userLayoutTempInfos.stream().filter(thisUserLayoutTempInfo -> thisUserLayoutTempInfo.getLayoutTemplate() == null || thisUserLayoutTempInfo.getLayoutTemplate().getPkid() == null).collect(Collectors.toList());
        for (UserLayoutTempInfoDTO userLayoutTempInfo : noTempUserLayoutTempInfos) {
            userLayoutTempInfo.setLayoutTemplate(previousScreenLayoutTemplate);
            userLayoutTempInfo.setTempSchemesMap(tempSchemesMap1);
        }

        // 封装普通人员并添加到人员模板对象中
        List<RoomNodeRel> roomNodeRelList = roomNodeList.stream().filter(item ->
                (item.getNode() != null && ObjectUtil.equal(NodeTypeEnum.tablePlate.getValue(), item.getNode().getNodeType())) ||
                        (item.getRoomNodeRel() != null && item.getRoomNodeRel().getNode() != null && ObjectUtil.equal(item.getRoomNodeRel().getNode().getNodeType(), NodeTypeEnum.tablePlate.getValue()))
        ).collect(Collectors.toList());

        for (TopicUser topicUser : editUsers) {
            UserLayoutTempInfoDTO userLayoutTempInfo = new UserLayoutTempInfoDTO();
            userLayoutTempInfo.setTopicUser(topicUser).setLayoutTemplate(previousScreenLayoutTemplate)
                    .setTempSchemesMap(tempSchemesMap1).setIsTablePlate(false);

            // 获取对应绑定的终端信息
            List<RoomNodeRel> roomNodeRels = roomNodeRelList.stream().filter(item -> item.getNodeId() != null && item.getNodeId().equals(topicUser.getNodeId())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(roomNodeRels)) {
                userLayoutTempInfo.setIsTablePlate(true);
            }
            userLayoutTempInfos.add(userLayoutTempInfo);
        }

        if (minioEnabled) {
            String backgroundimg = previousScreenLayoutTemplate.getBackgroundImg();
            String backgroundimgPath = uploadRoot + backgroundimg;
            //得到背景图片
            fileUtils.downMinioFile(backgroundimgPath);
            //得到墨水屏背景图片
            if (ObjectUtil.isNotNull(wiFiLayoutTemplate)) {
                fileUtils.downMinioFile(uploadRoot + wiFiLayoutTemplate.getBackgroundImg());
            }
            //得到新款前屏背景图片
            if (ObjectUtil.isNotNull(newLayoutTemplate)) {
                fileUtils.downMinioFile(uploadRoot + newLayoutTemplate.getBackgroundImg());
            }
            //得到有线墨水屏背景图片
            if (ObjectUtil.isNotNull(netLayoutTemplate)) {
                fileUtils.downMinioFile(uploadRoot + netLayoutTemplate.getBackgroundImg());
            }
            //得到新款背景图片
            if (ObjectUtil.isNotNull(newFrontLayoutTemplate)) {
                fileUtils.downMinioFile(uploadRoot + newFrontLayoutTemplate.getBackgroundImg());
            }
        }

        dataMap.put("userLayoutTempInfos", userLayoutTempInfos);
        dataMap.put("wiFiInkUserLayoutTempInfo", wiFiInkUserLayoutTempInfo);
        dataMap.put("wiFiLayoutTemplate", wiFiLayoutTemplate);
        dataMap.put("layoutTemplate", previousScreenLayoutTemplate);
        dataMap.put("newLayoutTemplate", newLayoutTemplate);
        dataMap.put("netLayoutTemplate", netLayoutTemplate);
        return dataMap;
    }

    private List<UserLayoutTempInfoDTO> getTableUserLayoutTempInfo(List<RoomNodeRel> roomNodeList, List<TopicUser> editUsers, List<LayoutTemplate> templateList, LayoutTemplate layoutTemplate, Integer nodeType) {
        Integer tempType = LayoutTemplateTypeEnum.wifi.getValue();
        switch (nodeType) {
            case 17:
                tempType = LayoutTemplateTypeEnum.wiredTablePlate.getValue();
                break;
            case 18:
                tempType = LayoutTemplateTypeEnum.linux.getValue();
                break;
        }

        // 创建返回数据对象
        List<UserLayoutTempInfoDTO> userLayoutTempInfos = new ArrayList<>();
        // 对应的设备类型模板方案数据
        Map<Integer, List<LayoutTemplateDetail>> nodeTempSchemes = new HashMap<>();

        // 筛选会议室对应设备类型的终端
        List<RoomNodeRel> roomNodeRelList = roomNodeList.stream().filter(item ->
                (item.getNode() != null && ObjectUtil.equal(nodeType, item.getNode().getNodeType())) ||
                        (item.getRoomNodeRel() != null && item.getRoomNodeRel().getNode() != null && ObjectUtil.equal(item.getRoomNodeRel().getNode().getNodeType(), nodeType))
        ).collect(Collectors.toList());

        List<String> tempIds = templateList.stream().map(LayoutTemplate::getPkid).collect(Collectors.toList());

        // 判断筛选会议室终端不为空和设备前屏布局集合数据不为空
        if (CollectionUtil.isNotEmpty(roomNodeRelList) && ObjectUtil.isNotNull(layoutTemplate)) {
            tempIds.add(layoutTemplate.getPkid());
            //查询所有布局
            List<LayoutTemplateScheme> tempSchemeList = layoutTemplateSchemeMapper.findTempSchemeByTempIds(tempIds);
            //获取默认的布局详情信息
            List<String> tempSchemeIds = tempSchemeList.stream().map(LayoutTemplateScheme::getPkid).collect(Collectors.toList());
            List<LayoutTemplateDetail> tempDetailList = layoutTemplateDetailService.findLayoutTempDetailBySchemeIds(tempSchemeIds);

            // 获取模板方案以及方案细节
            List<LayoutTemplateScheme> tempSchemes = tempSchemeList.stream().filter(tempScheme -> ObjectUtil.equal(tempScheme.getTemplateId(), layoutTemplate.getPkid())).collect(Collectors.toList());

            // 判断模板方案不为空
            if (CollectionUtil.isNotEmpty(tempSchemes)) {
                // 循环方案获取数据
                for (LayoutTemplateScheme tempScheme : tempSchemes) {
                    if (ObjectUtil.equal(layoutTemplate.getTempType(), tempType)) {
                        List<LayoutTemplateDetail> tempDetails = tempDetailList.stream().filter(tempDetail -> ObjectUtil.equal(tempScheme.getPkid(), tempDetail.getSchemeId())).collect(Collectors.toList());
                        nodeTempSchemes.put(tempScheme.getElementNum(), tempDetails);
                    }
                }
            }
            // 是桌牌类终端或则终端绑定的是桌牌类终端,封装人员并添加到人员模板对象中
            for (TopicUser topicUser : editUsers) {
                // 获取对应绑定的终端信息
                List<RoomNodeRel> roomNodeRels = roomNodeRelList.stream().filter(item -> item.getNodeId() != null && item.getNodeId().equals(topicUser.getNodeId())).collect(Collectors.toList());
                // 判断数据不为空
                if (CollectionUtil.isNotEmpty(roomNodeRels)) {
                    // 获取第一个数据，会议室下人员只有一个对应的终端数据
                    RoomNodeRel roomNodeRel = roomNodeRels.get(ConstKit.DEFAULT_TYPE_ZERO);

                    // 不是桌牌类终端，判断关联的终端是否是墨水瓶终端
                    if (roomNodeRel.getRoomNodeRel() != null && roomNodeRel.getRoomNodeRel().getNode() != null && ObjectUtil.equal(roomNodeRel.getRoomNodeRel().getNode().getNodeType(), nodeType)) {
                        roomNodeRel = roomNodeRel.getRoomNodeRel();
                    }

                    // 判断当前终端是否桌牌类终端
                    if (ObjectUtil.equal(roomNodeRel.getNode().getNodeType(), nodeType)) {
                        // 组装默认数据，创建默认组装数据对象
                        UserLayoutTempInfoDTO userLayoutTempInfo = new UserLayoutTempInfoDTO();
                        // 判断是否有关联布局数据
                        if (roomNodeRel.getLayoutTemplateId() != null) {
                            // 有则获取对应的WiFi墨水瓶布局数据
                            RoomNodeRel finalRoomNodeRel = roomNodeRel;
                            List<LayoutTemplate> templates1 = templateList.stream().filter(item -> item.getPkid() != null && item.getPkid().equals(finalRoomNodeRel.getLayoutTemplateId())).collect(Collectors.toList());
                            // 判断获取的数据不为空
                            if (CollectionUtil.isNotEmpty(templates1)) {
                                LayoutTemplate layoutTemplate1 = templates1.get(ConstKit.DEFAULT_TYPE_ZERO);
                                // 获取模板方案以及方案细节
                                List<LayoutTemplateScheme> tempSchemesSpecify = tempSchemeList.stream().filter(thisTempScheme -> ObjectUtil.equal(layoutTemplate1.getPkid(), thisTempScheme.getTemplateId())).collect(Collectors.toList());
                                // 对应的模板方案数据
                                Map<Integer, List<LayoutTemplateDetail>> wiFiTempSchemesSpecify = new HashMap<>();
                                // 判断模板方案不为空
                                if (CollectionUtil.isNotEmpty(tempSchemesSpecify)) {
                                    // 循环方案获取数据
                                    for (LayoutTemplateScheme tempScheme : tempSchemesSpecify) {
                                        if (ObjectUtil.equal(layoutTemplate1.getTempType(), tempType)) {
                                            List<LayoutTemplateDetail> tempDetails = tempDetailList.stream().filter(tempDetail -> ObjectUtil.equal(tempScheme.getPkid(), tempDetail.getSchemeId())).collect(Collectors.toList());
                                            wiFiTempSchemesSpecify.put(tempScheme.getElementNum(), tempDetails);
                                        }
                                    }
                                }
                                // 不为空使用指定的数据，设置对应的参数
                                userLayoutTempInfo.setLayoutTemplate(layoutTemplate1).setTempSchemesMap(wiFiTempSchemesSpecify);
                            } else {
                                // 为空使用默认的数据，设置对应的参数
                                userLayoutTempInfo.setLayoutTemplate(layoutTemplate).setTempSchemesMap(nodeTempSchemes);
                            }
                        } else {
                            // 设置对应的参数
                            userLayoutTempInfo.setLayoutTemplate(layoutTemplate).setTempSchemesMap(nodeTempSchemes);
                        }
                        // 设置基础的数据
                        userLayoutTempInfo.setTopicUser(topicUser).setIsTablePlate(Boolean.FALSE).setNode(roomNodeRel.getNode());
                        // 放入人员模板对象中
                        userLayoutTempInfos.add(userLayoutTempInfo);
                    }
                }
            }
        }
        return userLayoutTempInfos;
    }

    /**
     * 刷新WiFi墨水屏桌牌
     *
     * @param meeting                   会议id
     * @param uploadUrl                 访问ip地址路径
     * @param wiFiInkUserLayoutTempInfo 人员刷WiFi墨水屏集合
     * @param wiFiLayoutTemplate        WiFi墨水屏模板默认数据
     * @return void
     * @author yangaodi
     * @date 2022/4/22 20:17:51
     */
    private void refreshWiFiInkTableCard(Boardroom boardroom, Meeting meeting, String uploadUrl, List<UserLayoutTempInfoDTO> wiFiInkUserLayoutTempInfo, LayoutTemplate wiFiLayoutTemplate, List<String> noPeopleNodeIds) {

        if (ObjectUtil.isNull(wiFiLayoutTemplate)) {
            return;
        }

        List<org.deskmedia.vo.UserLayoutTempInfo> sendDataList = new ArrayList<>();
        // 需要刷图的mac地址集合
        HashMap<String, String> macHashMap = new HashMap<>(16);
        // 图片存放地址
        String wifiTablePlatePath = uploadUrl + FilePathEnum.layout_template_path.getValue() + "/wifiTablePlate/";
        // 没人的参会终端刷空白图
        String noPeopleImgUrl = uploadUrl + wiFiLayoutTemplate.getBackgroundImg();

        // 判断数据不为空
        if (CollectionUtil.isNotEmpty(wiFiInkUserLayoutTempInfo)) {
            // 循环组装需要刷图的wifi墨水屏桌牌列表数据
            wiFiInkUserLayoutTempInfo.forEach(item -> {
                // 终端的mac地址
                String mac = item.getNode().getMac();
                // 过滤空mac终端并设置图片地址
                if (!StringUtils.isEmpty(mac) && mac.split("[.]").length == ConstKit.DEFAULT_TYPE_FOUR) {
                    macHashMap.put(item.getNode().getMac(), item.getNode().getMac());
                    org.deskmedia.vo.UserLayoutTempInfo sendData = new org.deskmedia.vo.UserLayoutTempInfo();
                    sendData.setMac(item.getNode().getMac());
                    sendData.setBmpPicUrl(wifiTablePlatePath + meeting.getPkid() + "/" + item.getTopicUser().getUserId() + ".bmp");
                    sendDataList.add(sendData);
                }
            });
        }

        //查询会议室下的未入座终端信息
        List<RoomNodeRel> roomNodeAssociationNodes = CollectionUtil.isNotEmpty(noPeopleNodeIds) ? roomNodeRelMapper.getRoomNodeAssociationNode(boardroom.getRoomNo(), noPeopleNodeIds) : null;
        // 判断数据不为空
        if (CollectionUtil.isNotEmpty(roomNodeAssociationNodes)) {
            // 筛选授权过的终端
            roomNodeAssociationNodes = roomNodeAssociationNodes.stream().filter(item -> item.getIsEnable()).collect(Collectors.toList());
            // 循环刷新空白数据
            roomNodeAssociationNodes.forEach(item -> {
                // 终端的mac地址
                String mac = null;
                // 判断是否是WiFi墨水屏类型
                if (item.getNode() != null && NodeTypeEnum.wifiTablePlate.getValue().equals(item.getNode().getNodeType())) {
                    // 终端的mac地址
                    mac = item.getNode().getMac();
                    // 判断关联的终端是WiFi墨水屏类型
                } else if (item.getRoomNodeRel() != null && item.getRoomNodeRel().getNode() != null && NodeTypeEnum.wifiTablePlate.getValue().equals(item.getRoomNodeRel().getNode().getNodeType())) {
                    // 判断是授权过的终端
                    if (item.getRoomNodeRel().getIsEnable()) {
                        // 终端的mac地址
                        mac = item.getRoomNodeRel().getNode().getMac();
                    }
                }
                // 刷空白的图片是查询是否有刷图的数据关联终端，有则不在刷空白的图
                String isMac = macHashMap.get(mac);
                // 过滤空mac终端并设置图片地址
                if (StringUtils.isEmpty(isMac) && !StringUtils.isEmpty(mac) && mac.split("[.]").length == ConstKit.DEFAULT_TYPE_FOUR) {
                    org.deskmedia.vo.UserLayoutTempInfo sendData = new org.deskmedia.vo.UserLayoutTempInfo();
                    sendData.setMac(mac);
                    sendData.setBmpPicUrl(noPeopleImgUrl);
                    sendDataList.add(sendData);
                }
            });
        }
        // 判断发送数据不为空
        if (sendDataList.size() > 0) {
            // 获取WiFI墨水屏服务IP配置

            String wiFiEInkServiceIp = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.WIFI_EINK_SERVICE_IP);
            // 判断数据是否为空，为空使用默认的
            wiFiEInkServiceIp = StringUtils.isEmpty(wiFiEInkServiceIp) ? ConstKit.WiFi_EInk_ServiceIp_Default : wiFiEInkServiceIp;
            // 打印
            logger.info("发送刷新WiFi墨水屏数据数量:{}   发送的数据：{}", sendDataList.size(), JSONObject.toJSONString(sendDataList));
            // 打印
            logger.info("发送刷新WiFi墨水屏请求地址:{}", wiFiEInkServiceIp + ConstKit.WiFi_EInk_BrushImage_Interface);

            try {
                TableSignUtils.refreshWiFiInkTableSign_mx(sendDataList, wiFiEInkServiceIp);
            } catch (IOException e) {
                logger.error("发送刷新WiFi墨水屏数据接口报错：", e);
                e.printStackTrace();
            }
        }
    }

    @Override
    public void createScreenAndRefresh(String meetingId, TopicUser topicUser, String imgSavePath, String rootPath) {
        Boardroom primaryBoardroom = roomMeetingService.findPrimaryBoardroomByMeetingId(meetingId);
        Meeting meeting = meetingService.getById(meetingId);

        List<TopicUser> topicUsers = new ArrayList<>();
        topicUsers.add(topicUser);

        //获取对应的终端信息
        TablePlateInfoDTO tablePlateInfo = roomNodeRelMapper.findTablePlateInfoByUserId(meetingId, topicUser.getTopicId(), topicUser.getUserId());
        if(ObjectUtil.isNull(tablePlateInfo)){
            return;
        }

        //获取会议人员桌牌模板信息
        Map<String, Object> dataMap = findUserLayoutTempData(primaryBoardroom, meeting, topicUser.getTopicId(), Collections.singletonList(topicUser));

        List<UserLayoutTempInfoDTO> userLayoutTempInfos = (List<UserLayoutTempInfoDTO>) dataMap.get("userLayoutTempInfos");

        Map<Integer, List<LayoutTemplateDetail>> tempSchemesMap = new HashMap();
        //查询会议模板
        LayoutTemplate layoutTemplate = layoutTemplateMapper.findTemplateByMeetingId(meetingId);
        //获取模板方案以及方案细节
        List<LayoutTemplateScheme> tempSchemes = layoutTemplateSchemeService.findTempSchemeByTempID(layoutTemplate.getPkid());
        if (!CollectionUtils.isEmpty(tempSchemes)) {
            //获取默认的布局详情信息
            List<String> tempSchemeIds = tempSchemes.stream().map(LayoutTemplateScheme::getPkid).collect(Collectors.toList());
            List<LayoutTemplateDetail> tempDetailList = layoutTemplateDetailService.lambdaQuery().in(LayoutTemplateDetail::getSchemeId, tempSchemeIds).list();

            for (LayoutTemplateScheme tempScheme : tempSchemes) {
                if (layoutTemplate != null && layoutTemplate.getTempType() == LayoutTemplateTypeEnum.front.getValue()) {
                    List<LayoutTemplateDetail> tempDetails = tempDetailList.stream().filter(thisTemp -> ObjectUtil.equal(thisTemp.getSchemeId(), tempScheme.getPkid())).collect(Collectors.toList());
                    tempSchemesMap.put(tempScheme.getElementNum(), tempDetails);
                }
            }
        }

        // 如果不是添加普通人员模板数据
        if (CollUtil.isEmpty(userLayoutTempInfos)) {
            UserLayoutTempInfoDTO userLayoutTempInfo = new UserLayoutTempInfoDTO();
            userLayoutTempInfo.setTopicUser(topicUser).setLayoutTemplate(layoutTemplate).setTempSchemesMap(tempSchemesMap).setIsTablePlate(false);
            userLayoutTempInfos.add(userLayoutTempInfo);
        }

        String backgroundimg = layoutTemplate.getBackgroundImg();
        String backgroundimgPath = rootPath + backgroundimg;
        //得到背景图片
        if (minioEnabled) {
            fileUtils.downMinioFile(backgroundimgPath);
        }

        //获取对应桌牌类型的默认模板
        Integer nodeType = tablePlateInfo.getNodeType();
        Integer tempType = 0;
        if(ObjectUtil.isNotNull(nodeType)){
            switch (nodeType){
                case 6://桌牌
                    tempType = LayoutTemplateTypeEnum.front.getValue();
                case 7://升降桌牌
                    break;
                case 9://墨水屏
                    tempType = LayoutTemplateTypeEnum.ink.getValue();
                    break;
                case 10://linux桌牌
                    tempType = LayoutTemplateTypeEnum.linux.getValue();
                    break;
                case 13://WiFi墨水屏
                    tempType = LayoutTemplateTypeEnum.wifi.getValue();
                    break;
                case 17://有线墨水屏
                    tempType = LayoutTemplateTypeEnum.wiredTablePlate.getValue();
                    break;
                case 18://国产桌牌
                    tempType = LayoutTemplateTypeEnum.linux.getValue();
                    break;
            }
        }
        List<LayoutTemplate> layoutTemplates = this.lambdaQuery().list();
        Integer finalTempType = tempType;
        List<LayoutTemplate> layoutTemplateList = layoutTemplates.stream().filter(thisLayoutTemp -> ObjectUtil.equal(thisLayoutTemp.getTempType(), finalTempType)).collect(Collectors.toList());

        //设置对应模板才能刷
        if(layoutTemplateList.size() > 0){
            LayoutTemplate nodeLayoutTemplate = new LayoutTemplate();
            // 获取的默认模板
            List<LayoutTemplate> templates = layoutTemplateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
            // 判断默认的模板数据是否不为空
            if (CollectionUtil.isNotEmpty(templates)) {
                // 获取默认的单个数据
                nodeLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
            } else {
                // 为空获取集合中第一个数据
                nodeLayoutTemplate = layoutTemplateList.get(ConstKit.DEFAULT_TYPE_ZERO);
            }

            Map<Integer, List<LayoutTemplateDetail>> nodeTempSchemesMap = new HashMap();
            //获取模板方案以及方案细节
            List<LayoutTemplateScheme> nodeTempSchemes = layoutTemplateSchemeService.findTempSchemeByTempID(nodeLayoutTemplate.getPkid());
            if (!CollectionUtils.isEmpty(nodeTempSchemes)) {
                //获取默认的布局详情信息
                List<String> tempSchemeIds = nodeTempSchemes.stream().map(LayoutTemplateScheme::getPkid).collect(Collectors.toList());
                List<LayoutTemplateDetail> tempDetailList = layoutTemplateDetailService.lambdaQuery().in(LayoutTemplateDetail::getSchemeId, tempSchemeIds).list();

                for (LayoutTemplateScheme tempScheme : nodeTempSchemes) {
                    if (layoutTemplate != null && layoutTemplate.getTempType() == LayoutTemplateTypeEnum.front.getValue()) {
                        List<LayoutTemplateDetail> tempDetails = tempDetailList.stream().filter(thisTemp -> ObjectUtil.equal(thisTemp.getSchemeId(), tempScheme.getPkid())).collect(Collectors.toList());
                        nodeTempSchemesMap.put(tempScheme.getElementNum(), tempDetails);
                    }
                }
            }

            UserLayoutTempInfoDTO userLayoutTempInfo = new UserLayoutTempInfoDTO();
            userLayoutTempInfo.setTopicUser(topicUser).setLayoutTemplate(nodeLayoutTemplate).setTempSchemesMap(nodeTempSchemesMap).setIsTablePlate(false);
            userLayoutTempInfos.add(userLayoutTempInfo);

            backgroundimg = nodeLayoutTemplate.getBackgroundImg();
            backgroundimgPath = rootPath + backgroundimg;
            //得到背景图片
            if (minioEnabled) {
                fileUtils.downMinioFile(backgroundimgPath);
            }
        }

        // 未设置模板的桌牌/墨水屏使用会议绑定的模板
        for (UserLayoutTempInfoDTO userLayoutTempInfo : userLayoutTempInfos) {
            if (userLayoutTempInfo.getLayoutTemplate() == null || userLayoutTempInfo.getLayoutTemplate().getPkid() == null) {
                userLayoutTempInfo.setLayoutTemplate(layoutTemplate);
                userLayoutTempInfo.setTempSchemesMap(tempSchemesMap);
            }
        }

        if (userLayoutTempInfos.size() > 0) {
            // 创建前屏
            userLayoutTempInfos.forEach(e -> {
                createScreen(e, meetingId, imgSavePath, rootPath);
            });
        }

        // 是否刷新前屏和桌牌
        boolean flag = isRefresh(meetingId, topicUser.getTopicId());

        if (flag) {
            //获取所有默认布局
            layoutTemplates = layoutTemplates.stream().filter(thisLayoutTemp -> ObjectUtil.equal(thisLayoutTemp.getCreateType(), ConstKit.ENCODE_TYPE_ON)).collect(Collectors.toList());
            Map<Integer, List<LayoutTemplate>> mapByTempType = layoutTemplates.stream().collect(Collectors.groupingBy(LayoutTemplate::getTempType));
            List<LayoutTemplate> newTemplateList = new ArrayList<>();
            List<LayoutTemplate> netTemplateList = new ArrayList<>();

            if(ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.linux.getValue()))){
                newTemplateList = mapByTempType.get(LayoutTemplateTypeEnum.linux.getValue());
            }
            if(ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.wiredTablePlate.getValue()))){
                netTemplateList = mapByTempType.get(LayoutTemplateTypeEnum.wiredTablePlate.getValue());
            }

            //查询默认的桌牌、有线墨水屏布局
            LayoutTemplate newLayoutTemplate = new LayoutTemplate();
            LayoutTemplate netLayoutTemplate = new LayoutTemplate();

            // 判断查询新款桌牌布局不为空
            if (newTemplateList.size() >0) {
                // 获取的默认模板
                List<LayoutTemplate> templates = newTemplateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
                // 判断默认的模板数据是否不为空
                if (CollectionUtil.isNotEmpty(templates)) {
                    // 获取默认的单个数据
                    newLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
                } else {
                    // 为空获取集合中第一个数据
                    newLayoutTemplate = newTemplateList.get(ConstKit.DEFAULT_TYPE_ZERO);
                }
            }

            // 判断查询的墨水屏前屏布局不为空
            if (netTemplateList.size() >0) {
                // 获取的默认模板
                List<LayoutTemplate> templates = netTemplateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
                // 判断默认的模板数据是否不为空
                if (CollectionUtil.isNotEmpty(templates)) {
                    // 获取默认的单个数据
                    netLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
                } else {
                    // 为空获取集合中第一个数据
                    netLayoutTemplate = netTemplateList.get(ConstKit.DEFAULT_TYPE_ZERO);
                }
            }

            Map<String, LayoutTemplate> templateMap = new HashMap<>();
            templateMap.put("layoutTemplate", layoutTemplate);
            templateMap.put("newLayoutTemplate", newLayoutTemplate);
            templateMap.put("netLayoutTemplate", netLayoutTemplate);

            // 刷新桌牌的IP和图片地址信息列表
            Map<String, List<TablePlateInfoDTO>> tablePlateInfos = getTablePlateInfos(topicUsers, null, meetingId, false, templateMap);
            // 查询桌牌配置的线程数量
            String threadString = paramConfigBusinessService.findValueOrEnumDefault(primaryBoardroom.getPkid(), BoardroomParamConfig.TABLE_CARD_THREAD_NUMBER);

            // 桌牌线程执行数量，默认为3
            int threadNumber = StringUtils.isEmpty(threadString) ? ConstKit.DEFAULT_TYPE_THREE : Integer.parseInt(threadString);
            // 正在刷新时等待
            while (true) {
                // 等待上一次桌牌刷新完毕
                if (deque.isEmpty()) {
                    // 桌牌信息放入队列
                    deque.add(tablePlateInfos);
                    // 创建桌牌队列可运行对象
                    TablePlateQueueRunnable tablePlateQueueRunnable = new TablePlateQueueRunnable(deque, threadNumber, minioEnabled);
                    // 提交单一线程， 进行处理业务逻辑
                    Constants.SCHEDULED_EXECUTOR_SERVICE.submit(tablePlateQueueRunnable);
                    break;
                }else {
                    logger.info("当前正在刷新前屏，等待中");
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    @Override
    public void refreshTablePlate(String meetingId, Boolean start, String uploadUrl) {
        //获取会议室信息
        Boardroom primaryBoardroom = roomMeetingService.findPrimaryBoardroomByMeetingId(meetingId);

        List<MeetingTopic> meetingTopics = meetingTopicMapper.getSortedMeetingTopicsByMeetingId(meetingId);
        String topicId = meetingTopics.get(0).getPkid();
        for (MeetingTopic meetingTopic : meetingTopics) {
            if (meetingTopic.getStatus().equals(MeetingTopicStatus.progress.getValue())) {
                topicId = meetingTopic.getPkid();
            }
        }

        // 查询所有参会人员
        List<TopicUser> topicUsers = topicUserMapper.findTopicUserByMeetingIdAndTopicIdAndUserId(meetingId, topicId, null);
        // 获取会议的前屏模板，用于linux桌牌
        LayoutTemplate layoutTemplate = layoutTemplateMapper.findTemplateByMeetingId(meetingId);
        if (layoutTemplate == null) {
            layoutTemplate = layoutTemplateMapper.getDefaultBeforeScreenTemplate();
        }
        // 查询当前会议信息
        Meeting meeting = meetingService.getById(meetingId);
        //获取所有默认布局
        LambdaQueryWrapperX<LayoutTemplate> layoutTemplateLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        layoutTemplateLambdaQueryWrapperX.eq(LayoutTemplate::getCreateType, ConstKit.ENCODE_TYPE_ON);
        List<LayoutTemplate> layoutTemplates = layoutTemplateMapper.selectList(layoutTemplateLambdaQueryWrapperX);
        Map<Integer, List<LayoutTemplate>> mapByTempType = layoutTemplates.stream().collect(Collectors.groupingBy(LayoutTemplate::getTempType));
        List<LayoutTemplate> newTemplateList = new ArrayList<>();
        List<LayoutTemplate> netTemplateList = new ArrayList<>();
        List<LayoutTemplate> templateList = new ArrayList<>();

        if (ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.linux.getValue()))) {
            newTemplateList = mapByTempType.get(LayoutTemplateTypeEnum.linux.getValue());
        }
        if (ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.wiredTablePlate.getValue()))) {
            netTemplateList = mapByTempType.get(LayoutTemplateTypeEnum.wiredTablePlate.getValue());
        }
        if (ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.wifi.getValue()))) {
            templateList = mapByTempType.get(LayoutTemplateTypeEnum.wifi.getValue());
        }

        // WiFi墨水瓶前屏布局
        LayoutTemplate wiFiLayoutTemplate = null;
        // 判断查询的墨水瓶前屏布局不为空
        if (CollectionUtil.isNotEmpty(templateList)) {
            // 获取的默认模板
            List<LayoutTemplate> templates = templateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
            // 判断默认的模板数据是否不为空
            if (CollectionUtil.isNotEmpty(templates)) {
                // 获取默认的单个数据
                wiFiLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
            } else {
                // 为空获取集合中第一个数据
                wiFiLayoutTemplate = templateList.get(ConstKit.DEFAULT_TYPE_ZERO);
            }
        }

        // 获取人员对应的终端id集合
        List<String> nodeIdList = topicUsers.stream().map(TopicUser::getNodeId).collect(Collectors.toList());
        // 根据会议室编号与终端id集合查询会议室下的终端与被关联的终端信息
        List<RoomNodeRel> roomNodeList = roomNodeRelMapper.getRoomNodeAssociationNode(primaryBoardroom.getRoomNo(), nodeIdList);
        // 获取WiFi墨水瓶创建人员前屏模板信息
        List<UserLayoutTempInfoDTO> wiFiInkUserLayoutTempInfo = this.getTableUserLayoutTempInfo(roomNodeList, topicUsers, templateList, wiFiLayoutTemplate, NodeTypeEnum.wifiTablePlate.getValue());
        // 刷新WiFi墨水屏桌牌
        this.refreshWiFiInkTableCard(primaryBoardroom, meeting, uploadUrl, wiFiInkUserLayoutTempInfo, wiFiLayoutTemplate, null);

        //查询默认的桌牌、有线墨水屏布局
        LayoutTemplate newLayoutTemplate = new LayoutTemplate();
        LayoutTemplate netLayoutTemplate = new LayoutTemplate();

        // 判断查询新款桌牌布局不为空
        if (newTemplateList.size() > 0) {
            // 获取的默认模板
            List<LayoutTemplate> templates = newTemplateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
            // 判断默认的模板数据是否不为空
            if (CollectionUtil.isNotEmpty(templates)) {
                // 获取默认的单个数据
                newLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
            } else {
                // 为空获取集合中第一个数据
                newLayoutTemplate = newTemplateList.get(ConstKit.DEFAULT_TYPE_ZERO);
            }
        }

        // 判断查询的墨水屏前屏布局不为空
        if (netTemplateList.size() > 0) {
            // 获取的默认模板
            List<LayoutTemplate> templates = netTemplateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
            // 判断默认的模板数据是否不为空
            if (CollectionUtil.isNotEmpty(templates)) {
                // 获取默认的单个数据
                netLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
            } else {
                // 为空获取集合中第一个数据
                netLayoutTemplate = netTemplateList.get(ConstKit.DEFAULT_TYPE_ZERO);
            }
        }
        Map<String, LayoutTemplate> templateMap = new HashMap<>();
        templateMap.put("layoutTemplate", layoutTemplate);
        templateMap.put("newLayoutTemplate", newLayoutTemplate);
        templateMap.put("netLayoutTemplate", netLayoutTemplate);

        // 刷新桌牌的IP和图片地址信息列表
        Map<String, List<TablePlateInfoDTO>> tablePlateInfos = getTablePlateInfos(topicUsers, null, meetingId, !start, templateMap);
        String threadString = paramConfigBusinessService.findValueOrEnumDefault(primaryBoardroom.getPkid(), BoardroomParamConfig.TABLE_CARD_THREAD_NUMBER);
        int threadNumber = StringUtils.isEmpty(threadString) ? 3 : Integer.parseInt(threadString);

        // 正在刷新时等待
        while (true) {
            // 等待上一次桌牌刷新完毕
            if (deque.isEmpty()) {
                // 桌牌信息放入队列
                deque.add(tablePlateInfos);
                // 创建桌牌队列可运行对象
                TablePlateQueueRunnable tablePlateQueueRunnable = new TablePlateQueueRunnable(deque, threadNumber, minioEnabled);
                // 提交单一线程， 进行处理业务逻辑
                Constants.SCHEDULED_EXECUTOR_SERVICE.submit(tablePlateQueueRunnable);
                break;
            }else {
                logger.info("当前正在刷新前屏，等待中");
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 创建前屏
     *
     * @param
     * @return void
     * @author yezhendong
     * @date 2019/11/6
     */
    private void createScreen(UserLayoutTempInfoDTO userLayoutTempInfo, String meetingId, String imgSavePath, String rootPath) {

        User user = Optional.ofNullable(userLayoutTempInfo.getTopicUser()).map(TopicUser::getUser).orElse(null);
        Tenant contextTenant = SystemContextHelper.getContextTenant();

        if (user == null) {
            user = userService.getById(userLayoutTempInfo.getTopicUser().getUserId());
            userLayoutTempInfo.getTopicUser().setUser(user);
        }
        if(userLayoutTempInfo.getTopicUser().getUser() == null){
            return;
        }

        logger.info("开始创建前屏，用户昵称={}", user.getNickname());
        LayoutTemplate layoutTemplate = userLayoutTempInfo.getLayoutTemplate();
        int muiFlag = 0;
        if (user != null && layoutTemplate != null) {
            Map<Integer, List<LayoutTemplateDetail>> tempSchemesMap = userLayoutTempInfo.getTempSchemesMap();
            // 如果没有数据则是特殊模板人员，设置模板数据
            if (tempSchemesMap == null || tempSchemesMap.size() == 0) {
                tempSchemesMap = new HashMap<>();
                List<LayoutTemplateScheme> layoutTemplateSchemes = layoutTemplateSchemeMapper.findTempSchemeByTempID(layoutTemplate.getPkid());
                if (!CollectionUtils.isEmpty(layoutTemplateSchemes)) {
                    List<String> schemesIds = layoutTemplateSchemes.stream().map(LayoutTemplateScheme::getPkid).collect(Collectors.toList());
                    List<LayoutTemplateDetail> layoutTemplateDetailList = layoutTempDetailMapper.findLayoutTempDetailBySchemeIds(schemesIds);
                    for (LayoutTemplateScheme layoutTemplateScheme : layoutTemplateSchemes) {
                        List<LayoutTemplateDetail> layoutTemplateDetails = layoutTemplateDetailList.stream().filter(layoutTemplateDetail -> ObjectUtil.equal(layoutTemplateScheme.getPkid(), layoutTemplateDetail.getSchemeId())).collect(Collectors.toList());
                        tempSchemesMap.put(layoutTemplateScheme.getElementNum(), layoutTemplateDetails);
                    }
                }
            }
            List<LayoutTemplateDetail> layoutTemplateDetails = new ArrayList<>();
            //获取是否名称显示
            // 查询显示名称方式配置
            ShowNameMethod showNameMethodConfig = paramConfigBusinessService.getShowNameMethodConfig(contextTenant.getPkid());
            if (showNameMethodConfig.equals(ShowNameMethod.showName)) {
                layoutTemplateDetails = tempSchemesMap.get(user.getUserName().length());
            } else {
                layoutTemplateDetails = tempSchemesMap.get(user.getNickname().length());
            }
            //默认方案
            List<LayoutTemplateDetail> details = tempSchemesMap.get(0);
            //无默认方案
            if (CollectionUtils.isEmpty(details)) {
                return;
            }
            List<LayoutTemplateDetail> layoutTemplateDetailList;
            if (CollectionUtils.isEmpty(layoutTemplateDetails)) {
                layoutTemplateDetailList = new ArrayList<>(details);
            } else {
                layoutTemplateDetailList = new ArrayList<>(layoutTemplateDetails);
                muiFlag = 1;
                for (LayoutTemplateDetail layoutTemplateDetail : details) {
                    if (!StringUtils.isEmpty(layoutTemplateDetail.getElementType()) && layoutTemplateDetail.getElementType().intValue() != TempElementType.userName.getValue()) {
                        layoutTemplateDetailList.add(layoutTemplateDetail);
                    }
                }
            }
            /*
             * 生成桌牌图片代码
             */
            User finalUser = user;
            Integer finalMuiFlag = muiFlag;

            try {
                createimage(layoutTemplate, meetingId, finalUser, null, layoutTemplateDetailList, rootPath, imgSavePath, finalMuiFlag, userLayoutTempInfo.getIsTablePlate());
            } catch (IOException e) {
                e.printStackTrace();
            }

            logger.info("完成创建参会用户刷图图片创建，用户昵称={}", user.getNickname());
        }

    }

    /**
     * 获得刷新桌牌的IP和图片地址信息列表
     *
     * @param editUsers
     * @param meetingId
     * @param isFinish    是否设置空白图（结束会议刷空白图）
     * @param templateMap 会议绑定的模板
     * @return java.util.Map<java.lang.String, java.util.List < com.deskmedia.core.entity.other.TablePlateInfo>>
     * @author yezhendong
     * @date 2019/8/8
     */
    private Map<String, List<TablePlateInfoDTO>> getTablePlateInfos(List<TopicUser> editUsers, List<String> noPeopleNodeIds, String meetingId, Boolean isFinish, Map<String, LayoutTemplate> templateMap) {
        //前屏背景布局
        LayoutTemplate layoutTemplate = templateMap.get("layoutTemplate");
        //新款桌牌背景布局
        LayoutTemplate newLayoutTemplate = templateMap.get("newLayoutTemplate");
        //有线墨水屏背景布局
        LayoutTemplate netLayoutTemplate = templateMap.get("netLayoutTemplate");

        // 普通桌牌列表
        List<TablePlateInfoDTO> normalTablePlateInfos = new ArrayList<>();
        // 墨水屏列表
        List<TablePlateInfoDTO> inkInfos = new ArrayList<>();
        // linux桌牌
        List<TablePlateInfoDTO> linuxTablePlateInfos = new ArrayList<>();
        // 新款桌牌
        List<TablePlateInfoDTO> newTablePlateInfos = new ArrayList<>();
        // 网络墨水屏
        List<TablePlateInfoDTO> netInkInfoDTOs = new ArrayList<>();

        String tablePlatePath = uploadRoot + FilePathEnum.layout_template_path.getValue() + "/tablePlate/";
        String tablePlatePathUrl = uploadUrl + FilePathEnum.layout_template_path.getValue() + "/tablePlate/";
        String newTablePlatePath = uploadRoot + FilePathEnum.layout_template_path.getValue() + "/newTablePlate/";
        String inkPath = uploadRoot + FilePathEnum.layout_template_path.getValue() + "/ink/";
        String netinkPath = uploadRoot + FilePathEnum.layout_template_path.getValue() + "/netink/";
        // 没人的参会终端刷空白图
        String noPeopleImgUrl = uploadRoot + layoutTemplate.getBackgroundImg();
        String noPeopleHttpUrl = uploadUrl + layoutTemplate.getBackgroundImg();
        String noPeopleInkImgUrl = uploadRoot + FilePathEnum.layout_template_path.getValue() + "/ink/nonePeople.bmp";
        String noPeopleNetInkImgUrl = uploadRoot + netLayoutTemplate.getBackgroundImg();
        String noPeopleNewImgUrl = uploadRoot + newLayoutTemplate.getBackgroundImg();
        // 筛选有终端的人员id列表
        List<String> nodeIds = editUsers.stream()
                .filter(topicUser -> ObjectUtil.isNotNull(topicUser.getNodeId()) && !org.apache.commons.lang3.StringUtils.equals(topicUser.getNodeId(), "0"))
                .map(TopicUser::getNodeId).collect(Collectors.toList());
        if (nodeIds.size() > 0) {
            // 查询带桌牌的参会终端
            List<TablePlateInfoDTO> nodeInfos = roomNodeRelMapper.findNodeInfosByNodeIds(meetingId, nodeIds);

            if (nodeInfos != null && !nodeInfos.isEmpty()) {
                // 过滤空ip终端并设置图片地址
                nodeInfos.forEach(nodeInfo -> {
                    String ip = nodeInfo.getIp();
                    TopicUser thisTopicUser = editUsers.stream().filter(topicUser -> ObjectUtil.equal(topicUser.getNodeId(), nodeInfo.getNodeId())).findFirst().orElse(new TopicUser());
                    if (ObjectUtil.isNotNull(thisTopicUser.getUserId())) {
                        nodeInfo.setUserId(thisTopicUser.getUserId());
                        if (!StringUtils.isEmpty(ip) && ip.split("[.]").length == 4) {
                            if (NodeTypeEnum.inkScreen.getValue() == nodeInfo.getNodeType()) {
                                // 墨水屏
                                nodeInfo.setImgUrl(isFinish ? noPeopleInkImgUrl : inkPath + meetingId + "/" + nodeInfo.getUserId() + ".bmp");
                                inkInfos.add(nodeInfo);
                            } else if (NodeTypeEnum.tablePlate.getValue() == nodeInfo.getNodeType() || NodeTypeEnum.liftTablePlate.getValue() == nodeInfo.getNodeType()) {
                                // 桌牌
                                nodeInfo.setImgUrl(isFinish ? noPeopleImgUrl : tablePlatePath + meetingId + "/" + nodeInfo.getUserId() + ".jpg");
                                nodeInfo.setHttpUrl(isFinish ? noPeopleHttpUrl : tablePlatePathUrl + meetingId + "/" + nodeInfo.getUserId() + ".jpg");
                                normalTablePlateInfos.add(nodeInfo);
                            } else if (NodeTypeEnum.newTablePlate.getValue() == nodeInfo.getNodeType()) {
                                // 新款桌牌
                                nodeInfo.setImgUrl(isFinish ? noPeopleNewImgUrl : newTablePlatePath + meetingId + "/" + nodeInfo.getUserId() + ".jpg");
                                newTablePlateInfos.add(nodeInfo);
                            } else if (NodeTypeEnum.wiredTablePlate.getValue() == nodeInfo.getNodeType()) {
                                // 网络墨水屏
                                nodeInfo.setImgUrl(isFinish ? noPeopleNetInkImgUrl : netinkPath + meetingId + "/" + nodeInfo.getUserId() + ".bmp");
                                netInkInfoDTOs.add(nodeInfo);
                            } else {
                                // 校验linux模板
                                LayoutTemplate linuxTemplate = layoutTemplate;
                                if (linuxTemplate.getTempType() != LayoutTemplateTypeEnum.linux.getValue()) {
                                    linuxTemplate = newLayoutTemplate;
                                }
                                if (linuxTemplate != null) {
                                    // linux桌牌
                                    if (isFinish) {
                                        nodeInfo.setImgUrl(ConstKit.NO_IMG_URL);
                                        nodeInfo.setImageData(viewBackgroundData(linuxTemplate.getPkid()));
                                    } else {
                                        User user = null;
                                        for (TopicUser topicUser : editUsers) {
                                            if (topicUser.getUserId().equals(nodeInfo.getUserId())) {
                                                user = topicUser.getUser();
                                            }
                                        }
                                        if (user != null) {
                                            nodeInfo.setImageData(transferLayoutTempToData(user, linuxTemplate));
                                        linuxTablePlateInfos.add(nodeInfo);
                                        }
                                    }
                                } else {
                                    logger.error("无linux桌牌类型");
                                }
                            }
                        }
                    }
                });
            }
        }

        // 未入座终端列表，需要刷空白桌牌图片
        List<TablePlateInfoDTO> noSeatNodeInfoDTOs = new ArrayList<>();

        // 判断刷新空白的数据不为空
        if (CollectionUtil.isNotEmpty(noPeopleNodeIds)) {
            // 筛选出指定刷空白桌牌的议题人员终端数据
            List<String> specifyBlankNodeIds = noPeopleNodeIds.stream()
                    .filter(nodeId -> !org.apache.commons.lang3.StringUtils.equals(nodeId, "0") && !nodeIds.contains(nodeId))
                    .collect(Collectors.toList());
            // 判断筛选数据不为空
            if (CollectionUtil.isNotEmpty(specifyBlankNodeIds)) {
                // 根据会议id与终端id集合查询指定刷新空白数据信息集合


                List<TablePlateInfoDTO> specifyBlankNodeInfos = roomNodeRelMapper.findSpecifyBlankNodeInfosNodeIds(meetingId, specifyBlankNodeIds);
                // 指定刷空白桌牌终端id集合数据放入查空白桌牌终端集合中
                noSeatNodeInfoDTOs.addAll(specifyBlankNodeInfos);
                // 去重重复的数据
                noSeatNodeInfoDTOs = noSeatNodeInfoDTOs.stream().distinct().collect(Collectors.toList());
            }
        }

        if (noSeatNodeInfoDTOs != null && !noSeatNodeInfoDTOs.isEmpty()) {
            // 过滤空ip终端并设置图片地址
            noSeatNodeInfoDTOs.forEach(noSeatNodeInfo -> {
                String ip = noSeatNodeInfo.getIp();
                if (!StringUtils.isEmpty(ip) && ip.split("[.]").length == 4) {
                    if (NodeTypeEnum.inkScreen.getValue() == noSeatNodeInfo.getNodeType()) {
                        // 墨水屏
                        noSeatNodeInfo.setImgUrl(noPeopleInkImgUrl);
                        inkInfos.add(noSeatNodeInfo);
                    } else if (NodeTypeEnum.tablePlate.getValue() == noSeatNodeInfo.getNodeType() || NodeTypeEnum.liftTablePlate.getValue() == noSeatNodeInfo.getNodeType()) {
                        // 普通桌牌
                        noSeatNodeInfo.setImgUrl(noPeopleImgUrl);
                        noSeatNodeInfo.setHttpUrl(noPeopleHttpUrl);
                        normalTablePlateInfos.add(noSeatNodeInfo);
                    }else if(NodeTypeEnum.newTablePlate.getValue() == noSeatNodeInfo.getNodeType()){
                        // 新款桌牌
                        noSeatNodeInfo.setImgUrl(noPeopleImgUrl);
                        newTablePlateInfos.add(noSeatNodeInfo);
                    } else if (NodeTypeEnum.newTablePlate.getValue() == noSeatNodeInfo.getNodeType()) {
                        // 新款桌牌
                        noSeatNodeInfo.setImgUrl(noPeopleNewImgUrl);
                        newTablePlateInfos.add(noSeatNodeInfo);
                    } else if (NodeTypeEnum.wiredTablePlate.getValue() == noSeatNodeInfo.getNodeType()) {
                        // 有线墨水屏
                        noSeatNodeInfo.setImgUrl(noPeopleNetInkImgUrl);
                        netInkInfoDTOs.add(noSeatNodeInfo);
                    }  else {
                        noSeatNodeInfo.setImgUrl(ConstKit.NO_IMG_URL);
                        noSeatNodeInfo.setImageData(viewBackgroundData(layoutTemplate.getPkid()));
                        linuxTablePlateInfos.add(noSeatNodeInfo);
                    }
                }
            });
        }

        Map<String, List<TablePlateInfoDTO>> tablePlateMap = new HashMap<>();
        // 存储到map中
        tablePlateMap.put(ConstKit.NORMAL_TABLEPLATE_LIST_NAME, normalTablePlateInfos);
        tablePlateMap.put(ConstKit.INK_TABLEPLATE_LIST_NAME, inkInfos);
        tablePlateMap.put(ConstKit.LINUX_TABLEPLATE_LIST_NAME, linuxTablePlateInfos);
        tablePlateMap.put(ConstKit.NEW_TABLEPLATE_LIST_NAME, newTablePlateInfos);
        tablePlateMap.put(ConstKit.NET_INK_TABLEPLATE_LIST_NAME, netInkInfoDTOs);
        return tablePlateMap;
    }

    /**
     * 判断是否刷新前屏/桌牌
     *
     * @param meetingId
     * @param topicId
     * @return boolean
     * @author yezhendong
     * @date 2019/8/7
     */
    private boolean isRefresh(String meetingId, String topicId) {
        // 是否刷新前屏和桌牌
        boolean isRefresh = false;

        //获取会议单位
        MeetingUnitEnum meetingUnitConfig = paramConfigBusinessService.getMeetingUnitConfig(meetingId);
        boolean isTopicUnit = MeetingUnitEnum.topic.equals(meetingUnitConfig);


        // 议题模式下执行
        if (isTopicUnit) {
            MeetingTopic meetingTopic = meetingTopicService.lambdaQuery().eq(MeetingTopic::getMeetingId, meetingId).eq(MeetingTopic::getStatus, MeetingTopicStatus.progress.getValue()).list().stream().findFirst().orElse(null);
            // 传入议题不是正在进行中的议题
            if (meetingTopic != null && topicId.equals(meetingTopic.getPkid())) {
                isRefresh = true;
            }
        }else{
            // 当前会议不是正在进行中则不刷（实时数据，重新查找）
            Meeting meeting = meetingService.getById(meetingId);
            if (MeetingStatus.progress.getValue().equals(meeting.getStatus()) || MeetingStatus.prepare.getValue().equals(meeting.getStatus())) {
                isRefresh = true;
            }
        }


        return isRefresh;
    }

    /**
     * 生成图片
     *
     * @throws Exception
     */
    public void createimage(LayoutTemplate layoutTemplate, String meetingId, User user, String meetingName,
                            List<LayoutTemplateDetail> layoutTemplateDetails, String rootpath, String savePath, Integer muliFlage, Boolean isTablePlate) throws
            IOException {
        int width;
        int height;
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        String backgroundimg = layoutTemplate.getBackgroundImg();
        if (StringUtils.isEmpty(backgroundimg)) {
            throw new OtherException("背景图片路径不存在");
        }
        Integer tempType = layoutTemplate.getTempType();
        if (StringUtils.isEmpty(tempType)) {
            throw new OtherException("模板类型不存在");
        }
        String tempid = layoutTemplate.getPkid();
        if (StringUtils.isEmpty(tempid)) {
            throw new OtherException("模板id不存在");
        }
        String backgroundimgPath = rootpath + backgroundimg;
        //得到背景图片
        BufferedImage bimg = ImageIO.read(new File(backgroundimgPath));
        // 获取图片分辨率
        width = bimg.getWidth();
        height = bimg.getHeight();

        //创建一个对象
        BufferedImage bufferImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics mainPic = bufferImage.getGraphics();
        mainPic.drawImage(bimg, 0, 0, width, height, null);


        //生成图片信息
        Graphics2D g2 = bufferImage.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        // 形状反锯齿
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // 文字反锯齿
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        //提高像素
        g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        // 判断是否是WiFi墨水瓶类型
        if (LayoutTemplateTypeEnum.wifi.getValue().equals(layoutTemplate.getTempType())) {
            // 重置BufferedImage对象
            bufferImage = new BufferedImage(width, height, BufferedImage.TYPE_USHORT_565_RGB);
            for (int i = 0; i < width; ++i) {
                for (int j = 0; j < height; ++j) {
                    bufferImage.setRGB(i, j, Color.WHITE.getRGB());
                }
            }
            // 重置Graphics2D对象，生成图片信息
            g2 = bufferImage.createGraphics();
            g2.setBackground(Color.WHITE);
            g2.clearRect(0, 0, width, height);
            g2.drawImage(bimg, 0, 0, width, height, null);
        }
        //前屏图片固定显示用户真实名称
        String userName = user.getUserName();
        String company = user.getCompany();
        String userrank = user.getUserRank();
        if (org.springframework.util.StringUtils.isEmpty(company)) {
            company = "";
        }
        if (org.springframework.util.StringUtils.isEmpty(userrank)) {
            userrank = "";
        }
        //是否含有多字方案 否则 采用默认方案
        List<String> userNameArray = new ArrayList<>();
        if (muliFlage.intValue() == 1) {
            for (int i = 0; i < userName.length(); i++) {
                userNameArray.add(userName.substring(i, i + 1));
            }
        }

        //获取模板方案字体
        Set<String> systemFontIds = layoutTemplateDetails.stream().map(LayoutTemplateDetail::getSystemFontId).filter(StrUtil::isNotBlank).collect(Collectors.toSet());
        //去除已缓存的
        systemFontIds.removeIf(SystemFont.FONT_CACHE_MAP::containsKey);
        if(systemFontIds.size()>0){
            List<SystemFont> systemFontList = systemFontService.listByIds(systemFontIds);
            for (SystemFont systemFont : systemFontList) {

                try (InputStream inputStream = Files.newInputStream(Paths.get(rootpath.concat(systemFont.getFontPath())))) {
                    Font font = Font.createFont(Font.TRUETYPE_FONT, inputStream);
                    SystemFont.FONT_CACHE_MAP.put(systemFont.getPkid(), font);
                    //注册字体
                    GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
                } catch (Exception e) {
                    logger.warn(MessageFormat.format("使用无纸化字体时出错，预计会导致生成的前屏图片字体与模板中设置的不一致，字体名称={0}, 字体id={1}", systemFont.getFontName(), systemFont.getPkid()));
                }
            }
        }

        for (LayoutTemplateDetail layoutTemplateDetail1 : layoutTemplateDetails) {
            int tLeft = 0;
            int tTop = 0;
            if (layoutTemplateDetail1.getElementStartPoint().split(",").length > 1) {
                tLeft = Integer.valueOf(layoutTemplateDetail1.getElementStartPoint().split(",")[0]).intValue();
                tTop = Integer.valueOf(layoutTemplateDetail1.getElementStartPoint().split(",")[1]).intValue();
            }
            int realTop = tTop;
            Integer tHeight = layoutTemplateDetail1.getElementHeight().intValue();
            Integer tWidth = layoutTemplateDetail1.getElementWidth().intValue();
            Integer horizontalalign = layoutTemplateDetail1.getHorizontalAlign();/*左对齐=1,居中=2,右对齐=3*/
            Integer tTextSize = layoutTemplateDetail1.getTextSize().intValue();//* 72 / 96;
            String tTextColor = layoutTemplateDetail1.getTextColor();
            Integer elementType = layoutTemplateDetail1.getElementType();//参会人员=1,人员职务=2,人员单位=3,
            String systemFontId = layoutTemplateDetail1.getSystemFontId();
            String drawString = "";
            if (elementType.intValue() == TempElementType.userName.getValue()) {
                if (userNameArray.size() > 0) {
                    if ((layoutTemplateDetail1.getSort() - 1) < userNameArray.size()) {
                        drawString = userNameArray.get(layoutTemplateDetail1.getSort() - 1);
                    } else {
                        continue;
                    }
                } else {
                    drawString = userName;
                }
            } else if (elementType.intValue() == TempElementType.position.getValue()) {
                drawString = userrank;
            } else if (elementType.intValue() == TempElementType.department.getValue()) {
                drawString = company;
            } else if (elementType.intValue() == TempElementType.meetingName.getValue()) {
                drawString = meetingName;
            } else {
                continue;
            }

            Font font = Optional.ofNullable(systemFontId).filter(BaseEntity::validPrimaryKey).map(e -> SystemFont.FONT_CACHE_MAP.get(e)).orElse(new Font(SystemFont.DEFAULT_SYSTEM_FONT_NAME, Font.PLAIN, tTextSize));

            Font font1 = font.deriveFont(Font.PLAIN, tTextSize);
            g2.setFont(font1);


            Color c = null;
            if (tTextColor != null && !"".equals(tTextColor)) {
                c = new Color(Integer.parseInt(tTextColor.replace("#", ""), 16));
                g2.setColor(c);
            }
            //默认黄色
            else{
                new Color(Integer.parseInt("#F9FF1C".replace("#", ""), 16));
            }

            FontMetrics fontMetrics = g2.getFontMetrics();
            int drawStringWidth = fontMetrics.stringWidth(drawString.trim());
            int drawStringHight = fontMetrics.getHeight();

            //判断当前存放的字能否放下
            if (drawStringWidth <= tWidth.intValue()) {
                //	高度加上字体打算换算
                tTop = tTop + fontMetrics.getAscent();

                if (horizontalalign.intValue() == 1) {
                    //左对齐=1,
                } else if (horizontalalign.intValue() == 2) {
                    //居中=2,
                    tLeft = tLeft + (tWidth - drawStringWidth) / 2;
                } else if (horizontalalign.intValue() == 3) {
                    //右对齐=3
                    tLeft = tLeft + (tWidth - drawStringWidth);
                }

                //先用阴影颜色画一遍
                g2.setPaint(new Color(0, 0, 0, 64));
                g2.drawString(drawString, tLeft, tTop);
                //再用实际颜色画一遍
                g2.setPaint(c);
                g2.drawString(drawString, tLeft, tTop);

            } else {
                // 初始化行数
                this.textSize = 0;//字体大小
                this.textNum = 1;//字体行数
                this.lineHeight = 80;//行间距
                this.narrowFont(g2, drawString, font, tWidth, tHeight, tTextSize);
                // 设置行间距
                this.lineHeight = this.textSize / 2;
                if (font != null) {
                    Font font2 = font.deriveFont(Font.PLAIN, this.textSize);
                    g2.setFont(font2);
                }
                fontMetrics = g2.getFontMetrics();
                drawStringWidth = fontMetrics.stringWidth(drawString);
                if (this.textNum == 1) {
                    //一行
                    tTop = tTop + fontMetrics.getAscent();
                    if (horizontalalign.intValue() == 1) {
                        //左对齐=1,
                    } else if (horizontalalign.intValue() == 2) {
                        //居中=2,
                        tLeft = tLeft + (tWidth - drawStringWidth) / 2;
                    } else if (horizontalalign.intValue() == 3) {
                        //右对齐=3
                        tLeft = tLeft + (tWidth - drawStringWidth);
                    }

                    //先用阴影颜色画一遍
                    g2.setPaint(new Color(0, 0, 0, 64));
                    g2.drawString(drawString, tLeft, tTop);
                    //再用实际颜色画一遍
                    g2.setPaint(c);
                    g2.drawString(drawString, tLeft, tTop);
                } else if (this.textNum >= 2) {
                    //多行
                    int textLength = drawString.length();//字数的总数
                    int num = textLength / this.textNum;//一行字的数
                    int left = 0;
                    int top = 0;
                    for (int i = 0; i < this.textNum; i++) {
                        //截取字符串
                        int subBigen = i * num;
                        int subEnd = num * (i + 1);
                        if (i == this.textNum - 1) {
                            subEnd = textLength;
                        }
                        String drawS = drawString.substring(subBigen, subEnd);
                        int drawSWidth = fontMetrics.stringWidth(drawS);
                        if (i == 0) {
                            // 第1行
                            int offset = (tTextSize / 2 - (this.textSize + this.lineHeight / 2));
                            // 判断是否超出顶部
                            if (realTop + offset < 0) {
                                offset = 0;
                            }
                            // 判断是否超出底部
                            int drawHeight = this.textNum * this.textSize + (this.textNum - 1) * this.lineHeight;
                            if (realTop + offset + drawHeight > height) {
                                offset = height - drawHeight - realTop;
                            }
                            top = realTop + offset + fontMetrics.getAscent();

                        } else {
                            // 第i行
                            top = top + (this.textSize + this.lineHeight) * i;
                        }
                        if (horizontalalign.intValue() == 1) {
                            //左对齐=1,
                            if (tTop > 0) {
                                left = tLeft;
                            }
                        } else if (horizontalalign.intValue() == 2) {
                            //居中=2,
                            left = tLeft + (tWidth - drawSWidth) / 2;
                        } else if (horizontalalign.intValue() == 3) {
                            //右对齐=3
                            left = tLeft + (tWidth - drawSWidth);
                        }
                        //先用阴影颜色画一遍
                        g2.setPaint(new Color(0, 0, 0, 64));
                        g2.drawString(drawString, tLeft, tTop);
                        //再用实际颜色画一遍
                        g2.setPaint(c);
                        g2.drawString(drawString, tLeft, tTop);
                    }
                }
            }
        }

        if (LayoutTemplateTypeEnum.front.getValue().equals(layoutTemplate.getTempType()) || LayoutTemplateTypeEnum.new_front.getValue().equals(layoutTemplate.getTempType())) {
            // 生成桌牌
            if (isTablePlate) {
                String tablePlatePath = savePath + "/tablePlate/" + meetingId;
                File dirTablePlate = new File(rootpath + tablePlatePath);
                if (!dirTablePlate.exists()) {
                    dirTablePlate.mkdirs();
                }
                // 生成桌牌
                String path = rootpath + tablePlatePath + "/" + user.getPkid() + ".jpg";

                // 设置输出文件
                File outputFile = new File(path);

                Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
                ImageWriter writer = writers.next();
                // 准备输出流
                FileImageOutputStream ios = new FileImageOutputStream(outputFile);
                writer.setOutput(ios);

                // 获取默认的写入参数
                ImageWriteParam param = writer.getDefaultWriteParam();

                // 设置压缩模式为压缩质量
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);

                // 设置压缩质量，范围从 0.0 到 1.0，其中 1.0 表示最高质量
                param.setCompressionQuality(1.0f);

                // 写入图片
                writer.write(null, new IIOImage(bufferImage, null, null), param);

                // 清理资源
                ios.close();
                writer.dispose();

                if (minioEnabled) {
                    fileUtils.saveFile(new FileInputStream(path), path);
                }
                logger.info(MessageFormat.format("为用户创建‘模板类型为桌牌’的图片成功，用户昵称={0}，图片路径={1}", user.getNickname(), path));
            }

            String layoutPath = savePath + "/" + meetingId;
            File dir = new File(rootpath + layoutPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String path = rootpath + layoutPath + "/" + meetingId + "-" + user.getPkid() + "-" + LayoutTemplateTypeEnum.front.getValue() + ".jpg";
            // 设置输出文件
            File outputFile = new File(path);

            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
            ImageWriter writer = writers.next();
            // 准备输出流
            FileImageOutputStream ios = new FileImageOutputStream(outputFile);
            writer.setOutput(ios);

            // 获取默认的写入参数
            ImageWriteParam param = writer.getDefaultWriteParam();

            // 设置压缩模式为压缩质量
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);

            // 设置压缩质量，范围从 0.0 到 1.0，其中 1.0 表示最高质量
            param.setCompressionQuality(1.0f);

            // 写入图片
            writer.write(null, new IIOImage(bufferImage, null, null), param);

            // 清理资源
            ios.close();
            writer.dispose();
            if (minioEnabled) {
                fileUtils.saveFile(new FileInputStream(path), path);
            }
            logger.info(MessageFormat.format("为用户创建‘模板类型为前屏’的图片成功，用户昵称={0}，图片路径={1}", user.getNickname(), path));
        } else if (LayoutTemplateTypeEnum.ink.getValue().equals(layoutTemplate.getTempType())) {
            // 墨水屏类型则生成墨水屏
            String inkPath = savePath + "/ink/" + meetingId;
            File dirInk = new File(rootpath + inkPath);
            if (!dirInk.exists()) {
                dirInk.mkdirs();
            }
            String path = rootpath + inkPath + "/" + user.getPkid() + ".bmp";
            ImageIO.write(bufferImage, "BMP", new File(path));
            if (minioEnabled) {
                fileUtils.saveFile(new FileInputStream(path), path);
            }
            logger.info(MessageFormat.format("为用户创建‘模板类型为模板类型为墨水屏’的图片成功，用户昵称={0}，图片路径={1}", user.getNickname(), path));
        } else if (LayoutTemplateTypeEnum.wifi.getValue().equals(layoutTemplate.getTempType())) {
            // 墨水屏类型则生成墨水屏
            String wifiTablePlatePath = savePath + "/wifiTablePlate/" + meetingId;
            File dirInk = new File(rootpath + wifiTablePlatePath);
            if (!dirInk.exists()) {
                dirInk.mkdirs();
            }
            String path = rootpath + wifiTablePlatePath + "/" + user.getPkid() + ".bmp";
            ImageIO.write(bufferImage, "BMP", new File(path));
            if (minioEnabled) {
                fileUtils.saveFile(new FileInputStream(path), path);
            }

            logger.info(MessageFormat.format("为用户创建‘模板类型为wifi墨水瓶桌牌’的图片成功，用户昵称={0}，图片路径={1}", user.getNickname(), path));

        }else if (LayoutTemplateTypeEnum.linux.getValue().equals(layoutTemplate.getTempType())) {
            //国产桌牌需要生成图片
            logger.info("模板类型为新款桌牌");
            String tablePlatePath = savePath + "/newTablePlate/" + meetingId;
            File dirTablePlate = new File(rootpath + tablePlatePath);
            if (!dirTablePlate.exists()) {
                dirTablePlate.mkdirs();
            }
            // 生成新款桌牌图片
            String path = rootpath + tablePlatePath + "/" + user.getPkid() + ".jpg";
            // 设置输出文件
            File outputFile = new File(path);

            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
            ImageWriter writer = writers.next();
            // 准备输出流
            FileImageOutputStream ios = new FileImageOutputStream(outputFile);
            writer.setOutput(ios);

            // 获取默认的写入参数
            ImageWriteParam param = writer.getDefaultWriteParam();

            // 设置压缩模式为压缩质量
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);

            // 设置压缩质量，范围从 0.0 到 1.0，其中 1.0 表示最高质量
            param.setCompressionQuality(1.0f);

            // 写入图片
            writer.write(null, new IIOImage(bufferImage, null, null), param);

            // 清理资源
            ios.close();
            writer.dispose();

            if (minioEnabled) {
                fileUtils.saveFile(new FileInputStream(path), path);
            }
            logger.info(MessageFormat.format("为用户创建‘新款桌牌’的图片成功，用户昵称={0}，图片路径={1}", user.getNickname(), path));

            //ImageIO.write(bufferImage, "JPEG", new File(rootpath + tablePlatePath + "/" + user.getPkid() + ".jpg"));
        } else if (LayoutTemplateTypeEnum.wiredTablePlate.getValue().equals(layoutTemplate.getTempType())) {
            logger.info("模板类型为网络墨水屏");
            // 墨水屏类型则生成墨水屏
            String netInkPath = savePath + "/netink/" + meetingId;
            File dirInk = new File(rootpath + netInkPath);
            if (!dirInk.exists()) {
                dirInk.mkdirs();
            }
            String path = rootpath + netInkPath + "/" + user.getPkid() + ".bmp";
            ImageIO.write(bufferImage, "BMP", new File(path));
            if (minioEnabled) {
                fileUtils.saveFile(new FileInputStream(path), path);
            }
            logger.info(MessageFormat.format("为用户创建‘模板类型为wifi墨水瓶桌牌’的图片成功，用户昵称={0}，图片路径={1}", user.getNickname(), path));
        }
    }

    /**
     * 递归缩小字体
     *
     * @param g2
     * @param drawString
     * @param font
     * @param tWidth
     * @param tHeight
     * @param tTextSize
     */
    public void narrowFont(Graphics2D g2, String drawString, Font font, int tWidth, int tHeight,
                           int tTextSize) {
        FontMetrics fontMetrics = g2.getFontMetrics();
        if (font != null) {
            font = font.deriveFont(Font.PLAIN, tTextSize);
            g2.setFont(font);
        }
        //默认黑体
        else {
            font = new Font("黑体", Font.PLAIN, tTextSize);
        }
        int drawStringWidth = fontMetrics.stringWidth(drawString);
        int drawStringHight = fontMetrics.getHeight();
        if (drawStringWidth > tWidth) {
            /*
             * 逻辑：考虑换行，如果换行可以解决，则不用缩小,否则一直缩小
             */
            int wMultiple = drawStringWidth / tWidth;
            if (drawStringWidth % tWidth > 0) {
                wMultiple = wMultiple + 1;
            }
            int hMultiple = tHeight / drawStringHight;
            if (tHeight % drawStringHight > 0) {
                hMultiple = hMultiple + 1;
            }
            if (hMultiple >= wMultiple) {
                //满足换行
                this.textNum = hMultiple;
            } else {
                //缩小字体
                this.textSize = tTextSize * 8 / 10;
                this.narrowFont(g2, drawString, font, tWidth, tHeight, this.textSize);
            }
        }
    }

    @Override
    public List<LayoutTemplate> getDefaultScreenTemplate() {
        return layoutTemplateMapper.getDefaultScreenTemplate();
    }

    @Override
    public LayoutTemplate getDefaultBigScreenTemplate() {
        return layoutTemplateMapper.getDefaultBigScreenTemplate();
    }

    @Override
    public Map<String, Object> getDefaultBigScreenLayoutTemplate() {
        return null;
    }

    @Override
    public LayoutTemplate getDefaultBeforeScreenTemplate() {
        return layoutTemplateMapper.getDefaultBeforeScreenTemplate();
    }

    @Override
    public IPage<LayoutTemplate> findScreenTemplatePage(JSONObject params, int pageNo, Integer pageSize) {
        IPage<LayoutTemplate> page = new Page<>(pageNo, pageSize);
        return layoutTemplateMapper.findScreenTemplateByParams(page, params);
    }

    @Override
    public void deleteLayoutTemp(String[] meetingIds, String imgSavePath, String rootPath) {
        for (String meetingId : meetingIds) {
            // 前后屏
            fileUtils.delete(rootPath + imgSavePath + "/" + meetingId);
            // 普通桌牌
            fileUtils.delete(rootPath + imgSavePath + "/tablePlate/" + meetingId);
            // 墨水屏
            fileUtils.delete(rootPath + imgSavePath + "/ink/" + meetingId);
        }
    }

    @Override
    public List<LayoutTemplate> queryLayoutTempByTempTypes(List<Integer> tempTypes) {
        return layoutTemplateMapper.queryLayoutTempByTempTypes(tempTypes);
    }

    @Override
    public void copyLayoutTemp(String oldMeetingId, String newMeetingId, String imgSavePath) {
        //前屏
        String screenPath = imgSavePath + "/";
        //安卓桌牌
        String tablePlatePath = imgSavePath + "/tablePlate/";
        //墨水屏
        String inkPath = imgSavePath + "/ink/";
        //wifi墨水屏
        String wifiTablePlatePath = imgSavePath + "/wifiTablePlate/";
        //国产桌牌
        String newTablePlatePath = imgSavePath + "/newTablePlate/";
        //有线墨水屏
        String netInkPath = imgSavePath + "/netink/";

        File oldScreen = new File(screenPath + oldMeetingId);
        File oldTablePlate = new File(tablePlatePath + oldMeetingId);
        File oldInk = new File(inkPath + oldMeetingId);
        File wifiTablePlate = new File(wifiTablePlatePath + oldMeetingId);
        File newTablePlate = new File(newTablePlatePath + oldMeetingId);
        File netInk = new File(netInkPath + oldMeetingId);

        if (oldScreen.exists()) {
            fileUtils.copyLayoutTempFile(screenPath, oldMeetingId, newMeetingId);
        }
        if (oldTablePlate.exists()) {
            fileUtils.copyLayoutTempFile(tablePlatePath, oldMeetingId, newMeetingId);
        }
        if (oldInk.exists()) {
            fileUtils.copyLayoutTempFile(inkPath, oldMeetingId, newMeetingId);
        }
        if (wifiTablePlate.exists()) {
            fileUtils.copyLayoutTempFile(wifiTablePlatePath, oldMeetingId, newMeetingId);
        }
        if (newTablePlate.exists()) {
            fileUtils.copyLayoutTempFile(newTablePlatePath, oldMeetingId, newMeetingId);
        }
        if (netInk.exists()) {
            fileUtils.copyLayoutTempFile(netInkPath, oldMeetingId, newMeetingId);
        }

    }

    /**
     * 集成所有桌牌的刷新方法
     *
     * @param tablePlateInfos
     * @param threadNumber
     * @return void
     * @author yezhendong
     * @date 2019/11/28
     */
    private void refreshAll(Map<String, List<TablePlateInfoDTO>> tablePlateInfos, Integer threadNumber) {
        if (threadNumber == null) {
            threadNumber = 3;
        }
        // 普通桌牌
        List<TablePlateInfoDTO> normalTablePlateInfoDTOS = tablePlateInfos.get(ConstKit.NORMAL_TABLEPLATE_LIST_NAME);
        // 墨水屏
        List<TablePlateInfoDTO> inkInfos = tablePlateInfos.get(ConstKit.INK_TABLEPLATE_LIST_NAME);
        // linux桌牌
        List<TablePlateInfoDTO> linuxTablePlateInfoDTOS = tablePlateInfos.get(ConstKit.LINUX_TABLEPLATE_LIST_NAME);
        if (normalTablePlateInfoDTOS.size() + inkInfos.size() + linuxTablePlateInfoDTOS.size() > 0) {
            ExecutorService service = Executors.newFixedThreadPool(threadNumber);
            TablePlateUtils.isRefreshing = true;
            if (!normalTablePlateInfoDTOS.isEmpty()) {
                normalTablePlateInfoDTOS.forEach(tablePlateInfo -> service.execute(() -> {
                    String ip = tablePlateInfo.getIp();
                    Integer port = tablePlateInfo.getPort() == null || tablePlateInfo.getPort() == 0 ? ConstKit.TABLE_PLATE_PORT : tablePlateInfo.getPort();
                    String imgPath = tablePlateInfo.getImgUrl();
                    int state = 1;
                    try {
                        JSONObject jsonObject = LinuxTablePlateUtils.checkStatus(ip, null);
                        state = jsonObject.getInteger("state");
                    } catch (IOException e) {
                        logger.error("{}桌牌不在线，停止发送桌牌", ip);
                    }
                    if (state == 0) {
                        try {
                            logger.info(MessageFormat.format("发送桌牌，IP：{0}，端口：{1}，图片地址：{2}", ip, port, imgPath));
                            TablePlateUtils.sendFile(ip, port, imgPath);
                        } catch (Exception e) {
                            logger.error(ip + "发送图片给桌牌失败，准备重试");
                            try {
                                TablePlateUtils.sendFile(ip, port, imgPath);
                            } catch (Exception e2) {
                                logger.error(ip + "发送图片给桌牌重试失败");
                            }
                        }
                    }
                }));
            }
            ExecutorService inkThreadPool = null;
            if (!inkInfos.isEmpty()) {
                // 根据频道分组
                Map<Integer, List<TablePlateInfoDTO>> inkInfo = inkInfos.stream().collect(Collectors.groupingBy(TablePlateInfoDTO::getChannel));
                if (inkInfos != null) {
                    inkThreadPool = Executors.newFixedThreadPool(threadNumber);
                    for (Integer keySet : inkInfo.keySet()) {
                        // 根据频道获取墨水屏数据
                        List<TablePlateInfoDTO> inks = inkInfo.get(keySet);
                        if (!inks.isEmpty()) {
                            inkThreadPool.execute(() -> inks.forEach(ink -> {
                                Integer channel = ink.getChannel();
                                String ip = ink.getIp();
                                Integer port = ink.getPort();
                                String imgFilePath = ink.getImgUrl();
                                Integer inkId = Integer.parseInt(ink.getInkId());
                                logger.info(MessageFormat.format("发送墨水屏，频道：{0}，IP：{1}，端口：{2}，墨水屏ID：{3}， 图片地址：{4}", channel, ip, port, inkId, imgFilePath));
                                try {
                                    TablePlateUtils.sendFile(ip, port, inkId, imgFilePath);
                                } catch (OtherException | SendImgException e) {
                                    logger.error(e.getMessage());
                                    TablePlateUtils.retryInk(ip, port, inkId, imgFilePath);
                                } catch (IOException | InterruptedException e) {
                                    logger.error("发送墨水屏图片失败，尝试重试");
                                    TablePlateUtils.retryInk(ip, port, inkId, imgFilePath);
                                }
                            }));
                        }
                    }
                    inkThreadPool.shutdown();
                } else {
                    logger.info("没有带水墨屏的升降机");
                }
            }

            if (!linuxTablePlateInfoDTOS.isEmpty()) {
                linuxTablePlateInfoDTOS.forEach(tablePlateInfo -> service.execute(() -> {
                    String ip = tablePlateInfo.getIp();
                    Integer port = tablePlateInfo.getPort() == null || tablePlateInfo.getPort() == 0 ? ConstKit.LINUX_TABLE_PLATE_PORT : tablePlateInfo.getPort();
                    JSONObject imageData = tablePlateInfo.getImageData();
                    int state = 1;
                    try {
                        JSONObject jsonObject = LinuxTablePlateUtils.checkStatus(ip, null);
                        state = jsonObject.getInteger("state");
                    } catch (IOException e) {
                        logger.error("{}linux桌牌不在线，停止发送桌牌", ip);
                    }
                    if (state == 0) {
                        try {
                            logger.info(MessageFormat.format("发送数据，IP：{0}，端口：{1}", ip, port));
                            if (StringUtils.isEmpty(tablePlateInfo.getImgUrl())) {
                                sendGenerateData(ip, port, imageData);
                            } else if (ConstKit.NO_IMG_URL.equals(tablePlateInfo.getImgUrl())) {
                                viewBackground(ip, port, imageData);
                            }
                        } catch (IOException e) {
                            logger.error(ip + "发送数据给linux桌牌失败，准备重试");
                            try {
                                if (StringUtils.isEmpty(tablePlateInfo.getImgUrl())) {
                                    sendGenerateData(ip, port, imageData);
                                } else if (ConstKit.NO_IMG_URL.equals(tablePlateInfo.getImgUrl())) {
                                    viewBackground(ip, port, imageData);
                                }
                            } catch (Exception e2) {
                                logger.error(ip + "发送数据给linux桌牌重试失败");
                            }
                        }
                    }
                }));
            }

            service.shutdown();
            try {
                service.awaitTermination(20, TimeUnit.MINUTES);
                if (inkThreadPool != null) {
                    inkThreadPool.awaitTermination(20, TimeUnit.MINUTES);
                }
                logger.info("桌牌刷新完成");
                TablePlateUtils.isRefreshing = false;
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public JSONObject transferLayoutTempToData(User user, LayoutTemplate layoutTemplate) {
        Map<Integer, String> alignMap = new HashMap<>();
        alignMap.put(1, "LEFT");
        alignMap.put(2, "CENTER");
        alignMap.put(3, "RIGHT");

        //前屏
        Map<Integer, List<LayoutTemplateDetail>> tempSchemesMap1 = new HashMap<>();
        //获取模板方案以及方案细节
        List<LayoutTemplateScheme> layoutTemplateSchemes = layoutTemplateSchemeMapper.findTempSchemeByTempID(layoutTemplate.getPkid());
        if (!CollectionUtils.isEmpty(layoutTemplateSchemes)) {
            for (LayoutTemplateScheme layoutTemplateScheme : layoutTemplateSchemes) {
                List<LayoutTemplateDetail> layoutTemplateDetails = layoutTempDetailMapper.findTempDetailByschemeid(layoutTemplateScheme.getPkid());
                tempSchemesMap1.put(layoutTemplateScheme.getElementNum(), layoutTemplateDetails);
            }
        }
        //是否含有多字方案 否则 采用默认方案
        List<String> userNameArray = new ArrayList<>();

        // 多字方案
        List<LayoutTemplateDetail> layoutTemplateDetails = tempSchemesMap1.get(user.getUserName().length());
        // 默认方案
        List<LayoutTemplateDetail> defaultLayoutTemplateDetail = tempSchemesMap1.get(0);
        // 多字方案不存在则使用默认方案
        if (CollectionUtils.isEmpty(layoutTemplateDetails)) {
            layoutTemplateDetails = defaultLayoutTemplateDetail;
        } else {
            for (LayoutTemplateDetail layoutTemplateDetail : defaultLayoutTemplateDetail) {
                if (!StringUtils.isEmpty(layoutTemplateDetail.getElementType()) && (!layoutTemplateDetail.getElementType().equals(TempElementType.userName.getValue()))) {
                    layoutTemplateDetails.add(layoutTemplateDetail);
                }
            }
            // 名字分割成数组
            for (int i = 0; i < user.getNickname().length(); i++) {
                userNameArray.add(user.getNickname().substring(i, i + 1));
            }
        }

        String company = user.getCompany();
        String rank = user.getUserRank();

        JSONArray data = new JSONArray();
        for (LayoutTemplateDetail layoutTemplateDetail : layoutTemplateDetails) {
            JSONObject detail = new JSONObject();
            detail.put("align", alignMap.get(layoutTemplateDetail.getHorizontalAlign()));
            String[] point = layoutTemplateDetail.getElementStartPoint().split(",");
            int x = Integer.parseInt(point[0]);
            int y = Integer.parseInt(point[1]);
            detail.put("rect_height", layoutTemplateDetail.getElementHeight().intValue());
            detail.put("rect_width", layoutTemplateDetail.getElementWidth().intValue());
            detail.put("rect_x", x);
            detail.put("rect_y", y);
            detail.put("text_color", layoutTemplateDetail.getTextColor());
            // 获取桌牌内的字体名称，如果不存在则使用中文名称
            detail.put("text_font", "heiti.ttf");
            detail.put("text_size", layoutTemplateDetail.getTextSize().intValue());
            String text = "";
            if (layoutTemplateDetail.getElementType().equals(TempElementType.userName.getValue())) {
                if (userNameArray.size() > 0) {
                    if ((layoutTemplateDetail.getSort() - 1) < userNameArray.size()) {
                        text = userNameArray.get(layoutTemplateDetail.getSort() - 1);
                    } else {
                        continue;
                    }
                } else {
                    text = user.getNickname();
                }
            } else if (layoutTemplateDetail.getElementType().equals(TempElementType.department.getValue())) {
                text = StringUtils.isEmpty(company) ? "" : company;
            } else if (layoutTemplateDetail.getElementType().equals(TempElementType.position.getValue())) {
                text = StringUtils.isEmpty(rank) ? "" : rank;
            }
            detail.put("text", text);
            data.add(detail);
        }
        JSONObject json = new JSONObject();
        json.put("bg_color", "");
        json.put("bg_name", layoutTemplate.getPkid() + ".jpg");
        json.put("data", data);
        return json;

    }

    @Override
    public JSONObject viewBackgroundData(String layoutTempId) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("pic_no", layoutTempId);
        jsonObject.put("bg_color", "");
        return jsonObject;
    }

    @Override
    public LayoutTemplate findDefaultTemplateByTempType(Integer tempType) {
        return layoutTemplateMapper.getDefaultLayoutTemplate(tempType);
    }

    @Override
    public LayoutTemplate findTemplateByMeetingIdAndType(String meetingId, Integer tempType) {
        return layoutTemplateMapper.findTemplateByMeetingIdAndType(meetingId, tempType);
    }

    @Override
    public void asynchronousExecutionRefreshTablePlate(String meetingId, boolean isStart, String uploadUrl) {
        Boardroom primaryBoardroom = roomMeetingService.findPrimaryBoardroomByMeetingId(meetingId);
        // 查询会议下的议题数据集合
        List<MeetingTopic> meetingTopics = meetingTopicMapper.getSortedMeetingTopicsByMeetingId(meetingId);
        // 默认获取第一个议题的id
        String topicId = meetingTopics.get(0).getPkid();
        // 循环
        for (MeetingTopic meetingTopic : meetingTopics) {
            // 判断进行中的议题
            if (MeetingTopicStatus.progress.getValue().equals(meetingTopic.getStatus())) {
                // 获取进行中的议题id
                topicId = meetingTopic.getPkid();
            }
        }
        // 查询所有参会人员
        List<TopicUser> topicUsers = topicUserMapper.findTopicUserByMeetingIdAndTopicIdAndUserId(meetingId, topicId, null);
        // 获取会议的前屏模板，用于linux桌牌
        LayoutTemplate layoutTemplate = layoutTemplateMapper.findTemplateByMeetingId(meetingId);
        // 判断前屏模板数据是否为空
        if (layoutTemplate == null) {
            // 为空获取默认的前屏模板
            layoutTemplate = layoutTemplateMapper.getDefaultBeforeScreenTemplate();
        }
        // 查询当前会议信息
        Meeting meeting = meetingService.getById(meetingId);

        List<LayoutTemplate> layoutTemplates = layoutTemplateMapper.selectList();
        //获取所有默认布局
        layoutTemplates = layoutTemplates.stream().filter(thisLayoutTemp -> ObjectUtil.equal(thisLayoutTemp.getCreateType(), ConstKit.ENCODE_TYPE_ON)).collect(Collectors.toList());
        Map<Integer, List<LayoutTemplate>> mapByTempType = layoutTemplates.stream().collect(Collectors.groupingBy(LayoutTemplate::getTempType));
        List<LayoutTemplate> newTemplateList = new ArrayList<>();
        List<LayoutTemplate> netTemplateList = new ArrayList<>();
        List<LayoutTemplate> templateList = new ArrayList<>();

        if (ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.linux.getValue()))) {
            newTemplateList = mapByTempType.get(LayoutTemplateTypeEnum.linux.getValue());
        }
        if (ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.wiredTablePlate.getValue()))) {
            netTemplateList = mapByTempType.get(LayoutTemplateTypeEnum.wiredTablePlate.getValue());
        }
        if (ObjectUtil.isNotNull(mapByTempType.get(LayoutTemplateTypeEnum.wifi.getValue()))) {
            templateList = mapByTempType.get(LayoutTemplateTypeEnum.wifi.getValue());
        }

        // WiFi墨水瓶前屏布局
        LayoutTemplate wiFiLayoutTemplate = null;
        // 判断查询的墨水瓶前屏布局不为空
        if (CollectionUtil.isNotEmpty(templateList)) {
            // 获取的默认模板
            List<LayoutTemplate> templates = templateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
            // 判断默认的模板数据是否不为空
            if (CollectionUtil.isNotEmpty(templates)) {
                // 获取默认的单个数据
                wiFiLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
            } else {
                // 为空获取集合中第一个数据
                wiFiLayoutTemplate = templateList.get(ConstKit.DEFAULT_TYPE_ZERO);
            }
        }

        // 获取人员对应的终端id集合
        List<String> nodeIdList = topicUsers.stream().map(TopicUser::getNodeId).collect(Collectors.toList());
        // 根据会议室编号与终端id集合查询会议室下的终端与被关联的终端信息
        List<RoomNodeRel> roomNodeList = roomNodeRelMapper.getRoomNodeAssociationNode(primaryBoardroom.getRoomNo(), nodeIdList);
        // 获取WiFi墨水瓶创建人员前屏模板信息
        List<UserLayoutTempInfoDTO> wiFiInkUserLayoutTempInfo = new ArrayList<>();
        //结束会议则刷空白图
        List<String> noPeopleNodeIds = new ArrayList<>();
        if (!isStart) {
            noPeopleNodeIds = nodeIdList;
        } else {
            wiFiInkUserLayoutTempInfo = this.getTableUserLayoutTempInfo(roomNodeList, topicUsers, templateList, wiFiLayoutTemplate, NodeTypeEnum.wifiTablePlate.getValue());
        }

        //查询默认的桌牌、有线墨水屏布局
        LayoutTemplate newLayoutTemplate = new LayoutTemplate();
        LayoutTemplate netLayoutTemplate = new LayoutTemplate();

        // 判断查询新款桌牌布局不为空
        if (newTemplateList.size() > 0) {
            // 获取的默认模板
            List<LayoutTemplate> templates = newTemplateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
            // 判断默认的模板数据是否不为空
            if (CollectionUtil.isNotEmpty(templates)) {
                // 获取默认的单个数据
                newLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
            } else {
                // 为空获取集合中第一个数据
                newLayoutTemplate = newTemplateList.get(ConstKit.DEFAULT_TYPE_ZERO);
            }
        }

        // 判断查询的墨水屏前屏布局不为空
        if (netTemplateList.size() > 0) {
            // 获取的默认模板
            List<LayoutTemplate> templates = netTemplateList.stream().filter(item -> ConstKit.DEFAULT_INTEGER_TYPE_ONE.equals(item.getIsDefault())).collect(Collectors.toList());
            // 判断默认的模板数据是否不为空
            if (CollectionUtil.isNotEmpty(templates)) {
                // 获取默认的单个数据
                netLayoutTemplate = templates.get(ConstKit.DEFAULT_TYPE_ZERO);
            } else {
                // 为空获取集合中第一个数据
                netLayoutTemplate = netTemplateList.get(ConstKit.DEFAULT_TYPE_ZERO);
            }
        }

        Map<String, LayoutTemplate> templateMap = new HashMap<>();
        templateMap.put("layoutTemplate", layoutTemplate);
        templateMap.put("newLayoutTemplate", newLayoutTemplate);
        templateMap.put("netLayoutTemplate", netLayoutTemplate);

        // 查询当前会议室下所有桌牌终端,没有坐人的终端默认刷空白
        List<Map<String, Object>> relevanceNodeLayoutList = nodeService.findNodeListByNodeIds(new ArrayList<>(), primaryBoardroom.getRoomNo(), false);
        List<String> nodeIds = relevanceNodeLayoutList.stream().filter(data -> ObjectUtil.isNotNull(data.get("nodeId"))).map(data -> (String) data.get("nodeId")).collect(Collectors.toList());
        nodeIds.removeAll(nodeIdList);

        // 刷新WiFi墨水屏桌牌
        this.refreshWiFiInkTableCard(primaryBoardroom, meeting, uploadUrl, wiFiInkUserLayoutTempInfo, wiFiLayoutTemplate, noPeopleNodeIds);
        // 刷新桌牌的IP和图片地址信息列表
        Map<String, List<TablePlateInfoDTO>> tablePlateInfos = getTablePlateInfos(topicUsers, nodeIds, meetingId, !isStart, templateMap);
        // 查询桌牌配置的线程数量
        String threadString = paramConfigBusinessService.findValueOrEnumDefault(primaryBoardroom.getPkid(), BoardroomParamConfig.TABLE_CARD_THREAD_NUMBER);
        // 桌牌线程执行数量，默认为3
        int threadNumber = StringUtils.isEmpty(threadString) ? ConstKit.DEFAULT_TYPE_THREE : Integer.parseInt(threadString);
        // 正在刷新时等待
        while (true) {
            // 等待上一次桌牌刷新完毕
            if (deque.isEmpty()) {
                // 桌牌信息放入队列
                deque.add(tablePlateInfos);
                // 创建桌牌队列可运行对象
                TablePlateQueueRunnable tablePlateQueueRunnable = new TablePlateQueueRunnable(deque, threadNumber, minioEnabled);
                // 提交单一线程， 进行处理业务逻辑
                LayoutTemplate.SCHEDULED_EXECUTOR_SERVICE.submit(tablePlateQueueRunnable);
                break;
            } else {
                logger.info("当前正在刷新前屏，等待中");
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

    }

    private List<UserLayoutTempInfoDTO> findSpecialLayoutInfos(List<TopicUser> editUsers) {

        List<UserLayoutTempInfoDTO> userLayoutTempInfoDTOList = new ArrayList<>();

        //参与的会议id
        String meetingId = editUsers.stream().map(TopicUser::getMeetingId).findAny().orElse(null);
        //会议所属会议室编号
        Set<String> meetingRoomNos = roomMeetingService.findBoardroomByMeetingId(meetingId).stream().map(Boardroom::getRoomNo).collect(Collectors.toSet());

        //参会用户入座的终端列表
        Set<String> topicUserNodeIds = editUsers.stream().filter(e -> BaseEntity.validPrimaryKey(e.getNodeId())).map(TopicUser::getNodeId).collect(Collectors.toSet());


        //获取所有的参会终端
        List<RoomNodeRel> topicUserSeatRoomNodeList = new ArrayList<>();
        if (CollUtil.isNotEmpty(topicUserNodeIds) && CollUtil.isNotEmpty(meetingRoomNos)) {
//            Weekend<RoomNodeRel> roomNodeRelWeekend = Weekend.of(RoomNodeRel.class);
//            WeekendCriteria<RoomNodeRel, Object> roomNodeRelObjectWeekendCriteria = roomNodeRelWeekend.weekendCriteria();
//            roomNodeRelObjectWeekendCriteria.andIn(RoomNodeRel::getNodeId, topicUserNodeIds);
//            roomNodeRelObjectWeekendCriteria.andIn(RoomNodeRel::getRoomNo, meetingRoomNos);
//            roomNodeRelObjectWeekendCriteria.andEqualTo(RoomNodeRel::getIsEnable, true);
//            topicUserSeatRoomNodeList = roomNodeRelService.findListByExample(roomNodeRelWeekend);
            topicUserSeatRoomNodeList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                    .in(RoomNodeRel::getNodeId, topicUserNodeIds)
                    .in(RoomNodeRel::getRoomNo, meetingRoomNos)
                    .eq(RoomNodeRel::getIsEnable, true));
        }

        Map<String, RoomNodeRel> seatNodeIdToRoomNodeRelMap = topicUserSeatRoomNodeList.stream().collect(Collectors.toMap(RoomNodeRel::getNodeId, e -> e, (e1, e2) -> e1));

        //每个参会终端所关联的终端
        List<RoomNodeRel> relatedRoomNodeRelList = roomNodeRelService.listByIds(topicUserSeatRoomNodeList.stream().map(RoomNodeRel::getRelatedRoomNodeId).collect(Collectors.toSet()));
        Map<String, RoomNodeRel> relatedRoomNodeRelMap = relatedRoomNodeRelList.stream().collect(Collectors.toMap(BaseEntity::getPkid, e -> e, (e1, e2) -> e1));

        //获取每个参会终端及其关联的终端所绑定的模板
        Set<String> queryTemplateIds = new HashSet<>();
        queryTemplateIds.addAll(topicUserSeatRoomNodeList.stream().map(RoomNodeRel::getLayoutTemplateId).filter(BaseEntity::validPrimaryKey).collect(Collectors.toSet()));
        queryTemplateIds.addAll(relatedRoomNodeRelList.parallelStream().map(RoomNodeRel::getLayoutTemplateId).filter(BaseEntity::validPrimaryKey).collect(Collectors.toSet()));
        queryTemplateIds.removeIf(BaseEntity::invalidPrimaryKey);
        List<LayoutTemplate> nodeLayoutTemplateLis = layoutTemplateService.listByIds(queryTemplateIds);

        //获取模板方案及详细信息
        Set<String> nodeLayoutTemplateIds = nodeLayoutTemplateLis.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        List<LayoutTemplateScheme> layoutTemplateSchemeList = CollUtil.isEmpty(nodeLayoutTemplateIds) ? new ArrayList<>() : layoutTemplateSchemeService.list(new LambdaQueryWrapperX<LayoutTemplateScheme>().in(LayoutTemplateScheme::getTemplateId, nodeLayoutTemplateIds));
        Map<String, List<LayoutTemplateScheme>> layoutTemplateSchemeMap = layoutTemplateSchemeList.stream().collect(Collectors.groupingBy(LayoutTemplateScheme::getTemplateId));

        List<LayoutTemplateDetail> layoutTemplateDetailList = CollUtil.isEmpty(nodeLayoutTemplateIds) ? new ArrayList<>() : layoutTemplateDetailService.list(new LambdaQueryWrapperX<LayoutTemplateDetail>().in(LayoutTemplateDetail::getTemplateId, nodeLayoutTemplateIds));
        Map<String, List<LayoutTemplateDetail>> layoutTemplateDetailMap =  layoutTemplateDetailList.stream().collect(Collectors.groupingBy(LayoutTemplateDetail::getSchemeId));

        //设置每个方案的细节
        layoutTemplateSchemeList.parallelStream().forEach(layoutTemplateScheme -> {
            layoutTemplateScheme.setLayoutTemplateDetails(layoutTemplateDetailMap.get(layoutTemplateScheme.getPkid()));
        });

        //设置每个模板的方案列表
        nodeLayoutTemplateLis.parallelStream().forEach(layoutTemplate -> {
            layoutTemplate.setLayoutTemplateSchemeList(layoutTemplateSchemeMap.get(layoutTemplate.getPkid()));
        });


        //将模板转为map方便后续获取
        Map<String, LayoutTemplate> nodeLayoutTemplateMap = nodeLayoutTemplateLis.stream().collect(Collectors.toMap(item -> item.getPkid(), datum -> datum, (d1, d2) -> d1));

        //获取每个参会终端及其关联的终端的详细信息
        Set<String> queryNodeIds = new HashSet<>();
        queryNodeIds.addAll(topicUserSeatRoomNodeList.stream().map(RoomNodeRel::getNodeId).collect(Collectors.toSet()));
        queryNodeIds.addAll(relatedRoomNodeRelList.stream().map(RoomNodeRel::getNodeId).collect(Collectors.toSet()));
        queryNodeIds.removeIf(BaseEntity::invalidPrimaryKey);
        Map<String, Node> nodeMap = nodeService.getMapByIds(queryNodeIds);


        //处理用户就座的终端
        for (TopicUser topicUser : editUsers) {
            Node seatNode = nodeMap.get(topicUser.getNodeId());
            RoomNodeRel roomNodeRel = Optional.ofNullable(seatNodeIdToRoomNodeRelMap.get(topicUser.getNodeId())).orElseGet(RoomNodeRel::new);
            LayoutTemplate layoutTemplate = nodeLayoutTemplateMap.get(roomNodeRel.getLayoutTemplateId());
            UserLayoutTempInfoDTO userLayoutTempInfoDTO = new UserLayoutTempInfoDTO();
            userLayoutTempInfoDTO.setTopicUser(topicUser);
            userLayoutTempInfoDTO.setNode(seatNode);
            userLayoutTempInfoDTO.setLayoutTemplate(layoutTemplate);
            userLayoutTempInfoDTO.setTempSchemesMap(layoutTemplate == null ? null : layoutTemplate.getLayoutTemplateSchemeList().stream().collect(Collectors.toMap(LayoutTemplateScheme::getElementNum, e -> e.getLayoutTemplateDetails(), (num1, num2) -> num1)));
            userLayoutTempInfoDTO.setIsTablePlate(seatNode != null && Node.ALL_TABLEPLATE_TYPES.contains(seatNode.getNodeType()));
            userLayoutTempInfoDTOList.add(userLayoutTempInfoDTO);
        }

        //处理用户就座终端所关联的会议室终端
        for (TopicUser topicUser : editUsers) {

            RoomNodeRel roomNodeRel = Optional.ofNullable(seatNodeIdToRoomNodeRelMap.get(topicUser.getNodeId())).orElse(null);
            if (roomNodeRel == null) {
                continue;
            }

            RoomNodeRel relatedRoomNodeRel = relatedRoomNodeRelMap.get(roomNodeRel.getRelatedRoomNodeId());
            if (relatedRoomNodeRel == null) {
                continue;
            }
            Node relatedNode = nodeMap.get(relatedRoomNodeRel.getNodeId());
            if (relatedNode == null) {
                continue;
            }

            LayoutTemplate beNpdeLayoutTemplate = nodeLayoutTemplateMap.get(relatedRoomNodeRel.getLayoutTemplateId());
            UserLayoutTempInfoDTO userLayoutTempInfoDTO = new UserLayoutTempInfoDTO();
            userLayoutTempInfoDTO.setTopicUser(topicUser);
            userLayoutTempInfoDTO.setNode(relatedNode);
            userLayoutTempInfoDTO.setLayoutTemplate(beNpdeLayoutTemplate);
            userLayoutTempInfoDTO.setTempSchemesMap(beNpdeLayoutTemplate == null ? null : beNpdeLayoutTemplate.getLayoutTemplateSchemeList().stream().collect(Collectors.toMap(LayoutTemplateScheme::getElementNum, e -> e.getLayoutTemplateDetails(), (num1, num2) -> num1)));
            userLayoutTempInfoDTO.setIsTablePlate(Node.ALL_TABLEPLATE_TYPES.contains(relatedNode.getNodeType()));
            userLayoutTempInfoDTOList.add(userLayoutTempInfoDTO);
        }


        return userLayoutTempInfoDTOList;
    }

    @Override
    public LayoutTemplate getNewFrontDefaultTemplate() {
        return layoutTemplateMapper.getNewFrontDefaultTemplate();
    }

    @Override
    public void initDefaultLayoutTemplateData() {

        Tenant contextTenant = SystemContextHelper.getContextTenant();
        //初始化默认前屏、后屏、新款前屏、桌牌模板
        SystemFont systemFont = systemFontService.list(new LambdaQueryWrapperX<SystemFont>().eq(SystemFont::getFontName, "黑体")).stream().findFirst().orElse(null);
        List<LayoutTemplate> defaultLayoutTemplateList = layoutTemplateService.list(new LambdaQueryWrapperX<LayoutTemplate>().eq(LayoutTemplate::getIsDefault, true));
        LayoutTemplate defaultFrontLayoutTemplate = defaultLayoutTemplateList.stream().filter(e -> LayoutTemplateTypeEnum.front.getValue().equals(e.getTempType())).findAny().orElse(null);
        LayoutTemplate defaultBehindLayoutTemplate = defaultLayoutTemplateList.stream().filter(e -> LayoutTemplateTypeEnum.behind.getValue().equals(e.getTempType())).findAny().orElse(null);
        LayoutTemplate defaultNewFrontLayoutTemplate = defaultLayoutTemplateList.stream().filter(e -> LayoutTemplateTypeEnum.new_front.getValue().equals(e.getTempType())).findAny().orElse(null);
        LayoutTemplate defaultTableLayoutTemplate = defaultLayoutTemplateList.stream().filter(e -> LayoutTemplateTypeEnum.linux.getValue().equals(e.getTempType())).findAny().orElse(null);


        if (defaultFrontLayoutTemplate == null) {
            this.initFrontScreenData(contextTenant, systemFont);
        }
        if (defaultBehindLayoutTemplate == null) {
            this.initBehindScreenData(contextTenant, systemFont);
        }
        if (defaultNewFrontLayoutTemplate == null) {
            this.initNewFrontScreenData(contextTenant, systemFont);
        }
        if (defaultTableLayoutTemplate == null) {
            this.initTableScreenData(contextTenant, systemFont);
        }
    }

    @Override
    public void refreshTableNode(List<UserDataClassDTO> userLayoutList, String meetingId, String topicId, String imgSavePath, String rootPath, String uploadUrl) {
        //获取议题人员信息
        List<String> allUserIds = userLayoutList.stream().map(UserDataClassDTO::getUserID).distinct().collect(Collectors.toList());
        List<TopicUser> topicUsers = topicUserMapper.findMeetingTopicUserData(meetingId, null, allUserIds);
        List<TopicUser> topicUserList = topicUsers.stream().filter(thisTopUser -> ObjectUtils.nullSafeEquals(thisTopUser.getTopicId(), topicId)).collect(Collectors.toList());

        //变更的参会人员信息
        List<TopicUser> editUsers = new ArrayList<>();
        //刷空白图的设备信息
        List<String> noPeopleNodeIds = new ArrayList<>();

        //比较原有议题人员终端数据以及最新布局的人员终端数据
        for (TopicUser topicUser : topicUserList) {
            UserDataClassDTO userDataClass = userLayoutList.stream().filter(userLayout -> ObjectUtil.equal(topicUser.getUserId(), userLayout.getUserID())).findFirst().get();
            //最新布局的人员终端ID与原有不一致则表示有变动需要重新刷图
            if(!ObjectUtil.equal(userDataClass.getNodeID(), topicUser.getNodeId())){
                if(ObjectUtil.isNotNull(topicUser.getNodeId())){
                    noPeopleNodeIds.add(topicUser.getNodeId());
                }

                if (org.apache.commons.lang3.StringUtils.isNotEmpty(userDataClass.getNodeID()) && !org.apache.commons.lang3.StringUtils.equals(userDataClass.getNodeID(), "0")){
                    topicUser.setNodeId(userDataClass.getNodeID());
                    editUsers.add(topicUser);
                }
            }
        }

        //空白图设备筛选
        List<String> nodeIds = editUsers.stream().map(TopicUser::getNodeId).collect(Collectors.toList());
        noPeopleNodeIds = noPeopleNodeIds.stream().filter(nodeId -> !nodeIds.contains(nodeId)).collect(Collectors.toList());

        // 生成人员前后屏
        List<String> finalNoPeopleNodeIds = noPeopleNodeIds;
        new Thread(() -> {
            layoutTemplateService.createLayoutTemp(editUsers, finalNoPeopleNodeIds, meetingId, topicId, imgSavePath, rootPath, uploadUrl);
        }).start();
    }


    private void initFrontScreenData(Tenant tenant, SystemFont systemFont) {
        log.info("初始化基础数据，默认前屏，开始");
        LayoutTemplate frontLayoutTemplate = new LayoutTemplate();
        frontLayoutTemplate.setSelfPrimaryKey();
        File layoutTemplateFile = new File(uploadRoot + FilePathEnum.layout_template_background_path.getValue() + "/" + frontLayoutTemplate.getPkid() + ".jpg");
        ResourceFileUtils.copyFileFromFile("basic/LayoutTemplate/Background/1024-600.jpg", layoutTemplateFile, false);
        ResourceFileUtils.copyFileFromFile("basic/LayoutTemplate/Preview/1024-600.jpg", new File(uploadRoot + FilePathEnum.layout_template_preview_path.getValue() + "/" + frontLayoutTemplate.getPkid() + ".jpg"), false);

        Integer frontScreenElementCount = Arrays.asList(ShowElementColll.userName.getValue(), ShowElementColll.position.getValue(), ShowElementColll.department.getValue()).stream().reduce(Integer::sum).orElse(0);
        frontLayoutTemplate.setTenantId(tenant.getPkid());
        frontLayoutTemplate.setTempName("默认前屏模板（1024*600）");
        frontLayoutTemplate.setBackgroundImg(FilePathEnum.layout_template_background_path.getValue() + "/" + layoutTemplateFile.getName());
        frontLayoutTemplate.setTempType(LayoutTemplateTypeEnum.front.getValue());
        frontLayoutTemplate.setShowElementColll(frontScreenElementCount);
        frontLayoutTemplate.setCreateType(1);
        frontLayoutTemplate.setIsDefault(1);
        frontLayoutTemplate.setIsSecret(0);
        layoutTemplateService.save(frontLayoutTemplate);

        LayoutTemplateScheme frontLayoutTemplateScheme = new LayoutTemplateScheme();
        frontLayoutTemplateScheme.setTemplateId(frontLayoutTemplate.getPkid());
        frontLayoutTemplateScheme.setName("方案(默认)");
        frontLayoutTemplateScheme.setElementNum(0);
        frontLayoutTemplateScheme.setIsDefault(1);
        frontLayoutTemplateScheme.setSort(1);
        layoutTemplateSchemeService.save(frontLayoutTemplateScheme);

        List<TempElementType> tempElementTypes = Arrays.asList(TempElementType.userName, TempElementType.position, TempElementType.department);
        List<LayoutTemplateDetail> frontLayoutTemplateDetailList = new ArrayList<>();
        LayoutTemplateDetail layoutTemplateDetailForBasic = getLayoutTemplateDetail(systemFont, frontLayoutTemplate, frontLayoutTemplateScheme);
        for (TempElementType tempElementType : tempElementTypes) {
            switch (tempElementType) {
                case userName: {
                    LayoutTemplateDetail layoutTemplateDetailForUserName = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForUserName.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForUserName.setElementStartPoint("16,231");
                    layoutTemplateDetailForUserName.setElementWidth(981D);
                    layoutTemplateDetailForUserName.setElementHeight(146D);
                    layoutTemplateDetailForUserName.setTextSize(160D);
                    layoutTemplateDetailForUserName.setTextContent("姓名姓名姓名姓名姓名姓名");
                    frontLayoutTemplateDetailList.add(layoutTemplateDetailForUserName);
                    break;
                }
                case position: {
                    LayoutTemplateDetail layoutTemplateDetailForPosition = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForPosition.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForPosition.setElementStartPoint("571,466");
                    layoutTemplateDetailForPosition.setElementWidth(427D);
                    layoutTemplateDetailForPosition.setElementHeight(75D);
                    layoutTemplateDetailForPosition.setTextSize(75D);
                    layoutTemplateDetailForPosition.setTextContent("职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务");
                    frontLayoutTemplateDetailList.add(layoutTemplateDetailForPosition);
                    break;
                }
                case department: {
                    LayoutTemplateDetail layoutTemplateDetailForDepartment = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForDepartment.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForDepartment.setElementStartPoint("14,13");
                    layoutTemplateDetailForDepartment.setElementWidth(979D);
                    layoutTemplateDetailForDepartment.setElementHeight(100D);
                    layoutTemplateDetailForDepartment.setTextSize(100D);
                    layoutTemplateDetailForDepartment.setTextContent("单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称");
                    frontLayoutTemplateDetailList.add(layoutTemplateDetailForDepartment);
                    break;
                }
                default: {

                }
            }
        }


        layoutTemplateDetailService.saveBatch(frontLayoutTemplateDetailList);

        //姓名方案
        List<LayoutTemplateDetail> userNameSchemeList = new ArrayList<>();

        LayoutTemplateScheme scheme1 = new LayoutTemplateScheme();
        scheme1.setTemplateId(frontLayoutTemplate.getPkid());
        scheme1.setName("姓名方案1");
        scheme1.setElementNum(2);
        scheme1.setIsDefault(0);
        scheme1.setSort(2);
        layoutTemplateSchemeService.save(scheme1);

        LayoutTemplateDetail layoutTemplateDetailForBasic1 = getLayoutTemplateDetail(systemFont, frontLayoutTemplate, scheme1);
        LayoutTemplateDetail scheme1ForUserName1 = ObjectUtil.clone(layoutTemplateDetailForBasic1);
        scheme1ForUserName1.setElementType(TempElementType.userName.getValue());
        scheme1ForUserName1.setElementStartPoint("109,113");
        scheme1ForUserName1.setElementWidth(300D);
        scheme1ForUserName1.setElementHeight(300D);
        scheme1ForUserName1.setTextSize(300D);
        scheme1ForUserName1.setSort(1);

        LayoutTemplateDetail scheme1ForUserName2 = ObjectUtil.clone(layoutTemplateDetailForBasic1);
        scheme1ForUserName2.setElementType(TempElementType.userName.getValue());
        scheme1ForUserName2.setElementStartPoint("603,116");
        scheme1ForUserName2.setElementWidth(300D);
        scheme1ForUserName2.setElementHeight(300D);
        scheme1ForUserName2.setTextSize(300D);
        scheme1ForUserName2.setSort(2);
        userNameSchemeList.add(scheme1ForUserName1);
        userNameSchemeList.add(scheme1ForUserName2);


        LayoutTemplateScheme scheme2 = new LayoutTemplateScheme();
        scheme2.setTemplateId(frontLayoutTemplate.getPkid());
        scheme2.setName("姓名方案2");
        scheme2.setElementNum(3);
        scheme2.setIsDefault(0);
        scheme2.setSort(3);
        layoutTemplateSchemeService.save(scheme2);

        LayoutTemplateDetail layoutTemplateDetailForBasic2 = getLayoutTemplateDetail(systemFont, frontLayoutTemplate, scheme2);
        LayoutTemplateDetail scheme2ForUserName1 = ObjectUtil.clone(layoutTemplateDetailForBasic2);
        scheme2ForUserName1.setElementType(TempElementType.userName.getValue());
        scheme2ForUserName1.setElementStartPoint("42,125");
        scheme2ForUserName1.setElementWidth(280D);
        scheme2ForUserName1.setElementHeight(280D);
        scheme2ForUserName1.setTextSize(280D);
        scheme2ForUserName1.setSort(1);

        LayoutTemplateDetail scheme2ForUserName2 = ObjectUtil.clone(layoutTemplateDetailForBasic2);
        scheme2ForUserName2.setElementType(TempElementType.userName.getValue());
        scheme2ForUserName2.setElementStartPoint("373,125");
        scheme2ForUserName2.setElementWidth(280D);
        scheme2ForUserName2.setElementHeight(280D);
        scheme2ForUserName2.setTextSize(280D);
        scheme2ForUserName2.setSort(2);

        LayoutTemplateDetail scheme2ForUserName3 = ObjectUtil.clone(layoutTemplateDetailForBasic2);
        scheme2ForUserName3.setElementType(TempElementType.userName.getValue());
        scheme2ForUserName3.setElementStartPoint("707,125");
        scheme2ForUserName3.setElementWidth(280D);
        scheme2ForUserName3.setElementHeight(280D);
        scheme2ForUserName3.setTextSize(280D);
        scheme2ForUserName3.setSort(3);

        userNameSchemeList.add(scheme2ForUserName1);
        userNameSchemeList.add(scheme2ForUserName2);
        userNameSchemeList.add(scheme2ForUserName3);

        LayoutTemplateScheme scheme3 = new LayoutTemplateScheme();
        scheme3.setTemplateId(frontLayoutTemplate.getPkid());
        scheme3.setName("姓名方案3");
        scheme3.setElementNum(4);
        scheme3.setIsDefault(0);
        scheme3.setSort(4);
        layoutTemplateSchemeService.save(scheme3);

        LayoutTemplateDetail layoutTemplateDetailForBasic3 = getLayoutTemplateDetail(systemFont, frontLayoutTemplate, scheme3);

        LayoutTemplateDetail scheme3ForUserName1 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName1.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName1.setElementStartPoint("15,153");
        scheme3ForUserName1.setElementWidth(230D);
        scheme3ForUserName1.setElementHeight(230D);
        scheme3ForUserName1.setTextSize(230D);
        scheme3ForUserName1.setSort(1);

        LayoutTemplateDetail scheme3ForUserName2 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName2.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName2.setElementStartPoint("270,154");
        scheme3ForUserName2.setElementWidth(230D);
        scheme3ForUserName2.setElementHeight(230D);
        scheme3ForUserName2.setTextSize(230D);
        scheme3ForUserName2.setSort(2);

        LayoutTemplateDetail scheme3ForUserName3 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName3.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName3.setElementStartPoint("519,154");
        scheme3ForUserName3.setElementWidth(230D);
        scheme3ForUserName3.setElementHeight(230D);
        scheme3ForUserName3.setTextSize(230D);
        scheme3ForUserName3.setSort(3);

        LayoutTemplateDetail scheme3ForUserName4 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName4.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName4.setElementStartPoint("767,154");
        scheme3ForUserName4.setElementWidth(230D);
        scheme3ForUserName4.setElementHeight(230D);
        scheme3ForUserName4.setTextSize(230D);
        scheme3ForUserName4.setSort(4);

        userNameSchemeList.add(scheme3ForUserName1);
        userNameSchemeList.add(scheme3ForUserName2);
        userNameSchemeList.add(scheme3ForUserName3);
        userNameSchemeList.add(scheme3ForUserName4);

        layoutTemplateDetailService.saveBatch(userNameSchemeList);
        log.info("初始化基础数据，默认前屏，结束");
    }

    private void initBehindScreenData(Tenant tenant, SystemFont systemFont) {
        log.info("初始化基础数据，默认后屏，开始");
        LayoutTemplate behindLayoutTemplate = new LayoutTemplate();
        behindLayoutTemplate.setSelfPrimaryKey();

        File layoutTemplateFile = new File(uploadRoot + FilePathEnum.layout_template_background_path.getValue() + "/" + behindLayoutTemplate.getPkid() + ".jpg");
        ResourceFileUtils.copyFileFromFile("basic/LayoutTemplate/Background/1920-1080.jpg", layoutTemplateFile, false);
        ResourceFileUtils.copyFileFromFile("basic/LayoutTemplate/Preview/1920-1080.jpg", new File(uploadRoot + FilePathEnum.layout_template_preview_path.getValue() + "/" + behindLayoutTemplate.getPkid() + ".jpg"), false);

        Integer behindScreenElementCount = Arrays.asList(ShowElementColll.meetingName.getValue(), ShowElementColll.userName.getValue(), ShowElementColll.position.getValue(), ShowElementColll.department.getValue(), ShowElementColll.loginButton.getValue(), ShowElementColll.logoutButton.getValue()).stream().reduce(Integer::sum).orElse(0);
        behindLayoutTemplate.setTenantId(tenant.getPkid());
        behindLayoutTemplate.setTempName("后屏模板（1920*1080）");
        behindLayoutTemplate.setBackgroundImg(FilePathEnum.layout_template_background_path.getValue() + "/" + layoutTemplateFile.getName());
        behindLayoutTemplate.setTempType(LayoutTemplateTypeEnum.behind.getValue());
        behindLayoutTemplate.setShowElementColll(behindScreenElementCount);
        behindLayoutTemplate.setCreateType(1);
        behindLayoutTemplate.setIsDefault(0);
        behindLayoutTemplate.setIsSecret(0);
        layoutTemplateService.save(behindLayoutTemplate);

        LayoutTemplateScheme behindLayoutTemplateScheme = new LayoutTemplateScheme();
        behindLayoutTemplateScheme.setTemplateId(behindLayoutTemplate.getPkid());
        behindLayoutTemplateScheme.setName("方案(默认)");
        behindLayoutTemplateScheme.setElementNum(0);
        behindLayoutTemplateScheme.setIsDefault(1);
        behindLayoutTemplateScheme.setSort(0);
        layoutTemplateSchemeService.save(behindLayoutTemplateScheme);

        List<TempElementType> tempElementTypes = Arrays.asList(TempElementType.meetingName, TempElementType.userName, TempElementType.position, TempElementType.department, TempElementType.loginButton, TempElementType.logoutButton);
        List<LayoutTemplateDetail> behindLayoutTemplateDetailList = new ArrayList<>();
        LayoutTemplateDetail layoutTemplateDetailForBasic = getLayoutTemplateDetail(systemFont, behindLayoutTemplate, behindLayoutTemplateScheme);
        for (TempElementType tempElementType : tempElementTypes) {
            switch (tempElementType) {
                case meetingName: {
                    LayoutTemplateDetail layoutTemplateDetailForMeetingName = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForMeetingName.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForMeetingName.setElementStartPoint("23,121");
                    layoutTemplateDetailForMeetingName.setElementWidth(1872D);
                    layoutTemplateDetailForMeetingName.setElementHeight(70D);
                    layoutTemplateDetailForMeetingName.setTextSize(70D);
                    layoutTemplateDetailForMeetingName.setTextColor("#FFFFFF");
                    layoutTemplateDetailForMeetingName.setTextContent("会议名称会议名称会议名称会议名称会议名称会议名称会议名称会议名称会议名称会议名称");
                    behindLayoutTemplateDetailList.add(layoutTemplateDetailForMeetingName);
                    break;
                }
                case userName: {
                    LayoutTemplateDetail layoutTemplateDetailForUserName = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForUserName.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForUserName.setElementStartPoint("23,334");
                    layoutTemplateDetailForUserName.setElementWidth(1872D);
                    layoutTemplateDetailForUserName.setElementHeight(315D);
                    layoutTemplateDetailForUserName.setTextSize(315D);
                    layoutTemplateDetailForUserName.setTextColor("#FFFFFF");
                    layoutTemplateDetailForUserName.setTextContent("姓名姓名姓名姓名姓名姓名");
                    behindLayoutTemplateDetailList.add(layoutTemplateDetailForUserName);
                    break;
                }
                case position: {
                    LayoutTemplateDetail layoutTemplateDetailForPosition = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForPosition.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForPosition.setElementStartPoint("977,725");
                    layoutTemplateDetailForPosition.setElementWidth(917D);
                    layoutTemplateDetailForPosition.setElementHeight(58D);
                    layoutTemplateDetailForPosition.setTextSize(58D);
                    layoutTemplateDetailForPosition.setTextColor("#FFFFFF");
                    layoutTemplateDetailForPosition.setTextContent("职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务");
                    behindLayoutTemplateDetailList.add(layoutTemplateDetailForPosition);
                    break;
                }
                case department: {
                    LayoutTemplateDetail layoutTemplateDetailForDepartment = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForDepartment.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForDepartment.setElementStartPoint("23,727");
                    layoutTemplateDetailForDepartment.setElementWidth(917D);
                    layoutTemplateDetailForDepartment.setElementHeight(58D);
                    layoutTemplateDetailForDepartment.setTextSize(58D);
                    layoutTemplateDetailForDepartment.setTextColor("#FFFFFF");
                    layoutTemplateDetailForDepartment.setTextContent("单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称");
                    behindLayoutTemplateDetailList.add(layoutTemplateDetailForDepartment);
                    break;
                }
                case loginButton: {
                    LayoutTemplateDetail layoutTemplateDetailForDepartment = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForDepartment.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForDepartment.setElementStartPoint("968,940");
                    layoutTemplateDetailForDepartment.setElementWidth(460D);
                    layoutTemplateDetailForDepartment.setElementHeight(107D);
                    layoutTemplateDetailForDepartment.setTextSize(107D);
                    layoutTemplateDetailForDepartment.setTextColor("#666666");

                    layoutTemplateDetailForDepartment.setTextContent("进入系统");
                    behindLayoutTemplateDetailList.add(layoutTemplateDetailForDepartment);
                    break;
                }
                case logoutButton: {
                    LayoutTemplateDetail layoutTemplateDetailForDepartment = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForDepartment.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForDepartment.setElementStartPoint("467,944");
                    layoutTemplateDetailForDepartment.setElementWidth(465D);
                    layoutTemplateDetailForDepartment.setElementHeight(102D);
                    layoutTemplateDetailForDepartment.setTextSize(102D);
                    layoutTemplateDetailForDepartment.setTextColor("#666666");
                    layoutTemplateDetailForDepartment.setTextContent("退出登录");
                    behindLayoutTemplateDetailList.add(layoutTemplateDetailForDepartment);
                    break;
                }
                default: {

                }
            }
        }
        layoutTemplateDetailService.saveBatch(behindLayoutTemplateDetailList);
    }

    private void initNewFrontScreenData(Tenant tenant, SystemFont systemFont) {
        log.info("初始化基础数据，默认前屏，开始");
        LayoutTemplate frontLayoutTemplate = new LayoutTemplate();
        frontLayoutTemplate.setSelfPrimaryKey();
        File layoutTemplateFile = new File(uploadRoot + FilePathEnum.layout_template_background_path.getValue() + "/" + frontLayoutTemplate.getPkid() + ".jpg");
        ResourceFileUtils.copyFileFromFile("basic/LayoutTemplate/Background/1024-600.jpg", layoutTemplateFile, false);
        ResourceFileUtils.copyFileFromFile("basic/LayoutTemplate/Preview/1024-600.jpg", new File(uploadRoot + FilePathEnum.layout_template_preview_path.getValue() + "/" + frontLayoutTemplate.getPkid() + ".jpg"), false);

        Integer frontScreenElementCount = Arrays.asList(ShowElementColll.userName.getValue(), ShowElementColll.position.getValue(), ShowElementColll.department.getValue()).stream().reduce(Integer::sum).orElse(0);
        frontLayoutTemplate.setTenantId(tenant.getPkid());
        frontLayoutTemplate.setTempName("新款前屏（1024*600）");
        frontLayoutTemplate.setBackgroundImg(FilePathEnum.layout_template_background_path.getValue() + "/" + layoutTemplateFile.getName());
        frontLayoutTemplate.setTempType(LayoutTemplateTypeEnum.new_front.getValue());
        frontLayoutTemplate.setShowElementColll(frontScreenElementCount);
        frontLayoutTemplate.setCreateType(1);
        frontLayoutTemplate.setIsDefault(0);
        frontLayoutTemplate.setIsSecret(0);
        layoutTemplateService.save(frontLayoutTemplate);

        LayoutTemplateScheme frontLayoutTemplateScheme = new LayoutTemplateScheme();
        frontLayoutTemplateScheme.setTemplateId(frontLayoutTemplate.getPkid());
        frontLayoutTemplateScheme.setName("方案(默认)");
        frontLayoutTemplateScheme.setElementNum(0);
        frontLayoutTemplateScheme.setIsDefault(1);
        frontLayoutTemplateScheme.setSort(1);
        layoutTemplateSchemeService.save(frontLayoutTemplateScheme);

        List<TempElementType> tempElementTypes = Arrays.asList(TempElementType.userName, TempElementType.position, TempElementType.department);
        List<LayoutTemplateDetail> frontLayoutTemplateDetailList = new ArrayList<>();
        LayoutTemplateDetail layoutTemplateDetailForBasic = getLayoutTemplateDetail(systemFont, frontLayoutTemplate, frontLayoutTemplateScheme);
        for (TempElementType tempElementType : tempElementTypes) {
            switch (tempElementType) {
                case userName: {
                    LayoutTemplateDetail layoutTemplateDetailForUserName = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForUserName.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForUserName.setElementStartPoint("16,231");
                    layoutTemplateDetailForUserName.setElementWidth(981D);
                    layoutTemplateDetailForUserName.setElementHeight(146D);
                    layoutTemplateDetailForUserName.setTextSize(160D);
                    layoutTemplateDetailForUserName.setTextContent("姓名姓名姓名姓名姓名姓名");
                    frontLayoutTemplateDetailList.add(layoutTemplateDetailForUserName);
                    break;
                }
                case position: {
                    LayoutTemplateDetail layoutTemplateDetailForPosition = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForPosition.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForPosition.setElementStartPoint("571,466");
                    layoutTemplateDetailForPosition.setElementWidth(427D);
                    layoutTemplateDetailForPosition.setElementHeight(75D);
                    layoutTemplateDetailForPosition.setTextSize(75D);
                    layoutTemplateDetailForPosition.setTextContent("职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务");
                    frontLayoutTemplateDetailList.add(layoutTemplateDetailForPosition);
                    break;
                }
                case department: {
                    LayoutTemplateDetail layoutTemplateDetailForDepartment = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForDepartment.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForDepartment.setElementStartPoint("14,13");
                    layoutTemplateDetailForDepartment.setElementWidth(979D);
                    layoutTemplateDetailForDepartment.setElementHeight(100D);
                    layoutTemplateDetailForDepartment.setTextSize(100D);
                    layoutTemplateDetailForDepartment.setTextContent("单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称");
                    frontLayoutTemplateDetailList.add(layoutTemplateDetailForDepartment);
                    break;
                }
                default: {

                }
            }
        }


        layoutTemplateDetailService.saveBatch(frontLayoutTemplateDetailList);

        //姓名方案
        List<LayoutTemplateDetail> userNameSchemeList = new ArrayList<>();

        LayoutTemplateScheme scheme1 = new LayoutTemplateScheme();
        scheme1.setTemplateId(frontLayoutTemplate.getPkid());
        scheme1.setName("姓名方案1");
        scheme1.setElementNum(2);
        scheme1.setIsDefault(0);
        scheme1.setSort(2);
        layoutTemplateSchemeService.save(scheme1);

        LayoutTemplateDetail layoutTemplateDetailForBasic1 = getLayoutTemplateDetail(systemFont, frontLayoutTemplate, scheme1);
        LayoutTemplateDetail scheme1ForUserName1 = ObjectUtil.clone(layoutTemplateDetailForBasic1);
        scheme1ForUserName1.setElementType(TempElementType.userName.getValue());
        scheme1ForUserName1.setElementStartPoint("109,113");
        scheme1ForUserName1.setElementWidth(300D);
        scheme1ForUserName1.setElementHeight(300D);
        scheme1ForUserName1.setTextSize(300D);
        scheme1ForUserName1.setSort(1);

        LayoutTemplateDetail scheme1ForUserName2 = ObjectUtil.clone(layoutTemplateDetailForBasic1);
        scheme1ForUserName2.setElementType(TempElementType.userName.getValue());
        scheme1ForUserName2.setElementStartPoint("603,116");
        scheme1ForUserName2.setElementWidth(300D);
        scheme1ForUserName2.setElementHeight(300D);
        scheme1ForUserName2.setTextSize(300D);
        scheme1ForUserName2.setSort(2);
        userNameSchemeList.add(scheme1ForUserName1);
        userNameSchemeList.add(scheme1ForUserName2);


        LayoutTemplateScheme scheme2 = new LayoutTemplateScheme();
        scheme2.setTemplateId(frontLayoutTemplate.getPkid());
        scheme2.setName("姓名方案2");
        scheme2.setElementNum(3);
        scheme2.setIsDefault(0);
        scheme2.setSort(3);
        layoutTemplateSchemeService.save(scheme2);

        LayoutTemplateDetail layoutTemplateDetailForBasic2 = getLayoutTemplateDetail(systemFont, frontLayoutTemplate, scheme2);
        LayoutTemplateDetail scheme2ForUserName1 = ObjectUtil.clone(layoutTemplateDetailForBasic2);
        scheme2ForUserName1.setElementType(TempElementType.userName.getValue());
        scheme2ForUserName1.setElementStartPoint("42,125");
        scheme2ForUserName1.setElementWidth(280D);
        scheme2ForUserName1.setElementHeight(280D);
        scheme2ForUserName1.setTextSize(280D);
        scheme2ForUserName1.setSort(1);

        LayoutTemplateDetail scheme2ForUserName2 = ObjectUtil.clone(layoutTemplateDetailForBasic2);
        scheme2ForUserName2.setElementType(TempElementType.userName.getValue());
        scheme2ForUserName2.setElementStartPoint("373,125");
        scheme2ForUserName2.setElementWidth(280D);
        scheme2ForUserName2.setElementHeight(280D);
        scheme2ForUserName2.setTextSize(280D);
        scheme2ForUserName2.setSort(2);

        LayoutTemplateDetail scheme2ForUserName3 = ObjectUtil.clone(layoutTemplateDetailForBasic2);
        scheme2ForUserName3.setElementType(TempElementType.userName.getValue());
        scheme2ForUserName3.setElementStartPoint("707,125");
        scheme2ForUserName3.setElementWidth(280D);
        scheme2ForUserName3.setElementHeight(280D);
        scheme2ForUserName3.setTextSize(280D);
        scheme2ForUserName3.setSort(3);

        userNameSchemeList.add(scheme2ForUserName1);
        userNameSchemeList.add(scheme2ForUserName2);
        userNameSchemeList.add(scheme2ForUserName3);

        LayoutTemplateScheme scheme3 = new LayoutTemplateScheme();
        scheme3.setTemplateId(frontLayoutTemplate.getPkid());
        scheme3.setName("姓名方案3");
        scheme3.setElementNum(4);
        scheme3.setIsDefault(0);
        scheme3.setSort(4);
        layoutTemplateSchemeService.save(scheme3);

        LayoutTemplateDetail layoutTemplateDetailForBasic3 = getLayoutTemplateDetail(systemFont, frontLayoutTemplate, scheme3);

        LayoutTemplateDetail scheme3ForUserName1 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName1.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName1.setElementStartPoint("15,153");
        scheme3ForUserName1.setElementWidth(230D);
        scheme3ForUserName1.setElementHeight(230D);
        scheme3ForUserName1.setTextSize(230D);
        scheme3ForUserName1.setSort(1);

        LayoutTemplateDetail scheme3ForUserName2 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName2.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName2.setElementStartPoint("270,154");
        scheme3ForUserName2.setElementWidth(230D);
        scheme3ForUserName2.setElementHeight(230D);
        scheme3ForUserName2.setTextSize(230D);
        scheme3ForUserName2.setSort(2);

        LayoutTemplateDetail scheme3ForUserName3 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName3.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName3.setElementStartPoint("519,154");
        scheme3ForUserName3.setElementWidth(230D);
        scheme3ForUserName3.setElementHeight(230D);
        scheme3ForUserName3.setTextSize(230D);
        scheme3ForUserName3.setSort(3);

        LayoutTemplateDetail scheme3ForUserName4 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName4.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName4.setElementStartPoint("767,154");
        scheme3ForUserName4.setElementWidth(230D);
        scheme3ForUserName4.setElementHeight(230D);
        scheme3ForUserName4.setTextSize(230D);
        scheme3ForUserName4.setSort(4);

        userNameSchemeList.add(scheme3ForUserName1);
        userNameSchemeList.add(scheme3ForUserName2);
        userNameSchemeList.add(scheme3ForUserName3);
        userNameSchemeList.add(scheme3ForUserName4);

        layoutTemplateDetailService.saveBatch(userNameSchemeList);
        log.info("初始化基础数据，默认前屏，结束");
    }

    private void initTableScreenData(Tenant tenant, SystemFont systemFont) {
        log.info("初始化基础数据，默认前屏，开始");
        LayoutTemplate tableLayoutTemplate = new LayoutTemplate();
        tableLayoutTemplate.setSelfPrimaryKey();
        File layoutTemplateFile = new File(uploadRoot + FilePathEnum.layout_template_background_path.getValue() + "/" + tableLayoutTemplate.getPkid() + ".jpg");
        ResourceFileUtils.copyFileFromFile("basic/LayoutTemplate/Background/1024-600.jpg", layoutTemplateFile, false);
        ResourceFileUtils.copyFileFromFile("basic/LayoutTemplate/Preview/1024-600.jpg", new File(uploadRoot + FilePathEnum.layout_template_preview_path.getValue() + "/" + tableLayoutTemplate.getPkid() + ".jpg"), false);

        Integer tableScreenElementCount = Arrays.asList(ShowElementColll.userName.getValue(), ShowElementColll.position.getValue(), ShowElementColll.department.getValue()).stream().reduce(Integer::sum).orElse(0);
        tableLayoutTemplate.setTenantId(tenant.getPkid());
        tableLayoutTemplate.setTempName("桌牌模板（1024*600）");
        tableLayoutTemplate.setBackgroundImg(FilePathEnum.layout_template_background_path.getValue() + "/" + layoutTemplateFile.getName());
        tableLayoutTemplate.setTempType(LayoutTemplateTypeEnum.linux.getValue());
        tableLayoutTemplate.setShowElementColll(tableScreenElementCount);
        tableLayoutTemplate.setCreateType(1);
        tableLayoutTemplate.setIsDefault(0);
        tableLayoutTemplate.setIsSecret(0);
        layoutTemplateService.save(tableLayoutTemplate);

        LayoutTemplateScheme tableLayoutTemplateScheme = new LayoutTemplateScheme();
        tableLayoutTemplateScheme.setTemplateId(tableLayoutTemplate.getPkid());
        tableLayoutTemplateScheme.setName("方案(默认)");
        tableLayoutTemplateScheme.setElementNum(0);
        tableLayoutTemplateScheme.setIsDefault(1);
        tableLayoutTemplateScheme.setSort(1);
        layoutTemplateSchemeService.save(tableLayoutTemplateScheme);

        List<TempElementType> tempElementTypes = Arrays.asList(TempElementType.userName, TempElementType.position, TempElementType.department);
        List<LayoutTemplateDetail> tableLayoutTemplateDetailList = new ArrayList<>();
        LayoutTemplateDetail layoutTemplateDetailForBasic = getLayoutTemplateDetail(systemFont, tableLayoutTemplate, tableLayoutTemplateScheme);
        for (TempElementType tempElementType : tempElementTypes) {
            switch (tempElementType) {
                case userName: {
                    LayoutTemplateDetail layoutTemplateDetailForUserName = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForUserName.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForUserName.setElementStartPoint("16,231");
                    layoutTemplateDetailForUserName.setElementWidth(981D);
                    layoutTemplateDetailForUserName.setElementHeight(146D);
                    layoutTemplateDetailForUserName.setTextSize(160D);
                    layoutTemplateDetailForUserName.setTextContent("姓名姓名姓名姓名姓名姓名");
                    tableLayoutTemplateDetailList.add(layoutTemplateDetailForUserName);
                    break;
                }
                case position: {
                    LayoutTemplateDetail layoutTemplateDetailForPosition = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForPosition.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForPosition.setElementStartPoint("571,466");
                    layoutTemplateDetailForPosition.setElementWidth(427D);
                    layoutTemplateDetailForPosition.setElementHeight(75D);
                    layoutTemplateDetailForPosition.setTextSize(75D);
                    layoutTemplateDetailForPosition.setTextContent("职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务");
                    tableLayoutTemplateDetailList.add(layoutTemplateDetailForPosition);
                    break;
                }
                case department: {
                    LayoutTemplateDetail layoutTemplateDetailForDepartment = ObjectUtil.clone(layoutTemplateDetailForBasic);
                    layoutTemplateDetailForDepartment.setElementType(tempElementType.getValue());
                    layoutTemplateDetailForDepartment.setElementStartPoint("14,13");
                    layoutTemplateDetailForDepartment.setElementWidth(979D);
                    layoutTemplateDetailForDepartment.setElementHeight(100D);
                    layoutTemplateDetailForDepartment.setTextSize(100D);
                    layoutTemplateDetailForDepartment.setTextContent("单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称");
                    tableLayoutTemplateDetailList.add(layoutTemplateDetailForDepartment);
                    break;
                }
                default: {

                }
            }
        }


        layoutTemplateDetailService.saveBatch(tableLayoutTemplateDetailList);

        //姓名方案
        List<LayoutTemplateDetail> userNameSchemeList = new ArrayList<>();

        LayoutTemplateScheme scheme1 = new LayoutTemplateScheme();
        scheme1.setTemplateId(tableLayoutTemplate.getPkid());
        scheme1.setName("姓名方案1");
        scheme1.setElementNum(2);
        scheme1.setIsDefault(0);
        scheme1.setSort(2);
        layoutTemplateSchemeService.save(scheme1);

        LayoutTemplateDetail layoutTemplateDetailForBasic1 = getLayoutTemplateDetail(systemFont, tableLayoutTemplate, scheme1);
        LayoutTemplateDetail scheme1ForUserName1 = ObjectUtil.clone(layoutTemplateDetailForBasic1);
        scheme1ForUserName1.setElementType(TempElementType.userName.getValue());
        scheme1ForUserName1.setElementStartPoint("109,113");
        scheme1ForUserName1.setElementWidth(300D);
        scheme1ForUserName1.setElementHeight(300D);
        scheme1ForUserName1.setTextSize(300D);
        scheme1ForUserName1.setSort(1);

        LayoutTemplateDetail scheme1ForUserName2 = ObjectUtil.clone(layoutTemplateDetailForBasic1);
        scheme1ForUserName2.setElementType(TempElementType.userName.getValue());
        scheme1ForUserName2.setElementStartPoint("603,116");
        scheme1ForUserName2.setElementWidth(300D);
        scheme1ForUserName2.setElementHeight(300D);
        scheme1ForUserName2.setTextSize(300D);
        scheme1ForUserName2.setSort(2);
        userNameSchemeList.add(scheme1ForUserName1);
        userNameSchemeList.add(scheme1ForUserName2);


        LayoutTemplateScheme scheme2 = new LayoutTemplateScheme();
        scheme2.setTemplateId(tableLayoutTemplate.getPkid());
        scheme2.setName("姓名方案2");
        scheme2.setElementNum(3);
        scheme2.setIsDefault(0);
        scheme2.setSort(3);
        layoutTemplateSchemeService.save(scheme2);

        LayoutTemplateDetail layoutTemplateDetailForBasic2 = getLayoutTemplateDetail(systemFont, tableLayoutTemplate, scheme2);
        LayoutTemplateDetail scheme2ForUserName1 = ObjectUtil.clone(layoutTemplateDetailForBasic2);
        scheme2ForUserName1.setElementType(TempElementType.userName.getValue());
        scheme2ForUserName1.setElementStartPoint("42,125");
        scheme2ForUserName1.setElementWidth(280D);
        scheme2ForUserName1.setElementHeight(280D);
        scheme2ForUserName1.setTextSize(280D);
        scheme2ForUserName1.setSort(1);

        LayoutTemplateDetail scheme2ForUserName2 = ObjectUtil.clone(layoutTemplateDetailForBasic2);
        scheme2ForUserName2.setElementType(TempElementType.userName.getValue());
        scheme2ForUserName2.setElementStartPoint("373,125");
        scheme2ForUserName2.setElementWidth(280D);
        scheme2ForUserName2.setElementHeight(280D);
        scheme2ForUserName2.setTextSize(280D);
        scheme2ForUserName2.setSort(2);

        LayoutTemplateDetail scheme2ForUserName3 = ObjectUtil.clone(layoutTemplateDetailForBasic2);
        scheme2ForUserName3.setElementType(TempElementType.userName.getValue());
        scheme2ForUserName3.setElementStartPoint("707,125");
        scheme2ForUserName3.setElementWidth(280D);
        scheme2ForUserName3.setElementHeight(280D);
        scheme2ForUserName3.setTextSize(280D);
        scheme2ForUserName3.setSort(3);

        userNameSchemeList.add(scheme2ForUserName1);
        userNameSchemeList.add(scheme2ForUserName2);
        userNameSchemeList.add(scheme2ForUserName3);

        LayoutTemplateScheme scheme3 = new LayoutTemplateScheme();
        scheme3.setTemplateId(tableLayoutTemplate.getPkid());
        scheme3.setName("姓名方案3");
        scheme3.setElementNum(4);
        scheme3.setIsDefault(0);
        scheme3.setSort(4);
        layoutTemplateSchemeService.save(scheme3);

        LayoutTemplateDetail layoutTemplateDetailForBasic3 = getLayoutTemplateDetail(systemFont, tableLayoutTemplate, scheme3);

        LayoutTemplateDetail scheme3ForUserName1 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName1.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName1.setElementStartPoint("15,153");
        scheme3ForUserName1.setElementWidth(230D);
        scheme3ForUserName1.setElementHeight(230D);
        scheme3ForUserName1.setTextSize(230D);
        scheme3ForUserName1.setSort(1);

        LayoutTemplateDetail scheme3ForUserName2 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName2.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName2.setElementStartPoint("270,154");
        scheme3ForUserName2.setElementWidth(230D);
        scheme3ForUserName2.setElementHeight(230D);
        scheme3ForUserName2.setTextSize(230D);
        scheme3ForUserName2.setSort(2);

        LayoutTemplateDetail scheme3ForUserName3 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName3.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName3.setElementStartPoint("519,154");
        scheme3ForUserName3.setElementWidth(230D);
        scheme3ForUserName3.setElementHeight(230D);
        scheme3ForUserName3.setTextSize(230D);
        scheme3ForUserName3.setSort(3);

        LayoutTemplateDetail scheme3ForUserName4 = ObjectUtil.clone(layoutTemplateDetailForBasic3);
        scheme3ForUserName4.setElementType(TempElementType.userName.getValue());
        scheme3ForUserName4.setElementStartPoint("767,154");
        scheme3ForUserName4.setElementWidth(230D);
        scheme3ForUserName4.setElementHeight(230D);
        scheme3ForUserName4.setTextSize(230D);
        scheme3ForUserName4.setSort(4);

        userNameSchemeList.add(scheme3ForUserName1);
        userNameSchemeList.add(scheme3ForUserName2);
        userNameSchemeList.add(scheme3ForUserName3);
        userNameSchemeList.add(scheme3ForUserName4);

        layoutTemplateDetailService.saveBatch(userNameSchemeList);
        log.info("初始化基础数据，默认前屏，结束");
    }

    @NotNull
    private LayoutTemplateDetail getLayoutTemplateDetail(SystemFont systemFont, LayoutTemplate layoutTemplate, LayoutTemplateScheme layoutTemplateScheme) {
        LayoutTemplateDetail layoutTemplateDetailForBasic = new LayoutTemplateDetail();
        layoutTemplateDetailForBasic.setTemplateId(layoutTemplate.getPkid());
        layoutTemplateDetailForBasic.setSchemeId(layoutTemplateScheme.getPkid());
        layoutTemplateDetailForBasic.setSystemFontId(Optional.ofNullable(systemFont).map(BaseEntity::getPkid).orElse(null));
        layoutTemplateDetailForBasic.setTextColor("#F9FF1C");
        layoutTemplateDetailForBasic.setHorizontalAlign(2);
        layoutTemplateDetailForBasic.setVerticalAlign(0);
        return layoutTemplateDetailForBasic;
    }
}
