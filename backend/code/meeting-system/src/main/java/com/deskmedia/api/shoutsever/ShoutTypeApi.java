package com.deskmedia.api.shoutsever;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.shout.entity.ShoutDefine;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.ShoutType;
import com.deskmedia.business.shout.service.ShoutDefineService;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/shoutype")
public class ShoutTypeApi extends BaseApi {

    @Autowired
    private ShoutDefineService shoutDefineService;

    @Autowired
    private AttachmentService attachmentService;


    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${upload.url}")
    private String uploadUrl;

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取类型列表
     *
     * @param
     * @return
     * @Author:CHENJH
     * @Date: 2018/10/24 19:04
     */
    @Log(title = "获取呼叫类型列表", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/getShoutTypeList")
    public ResultBean getShoutTypeList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");

        //只获取自定义呼叫
        params.put("type", ShoutType.ZDY.getValue());
        // 获取分页集合数据
        IPage<ShoutDefine> page = shoutDefineService.findPage(params, pageNo, pageSize);
        // 获取集合数据循环附加访问ip地址数据
        page.getRecords().forEach(item -> item.setUploadUrl(uploadUrl));
        // 设置返回数据
        return new ResultBean(page);
    }

    @Log(title = "删除呼叫类型", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/delShoutType")
    public ResultBean delShoutType(@RequestBody JSONObject params) {
        ResultBean result = new ResultBean();
        String[] shoutIDs = params.getString("IDs").split(",");
        if (shoutIDs.length > 0) {
            shoutDefineService.delbyids(shoutIDs);
        }
        return result;
    }

    @PostMapping("/getinfobyid")
    public ResultBean getinfobyid(@RequestBody ShoutDefine shoutDefine) {
        ResultBean result = new ResultBean();
        if (!StringUtils.isEmpty(shoutDefine.getPkid())) {
            // 获取数据对象
            ShoutDefine shoutDefine1 = shoutDefineService.getById(shoutDefine.getPkid());
            // 获取集合数据循环附加访问ip地址数据
            shoutDefine1.setUploadUrl(uploadUrl);
            // 返回数据
            result.setData(shoutDefine1);
        } else {
            throw new OtherException("id不能为空");
        }
        return result;
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 上传呼叫类型
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/10/24 15:37
     */
    @Log(title = "上传呼叫类型", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/uploadShout")
    public ResultBean uploadShout(@RequestParam(required = false) MultipartFile Pfile, MultipartFile Mfile, ShoutDefine shoutDefine) {
        ResultBean result = new ResultBean();

        try (InputStream imageInputStream = Pfile == null ? null : Pfile.getInputStream(); InputStream audioInputStream = Mfile == null ? null : Mfile.getInputStream()) {

            if (Pfile != null) {
                String originalFilename = Pfile.getOriginalFilename();
                String extension = FilenameUtils.getExtension(originalFilename);
                if (!extension.equals("jpg") && !extension.equals("png") && !extension.equals("jpeg")) {
                    throw new OtherException("图片文件类型错误！");
                }
            }

            if (Mfile != null) {
                String originalMname = Mfile.getOriginalFilename();
                String extensionM = FilenameUtils.getExtension(originalMname);
                if (!extensionM.equals("mp3")) {
                    throw new OtherException("提示音文件类型错误！");
                }
            }
            if (Pfile == null && Mfile == null && StringUtils.isEmpty(shoutDefine.getPkid())) {
                throw new OtherException("文件不能为空！");
            }


            try {

                if (Pfile != null) {

                    String imageOriginalFilename = Pfile.getOriginalFilename();
                    String imageSuffix = imageOriginalFilename.substring(imageOriginalFilename.lastIndexOf(".") + 1);

                    //图片文件
                    String PfileName = attachmentService.upload(imageInputStream, imageSuffix, uploadRoot + FilePathEnum.shout_type_file.getValue());
                    String PfullPath = FilePathEnum.shout_type_file.getValue() + PfileName;
                    shoutDefine.setImgUrl(PfullPath);
                }
                if (Mfile != null) {

                    String audioOriginalFilename = Mfile.getOriginalFilename();

                    String audioSuffix = audioOriginalFilename.substring(audioOriginalFilename.lastIndexOf(".") + 1);

                    //音频文件
                    String MfileName = attachmentService.upload(audioInputStream, audioSuffix, uploadRoot + FilePathEnum.shout_type_file.getValue());
                    String MfullPath = FilePathEnum.shout_type_file.getValue() + MfileName;
                    shoutDefine.setBroadcastName(MfullPath);
                }

                shoutDefine.setType(ShoutType.ZDY.getValue());

                if (StringUtils.isEmpty(shoutDefine.getPkid())) {
                    shoutDefineService.save(shoutDefine);
                } else {
                    shoutDefineService.updateById(shoutDefine);
                }
            } catch (Exception e) {
                throw new OtherException("上传呼叫类型服务执行出错！", e);
            }

        } catch (OtherException otherException) {

            throw otherException;

        } catch (IOException e) {

            throw new OtherException("获取文件失败！", e);

        }

        result.setData(shoutDefine);

        return result;
    }

}
