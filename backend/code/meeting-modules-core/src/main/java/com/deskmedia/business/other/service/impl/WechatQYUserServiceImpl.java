package com.deskmedia.business.other.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ResultBean;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.other.service.WechatQYUserService;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.Department;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.entity.UserDepartmentRel;
import com.deskmedia.business.user.mapper.DepartmentMapper;
import com.deskmedia.business.user.mapper.UserDepartmentRelMapper;
import com.deskmedia.business.user.mapper.UserMapper;
import com.deskmedia.business.user.service.DepartmentService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.enumer.qywechat.QYwechatEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.MD5Utils;
import com.deskmedia.wecom.WXBizMsgCrypt;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Service
public class WechatQYUserServiceImpl implements WechatQYUserService {

    @Autowired
    private UserService userService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private DepartmentMapper departmentMapper;
    @Autowired
    private LogCenterService logCenterService;
    @Autowired
    private UserDepartmentRelMapper userDepartmentRelMapper;
    @Autowired
    private CacheService cacheService;
    @Autowired
    private FileUtils fileUtils;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Value("${upload.root}")
    private String uploadRoot;

    @Override
    public String getAccessToken() {
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        String tokenCacheName = contextTenant.getPkid()+QYwechatEnum.TOKEN.getCode();
        synchronized (this){
            Object cacheToken = cacheService.get(tokenCacheName);
            if(cacheToken != null){
                return cacheToken.toString();
            }
        }

        TenantParamConfig.WeComConfig weComConfig = JSONObject.parseObject(paramConfigBusinessService.findValueOrEnumDefault(contextTenant.getPkid(), TenantParamConfig.WECOM_APPLICATION_CONFIG), TenantParamConfig.WeComConfig.class);
        String corpId = weComConfig.getCorpId();
        String secret = weComConfig.getSecret();
        Map<String, Object> parameters = new HashMap<String, Object>();
        parameters.put("corpid",corpId);
        parameters.put("corpsecret",secret);
        String result =  HttpUtil.get(TenantParamConfig.WeComConfig.INTERFACE_REQUIR + TenantParamConfig.WeComConfig.INTERFACE_TOKEN,parameters);
        JSONObject res = (JSONObject) JSON.parse(result);
        if(res.get("errcode").toString().equals(QYwechatEnum.ERRORCODE0.getCode()) ){
            String accessToken = String.valueOf(res.get("access_token"));
            cacheService.set(tokenCacheName, accessToken,7200);
            return accessToken;
        }else{
            throw new OtherException("获取token失败，"+res.get("errmsg"));
        }
    }
    @Override
    public ResultBean departmentList(Integer department_id) {
        Map<String, Object> parameters = new HashMap<String, Object>();
        parameters.put("id",department_id);
        parameters.put("access_token",getAccessToken());
        String result =  HttpUtil.get(TenantParamConfig.WeComConfig.INTERFACE_REQUIR + TenantParamConfig.WeComConfig.INTERFACE_DEPARTMENT_LIST,parameters);
        JSONObject res = (JSONObject) JSON.parse(result);
        if(!res.get("errcode").toString().equals(QYwechatEnum.ERRORCODE0.getCode()) ){
            if(res.get("errcode").toString().equals(QYwechatEnum.ERRORCODE42001.getCode())){
                //access_token过期
                getAccessToken();
                return departmentList(department_id);
            }
            throw new OtherException("获取部门成员失败，"+res.get("errmsg"));
        }
        return new ResultBean(res.get("department"));
    }
    @Override
    public ResultBean userSimplelist(Integer department_id,Integer fetch_child ) {
        Map<String, Object> parameters = new HashMap<String, Object>();
        if(StringUtils.isEmpty(department_id)){
            throw new OtherException("department_id不能为空");
        }
        parameters.put("department_id",department_id);
        parameters.put("fetch_child",fetch_child);
        parameters.put("access_token",getAccessToken());
        String result =  HttpUtil.get(TenantParamConfig.WeComConfig.INTERFACE_REQUIR+TenantParamConfig.WeComConfig.INTERFACE_USER_LIST,parameters);
        JSONObject res = (JSONObject) JSON.parse(result);
        if(!res.get("errcode").toString().equals(QYwechatEnum.ERRORCODE0.getCode()) ){
            if(res.get("errcode").toString().equals(QYwechatEnum.ERRORCODE42001.getCode())){
                //access_token过期
                getAccessToken();
                return userSimplelist( department_id, fetch_child );
            }
            throw new OtherException("获取部门成员失败，"+res.get("errmsg"));
        }
        return new ResultBean(res.get("userlist"));
    }
    @Override
    public String getOpenId(String userid) {
        Map<String, Object> parameters = new HashMap<String, Object>();
        String accessToken = getAccessToken();
        parameters.put("access_token",accessToken);
        parameters.put("userid",userid);
        String result = HttpUtil.post(TenantParamConfig.WeComConfig.INTERFACE_REQUIR + TenantParamConfig.WeComConfig.INTERFACE_CONVERT_TO_OPENID + "?access_token="+accessToken+"&userid="+userid,JSON.toJSONString(parameters));
        JSONObject res = (JSONObject) JSON.parse(result);
        if(!res.get("errcode").toString().equals(QYwechatEnum.ERRORCODE0.getCode()) ){
            if(res.get("errcode").toString().equals(QYwechatEnum.ERRORCODE42001.getCode())){
                //access_token过期
                getAccessToken();
                return getOpenId(userid);
            }
            //openid没有的不要报错终止了，可能未绑定微信或未关注微工作台
            log.warn("企业微信接口调用开始-----获取userId转openId：{} ",res.get("errmsg"));
            //throw new OtherException("获取openid失败，"+res.get("errmsg"));
            return null;
        }
        return (res.get("openid")).toString();
    }
    @Override
    public ResultBean userInfoSyncQywechat(String UserId) {
        ResultBean result = null;
        //部门map
        Map<String,Object> map=new HashMap<String,Object>();
        String access_token = getAccessToken();
        if(access_token == null){
            //access_token获取
            getAccessToken();
        }
        log.debug("企业微信接口调用开始-----获取access_token获取：{} ",access_token);
        ResultBean res = departmentList(null);
        JSONArray da = JSONArray.parseArray(JSON.toJSONString(res.getData()));
        //人员array
        JSONArray ds = new JSONArray();
        if(da.size()>0){
            //删除所有组织
            departmentService.clearDepartment();
            //删除所有组织用户关联
            userDepartmentRelMapper.clearUserDepartmentRel();
        }
        //获取所有存在的部门
        String qy_all_department_ids=",";
        for (int i = 0; i < da.size(); i++) {
            Object id =  da.getJSONObject(i).get("id");
            if(id==null) {
                throw new OtherException("获取部门成员失败，接口数据有误！");
            }
            qy_all_department_ids+=(id+",");
        }
        //开始处理部门
        for (int i = 0; i < da.size(); i++) {
            JSONObject jb = da.getJSONObject(i);
            Object pid = jb.get("parentid");
            if(pid==null){
                throw new OtherException("获取部门成员失败，接口数据有误！");
            }else{
                //父id不在所有已有id内，即该部门为根部门
                if(qy_all_department_ids.indexOf(","+ pid +",")<0){
                    //根部门
                    result=userSimplelist(Integer.valueOf(jb.get("id").toString()),1);
                    //需要执行插入功能的对象
                    ds.addAll(JSONArray.parseArray(JSON.toJSONString(result.getData())));
                    log.debug("企业微信接口调用进行中-----获取根目录部门下的成员-----根部门：{}；成员：{} ",jb.get("name").toString(),JSON.toJSONString(result.getData()));
                }
            }
            createOrChange_department(jb,false);
            map.put("user"+jb.get("id").toString(),jb);
        }
        //map存放返回查看的信息
        map.put("usert_list",ds);
        map.put("department_list",da);
        //职务没组织结构，暂时不需要加
        //开始处理人员
        String pkids="";
        for (int i = 0; i < ds.size(); i++){
            JSONObject jb = ds.getJSONObject(i);
            //插入或修改用户
            String pkid=createOrChange_user(jb);
            pkids+=(pkid+",");
        }
        if(pkids.length()>0) {
            pkids=pkids.substring(0,pkids.length()-1);
        }
        //最后将没有的User删除
        String ue=","+pkids+",";//",,"、",1,2,"
        //获取所有用户
        List<User> users = userMapper.findUserByDeptIds(new HashMap<String, String>(), true);
        List<String> users3=new ArrayList<>();
        for (User user:users) {
            //修改的人员名单中没有user，那么是需要清理的
            if(ue.indexOf(","+user.getPkid()+",")<0 && user.getUserType()!=1 && user.getUserType()!=2){
                users3.add(user.getPkid());
            }
        }
        //清理不符的用户
        userService.deleteByIds(users3);
        log.debug("企业微信接口调用结束-----将即不用保存也不用修改的人员删除：pkids：{} ，修改数量：{}",pkids,users3.size());
        map.put("updateUser",users3.size());
        map.put("updateUserIds",pkids);
        //记录操作
        save_logcenter(UserId,"企业微信组织架构拉取");
        return new ResultBean(map);
    }
    @Override
    public Boolean ADDPst(Department department,int type) {
        try {
            if (StringUtils.isEmpty(department.getParentId()) || Department.DEPARTMENT_TOP_ID.equals(department.getParentId())) {
                department.setParentId(Department.DEPARTMENT_TOP_ID);
                department.setPath("/");
                department.setDepth(1);
            } else {
                Department position1 = departmentService.getById(department.getParentId());
                if (position1 != null) {
                    department.setPath(position1.getPath() + department.getParentId() + "/");
                    department.setDepth(position1.getDepth() + 1);
                } else {
                    //没有父id数据，这个部门就是根目录
                    department.setParentId(Department.DEPARTMENT_TOP_ID);
                    department.setPath("/");
                    department.setDepth(1);
                    //throw new OtherException("无此id数据！");
                }
            }
            if(type==1){
                return departmentService.save(department);
            }else{
                return departmentService.updateById(department);
            }
        } catch (Exception e) {
            throw new OtherException("增加职位执行出错！", e);
        }
    }

