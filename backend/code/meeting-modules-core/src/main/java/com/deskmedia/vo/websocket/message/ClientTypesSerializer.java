package com.deskmedia.vo.websocket.message;


import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import com.deskmedia.vo.websocket.SessionKey;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 连接类型序列化规则
 * @author: zhangs
 * @date: 2019/11/25 15:24
 **/
public class ClientTypesSerializer implements ObjectSerializer {


    @Override
    public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) throws IOException {
        List<SessionKey.ClientType> clientType=(List<SessionKey.ClientType>)object;
        List<Integer> collect = clientType.stream().map(SessionKey.ClientType::getVal).collect(Collectors.toList());
        serializer.write(collect);
    }
}
