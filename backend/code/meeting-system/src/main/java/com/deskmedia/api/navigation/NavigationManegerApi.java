package com.deskmedia.api.navigation;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.navigation.entity.Navigation;
import com.deskmedia.business.navigation.entity.NavigationSetting;
import com.deskmedia.business.navigation.service.NavigationService;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.NavigationItemEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 向导管理API
 *
 * @Author:chenjiacheng
 * @Date:2018/8/28 9:15
 */
@RestController
@RequestMapping("/navigation/manager")
public class NavigationManegerApi extends BaseApi {
    @Autowired
    private AttachmentService attachmentService;
    @Autowired
    private NavigationService navigationService;

    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    private String uploadUrl;

    /**
     * Created with IntelliJ IDEA.
     * Description: 向导列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "向导列表", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/list")
    public ResultBean list() {

        JSONArray navigationArray = new JSONArray();

        List<Navigation> navigations = navigationService.findNavigationList();


        List<NavigationItemEnum> navigationItemList = Arrays.asList(NavigationItemEnum.values());

        //集合不能空
        if (navigations != null) {

            //获取所有选项

            if (navigationItemList != null) {

                for (int i = 0, len = navigations.size(); i < len; i++) {

                    Navigation navigation = navigations.get(i);

                    JSONObject navigationJson = new JSONObject();

                    JSONArray stepItemArray = new JSONArray();

                    //获取向导项列表
                    List<NavigationSetting> navigationSettings = navigations.get(i).getNavigationSettings();

                    //向导项不能为空
                    if (navigationSettings == null || navigationSettings.isEmpty()) {
                        continue;
                    }

                    List<Integer> navigationItemIds = navigationSettings.stream().map(NavigationSetting::getNavigationItemId).collect(Collectors.toList());

                    for (NavigationItemEnum itemEnum : navigationItemList) {
                        boolean check = navigationItemIds.contains(itemEnum.getValue());
                        JSONObject stepItemJson = new JSONObject();
                        stepItemJson.put("itemId", itemEnum.getValue());
                        stepItemJson.put("name", itemEnum.getName());
                        stepItemJson.put("defaultCheck", check);
                        stepItemJson.put("check", check);
                        stepItemArray.add(stepItemJson);
                    }

                    navigationJson.put("pkid", navigation.getPkid());
                    navigationJson.put("navName", navigation.getNavigationName());
                    navigationJson.put("sort", navigation.getSort());
                    navigationJson.put("isDefualt", navigation.getIsDefault());
                    navigationJson.put("imgUrl", navigation.getImgUrl());
                    navigationJson.put("stepItem", stepItemArray);
                    // 设置后台访问ip地址
                    navigationJson.put("uploadUrl", uploadUrl);

                    navigationArray.add(navigationJson);
                }

            }
        }

        return new ResultBean(navigationArray);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 向导列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "保存向导", event = LogEvent.save, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/save")
    public ResultBean save(@RequestBody JSONArray array) {

        navigationService.saveNavigation(array);

        return new ResultBean();
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除向导
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @Log(title = "删除向导", event = LogEvent.del, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/del")
    public ResultBean del(@RequestBody JSONObject params) {

        String navigationId = params.getString("navigationId");

        if (navigationId == null) {
            throw new OtherException("删除失败，未获取到向导信息");
        }

        // 查询改向导
        Navigation navigation = this.navigationService.getById(navigationId);
        // 判断该向导是否为默认
        if (null != navigation && navigation.getIsDefault()) {
            return error("默认向导无法删除");
        }
        navigationService.removeById(navigationId);

        return new ResultBean().setMsg("删除成功");
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 向导配置项列表
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/navigationItemList")
    public ResultBean navigationItemList() {

        JSONArray itemArray = new JSONArray();
        for (NavigationItemEnum itemEnum : NavigationItemEnum.values()) {
            JSONObject itemJson = new JSONObject();
            itemJson.put("value", itemEnum.getValue());
            itemJson.put("name", itemEnum.getName());
            itemArray.add(itemJson);
        }

        return new ResultBean(itemArray);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取向导最大sort
     *
     * @Author:chenjiacheng
     * @Date:2018/11/22 15:04
     */
    @PostMapping("findNavigationMaxSort")
    public ResultBean findNavigationMaxSort() {
        return new ResultBean(navigationService.selectMaxSortWhereStatusRealExist());
    }

    /**
     * 功能描述: 上传向导配置图标
     *
     * @param:
     * @return:
     * @auther: huangqiang
     * @date:
     */
    @RequestMapping("/uploadNavigationIco")
    public ResultBean uploadImg(@RequestParam(required = false) MultipartFile file, String navigationId) {

        String url = null;

        try (InputStream inputStream = file.getInputStream()) {

            String fileExtension = FilenameUtils.getExtension(file.getOriginalFilename());

            if (!Arrays.asList(FileUtils.IMAGE_EXTENSION).contains(fileExtension)) {
                throw new OtherException("只能上传图片类型的文件");
            }

            url = attachmentService.upload(inputStream, fileExtension, uploadRoot + FilePathEnum.navigation_ico_path.getValue());

            url = FilePathEnum.navigation_ico_path.getValue() + "/" + url;

            if (navigationId != null) {
                Navigation navigation = new Navigation();
                navigation.setPkid(navigationId);
                navigation.setImgUrl(url);
                //存取向导图片url
                navigationService.updateById(navigation);
            }

        } catch (OtherException otherException) {

            throw otherException;

        } catch (Exception e) {

            throw new OtherException("文件上传失败", e);
        }

        return new ResultBean(url);
    }

    /**
     * 功能描述: 删除向导配置图标
     *
     * @param:
     * @return:
     * @auther:
     * @date:
     */
    @PostMapping("delNavigationIco")
    public ResultBean delNavigationIco(@RequestBody JSONObject param) {
        String navigationId = param.getString("navigationId");
        String icoName = param.getString("icoName");
        //删除图标
        if (StringUtils.isNotEmpty(icoName)) {
            attachmentService.delete(uploadRoot, icoName);
        }

        if (navigationId != null) {
            Navigation navigation = new Navigation();
            navigation.setPkid(navigationId);
            navigation.setImgUrl("");
            navigationService.updateById(navigation);
        }

        return new ResultBean(navigationService.selectNextMaxSort());
    }


}
