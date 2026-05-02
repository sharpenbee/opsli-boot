/*
 Navicat Premium Data Transfer

 Source Server         : 个人阿里云
 Source Server Type    : MySQL
 Source Server Version : 50733
 Source Host           : 8.140.114.57:3306
 Source Schema         : demo-opsli

 Target Server Type    : MySQL
 Target Server Version : 50733
 File Encoding         : 65001

 Date: 02/05/2026 17:00:00
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sys_announcement
-- ----------------------------
DROP TABLE IF EXISTS `sys_announcement`;
CREATE TABLE `sys_announcement` (
  `id` bigint(19) NOT NULL COMMENT '主键',
  `title` varchar(200) NOT NULL COMMENT '公告标题',
  `content` text COMMENT '公告内容',
  `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态：0草稿 1已发布',
  `publish_by` bigint(19) DEFAULT NULL COMMENT '发布人ID',
  `tenant_id` bigint(19) DEFAULT NULL COMMENT '多租户ID',
  `deleted` char(1) NOT NULL DEFAULT '0' COMMENT '删除状态',
  `version` int(11) NOT NULL COMMENT '版本（乐观锁）',
  `create_by` bigint(19) NOT NULL COMMENT '创建人',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_by` bigint(19) NOT NULL COMMENT '修改人',
  `update_time` datetime NOT NULL COMMENT '修改时间',
  `ts` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '时间戳',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_publish_time` (`publish_time`) USING BTREE COMMENT '发布时间索引',
  KEY `idx_status` (`status`) USING BTREE COMMENT '状态索引',
  KEY `idx_tenant` (`tenant_id`) USING BTREE COMMENT '租户索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';

-- ----------------------------
-- Table structure for sys_message
-- ----------------------------
DROP TABLE IF EXISTS `sys_message`;
CREATE TABLE `sys_message` (
  `id` bigint(19) NOT NULL COMMENT '主键',
  `user_id` bigint(19) NOT NULL COMMENT '接收用户ID',
  `title` varchar(200) NOT NULL COMMENT '消息标题',
  `content` text COMMENT '消息内容',
  `is_read` char(1) NOT NULL DEFAULT '0' COMMENT '是否已读：0未读 1已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `send_time` datetime NOT NULL COMMENT '发送时间',
  `msg_type` char(1) DEFAULT '1' COMMENT '消息类型：1系统消息 2通知消息',
  `tenant_id` bigint(19) DEFAULT NULL COMMENT '多租户ID',
  `deleted` char(1) NOT NULL DEFAULT '0' COMMENT '删除状态',
  `version` int(11) NOT NULL COMMENT '版本（乐观锁）',
  `create_by` bigint(19) NOT NULL COMMENT '创建人',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_by` bigint(19) NOT NULL COMMENT '修改人',
  `update_time` datetime NOT NULL COMMENT '修改时间',
  `ts` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '时间戳',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE COMMENT '用户ID索引',
  KEY `idx_is_read` (`is_read`) USING BTREE COMMENT '已读状态索引',
  KEY `idx_tenant` (`tenant_id`) USING BTREE COMMENT '租户索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='个人消息表';

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- Records of sys_menu - 公告管理和消息管理
-- ----------------------------
BEGIN;

-- 公告管理菜单（父级：系统配置，父级ID为1）
INSERT INTO `sys_menu` VALUES (1800000000000000001, 1, '0,1,1800000000000000001', '公告管理', NULL, 'bullhorn', '0,1', '1', 'announcement', 'views/modules/system/announcementManagement/index', NULL, 10, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());

-- 公告管理权限按钮
INSERT INTO `sys_menu` VALUES (1800000000000000002, 1800000000000000001, '0,1,1800000000000000001,1800000000000000002', '查看', 'system_announcement_select', NULL, '0,1', '2', NULL, NULL, NULL, 1, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());
INSERT INTO `sys_menu` VALUES (1800000000000000003, 1800000000000000001, '0,1,1800000000000000001,1800000000000000003', '新增', 'system_announcement_insert', NULL, '0,1', '2', NULL, NULL, NULL, 2, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());
INSERT INTO `sys_menu` VALUES (1800000000000000004, 1800000000000000001, '0,1,1800000000000000001,1800000000000000004', '修改', 'system_announcement_update', NULL, '0,1', '2', NULL, NULL, NULL, 3, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());
INSERT INTO `sys_menu` VALUES (1800000000000000005, 1800000000000000001, '0,1,1800000000000000001,1800000000000000005', '删除', 'system_announcement_delete', NULL, '0,1', '2', NULL, NULL, NULL, 4, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());
INSERT INTO `sys_menu` VALUES (1800000000000000006, 1800000000000000001, '0,1,1800000000000000001,1800000000000000006', '发布', 'system_announcement_publish', NULL, '0,1', '2', NULL, NULL, NULL, 5, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());
INSERT INTO `sys_menu` VALUES (1800000000000000007, 1800000000000000001, '0,1,1800000000000000001,1800000000000000007', '导入', 'system_announcement_import', NULL, '0,1', '2', NULL, NULL, NULL, 6, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());
INSERT INTO `sys_menu` VALUES (1800000000000000008, 1800000000000000001, '0,1,1800000000000000001,1800000000000000008', '导出', 'system_announcement_export', NULL, '0,1', '2', NULL, NULL, NULL, 7, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());

-- 消息管理菜单（父级：系统配置，父级ID为1）
INSERT INTO `sys_menu` VALUES (1800000000000000010, 1, '0,1,1800000000000000010', '消息管理', NULL, 'envelope', '0,1', '1', 'message', 'views/modules/system/messageManagement/index', NULL, 11, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());

-- 消息管理权限按钮
INSERT INTO `sys_menu` VALUES (1800000000000000011, 1800000000000000010, '0,1,1800000000000000010,1800000000000000011', '查看', 'system_message_select', NULL, '0,1', '2', NULL, NULL, NULL, 1, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());
INSERT INTO `sys_menu` VALUES (1800000000000000012, 1800000000000000010, '0,1,1800000000000000010,1800000000000000012', '新增', 'system_message_insert', NULL, '0,1', '2', NULL, NULL, NULL, 2, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());
INSERT INTO `sys_menu` VALUES (1800000000000000013, 1800000000000000010, '0,1,1800000000000000010,1800000000000000013', '修改', 'system_message_update', NULL, '0,1', '2', NULL, NULL, NULL, 3, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());
INSERT INTO `sys_menu` VALUES (1800000000000000014, 1800000000000000010, '0,1,1800000000000000010,1800000000000000014', '删除', 'system_message_delete', NULL, '0,1', '2', NULL, NULL, NULL, 4, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());
INSERT INTO `sys_menu` VALUES (1800000000000000015, 1800000000000000010, '0,1,1800000000000000010,1800000000000000015', '导入', 'system_message_import', NULL, '0,1', '2', NULL, NULL, NULL, 5, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());
INSERT INTO `sys_menu` VALUES (1800000000000000016, 1800000000000000010, '0,1,1800000000000000010,1800000000000000016', '导出', 'system_message_export', NULL, '0,1', '2', NULL, NULL, NULL, 6, '0', '0', '0', 0, 1, NOW(), 1, NOW(), NOW());

COMMIT;
