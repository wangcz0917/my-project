package com.deskmedia.base;

import com.deskmedia.exception.UnauthorizedException;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/error")
public class ErrorApi {

    /**
     * Created with IntelliJ IDEA.
     * Description: 未授权
     *
     * @Author:chenjiacheng
     * @Date:2018/8/24 15:58
     */
    @RequestMapping("/unauthorized")
    public void unauthorized() {

        throw new UnauthorizedException("未授权");
    }
}
