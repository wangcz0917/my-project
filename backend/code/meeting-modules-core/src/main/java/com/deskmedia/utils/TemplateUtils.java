package com.deskmedia.utils;


import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.engine.freemarker.FreemarkerEngine;
import com.aspose.words.*;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.enumer.UserSignTypeEnum;
import com.deskmedia.exception.OtherException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 导出模板
 *
 * @Author:chenjiacheng
 * @Date:2018/12/28 10:24
 */
@Slf4j
public class TemplateUtils {


    /***
     * 模板所在目录 classpath:freemarker
     */
    private static final String TEMPLATE_PATH = "freemarker";




    public static void exportFreemarkerTemplate(String templateName, String outPath, Map<String, Object> params) {

        File outFile = new File(outPath);

        try (OutputStream fileOutputStream = new FileOutputStream(outFile)) {

            TemplateConfig templateConfig = new TemplateConfig(TEMPLATE_PATH, TemplateConfig.ResourceMode.CLASSPATH);

            templateConfig.setCharset(StandardCharsets.UTF_8);


            FreemarkerEngine freemarkerEngine = new FreemarkerEngine(templateConfig);

            Template template = freemarkerEngine.getTemplate(templateName);

            if (StringUtils.isEmpty(outPath)) {
                throw new FileNotFoundException("输出目录不存在");
            }

            //渲染并输出模板
            template.render(params, fileOutputStream);

        } catch (Exception e) {

            e.printStackTrace();

        }

    }


    public static void exportFreemarkerTemplate(String templateName, ByteArrayOutputStream bos, Map<String, Object> params) throws FileNotFoundException {

        TemplateConfig templateConfig = new TemplateConfig(TEMPLATE_PATH, TemplateConfig.ResourceMode.CLASSPATH);

        templateConfig.setCharset(StandardCharsets.UTF_8);

        FreemarkerEngine freemarkerEngine = new FreemarkerEngine(templateConfig);

        Template template = freemarkerEngine.getTemplate(templateName);
        if (bos == null) {
            throw new FileNotFoundException("目标流不存在");
        }

        //渲染并输出模板
        template.render(params, bos);
    }

