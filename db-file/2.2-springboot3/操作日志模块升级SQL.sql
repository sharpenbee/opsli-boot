-- ============================================================
-- 操作日志模块升级脚本
-- 新增字段：request_uri（请求地址）、remote_addr（请求IP）
-- 执行时间：2026-05-01
-- ============================================================

-- 1. 为 operation_log 表添加 request_uri 字段
ALTER TABLE `operation_log`
ADD COLUMN `request_uri` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求地址' AFTER `log_type`;

-- 2. 为 operation_log 表添加 remote_addr 字段
ALTER TABLE `operation_log`
ADD COLUMN `remote_addr` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求IP' AFTER `request_uri`;

-- 3. 为新增字段添加索引（可选，根据查询需求决定是否添加）
-- ALTER TABLE `operation_log` ADD INDEX `idx_request_uri` (`request_uri`) USING BTREE;

-- ============================================================
-- 关于权限控制的说明：
-- 操作日志菜单权限已经在数据库中配置，权限标识为：system_op_logs_select
--
-- 菜单配置（已存在）：
-- - 行为日志菜单：sys_menu 表中 id=1314616518671085570
-- - 查看权限：sys_menu 表中 id=1314782679522099201, permissions='system_op_logs_select'
--
-- 只有拥有 system_op_logs_select 权限的用户才能查看操作日志
-- 如果需要仅系统管理员可查看，请确保该权限只分配给系统管理员角色
-- ============================================================
