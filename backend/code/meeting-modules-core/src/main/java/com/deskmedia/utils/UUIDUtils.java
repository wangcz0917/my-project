package com.deskmedia.utils;

import java.util.UUID;

/**
 * Created with IntelliJ IDEA.
 * Description: 生产UUID
 * @Author:chenjiacheng
 * @Date: 2019年4月23日 17点15分
 */
public class UUIDUtils {


    public static String getUUID() {
        return UUID.randomUUID().toString().replaceAll("-","");
    }

}
