package com.deskmedia.api.mqtt;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mqtt.entity.*;
import com.deskmedia.business.mqtt.service.*;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.BorrowReturnRegisterService;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.StringTools;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

/**
 * 可立控业务控制
 *
 * @author : yuanlingxiang 2023/4/10 9:00
 * @version : v1.0.0
 */
@RestController
@RequestMapping("klk")
@SuppressWarnings("raytypes")
public class KlkController extends BaseApi {

    @Autowired
    private IMqttUserGroupService imqttUserGroupService;

    @Autowired
    private IMqttUserGroupRelService imqttUserGroupRelService;

    @Autowired
    private IMqttABSituationService imqttABSituationService;

    @Autowired
    private IMqttABSituationNodeService imqttABSituationNodeService;

    @Autowired
    private IMqttMdmGroupService imqttMdmGroupService;
    @Autowired
    private IMqttNodeService imqttNodeService;
    @Autowired
    private IMqttScanSafeService imqttScanSafeService;
    @Autowired
    private IMqttScanSafeGroupService imqttScanSafeGroupService;
    @Autowired
    private IMqttScanSafeGroupRelService imqttScanSafeGroupRelService;
    @Autowired
    private IMqttABSituationScanSafeService imqttABSituationScanSafeService;
    @Autowired
    private BorrowReturnRegisterService borrowReturnRegisterService;

