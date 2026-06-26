package com.deskmedia.business.room.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.BoardroomDTO;
import com.deskmedia.enumer.BoardRoomStatus;


import java.util.List;
import java.util.Map;
import java.util.Set;

public interface BoardroomService extends BaseService<Boardroom> {

    /**
     * 获取会议室分页列表
     * @param params
     * @param pageNo
     * @param pageSize
     * @return com.github.pagehelper.IPage<com.deskmedia.business.room.entity.Boardroom>
     * @author chenjc
     * @date 2024/5/14 17:10
     */
    IPage<Boardroom> findPage(Map<String, Object> params, int pageNo, int pageSize);

    IPage<Boardroom> findPage(BoardroomDTO boardroomDTO);

    /**
     * 获取会议室列表
     * @param params
     * @return java.util.List<com.deskmedia.business.room.entity.Boardroom>
     * @author chenjc
     * @date 2024/5/14 17:14
     */
    List<Boardroom> findBoardroomListByParams(Map<String, Object> params);




    void deleteByIds(Set<String> ids);



    void saveRelServer(Boardroom.RelServerDTO relServerDTO);


    /**
     * Created with IntelliJ IDEA.
     * Description: 初始化会议室信息
     * 排序号,主键排序 取第一个正常状态的会议室
     *
     * @Author:chenjiacheng
     * @Date:2018/12/11 16:13
     */
    Boardroom findInitBoardroom(Integer[] inStatus,String[] roomNos,Boolean isAll);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议所在的会议室信息
     *
     * @Author:chenjiacheng
     * @Date:2019/3/13 10:10
     */
    Boardroom findBoardroomByMeetingId(String meetingId);

    /**
     * 保存会议并且根据两个默认向导插入3个默认模板
     *
     * @param boardroom
     * @param user
     * @return void
     * @author yhb
     * @date 2019/4/1
     */
    void saveBoardRoomAndAddMeetingTemplate(Boardroom boardroom, User user);

    /**
     * 查询是否有这个会议室
     *
     * @param roomNo
     * @param inStatus
     * @return
     */
    Boardroom getWhetherConferenceRoom(String roomNo, Integer[] inStatus);

    /**
     * 根据会议id查询会议室列表
     *
     * @param meetingId
     * @return java.util.List<com.deskmedia.core.room.entity.Boardroom>
     * @author yezhendong
     * @date 2019/7/30
     */
    List<Boardroom> findBoardroomsByMeetingId(String meetingId);



    void updateRoom(Boardroom boardroom,User user);

    void addRoom(Boardroom boardroom, User currSysUser, String imgSavePath);



    Boardroom findBoardroomByRoomNo(String roomNo);

    List<Boardroom> findBoardroomList(List<String> roomNos, List<BoardRoomStatus> statuses);

    void updateDingCallBackRoom(Boardroom boardroom);

    /**
     * 根据会议室id查询会议室信息和是否配置桌牌数据
     *
     * @param id
     * @return com.deskmedia.core.room.entity.Boardroom
     * @author yangaodi
     * @date 2021/11/10 13:57:54
     */
    Boardroom findBoardRoomOrIsTableConfigById(String id);




    /**
     * 初始化默认会议室数据
     * @author chenjc
     * @date 2024-10-08 15:27
     */
    void initDefaultBoardroomData();
}
