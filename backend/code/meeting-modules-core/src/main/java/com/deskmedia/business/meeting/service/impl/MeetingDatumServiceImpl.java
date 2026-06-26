package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.mapper.DatumMapper;
import com.deskmedia.business.meeting.mapper.MeetingDatumMapper;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.*;
import com.deskmedia.dto.http.request.SlicingRequest;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.FileEncryptDecryptException;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.*;


import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service
public class MeetingDatumServiceImpl extends BaseServiceImpl<MeetingDatumMapper, MeetingDatum> implements MeetingDatumService {

    private static final Logger logger = LoggerFactory.getLogger(MeetingDatumServiceImpl.class);

    @Autowired
    private DatumMapper datumMapper;

    @Autowired
    private MeetingDatumMapper meetingDatumMapper;

    @Autowired
    private FileFormatService fileFormatService;

    @Autowired
    private MeetingDatumPageService meetingDatumPageService;

    @Autowired
    private DatumService datumService;
    @Autowired
    private UserService userService;
    @Autowired
    private MeetingService meetingService;

    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private DatumCommentDataService datumCommentDataService;

    @Autowired
    private MeetingDatumUserAccesstLimitService meetingDatumUserAccesstLimitService;

    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Autowired
    private CommentImageService commentImageService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private WebSocketConfigService webSocketConfigService;

    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;

    @Autowired
    private ThreadPoolTaskExecutor commonThreadPool;
    @Autowired
    private MeetingDatumCatalogueService meetingDatumCatalogueService;
    @Autowired
    private ThreadPoolTaskExecutor slicingThreadPool;
    @Autowired
    private LogCenterService logCenterService;

    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    private String uploadUrl;
    @Value("#{'${check-pwd.extensions:}'.split(',')}")
    private List<String> checkPwdExtensionList;
    @Value("${slicing.service.url}")
    private String slicingServiceUrl;

    @Override
    public IPage<MeetingDatum> findMeetingDatumPage(JSONObject params, int pageNo, Integer pageSize) {
        IPage<MeetingDatum> page = new Page<>(pageNo, pageSize);
        List<MeetingDatum> list = meetingDatumMapper.findMeetingDatumListByParams(page, params);
        page.setRecords(list);
        return page;
    }

    @Override
    public void deleteByIds(Set<String> meetingDatumIds) {

        if (CollectionUtil.isEmpty(meetingDatumIds)) {
            return;
        }

        //删除资料页
        meetingDatumPageService.deleteByMeetingDatumIds(meetingDatumIds);
        //删除访问限制
        meetingDatumUserAccesstLimitService.deleteByMeetingDatumIds(meetingDatumIds);
        //删除批注信息
        datumCommentDataService.deleteByMeetingDatumIds(meetingDatumIds);
        //删除大图批注信息
        commentImageService.remove(new LambdaQueryWrapperX<CommentImage>().in(CommentImage::getMeetingDatumId, meetingDatumIds));

        List<MeetingDatum> meetingDatumList = super.listByIds(meetingDatumIds);
        Set<String> datumIds = meetingDatumList.stream().map(MeetingDatum::getDatumId).collect(Collectors.toSet());
        Map<String, Datum> datumMap = datumService.getMapByIds(datumIds);

        //删除会议资料
        super.removeByIds(meetingDatumIds);
        datumService.removeBatchByIds(meetingDatumList.stream().map(MeetingDatum::getDatumId).collect(Collectors.toSet()));

        //删除会议资料-文件
        commonThreadPool.submit(() -> {
            for (MeetingDatum meetingDatum : meetingDatumList) {
                Datum datum = datumMap.get(meetingDatum.getDatumId());
                if (datum != null) {
                    String initPath = datum.getRealPath();
                    // 获取真实的文件路径
                    String path = initPath.substring(0, initPath.lastIndexOf("/") + 1);
                    File file = new File(uploadRoot + path);
                    if (minioEnabled) {
                        fileUtils.delete(uploadRoot + path);
                    }
                    // 当文件存在时，删除文件
                    if (file.exists()) {
                        fileUtils.delete(uploadRoot + path);
                    }
                    // 文件压缩地址
                    String zipPath = datum.getZipPath();
                    // 判断文件的压缩文件地址不为空
                    if (StringUtils.isNotEmpty(zipPath)) {
                        // 获取压缩地址的目录
                        String zipDirectory = zipPath.substring(0, zipPath.lastIndexOf("/") + 1);
                        // 获取文件目录
                        File file1 = new File(uploadRoot + zipDirectory);
                        // 判断文件是否存在
                        if (file1.exists()) {
                            // 存在则删除目录
                            fileUtils.deleteFoldersAndFiles(file1);
                        }
                    }
                }
            }
        });


    }

    @Override
    public List<MeetingDatum> findMeetingDatumListByParams(Map<String, Object> params) {
        return meetingDatumMapper.findMeetingDatumListByParams(new Page<>(1, -1), params);
    }

    @Override
    public List<MeetingDatum> findMeetingDatumListByMeetingDatumDTO(MeetingDatumDTO meetingDatumDTO) {
        List<MeetingDatum> meetingDatumList = meetingDatumMapper.findMeetingDatumListByMeetingDatumDTO(meetingDatumDTO);
        // 过滤出datum不为空的数据
        meetingDatumList = meetingDatumList.stream().filter(meetingDatum -> meetingDatum.getDatum() != null).collect(Collectors.toList());
        // 获取资料后缀名
        Set<String> fileFormatIds = meetingDatumList.stream().map(MeetingDatum::getDatum).map(Datum::getFileFormatId).collect(Collectors.toSet());
        // 查询后缀图标
        Map<String, FileFormat> fileFormats = fileFormatService.getMapByIds(fileFormatIds);
        // 获取资料创建
        Set<String> creatorIds = meetingDatumList.stream().map(MeetingDatum::getDatum).map(BaseEntity::getCreator).collect(Collectors.toSet());
        Map<String, User> userMap = userService.getMapByIds(creatorIds);
        // 组装数据
        meetingDatumList.forEach(meetingDatum -> {
            meetingDatum.getDatum().setFileFormatInfo(fileFormats.get(meetingDatum.getDatum().getFileFormatId()));
            meetingDatum.getDatum().setCreateUser(userMap.get(meetingDatum.getDatum().getCreator()));
        });

        return meetingDatumList;
    }

