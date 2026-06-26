package com.deskmedia.business.user.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.UserMeetingShowValue;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Mapper
public interface UserMeetingShowValueMapper extends BaseMapper<UserMeetingShowValue> {

    /**
     * Description: 通过会议id批量删除人员参会前后屏显示各参数值
     * @Author Lidx -> 2018/12/7 13:14
     */
    void delAll(Map<String,Object> param);

    /**
     * Description: 通过人员id批量删除人员参会前后屏显示各参数值
     *
     * @Author Lidx -> 2018/12/7 13:14
     */
    void delUserIdAll(Map<String, Object> param);
}
