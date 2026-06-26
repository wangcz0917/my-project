package com.deskmedia.business.room.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.mapper.MeetingMapper;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomMeeting;
import com.deskmedia.business.room.mapper.RoomMeetingMapper;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomMeetingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author yhb
 * @date 2019/5/6
 */
@Service
public class RoomMeetingServiceImpl extends BaseServiceImpl<RoomMeetingMapper, RoomMeeting> implements RoomMeetingService {
    @Autowired
    private RoomMeetingMapper roomMeetingMapper;
    @Autowired
    private BoardroomService boardroomService;

    @Override
    public void saveRoomMeeting(String meetingId, String mainRoomNo, Set<String> branchRoomNos) {
        //去除重复会议室编号
        Set<String> meetingRoomNoSet = new HashSet<>();
        meetingRoomNoSet.add(mainRoomNo);
        meetingRoomNoSet.addAll(Optional.ofNullable(branchRoomNos).orElseGet(HashSet::new));

        RoomMeeting roomMeetingParam = new RoomMeeting();
        roomMeetingParam.setMeetingId(meetingId);
        List<RoomMeeting> roomMeetingList = super.list(new LambdaQueryWrapperX<RoomMeeting>()
                .eq(RoomMeeting::getMeetingId, meetingId));
        Set<String> roomNos = roomMeetingList.stream().map(RoomMeeting::getRoomNo).collect(Collectors.toSet());
        //删除多余的会议室关联
        Set<String> needDeleteMeetingRoomIds = roomMeetingList.stream().filter(roomMeeting -> !meetingRoomNoSet.contains(roomMeeting.getRoomNo())).map(BaseEntity::getPkid).collect(Collectors.toSet());
        super.removePhysicalByIds(needDeleteMeetingRoomIds);
        //增加的会议室关联
        List<RoomMeeting> additionRoomMeetingList = meetingRoomNoSet.stream().filter(roomNo -> !roomNos.contains(roomNo)).map(roomNo -> new RoomMeeting(roomNo, meetingId).setIsPrimary(false)).collect(Collectors.toList());
        additionRoomMeetingList.stream().filter(e -> e.getRoomNo().equals(mainRoomNo)).forEach(e -> e.setIsPrimary(true));
        super.saveBatch(additionRoomMeetingList);
    }

    @Override
    public void removeRoomMeetingByMeetingID(String meetingIdStringArray) {
        roomMeetingMapper.removeRoomMeetingByMeetingID(meetingIdStringArray);
    }

    @Override
    public List<String> getRoomNosByBeforeAndLaterMeetingId(String laterMeetingId, String beforeMeetingId) {
        return roomMeetingMapper.getRoomNosByBeforeAndLaterMeetingId(laterMeetingId, beforeMeetingId);
    }

    @Override
    public List<String> getRoomNosByMeetingId(String meetingId) {
        return roomMeetingMapper.getRoomNosByMeetingId(meetingId);
    }

    @Override
    public Meeting getMeetingsByRoomNo(String roomNo) {
        return roomMeetingMapper.getMeetingsByRoomNo(roomNo);
    }

    @Override
    public List<RoomMeeting> findRoomMeetingListByMeetingIds(List<String> meetingIds) {
        if (CollUtil.isEmpty(meetingIds)) {
            return new ArrayList<>();
        }
        return roomMeetingMapper.findRoomMeetingListByMeetingIds(meetingIds);
    }

    @Override
    public List<RoomMeeting> findRoomMeetingListByRoomNos(List<String> roomNos) {
        if (CollUtil.isEmpty(roomNos)) {
            return new ArrayList<>();
        }
        return roomMeetingMapper.findRoomMeetingListByRoomNos(roomNos);
    }

    @Override
    public List<Boardroom> findBoardroomByMeetingId(String meetingId) {

        RoomMeeting roomMeetingParam = new RoomMeeting();
        roomMeetingParam.setMeetingId(meetingId);
//        return boardroomService.findByFieldValues(Boardroom.Fields.roomNo, super.queryListByWhere(roomMeetingParam).stream().map(RoomMeeting::getRoomNo).collect(Collectors.toSet()));
        return boardroomService.list(new LambdaQueryWrapperX<Boardroom>()
                .in(Boardroom::getRoomNo, super.list(new LambdaQueryWrapperX<RoomMeeting>()
                                .eq(RoomMeeting::getMeetingId, meetingId))
                        .stream().map(RoomMeeting::getRoomNo).collect(Collectors.toSet())));
    }


    @Override
    public Boardroom findPrimaryBoardroomByMeetingId(String meetingId) {

        RoomMeeting roomMeetingParam = new RoomMeeting();
        roomMeetingParam.setMeetingId(meetingId);
        roomMeetingParam.setIsPrimary(true);

        RoomMeeting roomMeeting = super.list(new LambdaQueryWrapperX<RoomMeeting>()
                        .eq(RoomMeeting::getMeetingId, meetingId)
                        .eq(RoomMeeting::getIsPrimary, true))
                .stream().findFirst().orElse(null);
        if (roomMeeting == null) {
            return null;
        }

        return boardroomService.findBoardroomByRoomNo(roomMeeting.getRoomNo());
    }
}
