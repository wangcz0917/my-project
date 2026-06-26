package com.deskmedia.scheduler;

import com.deskmedia.business.device.service.EquipmentMonitoringHistoryService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.enumer.config.SystemParamConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;


/**
 * 押金打折
 * Created by xdc on 2019/1/15 18:05
 */
@Slf4j
@Component
@EnableScheduling
public class ScheduledUtils {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledUtils.class);

    @Autowired
    private EquipmentMonitoringHistoryService equipmentMonitoringHistoryService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    //凌晨2点定时删除
    @Scheduled(cron = "0 0 2 * * ?")
    public void depositDiscount(){
        Date currentDate = new Date();
        int equ_delete = 0;
        //获取删除时长
        String deleteTime = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.EQUMONITORING_HISTORY_TIME);

        if(StringUtils.isEmpty(deleteTime)){
            equ_delete = 1;
        }else {
            equ_delete = Integer.valueOf(deleteTime);
        }
        //查询是否有需要删除的数据
        Integer num = equipmentMonitoringHistoryService.equmonitoringhistoryCount(equ_delete);
        //logger.info("客户端申请授权成功 授权信息：{}", JSONObject.toJSON(nodeMap));
        logger.info("我是定时任务~，{}，查询需要删除的设备记录表记录：{}",currentDate,num);
        if(num != null && num>0){
            //按照默认删除时间删除
            equipmentMonitoringHistoryService.deleteEqumonitoringhistoryByDay(equ_delete);
        }
    }
}