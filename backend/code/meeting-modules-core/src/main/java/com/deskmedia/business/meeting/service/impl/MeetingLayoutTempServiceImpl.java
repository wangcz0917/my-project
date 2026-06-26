package com.deskmedia.business.meeting.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.meeting.entity.MeetingLayoutTemp;
import com.deskmedia.business.meeting.mapper.MeetingLayoutTempMapper;
import com.deskmedia.business.meeting.service.MeetingLayoutTempService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.screenlayout.service.LayoutTemplateDetailService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateSchemeService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Service
public class MeetingLayoutTempServiceImpl extends BaseServiceImpl<MeetingLayoutTempMapper, MeetingLayoutTemp> implements MeetingLayoutTempService {


    @Autowired
    private MeetingLayoutTempMapper meetingLayoutTempMapper;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private LayoutTemplateDetailService layoutTemplateDetailService;
    @Autowired
    private LayoutTemplateSchemeService layoutTemplateSchemeService;

    @Override
    public void updateMeetingLayoutTemplate(JSONObject params) {

        String meetingId = params.getString("meetingId");

        String beforeScreenId = params.getString("beforeScreenId");

        String afterScreenId = params.getString("afterScreenId");

        String bigScreenId = params.getString("bigScreenId");

        super.removePhysicalByFieldValues(MeetingLayoutTemp.Fields.meetingId, Collections.singleton(meetingId));

        List<MeetingLayoutTemp> layoutTempList = new ArrayList<>();
        if(BaseEntity.validPrimaryKey(beforeScreenId)){
            MeetingLayoutTemp beforeMeetingLayoutTemp = new MeetingLayoutTemp(beforeScreenId, meetingId);
            layoutTempList.add(beforeMeetingLayoutTemp);
        }

        if(BaseEntity.validPrimaryKey(afterScreenId)){
            MeetingLayoutTemp afterMeetingLayoutTemp = new MeetingLayoutTemp(afterScreenId, meetingId);
            layoutTempList.add(afterMeetingLayoutTemp);
        }

        if(BaseEntity.validPrimaryKey(bigScreenId)){
            MeetingLayoutTemp bigScreenMeetingLayoutTemp = new MeetingLayoutTemp(bigScreenId, meetingId);
            layoutTempList.add(bigScreenMeetingLayoutTemp);
        }


        super.saveBatch(layoutTempList);
    }

    @Override
    public List<MeetingLayoutTemp> findMeetingLayoutTempByMeetingId(String meetingId) {
        return meetingLayoutTempMapper.findMeetingLayoutTempByMeetingId(meetingId);
    }

    @Override
    public void delByTempid(String tempId) {
        meetingLayoutTempMapper.delByTempid(tempId);
    }

    @Override
    public void copyMeetingTopicInfo(String tempMeetingId, String newMeetingId) {


        List<MeetingLayoutTemp> meetingLayoutTempList = meetingLayoutTempMapper.findMeetingLayoutTempByMeetingId(tempMeetingId);

        if (!(meetingLayoutTempList == null && meetingLayoutTempList.isEmpty())) {

            //当前时间
//            Date currDate = new Date();

            for (int i = 0, len = meetingLayoutTempList.size(); i < len; i++) {

                //获取原模板信息
                MeetingLayoutTemp oldMeetingLayoutTemp = meetingLayoutTempList.get(i);
                //获取原模板信息
                LayoutTemplate oldLayoutTemplate = layoutTemplateService.getById(oldMeetingLayoutTemp.getTemplateId());

                //模板信息不能为空
                if (oldLayoutTemplate == null) {
                    continue;
                }


//                if (oldLayoutTemplate != null) {
//
//                    //获取原模板信息
//                    LayoutTemplate newLayoutTemplate = new LayoutTemplate();
//
//                    //复制属性信息
//                    BeanUtils.copyProperties(oldLayoutTemplate, newLayoutTemplate);
//
//                    newLayoutTemplate.setIsDefault(0);
//                    newLayoutTemplate.setCreateType(ConstKit.DEFAULT_TYPE_TWO);
//                    newLayoutTemplate.setPkid(null);
//                    newLayoutTemplate.setGuid(UUIDUtils.getUUID());
//                    newLayoutTemplate.setFillTime(currDate);
//
//                    layoutTemplateService.save(newLayoutTemplate);
//
//                    //获取布局明细
//                    List<TempDetail> tempDetailList = tempDetailService.queryListByWhere(new TempDetail() {{
//                        setTempId(oldMeetingLayoutTemp.getTempId());
//                    }});
//
//
//                    if (tempDetailList != null && tempDetailList.isEmpty() == false) {
//
//                        tempDetailList.forEach(oldTempDetail -> {
//
//                            TempDetail newTempDetail = new TempDetail();
//
//                            BeanUtils.copyProperties(oldTempDetail, newTempDetail);
//
//                            newTempDetail.setTempId(newLayoutTemplate.getPkid());
//                            newTempDetail.setPkid(null);
//
//                        });
//                    }
//
//
//                    //获取方案明细
//                    List<TempScheme> neTempSchemeList = tempSchemeService.queryListByWhere(new TempScheme() {{
//                        setTempId(oldMeetingLayoutTemp.getTempId());
//                    }});
//
//
//                    if (neTempSchemeList != null && neTempSchemeList.isEmpty() == false) {
//
//                        neTempSchemeList.forEach(oldTempScheme -> {
//
//
//                            TempScheme newTempScheme = new TempScheme();
//
//                            BeanUtils.copyProperties(oldTempScheme, newTempScheme);
//                            newTempScheme.setTempId(newLayoutTemplate.getPkid());
//                            newTempScheme.setPkid(null);
//                        });
//
//                    }
//                }

                //创建新模板信息
                MeetingLayoutTemp newMeetingLayoutTemp = new MeetingLayoutTemp(oldLayoutTemplate.getPkid(), newMeetingId);
                meetingLayoutTempMapper.insert(newMeetingLayoutTemp);

            }

        }


    }
}
