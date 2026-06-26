package com.deskmedia.utils;

import org.apache.commons.lang3.StringUtils;
import org.quartz.CronExpression;
import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.TriggerBuilder;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * cron表达式转换
 *
 * @author: zhangs
 * @date: 2019/4/29 16:02
 */
public class CronUtil {
    /***
     *  功能描述：日期转换cron表达式
     * @param date
     * @param dateFormat : e.g:yyyy-MM-dd HH:mm:ss
     * @return
     */
    public static String formatDateByPattern(Date date, String dateFormat){
        SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
        String formatTimeStr = null;
        if (date != null) {
            formatTimeStr = sdf.format(date);
        }
        return formatTimeStr;
    }
    /***
     * convert Date to cron ,eg.  "0 07 10 15 1 ? 2016"
     * @param date  : 时间点
     * @return
     */
    public static String getCron(Date  date){
        String dateFormat="ss mm HH dd MM ? yyyy";
        return formatDateByPattern(date, dateFormat);
    }

    /***
     * 获取每周时间点Cron"
     * @param week  : 星期几 1~7 数组类型
     * @param date  : 时间点
     * @return
     */
    public static String getWeeklyCron(String[] week,Date date){
        String str="*";
        if(week!=null&&week.length>0&&week.length<7){
            str=StringUtils.join(week,",");
        }
        String dateFormat="ss mm HH ? * "+str;
        return  formatDateByPattern(date,dateFormat);
    }

    /***
     * 获取每天时间点Cron"
     * @param date  : 时间点
     * @return
     */
    public static String getDailyCron(Date date){
        String dateFormat="ss mm HH * * ?";
        return  formatDateByPattern(date,dateFormat);
    }

    /**
     * 校验cron是否正确和过期
     * @param cronExpression
     * @return
     * @author: zhangs
     * @date: 2019/11/27 9:59
     **/
    public static boolean isValidExpression(String cronExpression){
        return getNextTriggerTime(cronExpression)>0;
    }

    //获取下次执行时间（getFireTimeAfter，也可以下下次...）
    public static long getNextTriggerTime(String cron){
        if(!CronExpression.isValidExpression(cron)){
            return 0;
        }
        CronTrigger trigger = TriggerBuilder.newTrigger().withIdentity("Calculate Date").withSchedule(CronScheduleBuilder.cronSchedule(cron)).build();
        Date time0 = trigger.getStartTime();
        Date time1 = trigger.getFireTimeAfter(time0);
        return time1==null?-1:time1.getTime();
    }
}
