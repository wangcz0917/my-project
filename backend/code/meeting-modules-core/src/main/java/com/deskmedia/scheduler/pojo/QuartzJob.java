package com.deskmedia.scheduler.pojo;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.dto.JobDTO;
import com.deskmedia.utils.CronUtil;
import lombok.Data;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotEmpty;
import java.util.Date;

/**
 * @author Jun
 */
@Data
@TableName("tbl_quartz_job")
@Accessors(chain = true)
public class QuartzJob extends BaseEntity {

    public static final String JOB_KEY = "JOB_KEY";
    private static final String METHOD_NAME="execute";

    public QuartzJob(){}
    //自动初始化
    public QuartzJob (String beanClass,String name,String creator,Date time,String relId,Object data){
        this.setBeanName(beanClass);
        this.setMethodName(METHOD_NAME);
        this.setRemark(StringUtils.isNotEmpty(creator) ? creator : "无");
        this.setCronExpression(CronUtil.getCron(time));
        this.setJobName(name);
        this.setParams(JSON.toJSONString(new JobDTO<>().setRelId(relId).setData(data)));
        this.setUpdateTime(new Date());
    }

    /**
     * 定时器名称
     */
    @TableField("job_name")
    private String jobName;

    /**
     * Bean名称
     */
    @NotEmpty(message = "类名不能为空！")
    @TableField("bean_name")
    private String beanName;

    /**
     * 方法名称
     */
    @NotEmpty(message = "方法不能为空!")
    @TableField("method_name")
    private String methodName;

    /**
     * 参数
     */
    private String params;

    /**
     * cron表达式
     */
    @TableField("cron_expression")
    @NotEmpty(message = "表达式不能为空!")
    private String cronExpression;

    /**
     * 状态
     */
    @TableField("is_pause")
    private Boolean isPause = false;

    /**
     * 备注
     */
    @TableField("remark")
    @NotEmpty(message = "备注不能为空！")
    private String remark;

}
