package com.deskmedia.business.user.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.node.entity.Node;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Date;

/**
 * @Description 借还登记表
 * @Author yuan
 * @Date 2022-12-13
 */
@Data
@FieldNameConstants
@TableName("tbl_borrow_return_register")
public class BorrowReturnRegister extends BaseEntity {

    /**
     * 设备编号
     */
    @TableField("node_id")
    @JSONField(name = "nodeID")
    private String nodeId;

    /**
     * 人员编号
     */
    @TableField("user_id")
    @JSONField(name = "userID")
    private String userId;

    /**
     * 别称
     */
    @TableField("temp_name")
    private String tempName;

    /**
     * 借还状态
     */
    @TableField("status")
    private Integer status;

    /**
     * 借阅时间
     */
    @TableField("borrow_time")
    private Date borrowTime;

    /**
     * 归还时间
     */
    @TableField("return_time")
    private Date returnTime;



    /**
     * 扩展字段1
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 扩展字段2
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 扩展字段3
     */
    @TableField("ext3")
    private String ext3;


    @TableField(exist = false)
    private Node node;

    @TableField(exist = false)
    private User user;

}
