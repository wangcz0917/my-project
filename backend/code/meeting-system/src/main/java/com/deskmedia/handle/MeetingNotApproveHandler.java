package com.deskmedia.handle;

//import com.deskmedia.business.meeting.entity.MeetingAppoint;
import com.deskmedia.business.meeting.mapper.MeetingMapper;
        import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.JobHandler;
        import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author: huangqiang
 * @date: 2019/6/14-11:13
 */
@Component
@JobHandler("meetingNotApproveHandler")
public class MeetingNotApproveHandler extends IJobHandler {

    @Autowired
    private MeetingMapper meetingMapper;

//    @Autowired
//    private MeetingAppointMapper meetingOrderMapper;


    @Override
    public ReturnT<String> execute(String s) throws Exception {
        //Example meetingOrderExample = new Example(MeetingAppoint.class);
//        meetingOrderExample.and().andLessThan("openTime",new Date());
//        meetingOrderExample.and().andEqualTo("auditStatus", MeetingStatus.SHZ.getValue());
//        meetingOrderExample.and().andEqualTo("deleted",SysConst.NO_IS_DEL);
//        List<MeetingAppoint> meetingOrders = meetingOrderMapper.selectByExample(meetingOrderExample);
//        if(CollectionUtils.isNotEmpty(meetingOrders)){
//            meetingOrders.forEach(meetingOrder ->{
//                Meeting meeting = meetingMapper.selectByPrimaryKey(meetingOrder.getMeetingId());
//                //修改会议预约状态
//                meetingOrder.setAuditStatus(MeetingStatus.SHJJ.getValue());
//                meetingOrderMapper.updateByPrimaryKeySelective(meetingOrder);
//                meeting.setStatus(MeetingStatus.canceled.getValue());
//                meetingMapper.updateByPrimaryKeySelective(meeting);
//            });
//        }
        return IJobHandler.SUCCESS;
    }
}
