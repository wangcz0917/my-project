/*
 Navicat Premium Data Transfer

 Source Server         : 本机MySQL8
 Source Server Type    : MySQL
 Source Server Version : 80035 (8.0.35)
 Source Host           : 192.168.19.119:3308
 Source Schema         : fifth_paperlessmeeting

 Target Server Type    : MySQL
 Target Server Version : 80035 (8.0.35)
 File Encoding         : 65001

 Date: 19/09/2024 11:34:05
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for tbl_ap_config
-- ----------------------------
DROP TABLE IF EXISTS `tbl_ap_config`;
CREATE TABLE `tbl_ap_config`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `router_id` int NULL DEFAULT NULL COMMENT '基站ID',
  `router_ip` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '基站IP',
  `state` int NULL DEFAULT NULL COMMENT '基站状态',
  `tag_quanty` int NULL DEFAULT NULL COMMENT '墨水屏数量',
  `last_heartbeat_time` datetime NULL DEFAULT NULL COMMENT '基站最后心跳时间',
  `freq` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '基站频率',
  `software_version` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '软件版本号',
  `hardware_version` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '硬件版本号',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '基站配置' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_area
-- ----------------------------
DROP TABLE IF EXISTS `tbl_area`;
CREATE TABLE `tbl_area`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `area_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '部门名称',
  `area_parent_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '父级部门id',
  `area_path` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '/\r\n                        /部门ID/\r\n                        /部门ID/部门ID/\r\n                        /部门ID/部门ID/部门ID/',
  `area_depth` tinyint NULL DEFAULT 1 COMMENT '结构深度',
  `area_type` int NULL DEFAULT NULL COMMENT '部门类型',
  `area_description` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '/' COMMENT '部门描述',
  `sort` int NULL DEFAULT 99 COMMENT '排序',
  `parent_top_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最顶级父Id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议室楼层区域' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_assignment
-- ----------------------------
DROP TABLE IF EXISTS `tbl_assignment`;
CREATE TABLE `tbl_assignment`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务标题',
  `type` int NULL DEFAULT NULL COMMENT '任务类型 1：普通任务，2：自定义任务',
  `status` int NULL DEFAULT NULL COMMENT '任务状态 0：待审批，1：未完成，2：已完成',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务描述',
  `completion_rate` int NULL DEFAULT NULL COMMENT '完成进度',
  `initiate_user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务发起人',
  `duty_user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务负责人',
  `start_time` datetime NULL DEFAULT NULL COMMENT '任务开始时间，值为任务审核通过时间',
  `finish_time` datetime NULL DEFAULT NULL COMMENT '任务完成时间，值为发起任务时填写的时间',
  `real_finish_time` datetime NULL DEFAULT NULL COMMENT '任务实际完成时间，值为发起人确认完成时间',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务主表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_assignment_node
-- ----------------------------
DROP TABLE IF EXISTS `tbl_assignment_node`;
CREATE TABLE `tbl_assignment_node`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主键id',
  `assignment_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点名称',
  `status` int NULL DEFAULT NULL COMMENT '节点状态 0：未完成，1：已完成',
  `remark` char(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务节点表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_assignment_node_execute
-- ----------------------------
DROP TABLE IF EXISTS `tbl_assignment_node_execute`;
CREATE TABLE `tbl_assignment_node_execute`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `assignment_node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务节点id',
  `execute_user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务节点执行人id',
  `execute_from_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务节点执行来源id，默认为空',
  `complete_status` int NULL DEFAULT NULL COMMENT '完成状态 0：待确认，1：已完成，2：未完成，3：已转交',
  `complate_rate` int NULL DEFAULT NULL COMMENT '完成进度',
  `complete_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '完成备注',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务节点执行表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_assignment_node_execute_record
-- ----------------------------
DROP TABLE IF EXISTS `tbl_assignment_node_execute_record`;
CREATE TABLE `tbl_assignment_node_execute_record`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `node_execute_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务节点执行id',
  `record_rate` int NULL DEFAULT NULL COMMENT '执行进度',
  `remark` char(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '记录备注',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务节点执行记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_assignment_node_previous
-- ----------------------------
DROP TABLE IF EXISTS `tbl_assignment_node_previous`;
CREATE TABLE `tbl_assignment_node_previous`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主键id',
  `previous_node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '前置任务节点id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务节点前置关系表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_assignment_relation
-- ----------------------------
DROP TABLE IF EXISTS `tbl_assignment_relation`;
CREATE TABLE `tbl_assignment_relation`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主键id',
  `assignment_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务id',
  `relation_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联id',
  `relation_type` int NULL DEFAULT NULL COMMENT '关联类型 1：会议，2：议题，3：投票，4：会议纪要',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_boardroom
-- ----------------------------
DROP TABLE IF EXISTS `tbl_boardroom`;
CREATE TABLE `tbl_boardroom`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `room_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议室编号',
  `room_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议室名称',
  `type` int NULL DEFAULT NULL COMMENT '普通=1,无纸化=2,智能 = 4',
  `status` int NULL DEFAULT NULL COMMENT '状态：未启用=0,启用=1,使用中=2,禁用=3',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `layout_chart` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '项目布局图',
  `area_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属位置id',
  `address` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '位置地址',
  `detailed_address` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '详细地址',
  `max_user_num` int NULL DEFAULT 0 COMMENT '最大人数',
  `can_audit` bit(1) NULL DEFAULT b'1' COMMENT '开启审核',
  `layout_background_path` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '备注信息',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '升降配置',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '远程信号配置',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议室' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_borrow_return_card
-- ----------------------------
DROP TABLE IF EXISTS `tbl_borrow_return_card`;
CREATE TABLE `tbl_borrow_return_card`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '卡号',
  `type` int NULL DEFAULT NULL COMMENT '卡片类型（1：终端设备；2：人员）',
  `status` int NULL DEFAULT NULL COMMENT '状态：未激活=0，正常=1，停用=2，异常=3',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '借还登记卡' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_borrow_return_register
-- ----------------------------
DROP TABLE IF EXISTS `tbl_borrow_return_register`;
CREATE TABLE `tbl_borrow_return_register`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设备编号',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '人员编号',
  `temp_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '别称',
  `status` int NULL DEFAULT NULL COMMENT '借还状态',
  `borrow_time` datetime NULL DEFAULT NULL COMMENT '借阅时间',
  `return_time` datetime NULL DEFAULT NULL COMMENT '归还时间',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '借还登记表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_command_name
-- ----------------------------
DROP TABLE IF EXISTS `tbl_command_name`;
CREATE TABLE `tbl_command_name`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `command_id` bigint NOT NULL COMMENT '命令id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '命令名',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '命令名称' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_command_type
-- ----------------------------
DROP TABLE IF EXISTS `tbl_command_type`;
CREATE TABLE `tbl_command_type`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `mac` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'Mac地址',
  `action_type` int NULL DEFAULT NULL COMMENT '行为类型',
  `command_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '枚举值：动作为1，设备为2',
  `control_device_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '控制设备id，值为device_protocol表主键',
  `boardroom_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议室id',
  `image_url` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片地址',
  `is_open` tinyint NULL DEFAULT NULL COMMENT '是否开启',
  `device_type` tinyint NULL DEFAULT NULL COMMENT '设备类型 1-单个设备 2-组合设备 3-矩阵设备',
  `matrix_port` tinyint NULL DEFAULT NULL COMMENT '矩阵输入输出口号 负数为输出 整数输入',
  `is_show` tinyint NULL DEFAULT NULL COMMENT '展示',
  `port` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '端口',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '命令类型' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_command_type_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_command_type_rel`;
CREATE TABLE `tbl_command_type_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `parent_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父id，值为command_type表主键',
  `child_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '1' COMMENT '子id，值为command_type表主键',
  `parent_action_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父设备命令id，值为device_command表主键',
  `child_action_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '子设备命令id，值为device_command表主键',
  `is_open` int NULL DEFAULT 1 COMMENT '0为相反操作，1为正常(数据库配置默认为1)',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '命令类型关联' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_comment_image
-- ----------------------------
DROP TABLE IF EXISTS `tbl_comment_image`;
CREATE TABLE `tbl_comment_image`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_datum_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议资料id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议id',
  `topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '议题id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名称',
  `file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件路径',
  `base64` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图片批注保存的图片base64数据字段',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '图片批注数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_control_element
-- ----------------------------
DROP TABLE IF EXISTS `tbl_control_element`;
CREATE TABLE `tbl_control_element`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '项名称',
  `no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '项编号：固定值',
  `element_type` int NULL DEFAULT NULL COMMENT '项类型：设备=1,人员=2',
  `source_type` int NULL DEFAULT NULL COMMENT '来源类型：无=0,固定源=1,角色=2,布局模型=3',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `style_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '样式名称',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '布局方案项' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_control_layout_pattern
-- ----------------------------
DROP TABLE IF EXISTS `tbl_control_layout_pattern`;
CREATE TABLE `tbl_control_layout_pattern`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模型名称',
  `no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模型标识',
  `type` int NULL DEFAULT NULL COMMENT '模型类型：设备模型=1,座位模型=2,人员模型=3',
  `init_style` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '初始样式',
  `is_default` tinyint NULL DEFAULT NULL COMMENT '是否为默认',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '中控布局方案' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_control_selected_element
-- ----------------------------
DROP TABLE IF EXISTS `tbl_control_selected_element`;
CREATE TABLE `tbl_control_selected_element`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `layout_pattern_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '中控布局方案id',
  `element_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '布局方案项id',
  `element_style_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '布局方案项样式名称',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '布局方案值' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_datum
-- ----------------------------
DROP TABLE IF EXISTS `tbl_datum`;
CREATE TABLE `tbl_datum`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件标题',
  `status` int NULL DEFAULT NULL COMMENT '文件状态：正常=1,归档=2,禁用=3,删除=4',
  `init_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '初始文件：文件相对路径',
  `real_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件相对路径',
  `file_format_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件格式',
  `file_size` bigint NULL DEFAULT NULL COMMENT '文件大小',
  `file_ext` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件扩展名',
  `memo` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '文件描述',
  `usages` int NULL DEFAULT NULL COMMENT '使用方式：公共=1,私有=2,会议=4',
  `pdf_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'PDF路径',
  `html_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'HTML路径',
  `zip_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件页压缩路径（padv16压缩文件解压模式使用）',
  `is_success_compression` bit(1) NULL DEFAULT NULL COMMENT '是否成功压缩PPT源文件',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '文件资料库' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_datum_comment_data
-- ----------------------------
DROP TABLE IF EXISTS `tbl_datum_comment_data`;
CREATE TABLE `tbl_datum_comment_data`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `TDRelID` int NULL DEFAULT NULL COMMENT 'null',
  `meeting_datum_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资料ID',
  `datum_page_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资料页',
  `record_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '记录名称',
  `draw_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '绘制数据',
  `export_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '导出图片',
  `rotate` int DEFAULT '0' COMMENT '旋转角度',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE,
  INDEX `meeting_datum_id_index`(`meeting_datum_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '资料批注数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_department
-- ----------------------------
DROP TABLE IF EXISTS `tbl_department`;
CREATE TABLE `tbl_department`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `parent_external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统父级部门ID',
  `parent_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父级部门',
  `director_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '部门主管用户id',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '部门名称',
  `path` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '结构路径：//部门ID//部门ID/部门ID//部门ID/部门ID/部门ID/',
  `depth` int NULL DEFAULT NULL COMMENT '结构深度',
  `description` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '部门描述',
  `ding_id` bigint NULL DEFAULT NULL COMMENT '钉钉部门id',
  `ding_parent_id` bigint NULL DEFAULT NULL COMMENT '钉钉父级部门id',
  `ding_director_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '钉钉部门主管id',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `status` int DEFAULT '1' COMMENT '职位状态',
  `authorized_content` text COLLATE utf8mb4_general_ci COMMENT '授权内容',
  `authorized_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '授权意见',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '部门' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_device_command
-- ----------------------------
DROP TABLE IF EXISTS `tbl_device_command`;
CREATE TABLE `tbl_device_command`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `device_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设备控制编号，值为command_type主键',
  `action_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '开或者关或者其它命令，值为command_type主键',
  `command` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '命令内容',
  `is_long_connection` bit(1) NULL DEFAULT b'0' COMMENT '最终执行的命令内容',
  `execute_command` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '额外命令',
  `is_hex` bit(1) NULL DEFAULT NULL COMMENT '编码',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '发送命令' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_device_protocol
-- ----------------------------
DROP TABLE IF EXISTS `tbl_device_protocol`;
CREATE TABLE `tbl_device_protocol`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `type` int NULL DEFAULT NULL COMMENT '控制端类型，枚举值，1：中控，2：zigbee，3：网转串 等等···',
  `ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '网络协议',
  `port` int NULL DEFAULT NULL COMMENT '端口号',
  `baud_rate` int NULL DEFAULT NULL COMMENT '波特率',
  `com_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'com口',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `serial_port` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '串口号',
  `code` int NULL DEFAULT NULL COMMENT '编码格式',
  `mac_address` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'mac地址',
  `command_count` int NULL DEFAULT 1 COMMENT '命令发送次数 默认为1',
  `millisecond` bigint NULL DEFAULT NULL COMMENT '命令延迟毫秒数',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备发送命令' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_equipment_monitoring
-- ----------------------------
DROP TABLE IF EXISTS `tbl_equipment_monitoring`;
CREATE TABLE `tbl_equipment_monitoring`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议id',
  `situation_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '可立控场景',
  `node_mac` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端地址',
  `status` int NULL DEFAULT NULL COMMENT '设备状态 0：离线；1在线',
  `network` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '网络状态',
  `wifi_ssid` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'wifi名称',
  `current_battery` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电量',
  `serial_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '序列号',
  `cpu_info` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'CPU信息',
  `total_memory` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '内存大小',
  `avail_memory` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '内存剩余可用大小',
  `total_space` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '存储大小',
  `available_space` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '剩余存储空间',
  `display_metrics` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设备分辨率',
  `release_version` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '安卓系统',
  `time_stamp_string` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设备时间信息',
  `language` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设备语言',
  `fill_time` datetime NULL DEFAULT NULL COMMENT '保存时间',
  `last_operate_time` datetime NULL DEFAULT NULL COMMENT '最后操作时间',
  `more_information` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更多信息',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT 'MDM',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拓展信息2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拓展信息3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备监控详情表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_equipment_monitoring_history
-- ----------------------------
DROP TABLE IF EXISTS `tbl_equipment_monitoring_history`;
CREATE TABLE `tbl_equipment_monitoring_history`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `equmonitoring_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设备监控表id',
  `status` int NULL DEFAULT NULL COMMENT '设备状态 0：离线；1在线',
  `network` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '网络状态',
  `wifi_ssid` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'wifi名称',
  `avail_memory` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '可用内存大小',
  `fill_time` datetime NULL DEFAULT NULL,
  `more_information` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更多信息',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备监控记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_extend_field_group
-- ----------------------------
DROP TABLE IF EXISTS `tbl_extend_field_group`;
CREATE TABLE `tbl_extend_field_group`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型名称',
  `use_type` int NULL DEFAULT NULL COMMENT '使用类型1：会议，2：议题',
  `is_default` bit(1) NULL DEFAULT NULL COMMENT '是否默认',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '拓展字段分组表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_extend_field_group_relation
-- ----------------------------
DROP TABLE IF EXISTS `tbl_extend_field_group_relation`;
CREATE TABLE `tbl_extend_field_group_relation`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `group_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拓展字段组id',
  `relation_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联主键（会议id、议题id或其他需要拓展字段的表主键）',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '拓展字段关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_extend_field_property
-- ----------------------------
DROP TABLE IF EXISTS `tbl_extend_field_property`;
CREATE TABLE `tbl_extend_field_property`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `group_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拓展字段组id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字段名称',
  `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字段编号',
  `type` int NULL DEFAULT NULL COMMENT '字段类型：字符串=1,整形=2,浮点型=3,时间类型=4,时间域=5,文本域=6布尔型=7',
  `source_type` int NULL DEFAULT NULL COMMENT '数据来源：固定源=1,参会人员=2',
  `source_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '数据源',
  `across_line_num` int NULL DEFAULT NULL COMMENT '跨行数',
  `across_column_num` int NULL DEFAULT NULL COMMENT '跨列数',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '拓展字段属性表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_extend_field_value
-- ----------------------------
DROP TABLE IF EXISTS `tbl_extend_field_value`;
CREATE TABLE `tbl_extend_field_value`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `property_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拓展字段属性id',
  `business_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拓展业务表主键id，由拓展字段分组类型决定具体业务表，如：会议id、议题id',
  `value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '值',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '拓展字段值表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_file_format
-- ----------------------------
DROP TABLE IF EXISTS `tbl_file_format`;
CREATE TABLE `tbl_file_format`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '格式名称',
  `extension` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展名',
  `big_icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '大图标',
  `small_icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '小图标',
  `status` int NULL DEFAULT NULL COMMENT '状态：未使用=0,正常=1,禁用=2',
  `model` int NULL DEFAULT NULL COMMENT '格式类型：办公文件=1,视频文件=2,音频文件=3,图片文件=4,其他文件=5',
  `max_size` bigint NULL DEFAULT NULL COMMENT '限制大小',
  `limit_operate` int NULL DEFAULT NULL COMMENT '限制操作：上传=1,下载=2,预览=4,切图=8,批注=16',
  `process_method` int NULL DEFAULT NULL COMMENT '处理方式：0：不处理，1：转PDF，2：转图片，4：转HTML，8：转小图',
  `pdf_convert_type` int DEFAULT '1' COMMENT 'pdf转换方式：1：席媒格式V1(aspose)，2：席媒格式V2(wps)',
  `source_view_method` int NULL DEFAULT NULL COMMENT '原生查看方式 1：本地查看，2：在线查看',
  `page_turn_method` int NULL DEFAULT NULL COMMENT '翻页方式 1：连续翻页，2：单独翻页',
  `demonstrate_mode` int NULL DEFAULT NULL COMMENT '演示模式 1：开启模式，2：关闭模式',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '文件格式' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_information
-- ----------------------------
DROP TABLE IF EXISTS `tbl_information`;
CREATE TABLE `tbl_information`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '信息标题',
  `type` int NULL DEFAULT NULL COMMENT '信息类型  1：文案，2：图片，3：视频',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息内容',
  `state` int NULL DEFAULT NULL COMMENT '状态 1：发布，2：停止',
  `sort` bigint NULL DEFAULT NULL COMMENT '排序号',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '信息发布' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_information_datum
-- ----------------------------
DROP TABLE IF EXISTS `tbl_information_datum`;
CREATE TABLE `tbl_information_datum`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `information_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '信息发布id',
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资料路径',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '信息资料表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_layout_template
-- ----------------------------
DROP TABLE IF EXISTS `tbl_layout_template`;
CREATE TABLE `tbl_layout_template`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `temp_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '布局模板名称',
  `temp_type` int NULL DEFAULT NULL COMMENT '布局类型：前屏布局=1,后屏布局=2,大屏布局=3',
  `show_element_colll` int NULL DEFAULT NULL COMMENT '展现元素集：签到按钮=1,会议名=2,参会人名=4,参会人职位=8,参会人单位=16,自定义=32存储累加的值。',
  `background_img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '背景：后屏背景',
  `create_type` int NULL DEFAULT NULL COMMENT '创建类型：管理员创建=1,临时模板=2',
  `is_default` tinyint NULL DEFAULT NULL COMMENT '是否为默认模板',
  `is_secret` tinyint NULL DEFAULT NULL COMMENT '是否私有',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '前后屏布局模板' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_layout_template_detail
-- ----------------------------
DROP TABLE IF EXISTS `tbl_layout_template_detail`;
CREATE TABLE `tbl_layout_template_detail`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `template_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '布局模板',
  `scheme_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模板方案',
  `system_font_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '系统字体id',
  `element_type` int NULL DEFAULT NULL COMMENT '元素类型：会议名=1,参会人员=2,人员职务=3,人员单位=4,签到按钮=5,自定义=6',
  `element_start_point` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '元素起点：存储方式:(12,36)',
  `element_width` double NULL DEFAULT NULL COMMENT '元素宽',
  `element_height` double NULL DEFAULT NULL COMMENT '元素高',
  `text_size` double NULL DEFAULT NULL COMMENT '文本大小',
  `text_color` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文本颜色',
  `word_wrap` int NULL DEFAULT NULL COMMENT '换行',
  `row_pitch` double NULL DEFAULT NULL COMMENT '行间距',
  `word_space` double NULL DEFAULT NULL COMMENT '字间距',
  `horizontal_align` int NULL DEFAULT NULL COMMENT '水平对齐方式：左对齐=1,居中=2,右对齐=3',
  `vertical_align` int NULL DEFAULT NULL COMMENT '垂直对齐方式：上对齐=1,居中=2,下对齐=3',
  `element_default_value` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '默认值',
  `text_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '竖屏元素内容',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '方案明细' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_layout_template_scheme
-- ----------------------------
DROP TABLE IF EXISTS `tbl_layout_template_scheme`;
CREATE TABLE `tbl_layout_template_scheme`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `template_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '布局模板',
  `name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '方案名称',
  `element_type` int NULL DEFAULT NULL COMMENT '方案元素类型：默认=0,名称=1,单位=2,职位=4',
  `element_num` int NULL DEFAULT NULL COMMENT '元素个数',
  `is_default` tinyint NULL DEFAULT NULL COMMENT '默认方案',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '模板方案表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_log_center
-- ----------------------------
DROP TABLE IF EXISTS `tbl_log_center`;
CREATE TABLE `tbl_log_center`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `log_event_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '日志事件id',
  `log_level` int NULL DEFAULT NULL COMMENT '日志等级：1信息 2 警告 3报错 4致使错误 5调试',
  `log_title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '日志简介',
  `log_memo` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '日志描述',
  `log_data` blob NULL COMMENT '日志数据（可选)',
  `operate_user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作用户',
  `host_ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作终端IP',
  `system_id` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '来源系统',
  `source_module` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '来源模块',
  `serial_number` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作用户集团编码',
  `backup_flag` bit(1) DEFAULT b'0' COMMENT '是否备份标识',
  `create_time` datetime NULL DEFAULT NULL COMMENT '产生时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '日志中心' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_log_event
-- ----------------------------
DROP TABLE IF EXISTS `tbl_log_event`;
CREATE TABLE `tbl_log_event`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `event_type_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '事件类型id',
  `event_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '事件名称',
  `event_memo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '事件描述',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '日志事件定义' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_log_event_type
-- ----------------------------
DROP TABLE IF EXISTS `tbl_log_event_type`;
CREATE TABLE `tbl_log_event_type`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '事件类型名称',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '日志事件类型定义' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mdm_control_collect
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mdm_control_collect`;
CREATE TABLE `tbl_mdm_control_collect`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
  `collect_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `type` int NULL DEFAULT NULL COMMENT '类型：系统=1，会议=2',
  `sort` int NULL DEFAULT NULL COMMENT '排序号',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'MDM控制集合' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tbl_mdm_control_collect_item_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mdm_control_collect_item_rel`;
CREATE TABLE `tbl_mdm_control_collect_item_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `collect_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '控制集合id',
  `item_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '控制项id',
  `item_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '控制项值',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'MDM控制集合项关联' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tbl_mdm_control_item
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mdm_control_item`;
CREATE TABLE `tbl_mdm_control_item`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `item_name` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '控制项名',
  `item_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '控制项编号',
  `item_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '控制项值',
  `item_value_type` int NULL DEFAULT NULL COMMENT '控制项值类型',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `sort` int NULL DEFAULT NULL COMMENT '排序号',
  `is_disable` bit(1) NULL DEFAULT b'0' COMMENT '是否禁用控制项',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'MDM控制项' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tbl_mdm_control_meeting_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mdm_control_meeting_rel`;
CREATE TABLE `tbl_mdm_control_meeting_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议id',
  `collect_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '控制项集合id',
  `is_active` bit(1) NULL DEFAULT NULL COMMENT '是否激活',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'MDM控制会议关联' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tbl_meeting
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting`;
CREATE TABLE `tbl_meeting`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `meeting_template_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议模板',
  `navigation_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议向导',
  `meeting_name` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议名称',
  `meeting_schedule` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '会议安排',
  `open_time` datetime NULL DEFAULT NULL COMMENT '开会时间',
  `close_time` datetime NULL DEFAULT NULL COMMENT '闭会时间',
  `real_open_time` datetime NULL DEFAULT NULL COMMENT '实际开始时间',
  `real_close_time` datetime NULL DEFAULT NULL COMMENT '实际闭会时间',
  `introduction` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '会议介绍',
  `status` int NULL DEFAULT NULL COMMENT '会议状态0：未开始（审核通过）、1：进行中、2：已结束、3：已取消、4：禁用、5：预开始、8：未启用、9：审核中、10：审核拒绝',
  `type` int NULL DEFAULT NULL COMMENT '会议类型：普通会议=1,模板会议=2',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `meeting_password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参会密码',
  `secret_level` int NULL DEFAULT NULL COMMENT '会议密级 无密级=0',
  `encrypt_level` int NULL DEFAULT NULL COMMENT '会议密级',
  `remind_type` int NULL DEFAULT NULL COMMENT '提醒类型(多选)：1=短信,2=邮件,4=电话,8=微信',
  `originator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发起人',
  `participants` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '参会人员，手动输入的人员数据',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者：会议创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_meeting_datum
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_datum`;
CREATE TABLE `tbl_meeting_datum`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编号',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议',
  `topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '议题',
  `datum_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资料',
  `catalogue_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '会议资料目录id',
  `update_source_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改源',
  `serial_number` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '验证序列号',
  `access_limit` int NULL DEFAULT NULL COMMENT '访问限制：全部用户=1,特定用户=2,',
  `process_status` int NULL DEFAULT NULL COMMENT '处理状态：0：未处理，1：不处理，7：处理中，8：已处理',
  `process_method` int NULL DEFAULT NULL COMMENT '处理方式：0：不处理，1：转PDF，2：转图片，4：转HTML，8：转小图',
  `process_result` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '处理结果：0：不处理，1：转PDF，2：转图片，4：转HTML，8：转小图',
  `file_page_count` int NULL DEFAULT NULL COMMENT '文件总页数',
  `encrypt_level` int NULL DEFAULT NULL COMMENT '资料密级',
  `has_password` bit(1) NULL DEFAULT NULL COMMENT '是否有密码',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `has_red_header_file` bit(1) NULL DEFAULT NULL COMMENT '是否是红头文件',
  `task_topic_datum_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联的任务议题文件Id',
  `client_not_download` bit(1) NULL DEFAULT NULL COMMENT '是否是禁止客户端下载文件',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `source_view_method` int NULL DEFAULT NULL COMMENT '原生查看方式 1：本地查看，2：在线查看',
  `page_turn_method` int NULL DEFAULT NULL COMMENT '翻页方式 1：连续翻页，2：单独翻页',
  `demonstrate_mode` int NULL DEFAULT NULL COMMENT '演示模式 1：开启模式，2：关闭模式',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE,
  INDEX `meeting_id_index`(`meeting_id` ASC) USING BTREE,
  INDEX `topic_id_index`(`topic_id` ASC) USING BTREE,
  INDEX `update_source_index`(`update_source_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议资料' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_meeting_datum_access_limit
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_datum_access_limit`;
CREATE TABLE `tbl_meeting_datum_access_limit`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_datum_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资料ID',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '议题用户id',
  `allow_operate` int NULL DEFAULT NULL COMMENT '允许操作：查看=1,下载=2,修改=4,删除=8,全操作=255',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE,
  INDEX `meeting_datum_id_index`(`meeting_datum_id` ASC) USING BTREE,
  INDEX `user_id_index`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '资料用户访问限制' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_meeting_datum_catalogue
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_datum_catalogue`;
CREATE TABLE `tbl_meeting_datum_catalogue`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '会议id',
  `topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '议题id',
  `parent_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '父标题ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '目录标题',
  `path` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '路径，当前目录到顶级目录id，多个用斜杠间隔',
  `sort` int NULL DEFAULT 0 COMMENT '系统字体id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议资料目录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tbl_meeting_datum_page
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_datum_page`;
CREATE TABLE `tbl_meeting_datum_page`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_datum_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资料ID',
  `page_num` int NULL DEFAULT NULL COMMENT '页码',
  `img_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片',
  `thumbnail` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '缩略图',
  `img_size` bigint NULL DEFAULT NULL COMMENT '图片大小',
  `img_height` double NULL DEFAULT NULL COMMENT '图片高度',
  `img_width` double NULL DEFAULT NULL COMMENT '图片宽度',
  `init_img_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '初始图片',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '备注信息',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE,
  INDEX `meeting_datum_id_index`(`meeting_datum_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '资料页' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_meeting_detail
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_detail`;
CREATE TABLE `tbl_meeting_detail`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议id',
  `big_screen_welcome` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '大屏欢迎词，用于预开始会议大屏显示的内容',
  `hem_setting_flag` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '鸿蒙设置',
  `projection_screen_code` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投屏码',
  `public_node_ids` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议选择的设备id，多个设备以逗号分隔',
  `ding_book_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '钉钉会议预约id',
  `package_status` int DEFAULT '0' COMMENT '会议打包状态 0：未打包，1：打包中，2：已打包',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者：会议创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议信息详细表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_meeting_layout_template
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_layout_template`;
CREATE TABLE `tbl_meeting_layout_template`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `template_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '布局模板',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '会议',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议前后屏布局' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_meeting_navigation_step
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_navigation_step`;
CREATE TABLE `tbl_meeting_navigation_step`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议编号',
  `navigation_setting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '向导配置编号',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议步骤' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_meeting_template
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_template`;
CREATE TABLE `tbl_meeting_template`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模板名称',
  `rel_meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联会议',
  `icon_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `is_default` bit(1) NULL DEFAULT NULL COMMENT '是否默认',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议模板' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_meeting_template_extend_relation
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_template_extend_relation`;
CREATE TABLE `tbl_meeting_template_extend_relation`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `extend_field_group_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拓展字段组id',
  `meeting_template_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议模板id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议模板拓展信息关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_meeting_template_principal
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_template_principal`;
CREATE TABLE `tbl_meeting_template_principal`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `template_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议类型id',
  `responsible_user` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '负责人用户id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议模板负责人关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_meeting_topic
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_topic`;
CREATE TABLE `tbl_meeting_topic`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议',
  `topic_type_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '议题类型id',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '议题标题',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '议题内容',
  `create_type` int NULL DEFAULT NULL COMMENT '议题产生类型：管理员创建=1,自动创建=2',
  `status` int NULL DEFAULT NULL COMMENT '议题状态：正常=1,进行中=2,已删除=4',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `row_seat` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否已排座：手动排座=1',
  `task_topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '// 关联的任务议题Id',
  `key_speaker` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '主讲人，手动输入人员数据',
  `column_people` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '列席人员，手动输入人员数据',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人- 管理员',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展3',
  PRIMARY KEY (`PKID`) USING BTREE,
  INDEX `meeting_id_index`(`meeting_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议议题' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_meeting_user
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_user`;
CREATE TABLE `tbl_meeting_user`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议人员',
  `participants_type` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参会人员类型：来源角色PKID',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '参会相关人员' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_menu
-- ----------------------------
DROP TABLE IF EXISTS `tbl_menu`;
CREATE TABLE `tbl_menu`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `category` int NULL DEFAULT NULL COMMENT '菜单分类：后台系统=1,升降机前端=2',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单名称',
  `permission` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限标识，由目录:模块:功能组成,即sys:room:create',
  `icon` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单图标',
  `status` tinyint NULL DEFAULT NULL COMMENT '菜单状态：开启=1，关闭=0',
  `type` tinyint NULL DEFAULT NULL COMMENT '菜单类型：目录=1,菜单=2,按钮=3',
  `parent_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父级菜单',
  `path` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '路由地址',
  `component` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组件路径（路由文件地址）',
  `component_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组件定义的名称',
	`visible` tinyint DEFAULT NULL COMMENT '是否可见，显示=1，隐藏=0，选择隐藏时，路由将不会出现在侧边栏，但仍然可以访问',
  `always_show` tinyint DEFAULT NULL COMMENT '是否总是显示，显示=1，隐藏=0，选择隐藏时，当该菜单只有一个子菜单时，不展示自己，直接展示子菜单',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统菜单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_module
-- ----------------------------
DROP TABLE IF EXISTS `tbl_module`;
CREATE TABLE `tbl_module`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模块编号',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模块名称',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '说明',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `status` int NULL DEFAULT NULL COMMENT '状态：禁用=0,启用=1',
  `categroy` int NULL DEFAULT NULL COMMENT '模块分类：后台系统=1,升降机前端=2',
  `options_limit` int NULL DEFAULT NULL COMMENT '模块选择权限，限制最多选择几个',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  `ext2` char(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展2',
  `ext3` char(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '模块' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_absituation
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_absituation`;
CREATE TABLE `tbl_mqtt_absituation`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `room_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `situation_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '场景名称',
  `open_time` datetime NULL DEFAULT NULL,
  `close_time` datetime NULL DEFAULT NULL,
  `status` int NULL DEFAULT NULL,
  `type` int NULL DEFAULT NULL,
  `creatorName` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `control_switch` int NULL DEFAULT 0 COMMENT '生效开关   0:关闭，1：开启',
  `hem_setting_flag` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT 'MDM设置',
  `blue_tooth_switch` int NULL DEFAULT NULL COMMENT '电子围栏监控   0:开启，1：关闭，-1：功能关闭',
  `wifi_switch` int NULL DEFAULT NULL COMMENT 'wifi管控   0:开启，1：关闭，-1：功能关闭',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_absituation_node
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_absituation_node`;
CREATE TABLE `tbl_mqtt_absituation_node`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `situation_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '场景id',
  `node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sort` int NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_absituation_scansafe
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_absituation_scansafe`;
CREATE TABLE `tbl_mqtt_absituation_scansafe`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `situation_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '场景id',
  `scan_safe_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '安全扫描id',
  `sort` int NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_app
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_app`;
CREATE TABLE `tbl_mqtt_app`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `detail` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '详情',
  `icon_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标路径',
  `package_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '包名',
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '链接',
  `type` int NULL DEFAULT NULL COMMENT '类型：1:普通应用；2:必装应用；3:选装应用',
  `fast_run` int NULL DEFAULT NULL COMMENT '快速启动：0否1是',
  `file_size` bigint NULL DEFAULT NULL,
  `version_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '版本名',
  `version_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '版本号',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL,
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_file
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_file`;
CREATE TABLE `tbl_mqtt_file`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `situation_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件路径',
  `file_size` bigint NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_mdm_group
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_mdm_group`;
CREATE TABLE `tbl_mqtt_mdm_group`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组名',
  `value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '设置',
  `sort` int NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_message
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_message`;
CREATE TABLE `tbl_mqtt_message`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标题',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '内容',
  `situation_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息所属场景id',
  `room_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息所属会议室',
  `user_group_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息所属人员分组',
  `type` int NULL DEFAULT NULL COMMENT '类型',
  `update_time` datetime NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_message_read
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_message_read`;
CREATE TABLE `tbl_mqtt_message_read`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `mqtt_message_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `receiver_mac` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `is_read` tinyint NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL,
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_node
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_node`;
CREATE TABLE `tbl_mqtt_node`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `client_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端连接id',
  `status` int NULL DEFAULT NULL COMMENT '状态',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL,
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_scansafe
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_scansafe`;
CREATE TABLE `tbl_mqtt_scansafe`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `macs` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'WiFi可输入多个（逗号分隔）',
  `type` int NULL DEFAULT NULL COMMENT '类型1蓝牙2wifi',
  `device_version` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '版本号',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_scansafe_group
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_scansafe_group`;
CREATE TABLE `tbl_mqtt_scansafe_group`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组名',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_scansafe_group_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_scansafe_group_rel`;
CREATE TABLE `tbl_mqtt_scansafe_group_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `group_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分组id',
  `scan_safe_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sort` int NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_user_group
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_user_group`;
CREATE TABLE `tbl_mqtt_user_group`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组名',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_mqtt_user_group_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_mqtt_user_group_rel`;
CREATE TABLE `tbl_mqtt_user_group_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `group_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分组id',
  `node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sort` int NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'null' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_navigation
-- ----------------------------
DROP TABLE IF EXISTS `tbl_navigation`;
CREATE TABLE `tbl_navigation`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `navigation_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '导航名称',
  `is_default` bit(1) NULL DEFAULT NULL COMMENT '是否是默认导航',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `img_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片路径',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议向导' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_navigation_setting
-- ----------------------------
DROP TABLE IF EXISTS `tbl_navigation_setting`;
CREATE TABLE `tbl_navigation_setting`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `navigation_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '向导ID',
  `navigation_item_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '项ID',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '向导配置' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_node
-- ----------------------------
DROP TABLE IF EXISTS `tbl_node`;
CREATE TABLE `tbl_node`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `node_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端编号',
  `device_no` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设备编号',
  `mac` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端mac地址：mac地址',
  `node_ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端IP',
  `node_type` int NULL DEFAULT NULL COMMENT '终端类型',
  `node_status` int NULL DEFAULT NULL COMMENT '终端状态：未启用 = 0,未启动 = 1,运行中 = 2,故障中 = 3,禁用 = 4',
  `mike_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '麦克风编号',
  `device_status` int NULL DEFAULT NULL COMMENT '2 重启中, 3 待机,  0 关机 ,  1 开机',
  `borrow_return_card_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '借还登记卡id',
  `router_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属基站Id',
  `system_type` int NULL DEFAULT NULL COMMENT '系统类型 1：windows，2：linux，3：安卓，4：银河麒麟，5：统信UOS，6：鸿蒙',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '终端表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_node_detail
-- ----------------------------
DROP TABLE IF EXISTS `tbl_node_detail`;
CREATE TABLE `tbl_node_detail`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端id',
  `signal_type` int NULL DEFAULT NULL COMMENT '信号类型：流媒体=1,矩阵=2,流媒体和矩阵=3',
  `vga_port` int NULL DEFAULT NULL COMMENT 'VGA端口入',
  `vga_port2` int NULL DEFAULT NULL COMMENT 'VGA端口出',
  `live` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流媒体',
  `node_port` int NULL DEFAULT NULL COMMENT '桌牌端口',
  `channel` int NULL DEFAULT NULL COMMENT '墨水屏频道',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '升降器' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_notice
-- ----------------------------
DROP TABLE IF EXISTS `tbl_notice`;
CREATE TABLE `tbl_notice`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属会议：可为空 = 针对所有的会议',
  `topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属议题：可为空=针对会议下所有议题',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '通知标题',
  `type` int NULL DEFAULT NULL COMMENT '通知类型 0：会议通知，1：预约待审核，2：预约通过，3：预约拒绝',
  `status` int NULL DEFAULT NULL COMMENT '通知状态：未发送=0,已发送=1,已作废=2',
  `receiver_type` int NULL DEFAULT NULL COMMENT '通知接受人员类型：全体会议人员=1,自选参会人员=2,侯会室=3,茶水间=4',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '通知内容',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议通知' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_notice_sendee
-- ----------------------------
DROP TABLE IF EXISTS `tbl_notice_sendee`;
CREATE TABLE `tbl_notice_sendee`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `notice_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '通知',
  `receiver_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接收者：接收者（用户ID）',
  `is_read` bit(1) NULL DEFAULT NULL COMMENT '是否已读',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '通知接收者' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_param_config_business
-- ----------------------------
DROP TABLE IF EXISTS `tbl_param_config_business`;
CREATE TABLE `tbl_param_config_business`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `business_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联业务主键关联不同类型的业务表主键',
  `business_type` int NULL DEFAULT NULL COMMENT '关联业务类型 1：组织表、2：会议室、3：会议',
  `config_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置名称',
  `config_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置编号',
  `config_value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '配置内容',
  `config_data_type` int NULL DEFAULT NULL COMMENT '配置数据类型 0：指值是平常值，1：指值是对象字符串值，需要转换才能使用的',
  `config_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '配置描述',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '业务参数配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_param_config_system
-- ----------------------------
DROP TABLE IF EXISTS `tbl_param_config_system`;
CREATE TABLE `tbl_param_config_system`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `config_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置名称',
  `config_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置编号',
  `config_value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '配置内容',
  `authorized_value` longtext COLLATE utf8mb4_general_ci COMMENT '授权内容',
  `authorized_status` int DEFAULT '1' COMMENT '授权状态',
  `authorized_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '授权意见',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统参数配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tbl_participants_suggest
-- ----------------------------
DROP TABLE IF EXISTS `tbl_participants_suggest`;
CREATE TABLE `tbl_participants_suggest`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议',
  `topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '议题',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参会人员',
  `object_type` int NULL DEFAULT NULL COMMENT '针对对象：会议=1,议题=2,资料=3,投票=4',
  `object_id` bigint NULL DEFAULT NULL COMMENT '对象ID号',
  `reflect_type` int NULL DEFAULT NULL COMMENT '体现方式：文字输入=1,手写输入=2,WORD文档=3',
  `content_suggest` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '文本数据',
  `handwriting_suggest` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '手写数据',
  `status` int NULL DEFAULT NULL COMMENT '状态：正常=1,已删除=2',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '参会者意见' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_permission
-- ----------------------------
DROP TABLE IF EXISTS `tbl_permission`;
CREATE TABLE `tbl_permission`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限名称',
  `module_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '模块编号',
  `identity` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标识',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '权限' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_position
-- ----------------------------
DROP TABLE IF EXISTS `tbl_position`;
CREATE TABLE `tbl_position`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '职位名称',
  `parent_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父级职位',
  `path` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '结构路径：//部门ID//部门ID/部门ID//部门ID/部门ID/部门ID/',
  `depth` int NULL DEFAULT NULL COMMENT '结构深度',
  `description` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '职位描述',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `status` int DEFAULT '1' COMMENT '职位状态',
  `authorized_content` text COLLATE utf8mb4_general_ci COMMENT '授权内容',
  `authorized_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '授权意见',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '职位' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_public_node
-- ----------------------------
DROP TABLE IF EXISTS `tbl_public_node`;
CREATE TABLE `tbl_public_node`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `img` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '照片',
  `small_img` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '缩略图',
  `node_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端名称',
  `sort` int NOT NULL DEFAULT 99 COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议室设备集合' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_public_node_boardroom
-- ----------------------------
DROP TABLE IF EXISTS `tbl_public_node_boardroom`;
CREATE TABLE `tbl_public_node_boardroom`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `boardroom_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议室id',
  `public_node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '普通设备id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议室终端集合关联' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_quartz_job
-- ----------------------------
DROP TABLE IF EXISTS `tbl_quartz_job`;
CREATE TABLE `tbl_quartz_job`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `bean_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'Spring Bean名称',
  `cron_expression` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'cron 表达式',
  `is_pause` bit(1) NULL DEFAULT NULL COMMENT '状态：1暂停、0启用',
  `job_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务名称',
  `method_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '方法名称',
  `params` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '参数',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `is_del` tinyint(1) NULL DEFAULT 0 COMMENT '是否删除，1为已删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '定时任务' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_quartz_log
-- ----------------------------
DROP TABLE IF EXISTS `tbl_quartz_log`;
CREATE TABLE `tbl_quartz_log`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `bean_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'Spring Bean名称',
  `cron_expression` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'cron 表达式',
  `exception_detail` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '示例详情',
  `is_success` bit(1) NULL DEFAULT NULL COMMENT '完成情况',
  `job_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务名称',
  `method_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '方法名称',
  `params` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '参数',
  `time` bigint NULL DEFAULT NULL COMMENT '时间',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '定时日志' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_role
-- ----------------------------
DROP TABLE IF EXISTS `tbl_role`;
CREATE TABLE `tbl_role`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色名称',
	`code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色唯一标识',
  `source` int NULL DEFAULT NULL COMMENT '角色来源1:内置，2:自定义',
  `type` int NULL DEFAULT NULL COMMENT '角色类型：后台角色=1,前端角色=2',
  `is_default` tinyint NULL DEFAULT NULL COMMENT '默认角色',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注释',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `tbl_role_menu`;
CREATE TABLE `tbl_role_menu` (
  `PKID` char(32) NOT NULL COMMENT '主键',
  `role_id` char(32) DEFAULT NULL COMMENT '角色ID',
  `menu_id` char(32) DEFAULT NULL COMMENT '菜单ID',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) DEFAULT NULL COMMENT '创建人ID',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) DEFAULT NULL COMMENT '更新人ID',
  `deleted` bit(1) DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色菜单关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_role_permiss_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_role_permiss_rel`;
CREATE TABLE `tbl_role_permiss_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键',
  `role_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色ID号',
  `permiss_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '权限ID号',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色权限表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_role_room_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_role_room_rel`;
CREATE TABLE `tbl_role_room_rel`  (
  `role_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
  `room_ids` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色查看的会议室id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`role_id`, `user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色会议室表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_role_user
-- ----------------------------
DROP TABLE IF EXISTS `tbl_role_user`;
CREATE TABLE `tbl_role_user`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `role_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色编号',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户编号',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '人物角色' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_room_ap_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_room_ap_rel`;
CREATE TABLE `tbl_room_ap_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `ap_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '基站id',
  `room_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议室id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议室与基站关联' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_room_meeting
-- ----------------------------
DROP TABLE IF EXISTS `tbl_room_meeting`;
CREATE TABLE `tbl_room_meeting`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `room_no` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议Id号',
  `is_primary` bit(1) NULL DEFAULT b'0' COMMENT '是否主会议室',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议室会议' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_room_node_layout
-- ----------------------------
DROP TABLE IF EXISTS `tbl_room_node_layout`;
CREATE TABLE `tbl_room_node_layout`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `room_node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议室终端id',
  `layout_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '布局类型',
  `layout_style` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '布局样式',
  `layout_point` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '布局位置',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '终端布局' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_room_node_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_room_node_rel`;
CREATE TABLE `tbl_room_node_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `room_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议室编号',
  `node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端ID号',
  `layout_template_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '前屏模板id',
  `related_room_node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联的会议室终端id',
  `is_enable` bit(1) NULL DEFAULT NULL COMMENT '是否启用',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议室终端' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_room_serial_port_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_room_serial_port_rel`;
CREATE TABLE `tbl_room_serial_port_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `serial_port_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '串口配置id',
  `room_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'room_id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议室串口设置' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_room_tcp_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_room_tcp_rel`;
CREATE TABLE `tbl_room_tcp_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tcp_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'TCP配置id',
  `room_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议室id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议室TCP设置' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_room_user_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_room_user_rel`;
CREATE TABLE `tbl_room_user_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `room_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议室编号',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '人员id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议室管理员' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_room_websocket_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_room_websocket_rel`;
CREATE TABLE `tbl_room_websocket_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `websocket_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'websocket配置id',
  `room_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议室id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议室WEBSOCKET设置' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_serial_port_config
-- ----------------------------
DROP TABLE IF EXISTS `tbl_serial_port_config`;
CREATE TABLE `tbl_serial_port_config`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编号',
  `type` int NULL DEFAULT NULL COMMENT '串口类型：RS485=1,RS232=2',
  `uses` int NULL DEFAULT NULL COMMENT '用途：升降控制=1,矩阵=2中控=3,其他=4',
  `port` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '串口号',
  `baud_rate` int NULL DEFAULT NULL COMMENT '波特率 - NEW',
  `encoding` int NULL DEFAULT NULL COMMENT '编码格式：DEFAULT=0,HEX=1,UTF8=2,GB2312=3,GBK=4',
  `is_default` tinyint NULL DEFAULT NULL COMMENT '是否默认',
  `is_enable` tinyint NULL DEFAULT NULL COMMENT '是否启用',
  `custom` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '自定义',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '串口配置' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_shout_define
-- ----------------------------
DROP TABLE IF EXISTS `tbl_shout_define`;
CREATE TABLE `tbl_shout_define`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `type` int NULL DEFAULT NULL COMMENT '分类：自定义=1,文字=2,手写=3',
  `content` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '内容',
  `img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片',
  `img_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标',
  `broadcast_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '提示音',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '呼叫定义' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_shout_sever
-- ----------------------------
DROP TABLE IF EXISTS `tbl_shout_sever`;
CREATE TABLE `tbl_shout_sever`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户id',
  `node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端id',
  `define_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '呼叫定义id',
  `cell_time` datetime NULL DEFAULT NULL COMMENT '呼叫时间',
  `status` int NULL DEFAULT NULL COMMENT '状态：0=未处理，1=已处理',
  `memo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '呼叫内容',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '呼叫服务-废弃' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_system_font
-- ----------------------------
DROP TABLE IF EXISTS `tbl_system_font`;
CREATE TABLE `tbl_system_font`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `font_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字体名称',
  `font_family_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字体族名称（字体时实际使用的名称，一般为英文）',
  `font_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字体存储路径',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '文件字体库' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tbl_task_job
-- ----------------------------
DROP TABLE IF EXISTS `tbl_task_job`;
CREATE TABLE `tbl_task_job`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `rel_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联id：会议任务时关联会议id',
  `task_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务调度id',
  `rel_type` int NULL DEFAULT NULL COMMENT '关联类型',
  `task_type` int NULL DEFAULT NULL COMMENT '任务类型',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '定时任务表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_task_topic
-- ----------------------------
DROP TABLE IF EXISTS `tbl_task_topic`;
CREATE TABLE `tbl_task_topic`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `topic_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题名称',
  `topic_content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '任务议题内容',
  `meeting_type` int NULL DEFAULT NULL COMMENT '议题所属会议类型',
  `status` int NULL DEFAULT NULL COMMENT '任务议题状态',
  `originator_user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发起的用户id',
  `fill_user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作的用户id',
  `approval_remarks` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题审批备注',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务议题表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_task_topic_datum
-- ----------------------------
DROP TABLE IF EXISTS `tbl_task_topic_datum`;
CREATE TABLE `tbl_task_topic_datum`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题资料名称',
  `task_topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题资料对应的任务议题id',
  `status` int NULL DEFAULT NULL COMMENT '任务议题资料状态',
  `file_init_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题资料初始路径',
  `file_real_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题资料真实路径',
  `file_format` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题资料文件的格式',
  `file_size` bigint NULL DEFAULT NULL COMMENT '任务议题资料大小',
  `file_ext` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题资料后缀',
  `file_memo` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '任务议题资料备注',
  `file_usage` int NULL DEFAULT NULL COMMENT '任务议题资料用法',
  `fill_user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作的用户id',
  `has_password` bit(1) NULL DEFAULT NULL COMMENT '文件是否携带密码',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建的用户id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务议题资料表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_task_topic_dept
-- ----------------------------
DROP TABLE IF EXISTS `tbl_task_topic_dept`;
CREATE TABLE `tbl_task_topic_dept`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `task_topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题id',
  `department_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '部门id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务议题与呈报部门关联' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_task_topic_details
-- ----------------------------
DROP TABLE IF EXISTS `tbl_task_topic_details`;
CREATE TABLE `tbl_task_topic_details`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `task_details_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务详情名称',
  `task_topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题id',
  `task_progress_content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '任务进度说明内容',
  `task_details_content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '任务详情内容',
  `complete_schedule` double NULL DEFAULT NULL COMMENT '任务完成进度',
  `complete_schedule_description` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '完成进度情况说明',
  `task_memo` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '任务详情备注',
  `status` int NULL DEFAULT NULL COMMENT '任务详情状态',
  `executor_user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行人的用户id',
  `task_abort_time` datetime NULL DEFAULT NULL COMMENT '任务截止时间',
  `fill_user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作的用户id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展字段3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务详情表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_task_topic_reporter
-- ----------------------------
DROP TABLE IF EXISTS `tbl_task_topic_reporter`;
CREATE TABLE `tbl_task_topic_reporter`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `task_topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '人员id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务议题与传达人关联' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_task_topic_seats_user
-- ----------------------------
DROP TABLE IF EXISTS `tbl_task_topic_seats_user`;
CREATE TABLE `tbl_task_topic_seats_user`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `task_topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '人员id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务议题与参会人员关联' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_task_topic_template_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_task_topic_template_rel`;
CREATE TABLE `tbl_task_topic_template_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `task_topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务议题id',
  `template_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议类型id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '任务议题与会议类型关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_tcp_config
-- ----------------------------
DROP TABLE IF EXISTS `tbl_tcp_config`;
CREATE TABLE `tbl_tcp_config`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编号',
  `uses` int NULL DEFAULT NULL COMMENT '用途：升降控制=1,调度服务=2中控=3,其他=4',
  `type` int NULL DEFAULT NULL COMMENT '对象 - NEW：Client=1,Server=2,其他=3',
  `ip` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `port` int NULL DEFAULT NULL COMMENT '端口号',
  `encoding` int NULL DEFAULT NULL COMMENT '编码格式：DEFAULT=0,HEX=1,UTF8=2,GB2312=3,GBK=4',
  `is_default` tinyint NULL DEFAULT NULL COMMENT '是否默认',
  `is_enable` tinyint NULL DEFAULT NULL COMMENT '是否启用',
  `custom` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '自定义',
  `config_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '配置中的项数据，用于储存字符串数据',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'TCP配置' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_tenant
-- ----------------------------
DROP TABLE IF EXISTS `tbl_tenant`;
CREATE TABLE `tbl_tenant`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主键ID',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组织名称',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '租户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_tenant_node
-- ----------------------------
DROP TABLE IF EXISTS `tbl_tenant_node`;
CREATE TABLE `tbl_tenant_node`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主键ID',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户ID',
  `node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端ID',
  `permit_status` int NULL DEFAULT NULL COMMENT '终端许可状态 0：未授权 1：已授权',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '租户终端表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_timing_node
-- ----------------------------
DROP TABLE IF EXISTS `tbl_timing_node`;
CREATE TABLE `tbl_timing_node`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `task_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务id',
  `node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设备id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备任务' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_timing_task
-- ----------------------------
DROP TABLE IF EXISTS `tbl_timing_task`;
CREATE TABLE `tbl_timing_task`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `task_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务名称',
  `task_time` datetime NULL DEFAULT NULL COMMENT '任务时间',
  `is_cycle` int NULL DEFAULT 0 COMMENT '是否周期',
  `task_cycle` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务周期',
  `task_cron` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务cron',
  `task_type` int NULL DEFAULT NULL COMMENT '任务类型 1开机 2关机',
  `status` int NULL DEFAULT 1 COMMENT '状态 1启用 0禁用',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备定时任务' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_topic_user
-- ----------------------------
DROP TABLE IF EXISTS `tbl_topic_user`;
CREATE TABLE `tbl_topic_user`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议',
  `topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '议题',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议人员',
  `participants_type` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参会人员类型：来源角色PKID',
  `node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '终端id',
  `user_layout_point` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0,0' COMMENT '人员场景布局位置',
  `the_front_screen` bigint NULL DEFAULT NULL COMMENT '人员前屏',
  `after_the_screen` bigint NULL DEFAULT NULL COMMENT '人员后屏',
  `user_sign_status` tinyint NULL DEFAULT 0 COMMENT '人员签到',
  `user_sign_time` datetime NULL DEFAULT NULL COMMENT '签到时间',
  `create_time` datetime NULL DEFAULT NULL COMMENT '// 创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '参加议题人员' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_user
-- ----------------------------
DROP TABLE IF EXISTS `tbl_user`;
CREATE TABLE `tbl_user`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `tenant_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `user_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户账户',
  `user_pwd` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户密码',
  `user_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名称',
  `nickname` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `user_name_pinyin` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名称拼音',
  `user_initials` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名缩写',
  `user_type` int NULL DEFAULT NULL COMMENT '用户类型：超级管理员=1,系统管理员=2,普通人员=4,工作人员=8,文秘人员=16',
  `user_sex` int NULL DEFAULT 0 COMMENT '用户性别：未知=0,男=1,女=2',
  `user_rank` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '职务',
  `user_status` int NULL DEFAULT NULL COMMENT '用户状态：正常=1,禁用=2,已删除=3,临时 = 8',
  `source_type` tinyint NULL DEFAULT 1 COMMENT '用户来源(1.手动添加 2.钉钉人员同步)',
  `company` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '隶属公司',
  `email` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户邮箱',
  `phone` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号码',
  `avatar_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像地址',
  `small_avatar_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '小头像地址',
  `sort` varchar(12) COLLATE utf8mb4_general_ci DEFAULT '999999999999' COMMENT '排序, 12位数字（前4位是职位排序号，中间4位是部门排序号，后4位是用户排序号）',
  `contact_info` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '联系信息',
  `encrypt_level` int NULL DEFAULT NULL COMMENT '人员密级',
  `office_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '办公地点',
  `user_card_number` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '卡号',
  `borrow_return_card_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '借还人员卡片id',
  `out_time` datetime NULL DEFAULT NULL COMMENT '用户登录错误被锁定时间',
  `pwd_out_time` bigint(255) NULL DEFAULT NULL COMMENT '密码过期时间',
  `pwd_edit_date` datetime NULL DEFAULT NULL COMMENT '密码修改时间',
  `address_ip` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'ip地址',
  `address_mac` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT 'mac地址',
  `authorized_content` text COLLATE utf8mb4_general_ci COMMENT '授权内容',
  `authorized_remark` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '授权意见',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展',
  PRIMARY KEY (`PKID`) USING BTREE,
  INDEX `user_status_index`(`user_status` ASC) USING BTREE,
  INDEX `user_type_index`(`user_type` ASC) USING BTREE,
  INDEX `user_tenant_id_index`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_user_department_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_user_department_rel`;
CREATE TABLE `tbl_user_department_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户',
  `department_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '部门id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE,
  INDEX `user_id_FK`(`user_id` ASC) USING BTREE COMMENT '用户id'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户所属部门' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_user_detail
-- ----------------------------
DROP TABLE IF EXISTS `tbl_user_detail`;
CREATE TABLE `tbl_user_detail`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户id',
  `ding_user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '钉钉userId',
  `wechat_user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信用户id',
  `wechat_public_open_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信公众号OpenId',
  `wechat_mini_open_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信小程序OpenId',
  `wechat_union_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信开放平台UnionId',
  `wecom_user_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业微信用户id',
  `mac_check_click` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '离线登录按键设备扫描地址',
  `mac_check_usb` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '离线登录USB设备扫描地址',
  `user_language` int DEFAULT '1' COMMENT '用户语言 1：中文，2：英文',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者：会议创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户详细' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_user_face_discern
-- ----------------------------
DROP TABLE IF EXISTS `tbl_user_face_discern`;
CREATE TABLE `tbl_user_face_discern`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户id',
  `img_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '人脸照片',
  `face_token` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '人脸特征',
  `status` int NULL DEFAULT NULL COMMENT '照片检验状态',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户人脸识别照' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_user_meeting_show_value
-- ----------------------------
DROP TABLE IF EXISTS `tbl_user_meeting_show_value`;
CREATE TABLE `tbl_user_meeting_show_value`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '参会人员',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '会议',
  `template_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '布局模板',
  `template_detail_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '布局明细',
  `value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参数值',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '人员参会前后屏显示各参数值' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_user_operate_log
-- ----------------------------
DROP TABLE IF EXISTS `tbl_user_operate_log`;
CREATE TABLE `tbl_user_operate_log`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户id',
  `actioin_time` datetime NULL DEFAULT NULL COMMENT '操作时间',
  `action_log` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '行为日志',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户行为日志' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_user_position_rel
-- ----------------------------
DROP TABLE IF EXISTS `tbl_user_position_rel`;
CREATE TABLE `tbl_user_position_rel`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '用户',
  `position_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '职位',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户职位' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_voice_hotword
-- ----------------------------
DROP TABLE IF EXISTS `tbl_voice_hotword`;
CREATE TABLE `tbl_voice_hotword`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `title` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '热词标题',
  `text` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '热词内容（每个热词之间用英文逗号分隔）',
  `mark` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '热词标识（第三方热词对每组热词的唯一标识）',
  `type` int NULL DEFAULT NULL COMMENT '类型',
  `status` int NULL DEFAULT NULL COMMENT '状态',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '语音热词' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_voice_paragraph
-- ----------------------------
DROP TABLE IF EXISTS `tbl_voice_paragraph`;
CREATE TABLE `tbl_voice_paragraph`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议id',
  `topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '议题id',
  `voice_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '语音文件路径',
  `finished` bit(1) NULL DEFAULT NULL COMMENT '是否完成',
  `opinion_status` int NULL DEFAULT NULL COMMENT '意见状态 1：初稿、2：修订稿、3：终稿',
  `comment_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批注图片路径',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `guid` VARCHAR(64) default NUll comment 'voice服务的段落id',
  `sign_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '签名图片路径',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '语音段落' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_voice_sentence
-- ----------------------------
DROP TABLE IF EXISTS `tbl_voice_sentence`;
CREATE TABLE `tbl_voice_sentence`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `paragraph_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '段落id',
  `text` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '语音识别内容',
  `mark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '句子标记，第三方接口对每句话的标识',
  `voice_begin_timestamp` int NULL DEFAULT NULL COMMENT '语音开始位置',
  `voice_end_timestamp` int NULL DEFAULT NULL COMMENT '语音结束位置',
  `voice_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '语音文件',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `user_id` VARCHAR(64) default NULL comment '发言用户id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '语音句子' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_voice_sentence_history
-- ----------------------------
DROP TABLE IF EXISTS `tbl_voice_sentence_history`;
CREATE TABLE `tbl_voice_sentence_history`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `sentence_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '句子id',
  `before_text` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '修改前的内容',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '历史语音句子' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_vote
-- ----------------------------
DROP TABLE IF EXISTS `tbl_vote`;
CREATE TABLE `tbl_vote`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属会议',
  `topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '总票数',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投票标题',
  `status` int NULL DEFAULT NULL COMMENT '投票状态：未开始=0,投票中=1,已完成=2,已取消=3',
  `type` int NULL DEFAULT NULL COMMENT '投票类型：会议系统=1,博士系统=2',
  `item_type` int NULL DEFAULT NULL COMMENT '投票项类型：默认项=1,自定义=2',
  `method` int NULL DEFAULT NULL COMMENT '不计票=1,记弃权=2,记默认=3',
  `done_type` int NULL DEFAULT NULL COMMENT '投票生效：首次生效=0,末次生效=1',
  `total_num` int NULL DEFAULT NULL COMMENT '总票数',
  `timing` int NULL DEFAULT NULL COMMENT '定时-秒',
  `open_time` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `close_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `is_multiple` tinyint NULL DEFAULT NULL COMMENT '是否多选',
  `is_anonymous` tinyint NULL DEFAULT NULL COMMENT '是否匿名投票',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会议投票' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_vote_exclude
-- ----------------------------
DROP TABLE IF EXISTS `tbl_vote_exclude`;
CREATE TABLE `tbl_vote_exclude`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `vote_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '投票id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '投票排除人员' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_vote_history
-- ----------------------------
DROP TABLE IF EXISTS `tbl_vote_history`;
CREATE TABLE `tbl_vote_history`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `vote_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投票',
  `vote_item_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投票项',
  `vote_user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投票人员',
  `node_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投票前端-会议室终端id',
  `score` decimal(18, 2) NULL DEFAULT NULL COMMENT '人员投票项目分数',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户投票记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_vote_item
-- ----------------------------
DROP TABLE IF EXISTS `tbl_vote_item`;
CREATE TABLE `tbl_vote_item`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `vote_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '投票',
  `item_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '项名称',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `is_default` tinyint NULL DEFAULT NULL COMMENT '默认项',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '投票项' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_websocket_config
-- ----------------------------
DROP TABLE IF EXISTS `tbl_websocket_config`;
CREATE TABLE `tbl_websocket_config`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `websocket_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `websocket_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编号',
  `websocket_use` int NULL DEFAULT NULL COMMENT '用途：业务通=1,其他=4',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '服务端地址',
  `https_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'https地址',
  `internal_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '内部ip地址',
  `encoding` int NULL DEFAULT NULL COMMENT '编码格式：DEFAULT=0,HEX=1,UTF8=2,GB2312=3,GBK=4',
  `is_open_internal_address` tinyint NULL DEFAULT NULL COMMENT '是否开启内部ip地址',
  `is_default` tinyint NULL DEFAULT NULL COMMENT '是否默认',
  `is_enable` tinyint NULL DEFAULT NULL COMMENT '是否启用',
  `is_open_https_address` tinyint NULL DEFAULT 0 COMMENT '是否开启https地址',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'WEBSOCKET配置' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_white_board_record
-- ----------------------------
DROP TABLE IF EXISTS `tbl_white_board_record`;
CREATE TABLE `tbl_white_board_record`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议编号',
  `topic_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '议题id',
  `user_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户id 如果是0，为公共模板，如果不是0则是个人白板',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电子白板名称',
  `draw_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '批注信息',
  `file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件路径（暂未用到）',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '电子白板记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_workflow_approval
-- ----------------------------
DROP TABLE IF EXISTS `tbl_workflow_approval`;
CREATE TABLE `tbl_workflow_approval`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `workflow_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程id',
  `workflow_node_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程节点id',
  `workflow_approval_status` int NULL DEFAULT NULL COMMENT '流程审批状态,0通过，1拒绝，2等待',
  `workflow_approval_opinion` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批意见',
  `approval_user` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '审批人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程审批状态,0通过，1拒绝，2等待' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_workflow_manage
-- ----------------------------
DROP TABLE IF EXISTS `tbl_workflow_manage`;
CREATE TABLE `tbl_workflow_manage`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `external_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统key',
  `workflow_name` char(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程名称',
  `workflow_type` int NULL DEFAULT NULL COMMENT '流程类型0会议流程 1会议纪要流程 2任务分配流程 3议题任务流程',
  `is_workflow_template` bit(1) NULL DEFAULT NULL COMMENT '是否流程模板',
  `workflow_status` int NULL DEFAULT NULL COMMENT '流程状态 0 未开始 1进行中 2已结束 3已终止',
  `workflow_node_encrypt_level` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用于显示流程密级分支数量',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程管理表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_workflow_node
-- ----------------------------
DROP TABLE IF EXISTS `tbl_workflow_node`;
CREATE TABLE `tbl_workflow_node`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `workflow_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程id',
  `workflow_node_name` char(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程名称',
  `workflow_node_sequence` int NULL DEFAULT NULL COMMENT '流程节点顺序',
  `workflow_node_action` int NULL DEFAULT NULL COMMENT '流程节点动作，0发起，1审批，2知会，3结束',
  `workflow_node_type` int NULL DEFAULT NULL COMMENT '流程节点类型',
  `workflow_node_user` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '流程节点相关人员，绑定user_code',
  `workflow_node_branch` int unsigned DEFAULT '5' COMMENT '流程节点分支条件，默认非密5-一般4-秘密3-机密2-绝密1',
  `workflow_node_status` int NULL DEFAULT NULL COMMENT '流程节点状态，0待处理，1已处理',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  `ext1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展1',
  `ext2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展2',
  `ext3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展3',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程节点表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_workflow_relation
-- ----------------------------
DROP TABLE IF EXISTS `tbl_workflow_relation`;
CREATE TABLE `tbl_workflow_relation`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `relation_type` int NULL DEFAULT NULL COMMENT '关联类型 0 会议id 1 会议室id 2议题id',
  `relation_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联id',
  `workflow_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程会议关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tbl_xunfei_record
-- ----------------------------
DROP TABLE IF EXISTS `tbl_xunfei_record`;
CREATE TABLE `tbl_xunfei_record`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `speaker` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '//用户名&发言人',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '// 发言内容',
  `sort` int NULL DEFAULT NULL COMMENT '// 序号',
  `meeting_id` bigint NULL DEFAULT NULL COMMENT '//会议编号 关联会议实体主键',
  `topic_id` bigint NULL DEFAULT NULL COMMENT '// 议题编号 关联议题实体主键',
  `delete_flag` tinyint NULL DEFAULT NULL COMMENT '// 逻辑删除 0 删除 1 删除',
  `create_time` datetime NULL DEFAULT NULL COMMENT '// 创建日期',
  `update_time` datetime NULL DEFAULT NULL COMMENT '// 更新日期',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '讯飞语音' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for test_field
-- ----------------------------
DROP TABLE IF EXISTS `test_field`;
CREATE TABLE `test_field`  (
  `size` bigint NULL DEFAULT NULL,
  `order` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;


-- ----------------------------
-- Table structure for tbl_meeting_minutes
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_minutes`;
CREATE TABLE `tbl_meeting_minutes`  (
`PKID` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '主键',
`tenant_id` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '租户id',
`topic_id` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '议题Id',
`meeting_id` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '会议id',
`user_id` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户id',
`template_id` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '模板id',
`minutes_content` longtext CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '会议纪要内容',
`create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
`creator` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '创建人id',
`update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
`updater` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '更新人id',
`deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
`ext1` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
`ext2` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
`ext3` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

alter table tbl_meeting_minutes comment '会议纪要';
-- ----------------------------
-- Table structure for tbl_meeting_minutes_template
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_minutes_template`;
CREATE TABLE `tbl_meeting_minutes_template`  (
`PKID` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '主键',
`tenant_id` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '租户id',
`template_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '模板标题',
`template_content` longtext CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '模板内容',
`template_img` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '模板缩略图地址',
`is_default` bit(1) NULL DEFAULT NULL COMMENT '是否默认',
`create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
`creator` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '创建人id',
`update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
`updater` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '更新人id',
`deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
`ext1` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
`ext2` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
`ext3` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

alter table tbl_meeting_minutes_template comment '会议纪要模板';
/*==============================================================*/
/* Table: tbl_vote_comment                                      */
/*==============================================================*/
drop table if exists tbl_vote_comment;
create table tbl_vote_comment
(
    PKID                 char(32) not null comment '主键id',
    vote_id              char(32) comment '投票id',
    user_id              char(32) comment '用户id',
    content              varchar(1024) comment '评议内容',
    create_time          datetime comment '创建时间',
    creator              char(32) comment '创建人id',
    update_time          datetime comment '更新时间',
    updater              char(32) comment '更新人id',
    deleted              bit(1) comment '是否删除',
    primary key (PKID)
);

