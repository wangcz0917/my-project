package com.deskmedia.business.other.service;

import com.deskmedia.base.ResultBean;
import com.deskmedia.business.user.entity.Department;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public interface WechatQYUserService{

	//企业微信access_token获取
	String getAccessToken();
	//企业微信获取部门列表
	ResultBean departmentList(Integer department_id);
	//企业微信获取部门成员
	ResultBean userSimplelist(Integer department_id,Integer fetch_child );

	//同步企业微信组织架构
	ResultBean userInfoSyncQywechat(String UserId);
	//保存部门
	Boolean ADDPst(Department department,int type);
	/**
	 * userId转openId
	 * @param userid user表userCode字段
	 * @return
	 */
	String getOpenId(String userid);
	//企业微信回调验证方法
	ResultBean whenQywechatVali(HttpServletRequest request, HttpServletResponse response);
	//企业微信回调方法实现
	ResultBean whenQywechatChange(HttpServletRequest request);
}
