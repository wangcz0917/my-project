package com.deskmedia.business.mdmcontrol.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

@Data
@FieldNameConstants
@TableName("tbl_mdm_control_meeting_rel")
public class MdmControlMeetingRel extends BaseEntity {

    /**
     * 会议id
     */
    @TableField("meeting_id")
    private String meetingId;

    /**
     * 控制项集合id
     */
    @TableField("collect_id")
    private String collectId;

    /**
     * 是否激活
     */
    @TableField("is_active")
    private Boolean isActive;

    @TableField(exist = false)
    private MdmControlCollect mdmControlCollect;

    public MdmControlMeetingRel() {
    }




    public static JSONObject entityManageJson(MdmControlMeetingRel mdmControlMeetingRel){

        MdmControlCollect mdmControlCollect = mdmControlMeetingRel.getMdmControlCollect();

        JSONObject mdmControlJson = new JSONObject();
        mdmControlJson.put("id", mdmControlCollect.getPkid());
        mdmControlJson.put("name", mdmControlCollect.getCollectName());
        mdmControlJson.put("sort", mdmControlCollect.getSort());
        mdmControlJson.put("isActive", mdmControlMeetingRel.getIsActive());
        return mdmControlJson;
    }
}
