package com.deskmedia.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 * 分组设备Dto
 * @author Jun
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CommandTypeGroupDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 设备编号主键
     */
    private String id;

    /**
     * 设备名称
     */
    private String  title;

    private String boardroomId;

    private String imageUrl;

    /**
     * 父组合设备开关集合
     */
    private List<String> deviceActionIds;

    private List<String> buttonNameList;

    /**
     * 子设备开关对象集合
     */
    private List<CommandTypeGroupDTO> childrenNodes;

    /**
     * 开关集合
     */
    private List<DeviceCommandDTO> deviceCommandDTOS;

    private Map<String, Map<String, String>> pcMap;
}
