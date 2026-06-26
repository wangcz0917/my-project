package com.deskmedia.business.other.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_timing_node")
public class TimingNode extends BaseEntity {

    /**
     * 任务id
     */
    @TableField("task_id")
    private String taskId;

    /**
     * 设备id
     */
    @TableField("node_id")
    private String nodeId;

}
