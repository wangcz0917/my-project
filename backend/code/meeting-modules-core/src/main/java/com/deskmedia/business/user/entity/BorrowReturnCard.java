package com.deskmedia.business.user.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.node.entity.Node;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


/**
 * @Description 借还登记卡
 * @Author yuan
 * @Date 2022-12-13
 */
@Data
@FieldNameConstants
@TableName("tbl_borrow_return_card")
public class BorrowReturnCard extends BaseEntity {

    /**
     * 卡号
     */
    @TableField("no")
    private String no;

    /**
     * 卡片类型（1：终端设备；2：人员）
     */
    @TableField("type")
    private Integer type;

    /**
     * 状态：未激活=0，正常=1，停用=2，异常=3
     */
    @TableField("status")
    private Integer status;



    /**
     * 扩展1
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 扩展2
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 扩展3
     */
    @TableField("ext3")
    private String ext3;


    @TableField(exist = false)
    private Node node;

    @TableField(exist = false)
    private User user;


}
