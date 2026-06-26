package com.deskmedia.api.request;


import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import com.deskmedia.annotation.RequestField;
import com.deskmedia.dto.CommentCanvasDataDTO;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;

@Data
public class DatumSaveCommentRequest extends BaseRequest{

    /**
     * 用户id
     */
    @RequestField(describe = "用户id")
    private String userId;

    /**
     * 会议资料id
     */
    @RequestField(describe = "会议资料id")
    private String meetingDatumId;

    /**
     * 批注数据
     */
    @JSONField(deserializeUsing = CanvasDataDeserializeUsing.class)
    private List<CommentCanvasDataDTO> canvasData;

    /**
     * 是否修改源文件
     */
    @RequestField(describe = "是否修改源文件")
    private Boolean unchangedFile;

    /**
     * 批注版本
     */
    @RequestField(describe = "批注版本")
    private Integer versionType;

    /**
     * 批注数据参数自定义反序列化
     * @author chenjc
     * @date 2024/4/18 14:54
     */
    public static class CanvasDataDeserializeUsing implements ObjectDeserializer {

        @Override
        public <T> T deserialze(DefaultJSONParser defaultJSONParser, Type type, Object o) {
            String input = defaultJSONParser.getInput();
            if(StrUtil.isBlank(input)){
                return null;
            }
            JSONObject jsonObject = JSONObject.parseObject(input);
            if(jsonObject == null){
                return null;
            }

            List<CommentCanvasDataDTO> commentCanvasDataDTOS = Optional.ofNullable(jsonObject.getJSONArray(String.valueOf(o))).map(arr -> arr.toJavaList(CommentCanvasDataDTO.class)).orElse(null);
            return (T) commentCanvasDataDTOS;
        }

        @Override
        public int getFastMatchToken() {
            return 0;
        }
    }
}
