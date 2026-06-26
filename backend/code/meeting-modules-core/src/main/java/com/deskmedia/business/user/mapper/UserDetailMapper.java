package com.deskmedia.business.user.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.UserDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface UserDetailMapper extends BaseMapper<UserDetail> {

    UserDetail findByUserId(@Param("userId") String userId);

    List<UserDetail> findListByUserIds(@Param("userIds") List<String> userIds);

}
