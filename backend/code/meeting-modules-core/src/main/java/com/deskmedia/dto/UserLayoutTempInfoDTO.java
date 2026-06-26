package com.deskmedia.dto;

import com.deskmedia.business.screenlayout.entity.LayoutTemplateDetail;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.meeting.entity.TopicUser;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * @author 叶振东
 * @date 2019/8/13
 */
@Data
@Accessors(chain = true)
public class UserLayoutTempInfoDTO {
    /**
     * 参会人员
     */
    private TopicUser topicUser;

    /**
     * 模板
     */
    private LayoutTemplate layoutTemplate;


    /**
     * 模板详细数据
     */
    private Map<Integer, List<LayoutTemplateDetail>> tempSchemesMap;
    /**
     * 是否是桌牌/墨水屏
     */
    private Boolean isTablePlate;

    /**
     * 人员对应的终端
     */
    private Node node;

}
