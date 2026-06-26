package com.deskmedia.api.infomation;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ResultBean;

import com.deskmedia.business.information.entity.Information;
import com.deskmedia.business.information.entity.InformationDatum;
import com.deskmedia.business.information.service.InformationDatumService;
import com.deskmedia.business.information.service.InformationService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.information.InformationType;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 信息发布相关接口
 * @author chenjc
 * @date 2023/8/18 11:01
 */
@Slf4j
@RestController
@RequestMapping("information")
public class InformationApi extends BaseApi {

    @Autowired
    private InformationService informationService;

    @Autowired
    private InformationDatumService informationDatumService;

    @Autowired
    private UserService userService;

    @Value("${upload.root}")
    private String uploadRoot;

    @Value("${upload.url}")
    private String uploadUrl;


    /**
     * 获取信息发布分页列表
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2023/8/18 11:44
     */
    @PostMapping("page")
    public ResultBean page(@RequestBody JSONObject params) {

        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String title = params.getString("title");

        HashMap<String, Object> condition = new HashMap<>();
        condition.put("title", title);
        IPage<Information> informationPage = informationService.findInformationPage(pageNo, pageSize, condition);

        //获取信息资料
        List<String> informationIds = informationPage.getRecords().parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
        List<String> updaterUserIds = informationPage.getRecords().parallelStream().map(Information::getUpdater).collect(Collectors.toList());
        //获取信息更新
        Map<String, User> updaterUserMap = Optional.ofNullable(userService.findUserListByUserIds(updaterUserIds)).orElseGet(ArrayList::new).parallelStream().collect(Collectors.toMap(BaseEntity::getPkid, user -> user, (oldItem, newItem) -> oldItem));
        Map<String, List<InformationDatum>> datumMap = Optional.ofNullable(informationDatumService.findByInformationIds(informationIds)).orElseGet(ArrayList::new).parallelStream().collect(Collectors.groupingBy(InformationDatum::getInformationId));

        //设置信息发布的其他信息
        for (Information information : informationPage.getRecords()) {
            information.setInfoDatumList(datumMap.getOrDefault(information.getPkid(), new ArrayList<>()));
            information.setUpdaterUser(updaterUserMap.get(information.getUpdater()));
        }


        return new ResultBean(informationPage);

    }

    /**
     * 获取信息发详情
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2023/8/18 11:44
     */
    @PostMapping("detail")
    public ResultBean detail(@RequestBody JSONObject params) {

        String infoId = params.getString("infoId");
        if(infoId == null){
            return error("信息发布id不能为空");
        }

        Information information = informationService.getById(infoId);
        //获取信息发布资料
        information.setInfoDatumList(Optional.ofNullable(informationDatumService.findByInformationIds(Collections.singletonList(information.getPkid()))).orElseGet(ArrayList::new));
        information.getInfoDatumList().parallelStream().filter(Objects::nonNull).forEach(datim -> datim.setUrl(uploadUrl.concat(datim.getPath())));

        return new ResultBean(information);
    }


    /**
     * 保存信息发布
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2023/8/18 11:44
     */
    @PostMapping("save")
    public ResultBean save(Information information, @RequestParam(name = "newInfoFiles", required = false) MultipartFile[] newInfoFiles) {

        User currSysUser = currSysUser();
        //为防止空指针，方便后续操作
        newInfoFiles = newInfoFiles == null ? new MultipartFile[0] :newInfoFiles;

        String title = information.getTitle();
        if(StrUtil.isEmpty(title)){
            return error("请输入信息标题");
        }

        Integer type = information.getType();
        if(type == null){
            return error("请选择信息类型");
        }

        //根据不同的类型验证信息完整性
        {
            if(type.equals(InformationType.text.getValue())){
                if(StrUtil.isEmpty(information.getContent())){
                    return error("请输入文案内容");
                }
            }
            List<Integer> mediaTypes = Arrays.asList(InformationType.image.getValue(), InformationType.video.getValue());
            if(mediaTypes.contains(type)){
                if(BaseEntity.invalidPrimaryKey(information.getPkid()) && (newInfoFiles == null || newInfoFiles.length == 0)){
                    return error("请上传文件");
                }
            }
        }

        informationService.saveInformation(information, currSysUser, Arrays.asList(newInfoFiles), uploadRoot, FilePathEnum.information_file.getValue());

        return success("保存成功");

    }


    /**
     * 获取信息发布详情
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2023/8/18 11:44
     */
    @PostMapping("delete")
    public ResultBean delete(@RequestBody JSONObject params) {

        List<String> ids = Optional.ofNullable(params.getJSONArray("ids")).orElseGet(JSONArray::new).toJavaList(String.class);
        if(CollUtil.isEmpty(ids)){
            return error("请选择要删除的信息");
        }

        informationService.deleteInformationByIds(ids, uploadRoot, FilePathEnum.information_file.getValue());
        return success("删除成功");

    }


    /**
     * 修改信息发布状态
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2023/8/18 11:44
     */
    @PostMapping("update/state")
    public ResultBean updateState(@RequestBody JSONObject params) {
        String id = Optional.ofNullable(params.getString("id")).orElse(null);

        if(BaseEntity.invalidPrimaryKey(id)){
            return error("请输入信息发布id");
        }

        Integer state = params.getInteger("state");

        Information information = informationService.getById(id);
        if(information == null){
            return error("信息不存在，请刷新列表后重试");
        }

        if(state == null){
            return error("参数错误");
        }

        information.setState(state);
        informationService.updateById(information);
        return success("操作成功");

    }


    /**
     * 获取最大排序号
     * @author chenjc
     * @date 2023/8/24 10:48
     */
    @PostMapping("maxSort")
    public ResultBean maxSort() {
        return new ResultBean(informationService.selectNextMaxSortLong());
    }

    /**
     * 获取最大排序号
     * @author chenjc
     * @date 2023/8/24 10:48
     */
    @PostMapping("swapSort")
    public ResultBean swapSort(@RequestBody JSONObject params) {

        String sourceId = params.getString("sourceId");
        String targetId = params.getString("targetId");

        if(BaseEntity.invalidPrimaryKey(sourceId) || BaseEntity.invalidPrimaryKey(targetId) ){
            return error("参数不完整");
        }

        Information sourceInfo = informationService.getById(sourceId);
        Information targetInfo = informationService.getById(sourceId);

        if(sourceInfo == null || targetInfo == null){
            return error("信息不存在，请刷新列表后重试");
        }
        informationService.updateSwapSort(sourceInfo, targetInfo);
        return new ResultBean("操作成功");
    }


}
