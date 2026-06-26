package com.slicing.init;


import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.slicing.api.PptToHtmlApi;
import com.slicing.api.SlicingApi;
import com.slicing.utils.SlicingConstKit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;


/**
 * Created with IntelliJ IDEA.
 * Description: 切图服务启动时获取正在切图的资料对其重新切图
 * @Author:chenjiacheng
 * @Date:2019/3/29 17:08
 */
@Component
public class InitRetryComponent {

    private final static Logger logger = LoggerFactory.getLogger(InitRetryComponent.class);

    @Value("${system.url}")
    private String systemUrl;

    @Autowired
    private SlicingApi slicingApi;

    @Autowired
    private PptToHtmlApi pptToHtmlApi;

    public void init() {

        new Thread(() -> {


            try {

                // 预处理ofd文件
                slicingApi.slicingOfd();

                //验证管理服务器URL是否为空
                if (StrUtil.isEmpty(systemUrl)) {

                    logger.error("获取切图中的资料信息时, 未获取到管理服务器URL 请检查配置", new NullPointerException());
                    return;
                }

                //延迟一段时间再去请求
                Thread.sleep(SlicingConstKit.FIND_ALL_SLICING_PROCESSED_DELAY);

                //获取切图中的资料信息
                String responseInfo = HttpUtil.post(systemUrl + SlicingConstKit.FIND_ALL_SLICING_PROCESSED, "", SlicingConstKit.FIND_ALL_SLICING_PROCESSED_TIMEOUT);

                if (StrUtil.isEmpty(responseInfo)) {

                    logger.error("获取切图中的资料信息时接口返回空数据");
                    return;
                }

                JSONObject responseInfoJson = JSONObject.parseObject(responseInfo);

                JSONObject dataJson = responseInfoJson.getJSONObject("data");

                //判断接口失败返回错误信息
                if (responseInfoJson.getInteger("code") == 1) {
                    logger.error(MessageFormat.format("获取切图中的资料信息时出现错误：{0}", responseInfoJson.getString("msg")));
                    return;
                }

                JSONArray slicingFiles = dataJson.getJSONArray("slicingFileList");

                if (slicingFiles == null || slicingFiles.isEmpty()) {

                    logger.warn("获取切图中的资料信息成功，但没有发现需要重新切图的资料");
                    return;
                }

                slicingApi.slicing(dataJson.toJSONString());

            } catch (JSONException e){
                logger.error("获取切图中的资料信息成功，但解析失败", e);
            } catch (Exception e){
                logger.error("获取切图中的资料信息失败", e);
            }


        }).start();


    }
}
