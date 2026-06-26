package com.deskmedia.api.meeting.convert;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.api.meeting.vo.*;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.*;
import com.deskmedia.enumer.NotificationMethod;
import com.deskmedia.utils.FileSizeUtils;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.factory.Mappers;

import java.util.*;

@Mapper(mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
public interface MeetingConvert {

    MeetingConvert INSTANCE = Mappers.getMapper(MeetingConvert.class);

    AppointBoardRoomPageRespVO convertBoardroom(Boardroom bean);

    // 转换 List 集合
    List<AppointBoardRoomPageRespVO> convertBoardroomList(List<Boardroom> voList);

    Meeting convertMeetingVO(AppointBoardroomPageReqVO.MeetingVO bean);

    default IPage<AppointBoardRoomPageRespVO> convertBoardroomPage(IPage<Boardroom> page) {
        List<AppointBoardRoomPageRespVO> records = convertBoardroomList(page.getRecords());
        IPage<AppointBoardRoomPageRespVO> respVOPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        respVOPage.setRecords(records);
        return respVOPage;
    }

    MeetingDTO convertMeetingDTO(AppointBoardroomPageReqVO.MeetingVO bean);

    default BoardroomDTO convertBoardroomDTO(AppointBoardroomPageReqVO boardroomReqVO) {
        BoardroomDTO boardroomDTO = new BoardroomDTO();
        boardroomDTO.setMeetingDTO(convertMeetingDTO(boardroomReqVO.getMeeting()));
        boardroomDTO.setPageNo(boardroomReqVO.getPageNo());
        boardroomDTO.setPageSize(boardroomReqVO.getPageSize());
        return boardroomDTO;
    }

    MeetingDTO convertMeetingDTO(AppointMeetingsReqVO bean);

    List<AppointMeetingsRespVO> convertMeetingReqsList(List<Meeting> bean);

    default List<AppointMeetingsRespVO> covertMeetingReqsList(List<Meeting> meetings, Map<String, Set<String>> meetingRoomNosMap) {
        List<AppointMeetingsRespVO> meetingsRespVOList = convertMeetingReqsList(meetings);
        for (AppointMeetingsRespVO meeting : meetingsRespVOList) {
            Set<String> meetingRoomNos = meetingRoomNosMap.get(meeting.getPkid());
            meeting.setRoomNos(meetingRoomNos);
        }
        return meetingsRespVOList;
    }

    List<AppointMeetingTemplatesRespVO> convertMeetingTemplatesRespList(List<MeetingTemplate> bean);

    AppointNavigationMeetingInfoRespVO convertNavigationMeetingInfoRespVO(Meeting bean);

    default AppointNavigationMeetingInfoRespVO convertNavigationMeetingInfoRespVO(Meeting meeting, MeetingDetail meetingDetail) {
        AppointNavigationMeetingInfoRespVO respVO = convertNavigationMeetingInfoRespVO(meeting);
        respVO.setRemindTypes(NotificationMethod.getSplit(Optional.ofNullable(meeting.getRemindType()).orElse(0)));
        return respVO;

    }

    SelectorUsersDTO convertSelectorUsersDTO(AppointSelectorUsersReqVO selectorUsersReqVO);

    List<AppointSelectorUserRespVO> convertSelectorUserList(List<User> voList);

    default IPage<AppointSelectorUserRespVO> convertSelectorUserPage(IPage<User> page) {
        List<AppointSelectorUserRespVO> records = convertSelectorUserList(page.getRecords());
        IPage<AppointSelectorUserRespVO> respVOPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        respVOPage.setRecords(records);
        return respVOPage;
    }

    MeetingTopicDTO convertTopicDTO(AppointTopicSaveReqVO topicAddReqVO);

    MeetingTopicDTO convertTopicDTO(AppointTopicListReqVO topicListReqVO);

    List<AppointTopicListRespVO> convertTopicList(List<MeetingTopic> voList);

    MeetingCopyDTO convertMeetingCopyDTO(AppointMeetingCopyReqVO copyReqVO);

    AppointTopicInfoRespVO convertTopicInfo(MeetingTopic topic);

    MeetingDatumCatalogueDTO convertDatumCatalogueDTO(AppointDatumCatalogueListReqVO datumCatalogueListReqVO);

    List<AppointMeetingDatumCatalogueListRespVO> convertDatumCatalogueList(List<MeetingDatumCatalogue> voList);

    MeetingDatumDTO convertDatumDTO(AppointMeetingDatumListReqVO datumListReqVO);

    AppointMeetingDatumListRespVO convertDatum(MeetingDatum meetingDatum);

    default List<AppointMeetingDatumListRespVO> convertDatumList(List<MeetingDatum> datumList) {
        List<AppointMeetingDatumListRespVO> respVOList = new ArrayList<>();
        datumList.forEach(meetingDatum -> {
            Datum datum = meetingDatum.getDatum();
            AppointMeetingDatumListRespVO respVO = convertDatum(meetingDatum);
            respVO.setTitle(datum.getTitle());
            respVO.setFileExt(datum.getFileExt());
            respVO.setFileSize(FileSizeUtils.setSize(datum.getFileSize().doubleValue()));
            respVO.setCreatorName(datum.getCreateUser().getNickname());
            respVO.setIcon(datum.getFileFormatInfo().getBigIcon());
            respVOList.add(respVO);
        });
        return respVOList;
    }
}
