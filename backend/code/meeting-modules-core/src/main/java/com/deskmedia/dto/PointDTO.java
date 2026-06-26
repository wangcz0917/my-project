package com.deskmedia.dto;

import com.alibaba.fastjson.JSONObject;

/**
 * @author XanderYe
 * @date 2020/2/14
 */
public class PointDTO {
    private Double x;
    private Double y;
    private Float size;
    private String color;

    public PointDTO() {
    }

    public PointDTO(int x, int y) {
        this.x = (double) x;
        this.y = (double) y;
    }

    public PointDTO(Double x, Double y) {
        this.x = x;
        this.y = y;
    }

    public PointDTO(Double x, Double y, Float size, String color) {
        this.x = x;
        this.y = y;
        this.color = color;
        this.size = size;
    }

    /**
     * 静态方法创建Point对象
     * @param jsonPoint
     * @param scale
     * @return 返回Point对象
     */
    public static PointDTO createForJson(JSONObject jsonPoint, float scale) {
        PointDTO _pointDTO = null;

        try {
            double _x = jsonPoint.getDouble("x");
            double _y = jsonPoint.getDouble("y");
            float _size = jsonPoint.getFloat("size");
            String _color = jsonPoint.getString("color");

            scale = scale > 0 ? scale : 1;
            _pointDTO = new PointDTO(_x / scale, _y / scale, _size / scale, _color);
        }
        catch (Exception e){}

        return _pointDTO;
    }

    public  double distanceTo(PointDTO start){
        return Math.sqrt(Math.pow(this.x - start.x, 2) + Math.pow(this.y - start.y, 2));
    }

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public Float getSize() {
        return size;
    }

    public void setSize(Float size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}