    /**
     * 导出分页的签到word
     *
     * @param meetingName
     * @param outputPath
     * @param meetingTopicList
     * @param isMeetingModel
     * @return void
     * @author yezhendong
     * @date 2019/11/13
     */
    public static void exportAsposeSignTemplate(String meetingName, String outputPath, List<MeetingTopic> meetingTopicList, boolean isMeetingModel) throws OtherException {
        String[] headers = new String[]{"姓名", "职位", "单位", "签到时间", "手写图片"};
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream template = classLoader.getResourceAsStream("template/meetingSignTemplate.doc")) {
            Document doc = new Document(template);
            // 插入数据
            doc.getMailMerge().execute(new String[]{"meetingName"}, new String[]{meetingName + "会议签到信息"});
            DocumentBuilder builder = new DocumentBuilder(doc);
            // 定位书签设置为表格
            builder.moveToBookmark("table");
            // 循环议题集合数据
            for (int i = 0; i < meetingTopicList.size(); i++) {
                // 获取循环数据中的元素数据
                MeetingTopic meetingTopic = meetingTopicList.get(i);
                // 获取议题下的人员信息
                List<TopicUser> topicUsers = meetingTopic.getTopicUsers();
                // 判断是否是议题模式
                if (!isMeetingModel) {
                    // 判断是否不是第一页的数据则从新增加标题并增加新的一页
                    if (i != 0) {
                        // 光标移动到最后一页
                        builder.moveToDocumentEnd();
                        // 增加一页文档
                        builder.insertBreak(BreakType.SECTION_BREAK_NEW_PAGE);
                    }
                    // 水平居中
                    builder.getParagraphFormat().setAlignment(ParagraphAlignment.CENTER);
                    // 设置行高
                    builder.getRowFormat().setHeight(50);
                    // 设置字体加粗
                    builder.setBold(true);
                    // 是则设置议题标题
                    builder.writeln(meetingTopic.getTitle() + "议题：");
                    // 取消字体加粗
                    builder.setBold(false);
                }
                // 设置表头标志
                builder.getRowFormat().setHeadingFormat(true);
                // 水平居中
                builder.getParagraphFormat().setAlignment(ParagraphAlignment.CENTER);
                // 设置行高
                builder.getRowFormat().setHeight(50);
                // 单元垂直居中
                builder.getCellFormat().setVerticalAlignment(CellVerticalAlignment.CENTER);
                // 开始绘制表格
                builder.startTable();
                // 绘制表头
                for (int j = 0; j < headers.length; j++) {
                    // 插入单元格
                    builder.insertCell();
                    // 填写内容
                    builder.write(headers[j]);
                }
                // 结束行
                builder.endRow();
                topicUsers.sort(Comparator.comparing((TopicUser e) -> Optional.ofNullable(e).map(TopicUser::getUser).map(User::getSort).orElse(User.DEFAULT_SORT)).thenComparing(e -> e.getUser().getPkid()));
                // 循环议题人员信息
                topicUsers.forEach(topicUser -> {
                    // 设置标题格式属性
                    builder.getRowFormat().setHeadingFormat(false);
                    // 插入单元格
                    builder.insertCell();
                    // 名称
                    builder.write(topicUser.getUser().getUserName());
                    // 插入单元格
                    builder.insertCell();
                    // 职位
                    builder.write(StringUtils.isNotEmpty(topicUser.getUser().getUserRank()) ? topicUser.getUser().getUserRank() : "无");
                    // 插入单元格
                    builder.insertCell();
                    // 单位
                    builder.write(StringUtils.isNotEmpty(topicUser.getUser().getCompany()) ? topicUser.getUser().getCompany() : "无");
                    // 插入单元格
                    builder.insertCell();
                    // 签到时间
                    Date userSignTime = topicUser.getUserSignTime();
                    // 获取签到状态
                    Integer isSign = topicUser.getUserSignStatus();
                    // 判断签到的状态为空或者是未签到状态
                    if (isSign == null || UserSignTypeEnum.Absent.getValue().equals(isSign)) {
                        // 则输入未签到数据
                        builder.write("未签到");
                        // 判断是否是签到状态
                    } else if (UserSignTypeEnum.SignIn.getValue().equals(isSign)) {
                        // 判断签到的时间是否为空
                        if (userSignTime == null) {
                            // 为空则设置未签到
                            builder.write("未签到");
                        } else {
                            // 否则格式化时间
                            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            // 设置签到的时间
                            builder.write(format.format(userSignTime));
                        }
                        // 判断签到的状态是否是请假中
                    } else if (UserSignTypeEnum.AskOff.getValue().equals(isSign)) {
                        // 是则设置请假中数据
                        builder.write("请假中");
                    }
                    // 插入单元格
                    builder.insertCell();
                    try {
                        String signImgPath = topicUser.getSignImgPath();
                        // 图片地址不为空则插入图片
                        if (StringUtils.isNotEmpty(signImgPath)) {
                            // 判断人员是已签到的状态
                            if (UserSignTypeEnum.SignIn.getValue().equals(isSign)) {
                                // 签到图片
                                builder.insertImage(signImgPath, RelativeHorizontalPosition.MARGIN, 1, RelativeVerticalPosition.MARGIN, 1, 100, 30, WrapType.SQUARE);
                            } else {
                                // 否则填写未签到的内容
                                builder.write("人员未进行签到！");
                            }
                        } else {
                            // 填写内容
                            builder.write("签名信息不存在！");
                        }
                    } catch (Exception e) {
                        throw new OtherException("插入图片失败");
                    }
                    // 结束行
                    builder.endRow();
                });
                // 结束绘制
                builder.endTable();
            }
            // 保存路径
            doc.save(outputPath);
        } catch (Exception e) {
            e.printStackTrace();
            throw new OtherException("文件不存在", e);
        }

    }


    /**
     *
     * @author chenjiacheng
     * @since 2020/7/8 12:00
     * @param templateName
     * @param params
     * @return java.lang.String
     */
     public static String renderingTemplate(String templateName, Map<String, Object> params){

         TemplateConfig templateConfig = new TemplateConfig(TEMPLATE_PATH, TemplateConfig.ResourceMode.CLASSPATH);
         templateConfig.setCharset(StandardCharsets.UTF_8);
         FreemarkerEngine freemarkerEngine = new FreemarkerEngine(templateConfig);
         Template template = freemarkerEngine.getTemplate(templateName);
         String result = template.render(params);
         System.out.println(result);
         return result;
     }



}
