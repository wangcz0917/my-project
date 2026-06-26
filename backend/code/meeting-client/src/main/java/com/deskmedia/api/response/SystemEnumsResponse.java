package com.deskmedia.api.response;

import com.deskmedia.base.BaseEnum;
import com.deskmedia.utils.EnumInfoUtils;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.*;


@Data
@Accessors(chain = true)
public class SystemEnumsResponse extends BaseResponse{

    /***
     * 枚举名称
     */
    private String name;

    /***
     * 枚举Map
     */
    private Map<String, Object> enums;


    public static SystemEnumsResponse baseEnumEntityTo(String name, Class<? extends BaseEnum> enumClass){

        SystemEnumsResponse response = new SystemEnumsResponse();
        response.setName(name);
        Map<String, Object> enums = new HashMap<>();
        for (BaseEnum enumConstant : enumClass.getEnumConstants()) {
            Enum anEnum = (Enum) enumConstant;
            enums.put(anEnum.name(), enumConstant.getValue());
        }
        response.setEnums(enums);
        return response;

    }

    public static SystemEnumsResponse enumEntityTo(String name, Class<? extends Enum> enumClass){

        SystemEnumsResponse response = new SystemEnumsResponse();
        response.setName(name);
        response.setEnums(EnumInfoUtils.getEnumValueMap(enumClass));
        return response;

    }

}
