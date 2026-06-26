package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.img.ImgUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.mapper.DatumCommentDataMapper;
import com.deskmedia.business.meeting.service.DatumCommentDataService;
import com.deskmedia.business.meeting.service.DatumService;
import com.deskmedia.business.meeting.service.MeetingDatumPageService;
import com.deskmedia.business.meeting.service.MeetingDatumService;
import com.deskmedia.dto.CommentCanvasDataDTO;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.OldImageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
//import tk.mybatis.mapper.weekend.Weekend;
//import tk.mybatis.mapper.weekend.WeekendCriteria;

import java.io.File;
import java.util.*;


@Service
public class DatumCommentDataServiceImpl extends BaseServiceImpl<DatumCommentDataMapper, DatumCommentData> implements DatumCommentDataService {


    @Autowired
    private DatumCommentDataMapper datumCommentDataMapper;
    @Autowired
    private MeetingDatumPageService meetingDatumPageService;
    @Autowired
    private MeetingDatumService meetingDatumService;

    @Autowired
    private DatumService datumService;

    @Value("${upload.root}")
    private String uploadRoot;
    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @Override
    public void deleteByMeetingDatumIds(Set<String> meetingDatumIds) {
        if (CollUtil.isNotEmpty(meetingDatumIds)) {
            return;
        }
//        Weekend<DatumCommentData> weekend = Weekend.of(DatumCommentData.class);
//        WeekendCriteria<DatumCommentData, Object> weekendCriteria = weekend.weekendCriteria();
//        weekendCriteria.andIn(DatumCommentData::getMeetingDatumId, meetingDatumIds);
//        super.deleteByExample(weekend);
        super.remove(new LambdaQueryWrapperX<DatumCommentData>()
                .in(DatumCommentData::getMeetingDatumId, meetingDatumIds));
    }

    @Override
    public List<DatumCommentData> findDatumCommentDataByMeetingDatumId(String meetingDatumId) {
        return datumCommentDataMapper.findDatumCommentDataByMeetingDatumId(meetingDatumId);
    }

    @Override
    public List<DatumCommentData> getFileDatumCommentByUser(String userId) {
        return datumCommentDataMapper.getFileDatumCommentDataByUserId(userId);
    }

    @Override
    public List<String> getMeetingDatumIdsByUserId(String userId) {
        return datumCommentDataMapper.getMeetingDatumIdsByUserId(userId);
    }

    @Override
    public void saveDatumCommentData(String meetingDatumId, String userId, List<CommentCanvasDataDTO> commentCanvasDataList) {

        MeetingDatum meetingDatum = meetingDatumService.getById(meetingDatumId);
        Datum datum = datumService.getById(meetingDatum.getDatumId());

        //获取用户批注图片存放地址
        String userDatumCommentImageFolderFile = DatumCommentData.userDatumCommentImageFolderPath(datum.getInitPath(), userId);

        //保存批注数据
        List<DatumCommentData> needSaveDatumCommentData = new ArrayList<>();
        for (int i = 0, len = commentCanvasDataList.size(); i < len; i++) {

            CommentCanvasDataDTO commentCanvasData = commentCanvasDataList.get(i);
            //批注页码
            Integer pageNum = commentCanvasData.getPageNum();
            //Canvas数据
            String canvasData = commentCanvasData.getDrawData();
            //旋转角度
            Integer rotate = Optional.ofNullable(commentCanvasData.getRotate()).orElse(0);

            MeetingDatumPage meetingDatumPage = meetingDatumPageService.getOne(new LambdaQueryWrapperX<MeetingDatumPage>().eq(MeetingDatumPage::getMeetingDatumId, meetingDatumId).eq(MeetingDatumPage::getPageNum, pageNum));
            Integer width = meetingDatumPage.getImgWidth().intValue();
            Integer height = meetingDatumPage.getImgHeight().intValue();

            //保存批注图片
            JSONObject jsonObject = JSONObject.parseObject(canvasData);
            JSONArray objects = jsonObject.getJSONArray("objects");
            String exportImage = null;
            if (CollUtil.isNotEmpty(objects)) {
                exportImage = userDatumCommentImageFolderFile + "/" + commentCanvasData.getPageNum() + ".png";
                File file = new File(uploadRoot + exportImage);
                //创建上级目录
                if(!file.getParentFile().exists()){
                    file.getParentFile().mkdirs();
                }
                //批注图片已存在则删除
                if(file.exists()){
                    file.delete();
                }
                OldImageUtils.drawImageStandard(objects.toJSONString(), meetingDatumPage.getImgWidth().intValue(), meetingDatumPage.getImgHeight().intValue(), uploadRoot + exportImage);
            }

            DatumCommentData datumCommentData = new DatumCommentData();
            datumCommentData.setCreator(userId);
            datumCommentData.setDatumPageId(meetingDatumPage.getPkid());
            //原批注信息
            datumCommentData = Optional.ofNullable(super.getOne(new LambdaQueryWrapperX<DatumCommentData>().eq(DatumCommentData::getDatumPageId, meetingDatumPage.getPkid()).eq(DatumCommentData::getCreator, userId))).orElseGet(DatumCommentData::new);
            datumCommentData.setExportImage(exportImage);
            datumCommentData.setRotate(rotate);
            //添加
            if (BaseEntity.invalidPrimaryKey(datumCommentData.getPkid())) {
                datumCommentData.setMeetingDatumId(meetingDatumId);
                datumCommentData.setDatumPageId(meetingDatumPage.getPkid());
                datumCommentData.setRecordName("");
                datumCommentData.setDrawData(canvasData);
                datumCommentData.setCreator(userId);

                needSaveDatumCommentData.add(datumCommentData);
            }
            //更新
            else {
                datumCommentData.setDrawData(canvasData);
                super.updateById(datumCommentData);
            }


        }
        if (minioEnabled){
            fileUtils.saveFolder(uploadRoot+userDatumCommentImageFolderFile);
        }
        super.saveBatch(needSaveDatumCommentData);


    }

    @Override
    public List<DatumCommentData> findListByMeetingDatumIdAndUserId(String meetingDatumId, String userId) {
        return datumCommentDataMapper.findListByMeetingDatumIdAndUserId(meetingDatumId, userId);
    }


    @Override
    public List<DatumCommentData> findDatumCommentDataHistory(IPage<DatumCommentData> page, Map<String, Object> params) {
        return datumCommentDataMapper.findDatumCommentDataHistory(page, params);
    }
}