    @Override
    public ResultBean whenQywechatVali(HttpServletRequest request, HttpServletResponse response) {
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        TenantParamConfig.WeComConfig weComConfig = JSONObject.parseObject(paramConfigBusinessService.findValueOrEnumDefault(contextTenant.getPkid(), TenantParamConfig.WECOM_APPLICATION_CONFIG), TenantParamConfig.WeComConfig.class);
        String receiveMessageToken = weComConfig.getReceiveMessageToken();
        String corpId = weComConfig.getCorpId();
        String receiveMessageAesKey = weComConfig.getReceiveMessageAesKey();

        try {
            WXBizMsgCrypt wxcpt = new WXBizMsgCrypt(receiveMessageToken, receiveMessageAesKey, corpId);
            // String sVerifyMsgSig = HttpUtils.ParseUrl("msg_signature");
            String sVerifyMsgSig = request.getParameter("msg_signature");
            // String sVerifyTimeStamp = HttpUtils.ParseUrl("timestamp");
            String sVerifyTimeStamp = request.getParameter("timestamp");
            // String sVerifyNonce = HttpUtils.ParseUrl("nonce");
            String sVerifyNonce = request.getParameter("nonce");
            // String sVerifyEchoStr = HttpUtils.ParseUrl("echostr");
            String sVerifyEchoStr = request.getParameter("echostr");
            //需要返回的明文
            String sEchoStr = wxcpt.VerifyURL(sVerifyMsgSig, sVerifyTimeStamp,sVerifyNonce, sVerifyEchoStr);
            System.out.println("verifyurl echostr: " + sEchoStr);
            OutputStream out = response.getOutputStream();
            try {
                //必须要返回解密之后的明文
                if (StringUtils.isEmpty(sEchoStr)) {
                    System.out.println("URL验证失败");
                } else {
                    System.out.println("URL验证继续!");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            out.write(sEchoStr.getBytes());
            out.flush();
            out.close();
            System.out.println("验证成功!");
        }catch (Exception e){
            throw new OtherException("创建接收企业微信对象出错！", e);
        }
        return new ResultBean();
    }

    @Override
    public ResultBean whenQywechatChange(HttpServletRequest request) {
        Tenant contextTenant = SystemContextHelper.getContextTenant();
        TenantParamConfig.WeComConfig weComConfig = JSONObject.parseObject(paramConfigBusinessService.findValueOrEnumDefault(contextTenant.getPkid(), TenantParamConfig.WECOM_APPLICATION_CONFIG), TenantParamConfig.WeComConfig.class);
        String receiveMessageToken = weComConfig.getReceiveMessageToken();
        String corpId = weComConfig.getCorpId();
        String receiveMessageAesKey = weComConfig.getReceiveMessageAesKey();

        ResultBean res=null;
        try {
            InputStream inputStream = request.getInputStream();
            String sPostData = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
            WXBizMsgCrypt wxcpt = new WXBizMsgCrypt(receiveMessageToken,receiveMessageAesKey, corpId);
            // String sVerifyMsgSig = HttpUtils.ParseUrl("msg_signature");
            String sVerifyMsgSig = request.getParameter("msg_signature");
            // String sVerifyTimeStamp = HttpUtils.ParseUrl("timestamp");
            String sVerifyTimeStamp = request.getParameter("timestamp");
            // String sVerifyNonce = HttpUtils.ParseUrl("nonce");
            String sVerifyNonce = request.getParameter("nonce");
            // String sVerifyEchoStr = HttpUtils.ParseUrl("echostr");
            String sVerifyEchoStr = request.getParameter("echostr");
            //解密
            String sMsg = wxcpt.DecryptMsg(sVerifyMsgSig, sVerifyTimeStamp, sVerifyNonce, sPostData);
            //将post数据转换为map
            Map<String, String> dataMap = wxcpt.parseXML(sMsg);
            System.out.println("回调数据："+dataMap);
            //然后去操作你的业务逻辑
            String event= dataMap.get("changetype");
            switch (event){
                case "create_user":
                    log.debug("企业微信回调进行中-----开始保存人员(下列修改请忽略)：{}，userCode：{} ",dataMap,dataMap.get("userid"));
                case "update_user":
                    log.debug("企业微信回调进行中-----开始修改人员：{}，userCode：{} ",dataMap,dataMap.get("userid"));
                    String skey=QYwechatEnum.USERCACHE.getCode()+dataMap.get("userid");
                    String uskey = cacheService.get(skey) == null ? null : cacheService.get(skey).toString();
                    if(uskey==null) {
                        cacheService.set(skey,dataMap.get("userid"),60);
                        dataMap.put("pkid", createOrChange_user(dataMap));
                        cacheService.del(skey);
                    }
                    res=new ResultBean(dataMap);
                    break;
                case "delete_user":
                    log.debug("企业微信回调进行中-----开始删除人员：{}，userCode：{} ",dataMap,dataMap.get("userid"));
                    dataMap.put("pkid", remove_user(dataMap));
                    break;
                case "create_party":
                    log.debug("企业微信回调进行中-----开始添加部门(下列修改请忽略)：{}，pkid：{} ",dataMap,dataMap.get("id"));
                case "update_party":
                    log.debug("企业微信回调进行中-----开始修改部门：{}，pkid：{} ",dataMap,dataMap.get("id"));
                    String dkey=QYwechatEnum.DEPARTMENTCACHE.getCode()+dataMap.get("id");
                    String dskey = cacheService.get(dkey) == null ? null : cacheService.get(dkey).toString();
                    if(dskey==null) {
                        cacheService.set(dkey,dataMap.get("id"),60);
                        dataMap.put("pkid", createOrChange_department(dataMap, true));
                        cacheService.del(dkey);
                    }
                    break;
                case "delete_party":
                    log.debug("企业微信回调进行中-----开始删除部门：{}，userCode：{} ",dataMap,dataMap.get("id"));
                    dataMap.put("pkid", remove_department(dataMap));
                    break;
                default:
                    break;
            }
            //记录操作
            save_logcenter(null,"企业微信回调："+event,"ThirdBack");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return res;
    }
    //企业微信-人员新增or修改
    public String createOrChange_user(Map<String, String> jb){
        String js = JSONObject.toJSONString(jb);
        return createOrChange_user((JSONObject) JSON.parse(js));
    }
    //企业微信-人员新增or修改
    public String createOrChange_user(JSONObject jb){
        List<User> userlist = userMapper.findListByUserCode(jb.get("userid").toString());
        User user = new User();
        if(userlist.size()==1){
            user=userlist.get(0);
        }
        if(userlist.size()>1){
            throw new OtherException("回调失败："+jb.get("userid")+"重复！");
        }
        if(jb.get("gender")!=null) user.setUserSex(Integer.valueOf(jb.get("gender").toString()));
        if(jb.get("mobile")!=null) user.setPhone(jb.get("mobile").toString());
        if(jb.get("avatar")!=null) {
            //保存
            try {
                //删除旧头像(删除失败不要保存 jb.get("avatar").toString())
                try{
                    if(user.getAvatarPath()!=null && !"".equals(user.getAvatarPath())) {
                        fileUtils.delete(uploadRoot+user.getAvatarPath());
                    }
                }catch (Exception e){}
                //保存新头像
                //InputStream inputStream = new FileInputStream(new File(jb.get("avatar").toString()));
                String path=FilePathEnum.user_avatar_path.getValue()+FileUtils.getFileName("jpg");
                fileUtils.saveFile(jb.get("avatar").toString(), uploadRoot+path);
                user.setAvatarPath(path);
            }catch (Exception e){
                user.setAvatarPath(jb.get("avatar").toString());
            }
        }
        if(jb.get("userid")!=null) user.setUserCode(jb.get("userid").toString());
        if(jb.get("status")!=null) {
            int state=Integer.valueOf(jb.get("status").toString());
            //企业微信过来的，转换一下
            if(state==4) state=1;
            user.setUserStatus(state);
        }
        if(jb.get("name")!=null) user.setUserName(jb.get("name").toString());
        if(jb.get("alias")!=null) user.setNickname(jb.get("alias").toString());
        if(jb.get("position")!=null) user.setUserRank(jb.get("position").toString());
        if(jb.get("email")!=null) user.setEmail(jb.get("email").toString());
        if(jb.get("department")!=null){
            String departmentStr=jb.get("department").toString();
            if(departmentStr!=null && !departmentStr.trim().equals("") && departmentStr.trim().length()>0){
                user.setDpts(departmentStr);
            }else{
                user.setDpts("");
            }
        }
        //企业名默认取配置
        user.setEncryptLevel(5);//暂设为5非密
        user.setGrouprank("");
        user.setUserPwd(MD5Utils.md5(StrUtil.isEmpty(user.getUserPwd()) ? paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.USER_DEFAULT_PASSWORD) : user.getUserPwd()));
        String pkid=userService.savenormalUser(user).getPkid();
        //返回处理字段isleader、is_leader_in_dept
        //如果是主管，还要再做一步处理
        if(jb.get("isleader")!=null && jb.get("isleader").toString().equals("1")) {
            List<Department> departmentlist = departmentMapper.getDeptList();
            JSONArray jd=JSONArray.parseArray(jb.get("department").toString());
            JSONArray jl=JSONArray.parseArray(jb.get("is_leader_in_dept").toString());
            String ids=",";
            int id,isleader;

            String did;
            for (int i = 0; i < jd.size(); i++) {
                id=jd.getInteger(i);
                isleader=jl.getInteger(i);
                if(isleader==1){
                    ids+=(id+",");
                }
            }
            //有需要保存的部门
            if(!",".equals(ids)){
                for (int i = 0; i < departmentlist.size(); i++) {
                    Department dep=departmentlist.get(i);
                    did=dep.getPkid();
                    if(ids.indexOf(","+did+",")>-1){
                        dep.setDirectorId(pkid);
                        departmentMapper.updateById(dep);
                    }
                }
            }
        }
        log.debug("企业微信接口调用进行中-----开始保存和修改人员：{}，pkid：{} ",user,pkid);
        return pkid;
    }
    //企业微信-人员删除
    public String remove_user(Map<String, String> jb){
        List<User> userlist = userMapper.findListByUserCode(jb.get("userid"));
        List<String> users3=new ArrayList<>();
        String pkids="";
        for (User user:userlist) {
            users3.add(user.getPkid());
            pkids+=(user.getPkid()+",");
            if(user.getAvatarPath()!=null && !"".equals(user.getAvatarPath())) {
                //删除头像
                try {
                    fileUtils.delete(uploadRoot+user.getAvatarPath());
                }catch (Exception e){

                }
            }
        }
        if(pkids.length()>0) pkids=pkids.substring(0,pkids.length()-1);
        //需要删除的用户
        userService.deleteByIds(users3);
        return pkids;
    }
    //企业微信-部门新增or修改
    public String createOrChange_department(Map<String, String> jb,boolean isneedFind){
        String js = JSONObject.toJSONString(jb);
        return createOrChange_department((JSONObject) JSON.parse(js),isneedFind);
    }
    //企业微信-部门新增or修改
    public String createOrChange_department(JSONObject jb,boolean isneedFind){
        Department department=new Department();
        if(jb.get("id")!=null) {
            department.setPkid(jb.get("id").toString());
        }else{
            throw new OtherException("回调失败：企业微信回传数据有误！");
        }
        Department ds=null;
        if(isneedFind){
            ds=departmentService.getById(department.getPkid());
            if(ds!=null) department=ds;
        }
        if(jb.get("name")!=null) department.setName(jb.get("name").toString());
        if(jb.get("parentid")!=null) department.setParentId(jb.get("parentid").toString());
        if(jb.get("order")!=null) department.setSort(Integer.valueOf(jb.get("order").toString()));
        if(ds!=null){
            //修改
            ADDPst(department,0);
        }else{
            ADDPst(department,1);
        }
        return department.getPkid();
    }
    //企业微信-部门删除
    public String remove_department(Map<String, String> jb){
        if(jb.get("id")!=null) {
            Department ds = departmentService.getById(jb.get("id"));
            if(ds!=null){
                //删除部门
                departmentService.removeById(ds);
                //删除组织用户关联
                userDepartmentRelMapper.deleteById(ds.getPkid());
                UserDepartmentRel udr=new UserDepartmentRel();
                udr.setDepartmentId(ds.getPkid());
                userDepartmentRelMapper.deleteBydptid(udr);
            }
        }else{
            throw new OtherException("回调失败：企业微信回传数据有误！");
        }
        return jb.get("id");
    }
    //记录操作信息
    public void save_logcenter(String userId,String message){
        // 记录操作信息到日志表
        save_logcenter(userId,message,"System");
    }
    //记录操作信息
    public void save_logcenter(String userId,String message,String source_module){
        // 记录操作信息到日志表
        LogCenter logCenter = new LogCenter();
        logCenter.setSourceModule(source_module);
        logCenter.setLogLevel(LogLevel.info.getValue());
        logCenter.setLogEvent(LogEvent.other.getValue());
        logCenter.setLogTitle("企业微信服务");
        logCenter.setLogData(message);
        logCenter.setOperateUserId(userId);
        logCenter.setCreateTime(new Date());
        logCenterService.save(logCenter);
    }


}
