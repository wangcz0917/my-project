package com.deskmedia.api.node;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.node.entity.PublicNode;
import com.deskmedia.business.node.service.PublicNodeService;
import com.deskmedia.exception.OtherException;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * @ClassName PublicNodeController
 * @description:
 * @author:吴彦祖
 * @date:2019/4/15 13:36
 */
@Api(tags = "普通设备API")
@RestController
@RequestMapping("/admin/publicNode")
@Slf4j
public class PublicNodeApi extends BaseApi {

    @Autowired
    private PublicNodeService publicNodeService;
    @Value("${upload.url}")
    private String uploadUrl;

    @ApiOperation(value = "获取普通设备分页", notes = "获取普通设备分页")
    @RequestMapping(value = "/page", method = RequestMethod.GET)
    public ResultBean page(String search, Integer sysPage, Integer sysRows) {
        IPage<PublicNode> list = publicNodeService.selectList(search, sysPage, sysRows);
        // 循环设置后台访问ip地址
        list.getRecords().forEach(item -> item.setUploadUrl(uploadUrl));
        return new ResultBean(list);
    }

    @RequestMapping(value = "list", method = RequestMethod.POST)
    public ResultBean list(@RequestBody JSONObject param) {

        List<String> publicNodeIds = Optional.ofNullable(param.getJSONArray("publicNodeIds")).map(array -> array.toJavaList(String.class)).orElseGet(ArrayList::new);
        Map<String, Object> sqlParam = new HashMap<>();
        sqlParam.put("ids", publicNodeIds);
        List<PublicNode> publicNodes = publicNodeService.findListByParam(sqlParam);

        //转为响应结构
        List<JSONObject> publicNodeJsonList = new ArrayList<>();
        for (PublicNode publicNode : publicNodes) {
            JSONObject publicNodeJson = new JSONObject();
            publicNodeJson.put("id", publicNode.getPkid());
            publicNodeJson.put("nodeName", publicNode.getNodeName());
            publicNodeJson.put("smallImg", publicNode.getSmallImg());
            publicNodeJson.put("img", publicNode.getImg());
            publicNodeJson.put("uploadUrl", uploadUrl);
            publicNodeJsonList.add(publicNodeJson);
        }

        return new ResultBean(publicNodeJsonList);
    }

    @ApiOperation(value = "添加普通设备", notes = "添加普通设备")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public ResultBean add(@RequestBody PublicNode publicNode) {
        return publicNodeService.addPublicNode(publicNode);
    }

    @ApiOperation(value = "修改普通设备", notes = "修改普通设备")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public ResultBean update(@RequestBody PublicNode publicNode) {
        if (null == publicNode.getPkid()) {
            throw new OtherException("id不能为空");
        }
        return publicNodeService.updatePublicNode(publicNode);
    }

    @ApiOperation(value = "批量删除普通设备", notes = "批量删除普通设备")
    @RequestMapping(value = "/dels", method = RequestMethod.POST)
    public ResultBean dels(String ids) {
        if (StringUtils.isBlank(ids)) {
            throw new OtherException("请选择要删除的普通设备");
        }
        return publicNodeService.dels(ids);
    }

    /**
     * 获取所有设备
     *
     * @return
     */
    @ApiOperation("获取所有普通设备")
    @GetMapping("/getAll")
    public ResultBean getAll() {
        // 获取集合数据
        List<PublicNode> all = publicNodeService.getAll();
        // 循环设置后台访问ip地址
        all.forEach(item -> item.setUploadUrl(uploadUrl));
        // 设置返回数据
        return new ResultBean(all);
    }


}
