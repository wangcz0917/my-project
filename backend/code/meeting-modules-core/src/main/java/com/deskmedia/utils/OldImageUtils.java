package com.deskmedia.utils;

import cn.hutool.core.img.ColorUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.codec.binary.Base64;
import sun.awt.image.BufferedImageGraphicsConfig;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.*;

/**
 * Created on 2019/12/4.
 *
 * @author 叶振东
 */
public class OldImageUtils {

    private static final Map<String, String> colorMap = new HashMap<>();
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
     * pdf.js 解析字段
     */
    private enum PdfEnum {
        x("left", "canvas:起点x"),
        y("top", "canvas:起点y"),
        width("width", "canvas:宽度"),
        height("height", "canvas:宽度"),
        type("type", "批注类型"),
        pencil("path", "笔"),
        textbox("textbox", "笔"),
        highlighter("path", "荧光笔"),
        line("line", "直线"),
        ellipse("ellipse", "椭圆"),
        rectangle("path", "矩形"),
        curve("wavy_line_with_arrow", "曲线"),
        points("path","笔迹每个数据点"),//与批注类型的不是同一级的字段
        curveLine("objects","曲线每个数据线"),//与批注类型的不是同一级的字段
        strokeWidth("strokeWidth","数据点粗细"),
        strokeColor("stroke","数据点颜色"),
        strokeColorCurve("_source","数据点颜色数组"),
        x1line("x_1","直线第一个点x"),
        y1line("y_1","直线第一个点y"),
        x2line("x_2","直线第二个点x"),
        y2line("y_2","直线第二个点y"),
        againstScale("againstScale","文件缩放比例"),
        angle("angle","角度"),
        ;
        public String name, comment;
        PdfEnum(String name, String comment) {
            this.name = name;
            this.comment = comment;
        }
        public String getName() {
            return name;
        }
    }


    /**
     * @author XanderYe
     * @date 2020/2/14
     */

    @Data
    @AllArgsConstructor
    public static class Point {
        private Double x;
        private Double y;
        private Float size;
        private String color;
    }

