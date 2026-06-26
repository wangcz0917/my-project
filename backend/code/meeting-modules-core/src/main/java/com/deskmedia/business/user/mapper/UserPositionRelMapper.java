package com.deskmedia.business.user.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.UserPositionRel;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
public interface UserPositionRelMapper extends BaseMapper<UserPositionRel> {

   void deleteByuserid(UserPositionRel userPositionRel);

   void deleteByUserid(String pkid);
}
