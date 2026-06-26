package com.deskmedia.business.meeting.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.MeetingNavigationStep;
import com.deskmedia.business.meeting.mapper.MeetingNavigationStepMapper;
import com.deskmedia.business.meeting.service.MeetingNavigationStepService;
import com.deskmedia.business.navigation.entity.NavigationSetting;
import com.deskmedia.business.navigation.service.NavigationSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MeetingNavigationStepServiceImpl extends BaseServiceImpl<MeetingNavigationStepMapper, MeetingNavigationStep> implements MeetingNavigationStepService {

    @Autowired
    private MeetingNavigationStepMapper meetingNavigationStepMapper;

    @Autowired
    private NavigationSettingService navigationSettingService;

    @Override
    public MeetingNavigationStep findMeetingNavPst(String meetingId) {
        return meetingNavigationStepMapper.findMeetingNavPst(meetingId);
    }

    @Override
    public MeetingNavigationStep findNavigationItemIdPstBymeetingId(String meetingId) {
        return meetingNavigationStepMapper.findNavigationItemIdPstBymeetingId(meetingId);
    }

    @Override
    public void megerMeetingNavpst(String meetingId, String navId, Integer itemId) {
        //查询模板步骤类 存在作修改 不存在作新增
        MeetingNavigationStep MeetingNavigationStep = findMeetingNavPst(meetingId);

        //创建一个向导配置类 根据 itemId 和 navId 作条件查询
//        NavigationSetting navigationSetting = new NavigationSetting();
//        navigationSetting.setNavigationItemId(itemId);
//        navigationSetting.setNavigationId(navId);
        /**查询向导配置类*/
        NavigationSetting navSetting = navigationSettingService.getOne(new LambdaQueryWrapperX<NavigationSetting>()
                .eq(NavigationSetting::getNavigationItemId, itemId)
                .eq(NavigationSetting::getNavigationId, navId));

        //创建一个会议步骤对象
        MeetingNavigationStep mNavpst = new MeetingNavigationStep();
        if (navSetting != null && MeetingNavigationStep == null) {
            mNavpst.setMeetingId(meetingId);
            mNavpst.setNavigationSettingId(navSetting.getPkid());
            /**新增会议步骤类*/
            save(mNavpst);
        } else if (navSetting != null) {
            mNavpst.setNavigationSettingId(navSetting.getPkid());
            mNavpst.setMeetingId(MeetingNavigationStep.getMeetingId());
            mNavpst.setPkid(MeetingNavigationStep.getPkid());
            /**修改会议步骤类*/
            updateById(mNavpst);
        }
    }

}
