package com.deskmedia.business.user.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.annotation.Note;
import com.deskmedia.base.BaseTenantEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_position")
public class Position extends BaseTenantEntity {

    /**
     * 顶级职位id
     */
    public static final String POSITION_TOP_ID = "00000000000000000000000000000000";
    /**
     * 默认职位排序号
     */
    public static final int DEFAULT_POSITION_SORT = 9999;

    /**
     * 外部系统key
     */
    @TableField("external_key")
    private String externalKey;

    /**
     * 职位名称
     */
    @JSONField(name = "pstName")
    @TableField("name")
    @Note("职位名称")
    private String name;

    /**
     * 父级职位
     */
    @JSONField(name = "parentPst")
    @TableField("parent_id")
    private String parentId;

    /**
     * 结构路径：//部门ID//部门ID/部门ID//部门ID/部门ID/部门ID/
     */
    @TableField("path")
    private String path;

    /**
     * 结构深度
     */
    @TableField("depth")
    private Integer depth;

    /**
     * 职位描述
     */
    @JSONField(name = "pstDescription")
    @TableField("description")
    private String description;

    /**
     * 排序
     */
    @TableField("sort")
    @Note("排序")
    private Integer sort;

    /**
     * 职位状态
     * @see com.deskmedia.enumer.PositionStatus
     */
    @TableField("status")
    private Integer status;

    /**
     * 授权内容
     */
    @TableField("authorized_Content")
    private String authorizedContent;

    /**
     * 授权意见
     */
    @TableField("authorized_remark")
    private String authorizedRemark;

    @Data
    @Accessors(chain = true)
    public static class AuthorizedContent{
        public String name;
        public Integer sort;
        public Boolean isCreate;
    }
}
