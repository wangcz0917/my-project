package com.deskmedia.api.system;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.enumer.FileFormatLimitOpt;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.enumer.FileFormatModel;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.FileSizeUtils;
import com.deskmedia.utils.IUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 文件格式管理
 *
 * @Author:guoxiongxiong
 * @Date:11:10 2018/9/7
 */
@RestController
@RequestMapping("format")
public class FileFormatApi extends BaseApi {
    @Autowired
    private FileFormatService fileFormatService;


    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    private String uploadUrl;

    @Log(title = "文件格式管理列表", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/list")
    public ResultBean noticeList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");

        IPage<FileFormat> fileFormatPage = fileFormatService.findFileFormatPage(params, pageNo, pageSize);

        if(fileFormatPage != null && CollectionUtil.isNotEmpty(fileFormatPage.getRecords())){

            for (FileFormat fileFormat : fileFormatPage.getRecords()) {
                Long maxSize = fileFormat.getMaxSize();
                fileFormat.setMaxSizeStr(FileSizeUtils.setSize(FileSizeUtils.getMegaConverByte(new Double(maxSize))));
                // 附加访问ip地址数据
                fileFormat.setUploadUrl(uploadUrl);
            }
        }


        return new ResultBean(fileFormatPage);
    }

    @Log(title = "保存文件格式", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/save")
    public ResultBean saveFormat(FileFormat fileFormat,String checkedOptions,@RequestParam(required = false) MultipartFile file) {
        fileFormatService.megerFileFormat(fileFormat,file,checkedOptions,uploadRoot, FilePathEnum.file_format_ico_path.getValue());
        return new ResultBean();
    }

    @PostMapping("/get")
    public ResultBean getFormat(String formatID) {
        //查询文件格式实体对象
        FileFormat fileFormat = fileFormatService.getById(formatID);
        // 附加访问ip地址数据
        fileFormat.setUploadUrl(uploadUrl);
        //创建一个空的限制操作集合
        List<String> limitOptions = new ArrayList<>();
        if(fileFormat.getLimitOperate() != null){
            //循环限制操作枚举集合，判断是否存在该权限
            for (FileFormatLimitOpt formatLimitOpt : FileFormatLimitOpt.values()) {
                if(IUtils.testRights(fileFormat.getLimitOperate(),formatLimitOpt.getValue())){
                    limitOptions.add(String.valueOf(formatLimitOpt.getValue()));
                }
            }
        }
        Map<String,Object> values = new HashMap<>();
        values.put("fileFormat",fileFormat);
        values.put("limitOptions",limitOptions);
        return new ResultBean(values);
    }

    @Log(title = "删除文件格式", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/delete")
    public ResultBean deleteFormatByID(@RequestBody JSONObject params) {
        String deleteId = params.getString("deleteId");
        String[] deleteIdArray = deleteId.split(",");
        ArrayList<String> deleteIdList = new ArrayList<String>();
        Collections.addAll(deleteIdList, deleteIdArray);
        fileFormatService.delAll(deleteIdList);
        return new ResultBean();
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取格式最大sort
     * @Author:chenjiacheng
     * @Date:2018/11/22 15:04
     */
    @PostMapping("findFileFormatSort")
    public ResultBean findFileFormatSort(){

        return new ResultBean(fileFormatService.selectNextMaxSort());
    }



    /**
     * 获取文件格式类型
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/11 10:57
     */
    @PostMapping("fileFormatModelList")
    public ResultBean fileFormatModelList(){
        List<FileFormatModel.FileFormatModelVo> fileFormatModelVoList = Arrays.stream(FileFormatModel.values()).map(FileFormatModel.FileFormatModelVo::enumTo).collect(Collectors.toList());
        return new ResultBean(fileFormatModelVoList);
    }
}

