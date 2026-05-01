-- ============================================================
-- 操作日志模块升级脚本
-- 新增字段：request_uri（请求地址）、remote_addr（请求IP）
-- 权限控制：仅系统管理员可查看操作日志
-- 执行时间：2026-05-02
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
-- 满足以下任一条件的用户才能访问操作日志接口：
-- 1. 用户名等于 UserUtil.SUPER_ADMIN（默认是 "system"）的超级管理员
-- 2. 拥有系统管理员角色（role_code = '001'）的用户
--
-- 错误提示："操作日志仅限系统管理员查看"
-- ============================================================

-- ------------------------------------------------------------
-- 确认操作日志相关菜单信息（已存在于数据库）
-- ------------------------------------------------------------
-- 菜单列表：
-- - 行为日志菜单：id=1314616518671085570, menu_name='行为日志'
-- - 查看权限：id=1314782679522099201, menu_name='查看', permissions='system_op_logs_select'
-- - 导出权限：id=1314782722888753153, menu_name='导出', permissions='system_op_logs_export'

-- ------------------------------------------------------------
-- 确认系统管理员角色信息（已存在于数据库）
-- ------------------------------------------------------------
-- 系统管理员角色：id=2, role_code='001', role_name='管理员', data_scope='3'
-- 说明：data_scope='3' 表示拥有全部数据权限

-- ------------------------------------------------------------
-- 【可选】如果需要确保只有系统管理员角色拥有操作日志权限
-- 执行以下SQL删除其他角色对操作日志的权限关联
-- ------------------------------------------------------------
-- DELETE FROM sys_role_menu_ref 
-- WHERE menu_id IN (1314616518671085570, 1314782679522099201, 1314782722888753153)
--   AND role_id != 2;  -- 只保留管理员角色（role_id=2）的权限

-- ============================================================
-- 代码层面的权限控制逻辑（OperationLogRestController）：
--
-- /**
--  * 系统管理员角色编码
--  */
-- private static final String ADMIN_ROLE_CODE = "001";
--
-- /**
--  * 检查当前用户是否是系统管理员
--  * 操作日志仅限系统管理员查看
--  * 判断条件：
--  * 1. 用户是超级管理员用户名（保持向后兼容）
--  * 2. 用户拥有系统管理员角色（role_code = "001"）
--  */
-- private void checkSuperAdminPermission() {
--     UserModel currUser = UserUtil.getUser();
--     if(currUser == null){
--         throw new ServiceException(SystemMsg.EXCEPTION_OPERATION_LOG_NOT_PERMISSION);
--     }
--
--     // 方式1：检查是否是超级管理员用户名（保持向后兼容）
--     if(StringUtils.equals(UserUtil.SUPER_ADMIN, currUser.getUsername())){
--         return;
--     }
--
--     // 方式2：检查是否拥有系统管理员角色
--     List<String> roles = UserUtil.getUserRolesByUserId(currUser.getId());
--     if(roles != null && roles.contains(ADMIN_ROLE_CODE)){
--         return;
--     }
--
--     // 如果都不满足，抛出异常
--     throw new ServiceException(SystemMsg.EXCEPTION_OPERATION_LOG_NOT_PERMISSION);
-- }
--
-- 该方法在以下接口中调用：
-- - get() - 查询单条
-- - findPage() - 分页查询
-- - exportExcelAuth() - 导出认证
-- - exportExcel() - 导出Excel
--
-- 错误提示信息（SystemMsg）：
-- EXCEPTION_OPERATION_LOG_NOT_PERMISSION(20900,"操作日志仅限系统管理员查看")
-- ============================================================
