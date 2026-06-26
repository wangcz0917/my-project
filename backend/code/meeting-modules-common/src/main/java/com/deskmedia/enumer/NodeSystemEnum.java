package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.deskmedia.enumer.NodeSameScreenProtocolEnum.*;

/**
 * 终端操作系统枚举
 * @author chenjc
 * @date 2024/3/22 17:29
 */
public enum NodeSystemEnum implements BaseEnum<String, Integer> {

    WINDOWS(1, "windows", Arrays.asList(WEBRTC, RTMP), Arrays.asList(WEBRTC, RTMP)),
    LINUX(2, "linux", Arrays.asList(WEBRTC, RTMP), Arrays.asList(WEBRTC, RTMP)),
    ANDROID(3, "安卓", Collections.singletonList(RTMP), Arrays.asList(WEBRTC, RTMP)),
    KYLIN_OS(4, "银河麒麟", Collections.singletonList(RTMP), Collections.singletonList(RTMP)),
    UNIONTECH_OS(5, "统信UOS", Collections.singletonList(RTMP), Collections.singletonList(RTMP)),
    HARMONY_OS(6, "鸿蒙", ANDROID.sendSameScreenProtocols, ANDROID.receiveSameScreenProtocols),
    OTHER(99, "其他", Collections.singletonList(RTMP), Collections.singletonList(RTMP));


    Integer value;
    String name;

    /**
     * 操作系统所支持发送的同屏协议
     *
     */
    List<NodeSameScreenProtocolEnum> sendSameScreenProtocols;

    /**
     * 操作系统所支持接收的同屏协议
     *
     */
    List<NodeSameScreenProtocolEnum> receiveSameScreenProtocols;


    NodeSystemEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    NodeSystemEnum(Integer value, String name, List<NodeSameScreenProtocolEnum> sendSameScreenProtocols, List<NodeSameScreenProtocolEnum> receiveSameScreenProtocols) {
        this.value = value;
        this.name = name;
        this.sendSameScreenProtocols = sendSameScreenProtocols;
        this.receiveSameScreenProtocols = receiveSameScreenProtocols;
    }



    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public NodeSystemEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public NodeSystemEnum setName(String name) {
        this.name = name;
        return this;
    }

    public static NodeSystemEnum getByValue(Integer value){
        return Arrays.stream(NodeSystemEnum.values()).filter(e -> e.getValue().equals(value)).findAny().orElse(null);
    }

    public List<NodeSameScreenProtocolEnum> getSendSameScreenProtocols() {
        return sendSameScreenProtocols;
    }

    public List<NodeSameScreenProtocolEnum> getReceiveSameScreenProtocols() {
        return receiveSameScreenProtocols;
    }

    public static void main(String[] args) {


        for (NodeSystemEnum value : NodeSystemEnum.values()) {

            String name1 = value.getName();
            List<String> sendSameScreenProtocols = value.sendSameScreenProtocols.stream().sorted((e1,e2) -> e1.getSort().compareTo(e2.getSort())).map(e -> e.getName()).collect(Collectors.toList());
            List<String> receiveSameScreenProtocols = value.receiveSameScreenProtocols.stream().sorted((e1,e2) -> e1.getSort().compareTo(e2.getSort())).map(e -> e.getName()).collect(Collectors.toList());
            System.out.println(MessageFormat.format("操作系统：{0}，支持发送的同屏协议：{1}，支持接收的同屏协议：{2}", name1, sendSameScreenProtocols.toString(), receiveSameScreenProtocols.toString()));
        }

    }
}
