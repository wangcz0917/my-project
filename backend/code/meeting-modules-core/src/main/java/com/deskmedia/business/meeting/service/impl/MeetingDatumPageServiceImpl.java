package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.deskmedia.base.BaseEnum;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.mapper.DatumMapper;
import com.deskmedia.business.meeting.mapper.MeetingDatumMapper;
import com.deskmedia.business.meeting.mapper.MeetingDatumPageMapper;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.CommentCanvasDataDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.utils.EnumInfoUtils;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.OldImageUtils;
import com.deskmedia.utils.UUIDUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
//import tk.mybatis.mapper.weekend.Weekend;
//import tk.mybatis.mapper.weekend.WeekendCriteria;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

@Slf4j
@Service
public class MeetingDatumPageServiceImpl extends BaseServiceImpl<MeetingDatumPageMapper, MeetingDatumPage> implements MeetingDatumPageService {

    @Autowired
    private MeetingDatumPageMapper meetingDatumPageMapper;
    @Autowired
    private MeetingDatumMapper meetingDatumMapper;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;





    @Override
    public boolean getFileSaveConfig(String meetingDatumId) {
        MeetingDatum meetingDatum = meetingDatumMapper.selectById(meetingDatumId);
        //判断是否是创建个人新文件
        ParamConfigBusiness datumSaveMethodConfig = paramConfigBusinessService.findOne(meetingDatum.getMeetingId(), MeetingParamConfig.DATUM_SAVE_METHOD.name());
        DatumSaveMethodEnum datumSaveMethod = Optional.ofNullable(datumSaveMethodConfig).map(ParamConfigBusiness::getConfigValue).map(val -> BaseEnum.getEnumByValue(DatumSaveMethodEnum.class, val)).orElse(MeetingDatum.DEFAULT_DATUM_SAVE_METHOD);

        return DatumSaveMethodEnum.COVER_ORIGIN_FILE.equals(datumSaveMethod) || meetingDatum.getAccessLimit() != 1;
    }







    @Override
    public void deleteByMeetingDatumIds(Set<String> meetingDatumIds) {

        if(CollUtil.isEmpty(meetingDatumIds)){
            return;
        }
        super.remove(new LambdaQueryWrapperX<MeetingDatumPage>().in(MeetingDatumPage::getMeetingDatumId, meetingDatumIds));
    }

    @Override
    public List<MeetingDatumPage>  getDatumPageOrderByPageNumber(String meetingDatumId){
        return meetingDatumPageMapper.getDatumPageOrderByPageNumber(meetingDatumId);
    }



}
