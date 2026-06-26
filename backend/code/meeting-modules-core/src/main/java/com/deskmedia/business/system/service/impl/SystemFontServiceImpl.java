package com.deskmedia.business.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.screenlayout.service.LayoutTemplateDetailService;
import com.deskmedia.business.system.entity.SystemFont;
import com.deskmedia.business.system.mapper.SystemFontMapper;
import com.deskmedia.business.system.service.SystemFontService;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.utils.ResourceFileUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SystemFontServiceImpl extends BaseServiceImpl<SystemFontMapper, SystemFont> implements SystemFontService {

    @Autowired
    private SystemFontMapper systemFontMapper;
    @Autowired
    private LayoutTemplateDetailService layoutTemplateDetailService;

    @Override
    public List<SystemFont> findListByParams(Map<String, Object> params) {
        return systemFontMapper.findListByParams(params);
    }

    @Override
    public IPage<SystemFont> findListByParams(IPage<SystemFont> page, Map<String, Object> params) {
        return systemFontMapper.findPageByParams(page, params);
    }


    @Override
    public List<SystemFont> deleteByIds(Set<String> ids, String uploadRoot) {
        //删除无效的主键
        ids.removeIf(BaseEntity::invalidPrimaryKey);
        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }

        List<SystemFont> systemFontList = super.listByIds(ids);
        super.removeByIds(ids);
        List<String> fontFilePaths = systemFontList.stream().map(e -> e.getFontPath()).collect(Collectors.toList());
        fontFilePaths.forEach(e -> FileUtil.del(uploadRoot.concat(e)));
        layoutTemplateDetailService.updateFieldSystemFontIdToNull(ids);

        return systemFontList;
    }

    @Override
    public void initDefaultSystemFontData(String uploadRoot) {

        long systemFontCount = super.count();
        if (systemFontCount == 0) {
            log.info("初始化基础数据，无纸化字体库，开始");
            String systemFontFolder = uploadRoot + FilePathEnum.system_fonts_path.getValue();
            List<String> systemFontNameList = ResourceFileUtils.copyFilesFromDir("basic/Fonts", new File(systemFontFolder), false);

            List<SystemFont> systemFontList = new ArrayList<>();
            systemFontNameList.stream().filter(StrUtil::isNotBlank).forEach(fontFileName -> {
                String fontFilePath = systemFontFolder + "/" + fontFileName;
                String fontFileNameWithoutSuffix = fontFileName.substring(0, fontFileName.lastIndexOf("."));
                try (InputStream inputStream = Files.newInputStream(Paths.get(fontFilePath))) {
                    //注册字体
                    Font font = Font.createFont(Font.TRUETYPE_FONT, inputStream);
                    SystemFont systemFont = new SystemFont();
                    systemFont.setFontName(fontFileNameWithoutSuffix);
                    systemFont.setFontFamilyName(font.getFamily());
                    systemFont.setFontPath(FilePathEnum.system_fonts_path.getValue() + "/" + fontFileName);
                    systemFontList.add(systemFont);
                    GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
                    log.info("已注册字体，字体名={}，字体族名={}，字体位置={}", font.getFontName(), font.getFamily(), fontFilePath);
                } catch (Exception e) {
                    log.error("注册字体失败， 字体文件={}", fontFilePath, e);
                }
            });
            super.saveBatch(systemFontList);
            log.info("初始化基础数据，无纸化字体库，结束");
        }
    }
}
