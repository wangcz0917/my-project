package com.deskmedia.admin.quotations;

import cn.hutool.core.date.DateUtil;
import com.deskmedia.base.BaseApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * @author: wbb
 * @date: 2019/4/28 15:51
 */
@Api(tags="【系统】时间")
@RestController
@RequestMapping("/admin/quotations/")
public class TimeHelp extends BaseApi {

    @ApiOperation("GET系统当前时间 格式为 xxxx年xx月xx日 星期X xx:xx")
    @GetMapping(value = "/getSysTime",produces = "text/plain;charset=utf-8")
    public String getSysTime()  {

        //日期格式化
        DateFormat df=DateFormat.getDateInstance(DateFormat.FULL, Locale.CHINA);
        //时间格式化
        DateFormat timnDf=DateFormat.getTimeInstance(DateFormat.FULL,Locale.CHINA);

        String date=df.format(new Date());

        String time=timnDf.format(new Date());

        return date+time;
    }

    @ApiOperation("GET系统当前时间 格式为 xxxx-xx-xx xx:xx:xx ")
    @GetMapping(value = "/getSysDateTime",produces = "text/plain;charset=utf-8")
    public String getSysDateTime()  {
        return DateUtil.format(new Date(),"yyyy-MM-dd HH:mm:ss");
    }

}