    /**
     * 画一张空白图
     *
     * @param width
     * @param height
     * @param outPath
     * @return void
     * @author yezhendong
     * @date 2020/2/14
     */
    public static void drawBlankImage(int width, int height, String outPath) {
        BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        //把背景设为透明
        BufferedImageGraphicsConfig config = BufferedImageGraphicsConfig.getConfig(bufferedImage);
        bufferedImage = config.createCompatibleImage(width, height, Transparency.TRANSLUCENT);
        try {
            ImageIO.write(bufferedImage, "png", new File(outPath));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        //String canvasData = "{\"objects\":[{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",126.224,154.466],[\"Q\",126.22,154.47,126.22,154.025],[\"Q\",126.22,153.58,125.775,154.91500000000002],[\"Q\",125.33,156.25,124.445,158.47],[\"Q\",123.56,160.69,122.67,162.025],[\"Q\",121.78,163.36,121.33500000000001,163.805],[\"Q\",120.89,164.25,119.11,166.91500000000002],[\"Q\",117.33,169.58,115.11,174.91500000000002],[\"Q\",112.89,180.25,112,182.47],[\"Q\",111.11,184.69,109.33500000000001,188.245],[\"Q\",107.56,191.8,107.11500000000001,192.245],[\"Q\",106.67,192.69,106.225,193.57999999999998],[\"L\",105.776,194.474]],\"top\":1176.22,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":270,\"flipX\":false,\"id\":\"97f3d7b0-4569-1223-76fb-961a0f6d8ffd\",\"flipY\":false,\"height\":40.72,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":151.76,\"width\":20.45,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",124.43599999999999,149.136],[\"Q\",124.44,149.14,124.88499999999999,149.14],[\"Q\",125.33,149.14,126.22,149.58499999999998],[\"Q\",127.11,150.03,128.445,150.91500000000002],[\"Q\",129.78,151.8,130.67000000000002,153.135],[\"Q\",131.56,154.47,132.89,156.695],[\"Q\",134.22,158.92,137.32999999999998,163.805],[\"Q\",140.44,168.69,143.11,173.57999999999998],[\"Q\",145.78,178.47,147.11,180.25],[\"Q\",148.44,182.03,148.885,183.805],[\"Q\",149.33,185.58,150.22000000000003,186.47000000000003],[\"Q\",151.11,187.36,152.445,188.25],[\"Q\",153.78,189.14,154.225,190.02999999999997],[\"L\",154.67399999999998,190.92399999999998]],\"top\":1157.56,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":270,\"flipX\":false,\"id\":\"b8abd8dd-d95a-e535-4ebf-9cd4a7b6778b\",\"flipY\":false,\"height\":41.79,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":147.14,\"width\":30.24,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",127.11,166.916],[\"Q\",127.11,166.92,127.11,167.36],[\"Q\",127.11,167.8,127.11,169.135],[\"Q\",127.11,170.47,127.11,172.695],[\"Q\",127.11,174.92,127.11,175.805],[\"Q\",127.11,176.69,127.11,177.57999999999998],[\"Q\",127.11,178.47,127.11,181.135],[\"Q\",127.11,183.8,127.11,185.58],[\"L\",127.11,187.364]],\"top\":1154.89,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":270,\"flipX\":false,\"id\":\"f231a595-81ec-fe24-199f-67e713dea19b\",\"flipY\":false,\"height\":20.45,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":164.92,\"width\":0,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",103.996,194.47],[\"Q\",104,194.47,104.89,194.47],[\"Q\",105.78,194.47,108.445,194.47],[\"Q\",111.11,194.47,112,194.47],[\"Q\",112.89,194.47,115.555,194.47],[\"Q\",118.22,194.47,120.89,194.91500000000002],[\"Q\",123.56,195.36,124,195.36],[\"Q\",124.44,195.36,125.33,195.805],[\"Q\",126.22,196.25,130.66500000000002,195.36],[\"Q\",135.11,194.47,136.89,194.47],[\"Q\",138.67,194.47,141.77999999999997,193.57999999999998],[\"Q\",144.89,192.69,145.33499999999998,192.245],[\"Q\",145.78,191.8,146.225,191.8],[\"Q\",146.67,191.8,147.115,191.8],[\"Q\",147.56,191.8,148,191.8],[\"Q\",148.44,191.8,148.885,191.8],[\"Q\",149.33,191.8,149.775,191.8],[\"Q\",150.22,191.8,151.11,191.36],[\"Q\",152,190.92,152.445,190.92],[\"Q\",152.89,190.92,153.33499999999998,190.92],[\"Q\",153.78,190.92,154.67000000000002,190.92],[\"Q\",155.56,190.92,156,190.475],[\"Q\",156.44,190.03,157.32999999999998,190.03],[\"L\",158.224,190.03]],\"top\":1178,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":270,\"flipX\":false,\"id\":\"6bf94a3c-565c-f841-5407-80b13799c402\",\"flipY\":false,\"height\":6.07,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":188.03,\"width\":54.23,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",238,56.386],[\"Q\",238,56.39,238,56.64],[\"Q\",238,56.89,238,57.64],[\"Q\",238,58.39,237.75,59.14],[\"Q\",237.5,59.89,237.25,60.64],[\"Q\",237,61.39,235.25,64.39],[\"Q\",233.5,67.39,232.25,69.64],[\"Q\",231,71.89,230.5,73.14],[\"Q\",230,74.39,229.25,75.89],[\"Q\",228.5,77.39,228,78.39],[\"Q\",227.5,79.39,227,80.39],[\"Q\",226.5,81.39,226.25,81.89],[\"Q\",226,82.39,226,82.64],[\"Q\",226,82.89,225.5,83.39],[\"Q\",225,83.89,224.5,84.64],[\"Q\",224,85.39,223.75,86.14],[\"Q\",223.5,86.89,223.25,87.64],[\"Q\",223,88.39,222.75,88.64],[\"Q\",222.5,88.89,222,89.64],[\"Q\",221.5,90.39,221.25,91.14],[\"Q\",221,91.89,220.25,93.14],[\"Q\",219.5,94.39,218.5,95.39],[\"L\",217.496,96.394]],\"top\":1225.61,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":180,\"flipX\":false,\"id\":\"f029b676-633a-be8c-06d9-36a4007a1f1d\",\"flipY\":false,\"height\":40.01,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":504.5,\"width\":20.5,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",239.496,47.886],[\"Q\",239.5,47.89,240.25,47.89],[\"Q\",241,47.89,242.25,49.14],[\"Q\",243.5,50.39,244.75,51.39],[\"Q\",246,52.39,246.75,53.39],[\"Q\",247.5,54.39,252,59.64],[\"Q\",256.5,64.89,257.25,65.89],[\"Q\",258,66.89,259.75,69.39],[\"Q\",261.5,71.89,261.75,72.89],[\"Q\",262,73.89,262.5,74.89],[\"Q\",263,75.89,264.5,78.14],[\"Q\",266,80.39,266.75,82.39],[\"Q\",267.5,84.39,268,85.39],[\"Q\",268.5,86.39,269,87.39],[\"Q\",269.5,88.39,270.25,89.89],[\"Q\",271,91.39,272.25,93.89],[\"Q\",273.5,96.39,274.25,97.14],[\"Q\",275,97.89,275.25,98.14],[\"Q\",275.5,98.39,275.5,98.64],[\"Q\",275.5,98.89,275.5,99.14],[\"Q\",275.5,99.39,275.75,99.89],[\"Q\",276,100.39,276.75,101.64],[\"L\",277.504,102.894]],\"top\":1234.11,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":180,\"flipX\":false,\"id\":\"713f45bd-e33c-4963-4fe3-5dd23420f84a\",\"flipY\":false,\"height\":55.01,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":482.5,\"width\":38.01,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",237.996,72.89],[\"Q\",238,72.89,238.25,72.89],[\"Q\",238.5,72.89,238.75,72.89],[\"Q\",239,72.89,239.5,72.89],[\"Q\",240,72.89,240.5,72.89],[\"Q\",241,72.89,241.25,72.89],[\"Q\",241.5,72.89,242,72.89],[\"Q\",242.5,72.89,242.75,72.89],[\"Q\",243,72.89,243.25,72.89],[\"Q\",243.5,72.89,243.75,72.89],[\"Q\",244,72.89,244.25,72.89],[\"Q\",244.5,72.89,244.75,72.89],[\"Q\",245,72.89,245,73.89],[\"Q\",245,74.89,244.75,75.64],[\"Q\",244.5,76.39,244.5,76.64],[\"Q\",244.5,76.89,243.75,78.39],[\"Q\",243,79.89,242.75,80.39],[\"Q\",242.5,80.89,242.25,80.89],[\"Q\",242,80.89,241.75,81.14],[\"Q\",241.5,81.39,241.25,81.39],[\"Q\",241,81.39,240.75,81.39],[\"Q\",240.5,81.39,240.25,81.39],[\"Q\",240,81.39,239.5,81.64],[\"Q\",239,81.89,238.25,82.14],[\"Q\",237.5,82.39,237.25,82.39],[\"Q\",237,82.39,236.5,82.64],[\"Q\",236,82.89,236,83.14],[\"Q\",236,83.39,236,83.64],[\"Q\",236,83.89,237.25,84.14],[\"Q\",238.5,84.39,239,84.64],[\"Q\",239.5,84.89,240.75,85.14],[\"Q\",242,85.39,243,85.64],[\"Q\",244,85.89,244.75,85.89],[\"Q\",245.5,85.89,246.5,85.89],[\"Q\",247.5,85.89,247.75,85.89],[\"Q\",248,85.89,248.25,85.89],[\"Q\",248.5,85.89,249,85.89],[\"Q\",249.5,85.89,249.75,85.89],[\"Q\",250,85.89,250.25,85.89],[\"Q\",250.5,85.89,250.75,85.89],[\"Q\",251,85.89,251.25,85.89],[\"Q\",251.5,85.89,251.75,85.89],[\"Q\",252,85.89,252.5,85.89],[\"L\",253.004,85.89]],\"top\":1209.11,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":180,\"flipX\":false,\"id\":\"c8fcb8e8-be4c-66ba-8a22-7cd0e1ae6413\",\"flipY\":false,\"height\":13,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":486,\"width\":17,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",214.496,94.386],[\"Q\",214.5,94.39,214.75,94.39],[\"Q\",215,94.39,216.25,94.64],[\"Q\",217.5,94.89,220.5,95.64],[\"Q\",223.5,96.39,226,96.64],[\"Q\",228.5,96.89,231.5,96.89],[\"Q\",234.5,96.89,237,96.89],[\"Q\",239.5,96.89,241.75,97.14],[\"Q\",244,97.39,245,97.39],[\"Q\",246,97.39,246.25,97.39],[\"Q\",246.5,97.39,247,97.39],[\"Q\",247.5,97.39,248.75,97.39],[\"Q\",250,97.39,252,97.14],[\"Q\",254,96.89,254.5,96.89],[\"Q\",255,96.89,255.5,96.89],[\"Q\",256,96.89,256.5,96.89],[\"Q\",257,96.89,257.25,96.89],[\"Q\",257.5,96.89,258.25,96.64],[\"Q\",259,96.39,259.25,96.39],[\"Q\",259.5,96.39,260.25,96.39],[\"Q\",261,96.39,261.5,96.14],[\"Q\",262,95.89,262.5,95.89],[\"Q\",263,95.89,263.5,95.64],[\"Q\",264,95.39,264.25,95.39],[\"Q\",264.5,95.39,264.75,95.39],[\"Q\",265,95.39,266,95.14],[\"Q\",267,94.89,268,94.89],[\"Q\",269,94.89,269.5,94.89],[\"Q\",270,94.89,271,94.89],[\"L\",272.004,94.89]],\"top\":1187.61,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":180,\"flipX\":false,\"id\":\"b2ef6710-5c31-6a70-09d2-b38384d07a62\",\"flipY\":false,\"height\":3,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":507.5,\"width\":57.51,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",728.89,140.246],[\"Q\",728.89,140.25,729.335,140.25],[\"Q\",729.78,140.25,729.78,142.47],[\"Q\",729.78,144.69,728.89,154.47],[\"Q\",728,164.25,727.5550000000001,167.36],[\"Q\",727.11,170.47,725.7750000000001,177.57999999999998],[\"Q\",724.44,184.69,721.7750000000001,190.915],[\"Q\",719.11,197.14,717.335,201.14],[\"Q\",715.56,205.14,712.4449999999999,213.14],[\"Q\",709.33,221.14,708.4449999999999,223.805],[\"Q\",707.56,226.47,706.2249999999999,229.135],[\"Q\",704.89,231.8,704,234.47],[\"Q\",703.11,237.14,702.22,240.695],[\"Q\",701.33,244.25,701.33,245.14],[\"Q\",701.33,246.03,700.885,247.805],[\"Q\",700.44,249.58,700,250.025],[\"L\",699.5559999999999,250.474]],\"top\":697.56,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":90,\"flipX\":false,\"id\":\"60ba26cf-3f5d-5d7a-3c0d-62212ab33136\",\"flipY\":false,\"height\":110.23,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":581.75,\"width\":30.22,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",728.89,132.246],[\"Q\",728.89,132.25,729.335,132.25],[\"Q\",729.78,132.25,729.78,132.695],[\"Q\",729.78,133.14,730.2249999999999,133.14],[\"Q\",730.67,133.14,730.67,133.58499999999998],[\"Q\",730.67,134.03,732.4449999999999,135.805],[\"Q\",734.22,137.58,735.5550000000001,139.805],[\"Q\",736.89,142.03,740.89,147.36],[\"Q\",744.89,152.69,747.5550000000001,155.36],[\"Q\",750.22,158.03,753.33,162.475],[\"Q\",756.44,166.92,758.22,169.14],[\"Q\",760,171.36,762.22,174.47000000000003],[\"Q\",764.44,177.58,766.22,181.135],[\"Q\",768,184.69,772,190.47],[\"Q\",776,196.25,778.22,200.25],[\"Q\",780.44,204.25,780.885,204.25],[\"Q\",781.33,204.25,781.7750000000001,204.695],[\"Q\",782.22,205.14,782.22,206.02999999999997],[\"Q\",782.22,206.92,782.665,207.36],[\"Q\",783.11,207.8,784,209.135],[\"Q\",784.89,210.47,785.335,211.36],[\"Q\",785.78,212.25,786.67,212.695],[\"Q\",787.56,213.14,788,213.58499999999998],[\"Q\",788.44,214.03,789.33,215.805],[\"Q\",790.22,217.58,792,220.69],[\"Q\",793.78,223.8,794.2249999999999,225.135],[\"Q\",794.67,226.47,795.5550000000001,228.25],[\"Q\",796.44,230.03,796.885,230.91500000000002],[\"Q\",797.33,231.8,797.7750000000001,232.245],[\"Q\",798.22,232.69,798.665,233.135],[\"L\",799.114,233.584]],\"top\":726.89,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":90,\"flipX\":false,\"id\":\"01fb706c-ea7b-2db0-d11d-51eb6b164410\",\"flipY\":false,\"height\":101.34,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":589.75,\"width\":70.22,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",735.996,182.92],[\"Q\",736,182.92,736.4449999999999,182.92],[\"Q\",736.89,182.92,737.78,182.92],[\"Q\",738.67,182.92,741.335,184.695],[\"Q\",744,186.47,746.22,187.805],[\"Q\",748.44,189.14,750.22,189.58499999999998],[\"Q\",752,190.03,754.22,190.475],[\"Q\",756.44,190.92,757.33,190.92],[\"Q\",758.22,190.92,759.11,191.36],[\"Q\",760,191.8,760.4449999999999,192.245],[\"Q\",760.89,192.69,761.335,193.135],[\"Q\",761.78,193.58,761.78,194.025],[\"Q\",761.78,194.47,761.78,195.36],[\"Q\",761.78,196.25,759.5550000000001,198.91500000000002],[\"Q\",757.33,201.58,756.4449999999999,202.47000000000003],[\"Q\",755.56,203.36,754.2249999999999,203.805],[\"Q\",752.89,204.25,750.665,205.14],[\"Q\",748.44,206.03,746.22,206.03],[\"Q\",744,206.03,742.665,206.03],[\"Q\",741.33,206.03,739.5550000000001,206.03],[\"Q\",737.78,206.03,736.89,206.475],[\"Q\",736,206.92,736.4449999999999,207.36],[\"Q\",736.89,207.8,738.2249999999999,208.69],[\"Q\",739.56,209.58,740.4449999999999,210.47000000000003],[\"Q\",741.33,211.36,743.5550000000001,212.695],[\"Q\",745.78,214.03,748.4449999999999,214.91500000000002],[\"Q\",751.11,215.8,752,216.245],[\"Q\",752.89,216.69,754.2249999999999,217.135],[\"Q\",755.56,217.58,756.4449999999999,218.025],[\"Q\",757.33,218.47,757.7750000000001,219.36],[\"Q\",758.22,220.25,758.22,220.695],[\"Q\",758.22,221.14,756,222.02999999999997],[\"Q\",753.78,222.92,752.4449999999999,223.805],[\"Q\",751.11,224.69,748.89,226.025],[\"Q\",746.67,227.36,744.89,228.25],[\"Q\",743.11,229.14,742.22,229.58499999999998],[\"Q\",741.33,230.03,740,230.91500000000002],[\"Q\",738.67,231.8,738.2249999999999,231.8],[\"Q\",737.78,231.8,736.4449999999999,232.245],[\"Q\",735.11,232.69,733.7750000000001,232.69],[\"Q\",732.44,232.69,730.665,232.69],[\"Q\",728.89,232.69,727.11,232.69],[\"L\",725.326,232.69]],\"top\":723.33,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":90,\"flipX\":false,\"id\":\"993e8f3b-e08f-4f90-8cfd-23727ac643d9\",\"flipY\":false,\"height\":49.77,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":539.08,\"width\":36.45,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",692.436,240.686],[\"Q\",692.44,240.69,693.33,241.135],[\"Q\",694.22,241.58,696.4449999999999,242.025],[\"Q\",698.67,242.47,704.4449999999999,243.805],[\"Q\",710.22,245.14,712.89,245.14],[\"Q\",715.56,245.14,719.56,245.14],[\"Q\",723.56,245.14,725.335,245.14],[\"Q\",727.11,245.14,731.5550000000001,245.14],[\"Q\",736,245.14,739.11,245.14],[\"Q\",742.22,245.14,745.7750000000001,244.25],[\"Q\",749.33,243.36,751.11,243.36],[\"Q\",752.89,243.36,756.4449999999999,242.91500000000002],[\"Q\",760,242.47,762.22,242.025],[\"Q\",764.44,241.58,766.22,241.135],[\"Q\",768,240.69,768.4449999999999,240.69],[\"Q\",768.89,240.69,769.78,240.69],[\"Q\",770.67,240.69,772,240.69],[\"Q\",773.33,240.69,773.7750000000001,240.245],[\"Q\",774.22,239.8,774.665,239.8],[\"Q\",775.11,239.8,776,239.36],[\"Q\",776.89,238.92,777.78,238.92],[\"Q\",778.67,238.92,779.115,238.92],[\"Q\",779.56,238.92,780.89,238.02999999999997],[\"Q\",782.22,237.14,783.11,236.695],[\"Q\",784,236.25,784.4449999999999,236.25],[\"Q\",784.89,236.25,785.78,235.805],[\"Q\",786.67,235.36,788,235.36],[\"Q\",789.33,235.36,791.11,234.91500000000002],[\"Q\",792.89,234.47,793.78,234.47],[\"Q\",794.67,234.47,796,234.025],[\"Q\",797.33,233.58,798.22,233.58],[\"L\",799.114,233.58]],\"top\":690.44,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":90,\"flipX\":false,\"id\":\"ed2a6f0b-41c2-25dc-b75b-3a8d20ce4f3b\",\"flipY\":false,\"height\":11.56,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":488.42,\"width\":106.68,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",240.004,609.386],[\"Q\",240,609.39,239.75,609.64],[\"Q\",239.5,609.89,238.75,611.14],[\"Q\",238,612.39,236.25,615.64],[\"Q\",234.5,618.89,231.5,624.14],[\"Q\",228.5,629.39,227,631.39],[\"Q\",225.5,633.39,224.25,635.14],[\"Q\",223,636.89,221.5,638.39],[\"Q\",220,639.89,219.5,641.14],[\"Q\",219,642.39,217.25,644.64],[\"Q\",215.5,646.89,213.25,650.39],[\"Q\",211,653.89,210.25,655.14],[\"Q\",209.5,656.39,208.25,657.89],[\"Q\",207,659.39,206.5,660.39],[\"Q\",206,661.39,206,661.64],[\"Q\",206,661.89,205.75,662.39],[\"L\",205.496,662.894]],\"top\":607.39,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":0,\"flipX\":false,\"id\":\"3ada08a6-846a-400f-b7d2-22b99dcc1122\",\"flipY\":false,\"height\":53.51,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":203.5,\"width\":34.51,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",240.996,607.386],[\"Q\",241,607.39,243,609.14],[\"Q\",245,610.89,247.5,613.14],[\"Q\",250,615.39,253,617.89],[\"Q\",256,620.39,260,624.64],[\"Q\",264,628.89,267.5,632.39],[\"Q\",271,635.89,275.5,640.14],[\"Q\",280,644.39,282.5,646.64],[\"Q\",285,648.89,287.25,650.89],[\"Q\",289.5,652.89,291.25,655.14],[\"Q\",293,657.39,294,658.39],[\"Q\",295,659.39,295.75,659.89],[\"L\",296.504,660.394]],\"top\":605.39,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":0,\"flipX\":false,\"id\":\"372f32d0-12e2-8ecd-9efa-e7b23fedc322\",\"flipY\":false,\"height\":53.01,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":239,\"width\":55.51,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",234.496,632.39],[\"Q\",234.5,632.39,234.75,632.39],[\"Q\",235,632.39,235.25,632.39],[\"Q\",235.5,632.39,235.5,632.89],[\"Q\",235.5,633.39,235.75,633.64],[\"Q\",236,633.89,236.25,634.14],[\"Q\",236.5,634.39,236.5,636.14],[\"Q\",236.5,637.89,236.5,638.64],[\"Q\",236.5,639.39,236.75,639.89],[\"Q\",237,640.39,237.5,640.64],[\"Q\",238,640.89,239,641.64],[\"Q\",240,642.39,240.5,642.89],[\"Q\",241,643.39,241.75,643.64],[\"Q\",242.5,643.89,243,644.14],[\"Q\",243.5,644.39,244.5,644.39],[\"Q\",245.5,644.39,245.75,644.64],[\"Q\",246,644.89,246.5,644.89],[\"Q\",247,644.89,248.25,644.89],[\"Q\",249.5,644.89,250,644.89],[\"Q\",250.5,644.89,250.75,644.89],[\"Q\",251,644.89,251.5,644.64],[\"Q\",252,644.39,252.25,644.39],[\"Q\",252.5,644.39,252.5,644.14],[\"Q\",252.5,643.89,252.75,643.89],[\"Q\",253,643.89,253.25,643.89],[\"Q\",253.5,643.89,253.5,643.64],[\"Q\",253.5,643.39,253.75,643.14],[\"Q\",254,642.89,254.25,642.89],[\"Q\",254.5,642.89,255,642.39],[\"L\",255.504,641.886]],\"top\":630.39,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":0,\"flipX\":false,\"id\":\"3e7a8e1f-56ae-5f32-3556-b2bf7dc79839\",\"flipY\":false,\"height\":12.5,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":232.5,\"width\":21.01,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",245,630.386],[\"Q\",245,630.39,245,631.64],[\"Q\",245,632.89,245,634.89],[\"Q\",245,636.89,244.75,638.39],[\"Q\",244.5,639.89,244,641.64],[\"Q\",243.5,643.39,243.25,643.89],[\"Q\",243,644.39,243,644.89],[\"Q\",243,645.39,243,646.39],[\"Q\",243,647.39,242.75,647.89],[\"Q\",242.5,648.39,242.5,649.14],[\"Q\",242.5,649.89,242.5,650.39],[\"Q\",242.5,650.89,242.5,651.14],[\"Q\",242.5,651.39,242.5,651.64],[\"Q\",242.5,651.89,242.25,652.14],[\"Q\",242,652.39,241.75,653.64],[\"Q\",241.5,654.89,241.5,655.14],[\"Q\",241.5,655.39,241.5,656.14],[\"L\",241.5,656.894]],\"top\":628.39,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":0,\"flipX\":false,\"id\":\"0c94c653-f440-ce31-477b-8abf952d6472\",\"flipY\":false,\"height\":26.51,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":239.5,\"width\":3.5,\"opacity\":1,\"strokeMiterLimit\":10},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",210.496,657.89],[\"Q\",210.5,657.89,210.75,657.89],[\"Q\",211,657.89,212.25,657.89],[\"Q\",213.5,657.89,218,658.39],[\"Q\",222.5,658.89,230.5,659.39],[\"Q\",238.5,659.89,242.25,659.89],[\"Q\",246,659.89,248,659.89],[\"Q\",250,659.89,250.25,659.89],[\"Q\",250.5,659.89,256,659.39],[\"Q\",261.5,658.89,262.25,658.89],[\"Q\",263,658.89,263.25,658.89],[\"Q\",263.5,658.89,264,658.89],[\"Q\",264.5,658.89,265,658.89],[\"Q\",265.5,658.89,266.25,658.89],[\"Q\",267,658.89,267.25,658.89],[\"Q\",267.5,658.89,268.25,658.89],[\"Q\",269,658.89,270.25,658.89],[\"Q\",271.5,658.89,272.75,658.89],[\"Q\",274,658.89,274.25,658.89],[\"Q\",274.5,658.89,274.75,658.89],[\"Q\",275,658.89,275.75,658.89],[\"Q\",276.5,658.89,277,658.89],[\"Q\",277.5,658.89,278,658.89],[\"Q\",278.5,658.89,279,658.89],[\"Q\",279.5,658.89,280,658.89],[\"Q\",280.5,658.89,280.75,658.89],[\"Q\",281,658.89,281.25,658.89],[\"Q\",281.5,658.89,282.25,658.89],[\"Q\",283,658.89,283.25,658.89],[\"Q\",283.5,658.89,283.5,658.64],[\"Q\",283.5,658.39,283.75,658.39],[\"Q\",284,658.39,284.25,658.39],[\"Q\",284.5,658.39,284.75,658.39],[\"Q\",285,658.39,285.25,658.39],[\"Q\",285.5,658.39,286.75,658.39],[\"Q\",288,658.39,289.25,658.14],[\"L\",290.504,657.886]],\"top\":655.89,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":0,\"flipX\":false,\"id\":\"6935394c-b52d-dbcf-41cb-38119b3fe6ac\",\"flipY\":false,\"height\":2,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"version\":\"4.6.0\",\"stroke\":\"#2482D9\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":208.5,\"width\":80.01,\"opacity\":1,\"strokeMiterLimit\":10}],\"version\":\"4.6.0\"}";

        String canvasData = "{\"objects\":[{\"underline\":false,\"skewX\":0,\"skewY\":0,\"type\":\"textbox\",\"pathSide\":\"left\",\"scaleX\":1,\"scaleY\":1,\"pathStartOffset\":0,\"fontFamily\":\"宋体\",\"fillRule\":\"nonzero\",\"text\":\"国家国家国家\",\"id\":\"11fca419-ede4-a5df-7dcb-ad459a240448\",\"fontWeight\":\"normal\",\"height\":20.34,\"strokeDashOffset\":0,\"visible\":true,\"paintFirst\":\"fill\",\"textAlign\":\"left\",\"originX\":\"left\",\"originY\":\"top\",\"fill\":\"#650214\",\"fontStyle\":\"normal\",\"version\":\"4.6.0\",\"textBackgroundColor\":\"\",\"strokeLineJoin\":\"miter\",\"left\":117.95,\"fontSize\":18,\"styles\":{\"0\":{\"2\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#650214\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"3\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#650214\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"4\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#650214\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"5\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#650214\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false}}},\"strokeWidth\":1,\"strokeUniform\":false,\"charSpacing\":0,\"linethrough\":false,\"top\":389.57,\"strokeLineCap\":\"butt\",\"angle\":0,\"flipX\":false,\"flipY\":false,\"overline\":false,\"direction\":\"ltr\",\"splitByGrapheme\":false,\"backgroundColor\":\"\",\"globalCompositeOperation\":\"source-over\",\"minWidth\":20,\"isNew\":false,\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"width\":300,\"lineHeight\":1.16,\"opacity\":1,\"strokeMiterLimit\":4},{\"underline\":false,\"skewX\":0,\"skewY\":0,\"type\":\"textbox\",\"pathSide\":\"left\",\"scaleX\":1,\"scaleY\":1,\"pathStartOffset\":0,\"fontFamily\":\"宋体\",\"fillRule\":\"nonzero\",\"text\":\"国家国家国家国家1\\n国家国家国家国家2\",\"id\":\"24e01fa2-39ff-fa7d-6ee1-19ecab26ffa5\",\"fontWeight\":\"normal\",\"height\":43.93,\"strokeDashOffset\":0,\"visible\":true,\"paintFirst\":\"fill\",\"textAlign\":\"left\",\"originX\":\"left\",\"originY\":\"top\",\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"version\":\"4.6.0\",\"textBackgroundColor\":\"\",\"strokeLineJoin\":\"miter\",\"left\":117.95,\"fontSize\":18,\"styles\":{\"0\":{\"4\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"5\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"6\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"7\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"8\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false}},\"1\":{\"0\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"1\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"2\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"3\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"4\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"5\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"6\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"7\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"8\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false},\"9\":{\"strokeWidth\":1,\"fontFamily\":\"宋体\",\"underline\":false,\"deltaY\":0,\"fontSize\":18,\"fill\":\"#00FF00\",\"fontStyle\":\"normal\",\"overline\":false,\"textBackgroundColor\":\"\",\"fontWeight\":\"normal\",\"linethrough\":false}}},\"strokeWidth\":1,\"strokeUniform\":false,\"charSpacing\":0,\"linethrough\":false,\"top\":413.27,\"strokeLineCap\":\"butt\",\"angle\":0,\"flipX\":false,\"flipY\":false,\"overline\":false,\"direction\":\"ltr\",\"splitByGrapheme\":false,\"backgroundColor\":\"\",\"globalCompositeOperation\":\"source-over\",\"minWidth\":20,\"isNew\":false,\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"width\":300,\"lineHeight\":1.16,\"opacity\":1,\"strokeMiterLimit\":4},{\"strokeWidth\":4,\"strokeUniform\":false,\"skewX\":0,\"skewY\":0,\"type\":\"path\",\"scaleX\":1,\"scaleY\":1,\"path\":[[\"M\",606.87,237.466],[\"Q\",606.87,237.47,606.87,238.025],[\"Q\",606.87,238.58,606.87,241.335],[\"Q\",606.87,244.09,607.425,252.35500000000002],[\"Q\",607.98,260.62,608.8050000000001,273.57],[\"Q\",609.63,286.52,610.4549999999999,296.71500000000003],[\"Q\",611.28,306.91,611.5550000000001,315.175],[\"Q\",611.83,323.44,611.83,328.675],[\"Q\",611.83,333.91,612.6600000000001,343.28],[\"L\",613.494,352.654]],\"top\":235.47,\"fillRule\":\"nonzero\",\"strokeLineCap\":\"round\",\"angle\":0,\"flipX\":false,\"id\":\"aef92359-39d4-94af-def7-6b05ad94bb67\",\"flipY\":false,\"height\":115.19,\"strokeDashOffset\":0,\"backgroundColor\":\"\",\"visible\":true,\"paintFirst\":\"fill\",\"originX\":\"left\",\"originY\":\"top\",\"globalCompositeOperation\":\"source-over\",\"isNew\":false,\"fill\":\"\",\"version\":\"4.6.0\",\"stroke\":\"#00FF00\",\"userId\":\"e98d8ab7321f747aa8b41353bc22f31a\",\"strokeLineJoin\":\"round\",\"left\":604.87,\"width\":6.62,\"opacity\":1,\"strokeMiterLimit\":10}],\"version\":\"4.6.0\"}";
        JSONObject jsonObject = JSONObject.parseObject(canvasData);
        JSONArray objects = jsonObject.getJSONArray("objects");

        Integer width = 1488;
        Integer height = 2104;


        String p5 = "E:\\workdata\\five_meeting_upload\\UploadFile\\DaumFile\\6bc6ca66789ee78af29b52ff961e506a\\9d57b6560c08462cbd94fb5f6f1edd58\\OriginalFigure\\CommentImages\\e98d8ab7321f747aa8b41353bc22f31a\\manually.png";
        FileUtil.del(p5);
        OldImageUtils.drawImageStandard(objects.toJSONString(), width, height,p5);
    }

    /**
     * 输入画图数据，源图片和输出地址，输出画图后的图片（标准版）
     * @param drawDataString
     * @param width
     * @param height
     * @param outPath
     * @return void
     * @author yangaodi
     * @date 2021/7/5
     */
    public static void drawImageStandard(String drawDataString, int width, int height, String outPath) {
        File file = new File(outPath);
        boolean isClear = JSON.parseArray(drawDataString).isEmpty();
        if (file.exists() && !isClear) {
            try {
                BufferedImage bufferedImage = ImageIO.read(file);
                bufferedImage = drawImageToBufferedImageStandard(bufferedImage, drawDataString, width, height);
                ImageIO.write(bufferedImage, "PNG", file);
                bufferedImage.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            drawImageStandard(drawDataString, width, height, file);
        }
    }
    /**
     * 输入画图数据，源图片和输出地址，输出画图后的图片（标准版）
     * @param drawDataString
     * @param width
     * @param height
     * @param out
     * @return void
     * @author yangaodi
     * @date 2021/7/5
     */
    public static void drawImageStandard(String drawDataString, int width, int height, File out) {
        try {
            BufferedImage bufferedImage = drawImageToBufferedImageStandard(null, drawDataString, width, height);
            ImageIO.write(bufferedImage, "PNG", out);
            bufferedImage.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 输入画图数据，源图片和输出地址，输出BufferedImage（标准版）
     * @param bufferedImage
     * @param drawDataString
     * @param width
     * @param height
     * @return java.awt.image.BufferedImage
     * @author yangaodi
     * @date 2021/7/5
     */
    private static BufferedImage drawImageToBufferedImageStandard(BufferedImage bufferedImage, String drawDataString, int width, int height) {
        JSONArray shapes = JSON.parseArray(drawDataString);
        if (bufferedImage == null) {
            bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            //把背景设为透明
            BufferedImageGraphicsConfig config = BufferedImageGraphicsConfig.getConfig(bufferedImage);
            bufferedImage = config.createCompatibleImage(width, height, Transparency.TRANSLUCENT);
        }
        for (int i = 0; i < shapes.size(); i++) {
            JSONObject shape = shapes.getJSONObject(i);
            drawStandard(bufferedImage, shape);
        }
        return bufferedImage;
    }

    /**
     * 根据类型画图（标准版）
     * @param bufferedImage
     * @param shape
     * @return void
     * @author yangaodi
     * @date 2021/7/5
     */
    private static void drawStandard(BufferedImage bufferedImage, JSONObject shape) {
        Graphics2D g2d = bufferedImage.createGraphics();
        String type = shape.getString(PdfEnum.type.name);
//      JSONObject data = shape.getJSONObject("data");
        JSONObject data = shape;
        Float strokeSize = data.getFloat(PdfEnum.strokeWidth.name);
        String strokeColor = data.getString(PdfEnum.strokeColor.name);
        String angle = Optional.ofNullable(data.getString(PdfEnum.angle.name)).filter(StrUtil::isNotBlank).orElse("0");

        //保留四位小数
        double scale = BigDecimal.valueOf(Optional.ofNullable(data.getFloat(PdfEnum.againstScale.name)).orElse(1F)).setScale(4, RoundingMode.HALF_UP).doubleValue();

        // 平滑曲线
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_DEFAULT);
        // 文字反锯齿
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        //提高像素
        g2d.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        //高质量渲染
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        if(PdfEnum.textbox.name.equals(type)){


            String text = data.getString("text");
            String[] textLineArray = text.split("\\n");
            int fontSize = data.getInteger("fontSize");
            String fontColor = data.getString("fill");
            String fontFamily = data.getString("fontFamily");
            String fontStyle = data.getString("fontStyle");
            Double top = data.getDouble("top");
            Double left = data.getDouble("left");
            Double height = data.getDouble("height");
            //行间距
            Double lineHeight = data.getDouble("lineHeight");

            top = top / scale;
            left = left / scale;
            height = height / scale;
            fontSize = (int) (fontSize / scale);


            Color color = ColorUtil.getColor(fontColor);
            // 设置字体
            Font font = new Font(fontFamily, Font.PLAIN, fontSize);
            g2d.setFont(font);
            // 设置颜色
            g2d.setColor(color);

            // 获取字符的最高的高度
            Double singleFontHeight = height / textLineArray.length;

            /*FontDesignMetrics metrics = FontDesignMetrics.getMetrics(font);
            // 获取每一行的高度
            int singleFontHeight = metrics.getHeight();
            // 获取第一个字符的宽度
            int singleFontWidth = metrics.charWidth(text.charAt(0));*/

            for (int i = 1; i <= textLineArray.length; i++) {
                Double textLineTop = top + (singleFontHeight * i);
                //每行文字固定上移3倍行间距
                textLineTop = textLineTop - lineHeight*3;
                String textLine = textLineArray[i - 1];
                //先用阴影颜色画一遍
                /*g2d.setPaint(new Color(0, 0, 0, 64));
                g2d.drawString(textLine, left.floatValue(), textLineTop.floatValue());
                g2d.setPaint(color);*/
                g2d.drawString(textLine, left.floatValue(), textLineTop.floatValue());
            }

        }
        // 画笔一类
        else if (PdfEnum.pencil.name.equals(type) || PdfEnum.highlighter.name.equals(type) || PdfEnum.rectangle.name.equals(type)) {
            JSONArray points = data.getJSONArray(PdfEnum.points.name);
            int size = points.size();
            float strokeWidth = (float) (strokeSize / scale);
            Stroke stroke = new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10.0f);
            g2d.setStroke(stroke);
            // 画笔设置颜色，荧光笔有rgb透明度
            g2d.setColor(stringToColor(strokeColor));
            List<Point> originPoints = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                //["M", 346.23900000000003, 447.46],
                JSONArray point = points.getJSONArray(i);
                if(point.size()>2){
                    originPoints.add(new Point(point.getDouble(1) / scale, point.getDouble(2) / scale, strokeSize, strokeColor));
                }
            }
            //实际使用的数据长度
            size = originPoints.size();
            if (size == 2) {
                // 画点
                g2d.drawLine(originPoints.get(0).getX().intValue(), originPoints.get(0).getY().intValue(), originPoints.get(1).getX().intValue(), originPoints.get(1).getY().intValue());
            } else if (size < 6) {
                // 画线、画框
                for (int i = 0; i < size - 1; i++) {
                    int x1 = originPoints.get(i).getX().intValue();
                    int y1 = originPoints.get(i).getY().intValue();
                    int x2 = originPoints.get(i + 1).getX().intValue();
                    int y2 = originPoints.get(i + 1).getY().intValue();
                    g2d.drawLine(x1, y1, x2, y2);
                }
            } else {
                // 画曲线
                Path2D path2D = new Path2D.Float();
                List<Point> smoothPoints = smooth(originPoints, 3);//data.getInteger("tailSize")：默认值:3
                if (smoothPoints.get(0).getSize() % 2 == 0) {
                    path2D.moveTo(smoothPoints.get(0).getX(), smoothPoints.get(0).getY());
                } else {
                    path2D.moveTo(smoothPoints.get(0).getX() + 0.5, smoothPoints.get(0).getY() + 0.5);
                }
                smoothPoints.remove(0);
                for (Point point : smoothPoints) {
                    if (smoothPoints.get(0).getSize() % 2 == 0) {
                        path2D.lineTo(point.getX(), point.getY());
                    } else {
                        path2D.lineTo(point.getX() + 0.5, point.getY() + 0.5);
                    }
                }


                g2d.draw(path2D);
            }
        } else {
            // 设置线段
            float strokeWidth = (float) (strokeSize / scale);
            Stroke stroke = new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10.0f);
            g2d.setStroke(stroke);
            // 处理其余类型
            if (PdfEnum.line.name.equals(type)) {
                g2d.setColor(stringToColor(strokeColor));
                // 直线
                int x1 = (int) (JSONInteger(data,PdfEnum.x1line.name) / scale);
                int y1 = (int) (JSONInteger(data,PdfEnum.y1line.name) / scale);
                int x2 = (int) (JSONInteger(data,PdfEnum.x2line.name) / scale);
                int y2 = (int) (JSONInteger(data,PdfEnum.y2line.name) / scale);
                g2d.drawLine(x1, y1, x2, y2);
            } else if(PdfEnum.ellipse.name.equals(type)){
                g2d.setColor(stringToColor(strokeColor));
                // 椭圆
                int x = (int) (data.getInteger(PdfEnum.x.name) / scale);
                int y = (int) (data.getInteger(PdfEnum.y.name) / scale);
                int width = (int) (data.getInteger(PdfEnum.width.name) / scale);
                int height = (int) (data.getInteger(PdfEnum.height.name) / scale);
                // 反向校正
                if (width < 0) {
                    width = Math.abs(width);
                    x -= width;
                }
                if (height < 0) {
                    height = Math.abs(height);
                    y -= height;
                }
                g2d.drawOval(x, y, width, height);
            }else if(PdfEnum.curve.name.equals(type)){
                // 设置颜色
                g2d.setColor(stringObjectToColor(strokeColor));
                // 波浪线
                JSONArray points = data.getJSONArray(PdfEnum.curveLine.name);
                // 波浪线由多条直线组成
                for (int i = 0; i < points.size(); i++) {
                    //"type": "line"
                    JSONObject line = points.getJSONObject(i);
                    // 直线
                    int x1 = (int) (JSONInteger(line,PdfEnum.x1line.name) / scale);
                    int y1 = (int) (JSONInteger(line,PdfEnum.y1line.name) / scale);
                    int x2 = (int) (JSONInteger(line,PdfEnum.x2line.name) / scale);
                    int y2 = (int) (JSONInteger(line,PdfEnum.y2line.name) / scale);
                    g2d.drawLine(x1, y1, x2, y2);
                }
            }
        }
        g2d.dispose();
    }

