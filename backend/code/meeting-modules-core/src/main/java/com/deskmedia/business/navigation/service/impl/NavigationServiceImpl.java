package com.deskmedia.business.navigation.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.*;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingNavigationStep;
import com.deskmedia.business.meeting.service.MeetingNavigationStepService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTemplateService;
import com.deskmedia.business.navigation.entity.Navigation;
import com.deskmedia.business.navigation.entity.NavigationSetting;
import com.deskmedia.business.navigation.mapper.NavigationMapper;
import com.deskmedia.business.navigation.service.NavigationService;
import com.deskmedia.business.navigation.service.NavigationSettingService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.NavigationItemEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.ResourceFileUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Service
public class NavigationServiceImpl extends BaseServiceImpl<NavigationMapper, Navigation> implements NavigationService {

    @Autowired
    private NavigationMapper navigationMapper;

    @Autowired
    private NavigationSettingService navigationSettingService;

    @Autowired
    private MeetingService meetingService;

    @Autowired
    private MeetingNavigationStepService meetingNavigationStepService;
    @Autowired
    private MeetingTemplateService meetingTemplateService;

    @Override
    public List<Navigation> findListByParams(Map<String, Object> params) {
        return navigationMapper.findListByParams(params);
    }

    @Override
    public void saveNavigation(JSONArray navigations) {


        if (navigations == null || navigations.isEmpty()) {
            return;
        }


        //向导JSON数组筛选成向导名List
        List<String> navNames = new ArrayList<>();
        for (int i = 0, navLen = navigations.size(); i < navLen; i++) {
            navNames.add(navigations.getJSONObject(i).getString("navName"));
        }
        //去重后的列表长度
        long count = navNames.stream().distinct().count();
        if (count < navNames.size()) {
            throw new OtherException("向导名称不能重复");
        }

        for (int i = 0, navLen = navigations.size(); i < navLen; i++) {

            JSONObject navigationJson = navigations.getJSONObject(i);

            String pkid = navigationJson.getString("pkid");
            String navName = navigationJson.getString("navName");
            Integer sort = navigationJson.getInteger("sort");
            String isDefualt = navigationJson.getString("isDefualt");
            String imgUrl = navigationJson.getString("imgUrl");
            JSONArray stepItem = navigationJson.getJSONArray("stepItem");


            if (stepItem == null || stepItem.isEmpty()) {
                continue;
            }

            //如果该向导是默认向导则将其他的向导都置为非默认
            if ("1".equals(isDefualt)) {
                navigationMapper.updateNavigationNotDefaultAll();
            }

            Navigation navigation = super.getById(pkid);

            if (navigation == null) {
                navigation = new Navigation();
            }

            navigation.setPkid(pkid);
            navigation.setNavigationName(navName);
            navigation.setSort(sort);
            navigation.setIsDefault("1".equals(isDefualt));
            navigation.setImgUrl(imgUrl);

            //如果当前只有一个会议向导时，将当前会议向导设置为默认向导
            if (navigations.size() == 1) {
                navigation.setIsDefault(true);
            }

            if (BaseEntity.invalidPrimaryKey(navigation.getPkid())) {
                this.save(navigation);
            } else {
                this.updateById(navigation);
            }

            pkid = navigation.getPkid();

            for (int j = 0, itemLen = stepItem.size(); j < itemLen; j++) {

                JSONObject itemJSONObject = stepItem.getJSONObject(j);

                Boolean check = itemJSONObject.getBoolean("check");
                Boolean defaultCheck = itemJSONObject.getBoolean("defaultCheck");
                Integer itemId = itemJSONObject.getInteger("itemId");

                if (check) {
                    //如果原本就是选中则不做修改 否则添加一个
                    if (!defaultCheck) {
                        navigationSettingService.saveNavigationSetting(pkid, itemId);
                    }
                } else {
                    //删除该选项
                    navigationSettingService.deleteNavigationSetting(pkid, itemId);
                }
            }


        }

    }

    @Override
    public void deleteNavigation(String id) {

        //删除向导配置项
//        navigationSettingService.delete(new NavigationSetting() {{
//            setNavigationId(id);
//        }});
        navigationSettingService.remove(new LambdaQueryWrapperX<NavigationSetting>()
                .eq(NavigationSetting::getNavigationId, id));
        this.delAll(id);
        //会议步骤删除会议步骤
//        MeetingNavigationStep meetingNavigationStep = new MeetingNavigationStep();
//        meetingNavigationStep.setNavigationSettingId(id);
//        meetingNavigationStepService.delete(meetingNavigationStep);
        meetingNavigationStepService.remove(new LambdaQueryWrapperX<MeetingNavigationStep>()
                .eq(MeetingNavigationStep::getNavigationSettingId, id));
        //删除向导
        super.removeById(id);
    }


