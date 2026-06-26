package com.deskmedia.business.shout.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.shout.entity.ShoutDefine;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface ShoutDefineMapper extends BaseMapper<ShoutDefine> {

    IPage<ShoutDefine> findPageByParams(IPage<ShoutDefine> page, JSONObject params);


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据呼叫服务项类型获取服务项（手写/自定义呼叫只会各有一条）
     *
     * @Author:chenjiacheng
     * @Date:2018/11/30 10:42
     */
    List<ShoutDefine> findDefineShoutByType(Integer type);
}
