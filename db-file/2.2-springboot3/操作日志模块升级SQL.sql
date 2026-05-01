-- ============================================================
-- 操作日志模块升级脚本
-- 新增字段：request_uri（请求地址）、remote_addr（请求IP）
-- 权限控制：仅系统管理员可查看操作日志
-- 执行时间：2026-05-01
-- ============================================================

-- ============================================================
-- 第一部分：新增字段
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
-- 第二部分：权限控制 - 仅系统管理员可查看操作日志
--
-- 重要说明：
-- 代码层面已添加了严格的权限校验（OperationLogRestController.checkSuperAdminPermission()）
-- 只有用户名等于 UserUtil.SUPER_ADMIN（默认是 "system"）的超级管理员才能访问操作日志接口
--
-- 以下SQL用于清理或确认数据库层面的菜单权限配置
-- ============================================================

-- ------------------------------------------------------------
-- 场景1：如果是新安装的系统，执行以下SQL确保权限正确
-- （操作日志菜单权限已在opsli-boot.sql中配置，主要关联到管理员角色）
-- ------------------------------------------------------------

-- 确认操作日志相关菜单信息
-- 菜单列表：
-- - 行为日志菜单：id=1314616518671085570, menu_name='行为日志'
-- - 查看权限：id=1314782679522099201, menu_name='查看', permissions='system_op_logs_select'
-- - 导出权限：id=1314782722888753153, menu_name='导出', permissions='system_op_logs_export'

-- ------------------------------------------------------------
-- 场景2：如果需要确保只有系统管理员角色（role_id=2）拥有操作日志权限
-- 执行以下SQL删除其他角色对操作日志的权限
-- ------------------------------------------------------------

-- 【可选】删除非管理员角色对操作日志菜单的关联
-- DELETE FROM sys_role_menu_ref 
-- WHERE menu_id IN (1314616518671085570, 1314782679522099201, 1314782722888753153)
--   AND role_id != 2;  -- 只保留管理员角色（role_id=2）的权限

-- ------------------------------------------------------------
-- 场景3：如果需要确保只有系统管理员用户（username='system'）能访问
-- 代码层面已实现，无需额外SQL
-- ------------------------------------------------------------

-- ============================================================
-- 代码层面的权限控制逻辑（OperationLogRestController）：
--
-- private void checkSuperAdminPermission() {
--     UserModel currUser = UserUtil.getUser();
--     if(currUser == null || !StringUtils.equals(UserUtil.SUPER_ADMIN, currUser.getUsername())){
--         throw new ServiceException(SystemMsg.EXCEPTION_LOCK_DATA);
--     }
-- }
--
-- 该方法在以下接口中调用：
-- - get() - 查询单条
-- - findPage() - 分页查询
-- - exportExcelAuth() - 导出认证
-- - exportExcel() - 导出Excel
--
-- 错误提示："内置数据只有超级管理员可以更改"
-- ============================================================
