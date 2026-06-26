package com.deskmedia.handle;


import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.other.mapper.QuartzJobMapper;
import com.deskmedia.scheduler.pojo.QuartzJob;
import com.deskmedia.utils.CronUtil;
import com.deskmedia.vo.SysConst;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统处理job
 *
 * @author: zhangs
 * @date: 2019/11/27 09:19
 */
@Component
public class SystemHandler {


    @Autowired
    private QuartzJobMapper quartzJobMapper;

    /**
     * 停止过期脚本
     *
     * @param
     * @return
     * @author: zhangs
     * @date: 2019/11/27 9:21
     **/
    public void stopOverdueJob() {
//        Example example=new Example(QuartzJob.class);
//        example.and().andEqualTo("deleted", SysConst.NO_IS_DEL).andEqualTo("isPause", false);
        List<QuartzJob> quartzJobList = quartzJobMapper.selectList(new LambdaQueryWrapperX<QuartzJob>()
                .eq(QuartzJob::getDeleted, SysConst.NO_IS_DEL)
                .eq(QuartzJob::getIsPause, false));
        List<String> ids = quartzJobList.parallelStream()
                .filter(item -> !CronUtil.isValidExpression(item.getCronExpression()))
                .map(BaseEntity::getPkid).collect(Collectors.toList());
        if (!ids.isEmpty()) {
//            example.clear();
//            example.and().andIn("pkid", ids);
            quartzJobMapper.update(new QuartzJob().setIsPause(true), new LambdaQueryWrapperX<QuartzJob>()
                    .in(QuartzJob::getPkid, ids));
        }

    }

}
