package com.deskmedia.api.encrypt;

import com.deskmedia.base.ResultBean;
import com.deskmedia.filter.NoEncryption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;


@RestController
@RequestMapping("/encrypt")
public class EncryptApi {

    @Value("${encrypt.is-global-encrypt-decrypt:false}")
    public Boolean isGlobalEncryptDecrypt;

    @NoEncryption
    @PostMapping("/isGlobalEncryptDecrypt")
    @PermitAll
    public ResultBean isGlobalEncryptDecrypt() {
        return new ResultBean(isGlobalEncryptDecrypt);
    }
}
