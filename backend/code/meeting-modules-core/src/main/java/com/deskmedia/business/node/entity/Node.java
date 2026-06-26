package com.deskmedia.business.node.entity;

import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.tenant.entity.TenantNode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.Tolerate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.deskmedia.enumer.NodeTypeEnum.*;

@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_node")
@Builder
public class Node extends BaseEntity {

    /**
     * 默认终端IP
     */
    public static String DEFAULT_NODE_IP = "127.0.0.1";


    /**
     * 流媒体编号前缀
     */
    public static final String LIVE_PREFIX = "live";

    /**
     * 桌牌终端默认网段
     */
    public static final String TABLE_NODE_IP_DEFAULT_NETWORK_SEGMENT = "192.168.87";

    /**
     * 必须关联会议室的终端类型
     */
    public static List<Integer> MUST_ENABLE_IN_ROOM_TYPES = Collections.singletonList(elevator.getValue());


    /**
     * 允许在多会议室授权的终端
     */
    public static List<Integer> ALLOW_MULTI_ROOM_AUTH_TYPES = Collections.singletonList(pad.getValue());

    /**
     * 所有桌牌终端类型
     */
    public static List<Integer> ALL_TABLEPLATE_TYPES = Arrays.asList(tablePlate.getValue(), liftTablePlate.getValue(), linuxTablePlate.getValue(), newTablePlate.getValue(), wifiTablePlate.getValue());

    /**
     * 没有mac地址的终端
     */
    public static List<Integer> NONE_MAC_TYPES = Arrays.asList(television.getValue(), tablePlate.getValue(), liftTablePlate.getValue(), liftStraw.getValue(), inkScreen.getValue(), linuxTablePlate.getValue(), guide.getValue(), huikong.getValue(), wiredTablePlate.getValue(), newTablePlate.getValue());

    /**
     * 参与租户终端授权数量限制的终端类型
     */
    public static List<Integer> TENANT_NODE_PERMIT_MAX_TYPE = Arrays.asList(elevator.getValue(), bigScreen.getValue(), pad.getValue(), doorPlate.getValue(), guide.getValue(), waitScreen.getValue(), huikong.getValue());

    /**
     * 终端编号
     */
    @TableField("node_no")
    private String nodeNo;

    /**
     * 设备编号
     */
    @JSONField(name = "eqNo")
    @TableField("device_no")
    private String deviceNo;

    /**
     * 终端mac地址：mac地址
     */
    @TableField("mac")
    private String mac;

    /**
     * 终端IP地址
     */
    @TableField("node_ip")
    private String nodeIp;

    /**
     * 终端类型
     */
    @TableField("node_type")
    private Integer nodeType;

    /**
     * 终端状态：未启用 = 0,未启动 = 1,运行中 = 2,故障中 = 3,禁用 = 4
     */
    @TableField("node_status")
    private Integer nodeStatus;

    /**
     * // 麦克风编号
     */
    @TableField("mike_no")
    private String mikeNo;



    /**
     * 所属基站Id
     */
    @TableField("router_id")
    private Integer routerId;



    /**
     * 借还登记卡id
     */
    @TableField("borrow_return_card_id")
    @JSONField(name = "brEquCardID")
    private String borrowReturnCardId;

    /**
     * 2 重启中, 3 待机,  0 关机 ,  1 开机
     */
    @TableField("device_status")
    @ApiModelProperty(value = "0 关机,1 开机,2 重启中,3 待机, 4 唤醒")
    private Integer deviceStatus;



    /**
     * 系统类型
     * @see com.deskmedia.enumer.NodeSystemEnum
     */
    @TableField("system_type")
    private Integer systemType;



    /**
     * 扩展1
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 扩展2
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 扩展3
     */
    @TableField("ext3")
    private String ext3;




    @TableField(exist = false)
    private List<Meeting> meetingList;


    @TableField(exist = false)
    private List<Boardroom> boardroomList;

    /**
     * 终端对应的单个会议室
     */
    @TableField(exist = false)
    private Boardroom boardroom;


    @TableField(exist = false)
    private String roomNo;


    @TableField(exist = false)
    private String roomNodeRelId;


    @TableField(exist = false)
    private NodeDetail nodeDetail;

    /**
     * 会议室ids
     */
    @ApiModelProperty(value = " 会议室ids")
    @TableField(exist = false)
    private List<String> boardroomIds;

    /**
     * 会议室编号列表
     */
    @ApiModelProperty(value = " 会议室编号列表")
    @TableField(exist = false)
    private List<String> boardroomNoList;

    /**
     * 终端类型名称
     */
    @TableField(exist = false)
    private String nodeTypeName;

    /***
     * 借还设备卡片卡号
     */
    @TableField(exist = false)
    private String brEquCardNo;

    /***
     * 租户终端信息
     */
    @TableField(exist = false)
    private TenantNode tenantNode;

    /**
     * 是否在某个租户下启用
     */
    @TableField(exist = false)
    private Boolean permitStatus;


    /**
     * 是否再某个会议室启用
     */
    @TableField(exist = false)
    private Boolean isEnable;

    @Tolerate
    public Node() {
    }

    @Tolerate
    public Node(String mac) {
        this.mac = mac;
    }

    @Tolerate
    public Node(String pkid, String borrowReturnCardId) {
        this.pkid = pkid;
        this.borrowReturnCardId = borrowReturnCardId;
    }

    /**
     * 生成随机的live编号
     * @param
     * @return java.lang.String
     * @author chenjc
     * @date 6/8/2024 13:43
     */
    public static String generateLiveNo(){
        return LIVE_PREFIX.concat(RandomUtil.randomNumbers(6));
    }



}
