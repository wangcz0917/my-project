package com.deskmedia.business.meeting.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.MeetingMinutesTemplate;
import com.deskmedia.business.meeting.mapper.MeetingMinutesTemplateMapper;
import com.deskmedia.business.meeting.service.MeetingMinutesTemplateService;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.UUIDUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

/**
 * (TblMeetingMinutesTemplate)表服务实现类
 *
 * @author chenjh
 * @since 2024-12-09 11:02:56
 */
@Service
public class MeetingMinutesTemplateServiceImpl  extends BaseServiceImpl<MeetingMinutesTemplateMapper,MeetingMinutesTemplate> implements MeetingMinutesTemplateService {
    @Autowired
    private FileUtils fileUtils;
    @Autowired
    private MeetingMinutesTemplateMapper meetingMinutesTemplateMapper;
    @Override
    public void saveMinutesTemplate(String id, String minutesName, String minutesContent, MultipartFile file,String uploadRoot,Boolean isDefault) {
        String filePath = "";
        if(!ObjectUtils.isEmpty(file)){
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
            String fileName = UUIDUtils.getUUID()+"."+suffix;
            try {
                filePath = FilePathEnum.minutes_template_img.getValue()+ "/"+fileName;
                fileUtils.saveFile(file.getInputStream(), uploadRoot + filePath);
            } catch (IOException e) {
                e.printStackTrace();
                throw new OtherException("保存缩略图出错，"+e.getMessage());
            }
        }
        MeetingMinutesTemplate meetingMinutes = new MeetingMinutesTemplate();

        if(isDefault){
            updateTemlat4Default();
        }
        if(ObjectUtils.isEmpty(id)){
            meetingMinutes.setTemplateContent(minutesContent);
            meetingMinutes.setTemplateName(minutesName);
            if(!ObjectUtils.isEmpty(filePath)){
                meetingMinutes.setTemplateImg(filePath);
            }
            meetingMinutes.setIsDefault(isDefault);
            this.save(meetingMinutes);
        }else{
            meetingMinutes = this.getById(id);
            if(ObjectUtils.isEmpty(meetingMinutes)){
                throw new OtherException("不存在的模板");
            }
            if(!ObjectUtils.isEmpty(filePath)){
                meetingMinutes.setTemplateImg(filePath);
            }
            meetingMinutes.setIsDefault(isDefault);
            meetingMinutes.setTemplateContent(minutesContent);
            meetingMinutes.setTemplateName(minutesName);
            this.updateById(meetingMinutes);
        }
    }

    @Override
    public void updateTemlat4Default() {
        meetingMinutesTemplateMapper.updateTemlat4Default();
    }

    @Override
    public IPage<MeetingMinutesTemplate> getListByName(Integer pageNum, Integer pageSize, String name, String uploadUrl) {
        if(ObjectUtils.isEmpty(uploadUrl)){
            throw new OtherException("缺少必要参数");
        }
            IPage<MeetingMinutesTemplate> page = new Page<>(pageNum, pageSize);
            return meetingMinutesTemplateMapper.getMinutesTemplateByName(page, name,uploadUrl);
    }

    @Override
    public void initDefaultMeetingMinutesTemplateData() {
        MeetingMinutesTemplate meetingMinutesTemplateDefault = new MeetingMinutesTemplate();
        meetingMinutesTemplateDefault.setIsDefault(true);
        meetingMinutesTemplateDefault.setTemplateName(ConstKit.DEFAULT_MEETING_MINUTES_TEMPLATE_DATA.DEFAULT_MEETING_MINUTES_TEMPLATE_DATA.name);
        meetingMinutesTemplateDefault.setTemplateContent(ConstKit.DEFAULT_MEETING_MINUTES_TEMPLATE_DATA.DEFAULT_MEETING_MINUTES_TEMPLATE_DATA.value);
        meetingMinutesTemplateDefault.setTemplateImg(ConstKit.DEFAULT_MEETING_MINUTES_TEMPLATE_DATA.DEFAULT_MEETING_MINUTES_TEMPLATE_DATA.img);
        save(meetingMinutesTemplateDefault);
        MeetingMinutesTemplate meetingMinutesTemplateRed = new MeetingMinutesTemplate();
        meetingMinutesTemplateRed.setIsDefault(false);
        meetingMinutesTemplateRed.setTemplateName(ConstKit.DEFAULT_MEETING_MINUTES_TEMPLATE_DATA.RED_MEETING_MINUTES_TEMPLATE_DATA.name);
        meetingMinutesTemplateRed.setTemplateContent(ConstKit.DEFAULT_MEETING_MINUTES_TEMPLATE_DATA.RED_MEETING_MINUTES_TEMPLATE_DATA.value);
        meetingMinutesTemplateRed.setTemplateImg(ConstKit.DEFAULT_MEETING_MINUTES_TEMPLATE_DATA.RED_MEETING_MINUTES_TEMPLATE_DATA.img);
        save(meetingMinutesTemplateRed);
    }
}