    /**
     * Created with IntelliJ IDEA.
     * Description: 人员分组列表
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/10 16:04
     */
    //@Log(title = "人员分组列表", event = LogEvent.search, module = "IMqttUserGroup")
    @PostMapping("/imqttUserGroupList")
    public ResultBean findIMqttUserGroupList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        if ((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        // 设置返回数据
        return new ResultBean(imqttUserGroupService.findIMqttUserGroupPage(params, pageNo, pageSize));
    }

    /**
     * Description: 保存人员分组
     */
    //@Log(title = "保存人员分组", event = LogEvent.save, module = "IMqttUserGroup")
    @PostMapping("/saveIMqttUserGroup")
    public ResultBean saveIMqttUserGroup(@RequestBody IMqttUserGroup imqttUserGroup) {
        if (imqttUserGroup != null && StringUtils.isNotEmpty(imqttUserGroup.getName())) {
//            IMqttUserGroup imqttUserGroupTemp = new IMqttUserGroup();
//            imqttUserGroupTemp.setName(imqttUserGroup.getName());
            IMqttUserGroup imqttUserGroupTemp = imqttUserGroupService.getOne(new LambdaQueryWrapperX<IMqttUserGroup>()
                    .eq(IMqttUserGroup::getName, imqttUserGroup.getName()));
            if (imqttUserGroupTemp == null) {
                //保存
                imqttUserGroupService.save(imqttUserGroup);
            }
        }
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 删除人员分组
     */
    //@Log(title = "删除人员分组", event = LogEvent.del, module = "IMqttUserGroup")
    @PostMapping("/deleteIMqttUserGroup")
    public ResultBean deleteIMqttUserGroup(@RequestBody JSONObject params) {
        String ids = params.getString("deletes");
        imqttUserGroupService.deleteIMqttUserGroups(ids);
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 修改人员分组
     */
    //@Log(title = "修改人员分组", event = LogEvent.edit, module = "IMqttUserGroup")
    @PostMapping("/updateIMqttUserGroup")
    public ResultBean updateIMqttUserGroup(@RequestBody IMqttUserGroup imqttUserGroup) {
        if (imqttUserGroup != null) {
            if (StringUtils.isNotEmpty(imqttUserGroup.getName())) {
//                IMqttUserGroup imqttUserGroupTemp = new IMqttUserGroup();
//                imqttUserGroupTemp.setName(imqttUserGroup.getName());
                IMqttUserGroup imqttUserGroupTemp = imqttUserGroupService.getOne(new LambdaQueryWrapperX<IMqttUserGroup>()
                        .eq(IMqttUserGroup::getName, imqttUserGroup.getName()));
                if (imqttUserGroupTemp != null) {
                    imqttUserGroup.setName(null);
                }
            }
            //修改
            imqttUserGroupService.updateById(imqttUserGroup);
        }
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 人员分组关联列表
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/10 16:04
     */
    //@Log(title = "人员分组关联列表", event = LogEvent.search, module = "IMqttUserGroupRel")
    @PostMapping("/imqttUserGroupRelList")
    public ResultBean findIMqttUserRelGroupList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        if ((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        // 设置返回数据
        return new ResultBean(imqttUserGroupRelService.findIMqttUserGroupRelPage(params, pageNo, pageSize));
    }

    /**
     * Description: 保存人员分组关联
     */
    //@Log(title = "保存人员分组关联", event = LogEvent.save, module = "IMqttUserGroupRel")
    @PostMapping("/saveIMqttUserGroupRel")
    public ResultBean saveIMqttUserGroupRel(@RequestBody JSONObject params) {
        String groupId = params.getString("groupId");
        String nodeIds = params.getString("nodeIds");
        imqttUserGroupRelService.saveRelByGroupAndNodes(groupId, nodeIds);
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 删除人员分组关联
     */
    //@Log(title = "删除人员分组关联", event = LogEvent.del, module = "IMqttUserGroupRel")
    @PostMapping("/deleteIMqttUserGroupRel")
    public ResultBean deleteIMqttUserGroupRel(@RequestBody JSONObject params) {
        imqttUserGroupRelService.removeByIds(StringTools.convertString2List(params.getString("deletes")));
        // 设置返回数据
        return new ResultBean(0);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 场景列表
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/10 16:04
     */
    //@Log(title = "场景列表", event = LogEvent.search, module = "IMqttABSituation")
    @PostMapping("/imqttABSituationList")
    public ResultBean findIMqttABSituationList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        if ((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        //当前登录人员信息
        User user = currSysUser();
        //只能查看自己创建的场景
        params.put("userIds", new ArrayList<String>() {{
            add(user.getPkid());
        }});
        //每次查看前先设置过期场景状态
        imqttABSituationService.autoUnEffectiveSituation(true);
        // 设置返回数据
        return new ResultBean(imqttABSituationService.findIMqttABSituationPage(params, pageNo, pageSize));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取场景
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/15 16:04
     */
    //@Log(title = "获取场景", event = LogEvent.search, module = "IMqttABSituation")
    @PostMapping("/findSituation")
    public ResultBean findSituation(@RequestBody JSONObject params) {
        // 设置返回数据
        return new ResultBean(imqttABSituationService.getById(params.getString("pkid")));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 新增场景
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/11 16:04
     */
    //@Log(title = "新增场景", event = LogEvent.save, module = "IMqttABSituation")
    @PostMapping("/addSituation")
    public ResultBean addSituation(@RequestBody JSONObject params) {
        //当前登录人员信息
        User user = currSysUser();
        params.put("creator", user.getPkid());
        params.put("creatorName", user.getUserName());
        // 设置返回数据
        return imqttABSituationService.addSituation(params);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改场景
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/11 16:04
     */
    //@Log(title = "修改场景", event = LogEvent.edit, module = "IMqttABSituation")
    @PostMapping("/editSituation")
    public ResultBean editSituation(@RequestBody JSONObject params) {
        // 设置返回数据
        return imqttABSituationService.editSituation(params);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除场景
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/11 16:04
     */
    //@Log(title = "删除场景", event = LogEvent.del, module = "IMqttABSituation")
    @PostMapping("/deleteSituation")
    public ResultBean deleteSituation(@RequestBody JSONObject params) {
        String ids = params.getString("deletes");
        imqttABSituationService.deleteSituation(ids);
        // 设置返回数据
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 场景终端列表
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/10 16:04
     */
    //@Log(title = "场景终端列表", event = LogEvent.search, module = "IMqttABSituationNode")
    @PostMapping("/imqttABSituationNodeList")
    public ResultBean findIMqttABSituationNodeList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        if ((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        // 设置返回数据
        return new ResultBean(imqttABSituationNodeService.findIMqttABSituationNodePage(params, pageNo, pageSize));
    }

    /**
     * Description: 保存场景终端
     */
    //@Log(title = "保存场景终端", event = LogEvent.save, module = "IMqttABSituationNode")
    @PostMapping("/saveIMqttABSituationNode")
    public ResultBean saveIMqttABSituationNode(@RequestBody JSONObject params) {
        String situationId = params.getString("situation");
        String nodeIds = params.getString("nodeIds");
        imqttABSituationNodeService.saveRelBySituationAndNodes(situationId, nodeIds);
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 删除场景终端
     */
    //@Log(title = "删除场景终端", event = LogEvent.del, module = "IMqttABSituationNode")
    @PostMapping("/deleteIMqttABSituationNode")
    public ResultBean deleteIMqttABSituationNode(@RequestBody JSONObject params) {
        imqttABSituationNodeService.removeByIds(StringTools.convertString2List(params.getString("deletes")));
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 保存场景策略
     */
    //@Log(title = "保存场景策略", event = LogEvent.edit, module = "IMqttABSituation")
    @PostMapping("/saveIMqttABSituationMDM")
    public ResultBean saveIMqttABSituationMDM(@RequestBody JSONObject params) {
        String pkid = params.getString("pkid");
        String mdm = params.getString("hemSettingFlag");
        if (pkid == null || StringUtils.isEmpty(mdm)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        IMqttABSituation im = new IMqttABSituation();
        im.setPkid(pkid);
        im.setHemSettingFlag(mdm);
        imqttABSituationService.updateById(im);
        // 设置返回数据
        return new ResultBean(0);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: MDM分组列表
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/17 16:04
     */
    //@Log(title = "MDM分组列表", event = LogEvent.search, module = "IMqttMdmGroup")
    @PostMapping("/imqttMdmGroupList")
    public ResultBean findIMqttMdmGroupList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        if ((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        // 设置返回数据
        return new ResultBean(imqttMdmGroupService.findIMqttMdmGroupPage(params, pageNo, pageSize));
    }

    /**
     * Description: 保存MDM分组
     */
    //@Log(title = "保存MDM分组", event = LogEvent.save, module = "IMqttMdmGroup")
    @PostMapping("/saveIMqttMdmGroup")
    public ResultBean saveIMqttMdmGroup(@RequestBody IMqttMdmGroup imqttMdmGroup) {
        if (imqttMdmGroup != null && StringUtils.isNotEmpty(imqttMdmGroup.getName())) {
//            IMqttMdmGroup imqttMdmGroupTemp = new IMqttMdmGroup();
//            imqttMdmGroupTemp.setName(imqttMdmGroup.getName());
            IMqttMdmGroup imqttMdmGroupTemp = imqttMdmGroupService.getOne(new LambdaQueryWrapperX<IMqttMdmGroup>()
                    .eq(IMqttMdmGroup::getName, imqttMdmGroup.getName()));
            if (imqttMdmGroupTemp == null) {
                //保存
                imqttMdmGroupService.save(imqttMdmGroup);
            }
        }
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 删除MDM分组
     */
    //@Log(title = "删除MDM分组", event = LogEvent.del, module = "IMqttMdmGroup")
    @PostMapping("/deleteIMqttMdmGroup")
    public ResultBean deleteIMqttMdmGroup(@RequestBody JSONObject params) {
        String ids = params.getString("deletes");
        if (StringUtils.isNotEmpty(ids)) {
            imqttMdmGroupService.removeByIds(StringTools.convertString2List(ids));
        }
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 修改MDM分组
     */
    //@Log(title = "修改MDM分组", event = LogEvent.edit, module = "IMqttMdmGroup")
    @PostMapping("/updateIMqttMdmGroup")
    public ResultBean updateIMqttMdmGroup(@RequestBody IMqttMdmGroup imqttMdmGroup) {
        if (imqttMdmGroup != null) {
            if (StringUtils.isNotEmpty(imqttMdmGroup.getName())) {
//                IMqttMdmGroup imqttMdmGroupTemp = new IMqttMdmGroup();
//                imqttMdmGroupTemp.setName(imqttMdmGroup.getName());
                IMqttMdmGroup imqttMdmGroupTemp = imqttMdmGroupService.getOne(new LambdaQueryWrapperX<IMqttMdmGroup>()
                        .eq(IMqttMdmGroup::getName, imqttMdmGroup.getName()));
                //名字已存在，不修改
                if (imqttMdmGroupTemp != null) {
                    imqttMdmGroup.setName(null);
                }
            }
            //修改
            imqttMdmGroupService.updateById(imqttMdmGroup);
        }
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 验证终端是否可以删除
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/24 16:04
     */
    //@Log(title = "验证终端是否可以删除", event = LogEvent.other, module = "Other")
    @PostMapping("/checkMqttNode")
    public ResultBean checkMqttNode(@RequestBody JSONObject params) {
        // 设置返回数据
        return imqttNodeService.checkMqttNode(params.getString("roomNodeIds"));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 安全扫描列表
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/24 16:04
     */
    //@Log(title = "安全扫描列表", event = LogEvent.search, module = "IMqttScanSafe")
    @PostMapping("/imqttScanSafeList")
    public ResultBean findIMqttScanSafeList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        if ((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        // 设置返回数据
        return new ResultBean(imqttScanSafeService.findIMqttScanSafePage(params, pageNo, pageSize));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取安全扫描
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/24 16:04
     */
    //@Log(title = "获取安全扫描", event = LogEvent.search, module = "IMqttScanSafe")
    @PostMapping("/findScanSafe")
    public ResultBean findScanSafe(@RequestBody JSONObject params) {
        // 设置返回数据
        return new ResultBean(imqttScanSafeService.getById(params.getString("pkid")));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 新增安全扫描
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/24 16:04
     */
    //@Log(title = "新增安全扫描", event = LogEvent.save, module = "IMqttScanSafe")
    @PostMapping("/addScanSafe")
    public ResultBean addScanSafe(@RequestBody IMqttScanSafe scan) {
        // 设置返回数据
        return new ResultBean(imqttScanSafeService.save(scan));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改安全扫描
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/24 16:04
     */
    //@Log(title = "修改安全扫描", event = LogEvent.edit, module = "IMqttScanSafe")
    @PostMapping("/editScanSafe")
    public ResultBean editScanSafe(@RequestBody IMqttScanSafe scan) {
        imqttScanSafeService.updateById(scan);
        // 设置返回数据
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除安全扫描
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/24 16:04
     */
    //@Log(title = "删除安全扫描", event = LogEvent.del, module = "IMqttScanSafe")
    @PostMapping("/deleteScanSafe")
    public ResultBean deleteScanSafe(@RequestBody JSONObject params) {
        String ids = params.getString("deletes");
        imqttScanSafeService.deleteScanSafe(ids);
        // 设置返回数据
        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 验证安全扫描是否可以删除
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/25 16:04
     */
    //@Log(title = "验证安全扫描是否可以删除", event = LogEvent.other, module = "Other")
    @PostMapping("/checkMqttScanSafe")
    public ResultBean checkMqttScanSafe(@RequestBody JSONObject params) {
        // 设置返回数据
        return imqttScanSafeService.checkMqttScanSafe(params.getString("scanSafeIds"));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 安全扫描分组列表
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/24 16:04
     */
    //@Log(title = "安全扫描分组列表", event = LogEvent.search, module = "IMqttScanSafeGroup")
    @PostMapping("/imqttScanSafeGroupList")
    public ResultBean findIMqttScanSafeGroupList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        if ((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        // 设置返回数据
        return new ResultBean(imqttScanSafeGroupService.findIMqttScanSafeGroupPage(params, pageNo, pageSize));
    }

    /**
     * Description: 保存安全扫描分组
     */
    //@Log(title = "保存安全扫描分组", event = LogEvent.save, module = "IMqttScanSafeGroup")
    @PostMapping("/saveScanSafeGroup")
    public ResultBean saveScanSafeGroup(@RequestBody JSONObject params) {
        IMqttScanSafeGroup imqttScanSafeGroup = new IMqttScanSafeGroup();
        imqttScanSafeGroup.setName(params.getString("sName"));
        String scanSafeIds = params.getString("scanSafeIds");
        if (imqttScanSafeGroup != null && StringUtils.isNotEmpty(imqttScanSafeGroup.getName())) {
//            IMqttScanSafeGroup imqttScanSafeGroupTemp = new IMqttScanSafeGroup();
//            imqttScanSafeGroupTemp.setName(imqttScanSafeGroup.getName());
            IMqttScanSafeGroup imqttScanSafeGroupTemp = imqttScanSafeGroupService.getOne(new LambdaQueryWrapperX<IMqttScanSafeGroup>()
                    .eq(IMqttScanSafeGroup::getName, imqttScanSafeGroup.getName()));
            if (imqttScanSafeGroupTemp == null) {
                //保存
                imqttScanSafeGroupService.save(imqttScanSafeGroup);
                //保存组内数据
                if (StringUtils.isNotEmpty(scanSafeIds)) {
                    imqttScanSafeGroupRelService.saveRelByGroupAndScans(imqttScanSafeGroup.getPkid(), scanSafeIds);
                }
            }
        }
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 删除安全扫描分组
     */
    //@Log(title = "删除安全扫描分组", event = LogEvent.del, module = "IMqttScanSafeGroup")
    @PostMapping("/deleteIMqttScanSafeGroup")
    public ResultBean deleteIMqttScanSafeGroup(@RequestBody JSONObject params) {
        String ids = params.getString("deletes");
        imqttScanSafeGroupService.deleteIMqttScanSafeGroups(ids);
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 修改安全扫描分组
     */
    //@Log(title = "修改安全扫描分组", event = LogEvent.edit, module = "IMqttScanSafeGroup")
    @PostMapping("/updateIMqttScanSafeGroup")
    public ResultBean updateIMqttScanSafeGroup(@RequestBody JSONObject params) {
        IMqttScanSafeGroup imqttScanSafeGroup = new IMqttScanSafeGroup();
        imqttScanSafeGroup.setPkid(params.getString("pkid"));
        imqttScanSafeGroup.setName(params.getString("sName"));
        String scanSafeIds = params.getString("scanSafeIds");
        if (imqttScanSafeGroup != null) {
            if (StringUtils.isNotEmpty(imqttScanSafeGroup.getName())) {
//                IMqttScanSafeGroup imqttScanSafeGroupTemp = new IMqttScanSafeGroup();
//                imqttScanSafeGroupTemp.setName(imqttScanSafeGroup.getName());
                IMqttScanSafeGroup imqttScanSafeGroupTemp = imqttScanSafeGroupService.getOne(new LambdaQueryWrapperX<IMqttScanSafeGroup>()
                        .eq(IMqttScanSafeGroup::getName, imqttScanSafeGroup.getName()));
                //名字已存在，不修改
                if (imqttScanSafeGroupTemp != null) {
                    imqttScanSafeGroup.setName(null);
                }
            }
            //修改
            imqttScanSafeGroupService.updateById(imqttScanSafeGroup);
            //先删除
            imqttScanSafeGroupService.deleteIMqttScanSafeGroupRelByGroups(imqttScanSafeGroup.getPkid());
            //保存组内数据
            if (StringUtils.isNotEmpty(scanSafeIds)) {
                //后保存
                imqttScanSafeGroupRelService.saveRelByGroupAndScans(imqttScanSafeGroup.getPkid(), scanSafeIds);
            }
        }
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 安全扫描分组关联列表
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/10 16:04
     */
    //@Log(title = "安全扫描分组关联列表", event = LogEvent.search, module = "IMqttScanSafeGroupRel")
    @PostMapping("/imqttScanSafeGroupRelList")
    public ResultBean findIMqttScanSafeRelGroupList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        if ((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        // 设置返回数据
        return new ResultBean(imqttScanSafeGroupRelService.findIMqttScanSafeGroupRelPage(params, pageNo, pageSize));
    }

    /**
     * Description: 保存安全扫描分组关联
     */
    //@Log(title = "保存安全扫描分组关联", event = LogEvent.save, module = "IMqttScanSafeGroupRel")
    @PostMapping("/saveIMqttScanSafeGroupRel")
    public ResultBean saveIMqttScanSafeGroupRel(@RequestBody JSONObject params) {
        String groupId = params.getString("groupId");
        String scanSafeIds = params.getString("scanSafeIds");
        imqttScanSafeGroupRelService.saveRelByGroupAndScans(groupId, scanSafeIds);
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 删除安全扫描分组关联
     */
    //@Log(title = "删除安全扫描分组关联", event = LogEvent.del, module = "IMqttScanSafeGroupRel")
    @PostMapping("/deleteIMqttScanSafeGroupRel")
    public ResultBean deleteIMqttScanSafeGroupRel(@RequestBody JSONObject params) {
        imqttScanSafeGroupRelService.removeByIds(StringTools.convertString2List(params.getString("deletes")));
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 场景安全扫描列表
     *
     * @Author:yuanlingxiang
     * @Date:2023/4/25 16:04
     */
    //@Log(title = "场景安全扫描列表", event = LogEvent.search, module = "IMqttABSituationScanSafe")
    @PostMapping("/imqttABSituationScanSafeList")
    public ResultBean findIMqttABSituationScanSafeList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        if ((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        // 设置返回数据
        return new ResultBean(imqttABSituationScanSafeService.findIMqttABSituationScanSafePage(params, pageNo, pageSize));
    }

    /**
     * Description: 保存场景安全扫描
     */
    //@Log(title = "保存场景安全扫描", event = LogEvent.save, module = "IMqttABSituationScanSafe")
    @PostMapping("/saveIMqttABSituationScanSafe")
    public ResultBean saveIMqttABSituationScanSafe(@RequestBody JSONObject params) {
        String situationId = params.getString("situationId");
        String scanSafeIds = params.getString("scanSafeIds");
        imqttABSituationScanSafeService.saveRelBySituationAndScanSafes(situationId, scanSafeIds);
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 删除场景安全扫描
     */
    //@Log(title = "删除场景安全扫描", event = LogEvent.del, module = "IMqttABSituationScanSafe")
    @PostMapping("/deleteIMqttABSituationScanSafe")
    public ResultBean deleteIMqttABSituationScanSafe(@RequestBody JSONObject params) {
        String situationId = params.getString("situationId");
        String ids = params.getString("scanSafeIds");
        if (situationId == null || StringUtils.isEmpty(ids)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        //删除场景安全扫描记录
        imqttABSituationScanSafeService.deleteSituScanSafeList(new ArrayList<String>() {{
            add(situationId);
        }}, StringTools.convertString2List(ids));
        // 设置返回数据
        return new ResultBean(0);
    }

    //@Log(title = "设置别名白名单", event = LogEvent.other, module = "ParaItemValue")
    @PostMapping("/dealWithWhiteBorrowNode")
    public ResultBean dealWithWhiteBorrowNode(@RequestBody JSONObject params) {
        Boolean search = params.getBoolean("search");
        String nodeIds = params.getString("nodeIds");
        return new ResultBean(borrowReturnRegisterService.dealWithWhiteBorrowNode(search, nodeIds));
    }

    //@Log(title = "移除别名白名单", event = LogEvent.other, module = "ParaItemValue")
    @PostMapping("/removeWhiteBorrowNode")
    public ResultBean removeWhiteBorrowNode(@RequestBody JSONObject params) {
        String nodeIds = params.getString("nodeIds");
        return new ResultBean(borrowReturnRegisterService.removeWhiteBorrowNode(nodeIds));
    }
}
