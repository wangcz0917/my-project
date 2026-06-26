package com.deskmedia.api.external;

import cn.hutool.core.codec.Base64Decoder;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.entity.LicenseVerifyParam;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.license.LicenseVerify;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;
import java.io.File;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


/**
 * Created with IntelliJ IDEA.
 * Description:  会议对接接口
 *
 * @Author:zhouxiong
 * @Date:2022年6月16日16:47:36
 */
@Slf4j
@RestController
@RequestMapping("/external")
public class ExternalLoginApi extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(ExternalLoginApi.class);

    @Autowired
    private UserService userService;

    @Autowired
    private LogCenterService logCenterService;

    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private PasswordEncoder passwordEncoder;


    @Value("${upload.root}")
    private String uploadRoot;





    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;


    /**
     * 获取会议列表
     *
     * @return
     * @author zhouxiong
     * @date 2022/6/16
     */
    @PostMapping("/login")
    @PermitAll
    public ResultBean login(@RequestBody JSONObject params) {

        logger.info("OA登录接口传入参数：" + params);

        long differDay = 0;

        try {

            LicenseVerifyParam param = new LicenseVerifyParam();

            //公钥别名
            param.setPublicAlias(ConstKit.LICENSE_PUBLIC_ALIAS);
            //公钥密码
            param.setStorePass(ConstKit.LICENSE_STORE_PASS);
            //公钥文件
            param.setPublicKeysStorePath(uploadRoot + FilePathEnum.license_public_keys_file_path.getValue());
            //授权文件
            param.setLicensePath(uploadRoot + FilePathEnum.license_private_keys_file_path.getValue());
            //下载临时文件到本地
            if (minioEnabled) {
                String publicKeysPath = uploadRoot + FilePathEnum.license_public_keys_file_path.getValue();
                String licensesPath = uploadRoot + FilePathEnum.license_private_keys_file_path.getValue();
                fileUtils.downMinioFile(publicKeysPath);
                fileUtils.downMinioFile(licensesPath);
            }
            LicenseVerify licenseVerify = new LicenseVerify();

            //校验证书是否有效
            Map<String, Object> verifyResult = licenseVerify.verify(param);

            //验证结果
            boolean result = MapUtil.getBool(verifyResult, "result");

            //到期时间
            Date expiryTime = MapUtil.get(verifyResult, "expiryTime", Date.class);
            if (!result) {

                return new ResultBean().setMsg("您的授权无效，请核查服务器是否取得授权或重新申请授权").setCode(ConstKit.LICENSE_ERROR_CODE);
            }

            //计算到期时间差 如果到期事件为空表示 无限期
            differDay = expiryTime == null ? Integer.MAX_VALUE : DateUtil.between(new Date(), expiryTime, DateUnit.DAY, false);

            if (differDay < 0) {

                return new ResultBean().setMsg("您的授权无效，请核查服务器是否取得授权或重新申请授权").setCode(ConstKit.LICENSE_ERROR_CODE);
            }

            // 授权有期限时检查服务器时间是否被回滚
            if (expiryTime != null) {
                LogCenter logCenter = logCenterService.getRecentLoginLog();
                Date nowDate = new Date();
                // 24小时的毫秒数
                long plusTime = 86400000;
                //上一次登录在期限前24小时之外可以随意修改时间
                if (logCenter != null && logCenter.getCreateTime().getTime() + plusTime > expiryTime.getTime() && logCenter.getCreateTime().getTime() > (nowDate.getTime() + 1000)) {
                    return new ResultBean().setMsg("服务器时间不正确，请设置正确").setCode(ConstKit.LICENSE_ERROR_CODE);
                }
            }


        } catch (Exception e) {
            throw new OtherException("授权验证失败", e);
        }

        String userName = params.getString("userName");
        String password = params.getString("password");

        password = Base64Decoder.decodeStr(password);

        userName = Base64Decoder.decodeStr(userName);

        if (StrUtil.isEmpty(userName)) {

            throw new OtherException("请输入用户名");
        }

        if (StrUtil.isEmpty(password)) {

            throw new OtherException("请输入密码");
        }

        String token;

        String msg;

        try {

            UserDetails userDetails = userDetailsService.loadUserByUsername(userName);
            if (!passwordEncoder.matches(password, userDetails.getPassword())) {
                throw new OtherException("密码不正确");
            }
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            String userCode = userDetails.getUsername();
            User user = userService.findOneByUserCode(userCode);
            Map<String, Object> claims = new HashMap<>();
            claims.put("sub", userDetails.getUsername());
            claims.put("id", user.getPkid());
            claims.put("created", new Date());
            token = JwtUtils.generateToken(claims);

            if (StringUtils.isNotBlank(token)) {

                JSONObject info = new JSONObject();

                info.put("authCode", token);
                info.put("userName", user.getNickname());
                info.put("userId", user.getPkid());
                info.put("avatar", user.getAvatarPath());
                // 把过期时间也传过去
                info.put("deadLine", differDay);

                return new ResultBean(info);

            } else {
                throw new OtherException("登录失败");
            }

        } catch (OtherException e) {
            msg = e.getMessage();
        } catch (UsernameNotFoundException usernameNotFoundException) {
            msg = usernameNotFoundException.getMessage();
        } finally {
            if (minioEnabled) {
                File exfile = new File(uploadRoot + FilePathEnum.license_public_keys_file_path.getValue());
                File newFile = new File(uploadRoot + FilePathEnum.license_private_keys_file_path.getValue());
                if (exfile.isFile() && exfile.exists()) {
                    exfile.delete();
                }
                if (newFile.isFile() && newFile.exists()) {
                    newFile.delete();
                }
            }
        }

        throw new OtherException(msg);
    }

}

