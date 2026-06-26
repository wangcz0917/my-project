package com.deskmedia.business.meeting.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingMinutesTemplate;
import org.springframework.web.multipart.MultipartFile;

/**
 * (TblMeetingMinutesTemplate)表服务接口
 *
 * @author chenjh
 * @since 2024-12-09 11:02:56
 */
public interface MeetingMinutesTemplateService extends BaseService<MeetingMinutesTemplate> {

   void saveMinutesTemplate(String id, String minutesName, String minutesContent, MultipartFile file,String uploadRoot,Boolean isDefault);
   void updateTemlat4Default();

   IPage<MeetingMinutesTemplate> getListByName(Integer pageNum, Integer pageSize, String name, String uploadUrl);

   void initDefaultMeetingMinutesTemplateData();
}