    @Override
    public void copyMeetingDatumInfo(String tempMeetingId, String newMeetingId, String tempMeetingTopicId, String newMeetingTopicId) {

        Date currDate = new Date();

        //获取会议信息
        Meeting meeting = meetingService.getById(newMeetingId);

        if (meeting == null) {
            return;
        }

        //获取议题信息
        MeetingTopic meetingTopic = meetingTopicService.getById(newMeetingTopicId);

        if (meetingTopic == null) {
            return;
        }

        //复制资料目录
        List<MeetingDatumCatalogue> catalogueList = meetingDatumCatalogueService.lambdaQuery().eq(MeetingDatumCatalogue::getTopicId, tempMeetingTopicId).list();
        for (MeetingDatumCatalogue catalogue : catalogueList) {
            //记录原id
            catalogue.setOldId(catalogue.getPkid());
            catalogue.setPkid(null);
            catalogue.setMeetingId(newMeetingId);
            catalogue.setTopicId(newMeetingTopicId);
            catalogue.emptyCreateInfo();
        }
        //复制资料目录
        meetingDatumCatalogueService.saveBatch(catalogueList);
        //资料目录旧id与新id的映射
        Map<String, String> catalogueNewIdMap = new HashMap<>();
        for (MeetingDatumCatalogue catalogue : catalogueList) {
            String oldId = catalogue.getOldId();
            String newId = catalogue.getPkid();
            catalogueNewIdMap.put(oldId, newId);
        }
        //将上级目录id等信息修改为新的数据
        for (MeetingDatumCatalogue catalogue : catalogueList) {
            if (!MeetingDatumCatalogue.LEVEL_PARENT_ID.equals(catalogue.getParentId())) {
                catalogue.setParentId(catalogueNewIdMap.get(catalogue.getParentId()));
                final String[] path = {catalogue.getPath()};
                if (StrUtil.isNotBlank(path[0])) {
                    catalogueNewIdMap.forEach((k, v) -> path[0] = path[0].replaceAll(k, v));
                    catalogue.setPath(path[0]);
                }
                //更新资料目录信息
                meetingDatumCatalogueService.updateById(catalogue);
            }
        }

        List<MeetingDatum> meetingDatumList;
        //获取原会议资料
        if (tempMeetingTopicId != null) {
            meetingDatumList = meetingDatumService.list(new LambdaQueryWrapperX<MeetingDatum>()
                    .eq(MeetingDatum::getTopicId, tempMeetingTopicId));
        } else {
            // 获取原会议下的所有资料
            meetingDatumList = meetingDatumMapper.findMeetingDatumListByMeetingId(tempMeetingId);
        }

        for (MeetingDatum oldMeetingDatum : meetingDatumList) {

            //复制文件时不复制个人新文件
            if (BaseEntity.validPrimaryKey(oldMeetingDatum.getUpdateSourceId())) {
                continue;
            }

            //获取原资料库信息
            Datum oldDatum = datumService.getById(oldMeetingDatum.getDatumId());

            //获取原资料页信息
//            List<MeetingDatumPage> oldMeetingDatumPages = meetingDatumPageService.queryListByWhere(new MeetingDatumPage() {{
//                setMeetingDatumId(oldMeetingDatum.getPkid());
//            }});
            List<MeetingDatumPage> oldMeetingDatumPages = meetingDatumPageService.list(new LambdaQueryWrapperX<MeetingDatumPage>()
                    .eq(MeetingDatumPage::getMeetingDatumId, oldMeetingDatum.getPkid()));

            //获取原资料权限信息
//            List<MeetingDatumUserAccessLimit> oldUserAccesstLimits = meetingDatumUserAccesstLimitService.queryListByWhere(new MeetingDatumUserAccessLimit() {{
//                setMeetingDatumId(oldMeetingDatum.getPkid());
//            }});
            List<MeetingDatumUserAccessLimit> oldUserAccesstLimits = meetingDatumUserAccesstLimitService.list(new LambdaQueryWrapperX<MeetingDatumUserAccessLimit>()
                    .eq(MeetingDatumUserAccessLimit::getMeetingDatumId, oldMeetingDatum.getPkid()));


            //创建新资料库信息
            Datum newDatum = new Datum();

            //如果资料库信息不为空则复制资料库信息
            if (oldDatum != null) {


                String oldInitPath = oldDatum.getInitPath();
                String oldRealPath = oldDatum.getRealPath();
                String oldZipPath = oldDatum.getZipPath();

                String newInitPath = null;
                String newRealPath = null;
                String newZipPath = null;

                if (StringUtils.isNotEmpty(oldInitPath)) {

                    String[] split = oldInitPath.split("/");
                    split[split.length - 3] = newMeetingId;
                    newInitPath = ArrayUtil.join(split, "/");

                }

                if (StringUtils.isNotEmpty(oldZipPath)) {

                    String[] split = oldZipPath.split("/");
                    split[split.length - 3] = newMeetingId;
                    newZipPath = ArrayUtil.join(split, "/");
                }

                if (StringUtils.isNotEmpty(oldRealPath)) {

                    String[] split = oldRealPath.split("/");
                    split[split.length - 3] = newMeetingId;
                    newRealPath = ArrayUtil.join(split, "/");
                }


                BeanUtils.copyProperties(oldDatum, newDatum);

                newDatum.setPkid(null);
                newDatum.setInitPath(newInitPath);
                newDatum.setRealPath(newRealPath);
                newDatum.setZipPath(newZipPath);
                newDatum.setCreateTime(currDate);
                newDatum.setExternalKey(UUIDUtils.getUUID());
            }

            //保存资料信息
            datumService.save(newDatum);

            //创建新会议资料
            MeetingDatum newMeetingDatum = new MeetingDatum();

            //创建新资料页信息
            List<MeetingDatumPage> newMeetingDatumPages = new ArrayList<>();
            //获取原资料权限信息
            List<MeetingDatumUserAccessLimit> newUserAccesstLimits = new ArrayList<>();

            //复制属性信息
            BeanUtils.copyProperties(oldMeetingDatum, newMeetingDatum);

            newMeetingDatum.setPkid(null);
            newMeetingDatum.setMeetingId(meeting.getPkid());
            newMeetingDatum.setTopicId(meetingTopic.getPkid());
            newMeetingDatum.setDatumId(newDatum.getPkid());
            newMeetingDatum.setNo(UUIDUtils.getUUID());
            newMeetingDatum.setCatalogueId(catalogueNewIdMap.getOrDefault(oldMeetingDatum.getCatalogueId(), MeetingDatumCatalogue.LEVEL_PARENT_ID));

            //保存会议资料信息
            meetingDatumMapper.insert(newMeetingDatum);


            //如果资料页信息不为空则复制资料库页
            if (CollUtil.isNotEmpty(oldMeetingDatumPages)) {

                Iterator<MeetingDatumPage> oldDatumPageIterator = oldMeetingDatumPages.iterator();

                while (oldDatumPageIterator.hasNext()) {

                    MeetingDatumPage next = oldDatumPageIterator.next();

                    String oldInitImgPath = next.getInitImgPath();
                    String oldThumbnail = next.getThumbnail();

                    String newInitImgPath = null;
                    String newThumbnail = null;

                    if (StringUtils.isNotEmpty(oldInitImgPath)) {

                        String[] split = oldInitImgPath.split("/");
                        split[3] = newMeetingId;
                        newInitImgPath = ArrayUtil.join(split, "/");

                    }

                    if (StringUtils.isNotEmpty(oldThumbnail)) {

                        String[] split = oldThumbnail.split("/");
                        split[3] = newMeetingId;
                        newThumbnail = ArrayUtil.join(split, "/");
                    }

                    MeetingDatumPage newMeetingDatumPage = new MeetingDatumPage();

                    BeanUtils.copyProperties(next, newMeetingDatumPage);

                    newMeetingDatumPage.setPkid(null);
                    newMeetingDatumPage.setMeetingDatumId(newMeetingDatum.getPkid());
                    newMeetingDatumPage.setImgPath(newInitImgPath);
                    newMeetingDatumPage.setInitImgPath(newInitImgPath);
                    newMeetingDatumPage.setThumbnail(newThumbnail);
                    newMeetingDatumPages.add(newMeetingDatumPage);
                }
            }

            if (CollUtil.isNotEmpty(oldUserAccesstLimits)) {

                Iterator<MeetingDatumUserAccessLimit> oldDatumUserAccesstLimitIterator = oldUserAccesstLimits.iterator();

                while (oldDatumUserAccesstLimitIterator.hasNext()) {

                    MeetingDatumUserAccessLimit oldMeetingDatumUserAccessLimit = oldDatumUserAccesstLimitIterator.next();

                    MeetingDatumUserAccessLimit newMeetingDatumUserAccessLimit = new MeetingDatumUserAccessLimit();

                    BeanUtils.copyProperties(oldMeetingDatumUserAccessLimit, newMeetingDatumUserAccessLimit);

                    newMeetingDatumUserAccessLimit.setPkid(null);
                    newMeetingDatumUserAccessLimit.setMeetingDatumId(newMeetingDatum.getPkid());
                    newUserAccesstLimits.add(newMeetingDatumUserAccessLimit);
                }
            }


            //保存资料访问权限信息
            if (!newUserAccesstLimits.isEmpty()) {
                meetingDatumUserAccesstLimitService.saveBatch(newUserAccesstLimits);
            }

            //保存资料页信息
            if (!newMeetingDatumPages.isEmpty()) {
                meetingDatumPageService.saveBatch(newMeetingDatumPages);
            }
        }
    }


    @Override
    public Integer findMeetingDatumMaxSort(String topicId) {
        return meetingDatumMapper.findMeetingDatumMaxSort(topicId);
    }

    @Override
    public Integer findUserMeetingDatumCount(String updateSource, String userID) {
        return meetingDatumMapper.findUserMeetingDatumCount(updateSource, userID);
    }


    @Override
    public void updateSortList(JSONObject params) {
        JSONArray datumArr = params.getJSONArray("datumArr");
        Integer pageNo = params.getInteger("pageNo");
        pageNo = (pageNo - 1) * 50;
        List<MeetingDatum> updateMeetingDatumArrayList = new ArrayList<MeetingDatum>();
        for (int i = 0; i < datumArr.size(); i++) {
            MeetingDatum meetingDatum = new MeetingDatum();
            pageNo = pageNo + 1;
            JSONObject job = datumArr.getJSONObject(i);
            String pkid = job.getString("pkid");
            meetingDatum.setPkid(pkid);
            meetingDatum.setSort(pageNo);
            updateMeetingDatumArrayList.add(meetingDatum);
        }
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("list", updateMeetingDatumArrayList);
        meetingDatumMapper.updateSortList(param);
    }