    //获取json对象int值
    public static int JSONInteger(JSONObject json,String key){
        Integer value = json.getInteger(key);
        return (value == null) ? 0 : value;
    }

    /**
     * 对象数组进制转Color
     * @param colorStr
     * @return java.awt.Color
     * @author ylx
     * @date 2024/1/6
     */
    private static Color stringObjectToColor(String colorStr) {
        JSONObject colorObj = JSON.parseObject(colorStr);
        JSONArray colorArray = colorObj.getJSONArray(PdfEnum.strokeColorCurve.name);
        return new Color(colorArray.getInteger(0), colorArray.getInteger(1), colorArray.getInteger(2), (int)(colorArray.getFloat(3)*255+0.5));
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
        File file = new File(outPath);
        boolean isClear = JSON.parseObject(drawDataString).getBooleanValue("isClear");
        if (file.exists() && !isClear) {
            try {
                BufferedImage bufferedImage = ImageIO.read(file);
                bufferedImage = drawImageToBufferedImage(bufferedImage, drawDataString, width, height);
                ImageIO.write(bufferedImage, "PNG", file);
                bufferedImage.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            drawImage(drawDataString, width, height, file);
        }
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
    public static void drawImageWithJPG(String drawDataString, int width, int height, String outPath) {
        File file = new File(outPath);
        boolean isClear = JSON.parseObject(drawDataString).getBooleanValue("isClear");
        if (file.exists() && !isClear) {
            try {
                BufferedImage bufferedImage = ImageIO.read(file);
                bufferedImage = drawImageToBufferedImage(bufferedImage, drawDataString, width, height);
                ImageIO.write(bufferedImage, "JPG", file);
                bufferedImage.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            drawImage(drawDataString, width, height, file);
        }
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
        try {
            BufferedImage bufferedImage = drawImageToBufferedImage(null, drawDataString, width, height);
            ImageIO.write(bufferedImage, "PNG", out);
            bufferedImage.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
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


    /**
     * 输入画图数据，源图片和输出地址，输出BufferedImage
     *
     * @param drawDataString
     * @param width
     * @param height
     * @return java.awt.image.BufferedImage
     * @author yezhendong
     * @date 2020/2/11
     */
    private static BufferedImage drawImageToBufferedImage(BufferedImage bufferedImage, String drawDataString, int width, int height) {
        JSONObject drawData = JSON.parseObject(drawDataString);
        JSONArray shapes = drawData.getJSONArray("shapes");
        Double scale = drawData.getDouble("scale");

        if (bufferedImage == null) {
            bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            //把背景设为透明
            BufferedImageGraphicsConfig config = BufferedImageGraphicsConfig.getConfig(bufferedImage);
            bufferedImage = config.createCompatibleImage(width, height, Transparency.TRANSLUCENT);
        }
        for (int i = 0; i < shapes.size(); i++) {
            JSONObject shape = shapes.getJSONObject(i);
            draw(bufferedImage, shape, scale);
        }
        return bufferedImage;
    }

    /**
     * 根据类型画图
     *
     * @param bufferedImage
     * @param shape
     * @param scale
     * @return void
     * @author yezhendong
     * @date 2020/2/17
     */
    private static void draw(BufferedImage bufferedImage, JSONObject shape, double scale) {
        Graphics2D g2d = bufferedImage.createGraphics();
        String type = shape.getString("className");
        JSONObject data = shape.getJSONObject("data");
        // 平滑曲线
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_DEFAULT);
        // 画笔和橡皮一类
        if (PENCIL.equals(type) || ERASER.equals(type)) {
            JSONArray points = data.getJSONArray("points");
            int size = points.size();
            float strokeWidth = points.getJSONObject(0).getFloat("size");
            Stroke stroke = new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10.0f);
            g2d.setStroke(stroke);
            if (PENCIL.equals(type)) {
                // 画笔设置颜色
                g2d.setColor(stringToColor(points.getJSONObject(0).getString("color")));
            } else {
                // 橡皮擦设置透明
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.CLEAR, 1.0f));
            }
            List<Point> originPoints = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                JSONObject point = points.getJSONObject(i);
                originPoints.add(new Point(point.getDouble("x") / scale,
                        point.getDouble("y") / scale,
                        point.getFloatValue("size"),
                        point.getString("color")));
            }
            if (size == 1) {
                // 画点
                int x = originPoints.get(0).getX().intValue();
                int y = originPoints.get(0).getY().intValue();
                g2d.drawLine(x, y, x, y);
            } else if (size < 4) {
                // 画线
                for (int i = 0; i < size - 1; i++) {
                    int x1 = originPoints.get(i).getX().intValue();
                    int y1 = originPoints.get(i).getY().intValue();
                    int x2 = originPoints.get(i + 1).getX().intValue();
                    int y2 = originPoints.get(i + 1).getY().intValue();
                    g2d.drawLine(x1, y1, x2, y2);
                }
            } else {
                // 画曲线
                Path2D path2D = new Path2D.Float();
                List<Point> smoothPoints = smooth(originPoints, data.getInteger("tailSize"));
                if (smoothPoints.get(0).getSize() % 2 == 0) {
                    path2D.moveTo(smoothPoints.get(0).getX(), smoothPoints.get(0).getY());
                } else {
                    path2D.moveTo(smoothPoints.get(0).getX() + 0.5, smoothPoints.get(0).getY() + 0.5);
                }
                smoothPoints.remove(0);
                for (Point point : smoothPoints) {
                    if (smoothPoints.get(0).getSize() % 2 == 0) {
                        path2D.lineTo(point.getX(), point.getY());
                    } else {
                        path2D.lineTo(point.getX() + 0.5, point.getY() + 0.5);
                    }
                }
                g2d.draw(path2D);
            }
        } else {
            // 设置线段
            float strokeWidth = data.getFloat("strokeWidth");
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
                if (ELLIPSE.equals(type)) {
                    g2d.drawOval(x, y, width, height);
                } else {
                    g2d.drawRect(x, y, width, height);
                }
            }
        }
        g2d.dispose();
    }

    /**
     * 十六进制转Color
     *
     * @param colorStr
     * @return java.awt.Color
     * @author yezhendong
     * @date 2019/12/4
     */
    private static Color stringToColor(String colorStr) {
        colorStr = colorMap.get(colorStr) == null ? colorStr : colorMap.get(colorStr);
        if ('#' == colorStr.charAt(0)) {
            colorStr = colorStr.substring(1);
        }
        return new Color(Integer.parseInt(colorStr, 16));
    }




    /**
     * 从前端移植的方法
     *
     * @param originPoints
     * @param tailSize
     * @return java.util.List<com.deskmedia.core.entity.other.Point>
     * @author yezhendong
     * @date 2020/3/10
     */
    public static List<Point> smooth(List<Point> originPoints, Integer tailSize) {
        int sampleSize = tailSize + 1;
        int order = 3;
        int segmentSize = (int) Math.pow(2, order);
        List<Point> smoothedPoints = new ArrayList<>();
        List<Point> points = new ArrayList<>();
        for (Point point : originPoints) {
            points.add(point);
            List<Point> tempPoints = new ArrayList<>();
            if (points.size() < sampleSize) {
                for (int i = 0; i < sampleSize - points.size(); i++) {
                    tempPoints.add(originPoints.get(0));
                }
                tempPoints.addAll(points);
            } else {
                tempPoints = points;
            }
            List<Point> tail = last(bspLine(last(tempPoints, sampleSize), order), segmentSize * tailSize);

            int to = smoothedPoints.size() - segmentSize * (tailSize - 1);
            if (to > 0) {
                to = Math.min(to, smoothedPoints.size());
            } else {
                to = to + smoothedPoints.size();
            }
            if (to > 0) {
                smoothedPoints = smoothedPoints.subList(0, to);
            } else {
                smoothedPoints = new ArrayList<>();
            }
            smoothedPoints.addAll(tail);
        }
        return smoothedPoints;
    }

    public static List<Point> last(List<Point> points, int n) {
        if (n <= 0 || n > points.size()) {
            n = 1;
        }
        List<Point> newPoints = new ArrayList<>();
        for (int i = points.size() - n; i < points.size(); i++) {
            newPoints.add(points.get(i));
        }
        return newPoints;
    }

    private static List<Point> refine(List<Point> points) {
        Point[] refined = new Point[points.size() * 2 + 3];
        points.add(0, points.get(0));
        points.addAll(last(points, 1));
        for (int i = 0; i < points.size(); i++) {
            Point point = points.get(i);
            refined[i * 2] = point;
            if (i < points.size() - 1 && points.get(i + 1) != null) {
                refined[i * 2 + 1] = mid(point, points.get(i + 1));
            }
        }
        List<Point> newList = new ArrayList<>();
        Collections.addAll(newList, refined);
        return newList;
    }

    private static Point mid(Point a, Point b) {
        return new Point(a.getX() + ((b.getX() - a.getX()) / 2),
                a.getY() + ((b.getY() - a.getY()) / 2),
                a.getSize() + ((b.getSize() - a.getSize()) / 2),
                a.getColor());
    }

    private static List<Point> dual(List<Point> points) {
        List<Point> pointList = new ArrayList<>();
        for (int i = 0; i < points.size() - 1; i++) {
            pointList.add(mid(points.get(i), points.get(i + 1)));
        }
        return pointList;
    }

    private static List<Point> bspLine(List<Point> points, int order) {
        if (order == 0) {
            return points;
        }
        return bspLine(dual(dual(refine(points))), order - 1);
    }
}