alter table tbl_vote_comment comment '投票评议';

-- ----------------------------
-- Table structure for tbl_voiceprint_lib
-- ----------------------------

DROP TABLE IF EXISTS `tbl_voiceprint_lib`;
CREATE TABLE `tbl_voiceprint_lib`  (
   `PKID` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '主键',
   `user_id` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '用户Id',
   `username` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户名 ，格式为 用户名_用户id',
   `voice_path` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '音频路径',
   `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
   `creator` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '创建人id',
   `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
   `updater` char(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '更新人id',
   `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
   PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = latin1 COLLATE = latin1_swedish_ci ROW_FORMAT = DYNAMIC;

alter table tbl_voiceprint_lib comment '声纹库表';

-- ----------------------------
-- Table structure for tbl_meeting_abstract
-- ----------------------------
DROP TABLE IF EXISTS `tbl_meeting_abstract`;
CREATE TABLE `tbl_meeting_abstract`  (
  `PKID` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `meeting_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会议id',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '摘要内容',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `creator` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `updater` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新人id',
  `deleted` bit(1) NULL DEFAULT NULL COMMENT '是否删除',
  PRIMARY KEY (`PKID`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

alter table tbl_meeting_abstract comment '会议摘要表';

SET FOREIGN_KEY_CHECKS = 1;
