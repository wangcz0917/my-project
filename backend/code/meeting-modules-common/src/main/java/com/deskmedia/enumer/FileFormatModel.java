package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;
import lombok.Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.deskmedia.enumer.FileFormatLimitOpt.*;

/**
 * Created with IntelliJ IDEA.
 * Description: 格式类型
 *
 * @Author:chenjiacheng
 * @Date:2018/9/14 11:01
 */
public enum FileFormatModel implements BaseEnum<String, Integer> {

    office(1, "办公", Arrays.asList(UPLOAD.getValue(), DOWNLOAD.getValue(), PREVIEW.getValue(), CUT_PHOTO.getValue(), POSTIL.getValue())),
    video(2, "视频", Arrays.asList(UPLOAD.getValue(), DOWNLOAD.getValue())),
    audio(3, "音频", Arrays.asList(UPLOAD.getValue(), DOWNLOAD.getValue())),
    image(4, "图片", Arrays.asList(UPLOAD.getValue(), DOWNLOAD.getValue(), PREVIEW.getValue())),
    other(5, "其他", Arrays.asList(UPLOAD.getValue(), DOWNLOAD.getValue()));


    Integer value;
    String name;

    List<Integer> operations = new ArrayList<>();

    FileFormatModel(Integer value, String name, List<Integer> operations) {
        this.value = value;
        this.name = name;
        this.operations = operations;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public FileFormatModel setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public FileFormatModel setName(String name) {
        this.name = name;
        return this;
    }

    public List<Integer> getOperations() {
        return operations;
    }

    public static String getFormarName(Integer value) {

        String name = "";

        switch (value) {

            case 1: {
                name = FileFormatModel.office.name;
                break;
            }

            case 2: {
                name = FileFormatModel.video.name;
                break;
            }
            case 3: {
                name = FileFormatModel.audio.name;
                break;
            }
            case 4: {
                name = FileFormatModel.image.name;
                break;
            }
            case 5: {
                name = FileFormatModel.other.name;
                break;
            }
            default:
        }

        return name;

    }


    public static FileFormatModel getEnum(Integer value){
        return Arrays.stream(FileFormatModel.values()).parallel().filter(e -> e.getValue().equals(value)).findFirst().orElse(null);
    }

    @Data
    public static class FileFormatModelVo{

        private Integer value;
        private String name;
        private List<Integer> operations = new ArrayList<>();

        public static FileFormatModelVo enumTo(FileFormatModel formatModel){
            FileFormatModelVo fileFormatModelVo = new FileFormatModelVo();
            fileFormatModelVo.setName(formatModel.getName());
            fileFormatModelVo.setValue(formatModel.getValue());
            fileFormatModelVo.setOperations(formatModel.getOperations());
            return fileFormatModelVo;
        }
    }
}
