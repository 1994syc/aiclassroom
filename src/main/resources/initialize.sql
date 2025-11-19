-- Database schema (as provided by user)
CREATE DATABASE IF NOT EXISTS `ai_classroom` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `ai_classroom`;

SET NAMES utf8mb4;

-- ----------------------------
-- Table structure for sys_region
-- ----------------------------
DROP TABLE IF EXISTS `sys_region`;
CREATE TABLE `sys_region`  (
                               `id` int(11) NOT NULL AUTO_INCREMENT,
                               `area_id` bigint(20) NOT NULL,
                               `area_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                               `parent_id` bigint(20) NULL DEFAULT NULL,
                               `level` int(1) NULL DEFAULT NULL,
                               PRIMARY KEY (`id`) USING BTREE,
                               INDEX `parent_id`(`parent_id`) USING BTREE COMMENT '上级id'
) ENGINE = InnoDB AUTO_INCREMENT = 3716 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '行政区域表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
                             `role_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '角色ID (主键)',
                             `role_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色名称 (如: 管理员, 省级代理)',
                             `role_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色权限字符串 (如: ROLE_ADMIN, ROLE_AGENT_PROVINCE)',
                             `role_sort` int(11) NOT NULL DEFAULT 0 COMMENT '显示顺序',
                             `status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '角色状态 (0=正常, 1=停用)',
                             `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
                             `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
                             PRIMARY KEY (`role_id`) USING BTREE,
                             UNIQUE INDEX `idx_role_key`(`role_key`) USING BTREE COMMENT '角色key唯一'
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
                             `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID (主键)',
                             `username` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号 (手机号)',
                             `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码 (BCrypt加密存储)',
                             `nick_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户姓名',
                             `status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '账号状态 (0=正常, 1=停用, 2 删除)',
                             `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
                             `dept_id` bigint(20) NULL DEFAULT NULL COMMENT '归属ID (代理商ID 或 门店ID)',
                             `dept_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '1 代理商 2 门店',
                             `is_primary` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否为主账号 (0=是, 1=否) 是否是创建代理商或门店的手机号',
                             `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
                             `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
                             `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
                             `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注信息',
                             PRIMARY KEY (`user_id`) USING BTREE,
                             UNIQUE INDEX `idx_username`(`username`, `status`) USING BTREE COMMENT '登录账号唯一'
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
                                  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                                  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
                                  PRIMARY KEY (`user_id`, `role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_agent
-- ----------------------------
DROP TABLE IF EXISTS `t_agent`;
CREATE TABLE `t_agent`  (
                            `agent_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '代理商ID (主键)',
                            `agent_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '代理商组织名称',
                            `manager_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '负责人',
                            `user_id` bigint(20) NOT NULL COMMENT '关联的主账户ID (外键, 关联sys_user.user_id)',
                            `account` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号 (手机号)',
                            `status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '组织状态 (0=正常, 1=停用, 2 删除)',
                            `level` tinyint(1) NOT NULL COMMENT '代理商级别 (1=省代, 2=市代, 3=区代)',
                            `province_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省份编码 (用于数据权限)',
                            `city_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市编码 (用于数据权限)',
                            `district_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '区域编码 (用于数据权限)',
                            `region_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '完整区域名称',
                            `parent_id` bigint(20) NULL DEFAULT 0 COMMENT '上级代理商ID (省代为0或NULL)',
                            `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
                            `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
                            PRIMARY KEY (`agent_id`) USING BTREE,
                            UNIQUE INDEX `idx_agent_name`(`agent_name`) USING BTREE COMMENT '代理商名称唯一'
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '代理商管理表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_request_log
-- ----------------------------
DROP TABLE IF EXISTS `t_request_log`;
CREATE TABLE `t_request_log`  (
                                  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
                                  `request_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '请求ID',
                                  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
                                  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
                                  `request_uri` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '请求URI',
                                  `request_method` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '请求方法',
                                  `request_params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '请求参数',
                                  `request_headers` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '请求头',
                                  `request_body` json NULL COMMENT '请求体',
                                  `response_status` int(11) NULL DEFAULT NULL COMMENT '响应状态码',
                                  `response_body` json NULL COMMENT '响应体',
                                  `ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'IP地址',
                                  `user_agent` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户代理',
                                  `execution_time` bigint(20) NULL DEFAULT NULL COMMENT '执行时间(毫秒)',
                                  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
                                  PRIMARY KEY (`id`) USING BTREE,
                                  INDEX `idx_request_id`(`request_id`) USING BTREE,
                                  INDEX `idx_user_id`(`user_id`) USING BTREE,
                                  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 373 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '请求日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_store
-- ----------------------------
DROP TABLE IF EXISTS `t_store`;
CREATE TABLE `t_store`  (
                            `store_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '门店ID (主键)',
                            `store_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '门店名称',
                            `manager_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '管理员姓名',
                            `user_id` bigint(20) NOT NULL COMMENT '关联的主账户ID (外键, 关联sys_user.user_id)',
                            `account` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号 (手机号)',
                            `status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '门店状态 (0=正常, 1=停用, 2 删除)',
                            `agent_id` bigint(20) NULL DEFAULT NULL COMMENT '所属代理商ID,可以没有代理商',
                            `dx_count` int(11) NOT NULL DEFAULT 0 COMMENT '大象数量(台)',
                            `xx_count` int(11) NOT NULL DEFAULT 0 COMMENT '小象数量(台)',
                            `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '详细门店位置',
                            `longitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '经度 (用于围栏计算)',
                            `latitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '纬度 (用于围栏计算)',
                            `province_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省份编码',
                            `city_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市编码',
                            `district_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '区域编码',
                            `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
                            `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
                            PRIMARY KEY (`store_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '门店管理表' ROW_FORMAT = Dynamic;




-- ----------------------------
-- 数据初始化
-- ----------------------------
-- 1. 初始化角色数据 (sys_role)
INSERT INTO `sys_role` (`role_id`, `role_name`, `role_key`, `role_sort`)
VALUES (1, '管理员', 'ROLE_ADMIN', 1),
       (2, '省级代理商', 'ROLE_AGENT_PROVINCE', 2),
       (3, '市级代理商', 'ROLE_AGENT_CITY', 3),
       (4, '区级代理商', 'ROLE_AGENT_DISTRICT', 4),
       (5, '门店管理员', 'ROLE_STORE_MANAGER', 5);

-- 2. 初始化管理员账号 (sys_user)
-- 密码 '123456' 经过 BCryptPasswordEncoder 加密后的示例值。实际部署时请确保使用真实加密值。
-- 示例值: $2a$10$wTf3rW7lO6U.rT8fE4s23OQjT/E3i2H1w7J.nC1jR5K/H4mE7xX0q
INSERT INTO `sys_user` (`user_id`, `username`, `password`, `nick_name`, `status`, `is_primary`)
VALUES (1, 'admin', '$2a$10$h.sFUGQUFYq27mBEYPF29OqSwJKhUuM9ANCuHYiATI3ZLeEgoeoA2', '超级管理员', 0, 0);

-- 3. 关联管理员角色 (sys_user_role)
INSERT INTO `sys_user_role` (`user_id`, `role_id`)
VALUES (1, 1);