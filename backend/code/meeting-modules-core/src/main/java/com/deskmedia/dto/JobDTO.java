package com.deskmedia.dto;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 *
 * @author: zhangs
 * @date: 2019/4/29 16:09
 */
@Data
@Accessors(chain = true)
public class JobDTO<T> {

    /** 关联id */
    private String relId;
    /** 数据 */
    private T data;

}
