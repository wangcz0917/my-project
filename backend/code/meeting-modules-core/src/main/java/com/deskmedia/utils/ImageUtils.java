package com.deskmedia.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.codec.binary.Base64;
import sun.awt.image.BufferedImageGraphicsConfig;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Created on 2019/12/4.
 *
 * @author 叶振东
 */
public class ImageUtils {

    private static Map<String, String> colorMap = new HashMap<>();
    /**
     * 画笔
     */
    private static final String PENCIL = "Pencil";
    /**
     * 橡皮
     */
    private static final String ERASER = "Eraser";
    /**
     * 线
     */
    private static final String LINE = "Line";
    /**
     * 椭圆
     */
    private static final String ELLIPSE = "Ellipse";
    /**
     * 矩形
     */
    private static final String RECTANGLE = "Rectangle";

    static {
        colorMap.put("green", "16d543");
        colorMap.put("yellow", "e8b916");
        colorMap.put("blue", "2670ea");
        colorMap.put("black", "131416");
        colorMap.put("red", "ef2121");
    }

    /**
     * 十六进制转Color
     *
     * @param colorStr
     * @return java.awt.Color
     * @author yezhendong
     * @date 2019/12/4
     */
    public static Color stringToColor(String colorStr) {
        colorStr = colorMap.get(colorStr) == null ? colorStr : colorMap.get(colorStr);
        if ('#' == colorStr.charAt(0)) {
            colorStr = colorStr.substring(1);
        }
        return new Color(Integer.parseInt(colorStr, 16));
    }

    /**
     * 输入画图数据，源图片和输出地址，输出画图后的图片
     *
     * @param drawDataString
     * @param outPath
     * @return void
     * @author yezhendong
     * @date 2019/12/4
     */
    public static void drawImage(String drawDataString, int width, int height, String outPath) {
        drawImage(drawDataString, width, height, new File(outPath));
    }

    /**
     * 输入画图数据，源图片和输出地址，输出画图后的图片
     *
     * @param drawDataString
     * @param out
     * @return void
     * @author yezhendong
     * @date 2019/12/4
     */
    public static void drawImage(String drawDataString, int width, int height, File out) {
        JSONObject drawData = JSON.parseObject(drawDataString);
        JSONArray shapes = drawData.getJSONArray("shapes");
        Double scale = drawData.getDouble("scale");

        BufferedImage bufferedImage = null;
        try {
            bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            //把背景设为透明
            BufferedImageGraphicsConfig config = BufferedImageGraphicsConfig.getConfig(bufferedImage);
            bufferedImage = config.createCompatibleImage(width, height, Transparency.TRANSLUCENT);
            for (int i = 0; i < shapes.size(); i++) {
                JSONObject shape = shapes.getJSONObject(i);
                draw(bufferedImage, shape, scale);
            }
            ImageIO.write(bufferedImage, "PNG", out);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 根据类型画图
     *
     * @param shape
     * @param scale
     * @return void
     * @paam bufferedImage
     * @author yezhendong
     * @date 2019/12/4
     */
    public static void draw(BufferedImage bufferedImage, JSONObject shape, double scale) {
        Graphics2D g2d = bufferedImage.createGraphics();
        String type = shape.getString("className");
        JSONObject data = shape.getJSONObject("data");
        // 平滑曲线
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_DEFAULT);
        // 画笔和橡皮一类
        if (PENCIL.equals(type) || ERASER.equals(type)) {
            JSONArray points = data.getJSONArray("points");
            int size = points.size();
            int[] x = new int[size];
            int[] y = new int[size];
            float strokeWidth = (float) (points.getJSONObject(0).getFloat("size") / scale);
            Stroke stroke = new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10.0f);
            g2d.setStroke(stroke);
            if (PENCIL.equals(type)) {
                // 画笔设置颜色
                g2d.setColor(stringToColor(points.getJSONObject(0).getString("color")));
            } else {
                // 橡皮擦设置透明
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.CLEAR, 1.0f));
            }
            for (int i = 0; i < size; i++) {
                JSONObject point = points.getJSONObject(i);
                x[i] = (int) (point.getInteger("x") / scale);
                y[i] = (int) (point.getInteger("y")/ scale);
            }
            g2d.drawPolyline(x, y, size);
        } else {
            // 设置线段
            float strokeWidth = (float) (data.getFloat("strokeWidth") / scale);
            Stroke stroke = new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10.0f);
            g2d.setStroke(stroke);
            // 直线单独一类
            if (LINE.equals(type)) {
                int x1 = (int) (data.getInteger("x1") / scale);
                int y1 = (int) (data.getInteger("y1") / scale);
                int x2 = (int) (data.getInteger("x2") / scale);
                int y2 = (int) (data.getInteger("y2") / scale);
                g2d.setColor(stringToColor(data.getString("color")));
                g2d.drawLine(x1, y1, x2, y2);
            } else {
                // 椭圆和矩阵一类
                int x = (int) (data.getInteger("x") / scale);
                int y = (int) (data.getInteger("y") / scale);
                int width = (int) (data.getInteger("width") / scale);
                int height = (int) (data.getInteger("height") / scale);
                // 反向校正
                if (width < 0) {
                    width = Math.abs(width);
                    x -= width;
                }
                if (height < 0) {
                    height = Math.abs(height);
                    y -= height;
                }
                g2d.setColor(stringToColor(data.getString("strokeColor")));
                if(ELLIPSE.equals(type)) {
                    g2d.drawOval(x, y, width, height);
                } else {
                    g2d.drawRect(x, y, width, height);
                }
            }
        }
        g2d.dispose();
    }

    /**
     * base64转图片
     * @param base64
     * @param path
     * @return boolean
     * @author yezhendong
     * @date 2020/7/3
     */
    public static void base64ToImageFile(String base64, String path) throws IOException {
        // Base64解码
        byte[] bytes = Base64.decodeBase64(base64);
        try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes)) {
            BufferedImage bufferedImage =ImageIO.read(bis);
            ImageIO.write(bufferedImage, "png", new File(path));
        }
    }
}
