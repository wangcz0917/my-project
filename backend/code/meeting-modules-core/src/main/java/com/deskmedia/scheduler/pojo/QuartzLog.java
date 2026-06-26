package com.deskmedia.scheduler.pojo;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;

import java.sql.Timestamp;

/**
 * @author Jun
 */
@Data
@TableName("tbl_quartz_log")
@Accessors(chain = true)
public class QuartzLog extends BaseEntity {


    /**
     * 任务名称
     */
    @TableField("job_name")
    private String jobName;

    /**
     * Bean名称
     */
    @TableField("bean_name")
    private String beanName;

    /**
     * 方法名称
     */
    @TableField("method_name")
    private String methodName;

    /**
     * 参数
     */
    @TableField("params")
    private String params;

    /**
     * cron表达式
     */
    @TableField("cron_expression")
    private String cronExpression;

    /**
     * 状态
     */
    @TableField("is_success")
    private Boolean isSuccess;

    /**
     * 异常详细
     */
    @TableField("exception_detail")
    private String exceptionDetail;

    /**
     * 耗时（毫秒）
     */
    private Long time;

    /**
     * 创建日期
     */
    @TableField("create_time")
    private Timestamp createTime;

}
