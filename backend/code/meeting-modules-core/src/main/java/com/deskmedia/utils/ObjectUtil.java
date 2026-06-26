package com.deskmedia.utils;

import cn.hutool.core.util.StrUtil;
import com.deskmedia.annotation.Note;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.enumer.*;
import com.deskmedia.scheduler.utils.SpringContextUtil;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created on 2020/4/24.
 *
 * @author 叶振东
 */
public class ObjectUtil {

    public static String toString(Object object) {
        List<Map<String, Object>> list = new ArrayList<>();
        Class<?> clazz = object.getClass();
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            try {
                field.setAccessible(true);
                Object obj = field.get(object);
                Note note = field.getAnnotation(Note.class);
                String noteValue = field.getName();
                if (note!=null){
                    noteValue = note.value();
                }
                if (null != noteValue && null != obj && !"".equals(obj)) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("key", noteValue);
                    map.put("value", formatStringValue(field,obj));
                    list.add(map);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (list.size() > 0) {
            StringBuilder string = new StringBuilder();
            for (Map<String, Object> stringObjectMap : list) {
                string.append(stringObjectMap.get("key"))
                        .append("：")
                        .append(stringObjectMap.get("value"))
                        .append("，");
            }
            return string.deleteCharAt(string.length() - 1).toString();
        }
        return "无";
    }

    public static String compare(Object newClass, Object originClass) {
        List<Map<String, Object>> list = new ArrayList<>();
        Class<?> clazz1 = newClass.getClass();
        Class<?> clazz2 = originClass.getClass();
        Field[] fields1 = clazz1.getDeclaredFields();
        Field[] fields2 = clazz2.getDeclaredFields();
        for (Field field : fields1) {
            for (Field value : fields2) {
                if (field.getName().equals(value.getName())) {
                    field.setAccessible(true);
                    value.setAccessible(true);
                    try {
                        if (!compareField(field.get(newClass), value.get(originClass))) {
                            Map<String, Object> map2 = new HashMap<>();
                            Note note = field.getAnnotation(Note.class);
                            String noteValue = field.getName();
                            if (note!=null){
                                noteValue = note.value();
                            }
                            map2.put("name", noteValue);
                            if(noteValue.equals("人员密级")){
                                map2.put("new", formatUserValue(newClass, field));
                            } else {
                                map2.put("new", formatValue(newClass, field));
                            }
                            if(noteValue.equals("人员密级")){
                                map2.put("old", formatUserValue(originClass, value));
                            } else {
                                map2.put("old", formatValue(originClass, value));
                            }
                            list.add(map2);
                        }
                    } catch (Exception ignored) {
                        ignored.printStackTrace();
                    }
                    break;
                }
            }
        }
        if (list.size() > 0) {
            StringBuilder string = new StringBuilder();
            for (Map<String, Object> stringObjectMap : list) {
                if(stringObjectMap.get("name").equals("开会时间") || stringObjectMap.get("name").equals("闭会时间") || stringObjectMap.get("name").equals("修改时间")){
                    // 格式化标准日期时间
                    String oldTime = DateUtil.GMTToStandardDate(String.valueOf(stringObjectMap.get("old")));
                    String newTime = DateUtil.GMTToStandardDate(String.valueOf(stringObjectMap.get("new")));

                    string.append(stringObjectMap.get("name")+"：");
                    string.append("'"+oldTime+"'");
                    string.append("修改为");
                    string.append("'"+newTime+"'");
                    string.append("，");
                }else{
                    if (StrUtil.isEmpty(stringObjectMap.get("old").toString())){
                        continue;
                    }
                    string.append(stringObjectMap.get("name")+"：")
                            .append("'"+stringObjectMap.get("old")+"'")
                            .append("修改为")
                            .append("'"+stringObjectMap.get("new")+"'")
                            .append("，");
                }
            }
            if (StrUtil.isNotEmpty(string)){
                return string.deleteCharAt(string.length() - 1).toString();
            }else {
                return "";
            }
        }
        return "无";
    }

    /**
     * 对比两个数据是否内容相同
     * @param object1
     * @param object2
     * @return boolean
     * @author yezhendong
     * @date 2020/4/24
     */
    private static boolean compareField(Object object1, Object object2) {
        if (object1 == null || "".equals(object1)) {
            return true;
        }

        if (object1.equals(object2)) {
            return true;
        }
        return false;
    }

    private static String formatValue(Object object, Field field) {
        String value = "";
        try {
            Object obj = field.get(object);
            if (obj == null){
                return "";
            }
            value = obj.toString();
            int v = Integer.parseInt(value);
            switch (field.getName()) {
                case "secretLevel": {
                    value = v == 1 ? "是" : "否";
                }
                break;
                case "editFilePurview": {
                    value = v == 0 ? "否" : "是";
                }
                break;
                case "mStatus": {
                    value = MeetingStatus.getNameByValue(v);
                }
                break;
                case "tStatus": {
                    value = MeetingTopicStatus.getNameByValue(v);
                }
                break;
                case "userStatus": {
                    value = UserStatus.getNameByValue(v);
                }
                break;
                case "encryptLevel": {
                    value = SpringContextUtil.getBean(ParamConfigSystemService.class).getMeetingEncryptName(v);
                }
                break;
                case "userSex": {
                    value = UserSex.getNameByCode(v);
                }
                break;
                default: break;
            }

        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            return value;
        }
        return value;
    }

    private static String formatStringValue(Field field , Object obj) {
        String value = "";
        try {
            value = obj.toString();
            int v = Integer.parseInt(value);
            switch (field.getName()) {
                case "secretLevel": {
                    value = v == 1 ? "是" : "否";
                }
                break;
                case "editFilePurview": {
                    value = v == 0 ? "否" : "是";
                }
                break;
                case "mStatus": {
                    value = MeetingStatus.getNameByValue(v);
                }
                break;
                case "tStatus": {
                    value = MeetingTopicStatus.getNameByValue(v);
                }
                break;
                case "userStatus": {
                    value = UserStatus.getNameByValue(v);
                }
                break;
                case "encryptLevel": {
                    value = SpringContextUtil.getBean(ParamConfigSystemService.class).getMeetingEncryptName(v);
                }
                break;
                case "userSex": {
                    value = UserSex.getNameByCode(v);
                }
                break;
                default: break;
            }

        } catch (NumberFormatException e) {
            return value;
        }
        return value;
    }

    private static String formatUserValue(Object object, Field field) {
        String value = "";
        try {
            Object obj = field.get(object);
            if (obj == null){
                return "";
            }
            value = obj.toString();
            int v = Integer.parseInt(value);
            switch (field.getName()) {
                case "encryptLevel": {
                    value = SpringContextUtil.getBean(ParamConfigSystemService.class).getUserEncryptName(v);
                }
                break;
            }
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            return value;
        }
        return value;
    }

}
