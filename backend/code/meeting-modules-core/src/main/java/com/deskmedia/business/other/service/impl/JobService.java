package com.deskmedia.business.other.service.impl;


import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.mqtt.entity.IMqttABSituation;
import com.deskmedia.business.other.entity.TimingTask;

import java.util.Date;
import java.util.List;

/**
 * @author: zhangs
 * @date: 2019/4/29 16:23
 */
public interface JobService {

    /**
     * 添加会议状态任务调度
     * @param meeting
     */
    void addMeetingStaticJob(Meeting meeting);

    /**
     * 修改会议状态任务调度
     * @param meeting
     */
    void updateMeetingStaticJob(Meeting meeting);

    /**
     * 删除会议状态任务调度
     * @param meetingId
     */
    void delMeetingStaticJob(String meetingId);



    /**
     * 定时取消审核中的会议,并发送站内信通知
     */
    void delMeetingCancel();

    /**
     *功能描述 定时添加周期会议
     * @author wbb
     * @date 2019/8/12
     * @param
     * @return void
     */
    void addCycleMeetingJob(String cycleChild,Meeting  meeting, Date openTime);

    /**
     *功能描述 删除周期会议
     * @author wbb
     * @date 2019/8/28
     * @param cycleChildId
     * @return void
     */
    void delCycleMeetingStaticJob(String cycleChildId);

    /**
     * 添加设备操作脚本
     * @param timingTask
     * @return
     * @author: zhangs
     * @date: 2020/1/13 14:28
     **/
    void addNodeOperationJob(TimingTask timingTask);

    /**
     * 更新设备操作脚本
     * @param timingTask
     * @return
     * @author: zhangs
     * @date: 2020/1/13 14:28
     **/
    void updateNodeOperationJob(TimingTask timingTask);

    /**
     * 删除设备操作脚本
     * @param taskIds
     * @return
     * @author: zhangs
     * @date: 2020/1/13 14:52
     **/
    void delNodeOperationJob(List<String> taskIds);

    /**
     * 修改状态设备操作
     * @param taskId
     * @param status
     * @return
     * @author: zhangs
     * @date: 2020/1/13 15:13
     **/
    void updateStatusNodeOperationJob(String taskId,Integer status);


    /**
     * 添加场景状态任务调度
     * @param situation
     */
    void addSituationJob(IMqttABSituation situation);
    /**
     * 修改场景状态任务调度
     * @param situation
     */
    void updateSituationJob(IMqttABSituation situation);

    /**
     * 删除场景状态任务调度
     * @param situationId
     */
    void delSituationJob(String situationId);
}
