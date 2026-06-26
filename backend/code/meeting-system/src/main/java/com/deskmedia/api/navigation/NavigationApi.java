package com.deskmedia.api.navigation;


import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingTemplate;
import com.deskmedia.business.navigation.entity.Navigation;
import com.deskmedia.business.navigation.entity.NavigationSetting;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTemplateService;
import com.deskmedia.business.navigation.service.NavigationService;
import com.deskmedia.business.navigation.service.NavigationSettingService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.enumer.NavigationItemEnum;
import com.deskmedia.exception.OtherException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Created with IntelliJ IDEA.
 * Description: 会议向导API
 *
 * @Author:chenjiacheng
 * @Date:2018/8/28 9:15
 */
@RestController
@RequestMapping("/navigation")
public class NavigationApi extends BaseApi {

    @Autowired
    private NavigationService navigationService;
    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private MeetingService meetingService;

    @Autowired
    private NavigationSettingService navigationSettingService;


    /**
     * Created with IntelliJ IDEA.
     * Description: 所有会议向导
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("list")
    public ResultBean list(@RequestBody JSONObject params) {

        List<String> navigationIds = Optional.ofNullable(params.getJSONArray("navigationIds")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("navigationIds", navigationIds);
        List<Navigation> navigations = navigationService.findListByParams(queryParams);

        //获取向导配置项
        Map<String, List<NavigationSetting>> navigationSettingListMap = navigationSettingService.list(new LambdaQueryWrapperX<NavigationSetting>()
                .in(NavigationSetting::getNavigationId, navigations.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()))).stream().collect(Collectors.groupingBy(NavigationSetting::getNavigationId));

        //向导配置项
        for (Navigation navigation : navigations) {
            List<NavigationSetting> navigationSettings = navigationSettingListMap.get(navigation.getPkid());
            //获取向导项配置信息
            if (navigationSettings != null) {
                for (NavigationSetting navigationSetting : navigationSettings) {
                    NavigationItemEnum itemEnum = BaseEnum.getEnumByValue(NavigationItemEnum.class, navigationSetting.getNavigationItemId());
                    if (itemEnum != null) {
                        navigationSetting.setNavigationItemName(itemEnum.getName());
                    }
                }
            }
            navigation.setNavigationSettings(navigationSettings);
        }


        return new ResultBean(navigations);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 指定会议的向导信息
     *
     * @return com.deskmedia.base.ResultBean
     * @Date:2018/8/28 10:55
     */
    @PostMapping("/info")
    public ResultBean info(@RequestBody JSONObject params) {

        String navigationId = params.getString("navigationId");
        String roomNo = params.getString("roomNo");
        if (StringUtils.isBlank(roomNo)) {
            return error("获取会议室信息失败");
        }

        Tenant contextTenant = SystemContextHelper.getContextTenant();

        //如果向导ID为空则获取默认会议模板对应的向导
        if (!BaseEntity.validPrimaryKey(navigationId)) {


//            MeetingTemplate meetingTemplateParam = new MeetingTemplate();
//            meetingTemplateParam.setTenantId(contextTenant.getPkid());
//            meetingTemplateParam.setIsDefault(true);
            MeetingTemplate defaultMeetingTemplate = meetingTemplateService.list(new LambdaQueryWrapperX<MeetingTemplate>()
                    .eq(MeetingTemplate::getTenantId, contextTenant.getPkid())
                    .eq(MeetingTemplate::getIsDefault, true)).stream().findFirst().orElse(null);
            if (defaultMeetingTemplate == null) {
                throw new OtherException("请联系管理员设置默认会议模板");
            }

            //获取会议会议信息
            Meeting meeting = meetingService.getById(defaultMeetingTemplate.getRelMeetingId());

            navigationId = meeting == null ? null : meeting.getNavigationId();
        }

        if (navigationId == null) {
            return error("未获取到向导信息");
        }

        //获取向导信息
        Navigation navigation = navigationService.getById(navigationId);

        if (navigation == null) {
            return error("未获取到向导信息");
        }

        //获取向导项配置信息
        navigation.setNavigationSettings(navigationSettingService.findJoinNavigationSettingListByNavigationId(navigation.getPkid()));
        navigation.getNavigationSettings().forEach(navigationItem -> {
            NavigationItemEnum itemEnum = BaseEnum.getEnumByValue(NavigationItemEnum.class, navigationItem.getNavigationItemId());
            if (itemEnum != null) {
                navigationItem.setNavigationItemName(itemEnum.getName());
            }
        });


        return new ResultBean(navigation);
    }


}
