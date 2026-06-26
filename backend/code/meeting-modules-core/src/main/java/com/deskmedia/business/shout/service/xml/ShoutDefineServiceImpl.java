package com.deskmedia.business.shout.service.xml;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.shout.entity.ShoutDefine;
import com.deskmedia.business.shout.mapper.ShoutDefineMapper;
import com.deskmedia.business.shout.service.ShoutDefineService;

import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.ShoutType;
import com.deskmedia.utils.ResourceFileUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Service
public class ShoutDefineServiceImpl extends BaseServiceImpl<ShoutDefineMapper, ShoutDefine> implements ShoutDefineService {


    @Autowired
    private ShoutDefineMapper shoutDefineMapper;

    @Override
    public IPage<ShoutDefine> findPage(JSONObject params, int pageNumber, Integer rows) {
        IPage<ShoutDefine> page = new Page<>(pageNumber, rows);
        return shoutDefineMapper.findPageByParams(page, params);

    }

    @Override
    public void delbyids(String[] ids) {
        for (String id : ids) {
            if (!StringUtils.isEmpty(id)) {
                shoutDefineMapper.deleteById(id);
            }
        }
    }

    @Override
    public List<ShoutDefine> findDefineShoutByType(Integer type) {
        return shoutDefineMapper.findDefineShoutByType(type);
    }


    @Override
    public void initDefaultShoutDefineData(String uploadRoot) {

        long shoutDefineCount = super.count();
        if (shoutDefineCount == 0) {
            log.info("初始化基础数据，呼叫定义数据，开始");
            String shoutTypeSaveFolder = uploadRoot + FilePathEnum.shout_type_file.getValue();
            List<String> shoutTypeIconFileList = ResourceFileUtils.copyFilesFromDir("basic/ShoutDefine", new File(shoutTypeSaveFolder), false);

            List<ShoutDefine> shoutTypeList = shoutTypeIconFileList.stream().parallel().map(shoutTypeIconFile -> {
                String fileNameWithSuffix = shoutTypeIconFile;
                String fileName = fileNameWithSuffix.substring(0, fileNameWithSuffix.lastIndexOf("."));

                ShoutDefine shoutDefine = new ShoutDefine();
                shoutDefine.setName(fileName);
                shoutDefine.setImgUrl(FilePathEnum.shout_type_file.getValue().concat("/").concat(fileNameWithSuffix));
                shoutDefine.setType(ShoutType.ZDY.getValue());
                return shoutDefine;
            }).collect(Collectors.toList());

            super.saveBatch(shoutTypeList);

            log.info("初始化基础数据，呼叫定义数据，完成");
        }
    }
}
