package com.deskmedia.component;

import com.deskmedia.utils.MD5Utils;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * spring security 采用MD5方式进行密码加密
 *
 * @author hjh
 */
public class MD5PasswordEncoder implements PasswordEncoder {
    @Override
    public String encode(CharSequence charSequence) {
        return MD5Utils.md5(charSequence.toString());
    }

    @Override
    public boolean matches(CharSequence charSequence, String s) {
        return MD5Utils.checkpw(charSequence.toString(), s);
    }
}