    @Override
    public synchronized void updateSlicingCallback(Boolean isSuccessCompression, MeetingDatum meetingDatum, Integer code, String msg, List<MeetingDatumPage> meetingDatumPages) {

        String meetingDatumId = meetingDatum.getPkid();
        //切图成功
        if (code == 0) {
            meetingDatum.setProcessStatus(FileProcessStatusEnum.already.getValue());
            //更新会议资料信息
            super.updateById(meetingDatum);

            //获取当前文件和源文件页信息
            List<MeetingDatumPage> datumPageList = meetingDatumPageService.list(new LambdaQueryWrapperX<MeetingDatumPage>().in(MeetingDatumPage::getMeetingDatumId, Arrays.asList(meetingDatumId, meetingDatum.getUpdateSourceId())));
            //当前文件和源文件页id到文件页映射
            Map<String, MeetingDatumPage> oldPageIdToPageMap = datumPageList.parallelStream().collect(Collectors.toMap(MeetingDatumPage::getPkid, e -> e, (e1, e2) -> e1));

            //清空原切图信息防止数据重复
            meetingDatumPageService.remove(new LambdaQueryWrapperX<MeetingDatumPage>().eq(MeetingDatumPage::getMeetingDatumId, meetingDatumId));
            //插入新的切图页
            meetingDatumPageService.saveBatch(meetingDatumPages);
            //新页码到文件页映射
            Map<Integer, MeetingDatumPage> newPageNumToPageMap = meetingDatumPages.parallelStream().collect(Collectors.toMap(MeetingDatumPage::getPageNum, e -> e, (e1, e2) -> e1));

            //获取源会议资料下当前用户的批注信息
            List<DatumCommentData> currentDatumCommentDataList = datumCommentDataService.list(new LambdaQueryWrapperX<DatumCommentData>().eq(DatumCommentData::getMeetingDatumId, meetingDatum.getPkid()));
            Set<String> currentDatumCommentDataIds = currentDatumCommentDataList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toSet());

            Set<Integer> currentDatumCommentDataPageNums = currentDatumCommentDataList.stream().map(DatumCommentData::getPageNum).collect(Collectors.toSet());
            //如果当前文件是产生的个人新文件，还需要复制源文件下当前用户的批注信息
            List<DatumCommentData> sourceDatumCommentDataList = new ArrayList<>();

            if (BaseEntity.validPrimaryKey(meetingDatum.getUpdateSourceId()) && DatumAccessLimitEnum.NEW_FILE.getValue().equals(meetingDatum.getAccessLimit())) {
                DatumCommentData datumCommentDataParam = new DatumCommentData();
                datumCommentDataParam.setMeetingDatumId(meetingDatum.getPkid());
                datumCommentDataParam.setMeetingDatumId(meetingDatum.getUpdateSourceId());
                //新文件是谁的就获取谁的批注数据
                datumCommentDataParam.setCreator(meetingDatum.getCreator());
                sourceDatumCommentDataList = datumCommentDataService.findListByMeetingDatumIdAndUserId(meetingDatum.getUpdateSourceId(), meetingDatum.getCreator());
                //如果如果新文件和旧文件都有批注，则剔除修文件的批注，防止复制把新旧文件的同一页批注复制
                sourceDatumCommentDataList.removeIf(e -> currentDatumCommentDataPageNums.contains(e.getPageNum()));
            }

            //合并当前资料的批注和当前用户对源文件的批注
            List<DatumCommentData> allMeetingDatumCommentDataList = new ArrayList<>();
            allMeetingDatumCommentDataList.addAll(currentDatumCommentDataList);
            allMeetingDatumCommentDataList.addAll(sourceDatumCommentDataList);


            //设置每条批注数据对应的切图页码
            allMeetingDatumCommentDataList.forEach(e -> e.setPageNum(Optional.ofNullable(oldPageIdToPageMap.get(e.getDatumPageId())).map(MeetingDatumPage::getPageNum).orElse(-1)));
            //每文件每页批注数据对应的文件页改为新的文件页id，并置空主键重新批量保存
            List<DatumCommentData> newDatumCommentDataList = allMeetingDatumCommentDataList.parallelStream().filter(e -> e.getPageNum() != null).filter(e -> newPageNumToPageMap.get(e.getPageNum()) != null).peek(e -> {
                e.setPkid(null);
                e.setDatumPageId(newPageNumToPageMap.get(e.getPageNum()).getPkid());
                e.setMeetingDatumId(meetingDatum.getPkid());
            }).collect(Collectors.toList());

            //删除所有用户之前对当前文件的批注
            //不会删除当前用户对源文件的批注
            datumCommentDataService.removeByIds(currentDatumCommentDataIds);
            //新增用户对新文件的批注
            datumCommentDataService.saveBatch(newDatumCommentDataList);

            // 更改PPT文件是否压缩的状态
            MeetingDatum meetingDatum1 = meetingDatumMapper.selectById(meetingDatumId);
            // 查询资料数据
            Datum datum1 = datumMapper.selectById(meetingDatum1.getDatumId());
            // 放入PPT压缩状态
            datum1.setIsSuccessCompression(isSuccessCompression);
            // 更改资料信息
            datumMapper.updateById(datum1);


        } else if (code == 2) {//文件破损
            meetingDatumMapper.updateCropStatusByMeetingDatumId(meetingDatumId, FileProcessStatusEnum.filedistroy.getValue());
        } else if (code == 3) {
            meetingDatumMapper.updateCropStatusByMeetingDatumId(meetingDatumId, FileProcessStatusEnum.password_error.getValue());
        } else if (code == 4) {
            meetingDatum.setHasPassword(true);
            meetingDatum.setProcessStatus(FileProcessStatusEnum.password.getValue());
            meetingDatumMapper.updateById(meetingDatum);
        } else {//切图失败
            //更新切图状态
            meetingDatumMapper.updateCropStatusByMeetingDatumId(meetingDatumId, FileProcessStatusEnum.failure.getValue());
        }

    }


    @Override
    public void updateMeetingDatum(Integer cropStatus, String meetingDatumId) {

        if (meetingDatumId == null) {
            return;
        }

        meetingDatumMapper.updateCropStatusByMeetingDatumId(meetingDatumId, cropStatus);

    }


    @Override
    public List<MeetingDatum> saveMeetingDatumList(DatumSaveControlInfoDTO datumSaveControlInfo, List<DatumUploadFileDTO> uploadFileInfoList, String currUserId) {
        String meetingId = datumSaveControlInfo.getMeetingId();
        String meetingTopicId = datumSaveControlInfo.getMeetingTopicId();
        String catalogueId = Optional.ofNullable(datumSaveControlInfo.getCatalogueId()).orElse(MeetingDatumCatalogue.LEVEL_PARENT_ID);
        String meetingDatumId = datumSaveControlInfo.getMeetingDatumId();
        String datumId = datumSaveControlInfo.getDatumId();
        String datumMemo = datumSaveControlInfo.getDatumMemo();
        Boolean isEditRemoveFile = Optional.ofNullable(datumSaveControlInfo.getIsEditRemoveFile()).orElse(false);
        Set<String> viewUserIds = Optional.ofNullable(datumSaveControlInfo.getViewUserIds()).filter(StrUtil::isNotBlank).map(e -> Stream.of(e.split(",")).collect(Collectors.toSet())).orElseGet(HashSet::new);
        Set<String> modifyUserIds = Optional.ofNullable(datumSaveControlInfo.getModifyUserIds()).filter(StrUtil::isNotBlank).map(e -> Stream.of(e.split(",")).collect(Collectors.toSet())).orElseGet(HashSet::new);
        String updateSourceId = datumSaveControlInfo.getUpdateSourceId();
        Integer accessLimit = Optional.ofNullable(datumSaveControlInfo.getAccessLimit()).orElse(DatumAccessLimitEnum.All_USER.getValue());
        Integer encryptLevel = datumSaveControlInfo.getEncryptLevel();
        Boolean hasRedHeaderFile = Optional.ofNullable(datumSaveControlInfo.getHasRedHeaderFile()).orElse(false);
        Boolean clientNotDownLoad = Optional.ofNullable(datumSaveControlInfo.getClientNotDownLoad()).orElse(false);

        Meeting meeting = meetingService.getById(meetingId);
        MeetingTopic meetingTopic = meetingTopicService.getById(meetingTopicId);
        Integer meetingEncryptLevel = meeting.getEncryptLevel();

        Map<DatumAllowOpt, Set<String>> datumAllowOptSetMap = new HashMap<>();
        datumAllowOptSetMap.put(DatumAllowOpt.view, viewUserIds);
        datumAllowOptSetMap.put(DatumAllowOpt.modify, modifyUserIds);

        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();

        //获取会议级别配置
        List<SystemParamConfig.MeetingLevelOptionConfig> levelConfigOptinosList = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.MEETING_LEVEL_CONFIG), SystemParamConfig.MeetingLevelConfig.class).getLevelConfigOptinosList();
        Map<Integer, String> meetingLevelMap = levelConfigOptinosList.stream().collect(Collectors.toMap(SystemParamConfig.MeetingLevelOptionConfig::getOptionValue, SystemParamConfig.MeetingLevelOptionConfig::getOptionName));
        Boolean isEncryptMeeting = levelConfigOptinosList.stream().filter(e -> e.getOptionValue().equals(meetingEncryptLevel)).map(SystemParamConfig.MeetingLevelOptionConfig::getSecret).findFirst().orElse(Boolean.FALSE);
        SystemParamConfig.MeetingLevelOptionConfig minimumMeetingLevelOption = levelConfigOptinosList.stream().sorted((e1, e2) -> e2.getOptionValue().compareTo(e1.getOptionValue())).findFirst().orElse(null);
        //当前时间
        Date currDate = new Date();

        //保存会议资料信息
        List<MeetingDatum> meetingDatumList = new ArrayList<>();

        //先获取修改前的数据
        MeetingDatum existMeetingDatum = null;
        List<MeetingDatumUserAccessLimit> existMeetingDatumUserAccessLimitList = null;


        //如果文件列表为空则表示文件本身没有被修改
        if (uploadFileInfoList == null || uploadFileInfoList.isEmpty()) {

            existMeetingDatum = this.getById(meetingDatumId);

            if (existMeetingDatum != null) {

                existMeetingDatumUserAccessLimitList = meetingDatumUserAccesstLimitService.lambdaQuery().eq(MeetingDatumUserAccessLimit::getMeetingDatumId, existMeetingDatum.getPkid()).list();

                //获取访问限制的值
                existMeetingDatum.setAccessLimit(accessLimit);

                //获取资料库信息
                Datum datum = datumService.getById(existMeetingDatum.getDatumId());

                if (datum != null) {
                    datum.setMemo(datumMemo);
                    //更新资料说明
                    datumService.updateById(datum);
                }

                existMeetingDatum.setMeetingId(meetingId);
                existMeetingDatum.setTopicId(meetingTopicId);
                existMeetingDatum.setEncryptLevel(encryptLevel);
                // 是否是红头文件
                existMeetingDatum.setHasRedHeaderFile(hasRedHeaderFile);
                // 是否禁止客户端下载文件
                existMeetingDatum.setClientNotDownLoad(clientNotDownLoad);
                this.updateById(existMeetingDatum);

                //更新资料访问权限
                meetingDatumUserAccesstLimitService.saveMeetingDatumUserAccessLimit(existMeetingDatum, datumAllowOptSetMap);

                existMeetingDatum.setDatum(datum);
                meetingDatumList.add(existMeetingDatum);
            }

        }
        //添加资料
        else {

            //将数据及文件删除，重新生成一份会议资料
            if (isEditRemoveFile && BaseEntity.validPrimaryKey(meetingDatumId)) {
                this.deleteByIds(Collections.singleton(meetingDatumId));
            }
            //获取会议文件加密配置
            MeetingParamConfig.DatumEncryptConfig datumEncryptConfig = JSONObject.parseObject(paramConfigBusinessService.findValueOrEnumDefault(meetingId, MeetingParamConfig.DATUM_ENCRYPT_CONFIG), MeetingParamConfig.DatumEncryptConfig.class);

            //获取文件格式信息
            List<String> fileFormatIds = uploadFileInfoList.stream().map(DatumUploadFileDTO::getFileFormatId).collect(Collectors.toList());
            Map<String, FileFormat> fileFormatMap = fileFormatService.getMapByIds(fileFormatIds);

            if (systemLevelSwitch) {
                //设置并检查资料密级是否大于会议密级
                for (DatumUploadFileDTO fileInfo : uploadFileInfoList) {
                    //会议必须先开启密级
                    if (meetingEncryptLevel == null) {
                        continue;
                    }
                    //如果没有指定资料密级则从资料名称中解析
                    if (fileInfo.getEncryptLevel() == null) {
                        for (Integer level : meetingLevelMap.keySet()) {
                            if (fileInfo.getSourceName().contains(meetingLevelMap.get(level))) {
                                fileInfo.setEncryptLevel(level);
                                continue;
                            }
                        }
                    }

                    if (fileInfo.getEncryptLevel() != null && fileInfo.getEncryptLevel() < meetingEncryptLevel) {
                        //验证失败删除上传的资料
                        uploadFileInfoList.forEach(e -> FileUtil.del(uploadRoot + e.getPath()));
                        throw new OtherException("上传的资料级别不能大于会议级别");
                    }
                }
            }


            for (DatumUploadFileDTO fileInfo : uploadFileInfoList) {
                //若未指定级别，则默认最小级别
                if (isEncryptMeeting && fileInfo.getEncryptLevel() == null && encryptLevel == null) {
                    fileInfo.setEncryptLevel(minimumMeetingLevelOption.getOptionValue());
                }

                List<String> catalogues = fileInfo.getCatalogues();
                List<MeetingDatumCatalogue> meetingDatumCatalogues = new ArrayList<>();
                //如果目录id不存在，则根据目录路径创建目录
                if (CollUtil.isNotEmpty(catalogues)) {
                    meetingDatumCatalogues = meetingDatumCatalogueService.saveMeetingDatumCatalogueByPaths(meetingId, meetingTopicId, catalogueId, catalogues);
                }
                //会议资料id
                String meetingDatumCatalogueId = Optional.ofNullable(CollUtil.getLast(meetingDatumCatalogues)).map(BaseEntity::getPkid).orElse(catalogueId);

                String suffix = fileInfo.getSuffix();
                FileFormat fileFormat = fileFormatMap.get(fileInfo.getFileFormatId());

                //判断该文件是否需要切图
                boolean isSlicing = !FileProcessMethodEnum.NOT_PROCESS.getValue().equals(fileFormat.getProcessMethod());


                Datum datum = new Datum();

                //使用指定的名称作为资料名
                String fileName = null;
                if (StrUtil.isNotBlank(datumSaveControlInfo.getDatumTitle())) {
                    fileName = datumSaveControlInfo.getDatumTitle();
                }
                //使用文件本身的的名称作为资料名
                else {
                    fileName = fileInfo.getSourceName().replace("." + suffix, "");

                    String fileNameSimilar = fileName + "(";

                    List<Datum> datumList = meetingDatumMapper.findMeetingDatumByFileNameAndTopicId(meetingTopicId, fileName + "." + suffix, fileNameSimilar, suffix);

                    if (datumList.size() == 0) {
                        fileName = fileName + "." + suffix;
                    } else {
                        //获得最后一个相同名称的文件名
                        String fileNameSim = datumList.get(datumList.size() - 1).getTitle();
                        //截去文件名称
                        fileNameSim = fileNameSim.substring(fileNameSim.indexOf(fileName) + fileName.length());
                        //截去文件格式名称
                        fileNameSim = fileNameSim.replace("." + suffix, "");
                        if (StringUtils.isEmpty(fileNameSim) || "".equals(fileNameSim)) {
                            fileName = fileName + "(" + datumList.size() + ")." + suffix;
                        } else {
                            fileNameSim = fileNameSim.replace("(", "");
                            fileNameSim = fileNameSim.replace(")", "");
                            fileName = fileName + "(" + (Integer.valueOf(fileNameSim) + 1) + ")." + suffix;
                        }
                    }
                }


                datum.setTitle(fileName);
                datum.setUploadFileName(fileInfo.getUploadName());
                datum.setStatus(DatumStatus.normal.getValue());
                datum.setInitPath(fileInfo.getPath());
                datum.setRealPath(fileInfo.getPath());
                datum.setFileFormatId(fileInfo.getFileFormatId());
                datum.setFileSize(fileInfo.getSize());
                datum.setFileExt(suffix);
                datum.setMemo(datumMemo);
                datum.setUsages(DatumUsage.common.getValue());
                datum.setCreator(currUserId);
                datum.setCreateTime(currDate);
                datum.setExternalKey(Optional.ofNullable(fileInfo.getFileGuid()).orElse(UUIDUtils.getUUID()));

                //更新资料文件信息
                if (BaseEntity.validPrimaryKey(datumId)) {
                    datum.setPkid(datumId);
                    datumService.updateById(datum);
                }
                //新增资料文件信息
                else {
                    datumService.save(datum);
                }

                MeetingDatum meetingDatum = new MeetingDatum();
                meetingDatum.setNo(Optional.ofNullable(fileInfo.getFileGuid()).orElse(UUIDUtils.getUUID()));
                meetingDatum.setMeetingId(meetingId);
                meetingDatum.setTopicId(meetingTopicId);
                meetingDatum.setCatalogueId(Optional.ofNullable(meetingDatumCatalogueId).orElse(MeetingDatumCatalogue.LEVEL_PARENT_ID));
                meetingDatum.setAccessLimit(accessLimit);
                meetingDatum.setHasPassword(false);
                meetingDatum.setProcessStatus(isSlicing ? FileProcessStatusEnum.croping.getValue() : FileProcessStatusEnum.decline.getValue());
                //将此时的文件处理方式保存到数据库
                meetingDatum.setProcessMethod(fileFormat.getProcessMethod());
                meetingDatum.setProcessResult(0);
                meetingDatum.setSourceViewMethod(fileFormat.getSourceViewMethod());
                meetingDatum.setPageTurnMethod(fileFormat.getPageTurnMethod());
                meetingDatum.setDemonstrateMode(fileFormat.getDemonstrateMode());

                meetingDatum.setDatumId(datum.getPkid());
                //如果未识别到文件级别则按照表单中的密级决定文件级别
                meetingDatum.setEncryptLevel(Optional.ofNullable(fileInfo.getEncryptLevel()).orElse(encryptLevel));
                //是否是红头文件
                meetingDatum.setHasRedHeaderFile(hasRedHeaderFile);
                meetingDatum.setClientNotDownLoad(clientNotDownLoad);

                //修改源文件，复制源会议资料的部分信息
                if (BaseEntity.validPrimaryKey(updateSourceId)) {
                    MeetingDatum updateSourceMeetingDatum = super.getById(updateSourceId);
                    if (updateSourceMeetingDatum == null) {
                        throw new OtherException(MessageFormat.format("修改源文件时，未获取到源文件会议资料信息，源文件会议资料id={0}", updateSourceId));
                    }

                    meetingDatum.setNo(UUIDUtils.getUUID());
                    meetingDatum.setUpdateSourceId(updateSourceMeetingDatum.getPkid());
                    meetingDatum.setSort(updateSourceMeetingDatum.getSort());
                    meetingDatum.setDatumId(datum.getPkid());
                    meetingDatum.setCreator(currUserId);
                    meetingDatum.setCreateTime(currDate);

                    //源文件有关文件格式的信息
                    meetingDatum.setProcessMethod(updateSourceMeetingDatum.getProcessMethod());
                    meetingDatum.setSourceViewMethod(updateSourceMeetingDatum.getSourceViewMethod());
                    meetingDatum.setPageTurnMethod(updateSourceMeetingDatum.getPageTurnMethod());
                    meetingDatum.setDemonstrateMode(updateSourceMeetingDatum.getDemonstrateMode());
                }

                //定义文件加密方法
                Consumer<String> encryptMeetingDatum = (id) -> {
                    try {
                        if (datumEncryptConfig != null && datumEncryptConfig.isEnable()) {
                            File file = new File(uploadRoot + datum.getInitPath());
                            if (!file.exists()) {
                                if (minioEnabled) {
                                    fileUtils.downMinioFile(file.getAbsolutePath());
                                }
                            }
                            SM4Utils.encryptFile(SM4Utils.encryptMeetingDatumKey(id).getBytes(), file, datumEncryptConfig);
                            //加密后上传到minion中覆盖掉原来不加密的文件
                            if (minioEnabled) {
                                try (FileInputStream fis = new FileInputStream(file)) {
                                    fileUtils.saveFile(fis, file.getAbsolutePath());
                                }
                            }

                        }
                    } catch (Exception e) {
                        //将文件删除, 因为可能文件已经出错
                        FileUtil.del(uploadRoot + datum.getInitPath());
                        throw new FileEncryptDecryptException("文件加解密失败", e);
                    }
                };


                //更新会议资料信息
                if (!isEditRemoveFile && BaseEntity.validPrimaryKey(meetingDatumId)) {
                    meetingDatum.setPkid(meetingDatumId);
                    //入库前先将文件加密
                    encryptMeetingDatum.accept(meetingDatumId);
                    super.updateById(meetingDatum);
                    this.sendDatumModifyWebSocket(meetingDatum);
                } else {
                    //手动生成会议资料id
                    meetingDatum.setSelfPrimaryKey();
                    Integer meetingDatumMaxSort = this.findMeetingDatumMaxSort(meetingTopicId);
                    meetingDatum.setSort(meetingDatumMaxSort);
                    //入库前先将文件加密
                    encryptMeetingDatum.accept(meetingDatum.getPkid());
                    super.save(meetingDatum);
                    this.sendDatumAddWebSocket(meetingDatum);
                }

                //更新资料访问权限
                meetingDatumUserAccesstLimitService.saveMeetingDatumUserAccessLimit(meetingDatum, datumAllowOptSetMap);

                meetingDatum.setDatum(datum);
                meetingDatumList.add(meetingDatum);

                Boolean isRetainCommentData = Optional.ofNullable(datumSaveControlInfo.getIsRetainCommentData()).orElse(false);
                if (!isRetainCommentData) {
                    datumCommentDataService.remove(new LambdaQueryWrapperX<DatumCommentData>().eq(DatumCommentData::getMeetingDatumId, meetingDatum.getPkid()));
                }

                Boolean isRetainDatumPageData = Optional.ofNullable(datumSaveControlInfo.getIsRetainDatumPageData()).orElse(false);
                if (!isRetainDatumPageData) {
                    meetingDatumPageService.remove(new LambdaQueryWrapperX<MeetingDatumPage>().eq(MeetingDatumPage::getMeetingDatumId, meetingDatum.getPkid()));
                }
            }

        }


        //上传文件相关日志
        try {

            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            User contextUser = SystemContextHelper.getContextUser();
            StringBuilder datumNames = new StringBuilder();
            if (CollUtil.isNotEmpty(uploadFileInfoList)) {
                for (DatumUploadFileDTO uploadFileInfo : uploadFileInfoList) {
                    datumNames.append(uploadFileInfo.getSourceName()).append(",");
                }
            } else {
                Datum datum = datumService.getById(datumId);
                datumNames.append(datum.getTitle()).append(",");
            }

            if (StrUtil.isNotEmpty(datumId)) {

                StringBuilder stringBuilder = new StringBuilder();

                stringBuilder.append("会议名称：" + meeting.getMeetingName() +
                        "(" + meetingLevelMap.get(meeting.getEncryptLevel()) + ");" +
                        "议题名称：" + meetingTopic.getTitle()
                        + ";资料名称：" + datumNames.deleteCharAt(datumNames.length() - 1));

                if (existMeetingDatum.getEncryptLevel() != encryptLevel) {
                    stringBuilder.append(";资料密级：" + meetingLevelMap.get(existMeetingDatum.getEncryptLevel()) + "修改为" + meetingLevelMap.get(encryptLevel));
                }

                if (!datumMemo.equals("")) {
                    stringBuilder.append("文件介绍：" + (StrUtil.isNotBlank(existMeetingDatum.getDatum().getMemo()) ? existMeetingDatum.getDatum().getMemo() : "无")
                            + "修改为" + (!datumMemo.equals("") ? datumMemo : "无"));
                }


                Set<String> oldModifyUserIds = existMeetingDatumUserAccessLimitList.stream().filter(e -> DatumAllowOpt.contain(e.getAllowOperate(), DatumAllowOpt.modify)).map(MeetingDatumUserAccessLimit::getUserId).collect(Collectors.toSet());
                Set<String> oldViewUserIds = existMeetingDatumUserAccessLimitList.stream().filter(e -> DatumAllowOpt.contain(e.getAllowOperate(), DatumAllowOpt.view)).map(MeetingDatumUserAccessLimit::getUserId).collect(Collectors.toSet());
                Map<String, User> accesslimitUserMap = userService.getMapByIds(CollUtil.union(modifyUserIds, viewUserIds, oldModifyUserIds, oldViewUserIds).stream().collect(Collectors.toSet()));
                Collection<String> addViewUserIds = CollUtil.subtract(viewUserIds, oldViewUserIds);
                Collection<String> removeViewUserIds = CollUtil.subtract(oldViewUserIds, viewUserIds);
                Collection<String> addModifyUserIds = CollUtil.subtract(modifyUserIds, oldModifyUserIds);
                Collection<String> removeModifyUserIds = CollUtil.subtract(oldModifyUserIds, modifyUserIds);

                if (CollUtil.isNotEmpty(addViewUserIds)) {
                    stringBuilder.append("新增可查看用户：" + addViewUserIds.stream().map(accesslimitUserMap::get).map(User::getNickname).collect(Collectors.joining(",")));
                }
                if (CollUtil.isNotEmpty(removeViewUserIds)) {
                    stringBuilder.append("删除可查看用户：" + removeViewUserIds.stream().map(accesslimitUserMap::get).map(User::getNickname).collect(Collectors.joining(",")));
                }
                if (CollUtil.isNotEmpty(addModifyUserIds)) {
                    stringBuilder.append("新增可修改用户：" + addModifyUserIds.stream().map(accesslimitUserMap::get).map(User::getNickname).collect(Collectors.joining(",")));
                }
                if (CollUtil.isNotEmpty(removeModifyUserIds)) {
                    stringBuilder.append("删除可修改用户：" + removeModifyUserIds.stream().map(accesslimitUserMap::get).map(User::getNickname).collect(Collectors.joining(",")));
                }

                logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.MEETING_MANAGE.getPermission(), "修改资料",
                        stringBuilder.toString());

            } else {
                logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.add, LogLevel.info.getValue(), MenuEnum.MEETING_MANAGE.getPermission(), "上传会议资料",
                        "会议名称：", meetingService.getById(meetingId).getMeetingName() + "(" + paramConfigSystemService.getMeetingEncryptName(meetingService.getById(meetingId).getEncryptLevel()) + ")",
                        "议题名称：", meetingTopicService.getById(meetingTopicId).getTitle(),
                        "资料信息：", CollUtil.join(meetingDatumList.stream().map(e -> "资料名称：" + e.getDatum().getTitle() + ",资料密级：" + meetingLevelMap.get(e.getEncryptLevel())).collect(Collectors.toList()), "、")
                );
            }
        } catch (Exception e) {
            logger.error("插入资料保存日志失败", e);
        }


        return meetingDatumList;
    }


    @Override
    public MeetingDatum updateSourceFile(MeetingDatum sourceMeetingDatum, String userId, MultipartFile file) {

        Datum sourceDatum = datumService.getById(sourceMeetingDatum.getDatumId());

        //封装文件控制信息
        DatumSaveControlInfoDTO datumSaveControlInfo = new DatumSaveControlInfoDTO();
        datumSaveControlInfo.setMeetingId(sourceMeetingDatum.getMeetingId());
        datumSaveControlInfo.setMeetingTopicId(sourceMeetingDatum.getTopicId());
        datumSaveControlInfo.setIsRetainDatumPageData(true);
        datumSaveControlInfo.setIsRetainCommentData(true);
        datumSaveControlInfo.setCatalogueId(sourceMeetingDatum.getCatalogueId());
        //如果当前修改的文件已经是个人新文件
        String datumSaveMethod = paramConfigBusinessService.findValueOrEnumDefault(sourceMeetingDatum.getMeetingId(), MeetingParamConfig.DATUM_SAVE_METHOD);
        if (DatumSaveWay.ORIGINAL_FILE.getValue().equals(datumSaveMethod) || BaseEntity.validPrimaryKey(sourceMeetingDatum.getUpdateSourceId())) {
            //指定文件名防止添加重复标识
            datumSaveControlInfo.setDatumTitle(sourceDatum.getTitle());
            //修改会议资料
            datumSaveControlInfo.setMeetingDatumId(sourceMeetingDatum.getPkid());
            datumSaveControlInfo.setDatumId(sourceMeetingDatum.getDatumId());
            //只做更新
            datumSaveControlInfo.setIsEditRemoveFile(false);

            //已经是个人新文件
            if (BaseEntity.validPrimaryKey(sourceMeetingDatum.getUpdateSourceId())) {
                datumSaveControlInfo.setAccessLimit(DatumAccessLimitEnum.NEW_FILE.getValue());
            }
        }
        //当前修改的是最初的源文件
        else {

            User user = userService.getById(userId);

            //设置新文件的源文件
            datumSaveControlInfo.setDatumTitle(new StringBuffer(sourceDatum.getTitle()).insert(sourceDatum.getTitle().lastIndexOf("."), "-" + user.getNickname()).toString());
            datumSaveControlInfo.setUpdateSourceId(sourceMeetingDatum.getPkid());
            datumSaveControlInfo.setModifyUserIds(userId);
            datumSaveControlInfo.setViewUserIds(userId);
            datumSaveControlInfo.setAccessLimit(DatumAccessLimitEnum.NEW_FILE.getValue());
            datumSaveControlInfo.setEncryptLevel(sourceMeetingDatum.getEncryptLevel());
        }

        //保存文件并切图
        List<MeetingDatum> meetingDatumList = this.saveMeetingDatumFiles(datumSaveControlInfo, userId, new MultipartFile[]{file});
        MeetingDatum meetingDatum = meetingDatumList.stream().findFirst().orElse(null);


        return meetingDatum;
    }

    @Override
    public List<MeetingDatum> saveMeetingDatumFiles(DatumSaveControlInfoDTO datumSaveControlInfo, String nowUserId, MultipartFile[] files) {

        //上传资料
        List<DatumUploadFileDTO> uploadFileInfoList = datumUploadService.findUploadFileInfoList(files, datumSaveControlInfo.getMeetingId(), uploadRoot, FilePathEnum.cut_img_path.getValue(), checkPwdExtensionList);

        //上传文件并返回文件列表
        List<MeetingDatum> meetingDatumList = meetingDatumService.saveMeetingDatumList(datumSaveControlInfo, uploadFileInfoList, nowUserId);


        return meetingDatumList;
    }

    @Override
    public List<SlicingRequest.SlicingFile> getToSlicingFileInfo(List<MeetingDatum> meetingDatumList) {

        //获取每个资料所属会议的文件加密配置（以防业务变动。绝大多数情况下，这些资料都属于一个会议）
        Map<String, MeetingParamConfig.DatumEncryptConfig> meetingEncryptConfigMap = new HashMap<>();
        List<String> meetingIds = meetingDatumList.stream().map(MeetingDatum::getMeetingId).collect(Collectors.toList());
        List<ParamConfigBusiness> meetingEncryptConfigList = paramConfigBusinessService.findList(meetingIds, MeetingParamConfig.DATUM_ENCRYPT_CONFIG.name());
        for (ParamConfigBusiness paramConfigBusiness : meetingEncryptConfigList) {
            MeetingParamConfig.DatumEncryptConfig datumEncryptConfig = JSONObject.parseObject(paramConfigBusiness.getConfigValue(), MeetingParamConfig.DatumEncryptConfig.class);
            meetingEncryptConfigMap.put(paramConfigBusiness.getBusinessId(), datumEncryptConfig);
        }


        List<FileFormat> fileFormatList = fileFormatService.list();
        Map<String, Integer> fileFormatMap = fileFormatList.stream().collect(Collectors.toMap(FileFormat::getName, FileFormat::getPdfConvertType));
        //避免空指针
        Map<String, Datum> datumMap = datumService.getMapByIds(meetingDatumList.stream().filter(e -> e.getDatum() == null).map(MeetingDatum::getDatumId).collect(Collectors.toSet()));

        List<SlicingRequest.SlicingFile> slicingFileDTOList = new ArrayList<>();

        for (MeetingDatum meetingDatum : meetingDatumList) {

            if (!FileProcessStatusEnum.croping.getValue().equals(meetingDatum.getProcessStatus())) {
                continue;
            }

            String meetingId = meetingDatum.getMeetingId();
            Boolean hasPassword = meetingDatum.getHasPassword();
            Boolean hasRedHeaderFile = meetingDatum.getHasRedHeaderFile();
            Integer processMethod = meetingDatum.getProcessMethod();
            Integer processStatus = meetingDatum.getProcessStatus();
            Datum datum = meetingDatum.getDatum() == null ? datumMap.get(meetingDatum.getDatumId()) : meetingDatum.getDatum();
            if (datum == null) {
                continue;
            }
            //获取会议资料加密配置
            MeetingParamConfig.DatumEncryptConfig datumEncryptConfig = Optional.ofNullable(meetingEncryptConfigMap.get(meetingId)).orElse(MeetingParamConfig.DatumEncryptConfig.defaultConfig);
            //获取文件保存实际名称
            String initPath = datum.getInitPath();
            String[] split = initPath.split("/");
            String uploadFileName = split[split.length - 1];

            //封装装切图信息
            SlicingRequest.SlicingFile slicingFileDTO = new SlicingRequest.SlicingFile();

            slicingFileDTO.setMeetingId(meetingId);
            slicingFileDTO.setMeetingDatumId(meetingDatum.getPkid());
            slicingFileDTO.setFileName(uploadFileName);
            slicingFileDTO.setHasPassword(hasPassword);
            //文件标题
            slicingFileDTO.setTitle(datum.getTitle());
            //文件地址
            slicingFileDTO.setInitPath(datum.getInitPath());
            //是否是红头文件
            slicingFileDTO.setHasRedHeaderFile(hasRedHeaderFile);
            //文件处理方式
            slicingFileDTO.setProcessMethod(processMethod);
            //pdf转换方式
            slicingFileDTO.setPdfConvertType(fileFormatMap.getOrDefault(datum.getFileExt(), PdfConvertTypeEnum.ASPOSE.getType()));
            //文件加密（深克隆加密配置，避免FASTJSON序列号问题）
            slicingFileDTO.setDatumEncryptConfig(ObjectUtil.cloneByStream(datumEncryptConfig));

            slicingFileDTOList.add(slicingFileDTO);
        }

        return slicingFileDTOList;
    }

    @Override
    public CommentImage saveImage(String meetingId, String topicId, String userId, String meetingDatumId, String uploadRoot, String base64) {

        MeetingDatum meetingDatum = super.getById(meetingDatumId);
        if (meetingDatum == null) {
            throw new OtherException("未获取到会议资料信息");
        }
        Datum datum = datumService.getById(meetingDatum.getDatumId());
        if (datum == null) {
            throw new OtherException("未获取到资料信息");
        }

        String realPath = datum.getRealPath();
        int index = realPath.lastIndexOf("/");
        String imgPath = realPath.substring(0, index);
        String fileName = FileUtils.getFileName("png");
        imgPath = imgPath + "/" + userId + "/";
        try {
            File file = new File(uploadRoot + imgPath);
            if (!file.exists()) {
                file.mkdirs();
            }
            imgPath += fileName;
            fileUtils.base64StrToImage(base64, uploadRoot + imgPath);
            if (minioEnabled) {

                fileUtils.saveFile(Files.newInputStream(Paths.get(uploadRoot + imgPath)), uploadRoot + imgPath);
            }
            CommentImage commentImage = new CommentImage();
            String commentImageTitle = datum.getTitle().substring(0, datum.getTitle().lastIndexOf(".")).concat("-").concat(DateUtil.format(new Date(), "yyyyMMddHHmmss")).concat(".png");
            commentImage.setMeetingId(meetingId).setTopicId(meetingDatum.getTopicId())
                    .setUserId(userId).setMeetingDatumId(meetingDatumId)
                    .setName(commentImageTitle).setFilePath(imgPath);
            commentImageService.save(commentImage);
            return commentImage;
        } catch (IOException e) {
            throw new OtherException("图片批注保存失败", e);
        } finally {
            if (minioEnabled) {
                try {
                    File newFile = FileUtil.newFile(uploadRoot + imgPath);
                    if (newFile.isFile() && newFile.exists()) {
                        newFile.delete();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }


    /**
     * 获取需要的切图格式
     *
     * @param isImageCut 是否打开高像素图片查看器
     * @param suffix     当前文件的后缀
     * @param size       当前文件的大小值（字节）
     * @return java.lang.String[]
     * @author yangaodi
     * @date 2020/10/19
     */
    public String[] getNeedSlicingFormat(boolean isImageCut, String suffix, Long size) {
        // 声明一个变量的字符串数组
        String[] strings;
        // 判断是否打开高像素图片查看器
        if (isImageCut) {
            // 打开则
            // 判断文件的后缀是否是图片类型的
            boolean isSuffix = ArrayUtil.contains(FileUtils.IMAGE_CUT_EXTENSION, suffix);
            // 获取文件的大小字节
            Double dSize = Double.valueOf(Optional.ofNullable(size).orElse(0L));
            // 文件的大小字节转兆
            Double aDouble = FileSizeUtils.getByteConverMega(dSize);
            // 认为大图片的大小值
            Double bDouble = 20d;
            // 判断文件的大小是否大于等于20M
            boolean isSize = new BigDecimal(aDouble).compareTo(new BigDecimal(bDouble)) >= 0;
            // 当打开高像素图片查看器时判断是否是图片的文件格式后缀，并且文件的大小大于等于20M才能进行大图片切图操作
            if (isSuffix && isSize) {
                // 是则返回图片需要的切图格式
                strings = FileUtils.IMAGE_CUT_EXTENSION;
            } else {
                // 否则返回文件需要的切图格式
                strings = FileUtils.CUT_IMG_EXTENSION;
            }
        } else {
            // 没有打开则返回文件需要的切图格式
            strings = FileUtils.CUT_IMG_EXTENSION;
        }
        // 返回的数据
        return strings;
    }


    @Override
    public List<MeetingDatum> findMeetingNewDatumListByDatumId(List<String> datumIds) {
        return meetingDatumMapper.findMeetingNewDatumListByDatumId(datumIds);
    }

    @Override
    public List<MeetingDatum> findMeetingDatumListByTaskTopicDatumId(String meetingId, List<String> taskTopicDatumIds) {
        return meetingDatumMapper.findMeetingDatumListByTaskTopicDatumId(meetingId, taskTopicDatumIds);
    }


    @Override
    public List<Map<String, Object>> saveExternalMeetingDatumAll(JSONObject params, List<Map<String, Object>> uploadFileInfoList, String currUserId) {
        String meetingId = params.getString("meetingId");

        String meetingTopicId = params.getString("meetingTopicId");

        String meetingDatumId = params.getString("meetingDatumId");

        String datumId = params.getString("datumId");

        String datumMemo = params.getString("datumMemo");

        Integer sort = params.getInteger("sort");

        Boolean isEditRemoveFile = params.getBoolean("isEditRemoveFile");

        String userIds = params.getString("userIds");

        Integer accessLimit = params.getInteger("accessLimit");

        Boolean isStatus = params.getBoolean("isStatus");

        Integer encryptLevel = params.getInteger("encryptLevel");
        // 是否是红头文件
        Boolean hasRedHeaderFile = params.getBoolean("hasRedHeaderFile");

        //当前时间
        Date currDate = new Date();

        // 编辑修改资料人员
        if (meetingDatumId != null && StringUtils.isNotBlank(userIds)) {
            // 先删除旧的访问限制
            meetingDatumUserAccesstLimitService.deleteByMeetingDatumIds(Collections.singleton(meetingDatumId));
            //资料用户访问限制 如果编辑修改资料人员
            List<String> userIdList = IUtils.converStringToList(userIds);
            // 再添加新的访问限制
            for (String userId : userIdList) {
                MeetingDatumUserAccessLimit meetingDatumUserAccessLimit = new MeetingDatumUserAccessLimit();
                meetingDatumUserAccessLimit.setMeetingDatumId(meetingDatumId);
                meetingDatumUserAccessLimit.setUserId(userId);
                meetingDatumUserAccessLimit.setAllowOperate(255);
                meetingDatumUserAccesstLimitService.save(meetingDatumUserAccessLimit);
            }
        }

        //如果文件列表为空则表示文件本身没有被修改
        if (uploadFileInfoList == null || uploadFileInfoList.isEmpty()) {

            MeetingDatum uploadMeetingDatum = this.getById(meetingDatumId);

            if (uploadMeetingDatum != null) {

                //获取访问限制的值
                uploadMeetingDatum.setAccessLimit(accessLimit);
                //排序序号
                uploadMeetingDatum.setSort(sort);

                //获取资料库信息
                Datum datum = datumService.getById(uploadMeetingDatum.getDatumId());

                if (datum != null) {
                    datum.setMemo(datumMemo);
                    //更新资料说明
                    datumService.updateById(datum);
                }

                uploadMeetingDatum.setMeetingId(meetingId);
                uploadMeetingDatum.setTopicId(meetingTopicId);
                uploadMeetingDatum.setEncryptLevel(encryptLevel);
                // 是否是红头文件
                uploadMeetingDatum.setHasRedHeaderFile(hasRedHeaderFile);

                this.updateById(uploadMeetingDatum);
            }

            return null;
        }


        //将源文件删除
        if (isEditRemoveFile != null && isEditRemoveFile && datumId != null) {

            //删除资料页
            meetingDatumPageService.deleteByMeetingDatumIds(Collections.singleton(meetingDatumId));
            //删除访问限制
            meetingDatumUserAccesstLimitService.deleteByMeetingDatumIds(Collections.singleton(meetingDatumId));
            //删除批注信息
            datumCommentDataService.deleteByMeetingDatumIds(Collections.singleton(meetingDatumId));
            //删除资料文件
            datumService.removeById(datumId);

            this.removeById(meetingDatumId);

        }

        if (!isStatus) {

            //删除 资料用户访问限制(后面做新增)
            if (meetingDatumId != null) {
                meetingDatumUserAccesstLimitService.deleteByMeetingDatumIds(Collections.singleton(meetingDatumId));
                //创建会议中编辑文件时先把原先的文件删除 @yad
                meetingDatumService.removeById(meetingDatumId);
            }

        }

        //需要切图的文件信息
        List<Map<String, Object>> slicingFiles = new ArrayList<>();

        //保存会议资料信息
        uploadFileInfoList.forEach((fileInfo) -> {

            boolean hasPassword = Optional.ofNullable((Boolean) fileInfo.get("hasPassword")).orElse(false);

            Datum datum = new Datum();

            MeetingDatum meetingDatum = new MeetingDatum();

            String fileNameExt = MapUtil.getString(fileInfo, "suffix");
            String fileName = MapUtil.getString(fileInfo, "sourceName").replace("." + fileNameExt, "");

            String fileNameSimilar = fileName + "(";

            List<Datum> datumList = meetingDatumMapper.findMeetingDatumByFileNameAndTopicId(meetingTopicId, fileName + "." + fileNameExt, fileNameSimilar, fileNameExt);
            FileFormat fileFormat = fileFormatService.findFileFormatByExtension(fileNameExt);

            //判断该文件是否需要切图
            boolean isSlicing = FileProcessMethodEnum.NOT_PROCESS.getValue().equals(fileFormat.getProcessMethod()) && !hasPassword;


            if (datumList.size() == 0) {
                fileName = fileName + "." + fileNameExt;
            } else {
                //获得最后一个相同名称的文件名
                String fileNameSim = datumList.get(datumList.size() - 1).getTitle();
                //截去文件名称
                fileNameSim = fileNameSim.substring(fileNameSim.indexOf(fileName) + fileName.length());
                //截去文件格式名称
                fileNameSim = fileNameSim.replace("." + fileNameExt, "");
                if (StringUtils.isEmpty(fileNameSim) || "".equals(fileNameSim)) {
                    fileName = fileName + "(" + datumList.size() + ")." + fileNameExt;
                } else {
                    fileNameSim = fileNameSim.replace("(", "");
                    fileNameSim = fileNameSim.replace(")", "");
                    fileName = fileName + "(" + (Integer.valueOf(fileNameSim) + 1) + ")." + fileNameExt;
                }
            }
            datum.setTitle(fileName);
            datum.setStatus(DatumStatus.normal.getValue());
            datum.setInitPath(MapUtil.getString(fileInfo, "path"));
            datum.setRealPath(MapUtil.getString(fileInfo, "path"));
            datum.setFileFormatId(MapUtil.getStr(fileInfo, "fileFormatId"));
            datum.setFileSize(MapUtil.getLong(fileInfo, "size"));
            datum.setFileExt(MapUtil.getString(fileInfo, "suffix"));
            datum.setMemo(datumMemo);
            datum.setUsages(DatumUsage.common.getValue());
            datum.setCreator(currUserId);
            datum.setCreateTime(currDate);
            datum.setExternalKey(MapUtil.getString(fileInfo, "fileGuid"));

            //保存文件资料
            datumService.save(datum);

            meetingDatum.setNo(UUIDUtils.getUUID());
            meetingDatum.setMeetingId(meetingId);
            meetingDatum.setTopicId(meetingTopicId);
            meetingDatum.setUpdateSourceId(null);
            meetingDatum.setAccessLimit(accessLimit);
            meetingDatum.setSort(sort);
            meetingDatum.setHasPassword(hasPassword);
            if (hasPassword) {
                meetingDatum.setProcessStatus(FileProcessStatusEnum.password.getValue());
            } else {
                meetingDatum.setProcessStatus(isSlicing ? FileProcessStatusEnum.croping.getValue() : FileProcessStatusEnum.decline.getValue());
            }
            meetingDatum.setDatumId(datum.getPkid());
            meetingDatum.setEncryptLevel(encryptLevel);
            // 是否是红头文件
            meetingDatum.setHasRedHeaderFile(hasRedHeaderFile);


            //如果是修改则删除资料页和批注数据
            if (meetingDatumId != null) {

//                meetingDatumPageService.delete(new MeetingDatumPage() {{
//                    setMeetingDatumId(meetingDatumId);
//                }});
                meetingDatumPageService.remove(new LambdaQueryWrapperX<MeetingDatumPage>()
                        .eq(MeetingDatumPage::getMeetingDatumId, meetingDatumId));

//                datumCommentDataService.delete(new DatumCommentData() {{
//                    setMeetingDatumId(meetingDatumId);
//                }});
                datumCommentDataService.remove(new LambdaQueryWrapperX<DatumCommentData>()
                        .eq(DatumCommentData::getMeetingDatumId, meetingDatumId));
            }

            super.save(meetingDatum);

            //资料用户访问限制
            if (StringUtils.isNotBlank(userIds)) {

                List<String> userIdList = IUtils.converStringToList(userIds);

                List<MeetingDatumUserAccessLimit> meetingDatumUserAccessLimits = new ArrayList<>();

                for (String userId : userIdList) {

                    MeetingDatumUserAccessLimit meetingDatumUserAccessLimit = new MeetingDatumUserAccessLimit();
                    meetingDatumUserAccessLimit.setMeetingDatumId(meetingDatum.getPkid());
                    meetingDatumUserAccessLimit.setUserId(userId);
                    meetingDatumUserAccessLimit.setAllowOperate(255);
                    meetingDatumUserAccessLimits.add(meetingDatumUserAccessLimit);
                }

                meetingDatumUserAccesstLimitService.saveBatch(meetingDatumUserAccessLimits);
            }

            //拼装切图信息
            Map<String, Object> slicingFileInfo = new HashMap<>();

            slicingFileInfo.put("meetingId", meetingId);
            slicingFileInfo.put("meetingDatumId", meetingDatum.getPkid());
            slicingFileInfo.put("fileName", MapUtil.getString(fileInfo, "uploadName"));
            slicingFileInfo.put("isSlicing", isSlicing);
            slicingFileInfo.put("hasPassword", hasPassword);
            // 是否是红头文件
            slicingFileInfo.put("hasRedHeaderFile", hasRedHeaderFile);

            slicingFiles.add(slicingFileInfo);

        });

        return slicingFiles;
    }

    @Override
    public List<MeetingDatum> findExternalMeetingDatum(String meetingId, String topicId, String fileGuid, String fileName) {
        return meetingDatumMapper.findExternalMeetingDatum(meetingId, topicId, fileGuid, fileName);
    }


    @Override
    public List<MeetingDatum> findByTopicIds(List<String> topicIds) {

        if (CollUtil.isEmpty(topicIds)) {
            return new ArrayList<>();
        }
        return meetingDatumMapper.findByTopicIds(topicIds);
    }

    @Override
    public List<JSONObject> findDatumJsonListByByParams(Map<String, Object> queryParam) {
        List<MeetingDatum> meetingDatumList = meetingDatumService.findMeetingDatumListByParams(queryParam);
        //获取资料信息
        List<Datum> datumList = meetingDatumList.parallelStream().filter(Objects::nonNull).map(MeetingDatum::getDatum).collect(Collectors.toList());
        //获取文件格式
        Map<String, FileFormat> fileFormatMap = fileFormatService.getMapByIds(datumList.parallelStream().map(Datum::getFileFormatId).collect(Collectors.toSet()));

        //转为响应结构
        List<JSONObject> datumJsonList = new ArrayList<>();
        for (MeetingDatum meetingDatum : meetingDatumList) {

            Datum datum = meetingDatum.getDatum();
            if (datum == null) {
                continue;
            }

            FileFormat fileFormat = fileFormatMap.get(datum.getFileFormatId());
            JSONObject datumJson = new JSONObject();
            datumJson.put("meetingId", meetingDatum.getMeetingId());
            datumJson.put("topicId", meetingDatum.getTopicId());
            datumJson.put("meetingDatumId", meetingDatum.getPkid());
            datumJson.put("datumId", datum.getPkid());
            datumJson.put("datumTitle", datum.getTitle());
            datumJson.put("fileExt", datum.getFileExt());
            datumJson.put("fileFormatIcon", Optional.ofNullable(fileFormat).map(e -> uploadUrl + e.getSmallIcon()).orElse(null));
            datumJson.put("fileFormatLimitOperate", Optional.ofNullable(fileFormat).map(FileFormat::getLimitOperate).orElse(null));
            datumJson.put("processStatus", meetingDatum.getProcessStatus());
            datumJson.put("filePath", StrUtil.isBlank(datum.getInitPath()) ? null : uploadUrl.concat(datum.getInitPath()));
            datumJsonList.add(datumJson);
        }
        return datumJsonList;
    }

    /**
     * 1、有议题操作权限，则可以议题下的资料
     * 2、如果是议题的创建人或修改人，则有操作资料的权限
     * 防止查询的会议id中有没权限操作的会议。
     *
     * @param meetingDatumIds
     * @return
     */
    @Override
    public Boolean validateUserMeetingDatumPermission(Set<String> meetingDatumIds) {
        if (CollectionUtil.isEmpty(meetingDatumIds)) {
            return false;
        }
        List<MeetingDatum> meetingDatumList = super.listByIds(meetingDatumIds);
        Set<String> topicIds = meetingDatumList.stream().map(MeetingDatum::getTopicId).collect(Collectors.toSet());
        // 如果有议题操作权限，则有资料操作权限
        if (meetingTopicService.validateUserTopicOperationPermission(topicIds)) {
            return true;
        }
        User user = SystemContextHelper.getContextUser();
        // 如果是资料创建人或修改人，则有权限操作
        List<MeetingDatum> creatorMeetingDatumList = meetingDatumList.stream().filter(item -> user.getPkid().equals(item.getCreator()) || user.getPkid().equals(item.getUpdater())).collect(Collectors.toList());
        return creatorMeetingDatumList.size() == meetingDatumIds.size();
    }


    @Override
    public void sendDatumModifyWebSocket(MeetingDatum meetingDatum) {
        try {

            String meetingDatumId = meetingDatum.getPkid();
            String meetingId = meetingDatum.getMeetingId();
            WebSocketConfig webSocketConfig = webSocketConfigService.findRoomWebSocketConfigByMeetingId(meetingId);
            if (webSocketConfig != null) {

                JSONObject json = new JSONObject();
                json.put("meetingDatumId", meetingDatumId);
                json.put("topicId", meetingDatum.getTopicId());
                json.put("processResult", meetingDatum.getProcessResult());
                json.put("processMethod", meetingDatum.getProcessMethod());
                json.put("processStatus", meetingDatum.getProcessStatus());
                json.put("datetime", new Date().getTime());
                // 结束投票
                String socketDownloadCommand = SocketSend.composeSendInfo("datumModify", json.toJSONString(), null, meetingId, null, new Integer[]{ClientType.SYSTEM.getValue(), ClientType.ELEVATOR.getValue(), ClientType.PAD.getValue(), ClientType.ELEVATOR_BIG_SCREEN.getValue()});
                // 请求的websocket地址
                String address = webSocketConfig.getAddress();
                // 判断是否开启了内部ip地址配置
                if (ConstKit.DEFAULT_TYPE_ONE == Optional.ofNullable(webSocketConfig.getIsOpenInternalAddress()).orElse(0)) {
                    // 是开启则获取内部的websocketIP地址
                    address = webSocketConfig.getInternalAddress();
                }
                // 发送命令
                SocketSend.sendSimple(address, socketDownloadCommand);
                logger.info("发送文件修改websocket成功");
            } else if (webSocketConfig == null) {
                logger.error("发送文件修改websocket失败，未获取到websocket配置");
            }

        } catch (Exception e) {
            logger.error("发送文件修改websocket失败", e);
        }

    }

    @Override
    public void sendDatumAddWebSocket(MeetingDatum meetingDatum) {
        try {

            String meetingDatumId = meetingDatum.getPkid();
            String meetingId = meetingDatum.getMeetingId();
            WebSocketConfig webSocketConfig = webSocketConfigService.findRoomWebSocketConfigByMeetingId(meetingId);
            if (webSocketConfig != null) {

                JSONObject json = new JSONObject();
                json.put("meetingDatumId", meetingDatumId);
                json.put("meetingDatumUpdateSourceId", meetingDatum.getUpdateSourceId());
                json.put("topicId", meetingDatum.getTopicId());
                json.put("processResult", meetingDatum.getProcessResult());
                json.put("processMethod", meetingDatum.getProcessMethod());
                json.put("processStatus", meetingDatum.getProcessStatus());
                json.put("datetime", new Date().getTime());
                json.put("creatorUserId", meetingDatum.getCreator());
                // 结束投票
                String socketDownloadCommand = SocketSend.composeSendInfo("datumAdd", json.toJSONString(), null, meetingId, null, new Integer[]{ClientType.SYSTEM.getValue(), ClientType.ELEVATOR.getValue(), ClientType.PAD.getValue(), ClientType.ELEVATOR_BIG_SCREEN.getValue()});
                // 请求的websocket地址
                String address = webSocketConfig.getAddress();
                // 判断是否开启了内部ip地址配置
                if (ConstKit.DEFAULT_TYPE_ONE == Optional.ofNullable(webSocketConfig.getIsOpenInternalAddress()).orElse(0)) {
                    // 是开启则获取内部的websocketIP地址
                    address = webSocketConfig.getInternalAddress();
                }
                // 发送命令
                SocketSend.sendSimple(address, socketDownloadCommand);
                logger.info("发送文件添加websocket成功");
            } else if (webSocketConfig == null) {
                logger.error("发送文件添加websocket失败，未获取到websocket配置");
            }

        } catch (Exception e) {
            logger.error("发送文件添加websocket失败", e);
        }

    }

    @Override
    public Map<String, Integer> findDatumCountInTopic(List<String> topicIds) {
        List<Map<String, Object>> datumCount = meetingDatumMapper.findDatumCount(topicIds);
        if (CollUtil.isEmpty(datumCount)) {
            return new HashMap<>();
        }
        return datumCount.stream().collect(Collectors.toMap(e -> MapUtil.getString(e, "topicId"), e -> MapUtil.getInt(e, "datumCount")));
    }

    public List<String> delDatumLog(JSONObject params) {
        String deleteId = params.getString("deleteId");
        String[] deleteIdArray = deleteId.split(",");
        ArrayList<String> deleteIdList = new ArrayList<String>();
        // 日志详情
        StringBuffer detailedLog = new StringBuffer("资料名称：");
        for (int i = 0; i < deleteIdArray.length; i++) {
            deleteIdList.add(deleteIdArray[i]);
            MeetingDatum meetingDatum = meetingDatumService.getById(deleteIdArray[i]);
            detailedLog.append(datumService.getById(meetingDatum.getDatumId()).getTitle() + "(" + paramConfigSystemService.getMeetingEncryptName(meetingDatum.getEncryptLevel()) + ")" + "，");
        }

        List<String> list = new ArrayList<>();
        String title = "删除资料";
        String data = detailedLog.deleteCharAt(detailedLog.length() - 1).toString().toString();
        list.add(title);
        list.add(data);
        return list;
    }


    @Override
    public void meetingDatumSlicing(List<MeetingDatum> meetingDatumList) {
        //转为切图所需信息
        List<SlicingRequest.SlicingFile> slicingFileDTOList = meetingDatumService.getToSlicingFileInfo(meetingDatumList);
        //切图程序所需要的参数
        SlicingRequest slicingRequest = new SlicingRequest();
        //文件上传地址根路径
        slicingRequest.setUploadRootPath(uploadRoot);
        //切图文件夹路径
        slicingRequest.setSlicingFolderPath(FilePathEnum.cut_img_path.getValue());
        //上传的文件集合
        slicingRequest.setSlicingFileList(slicingFileDTOList);
        //判断是否有需要切图的程序
        if (CollectionUtil.isNotEmpty(slicingFileDTOList)) {
            //加入切图线程池开始切图
            slicingThreadPool.submit(() -> {
                //调用切图程序
                HttpUtil.post(slicingServiceUrl.concat(ConstKit.SLICING_URL), JSONObject.toJSONString(slicingRequest));
            });
        }
    }
}