    @Override
    public List<Navigation> findNavigationList() {
        return navigationMapper.findNavigationList();
    }


    @Override
    public void delAll(String id) {
//    Meeting meeting = new Meeting();
//    meeting.setNavigationId(id);
//    List<Meeting> meetings = meetingService.queryListByWhere(meeting);
        List<Meeting> meetings = meetingService.list(new LambdaQueryWrapperX<Meeting>()
                .eq(Meeting::getNavigationId, id));
        Set<String> meetingList = new HashSet<>();
        for (Meeting findMeeting : meetings) {
            meetingList.add(String.valueOf(findMeeting.getPkid()));
        }
        meetingService.deleteByIds(meetingList);
    }

    @Override
    public Integer selectMaxSortWhereStatusRealExist() {
        Integer maxSort = ConstKit.DEFAULT_SORT;
        maxSort = navigationMapper.selectMaxSortWhereStatusRealExist();
        return maxSort;
    }

    @Override
    public void initDefaultNavigationData(String uploadRoot) {

        Tenant contextTenant = SystemContextHelper.getContextTenant();
        long navigationCount = super.count();
        if (navigationCount == 0) {
            log.info("初始化基础数据，会议向导，开始");
            String navigationSaveFolder = uploadRoot + FilePathEnum.navigation_ico_path.getValue();
            List<String> shoutTypeIconFileList = ResourceFileUtils.copyFilesFromDir("basic/Navigation", new File(navigationSaveFolder), false);


            AtomicInteger navigationSort = new AtomicInteger(1);
            List<NavigationSetting> navigationSettingList = new ArrayList<>();
            List<Navigation> navigationList = shoutTypeIconFileList.stream().map(navigationIconFile -> {

                String fileNameWithSuffix = navigationIconFile;
                String fileName = fileNameWithSuffix.substring(0, fileNameWithSuffix.lastIndexOf("."));
                int sort = navigationSort.getAndIncrement();

                Navigation navigation = new Navigation();
                navigation.setSelfPrimaryKey();
                navigation.setNavigationName(fileName);
                navigation.setTenantId(contextTenant.getPkid());
                navigation.setSort(sort);
                navigation.setImgUrl(FilePathEnum.navigation_ico_path.getValue() + "/" + fileNameWithSuffix);
                navigation.setIsDefault("普通会议".equals(fileName));
                List<NavigationItemEnum> itemList = null;
                switch (fileName) {
                    case "普通会议": {

                        itemList = Arrays.asList(NavigationItemEnum.meeting, NavigationItemEnum.meeting_user, NavigationItemEnum.complete);
                        break;
                    }
                    case "临时会议": {
                        itemList = Arrays.asList(NavigationItemEnum.meeting, NavigationItemEnum.meeting_topic, NavigationItemEnum.meeting_datum, NavigationItemEnum.complete);
                        break;
                    }
                    case "典型会议":
                    case "自动开关会议": {
                        itemList = Arrays.asList(NavigationItemEnum.meeting, NavigationItemEnum.meeting_user, NavigationItemEnum.meeting_topic, NavigationItemEnum.meeting_datum, NavigationItemEnum.user_seat, NavigationItemEnum.complete);
                        break;
                    }
                    case "自定义会议": {

                        itemList = Arrays.asList(NavigationItemEnum.meeting, NavigationItemEnum.meeting_user, NavigationItemEnum.meeting_topic, NavigationItemEnum.meeting_datum, NavigationItemEnum.meeting_vote, NavigationItemEnum.user_screen, NavigationItemEnum.user_seat, NavigationItemEnum.complete);
                        break;
                    }
                    default: {
                        itemList = new ArrayList<>();
                    }
                }

                List<NavigationItemEnum> finalItemList = itemList;
                IntStream.range(0, itemList.size()).forEach(e -> {
                    NavigationItemEnum itemEnum = finalItemList.get(e);
                    navigationSettingList.add(new NavigationSetting().setNavigationId(navigation.getPkid()).setNavigationItemId(itemEnum.getValue()).setSort(e));
                });

                return navigation;
            }).collect(Collectors.toList());

            super.saveBatch(navigationList);
            navigationSettingService.saveBatch(navigationSettingList);

            log.info("初始化基础数据，会议向导，结束");
        }
    }
}
