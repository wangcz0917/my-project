package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mqtt.entity.IMqttABSituation;
import com.deskmedia.business.mqtt.entity.IMqttABSituationScanSafe;
import com.deskmedia.business.mqtt.entity.IMqttScanSafe;
import com.deskmedia.business.mqtt.mapper.IMqttScanSafeMapper;
import com.deskmedia.business.mqtt.service.IMqttABSituationScanSafeService;
import com.deskmedia.business.mqtt.service.IMqttABSituationService;
import com.deskmedia.business.mqtt.service.IMqttScanSafeGroupRelService;
import com.deskmedia.business.mqtt.service.IMqttScanSafeService;
import com.deskmedia.enumer.IMqttABSituationStatusEnum;
import com.deskmedia.enumer.IMqttABSituationTypeEnum;
import com.deskmedia.utils.StringTools;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created on 2023/4/18.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttScanSafeServiceImpl extends BaseServiceImpl<IMqttScanSafeMapper, IMqttScanSafe> implements IMqttScanSafeService {

    @Resource
    private IMqttScanSafeMapper imqttScanSafeMapper;

    @Resource
    private IMqttScanSafeGroupRelService imqttScanSafeGroupRelService;

    @Resource
    private IMqttABSituationScanSafeService imqttABSituationScanSafeService;

    @Autowired
    private IMqttABSituationService imqttABSituationService;

    @Override
    public IPage<IMqttScanSafe> findIMqttScanSafePage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttScanSafe> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttScanSafeMapper.findIMqttScanSafeParams(page, params);
    }

    @Override
    public List<IMqttScanSafe> findByIds(List<String> ids) {
        return imqttScanSafeMapper.findByIds(ids);
    }

    @Override
    public void deleteScanSafe(String ids) {
        List<String> scanSafeIds = StringTools.converStringToList(ids);
        //字符串转list
        if (CollectionUtil.isNotEmpty(scanSafeIds)) {
            //删除分组记录
            imqttScanSafeGroupRelService.deleteScanSafeGroupRelList(scanSafeIds);
            //删除场景安全扫描记录
            imqttABSituationScanSafeService.deleteSituScanSafeList(null, scanSafeIds);
            removeByIds(scanSafeIds);
        }
    }

    @Override
    public ResultBean checkMqttScanSafe(String scanSafeIds) {
        Map<String, Object> map = new HashMap<>();
        //字符串转list
        List<String> idList = StringTools.converStringToList(scanSafeIds);
        //转换为整形
        List<String> scanSafeIdList = idList.stream().map(id -> id.toString()).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(scanSafeIdList)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        //获取安全扫描
        List<IMqttScanSafe> scanSafeList = findByIds(scanSafeIdList);
        if (CollectionUtil.isEmpty(scanSafeList)) {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("安全扫描为空！");
        }
        //返回对照信息
        Map<String, IMqttScanSafe> scanSafeMap = scanSafeList.stream().collect(Collectors.toMap(scanSafe -> "scanSafe" + scanSafe.getPkid(), v -> v, (p1, p2) -> p1));
        map.put("scanSafeMap", scanSafeMap);
        //查询场景下安全扫描
        List<IMqttABSituationScanSafe> situScanSafeList = imqttABSituationScanSafeService.findRelBySituationsAndScanSafes(null, idList);
        //如果安全扫描不在场景下
        if (CollectionUtil.isEmpty(situScanSafeList)) {
            return new ResultBean(map);
        }
        //场景安全扫描查询，安全扫描参与进行的场景（不论是否进行中）
        JSONObject params = new JSONObject();
        params.put("sType", IMqttABSituationTypeEnum.NORMAL.getCode());
        params.put("sStatus", new ArrayList<Integer>() {{
            add(IMqttABSituationStatusEnum.FINISHED.getCode());
        }});
        params.put("scanSafeIds", scanSafeIdList);
        //终端参与的所有场景
        List<IMqttABSituation> situs = imqttABSituationService.findIMqttABSituationByScanSafe(params);
        //所有场景的id
        List<String> situIds = situs.stream().map(IMqttABSituation::getPkid).collect(Collectors.toList());
        //所有场景安全扫描
        List<IMqttABSituationScanSafe> situScanSafes = imqttABSituationScanSafeService.findRelBySituationsAndScanSafes(situIds, null);
        //查找场景中的选择删除安全扫描
        List<String> situScanSafeIdList = situScanSafes.stream().filter(scanSafe -> scanSafeIdList.contains(scanSafe.getScanSafeId())).map(IMqttABSituationScanSafe::getScanSafeId).distinct().collect(Collectors.toList());
        map.put("inSituation", situScanSafeIdList);
        return new ResultBean(map);
    }
}
