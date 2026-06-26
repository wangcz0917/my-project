package com.deskmedia.business.room.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.room.entity.PublicNodeBoardroom;

import java.util.List;

/**
  *@name:ICommonEquipment
  *@description:
  *@author:huangjh
  *@date:2019/4/13 16:33
*/
public interface PublicNodeBoardroomService extends BaseService<PublicNodeBoardroom> {

    List<PublicNodeBoardroom> findByRoomNos(List<String> roomNos);

}
