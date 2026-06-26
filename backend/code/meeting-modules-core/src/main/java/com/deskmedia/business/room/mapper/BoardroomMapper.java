package com.deskmedia.business.room.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.enumer.BoardRoomStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface BoardroomMapper extends BaseMapper<Boardroom> {





    Boardroom findInitBoardroom(@Param("inStatus")Integer[] inStatus,@Param("roomNos")String[] roomNos,@Param("isAll")Boolean isAll);

    IPage<Boardroom> findBoardroomListByParams(IPage<Boardroom> page, @Param("params") Map<String, Object> params);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议所在的会议室信息
     * @Author:chenjiacheng
     * @Date:2019/3/13 10:11
     */
    Boardroom findBoardroomByMeetingId(String meetingId);


    /**
     * 查询是否有这个会议室
     * @param roomNo
     * @param inStatus
     * @return
     */
    Boardroom getWhetherConferenceRoom(@Param("roomNo") String roomNo,@Param("array") Integer[] inStatus);

    /**
     * 根据会议id查询会议室列表
     * @param meetingId
     * @return java.util.List<com.deskmedia.core.room.entity.Boardroom>
     * @author yezhendong
     * @date 2019/7/30
     */
    List<Boardroom> findBoardroomsByMeetingId(String meetingId);


    /**
     * 根据会议室编号获取会议室信息
     * @param roomNo
     * @return
     */
    Boardroom findBoardroomByRoomNo(@Param("roomNo")String roomNo);


    List<Boardroom> findBoardroomList(@Param("roomNos") List<String> roomNos, @Param("statuses") List<BoardRoomStatus> statuses);




}
