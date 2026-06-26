package com.deskmedia.business.shout.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.shout.entity.ShoutDefine;

import java.util.List;

public interface ShoutDefineService extends BaseService<ShoutDefine> {


    public IPage<ShoutDefine> findPage(JSONObject params, int pageNumber, Integer rows);

    void delbyids(String[] ids);


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据呼叫服务项类型获取服务项（手写/自定义呼叫只会各有一条）
     * @Author:chenjiacheng
     * @Date:2018/11/30 10:42
     */
    public List<ShoutDefine> findDefineShoutByType(Integer type);

    /**
     * 初始化基础数据，呼叫定义数据
     * @return void
     * @author chenjc
     * @date 2024-10-09 17:10
     */
    void initDefaultShoutDefineData(String uploadRoot);
}
