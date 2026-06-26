package com.deskmedia.auth;

import com.deskmedia.base.ConstKit;
import com.deskmedia.entity.LicenseVerifyParam;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.license.LicenseVerify;
import com.deskmedia.utils.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

/**
 * 在项目启动时安装证书
 */
@Component
public class LicenseCheckListener implements ApplicationListener<ContextRefreshedEvent> {

    private static final Logger logger = LoggerFactory.getLogger(LicenseCheckListener.class);

    @Value("${upload.root}")
    private String uploadRoot;




    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {

        ApplicationContext context = event.getApplicationContext().getParent();

        if(context == null){

            logger.info("++++++++ 开始安装证书 ++++++++");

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
            //安装证书
            licenseVerify.install(param);

            logger.info("++++++++ 证书安装结束 ++++++++");
        }
    }
}
