package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;
import com.deskmedia.base.ConstKit;
import com.deskmedia.utils.EnumInfoUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 平板系统
 *
 * @Author:yuanlx
 * @Date:2023/2/3 11:01
 */
public enum RunningSystemVersion implements BaseEnum<String, Integer> {


    HARMONYOS(1, "鸿蒙", ConstKit.HEM_SETTING_FLAG),
    HONOR(2, "荣耀",ConstKit.HON_SETTING_FLAG),
    LENOVO(4, "联想",ConstKit.LEN_SETTING_FLAG);

    Integer value;
    String name;
    String code;

    RunningSystemVersion(Integer value, String name, String code) {
        this.value = value;
        this.name = name;
        this.code = code;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public RunningSystemVersion setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public RunningSystemVersion setName(String name) {
        this.name = name;
        return this;
    }

    public String getCode() { return code; }

    public RunningSystemVersion setCode(String code) {
        this.code = code;
        return this;
    }

    //按位于计算相同位，获取数字由哪几个数字相加
    public static List<Integer> getCombinationValuesByBitwise(Integer num){
        List<Integer> runningSystems = new ArrayList<>();
        if(num == null){
            return runningSystems;
        }
        EnumInfoUtils.getEnums(RunningSystemVersion.class).forEach(runningSystemVersion -> {
            int runningSystemValue = runningSystemVersion.getValue();
            if((num & runningSystemValue) == runningSystemValue){
                runningSystems.add(runningSystemValue);
            }
        });
        return runningSystems;
    }

    //按位于计算相同位，获取数字相加值的enum名称
    public static List<String> getCombinationNamesByBitwise(Integer num){
        List<String> runningSystems = new ArrayList<>();
        if(num == null){
            return runningSystems;
        }
        EnumInfoUtils.getEnums(RunningSystemVersion.class).forEach(runningSystemVersion -> {
            int runningSystemValue = runningSystemVersion.getValue();
            if((num & runningSystemValue) == runningSystemValue){
                runningSystems.add(runningSystemVersion.getName());
            }
        });
        return runningSystems;
    }

    //按位于计算相同位，获取数字相加值的enum字符串
    public static List<String> getCombinationCodesByBitwise(Integer num){
        List<String> runningSystems = new ArrayList<>();
        if(num == null){
            return runningSystems;
        }
        EnumInfoUtils.getEnums(RunningSystemVersion.class).forEach(runningSystemVersion -> {
            int runningSystemValue = runningSystemVersion.getValue();
            if((num & runningSystemValue) == runningSystemValue){
                runningSystems.add(runningSystemVersion.getCode());
            }
        });
        return runningSystems;
    }

    //计算传入值是由那几个数字相加（比按位与通用）
    private static List<Integer> getCombinationByFor(Integer num) {
        //定义初始值
        int len = RunningSystemVersion.values().length;
        int[] arr = new int[len];
        for (int i = 0; i < len; i++) {
            arr[i] = RunningSystemVersion.values()[i].getValue();
        }
        //返回值
        List<Integer> getNums = new ArrayList<>();
        if(num == null){
            return getNums;
        }
        for (int i = 0; i < arr.length; i++) {
            //获取当前循环第I个参数
            int all = arr[i];
            getNums = new ArrayList();
            getNums.add(arr[i]);
            //从后往前遍历
            for (int j = arr.length-1; j > i; j--) {
                //参数大于规定数值
                if (arr[j] > num) {
                    continue;
                }
                //两个参数相加大于规定数值
                if ((all+arr[j]) > num) {
                    //将all置为初始状态
                    all = arr[i];
                    getNums = new ArrayList();
                    getNums.add(arr[i]);
                    continue;
                }
                //参数相加
                all += arr[j];
                getNums.add(arr[j]);
                if (all == num) {
                    return getNums;
                }
            }
        }
        return getNums;
    }
}
