package cn.hzdeskmedia.config;


import cn.hzdeskmedia.vo.websocket.SessionKey;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.JSONToken;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;

import java.lang.reflect.Type;
import java.util.stream.Collectors;

/**
 * 连接类型反序列化规则
 * @Author chenjiacheng
 * @Date 2019/9/3 17:30
 */
public class ClientTypesDeserializer implements ObjectDeserializer {

    @Override
    @SuppressWarnings("unchecked")
    public <T> T deserialze(DefaultJSONParser defaultJSONParser, Type type, Object o) {

        JSONArray clientTypeArray = defaultJSONParser.parseObject(JSONArray.class);

        if(clientTypeArray != null){
           return (T) clientTypeArray.toJavaList(Integer.class).stream().filter(tempType -> tempType != null).map(SessionKey.ClientType::getClientType).collect(Collectors.toList());
        }

        return null;
    }


    @Override
    public int getFastMatchToken() {
        return JSONToken.LITERAL_INT;
    }
}
