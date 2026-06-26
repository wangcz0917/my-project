package com.deskmedia.utils;

import com.deskmedia.vo.SysConst;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UserUtils {


    public static boolean checkContains(String username) {
        List<String> adminUsers = new ArrayList<>(Arrays.asList(SysConst.ADMIN_USERS.split(",")));
        if(adminUsers.contains(username)){
            return true;
        }
        return false;
    }


}
