package com.deskmedia.api.system;


import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.business.system.entity.SystemFont;
import com.deskmedia.business.system.service.SystemFontService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.dto.message.messagequeue.FontChangeMessage;
import com.deskmedia.utils.FileUtils;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.io.BufferedInputStream;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 字体管理接口
 *
 * @author chenjc
 * @date 29/8/2024 14:29
 */
@Slf4j
@RestController
@RequestMapping("systemFont")
public class SystemFontApi extends BaseApi {

    @Autowired
    private SystemFontService systemFontService;
    @Autowired
    private UserService userService;
    @Autowired
    private AttachmentService attachmentService;

    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    private String uploadUrl;
    @Value("${slicing.service.url}")
    private String slicingServiceUrl;

    /**
     * 字体列表
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 29/8/2024 15:50
     */
    @PostMapping("list")
    public ResultBean list(@RequestBody JSONObject params) {

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("search", params.get("search"));

        Set<String> creatorIds = new HashSet<>();
        List<JSONObject> systemFontJsonList = systemFontService.findListByParams(queryParams).stream().map(systemFont -> {
            JSONObject systemFontJson = new JSONObject();
            systemFontJson.put("id", systemFont.getPkid());
            systemFontJson.put("fontName", systemFont.getFontName());
            systemFontJson.put("fontFamilyName", systemFont.getFontFamilyName());
            systemFontJson.put("createTime", systemFont.getCreateTime().getTime());
            systemFontJson.put("creator", systemFont.getCreator());
            systemFontJson.put("creator", systemFont.getCreator());
            systemFontJson.put("fontPath", uploadUrl + systemFont.getFontPath());
            creatorIds.add(systemFont.getCreator());
            return systemFontJson;
        }).collect(Collectors.toList());

        return new ResultBean(systemFontJsonList);
    }

    /**
     * 字体分页列表
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 29/8/2024 15:50
     */
    @PostMapping("page")
    public ResultBean page(@RequestBody JSONObject params) {

        // 分页页号
        int pageNo = params.getIntValue("pageNo");
        // 一页显示多少数据
        int pageSize = params.getIntValue("pageSize");
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("search", params.get("search"));

        Set<String> creatorIds = new HashSet<>();
        IPage<SystemFont> page = new Page<>(pageNo, pageSize);
        IPage<SystemFont> systemFontPage = systemFontService.findListByParams(page, queryParams);
        IPage<JSONObject> systemFontJsonPage = systemFontPage.convert(e -> {
            SystemFont systemFont = (SystemFont) e;
            JSONObject systemFontJson = new JSONObject();
            systemFontJson.put("id", systemFont.getPkid());
            systemFontJson.put("fontName", systemFont.getFontName());
            systemFontJson.put("fontFamilyName", systemFont.getFontFamilyName());
            systemFontJson.put("createTime", systemFont.getCreateTime().getTime());
            systemFontJson.put("creator", systemFont.getCreator());
            systemFontJson.put("fontPath", uploadUrl + systemFont.getFontPath());
            creatorIds.add(systemFont.getCreator());
            return systemFontJson;
        });

        //设置创建人信息
        Map<String, User> userMap = userService.getMapByIds(creatorIds);
        systemFontJsonPage.getRecords().

                parallelStream().

                forEach(e ->

                {
                    e.put("creatorName", Optional.ofNullable(userMap.get(e.getString("creator"))).map(User::getNickname).orElse(null));
                });

        return new

                ResultBean(systemFontJsonPage);
    }

    /**
     * 保存字体
     *
     * @param file
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 29/8/2024 15:51
     */
    @PostMapping("save")
    public ResultBean save(@RequestParam(required = false) MultipartFile file, String id, String fontName) {
        fontName = Optional.ofNullable(fontName).map(String::trim).orElse(null);

        if (file == null && BaseEntity.invalidPrimaryKey(id)) {
            return error("请选择字体文件");
        }

        if (StrUtil.isBlank(fontName)) {
            return error("请输入字体名称");
        }

        SystemFont systemFont = null;

        if (BaseEntity.validPrimaryKey(id)) {
            systemFont = systemFontService.getById(id);
            if (systemFont == null) {
                return error("未获取到字体信息");
            }
        }

        String fileStorePath = null;
        String fileStoreAbsolutePath = null;
        Font font = null;
        if (file != null) {
            String originalFilename = file.getOriginalFilename();
            fileStorePath = FilePathEnum.system_fonts_path.getValue().concat("/" + originalFilename);
            fileStoreAbsolutePath = uploadRoot + fileStorePath;
            try(InputStream inputStream = new BufferedInputStream(file.getInputStream())){
                attachmentService.upload(inputStream, fileStoreAbsolutePath);
            } catch (Exception e) {
                throw new OtherException("保存失败", e);
            }

            try(InputStream inputStream = Files.newInputStream(Paths.get(fileStoreAbsolutePath))){
                font = Font.createFont(Font.TRUETYPE_FONT, inputStream);
            } catch (Exception e) {
                throw new OtherException("无法识别的字体文件", e);
            }


        }


        if (systemFont == null) {

            try {

                systemFont = new SystemFont();
                systemFont.setFontName(fontName);
                systemFont.setFontPath(fileStorePath);
                systemFont.setFontFamilyName(font.getFamily());
                systemFontService.save(systemFont);
                //注册字体
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
                log.info(MessageFormat.format("已注册字体，字体名={0}，字体族名={1}，字体位置={2}", font.getFontName(), font.getFamily(), fileStoreAbsolutePath));
            } catch (Exception e) {

                File fileStoreFile = new File(fileStoreAbsolutePath);
                if (fileStoreFile.exists()) {
                    fileStoreFile.delete();
                }

                throw new OtherException("保存失败", e);
            }
        }
        //更新
        else {

            systemFont = systemFontService.getById(id);
            if (systemFont == null) {
                return error("未获取到字体信息，请刷新后重试！");
            }
            systemFont.setFontName(fontName);
            systemFontService.updateById(systemFont);
        }

        //字体文件变更
        if (file != null) {

            //通知slicing服务更新字体
            SystemFont finalSystemFont = systemFont;
            new Thread(() -> {

                FontChangeMessage fontChangeMessage = new FontChangeMessage();
                fontChangeMessage.setUploadRootPath(uploadRoot);
                fontChangeMessage.setFontFilePaths(Collections.singleton(finalSystemFont.getFontPath()));
                HttpResponse execute = HttpUtil.createPost(slicingServiceUrl.concat(ConstKit.SLICING_FONT_CHANGE_URL)).body(JSONObject.toJSONString(fontChangeMessage), MediaType.APPLICATION_JSON_VALUE).execute();
                if (execute.getStatus() != HttpStatus.OK.value()) {
                    throw new RuntimeException("向slicing服务注册字体失败");
                }

            }).start();
        }

        return success("保存成功");
    }


    /**
     * 删除字体
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 29/8/2024 15:51
     */
    @PostMapping("delete")
    public ResultBean delete(@RequestBody JSONObject params) {
        List<String> ids = Optional.ofNullable(params.getJSONArray("ids")).map(e -> e.toJavaList(String.class)).orElseGet(ArrayList::new);
        List<SystemFont> systemFonts = systemFontService.deleteByIds(new HashSet<>(ids), uploadRoot);
        return success("删除成功");
    }


}
