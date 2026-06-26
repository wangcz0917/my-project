package com.deskmedia.business.meeting.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.Datum;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.dto.MeetingDatumDTO;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Mapper
public interface MeetingDatumMapper extends BaseMapper<MeetingDatum> {

    List<MeetingDatum> findMeetingDatumListByParams(IPage<MeetingDatum> page, @Param("params") Map<String, Object> params);

    List<MeetingDatum> findMeetingDatumListByMeetingDatumDTO(@Param("params") MeetingDatumDTO meetingDatumDTO);

    Integer findMeetingDatumMaxSort(String topicId);


    /**
     * 查询一个原始文件一个人创建几个自己创建的文件
     *
     * @param updateSource
     * @param userID
     * @return
     */
    Integer findUserMeetingDatumCount(@Param("updateSource") String updateSource, @Param("userID") String userID);

    /**
     * Created with IntelliJ IDEA.
     * Description: 统计议题下有多少资料
     *
     * @Author:chenjiacheng
     * @Date:2018/11/24 9:44
     */
    Integer findCountMeetingDatumByTopicId(String topicId);

    /**
     * Description: 拖动后修改sort
     *
     * @param param
     * @Author Lidx -> 2018/12/5 11:38
     */
    void updateSortList(Map<String, Object> param);



    /**
     * Description: 根据会议ID获取资料
     *
     * @Author Lidx -> 2018/12/7 11:50
     */
    List<MeetingDatum> findMeetingDatumListByMeetingId(String meetingId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 会议资料处理状态
     *
     * @Author:chenjiacheng
     * @Date:2019/3/12 13:37
     */
    void updateCropStatusByMeetingDatumId(@Param("meetingDatumId") String meetingDatumId, @Param("newStatus") Integer newStatus);



    /**
     * 获取资料map
     *
     * @param topicIdList
     * @return java.util.Map<java.lang.Long, com.deskmedia.core.meeting.entity.MeetingDatum>
     * @author yezhendong
     * @date 2020/11/11
     */
    List<MeetingDatum> findMeetingDatumListByTopicIdList(@Param("topicIdList") List<String> topicIdList);


    /**
     * Description: 获取个人新文件
     *
     * @Author Lidx -> 2018/12/7 11:50
     */
    List<MeetingDatum> findMeetingNewDatumListByDatumId(@Param("datumIds") List<String> datumIds);

    /**
     * 根据会议资料名称获取当前议题下的资料信息
     *
     * @param meetingTopicId
     * @param fileName
     * @param fileNameSimilar
     * @param fileNameExt
     * @return java.util.List<com.deskmedia.core.meeting.entity.Datum>
     * @Author zhouxiong
     * @Date 2021年8月27日12:10:28
     */
    List<Datum> findMeetingDatumByFileNameAndTopicId(@Param("meetingTopicId") String meetingTopicId, @Param("fileName") String fileName, @Param("fileNameSimilar") String fileNameSimilar, @Param("fileNameExt") String fileNameExt);

    /**
     * Description: 根据任务议题文件ID获取资料
     *
     * @Author Lidx -> 2018/12/7 11:50
     */
    List<MeetingDatum> findMeetingDatumListByTaskTopicDatumId(@Param("meetingId") String meetingId, @Param("taskTopicDatumIds") List<String> taskTopicDatumIds);

    /**
     * 根据条件获取文件信息
     *
     * @return
     * @author zhouxiong
     * @date 2022/6/20
     */
    List<MeetingDatum> findExternalMeetingDatum(@Param("meetingId") String meetingId, @Param("topicId") String topicId, @Param("fileGuid") String fileGuid, @Param("fileName") String fileName);

    List<MeetingDatum> findByTopicIds(@Param("topicIds") List<String> topicIds);

    /**
     * 1获取用户针对同一源文件产生的个人新文件列表
     * 2该方法必须忽略逻辑删除，因为旧的个人新文件可能已经被标记为删除
     *
     * @param updateSourceId
     * @param creator
     * @return java.util.List<com.deskmedia.business.meeting.entity.MeetingDatum>
     * @author chenjc
     * @date 2024/4/22 16:25
     */
    List<MeetingDatum> findPersonalMeetingDatum(@Param("updateSourceId") String updateSourceId, @Param("creator") String creator);

    /**
     * 查询当前用户能操作的资料数据
     *
     * @param meetingDatumIds
     * @param userId
     * @return java.util.List<com.deskmedia.business.meeting.entity.MeetingDatum>
     * @author zhuzhengshuai
     * @date 2024/11/28
     */
    List<MeetingDatum> getRoomManagerMeetingDatumList(@Param("meetingDatumIds") Set<String> meetingDatumIds, String userId);

    /**
     * 获取每个议题下的资料数量
     * @param topicIds
     * @return java.util.Map<java.lang.String, java.lang.Integer>
     * @author chenjc
     * @date 2025-01-09 16:38
     */

    List<Map<String, Object>> findDatumCount(@Param("topicIds") List<String> topicIds);
}
