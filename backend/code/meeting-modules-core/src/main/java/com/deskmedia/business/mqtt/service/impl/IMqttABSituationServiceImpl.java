package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mqtt.entity.IMqttABSituation;
import com.deskmedia.business.mqtt.mapper.IMqttABSituationMapper;
import com.deskmedia.business.mqtt.service.IMqttABSituationNodeService;
import com.deskmedia.business.mqtt.service.IMqttABSituationScanSafeService;
import com.deskmedia.business.mqtt.service.IMqttABSituationService;
import com.deskmedia.business.other.service.impl.JobService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.enumer.*;
import com.deskmedia.mqtt.Command;
import com.deskmedia.mqtt.MQTTMessage;
import com.deskmedia.utils.StringTools;
import com.deskmedia.utils.UUIDUtils;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttABSituationServiceImpl extends BaseServiceImpl<IMqttABSituationMapper, IMqttABSituation> implements IMqttABSituationService {

    @Resource
    private IMqttABSituationMapper imqttABSituationMapper;

    @Autowired
    private IMqttABSituationNodeService imqttABSituationNodeService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private IMqttABSituationScanSafeService imqttABSituationScanSafeService;
    @Autowired
    private JobService jobService;
    @Autowired
    private MQTTMessage mqttMessage;
    @Autowired
    private BoardroomService boardroomService;

    @Override
    public IPage<IMqttABSituation> findIMqttABSituationPage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttABSituation> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttABSituationMapper.findIMqttABSituationParams(page, params);
    }

    @Override
    public List<IMqttABSituation> findByIds(List<String> ids) {
        return imqttABSituationMapper.findByIds(ids);
    }

    @Override
    public ResultBean addSituation(JSONObject params) {
        IMqttABSituation im = new IMqttABSituation();
        //场景字段赋值
        im = im.initByParam(params, im);
        //设置时间
        Date date = new Date();
        im.setUpdateTime(date);
        //设置默认值
        im.setExternalKey(UUIDUtils.getUUID());
        im.setStatus(IMqttABSituationStatusEnum.UNTFINISH.getCode());
        im.setType(IMqttABSituationTypeEnum.NORMAL.getCode());
        im.setControlSwitch(IMqttABSituationControlSwitch.UNEFFECTIVE.getCode());
        //获取系统鸿蒙配置
        List<String> versions = new ArrayList<String>() {{
            add(ConstKit.HEM_SETTING_FLAG);
        }};
        /*List<ParamItemValue> values = paramItemValueService.getConfigValue(versions, null, null);
        im.setHemSettingFlag(CollectionUtil.isNotEmpty(values)?values.get(0).getValue():null);*/
        if (im.getBlueToothSwitch() == null) {
            im.setBlueToothSwitch(IMqttABSituationBlueToothSwitch.CLOSE.getCode());
        }
        if (im.getWifiSwitch() == null) {
            im.setWifiSwitch(IMqttABSituationWifiSwitch.CLOSE.getCode());
        }
        //保存前进行验证
        String valid = validateSituationRecord(true, im);
        //验证失败
        if (valid != null) {
            return new ResultBean().fail().setMsg(valid);
        }
        //验证后合法，重新赋值名称
        im.setSituationName(im.getSituationName().trim());
        save(im);
        //保存场景下的终端
        String nodeIds = params.getString("nodeIds");
        if (StringUtils.isNotEmpty(nodeIds)) {
            imqttABSituationNodeService.saveRelBySituationAndNodes(im.getPkid(), nodeIds);
        }
        //保存场景下的安全扫描
        String scanSafeIds = params.getString("scanSafeIds");
        if (StringUtils.isNotEmpty(scanSafeIds)) {
            imqttABSituationScanSafeService.saveRelBySituationAndScanSafes(im.getPkid(), scanSafeIds);
        }
        return new ResultBean(im);
    }

    @Override
    public ResultBean editSituation(JSONObject params) {
        IMqttABSituation im = new IMqttABSituation();
        //场景字段赋值
        im = im.initByParam(params, im);
        Date date = new Date();
        im.setUpdateTime(date);
        if (BaseEntity.validPrimaryKey(im.getPkid())) {
            String pkid = im.getPkid();
            IMqttABSituation oldIM = getById(pkid);
            //保存前进行验证
            String valid = validateSituationRecord(false,
                    pkid,
                    StringUtils.isNotEmpty(im.getSituationName()) ? im.getSituationName() : oldIM.getSituationName(),
                    StringUtils.isNotEmpty(im.getRoomNo()) ? im.getRoomNo() : oldIM.getRoomNo(),
                    im.getOpenTime() != null ? im.getOpenTime() : oldIM.getOpenTime(),
                    im.getCloseTime() != null ? im.getCloseTime() : oldIM.getCloseTime(),
                    im.getStatus() != null ? im.getStatus() : oldIM.getStatus(),
                    im.getType() != null ? im.getType() : oldIM.getType(),
                    im.getControlSwitch() != null ? im.getControlSwitch() : oldIM.getControlSwitch()
            );
            //验证失败
            if (valid != null) {
                return new ResultBean().fail().setMsg(valid);
            }
            //验证后合法，如果改名字，重新赋值名称
            if (StringUtils.isNotEmpty(im.getSituationName())) {
                im.setSituationName(im.getSituationName().trim());
            }
            updateById(im);
            IMqttABSituation newIM = getById(pkid);
            //保存场景下的终端
            String nodeIds = params.getString("nodeIds");
            if (StringUtils.isNotEmpty(nodeIds)) {
                //删除场景下终端
                imqttABSituationNodeService.deleteRelBySituationsAndNodes(new ArrayList() {{
                    add(pkid);
                }}, null);
                //再重新保存
                imqttABSituationNodeService.saveRelBySituationAndNodes(pkid, nodeIds);
            }
            //保存场景下的安全扫描
            String scanSafeIds = params.getString("scanSafeIds");
            if (StringUtils.isNotEmpty(scanSafeIds)) {
                //删除场景下安全扫描
                imqttABSituationScanSafeService.deleteRelBySituationsAndScanSafes(new ArrayList() {{
                    add(pkid);
                }}, null);
                //再重新保存
                imqttABSituationScanSafeService.saveRelBySituationAndScanSafes(pkid, scanSafeIds);
            }
            //开始处理定时任务：根据完成，类型，状态判断定时任务修改/添加/删除
            Integer sStatus = newIM.getStatus();
            Integer sType = newIM.getType();
            Integer sSwitch = newIM.getControlSwitch();
            //定时任务只在已完成，普通模板，未生效/已生效的场景下添加
            if (!IMqttABSituationStatusEnum.FINISHED.getCode().equals(sStatus) || !IMqttABSituationTypeEnum.NORMAL.getCode().equals(sType) || IMqttABSituationControlSwitch.OFFEFFECTIV.getCode().equals(sSwitch)) {
                // 删除定时任务
                jobService.delSituationJob(newIM.getPkid());
            } else {
                //如果修改为完成，需要新建定时任务
                if (!oldIM.getStatus().equals(sStatus) || (!oldIM.getControlSwitch().equals(sSwitch) && IMqttABSituationControlSwitch.EFFECTIVED.getCode().equals(sSwitch))) {
                    // 添加定时任务
                    jobService.addSituationJob(newIM);
                } else
                    //时间发生变化，通过上方验证，默认修改为不同时间时，时间都是合法可用的
                    if (oldIM.getOpenTime().compareTo(newIM.getOpenTime()) != 0 || oldIM.getCloseTime().compareTo(newIM.getCloseTime()) != 0) {
                        // 修改定时任务
                        jobService.updateSituationJob(newIM);
                    }
            }
        }
        return new ResultBean();
    }

    //通过完整参数的对象进行验证
    public String validateSituationRecord(boolean isAdd, IMqttABSituation situation) {
        return validateSituationRecord(isAdd, situation.getPkid(), situation.getSituationName(), situation.getRoomNo(),
                situation.getOpenTime(), situation.getCloseTime(),
                situation.getStatus(), situation.getType(), situation.getControlSwitch());
    }

    //验证参数是否合法 : 新增时没有situationId，修改时必须有situationId
    public String validateSituationRecord(boolean isAdd, String situationId, String situationName, String roomNo, Date openTime, Date closeTime, Integer status, Integer type, Integer controlSwitch) {
        if (StringUtils.isEmpty(situationName) || StringUtils.isEmpty(roomNo) || openTime == null || closeTime == null || status == null || type == null || controlSwitch == null) {
            return "参数为空！";
        }
        //场景id是否存在
        IMqttABSituation situation = null;
        if (!isAdd) {
            if (situationId == null) {
                return "场景不存在！";
            }
            situation = getById(situationId);
            if (situation == null) {
                return "场景不存在！";
            }
        }
        //验证状态值,未完成的场景不能开启
        if (IMqttABSituationControlSwitch.EFFECTIVED.getCode().equals(controlSwitch) && !IMqttABSituationStatusEnum.FINISHED.getCode().equals(status)) {
            return "只有已完成的场景，才能主动开启！";
        }
        if (Arrays.stream(IMqttABSituationStatusEnum.values()).filter(en -> en.getCode().equals(status)).collect(Collectors.toList()).size() == 0) {
            return "完成状态非法！";
        }
        if (Arrays.stream(IMqttABSituationTypeEnum.values()).filter(en -> en.getCode().equals(type)).collect(Collectors.toList()).size() == 0) {
            return "模板状态非法！";
        }
        if (Arrays.stream(IMqttABSituationControlSwitch.values()).filter(en -> en.getCode().equals(controlSwitch)).collect(Collectors.toList()).size() == 0) {
            return "场景状态非法！";
        }
        //开始验证名称
        situationName = situationName.trim();
        if (situationName.trim().length() > 80) {
            return "场景名称最多80字！";
        }
        //对应会议名称的验证规则
        String htmlStr = "<(?=p|P|div|DIV|a|A|h|H|br|BR)";
        String specialStr1 = "[\"\\\\/']";
        String specialStr2 = "[“”‘\\\\/]";
        String labelString = "[\\uD83C|\\uD83D|\\uD83E][\\uDC00-\\uDFFF][\\u200D|\\uFE0F]|[\\uD83C|\\uD83D|\\uD83E][\\uDC00-\\uDFFF]|[0-9|*|#]\\uFE0F\\u20E3|[0-9|#]\\u20E3|[\\u203C-\\u3299]\\uFE0F\\u200D|[\\u203C-\\u3299]\\uFE0F|[\\u2122-\\u2B55]|\\u303D|\\u3030";
        if (Pattern.compile(htmlStr).matcher(situationName).find()) {
            return "禁止包含网页的特殊字符标签！";
        } else if (Pattern.compile(specialStr1).matcher(situationName).find() || Pattern.compile(specialStr2).matcher(situationName).find()) {
            return "禁止包含特殊字符！";
        } else if (Pattern.compile(labelString).matcher(situationName).find()) {
            return "禁止输入表情符号！";
        }
        //验证会议室是否正确
        Boardroom boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        if (boardroom == null) {
            return "租户不存在！";
        }
        //编号不能修改
        if (situation != null && !situation.getRoomNo().equals(roomNo)) {
            return "租户编号有误！";
        }
        //与原名不同
        if (!(situation != null && situation.getSituationName().equals(situationName))) {
            JSONObject params = new JSONObject();
            params.put("name", situationName);
            IPage<IMqttABSituation> nameList = findIMqttABSituationPage(params, null, null);
            if (nameList.getTotal() > 0) {
                if (isAdd) {
                    return "场景名称不能重复";
                } else {
                    List<IMqttABSituation> filterList = nameList.getRecords().stream().filter(situ -> !situ.getPkid().equals(situationId)).collect(Collectors.toList());
                    if (filterList.size() > 0) {
                        return "场景名称不能重复";
                    }
                }
            }
        }
        //获取时间
        Long open = openTime.getTime();
        Long close = closeTime.getTime();
        Long now = new Date().getTime();
        //如果场景不是为已过期,且是普通模板
        if (!IMqttABSituationControlSwitch.OFFEFFECTIV.getCode().equals(controlSwitch) && IMqttABSituationTypeEnum.NORMAL.getCode().equals(type)) {
            //新增或状态改为已完成
            if ((isAdd) || (!situation.getStatus().equals(status) && IMqttABSituationStatusEnum.FINISHED.getCode().equals(status))) {
                //开始结束时间都要大于当前时间
                if (now > open || now > close) {
                    return "场景开始结束时间不能小于当前时间！";
                }
                //结束时间比开始时间要大于一分钟
                if (close - open < 60 * 1000) {
                    return "场景结束时间必须大于开始时间！";
                }
                //开始时间要大于15秒，给定时任务预留准备时间
                if (open - now < 15 * 1000) {
                    return "请预留15秒以上，等待场景开始！";
                }
            }
            //是已完成且修改中
            else {
                //未生效的场景
                if (IMqttABSituationControlSwitch.UNEFFECTIVE.getCode().equals(controlSwitch)) {
                    //开始结束时间都要大于当前时间
                    if (now > open || now > close) {
                        return "场景开始结束时间不能小于当前时间！";
                    }
                    //结束时间比开始时间要大于一分钟
                    if (close - open < 60 * 1000) {
                        return "场景结束时间必须大于开始时间！";
                    }
                    //开始时间要大于15秒，给定时任务预留准备时间
                    if (open - now < 15 * 1000) {
                        return "请预留15秒以上，等待场景开始！";
                    }
                }
                //生效的场景
                if (IMqttABSituationControlSwitch.EFFECTIVED.getCode().equals(controlSwitch)) {
                    //开始结束时间都要大于当前时间
                    if (now < open || now > close) {
                        return "当前时间不在场景生效的时间范围内！";
                    }
                    //结束时间比开始时间要大于一分钟
                    if (close - open < 60 * 1000) {
                        return "场景结束时间必须大于开始时间！";
                    }
                }
            }
        }
        return null;
    }

    @Override
    public void deleteSituation(String ids) {
        if (StringUtils.isNotEmpty(ids)) {
            List<String> list = StringTools.converStringToList(ids);
            //查询所有场景
            List<String> intList = list.stream().map(String::valueOf).collect(Collectors.toList());
            List<IMqttABSituation> situs = findByIds(intList);
            if (CollectionUtil.isNotEmpty(situs)) {
                //未生效的场景才能删
                situs = situs.stream().filter(situ -> !situ.getControlSwitch().equals(IMqttABSituationControlSwitch.EFFECTIVED.getCode())).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(situs)) {
                    list = new ArrayList<>(situs.stream().map(IMqttABSituation::getPkid).collect(Collectors.toList()));
                    //删除场景下终端
                    imqttABSituationNodeService.deleteRelBySituationsAndNodes(list, null);
                    //删除场景下安全扫描
                    imqttABSituationScanSafeService.deleteRelBySituationsAndScanSafes(list, null);
                    //删除
                    removeByIds(list);
                    situs.stream().forEach(situ -> {
                        // 删除定时任务
                        jobService.delSituationJob(situ.getPkid());
                    });
                }
            }
        }
    }

    @Override
    public List<IMqttABSituation> findIMqttABSituationByNode(JSONObject params) {
        return imqttABSituationMapper.findIMqttABSituationByNode(params);
    }

    @Override
    public List<IMqttABSituation> findIMqttABSituationByScanSafe(JSONObject params) {
        return imqttABSituationMapper.findIMqttABSituationByScanSafe(params);
    }

    @Override
    public IMqttABSituation findEffectiveSituationInfo(String mac) {
        //获取该终端授权的会议室
        List<RoomNodeRel> roomNodeRels = roomNodeRelService.findEnableRoomNodeRelByMac(mac);
        if (CollectionUtil.isEmpty(roomNodeRels)) {
            return new IMqttABSituation();
        }
        //获取终端可以查看的场景
        JSONObject params = new JSONObject();
        params.put("mac", mac);
        params.put("sType", IMqttABSituationTypeEnum.NORMAL.getCode());
        params.put("sStatus", new ArrayList<Integer>() {{
            add(IMqttABSituationStatusEnum.FINISHED.getCode());
        }});
        params.put("controlSwitch", IMqttABSituationControlSwitch.EFFECTIVED.getCode());
        List<IMqttABSituation> situs = findIMqttABSituationByNode(params);
        //mac参与的场景中，满足条件的场景
        situs = situs.stream().filter(situ -> {
            //当前时间大于场景开始时间,小于结束时间
            return new DateTime().compareTo(situ.getOpenTime()) >= 0 && new DateTime().compareTo(situ.getCloseTime()) < 0;
        }).sorted(Comparator.comparing(IMqttABSituation::getOpenTime)).collect(Collectors.toList());
        //取开始时间最大的一条为生效场景
        if (CollectionUtil.isNotEmpty(situs)) {
            return situs.get(situs.size() - 1);
        } else {
            return new IMqttABSituation();
        }
    }

    @Override
    public Integer autoUnEffectiveSituation(boolean isSendMQ) {
        //设置状态
        int num = imqttABSituationMapper.autoUpdateSituationSwitch();
        //通知客户端刷新当前生效场景
        if (num > 0 && isSendMQ) {
            mqttMessage.sendPadCode(Command.SystemSituationReload.COMMAND.key, new JSONObject().toJSONString());
        }
        return num;
    }
}
