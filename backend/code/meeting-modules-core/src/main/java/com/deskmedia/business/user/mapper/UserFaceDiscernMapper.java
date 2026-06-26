package com.deskmedia.business.user.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.UserFaceDiscern;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface UserFaceDiscernMapper extends BaseMapper<UserFaceDiscern> {

    public List<UserFaceDiscern> findUserFaceDiscernByUserIds(@Param("userIds")  List<String> userIds);
    public List<UserFaceDiscern> findUserFaceDiscernByIds(@Param("ids")  List<String> userIds);

    void deleteByIds(@Param("ids")  List<String> ids);





}
