package com.deskmedia.api.QyWechat;


import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.other.service.WechatQYUserService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@RestController
@RequestMapping("qywechat")
public class QyWechatServerApi extends BaseApi {

	/** 常量 */
	private static final String ENC_TYPE = "aes";
	/** 常量 */

	@Autowired
	private WechatQYUserService wechatQYUserService;
	/**
	 * 企业微信组织架构拉取
	 */
	@ApiOperation(value="获取用户企业微信信息并同步到本地")
	@PostMapping("interface/qywechatinfo")
	public ResultBean getUserInfoFromQywechat() {
		return wechatQYUserService.userInfoSyncQywechat(currSysUser().getPkid());
	}
	/**
	 * 企业微信通讯录URL路径校验
	 */
	@ApiOperation(value="接收企业微信验证URL的请求")
	@GetMapping(value = "callback/qywechatreceive")
	@PermitAll
	public ResultBean whenQywechatVali(HttpServletRequest request,HttpServletResponse response) {
		System.out.println("验证接通了。。。。。。。。。。。。");
		return wechatQYUserService.whenQywechatVali(request,response);
	}
	/**
	 * 企业微信通讯录变更回调方法
	 */
	@ApiOperation(value="接收企业微信发回的通讯录变更，同步处理本地数据")
	@ResponseBody
	@PostMapping(value = "callback/qywechatreceive")
	@PermitAll
	public ResultBean whenQywechatChange(HttpServletRequest request) {
		System.out.println("回调接通了。。。。。。。。。。。。");
		return wechatQYUserService.whenQywechatChange(request);
	}
}
