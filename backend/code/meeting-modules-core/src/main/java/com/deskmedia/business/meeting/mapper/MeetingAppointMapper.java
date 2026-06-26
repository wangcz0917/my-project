//package com.deskmedia.business.meeting.mapper;
//
//import com.deskmedia.base.BaseMapper;
//import com.deskmedia.business.meeting.entity.MeetingAppoint;
//import org.apache.ibatis.annotations.Param;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//import java.util.Map;
//
//@Mapper
//public interface MeetingAppointMapper extends BaseMapper<MeetingAppoint>{
//
//
//	/**
//	 * 获取指定用户的会议预约记录
//	 * @author chenjiacheng
//	 * @since 2020/6/2 15:36
//	 * @param roomNo
//	 * @param userId
//	 * @param optionalConditions
//	 * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingAppoint>
//	 */
//	List<MeetingAppoint> findMeetingAppointByUserId(@Param("roomNo") String roomNo, @Param("userId") String userId,  @Param("optionalConditions") Map<String, Object> optionalConditions ,@Param("status") Integer status);
//
//
//	/**
//	 * 根据预约id查询进行中的会议数量
//	 * @author chenjiacheng
//	 * @since 2020/6/3 10:26
//	 * @param appointIds 预约id
//	 * @param meetingProcessStatus 进行中的会议状态 {@link com.deskmedia.enumer.MeetingStatus#progress}
//	 * @return int
//	 */
//	Integer findProcessMeetingByAppointId(@Param("appointIds") List<String> appointIds, @Param("meetingProcessStatus") Integer meetingProcessStatus);
//
//
//	/**
//	 * 根据预约id获取预约信息
//	 * @author chenjiacheng
//	 * @since 2020/6/3 10:26
//	 * @param appointIds 预约id
//	 * @return int
//	 */
//	List<MeetingAppoint> findMeetingAppointByIds(@Param("appointIds") List<String> appointIds);
//
//
//
//
//
//	/**
//	 * 根据会议id获取预约信息
//	 * @author chenjiacheng
//	 * @since 2020/6/3 10:26
//	 * @param meetingIds 预约id
//	 * @return int
//	 */
//	List<MeetingAppoint> findMeetingAppointByMeetingIds(@Param("meetingIds")  List<String> meetingIds);
//
//
//
//
//	/**
//	 * 根据预约id删除预约信息
//	 * @author chenjiacheng
//	 * @since 2020/6/3 10:26
//	 * @param appointIds 预约id
//	 * @return int
//	 */
//	void deleteMeetingAppointByIds(@Param("appointIds") List<String> appointIds);
//
//
//
//	/**
//	 * 根据预约id取消预约
//	 * @author chenjiacheng
//	 * @since 2020/6/11 13:46
//	 * @param appointIds
//	 * @param appointStatus {@link com.deskmedia.enumer.MeetingAppointStatus}
//	 * @return void
//	 */
//	void updateMeetingAppointStatusByAppointIds(@Param("appointIds") List<String> appointIds, @Param("appointStatus") Integer appointStatus);
//
//	MeetingAppoint getByIdNotDel(String meetingAppointId);
//
//	/**
//	 * @params: params 封装参数Map
//	 * @return:
//	 * @author: huangqiang
//	 * @date: 2019/5/24-14:10
//	 * @description 个人中心 查看我预约的会议
//	 */
//	List<MeetingAppoint> getMyOrderMeetings(Map<String,Object> params);
//
//
//	/**
//	 * 微信查询所有自己参加过的会议id
//	 *
//	 * @param userId
//	 * @return java.util.List<java.lang.Integer>
//	 * @author yangaodi
//	 * @date 2021/12/30 13:33:11
//	 */
//	List<String> wxFindAllOneselfJoinMeetingIds(@Param("userId") String userId);
//
//	/**
//	 * 微信查询发起人与创建人是自己的所有预约的会议id
//	 *
//	 * @param userId
//	 * @return java.util.List<java.lang.Integer>
//	 * @author yangaodi
//	 * @date 2021/12/30 13:33:11
//	 */
//	List<String> wxFindAllOneselfReserveMeetingIds(@Param("userId") String userId);
//
//}
