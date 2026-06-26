package com.deskmedia.dto;

import com.deskmedia.utils.SocketUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @param
 * @description:
 * @author: huangqiang
 * @date: 2019/9/20 17:27
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ExecuteCommandDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 设备id
     */
    private String id;
    /**
     * 设备描述(名称)
     */
    private String description;
    /**
     * mac地址
     */
    private String mac;
    /**
     * 控制设备协议id
     */
    private String controlDeviceId;
    /**
     * 命令表主键id
     */
    private String deviceCommandId;
    /**
     * 执行命令
     */
    private String command;

    /**
     * 最终执行命令
     */
    private String executeCommand;

    /**
     * 是否长连接
     */
    private Boolean isLongConnection;
    /**
     * ip地址
     */
    private String ip;
    /**
     * 发送命令编码格式
     */
    private Integer code;
    /**
     * 端口号
     */
    private Integer port;

    /**
     * 发送次数
     */
    private Integer commandCount;

    /**
     * 间隔秒数
     */
    private Integer millisecond;

    /**
     * 得到命令分组的map集合
     *
     * @return
     */
    public void getCommandGroupMap(List<ExecuteCommandDTO> executeCommandDTOS) {
//        //将相同的IP地址和端口号 命令分类
//        Map<Long, ExecuteCommandDTO> results = new HashMap<>(16);
//        executeCommandDTOS.forEach(executeCommandDTO -> {
//            //判断Map 是否有key
//            if (results.containsKey(executeCommandDTO.getControlDeviceId())) {
//                //存在value添加对象
//                ExecuteCommandDTO commandDTO = results.get(executeCommandDTO.getControlDeviceId());
//                //取到以前对象 将命令拼接
//                commandDTO.setCommand(commandDTO.getExecuteCommand().concat("%#%").concat(executeCommandDTO.getExecuteCommand()));
//            } else {
//                results.put(executeCommandDTO.getControlDeviceId(), executeCommandDTO);
//            }
//        });
        Map<String, ExecuteCommandDTO> results = executeCommandDTOS.stream().collect(Collectors.toMap(ExecuteCommandDTO::getId, e -> e));
        //执行命令
        executeCommand(results);
    }

    /**
     * 执行命令集合
     */
    public void executeCommand(Map<String, ExecuteCommandDTO> params) {
        for (String k : params.keySet()) {
            ExecuteCommandDTO v = params.get(k);
            SocketUtils.send(v.ip, v.port, v.getExecuteCommand(), v.code);
            System.out.println(v.ip.concat("---------").concat(v.port.toString()).concat("-----------").concat(v.code.toString()).concat("-----------").concat(v.command));
        }

//        params.forEach((k, v) -> {
//            new Thread() {
//                @SneakyThrows
//                @Override
//                public void run() {
////                    if (v.command.equals("AE20CF28020300AC")) {
////                        //当执行大屏命令发送命令给矩阵
////                        SocketUtils.send("192.168.80.44", 10006, "16V16.");
////                    }
//
//                    Integer millisecond = v.getMillisecond();
//                    Integer commandCount = v.getCommandCount();
//                    String[] split = v.executeCommand.split("%#%");
//                    if (commandCount != null && commandCount > 1) {
//                        for (Integer i = 0; i < commandCount; i++) {
//                            for (String a : split) {
//                                SocketUtils.send(v.ip, v.port, a, v.code, v.isLongConnection);
//                                System.out.println(v.ip.concat("---------").concat(v.port.toString()).concat("-----------").concat(v.code.toString()).concat("-----------").concat(v.command));
//                            }
//                        }
//                    } else {
//                        for (String a : split) {
//                            SocketUtils.send(v.ip, v.port, a, v.code, v.isLongConnection);
//                            System.out.println(v.ip.concat("---------").concat(v.port.toString()).concat("-----------").concat(v.code.toString()).concat("-----------").concat(v.command));
//                        }
//                    }
//
//                    //SocketUtils.send(v.ip, v.port, v.code, 2000L, v.command.split("%#%"));
//                }
//            }.start();
//        });

    }
}
