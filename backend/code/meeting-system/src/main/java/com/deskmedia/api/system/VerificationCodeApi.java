package com.deskmedia.api.system;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.enumer.config.SystemParamConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;

@RestController
@RequestMapping("/verify")
public class VerificationCodeApi {

    @Value("${upload.url}")
    private String uploadUrl;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    /**
     * 获取验证码配置
     * @return
     */
    @PostMapping("/getVerify")
    @PermitAll
    public ResultBean getVerificationCodeSetting(){

        String verificationCodeConfig = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.VERIFICATION_CODE);
        JSONObject result = new JSONObject();
        result.put("value", verificationCodeConfig);
        // 设置后台访问ip地址
        result.put("uploadUrl", uploadUrl);
        return new ResultBean(result);
    }
}
