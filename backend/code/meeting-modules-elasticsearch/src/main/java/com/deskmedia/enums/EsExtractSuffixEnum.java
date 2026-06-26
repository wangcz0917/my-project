package com.deskmedia.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 能够被提取内容的文件后缀枚举
 * @author chenjc
 * @date 18/6/2024 14:52
 */
public enum EsExtractSuffixEnum {
    pdf,doc,docx,xls,xlsx,ppt,pptx
    ;

    public static EsExtractSuffixEnum toEnum(String suffix){
        return Arrays.stream(EsExtractSuffixEnum.values()).filter(e -> e.name().equals(suffix)).findAny().orElse(null);
    }

    public static List<EsExtractSuffixEnum> officeSuffix(){
        return Arrays.asList(doc,docx,xls,xlsx,ppt,pptx);
    }
}
