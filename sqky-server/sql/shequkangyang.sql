/*
 Navicat Premium Data Transfer

 Source Server         : 本地
 Source Server Type    : MySQL
 Source Server Version : 80018
 Source Host           : localhost:3306
 Source Schema         : shequkangyang

 Target Server Type    : MySQL
 Target Server Version : 80018
 File Encoding         : 65001

 Date: 03/11/2026 16:45:18
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for activity
-- ----------------------------
DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `activity_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '活动编码（业务键）',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '活动标题',
  `cover` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图',
  `activity_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '活动类型：文化/健康/志愿等',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '活动简介',
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '活动详情（富文本）',
  `start_time` datetime(0) NOT NULL COMMENT '开始时间',
  `end_time` datetime(0) NOT NULL COMMENT '结束时间',
  `location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '活动地点',
  `organizer` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组织方',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID，空=平台级',
  `publisher_user_id` bigint(20) NULL DEFAULT NULL COMMENT '发布人用户ID',
  `max_count` int(11) NOT NULL DEFAULT 0 COMMENT '最大名额，0表示不限',
  `registered_count` int(11) NOT NULL DEFAULT 0 COMMENT '已报名人数',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '活动状态：1报名中 2名额紧张 3已结束',
  `home_recommend` tinyint(4) NOT NULL DEFAULT 0 COMMENT '首页推荐：0否 1是',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `state` tinyint(4) NOT NULL DEFAULT 1 COMMENT '上架状态：1上架 2下架',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_activity_code`(`activity_code`) USING BTREE,
  INDEX `idx_activity_type`(`activity_type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_home_recommend`(`home_recommend`) USING BTREE,
  INDEX `idx_start_time`(`start_time`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE,
  INDEX `idx_activity_publisher_user_id`(`publisher_user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '社区活动' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of activity
-- ----------------------------

-- ----------------------------
-- Table structure for activity_registration
-- ----------------------------
DROP TABLE IF EXISTS `activity_registration`;
CREATE TABLE `activity_registration`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '报名ID',
  `activity_id` bigint(20) NOT NULL COMMENT '活动ID',
  `activity_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '活动编码（冗余）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户姓名',
  `user_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户手机号',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1已报名 2已取消',
  `register_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '报名时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_activity_user`(`activity_id`, `user_id`) USING BTREE,
  INDEX `idx_activity_code`(`activity_code`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '活动报名记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of activity_registration
-- ----------------------------

-- ----------------------------
-- Table structure for aftersale_order
-- ----------------------------
DROP TABLE IF EXISTS `aftersale_order`;
CREATE TABLE `aftersale_order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '售后ID',
  `aftersale_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '售后单号（业务键）',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '订单号（冗余）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `aftersale_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '售后类型：refund_return/refund_only',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '售后原因',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '问题描述',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '凭证图片JSON',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'applying' COMMENT '状态：applying/approved/returning/refunded/rejected',
  `return_tracking_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '退货物流单号',
  `return_express_company` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '退货快递公司',
  `audit_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核备注',
  `audit_time` datetime(0) NULL DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '申请时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_aftersale_no`(`aftersale_no`) USING BTREE,
  INDEX `idx_order_no`(`order_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '售后订单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of aftersale_order
-- ----------------------------

-- ----------------------------
-- Table structure for alert_event
-- ----------------------------
DROP TABLE IF EXISTS `alert_event`;
CREATE TABLE `alert_event`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '事件ID',
  `event_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '事件编码（业务键）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `rule_id` bigint(20) NULL DEFAULT NULL COMMENT '规则ID',
  `rule_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规则编码（冗余）',
  `metric_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '指标类型',
  `trigger_value` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '触发值描述',
  `message` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '预警消息',
  `read_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '已读：0否 1是',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_event_code`(`event_code`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '健康预警事件' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alert_event
-- ----------------------------

-- ----------------------------
-- Table structure for alert_rule
-- ----------------------------
DROP TABLE IF EXISTS `alert_rule`;
CREATE TABLE `alert_rule`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `rule_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '规则编码（业务键）',
  `rule_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '规则名称',
  `metric_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '指标类型',
  `min_value` decimal(10, 2) NULL DEFAULT NULL COMMENT '数值下限',
  `max_value` decimal(10, 2) NULL DEFAULT NULL COMMENT '数值上限',
  `min_systolic` int(11) NULL DEFAULT NULL COMMENT '收缩压下限',
  `max_systolic` int(11) NULL DEFAULT NULL COMMENT '收缩压上限',
  `min_diastolic` int(11) NULL DEFAULT NULL COMMENT '舒张压下限',
  `max_diastolic` int(11) NULL DEFAULT NULL COMMENT '舒张压上限',
  `alert_level` tinyint(4) NOT NULL DEFAULT 1 COMMENT '预警级别：1一般 2严重',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 2停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_rule_code`(`rule_code`) USING BTREE,
  INDEX `idx_metric_type`(`metric_type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '健康预警规则' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alert_rule
-- ----------------------------
INSERT INTO `alert_rule` VALUES (1, 'AR_BP_HIGH', '血压偏高预警', 'blood_pressure', NULL, NULL, NULL, 140, NULL, 90, 2, 1, '2026-08-12 14:04:17', '2026-08-12 14:04:17');
INSERT INTO `alert_rule` VALUES (2, 'AR_BP_LOW', '血压偏低预警', 'blood_pressure', NULL, NULL, 90, NULL, 60, NULL, 1, 1, '2026-08-12 14:04:17', '2026-08-12 14:04:17');
INSERT INTO `alert_rule` VALUES (3, 'AR_BS_HIGH', '血糖偏高预警', 'blood_sugar', NULL, 7.00, NULL, NULL, NULL, NULL, 2, 1, '2026-08-12 14:04:17', '2026-08-12 14:04:17');
INSERT INTO `alert_rule` VALUES (4, 'AR_BS_LOW', '血糖偏低预警', 'blood_sugar', 3.90, NULL, NULL, NULL, NULL, NULL, 1, 1, '2026-08-12 14:04:17', '2026-08-12 14:04:17');
INSERT INTO `alert_rule` VALUES (5, 'AR_HR_HIGH', '心率偏快预警', 'heart_rate', NULL, 100.00, NULL, NULL, NULL, NULL, 1, 1, '2026-08-12 14:04:17', '2026-08-12 14:04:17');
INSERT INTO `alert_rule` VALUES (6, 'AR_HR_LOW', '心率偏慢预警', 'heart_rate', 60.00, NULL, NULL, NULL, NULL, NULL, 1, 1, '2026-08-12 14:04:17', '2026-08-12 14:04:17');
INSERT INTO `alert_rule` VALUES (7, 'AR_SLEEP_LOW', '睡眠不足预警', 'sleep', 5.00, NULL, NULL, NULL, NULL, NULL, 1, 1, '2026-08-12 14:04:17', '2026-08-12 14:04:17');

-- ----------------------------
-- Table structure for app
-- ----------------------------
DROP TABLE IF EXISTS `app`;
CREATE TABLE `app`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `android_wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci NULL DEFAULT NULL,
  `create_at` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `des` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci NULL DEFAULT NULL,
  `ios_version` varchar(255) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `ios_wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci NULL DEFAULT NULL,
  `method` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `version` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = big5 COLLATE = big5_chinese_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of app
-- ----------------------------
INSERT INTO `app` VALUES (5, 'https://www.pgyer.com/hb2v', '2020-07-20 18:35:00', '升级', NULL, '', 'false', '1.0', 'https://www.pgyer.com/hb2v');

-- ----------------------------
-- Table structure for banner
-- ----------------------------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'bannerid',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片地址',
  `state` int(2) NULL DEFAULT NULL COMMENT '状态1正常2隐藏',
  `classify` int(2) NULL DEFAULT NULL COMMENT '分类1banner图2金刚区分类',
  `url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '跳转地址 ',
  `jump_id` bigint(20) NULL DEFAULT NULL COMMENT '跳转目标业务ID',
  `jump_type` int(1) NULL DEFAULT NULL COMMENT '跳转类型：1外链 2活动 3商品 4页面',
  `quick_entry` int(1) NULL DEFAULT NULL COMMENT '是否快捷入口：0否 1是',
  `sort` int(4) NULL DEFAULT NULL COMMENT '顺序',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 75 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of banner
-- ----------------------------
INSERT INTO `banner` VALUES (19, 1, '2023-03-23 10:28:10', '邀请背景图', 'https://pw.xianmxkj.com/file/uploadPath/2023/03/23/2e72347d48986e47d3961546744a79cd.png', 1, 5, 'https://peiwan.xianmxkj.com', NULL, NULL, NULL, NULL, '邀请背景图', NULL);
INSERT INTO `banner` VALUES (62, 1, '2026-08-18 16:37:13', '健康档案', 'https://tu.mianyazuju.com/2026/08/28/fdd18238-4d77-4237-a0b8-9ec1ff8fe785.png', 1, 2, '/pages/health/record', NULL, 4, 1, 1, 'sqx-grid-health-record', '2026-10-30 13:45:19');
INSERT INTO `banner` VALUES (63, 1, '2026-08-18 16:37:13', '健康数据', 'https://tu.mianyazuju.com/2026/08/28/b6a3c1f3-42c8-4a85-a37e-f71de66cf4c8.png', 1, 2, '/pages/health/data', NULL, 4, 1, 2, 'sqx-grid-health-data', '2026-08-18 16:37:13');
INSERT INTO `banner` VALUES (64, 1, '2026-08-18 16:37:13', '在线问诊', 'https://tu.mianyazuju.com/2026/08/28/0ab8ee5d-d048-4a14-b9f4-2d50373e8310.png', 1, 2, '/pages/consultation/index', NULL, 4, 1, 3, 'sqx-grid-consultation', '2026-08-18 16:37:13');
INSERT INTO `banner` VALUES (65, 1, '2026-08-18 16:37:13', '社区活动', 'https://tu.mianyazuju.com/2026/08/28/6a833547-1167-43af-9683-6836a49e5a60.png', 1, 2, '/pages/activity/index', NULL, 4, 1, 4, 'sqx-grid-activity', '2026-08-18 16:37:13');
INSERT INTO `banner` VALUES (66, 1, '2026-08-18 16:37:13', '食堂订餐', 'https://tu.mianyazuju.com/2026/08/28/3e139bc6-76eb-4fde-a508-071656dd6f11.png', 1, 2, '/pages/canteen/index', NULL, 4, 1, 5, 'sqx-grid-canteen', '2026-08-18 16:37:13');
INSERT INTO `banner` VALUES (67, 1, '2026-08-18 16:37:13', '康养商城', 'https://tu.mianyazuju.com/2026/08/28/092222c8-9937-44e6-839b-8ad779b81d5e.png', 1, 2, '/pages/mall/index', NULL, 4, 1, 6, 'sqx-grid-mall', '2026-08-18 16:37:13');
INSERT INTO `banner` VALUES (68, 1, '2026-08-18 16:37:13', '志愿服务', 'https://tu.mianyazuju.com/2026/08/28/5cc72761-0ae6-485c-b900-43b918896911.png', 1, 2, '/pages/volunteer/index', NULL, 4, 1, 7, 'sqx-grid-volunteer', '2026-08-18 16:37:13');
INSERT INTO `banner` VALUES (69, 1, '2026-08-18 16:37:13', '就业招聘', 'https://tu.mianyazuju.com/2026/08/28/70d5974c-6bdd-4e0f-a07b-8d228bd0b4a2.png', 1, 2, '/pages/job/index', NULL, 4, 1, 8, 'sqx-grid-job', '2026-08-18 16:37:13');
INSERT INTO `banner` VALUES (70, 1, '2026-08-18 16:37:13', '社区报修', 'https://tu.mianyazuju.com/2026/08/28/a5679f38-fa0d-491d-adce-09ef46fa520f.png', 1, 2, '/pages/repair/index', NULL, 4, 1, 9, 'sqx-grid-repair', '2026-09-08 15:31:24');
INSERT INTO `banner` VALUES (71, 1, '2026-08-18 16:37:13', '邻里互助', 'https://tu.mianyazuju.com/2026/08/28/7d5f1248-c7bc-4ee3-9adf-84bc9765438a.png', 1, 2, '/pages/neighbor/index', NULL, 4, 1, 10, 'sqx-grid-neighbor', '2026-08-18 16:37:13');
INSERT INTO `banner` VALUES (74, 1, '2026-08-18 17:16:44', '智慧康养 乐享晚年', 'https://tu.mianyazuju.com/2026/08/28/eb581e85-5bc1-4a3e-9ae6-0dbd1b999ff0.png', 1, 1, '/pages/news/index', NULL, 4, 0, 1, 'sqx-hero-banner', '2026-08-18 17:16:44');

-- ----------------------------
-- Table structure for building
-- ----------------------------
DROP TABLE IF EXISTS `building`;
CREATE TABLE `building`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '楼栋ID',
  `community_id` bigint(20) NOT NULL COMMENT '所属社区ID',
  `building_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '楼栋编码（业务键）',
  `building_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '楼栋名称',
  `floor_count` int(11) NULL DEFAULT NULL COMMENT '楼层数',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1正常 2停用',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_building_code`(`building_code`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE,
  INDEX `idx_building_name`(`building_name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '楼栋' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of building
-- ----------------------------

-- ----------------------------
-- Table structure for canteen_daily_menu
-- ----------------------------
DROP TABLE IF EXISTS `canteen_daily_menu`;
CREATE TABLE `canteen_daily_menu`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '排菜ID',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `menu_date` date NOT NULL COMMENT '供应日期',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '餐次：breakfast/lunch/dinner',
  `dish_id` bigint(20) NOT NULL COMMENT '菜品ID（canteen_dish.id）',
  `sold_out` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否售罄：0否 1是',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_date_meal_dish`(`menu_date`, `meal_type`, `dish_id`) USING BTREE,
  INDEX `idx_menu_date_meal`(`menu_date`, `meal_type`) USING BTREE,
  INDEX `idx_dish_id`(`dish_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 83 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '食堂每日排菜' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of canteen_daily_menu
-- ----------------------------

-- ----------------------------
-- Table structure for canteen_dish
-- ----------------------------
DROP TABLE IF EXISTS `canteen_dish`;
CREATE TABLE `canteen_dish`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜品ID',
  `dish_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜品编码（业务键）',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜品名称',
  `subtitle` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '副标题/简介',
  `category` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'hot' COMMENT '分类：hot热菜 cold凉菜 staple主食 soup汤品',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'lunch' COMMENT '餐次：breakfast/lunch/dinner',
  `price` decimal(10, 2) NOT NULL COMMENT '售价',
  `origin_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '原价',
  `cover_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图',
  `images` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '轮播图JSON数组',
  `tags` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '营养标签JSON数组',
  `nutrition` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '营养成分JSON数组',
  `detail` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '菜品详情富文本',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '上架状态：1上架 0下架',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_dish_code`(`dish_code`) USING BTREE,
  INDEX `idx_meal_type`(`meal_type`) USING BTREE,
  INDEX `idx_category`(`category`) USING BTREE,
  INDEX `idx_name`(`name`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '食堂菜品' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of canteen_dish
-- ----------------------------

-- ----------------------------
-- Table structure for canteen_order
-- ----------------------------
DROP TABLE IF EXISTS `canteen_order`;
CREATE TABLE `canteen_order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '关联商城订单号（mall_order.order_no）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `meal_date` date NOT NULL COMMENT '用餐日期',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '餐次：breakfast/lunch/dinner',
  `fulfill_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'pickup' COMMENT '履约方式：pickup到店取餐核销 delivery送餐上门',
  `dish_summary` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜品摘要（冗余展示）',
  `voucher_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '核销码（支付成功后生成）',
  `voucher_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '核销状态：0未核销 1已核销',
  `valid_until` datetime(0) NULL DEFAULT NULL COMMENT '凭证有效期',
  `verified_time` datetime(0) NULL DEFAULT NULL COMMENT '核销时间',
  `verified_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '核销操作人',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no`) USING BTREE,
  UNIQUE INDEX `uk_voucher_code`(`voucher_code`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_meal_date`(`meal_date`) USING BTREE,
  INDEX `idx_voucher_status`(`voucher_status`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '食堂订餐扩展' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of canteen_order
-- ----------------------------

-- ----------------------------
-- Table structure for cart
-- ----------------------------
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `product_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '商品编码（冗余）',
  `sku_id` bigint(20) NULL DEFAULT NULL COMMENT 'SKU ID',
  `sku_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'SKU编码（冗余）',
  `product_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '商品名称（冗余）',
  `product_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品图片（冗余）',
  `spec_label` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规格文案（冗余）',
  `price` decimal(10, 2) NOT NULL COMMENT '单价',
  `quantity` int(11) NOT NULL DEFAULT 1 COMMENT '数量',
  `checked` tinyint(4) NOT NULL DEFAULT 1 COMMENT '是否选中：0否 1是',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_product_sku`(`user_id`, `product_id`, `sku_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '购物车' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cart
-- ----------------------------

-- ----------------------------
-- Table structure for cash_out
-- ----------------------------
DROP TABLE IF EXISTS `cash_out`;
CREATE TABLE `cash_out`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '申请提现id',
  `create_at` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请时间',
  `is_out` int(2) NULL DEFAULT NULL COMMENT '是否转账',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '提现金额',
  `out_at` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '转账时间',
  `relation_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会员编号',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `zhifubao` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付宝账号',
  `zhifubao_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付宝姓名',
  `order_number` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单编号',
  `state` int(11) NULL DEFAULT NULL COMMENT '状态 0待转账 1成功 -1退款',
  `refund` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '退款原因',
  `classify` int(11) NULL DEFAULT NULL COMMENT '提现方式 1支付宝 2微信小程序  3微信公众号',
  `wx_img` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信图片',
  `rate` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '利息',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 141 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cash_out
-- ----------------------------

-- ----------------------------
-- Table structure for chat_content
-- ----------------------------
DROP TABLE IF EXISTS `chat_content`;
CREATE TABLE `chat_content`  (
  `chat_content_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '聊天内容id',
  `chat_conversation_id` int(11) NULL DEFAULT NULL COMMENT '聊天会话id',
  `content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '内容',
  `message_type` int(11) NULL DEFAULT NULL COMMENT '类型 1文字 2图片 3语音',
  `width` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片宽度',
  `height` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片高度',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '发送用户id',
  `status` int(11) NULL DEFAULT NULL COMMENT '0未读 1已读',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送时间',
  `voice_length` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`chat_content_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1382 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_content
-- ----------------------------

-- ----------------------------
-- Table structure for chat_conversation
-- ----------------------------
DROP TABLE IF EXISTS `chat_conversation`;
CREATE TABLE `chat_conversation`  (
  `chat_conversation_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '聊天会话id',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '发送用户id',
  `focused_user_id` int(11) NULL DEFAULT NULL COMMENT '接受用户id',
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `is_send_msg` int(11) NULL DEFAULT NULL,
  `is_wx_msg` int(11) NULL DEFAULT NULL,
  PRIMARY KEY (`chat_conversation_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 610 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_conversation
-- ----------------------------

-- ----------------------------
-- Table structure for chats
-- ----------------------------
DROP TABLE IF EXISTS `chats`;
CREATE TABLE `chats`  (
  `chat_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会话id',
  `create_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `user_count` int(20) NULL DEFAULT 0 COMMENT '用户未读条数',
  `user_count2` int(20) NULL DEFAULT 0 COMMENT '好友未读条数',
  `user_head` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户头像',
  `user_head2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '好友头像',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `user_id2` bigint(20) NULL DEFAULT NULL COMMENT '好友id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `user_name2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '好友昵称',
  `store_count` int(11) NULL DEFAULT 0 COMMENT '后台未读条数',
  `store_head` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '后台头像',
  `store_id` bigint(20) NULL DEFAULT NULL COMMENT '总后台id(总后台传0',
  `store_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商户昵称',
  PRIMARY KEY (`chat_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 235 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '聊天会话' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chats
-- ----------------------------

-- ----------------------------
-- Table structure for chats_content
-- ----------------------------
DROP TABLE IF EXISTS `chats_content`;
CREATE TABLE `chats_content`  (
  `chat_content_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会话内容id',
  `chat_id` bigint(20) NULL DEFAULT NULL COMMENT '会话Id',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '聊天内容',
  `create_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `send_type` bigint(20) NULL DEFAULT NULL COMMENT '消息来源（1用户消息 2好友消息）',
  `status` int(11) NULL DEFAULT 1 COMMENT '是否已读(1未读 2已读)',
  `type` int(1) NULL DEFAULT NULL COMMENT '类型（1文字 2图片 3链接）',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `user_id2` bigint(20) NULL DEFAULT NULL COMMENT '好友id',
  `store_id` bigint(20) NULL DEFAULT NULL COMMENT '后台id（总后台传0）',
  PRIMARY KEY (`chat_content_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1351 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '聊天会话内容' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chats_content
-- ----------------------------

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`  (
  `comment_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '评论id',
  `parent_id` int(11) NULL DEFAULT 0,
  `talk_id` int(11) NULL DEFAULT NULL COMMENT '动态id',
  `by_user_id` int(11) NULL DEFAULT NULL,
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '内容id',
  `create_time` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`comment_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 179 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment
-- ----------------------------

-- ----------------------------
-- Table structure for comment_fabulous
-- ----------------------------
DROP TABLE IF EXISTS `comment_fabulous`;
CREATE TABLE `comment_fabulous`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '点赞id',
  `taking_comment_id` bigint(20) NULL DEFAULT NULL COMMENT '接单评论id',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment_fabulous
-- ----------------------------

-- ----------------------------
-- Table structure for common_info
-- ----------------------------
DROP TABLE IF EXISTS `common_info`;
CREATE TABLE `common_info`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '配置文件id',
  `create_at` varchar(255) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL COMMENT '创建时间',
  `max` varchar(255) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `min` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置文件名称',
  `type` int(11) NULL DEFAULT NULL COMMENT '类型',
  `value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '值',
  `condition_from` varchar(255) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL COMMENT '分类',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 901 CHARACTER SET = big5 COLLATE = big5_chinese_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of common_info
-- ----------------------------
INSERT INTO `common_info` VALUES (1, '2022-03-10 20:38:39', NULL, '客服二维码', 1, NULL, 'xitong');
INSERT INTO `common_info` VALUES (2, '2020-02-21 21:17:17', NULL, '公众号二维码', 2, NULL, 'xitong');
INSERT INTO `common_info` VALUES (3, '2020-02-21 21:17:17', NULL, '邀请码是否必填', 3, '是', 'kaiguan');
INSERT INTO `common_info` VALUES (6, '2020-07-09 17:59:45', NULL, '微信公众号APPID	', 5, NULL, 'weixin');
INSERT INTO `common_info` VALUES (7, '2021-03-15 21:16:30', NULL, '短信签名', 6, '省钱兄', 'duanxin');
INSERT INTO `common_info` VALUES (16, '2020-02-25 20:43:38', NULL, '微信公众号秘钥	', 21, NULL, 'weixin');
INSERT INTO `common_info` VALUES (17, '2020-02-25 20:43:59', NULL, '公众号Token', 16, NULL, 'weixin');
INSERT INTO `common_info` VALUES (18, '2020-02-25 20:44:15', NULL, '公众号EncodingAESKey	', 17, NULL, 'weixin');
INSERT INTO `common_info` VALUES (20, '2022-03-09 15:50:09', NULL, '后台管理平台域名配置	', 20, NULL, 'xitong');
INSERT INTO `common_info` VALUES (21, '2022-03-09 15:50:04', NULL, 'h5服务域名配置	', 19, NULL, 'xitong');
INSERT INTO `common_info` VALUES (22, '2020-07-27 15:17', NULL, '短信服务商（1 腾讯云  2阿里云  3短信宝）', 79, '3', 'duanxin');
INSERT INTO `common_info` VALUES (23, '2022-03-20 15:08:22', NULL, '后台服务名称	', 12, '省钱兄', 'xitong');
INSERT INTO `common_info` VALUES (27, '2020-03-09 20:46:10', NULL, '通用APP下载地址	', 25, NULL, 'xitong');
INSERT INTO `common_info` VALUES (33, '2021-03-15 21:19:27', NULL, '腾讯云短信clientId	', 31, NULL, 'duanxin');
INSERT INTO `common_info` VALUES (34, '2020-03-28 00:47', NULL, '腾讯云短信clientSecret	', 32, NULL, 'duanxin');
INSERT INTO `common_info` VALUES (44, '2022-03-10 20:38:21', NULL, '客服微信号', 44, NULL, 'xitong');
INSERT INTO `common_info` VALUES (47, '2022-01-22 20:52:42', NULL, '微信小程序APPID', 45, NULL, 'weixin');
INSERT INTO `common_info` VALUES (48, '2022-01-22 20:52:48', NULL, '微信小程序秘钥', 46, NULL, 'weixin');
INSERT INTO `common_info` VALUES (51, '2020-03-29 00:21', NULL, '分享安卓下载地址', 49, NULL, 'xitong');
INSERT INTO `common_info` VALUES (52, '2020-03-29 00:21', NULL, '分享苹果下载地址', 50, NULL, 'xitong');
INSERT INTO `common_info` VALUES (58, '2020-03-29 00:21', NULL, '开启微信登录', 53, '是', 'xitong');
INSERT INTO `common_info` VALUES (69, '2020-06-04 16:34', NULL, 'APP消息推送PushAppKey', 60, NULL, 'push');
INSERT INTO `common_info` VALUES (70, '2020-06-04 16:34', NULL, 'APP消息推送PushAppId', 61, NULL, 'push');
INSERT INTO `common_info` VALUES (71, '2020-06-04 16:34', NULL, 'APP消息推送PushMasterSecret', 62, NULL, 'push');
INSERT INTO `common_info` VALUES (72, '2020-06-04 16:34', NULL, '企业支付宝APPID', 63, NULL, 'zhifubao');
INSERT INTO `common_info` VALUES (73, '2020-06-04 16:34', NULL, '企业支付宝公钥', 64, NULL, 'zhifubaos');
INSERT INTO `common_info` VALUES (74, '2020-06-04 16:34', NULL, '企业支付宝商户秘钥', 65, NULL, 'zhifubao');
INSERT INTO `common_info` VALUES (77, '2021-03-15 21:22:30', NULL, '文件上传阿里云Endpoint', 68, NULL, 'oss');
INSERT INTO `common_info` VALUES (78, '2021-03-15 21:22:38', NULL, '文件上传阿里云账号accessKeyId', 69, NULL, 'oss');
INSERT INTO `common_info` VALUES (79, '2021-03-15 21:22:46', NULL, '文件上传阿里云账号accessKeySecret', 70, NULL, 'oss');
INSERT INTO `common_info` VALUES (80, '2021-03-15 21:22:53', NULL, '文件上传阿里云Bucket名称', 71, NULL, 'oss');
INSERT INTO `common_info` VALUES (81, '2021-03-15 21:23:00', NULL, '文件上传阿里云Bucket域名', 72, NULL, 'oss');
INSERT INTO `common_info` VALUES (83, '2020-07-27 15:17', NULL, '微信APPappId', 74, NULL, 'weixin');
INSERT INTO `common_info` VALUES (84, '2020-07-27 15:17', NULL, '微信商户key', 75, NULL, 'weixins');
INSERT INTO `common_info` VALUES (85, '2020-07-27 15:17', NULL, '微信商户号mchId', 76, NULL, 'weixin');
INSERT INTO `common_info` VALUES (96, '2020-07-27 15:17', NULL, '阿里云登陆或注册模板code（开启阿里云短信必须配置）', 80, NULL, 'duanxin');
INSERT INTO `common_info` VALUES (97, '2020-07-27 15:17', NULL, '阿里云找回密码模板code（开启阿里云短信必须配置）', 81, NULL, 'duanxin');
INSERT INTO `common_info` VALUES (98, '2020-07-27 15:17', NULL, '阿里云绑定手机号模板code（开启阿里云短信必须配置）', 82, NULL, 'duanxin');
INSERT INTO `common_info` VALUES (99, '2020-07-27 15:17', NULL, '阿里云短信accessKeyId', 83, NULL, 'duanxin');
INSERT INTO `common_info` VALUES (100, '2020-07-27 15:17', NULL, '阿里云短信accessSecret', 84, NULL, 'duanxin');
INSERT INTO `common_info` VALUES (101, '2022-07-06 20:53:43', NULL, '官方邀请码', 88, '343737', 'xitong');
INSERT INTO `common_info` VALUES (102, '2022-04-21 19:40:07', NULL, '转账方式 1支付宝证书  2支付宝秘钥 3手动', 98, '3', 'zhifubao');
INSERT INTO `common_info` VALUES (108, '2021-12-22 18:17:12', NULL, '公众号是否自动登录', 108, '否', 'weixin');
INSERT INTO `common_info` VALUES (118, '2020-07-27 15:17', NULL, '邀请赚钱推广内容', 101, '我正在省钱兄电竞报名参与游戏竞技比赛，比赛胜利可以获得赏金奖励哦。报名参与和平精英比赛，游戏中击杀一人就能赚到对应奖励哦。快来和我一起参赛吧！\n?链接进入下载省钱兄电竞APP！填写邀请码：', 'xitongs');
INSERT INTO `common_info` VALUES (120, '2020-07-27 15:17', NULL, '邀请赚钱微信分享内容', 103, '全民竞技，人人可参与的赛事平台！让电竞更简单', 'xitongs');
INSERT INTO `common_info` VALUES (130, '2020-11-04 10:31:40', NULL, '提现最低额度', 112, '10', 'fuwufei');
INSERT INTO `common_info` VALUES (134, '2022-08-11 15:23:51', NULL, '海报邀请语', 116, '快来和我一起赚零花钱吧！', 'xitong');
INSERT INTO `common_info` VALUES (140, '2020-07-27 15:17', NULL, '腾讯地图key', 128, NULL, 'xitong');
INSERT INTO `common_info` VALUES (154, '2020-11-04 10:31:40', NULL, '是否开启APP微信分享', 136, '否', 'weixins');
INSERT INTO `common_info` VALUES (159, '2021-11-02 14:53:27', NULL, 'H5推广是否分享APP下载页面', 141, '否', 'xitongs');
INSERT INTO `common_info` VALUES (170, '2022-06-21 15:28:59', NULL, '提现手续费（用户提现时候的手续费，可以作为平台服务费使用，设置0.3就是百分之30，举例提现100服务费30，到账70）', 152, '0.1', 'fuwufei');
INSERT INTO `common_info` VALUES (171, '2021-09-06 16:19:51', NULL, '最高提现金额', 153, '1000', 'fuwufei');
INSERT INTO `common_info` VALUES (172, '2022-06-21 15:29:05', NULL, '提现金币比例', 154, '1', 'fuwufei');
INSERT INTO `common_info` VALUES (173, '2022-01-25 14:33:48', NULL, '平台费率（0.3表示百分之30举例比如陪玩发布100用户看到价格上浮30价格就是130）', 155, '0', 'xitongs');
INSERT INTO `common_info` VALUES (174, '2022-08-19 13:25:59', NULL, '用户会员折扣费率（0.9表示百分之90）', 156, '1', 'fuwufei');
INSERT INTO `common_info` VALUES (182, '2022-03-20 15:06:28', NULL, '短信宝用户名', 164, NULL, 'duanxin');
INSERT INTO `common_info` VALUES (183, '2022-10-08 15:18:59', NULL, '短信宝密码', 165, NULL, 'duanxin');
INSERT INTO `common_info` VALUES (200, '2021-07-19 11:32:12', NULL, '帮助中心', 175, '<p>本应用尊重并保护所有使用服务用户的个人隐私权。为了给您提供更准确、更有个性化的服务，本应用会按照本隐私权政策的规定使用和披露您的个人信息。但本应用将以高度的勤勉、审慎义务对待这些信息。除本隐私权政策另有规定外，在未征得您事先许可的情况下，本应用不会将这些信息对外披露或向第三方提供。本应用会不时更新本隐私权政策。 您在同意本应用服务使用协议之时，即视为您已经同意本隐私权政策全部内容。本隐私权政策属于本应用服务使用协议不可分割的一部分。</p><p>1. 适用范围</p><p>(a) 在您注册本应用帐号时，您根据本应用要求提供的个人注册信息；</p><p>(b) 在您使用本应用网络服务，或访问本应用平台网页时，本应用自动接收并记录的您的浏览器和计算机上的信息，包括但不限于您的IP地址、浏览器的类型、使用的语言、访问日期和时间、软硬件特征信息及您需求的网页记录等数据；</p><p>(c) 本应用通过合法途径从商业伙伴处取得的用户个人数据。</p><p>您了解并同意，以下信息不适用本隐私权政策：</p><p>(a) 您在使用本应用平台提供的搜索服务时输入的关键字信息；</p><p>(b) 本应用收集到的您在本应用发布的有关信息数据，包括但不限于参与活动、成交信息及评价详情；</p><p>(c) 违反法律规定或违反本应用规则行为及本应用已对您采取的措施。</p><p>2. 信息使用</p><p>(a)本应用不会向任何无关第三方提供、出售、出租、分享或交易您的个人信息，除非事先得到您的许可，或该第三方和本应用（含本应用关联公司）单独或共同为您提供服务，且在该服务结束后，其将被禁止访问包括其以前能够访问的所有这些资料。</p><p>(b) 本应用亦不允许任何第三方以任何手段收集、编辑、出售或者无偿传播您的个人信息。任何本应用平台用户如从事上述活动，一经发现，本应用有权立即终止与该用户的服务协议。</p><p>(c) 为服务用户的目的，本应用可能通过使用您的个人信息，向您提供您感兴趣的信息，包括但不限于向您发出产品和服务信息，或者与本应用合作伙伴共享信息以便他们向您发送有关其产品和服务的信息（后者需要您的事先同意）。</p><p>3. 信息披露</p><p>在如下情况下，本应用将依据您的个人意愿或法律的规定全部或部分的披露您的个人信息：</p><p>(a) 经您事先同意，向第三方披露；</p><p>(b)为提供您所要求的产品和服务，而必须和第三方分享您的个人信息；</p><p>(c) 根据法律的有关规定，或者行政或司法机构的要求，向第三方或者行政、司法机构披露；</p><p>(d) 如您出现违反中国有关法律、法规或者本应用服务协议或相关规则的情况，需要向第三方披露；</p><p>(e) 如您是适格的知识产权投诉人并已提起投诉，应被投诉人要求，向被投诉人披露，以便双方处理可能的权利纠纷；</p><p>(f) 在本应用平台上创建的某一交易中，如交易任何一方履行或部分履行了交易义务并提出信息披露请求的，本应用有权决定向该用户提供其交易对方的联络方式等必要信息，以促成交易的完成或纠纷的解决。</p><p>(g) 其它本应用根据法律、法规或者网站政策认为合适的披露。</p><p>4. 信息存储和交换</p><p>本应用收集的有关您的信息和资料将保存在本应用及（或）其关联公司的服务器上，这些信息和资料可能传送至您所在国家、地区或本应用收集信息和资料所在地的境外并在境外被访问、存储和展示。</p><p>5. Cookie的使用</p><p>(a) 在您未拒绝接受cookies的情况下，本应用会在您的计算机上设定或取用cookies ，以便您能登录或使用依赖于cookies的本应用平台服务或功能。本应用使用cookies可为您提供更加周到的个性化服务，包括推广服务。</p><p>(b) 您有权选择接受或拒绝接受cookies。您可以通过修改浏览器设置的方式拒绝接受cookies。但如果您选择拒绝接受cookies，则您可能无法登录或使用依赖于cookies的本应用网络服务或功能。</p><p>(c) 通过本应用所设cookies所取得的有关信息，将适用本政策。</p><p>6. 信息安全</p><p>(a) 本应用帐号均有安全保护功能，请妥善保管您的用户名及密码信息。本应用将通过对用户密码进行加密等安全措施确保您的信息不丢失，不被滥用和变造。尽管有前述安全措施，但同时也请您注意在信息网络上不存在“完善的安全措施”。</p><p>(b) 在使用本应用网络服务进行网上交易时，您不可避免的要向交易对方或潜在的交易对方披露自己的个人信息，如联络方式或者邮政地址。请您妥善保护自己的个人信息，仅在必要的情形下向他人提供。如您发现自己的个人信息泄密，尤其是本应用用户名及密码发生泄露，请您立即联络本应用客服，以便本应用采取相应措施。</p><p>7.本隐私政策的更改</p><p>(a)如果决定更改隐私政策，我们会在本政策中、本公司网站中以及我们认为适当的位置发布这些更改，以便您了解我们如何收集、使用您的个人信息，哪些人可以访问这些信息，以及在什么情况下我们会透露这些信息。</p><p>(b)本公司保留随时修改本政策的权利，因此请经常查看。如对本政策作出重大更改，本公司会通过网站通知的形式告知。</p>', 'xieyi');
INSERT INTO `common_info` VALUES (201, '2022-04-18 14:05:03', NULL, '隐私政策', 176, '<p>个人信息保护政策</p><p>最近更新发布日期：2022年03月03日</p><p>版本生效日期：2022年03月03日</p><p>&nbsp;</p><p>温馨提示</p><p>省钱兄深知个人信息对您的重要性，并会尽全力保护您的个人信息安全可靠。我们致力于维持您对我们的信任，恪守以下原则，保护您的个人信息：权责一致原则、目的明确原则、选择同意原则、最小必要原则、确保安全原则、主体参与原则、公开透明原则等。同时，省钱兄承诺，我们将按业界成熟的安全标准，采取相应的安全保护措施来保护您的个人信息。</p><p>本政策由西安省钱兄网络科技有限公司及其关联公司提供，仅适用于我方平台提供的所有产品和服务（以下简称“我们的产品/或服务”）。西安省钱兄网络科技有限公司，是一家提供购物返利、促销信息、活动导购、广告等技术运营服务支持的互联网公司。您访问我方平台，使用我方平台提供的服务，及未设独立隐私权政策的我方平台网站、服务器、及/或登陆相关客户端，均适用本个人信息保护政策。如我们及关联公司（范围详见定义部分）的产品或服务中使用了省钱兄提供的产品或服务但未设个人信息保护政策的，则本政策同样适用于该部分产品或服务。我们及关联公司就其向您提供的产品或服务单独设立有个人信息保护政策的，则相应产品或服务适用相应个人信息保护政策。</p><p>在使用省钱兄各项产品或服务前，请您务必仔细阅读并透彻理解本政策，特别是以粗体/粗体下划线标识的条款，您应重点阅读，一旦您使用或继续使用我们的产品/服务，即意味着您同意本政策（含更新版本）内容，并且同意我们按照本政策收集、使用、保存和共享您的相关信息。</p><p>我们会遵循隐私政策收集、使用您的信息，但不会仅因您同意本隐私政策而采用强制捆绑的方式一揽子收集个人信息。当您使用或开启相关功能或使用服务时，为实现功能、服务所必需，我们会收集、使用相关信息。除非是为实现基本业务功能或根据法律法规要求所必需的必要信息，您均可以拒绝提供且不影响其他功能或服务。我们将在隐私政策中逐项说明哪些是必要信息。精确地理位置、摄像头、麦克风、相册权限，均不会默认开启，只有经过您的明示授权才会在为实现特定功能或服务时使用，您也可以撤回授权。特别需要指出的是，即使经过您的授权，我们获得了这些敏感权限，也不会在相关功能或服务不需要时而收集您的信息。</p><p>如果您未登录帐号，我们会通过设备对应的标识符信息来保障信息推送的基本功能。如果您登录了帐号，我们会根据帐号信息实现信息推送。</p><p>如对本政策内容有任何疑问、意见或建议，您可随时通过省钱兄APP/官网的在线客服系统与我们联系。</p><p>&nbsp;</p><p>第一部分&nbsp;定义</p><p>除您与省钱兄另有约定外，本协议及其补充协议和隐私政策当中的下列名词均采用如下解释：</p><p><strong>（1）本平台：</strong>指省钱兄享有全部著作权的、提供给您及其他用户登录和使用的省钱兄网站及APP客户端。</p><p><strong>（2）平台运营方：</strong>指省钱兄平台的网络及技术服务提供者。关于本政策相关事宜，您可以通过本协议第九条提供的方式与我们联系。<strong>省钱兄运营方可能根据平台业务调整而发生增加、变更，该等增加、变更不会影响您于本协议项下的权益。</strong></p><p><strong>（3）个人信息：</strong>指以电子或者其他方式记录的能够单独或者与其他信息结合识别特定自然人身份或者反映特定自然人活动情况的各种信息。</p><p><strong>（4）个人敏感信息：</strong>指包括身份证件号码、个人生物识别信息、银行账号、财产信息、行踪轨迹、交易信息、14岁以下（含）儿童信息这些个人信息（我们将在本隐私权政策中对具体个人敏感信息以粗体进行显著标识）。</p><p><strong>（5）个人信息删除：</strong>指在实现日常业务功能所涉及的系统中去除个人信息的行为，使其保持不可被检索、访问的状态。</p><p><strong>（6）儿童：</strong>指不满十四周岁的未成年人。</p><p>&nbsp;</p><p>&nbsp;</p><p>第二部分&nbsp;个人信息保护政策</p><p>本政策将帮助您了解以下内容：</p><p>1、我们如何收集和使用您的个人信息</p><p>2、我们如何使用 Cookie 和同类技术</p><p>3、我们如何共享、转让、公开披露您的个人信息</p><p>4、我们如何保护和保存您的个人信息</p><p>5、您的权利</p><p>6、未成年人信息的保护</p><p>7、您的个人信息如何在全球范围转移</p><p>8、关于本政策的更新</p><p>9、如何联系我们</p><p>附录：第三方合作SDK服务列表及其隐私政策链接明细表</p><p><strong>&nbsp;</strong></p><p>一、我们如何收集和使用您的个人信息</p><p><u>个人信息</u>是指以电子或者其他方式记录的能够单独或者与其他信息结合识别特定自然人身份或者反映特定自然人活动情况的各种信息。本个人信息保护政策中涉及的<u>个人信息</u>包括：<strong>基本信息（包括个人姓名、生日、性别、住址、个人电话号码、电子邮箱）；网络身份标识信息（包括系统账号、IP地址、邮箱地址及与前述有关的密码、口令、口令保护答案）；个人财产信息（交易和消费记录以及余额、支付宝账户信息）；个人上网记录（包括网站浏览记录、软件使用记录、点击记录）；个人常用设备信息（包括硬件型号、设备MAC地址、操作系统类型）、软件列表唯一设备识别码（不限于MEID/IMEI/android ID/IDFA/GUID、UUID、OAID、SIM卡IMSI信息在内的描述个人常用设备基本情况的信息；个人位置信息（包括行程信息、精准定位信息、经纬度）；</strong></p><p>个人敏感信息是指一旦泄露、非法提供或滥用可能危害人身和财产安全，极易导致个人名誉、身心健康受到损害或歧视性待遇等的个人信息，本个人信息保护政策中涉及的个人敏感信息包括：<strong>您的财产信息（包括交易记录及账户余额、支付宝账户信息）；网络身份识别信息（包括账户名、账户昵称、邮箱地址及与前述有关的密码和密码保护问题和答案）；其他信息（包括个人电话号码、手机号码、网页浏览记录、精准定位信息）。</strong></p><p>以上个人信息和个人敏感信息包含的内容出自于GB/T35273《个人信息安全规范》，分别与附录A附录A（资料性附录）-个人信息示例-表A.1 个人信息举例中的内容和附录B（资料性附录）-个人敏感信息判定-表B.1 个人敏感信息举例一致。</p><p>在您使用省钱兄产品或服务时，省钱兄可能自动接收并记录您的网站或应用程序上的服务器数值，包括但不限于省钱兄产品或服务的操作状态、网络环境、异常日志和其他一些明确且客观反映在省钱兄产品或服务服务器端的基本记录信息。您理解并同意，前述基本信息以及其他无法通过其单独或者与其他信息结合识别您的个人身份或活动情况的信息不属于您的个人信息。</p><p>我们仅会出于本政策所述的以下目的，收集和使用您的个人信息：</p><p><strong>（一）您须授权我们收集和使用您个人信息的情形</strong></p><p>我们的产品与/或服务包括一些核心功能，这些功能包含了实现网上购物所必须的功能、改进我们的产品与/或服务所必须的功能及保障交易安全所必须的功能<strong>。我们可能会收集、保存和使用下列与您有关的信息才能实现上述这些功能。如果您不提供相关信息，您将无法享受我们提供的产品与/或服务。这些功能包括：</strong></p><p>1、&nbsp;<strong>实现网上购物所必须的功能</strong></p><p><strong>（1）业务功能一：用户注册</strong></p><p>为完成创建账号，您需提供以下信息：您的<strong>姓名、手机号码、创建的用户名和密码</strong>。当您注册时向我们提供注册所用的<strong>手机号码</strong>（用于接收验证码），我们将通过发送短信验证码来验证您的身份是否有效。您的手机号码尾号四位为您的默认昵称，您可以修改补充您的昵称以及绑定您的<strong>支付宝账号/银行账户</strong>（用于账户提现）相关信息，这些信息均属于您的“账户信息”。您可以修改补充您的<strong>昵称、性别、生日、头像</strong>，这些信息均属于您的“账户信息”。当您使用第三方账号（微信账号、Apple账号）登录时，如果您决定绑定该第三方平台的账号，使用第三方账户登录，您将授权省钱兄读取您在第三方帐号注册的公开信息，包括<strong>用户名、手机号、头像、昵称、地区、性别</strong>（具体以第三方登录服务提供的信息为准）以及<strong>身份验证信息</strong>。绑定第三方帐号可以帮助您在遇到账号丢失、忘记密码问题时更便捷的找回账号和密码。我们收集上述信息是用于为您提供账号登录服务以及保障您的账户安全，防范安全风险。如果您拒绝授权上述信息，您将无法使用第三方平台的账号登录省钱兄平台，但不影响我们为您提供的其他产品和正常使用其他服务。</p><p>为了更好地向您提供导购服务以及个性化需求的信息展示，我们可在采取一定技术处理手段后对您包括但不限于第三方账号中的昵称、头像、优惠权益、粉丝昵称和数量信息（以下称“该等信息”）进行使用，并可向您本人或其他用户或好友展示该等信息。我们可能会视省钱兄产品具体情况为您提供相关权限，以便您可以对是否展示前述相关信息进行相应设置。</p><p>您补充的账户信息将有助于我们为您提供个性化的商品推荐和更优的购物体验，但如果您不提供这些补充信息，不会影响您网上购物的基本功能。另外我们会根据您的会员账户使用情况及平台设置的会员等级计算规则确定您当前的会员等级，并为您提供相应会员等级所对应的基本权益。</p><p>在注册过程中，如果您提供以下额外信息，将有助于我们给您提供更好的服务和体验：<strong>性别、出生日期、微信号、微信二维码、头像</strong>。但如果您不提供这些信息，将不会影响本服务的基本功能。</p><p><strong>（2）业务功能二：商品/服务信息展示和搜索</strong></p><p>为了让您快速地找到您所需要的商品或服务，我们可能会收集您使用我们的产品与/或服务的设备信息（包括<strong>设备名称、设备型号、设备识别码（android_id、oaid、imei、mac地址；其中imei、mac地址仅用于安全及风控管理）、操作系统和应用程序版本、语言设置、分辨率、服务提供商网络ID（PLMN））、浏览器类型</strong>来为您提供商品优惠券信息展示的最优方式。</p><p>您也可以通过搜索（包括但不限于关键词、标题及口令）来精准地找到您所需要的商品或服务。我们会保留您的搜索内容以方便您重复输入或为您展示与您搜索内容相关联的商品，搜索的内容将会存储在我们的服务器中，因为存储是实现服务所必需的，在读取分享口令时您的剪切板功能将会被调用。<strong>请您注意，您的搜索关键词信息无法单独识别您的身份，不属于您的个人信息，我们有权以任何的目的对其进行使用；只有当您的搜索关键词信息与您的其他信息相互结合使用并可以识别您的身份时，则在结合使用期间，我们会将您的搜索关键词信息作为您的个人信息，与您的搜索历史记录一同按照本个人信息保护政策对其进行处理与保护。</strong></p><p><strong>为向您提供更便捷、更符合您个性化需求的信息展示、搜索及推送服务，让您有更好的用户体验，我们会根据您的设备信息（设备标识符（IMEI、IDFA、Android ID、IMSI、MAC、OAID的相关信息）、应用信息（应用崩溃信息、通知开关状态、应用软件列表相关信息）、设备参数及系统信息（设备类型、设备型号、操作系统及硬件相关信息）、网络信息：IP地址，WiFi信息，基站信息相关信息）</strong>和服务日志信息，提取您的偏好特征，并基于特征标签产出间接人群画像，用于展示、推送信息和可能的商业广告。例如在省钱兄APP客户端可能设有专门的模块“猜你喜欢”“搜索发现”等功能。我们努力保障您的浏览体验。如果您不想接受我们给您发送的商业广告，您可通过短信提示回复退订或我们提供的其他方式进行<strong>退订或关闭（我的—设置—个性化商品推荐）</strong>；在您使用我们提供的站内搜索服务时，我们也同时提供了不针对您个人特征的通用排序选项，若您想关闭该定制化服务，您可以通过人工客服的方式与我们联系。</p><p>&nbsp;此外，我们也会为了不断改进和优化上述的功能来使用您的上述信息。</p><p><strong>（3）业务功能三：为您提供收藏、关注与分享功能</strong></p><p>&nbsp;&nbsp;&nbsp;&nbsp;在您浏览我们网站或客户端的过程中，您可以选择对感兴趣的商品及/或服务进行收藏、通过我们提供的功能组件向其他第三方分享信息。在您使用上述功能的过程中，我们会收集包括您的收藏及获取优惠券信息的记录、分享历史在内的服务日志信息用于实现上述功能及其他我们明确告知的目的。</p><p><strong>（4）业务功能四：客服与售后功能</strong></p><p>当您与我们联系或提出售中售后、争议纠纷处理申请时，为了保障您的账户及系统安全，<strong>我们需要您提供必要的个人信息以核验您的会员身份。此时</strong>我们的电话客服和售后功能可能会使用您的账号信息和订单信息。</p><p><strong>为便于与您联系、尽快帮助您解决问题或记录相关问题的处理方案及结果，我们可能会保存您与我们的通信/通话记录及相关内容（包括账号信息、订单信息、您为了证明相关事实提供的其他信息，或您留下的联系方式信息），如果您针对具体订单进行咨询、投诉或提供建议的，我们会使用您的账号信息和订单信息。</strong></p><p>（5）<strong>业务功能五：交易订单及服务</strong></p><p><strong>为了便于您了解查询部分订单信息并对部分订单信息进行管理，我们会收集您在使用我们服务过程中产品的部分订单信息（包括：订单来源（平台）、订单创建时间、订单金额、所购买的商品及/或服务信息、具体订单号、返利情况、订单状态）用于您对订单进行查询、共享、向您提供客服与售后服务及其他我们明确告知的目的。</strong></p><p>2、&nbsp;<strong>开启内部审计、数据分析和研究</strong></p><p><strong>我们可能会收集您的订单信息、浏览信息、您的兴趣爱好进行数据分析，用来将您感兴趣的商品或服务信息展示给您；为您提供个性化服务或内容；或在您搜索时向您展示您可能希望找到的商品。例如在省钱兄APP客户端可能设有专门的模块“猜你喜欢”等功能。如果您不希望接受个性化内容的影响，您可以在商品展示页选择按照分类进行浏览和查找商品服务；我们还可能会在app中向您提供了不针对个人喜好、个性化的商品和服务。</strong></p><p>3、&nbsp;<strong>安全管理</strong></p><p>为保障您使用我们的产品与/或服务时系统的安全性，更准确地预防钓鱼网站欺诈和保护账户安全，我们可能会通过了解<strong>您的浏览信息、订单信息、您常用的软件信息、设备信息（基站定位、sim卡、GPS地址、传感器、WiFi、蓝牙信息、设备硬件序列号）、您常用的软件信息、设备MAC地址、操作系统类型、软件列表唯一设备识别码（包括MEID/IMEI/android ID/IDFA/GUID、SIM卡IMSI信息）</strong>手段来判断您的账号风险，并可能会记录一些我们认为有风险的链接（“URL”））；我们也会收集您的设备信息（包括设备型号、操作系统版本、设备设置、MAC地址及IMEI、IDFA、OAID等设备标识符、设备环境、移动应用列表软硬件特征信息）对于省钱兄使用问题进行分析、统计流量并排查可能存在的风险、在您选择向我们发送异常信息时予以排查。如您不同意我们记录前述信息，可能无法完成风控验证。</p><p>4、&nbsp;<strong>日志信息</strong></p><p><strong>当您使用省钱兄的搜索和信息展示服务时，我们的服务器会自动记录您的日志信息，包括您输入的搜索关键词信息和点击链接以及您的IP地址、设备信息（IMEI/MAC/Android ID/IDFA/OpenUDID/GUID/IP地址/SIM 卡 IMSI 信息）、浏览器的类型和使用的语言、操作系统版本、网络运营商的信息、访问服务时间和收藏记录。</strong></p><p><strong>当您使用的客户端软件频繁向我们进行报错或显示错误日志信息时，为了检查软件错误，给您提供更好的服务，我们会在您的设备上记录、收集您的配置信息、异常数据等用于诊断并完善产品及服务的文件。</strong></p><p><strong>&nbsp;</strong></p><p><strong>（二）您可选择是否授权我们收集和使用您的个人信息的情形</strong></p><p>1、为使您购物更便捷或更有乐趣，从而提升您在省钱兄的购物体验，我们的以下附加功能中可能会收集和使用您的个人信息。<strong>如果您不提供这些个人信息，您依然可以进行网上购物，但您可能无法使用这些可以为您所带来购物乐趣的附加功能或在购买某些商品时需要重复填写一些信息。</strong>这些附加功能包括：</p><p><strong>（1）关于位置信息：</strong>经您授权，我们会收集您的<strong>位置信息</strong>（我们仅收集您当时所处的地理位置，但不会将您各时段的位置信息进行结合以判断您的行踪轨迹，也不会保存您的轨迹）来判断您所处的地点。地理位置信息属于敏感信息，拒绝提供该信息会影响您在第三方平台享受的部分服务（首页-热门-省钱外卖、首页-生活-携程/飞猪、首页-生活-加油优惠需要您提供具体位置信息来进行定位、导航服务），但不影响您正常使用省钱兄产品的其他功能，您也可以随时取消您的地理位置信息授权。</p><p><strong>（2）基于相机/摄像头的附加功能：</strong>您可以在开启相机/摄像头权限后使用该功能进行拍摄照片或视频用于商品的照片或视频素材下载、分享或设置账户头像及图搜功能。您还可以通过上传带有您账户信息的照片来实现客服对您的身份核验（我的-联系我们-专属客服）。</p><p><strong>（3）基于客服功能的附加功能：</strong>在您使用客服功能时，我们可能还会需要收集您的如下个人敏感信息：<strong>联系方式（您与我们联系时使用的电话号码/电子邮箱或您向我们主动提供的其他联系方式）、您与我们的沟通信息（包括文字/图片/音视频）、与您需求相关联的其他必要信息</strong>。在此过程中您需开启麦克风权限<strong>（仅限IOS申请权限）</strong>。我们收集这些信息是为了调查事实与帮助您解决问题，如您拒绝提供可能导致您无法使用我们的客服用户响应机制。</p><p>当您与我们的人工客服互动时，如使用到上传视频功能则需要您开启麦克风权限（我的-联系我们-专属客服-人工客服）。请您知晓，<strong>即使您已同意开启麦克风权限，我们也仅会在您主动点击客户端内麦克风图标时通过麦克风获取语音信息。</strong></p><p><strong>（4）基于日历的附加服务：</strong>在您开启我们可读取/写入您日历的权限后，我们将收集您的日历信息用于向您提供爆品推荐（首页-爆品推荐）、外卖点餐（首页-省钱外卖icon）这些服务的提醒。请您注意，我们仅会在以上情况下读取您购物相关的日历信息。</p><p><strong>（5）基于本地存储的附加功能：</strong>为了提供更好的服务，我们在系统运行时需要记录相关信息到您手机的外部存储器中，需要您开启可读取/写入您存储的权限。您也可以在系统设置中关闭此权限。</p><p><strong>（6）基于电话状态的附加服务</strong>：为保障您的账号与使用安全，您需要授权我们读取本机识别码。</p><p><strong>（7）基于快速识别商品搜索的附加功能（仅限安卓申请权限）</strong>。在您开启悬浮窗权限后，您可通过首页搜索栏处的相机图标拍摄商品照片在本APP内进行对应/相似商品的优惠信息搜索，或跳转第三方平台进行商品搜索。</p><p>2、上述附加功能可能需要您在您的设备中向我们开启您的<strong>地理位置（位置信息）、相册（图片库）、相机/摄像头、麦克风、日历、存储、悬浮窗的访问权限，</strong>以实现这些功能所涉及的信息的收集和使用。并可以决定将这些权限随时的开启或关闭。</p><p>3、系统权限的调用</p><p>省钱兄平台在提供服务过程中，<strong><u>会调用您的一些设备权限，您可以在您的设备设置或我们客户端“我-设置-隐私—系统权限”中逐项选择关闭部分或全部权限，从而拒绝省钱兄收集与使用相应的个人信息</u></strong>。在不同设备中，权限显示方式及关闭方式有所不同，请您参照设备或系统开发系统说明与指引。<strong><u>您的设备系统可能会在必要信息授权的同时开放其他权限，省钱兄自身无法通过手动或自动设置关闭授权。以下是省钱兄调用权限对应的业务功能、调用权限的目的以及调用权限前向您询问的情况：</u></strong></p><p>设备权限</p><p>业务功能</p><p>调用目的</p><p>可否手动关闭</p><p>定位</p><p>外卖、第三方平台携程、飞猪、淘油宝、团油</p><p>定基于（精准）位置信息的个性化推荐功能</p><p>可以</p><p>存储</p><p>数据存储</p><p>读取、修改或删除SD 卡的内容</p><p>可以</p><p>相机/摄像头</p><p>头像</p><p>实现拍照上传、反馈情况功能</p><p>可以</p><p>麦克风（仅IOS）</p><p>在线客服</p><p>使用客服功能的视频功能，进行音频录制、视频拍摄</p><p>可以</p><p>电话状态</p><p>问题诊断</p><p>获取电话、设备信息</p><p>可以</p><p>相册（图片库）</p><p>在线客服</p><p>上传/下载保存头像、照片、视频</p><p>可以</p><p>通知</p><p>全部功能</p><p>接收平台推送内容</p><p>可以</p><p>日历</p><p>外卖</p><p>读写日历事件，实现日历功能，实现预告提醒</p><p>可以</p><p>悬浮窗</p><p>搜索框图搜页面</p><p>通过照片进行商品识别，已实现加速购物搜索</p><p>可以</p><p>&nbsp;</p><p><strong>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;请您注意：您开启这些权限即代表您授权我们可以收集和使用这些个人信息来实现上述的功能，您关闭权限即代表您取消了这些授权，则我们将不再继续收集和使用您的这些个人信息，也无法为您提供上述与这些权限所对应的功能。您关闭权限的决定不会影响此前基于您的授权所进行的个人信息的处理。</strong></p><p><strong>（三）您充分知晓，以下情形中，我们收集、使用个人信息无需征得您的授权同意：</strong></p><p><strong>1、与国家安全、国防安全有关的；</strong></p><p><strong>2、与公共安全、公共卫生、重大公共利益有关的；</strong></p><p><strong>3、与犯罪侦查、起诉、审判和判决执行等有关的；</strong></p><p><strong>4、出于维护个人信息主体或其他个人的生命、财产等重大合法权益但又很难得到本人同意的；</strong></p><p><strong>5、所收集的个人信息是个人信息主体自行向社会公众公开的；</strong></p><p><strong>6、从合法公开披露的信息中收集的您的个人信息的，如合法的新闻报道、政府信息公开等渠道；</strong></p><p><strong>7、根据您的要求签订合同所必需的；</strong></p><p><strong>8、用于维护所提供的产品与/或服务的安全稳定运行所必需的，例如发现、处置产品与/或服务的故障；</strong></p><p><strong>9、为合法的新闻报道所必需的；</strong></p><p><strong>10、学术研究机构基于公共利益开展统计或学术研究所必要，且对外提供学术研究或描述的结果时，对结果中所包含的个人信息进行去标识化处理的；</strong></p><p><strong>11、法律法规规定的其他情形。</strong></p><p><strong>（四）我们从第三方获得您个人信息的情形</strong></p><p><strong>我们可能从第三方获取您授权共享的账户信息（头像、昵称），并在您同意本个人信息保护政策后将您的第三方账户与您的省钱兄账户绑定，使您可以通过第三方账户直接登录并使用我们的产品与/或服务。我们会将依据与第三方的约定、对个人信息来源的合法性进行确认后，在符合相关法律和法规规定的前提下，使用您的这些个人信息。</strong></p><p><strong>（五）您个人信息使用的规则</strong></p><p>1、我们会根据本个人信息保护政策的约定并为实现我们的产品与/或服务功能对所收集的个人信息进行使用。</p><p>2、在收集您的个人信息后，我们将通过技术手段对数据进行去标识化处理，去标识化处理的信息将无法识别主体。</p><p><strong>3、请您注意，您在使用我们的产品与/或服务时所提供的所有个人信息，除非您删除或通过系统设置拒绝我们收集，否则将在您使用我们的产品与/或服务期间持续授权我们使用。在您注销账号时，我们将停止使用并删除您的个人信息。</strong></p><p>4、我们会对我们的产品与/或服务使用情况进行统计，并可能会与公众或第三方共享这些统计信息，以展示我们的产品与/或服务的整体使用趋势。但这些统计信息不包含您的任何身份识别信息。</p><p>5、当我们展示您的个人信息时，我们会采用包括内容替换、匿名处理方式对您的信息进行脱敏，以保护您的信息安全。</p><p>6、当我们要将您的个人信息用于本政策未载明的其它用途时，或基于特定目的收集而来的信息用于其他目的时，会通过您主动做出勾选的形式事先征求您的同意。</p><p>7、服务交互&nbsp;&nbsp;&nbsp;&nbsp;</p><p>省钱兄APP中含有多种多样的小程序/H5服务，您使用小程序或H5时，省钱兄需要收集的您现该功能所必要的日志信息，用以为您提供小程序或/H5相关的技术支持。</p><p>为保障我们的服务的稳定运行和功能服务，我们的应用中会嵌入授权合作伙伴的软件工具包或其他类似的应用程序。您可以查看附录：第三方合作SDK服务列表及其隐私政策链接明细表我们接入的软件工具包采集信息的详情。我们会对相关程序/H5接口和软件工具包进行严格的安全检测，并与授权合作伙伴约定严格的数据保护措施，令其按照本政策以及其他任何相关的保密和安全措施来处理个人信息。</p><p><strong>当省钱兄与第三方应用交互为您提供服务时，省钱兄可能会根据服务场景的必需和系统权限的设定向您的设备系统或者第三方提供您的位置信息、手机号码。</strong>如您拒绝此类信息收集使用，需要在设备系统中进行设置或关闭相关程序/H5服务。</p><p>二、我们如何使用&nbsp;Cookie 和同类技术</p><p>1、为实现您联机体验的个性化需求，使您获得更轻松的访问体验。我们可能会在您的移动设备上发送一个或多个名为Cookie的小数据文件，指定给您的Cookies是唯一的，它只能被将Cookie发布给您的域中的Web服务器读取。我们向您发送Cookie是为了简化您重复登录的步骤、存储您的购物偏好或您购物车中的商品等数据进而为您提供购物的偏好设置、帮助您优化对广告的选择与互动、帮助判断您的登录状态以及账户或数据安全。</p><p>2、我们不会将 Cookie用于本个人信息保护政策所述目的之外的任何用途。您可根据自己的偏好管理或删除 Cookie。您可以清除软件内保存的所有 Cookie，大部分网络浏览器会自动接受Cookie，但您通常可根据自己的需要来修改浏览器的设置以拒绝 Cookie；另外，您也可以清除软件内保存的所有Cookie。但如果您这么做，您可能需要在每一次访问省钱兄时亲自更改用户设置，而且您之前所记录的相应信息也均会被删除。</p><p>3、SDK的使用。<strong>为了使您能够接收信息推送、在第三方平台分享信息、播放视频必要的功能用途，省钱兄部分产品中可能涉及第三方提供的自动化工具（包括但不限于代码、接口、开发工具包（SDK））嵌入或接入。</strong>如基于终端厂商的要求嵌入通知类SDK，基于统计分析的需求嵌入数据处理服务商的SDK,第三方所调用的权限类型可能包括获取<strong>您的实时位置信息、读/写您的外部存储卡、读取您的手机状态和身份，查看WLAN连接、检索正在运行的应用/蓝牙（详见《第三方合作SDK服务列表及隐私政策链接明细表》）</strong>。我们会对合作伙伴获取有关信息的应用程序接口（API）、软件工具开发包（SDK）进行严格的安全监测。<strong>请您在同意开通相应权限前认真阅读对应第三方服务商的隐私政策。如您不同意该第三方收集相关个人信息，可能无法获得相应服务，但不影响您正常使用省钱兄App的其他功能或服务。</strong></p><p>三、我们如何共享、转让、公开披露您的个人信息</p><p>（一）共享</p><p>&nbsp;&nbsp;1、我们不会与省钱兄以外的任何公司、组织和个人共享您的个人信息，但以下情况除外：</p><p>（1）事先获得您明确的同意或授权；</p><p>（2）根据适用的法律法规、法律程序的要求、强制性的行政或司法要求所必须的情况下进行提供；</p><p>（3）在法律法规允许的范围内，为维护省钱兄、省钱兄的关联方或合作伙伴、您或其他省钱兄用户或社会公众利益、财产或安全免遭损害而有必要提供；</p><p>（4）只有共享您的信息，才能实现我们的产品与/或服务的核心功能或提供您需要的服务；</p><p>（5）应您需求为您处理您与他人的纠纷或争议；</p><p>（6）符合与您签署的相关协议（包括在线签署的电子协议以及相应的平台规则）或其他的法律文件约定所提供；</p><p>（7）基于学术研究而使用；</p><p>（8）基于符合法律法规的社会公共利益而使用。</p><p><strong>2、我们可能会将您的个人信息与我们的关联方共享，但我们只会共享必要的个人信息，且受本个人信息保护政策中所声明目的的约束。我们的关联方如要改变个人信息的处理目的，将再次征求您的授权同意。</strong></p><p><strong>3、我们可能会向合作伙伴等第三方共享您的订单信息、账户信息以及位置信息，以保障为您提供的服务顺利完成。但我们仅会出于合法、正当、必要、特定、明确的目的共享您的个人信息，并且只会共享提供服务所必要的个人信息。我们的合作伙伴无权将共享的个人信息用于任何其他用途。</strong></p><p>我们的合作伙伴可能包括以下类型：</p><p><strong>（1）软件服务提供商、智能设备提供商和系统服务提供商。</strong>省钱兄与第三方软件、设备系统结合为您提供基于位置的服务时，可能会基于您对<strong>系统定位的授权及设定，收取您的位置信息及设备信息并提供给系统</strong>，特殊情景下会包含您另行填写的个人信息。如果您拒绝此类信息收集及使用，您需要在设备系统中进行设置或关闭服务的软件，省钱兄无法通过自动或手动设置关闭相关服务。</p><p><strong>（2）商品或技术服务的供应商。我们可能会将您的个人信息共享给支持我们功能的第三方。</strong>这些支持包括为我们的供货或提供基础设施技术服务、物流配送服务、支付服务、数据处理、安全认证。我们共享这些信息的目的是可以实现我们产品与/或服务的核心购物功能，比如当您通过省钱兄去第三方平台购买商品或服务时，我们需将您的<strong>订单信息</strong>与交易有关的必要信息与第三方商家共享来实现您向其具体平台购买商品或服务的需求，并促使其可以完成后续的售后服务。我们使用神策来分析用户日活、统计数据。</p><p><strong>（3）委托我们进行推广的合作伙伴。</strong>有时我们会代表其他企业向使用我们产品与/或服务的用户群提供促销推广的服务。<strong>我们可能会使用您的个人信息以及您的非个人信息集合形成的间接用户画像与委托我们进行推广的合作伙伴（“委托方”）共享，但我们仅会向这些委托方提供推广的覆盖面和有效性的信息，而不会提供您的个人身份信息（手机号码），或者我们将这些信息进行汇总，以便它不会识别您个人。</strong>比如我们可以告知该委托方有多少人看了他们的推广信息或在看到这些信息后购买了委托方的商品，或者向他们提供不能识别个人身份的统计信息，帮助他们了解其受众或顾客。</p><p><strong>（4）打车、加油服务合作伙伴。</strong>当您选择使用打车或加油服务时，为了您能够顺利用车/加油服务并为您提供更安全、便利的服务，服务提供方将获得<strong>您的手机号信息、叫车时的时间/地点信息、目的地信息、紧急联系人的信息、加油时的地点信息</strong>。</p><p><strong>（5）基于合理商业习惯而共享。</strong>如我们与第三方共享联合营销时，您作为中奖/获胜者的，我们可能会向第三方共享您的个人信息，以便您能够顺利领取您的奖励。</p><p><strong>（6）我们可能会将所收集到的个人信息再进行匿名化处理后用于大数据分析，如形成不包括任何个人信息的热力图、洞察报告等。我们可能对外公开并与我们的合作伙伴分享经统计加工后不含身份识别内容的信息，用于了解用户如何使用我们服务或让公众了解我们服务的总体使用趋势。</strong></p><p><strong>（二）转让</strong></p><p><strong>我们不会将您的个人信息转让给任何公司、组织和个人，但以下情况除外：</strong></p><p>1、事先获得您明确的同意或授权；</p><p>2、根据适用的法律法规、法律程序的要求、强制性的行政或司法要求所必须的情况进行提供；</p><p>3、符合与您签署的相关协议（包括在线签署的电子协议以及相应的平台规则）或其他的法律文件约定所提供；</p><p>4、在涉及合并、收购、资产转让或类似的交易时，如涉及到个人信息转让，我们会要求新的持有您个人信息的公司、组织继续受本个人信息保护政策的约束，否则,我们将要求该公司、组织重新向您征求授权同意。</p><p><strong>（三）公开披露</strong></p><p>我们仅会在以下情况下，公开披露您的个人信息：</p><p>1、获得您明确同意后；</p><p>2、基于法律的披露：在法律、法律程序、诉讼或政府主管部门强制性要求的情况下，我们可能会公开披露您的个人信息。</p><p>四、我们如何保护和保存您的个人信息</p><p>（一）我们保护您个人信息的技术与措施</p><p><strong>我们非常重视个人信息安全，并采取一切合理可行的措施，保护您的个人信息：</strong></p><p><strong>1、数据安全技术措施</strong></p><p>我们会采用符合业界标准的安全防护措施，包括建立合理的制度规范、安全技术来防止您的个人信息遭到未经授权的访问使用、修改，避免数据的损坏或丢失。</p><p>我们的网络服务采取了传输层安全协议等加密技术，确保用户数据在传输过程中的安全。</p><p>我们采取加密技术对用户个人信息进行加密保存，并通过隔离技术进行隔离。</p><p>我们采用严格的数据访问权限控制和多重身份认证技术保护个人信息，避免数据被违规使用。</p><p>我们采用代码安全自动检查、数据访问日志分析技术进行个人信息安全审计。</p><p><strong>2、省钱兄为保护个人信息采取的其他安全措施</strong></p><p>²&nbsp;我们通过建立数据分类分级制度、数据安全管理规范、数据安全开发规范来管理规范个人信息的存储和使用。</p><p>²&nbsp;我们通过信息接触者保密协议、监控和审计机制来对数据进行全面安全控制。</p><p>²&nbsp;我们建立信息保护专职部门、数据安全应急响应组织来推进和保障个人信息安全。</p><p><strong>3、我们仅允许有必要知晓这些信息的省钱兄及省钱兄关联方的员工、合作伙伴访问个人信息，并为此设置了严格的访问权限控制和监控机制。我们同时要求可能接触到您个人信息的所有人员履行相应的保密义务。如果未能履行这些义务，可能会被追究法律责任或被中止与省钱兄的合作关系。</strong>我们同时要求可能接触到您个人信息的所有人员履行相应的保密义务。如果未能履行这些义务，可能会被追究法律责任或被终止与省钱兄的合作关系。</p><p><strong>4、我们会采取一切合理可行的措施，确保未收集无关的个人信息。</strong>我们只会在达成本政策所述目的所需的期限内保留您的个人信息，除非需要延长保留期或受到法律的允许。</p><p>5、互联网并非绝对安全的环境，而且电子邮件、即时通讯、社交软件等与其他用户的交流方式无法确定是否完全加密，我们建议您使用此类工具时请使用复杂密码，并注意保护您的个人信息安全。</p><p>6、互联网环境并非百分之百安全，我们将尽力确保或担保您发送给我们的任何信息的安全性。如果我们的物理、技术、或管理防护设施遭到破坏，导致信息被非授权访问、公开披露、篡改、或毁坏，导致您的合法权益受损，我们将承担相应的法律责任。</p><p><strong>7、安全事件处置</strong></p><p>在通过省钱兄与第三方进行网上商品或服务的交易时，您不可避免地要向交易对方或潜在的交易对方披露自己的个人信息，如联络方式或者邮政地址等。请您妥善保护自己的个人信息，仅在必要的情形下向他人提供。</p><p>为应对个人信息泄露、损毁和丢失等可能出现的风险，我们制定了多项制度，明确安全事件、安全漏洞的分类分级标准及相应的处理流程。我们也为安全事件建立了专门的应急响应团队，按照安全事件处置规范要求，针对不同安全事件启动安全预案，进行止损、分析、定位、制定补救措施、联合相关部门进行溯源和打击。在不幸发生个人信息安全事件后，我们将按照法律法规的要求，及时向您告知：安全事件的基本情况和可能的影响、我们已采取或将要采取的处置措施、您可自主防范和降低风险的建议、对您的补救措施等。我们同时将及时将事件相关情况可能以信函、电话、推送通知等方式告知您，难以逐一告知个人信息主体时，我们会采取合理、有效的方式发布公告。同时，我们还将按照监管部门要求，主动上报个人信息安全事件的处置情况。</p><p>8、如果您对我们的个人信息保护有任何疑问，可通过本政策最下方约定的联系方式联系我们。如您发现自己的个人信息泄密，尤其是您的账户及密码发生泄露，请您立即通过本政策中约定的联系方式联络我们，以便我们采取相应措施。</p><p><strong>（二）您个人信息的保存</strong></p><p>1、您的个人信息将全被存储于中华人民共和国境内。<strong>如您使用跨境交易服务，且需要向境外传输您的个人信息完成交易的，我们会单独征得您的授权同意并要求接收方按照我们的说明、本个人信息保护政策以及其他任何相关的保密和安全措施来处理这些个人信息。</strong></p><p>2、除非法律法规另有规定，省钱兄将按如下期间保存您的信息：</p><p>（1）您在使用省钱兄产品或服务期间，我们将持续为您保存，除非您自主删除这些信息或注销账户；</p><p>（2）当您删除个人信息或注销账户后，我们将及时采取措施将您的个人信息从业务功能系统删除，使其保持不可被检索、访问的状态。</p><p>（3）为了维护您和省钱兄的合法权益，我们有权在您删除或注销账户之日起36个月内继续在单独的系统中保存您的信息用于证据保存。证据保存期限到期后，我们将及时对该等保存的个人信息进行匿名化处理。如您在注销帐号或删除信息时，愿意放弃对省钱兄与删除信息相关的全部法律救济权利省钱兄将依据网络安全法和其他法律法规规定在您删除信息后6个月将相关数据删除。</p><p>（4）如果我们终止服务或运营，我们会至少提前十五个工作日向您通知，并在终止服务或运营后对您的个人信息进行删除或匿名化处理。</p><p>五、您的权利</p><p>省钱兄非常重视您对个人信息的关注，并尽全力保护您对于您个人信息访问、更正、删除以及撤回同意的权利，以使您拥有充分的能力保障您的隐私和安全。您的权利包括：</p><p>（一）查询访问和更正您的个人信息</p><p>除法律法规规定外，您有权随时访问和更正您的个人信息。如果您想行使数据访问权，可以通过以下方式自行访问：</p><p>账户信息——如果您希望访问或编辑您的账户中的个人资料信息和支付信息、更改您的密码、添加安全信息或关闭您的账户，您可以通过访问“省钱兄APP——我的——设置”执行此类操作。</p><p>搜索信息——您可以在省钱兄APP 首页界面的搜索栏中访问或清除您的搜索历史记录。</p><p>对于您在使用我们产品或服务过程中产生的其他个人信息，只要我们不需要过多投入，我们会向您提供。如果您想行使数据访问权，请联系客服详细说明您的需求。</p><p>另外，如您发现我们处理的关于您的个人信息有错误时，您有权要求我们作出更正。您可以通过“（一）查询访问和更正您的个人信息”中罗列的方式提出更正申请。</p><p>如果您无法通过上述途径访问或更正这些个人信息，您可以随时通过省钱兄APP的客服联系我们。我们将在15个工作日内回复您的请求。</p><p>（二）删除您的个人信息</p><p>您在我们的产品与/或服务页面访问“省钱兄APP—我的—设置”或“省钱兄APP 首页界面的搜索栏”中可以直接清除或删除的信息，包括搜索历史信息、浏览信息；当您删除个人信息或注销账户删除信息后，我们将及时采取措施将您个人信息从业务功能系统删除，使其保持不可被检索、访问的状态。在以下情形中，您可以向我们提出删除个人信息的请求：</p><p>（1）如果我们处理个人信息的行为违反法律法规；</p><p>（2）如果我们收集、使用您的个人信息，却未征得您的同意；</p><p>（3）如果我们处理个人信息的行为违反了与您的约定；</p><p>（4）如果您注销了省钱兄账户；</p><p>（5）如果我们终止服务及运营。</p><p>若我们决定响应您的删除请求，我们还将同时通知从我们获得您的个人信息的实体，要求其及时删除，除非法律法规另有规定，或这些实体获得您的独立授权。当您从我们的服务中删除信息后，我们可能不会立即备份系统中删除相应的信息，但会在备份更新时删除这些信息。</p><p>（三）改变您授权同意的范围或撤回您的授权</p><p>您可以通过删除信息、关闭设备功能、在省钱兄软件中进行隐私设置这些方式改变您授权我们继续收集个人信息的范围或撤回您的授权。如通过“我的—设置—系统权限”进行操作；您也可以通过注销账户的方式，撤回我们继续收集您个人信息的全部授权。</p><p><strong>请您理解，每个业务功能需要一些基本的个人信息才能得以完成，当您撤回同意或授权后，我们无法继续为您提供撤回同意或授权所对应的服务，也不再处理您相应的个人信息。但您撤回同意或授权的决定，不会影响此前基于您的授权而开展的个人信息处理。</strong></p><p>（四）注销账户</p><p>您可以在我们的产品中通过“我的—设置—关于—帐号注销”的访问路径直接申请注销账户。<strong>关于您注销账户的方式，请详见《省钱兄账户注销规则》。我们将在收到您注销请求并验证您的身份后的7个工作日内答复。</strong>您注销账户后，我们将停止为您提供产品与/或服务，并依据您的要求，除法律法规另有规定外，我们将删除您的个人信息。</p><p><strong>（五）商品推荐、发送促销营销信息</strong></p><p>如果您不想接受我们给您发送的促销信息，您随时可通过以下方式取消：</p><p>（1）您可以通过移动端APP设置是否接受我们推送给您的商品和促销信息。</p><p>（2）我们会与第三方的平台或媒体（“平台”）合作基于您的个人信息向您推荐个性化的商品。这些个人信息包括诸如在该网站的购物情况、访问该网站关联公司网站的情况及您在您的账户设置中填写的兴趣爱好。平台仅向我们提供了展示商品的窗口，窗口内容的链接是省钱兄站内的个性化商品展示信息，由省钱兄进行管理，因此我们不会向广告商提供您的任何的个人信息。而且我们在推荐窗内设置了屏蔽功能，您可选择屏蔽您不喜欢的广告。如您不愿意接受省钱兄在单个平台上的推荐服务，请联系平台进行关闭。</p><p>（六）响应您的请求</p><p>如果您无法通过上述方式访问、更正或删除您的个人信息，或您需要访问、更正或删除您在使用我们产品与/或服务时所产生的其他个人信息，或您认为省钱兄存在任何违反法律法规或与您关于个人信息的收集或使用的约定，或您需要注销账户时，您均可以通过本协议指定的方式与我们联系。<strong>为了保障安全，我们可能需要您提供书面请求，或以其他方式证明您的身份，我们将在收到您反馈并验证您的身份后的7个工作日内答复您的请求。</strong>对于那些无端重复、需要过多技术手段（例如，需要开发新系统或从根本上改变现行惯例）、给他人合法权益带来风险或者非常不切实际（例如，涉及备份磁带上存放的信息）的请求，我们可能会予以拒绝。</p><p><strong>在以下情形中，按照法律法规要求，我们将无法响应您的请求：</strong></p><p><strong>（1）与国家安全、国防安全有关的；</strong></p><p><strong>（2）与公共安全、公共卫生、重大公共利益有关的；</strong></p><p><strong>（3）与犯罪侦查、起诉和审判等有关的；</strong></p><p><strong>（4）有充分证据表明您存在主观恶意或滥用权利的；</strong></p><p><strong>（5）响应您的请求将导致您或其他个人、组织的合法权益受到严重损害的。</strong></p><p>（七）<strong>获取个人信息副本</strong></p><p><strong>如您想获取我们所收集的关于您的个人基本资料订单信息的副本，您可以通过客服渠道与我们取得联系，我们将在15个工作日内回复您的获取请求。</strong></p><p>（八）<strong>约束信息系统自动决策</strong></p><p><strong>在某些业务功能中，我们可能仅依据信息系统、算法等在内的非人工自动决策机制做出决定。如果这些决定显著影响您的合法权益，您有权要求我们作出解释，我们也将提供适当的救济方式。</strong></p><p>六、未成年人的个人信息保护</p><p>我们的产品和服务主要面向成人。<strong>若您是18周岁以下的未成年人，在使用我们的产品与/或服务前，应事先取得您家长或法定监护人的书面同意。</strong></p><p>1、我们非常重视对未成年人个人信息的保护。省钱兄会根据国家相关法律法规的规定保护未成年人的个人信息。</p><p>2、对于经父母或法定监护人同意而收集未成年人个人信息的情况，我们只会在受到法律允许、父母或监护人明确同意或者保护未成年人所必要的情况下使用或公开披露此信息。</p><p>3、尽管当地法律和习俗对儿童的定义不同，但<strong>我们将不满14周岁的任何人均视为儿童</strong>。</p><p>4、如果我们发现自己在未事先获得可证实的父母或法定监护人同意的情况下收集了未成年人的个人信息，则会设法尽快删除相关数据。</p><p>七、您的个人信息如何在全球范围转移</p><p>原则上，我们在中华人民共和国境内收集和产生的个人信息，将存储在中华人民共和国境内。如未来因业务发展需要，我们通过遍布全球的资源和服务器提供产品或服务，在获得您的授权同意后，您的个人信息可能会被转移到您使用产品或服务所在国家/地区的境外管辖区，或者受到来自这些管辖区的访问。此类管辖区可能设有不同的数据保护法，甚至未设立相关法律。</p><p>在此类情况下，我们会确保您的个人信息得到在中华人民共和国境内足够同等的保护。例如，我们会请求您对跨境转移个人信息的同意，或者在跨境数据转移之前实施数据去标识化等安全举措。</p><p>八、关于本政策的更新</p><p>1、为给您提供更好的服务以及随着我们业务的发展，本个人信息保护政策也会随之更新。但未经您明确同意，我们不会削减您依据本个人信息保护政策所应享有的权利。我们会通过省钱兄移动端上发出更新版本并通过公告或以其他适当方式提醒您相关内容的更新，也请您访问省钱兄移动端以便及时了解最新的个人信息保护政策。</p><p>2、对于重大变更，我们还会提供更为显著的通知（我们会通过包括但不限于电话、短信或在浏览页面做特别提示等方式，说明个人信息保护政策的具体变更内容）。</p><p><strong>本政策所指的重大变更包括但不限于：</strong></p><p><strong>（1）我们的服务模式发生重大变化。如处理个人信息的目的、处理的个人信息类型、个人信息的使用方式等；</strong></p><p><strong>（2）我们在所有权结构、组织架构等方面发生重大变化。如业务调整、破产并购等引起的所有者变更等；</strong></p><p><strong>（3）个人信息共享、转让或公开披露的主要对象发生变化；</strong></p><p><strong>（4）您参与个人信息处理方面的权利及其行使方式发生重大变化；</strong></p><p><strong>（5）我们负责处理个人信息安全的责任部门、联络方式及投诉渠道发生变化时；</strong></p><p><strong>（6）个人信息安全影响评估报告表明存在高风险时。</strong></p><p>九、如何联系我们</p><p>1、如您对本个人信息保护政策或您在使用省钱兄产品或服务时，就您的个人信息的收集、使用、共享、查询、删除、更正等相关事宜有任何问题、意见或建议，或您在使用产品或服务时遇到哪些问题，您都可以通过访问省钱兄APP在线客服系统与我们联系。</p><p>2、我们还设立了个人信息保护专职部门，您可以通过在线客服的方式与我们联系。</p><p>3、特别提醒您，如您反馈的问题涉及您的个人信息，尤其是您的个人敏感信息，请您不要直接在电话或邮件中进行透露，我们将会在确保您个人信息安全的情况下与您进一步沟通。</p><p>4、我们将在收到您的反馈并验证您身份后15个工作日内答复您的相关请求。</p><p><strong>如果您对我们的服务回复不满意，特别是您认为我们的个人信息处理行为损害了您的合法权益，您还可以通过向被告住所地有管辖权的法院提起诉讼来寻求解决方案。</strong></p><p><strong>&nbsp;</strong></p><p><strong>附录：第三方合作SDK服务列表及其隐私政策链接明细表</strong></p><p>为保障省钱兄App 的稳定运行或实现相关功能，我们可能会接入由第三方提供的软件开发包（SDK）实现前述目的。我们会进到审慎义务，对合作方获取信息的软件工具开发包（SDK）进行严格的安全检测，以保护数据安全。</p><p>我们接入的第三方SDK主要服务于您以及其他用户的需求，因此在满足新的服务需求及业务功能变更时我们可能会调整我们接入的第三方SDK。我们会及时在本说明中向您公开说明接入第三方SDK 的最新情况。目前省钱兄App接入的第三方SDK列明如下：</p><p>SDK名称</p><p>场景描述</p><p>个人信息类型</p><p>第三方机构名称</p><p>支付宝SDK</p><p>使用支付宝账号授权在省钱兄APP进行提现；第三方账户在APP登录</p><p>网络身份标识信息（支付宝ID）</p><p>支付宝（中国）网络技术有限公司</p><p><a href=\"https://render.alipay.com/p/c/k2cx0tg8\" rel=\"noopener noreferrer\" target=\"_blank\">https://render.alipay.com/p/c/k2cx0tg8</a></p><p>微信</p><p>使用微信授权登录省钱兄APP、分享</p><p>网络身份标识信息（微信ID、头像、昵称）</p><p>深圳市腾讯计算机系统有限公司</p><p><a href=\"https://weixin.qq.com/cgi-bin/readtemplate?lang=zh_CN&amp;t=weixin_agreement&amp;s=privacy\" rel=\"noopener noreferrer\" target=\"_blank\">https://weixin.qq.com/cgi-bin/readtemplate?lang=zh_CN&amp;t=weixin_agreement&amp;s=privacy</a></p><p>苹果SDK</p><p>使用苹果账户授权登录</p><p>网络身份标识信息（苹果账号）</p><p>苹果公司</p><p>https://www.apple.com.cn/legal/privacy/</p><p>极光推送</p><p>用于实现消息推送（或其他推送）功能</p><p>个人常用设备信息、个人位置信息、网络身份标识信息</p><p>深圳市和讯华谷信息技术有限公司</p><p>https://www.jiguang.cn/license/privacy</p><p>bugly</p><p>查找对应崩溃信息</p><p>个人基本资料、系统日志信息</p><p>深圳市腾讯计算机系统有限公司</p><p>https://bugly.qq.com/v2/contract</p><p>MobTech ShareSDK</p><p>应用于APP微信登录，分享、QQ分享、微博分享</p><p>系统运行信息、网络状态信息、匿名设备标识符(OAID)、应用列表信息、基站信息、地理位置</p><p>上海游昆信息技术有限公司http://www.mob.com/about/policy</p><p>SensorsAnalytics SDK</p><p>用户浏览页面和点击行为采集</p><p>个人常用设备信息、个人位置信息、</p><p>神策网络科技 (北京) 有限公司</p><p>https://www.sensorsdata.cn/terms/privacy.html</p><p>阿里百川</p><p>淘宝授权，直播业务</p><p>个人常用设备信息、个人位置信息、网络身份标识信息、个人上网记录、麦克风权限</p><p>北京阿里巴巴云计算技术有限公司</p><p><a href=\"https://terms.alicdn.com/legal-agreement/terms/suit_bu1_b2b/suit_bu1_b2b201703271337_94551.html?spm=a260k.dacugeneral.home2019footer.31.6633436cKdjxBP\" rel=\"noopener noreferrer\" target=\"_blank\">https://terms.alicdn.com/legal-agreement/terms/suit_bu1_b2b/suit_bu1_b2b201703271337_94551.html?spm=a260k.dacugeneral.home2019footer.31.6633436cKdjxBP</a></p><p>定位功能</p><p>设备功能，具体定位信息</p><p>使用加油优惠、飞猪、口碑、美团业务，</p><p>车主邦（北京）科技有限公司：https://v3hydev.czb365.com/userprotocol</p><p>浙江飞猪网络技术有限公司：https://terms.alicdn.com/legal-agreement/terms/Flyingpig/Flyingpig201802061043_85261.html?spm=181.11358650.a1z6c.52.6263223eQ6iN2h&amp;ttid=sem.000001061</p><p>上海拉扎斯信息科技有限公司：https://rule.koubei.com/#/rule?type=suggest&amp;no=ysbh0302</p><p>京东sdk</p><p>监测app账号跳转京东app异常登录</p><p>个人常用设备信息</p><p>北京京东叁佰陆拾度电子商务有限公司</p><p>https://about.jd.com/privacy/</p><p>拼多多</p><p>跳转拼多多app</p><p>个人基本资料</p><p>上海寻梦信息技术有限公司https://mobile.yangkeduo.com/private_policy.html</p><p>友盟移动统计SDK</p><p>对用户浏览页面和点击行为进行采集统计分析服务</p><p>个人常用设备信息、个人位置信息</p><p>友盟同欣（北京）科技有限公司</p><p><u>https://www.umeng</u>.com/page/policy</p><p>flutter sdk</p><p>APP 内功能栏目界面设计构建</p><p>个人上网记录</p><p>Google公司</p><p>https://docs.github.com/cn/github/site-policy/github-privacy-statement</p><p>团油</p><p>加油服务</p><p>个人基本资料、个人位置信息</p><p>车主邦（北京）科技有限公司</p><p>https://v3hydev.czb365.com/userprotocol</p><p>实名认证SDK</p><p>实名校验</p><p>个人常用设备信息、个人基本资料</p><p>中国移动通信集团有限公司</p><p>http://dev.10086.cn/docInside?contentId=10000009833270</p><p>本机号码校验</p><p>使用移动手机号码授权登录</p><p>个人常用设备信息、个人基本资料</p><p>中国移动通信集团有限公司</p><p><a href=\"http://dev.10086.cn/docInside?contentId=10000009826661\" rel=\"noopener noreferrer\" target=\"_blank\">http://dev.10086.cn/docInside?contentId=10000009826661</a></p><p>天翼账号 SDK</p><p>使用电信手机号码授权登录</p><p>个人常用设备信息、个人基本资料</p><p>中国电信集团有限公司</p><p>https://e.189.cn/sdk/agreement/content.do?type=main&amp;appKey=&amp;hidetop=true&amp;returnUrl=</p><p>中国联通</p><p>使用联通手机号码授权登录</p><p>个人常用设备信息、个人基本资料</p><p>中国联合网络通信集团有限公司</p><p><a href=\"https://saas.wostore.cn/solution.html?param=1&amp;num=3\" rel=\"noopener noreferrer\" target=\"_blank\">https://saas.wostore.cn/solution.html?param=1&amp;num=3</a></p><p>魅族集成推送SDK</p><p>提供魅族设备消息推送服务</p><p>个人常用设备信息、个人位置信息、个人上网记录</p><p>珠海市魅族通讯设备有限公司</p><p>http://open-wiki.flyme.cn/doc-wiki/index#id?10</p><p>Zxing 二维码扫描</p><p>二维码扫描</p><p>个人基本资料、个人财产信息、个人常用设备信息、个人上网记录</p><p>Google公司</p><p>https://docs.github.com/cn/github/site-policy/github-privacy-statement</p><p>百川云旺·即时通讯</p><p>淘宝直播</p><p>个人常用设备信息</p><p>北京阿里巴巴云计算技术有限公司</p><p>https://baichuan.taobao.com/portal/newDocIndex.htm?spm</p><p>极光认证</p><p>一键登录号码认证</p><p>个人常用设备信息、个人基本资料、网络信息</p><p>设备信息：设备标识符（IMEI、IDFA、Android ID、MAC、OAID、MEID等相关信息）、应用信息（应用崩溃信息、通知开关状态、软件列表等相关信息）、设备参数及系统信息（设备类型、设备型号、操作系统及硬件相关信息）</p><p>深圳市和讯华谷信息技术有限公司</p><p>https://www.jiguang.cn/identify</p><p>阿里云 OSS 对象存储 SDK</p><p>修改头像，意见反馈等图片上传</p><p>个人常用设备信息</p><p>北京阿里巴巴云计算技术有限公司</p><p>https://help.aliyun.com/document_detail/32043.html?spm=&nbsp;</p><p>a2c4g.11186623.6.1345.254d37bboim1mo</p><p>华为云云视频点播 SDK</p><p>淘宝直播</p><p>个人常用设备信息、个人基本资料、网络信息、网络身份标识信息、个人上网记录</p><p>华为软件技术有限公司</p><p>https://developer.huaweicloud.com/sdk?all#ANDROID</p><p>网易七鱼云客服SDK</p><p>提供在线人工客服系统、智能机器人客服系统</p><p>设备MAC地址、设备信息、设备登录的用户昵称、手机号</p><p>杭州网易质云科技有限公司</p><p>https://reg.163.com/agreement_mobile_ysbh_wap.shtml?v=20171127</p><p><strong>&nbsp;</strong></p><p>个人信息字段定义以及穷举</p><p>设备MAC地址：设备的mac地址，确认移动设备位置的地址</p><p>唯一设备识别码：iOS设备为IDFA、UUID，Android设备为IMEI、oaid、AndroidId、UUID（Android以上识别码可能会收集多个）</p><p>设备IP地址：移动互联网链接协议，确认网络连接的运营商服务</p><p>设备信息：设备品牌、设备型号、操作系统、操作系统版本</p><p>网络信息：当前网络环境（如WIFI、5G、4G、3G、2G）</p><p>运营商信息：移动、联通、电信</p><p>应用列表：判断是否安装了合作的第三方APP（如微信、QQ、新浪微博、淘宝、支付宝、天猫、美团、饿了么）</p><p>&nbsp;</p><p>附件:《省钱兄账号注销规则》</p><p>您在申请注销省钱兄账号前，应当认真阅读《省钱兄账号注销规则》（以下称“《注销规则》”）。</p><p>请您务必审慎阅读、充分理解协议中相关条款内容，其中包括：</p><p>1、与您约定免除或限制责任的条款；</p><p>2、其他以粗体下划线标识的重要条款。</p><p>如您对本《注销规则》有任何疑问，可通过省钱兄APP联系专属客服，您也可通过省钱兄APP的“意见反馈”提出申请需求。</p><p>【特别提示】当您按照注销页面提示阅读并同意本《注销规则》及相关条款与条件且完成全部注销程序后，即表示您已充分阅读、理解并接受本《注销规则》的全部内容。阅读本《注销规则》的过程中，如果您不同意相关任何条款和条件约定，请您立即停止账号注销程序。</p><p>&nbsp;</p><p>亲爱的省钱兄个人消费者用户：</p><p>我们在此善意地提醒您，您注销账号的行为会给您的售后维权带来诸多不便，且注销省钱兄账号后，您的个人信息我们只会在省钱兄的前台系统中去除，使其保持不可被检索、访问的状态，或对其进行匿名化处理。您知晓并理解，根据相关法律规定相关交易记录须在省钱兄后台保存5年甚至更长的时间。</p><p>1.&nbsp;如果您仍执意注销账号，您的账号需同时满足以下条件：</p><p>（1）在最近一个月内，账号没有进行更改密码、更改绑定信息等敏感操作，账户没有被盗、被封等风险；</p><p>（2）账户在省钱兄系统中无资产和虚拟权益（包括但不限于账户收益、用户权益、优惠券等）；</p><p>（3）账号无任何纠纷，包括投诉举报或被投诉举报；</p><p>（4）账号为正常使用中的账号且无任何账户被限制的记录；</p><p>1.&nbsp;省钱兄账号一旦被注销将不可恢复，请您在操作之前自行备份省钱兄账号相关的所有信息和数据。请您保存好订单商品和服务的交易凭证、票据等资料，否则您有可能须支付额外的账户和订单查询费用，或无法享受售后服务。</p><p>2.&nbsp;在省钱兄账户注销期间，如果您的省钱兄账户涉及争议纠纷，包括但不限于投诉、举报、诉讼、仲裁、国家有权机关调查等，省钱兄有权自行终止本省钱兄账号的注销而无需另行得到您的同意。</p><p>3.&nbsp;注销省钱兄账号，您将无法再使用本省钱兄账号，也将无法找回您省钱兄账号中及与账户相关的任何内容或信息，包括但不限于：</p><p>（1）您将无法登录、使用本省钱兄账户；</p><p>（2）本省钱兄账号的个人资料和历史信息（包括但不限于用户名、头像、购物记录、粉丝数量和昵称等）都将无法找回；</p><p>（3）您通过省钱兄账号使用、授权登录或绑定省钱兄账号后使用的省钱兄相关或第三方的其他服务的所有记录将无法找回。您将无法再登录、使用前述服务，您曾获得或即将获得的返利、推广奖励、优惠券、订单、用户权益、及其他卡券、未完成订单权益等视为您自行放弃，将无法继续使用。您理解并同意，省钱兄无法协助您重新恢复前述服务。</p><p>5.如您确认放弃账号中所有已享有或即将享有的任何权益，并要求省钱兄为您强制注销的，以上所有权益将视为您主动放弃并不再享有，同时可能引起的任何法律责任，与省钱兄无关。</p><p>1.&nbsp;注销本省钱兄账号并不代表本省钱兄账户注销前的账号行为和相关责任得到豁免或减轻。</p><p>&nbsp;</p>', 'xieyi');
INSERT INTO `common_info` VALUES (202, '2021-08-14 19:09:54', NULL, '注册协议', 177, '<p>尊敬的用户您好：在您使用本服务之前，请您认真阅读本用户协议，更好的了解我们所提供的服务以及您享有的权利义务。您开始使用时，即表示您已经了解并确认接受了本文件中的全部条款，包括我们对本服务条款随时做的任何修改。</p><p>一、协议的效力</p><p>本协议内容包括协议正文及所有已经发布或将来可能发布的各类规则。所有规则为本协议不可分割的组成部分，与协议正文具有同等法律效力。您承诺接受并遵守本协议的约定。如果您不同意本协议的约定，您应立即停止使用本平台服务。</p><p>二、用户行为规范</p><p>用户同意将不会利用本服务进行任何违法或不正当的活动，包括但不限于下列行为∶</p><p>发布或以其它方式传送含有下列内容之一的信息：</p><p>反对宪法所确定的基本原则的；</p><p>危害国家安全，泄露国家秘密，颠覆国家政权，破坏国家统一的；</p><p>损害国家荣誉和利益的；</p><p>煽动民族仇恨、民族歧视、破坏民族团结的；</p><p>破坏国家宗教政策，宣扬邪教和封建迷信的；</p><p>散布谣言，扰乱社会秩序，破坏社会稳定的；</p><p>散布淫秽、色情、赌博、暴力、凶杀、恐怖或者教唆犯罪的；</p><p>侮辱或者诽谤他人，侵害他人合法权利的；</p><p>含有虚假、诈骗、有害、胁迫、侵害他人隐私、骚扰、侵害、中伤、粗俗、猥亵、或其它道德上令人反感的内容；</p><p>含有当地法律、法规、规章、条例以及任何具有法律效力之规范所限制或禁止的其它内容的；</p><p>含有不适合在本平台展示的内容；</p><p>以任何方式危害他人的合法权益；</p><p>冒充其他任何人或机构，或以虚伪不实的方式陈述或谎称与任何人或机构有关；</p><p>将依据任何法律或合约或法定关系（例如由于雇佣关系和依据保密合约所得知或揭露之内部资料、专属及机密资料）知悉但无权传送之任何内容加以发布、发送电子邮件或以其它方式传送；</p><p>将侵害他人著作权、专利权、商标权、商业秘密、或其它专属权利（以下简称“专属权利”）之内容加以发布或以其它方式传送；</p><p>将任何广告信函、促销资料、“垃圾邮件”、““滥发信件”、“连锁信件”、“直销”或其它任何形式的劝诱资料加以发布、发送或以其它方式传送；</p><p>将设计目的在于干扰、破坏或限制任何计算机软件、硬件或通讯设备功能之计算机病毒（包括但不限于木马程序（trojan horses）、蠕虫（worms）、定时炸弹、删除蝇（cancelbots）（以下简称“病毒”）或其它计算机代码、档案和程序之任何资料，加以发布、发送或以其它方式传送；</p><p>干扰或破坏本服务或与本服务相连线之服务器和网络，或违反任何关于本服务连线网络之规定、程序、政策或规范；</p><p>跟踪、人肉搜索或以其它方式骚扰他人；</p><p>故意或非故意地违反任何适用的当地、国家法律，以及任何具有法律效力的规则；</p><p>未经合法授权而截获、篡改、收集、储存或删除他人个人信息、站内邮件或其它数据资料，或将获知的此类资料用于任何非法或不正当目的。</p><p>三、知识产权</p><p>本平台所有设计图样以及其他图样、产品及服务名称。任何人不得使用、复制或用作其他用途。未经我们许可，任何单位和个人不得私自复制、传播、展示、镜像、上载、下载、使用，或者从事任何其他侵犯我们知识产权的行为。否则，我们将追究相关法律责任。</p><p>我们鼓励用户充分利用平台自由地张贴和共享自己的信息，但这些内容必须位于公共领域内，或者用户拥有这些内容的使用权。同时，用户对于其创作并在本平台上发布的合法内容依法享有著作权及其相关权利。</p><p>四、免责声明</p><p>互联网是一个开放平台，用户将照片等个人资料上传到互联网上，有可能会被其他组织或个人复制、转载、擅改或做其它非法用途，用户必须充分意识此类风险的存在。用户明确同意其使用本服务所存在的风险将完全由其自己承担；因其使用本服务而产生的一切后果也由其自己承担，我们对用户不承担任何责任。</p><p>对于用户上传的照片、资料、证件等，已采用相关措施并已尽合理努力进行审核，但不保证其内容的正确性、合法性或可靠性，相关责任由上传上述内容的会员负责。</p><p>尽管已采取相应的技术保障措施 ，但用户仍有可能收到各类的广告信或其他不以招聘/应聘为目的邮件或其它方式传送的任何内容，本平台不承担责任。</p><p>对于各种广告信息、链接、资讯等，不保证其内容的正确性、合法性或可靠性，相关责任由广告商承担；用户通过本服务与广告商进行任何形式的通讯或商业往来，或参与促销活动，包含相关商品或服务之付款及交付，以及达成的其它任何相关条款、条件、保证或声明，完全为用户与广告商之间之行为，与本平台无关。用户因前述任何交易或前述广告商而遭受的任何性质的损失或损害，本平台不承担任何责任。</p><p>本平台不保证其提供的服务一定能满足用户的要求和期望，也不保证服务不会中断，对服务的及时性、安全性、准确性也都不作保证。对于因不可抗力或无法控制的原因造成的网络服务中断或其他缺陷，不承担任何责任。我们不对用户所发布信息的删除或储存失败承担责任。我们有权判断用户的行为是否符合本网站使用协议条款之规定，如果我们认为用户违背了协议条款的规定，我们有终止向其提供服务的权利。</p><p>本平台保留变更、中断或终止部分网络服务的权利。保留根据实际情况随时调整平台提供的服务种类、形式的权利。本平台不承担因业务调整给用户造成的损失。本平台仅提供相关服务，除此之外与本服务有关的设备（如电脑、调制解调器及其他与接入互联网有关的装置）及所需的费用（如为接入互联网而支付的电话费及上网费）均应由用户自行负担。</p>', 'xieyi');
INSERT INTO `common_info` VALUES (203, '2021-08-14 19:09:54', NULL, '关于我们', 187, '关于我们，有问题可以在线联系客服哦。', 'xieyi');
INSERT INTO `common_info` VALUES (204, '2021-08-14 19:09:54', NULL, '登录是否获取手机号', 188, '是', 'weixin');
INSERT INTO `common_info` VALUES (205, '2021-12-28 16:14:17', NULL, '邀请好友奖励（自己按照设置的金币比例调整）', 189, '50', 'fuwufei');
INSERT INTO `common_info` VALUES (217, '2020-07-27 15:17', NULL, '腾讯地图key', 217, NULL, 'xitong');
INSERT INTO `common_info` VALUES (234, '2020-11-04 10:31:40', NULL, '上传方式 1阿里云oss  2本地  3腾讯云', 234, '2', 'oss');
INSERT INTO `common_info` VALUES (235, '2022-11-10 13:45:21', NULL, '新订单微信通知', 235, NULL, 'weixin');
INSERT INTO `common_info` VALUES (236, '2022-11-10 13:45:06', NULL, '退款微信通知', 236, NULL, 'weixin');
INSERT INTO `common_info` VALUES (237, '2023-03-29 11:47:53', NULL, '是否开启用户端会员', 300, '是', 'xitong');
INSERT INTO `common_info` VALUES (238, '2023-07-31 15:24:32', NULL, '是否开启我的余额', 301, '是', 'xitong');
INSERT INTO `common_info` VALUES (239, '2022-06-24 14:43:41', NULL, '小程序是否发布（小程序上架规则处理）', 302, '是', 'weixin');
INSERT INTO `common_info` VALUES (240, '2022-11-10 13:45:31', NULL, '微信消息通知模版', 240, NULL, 'weixin');
INSERT INTO `common_info` VALUES (241, '2020-11-04 10:31:40', NULL, '超时几分钟短信通知', 241, '5', 'xitong');
INSERT INTO `common_info` VALUES (242, '2020-11-04 10:31:40', NULL, '几条未读短信通知', 242, '1', 'xitong');
INSERT INTO `common_info` VALUES (243, '2020-11-04 10:31:40', NULL, '是否开启微信提现', 243, '是', 'weixin');
INSERT INTO `common_info` VALUES (244, '2021-12-22 10:11:36', NULL, '微信提现方式 1自动 2手动', 244, '2', 'weixin');
INSERT INTO `common_info` VALUES (245, '2020-11-04 10:31:40', NULL, '是否开启支付宝提现', 245, '是', 'zhifubao');
INSERT INTO `common_info` VALUES (246, '2020-10-28 16:57:07', NULL, '微信证书地址', 201, '/www/wexixin', 'weixin');
INSERT INTO `common_info` VALUES (247, '2022-07-09 15:23:17', NULL, '打赏手续费率（0.1表示百分之10）', 202, '0.4', 'fuwufei');
INSERT INTO `common_info` VALUES (248, '2020-10-28 16:57:07', NULL, '打赏最低额度（自己按照设置的金币比例调整）', 203, '10', 'fuwufei');
INSERT INTO `common_info` VALUES (249, '2020-10-28 16:57:07', NULL, '打赏最高额度（自己按照设置的金币比例调整）', 204, '100', 'fuwufei');
INSERT INTO `common_info` VALUES (250, '2022-01-19 11:54:20', NULL, '是否显示距离', 205, '否', 'xitong');
INSERT INTO `common_info` VALUES (251, '2022-01-24 17:23:10', NULL, '陪玩官佣金', 206, '0.4', 'yongjin');
INSERT INTO `common_info` VALUES (252, '2022-01-24 17:23:17', NULL, '一级佣金', 207, '0.3', 'yongjin');
INSERT INTO `common_info` VALUES (253, '2022-01-24 17:23:21', NULL, '二级佣金', 208, '0.2', 'yongjin');
INSERT INTO `common_info` VALUES (254, '2022-07-12 15:08:06', NULL, '是否开启佣金', 209, '是', 'yongjin');
INSERT INTO `common_info` VALUES (255, '2022-01-24 21:03:56', NULL, '是否开启优惠券', 210, '是', 'yongjin');
INSERT INTO `common_info` VALUES (257, '2020-11-04 10:31:40', NULL, '身份验证SecretID', 257, NULL, 'xitong');
INSERT INTO `common_info` VALUES (258, '2020-11-04 10:31:40', NULL, '身份验证SecretKey', 258, NULL, 'xitongs');
INSERT INTO `common_info` VALUES (259, '2020-11-04 10:31:40', NULL, '身份验证实例ID', 259, NULL, 'xitong');
INSERT INTO `common_info` VALUES (260, '2024-01-16 16:01:01', NULL, '是否开启腾讯云实名认证', 260, '是', 'xitong');
INSERT INTO `common_info` VALUES (261, '2023-03-17 19:14:43', NULL, '管理端购买信息是否显示', 261, '否', 'xitong');
INSERT INTO `common_info` VALUES (262, '2023-07-31 15:24:17', NULL, '小程序是否上架', 262, '是', 'xitong');
INSERT INTO `common_info` VALUES (278, '2022-04-29 19:19:05', NULL, '快速约玩是否付费', 278, '是', 'fuwufei');
INSERT INTO `common_info` VALUES (279, '2022-06-21 20:05:56', NULL, '快速约玩单次约玩付费金额', 279, '1', 'fuwufei');
INSERT INTO `common_info` VALUES (280, '2022-04-29 19:19:05', NULL, '快速约玩每日免费次数', 280, '1', 'fuwufei');
INSERT INTO `common_info` VALUES (281, '2022-06-21 20:05:49', NULL, '自定义充值比例1元等于多少水晶', 142, '1', 'fuwufei');
INSERT INTO `common_info` VALUES (283, '2022-06-23 13:22:13', '1', '快速约玩首页图片', 308, NULL, 'xitong');
INSERT INTO `common_info` VALUES (285, '2022-08-29 16:29:17', NULL, '是否开启用户端会员2', 310, '否', 'xitong');
INSERT INTO `common_info` VALUES (286, '2023-07-28 09:17:26', NULL, '是否开启我的余额2', 311, '是', 'xitong');
INSERT INTO `common_info` VALUES (287, '2023-07-28 09:17:39', NULL, '小程序是否发布（小程序上架规则处理）2', 312, '是', 'weixin');
INSERT INTO `common_info` VALUES (288, '2022-06-21 16:47:57', '1', '分享图片配置', 313, NULL, 'xitong');
INSERT INTO `common_info` VALUES (298, '2022-09-12 15:57:42', NULL, '聊天关键词过滤', 602, '滚 逼 傻 煞 草 泥 马 妈 微信 草泥马 傻逼 v', 'xitong');
INSERT INTO `common_info` VALUES (301, '2022-04-29 19:19:05', '', '入会规则', 604, '陪玩官、代练师在平台48小时内无新订单记录即可申请退保证金，平台审核后保证金退至“我的收益”，实时到账。', 'xitong');
INSERT INTO `common_info` VALUES (302, '2022-04-29 19:19:05', '', '退会规则', 605, '订单确认完成后钱会支付给陪陪，如订单出现问题72小时内可以向平台申诉退款，订单申诉只能在服务结束后的72小时内发起仲裁。超时将无法发起申诉。', 'xitong');
INSERT INTO `common_info` VALUES (303, '2022-04-29 19:19:05', '', '公会客户链接', 606, NULL, 'xitong');
INSERT INTO `common_info` VALUES (614, '2022-11-07 10:51:45', NULL, '聊天配置', 614, '严禁任意诱导第三方平台私下交易的行为，谨防受骗， 线下陪玩/代练等服务存在严重安全风险，严禁相关服 务。平台已建立内容安全监测与举报机制，如发现有发 布违规文字、语音或图片，将受到警告、禁言、封号等 处罚。一旦发现，请及时向客服', 'xitong');
INSERT INTO `common_info` VALUES (615, '2022-05-16 15:40:56', NULL, '投诉配置', 615, '去投诉', 'xitong');
INSERT INTO `common_info` VALUES (616, '2022-11-07 13:49:11', NULL, '客服链接', 616, NULL, 'xitong');
INSERT INTO `common_info` VALUES (617, '2022-11-07 13:48:59', NULL, '客服AppId', 617, NULL, 'xitong');
INSERT INTO `common_info` VALUES (618, '2022-11-09 17:46:50', NULL, '客服方式 1企业微信 2系统', 618, '1', 'xitong');
INSERT INTO `common_info` VALUES (701, '2022-11-01 11:18:00', NULL, '风险地区', 701, '云南', 'xitong');
INSERT INTO `common_info` VALUES (702, '2022-11-01 11:18:00', NULL, '表情包数量', 702, '32', 'xitong');
INSERT INTO `common_info` VALUES (724, '2022-12-05 16:16:56', NULL, '青少年模式介绍', 724, '<p>这是青少年模式</p>', 'xieyi');
INSERT INTO `common_info` VALUES (728, '2023-03-02 14:43:43', NULL, '抢单提醒', 728, NULL, 'weixin');
INSERT INTO `common_info` VALUES (729, '2024-01-19 16:50:56', NULL, '陪玩认证是否需要实名信息', 729, '是', 'xitong');
INSERT INTO `common_info` VALUES (800, '2022-11-01 11:18:00', NULL, '腾讯云oss AccessKey', 800, '32', 'oss');
INSERT INTO `common_info` VALUES (801, '2022-11-01 11:18:00', NULL, '腾讯云oss SecretKey', 801, '32', 'oss');
INSERT INTO `common_info` VALUES (802, '2022-11-01 11:18:00', NULL, '腾讯云oss bucket', 802, '32', 'oss');
INSERT INTO `common_info` VALUES (803, '2022-11-01 11:18:00', NULL, '腾讯云oss bucketName', 803, '32', 'oss');
INSERT INTO `common_info` VALUES (804, '2022-11-01 11:18:00', NULL, '腾讯云oss Bucket域名', 804, '32', 'oss');
INSERT INTO `common_info` VALUES (806, '2022-11-01 11:18:00', NULL, '是否开启天网中心', 806, '否', 'xitong');
INSERT INTO `common_info` VALUES (807, '2022-11-01 11:18:00', NULL, '阿里云根据经纬度获取城市key', 807, NULL, 'xitong');
INSERT INTO `common_info` VALUES (808, '2022-11-01 11:18:00', NULL, '腾讯云实时语音SecretId', 808, NULL, 'xitong');
INSERT INTO `common_info` VALUES (809, '2022-11-01 11:18:00', NULL, '腾讯云实时语音SecretKey', 809, NULL, 'xitong');
INSERT INTO `common_info` VALUES (810, '2022-11-01 11:18:00', NULL, '腾讯云实时语音SDKAppID', 810, NULL, 'xitong');
INSERT INTO `common_info` VALUES (818, '2024-07-12 14:39:35', NULL, '新人赠送优惠券id', 818, '1,5,8', 'coupon');
INSERT INTO `common_info` VALUES (900, '2024-07-12 14:39:35', NULL, '邮箱登录是否显示忘记密码', 900, '开启', 'kaiguans');

-- ----------------------------
-- Table structure for community
-- ----------------------------
DROP TABLE IF EXISTS `community`;
CREATE TABLE `community`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '社区ID',
  `community_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '社区编码（业务键）',
  `community_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '社区名称',
  `logo` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '社区 Logo（经 /file/upload）',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '社区地址',
  `latitude` decimal(10, 7) NULL DEFAULT NULL COMMENT '纬度(WGS84/GCJ02)',
  `longitude` decimal(10, 7) NULL DEFAULT NULL COMMENT '经度(WGS84/GCJ02)',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `canteen_delivery_fee` decimal(10, 2) NOT NULL COMMENT '食堂送餐上门运费（元/单）',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1正常 2停用',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_community_code`(`community_code`) USING BTREE,
  INDEX `idx_community_name`(`community_name`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '社区' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of community
-- ----------------------------

-- ----------------------------
-- Table structure for config_i18n
-- ----------------------------
DROP TABLE IF EXISTS `config_i18n`;
CREATE TABLE `config_i18n`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `primary_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '语言关键词',
  `language` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '语言',
  `language_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '语言值',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `show_type` int(11) NULL DEFAULT NULL COMMENT '使用类型 1服务端 2用户端',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8489 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '国际化配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of config_i18n
-- ----------------------------
INSERT INTO `config_i18n` VALUES (1, '10001', 'zh', '系统充值金额', '2024-07-31 19:46:52', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (2, '10002', 'zh', '系统充值：${1}', '2024-07-31 19:46:52', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (3, '10003', 'zh', '系统减少金额', '2024-08-01 10:18:25', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (4, '10004', 'zh', '系统减少：${1}', '2024-08-01 10:19:03', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (5, '10005', 'zh', '开通会员', '2024-08-01 10:29:17', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (6, '10006', 'zh', '开通月卡会员', '2024-08-01 10:29:38', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7, '10007', 'zh', '开通季卡会员', '2024-08-01 10:30:06', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8, '10008', 'zh', '开通年费会员', '2024-08-01 10:30:06', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (9, '10009', 'zh', '订单下单成功', '2024-08-01 10:30:06', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (10, '10010', 'zh', '邀请用户购买会员', '2024-08-01 10:59:37', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (11, '10011', 'zh', '邀请用户购买会员奖励：${1}金币', '2024-08-01 11:00:54', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (12, '10012', 'zh', '[邀请好友]好友名称：${1}', '2024-08-01 11:33:12', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (13, '10013', 'zh', '增加金额：${1}', '2024-08-01 11:34:45', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (14, '10014', 'zh', '邀请赏金', '2024-08-01 11:37:21', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (15, '10015', 'zh', '支付订单:${1}', '2024-08-01 13:07:05', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (16, '10016', 'zh', '订单通知', '2024-08-01 13:08:26', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (17, '10017', 'zh', '订单下单成功：${1}', '2024-08-01 13:08:58', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (18, '10018', 'zh', '订单接单成功：${1}', '2024-08-01 13:12:23', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (19, '10019', 'zh', '订单完成：${1}', '2024-08-01 13:14:42', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (20, '10020', 'zh', '订单完成，到账金额：${1}', '2024-08-01 13:15:38', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (21, '10021', 'zh', '一级佣金订单完成：${1}', '2024-08-01 13:17:55', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (22, '10022', 'zh', '一级佣金订单完成，到账金额：${1}', '2024-08-01 13:18:29', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (23, '10023', 'zh', '二级佣金订单完成：${1}', '2024-08-01 13:17:55', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (24, '10024', 'zh', '二级佣金订单完成，到账金额：${1}', '2024-08-01 13:18:29', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (25, '10025', 'zh', '陪陪订单：${1}', '2024-08-01 13:21:18', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (26, '10026', 'zh', '公会陪陪：${1}，订单完成，到账佣金：${2}', '2024-08-01 13:22:09', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (27, '10027', 'zh', '订单退款：${1}', '2024-08-01 13:27:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (28, '10028', 'zh', '订单退款金额：${1}', '2024-08-01 13:27:50', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (29, '10029', 'zh', '您的下单被取消了，金额已退款至你的钱包', '2024-08-01 13:29:23', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (30, '10030', 'zh', '[退款提醒]退款：${1}', '2024-08-01 13:51:00', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (31, '10031', 'zh', '退款原因：${1}', '2024-08-01 13:52:01', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (32, '10032', 'zh', '支付宝充值', '2024-08-01 13:53:49', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (33, '10033', 'zh', '支付宝充值：${1}，到账金币：${2}', '2024-08-01 13:54:40', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (34, '10034', 'zh', 'stripe充值成功', '2024-08-01 13:55:01', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (35, '10035', 'zh ', 'stripe充值：${1}，到账金币：${2}', '2024-08-01 13:57:13', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (36, '10036', 'zh', '微信充值', '2024-08-01 14:11:05', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (37, '10037', 'zh', '微信充值：${1}，到账金币：${2}', '2024-08-01 14:12:04', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (38, '10038', 'zh', '发布快速约玩', '2024-08-01 14:14:31', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (39, '10039', 'zh', '扣除金额：${1}', '2024-08-01 14:15:10', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (40, '10040', 'zh', '约玩通知', '2024-08-01 14:16:45', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (41, '10041', 'zh', '用户：${1}，发布约玩：${2}', '2024-08-01 14:17:58', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (42, '10042', 'zh', '取消快速约玩', '2024-08-01 14:21:09', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (43, '10043', 'zh', '退还金额：${1}', '2024-08-01 14:21:42', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (44, '10044', 'zh', '超时自动取消快速约玩', '2024-08-01 14:24:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (45, '10045', 'zh', '您发布的快速约玩超时，系统已自动取消！', '2024-08-01 14:26:36', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (46, '10046', 'zh', '赏金', '2024-08-01 14:28:21', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (47, '10047', 'zh', '接受用户 ${1} 到打赏，赏金：{2}', '2024-08-01 14:29:05', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (48, '10048', 'zh', '打赏', '2024-08-01 14:31:43', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (49, '10049', 'zh', '打赏用户：${1}', '2024-08-01 14:32:23', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (50, '10050', 'zh', '打赏动态', '2024-08-01 14:35:32', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (51, '10051', 'zh', '打赏动态，消耗：${1}', '2024-08-01 14:35:53', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (52, '10052', 'zh', '打赏赏金', '2024-08-01 14:37:34', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (53, '10053', 'zh', '${1} 打赏了您的动态，获得赏金积分：${2}', '2024-08-01 14:38:28', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (54, '10054', 'zh', '打赏通知', '2024-08-01 14:38:53', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (55, '10055', 'zh', '系统通知', '2024-08-01 14:45:55', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (56, '10056', 'zh', '小程序账号绑定成功！', '2024-08-01 14:46:29', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (57, '10057', 'zh', '恭喜您，账号注册成功！', '2024-08-01 14:49:05', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (58, '10058', 'zh', '退出公会通知', '2024-08-01 14:51:38', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (59, '10059', 'zh', '您已经被移除公会！', '2024-08-01 14:52:10', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (60, '10060', 'zh', '公会申请待审核', '2024-08-01 14:54:58', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (61, '10061', 'zh', '新的成员申请加入公会，请尽快审核！', '2024-08-01 14:55:26', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (62, '10062', 'zh', '退会申请待审核', '2024-08-01 14:55:47', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (63, '10063', 'zh', '成员申请退出公会，请尽快审核！', '2024-08-01 14:56:15', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (64, '10064', 'zh', '加入公会成功', '2024-08-01 14:58:33', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (65, '10065', 'zh', '恭喜您，您已加入公会！', '2024-08-01 14:58:52', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (66, '10066', 'zh', '退出公会成功', '2024-08-01 14:59:55', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (67, '10067', 'zh', '您成功已退出公会！', '2024-08-01 15:00:17', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (68, '10068', 'zh', '加入公会申请失败', '2024-08-01 15:01:38', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (69, '10069', 'zh', '您申请加入公会被拒绝，请前往公会申请中查看拒绝原因！', '2024-08-01 15:02:09', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (70, '10070', 'zh', '退出公会失败', '2024-08-01 15:02:44', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (71, '10071', 'zh', '您申请的退出公会被拒绝，请前往退出申请中查看原因！', '2024-08-01 15:03:05', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (72, '10072', 'zh', '公会创建成功', '2024-08-01 15:04:02', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (73, '10073', 'zh', '恭喜您，您的公会创建成功！', '2024-08-01 15:04:36', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (74, '10074', 'zh', '账号封禁通知', '2024-08-01 15:06:12', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (75, '10075', 'zh', '当前账号存在违规行为，已被系统封禁，如有疑问，请联系客服！', '2024-08-01 15:06:37', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (76, '10076', 'zh', '动态封禁通知', '2024-08-01 15:08:09', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (77, '10077', 'zh', '您发布的动态：${1}，涉及违规，已做删除处理,如有疑问请联系客服！', '2024-08-01 15:08:40', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (78, '10078', 'zh', '接单封禁通知', '2024-08-01 15:09:47', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (79, '10079', 'zh', '您发布的服务：${1}，涉及违规，已做删除处理,如有疑问请联系客服！', '2024-08-01 15:10:30', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (80, '10080', 'zh', '账号违规', '2024-08-01 15:12:14', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (81, '10081', 'zh', '您好，您的账号存在违规，原因：${1}', '2024-08-01 15:12:48', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (82, '10082', 'zh', '订单消息', '2024-08-01 15:13:10', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (83, '10083', 'zh', '您好，您有一个订单请尽快处理，原因：${1}', '2024-08-01 15:13:43', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (84, '10084', 'zh', '通知标题：${1}', '2024-08-01 15:17:36', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (85, '10085', 'zh', '通知内容：${1}', '2024-08-01 15:18:25', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (86, '10086', 'zh', '提现到账', '2024-08-01 15:20:37', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (87, '10087', 'zh', '${1}提现已到账', '2024-08-01 15:21:06', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (88, '10088', 'zh', '提现成功通知', '2024-08-01 15:22:43', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (89, '10089', 'zh', '您好，您的提现转账成功，请注意查收！提现金额【${1}元】！感谢您的使用！如有疑问请联系客服', '2024-08-01 15:23:15', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (90, '10090', 'zh', '提现失败提醒', '2024-08-01 15:26:18', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (91, '10091', 'zh', '提现失败原因：${1}', '2024-08-01 15:27:31', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (92, '10092', 'zh', '发布信息审核通知', '2024-08-01 15:29:14', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (93, '10093', 'zh', '新的评论', '2024-08-01 15:34:44', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (94, '10094', 'zh', '${1} ：${2}', '2024-08-01 15:36:08', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (95, '10095', 'zh', '评论回复', '2024-08-01 15:38:55', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (96, '10096', 'zh', '${1} ：${2}', '2024-08-01 15:39:22', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (97, '10097', 'zh', '动态点赞', '2024-08-01 15:42:12', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (98, '10098', 'zh', '${1} 点赞了您的动态', '2024-08-01 15:43:24', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7872, '50001', 'zh', '未知异常,请联系管理员', '2024-02-21 16:21:08', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7873, '50002', 'zh', '分页条件为空', '2024-02-21 16:23:27', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7874, '50003', 'zh', '审核入参为空', '2024-02-21 16:23:58', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7875, '50004', 'zh', '订单不存在', '2024-02-21 16:25:09', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7876, '50005', 'zh', '订单不存在,请刷新页面后重试', '2024-02-21 16:25:47', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7877, '50006', 'zh', '订单进行中', '2024-02-21 16:26:50', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7878, '50007', 'zh', '订单已完成', '2024-02-21 16:27:09', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7879, '50008', 'zh', '订单已退款', '2024-02-21 16:27:42', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7880, '50009', 'zh', '当前订单正在进行中，无法退款', '2024-02-21 16:28:31', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7881, '50010', 'zh', '当前手机号已被注册', '2024-02-21 16:30:31', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7882, '50011', 'zh', '验证码不正确', '2024-02-21 16:30:59', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7883, '50012', 'zh', '邀请码不正确', '2024-02-21 16:31:53', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7884, '50013', 'zh', '邀请码用户不存在', '2024-02-21 16:32:44', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7885, '50014', 'zh', '密码不正确', '2024-02-21 16:33:12', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7886, '50015', 'zh', '账号或密码不正确', '2024-02-21 16:33:43', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7887, '50016', 'zh', '账号已被锁定,请联系管理员', '2024-02-21 16:35:17', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7888, '50017', 'zh', '果账号验证失败，请退出重试', '2024-02-21 16:35:59', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7889, '50018', 'zh', '系统错误，请刷新页面后重试', '2024-02-21 16:36:38', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7890, '50019', 'zh', '原始密码不正确', '2024-02-21 16:37:16', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7891, '50020', 'zh', '原密码不正确', '2024-02-21 16:37:59', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7892, '50021', 'zh', '新密码不能与旧密码相同', '2024-02-21 16:38:16', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7893, '50022', 'zh', '用户不存在', '2024-02-21 16:38:43', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7894, '50033', 'zh', '添加失败', '2024-02-21 16:39:09', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7895, '50034', 'zh', '添加成功', '2024-02-21 16:39:30', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7896, '50035', 'zh', '关注成功', '2024-02-21 16:41:00', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7897, '50036', 'zh', '取消关注成功', '2024-02-21 16:41:21', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7898, '50037', 'zh', '系统繁忙，请稍后再试', '2024-02-21 16:42:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7899, '50038', 'zh', '获取定位失败', '2024-02-21 16:42:50', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7900, '50039', 'zh', '访客已被删除', '2024-02-21 16:43:14', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7902, '50040', 'zh', '足迹已被删除', '2024-02-21 16:43:38', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7903, '50041', 'zh', '身份证号已经被绑定', '2024-02-21 16:44:04', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7904, '50042', 'zh', '您填写的信息有误，请检查后重试', '2024-02-21 16:44:26', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7905, '50043', 'zh', '要审核的信息不存在', '2024-02-21 16:45:08', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7906, '50044', 'zh', '用户钱包信息不存在', '2024-02-21 16:45:38', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7907, '50045', 'zh', '支付成功', '2024-02-21 16:46:44', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7908, '50046', 'zh', '余额不足', '2024-02-21 16:47:00', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7909, '50047', 'zh', '开通成功', '2024-02-21 16:47:33', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7910, '50048', 'zh', '会员类型详情为空', '2024-02-21 16:47:50', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7911, '50049', 'zh', '账号信息获取失败，请退出重试', '2024-02-21 16:48:26', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7912, '50050', 'zh', '账号已被封禁，请联系客服处理', '2024-02-21 16:48:48', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7913, '50051', 'zh', '手机号已经被其他账号绑定', '2024-02-21 16:49:25', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7914, '50052', 'zh', '当前手机号已经被其他微信绑定', '2024-02-21 16:49:52', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7915, '50053', 'zh', '请先绑定手机号账号', '2024-02-21 16:50:41', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7916, '50054', 'zh', '当前手机号已经被其他苹果绑定', '2024-02-21 16:51:07', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7917, '50055', 'zh', '获取手机号失败', '2024-02-21 16:51:33', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7918, '50056', 'zh', '获取手机号成功', '2024-02-21 16:51:51', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7919, '50057', 'zh', '账号已被禁用，请联系客服处理', '2024-02-21 16:52:45', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7920, '50058', 'zh', '未注册', '2024-02-21 16:53:08', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7921, '50059', 'zh', '修改对象为空', '2024-02-21 16:53:33', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7922, '50060', 'zh', '文件上传失败', '2024-02-21 16:54:02', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7923, '50061', 'zh', '邀请码不能为空', '2024-02-21 16:54:35', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7924, '50062', 'zh', '金额错误，请刷新页面后重试', '2024-02-21 16:55:40', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7925, '50063', 'zh', '金额错误，请重新输入', '2024-02-21 16:55:58', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7926, '50064', 'zh', '提现记录不存在', '2024-02-21 16:56:22', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7927, '50065', 'zh', '手机号不存在', '2024-02-21 16:57:01', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7928, '50066', 'zh', '金币不足，请充值', '2024-02-21 16:57:28', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7929, '50067', 'zh', '手机号未注册', '2024-02-21 16:58:12', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7930, '50068', 'zh', '获取订单失败', '2024-02-21 16:58:53', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7931, '50069', 'zh', '订单数量异常，请刷新页面后重试', '2024-02-21 16:59:19', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7932, '50070', 'zh', '当前订单已下架或系统审核中，暂不支持下单', '2024-02-21 16:59:40', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7934, '50071', 'zh', '订单已支付，请不要重复点击', '2024-02-21 17:00:19', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7935, '50072', 'zh', '请不要输入小于0的数字,请输入正确的提现金额', '2024-02-21 17:00:48', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7936, '50073', 'zh', '输入金额不满足最低提现金额，请重新输入', '2024-02-21 17:01:04', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7937, '50074', 'zh', '请绑定微信提现收款码', '2024-02-21 17:01:22', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7938, '50075', 'zh', '输入金额过大，不能大于 ${1} 请重新输入', '2024-02-21 17:02:27', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7939, '50076', 'zh', '金额不足，请输入正确的金额', '2024-02-21 17:07:58', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7940, '50077', 'zh', '提现成功，将在三个工作日内到账，请耐心等待', '2024-02-21 17:08:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7941, '50078', 'zh', '登录失败', '2024-02-21 17:09:04', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7942, '50079', 'zh', '订单生成失败，请重新下单', '2024-02-21 17:09:43', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7943, '50080', 'zh', '更新失败', '2024-02-21 17:10:12', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7944, '50081', 'zh', '更新成功', '2024-02-21 17:10:28', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7945, '50082', 'zh', '记录成功', '2024-02-21 17:10:45', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7946, '50083', 'zh', '记录失败', '2024-02-21 17:11:04', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7947, '50084', 'zh', '搜索信息为空', '2024-02-21 17:11:19', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7948, '50085', 'zh', '发布失败', '2024-02-21 17:18:36', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7949, '50086', 'zh', '发布成功', '2024-02-21 17:18:56', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7950, '50087', 'zh', '请先进行实名认证', '2024-02-21 17:19:13', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7951, '50088', 'zh', '删除id为空', '2024-02-21 17:19:32', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7952, '50089', 'zh', '接单信息不存在', '2024-02-21 17:19:53', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7953, '50090', 'zh', '已经审核过了', '2024-02-21 17:20:09', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7954, '50091', 'zh', '打赏金额太少', '2024-02-21 17:21:08', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7955, '50092', 'zh', '打赏金额太多', '2024-02-21 17:21:28', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7956, '50093', 'zh', '金币不足', '2024-02-21 17:21:43', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7957, '50094', 'zh', '游戏信息不存在', '2024-02-21 17:22:11', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7958, '50095', 'zh', '取消点赞失败', '2024-02-21 17:22:35', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7959, '50096', 'zh', '取消点赞成功', '2024-02-21 17:22:53', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7960, '50097', 'zh', '点赞成功', '2024-02-21 17:23:18', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7961, '50098', 'zh', '点赞失败', '2024-02-21 17:23:34', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7962, '50099', 'zh', '您已经评价过了', '2024-02-21 17:23:52', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7963, '50100', 'zh', '内容不符合要求，请检查后重新提交', '2024-02-21 17:24:11', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7964, '50101', 'zh', '系统菜单，不能删除', '2024-02-21 17:24:52', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7965, '50102', 'zh', '请先删除子菜单或按钮', '2024-02-21 17:25:08', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7969, '50103', 'zh', '系统管理员不能删除', '2024-02-21 17:26:59', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7970, '50104', 'zh', '当前用户不能删除', '2024-02-21 17:27:17', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7971, '50105', 'zh', '启用分类的条件为空', '2024-02-21 17:27:44', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7972, '50106', 'zh', '游戏分类信息不存在', '2024-02-21 17:28:07', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (7973, '50001', 'en', 'Unknown exception, please contact the administrator', '2024-03-04 09:35:39', 'English', 1);
INSERT INTO `config_i18n` VALUES (7974, '50002', 'en', 'The paging condition is empty', '2024-03-04 09:35:41', 'English', 1);
INSERT INTO `config_i18n` VALUES (7975, '50003', 'en', 'Approval input parameter is empty', '2024-03-04 09:35:42', 'English', 1);
INSERT INTO `config_i18n` VALUES (7976, '50004', 'en', 'Order does not exist', '2024-03-04 09:35:43', 'English', 1);
INSERT INTO `config_i18n` VALUES (7977, '50005', 'en', 'The order does not exist. Please refresh the page and try again', '2024-03-04 09:35:44', 'English', 1);
INSERT INTO `config_i18n` VALUES (7978, '50006', 'en', 'Order in progress', '2024-03-04 09:35:46', 'English', 1);
INSERT INTO `config_i18n` VALUES (7979, '50007', 'en', 'Order completed', '2024-03-04 09:35:47', 'English', 1);
INSERT INTO `config_i18n` VALUES (7980, '50008', 'en', 'Order refunded', '2024-03-04 09:35:48', 'English', 1);
INSERT INTO `config_i18n` VALUES (7981, '50009', 'en', 'The current order is in progress and cannot be refunded', '2024-03-04 09:35:50', 'English', 1);
INSERT INTO `config_i18n` VALUES (7982, '50010', 'en', 'The current phone number has been registered', '2024-03-04 09:35:51', 'English', 1);
INSERT INTO `config_i18n` VALUES (7983, '50011', 'en', 'Incorrect verification code', '2024-03-04 09:35:52', 'English', 1);
INSERT INTO `config_i18n` VALUES (7984, '50012', 'en', 'The invitation code is incorrect', '2024-03-04 09:35:53', 'English', 1);
INSERT INTO `config_i18n` VALUES (7985, '50013', 'en', 'The invitation code user does not exist', '2024-03-04 09:35:55', 'English', 1);
INSERT INTO `config_i18n` VALUES (7986, '50014', 'en', 'Incorrect password', '2024-03-04 09:35:56', 'English', 1);
INSERT INTO `config_i18n` VALUES (7987, '50015', 'en', 'Incorrect account or password', '2024-03-04 09:35:57', 'English', 1);
INSERT INTO `config_i18n` VALUES (7988, '50016', 'en', 'The account has been locked. Please contact the administrator', '2024-03-04 09:35:58', 'English', 1);
INSERT INTO `config_i18n` VALUES (7989, '50017', 'en', 'Account verification failed, please exit and try again', '2024-03-04 09:36:00', 'English', 1);
INSERT INTO `config_i18n` VALUES (7990, '50018', 'en', 'System error, please refresh the page and try again', '2024-03-04 09:36:01', 'English', 1);
INSERT INTO `config_i18n` VALUES (7991, '50019', 'en', 'The original password is incorrect', '2024-03-04 09:36:02', 'English', 1);
INSERT INTO `config_i18n` VALUES (7992, '50020', 'en', 'The original password is incorrect', '2024-03-04 09:36:03', 'English', 1);
INSERT INTO `config_i18n` VALUES (7993, '50021', 'en', 'The new password cannot be the same as the old password', '2024-03-04 09:36:05', 'English', 1);
INSERT INTO `config_i18n` VALUES (7994, '50022', 'en', 'user does not exist', '2024-03-04 09:36:06', 'English', 1);
INSERT INTO `config_i18n` VALUES (7995, '50033', 'en', 'Add failed', '2024-03-04 09:36:07', 'English', 1);
INSERT INTO `config_i18n` VALUES (7996, '50034', 'en', 'Successfully added', '2024-03-04 09:36:08', 'English', 1);
INSERT INTO `config_i18n` VALUES (7997, '50035', 'en', 'Follow Success', '2024-03-04 09:36:10', 'English', 1);
INSERT INTO `config_i18n` VALUES (7998, '50036', 'en', 'Unsullowed successfully', '2024-03-04 09:36:11', 'English', 1);
INSERT INTO `config_i18n` VALUES (7999, '50037', 'en', 'The system is busy, please try again later', '2024-03-04 09:36:12', 'English', 1);
INSERT INTO `config_i18n` VALUES (8000, '50038', 'en', 'Failed to obtain location', '2024-03-04 09:36:13', 'English', 1);
INSERT INTO `config_i18n` VALUES (8001, '50039', 'en', 'Visitor has been deleted', '2024-03-04 09:36:15', 'English', 1);
INSERT INTO `config_i18n` VALUES (8002, '50040', 'en', 'Footprints have been deleted', '2024-03-04 09:36:16', 'English', 1);
INSERT INTO `config_i18n` VALUES (8003, '50041', 'en', 'ID number has been bound', '2024-03-04 09:36:17', 'English', 1);
INSERT INTO `config_i18n` VALUES (8004, '50042', 'en', 'The information you provided is incorrect. Please check and try again', '2024-03-04 09:36:18', 'English', 1);
INSERT INTO `config_i18n` VALUES (8005, '50043', 'en', 'The information to be reviewed does not exist', '2024-03-04 09:36:20', 'English', 1);
INSERT INTO `config_i18n` VALUES (8006, '50044', 'en', 'User wallet information does not exist', '2024-03-04 09:36:21', 'English', 1);
INSERT INTO `config_i18n` VALUES (8007, '50045', 'en', 'Payment successful', '2024-03-04 09:36:22', 'English', 1);
INSERT INTO `config_i18n` VALUES (8008, '50046', 'en', 'Insufficient balance', '2024-03-04 09:36:23', 'English', 1);
INSERT INTO `config_i18n` VALUES (8009, '50047', 'en', 'Successfully opened', '2024-03-04 09:36:24', 'English', 1);
INSERT INTO `config_i18n` VALUES (8010, '50048', 'en', 'Member type details are empty', '2024-03-04 09:36:26', 'English', 1);
INSERT INTO `config_i18n` VALUES (8011, '50049', 'en', 'Account information acquisition failed, please exit and try again', '2024-03-04 09:36:27', 'English', 1);
INSERT INTO `config_i18n` VALUES (8012, '50050', 'en', 'The account has been banned. Please contact customer service for assistance', '2024-03-04 09:36:28', 'English', 1);
INSERT INTO `config_i18n` VALUES (8013, '50051', 'en', 'The phone number has already been linked to another account', '2024-03-04 09:36:30', 'English', 1);
INSERT INTO `config_i18n` VALUES (8014, '50052', 'en', 'The current phone number has been bound to another WeChat account', '2024-03-04 09:36:31', 'English', 1);
INSERT INTO `config_i18n` VALUES (8015, '50053', 'en', 'Please bind your phone number and account first', '2024-03-04 09:36:32', 'English', 1);
INSERT INTO `config_i18n` VALUES (8016, '50054', 'en', 'The current phone number has already been bound by another Apple', '2024-03-04 09:36:33', 'English', 1);
INSERT INTO `config_i18n` VALUES (8017, '50055', 'en', 'Failed to obtain phone number', '2024-03-04 09:36:35', 'English', 1);
INSERT INTO `config_i18n` VALUES (8018, '50056', 'en', 'Successfully obtained phone number', '2024-03-04 09:36:36', 'English', 1);
INSERT INTO `config_i18n` VALUES (8019, '50057', 'en', 'The account has been disabled. Please contact customer service for assistance', '2024-03-04 09:36:37', 'English', 1);
INSERT INTO `config_i18n` VALUES (8020, '50058', 'en', 'unregistered', '2024-03-04 09:36:38', 'English', 1);
INSERT INTO `config_i18n` VALUES (8021, '50059', 'en', 'Modify the object to be empty', '2024-03-04 09:36:40', 'English', 1);
INSERT INTO `config_i18n` VALUES (8022, '50060', 'en', 'File upload failed', '2024-03-04 09:36:41', 'English', 1);
INSERT INTO `config_i18n` VALUES (8023, '50061', 'en', 'The invitation code cannot be empty', '2024-03-04 09:36:42', 'English', 1);
INSERT INTO `config_i18n` VALUES (8024, '50062', 'en', 'Amount error, please refresh the page and try again', '2024-03-04 09:36:43', 'English', 1);
INSERT INTO `config_i18n` VALUES (8025, '50063', 'en', 'Amount error, please re-enter', '2024-03-04 09:36:45', 'English', 1);
INSERT INTO `config_i18n` VALUES (8026, '50064', 'en', 'Withdrawal record does not exist', '2024-03-04 09:36:46', 'English', 1);
INSERT INTO `config_i18n` VALUES (8027, '50065', 'en', 'Phone number does not exist', '2024-03-04 09:36:47', 'English', 1);
INSERT INTO `config_i18n` VALUES (8028, '50066', 'en', 'Insufficient gold coins, please recharge', '2024-03-04 09:36:48', 'English', 1);
INSERT INTO `config_i18n` VALUES (8029, '50067', 'en', 'Mobile number not registered', '2024-03-04 09:36:50', 'English', 1);
INSERT INTO `config_i18n` VALUES (8030, '50068', 'en', 'Failed to obtain order', '2024-03-04 09:36:51', 'English', 1);
INSERT INTO `config_i18n` VALUES (8031, '50069', 'en', 'The order quantity is abnormal. Please refresh the page and try again', '2024-03-04 09:36:52', 'English', 1);
INSERT INTO `config_i18n` VALUES (8032, '50070', 'en', 'The current order has been taken down or is currently under system review, so placing an order is not supported at this time', '2024-03-04 09:36:54', 'English', 1);
INSERT INTO `config_i18n` VALUES (8033, '50071', 'en', 'The order has been paid, please do not click again', '2024-03-04 09:36:55', 'English', 1);
INSERT INTO `config_i18n` VALUES (8034, '50072', 'en', 'Please do not enter numbers less than 0, please enter the correct withdrawal amount', '2024-03-04 09:36:56', 'English', 1);
INSERT INTO `config_i18n` VALUES (8035, '50073', 'en', 'The input amount does not meet the minimum withdrawal amount. Please re-enter', '2024-03-04 09:36:57', 'English', 1);
INSERT INTO `config_i18n` VALUES (8036, '50074', 'en', 'Please bind the WeChat withdrawal receipt code', '2024-03-04 09:36:59', 'English', 1);
INSERT INTO `config_i18n` VALUES (8037, '50075', 'en', 'The input amount is too large and cannot be greater than ${1}. Please re-enter', '2024-03-04 09:37:00', 'English', 1);
INSERT INTO `config_i18n` VALUES (8038, '50076', 'en', 'Insufficient amount, please enter the correct amount', '2024-03-04 09:37:01', 'English', 1);
INSERT INTO `config_i18n` VALUES (8039, '50077', 'en', 'The withdrawal was successful and will be credited within three working days. Please be patient and wait', '2024-03-04 09:37:02', 'English', 1);
INSERT INTO `config_i18n` VALUES (8040, '50078', 'en', 'Login failed', '2024-03-04 09:37:04', 'English', 1);
INSERT INTO `config_i18n` VALUES (8041, '50079', 'en', 'Order generation failed, please place a new order', '2024-03-04 09:37:05', 'English', 1);
INSERT INTO `config_i18n` VALUES (8042, '50080', 'en', 'Update failed', '2024-03-04 09:37:06', 'English', 1);
INSERT INTO `config_i18n` VALUES (8043, '50081', 'en', 'Update successful', '2024-03-04 09:37:08', 'English', 1);
INSERT INTO `config_i18n` VALUES (8044, '50082', 'en', 'Record successful', '2024-03-04 09:37:09', 'English', 1);
INSERT INTO `config_i18n` VALUES (8045, '50083', 'en', 'Record failed', '2024-03-04 09:37:10', 'English', 1);
INSERT INTO `config_i18n` VALUES (8046, '50084', 'en', 'Search information is empty', '2024-03-04 09:37:12', 'English', 1);
INSERT INTO `config_i18n` VALUES (8047, '50085', 'en', 'Publishing failed', '2024-03-04 09:37:13', 'English', 1);
INSERT INTO `config_i18n` VALUES (8048, '50086', 'en', 'Successfully published', '2024-03-04 09:37:14', 'English', 1);
INSERT INTO `config_i18n` VALUES (8049, '50087', 'en', 'Please conduct real name authentication first', '2024-03-04 09:37:16', 'English', 1);
INSERT INTO `config_i18n` VALUES (8050, '50088', 'en', 'Delete ID as empty', '2024-03-04 09:37:17', 'English', 1);
INSERT INTO `config_i18n` VALUES (8051, '50089', 'en', 'The order information does not exist', '2024-03-04 09:37:18', 'English', 1);
INSERT INTO `config_i18n` VALUES (8052, '50090', 'en', 'It has already been reviewed', '2024-03-04 09:37:19', 'English', 1);
INSERT INTO `config_i18n` VALUES (8053, '50091', 'en', 'The reward amount is too small', '2024-03-04 09:37:21', 'English', 1);
INSERT INTO `config_i18n` VALUES (8054, '50092', 'en', 'Too much reward amount', '2024-03-04 09:37:22', 'English', 1);
INSERT INTO `config_i18n` VALUES (8055, '50093', 'en', 'Insufficient gold coins', '2024-03-04 09:37:23', 'English', 1);
INSERT INTO `config_i18n` VALUES (8056, '50094', 'en', 'Game information does not exist', '2024-03-04 09:37:24', 'English', 1);
INSERT INTO `config_i18n` VALUES (8057, '50095', 'en', 'Cancel like failed', '2024-03-04 09:37:26', 'English', 1);
INSERT INTO `config_i18n` VALUES (8058, '50096', 'en', 'Cancel like successful', '2024-03-04 09:37:27', 'English', 1);
INSERT INTO `config_i18n` VALUES (8059, '50097', 'en', 'Like successful', '2024-03-04 09:37:28', 'English', 1);
INSERT INTO `config_i18n` VALUES (8060, '50098', 'en', 'Like failed', '2024-03-04 09:37:30', 'English', 1);
INSERT INTO `config_i18n` VALUES (8061, '50099', 'en', 'You have already reviewed it', '2024-03-04 09:37:31', 'English', 1);
INSERT INTO `config_i18n` VALUES (8062, '50100', 'en', 'The content does not meet the requirements. Please check and resubmit', '2024-03-04 09:37:32', 'English', 1);
INSERT INTO `config_i18n` VALUES (8063, '50101', 'en', 'System menu, cannot be deleted', '2024-03-04 09:37:34', 'English', 1);
INSERT INTO `config_i18n` VALUES (8064, '50102', 'en', 'Please delete the submenu or button first', '2024-03-04 09:37:35', 'English', 1);
INSERT INTO `config_i18n` VALUES (8065, '50103', 'en', 'System administrator cannot delete', '2024-03-04 09:37:36', 'English', 1);
INSERT INTO `config_i18n` VALUES (8066, '50104', 'en', 'The current user cannot be deleted', '2024-03-04 09:37:37', 'English', 1);
INSERT INTO `config_i18n` VALUES (8067, '50105', 'en', 'The condition for enabling classification is empty', '2024-03-04 09:37:39', 'English', 1);
INSERT INTO `config_i18n` VALUES (8068, '50106', 'en', 'Game classification information does not exist', '2024-03-04 09:37:40', 'English', 1);
INSERT INTO `config_i18n` VALUES (8071, '50107', 'zh', '登录成功', '2024-03-04 10:59:22', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8072, '50108', 'zh', '该编码已存在，请勿重复添加', '2024-03-04 11:03:02', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8073, '50109', 'zh', '苹果账号验证失败，请退出重试', '2024-03-04 11:05:01', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8074, '50110', 'zh', '当前手机号已被其他账号绑定', '2024-03-04 11:10:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8075, '50111', 'zh', '服务器内部错误', '2024-03-04 11:13:43', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8076, '50112', 'zh', '访客删除失败', '2024-03-04 11:17:57', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8077, '50113', 'zh', '足迹删除失败', '2024-03-04 11:18:58', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8078, '50114', 'zh', '未进行实名认证', '2024-03-04 11:25:02', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8079, '50115', 'zh', '分页参数为空', '2024-03-04 13:05:36', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8080, '50116', 'zh', '获取失败', '2024-03-04 13:12:45', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8081, '50117', 'zh', '获取失败，出错了', '2024-03-04 13:13:03', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8082, '50118', 'zh', '短信发送过于频繁，请一分钟后再试', '2024-03-04 13:27:57', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8083, '50119', 'zh', '短信发送过于频繁，请一小时后再试', '2024-03-04 13:28:19', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8084, '50120', 'zh', '短信发送过于频繁，请明天再试', '2024-03-04 13:28:40', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8085, '50121', 'zh', '短信发送失败', '2024-03-04 13:29:04', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8086, '50122', 'zh', '验证码发送失败', '2024-03-04 13:29:26', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8087, '50123', 'zh', '该公会编号已经存在了', '2024-03-04 13:31:24', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8088, '50124', 'zh', '用户已经有公会了', '2024-03-04 13:31:48', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8089, '50125', 'zh', '您输入的公会号码有误，请核对后再次提交', '2024-03-04 13:33:07', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8090, '50126', 'zh', '公会不存在，请检查公会编号', '2024-03-04 13:34:38', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8091, '50127', 'zh', '优惠券领取完了', '2024-03-04 13:39:32', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8092, '50128', 'zh', '金额不足，请充值', '2024-03-04 14:12:17', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8093, '50129', 'zh', '邀请码填写错误', '2024-03-04 14:16:55', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8094, '50130', 'zh', '优惠券使用条件不满足', '2024-03-04 14:21:17', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8095, '50131', 'zh', '优惠券不存在', '2024-03-04 14:21:47', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8096, '50132', 'zh', '订单数量为空！订单生成失败', '2024-03-04 14:23:03', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8097, '50133', 'zh', '订单类型异常，请刷新页面后重试', '2024-03-04 14:23:34', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8098, '50134', 'zh', '当前订单已完成', '2024-03-04 14:24:25', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8099, '50135', 'zh', '当前订单已退款', '2024-03-04 14:24:51', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8100, '50136', 'zh', '订单状态异常，请刷新后重试', '2024-03-04 14:25:32', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8101, '50137', 'zh', '获取订单信息错误', '2024-03-04 14:31:57', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8102, '50138', 'zh', '支付失败', '2024-03-04 14:43:44', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8103, '50139', 'zh', '未查询到付款，请核查信息', '2024-03-04 14:46:04', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8104, '50140', 'zh', '该订单为待支付状态，不支持退款', '2024-03-04 14:47:24', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8105, '50141', 'zh', '该订单未支付成功，不支持退款', '2024-03-04 14:48:00', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8106, '50142', 'zh', '退款失败，请联系管理员', '2024-03-04 14:49:05', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8107, '50143', 'zh', '退款成功', '2024-03-04 14:49:59', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8108, '50144', 'zh', '账号不存在', '2024-03-04 14:52:06', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8109, '50145', 'zh', 'IP地址限制', '2024-03-04 14:52:41', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8110, '50146', 'zh', '内容含有敏感词', '2024-03-04 14:53:03', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8111, '50147', 'zh', '手机号码不正确', '2024-03-04 14:53:26', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8112, '50148', 'zh', '${1}转账失败！原因是用户已转账', '2024-03-04 14:56:52', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8113, '50149', 'zh', '${1}转账成功', '2024-03-04 14:58:39', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8114, '50150', 'zh', '${1}转账失败${2}', '2024-03-04 15:01:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8115, '50151', 'zh', '转账失败！原因：${1}', '2024-03-04 15:06:39', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8116, '50152', 'zh', '转账失败状态码：${1}', '2024-03-04 15:07:23', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8117, '50153', 'zh', '转账失败', '2024-03-04 15:08:22', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8118, '50154', 'zh', '提现信息不存在', '2024-03-04 15:08:47', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8119, '50155', 'zh', '状态错误，已经转账或退款', '2024-03-04 15:09:08', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8120, '50156', 'zh', '您已被移除房间，不能加入', '2024-03-04 15:25:54', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8121, '50157', 'zh', '移除用户失败，请稍后再试', '2024-03-04 15:26:56', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8122, '50158', 'zh', '移除成功', '2024-03-04 15:27:27', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8123, '50159', 'zh', '解散房间失败，请稍后再试', '2024-03-04 15:28:10', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8124, '50160', 'zh', '解散成功', '2024-03-04 15:28:35', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8125, '50161', 'zh', '当前有正在约玩的服务，请完成后再来发布吧', '2024-03-04 15:39:21', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8126, '50162', 'zh', '账户余额不足', '2024-03-04 15:39:51', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8127, '50163', 'zh', '当前状态不允许取消', '2024-03-04 15:41:11', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8128, '50164', 'zh', '您还没有发布过这个游戏的服务，无法抢单', '2024-03-04 15:42:19', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8129, '50165', 'zh', '抢单失败，当前订单已经匹配成功', '2024-03-04 15:42:49', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8130, '50166', 'zh', '您已经抢过单了', '2024-03-04 15:43:18', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8131, '50167', 'zh', '订单已经匹配成功，请前往我的订单中进行操作', '2024-03-04 15:43:53', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8132, '50168', 'zh', '修改游戏分类失败', '2024-03-04 15:52:34', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8133, '50169', 'zh', '您发布的订单审核通过了', '2024-03-04 15:57:06', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8134, '50170', 'zh', '您发布的订单审核不通过', '2024-03-04 15:57:30', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8135, '50171', 'zh', '内容存在违规信息，请检查后重新提交', '2024-03-04 16:01:17', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8136, '50172', 'zh', '图片存在违规信息，请检查后重新提交', '2024-03-04 16:03:24', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8137, '50173', 'zh', '请输入正确的打赏金额', '2024-03-04 16:08:53', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8138, '50174', 'zh', '动态不存在，请刷新后重试', '2024-03-04 16:09:18', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8139, '50175', 'zh', '不可以打赏自己的动态', '2024-03-04 16:09:42', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8140, '50176', 'zh', '积分不足', '2024-03-04 16:10:14', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8141, '50107', 'en', 'Login successful', '2024-03-04 16:15:58', 'English', 1);
INSERT INTO `config_i18n` VALUES (8142, '50108', 'en', 'The code already exists, please do not add it again', '2024-03-04 16:15:59', 'English', 1);
INSERT INTO `config_i18n` VALUES (8143, '50109', 'en', 'Apple account verification failed, please exit and try again', '2024-03-04 16:16:00', 'English', 1);
INSERT INTO `config_i18n` VALUES (8144, '50110', 'en', 'The current phone number has been bound to another account', '2024-03-04 16:16:02', 'English', 1);
INSERT INTO `config_i18n` VALUES (8145, '50111', 'en', 'Internal server error', '2024-03-04 16:16:03', 'English', 1);
INSERT INTO `config_i18n` VALUES (8146, '50112', 'en', 'Visitor deletion failed', '2024-03-04 16:16:04', 'English', 1);
INSERT INTO `config_i18n` VALUES (8147, '50113', 'en', 'Footstep deletion failed', '2024-03-04 16:16:06', 'English', 1);
INSERT INTO `config_i18n` VALUES (8148, '50114', 'en', 'Unrecognized real name authentication', '2024-03-04 16:16:07', 'English', 1);
INSERT INTO `config_i18n` VALUES (8149, '50115', 'en', 'The paging parameter is empty', '2024-03-04 16:16:08', 'English', 1);
INSERT INTO `config_i18n` VALUES (8150, '50116', 'en', 'Acquisition failed', '2024-03-04 16:16:09', 'English', 1);
INSERT INTO `config_i18n` VALUES (8151, '50117', 'en', 'Acquisition failed, there was an error', '2024-03-04 16:16:10', 'English', 1);
INSERT INTO `config_i18n` VALUES (8152, '50118', 'en', 'SMS sent too frequently, please try again in one minute', '2024-03-04 16:16:12', 'English', 1);
INSERT INTO `config_i18n` VALUES (8153, '50119', 'en', 'SMS sent too frequently, please try again in one hour', '2024-03-04 16:16:13', 'English', 1);
INSERT INTO `config_i18n` VALUES (8154, '50120', 'en', 'SMS sent too frequently, please try again tomorrow', '2024-03-04 16:16:14', 'English', 1);
INSERT INTO `config_i18n` VALUES (8155, '50121', 'en', 'SMS sending failed', '2024-03-04 16:16:16', 'English', 1);
INSERT INTO `config_i18n` VALUES (8156, '50122', 'en', 'Verification code sending failed', '2024-03-04 16:16:17', 'English', 1);
INSERT INTO `config_i18n` VALUES (8157, '50123', 'en', 'The guild number already exists', '2024-03-04 16:16:18', 'English', 1);
INSERT INTO `config_i18n` VALUES (8158, '50124', 'en', 'The user already has a guild', '2024-03-04 16:16:20', 'English', 1);
INSERT INTO `config_i18n` VALUES (8159, '50125', 'en', 'The guild number you entered is incorrect. Please verify and resubmit', '2024-03-04 16:16:21', 'English', 1);
INSERT INTO `config_i18n` VALUES (8160, '50126', 'en', 'The guild does not exist, please check the guild number', '2024-03-04 16:16:22', 'English', 1);
INSERT INTO `config_i18n` VALUES (8161, '50127', 'en', 'Coupon collection complete', '2024-03-04 16:16:23', 'English', 1);
INSERT INTO `config_i18n` VALUES (8162, '50128', 'en', 'Insufficient amount, please recharge', '2024-03-04 16:16:25', 'English', 1);
INSERT INTO `config_i18n` VALUES (8163, '50129', 'en', 'Invitation code filling error', '2024-03-04 16:16:26', 'English', 1);
INSERT INTO `config_i18n` VALUES (8164, '50130', 'en', 'The coupon usage conditions are not met', '2024-03-04 16:16:27', 'English', 1);
INSERT INTO `config_i18n` VALUES (8165, '50131', 'en', 'The coupon does not exist', '2024-03-04 16:16:29', 'English', 1);
INSERT INTO `config_i18n` VALUES (8166, '50132', 'en', 'Order quantity is empty! Order generation failed', '2024-03-04 16:16:30', 'English', 1);
INSERT INTO `config_i18n` VALUES (8167, '50133', 'en', 'The order type is abnormal. Please refresh the page and try again', '2024-03-04 16:16:31', 'English', 1);
INSERT INTO `config_i18n` VALUES (8168, '50134', 'en', 'The current order has been completed', '2024-03-04 16:16:32', 'English', 1);
INSERT INTO `config_i18n` VALUES (8169, '50135', 'en', 'The current order has been refunded', '2024-03-04 16:16:34', 'English', 1);
INSERT INTO `config_i18n` VALUES (8170, '50136', 'en', 'Order status is abnormal. Please refresh and try again', '2024-03-04 16:16:35', 'English', 1);
INSERT INTO `config_i18n` VALUES (8171, '50137', 'en', 'Error in obtaining order information', '2024-03-04 16:16:36', 'English', 1);
INSERT INTO `config_i18n` VALUES (8172, '50138', 'en', 'Payment failed', '2024-03-04 16:16:37', 'English', 1);
INSERT INTO `config_i18n` VALUES (8173, '50139', 'en', 'No payment found, please verify the information', '2024-03-04 16:16:39', 'English', 1);
INSERT INTO `config_i18n` VALUES (8174, '50140', 'en', 'This order is in a pending payment status and does not support refunds', '2024-03-04 16:16:40', 'English', 1);
INSERT INTO `config_i18n` VALUES (8175, '50141', 'en', 'The order was not successfully paid and refunds are not supported', '2024-03-04 16:16:42', 'English', 1);
INSERT INTO `config_i18n` VALUES (8176, '50142', 'en', 'Refund failed, please contact the administrator', '2024-03-04 16:16:43', 'English', 1);
INSERT INTO `config_i18n` VALUES (8177, '50143', 'en', 'Refund successful', '2024-03-04 16:16:44', 'English', 1);
INSERT INTO `config_i18n` VALUES (8178, '50144', 'en', 'Account does not exist', '2024-03-04 16:16:45', 'English', 1);
INSERT INTO `config_i18n` VALUES (8179, '50145', 'en', 'IP address restrictions', '2024-03-04 16:16:47', 'English', 1);
INSERT INTO `config_i18n` VALUES (8180, '50146', 'en', 'Content contains sensitive words', '2024-03-04 16:16:48', 'English', 1);
INSERT INTO `config_i18n` VALUES (8181, '50147', 'en', 'Incorrect phone number', '2024-03-04 16:16:49', 'English', 1);
INSERT INTO `config_i18n` VALUES (8182, '50148', 'en', '${1} transfer failed! The reason is that the user has already transferred the money', '2024-03-04 16:16:50', 'English', 1);
INSERT INTO `config_i18n` VALUES (8183, '50149', 'en', '${1} Transfer successful', '2024-03-04 16:16:52', 'English', 1);
INSERT INTO `config_i18n` VALUES (8184, '50150', 'en', '${1} Transfer failed ${2}', '2024-03-04 16:16:53', 'English', 1);
INSERT INTO `config_i18n` VALUES (8185, '50151', 'en', 'Transfer failed! Reason: ${1}', '2024-03-04 16:16:54', 'English', 1);
INSERT INTO `config_i18n` VALUES (8186, '50152', 'en', 'Transfer failure status code: ${1}', '2024-03-04 16:16:56', 'English', 1);
INSERT INTO `config_i18n` VALUES (8187, '50153', 'en', 'Transfer failed', '2024-03-04 16:16:57', 'English', 1);
INSERT INTO `config_i18n` VALUES (8188, '50154', 'en', 'Withdrawal information does not exist', '2024-03-04 16:16:58', 'English', 1);
INSERT INTO `config_i18n` VALUES (8189, '50155', 'en', 'Status error, transfer or refund has been made', '2024-03-04 16:16:59', 'English', 1);
INSERT INTO `config_i18n` VALUES (8190, '50156', 'en', 'You have been removed from the room and cannot join', '2024-03-04 16:17:01', 'English', 1);
INSERT INTO `config_i18n` VALUES (8191, '50157', 'en', 'Removing user failed, please try again later', '2024-03-04 16:17:02', 'English', 1);
INSERT INTO `config_i18n` VALUES (8192, '50158', 'en', 'Removal successful', '2024-03-04 16:17:03', 'English', 1);
INSERT INTO `config_i18n` VALUES (8193, '50159', 'en', 'Dismantling the room failed. Please try again later', '2024-03-04 16:17:04', 'English', 1);
INSERT INTO `config_i18n` VALUES (8194, '50160', 'en', 'Dissolution successful', '2024-03-04 16:17:06', 'English', 1);
INSERT INTO `config_i18n` VALUES (8195, '50161', 'en', 'There are currently scheduled services to be played, please complete them before publishing', '2024-03-04 16:17:07', 'English', 1);
INSERT INTO `config_i18n` VALUES (8196, '50162', 'en', 'Insufficient account balance', '2024-03-04 16:17:08', 'English', 1);
INSERT INTO `config_i18n` VALUES (8197, '50163', 'en', 'The current status does not allow cancellation', '2024-03-04 16:17:09', 'English', 1);
INSERT INTO `config_i18n` VALUES (8198, '50164', 'en', 'You haven\'t published any services for this game yet, so you can\'t grab orders', '2024-03-04 16:17:11', 'English', 1);
INSERT INTO `config_i18n` VALUES (8199, '50165', 'en', 'Order grabbing failed, the current order has been successfully matched', '2024-03-04 16:17:12', 'English', 1);
INSERT INTO `config_i18n` VALUES (8200, '50166', 'en', 'You have already snatched the order', '2024-03-04 16:17:13', 'English', 1);
INSERT INTO `config_i18n` VALUES (8201, '50167', 'en', 'The order has been successfully matched. Please go to my order to proceed with the operation', '2024-03-04 16:17:14', 'English', 1);
INSERT INTO `config_i18n` VALUES (8202, '50168', 'en', 'Failed to modify game category', '2024-03-04 16:17:16', 'English', 1);
INSERT INTO `config_i18n` VALUES (8203, '50169', 'en', 'The order you posted has been approved for review', '2024-03-04 16:17:17', 'English', 1);
INSERT INTO `config_i18n` VALUES (8204, '50170', 'en', 'The order you posted did not pass the review', '2024-03-04 16:17:18', 'English', 1);
INSERT INTO `config_i18n` VALUES (8205, '50171', 'en', 'There is illegal information in the content, please check and resubmit', '2024-03-04 16:17:19', 'English', 1);
INSERT INTO `config_i18n` VALUES (8206, '50172', 'en', 'The image contains illegal information. Please check and resubmit', '2024-03-04 16:17:21', 'English', 1);
INSERT INTO `config_i18n` VALUES (8207, '50173', 'en', 'Please enter the correct reward amount', '2024-03-04 16:17:22', 'English', 1);
INSERT INTO `config_i18n` VALUES (8208, '50174', 'en', 'Dynamic does not exist, please refresh and try again', '2024-03-04 16:17:23', 'English', 1);
INSERT INTO `config_i18n` VALUES (8209, '50175', 'en', 'You cannot reward your own updates', '2024-03-04 16:17:24', 'English', 1);
INSERT INTO `config_i18n` VALUES (8210, '50176', 'en', 'Insufficient points', '2024-03-04 16:17:26', 'English', 1);
INSERT INTO `config_i18n` VALUES (8211, '50177', 'zh', '路径不存在，请检查路径是否正确', '2024-03-04 16:21:36', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8212, '50178', 'zh', '数据库中已存在该记录', '2024-03-04 16:22:07', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8213, '50179', 'zh', '没有权限，请联系管理员授权', '2024-03-04 16:22:26', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8214, '50180', 'zh', '您不是会长，不支持本次操作', '2024-03-04 16:28:22', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8216, '50177', 'en', 'The path does not exist, please check if the path is correct', '2024-03-04 16:41:16', 'English', 1);
INSERT INTO `config_i18n` VALUES (8217, '50178', 'en', 'The record already exists in the database', '2024-03-04 16:41:17', 'English', 1);
INSERT INTO `config_i18n` VALUES (8218, '50179', 'en', 'No permission, please contact the administrator for authorization', '2024-03-04 16:41:18', 'English', 1);
INSERT INTO `config_i18n` VALUES (8219, '50180', 'en', 'You are not the president and do not support this operation', '2024-03-04 16:41:20', 'English', 1);
INSERT INTO `config_i18n` VALUES (8236, '50181', 'zh', '提现：${1}', '2024-03-06 09:43:40', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8237, '50182', 'zh', '微信提现：${1}，扣除金币：${2}，手续费：${3}', '2024-03-06 09:52:42', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8238, '50183', 'zh', '支付宝提现：${1}，扣除金币：${2}，手续费：${3}', '2024-03-06 09:54:04', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8239, '50181', 'en', 'Withdrawal: ${1}', '2024-03-06 10:03:02', 'English', 1);
INSERT INTO `config_i18n` VALUES (8240, '50182', 'en', 'WeChat withdrawal: ${1}, deducted coins: ${2}, handling fee: ${3}', '2024-03-06 10:03:03', 'English', 1);
INSERT INTO `config_i18n` VALUES (8241, '50183', 'en', 'Alipay withdrawal: ${1}, deduction of gold coins: ${2}, service charge: ${3}', '2024-03-06 10:03:05', 'English', 1);
INSERT INTO `config_i18n` VALUES (8242, '50184', 'zh', '[赠送礼物]${1}', '2024-03-06 10:47:57', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8243, '50185', 'zh', '赠送用户：${1},${2} 礼物', '2024-03-06 10:49:10', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8244, '50186', 'zh', '[收到礼物]${1}', '2024-03-06 10:51:34', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8245, '50187', 'zh', '收到用户：${1}，送来的 ${2} 礼物', '2024-03-06 10:52:17', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8246, '50188', 'zh', '陪陪收到礼物：${1}', '2024-03-06 10:54:30', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8247, '50189', 'zh', '公会陪陪：${1}，收到用户：${2},送来的 ${3} 礼物', '2024-03-06 10:55:30', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8248, '50184', 'en', '[Gifts] ${1}', '2024-03-06 10:59:09', 'English', 1);
INSERT INTO `config_i18n` VALUES (8249, '50185', 'en', 'Gifts to users: ${1}, ${2} gifts', '2024-03-06 10:59:10', 'English', 1);
INSERT INTO `config_i18n` VALUES (8250, '50186', 'en', '[Received Gift] ${1}', '2024-03-06 10:59:12', 'English', 1);
INSERT INTO `config_i18n` VALUES (8251, '50187', 'en', 'Received a ${1} gift from user: ${2}', '2024-03-06 10:59:13', 'English', 1);
INSERT INTO `config_i18n` VALUES (8252, '50188', 'en', 'Accompanying and receiving gifts: ${1}', '2024-03-06 10:59:14', 'English', 1);
INSERT INTO `config_i18n` VALUES (8253, '50189', 'en', 'Guild Companion: ${1}, Received User: ${2}, Sent ${3} Gift', '2024-03-06 10:59:15', 'English', 1);
INSERT INTO `config_i18n` VALUES (8254, '50001', 'jp', '不明な例外は、管理者にお問い合わせください', '2024-03-06 13:15:41', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8255, '50002', 'jp', 'ページング条件がNULLです', '2024-03-06 13:15:42', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8256, '50003', 'jp', 'レビューエントリ参照が空です', '2024-03-06 13:15:43', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8257, '50004', 'jp', 'オーダーは存在しません', '2024-03-06 13:15:44', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8258, '50005', 'jp', 'オーダーは存在しません。ページを更新して再試行してください', '2024-03-06 13:15:46', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8259, '50006', 'jp', 'オーダー進行中', '2024-03-06 13:15:47', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8260, '50007', 'jp', 'オーダー完了', '2024-03-06 13:15:48', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8261, '50008', 'jp', 'オーダー返金済み', '2024-03-06 13:15:49', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8262, '50009', 'jp', '現在の注文は進行中で、返金できません', '2024-03-06 13:15:51', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8263, '50010', 'jp', '現在の携帯番号は登録されています', '2024-03-06 13:15:52', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8264, '50011', 'jp', '認証コードが正しくありません', '2024-03-06 13:15:53', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8265, '50012', 'jp', '招待コードが正しくありません', '2024-03-06 13:15:54', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8266, '50013', 'jp', '招待コードユーザーは存在しません', '2024-03-06 13:15:56', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8267, '50014', 'jp', 'パスワードが正しくありません', '2024-03-06 13:15:57', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8268, '50015', 'jp', 'アカウントまたはパスワードが正しくありません', '2024-03-06 13:15:58', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8269, '50016', 'jp', 'アカウントがロックされました。管理者に連絡してください', '2024-03-06 13:15:59', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8270, '50017', 'jp', 'アカウントの検証に失敗しました。再試行を終了してください', '2024-03-06 13:16:01', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8271, '50018', 'jp', 'システムエラー、ページを更新して再試行してください', '2024-03-06 13:16:02', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8272, '50019', 'jp', '元のパスワードが正しくありません', '2024-03-06 13:16:03', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8273, '50020', 'jp', '元のパスワードが正しくありません', '2024-03-06 13:16:04', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8274, '50021', 'jp', '新しいパスワードを古いパスワードと同じにすることはできません', '2024-03-06 13:16:06', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8275, '50022', 'jp', 'ユーザーが存在しません', '2024-03-06 13:16:07', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8276, '50033', 'jp', '追加に失敗しました', '2024-03-06 13:16:08', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8277, '50034', 'jp', '追加成功', '2024-03-06 13:16:09', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8278, '50035', 'jp', '成功への関心', '2024-03-06 13:16:11', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8279, '50036', 'jp', 'フォロー解除成功', '2024-03-06 13:16:12', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8280, '50037', 'jp', 'システムがビジーなので、後で再試行してください', '2024-03-06 13:16:13', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8281, '50038', 'jp', '位置の取得に失敗しました', '2024-03-06 13:16:14', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8282, '50039', 'jp', 'ゲストが削除されました', '2024-03-06 13:16:15', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8283, '50040', 'jp', '足跡が削除されました', '2024-03-06 13:16:17', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8284, '50041', 'jp', 'ID番号がバインドされています', '2024-03-06 13:16:18', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8285, '50042', 'jp', 'ご記入いただいた情報に誤りがありましたので、ご確認の上、再度お試しください', '2024-03-06 13:16:19', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8286, '50043', 'jp', 'レビューする情報は存在しません', '2024-03-06 13:16:21', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8287, '50044', 'jp', 'ユーザウォレット情報は存在しません', '2024-03-06 13:16:30', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8288, '50045', 'jp', '支払いに成功しました', '2024-03-06 13:16:31', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8289, '50046', 'jp', '残高不足', '2024-03-06 13:16:33', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8290, '50047', 'jp', '開通成功', '2024-03-06 13:16:34', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8291, '50048', 'jp', '会員タイプ詳細は空です', '2024-03-06 13:16:36', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8292, '50049', 'jp', 'アカウント情報の取得に失敗しました。再試行を終了してください', '2024-03-06 13:16:37', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8293, '50050', 'jp', 'アカウントは閉鎖されているので、カスタマーサービスに連絡してください', '2024-03-06 13:16:38', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8294, '50051', 'jp', '携帯電話番号は他のアカウントにバインドされています', '2024-03-06 13:16:39', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8295, '50052', 'jp', '現在、携帯電話番号は他の微信に縛られている', '2024-03-06 13:16:41', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8296, '50053', 'jp', 'まず携帯番号のアカウントをバインドしてください', '2024-03-06 13:16:42', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8297, '50054', 'jp', '現在の携帯電話番号は他のアップルにバインドされています', '2024-03-06 13:16:43', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8298, '50055', 'jp', '携帯番号の取得に失敗しました', '2024-03-06 13:16:44', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8299, '50056', 'jp', '携帯番号の取得に成功しました', '2024-03-06 13:16:46', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8300, '50057', 'jp', 'アカウントは無効になっていますので、カスタマーサービスにお問い合わせください', '2024-03-06 13:16:47', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8301, '50058', 'jp', '未登録', '2024-03-06 13:16:48', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8302, '50059', 'jp', 'オブジェクトを空に変更', '2024-03-06 13:16:50', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8303, '50060', 'jp', 'ファイルのアップロードに失敗しました', '2024-03-06 13:16:51', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8304, '50061', 'jp', '招待コードを空にすることはできません', '2024-03-06 13:16:52', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8305, '50062', 'jp', '金額エラー、ページを更新して再試行してください', '2024-03-06 13:16:53', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8306, '50063', 'jp', '金額が間違っています。再入力してください', '2024-03-06 13:16:54', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8307, '50064', 'jp', 'キャッシュレコードは存在しません', '2024-03-06 13:16:56', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8308, '50065', 'jp', '携帯番号は存在しません', '2024-03-06 13:16:57', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8309, '50066', 'jp', '金貨が不足していますので、チャージしてください', '2024-03-06 13:16:58', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8310, '50067', 'jp', '携帯番号未登録', '2024-03-06 13:17:00', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8311, '50068', 'jp', '注文の取得に失敗しました', '2024-03-06 13:17:01', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8312, '50069', 'jp', '注文数が異常です。ページを更新して再試行してください', '2024-03-06 13:17:02', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8313, '50070', 'jp', '現在の注文は棚に置かれているか、システムレビューでは、注文はサポートされていません', '2024-03-06 13:17:03', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8314, '50071', 'jp', '注文は支払い済みですので、繰り返しクリックしないでください', '2024-03-06 13:17:05', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8315, '50072', 'jp', '0未満の数字を入力しないで、正しい引き出し金額を入力してください', '2024-03-06 13:17:06', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8316, '50073', 'jp', '入力金額が最低現金引き出し金額を満たしていない場合は、再入力してください', '2024-03-06 13:17:07', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8317, '50074', 'jp', 'ウィチャット現金引き出し入金コードをバインドしてください', '2024-03-06 13:17:08', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8318, '50075', 'jp', '入力金額が大きすぎて、${1}より大きくできません。再入力してください', '2024-03-06 13:17:10', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8319, '50076', 'jp', '金額が足りません、正しい金額を入力してください', '2024-03-06 13:17:11', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8320, '50077', 'jp', '現金化に成功しました。3営業日以内に入金されますので、お待ちください', '2024-03-06 13:17:12', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8321, '50078', 'jp', 'ログインに失敗しました', '2024-03-06 13:17:13', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8322, '50079', 'jp', '注文の生成に失敗しました。再注文してください', '2024-03-06 13:17:15', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8323, '50080', 'jp', '更新に失敗しました', '2024-03-06 13:17:16', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8324, '50081', 'jp', '更新に成功しました', '2024-03-06 13:17:17', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8325, '50082', 'jp', '記録に成功しました', '2024-03-06 13:17:18', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8326, '50083', 'jp', '記録に失敗しました', '2024-03-06 13:17:20', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8327, '50084', 'jp', '検索情報が空です', '2024-03-06 13:17:21', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8328, '50085', 'jp', 'パブリッシュに失敗しました', '2024-03-06 13:17:22', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8329, '50086', 'jp', '公開に成功しました', '2024-03-06 13:17:23', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8330, '50087', 'jp', 'まず実名認証を行ってください', '2024-03-06 13:17:25', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8331, '50088', 'jp', 'IDを削除するには空です', '2024-03-06 13:17:26', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8332, '50089', 'jp', '受注情報は存在しません', '2024-03-06 13:17:27', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8333, '50090', 'jp', 'レビュー済み', '2024-03-06 13:17:28', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8334, '50091', 'jp', '懸賞金が少なすぎる', '2024-03-06 13:17:30', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8335, '50092', 'jp', '懸賞金が多すぎる', '2024-03-06 13:17:31', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8336, '50093', 'jp', '金貨不足', '2024-03-06 13:17:32', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8337, '50094', 'jp', 'ゲーム情報が存在しません', '2024-03-06 13:17:33', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8338, '50095', 'jp', '「いいね」をキャンセルできませんでした', '2024-03-06 13:17:35', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8339, '50096', 'jp', '「いいね」をキャンセルしました。', '2024-03-06 13:17:36', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8340, '50097', 'jp', 'いいねを押して成功した', '2024-03-06 13:17:37', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8341, '50098', 'jp', 'いいねして失敗', '2024-03-06 13:17:38', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8342, '50099', 'jp', 'あなたはすでに評価しました', '2024-03-06 13:17:40', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8343, '50100', 'jp', '内容が要件を満たしていないので、チェックして再提出してください', '2024-03-06 13:17:41', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8344, '50101', 'jp', 'システムメニュー、削除できません', '2024-03-06 13:17:42', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8345, '50102', 'jp', 'まずサブメニューまたはボタンを削除してください', '2024-03-06 13:17:43', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8346, '50103', 'jp', 'システム管理者は削除できません', '2024-03-06 13:17:45', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8347, '50104', 'jp', '現在のユーザーは削除できません', '2024-03-06 13:17:46', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8348, '50105', 'jp', '分類可能な条件は空です', '2024-03-06 13:17:47', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8349, '50106', 'jp', 'ゲーム分類情報が存在しません', '2024-03-06 13:17:48', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8350, '50107', 'jp', 'ログイン成功', '2024-03-06 13:17:50', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8351, '50108', 'jp', 'このエンコーディングは既に存在しますので、繰り返し追加しないでください', '2024-03-06 13:17:51', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8352, '50109', 'jp', 'アップルアカウントの検証に失敗しました。再試行を終了してください', '2024-03-06 13:17:52', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8353, '50110', 'jp', '現在の携帯電話番号は他のアカウントにバインドされています', '2024-03-06 13:17:54', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8354, '50111', 'jp', 'サーバ内部エラー', '2024-03-06 13:17:55', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8355, '50112', 'jp', 'ゲスト削除に失敗しました', '2024-03-06 13:17:56', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8356, '50113', 'jp', '足跡の削除に失敗しました', '2024-03-06 13:17:57', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8357, '50114', 'jp', '実名認証を行っていない', '2024-03-06 13:17:59', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8358, '50115', 'jp', '改ページパラメータがNULLです', '2024-03-06 13:18:00', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8359, '50116', 'jp', '取得に失敗しました', '2024-03-06 13:18:01', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8360, '50117', 'jp', '取得に失敗しました、エラー', '2024-03-06 13:18:02', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8361, '50118', 'jp', 'メールの送信が頻繁すぎるので、1分後にもう一度試してください', '2024-03-06 13:18:04', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8362, '50119', 'jp', 'メールの送信が頻繁すぎるので、1時間後に再試行してください', '2024-03-06 13:18:05', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8363, '50120', 'jp', 'メールの送信が多すぎますので、明日もう一度試してください', '2024-03-06 13:18:06', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8364, '50121', 'jp', 'ショートメッセージの送信に失敗しました', '2024-03-06 13:18:08', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8365, '50122', 'jp', '認証コードの送信に失敗しました', '2024-03-06 13:18:09', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8366, '50123', 'jp', 'この組合番号は既に存在します', '2024-03-06 13:18:10', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8367, '50124', 'jp', 'ユーザーはすでに組合を持っている', '2024-03-06 13:18:11', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8368, '50125', 'jp', '入力された組合番号に誤りがありました。チェックしてから再度提出してください', '2024-03-06 13:18:13', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8369, '50126', 'jp', 'ギルドは存在しません。ギルド番号を確認してください', '2024-03-06 13:18:14', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8370, '50127', 'jp', 'クーポンの受け取りは終了しました', '2024-03-06 13:18:15', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8371, '50128', 'jp', '金額が足りませんので、チャージしてください', '2024-03-06 13:18:16', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8372, '50129', 'jp', '招待コードの記入ミス', '2024-03-06 13:18:18', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8373, '50130', 'jp', 'クーポン利用条件が満たされていない', '2024-03-06 13:18:19', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8374, '50131', 'jp', 'クーポンは存在しません', '2024-03-06 13:18:20', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8375, '50132', 'jp', 'オーダー数量がNULLです！オーダー生成に失敗しました', '2024-03-06 13:18:21', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8376, '50133', 'jp', '注文タイプが異常です。ページを更新して再試行してください', '2024-03-06 13:18:23', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8377, '50134', 'jp', '現在の注文が完了しました', '2024-03-06 13:18:24', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8378, '50135', 'jp', '現在の注文は返金されました', '2024-03-06 13:18:25', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8379, '50136', 'jp', 'オーダーの状態が異常です。リフレッシュ後に再試行してください', '2024-03-06 13:18:27', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8380, '50137', 'jp', '注文情報取得エラー', '2024-03-06 13:18:28', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8381, '50138', 'jp', '支払いに失敗しました', '2024-03-06 13:18:29', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8382, '50139', 'jp', '支払が照会されていません。情報を確認してください', '2024-03-06 13:18:30', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8383, '50140', 'jp', 'このオーダーは支払い保留状態であり、返金はサポートされていません', '2024-03-06 13:18:32', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8384, '50141', 'jp', 'このオーダーは返金をサポートせずに支払いに成功しました', '2024-03-06 13:18:33', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8385, '50142', 'jp', '返金に失敗しました。管理者に連絡してください', '2024-03-06 13:18:34', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8386, '50143', 'jp', '返金に成功しました', '2024-03-06 13:18:35', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8387, '50144', 'jp', 'アカウントは存在しません', '2024-03-06 13:18:37', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8388, '50145', 'jp', 'IPアドレス制限', '2024-03-06 13:18:38', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8389, '50146', 'jp', '内容には敏感語が含まれている', '2024-03-06 13:18:39', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8390, '50147', 'jp', '携帯番号が正しくありません', '2024-03-06 13:18:40', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8391, '50148', 'jp', '${1}振り替えに失敗しました！理由は、ユーザーが振り込まれたからです', '2024-03-06 13:18:43', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8392, '50149', 'jp', '${1}振り替えに成功しました', '2024-03-06 13:18:44', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8393, '50150', 'jp', '${1}振り替えに失敗しました${2}', '2024-03-06 13:18:46', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8394, '50151', 'jp', '振り替えに失敗しました！理由:${1}', '2024-03-06 13:18:47', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8395, '50152', 'jp', '振替失敗ステータスコード：${1}', '2024-03-06 13:18:48', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8396, '50153', 'jp', '振り替え失敗', '2024-03-06 13:18:50', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8397, '50154', 'jp', 'キャッシュ情報は存在しません', '2024-03-06 13:18:51', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8398, '50155', 'jp', 'ステータスエラー、振替済みまたは返金済み', '2024-03-06 13:18:52', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8399, '50156', 'jp', '部屋は削除されており、参加できません', '2024-03-06 13:18:53', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8400, '50157', 'jp', 'ユーザーの削除に失敗しました。後で再試行してください', '2024-03-06 13:18:55', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8401, '50158', 'jp', '削除に成功しました', '2024-03-06 13:18:56', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8402, '50159', 'jp', '部屋の解体に失敗しました。後で再試行してください', '2024-03-06 13:18:57', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8403, '50160', 'jp', '解散成功', '2024-03-06 13:18:58', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8404, '50161', 'jp', '現在プレイを約束しているサービスがありますので、完成してからリリースしてください', '2024-03-06 13:19:00', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8405, '50162', 'jp', 'アカウント残高が不足しています', '2024-03-06 13:19:01', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8406, '50163', 'jp', '現在の状態ではキャンセルは許可されていません', '2024-03-06 13:19:02', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8407, '50164', 'jp', 'あなたはまだこのゲームのサービスを発表していないので、注文を奪うことはできません', '2024-03-06 13:19:03', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8408, '50165', 'jp', '請求書を奪うことに失敗しました。現在の注文書は正常に照合されました', '2024-03-06 13:19:05', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8409, '50166', 'jp', 'あなたはすでに注文書を奪ったことがあります', '2024-03-06 13:19:06', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8410, '50167', 'jp', '注文書の照合に成功しました。私の注文書に行ってください。', '2024-03-06 13:19:07', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8411, '50168', 'jp', 'ゲーム分類の変更に失敗しました', '2024-03-06 13:19:09', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8412, '50169', 'jp', 'お客様が発行したオーダーレビューが合格しました', '2024-03-06 13:19:10', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8413, '50170', 'jp', 'お客様が発行したオーダーレビューが失敗しました', '2024-03-06 13:19:11', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8414, '50171', 'jp', 'コンテンツに違反情報があります。確認後に再送信してください', '2024-03-06 13:19:12', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8415, '50172', 'jp', '画像に違反情報があります。確認して再送信してください', '2024-03-06 13:19:14', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8416, '50173', 'jp', '正しい賞金額を入力してください', '2024-03-06 13:19:15', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8417, '50174', 'jp', '動的は存在しません。リフレッシュ後に再試行してください', '2024-03-06 13:19:16', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8418, '50175', 'jp', '自分の動きを見てはいけない', '2024-03-06 13:19:17', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8419, '50176', 'jp', '積分不足', '2024-03-06 13:19:19', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8420, '50177', 'jp', 'パスは存在しません。パスが正しいかどうかを確認してください', '2024-03-06 13:19:20', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8421, '50178', 'jp', 'データベースにはすでにレコードが存在します', '2024-03-06 13:19:21', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8422, '50179', 'jp', '権限がありません。管理者に権限を与えてください', '2024-03-06 13:19:22', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8423, '50180', 'jp', 'あなたは会長ではありません。今回の操作はサポートされていません。', '2024-03-06 13:19:24', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8424, '50181', 'jp', '現金化：${1}', '2024-03-06 13:19:25', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8425, '50182', 'jp', 'ウィチャット現金化：${1}、金貨控除：${2}、手数料：${3}', '2024-03-06 13:19:26', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8426, '50183', 'jp', 'アリペイ引き出し：${1}、金貨控除：${2}、手数料：${3}', '2024-03-06 13:19:27', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8427, '50184', 'jp', '[プレゼントを贈る]${1}', '2024-03-06 13:19:29', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8428, '50185', 'jp', 'プレゼントユーザー:${1}，${2}プレゼント', '2024-03-06 13:19:30', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8429, '50186', 'jp', '[プレゼントをもらう]${1}', '2024-03-06 13:19:31', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8430, '50187', 'jp', '受信ユーザー:${1}、送信された${2}プレゼント', '2024-03-06 13:19:33', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8431, '50188', 'jp', '付き添いでプレゼントをもらう:${1}', '2024-03-06 13:19:34', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8432, '50189', 'jp', 'ギルド付き添い：${1}、ユーザー：${2}、届いた${3}プレゼント', '2024-03-06 13:19:35', 'にほん', 1);
INSERT INTO `config_i18n` VALUES (8433, '50190', 'zh', '未查询到支付订单', '2024-03-06 15:51:26', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8434, '50191', 'zh', '该订单已支付，请核对后再进行支付', '2024-03-06 16:07:45', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8435, '50192', 'zh', 'PayPal 充值', '2024-03-06 20:15:44', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8436, '50193', 'zh', 'PayPal 充值：${1}，到账金额：${2}', '2024-03-06 20:19:29', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8437, '50194', 'zh', '该订单支付已失败，请重新进行充值', '2024-03-07 11:23:49', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8438, '50195', 'zh', 'Stripe 充值', '2024-03-07 13:48:36', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8439, '50196', 'zh', '订单不存在，请确认后再进行退款操作', '2024-03-07 18:01:42', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8440, '50197', 'zh', '订单未付款，不可以进行退款操作', '2024-03-07 18:02:35', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8441, '50198', 'zh', '订单付款失败，不支持退款操作', '2024-03-07 18:03:08', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8442, '50199', 'zh', '退款发生异常，请联系管理员', '2024-03-07 18:04:47', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8443, '50200', 'zh', '退款申请成功，请耐心等候', '2024-03-07 18:05:23', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8444, '50201', 'zh', 'email 账户不存在', '2024-03-08 10:53:42', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8445, '50202', 'zh', '验证码发送失败', '2024-03-08 13:23:46', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8446, '50203', 'zh', '【${1}】您的验证码为：', '2024-03-08 13:34:25', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8447, '50204', 'zh', '【${1}】您的验证码为：${2}，有效期5分钟。请勿泄露给他人，如非本人操作，请忽略', '2024-03-08 13:37:16', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8448, '50205', 'zh', '验证码发送成功', '2024-03-08 13:39:04', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8449, '50206', 'zh', '邮箱或密码不能为空', '2024-03-08 13:53:37', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8450, '50207', 'zh', '验证码不能为空', '2024-03-08 13:54:12', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8451, '50208', 'zh', '无效验证码，请重新获取', '2024-03-08 13:55:25', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8452, '50209', 'zh', '该邮箱账户已注册', '2024-03-08 13:56:15', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8453, '50210', 'zh', '注册成功', '2024-03-08 13:56:39', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8454, '50211', 'zh', '注册失败，请联系管理员', '2024-03-08 13:57:00', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8455, '50212', 'zh', '账户不存在，请先进行注册', '2024-03-08 14:28:12', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8456, '50213', 'zh', '邮箱或密码错误', '2024-03-08 14:31:34', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8457, '50214', 'zh', '验证码错误', '2024-03-08 14:38:55', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8458, '50215', 'zh', '密码重置成功', '2024-03-08 14:40:35', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8459, '50216', 'zh', '短信发送过于频繁，请一分钟后再试', '2024-03-08 17:49:38', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8460, '50217', 'zh', '短信发送过于频繁，请一小时后再试', '2024-03-08 17:49:55', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8461, '50218', 'zh', '短信发送过于频繁，请明天再试', '2024-03-08 17:50:28', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8462, '50219', 'zh', '短信发送失败', '2024-03-08 17:51:00', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8463, '50220', 'zh', '短信发送成功', '2024-03-08 17:59:31', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8464, '50221', 'zh', '错误密码', '2024-03-08 18:03:33', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8465, '50222', 'zh', '账号不存在', '2024-03-08 18:03:52', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8466, '50223', 'zh', '余额不足', '2024-03-08 18:04:02', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8467, '50224', 'zh', 'IP地址限制', '2024-03-08 18:04:12', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8468, '50225', 'zh', '内容含有敏感词', '2024-03-08 18:04:22', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8469, '50226', 'zh', '手机号码不正确', '2024-03-08 18:04:47', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8470, '50227', 'zh', '【${1}】验证码: ${2}，您正在执行找回密码操作，10分钟内有效，如非您本人操作，可忽略本条消息', '2024-03-11 09:10:11', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8471, '50228', 'zh', '【${1}】验证码: ${2}，您正在执行绑定手机号操作，10分钟内有效，如非您本人操作，可忽略本条消息', '2024-03-11 09:10:37', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8472, '50229', 'zh', '【${1}】验证码: ${2}，此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息', '2024-03-11 09:11:16', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8473, '50230', 'zh', '【${1}】您的店铺因违规操作已被封禁，请联系平台客服', '2024-08-05 17:54:38', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8474, '50238', 'zh', '【${1}】您有 ${2}，条未读消息，赶快上线查看吧', '2024-03-11 17:15:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8478, '50239', 'zh', '【${1}】您好，您有一个订单请尽快处理，原因：${2}', '2024-03-11 17:15:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8479, '50240', 'zh', '【${1}】客户名称:${2}。下单时间：${3},订单服务类目：${4},具体金额：${5}金币，请您尽快上线接单，完成订单。', '2024-03-11 17:15:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8480, '50241', 'zh', '收益不足，请重新输入', '2024-03-11 17:15:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8481, '50242', 'zh', '收益充值钻石', '2024-03-11 17:15:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8482, '50243', 'zh', '扣除收益:${1},到账钻石:${2}', '2024-03-11 17:15:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8483, '50244', 'zh', '一级佣金邀请开通会员完成：${1}', '2024-03-11 17:15:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8484, '50245', 'zh', '一级佣金邀请开通会员完成，到账金额：${1}', '2024-03-11 17:15:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8485, '50246', 'zh', '二级佣金邀请开通会员完成：${1}', '2024-03-11 17:15:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8486, '50247', 'zh', '二级佣金邀请开通会员完成，到账金额：${1}', '2024-03-11 17:15:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8487, '50248', 'zh', '您已经领取过了', '2024-03-11 17:15:20', '简体中文', 1);
INSERT INTO `config_i18n` VALUES (8488, NULL, NULL, NULL, '2024-08-14 10:28:27', NULL, NULL);

-- ----------------------------
-- Table structure for consortia
-- ----------------------------
DROP TABLE IF EXISTS `consortia`;
CREATE TABLE `consortia`  (
  `consortia_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '公会id',
  `consortia_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公会名称',
  `consortia_img` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公会图片',
  `consortia_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公会编号',
  `consortia_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '公会公告',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '会长id',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`consortia_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 26 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of consortia
-- ----------------------------

-- ----------------------------
-- Table structure for consortia_apply
-- ----------------------------
DROP TABLE IF EXISTS `consortia_apply`;
CREATE TABLE `consortia_apply`  (
  `consortia_apply_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '公会申请id',
  `consortia_id` int(11) NULL DEFAULT NULL COMMENT '公会id',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态 1待审核 2同意  3拒绝',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批内容',
  `classify` int(11) NULL DEFAULT NULL COMMENT '分类 1申请 2退出',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`consortia_apply_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 121 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of consortia_apply
-- ----------------------------

-- ----------------------------
-- Table structure for consult_chat
-- ----------------------------
DROP TABLE IF EXISTS `consult_chat`;
CREATE TABLE `consult_chat`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `chat_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息编码（业务键）',
  `consult_id` bigint(20) NOT NULL COMMENT '问诊ID',
  `consult_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '问诊编码（冗余）',
  `sender_user_id` bigint(20) NOT NULL COMMENT '发送者用户ID',
  `sender_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送者姓名',
  `receiver_user_id` bigint(20) NOT NULL COMMENT '接收者用户ID',
  `receiver_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接收者姓名',
  `content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息内容',
  `message_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '消息类型：1文本 2图片 3语音 4视频',
  `read_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '已读状态：0未读 1已读',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_chat_code`(`chat_code`) USING BTREE,
  INDEX `idx_consult_time`(`consult_id`, `create_time`) USING BTREE,
  INDEX `idx_sender`(`sender_user_id`) USING BTREE,
  INDEX `idx_receiver`(`receiver_user_id`) USING BTREE,
  INDEX `idx_receiver_read`(`receiver_user_id`, `read_status`, `consult_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '医患问诊文字聊天' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of consult_chat
-- ----------------------------

-- ----------------------------
-- Table structure for consultation
-- ----------------------------
DROP TABLE IF EXISTS `consultation`;
CREATE TABLE `consultation`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '问诊ID',
  `consult_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '问诊编码（业务键）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '症状描述',
  `symptom_summary` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '症状摘要（列表展示）',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1分析中 2已诊断 3已预约 4已完成',
  `conclusion` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'AI 诊断结论',
  `reliability` int(11) NULL DEFAULT NULL COMMENT '可靠性百分比 0-100',
  `analysis` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '症状分析（HTML/文本）',
  `risk_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'low' COMMENT '风险等级：low/medium/high',
  `advice` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '健康建议',
  `book_doctor_id` bigint(20) NULL DEFAULT NULL COMMENT '预约医生ID',
  `book_schedule_id` bigint(20) NULL DEFAULT NULL COMMENT '预约排班ID',
  `book_time` datetime(0) NULL DEFAULT NULL COMMENT '预约时间',
  `complete_time` datetime(0) NULL DEFAULT NULL COMMENT '医生完成时间',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联商城订单号',
  `pay_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '应付挂号费',
  `pay_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '支付状态：0无需/未发起 1待支付 2已支付 3已取消',
  `commission_rate` decimal(5, 2) NULL DEFAULT NULL COMMENT '入账时医生实得比例快照',
  `doctor_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '医生应得金额',
  `platform_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '平台佣金金额',
  `settle_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '结算状态：0未入账 1可提现 2已结算',
  `settle_time` datetime(0) NULL DEFAULT NULL COMMENT '入账/可提现时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_consult_code`(`consult_code`) USING BTREE,
  INDEX `idx_user_time`(`user_id`, `create_time`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_order_no`(`order_no`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'AI 问诊记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of consultation
-- ----------------------------

-- ----------------------------
-- Table structure for consultation_ai_config
-- ----------------------------
DROP TABLE IF EXISTS `consultation_ai_config`;
CREATE TABLE `consultation_ai_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '配置键（业务键）',
  `config_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '配置名称',
  `config_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '配置值',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注说明',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_config_key`(`config_key`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'AI 问诊参数配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of consultation_ai_config
-- ----------------------------
INSERT INTO `consultation_ai_config` VALUES (1, 'ai_enabled', 'AI 问诊开关', 'true', 'true=启用规则引擎占位，false=返回固定提示', '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `consultation_ai_config` VALUES (2, 'default_greeting', 'AI 问候语', '您好，我是AI健康助手。请描述您的症状，我会为您提供初步健康建议。', 'chat 页首条消息', '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `consultation_ai_config` VALUES (3, 'reliability_base', '默认可靠性基准', '85', '无匹配规则时的可靠性百分比', '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `consultation_ai_config` VALUES (4, 'risk_high_keywords', '高风险关键词', '胸痛,呼吸困难,昏迷,大出血', '逗号分隔，命中则 risk_level=high', '2026-08-12 14:04:18', '2026-08-12 14:04:18');

-- ----------------------------
-- Table structure for consultation_drug
-- ----------------------------
DROP TABLE IF EXISTS `consultation_drug`;
CREATE TABLE `consultation_drug`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `consult_id` bigint(20) NOT NULL COMMENT '问诊ID',
  `drug_id` bigint(20) NOT NULL COMMENT '药品ID',
  `usage` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '本次推荐用法（可覆盖药品库默认值）',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_consult`(`consult_id`) USING BTREE,
  INDEX `idx_drug`(`drug_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 49 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '问诊推荐药品' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of consultation_drug
-- ----------------------------

-- ----------------------------
-- Table structure for coupon
-- ----------------------------
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
  `coupon_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '优惠券编码（业务键）',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '优惠券名称',
  `amount` decimal(10, 2) NOT NULL COMMENT '抵扣金额',
  `min_order_amount` decimal(10, 2) NOT NULL COMMENT '最低订单金额',
  `valid_start` datetime(0) NOT NULL COMMENT '有效期开始',
  `valid_end` datetime(0) NOT NULL COMMENT '有效期结束',
  `total_count` int(11) NOT NULL DEFAULT 0 COMMENT '发放总量，0不限',
  `used_count` int(11) NOT NULL DEFAULT 0 COMMENT '已使用数量',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 2停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_coupon_code`(`coupon_code`) USING BTREE,
  INDEX `idx_name`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '优惠券模板' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of coupon
-- ----------------------------

-- ----------------------------
-- Table structure for device_binding
-- ----------------------------
DROP TABLE IF EXISTS `device_binding`;
CREATE TABLE `device_binding`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '绑定ID',
  `binding_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '绑定编码（业务键）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `model_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '型号编码',
  `model_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '型号名称（冗余）',
  `device_sn` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '设备SN码',
  `device_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '设备类型',
  `device_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设备展示名',
  `online_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '在线：0离线 1在线',
  `last_report_time` datetime(0) NULL DEFAULT NULL COMMENT '最后上报时间',
  `last_measure_value` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最后测量值',
  `last_measure_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最后测量状态',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '绑定状态：1有效 2已解绑',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_binding_code`(`binding_code`) USING BTREE,
  UNIQUE INDEX `uk_device_sn`(`device_sn`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_device_type`(`device_type`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'IoT设备绑定' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of device_binding
-- ----------------------------

-- ----------------------------
-- Table structure for device_model
-- ----------------------------
DROP TABLE IF EXISTS `device_model`;
CREATE TABLE `device_model`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '型号ID',
  `model_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '型号编码（业务键）',
  `model_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '型号名称',
  `device_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '设备类型：blood_pressure/blood_sugar/wristband',
  `brand` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '品牌',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 2停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_model_code`(`model_code`) USING BTREE,
  INDEX `idx_device_type`(`device_type`) USING BTREE,
  INDEX `idx_model_name`(`model_name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'IoT设备型号' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of device_model
-- ----------------------------

-- ----------------------------
-- Table structure for doctor
-- ----------------------------
DROP TABLE IF EXISTS `doctor`;
CREATE TABLE `doctor`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '医生ID',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `doctor_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '医生编码（业务键）',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '职称',
  `dept` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '科室/机构',
  `specialty` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '擅长领域',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像（文件路径，由 File Upload 上传）',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '绑定App用户ID（一人一档）',
  `consult_fee` decimal(10, 2) NULL DEFAULT NULL COMMENT '挂号费（元）；NULL=用全局默认，0=免费',
  `commission_rate` decimal(5, 2) NULL DEFAULT NULL COMMENT '医生实得比例（0~1）；NULL=用全局默认',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 2停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_doctor_code`(`doctor_code`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id`) USING BTREE,
  INDEX `idx_name`(`name`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '社区医生' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of doctor
-- ----------------------------

-- ----------------------------
-- Table structure for doctor_leave
-- ----------------------------
DROP TABLE IF EXISTS `doctor_leave`;
CREATE TABLE `doctor_leave`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `leave_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '业务编码',
  `doctor_id` bigint(20) NOT NULL COMMENT '医生ID',
  `leave_date` date NOT NULL COMMENT '休息/停诊日期',
  `leave_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1全天 2指定时段',
  `slot_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '时段编码如09:00，全天时为空',
  `reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原因：请假/休息/停诊等',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1有效 2取消',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_leave_code`(`leave_code`) USING BTREE,
  INDEX `idx_doctor_date`(`doctor_id`, `leave_date`, `status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '医生休息/停诊' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of doctor_leave
-- ----------------------------

-- ----------------------------
-- Table structure for doctor_schedule
-- ----------------------------
DROP TABLE IF EXISTS `doctor_schedule`;
CREATE TABLE `doctor_schedule`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '排班ID',
  `schedule_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '排班编码（业务键）',
  `doctor_id` bigint(20) NOT NULL COMMENT '医生ID',
  `slot_date` date NOT NULL COMMENT '排班日期',
  `start_time` time(0) NOT NULL COMMENT '开始时间',
  `end_time` time(0) NOT NULL COMMENT '结束时间',
  `slot_label` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '展示时段文案，如今天 09:00-10:00',
  `capacity` int(11) NOT NULL DEFAULT 1 COMMENT '可预约名额',
  `booked_count` int(11) NOT NULL DEFAULT 0 COMMENT '已预约数',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1可预约 2已满 3停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_schedule_code`(`schedule_code`) USING BTREE,
  INDEX `idx_doctor_date`(`doctor_id`, `slot_date`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '医生排班时段' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of doctor_schedule
-- ----------------------------

-- ----------------------------
-- Table structure for drug
-- ----------------------------
DROP TABLE IF EXISTS `drug`;
CREATE TABLE `drug`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '药品ID',
  `drug_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '药品编码（业务键）',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '药品名称',
  `usage` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用法用量',
  `indication` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '适应症',
  `notes` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '注意事项',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 2停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_drug_code`(`drug_code`) USING BTREE,
  INDEX `idx_name`(`name`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '药品库' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of drug
-- ----------------------------
INSERT INTO `drug` VALUES (1, 'DR001', '布洛芬缓释胶囊', '口服，一次1粒，一日2次，饭后服用', '缓解轻中度疼痛、发热', '对 NSAIDs 过敏者禁用，不宜长期大量使用', 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `drug` VALUES (2, 'DR002', '复方氨酚烷胺片', '口服，一次1片，一日2次', '普通感冒引起的发热、头痛、鼻塞', '肝肾功能不全者慎用', 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `drug` VALUES (3, 'DR003', '氨溴索口服液', '口服，一次10ml，一日3次', '急慢性支气管炎引起的痰液粘稠', '孕妇及哺乳期妇女遵医嘱', 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `drug` VALUES (4, 'DR004', '硝苯地平缓释片', '口服，一次1片，一日1次', '高血压、心绞痛', '需定期监测血压，不可自行停药', 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');

-- ----------------------------
-- Table structure for fast_order
-- ----------------------------
DROP TABLE IF EXISTS `fast_order`;
CREATE TABLE `fast_order`  (
  `fast_order_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '快速越玩id',
  `game_id` int(11) NULL DEFAULT NULL COMMENT '游戏id',
  `service_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '服务类型',
  `sex` int(11) NULL DEFAULT NULL COMMENT '性别要求',
  `money` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单价区间',
  `skill` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '技能水平',
  `location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '期望TA擅长的位置',
  `hero` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '期望TA擅长的英雄',
  `order_level` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '期望Ta包上分段位',
  `my_level` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '玩家当前段位',
  `my_system` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '玩家系统',
  `my_area` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '玩家大区',
  `num` int(11) NULL DEFAULT NULL COMMENT '约完局数',
  `order_taking_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '陪玩时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `status` int(11) NULL DEFAULT NULL COMMENT '1发起中 2匹配成功  3取消约玩',
  `orders_user_id` int(11) NULL DEFAULT NULL COMMENT '接单用户id',
  `orders_id` int(11) NULL DEFAULT NULL COMMENT '订单id',
  `fast_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '约玩费用',
  PRIMARY KEY (`fast_order_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 225 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fast_order
-- ----------------------------

-- ----------------------------
-- Table structure for fast_order_take
-- ----------------------------
DROP TABLE IF EXISTS `fast_order_take`;
CREATE TABLE `fast_order_take`  (
  `fast_order_take_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '快速约玩接单记录id',
  `fast_order_id` int(11) NULL DEFAULT NULL COMMENT '快速约玩id',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接单文字',
  `voice` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接单语音',
  `sec` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `user_id` int(11) NULL DEFAULT NULL COMMENT '接单用户id',
  `status` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '1待确认 2接单成功 3已取消',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接单时间',
  PRIMARY KEY (`fast_order_take_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 155 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fast_order_take
-- ----------------------------

-- ----------------------------
-- Table structure for game
-- ----------------------------
DROP TABLE IF EXISTS `game`;
CREATE TABLE `game`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '游戏id',
  `game_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '游戏名称',
  `status` int(2) NULL DEFAULT NULL COMMENT '0启用1删除\r\n',
  `game_img` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '游戏图分类图片',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改时间',
  `game_type` varchar(5) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '1.手游 2.端游 3.语音 4.电影',
  `sort` int(11) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of game
-- ----------------------------

-- ----------------------------
-- Table structure for gift
-- ----------------------------
DROP TABLE IF EXISTS `gift`;
CREATE TABLE `gift`  (
  `gift_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '礼物id',
  `gift_img` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '礼物图片',
  `gift_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '礼物名称',
  `gift_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '礼物价格',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态',
  `sort` int(11) NULL DEFAULT NULL COMMENT '排序',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`gift_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of gift
-- ----------------------------

-- ----------------------------
-- Table structure for gift_user
-- ----------------------------
DROP TABLE IF EXISTS `gift_user`;
CREATE TABLE `gift_user`  (
  `gift_user_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '用户礼物id',
  `gift_id` int(11) NULL DEFAULT NULL COMMENT '礼物id',
  `gift_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '礼物名称',
  `gift_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '礼物金额',
  `gift_img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '礼物图片',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `send_user_id` int(11) NULL DEFAULT NULL COMMENT '赠送用户id',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '时间',
  `user_money` decimal(10, 2) NULL DEFAULT NULL,
  `consortia_rate` decimal(10, 2) NULL DEFAULT NULL,
  `consortia_user_id` int(11) NULL DEFAULT NULL,
  `ping_money` decimal(10, 2) NULL DEFAULT NULL,
  PRIMARY KEY (`gift_user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 358 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of gift_user
-- ----------------------------

-- ----------------------------
-- Table structure for good_talk
-- ----------------------------
DROP TABLE IF EXISTS `good_talk`;
CREATE TABLE `good_talk`  (
  `good_talk_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '点赞id',
  `talk_id` int(11) NULL DEFAULT NULL COMMENT '动态id',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `create_time` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`good_talk_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 522 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of good_talk
-- ----------------------------

-- ----------------------------
-- Table structure for group_buy
-- ----------------------------
DROP TABLE IF EXISTS `group_buy`;
CREATE TABLE `group_buy`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `activity_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '活动编码（业务键）',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '活动名称',
  `type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'group' COMMENT '类型：group拼团 seckill秒杀',
  `product_id` bigint(20) NULL DEFAULT NULL COMMENT '关联商品ID',
  `product_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品编码（冗余）',
  `product_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品名称（冗余）',
  `image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图',
  `original_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '原价/划线价',
  `group_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '拼团价',
  `seckill_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '秒杀价',
  `group_size` int(11) NOT NULL DEFAULT 2 COMMENT '成团人数',
  `seckill_total` int(11) NOT NULL DEFAULT 0 COMMENT '秒杀总量',
  `seckill_sold` int(11) NOT NULL DEFAULT 0 COMMENT '秒杀已售',
  `sold` int(11) NOT NULL DEFAULT 0 COMMENT '已拼/已售数量',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1进行中 2已结束',
  `start_time` datetime(0) NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime(0) NULL DEFAULT NULL COMMENT '结束时间',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_activity_code`(`activity_code`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_name`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '拼团/秒杀活动' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of group_buy
-- ----------------------------

-- ----------------------------
-- Table structure for group_member
-- ----------------------------
DROP TABLE IF EXISTS `group_member`;
CREATE TABLE `group_member`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '成员记录ID',
  `group_buy_id` bigint(20) NOT NULL COMMENT '拼团活动ID',
  `activity_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '活动编码（冗余）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户昵称（冗余）',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户头像（冗余）',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联订单号',
  `mall_order_id` bigint(20) NULL DEFAULT NULL COMMENT '关联订单ID',
  `is_leader` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否团长：0否 1是',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态：0待支付 1已参团 2已成团',
  `join_time` datetime(0) NULL DEFAULT NULL COMMENT '参团时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_group_buy_id`(`group_buy_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_order_no`(`order_no`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '拼团成员' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of group_member
-- ----------------------------

-- ----------------------------
-- Table structure for growth_log
-- ----------------------------
DROP TABLE IF EXISTS `growth_log`;
CREATE TABLE `growth_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '流水ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `growth_value` int(11) NOT NULL DEFAULT 0 COMMENT '变动成长值',
  `source_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '来源类型：order_confirm等',
  `source_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '来源业务ID（如订单号）',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_source`(`source_type`, `source_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '成长值流水' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of growth_log
-- ----------------------------

-- ----------------------------
-- Table structure for health_profile
-- ----------------------------
DROP TABLE IF EXISTS `health_profile`;
CREATE TABLE `health_profile`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '档案ID',
  `profile_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '档案编码（业务键）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '姓名',
  `age` int(11) NULL DEFAULT NULL COMMENT '年龄',
  `gender` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '性别：男/女',
  `blood_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '血型',
  `height` decimal(5, 2) NULL DEFAULT NULL COMMENT '身高(cm)',
  `weight` decimal(5, 2) NULL DEFAULT NULL COMMENT '体重(kg)',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `allergies` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '过敏史',
  `chronic_diseases` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '慢性病史JSON数组',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_profile_code`(`profile_code`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id`) USING BTREE,
  INDEX `idx_name`(`name`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '健康档案' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of health_profile
-- ----------------------------

-- ----------------------------
-- Table structure for health_record
-- ----------------------------
DROP TABLE IF EXISTS `health_record`;
CREATE TABLE `health_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `record_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '记录编码（业务键）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `metric_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '指标类型：blood_pressure/blood_sugar/heart_rate/sleep',
  `value` decimal(10, 2) NULL DEFAULT NULL COMMENT '数值（非血压类）',
  `systolic` int(11) NULL DEFAULT NULL COMMENT '收缩压',
  `diastolic` int(11) NULL DEFAULT NULL COMMENT '舒张压',
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位',
  `record_time` datetime(0) NOT NULL COMMENT '测量时间',
  `source` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'manual' COMMENT '来源：manual/device',
  `device_binding_id` bigint(20) NULL DEFAULT NULL COMMENT '设备绑定ID',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'normal' COMMENT '状态：normal/high/low',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_record_code`(`record_code`) USING BTREE,
  INDEX `idx_user_metric_time`(`user_id`, `metric_type`, `record_time`) USING BTREE,
  INDEX `idx_record_time`(`record_time`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 26 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '健康数据记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of health_record
-- ----------------------------

-- ----------------------------
-- Table structure for help_article
-- ----------------------------
DROP TABLE IF EXISTS `help_article`;
CREATE TABLE `help_article`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `article_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文章编码（业务键）',
  `category_id` bigint(20) NOT NULL COMMENT '分类ID',
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类名称（冗余）',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '正文（富文本）',
  `is_hot` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否热门：0否 1是',
  `views` int(11) NOT NULL DEFAULT 0 COMMENT '浏览量',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1已发布 2草稿 3下架',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_help_article_code`(`article_code`) USING BTREE,
  INDEX `idx_category_id`(`category_id`) USING BTREE,
  INDEX `idx_title`(`title`) USING BTREE,
  INDEX `idx_is_hot`(`is_hot`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '帮助文章' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_article
-- ----------------------------
INSERT INTO `help_article` VALUES (1, 'FAQ004', 1, '支付/退款', '食堂订餐可以取消吗？', '<p>可以。食堂订单在<strong>待使用</strong>状态下，可在取餐开始前 <strong>N 小时</strong>取消（默认 <strong>2 小时</strong>，以管理端「食堂取消规则」配置为准）。</p><p><strong>如何取消：</strong>进入「我的订单」→ 选择对应食堂订单 →「取消订单」。</p><p><strong>取消结果：</strong>全额退款，订单变为已取消，并发送消息通知。</p><p><strong>不可取消：</strong>已超过取消截止时间，或订单已核销/已完成。</p>', 1, 13, 4, 1, '2026-08-20 15:37:06', '2026-09-11 15:25:39');
INSERT INTO `help_article` VALUES (3, 'FAQ001', 4, '健康数据', '如何绑定家人健康档案？', '<p>进入「健康档案」-「家属健康」，输入家属手机号发起绑定请求，对方在消息中心确认即可。</p>', 1, 16, 1, 1, '2026-08-28 09:41:48', '2026-09-21 15:26:50');
INSERT INTO `help_article` VALUES (4, 'FAQ002', 4, '健康数据', '如何绑定智能血压计/血糖仪？', '<p>进入「智能设备」页面，点击添加设备，按提示完成蓝牙配对或扫码绑定。</p>', 1, 8, 2, 1, '2026-08-28 09:41:48', '2026-09-21 15:26:51');
INSERT INTO `help_article` VALUES (5, 'FAQ003', 5, '活动/预约', '如何报名社区活动？', '<p>在首页或「社区活动」列表中选择活动，点击「立即报名」即可。</p>', 1, 7, 3, 1, '2026-08-28 09:41:48', '2026-09-11 15:25:37');

-- ----------------------------
-- Table structure for help_category
-- ----------------------------
DROP TABLE IF EXISTS `help_category`;
CREATE TABLE `help_category`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类编码（业务键）',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类名称',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标名',
  `color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标背景色',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 2停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_help_category_code`(`category_code`) USING BTREE,
  INDEX `idx_name`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '帮助分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_category
-- ----------------------------
INSERT INTO `help_category` VALUES (1, 'account', '账户问题', '/static/help/account.png', '#2979FF', 1, 1, '2026-08-28 09:41:48', '2026-08-31 09:51:35');
INSERT INTO `help_category` VALUES (2, 'pay', '支付/退款', '/static/help/pay.png', '#1DB954', 2, 1, '2026-08-20 15:37:06', '2026-08-31 09:51:34');
INSERT INTO `help_category` VALUES (3, 'order', '订单/物流', '/static/help/order.png', '#FF6B00', 3, 1, '2026-08-28 09:41:48', '2026-08-31 09:35:10');
INSERT INTO `help_category` VALUES (4, 'health', '健康数据', '/static/help/health.png', '#FF4444', 4, 1, '2026-08-28 09:41:48', '2026-08-31 09:35:10');
INSERT INTO `help_category` VALUES (5, 'activity', '活动/预约', '/static/help/activity.png', '#9C27B0', 5, 1, '2026-08-28 09:41:48', '2026-08-31 09:35:10');
INSERT INTO `help_category` VALUES (6, 'other', '其他问题', '/static/help/other.png', '#909399', 6, 1, '2026-08-28 09:41:48', '2026-08-31 09:35:10');

-- ----------------------------
-- Table structure for help_classify
-- ----------------------------
DROP TABLE IF EXISTS `help_classify`;
CREATE TABLE `help_classify`  (
  `help_classify_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '帮助中心分类',
  `help_classify_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类名称',
  `sort` int(11) NULL DEFAULT NULL COMMENT '排序',
  `parent_id` int(11) NULL DEFAULT NULL COMMENT '上级id',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`help_classify_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_classify
-- ----------------------------
INSERT INTO `help_classify` VALUES (6, '注册&&登录问题', 0, NULL, '2022-06-20 10:20:33');
INSERT INTO `help_classify` VALUES (8, '实名认证', 1, NULL, '2022-06-20 10:20:41');
INSERT INTO `help_classify` VALUES (9, '发布版&&删除服务', 2, NULL, '2022-06-20 10:21:06');

-- ----------------------------
-- Table structure for help_word
-- ----------------------------
DROP TABLE IF EXISTS `help_word`;
CREATE TABLE `help_word`  (
  `help_word_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '帮助文档id',
  `help_word_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '帮助标题',
  `help_word_content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '帮助文档内容',
  `help_classify_id` int(11) NULL DEFAULT NULL COMMENT '帮助分类id',
  `sort` int(11) NULL DEFAULT NULL COMMENT '排序',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`help_word_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_word
-- ----------------------------
INSERT INTO `help_word` VALUES (3, '已报名的活动可以取消吗', '可以，需要扣除百分之20', 3, 1, '2020-12-12 12:12:12');

-- ----------------------------
-- Table structure for hot_search_keyword
-- ----------------------------
DROP TABLE IF EXISTS `hot_search_keyword`;
CREATE TABLE `hot_search_keyword`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `keyword` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '热搜词',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 2停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_keyword`(`keyword`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '热搜词' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of hot_search_keyword
-- ----------------------------
INSERT INTO `hot_search_keyword` VALUES (1, '社区活动', 1, 1, '2026-08-28 09:41:48', '2026-09-10 14:50:32');
INSERT INTO `hot_search_keyword` VALUES (2, '健康资讯', 2, 1, '2026-08-28 09:41:48', '2026-09-10 14:50:33');
INSERT INTO `hot_search_keyword` VALUES (3, '志愿服务', 3, 1, '2026-08-28 09:41:48', '2026-09-10 14:50:37');

-- ----------------------------
-- Table structure for invite
-- ----------------------------
DROP TABLE IF EXISTS `invite`;
CREATE TABLE `invite`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '邀请者id',
  `invitee_user_id` int(11) NULL DEFAULT NULL COMMENT '被邀请者id',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '收益',
  `create_time` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `money_type` int(1) NULL DEFAULT NULL COMMENT '1会员2陪玩',
  `state` int(11) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1618 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '邀请信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of invite
-- ----------------------------

-- ----------------------------
-- Table structure for invite_money
-- ----------------------------
DROP TABLE IF EXISTS `invite_money`;
CREATE TABLE `invite_money`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '收益钱包id',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `money_sum` decimal(10, 2) NULL DEFAULT NULL COMMENT '总获取收益',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '当前金额',
  `cash_out` decimal(10, 2) NULL DEFAULT NULL COMMENT '累计提现',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 135 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of invite_money
-- ----------------------------

-- ----------------------------
-- Table structure for job_application
-- ----------------------------
DROP TABLE IF EXISTS `job_application`;
CREATE TABLE `job_application`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '投递ID',
  `job_id` bigint(20) NOT NULL COMMENT '岗位ID',
  `job_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '岗位编码（冗余）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户姓名',
  `user_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户手机号',
  `intro` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '自我介绍/简历摘要',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1已投递 2已查看 3已拒绝 4已录用',
  `apply_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '投递时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_job_user`(`job_id`, `user_id`) USING BTREE,
  INDEX `idx_job_code`(`job_code`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '岗位投递记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of job_application
-- ----------------------------

-- ----------------------------
-- Table structure for job_posting
-- ----------------------------
DROP TABLE IF EXISTS `job_posting`;
CREATE TABLE `job_posting`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `job_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '岗位编码（业务键）',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `publisher_user_id` bigint(20) NULL DEFAULT NULL COMMENT '发布人用户ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '岗位名称',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '岗位分类',
  `company_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公司名称',
  `salary` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '薪资描述',
  `salary_unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '薪资单位：月/日/时',
  `location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '工作地点',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '岗位简介',
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '岗位详情',
  `requirements` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '任职要求',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `apply_count` int(11) NOT NULL DEFAULT 0 COMMENT '投递人数',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '招聘状态：1招聘中 2已暂停 3已结束',
  `state` tinyint(4) NOT NULL DEFAULT 1 COMMENT '上架状态：1上架 2下架',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_job_code`(`job_code`) USING BTREE,
  INDEX `idx_category`(`category`) USING BTREE,
  INDEX `idx_title`(`title`) USING BTREE,
  INDEX `idx_company_name`(`company_name`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE,
  INDEX `idx_publisher_user_id`(`publisher_user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '灵活就业岗位' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of job_posting
-- ----------------------------

-- ----------------------------
-- Table structure for language_type
-- ----------------------------
DROP TABLE IF EXISTS `language_type`;
CREATE TABLE `language_type`  (
  `language_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '语言id',
  `language` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '语种',
  `remark` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `is_enable` int(1) NULL DEFAULT NULL COMMENT '是否开启 0否 1是',
  `sort` int(11) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`language_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '语种' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of language_type
-- ----------------------------

-- ----------------------------
-- Table structure for logistics
-- ----------------------------
DROP TABLE IF EXISTS `logistics`;
CREATE TABLE `logistics`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '物流ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '订单号（业务键）',
  `company` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '物流公司',
  `tracking_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '物流单号',
  `status_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '运输中' COMMENT '物流状态文案',
  `latest_desc` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最新轨迹描述',
  `latest_time` datetime(0) NULL DEFAULT NULL COMMENT '最新轨迹时间',
  `timeline_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '轨迹JSON数组',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no`) USING BTREE,
  INDEX `idx_tracking_no`(`tracking_no`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单物流' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of logistics
-- ----------------------------

-- ----------------------------
-- Table structure for mall_order
-- ----------------------------
DROP TABLE IF EXISTS `mall_order`;
CREATE TABLE `mall_order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '订单号（业务键，对外 orderId）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `order_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'product' COMMENT '订单类型：product/mall/canteen/service/groupbuy',
  `group_buy_id` bigint(20) NULL DEFAULT NULL COMMENT '拼团活动ID',
  `business_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'mall' COMMENT '支付业务类型：mall/canteen/service/groupbuy',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：0已取消 1待付款 2待发货 3待收货 4已完成 5待使用',
  `goods_amount` decimal(10, 2) NOT NULL COMMENT '商品合计',
  `shipping_amount` decimal(10, 2) NOT NULL COMMENT '运费',
  `coupon_amount` decimal(10, 2) NOT NULL COMMENT '优惠券抵扣',
  `total_amount` decimal(10, 2) NOT NULL COMMENT '应付总额',
  `pay_amount` decimal(10, 2) NOT NULL COMMENT '实付金额',
  `user_coupon_id` bigint(20) NULL DEFAULT NULL COMMENT '使用的用户券ID',
  `coupon_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '优惠券名称（冗余）',
  `receiver_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收货人',
  `receiver_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收货手机',
  `receiver_address` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收货地址全文',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '买家备注',
  `pay_method` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'wxpay' COMMENT '支付方式',
  `pay_time` datetime(0) NULL DEFAULT NULL COMMENT '支付时间',
  `pay_trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '第三方支付流水号',
  `ship_time` datetime(0) NULL DEFAULT NULL COMMENT '发货时间',
  `confirm_time` datetime(0) NULL DEFAULT NULL COMMENT '确认收货时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '下单时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_order_type`(`order_type`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 65 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '商城订单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of mall_order
-- ----------------------------

-- ----------------------------
-- Table structure for member
-- ----------------------------
DROP TABLE IF EXISTS `member`;
CREATE TABLE `member`  (
  `member_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '会员特权id',
  `member_img` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '特权图标',
  `member_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '特权名称',
  `sort` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`member_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of member
-- ----------------------------
INSERT INTO `member` VALUES (3, 'https://pw.xianmxkj.com/file/uploadPath/2022/01/19/2ef451b3e0f7f98464b38430c13051b0.png', '团队特权', '2');
INSERT INTO `member` VALUES (4, 'https://pw.xianmxkj.com/file/uploadPath/2022/01/19/37c225b26b3f011319de1cb4f1c18baf.png', '九折专享', '1');
INSERT INTO `member` VALUES (6, 'https://pw.xianmxkj.com/file/uploadPath/2022/01/19/d03a8a0f55240c438209777b896ebd94.png', '身份标识', '4');
INSERT INTO `member` VALUES (9, 'https://pw.xianmxkj.com/file/uploadPath/2022/01/19/071892b060308ae7f0c7275d26d92f80.png', '免广告', '5');
INSERT INTO `member` VALUES (10, 'https://pw.xianmxkj.com/file/uploadPath/2022/01/19/b9e72742a7bba9a20cf2d13906af441c.png', '专属客服', '6');
INSERT INTO `member` VALUES (12, 'https://pw.xianmxkj.com/file/uploadPath/2022/01/19/dfb149846d4cc92a9f00d261d4c3cca1.png', '专属奖励', '8');

-- ----------------------------
-- Table structure for member_level
-- ----------------------------
DROP TABLE IF EXISTS `member_level`;
CREATE TABLE `member_level`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '等级ID',
  `level_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '等级编码（业务键）',
  `level_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '等级名称',
  `min_growth` int(11) NOT NULL DEFAULT 0 COMMENT '最低成长值（含）',
  `max_growth` int(11) NULL DEFAULT NULL COMMENT '最高成长值（含，NULL表示无上限）',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标标识',
  `benefits_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '权益JSON数组',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 2停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_level_code`(`level_code`) USING BTREE,
  INDEX `idx_level_name`(`level_name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '会员等级规则' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of member_level
-- ----------------------------
INSERT INTO `member_level` VALUES (1, 'silver', '银牌康养会员', 0, 999, 'star', '[{\"title\":\"免费配送\",\"desc\":\"订单无门槛包邮到家\",\"tag\":\"全年有效\",\"tagColor\":\"#1DB954\"},{\"title\":\"快速问诊\",\"desc\":\"优先排队享快速在线问诊\",\"tag\":\"专属服务\",\"tagColor\":\"#FF6B00\"},{\"title\":\"专属折扣\",\"desc\":\"购物享会员专属低至9折\",\"tag\":\"9折优惠\",\"tagColor\":\"#7B68EE\"},{\"title\":\"生日礼包\",\"desc\":\"生日当月可领取专属礼包\",\"tag\":\"每年一次\",\"tagColor\":\"#FF4081\"}]', 1, 1, '2026-08-12 14:05:05', '2026-08-28 17:08:01');
INSERT INTO `member_level` VALUES (2, 'gold', '金牌康养会员', 1000, 4999, 'star-fill', '[{\"title\":\"免费配送\",\"desc\":\"订单无门槛包邮到家\",\"tag\":\"全年有效\",\"tagColor\":\"#1DB954\"},{\"title\":\"快速问诊\",\"desc\":\"优先排队享快速在线问诊\",\"tag\":\"专属服务\",\"tagColor\":\"#FF6B00\"},{\"title\":\"专属折扣\",\"desc\":\"购物享会员专属低至9折\",\"tag\":\"9折优惠\",\"tagColor\":\"#7B68EE\"},{\"title\":\"生日礼包\",\"desc\":\"生日当月可领取专属礼包\",\"tag\":\"每年一次\",\"tagColor\":\"#FF4081\"}]', 2, 1, '2026-08-12 14:05:05', '2026-08-28 17:08:01');
INSERT INTO `member_level` VALUES (3, 'platinum', '铂金康养会员', 5000, NULL, 'gift-fill', '[{\"title\":\"免费配送\",\"desc\":\"订单无门槛包邮到家\",\"tag\":\"全年有效\",\"tagColor\":\"#1DB954\"},{\"title\":\"快速问诊\",\"desc\":\"优先排队享快速在线问诊\",\"tag\":\"专属服务\",\"tagColor\":\"#FF6B00\"},{\"title\":\"专属折扣\",\"desc\":\"购物享会员专属低至9折\",\"tag\":\"9折优惠\",\"tagColor\":\"#7B68EE\"},{\"title\":\"生日礼包\",\"desc\":\"生日当月可领取专属礼包\",\"tag\":\"每年一次\",\"tagColor\":\"#FF4081\"}]', 3, 1, '2026-08-12 14:05:05', '2026-08-28 17:08:01');

-- ----------------------------
-- Table structure for message_info
-- ----------------------------
DROP TABLE IF EXISTS `message_info`;
CREATE TABLE `message_info`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息id',
  `content` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容',
  `create_at` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL COMMENT '创建时间',
  `image` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL COMMENT '图片',
  `is_see` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `send_state` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `send_time` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `state` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL COMMENT '分类',
  `title` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci NULL DEFAULT NULL COMMENT '标题',
  `url` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL COMMENT '地址',
  `type` varchar(600) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL,
  `platform` int(11) NULL DEFAULT NULL COMMENT '来源',
  `user_id` varchar(255) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `audit_content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` int(11) NULL DEFAULT NULL,
  `by_user_id` int(11) NULL DEFAULT NULL,
  `platform_id` int(11) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14360 CHARACTER SET = big5 COLLATE = big5_chinese_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message_info
-- ----------------------------

-- ----------------------------
-- Table structure for messages
-- ----------------------------
DROP TABLE IF EXISTS `messages`;
CREATE TABLE `messages`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '消息内容',
  `image_urls` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片URL，逗号分隔',
  `url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '跳转链接',
  `type` tinyint(4) NULL DEFAULT NULL COMMENT '消息类型：1系统公告 2用户消息',
  `msg_category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息分类：system/health/order/activity/realname',
  `biz_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务子类型：relative_bind等',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '接收用户ID',
  `data_id` bigint(20) NULL DEFAULT NULL COMMENT '关联数据ID（如服务ID、订单ID等）',
  `is_read` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否已读：0未读 1已读',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_user_read`(`user_id`, `is_read`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_msg_category`(`msg_category`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 173 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '消息信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of messages
-- ----------------------------

-- ----------------------------
-- Table structure for msg
-- ----------------------------
DROP TABLE IF EXISTS `msg`;
CREATE TABLE `msg`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `code` varchar(255) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL COMMENT '短信验证码',
  `phone` varchar(255) CHARACTER SET big5 COLLATE big5_chinese_ci NULL DEFAULT NULL COMMENT '电话',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `index_name`(`code`, `phone`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3541 CHARACTER SET = big5 COLLATE = big5_chinese_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of msg
-- ----------------------------

-- ----------------------------
-- Table structure for neighbor_chat
-- ----------------------------
DROP TABLE IF EXISTS `neighbor_chat`;
CREATE TABLE `neighbor_chat`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `chat_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息编码（业务键）',
  `post_id` bigint(20) NOT NULL COMMENT '帖子ID',
  `post_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '帖子编码（冗余）',
  `sender_user_id` bigint(20) NOT NULL COMMENT '发送者用户ID',
  `sender_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发送者姓名',
  `receiver_user_id` bigint(20) NOT NULL COMMENT '接收者用户ID',
  `receiver_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接收者姓名',
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息内容',
  `message_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '消息类型：1文本 2图片',
  `read_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '已读状态：0未读 1已读',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '发送时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_chat_code`(`chat_code`) USING BTREE,
  INDEX `idx_post_code`(`post_code`) USING BTREE,
  INDEX `idx_sender_user_id`(`sender_user_id`) USING BTREE,
  INDEX `idx_receiver_user_id`(`receiver_user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '邻里聊天消息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of neighbor_chat
-- ----------------------------

-- ----------------------------
-- Table structure for neighbor_post
-- ----------------------------
DROP TABLE IF EXISTS `neighbor_post`;
CREATE TABLE `neighbor_post`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `post_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '帖子编码（业务键）',
  `user_id` bigint(20) NOT NULL COMMENT '发布用户ID',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发布者姓名',
  `user_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发布者手机号',
  `post_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '类型：idle闲置 help求助 share分享',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '详细描述',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '价格（闲置转让）',
  `images` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片JSON数组',
  `audit_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '审核状态：0待审核 1已通过 2已驳回',
  `audit_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核备注/驳回原因',
  `audit_time` datetime(0) NULL DEFAULT NULL COMMENT '审核时间',
  `view_count` int(11) NOT NULL DEFAULT 0 COMMENT '浏览量',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '上架状态：1上架 2下架',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_post_code`(`post_code`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_post_type`(`post_type`) USING BTREE,
  INDEX `idx_audit_status`(`audit_status`) USING BTREE,
  INDEX `idx_title`(`title`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '邻里信息帖子' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of neighbor_post
-- ----------------------------

-- ----------------------------
-- Table structure for news_article
-- ----------------------------
DROP TABLE IF EXISTS `news_article`;
CREATE TABLE `news_article`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `article_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文章编码（业务键）',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `publisher_user_id` bigint(20) NULL DEFAULT NULL COMMENT '发布人用户ID',
  `category_id` bigint(20) NOT NULL COMMENT '分类ID',
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类名称（冗余）',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `summary` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '摘要',
  `cover` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图',
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '正文（富文本）',
  `views` int(11) NOT NULL DEFAULT 0 COMMENT '浏览量',
  `publish_date` date NULL DEFAULT NULL COMMENT '发布日期',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1已发布 2草稿 3下架',
  `is_recommend` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否推荐：0否 1是',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_article_code`(`article_code`) USING BTREE,
  INDEX `idx_category_id`(`category_id`) USING BTREE,
  INDEX `idx_title`(`title`) USING BTREE,
  INDEX `idx_publish_date`(`publish_date`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE,
  INDEX `idx_is_recommend`(`is_recommend`) USING BTREE,
  INDEX `idx_news_article_publisher_user_id`(`publisher_user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '健康资讯文章' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of news_article
-- ----------------------------
INSERT INTO `news_article` VALUES (1, 'NEWS_BP_SUMMER', 1, NULL, 2, '养生', '夏季高血压自我管理要点', '高温天血压波动更明显，记住测压时机、补水和用药提醒。', 'https://tu.mianyazuju.com/2026/09/07/7c8193dd-b1ed-4a4a-b9ee-7d7377014bb1.png', '<p>夏季气温升高，血管扩张，血压容易波动。建议：</p><ul><li>每天固定时间测量血压并记录</li><li>适量补水，避免一次喝太多</li><li>遵医嘱按时服药，勿自行停药</li><li>午后高温时段减少户外活动</li></ul><p>如出现头晕、胸闷等不适，及时就医。</p>', 140, '2026-09-09', 1, 1, 0, '2026-09-09 14:22:56', '2026-09-21 17:50:09');
INSERT INTO `news_article` VALUES (2, 'NEWS_LOW_SALT', 1, NULL, 3, '饮食', '低盐饮食怎么吃才达标', '每日食盐建议不超过 5 克，社区食堂也能轻松做到少盐美味。', 'https://tu.mianyazuju.com/2026/09/07/033ade6f-7347-4666-a48d-07504cb01b2a.png', '<p>控盐是保护心脑血管的基础。实用建议：</p><ul><li>用定量盐勺，少放酱油、酱菜</li><li>多用葱姜蒜、醋、柠檬提味</li><li>加工食品、腌制品尽量少吃</li><li>外出就餐可说明「少盐少油」</li></ul>', 98, '2026-09-09', 1, 1, 2, '2026-09-09 14:22:56', '2026-09-21 15:34:37');
INSERT INTO `news_article` VALUES (3, 'NEWS_HOME_SPORT', 1, NULL, 4, '运动', '适合老年人的居家运动指南', '每周 3～5 次轻度活动，扶椅站立、慢走与拉伸即可。', 'https://tu.mianyazuju.com/2026/09/07/26a75044-5c18-4f3e-8fa0-ba83dccb74af.png', '<p>运动贵在坚持、量力而行：</p><ul><li>热身 5 分钟：活动关节、慢走</li><li>主体：扶椅深蹲、原地踏步、拉伸</li><li>每次 20～30 分钟，感到微微出汗即可</li><li>有心肺疾病者请先咨询医生</li></ul>', 84, '2026-09-09', 1, 1, 3, '2026-09-09 14:22:56', '2026-09-09 16:32:21');
INSERT INTO `news_article` VALUES (4, 'NEWS_BLOOD_SUGAR', 1, NULL, 5, '科普', '认识血糖：空腹与餐后有何不同', '搞清楚两个指标，居家监测更有针对性。', 'https://tu.mianyazuju.com/2026/09/07/c20e84c8-7c63-4ca4-b88b-694dee4643f7.png', '<p><strong>空腹血糖</strong>：至少禁食 8 小时后测量，反映基础血糖水平。</p><p><strong>餐后血糖</strong>：通常指餐后 2 小时，反映进餐后血糖波动。</p><p>监测时请记录时间与饮食，复诊时带给医生参考。</p>', 114, '2026-09-09', 1, 1, 4, '2026-09-09 14:22:56', '2026-09-09 16:32:21');
INSERT INTO `news_article` VALUES (5, 'NEWS_JOINT_WARM', 1, NULL, 2, '养生', '秋冬关节保暖与活动建议', '保暖、适度活动、避免久坐，减轻关节僵硬不适。', 'https://tu.mianyazuju.com/2026/09/07/d4e72ba5-42a5-47aa-a29c-e942fa66bed5.png', '<p>天气转凉时关节更易不适，可以这样做：</p><ul><li>膝关节、腰部注意保暖</li><li>起床后先活动关节再起身</li><li>避免长时间同一姿势</li><li>疼痛加重或红肿应及时就诊</li></ul>', 67, '2026-09-09', 1, 0, 5, '2026-09-09 14:22:56', '2026-09-09 14:22:56');
INSERT INTO `news_article` VALUES (6, 'NEWS_CANTEEN_NUTRI', 1, NULL, 3, '饮食', '社区食堂营养配餐小贴士', '荤素搭配、七分饱，选对套餐吃得更健康。', 'https://tu.mianyazuju.com/2026/09/07/e801839f-6875-419e-a7e4-d0d0413bb5de.png', '<p>在社区食堂就餐时：</p><ul><li>优先选择清蒸、炖煮类菜品</li><li>每餐保证一份蔬菜</li><li>主食适量，避免过饱</li><li>少点油炸、重口菜肴</li></ul>', 73, '2026-09-09', 1, 0, 6, '2026-09-09 14:22:56', '2026-09-09 14:22:56');
INSERT INTO `news_article` VALUES (7, 'NOTICE_WATER_PAUSE', 1, NULL, 7, '社区公告', '本周五上午停水检修', '9 月 18 日 8:00-12:00 小区临时停水，请提前备水。', '', '<p>各位居民：</p><p>因供水管网检修，本周五（9 月 18 日）8:00-12:00 本小区将临时停水，请提前备好生活用水。</p><p>给您带来不便，敬请谅解。</p>', 12, '2026-09-14', 1, 0, 1, '2026-09-14 16:05:02', '2026-09-15 11:23:32');

-- ----------------------------
-- Table structure for news_category
-- ----------------------------
DROP TABLE IF EXISTS `news_category`;
CREATE TABLE `news_category`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类编码（业务键）',
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类名称',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 2停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_category_code`(`category_code`) USING BTREE,
  INDEX `idx_category_name`(`category_name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '资讯分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of news_category
-- ----------------------------
INSERT INTO `news_category` VALUES (1, 'recommend', '推荐', 0, 1, '2026-08-28 09:41:48', '2026-08-28 09:41:48');
INSERT INTO `news_category` VALUES (2, 'health', '养生', 1, 1, '2026-08-28 09:41:48', '2026-08-28 09:41:48');
INSERT INTO `news_category` VALUES (3, 'diet', '饮食', 2, 1, '2026-08-28 09:41:48', '2026-08-28 09:41:48');
INSERT INTO `news_category` VALUES (4, 'sport', '运动', 3, 1, '2026-08-28 09:41:48', '2026-08-28 09:41:48');
INSERT INTO `news_category` VALUES (5, 'science', '科普', 4, 1, '2026-08-28 09:41:48', '2026-08-28 09:41:48');
INSERT INTO `news_category` VALUES (7, 'notice', '社区公告', 99, 1, '2026-09-14 16:05:02', '2026-09-14 16:05:02');

-- ----------------------------
-- Table structure for order_item
-- ----------------------------
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '订单号（冗余）',
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `product_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品编码（冗余）',
  `sku_id` bigint(20) NULL DEFAULT NULL COMMENT 'SKU ID',
  `sku_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'SKU编码（冗余）',
  `product_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '商品名称',
  `product_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品图片',
  `spec_label` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规格文案',
  `price` decimal(10, 2) NOT NULL COMMENT '成交单价',
  `quantity` int(11) NOT NULL DEFAULT 1 COMMENT '数量',
  `subtotal` decimal(10, 2) NOT NULL COMMENT '小计',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order_id`(`order_id`) USING BTREE,
  INDEX `idx_order_no`(`order_no`) USING BTREE,
  INDEX `idx_product_code`(`product_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 63 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order_item
-- ----------------------------

-- ----------------------------
-- Table structure for order_taking
-- ----------------------------
DROP TABLE IF EXISTS `order_taking`;
CREATE TABLE `order_taking`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '接单id',
  `game_id` int(20) NULL DEFAULT NULL COMMENT '游戏id类型',
  `my_level` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '我的段位',
  `order_level` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接单段位',
  `order_taking_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接单时间',
  `order_taking_area` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接单大区',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '价格',
  `member_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '会员价格',
  `old_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '原价 发布价格',
  `unit_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接单类型单位',
  `voice_introduce` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '语音介绍',
  `homepage_img` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主页图片',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `status` varchar(4) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接单状态0进行中1待审核2已下架3拒绝',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改时间',
  `is_recommend` int(2) NULL DEFAULT NULL COMMENT '是否是推荐接单0是1不是',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '发布人',
  `city` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市',
  `count` int(64) NULL DEFAULT NULL COMMENT '服务人数',
  `order_score` double(10, 2) NULL DEFAULT NULL COMMENT '评分',
  `longitude` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '精度',
  `latitude` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '维度',
  `isdelete` int(2) NULL DEFAULT NULL COMMENT '假删除0显示1删除',
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核理由',
  `sec` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '时长',
  `classify` int(11) NULL DEFAULT NULL COMMENT '1 线上 2线下',
  `unit` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位',
  `details` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `label` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 232 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order_taking
-- ----------------------------

-- ----------------------------
-- Table structure for order_taking_reward
-- ----------------------------
DROP TABLE IF EXISTS `order_taking_reward`;
CREATE TABLE `order_taking_reward`  (
  `reward_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '服务打赏id',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `order_taking_id` int(11) NULL DEFAULT NULL COMMENT '服务id',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '打赏金额',
  `create_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`reward_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 138 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order_taking_reward
-- ----------------------------

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `orders_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单id',
  `orders_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单编号',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `order_taking_id` bigint(20) NULL DEFAULT NULL COMMENT '接单id',
  `pay_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '支付金额',
  `state` int(4) NULL DEFAULT NULL COMMENT '订单状态0待支付1进行中2已完成3已取消',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `refund_content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '退款原因',
  `orders_type` int(2) NULL DEFAULT NULL COMMENT '订单种类1接单2会员',
  `remarks` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `order_number` int(10) NULL DEFAULT NULL COMMENT '订单数量',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新时间',
  `order_score` double(10, 2) NULL DEFAULT NULL COMMENT '评分',
  `vip_details_id` bigint(255) NULL DEFAULT NULL COMMENT '会员类型id',
  `type` int(2) NULL DEFAULT NULL COMMENT '1会员2非会员',
  `isdelete` int(2) NULL DEFAULT NULL COMMENT '假删除0显示1删除',
  `rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '技师佣金',
  `zhi_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '一级佣金',
  `zhi_user_id` int(11) NULL DEFAULT NULL COMMENT '一级用户id',
  `fei_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '二级佣金',
  `fei_user_id` int(11) NULL DEFAULT NULL COMMENT '二级用户id',
  `ping_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '平台利润',
  `coupon_id` int(11) NULL DEFAULT NULL COMMENT '优惠券id',
  `coupon_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠金额',
  `end_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '结束时间完成时间',
  `order_taking_user_id` int(11) NULL DEFAULT NULL COMMENT '发布人id',
  `fast_order_id` int(11) NULL DEFAULT NULL COMMENT '快速约玩id',
  `fast_order_take_id` int(11) NULL DEFAULT NULL COMMENT '快速约玩抢单id',
  `order_type` int(11) NULL DEFAULT NULL COMMENT '订单类型1下单 2约玩',
  `order_taking_money` decimal(10, 2) NULL DEFAULT NULL,
  `consortia_rate` decimal(10, 2) NULL DEFAULT NULL,
  `consortia_user_id` int(11) NULL DEFAULT NULL,
  PRIMARY KEY (`orders_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1200 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of orders
-- ----------------------------

-- ----------------------------
-- Table structure for pay_classify
-- ----------------------------
DROP TABLE IF EXISTS `pay_classify`;
CREATE TABLE `pay_classify`  (
  `pay_classify_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '充值分类id',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '售价',
  `give_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠送数量',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '水晶数量',
  `sort` int(11) NULL DEFAULT NULL COMMENT '排序',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`pay_classify_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of pay_classify
-- ----------------------------

-- ----------------------------
-- Table structure for pay_details
-- ----------------------------
DROP TABLE IF EXISTS `pay_details`;
CREATE TABLE `pay_details`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '充值id',
  `classify` varchar(4) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类（ 1app微信 2微信公众号 3微信小程序 4支付宝）',
  `order_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单编号',
  `trade_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付宝支付单号',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '充值金额',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `state` int(4) NULL DEFAULT NULL COMMENT '0待支付 1支付成功 2失败',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `pay_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付时间',
  `type` int(4) NULL DEFAULT NULL COMMENT '支付类型 1 用户  2会员',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `stripe_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'stripe订单号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 843 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of pay_details
-- ----------------------------

-- ----------------------------
-- Table structure for pay_order
-- ----------------------------
DROP TABLE IF EXISTS `pay_order`;
CREATE TABLE `pay_order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `orders_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单编号',
  `trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付宝支付单号',
  `money` decimal(11, 2) NULL DEFAULT NULL COMMENT '金币金额',
  `pay_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '支付金额',
  `pay_way` int(11) NULL DEFAULT NULL COMMENT '支付方式 1微信小程序  2微信公众号 3微信App 4支付宝',
  `state` int(11) NULL DEFAULT NULL COMMENT '状态 0待支付  1已支付  2已退款',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `refund_content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '退款原因',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新时间',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `give_money` decimal(10, 2) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 957 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of pay_order
-- ----------------------------

-- ----------------------------
-- Table structure for points_exchange
-- ----------------------------
DROP TABLE IF EXISTS `points_exchange`;
CREATE TABLE `points_exchange`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '兑换单ID',
  `exchange_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '兑换单号（业务键）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户手机（冗余）',
  `product_id` bigint(20) NOT NULL COMMENT '积分商品ID',
  `product_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品编码（冗余）',
  `product_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品名称（冗余）',
  `product_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品图片（冗余）',
  `points_cost` int(11) NOT NULL DEFAULT 0 COMMENT '消耗积分',
  `pickup_code` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '自提核销码',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'pending' COMMENT '状态：pending待自提 done已完成 expired已过期',
  `verify_time` datetime(0) NULL DEFAULT NULL COMMENT '核销时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '兑换时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_exchange_no`(`exchange_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_product_code`(`product_code`) USING BTREE,
  INDEX `idx_pickup_code`(`pickup_code`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '积分兑换单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of points_exchange
-- ----------------------------

-- ----------------------------
-- Table structure for points_log
-- ----------------------------
DROP TABLE IF EXISTS `points_log`;
CREATE TABLE `points_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '流水ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `change_points` int(11) NOT NULL COMMENT '变动积分（正数获得，负数消耗）',
  `balance_after` int(11) NOT NULL DEFAULT 0 COMMENT '变动后余额',
  `direction` tinyint(4) NOT NULL COMMENT '方向：1获得 2消耗',
  `source_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '来源：order_confirm/volunteer_complete/exchange/admin_adjust',
  `source_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '来源业务ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_source`(`user_id`, `source_type`, `source_id`) USING BTREE,
  INDEX `idx_user_time`(`user_id`, `create_time`) USING BTREE,
  INDEX `idx_direction`(`direction`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '积分变动流水' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of points_log
-- ----------------------------

-- ----------------------------
-- Table structure for points_product
-- ----------------------------
DROP TABLE IF EXISTS `points_product`;
CREATE TABLE `points_product`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '积分商品ID',
  `product_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '商品编码（业务键）',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '商品名称',
  `category_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类编码',
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类名称（冗余）',
  `image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图',
  `points_cost` int(11) NOT NULL DEFAULT 0 COMMENT '兑换所需积分',
  `stock` int(11) NOT NULL DEFAULT 0 COMMENT '库存',
  `exchange_count` int(11) NOT NULL DEFAULT 0 COMMENT '累计兑换数',
  `detail_html` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '商品详情',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1上架 2下架',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_product_code`(`product_code`) USING BTREE,
  INDEX `idx_category_code`(`category_code`) USING BTREE,
  INDEX `idx_name`(`name`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '积分兑换商品' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of points_product
-- ----------------------------

-- ----------------------------
-- Table structure for product
-- ----------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `product_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '商品编码（业务键）',
  `category_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类编码',
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类名称（冗余）',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '商品名称',
  `cover_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '轮播图JSON数组',
  `price` decimal(10, 2) NOT NULL COMMENT '展示价（最低SKU价）',
  `origin_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '原价/划线价',
  `sold` int(11) NOT NULL DEFAULT 0 COMMENT '已售数量',
  `stock` int(11) NOT NULL DEFAULT 0 COMMENT '总库存',
  `detail_html` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '商品详情富文本',
  `spec_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '规格维度JSON',
  `assurances` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '服务保障JSON数组，空则用全站标签库',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '上架状态：1上架 2下架',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_product_code`(`product_code`) USING BTREE,
  INDEX `idx_category_code`(`category_code`) USING BTREE,
  INDEX `idx_name`(`name`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '商城商品' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of product
-- ----------------------------

-- ----------------------------
-- Table structure for product_category
-- ----------------------------
DROP TABLE IF EXISTS `product_category`;
CREATE TABLE `product_category`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类编码（业务键）',
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类名称',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 2停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_category_code`(`category_code`) USING BTREE,
  INDEX `idx_category_name`(`category_name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '商品分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of product_category
-- ----------------------------

-- ----------------------------
-- Table structure for product_sku
-- ----------------------------
DROP TABLE IF EXISTS `product_sku`;
CREATE TABLE `product_sku`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'SKU ID',
  `sku_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'SKU编码（业务键）',
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `product_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '商品编码（冗余）',
  `spec_label` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规格展示文案',
  `sku_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '规格组合键',
  `price` decimal(10, 2) NOT NULL COMMENT '售价',
  `stock` int(11) NOT NULL DEFAULT 0 COMMENT '库存',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sku_code`(`sku_code`) USING BTREE,
  INDEX `idx_product_id`(`product_id`) USING BTREE,
  INDEX `idx_product_code`(`product_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '商品SKU' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of product_sku
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_blob_triggers
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_blob_triggers`;
CREATE TABLE `qrtz_blob_triggers`  (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `BLOB_DATA` blob NULL,
  PRIMARY KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) USING BTREE,
  INDEX `SCHED_NAME`(`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) USING BTREE,
  CONSTRAINT `QRTZ_BLOB_TRIGGERS_ibfk_1` FOREIGN KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) REFERENCES `qrtz_triggers` (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of qrtz_blob_triggers
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_calendars
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_calendars`;
CREATE TABLE `qrtz_calendars`  (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `CALENDAR_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `CALENDAR` blob NOT NULL,
  PRIMARY KEY (`SCHED_NAME`, `CALENDAR_NAME`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of qrtz_calendars
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_cron_triggers
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_cron_triggers`;
CREATE TABLE `qrtz_cron_triggers`  (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `CRON_EXPRESSION` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TIME_ZONE_ID` varchar(80) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) USING BTREE,
  CONSTRAINT `QRTZ_CRON_TRIGGERS_ibfk_1` FOREIGN KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) REFERENCES `qrtz_triggers` (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of qrtz_cron_triggers
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_fired_triggers
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_fired_triggers`;
CREATE TABLE `qrtz_fired_triggers`  (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `ENTRY_ID` varchar(95) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `INSTANCE_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `FIRED_TIME` bigint(13) NOT NULL,
  `SCHED_TIME` bigint(13) NOT NULL,
  `PRIORITY` int(11) NOT NULL,
  `STATE` varchar(16) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `JOB_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `JOB_GROUP` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `IS_NONCONCURRENT` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `REQUESTS_RECOVERY` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`SCHED_NAME`, `ENTRY_ID`) USING BTREE,
  INDEX `IDX_QRTZ_FT_TRIG_INST_NAME`(`SCHED_NAME`, `INSTANCE_NAME`) USING BTREE,
  INDEX `IDX_QRTZ_FT_INST_JOB_REQ_RCVRY`(`SCHED_NAME`, `INSTANCE_NAME`, `REQUESTS_RECOVERY`) USING BTREE,
  INDEX `IDX_QRTZ_FT_J_G`(`SCHED_NAME`, `JOB_NAME`, `JOB_GROUP`) USING BTREE,
  INDEX `IDX_QRTZ_FT_JG`(`SCHED_NAME`, `JOB_GROUP`) USING BTREE,
  INDEX `IDX_QRTZ_FT_T_G`(`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) USING BTREE,
  INDEX `IDX_QRTZ_FT_TG`(`SCHED_NAME`, `TRIGGER_GROUP`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of qrtz_fired_triggers
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_job_details
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_job_details`;
CREATE TABLE `qrtz_job_details`  (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `JOB_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `JOB_GROUP` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `DESCRIPTION` varchar(250) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `JOB_CLASS_NAME` varchar(250) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `IS_DURABLE` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `IS_NONCONCURRENT` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `IS_UPDATE_DATA` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `REQUESTS_RECOVERY` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `JOB_DATA` blob NULL,
  PRIMARY KEY (`SCHED_NAME`, `JOB_NAME`, `JOB_GROUP`) USING BTREE,
  INDEX `IDX_QRTZ_J_REQ_RECOVERY`(`SCHED_NAME`, `REQUESTS_RECOVERY`) USING BTREE,
  INDEX `IDX_QRTZ_J_GRP`(`SCHED_NAME`, `JOB_GROUP`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of qrtz_job_details
-- ----------------------------
INSERT INTO `qrtz_job_details` VALUES ('sqxScheduler', 'TASK_1', 'DEFAULT', NULL, 'com.sqx.modules.job.utils.ScheduleJob', '0', '0', '0', '0', 0xACED0005737200156F72672E71756172747A2E4A6F62446174614D61709FB083E8BFA9B0CB020000787200266F72672E71756172747A2E7574696C732E537472696E674B65794469727479466C61674D61708208E8C3FBC55D280200015A0013616C6C6F77735472616E7369656E74446174617872001D6F72672E71756172747A2E7574696C732E4469727479466C61674D617013E62EAD28760ACE0200025A000564697274794C00036D617074000F4C6A6176612F7574696C2F4D61703B787001737200116A6176612E7574696C2E486173684D61700507DAC1C31660D103000246000A6C6F6164466163746F724900097468726573686F6C6478703F4000000000000C7708000000100000000174000D4A4F425F504152414D5F4B45597372002C636F6D2E7371782E6D6F64756C65732E6A6F622E656E746974792E5363686564756C654A6F62456E7469747900000000000000010200074C00086265616E4E616D657400124C6A6176612F6C616E672F537472696E673B4C000A63726561746554696D657400104C6A6176612F7574696C2F446174653B4C000E63726F6E45787072657373696F6E71007E00094C00056A6F6249647400104C6A6176612F6C616E672F4C6F6E673B4C0006706172616D7371007E00094C000672656D61726B71007E00094C00067374617475737400134C6A6176612F6C616E672F496E74656765723B7870740008746573745461736B7372000E6A6176612E7574696C2E44617465686A81014B597419030000787077080000017272C9CF807874000E3020302F3330202A202A202A203F7372000E6A6176612E6C616E672E4C6F6E673B8BE490CC8F23DF0200014A000576616C7565787200106A6176612E6C616E672E4E756D62657286AC951D0B94E08B0200007870000000000000000174000373717874000CE58F82E695B0E6B58BE8AF95737200116A6176612E6C616E672E496E746567657212E2A0A4F781873802000149000576616C75657871007E0013000000007800);

-- ----------------------------
-- Table structure for qrtz_locks
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_locks`;
CREATE TABLE `qrtz_locks`  (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `LOCK_NAME` varchar(40) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  PRIMARY KEY (`SCHED_NAME`, `LOCK_NAME`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of qrtz_locks
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_paused_trigger_grps
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_paused_trigger_grps`;
CREATE TABLE `qrtz_paused_trigger_grps`  (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  PRIMARY KEY (`SCHED_NAME`, `TRIGGER_GROUP`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of qrtz_paused_trigger_grps
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_scheduler_state
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_scheduler_state`;
CREATE TABLE `qrtz_scheduler_state`  (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `INSTANCE_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `LAST_CHECKIN_TIME` bigint(13) NOT NULL,
  `CHECKIN_INTERVAL` bigint(13) NOT NULL,
  PRIMARY KEY (`SCHED_NAME`, `INSTANCE_NAME`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of qrtz_scheduler_state
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_simple_triggers
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_simple_triggers`;
CREATE TABLE `qrtz_simple_triggers`  (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `REPEAT_COUNT` bigint(7) NOT NULL,
  `REPEAT_INTERVAL` bigint(12) NOT NULL,
  `TIMES_TRIGGERED` bigint(10) NOT NULL,
  PRIMARY KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) USING BTREE,
  CONSTRAINT `QRTZ_SIMPLE_TRIGGERS_ibfk_1` FOREIGN KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) REFERENCES `qrtz_triggers` (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of qrtz_simple_triggers
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_simprop_triggers
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_simprop_triggers`;
CREATE TABLE `qrtz_simprop_triggers`  (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `STR_PROP_1` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `STR_PROP_2` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `STR_PROP_3` varchar(512) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `INT_PROP_1` int(11) NULL DEFAULT NULL,
  `INT_PROP_2` int(11) NULL DEFAULT NULL,
  `LONG_PROP_1` bigint(20) NULL DEFAULT NULL,
  `LONG_PROP_2` bigint(20) NULL DEFAULT NULL,
  `DEC_PROP_1` decimal(13, 4) NULL DEFAULT NULL,
  `DEC_PROP_2` decimal(13, 4) NULL DEFAULT NULL,
  `BOOL_PROP_1` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `BOOL_PROP_2` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) USING BTREE,
  CONSTRAINT `QRTZ_SIMPROP_TRIGGERS_ibfk_1` FOREIGN KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) REFERENCES `qrtz_triggers` (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of qrtz_simprop_triggers
-- ----------------------------

-- ----------------------------
-- Table structure for qrtz_triggers
-- ----------------------------
DROP TABLE IF EXISTS `qrtz_triggers`;
CREATE TABLE `qrtz_triggers`  (
  `SCHED_NAME` varchar(120) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_GROUP` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `JOB_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `JOB_GROUP` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `DESCRIPTION` varchar(250) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `NEXT_FIRE_TIME` bigint(13) NULL DEFAULT NULL,
  `PREV_FIRE_TIME` bigint(13) NULL DEFAULT NULL,
  `PRIORITY` int(11) NULL DEFAULT NULL,
  `TRIGGER_STATE` varchar(16) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `TRIGGER_TYPE` varchar(8) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `START_TIME` bigint(13) NOT NULL,
  `END_TIME` bigint(13) NULL DEFAULT NULL,
  `CALENDAR_NAME` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `MISFIRE_INSTR` smallint(2) NULL DEFAULT NULL,
  `JOB_DATA` blob NULL,
  PRIMARY KEY (`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`) USING BTREE,
  INDEX `IDX_QRTZ_T_J`(`SCHED_NAME`, `JOB_NAME`, `JOB_GROUP`) USING BTREE,
  INDEX `IDX_QRTZ_T_JG`(`SCHED_NAME`, `JOB_GROUP`) USING BTREE,
  INDEX `IDX_QRTZ_T_C`(`SCHED_NAME`, `CALENDAR_NAME`) USING BTREE,
  INDEX `IDX_QRTZ_T_G`(`SCHED_NAME`, `TRIGGER_GROUP`) USING BTREE,
  INDEX `IDX_QRTZ_T_STATE`(`SCHED_NAME`, `TRIGGER_STATE`) USING BTREE,
  INDEX `IDX_QRTZ_T_N_STATE`(`SCHED_NAME`, `TRIGGER_NAME`, `TRIGGER_GROUP`, `TRIGGER_STATE`) USING BTREE,
  INDEX `IDX_QRTZ_T_N_G_STATE`(`SCHED_NAME`, `TRIGGER_GROUP`, `TRIGGER_STATE`) USING BTREE,
  INDEX `IDX_QRTZ_T_NEXT_FIRE_TIME`(`SCHED_NAME`, `NEXT_FIRE_TIME`) USING BTREE,
  INDEX `IDX_QRTZ_T_NFT_ST`(`SCHED_NAME`, `TRIGGER_STATE`, `NEXT_FIRE_TIME`) USING BTREE,
  INDEX `IDX_QRTZ_T_NFT_MISFIRE`(`SCHED_NAME`, `MISFIRE_INSTR`, `NEXT_FIRE_TIME`) USING BTREE,
  INDEX `IDX_QRTZ_T_NFT_ST_MISFIRE`(`SCHED_NAME`, `MISFIRE_INSTR`, `NEXT_FIRE_TIME`, `TRIGGER_STATE`) USING BTREE,
  INDEX `IDX_QRTZ_T_NFT_ST_MISFIRE_GRP`(`SCHED_NAME`, `MISFIRE_INSTR`, `NEXT_FIRE_TIME`, `TRIGGER_GROUP`, `TRIGGER_STATE`) USING BTREE,
  CONSTRAINT `QRTZ_TRIGGERS_ibfk_1` FOREIGN KEY (`SCHED_NAME`, `JOB_NAME`, `JOB_GROUP`) REFERENCES `qrtz_job_details` (`SCHED_NAME`, `JOB_NAME`, `JOB_GROUP`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of qrtz_triggers
-- ----------------------------

-- ----------------------------
-- Table structure for referral_commission
-- ----------------------------
DROP TABLE IF EXISTS `referral_commission`;
CREATE TABLE `referral_commission`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `order_id` bigint(20) NULL DEFAULT NULL COMMENT '关联订单ID',
  `rate` decimal(8, 4) NULL DEFAULT NULL COMMENT '佣金比例',
  `amount` decimal(12, 2) NOT NULL COMMENT '佣金金额',
  `type` int(11) NULL DEFAULT NULL COMMENT '类型 0提现 1订单佣金',
  `commission_level` tinyint(4) NULL DEFAULT NULL COMMENT '分佣层级：1一级 2二级',
  `direction` int(11) NULL DEFAULT NULL COMMENT '资金流向 1收入 2支出',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易标题',
  `description` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易描述',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_order_id`(`order_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '佣金明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of referral_commission
-- ----------------------------

-- ----------------------------
-- Table structure for referral_user_commission
-- ----------------------------
DROP TABLE IF EXISTS `referral_user_commission`;
CREATE TABLE `referral_user_commission`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(20) NOT NULL COMMENT '用户id',
  `commission` decimal(10, 2) NOT NULL COMMENT '可提现佣金余额',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户佣金汇总' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of referral_user_commission
-- ----------------------------

-- ----------------------------
-- Table structure for region_dict
-- ----------------------------
DROP TABLE IF EXISTS `region_dict`;
CREATE TABLE `region_dict`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `region_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '区划编码',
  `region_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '区划名称',
  `parent_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上级区划编码，省级为空',
  `level` tinyint(4) NOT NULL COMMENT '层级：1省 2市 3区县',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_region_code`(`region_code`) USING BTREE,
  INDEX `idx_parent_code`(`parent_code`) USING BTREE,
  INDEX `idx_level_sort`(`level`, `sort_order`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5977 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '省市区字典' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of region_dict
-- ----------------------------
INSERT INTO `region_dict` VALUES (2530, '110000', '北京市', NULL, 1, 1, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2531, '110100', '北京市', '110000', 2, 2, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2532, '110101', '东城区', '110100', 3, 3, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2533, '110102', '西城区', '110100', 3, 4, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2534, '110105', '朝阳区', '110100', 3, 5, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2535, '110106', '丰台区', '110100', 3, 6, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2536, '110107', '石景山区', '110100', 3, 7, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2537, '110108', '海淀区', '110100', 3, 8, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2538, '110109', '门头沟区', '110100', 3, 9, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2539, '110111', '房山区', '110100', 3, 10, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2540, '110112', '通州区', '110100', 3, 11, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2541, '110113', '顺义区', '110100', 3, 12, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2542, '110114', '昌平区', '110100', 3, 13, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2543, '110115', '大兴区', '110100', 3, 14, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2544, '110116', '怀柔区', '110100', 3, 15, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2545, '110117', '平谷区', '110100', 3, 16, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2546, '110118', '密云区', '110100', 3, 17, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2547, '110119', '延庆区', '110100', 3, 18, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2548, '120000', '天津市', NULL, 1, 19, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2549, '120100', '天津市', '120000', 2, 20, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2550, '120101', '和平区', '120100', 3, 21, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2551, '120102', '河东区', '120100', 3, 22, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2552, '120103', '河西区', '120100', 3, 23, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2553, '120104', '南开区', '120100', 3, 24, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2554, '120105', '河北区', '120100', 3, 25, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2555, '120106', '红桥区', '120100', 3, 26, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2556, '120110', '东丽区', '120100', 3, 27, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2557, '120111', '西青区', '120100', 3, 28, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2558, '120112', '津南区', '120100', 3, 29, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2559, '120113', '北辰区', '120100', 3, 30, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2560, '120114', '武清区', '120100', 3, 31, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2561, '120115', '宝坻区', '120100', 3, 32, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2562, '120116', '滨海新区', '120100', 3, 33, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2563, '120117', '宁河区', '120100', 3, 34, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2564, '120118', '静海区', '120100', 3, 35, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2565, '120119', '蓟州区', '120100', 3, 36, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2566, '130000', '河北省', NULL, 1, 37, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2567, '130100', '石家庄市', '130000', 2, 38, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2568, '130102', '长安区', '130100', 3, 39, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2569, '130104', '桥西区', '130100', 3, 40, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2570, '130105', '新华区', '130100', 3, 41, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2571, '130107', '井陉矿区', '130100', 3, 42, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2572, '130108', '裕华区', '130100', 3, 43, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2573, '130109', '藁城区', '130100', 3, 44, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2574, '130110', '鹿泉区', '130100', 3, 45, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2575, '130111', '栾城区', '130100', 3, 46, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2576, '130121', '井陉县', '130100', 3, 47, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2577, '130123', '正定县', '130100', 3, 48, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2578, '130125', '行唐县', '130100', 3, 49, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2579, '130126', '灵寿县', '130100', 3, 50, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2580, '130127', '高邑县', '130100', 3, 51, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2581, '130128', '深泽县', '130100', 3, 52, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2582, '130129', '赞皇县', '130100', 3, 53, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2583, '130130', '无极县', '130100', 3, 54, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2584, '130131', '平山县', '130100', 3, 55, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2585, '130132', '元氏县', '130100', 3, 56, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2586, '130133', '赵县', '130100', 3, 57, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2587, '130171', '石家庄高新技术产业开发区', '130100', 3, 58, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2588, '130172', '石家庄循环化工园区', '130100', 3, 59, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2589, '130181', '辛集市', '130100', 3, 60, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2590, '130183', '晋州市', '130100', 3, 61, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2591, '130184', '新乐市', '130100', 3, 62, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2592, '130200', '唐山市', '130000', 2, 63, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2593, '130202', '路南区', '130200', 3, 64, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2594, '130203', '路北区', '130200', 3, 65, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2595, '130204', '古冶区', '130200', 3, 66, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2596, '130205', '开平区', '130200', 3, 67, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2597, '130207', '丰南区', '130200', 3, 68, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2598, '130208', '丰润区', '130200', 3, 69, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2599, '130209', '曹妃甸区', '130200', 3, 70, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2600, '130224', '滦南县', '130200', 3, 71, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2601, '130225', '乐亭县', '130200', 3, 72, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2602, '130227', '迁西县', '130200', 3, 73, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2603, '130229', '玉田县', '130200', 3, 74, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2604, '130271', '河北唐山芦台经济开发区', '130200', 3, 75, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2605, '130272', '唐山市汉沽管理区', '130200', 3, 76, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2606, '130273', '唐山高新技术产业开发区', '130200', 3, 77, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2607, '130274', '河北唐山海港经济开发区', '130200', 3, 78, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2608, '130281', '遵化市', '130200', 3, 79, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2609, '130283', '迁安市', '130200', 3, 80, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2610, '130284', '滦州市', '130200', 3, 81, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2611, '130300', '秦皇岛市', '130000', 2, 82, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2612, '130302', '海港区', '130300', 3, 83, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2613, '130303', '山海关区', '130300', 3, 84, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2614, '130304', '北戴河区', '130300', 3, 85, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2615, '130306', '抚宁区', '130300', 3, 86, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2616, '130321', '青龙满族自治县', '130300', 3, 87, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2617, '130322', '昌黎县', '130300', 3, 88, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2618, '130324', '卢龙县', '130300', 3, 89, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2619, '130371', '秦皇岛市经济技术开发区', '130300', 3, 90, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2620, '130372', '北戴河新区', '130300', 3, 91, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2621, '130400', '邯郸市', '130000', 2, 92, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2622, '130402', '邯山区', '130400', 3, 93, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2623, '130403', '丛台区', '130400', 3, 94, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2624, '130404', '复兴区', '130400', 3, 95, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2625, '130406', '峰峰矿区', '130400', 3, 96, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2626, '130407', '肥乡区', '130400', 3, 97, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2627, '130408', '永年区', '130400', 3, 98, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2628, '130423', '临漳县', '130400', 3, 99, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2629, '130424', '成安县', '130400', 3, 100, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2630, '130425', '大名县', '130400', 3, 101, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2631, '130426', '涉县', '130400', 3, 102, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2632, '130427', '磁县', '130400', 3, 103, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2633, '130430', '邱县', '130400', 3, 104, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2634, '130431', '鸡泽县', '130400', 3, 105, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2635, '130432', '广平县', '130400', 3, 106, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2636, '130433', '馆陶县', '130400', 3, 107, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2637, '130434', '魏县', '130400', 3, 108, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2638, '130435', '曲周县', '130400', 3, 109, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2639, '130471', '邯郸经济技术开发区', '130400', 3, 110, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2640, '130473', '邯郸冀南新区', '130400', 3, 111, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2641, '130481', '武安市', '130400', 3, 112, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2642, '130500', '邢台市', '130000', 2, 113, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2643, '130502', '襄都区', '130500', 3, 114, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2644, '130503', '信都区', '130500', 3, 115, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2645, '130505', '任泽区', '130500', 3, 116, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2646, '130506', '南和区', '130500', 3, 117, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2647, '130522', '临城县', '130500', 3, 118, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2648, '130523', '内丘县', '130500', 3, 119, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2649, '130524', '柏乡县', '130500', 3, 120, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2650, '130525', '隆尧县', '130500', 3, 121, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2651, '130528', '宁晋县', '130500', 3, 122, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2652, '130529', '巨鹿县', '130500', 3, 123, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2653, '130530', '新河县', '130500', 3, 124, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2654, '130531', '广宗县', '130500', 3, 125, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2655, '130532', '平乡县', '130500', 3, 126, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2656, '130533', '威县', '130500', 3, 127, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2657, '130534', '清河县', '130500', 3, 128, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2658, '130535', '临西县', '130500', 3, 129, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2659, '130571', '河北邢台经济开发区', '130500', 3, 130, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2660, '130581', '南宫市', '130500', 3, 131, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2661, '130582', '沙河市', '130500', 3, 132, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2662, '130600', '保定市', '130000', 2, 133, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2663, '130602', '竞秀区', '130600', 3, 134, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2664, '130606', '莲池区', '130600', 3, 135, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2665, '130607', '满城区', '130600', 3, 136, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2666, '130608', '清苑区', '130600', 3, 137, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2667, '130609', '徐水区', '130600', 3, 138, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2668, '130623', '涞水县', '130600', 3, 139, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2669, '130624', '阜平县', '130600', 3, 140, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2670, '130626', '定兴县', '130600', 3, 141, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2671, '130627', '唐县', '130600', 3, 142, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2672, '130628', '高阳县', '130600', 3, 143, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2673, '130629', '容城县', '130600', 3, 144, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2674, '130630', '涞源县', '130600', 3, 145, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2675, '130631', '望都县', '130600', 3, 146, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2676, '130632', '安新县', '130600', 3, 147, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2677, '130633', '易县', '130600', 3, 148, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2678, '130634', '曲阳县', '130600', 3, 149, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2679, '130635', '蠡县', '130600', 3, 150, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2680, '130636', '顺平县', '130600', 3, 151, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2681, '130637', '博野县', '130600', 3, 152, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2682, '130638', '雄县', '130600', 3, 153, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2683, '130671', '保定高新技术产业开发区', '130600', 3, 154, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2684, '130672', '保定白沟新城', '130600', 3, 155, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2685, '130681', '涿州市', '130600', 3, 156, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2686, '130682', '定州市', '130600', 3, 157, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2687, '130683', '安国市', '130600', 3, 158, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2688, '130684', '高碑店市', '130600', 3, 159, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2689, '130700', '张家口市', '130000', 2, 160, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2690, '130702', '桥东区', '130700', 3, 161, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2691, '130703', '桥西区', '130700', 3, 162, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2692, '130705', '宣化区', '130700', 3, 163, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2693, '130706', '下花园区', '130700', 3, 164, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2694, '130708', '万全区', '130700', 3, 165, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2695, '130709', '崇礼区', '130700', 3, 166, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2696, '130722', '张北县', '130700', 3, 167, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2697, '130723', '康保县', '130700', 3, 168, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2698, '130724', '沽源县', '130700', 3, 169, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2699, '130725', '尚义县', '130700', 3, 170, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2700, '130726', '蔚县', '130700', 3, 171, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2701, '130727', '阳原县', '130700', 3, 172, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2702, '130728', '怀安县', '130700', 3, 173, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2703, '130730', '怀来县', '130700', 3, 174, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2704, '130731', '涿鹿县', '130700', 3, 175, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2705, '130732', '赤城县', '130700', 3, 176, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2706, '130771', '张家口经济开发区', '130700', 3, 177, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2707, '130772', '张家口市察北管理区', '130700', 3, 178, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2708, '130773', '张家口市塞北管理区', '130700', 3, 179, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2709, '130800', '承德市', '130000', 2, 180, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2710, '130802', '双桥区', '130800', 3, 181, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2711, '130803', '双滦区', '130800', 3, 182, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2712, '130804', '鹰手营子矿区', '130800', 3, 183, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2713, '130821', '承德县', '130800', 3, 184, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2714, '130822', '兴隆县', '130800', 3, 185, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2715, '130824', '滦平县', '130800', 3, 186, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2716, '130825', '隆化县', '130800', 3, 187, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2717, '130826', '丰宁满族自治县', '130800', 3, 188, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2718, '130827', '宽城满族自治县', '130800', 3, 189, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2719, '130828', '围场满族蒙古族自治县', '130800', 3, 190, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2720, '130871', '承德高新技术产业开发区', '130800', 3, 191, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2721, '130881', '平泉市', '130800', 3, 192, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2722, '130900', '沧州市', '130000', 2, 193, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2723, '130902', '新华区', '130900', 3, 194, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2724, '130903', '运河区', '130900', 3, 195, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2725, '130921', '沧县', '130900', 3, 196, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2726, '130922', '青县', '130900', 3, 197, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2727, '130923', '东光县', '130900', 3, 198, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2728, '130924', '海兴县', '130900', 3, 199, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2729, '130925', '盐山县', '130900', 3, 200, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2730, '130926', '肃宁县', '130900', 3, 201, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2731, '130927', '南皮县', '130900', 3, 202, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2732, '130928', '吴桥县', '130900', 3, 203, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2733, '130929', '献县', '130900', 3, 204, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2734, '130930', '孟村回族自治县', '130900', 3, 205, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2735, '130971', '河北沧州经济开发区', '130900', 3, 206, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2736, '130972', '沧州高新技术产业开发区', '130900', 3, 207, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2737, '130973', '沧州渤海新区', '130900', 3, 208, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2738, '130981', '泊头市', '130900', 3, 209, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2739, '130982', '任丘市', '130900', 3, 210, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2740, '130983', '黄骅市', '130900', 3, 211, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2741, '130984', '河间市', '130900', 3, 212, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2742, '131000', '廊坊市', '130000', 2, 213, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2743, '131002', '安次区', '131000', 3, 214, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2744, '131003', '广阳区', '131000', 3, 215, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2745, '131022', '固安县', '131000', 3, 216, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2746, '131023', '永清县', '131000', 3, 217, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2747, '131024', '香河县', '131000', 3, 218, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2748, '131025', '大城县', '131000', 3, 219, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2749, '131026', '文安县', '131000', 3, 220, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2750, '131028', '大厂回族自治县', '131000', 3, 221, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2751, '131071', '廊坊经济技术开发区', '131000', 3, 222, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2752, '131081', '霸州市', '131000', 3, 223, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2753, '131082', '三河市', '131000', 3, 224, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2754, '131100', '衡水市', '130000', 2, 225, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2755, '131102', '桃城区', '131100', 3, 226, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2756, '131103', '冀州区', '131100', 3, 227, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2757, '131121', '枣强县', '131100', 3, 228, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2758, '131122', '武邑县', '131100', 3, 229, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2759, '131123', '武强县', '131100', 3, 230, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2760, '131124', '饶阳县', '131100', 3, 231, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2761, '131125', '安平县', '131100', 3, 232, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2762, '131126', '故城县', '131100', 3, 233, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2763, '131127', '景县', '131100', 3, 234, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2764, '131128', '阜城县', '131100', 3, 235, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2765, '131171', '河北衡水高新技术产业开发区', '131100', 3, 236, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2766, '131172', '衡水滨湖新区', '131100', 3, 237, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2767, '131182', '深州市', '131100', 3, 238, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2768, '140000', '山西省', NULL, 1, 239, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2769, '140100', '太原市', '140000', 2, 240, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2770, '140105', '小店区', '140100', 3, 241, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2771, '140106', '迎泽区', '140100', 3, 242, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2772, '140107', '杏花岭区', '140100', 3, 243, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2773, '140108', '尖草坪区', '140100', 3, 244, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2774, '140109', '万柏林区', '140100', 3, 245, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2775, '140110', '晋源区', '140100', 3, 246, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2776, '140121', '清徐县', '140100', 3, 247, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2777, '140122', '阳曲县', '140100', 3, 248, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2778, '140123', '娄烦县', '140100', 3, 249, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2779, '140171', '山西转型综合改革示范区', '140100', 3, 250, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2780, '140181', '古交市', '140100', 3, 251, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2781, '140200', '大同市', '140000', 2, 252, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2782, '140212', '新荣区', '140200', 3, 253, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2783, '140213', '平城区', '140200', 3, 254, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2784, '140214', '云冈区', '140200', 3, 255, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2785, '140215', '云州区', '140200', 3, 256, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2786, '140221', '阳高县', '140200', 3, 257, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2787, '140222', '天镇县', '140200', 3, 258, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2788, '140223', '广灵县', '140200', 3, 259, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2789, '140224', '灵丘县', '140200', 3, 260, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2790, '140225', '浑源县', '140200', 3, 261, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2791, '140226', '左云县', '140200', 3, 262, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2792, '140271', '山西大同经济开发区', '140200', 3, 263, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2793, '140300', '阳泉市', '140000', 2, 264, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2794, '140302', '城区', '140300', 3, 265, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2795, '140303', '矿区', '140300', 3, 266, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2796, '140311', '郊区', '140300', 3, 267, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2797, '140321', '平定县', '140300', 3, 268, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2798, '140322', '盂县', '140300', 3, 269, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2799, '140400', '长治市', '140000', 2, 270, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2800, '140403', '潞州区', '140400', 3, 271, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2801, '140404', '上党区', '140400', 3, 272, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2802, '140405', '屯留区', '140400', 3, 273, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2803, '140406', '潞城区', '140400', 3, 274, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2804, '140423', '襄垣县', '140400', 3, 275, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2805, '140425', '平顺县', '140400', 3, 276, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2806, '140426', '黎城县', '140400', 3, 277, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2807, '140427', '壶关县', '140400', 3, 278, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2808, '140428', '长子县', '140400', 3, 279, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2809, '140429', '武乡县', '140400', 3, 280, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2810, '140430', '沁县', '140400', 3, 281, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2811, '140431', '沁源县', '140400', 3, 282, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2812, '140500', '晋城市', '140000', 2, 283, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2813, '140502', '城区', '140500', 3, 284, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2814, '140521', '沁水县', '140500', 3, 285, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2815, '140522', '阳城县', '140500', 3, 286, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2816, '140524', '陵川县', '140500', 3, 287, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2817, '140525', '泽州县', '140500', 3, 288, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2818, '140581', '高平市', '140500', 3, 289, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2819, '140600', '朔州市', '140000', 2, 290, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2820, '140602', '朔城区', '140600', 3, 291, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2821, '140603', '平鲁区', '140600', 3, 292, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2822, '140621', '山阴县', '140600', 3, 293, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2823, '140622', '应县', '140600', 3, 294, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2824, '140623', '右玉县', '140600', 3, 295, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2825, '140671', '山西朔州经济开发区', '140600', 3, 296, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2826, '140681', '怀仁市', '140600', 3, 297, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2827, '140700', '晋中市', '140000', 2, 298, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2828, '140702', '榆次区', '140700', 3, 299, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2829, '140703', '太谷区', '140700', 3, 300, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2830, '140721', '榆社县', '140700', 3, 301, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2831, '140722', '左权县', '140700', 3, 302, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2832, '140723', '和顺县', '140700', 3, 303, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2833, '140724', '昔阳县', '140700', 3, 304, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2834, '140725', '寿阳县', '140700', 3, 305, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2835, '140727', '祁县', '140700', 3, 306, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2836, '140728', '平遥县', '140700', 3, 307, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2837, '140729', '灵石县', '140700', 3, 308, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2838, '140781', '介休市', '140700', 3, 309, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2839, '140800', '运城市', '140000', 2, 310, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2840, '140802', '盐湖区', '140800', 3, 311, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2841, '140821', '临猗县', '140800', 3, 312, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2842, '140822', '万荣县', '140800', 3, 313, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2843, '140823', '闻喜县', '140800', 3, 314, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2844, '140824', '稷山县', '140800', 3, 315, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2845, '140825', '新绛县', '140800', 3, 316, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2846, '140826', '绛县', '140800', 3, 317, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2847, '140827', '垣曲县', '140800', 3, 318, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2848, '140828', '夏县', '140800', 3, 319, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2849, '140829', '平陆县', '140800', 3, 320, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2850, '140830', '芮城县', '140800', 3, 321, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2851, '140881', '永济市', '140800', 3, 322, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2852, '140882', '河津市', '140800', 3, 323, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2853, '140900', '忻州市', '140000', 2, 324, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2854, '140902', '忻府区', '140900', 3, 325, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2855, '140921', '定襄县', '140900', 3, 326, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2856, '140922', '五台县', '140900', 3, 327, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2857, '140923', '代县', '140900', 3, 328, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2858, '140924', '繁峙县', '140900', 3, 329, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2859, '140925', '宁武县', '140900', 3, 330, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2860, '140926', '静乐县', '140900', 3, 331, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2861, '140927', '神池县', '140900', 3, 332, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2862, '140928', '五寨县', '140900', 3, 333, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2863, '140929', '岢岚县', '140900', 3, 334, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2864, '140930', '河曲县', '140900', 3, 335, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2865, '140931', '保德县', '140900', 3, 336, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2866, '140932', '偏关县', '140900', 3, 337, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2867, '140971', '五台山风景名胜区', '140900', 3, 338, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2868, '140981', '原平市', '140900', 3, 339, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2869, '141000', '临汾市', '140000', 2, 340, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2870, '141002', '尧都区', '141000', 3, 341, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2871, '141021', '曲沃县', '141000', 3, 342, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2872, '141022', '翼城县', '141000', 3, 343, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2873, '141023', '襄汾县', '141000', 3, 344, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2874, '141024', '洪洞县', '141000', 3, 345, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2875, '141025', '古县', '141000', 3, 346, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2876, '141026', '安泽县', '141000', 3, 347, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2877, '141027', '浮山县', '141000', 3, 348, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2878, '141028', '吉县', '141000', 3, 349, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2879, '141029', '乡宁县', '141000', 3, 350, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2880, '141030', '大宁县', '141000', 3, 351, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2881, '141031', '隰县', '141000', 3, 352, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2882, '141032', '永和县', '141000', 3, 353, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2883, '141033', '蒲县', '141000', 3, 354, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2884, '141034', '汾西县', '141000', 3, 355, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2885, '141081', '侯马市', '141000', 3, 356, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2886, '141082', '霍州市', '141000', 3, 357, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2887, '141100', '吕梁市', '140000', 2, 358, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2888, '141102', '离石区', '141100', 3, 359, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2889, '141121', '文水县', '141100', 3, 360, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2890, '141122', '交城县', '141100', 3, 361, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2891, '141123', '兴县', '141100', 3, 362, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2892, '141124', '临县', '141100', 3, 363, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2893, '141125', '柳林县', '141100', 3, 364, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2894, '141126', '石楼县', '141100', 3, 365, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2895, '141127', '岚县', '141100', 3, 366, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2896, '141128', '方山县', '141100', 3, 367, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2897, '141129', '中阳县', '141100', 3, 368, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2898, '141130', '交口县', '141100', 3, 369, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2899, '141181', '孝义市', '141100', 3, 370, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2900, '141182', '汾阳市', '141100', 3, 371, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2901, '150000', '内蒙古自治区', NULL, 1, 372, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2902, '150100', '呼和浩特市', '150000', 2, 373, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2903, '150102', '新城区', '150100', 3, 374, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2904, '150103', '回民区', '150100', 3, 375, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2905, '150104', '玉泉区', '150100', 3, 376, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2906, '150105', '赛罕区', '150100', 3, 377, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2907, '150121', '土默特左旗', '150100', 3, 378, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2908, '150122', '托克托县', '150100', 3, 379, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2909, '150123', '和林格尔县', '150100', 3, 380, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2910, '150124', '清水河县', '150100', 3, 381, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2911, '150125', '武川县', '150100', 3, 382, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2912, '150172', '呼和浩特经济技术开发区', '150100', 3, 383, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2913, '150200', '包头市', '150000', 2, 384, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2914, '150202', '东河区', '150200', 3, 385, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2915, '150203', '昆都仑区', '150200', 3, 386, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2916, '150204', '青山区', '150200', 3, 387, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2917, '150205', '石拐区', '150200', 3, 388, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2918, '150206', '白云鄂博矿区', '150200', 3, 389, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2919, '150207', '九原区', '150200', 3, 390, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2920, '150221', '土默特右旗', '150200', 3, 391, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2921, '150222', '固阳县', '150200', 3, 392, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2922, '150223', '达尔罕茂明安联合旗', '150200', 3, 393, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2923, '150271', '包头稀土高新技术产业开发区', '150200', 3, 394, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2924, '150300', '乌海市', '150000', 2, 395, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2925, '150302', '海勃湾区', '150300', 3, 396, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2926, '150303', '海南区', '150300', 3, 397, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2927, '150304', '乌达区', '150300', 3, 398, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2928, '150400', '赤峰市', '150000', 2, 399, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2929, '150402', '红山区', '150400', 3, 400, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2930, '150403', '元宝山区', '150400', 3, 401, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2931, '150404', '松山区', '150400', 3, 402, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2932, '150421', '阿鲁科尔沁旗', '150400', 3, 403, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2933, '150422', '巴林左旗', '150400', 3, 404, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2934, '150423', '巴林右旗', '150400', 3, 405, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2935, '150424', '林西县', '150400', 3, 406, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2936, '150425', '克什克腾旗', '150400', 3, 407, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2937, '150426', '翁牛特旗', '150400', 3, 408, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2938, '150428', '喀喇沁旗', '150400', 3, 409, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2939, '150429', '宁城县', '150400', 3, 410, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2940, '150430', '敖汉旗', '150400', 3, 411, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2941, '150500', '通辽市', '150000', 2, 412, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2942, '150502', '科尔沁区', '150500', 3, 413, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2943, '150521', '科尔沁左翼中旗', '150500', 3, 414, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2944, '150522', '科尔沁左翼后旗', '150500', 3, 415, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2945, '150523', '开鲁县', '150500', 3, 416, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2946, '150524', '库伦旗', '150500', 3, 417, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2947, '150525', '奈曼旗', '150500', 3, 418, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2948, '150526', '扎鲁特旗', '150500', 3, 419, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2949, '150571', '通辽经济技术开发区', '150500', 3, 420, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2950, '150581', '霍林郭勒市', '150500', 3, 421, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2951, '150600', '鄂尔多斯市', '150000', 2, 422, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2952, '150602', '东胜区', '150600', 3, 423, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2953, '150603', '康巴什区', '150600', 3, 424, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2954, '150621', '达拉特旗', '150600', 3, 425, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2955, '150622', '准格尔旗', '150600', 3, 426, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2956, '150623', '鄂托克前旗', '150600', 3, 427, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2957, '150624', '鄂托克旗', '150600', 3, 428, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2958, '150625', '杭锦旗', '150600', 3, 429, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2959, '150626', '乌审旗', '150600', 3, 430, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2960, '150627', '伊金霍洛旗', '150600', 3, 431, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2961, '150700', '呼伦贝尔市', '150000', 2, 432, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2962, '150702', '海拉尔区', '150700', 3, 433, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2963, '150703', '扎赉诺尔区', '150700', 3, 434, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2964, '150721', '阿荣旗', '150700', 3, 435, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2965, '150722', '莫力达瓦达斡尔族自治旗', '150700', 3, 436, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2966, '150723', '鄂伦春自治旗', '150700', 3, 437, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2967, '150724', '鄂温克族自治旗', '150700', 3, 438, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2968, '150725', '陈巴尔虎旗', '150700', 3, 439, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2969, '150726', '新巴尔虎左旗', '150700', 3, 440, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2970, '150727', '新巴尔虎右旗', '150700', 3, 441, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2971, '150781', '满洲里市', '150700', 3, 442, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2972, '150782', '牙克石市', '150700', 3, 443, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2973, '150783', '扎兰屯市', '150700', 3, 444, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2974, '150784', '额尔古纳市', '150700', 3, 445, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2975, '150785', '根河市', '150700', 3, 446, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2976, '150800', '巴彦淖尔市', '150000', 2, 447, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2977, '150802', '临河区', '150800', 3, 448, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2978, '150821', '五原县', '150800', 3, 449, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2979, '150822', '磴口县', '150800', 3, 450, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2980, '150823', '乌拉特前旗', '150800', 3, 451, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2981, '150824', '乌拉特中旗', '150800', 3, 452, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2982, '150825', '乌拉特后旗', '150800', 3, 453, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2983, '150826', '杭锦后旗', '150800', 3, 454, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2984, '150900', '乌兰察布市', '150000', 2, 455, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2985, '150902', '集宁区', '150900', 3, 456, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2986, '150921', '卓资县', '150900', 3, 457, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2987, '150922', '化德县', '150900', 3, 458, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2988, '150923', '商都县', '150900', 3, 459, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2989, '150924', '兴和县', '150900', 3, 460, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2990, '150925', '凉城县', '150900', 3, 461, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2991, '150926', '察哈尔右翼前旗', '150900', 3, 462, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2992, '150927', '察哈尔右翼中旗', '150900', 3, 463, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2993, '150928', '察哈尔右翼后旗', '150900', 3, 464, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2994, '150929', '四子王旗', '150900', 3, 465, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2995, '150981', '丰镇市', '150900', 3, 466, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2996, '152200', '兴安盟', '150000', 2, 467, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2997, '152201', '乌兰浩特市', '152200', 3, 468, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2998, '152202', '阿尔山市', '152200', 3, 469, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (2999, '152221', '科尔沁右翼前旗', '152200', 3, 470, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3000, '152222', '科尔沁右翼中旗', '152200', 3, 471, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3001, '152223', '扎赉特旗', '152200', 3, 472, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3002, '152224', '突泉县', '152200', 3, 473, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3003, '152500', '锡林郭勒盟', '150000', 2, 474, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3004, '152501', '二连浩特市', '152500', 3, 475, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3005, '152502', '锡林浩特市', '152500', 3, 476, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3006, '152522', '阿巴嘎旗', '152500', 3, 477, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3007, '152523', '苏尼特左旗', '152500', 3, 478, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3008, '152524', '苏尼特右旗', '152500', 3, 479, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3009, '152525', '东乌珠穆沁旗', '152500', 3, 480, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3010, '152526', '西乌珠穆沁旗', '152500', 3, 481, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3011, '152527', '太仆寺旗', '152500', 3, 482, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3012, '152528', '镶黄旗', '152500', 3, 483, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3013, '152529', '正镶白旗', '152500', 3, 484, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3014, '152530', '正蓝旗', '152500', 3, 485, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3015, '152531', '多伦县', '152500', 3, 486, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3016, '152571', '乌拉盖管理区管委会', '152500', 3, 487, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3017, '152900', '阿拉善盟', '150000', 2, 488, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3018, '152921', '阿拉善左旗', '152900', 3, 489, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3019, '152922', '阿拉善右旗', '152900', 3, 490, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3020, '152923', '额济纳旗', '152900', 3, 491, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3021, '152971', '内蒙古阿拉善高新技术产业开发区', '152900', 3, 492, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3022, '210000', '辽宁省', NULL, 1, 493, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3023, '210100', '沈阳市', '210000', 2, 494, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3024, '210102', '和平区', '210100', 3, 495, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3025, '210103', '沈河区', '210100', 3, 496, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3026, '210104', '大东区', '210100', 3, 497, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3027, '210105', '皇姑区', '210100', 3, 498, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3028, '210106', '铁西区', '210100', 3, 499, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3029, '210111', '苏家屯区', '210100', 3, 500, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3030, '210112', '浑南区', '210100', 3, 501, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3031, '210113', '沈北新区', '210100', 3, 502, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3032, '210114', '于洪区', '210100', 3, 503, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3033, '210115', '辽中区', '210100', 3, 504, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3034, '210123', '康平县', '210100', 3, 505, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3035, '210124', '法库县', '210100', 3, 506, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3036, '210181', '新民市', '210100', 3, 507, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3037, '210200', '大连市', '210000', 2, 508, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3038, '210202', '中山区', '210200', 3, 509, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3039, '210203', '西岗区', '210200', 3, 510, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3040, '210204', '沙河口区', '210200', 3, 511, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3041, '210211', '甘井子区', '210200', 3, 512, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3042, '210212', '旅顺口区', '210200', 3, 513, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3043, '210213', '金州区', '210200', 3, 514, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3044, '210214', '普兰店区', '210200', 3, 515, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3045, '210224', '长海县', '210200', 3, 516, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3046, '210281', '瓦房店市', '210200', 3, 517, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3047, '210283', '庄河市', '210200', 3, 518, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3048, '210300', '鞍山市', '210000', 2, 519, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3049, '210302', '铁东区', '210300', 3, 520, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3050, '210303', '铁西区', '210300', 3, 521, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3051, '210304', '立山区', '210300', 3, 522, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3052, '210311', '千山区', '210300', 3, 523, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3053, '210321', '台安县', '210300', 3, 524, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3054, '210323', '岫岩满族自治县', '210300', 3, 525, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3055, '210381', '海城市', '210300', 3, 526, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3056, '210400', '抚顺市', '210000', 2, 527, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3057, '210402', '新抚区', '210400', 3, 528, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3058, '210403', '东洲区', '210400', 3, 529, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3059, '210404', '望花区', '210400', 3, 530, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3060, '210411', '顺城区', '210400', 3, 531, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3061, '210421', '抚顺县', '210400', 3, 532, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3062, '210422', '新宾满族自治县', '210400', 3, 533, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3063, '210423', '清原满族自治县', '210400', 3, 534, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3064, '210500', '本溪市', '210000', 2, 535, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3065, '210502', '平山区', '210500', 3, 536, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3066, '210503', '溪湖区', '210500', 3, 537, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3067, '210504', '明山区', '210500', 3, 538, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3068, '210505', '南芬区', '210500', 3, 539, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3069, '210521', '本溪满族自治县', '210500', 3, 540, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3070, '210522', '桓仁满族自治县', '210500', 3, 541, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3071, '210600', '丹东市', '210000', 2, 542, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3072, '210602', '元宝区', '210600', 3, 543, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3073, '210603', '振兴区', '210600', 3, 544, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3074, '210604', '振安区', '210600', 3, 545, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3075, '210624', '宽甸满族自治县', '210600', 3, 546, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3076, '210681', '东港市', '210600', 3, 547, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3077, '210682', '凤城市', '210600', 3, 548, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3078, '210700', '锦州市', '210000', 2, 549, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3079, '210702', '古塔区', '210700', 3, 550, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3080, '210703', '凌河区', '210700', 3, 551, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3081, '210711', '太和区', '210700', 3, 552, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3082, '210726', '黑山县', '210700', 3, 553, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3083, '210727', '义县', '210700', 3, 554, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3084, '210781', '凌海市', '210700', 3, 555, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3085, '210782', '北镇市', '210700', 3, 556, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3086, '210800', '营口市', '210000', 2, 557, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3087, '210802', '站前区', '210800', 3, 558, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3088, '210803', '西市区', '210800', 3, 559, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3089, '210804', '鲅鱼圈区', '210800', 3, 560, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3090, '210811', '老边区', '210800', 3, 561, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3091, '210881', '盖州市', '210800', 3, 562, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3092, '210882', '大石桥市', '210800', 3, 563, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3093, '210900', '阜新市', '210000', 2, 564, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3094, '210902', '海州区', '210900', 3, 565, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3095, '210903', '新邱区', '210900', 3, 566, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3096, '210904', '太平区', '210900', 3, 567, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3097, '210905', '清河门区', '210900', 3, 568, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3098, '210911', '细河区', '210900', 3, 569, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3099, '210921', '阜新蒙古族自治县', '210900', 3, 570, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3100, '210922', '彰武县', '210900', 3, 571, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3101, '211000', '辽阳市', '210000', 2, 572, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3102, '211002', '白塔区', '211000', 3, 573, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3103, '211003', '文圣区', '211000', 3, 574, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3104, '211004', '宏伟区', '211000', 3, 575, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3105, '211005', '弓长岭区', '211000', 3, 576, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3106, '211011', '太子河区', '211000', 3, 577, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3107, '211021', '辽阳县', '211000', 3, 578, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3108, '211081', '灯塔市', '211000', 3, 579, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3109, '211100', '盘锦市', '210000', 2, 580, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3110, '211102', '双台子区', '211100', 3, 581, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3111, '211103', '兴隆台区', '211100', 3, 582, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3112, '211104', '大洼区', '211100', 3, 583, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3113, '211122', '盘山县', '211100', 3, 584, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3114, '211200', '铁岭市', '210000', 2, 585, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3115, '211202', '银州区', '211200', 3, 586, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3116, '211204', '清河区', '211200', 3, 587, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3117, '211221', '铁岭县', '211200', 3, 588, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3118, '211223', '西丰县', '211200', 3, 589, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3119, '211224', '昌图县', '211200', 3, 590, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3120, '211281', '调兵山市', '211200', 3, 591, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3121, '211282', '开原市', '211200', 3, 592, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3122, '211300', '朝阳市', '210000', 2, 593, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3123, '211302', '双塔区', '211300', 3, 594, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3124, '211303', '龙城区', '211300', 3, 595, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3125, '211321', '朝阳县', '211300', 3, 596, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3126, '211322', '建平县', '211300', 3, 597, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3127, '211324', '喀喇沁左翼蒙古族自治县', '211300', 3, 598, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3128, '211381', '北票市', '211300', 3, 599, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3129, '211382', '凌源市', '211300', 3, 600, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3130, '211400', '葫芦岛市', '210000', 2, 601, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3131, '211402', '连山区', '211400', 3, 602, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3132, '211403', '龙港区', '211400', 3, 603, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3133, '211404', '南票区', '211400', 3, 604, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3134, '211421', '绥中县', '211400', 3, 605, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3135, '211422', '建昌县', '211400', 3, 606, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3136, '211481', '兴城市', '211400', 3, 607, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3137, '220000', '吉林省', NULL, 1, 608, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3138, '220100', '长春市', '220000', 2, 609, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3139, '220102', '南关区', '220100', 3, 610, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3140, '220103', '宽城区', '220100', 3, 611, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3141, '220104', '朝阳区', '220100', 3, 612, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3142, '220105', '二道区', '220100', 3, 613, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3143, '220106', '绿园区', '220100', 3, 614, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3144, '220112', '双阳区', '220100', 3, 615, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3145, '220113', '九台区', '220100', 3, 616, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3146, '220122', '农安县', '220100', 3, 617, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3147, '220171', '长春经济技术开发区', '220100', 3, 618, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3148, '220172', '长春净月高新技术产业开发区', '220100', 3, 619, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3149, '220173', '长春高新技术产业开发区', '220100', 3, 620, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3150, '220174', '长春汽车经济技术开发区', '220100', 3, 621, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3151, '220182', '榆树市', '220100', 3, 622, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3152, '220183', '德惠市', '220100', 3, 623, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3153, '220184', '公主岭市', '220100', 3, 624, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3154, '220200', '吉林市', '220000', 2, 625, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3155, '220202', '昌邑区', '220200', 3, 626, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3156, '220203', '龙潭区', '220200', 3, 627, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3157, '220204', '船营区', '220200', 3, 628, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3158, '220211', '丰满区', '220200', 3, 629, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3159, '220221', '永吉县', '220200', 3, 630, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3160, '220271', '吉林经济开发区', '220200', 3, 631, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3161, '220272', '吉林高新技术产业开发区', '220200', 3, 632, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3162, '220273', '吉林中国新加坡食品区', '220200', 3, 633, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3163, '220281', '蛟河市', '220200', 3, 634, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3164, '220282', '桦甸市', '220200', 3, 635, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3165, '220283', '舒兰市', '220200', 3, 636, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3166, '220284', '磐石市', '220200', 3, 637, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3167, '220300', '四平市', '220000', 2, 638, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3168, '220302', '铁西区', '220300', 3, 639, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3169, '220303', '铁东区', '220300', 3, 640, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3170, '220322', '梨树县', '220300', 3, 641, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3171, '220323', '伊通满族自治县', '220300', 3, 642, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3172, '220382', '双辽市', '220300', 3, 643, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3173, '220400', '辽源市', '220000', 2, 644, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3174, '220402', '龙山区', '220400', 3, 645, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3175, '220403', '西安区', '220400', 3, 646, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3176, '220421', '东丰县', '220400', 3, 647, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3177, '220422', '东辽县', '220400', 3, 648, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3178, '220500', '通化市', '220000', 2, 649, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3179, '220502', '东昌区', '220500', 3, 650, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3180, '220503', '二道江区', '220500', 3, 651, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3181, '220521', '通化县', '220500', 3, 652, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3182, '220523', '辉南县', '220500', 3, 653, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3183, '220524', '柳河县', '220500', 3, 654, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3184, '220581', '梅河口市', '220500', 3, 655, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3185, '220582', '集安市', '220500', 3, 656, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3186, '220600', '白山市', '220000', 2, 657, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3187, '220602', '浑江区', '220600', 3, 658, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3188, '220605', '江源区', '220600', 3, 659, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3189, '220621', '抚松县', '220600', 3, 660, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3190, '220622', '靖宇县', '220600', 3, 661, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3191, '220623', '长白朝鲜族自治县', '220600', 3, 662, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3192, '220681', '临江市', '220600', 3, 663, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3193, '220700', '松原市', '220000', 2, 664, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3194, '220702', '宁江区', '220700', 3, 665, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3195, '220721', '前郭尔罗斯蒙古族自治县', '220700', 3, 666, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3196, '220722', '长岭县', '220700', 3, 667, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3197, '220723', '乾安县', '220700', 3, 668, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3198, '220771', '吉林松原经济开发区', '220700', 3, 669, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3199, '220781', '扶余市', '220700', 3, 670, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3200, '220800', '白城市', '220000', 2, 671, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3201, '220802', '洮北区', '220800', 3, 672, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3202, '220821', '镇赉县', '220800', 3, 673, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3203, '220822', '通榆县', '220800', 3, 674, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3204, '220871', '吉林白城经济开发区', '220800', 3, 675, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3205, '220881', '洮南市', '220800', 3, 676, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3206, '220882', '大安市', '220800', 3, 677, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3207, '222400', '延边朝鲜族自治州', '220000', 2, 678, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3208, '222401', '延吉市', '222400', 3, 679, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3209, '222402', '图们市', '222400', 3, 680, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3210, '222403', '敦化市', '222400', 3, 681, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3211, '222404', '珲春市', '222400', 3, 682, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3212, '222405', '龙井市', '222400', 3, 683, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3213, '222406', '和龙市', '222400', 3, 684, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3214, '222424', '汪清县', '222400', 3, 685, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3215, '222426', '安图县', '222400', 3, 686, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3216, '230000', '黑龙江省', NULL, 1, 687, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3217, '230100', '哈尔滨市', '230000', 2, 688, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3218, '230102', '道里区', '230100', 3, 689, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3219, '230103', '南岗区', '230100', 3, 690, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3220, '230104', '道外区', '230100', 3, 691, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3221, '230108', '平房区', '230100', 3, 692, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3222, '230109', '松北区', '230100', 3, 693, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3223, '230110', '香坊区', '230100', 3, 694, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3224, '230111', '呼兰区', '230100', 3, 695, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3225, '230112', '阿城区', '230100', 3, 696, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3226, '230113', '双城区', '230100', 3, 697, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3227, '230123', '依兰县', '230100', 3, 698, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3228, '230124', '方正县', '230100', 3, 699, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3229, '230125', '宾县', '230100', 3, 700, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3230, '230126', '巴彦县', '230100', 3, 701, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3231, '230127', '木兰县', '230100', 3, 702, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3232, '230128', '通河县', '230100', 3, 703, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3233, '230129', '延寿县', '230100', 3, 704, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3234, '230183', '尚志市', '230100', 3, 705, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3235, '230184', '五常市', '230100', 3, 706, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3236, '230200', '齐齐哈尔市', '230000', 2, 707, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3237, '230202', '龙沙区', '230200', 3, 708, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3238, '230203', '建华区', '230200', 3, 709, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3239, '230204', '铁锋区', '230200', 3, 710, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3240, '230205', '昂昂溪区', '230200', 3, 711, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3241, '230206', '富拉尔基区', '230200', 3, 712, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3242, '230207', '碾子山区', '230200', 3, 713, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3243, '230208', '梅里斯达斡尔族区', '230200', 3, 714, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3244, '230221', '龙江县', '230200', 3, 715, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3245, '230223', '依安县', '230200', 3, 716, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3246, '230224', '泰来县', '230200', 3, 717, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3247, '230225', '甘南县', '230200', 3, 718, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3248, '230227', '富裕县', '230200', 3, 719, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3249, '230229', '克山县', '230200', 3, 720, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3250, '230230', '克东县', '230200', 3, 721, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3251, '230231', '拜泉县', '230200', 3, 722, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3252, '230281', '讷河市', '230200', 3, 723, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3253, '230300', '鸡西市', '230000', 2, 724, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3254, '230302', '鸡冠区', '230300', 3, 725, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3255, '230303', '恒山区', '230300', 3, 726, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3256, '230304', '滴道区', '230300', 3, 727, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3257, '230305', '梨树区', '230300', 3, 728, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3258, '230306', '城子河区', '230300', 3, 729, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3259, '230307', '麻山区', '230300', 3, 730, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3260, '230321', '鸡东县', '230300', 3, 731, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3261, '230381', '虎林市', '230300', 3, 732, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3262, '230382', '密山市', '230300', 3, 733, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3263, '230400', '鹤岗市', '230000', 2, 734, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3264, '230402', '向阳区', '230400', 3, 735, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3265, '230403', '工农区', '230400', 3, 736, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3266, '230404', '南山区', '230400', 3, 737, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3267, '230405', '兴安区', '230400', 3, 738, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3268, '230406', '东山区', '230400', 3, 739, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3269, '230407', '兴山区', '230400', 3, 740, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3270, '230421', '萝北县', '230400', 3, 741, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3271, '230422', '绥滨县', '230400', 3, 742, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3272, '230500', '双鸭山市', '230000', 2, 743, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3273, '230502', '尖山区', '230500', 3, 744, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3274, '230503', '岭东区', '230500', 3, 745, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3275, '230505', '四方台区', '230500', 3, 746, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3276, '230506', '宝山区', '230500', 3, 747, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3277, '230521', '集贤县', '230500', 3, 748, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3278, '230522', '友谊县', '230500', 3, 749, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3279, '230523', '宝清县', '230500', 3, 750, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3280, '230524', '饶河县', '230500', 3, 751, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3281, '230600', '大庆市', '230000', 2, 752, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3282, '230602', '萨尔图区', '230600', 3, 753, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3283, '230603', '龙凤区', '230600', 3, 754, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3284, '230604', '让胡路区', '230600', 3, 755, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3285, '230605', '红岗区', '230600', 3, 756, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3286, '230606', '大同区', '230600', 3, 757, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3287, '230621', '肇州县', '230600', 3, 758, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3288, '230622', '肇源县', '230600', 3, 759, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3289, '230623', '林甸县', '230600', 3, 760, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3290, '230624', '杜尔伯特蒙古族自治县', '230600', 3, 761, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3291, '230671', '大庆高新技术产业开发区', '230600', 3, 762, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3292, '230700', '伊春市', '230000', 2, 763, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3293, '230717', '伊美区', '230700', 3, 764, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3294, '230718', '乌翠区', '230700', 3, 765, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3295, '230719', '友好区', '230700', 3, 766, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3296, '230722', '嘉荫县', '230700', 3, 767, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3297, '230723', '汤旺县', '230700', 3, 768, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3298, '230724', '丰林县', '230700', 3, 769, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3299, '230725', '大箐山县', '230700', 3, 770, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3300, '230726', '南岔县', '230700', 3, 771, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3301, '230751', '金林区', '230700', 3, 772, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3302, '230781', '铁力市', '230700', 3, 773, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3303, '230800', '佳木斯市', '230000', 2, 774, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3304, '230803', '向阳区', '230800', 3, 775, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3305, '230804', '前进区', '230800', 3, 776, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3306, '230805', '东风区', '230800', 3, 777, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3307, '230811', '郊区', '230800', 3, 778, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3308, '230822', '桦南县', '230800', 3, 779, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3309, '230826', '桦川县', '230800', 3, 780, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3310, '230828', '汤原县', '230800', 3, 781, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3311, '230881', '同江市', '230800', 3, 782, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3312, '230882', '富锦市', '230800', 3, 783, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3313, '230883', '抚远市', '230800', 3, 784, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3314, '230900', '七台河市', '230000', 2, 785, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3315, '230902', '新兴区', '230900', 3, 786, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3316, '230903', '桃山区', '230900', 3, 787, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3317, '230904', '茄子河区', '230900', 3, 788, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3318, '230921', '勃利县', '230900', 3, 789, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3319, '231000', '牡丹江市', '230000', 2, 790, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3320, '231002', '东安区', '231000', 3, 791, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3321, '231003', '阳明区', '231000', 3, 792, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3322, '231004', '爱民区', '231000', 3, 793, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3323, '231005', '西安区', '231000', 3, 794, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3324, '231025', '林口县', '231000', 3, 795, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3325, '231081', '绥芬河市', '231000', 3, 796, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3326, '231083', '海林市', '231000', 3, 797, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3327, '231084', '宁安市', '231000', 3, 798, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3328, '231085', '穆棱市', '231000', 3, 799, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3329, '231086', '东宁市', '231000', 3, 800, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3330, '231100', '黑河市', '230000', 2, 801, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3331, '231102', '爱辉区', '231100', 3, 802, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3332, '231123', '逊克县', '231100', 3, 803, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3333, '231124', '孙吴县', '231100', 3, 804, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3334, '231181', '北安市', '231100', 3, 805, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3335, '231182', '五大连池市', '231100', 3, 806, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3336, '231183', '嫩江市', '231100', 3, 807, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3337, '231200', '绥化市', '230000', 2, 808, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3338, '231202', '北林区', '231200', 3, 809, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3339, '231221', '望奎县', '231200', 3, 810, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3340, '231222', '兰西县', '231200', 3, 811, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3341, '231223', '青冈县', '231200', 3, 812, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3342, '231224', '庆安县', '231200', 3, 813, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3343, '231225', '明水县', '231200', 3, 814, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3344, '231226', '绥棱县', '231200', 3, 815, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3345, '231281', '安达市', '231200', 3, 816, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3346, '231282', '肇东市', '231200', 3, 817, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3347, '231283', '海伦市', '231200', 3, 818, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3348, '232700', '大兴安岭地区', '230000', 2, 819, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3349, '232701', '漠河市', '232700', 3, 820, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3350, '232721', '呼玛县', '232700', 3, 821, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3351, '232722', '塔河县', '232700', 3, 822, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3352, '232761', '加格达奇区', '232700', 3, 823, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3353, '232762', '松岭区', '232700', 3, 824, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3354, '232763', '新林区', '232700', 3, 825, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3355, '232764', '呼中区', '232700', 3, 826, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3356, '310000', '上海市', NULL, 1, 827, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3357, '310100', '上海市', '310000', 2, 828, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3358, '310101', '黄浦区', '310100', 3, 829, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3359, '310104', '徐汇区', '310100', 3, 830, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3360, '310105', '长宁区', '310100', 3, 831, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3361, '310106', '静安区', '310100', 3, 832, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3362, '310107', '普陀区', '310100', 3, 833, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3363, '310109', '虹口区', '310100', 3, 834, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3364, '310110', '杨浦区', '310100', 3, 835, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3365, '310112', '闵行区', '310100', 3, 836, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3366, '310113', '宝山区', '310100', 3, 837, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3367, '310114', '嘉定区', '310100', 3, 838, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3368, '310115', '浦东新区', '310100', 3, 839, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3369, '310116', '金山区', '310100', 3, 840, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3370, '310117', '松江区', '310100', 3, 841, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3371, '310118', '青浦区', '310100', 3, 842, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3372, '310120', '奉贤区', '310100', 3, 843, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3373, '310151', '崇明区', '310100', 3, 844, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3374, '320000', '江苏省', NULL, 1, 845, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3375, '320100', '南京市', '320000', 2, 846, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3376, '320102', '玄武区', '320100', 3, 847, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3377, '320104', '秦淮区', '320100', 3, 848, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3378, '320105', '建邺区', '320100', 3, 849, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3379, '320106', '鼓楼区', '320100', 3, 850, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3380, '320111', '浦口区', '320100', 3, 851, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3381, '320113', '栖霞区', '320100', 3, 852, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3382, '320114', '雨花台区', '320100', 3, 853, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3383, '320115', '江宁区', '320100', 3, 854, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3384, '320116', '六合区', '320100', 3, 855, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3385, '320117', '溧水区', '320100', 3, 856, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3386, '320118', '高淳区', '320100', 3, 857, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3387, '320200', '无锡市', '320000', 2, 858, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3388, '320205', '锡山区', '320200', 3, 859, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3389, '320206', '惠山区', '320200', 3, 860, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3390, '320211', '滨湖区', '320200', 3, 861, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3391, '320213', '梁溪区', '320200', 3, 862, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3392, '320214', '新吴区', '320200', 3, 863, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3393, '320281', '江阴市', '320200', 3, 864, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3394, '320282', '宜兴市', '320200', 3, 865, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3395, '320300', '徐州市', '320000', 2, 866, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3396, '320302', '鼓楼区', '320300', 3, 867, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3397, '320303', '云龙区', '320300', 3, 868, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3398, '320305', '贾汪区', '320300', 3, 869, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3399, '320311', '泉山区', '320300', 3, 870, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3400, '320312', '铜山区', '320300', 3, 871, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3401, '320321', '丰县', '320300', 3, 872, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3402, '320322', '沛县', '320300', 3, 873, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3403, '320324', '睢宁县', '320300', 3, 874, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3404, '320371', '徐州经济技术开发区', '320300', 3, 875, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3405, '320381', '新沂市', '320300', 3, 876, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3406, '320382', '邳州市', '320300', 3, 877, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3407, '320400', '常州市', '320000', 2, 878, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3408, '320402', '天宁区', '320400', 3, 879, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3409, '320404', '钟楼区', '320400', 3, 880, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3410, '320411', '新北区', '320400', 3, 881, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3411, '320412', '武进区', '320400', 3, 882, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3412, '320413', '金坛区', '320400', 3, 883, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3413, '320481', '溧阳市', '320400', 3, 884, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3414, '320500', '苏州市', '320000', 2, 885, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3415, '320505', '虎丘区', '320500', 3, 886, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3416, '320506', '吴中区', '320500', 3, 887, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3417, '320507', '相城区', '320500', 3, 888, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3418, '320508', '姑苏区', '320500', 3, 889, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3419, '320509', '吴江区', '320500', 3, 890, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3420, '320576', '苏州工业园区', '320500', 3, 891, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3421, '320581', '常熟市', '320500', 3, 892, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3422, '320582', '张家港市', '320500', 3, 893, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3423, '320583', '昆山市', '320500', 3, 894, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3424, '320585', '太仓市', '320500', 3, 895, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3425, '320600', '南通市', '320000', 2, 896, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3426, '320612', '通州区', '320600', 3, 897, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3427, '320613', '崇川区', '320600', 3, 898, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3428, '320614', '海门区', '320600', 3, 899, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3429, '320623', '如东县', '320600', 3, 900, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3430, '320671', '南通经济技术开发区', '320600', 3, 901, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3431, '320681', '启东市', '320600', 3, 902, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3432, '320682', '如皋市', '320600', 3, 903, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3433, '320685', '海安市', '320600', 3, 904, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3434, '320700', '连云港市', '320000', 2, 905, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3435, '320703', '连云区', '320700', 3, 906, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3436, '320706', '海州区', '320700', 3, 907, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3437, '320707', '赣榆区', '320700', 3, 908, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3438, '320722', '东海县', '320700', 3, 909, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3439, '320723', '灌云县', '320700', 3, 910, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3440, '320724', '灌南县', '320700', 3, 911, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3441, '320771', '连云港经济技术开发区', '320700', 3, 912, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3442, '320800', '淮安市', '320000', 2, 913, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3443, '320803', '淮安区', '320800', 3, 914, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3444, '320804', '淮阴区', '320800', 3, 915, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3445, '320812', '清江浦区', '320800', 3, 916, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3446, '320813', '洪泽区', '320800', 3, 917, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3447, '320826', '涟水县', '320800', 3, 918, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3448, '320830', '盱眙县', '320800', 3, 919, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3449, '320831', '金湖县', '320800', 3, 920, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3450, '320871', '淮安经济技术开发区', '320800', 3, 921, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3451, '320900', '盐城市', '320000', 2, 922, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3452, '320902', '亭湖区', '320900', 3, 923, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3453, '320903', '盐都区', '320900', 3, 924, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3454, '320904', '大丰区', '320900', 3, 925, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3455, '320921', '响水县', '320900', 3, 926, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3456, '320922', '滨海县', '320900', 3, 927, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3457, '320923', '阜宁县', '320900', 3, 928, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3458, '320924', '射阳县', '320900', 3, 929, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3459, '320925', '建湖县', '320900', 3, 930, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3460, '320971', '盐城经济技术开发区', '320900', 3, 931, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3461, '320981', '东台市', '320900', 3, 932, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3462, '321000', '扬州市', '320000', 2, 933, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3463, '321002', '广陵区', '321000', 3, 934, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3464, '321003', '邗江区', '321000', 3, 935, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3465, '321012', '江都区', '321000', 3, 936, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3466, '321023', '宝应县', '321000', 3, 937, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3467, '321071', '扬州经济技术开发区', '321000', 3, 938, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3468, '321081', '仪征市', '321000', 3, 939, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3469, '321084', '高邮市', '321000', 3, 940, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3470, '321100', '镇江市', '320000', 2, 941, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3471, '321102', '京口区', '321100', 3, 942, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3472, '321111', '润州区', '321100', 3, 943, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3473, '321112', '丹徒区', '321100', 3, 944, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3474, '321171', '镇江新区', '321100', 3, 945, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3475, '321181', '丹阳市', '321100', 3, 946, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3476, '321182', '扬中市', '321100', 3, 947, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3477, '321183', '句容市', '321100', 3, 948, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3478, '321200', '泰州市', '320000', 2, 949, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3479, '321202', '海陵区', '321200', 3, 950, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3480, '321203', '高港区', '321200', 3, 951, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3481, '321204', '姜堰区', '321200', 3, 952, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3482, '321281', '兴化市', '321200', 3, 953, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3483, '321282', '靖江市', '321200', 3, 954, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3484, '321283', '泰兴市', '321200', 3, 955, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3485, '321300', '宿迁市', '320000', 2, 956, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3486, '321302', '宿城区', '321300', 3, 957, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3487, '321311', '宿豫区', '321300', 3, 958, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3488, '321322', '沭阳县', '321300', 3, 959, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3489, '321323', '泗阳县', '321300', 3, 960, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3490, '321324', '泗洪县', '321300', 3, 961, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3491, '321371', '宿迁经济技术开发区', '321300', 3, 962, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3492, '330000', '浙江省', NULL, 1, 963, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3493, '330100', '杭州市', '330000', 2, 964, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3494, '330102', '上城区', '330100', 3, 965, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3495, '330105', '拱墅区', '330100', 3, 966, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3496, '330106', '西湖区', '330100', 3, 967, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3497, '330108', '滨江区', '330100', 3, 968, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3498, '330109', '萧山区', '330100', 3, 969, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3499, '330110', '余杭区', '330100', 3, 970, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3500, '330111', '富阳区', '330100', 3, 971, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3501, '330112', '临安区', '330100', 3, 972, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3502, '330113', '临平区', '330100', 3, 973, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3503, '330114', '钱塘区', '330100', 3, 974, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3504, '330122', '桐庐县', '330100', 3, 975, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3505, '330127', '淳安县', '330100', 3, 976, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3506, '330182', '建德市', '330100', 3, 977, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3507, '330200', '宁波市', '330000', 2, 978, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3508, '330203', '海曙区', '330200', 3, 979, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3509, '330205', '江北区', '330200', 3, 980, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3510, '330206', '北仑区', '330200', 3, 981, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3511, '330211', '镇海区', '330200', 3, 982, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3512, '330212', '鄞州区', '330200', 3, 983, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3513, '330213', '奉化区', '330200', 3, 984, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3514, '330225', '象山县', '330200', 3, 985, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3515, '330226', '宁海县', '330200', 3, 986, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3516, '330281', '余姚市', '330200', 3, 987, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3517, '330282', '慈溪市', '330200', 3, 988, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3518, '330300', '温州市', '330000', 2, 989, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3519, '330302', '鹿城区', '330300', 3, 990, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3520, '330303', '龙湾区', '330300', 3, 991, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3521, '330304', '瓯海区', '330300', 3, 992, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3522, '330305', '洞头区', '330300', 3, 993, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3523, '330324', '永嘉县', '330300', 3, 994, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3524, '330326', '平阳县', '330300', 3, 995, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3525, '330327', '苍南县', '330300', 3, 996, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3526, '330328', '文成县', '330300', 3, 997, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3527, '330329', '泰顺县', '330300', 3, 998, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3528, '330381', '瑞安市', '330300', 3, 999, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3529, '330382', '乐清市', '330300', 3, 1000, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3530, '330383', '龙港市', '330300', 3, 1001, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3531, '330400', '嘉兴市', '330000', 2, 1002, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3532, '330402', '南湖区', '330400', 3, 1003, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3533, '330411', '秀洲区', '330400', 3, 1004, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3534, '330421', '嘉善县', '330400', 3, 1005, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3535, '330424', '海盐县', '330400', 3, 1006, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3536, '330481', '海宁市', '330400', 3, 1007, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3537, '330482', '平湖市', '330400', 3, 1008, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3538, '330483', '桐乡市', '330400', 3, 1009, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3539, '330500', '湖州市', '330000', 2, 1010, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3540, '330502', '吴兴区', '330500', 3, 1011, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3541, '330503', '南浔区', '330500', 3, 1012, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3542, '330521', '德清县', '330500', 3, 1013, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3543, '330522', '长兴县', '330500', 3, 1014, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3544, '330523', '安吉县', '330500', 3, 1015, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3545, '330600', '绍兴市', '330000', 2, 1016, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3546, '330602', '越城区', '330600', 3, 1017, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3547, '330603', '柯桥区', '330600', 3, 1018, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3548, '330604', '上虞区', '330600', 3, 1019, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3549, '330624', '新昌县', '330600', 3, 1020, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3550, '330681', '诸暨市', '330600', 3, 1021, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3551, '330683', '嵊州市', '330600', 3, 1022, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3552, '330700', '金华市', '330000', 2, 1023, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3553, '330702', '婺城区', '330700', 3, 1024, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3554, '330703', '金东区', '330700', 3, 1025, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3555, '330723', '武义县', '330700', 3, 1026, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3556, '330726', '浦江县', '330700', 3, 1027, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3557, '330727', '磐安县', '330700', 3, 1028, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3558, '330781', '兰溪市', '330700', 3, 1029, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3559, '330782', '义乌市', '330700', 3, 1030, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3560, '330783', '东阳市', '330700', 3, 1031, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3561, '330784', '永康市', '330700', 3, 1032, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3562, '330800', '衢州市', '330000', 2, 1033, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3563, '330802', '柯城区', '330800', 3, 1034, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3564, '330803', '衢江区', '330800', 3, 1035, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3565, '330822', '常山县', '330800', 3, 1036, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3566, '330824', '开化县', '330800', 3, 1037, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3567, '330825', '龙游县', '330800', 3, 1038, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3568, '330881', '江山市', '330800', 3, 1039, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3569, '330900', '舟山市', '330000', 2, 1040, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3570, '330902', '定海区', '330900', 3, 1041, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3571, '330903', '普陀区', '330900', 3, 1042, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3572, '330921', '岱山县', '330900', 3, 1043, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3573, '330922', '嵊泗县', '330900', 3, 1044, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3574, '331000', '台州市', '330000', 2, 1045, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3575, '331002', '椒江区', '331000', 3, 1046, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3576, '331003', '黄岩区', '331000', 3, 1047, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3577, '331004', '路桥区', '331000', 3, 1048, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3578, '331022', '三门县', '331000', 3, 1049, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3579, '331023', '天台县', '331000', 3, 1050, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3580, '331024', '仙居县', '331000', 3, 1051, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3581, '331081', '温岭市', '331000', 3, 1052, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3582, '331082', '临海市', '331000', 3, 1053, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3583, '331083', '玉环市', '331000', 3, 1054, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3584, '331100', '丽水市', '330000', 2, 1055, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3585, '331102', '莲都区', '331100', 3, 1056, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3586, '331121', '青田县', '331100', 3, 1057, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3587, '331122', '缙云县', '331100', 3, 1058, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3588, '331123', '遂昌县', '331100', 3, 1059, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3589, '331124', '松阳县', '331100', 3, 1060, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3590, '331125', '云和县', '331100', 3, 1061, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3591, '331126', '庆元县', '331100', 3, 1062, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3592, '331127', '景宁畲族自治县', '331100', 3, 1063, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3593, '331181', '龙泉市', '331100', 3, 1064, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3594, '340000', '安徽省', NULL, 1, 1065, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3595, '340100', '合肥市', '340000', 2, 1066, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3596, '340102', '瑶海区', '340100', 3, 1067, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3597, '340103', '庐阳区', '340100', 3, 1068, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3598, '340104', '蜀山区', '340100', 3, 1069, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3599, '340111', '包河区', '340100', 3, 1070, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3600, '340121', '长丰县', '340100', 3, 1071, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3601, '340122', '肥东县', '340100', 3, 1072, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3602, '340123', '肥西县', '340100', 3, 1073, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3603, '340124', '庐江县', '340100', 3, 1074, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3604, '340176', '合肥高新技术产业开发区', '340100', 3, 1075, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3605, '340177', '合肥经济技术开发区', '340100', 3, 1076, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3606, '340178', '合肥新站高新技术产业开发区', '340100', 3, 1077, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3607, '340181', '巢湖市', '340100', 3, 1078, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3608, '340200', '芜湖市', '340000', 2, 1079, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3609, '340202', '镜湖区', '340200', 3, 1080, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3610, '340207', '鸠江区', '340200', 3, 1081, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3611, '340209', '弋江区', '340200', 3, 1082, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3612, '340210', '湾沚区', '340200', 3, 1083, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3613, '340212', '繁昌区', '340200', 3, 1084, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3614, '340223', '南陵县', '340200', 3, 1085, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3615, '340271', '芜湖经济技术开发区', '340200', 3, 1086, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3616, '340272', '安徽芜湖三山经济开发区', '340200', 3, 1087, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3617, '340281', '无为市', '340200', 3, 1088, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3618, '340300', '蚌埠市', '340000', 2, 1089, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3619, '340302', '龙子湖区', '340300', 3, 1090, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3620, '340303', '蚌山区', '340300', 3, 1091, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3621, '340304', '禹会区', '340300', 3, 1092, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3622, '340311', '淮上区', '340300', 3, 1093, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3623, '340321', '怀远县', '340300', 3, 1094, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3624, '340322', '五河县', '340300', 3, 1095, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3625, '340323', '固镇县', '340300', 3, 1096, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3626, '340371', '蚌埠市高新技术开发区', '340300', 3, 1097, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3627, '340372', '蚌埠市经济开发区', '340300', 3, 1098, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3628, '340400', '淮南市', '340000', 2, 1099, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3629, '340402', '大通区', '340400', 3, 1100, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3630, '340403', '田家庵区', '340400', 3, 1101, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3631, '340404', '谢家集区', '340400', 3, 1102, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3632, '340405', '八公山区', '340400', 3, 1103, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3633, '340406', '潘集区', '340400', 3, 1104, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3634, '340421', '凤台县', '340400', 3, 1105, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3635, '340422', '寿县', '340400', 3, 1106, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3636, '340500', '马鞍山市', '340000', 2, 1107, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3637, '340503', '花山区', '340500', 3, 1108, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3638, '340504', '雨山区', '340500', 3, 1109, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3639, '340506', '博望区', '340500', 3, 1110, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3640, '340521', '当涂县', '340500', 3, 1111, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3641, '340522', '含山县', '340500', 3, 1112, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3642, '340523', '和县', '340500', 3, 1113, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3643, '340600', '淮北市', '340000', 2, 1114, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3644, '340602', '杜集区', '340600', 3, 1115, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3645, '340603', '相山区', '340600', 3, 1116, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3646, '340604', '烈山区', '340600', 3, 1117, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3647, '340621', '濉溪县', '340600', 3, 1118, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3648, '340700', '铜陵市', '340000', 2, 1119, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3649, '340705', '铜官区', '340700', 3, 1120, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3650, '340706', '义安区', '340700', 3, 1121, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3651, '340711', '郊区', '340700', 3, 1122, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3652, '340722', '枞阳县', '340700', 3, 1123, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3653, '340800', '安庆市', '340000', 2, 1124, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3654, '340802', '迎江区', '340800', 3, 1125, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3655, '340803', '大观区', '340800', 3, 1126, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3656, '340811', '宜秀区', '340800', 3, 1127, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3657, '340822', '怀宁县', '340800', 3, 1128, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3658, '340825', '太湖县', '340800', 3, 1129, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3659, '340826', '宿松县', '340800', 3, 1130, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3660, '340827', '望江县', '340800', 3, 1131, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3661, '340828', '岳西县', '340800', 3, 1132, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3662, '340871', '安徽安庆经济开发区', '340800', 3, 1133, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3663, '340881', '桐城市', '340800', 3, 1134, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3664, '340882', '潜山市', '340800', 3, 1135, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3665, '341000', '黄山市', '340000', 2, 1136, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3666, '341002', '屯溪区', '341000', 3, 1137, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3667, '341003', '黄山区', '341000', 3, 1138, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3668, '341004', '徽州区', '341000', 3, 1139, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3669, '341021', '歙县', '341000', 3, 1140, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3670, '341022', '休宁县', '341000', 3, 1141, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3671, '341023', '黟县', '341000', 3, 1142, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3672, '341024', '祁门县', '341000', 3, 1143, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3673, '341100', '滁州市', '340000', 2, 1144, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3674, '341102', '琅琊区', '341100', 3, 1145, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3675, '341103', '南谯区', '341100', 3, 1146, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3676, '341122', '来安县', '341100', 3, 1147, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3677, '341124', '全椒县', '341100', 3, 1148, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3678, '341125', '定远县', '341100', 3, 1149, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3679, '341126', '凤阳县', '341100', 3, 1150, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3680, '341171', '中新苏滁高新技术产业开发区', '341100', 3, 1151, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3681, '341172', '滁州经济技术开发区', '341100', 3, 1152, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3682, '341181', '天长市', '341100', 3, 1153, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3683, '341182', '明光市', '341100', 3, 1154, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3684, '341200', '阜阳市', '340000', 2, 1155, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3685, '341202', '颍州区', '341200', 3, 1156, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3686, '341203', '颍东区', '341200', 3, 1157, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3687, '341204', '颍泉区', '341200', 3, 1158, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3688, '341221', '临泉县', '341200', 3, 1159, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3689, '341222', '太和县', '341200', 3, 1160, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3690, '341225', '阜南县', '341200', 3, 1161, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3691, '341226', '颍上县', '341200', 3, 1162, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3692, '341271', '阜阳合肥现代产业园区', '341200', 3, 1163, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3693, '341272', '阜阳经济技术开发区', '341200', 3, 1164, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3694, '341282', '界首市', '341200', 3, 1165, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3695, '341300', '宿州市', '340000', 2, 1166, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3696, '341302', '埇桥区', '341300', 3, 1167, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3697, '341321', '砀山县', '341300', 3, 1168, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3698, '341322', '萧县', '341300', 3, 1169, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3699, '341323', '灵璧县', '341300', 3, 1170, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3700, '341324', '泗县', '341300', 3, 1171, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3701, '341371', '宿州马鞍山现代产业园区', '341300', 3, 1172, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3702, '341372', '宿州经济技术开发区', '341300', 3, 1173, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3703, '341500', '六安市', '340000', 2, 1174, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3704, '341502', '金安区', '341500', 3, 1175, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3705, '341503', '裕安区', '341500', 3, 1176, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3706, '341504', '叶集区', '341500', 3, 1177, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3707, '341522', '霍邱县', '341500', 3, 1178, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3708, '341523', '舒城县', '341500', 3, 1179, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3709, '341524', '金寨县', '341500', 3, 1180, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3710, '341525', '霍山县', '341500', 3, 1181, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3711, '341600', '亳州市', '340000', 2, 1182, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3712, '341602', '谯城区', '341600', 3, 1183, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3713, '341621', '涡阳县', '341600', 3, 1184, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3714, '341622', '蒙城县', '341600', 3, 1185, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3715, '341623', '利辛县', '341600', 3, 1186, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3716, '341700', '池州市', '340000', 2, 1187, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3717, '341702', '贵池区', '341700', 3, 1188, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3718, '341721', '东至县', '341700', 3, 1189, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3719, '341722', '石台县', '341700', 3, 1190, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3720, '341723', '青阳县', '341700', 3, 1191, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3721, '341800', '宣城市', '340000', 2, 1192, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3722, '341802', '宣州区', '341800', 3, 1193, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3723, '341821', '郎溪县', '341800', 3, 1194, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3724, '341823', '泾县', '341800', 3, 1195, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3725, '341824', '绩溪县', '341800', 3, 1196, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3726, '341825', '旌德县', '341800', 3, 1197, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3727, '341871', '宣城市经济开发区', '341800', 3, 1198, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3728, '341881', '宁国市', '341800', 3, 1199, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3729, '341882', '广德市', '341800', 3, 1200, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3730, '350000', '福建省', NULL, 1, 1201, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3731, '350100', '福州市', '350000', 2, 1202, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3732, '350102', '鼓楼区', '350100', 3, 1203, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3733, '350103', '台江区', '350100', 3, 1204, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3734, '350104', '仓山区', '350100', 3, 1205, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3735, '350105', '马尾区', '350100', 3, 1206, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3736, '350111', '晋安区', '350100', 3, 1207, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3737, '350112', '长乐区', '350100', 3, 1208, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3738, '350121', '闽侯县', '350100', 3, 1209, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3739, '350122', '连江县', '350100', 3, 1210, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3740, '350123', '罗源县', '350100', 3, 1211, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3741, '350124', '闽清县', '350100', 3, 1212, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3742, '350125', '永泰县', '350100', 3, 1213, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3743, '350128', '平潭县', '350100', 3, 1214, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3744, '350181', '福清市', '350100', 3, 1215, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3745, '350200', '厦门市', '350000', 2, 1216, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3746, '350203', '思明区', '350200', 3, 1217, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3747, '350205', '海沧区', '350200', 3, 1218, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3748, '350206', '湖里区', '350200', 3, 1219, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3749, '350211', '集美区', '350200', 3, 1220, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3750, '350212', '同安区', '350200', 3, 1221, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3751, '350213', '翔安区', '350200', 3, 1222, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3752, '350300', '莆田市', '350000', 2, 1223, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3753, '350302', '城厢区', '350300', 3, 1224, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3754, '350303', '涵江区', '350300', 3, 1225, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3755, '350304', '荔城区', '350300', 3, 1226, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3756, '350305', '秀屿区', '350300', 3, 1227, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3757, '350322', '仙游县', '350300', 3, 1228, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3758, '350400', '三明市', '350000', 2, 1229, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3759, '350404', '三元区', '350400', 3, 1230, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3760, '350405', '沙县区', '350400', 3, 1231, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3761, '350421', '明溪县', '350400', 3, 1232, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3762, '350423', '清流县', '350400', 3, 1233, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3763, '350424', '宁化县', '350400', 3, 1234, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3764, '350425', '大田县', '350400', 3, 1235, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3765, '350426', '尤溪县', '350400', 3, 1236, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3766, '350428', '将乐县', '350400', 3, 1237, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3767, '350429', '泰宁县', '350400', 3, 1238, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3768, '350430', '建宁县', '350400', 3, 1239, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3769, '350481', '永安市', '350400', 3, 1240, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3770, '350500', '泉州市', '350000', 2, 1241, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3771, '350502', '鲤城区', '350500', 3, 1242, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3772, '350503', '丰泽区', '350500', 3, 1243, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3773, '350504', '洛江区', '350500', 3, 1244, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3774, '350505', '泉港区', '350500', 3, 1245, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3775, '350521', '惠安县', '350500', 3, 1246, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3776, '350524', '安溪县', '350500', 3, 1247, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3777, '350525', '永春县', '350500', 3, 1248, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3778, '350526', '德化县', '350500', 3, 1249, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3779, '350527', '金门县', '350500', 3, 1250, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3780, '350581', '石狮市', '350500', 3, 1251, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3781, '350582', '晋江市', '350500', 3, 1252, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3782, '350583', '南安市', '350500', 3, 1253, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3783, '350600', '漳州市', '350000', 2, 1254, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3784, '350602', '芗城区', '350600', 3, 1255, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3785, '350603', '龙文区', '350600', 3, 1256, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3786, '350604', '龙海区', '350600', 3, 1257, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3787, '350605', '长泰区', '350600', 3, 1258, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3788, '350622', '云霄县', '350600', 3, 1259, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3789, '350623', '漳浦县', '350600', 3, 1260, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3790, '350624', '诏安县', '350600', 3, 1261, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3791, '350626', '东山县', '350600', 3, 1262, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3792, '350627', '南靖县', '350600', 3, 1263, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3793, '350628', '平和县', '350600', 3, 1264, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3794, '350629', '华安县', '350600', 3, 1265, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3795, '350700', '南平市', '350000', 2, 1266, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3796, '350702', '延平区', '350700', 3, 1267, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3797, '350703', '建阳区', '350700', 3, 1268, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3798, '350721', '顺昌县', '350700', 3, 1269, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3799, '350722', '浦城县', '350700', 3, 1270, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3800, '350723', '光泽县', '350700', 3, 1271, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3801, '350724', '松溪县', '350700', 3, 1272, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3802, '350725', '政和县', '350700', 3, 1273, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3803, '350781', '邵武市', '350700', 3, 1274, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3804, '350782', '武夷山市', '350700', 3, 1275, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3805, '350783', '建瓯市', '350700', 3, 1276, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3806, '350800', '龙岩市', '350000', 2, 1277, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3807, '350802', '新罗区', '350800', 3, 1278, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3808, '350803', '永定区', '350800', 3, 1279, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3809, '350821', '长汀县', '350800', 3, 1280, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3810, '350823', '上杭县', '350800', 3, 1281, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3811, '350824', '武平县', '350800', 3, 1282, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3812, '350825', '连城县', '350800', 3, 1283, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3813, '350881', '漳平市', '350800', 3, 1284, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3814, '350900', '宁德市', '350000', 2, 1285, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3815, '350902', '蕉城区', '350900', 3, 1286, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3816, '350921', '霞浦县', '350900', 3, 1287, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3817, '350922', '古田县', '350900', 3, 1288, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3818, '350923', '屏南县', '350900', 3, 1289, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3819, '350924', '寿宁县', '350900', 3, 1290, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3820, '350925', '周宁县', '350900', 3, 1291, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3821, '350926', '柘荣县', '350900', 3, 1292, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3822, '350981', '福安市', '350900', 3, 1293, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3823, '350982', '福鼎市', '350900', 3, 1294, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3824, '360000', '江西省', NULL, 1, 1295, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3825, '360100', '南昌市', '360000', 2, 1296, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3826, '360102', '东湖区', '360100', 3, 1297, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3827, '360103', '西湖区', '360100', 3, 1298, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3828, '360104', '青云谱区', '360100', 3, 1299, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3829, '360111', '青山湖区', '360100', 3, 1300, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3830, '360112', '新建区', '360100', 3, 1301, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3831, '360113', '红谷滩区', '360100', 3, 1302, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3832, '360121', '南昌县', '360100', 3, 1303, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3833, '360123', '安义县', '360100', 3, 1304, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3834, '360124', '进贤县', '360100', 3, 1305, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3835, '360200', '景德镇市', '360000', 2, 1306, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3836, '360202', '昌江区', '360200', 3, 1307, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3837, '360203', '珠山区', '360200', 3, 1308, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3838, '360222', '浮梁县', '360200', 3, 1309, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3839, '360281', '乐平市', '360200', 3, 1310, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3840, '360300', '萍乡市', '360000', 2, 1311, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3841, '360302', '安源区', '360300', 3, 1312, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3842, '360313', '湘东区', '360300', 3, 1313, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3843, '360321', '莲花县', '360300', 3, 1314, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3844, '360322', '上栗县', '360300', 3, 1315, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3845, '360323', '芦溪县', '360300', 3, 1316, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3846, '360400', '九江市', '360000', 2, 1317, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3847, '360402', '濂溪区', '360400', 3, 1318, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3848, '360403', '浔阳区', '360400', 3, 1319, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3849, '360404', '柴桑区', '360400', 3, 1320, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3850, '360423', '武宁县', '360400', 3, 1321, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3851, '360424', '修水县', '360400', 3, 1322, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3852, '360425', '永修县', '360400', 3, 1323, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3853, '360426', '德安县', '360400', 3, 1324, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3854, '360428', '都昌县', '360400', 3, 1325, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3855, '360429', '湖口县', '360400', 3, 1326, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3856, '360430', '彭泽县', '360400', 3, 1327, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3857, '360481', '瑞昌市', '360400', 3, 1328, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3858, '360482', '共青城市', '360400', 3, 1329, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3859, '360483', '庐山市', '360400', 3, 1330, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3860, '360500', '新余市', '360000', 2, 1331, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3861, '360502', '渝水区', '360500', 3, 1332, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3862, '360521', '分宜县', '360500', 3, 1333, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3863, '360600', '鹰潭市', '360000', 2, 1334, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3864, '360602', '月湖区', '360600', 3, 1335, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3865, '360603', '余江区', '360600', 3, 1336, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3866, '360681', '贵溪市', '360600', 3, 1337, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3867, '360700', '赣州市', '360000', 2, 1338, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3868, '360702', '章贡区', '360700', 3, 1339, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3869, '360703', '南康区', '360700', 3, 1340, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3870, '360704', '赣县区', '360700', 3, 1341, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3871, '360722', '信丰县', '360700', 3, 1342, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3872, '360723', '大余县', '360700', 3, 1343, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3873, '360724', '上犹县', '360700', 3, 1344, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3874, '360725', '崇义县', '360700', 3, 1345, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3875, '360726', '安远县', '360700', 3, 1346, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3876, '360728', '定南县', '360700', 3, 1347, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3877, '360729', '全南县', '360700', 3, 1348, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3878, '360730', '宁都县', '360700', 3, 1349, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3879, '360731', '于都县', '360700', 3, 1350, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3880, '360732', '兴国县', '360700', 3, 1351, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3881, '360733', '会昌县', '360700', 3, 1352, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3882, '360734', '寻乌县', '360700', 3, 1353, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3883, '360735', '石城县', '360700', 3, 1354, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3884, '360781', '瑞金市', '360700', 3, 1355, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3885, '360783', '龙南市', '360700', 3, 1356, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3886, '360800', '吉安市', '360000', 2, 1357, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3887, '360802', '吉州区', '360800', 3, 1358, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3888, '360803', '青原区', '360800', 3, 1359, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3889, '360821', '吉安县', '360800', 3, 1360, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3890, '360822', '吉水县', '360800', 3, 1361, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3891, '360823', '峡江县', '360800', 3, 1362, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3892, '360824', '新干县', '360800', 3, 1363, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3893, '360825', '永丰县', '360800', 3, 1364, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3894, '360826', '泰和县', '360800', 3, 1365, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3895, '360827', '遂川县', '360800', 3, 1366, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3896, '360828', '万安县', '360800', 3, 1367, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3897, '360829', '安福县', '360800', 3, 1368, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3898, '360830', '永新县', '360800', 3, 1369, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3899, '360881', '井冈山市', '360800', 3, 1370, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3900, '360900', '宜春市', '360000', 2, 1371, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3901, '360902', '袁州区', '360900', 3, 1372, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3902, '360921', '奉新县', '360900', 3, 1373, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3903, '360922', '万载县', '360900', 3, 1374, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3904, '360923', '上高县', '360900', 3, 1375, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3905, '360924', '宜丰县', '360900', 3, 1376, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3906, '360925', '靖安县', '360900', 3, 1377, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3907, '360926', '铜鼓县', '360900', 3, 1378, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3908, '360981', '丰城市', '360900', 3, 1379, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3909, '360982', '樟树市', '360900', 3, 1380, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3910, '360983', '高安市', '360900', 3, 1381, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3911, '361000', '抚州市', '360000', 2, 1382, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3912, '361002', '临川区', '361000', 3, 1383, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3913, '361003', '东乡区', '361000', 3, 1384, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3914, '361021', '南城县', '361000', 3, 1385, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3915, '361022', '黎川县', '361000', 3, 1386, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3916, '361023', '南丰县', '361000', 3, 1387, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3917, '361024', '崇仁县', '361000', 3, 1388, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3918, '361025', '乐安县', '361000', 3, 1389, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3919, '361026', '宜黄县', '361000', 3, 1390, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3920, '361027', '金溪县', '361000', 3, 1391, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3921, '361028', '资溪县', '361000', 3, 1392, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3922, '361030', '广昌县', '361000', 3, 1393, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3923, '361100', '上饶市', '360000', 2, 1394, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3924, '361102', '信州区', '361100', 3, 1395, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3925, '361103', '广丰区', '361100', 3, 1396, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3926, '361104', '广信区', '361100', 3, 1397, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3927, '361123', '玉山县', '361100', 3, 1398, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3928, '361124', '铅山县', '361100', 3, 1399, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3929, '361125', '横峰县', '361100', 3, 1400, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3930, '361126', '弋阳县', '361100', 3, 1401, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3931, '361127', '余干县', '361100', 3, 1402, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3932, '361128', '鄱阳县', '361100', 3, 1403, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3933, '361129', '万年县', '361100', 3, 1404, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3934, '361130', '婺源县', '361100', 3, 1405, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3935, '361181', '德兴市', '361100', 3, 1406, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3936, '370000', '山东省', NULL, 1, 1407, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3937, '370100', '济南市', '370000', 2, 1408, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3938, '370102', '历下区', '370100', 3, 1409, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3939, '370103', '市中区', '370100', 3, 1410, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3940, '370104', '槐荫区', '370100', 3, 1411, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3941, '370105', '天桥区', '370100', 3, 1412, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3942, '370112', '历城区', '370100', 3, 1413, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3943, '370113', '长清区', '370100', 3, 1414, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3944, '370114', '章丘区', '370100', 3, 1415, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3945, '370115', '济阳区', '370100', 3, 1416, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3946, '370116', '莱芜区', '370100', 3, 1417, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3947, '370117', '钢城区', '370100', 3, 1418, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3948, '370124', '平阴县', '370100', 3, 1419, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3949, '370126', '商河县', '370100', 3, 1420, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3950, '370176', '济南高新技术产业开发区', '370100', 3, 1421, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3951, '370200', '青岛市', '370000', 2, 1422, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3952, '370202', '市南区', '370200', 3, 1423, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3953, '370203', '市北区', '370200', 3, 1424, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3954, '370211', '黄岛区', '370200', 3, 1425, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3955, '370212', '崂山区', '370200', 3, 1426, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3956, '370213', '李沧区', '370200', 3, 1427, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3957, '370214', '城阳区', '370200', 3, 1428, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3958, '370215', '即墨区', '370200', 3, 1429, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3959, '370281', '胶州市', '370200', 3, 1430, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3960, '370283', '平度市', '370200', 3, 1431, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3961, '370285', '莱西市', '370200', 3, 1432, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3962, '370300', '淄博市', '370000', 2, 1433, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3963, '370302', '淄川区', '370300', 3, 1434, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3964, '370303', '张店区', '370300', 3, 1435, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3965, '370304', '博山区', '370300', 3, 1436, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3966, '370305', '临淄区', '370300', 3, 1437, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3967, '370306', '周村区', '370300', 3, 1438, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3968, '370321', '桓台县', '370300', 3, 1439, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3969, '370322', '高青县', '370300', 3, 1440, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3970, '370323', '沂源县', '370300', 3, 1441, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3971, '370400', '枣庄市', '370000', 2, 1442, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3972, '370402', '市中区', '370400', 3, 1443, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3973, '370403', '薛城区', '370400', 3, 1444, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3974, '370404', '峄城区', '370400', 3, 1445, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3975, '370405', '台儿庄区', '370400', 3, 1446, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3976, '370406', '山亭区', '370400', 3, 1447, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3977, '370481', '滕州市', '370400', 3, 1448, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3978, '370500', '东营市', '370000', 2, 1449, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3979, '370502', '东营区', '370500', 3, 1450, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3980, '370503', '河口区', '370500', 3, 1451, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3981, '370505', '垦利区', '370500', 3, 1452, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3982, '370522', '利津县', '370500', 3, 1453, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3983, '370523', '广饶县', '370500', 3, 1454, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3984, '370571', '东营经济技术开发区', '370500', 3, 1455, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3985, '370572', '东营港经济开发区', '370500', 3, 1456, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3986, '370600', '烟台市', '370000', 2, 1457, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3987, '370602', '芝罘区', '370600', 3, 1458, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3988, '370611', '福山区', '370600', 3, 1459, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3989, '370612', '牟平区', '370600', 3, 1460, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3990, '370613', '莱山区', '370600', 3, 1461, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3991, '370614', '蓬莱区', '370600', 3, 1462, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3992, '370671', '烟台高新技术产业开发区', '370600', 3, 1463, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3993, '370676', '烟台经济技术开发区', '370600', 3, 1464, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3994, '370681', '龙口市', '370600', 3, 1465, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3995, '370682', '莱阳市', '370600', 3, 1466, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3996, '370683', '莱州市', '370600', 3, 1467, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3997, '370685', '招远市', '370600', 3, 1468, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3998, '370686', '栖霞市', '370600', 3, 1469, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (3999, '370687', '海阳市', '370600', 3, 1470, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4000, '370700', '潍坊市', '370000', 2, 1471, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4001, '370702', '潍城区', '370700', 3, 1472, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4002, '370703', '寒亭区', '370700', 3, 1473, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4003, '370704', '坊子区', '370700', 3, 1474, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4004, '370705', '奎文区', '370700', 3, 1475, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4005, '370724', '临朐县', '370700', 3, 1476, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4006, '370725', '昌乐县', '370700', 3, 1477, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4007, '370772', '潍坊滨海经济技术开发区', '370700', 3, 1478, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4008, '370781', '青州市', '370700', 3, 1479, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4009, '370782', '诸城市', '370700', 3, 1480, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4010, '370783', '寿光市', '370700', 3, 1481, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4011, '370784', '安丘市', '370700', 3, 1482, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4012, '370785', '高密市', '370700', 3, 1483, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4013, '370786', '昌邑市', '370700', 3, 1484, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4014, '370800', '济宁市', '370000', 2, 1485, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4015, '370811', '任城区', '370800', 3, 1486, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4016, '370812', '兖州区', '370800', 3, 1487, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4017, '370826', '微山县', '370800', 3, 1488, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4018, '370827', '鱼台县', '370800', 3, 1489, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4019, '370828', '金乡县', '370800', 3, 1490, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4020, '370829', '嘉祥县', '370800', 3, 1491, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4021, '370830', '汶上县', '370800', 3, 1492, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4022, '370831', '泗水县', '370800', 3, 1493, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4023, '370832', '梁山县', '370800', 3, 1494, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4024, '370871', '济宁高新技术产业开发区', '370800', 3, 1495, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4025, '370881', '曲阜市', '370800', 3, 1496, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4026, '370883', '邹城市', '370800', 3, 1497, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4027, '370900', '泰安市', '370000', 2, 1498, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4028, '370902', '泰山区', '370900', 3, 1499, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4029, '370911', '岱岳区', '370900', 3, 1500, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4030, '370921', '宁阳县', '370900', 3, 1501, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4031, '370923', '东平县', '370900', 3, 1502, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4032, '370982', '新泰市', '370900', 3, 1503, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4033, '370983', '肥城市', '370900', 3, 1504, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4034, '371000', '威海市', '370000', 2, 1505, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4035, '371002', '环翠区', '371000', 3, 1506, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4036, '371003', '文登区', '371000', 3, 1507, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4037, '371071', '威海火炬高技术产业开发区', '371000', 3, 1508, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4038, '371072', '威海经济技术开发区', '371000', 3, 1509, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4039, '371073', '威海临港经济技术开发区', '371000', 3, 1510, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4040, '371082', '荣成市', '371000', 3, 1511, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4041, '371083', '乳山市', '371000', 3, 1512, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4042, '371100', '日照市', '370000', 2, 1513, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4043, '371102', '东港区', '371100', 3, 1514, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4044, '371103', '岚山区', '371100', 3, 1515, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4045, '371121', '五莲县', '371100', 3, 1516, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4046, '371122', '莒县', '371100', 3, 1517, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4047, '371171', '日照经济技术开发区', '371100', 3, 1518, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4048, '371300', '临沂市', '370000', 2, 1519, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4049, '371302', '兰山区', '371300', 3, 1520, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4050, '371311', '罗庄区', '371300', 3, 1521, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4051, '371312', '河东区', '371300', 3, 1522, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4052, '371321', '沂南县', '371300', 3, 1523, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4053, '371322', '郯城县', '371300', 3, 1524, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4054, '371323', '沂水县', '371300', 3, 1525, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4055, '371324', '兰陵县', '371300', 3, 1526, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4056, '371325', '费县', '371300', 3, 1527, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4057, '371326', '平邑县', '371300', 3, 1528, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4058, '371327', '莒南县', '371300', 3, 1529, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4059, '371328', '蒙阴县', '371300', 3, 1530, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4060, '371329', '临沭县', '371300', 3, 1531, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4061, '371371', '临沂高新技术产业开发区', '371300', 3, 1532, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4062, '371400', '德州市', '370000', 2, 1533, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4063, '371402', '德城区', '371400', 3, 1534, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4064, '371403', '陵城区', '371400', 3, 1535, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4065, '371422', '宁津县', '371400', 3, 1536, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4066, '371423', '庆云县', '371400', 3, 1537, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4067, '371424', '临邑县', '371400', 3, 1538, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4068, '371425', '齐河县', '371400', 3, 1539, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4069, '371426', '平原县', '371400', 3, 1540, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4070, '371427', '夏津县', '371400', 3, 1541, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4071, '371428', '武城县', '371400', 3, 1542, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4072, '371471', '德州天衢新区', '371400', 3, 1543, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4073, '371481', '乐陵市', '371400', 3, 1544, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4074, '371482', '禹城市', '371400', 3, 1545, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4075, '371500', '聊城市', '370000', 2, 1546, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4076, '371502', '东昌府区', '371500', 3, 1547, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4077, '371503', '茌平区', '371500', 3, 1548, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4078, '371521', '阳谷县', '371500', 3, 1549, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4079, '371522', '莘县', '371500', 3, 1550, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4080, '371524', '东阿县', '371500', 3, 1551, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4081, '371525', '冠县', '371500', 3, 1552, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4082, '371526', '高唐县', '371500', 3, 1553, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4083, '371581', '临清市', '371500', 3, 1554, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4084, '371600', '滨州市', '370000', 2, 1555, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4085, '371602', '滨城区', '371600', 3, 1556, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4086, '371603', '沾化区', '371600', 3, 1557, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4087, '371621', '惠民县', '371600', 3, 1558, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4088, '371622', '阳信县', '371600', 3, 1559, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4089, '371623', '无棣县', '371600', 3, 1560, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4090, '371625', '博兴县', '371600', 3, 1561, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4091, '371681', '邹平市', '371600', 3, 1562, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4092, '371700', '菏泽市', '370000', 2, 1563, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4093, '371702', '牡丹区', '371700', 3, 1564, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4094, '371703', '定陶区', '371700', 3, 1565, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4095, '371721', '曹县', '371700', 3, 1566, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4096, '371722', '单县', '371700', 3, 1567, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4097, '371723', '成武县', '371700', 3, 1568, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4098, '371724', '巨野县', '371700', 3, 1569, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4099, '371725', '郓城县', '371700', 3, 1570, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4100, '371726', '鄄城县', '371700', 3, 1571, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4101, '371728', '东明县', '371700', 3, 1572, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4102, '371771', '菏泽经济技术开发区', '371700', 3, 1573, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4103, '371772', '菏泽高新技术开发区', '371700', 3, 1574, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4104, '410000', '河南省', NULL, 1, 1575, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4105, '410100', '郑州市', '410000', 2, 1576, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4106, '410102', '中原区', '410100', 3, 1577, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4107, '410103', '二七区', '410100', 3, 1578, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4108, '410104', '管城回族区', '410100', 3, 1579, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4109, '410105', '金水区', '410100', 3, 1580, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4110, '410106', '上街区', '410100', 3, 1581, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4111, '410108', '惠济区', '410100', 3, 1582, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4112, '410122', '中牟县', '410100', 3, 1583, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4113, '410171', '郑州经济技术开发区', '410100', 3, 1584, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4114, '410172', '郑州高新技术产业开发区', '410100', 3, 1585, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4115, '410173', '郑州航空港经济综合实验区', '410100', 3, 1586, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4116, '410181', '巩义市', '410100', 3, 1587, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4117, '410182', '荥阳市', '410100', 3, 1588, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4118, '410183', '新密市', '410100', 3, 1589, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4119, '410184', '新郑市', '410100', 3, 1590, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4120, '410185', '登封市', '410100', 3, 1591, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4121, '410200', '开封市', '410000', 2, 1592, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4122, '410202', '龙亭区', '410200', 3, 1593, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4123, '410203', '顺河回族区', '410200', 3, 1594, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4124, '410204', '鼓楼区', '410200', 3, 1595, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4125, '410205', '禹王台区', '410200', 3, 1596, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4126, '410212', '祥符区', '410200', 3, 1597, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4127, '410221', '杞县', '410200', 3, 1598, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4128, '410222', '通许县', '410200', 3, 1599, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4129, '410223', '尉氏县', '410200', 3, 1600, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4130, '410225', '兰考县', '410200', 3, 1601, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4131, '410300', '洛阳市', '410000', 2, 1602, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4132, '410302', '老城区', '410300', 3, 1603, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4133, '410303', '西工区', '410300', 3, 1604, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4134, '410304', '瀍河回族区', '410300', 3, 1605, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4135, '410305', '涧西区', '410300', 3, 1606, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4136, '410307', '偃师区', '410300', 3, 1607, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4137, '410308', '孟津区', '410300', 3, 1608, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4138, '410311', '洛龙区', '410300', 3, 1609, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4139, '410323', '新安县', '410300', 3, 1610, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4140, '410324', '栾川县', '410300', 3, 1611, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4141, '410325', '嵩县', '410300', 3, 1612, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4142, '410326', '汝阳县', '410300', 3, 1613, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4143, '410327', '宜阳县', '410300', 3, 1614, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4144, '410328', '洛宁县', '410300', 3, 1615, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4145, '410329', '伊川县', '410300', 3, 1616, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4146, '410371', '洛阳高新技术产业开发区', '410300', 3, 1617, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4147, '410400', '平顶山市', '410000', 2, 1618, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4148, '410402', '新华区', '410400', 3, 1619, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4149, '410403', '卫东区', '410400', 3, 1620, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4150, '410404', '石龙区', '410400', 3, 1621, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4151, '410411', '湛河区', '410400', 3, 1622, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4152, '410421', '宝丰县', '410400', 3, 1623, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4153, '410422', '叶县', '410400', 3, 1624, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4154, '410423', '鲁山县', '410400', 3, 1625, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4155, '410425', '郏县', '410400', 3, 1626, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4156, '410471', '平顶山高新技术产业开发区', '410400', 3, 1627, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4157, '410472', '平顶山市城乡一体化示范区', '410400', 3, 1628, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4158, '410481', '舞钢市', '410400', 3, 1629, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4159, '410482', '汝州市', '410400', 3, 1630, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4160, '410500', '安阳市', '410000', 2, 1631, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4161, '410502', '文峰区', '410500', 3, 1632, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4162, '410503', '北关区', '410500', 3, 1633, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4163, '410505', '殷都区', '410500', 3, 1634, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4164, '410506', '龙安区', '410500', 3, 1635, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4165, '410522', '安阳县', '410500', 3, 1636, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4166, '410523', '汤阴县', '410500', 3, 1637, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4167, '410526', '滑县', '410500', 3, 1638, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4168, '410527', '内黄县', '410500', 3, 1639, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4169, '410571', '安阳高新技术产业开发区', '410500', 3, 1640, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4170, '410581', '林州市', '410500', 3, 1641, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4171, '410600', '鹤壁市', '410000', 2, 1642, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4172, '410602', '鹤山区', '410600', 3, 1643, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4173, '410603', '山城区', '410600', 3, 1644, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4174, '410611', '淇滨区', '410600', 3, 1645, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4175, '410621', '浚县', '410600', 3, 1646, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4176, '410622', '淇县', '410600', 3, 1647, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4177, '410671', '鹤壁经济技术开发区', '410600', 3, 1648, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4178, '410700', '新乡市', '410000', 2, 1649, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4179, '410702', '红旗区', '410700', 3, 1650, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4180, '410703', '卫滨区', '410700', 3, 1651, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4181, '410704', '凤泉区', '410700', 3, 1652, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4182, '410711', '牧野区', '410700', 3, 1653, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4183, '410721', '新乡县', '410700', 3, 1654, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4184, '410724', '获嘉县', '410700', 3, 1655, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4185, '410725', '原阳县', '410700', 3, 1656, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4186, '410726', '延津县', '410700', 3, 1657, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4187, '410727', '封丘县', '410700', 3, 1658, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4188, '410771', '新乡高新技术产业开发区', '410700', 3, 1659, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4189, '410772', '新乡经济技术开发区', '410700', 3, 1660, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4190, '410773', '新乡市平原城乡一体化示范区', '410700', 3, 1661, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4191, '410781', '卫辉市', '410700', 3, 1662, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4192, '410782', '辉县市', '410700', 3, 1663, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4193, '410783', '长垣市', '410700', 3, 1664, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4194, '410800', '焦作市', '410000', 2, 1665, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4195, '410802', '解放区', '410800', 3, 1666, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4196, '410803', '中站区', '410800', 3, 1667, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4197, '410804', '马村区', '410800', 3, 1668, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4198, '410811', '山阳区', '410800', 3, 1669, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4199, '410821', '修武县', '410800', 3, 1670, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4200, '410822', '博爱县', '410800', 3, 1671, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4201, '410823', '武陟县', '410800', 3, 1672, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4202, '410825', '温县', '410800', 3, 1673, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4203, '410871', '焦作城乡一体化示范区', '410800', 3, 1674, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4204, '410882', '沁阳市', '410800', 3, 1675, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4205, '410883', '孟州市', '410800', 3, 1676, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4206, '410900', '濮阳市', '410000', 2, 1677, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4207, '410902', '华龙区', '410900', 3, 1678, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4208, '410922', '清丰县', '410900', 3, 1679, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4209, '410923', '南乐县', '410900', 3, 1680, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4210, '410926', '范县', '410900', 3, 1681, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4211, '410927', '台前县', '410900', 3, 1682, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4212, '410928', '濮阳县', '410900', 3, 1683, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4213, '410971', '河南濮阳工业园区', '410900', 3, 1684, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4214, '410972', '濮阳经济技术开发区', '410900', 3, 1685, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4215, '411000', '许昌市', '410000', 2, 1686, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4216, '411002', '魏都区', '411000', 3, 1687, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4217, '411003', '建安区', '411000', 3, 1688, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4218, '411024', '鄢陵县', '411000', 3, 1689, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4219, '411025', '襄城县', '411000', 3, 1690, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4220, '411071', '许昌经济技术开发区', '411000', 3, 1691, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4221, '411081', '禹州市', '411000', 3, 1692, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4222, '411082', '长葛市', '411000', 3, 1693, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4223, '411100', '漯河市', '410000', 2, 1694, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4224, '411102', '源汇区', '411100', 3, 1695, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4225, '411103', '郾城区', '411100', 3, 1696, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4226, '411104', '召陵区', '411100', 3, 1697, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4227, '411121', '舞阳县', '411100', 3, 1698, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4228, '411122', '临颍县', '411100', 3, 1699, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4229, '411171', '漯河经济技术开发区', '411100', 3, 1700, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4230, '411200', '三门峡市', '410000', 2, 1701, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4231, '411202', '湖滨区', '411200', 3, 1702, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4232, '411203', '陕州区', '411200', 3, 1703, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4233, '411221', '渑池县', '411200', 3, 1704, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4234, '411224', '卢氏县', '411200', 3, 1705, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4235, '411271', '河南三门峡经济开发区', '411200', 3, 1706, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4236, '411281', '义马市', '411200', 3, 1707, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4237, '411282', '灵宝市', '411200', 3, 1708, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4238, '411300', '南阳市', '410000', 2, 1709, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4239, '411302', '宛城区', '411300', 3, 1710, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4240, '411303', '卧龙区', '411300', 3, 1711, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4241, '411321', '南召县', '411300', 3, 1712, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4242, '411322', '方城县', '411300', 3, 1713, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4243, '411323', '西峡县', '411300', 3, 1714, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4244, '411324', '镇平县', '411300', 3, 1715, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4245, '411325', '内乡县', '411300', 3, 1716, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4246, '411326', '淅川县', '411300', 3, 1717, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4247, '411327', '社旗县', '411300', 3, 1718, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4248, '411328', '唐河县', '411300', 3, 1719, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4249, '411329', '新野县', '411300', 3, 1720, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4250, '411330', '桐柏县', '411300', 3, 1721, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4251, '411371', '南阳高新技术产业开发区', '411300', 3, 1722, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4252, '411372', '南阳市城乡一体化示范区', '411300', 3, 1723, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4253, '411381', '邓州市', '411300', 3, 1724, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4254, '411400', '商丘市', '410000', 2, 1725, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4255, '411402', '梁园区', '411400', 3, 1726, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4256, '411403', '睢阳区', '411400', 3, 1727, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4257, '411421', '民权县', '411400', 3, 1728, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4258, '411422', '睢县', '411400', 3, 1729, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4259, '411423', '宁陵县', '411400', 3, 1730, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4260, '411424', '柘城县', '411400', 3, 1731, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4261, '411425', '虞城县', '411400', 3, 1732, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4262, '411426', '夏邑县', '411400', 3, 1733, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4263, '411471', '豫东综合物流产业聚集区', '411400', 3, 1734, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4264, '411472', '河南商丘经济开发区', '411400', 3, 1735, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4265, '411481', '永城市', '411400', 3, 1736, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4266, '411500', '信阳市', '410000', 2, 1737, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4267, '411502', '浉河区', '411500', 3, 1738, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4268, '411503', '平桥区', '411500', 3, 1739, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4269, '411521', '罗山县', '411500', 3, 1740, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4270, '411522', '光山县', '411500', 3, 1741, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4271, '411523', '新县', '411500', 3, 1742, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4272, '411524', '商城县', '411500', 3, 1743, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4273, '411525', '固始县', '411500', 3, 1744, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4274, '411526', '潢川县', '411500', 3, 1745, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4275, '411527', '淮滨县', '411500', 3, 1746, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4276, '411528', '息县', '411500', 3, 1747, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4277, '411571', '信阳高新技术产业开发区', '411500', 3, 1748, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4278, '411600', '周口市', '410000', 2, 1749, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4279, '411602', '川汇区', '411600', 3, 1750, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4280, '411603', '淮阳区', '411600', 3, 1751, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4281, '411621', '扶沟县', '411600', 3, 1752, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4282, '411622', '西华县', '411600', 3, 1753, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4283, '411623', '商水县', '411600', 3, 1754, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4284, '411624', '沈丘县', '411600', 3, 1755, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4285, '411625', '郸城县', '411600', 3, 1756, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4286, '411627', '太康县', '411600', 3, 1757, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4287, '411628', '鹿邑县', '411600', 3, 1758, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4288, '411671', '周口临港开发区', '411600', 3, 1759, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4289, '411681', '项城市', '411600', 3, 1760, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4290, '411700', '驻马店市', '410000', 2, 1761, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4291, '411702', '驿城区', '411700', 3, 1762, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4292, '411721', '西平县', '411700', 3, 1763, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4293, '411722', '上蔡县', '411700', 3, 1764, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4294, '411723', '平舆县', '411700', 3, 1765, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4295, '411724', '正阳县', '411700', 3, 1766, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4296, '411725', '确山县', '411700', 3, 1767, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4297, '411726', '泌阳县', '411700', 3, 1768, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4298, '411727', '汝南县', '411700', 3, 1769, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4299, '411728', '遂平县', '411700', 3, 1770, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4300, '411729', '新蔡县', '411700', 3, 1771, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4301, '411771', '河南驻马店经济开发区', '411700', 3, 1772, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4302, '419000', '省直辖县级行政区划', '410000', 2, 1773, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4303, '419001', '济源市', '419000', 3, 1774, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4304, '420000', '湖北省', NULL, 1, 1775, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4305, '420100', '武汉市', '420000', 2, 1776, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4306, '420102', '江岸区', '420100', 3, 1777, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4307, '420103', '江汉区', '420100', 3, 1778, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4308, '420104', '硚口区', '420100', 3, 1779, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4309, '420105', '汉阳区', '420100', 3, 1780, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4310, '420106', '武昌区', '420100', 3, 1781, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4311, '420107', '青山区', '420100', 3, 1782, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4312, '420111', '洪山区', '420100', 3, 1783, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4313, '420112', '东西湖区', '420100', 3, 1784, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4314, '420113', '汉南区', '420100', 3, 1785, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4315, '420114', '蔡甸区', '420100', 3, 1786, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4316, '420115', '江夏区', '420100', 3, 1787, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4317, '420116', '黄陂区', '420100', 3, 1788, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4318, '420117', '新洲区', '420100', 3, 1789, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4319, '420200', '黄石市', '420000', 2, 1790, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4320, '420202', '黄石港区', '420200', 3, 1791, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4321, '420203', '西塞山区', '420200', 3, 1792, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4322, '420204', '下陆区', '420200', 3, 1793, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4323, '420205', '铁山区', '420200', 3, 1794, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4324, '420222', '阳新县', '420200', 3, 1795, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4325, '420281', '大冶市', '420200', 3, 1796, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4326, '420300', '十堰市', '420000', 2, 1797, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4327, '420302', '茅箭区', '420300', 3, 1798, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4328, '420303', '张湾区', '420300', 3, 1799, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4329, '420304', '郧阳区', '420300', 3, 1800, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4330, '420322', '郧西县', '420300', 3, 1801, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4331, '420323', '竹山县', '420300', 3, 1802, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4332, '420324', '竹溪县', '420300', 3, 1803, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4333, '420325', '房县', '420300', 3, 1804, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4334, '420381', '丹江口市', '420300', 3, 1805, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4335, '420500', '宜昌市', '420000', 2, 1806, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4336, '420502', '西陵区', '420500', 3, 1807, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4337, '420503', '伍家岗区', '420500', 3, 1808, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4338, '420504', '点军区', '420500', 3, 1809, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4339, '420505', '猇亭区', '420500', 3, 1810, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4340, '420506', '夷陵区', '420500', 3, 1811, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4341, '420525', '远安县', '420500', 3, 1812, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4342, '420526', '兴山县', '420500', 3, 1813, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4343, '420527', '秭归县', '420500', 3, 1814, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4344, '420528', '长阳土家族自治县', '420500', 3, 1815, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4345, '420529', '五峰土家族自治县', '420500', 3, 1816, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4346, '420581', '宜都市', '420500', 3, 1817, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4347, '420582', '当阳市', '420500', 3, 1818, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4348, '420583', '枝江市', '420500', 3, 1819, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4349, '420600', '襄阳市', '420000', 2, 1820, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4350, '420602', '襄城区', '420600', 3, 1821, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4351, '420606', '樊城区', '420600', 3, 1822, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4352, '420607', '襄州区', '420600', 3, 1823, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4353, '420624', '南漳县', '420600', 3, 1824, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4354, '420625', '谷城县', '420600', 3, 1825, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4355, '420626', '保康县', '420600', 3, 1826, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4356, '420682', '老河口市', '420600', 3, 1827, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4357, '420683', '枣阳市', '420600', 3, 1828, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4358, '420684', '宜城市', '420600', 3, 1829, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4359, '420700', '鄂州市', '420000', 2, 1830, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4360, '420702', '梁子湖区', '420700', 3, 1831, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4361, '420703', '华容区', '420700', 3, 1832, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4362, '420704', '鄂城区', '420700', 3, 1833, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4363, '420800', '荆门市', '420000', 2, 1834, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4364, '420802', '东宝区', '420800', 3, 1835, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4365, '420804', '掇刀区', '420800', 3, 1836, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4366, '420822', '沙洋县', '420800', 3, 1837, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4367, '420881', '钟祥市', '420800', 3, 1838, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4368, '420882', '京山市', '420800', 3, 1839, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4369, '420900', '孝感市', '420000', 2, 1840, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4370, '420902', '孝南区', '420900', 3, 1841, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4371, '420921', '孝昌县', '420900', 3, 1842, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4372, '420922', '大悟县', '420900', 3, 1843, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4373, '420923', '云梦县', '420900', 3, 1844, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4374, '420981', '应城市', '420900', 3, 1845, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4375, '420982', '安陆市', '420900', 3, 1846, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4376, '420984', '汉川市', '420900', 3, 1847, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4377, '421000', '荆州市', '420000', 2, 1848, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4378, '421002', '沙市区', '421000', 3, 1849, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4379, '421003', '荆州区', '421000', 3, 1850, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4380, '421022', '公安县', '421000', 3, 1851, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4381, '421024', '江陵县', '421000', 3, 1852, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4382, '421071', '荆州经济技术开发区', '421000', 3, 1853, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4383, '421081', '石首市', '421000', 3, 1854, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4384, '421083', '洪湖市', '421000', 3, 1855, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4385, '421087', '松滋市', '421000', 3, 1856, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4386, '421088', '监利市', '421000', 3, 1857, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4387, '421100', '黄冈市', '420000', 2, 1858, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4388, '421102', '黄州区', '421100', 3, 1859, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4389, '421121', '团风县', '421100', 3, 1860, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4390, '421122', '红安县', '421100', 3, 1861, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4391, '421123', '罗田县', '421100', 3, 1862, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4392, '421124', '英山县', '421100', 3, 1863, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4393, '421125', '浠水县', '421100', 3, 1864, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4394, '421126', '蕲春县', '421100', 3, 1865, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4395, '421127', '黄梅县', '421100', 3, 1866, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4396, '421171', '龙感湖管理区', '421100', 3, 1867, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4397, '421181', '麻城市', '421100', 3, 1868, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4398, '421182', '武穴市', '421100', 3, 1869, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4399, '421200', '咸宁市', '420000', 2, 1870, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4400, '421202', '咸安区', '421200', 3, 1871, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4401, '421221', '嘉鱼县', '421200', 3, 1872, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4402, '421222', '通城县', '421200', 3, 1873, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4403, '421223', '崇阳县', '421200', 3, 1874, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4404, '421224', '通山县', '421200', 3, 1875, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4405, '421281', '赤壁市', '421200', 3, 1876, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4406, '421300', '随州市', '420000', 2, 1877, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4407, '421303', '曾都区', '421300', 3, 1878, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4408, '421321', '随县', '421300', 3, 1879, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4409, '421381', '广水市', '421300', 3, 1880, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4410, '422800', '恩施土家族苗族自治州', '420000', 2, 1881, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4411, '422801', '恩施市', '422800', 3, 1882, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4412, '422802', '利川市', '422800', 3, 1883, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4413, '422822', '建始县', '422800', 3, 1884, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4414, '422823', '巴东县', '422800', 3, 1885, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4415, '422825', '宣恩县', '422800', 3, 1886, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4416, '422826', '咸丰县', '422800', 3, 1887, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4417, '422827', '来凤县', '422800', 3, 1888, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4418, '422828', '鹤峰县', '422800', 3, 1889, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4419, '429000', '省直辖县级行政区划', '420000', 2, 1890, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4420, '429004', '仙桃市', '429000', 3, 1891, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4421, '429005', '潜江市', '429000', 3, 1892, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4422, '429006', '天门市', '429000', 3, 1893, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4423, '429021', '神农架林区', '429000', 3, 1894, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4424, '430000', '湖南省', NULL, 1, 1895, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4425, '430100', '长沙市', '430000', 2, 1896, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4426, '430102', '芙蓉区', '430100', 3, 1897, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4427, '430103', '天心区', '430100', 3, 1898, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4428, '430104', '岳麓区', '430100', 3, 1899, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4429, '430105', '开福区', '430100', 3, 1900, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4430, '430111', '雨花区', '430100', 3, 1901, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4431, '430112', '望城区', '430100', 3, 1902, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4432, '430121', '长沙县', '430100', 3, 1903, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4433, '430181', '浏阳市', '430100', 3, 1904, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4434, '430182', '宁乡市', '430100', 3, 1905, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4435, '430200', '株洲市', '430000', 2, 1906, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4436, '430202', '荷塘区', '430200', 3, 1907, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4437, '430203', '芦淞区', '430200', 3, 1908, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4438, '430204', '石峰区', '430200', 3, 1909, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4439, '430211', '天元区', '430200', 3, 1910, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4440, '430212', '渌口区', '430200', 3, 1911, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4441, '430223', '攸县', '430200', 3, 1912, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4442, '430224', '茶陵县', '430200', 3, 1913, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4443, '430225', '炎陵县', '430200', 3, 1914, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4444, '430281', '醴陵市', '430200', 3, 1915, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4445, '430300', '湘潭市', '430000', 2, 1916, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4446, '430302', '雨湖区', '430300', 3, 1917, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4447, '430304', '岳塘区', '430300', 3, 1918, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4448, '430321', '湘潭县', '430300', 3, 1919, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4449, '430371', '湖南湘潭高新技术产业园区', '430300', 3, 1920, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4450, '430372', '湘潭昭山示范区', '430300', 3, 1921, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4451, '430373', '湘潭九华示范区', '430300', 3, 1922, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4452, '430381', '湘乡市', '430300', 3, 1923, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4453, '430382', '韶山市', '430300', 3, 1924, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4454, '430400', '衡阳市', '430000', 2, 1925, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4455, '430405', '珠晖区', '430400', 3, 1926, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4456, '430406', '雁峰区', '430400', 3, 1927, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4457, '430407', '石鼓区', '430400', 3, 1928, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4458, '430408', '蒸湘区', '430400', 3, 1929, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4459, '430412', '南岳区', '430400', 3, 1930, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4460, '430421', '衡阳县', '430400', 3, 1931, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4461, '430422', '衡南县', '430400', 3, 1932, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4462, '430423', '衡山县', '430400', 3, 1933, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4463, '430424', '衡东县', '430400', 3, 1934, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4464, '430426', '祁东县', '430400', 3, 1935, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4465, '430473', '湖南衡阳松木经济开发区', '430400', 3, 1936, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4466, '430476', '湖南衡阳高新技术产业园区', '430400', 3, 1937, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4467, '430481', '耒阳市', '430400', 3, 1938, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4468, '430482', '常宁市', '430400', 3, 1939, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4469, '430500', '邵阳市', '430000', 2, 1940, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4470, '430502', '双清区', '430500', 3, 1941, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4471, '430503', '大祥区', '430500', 3, 1942, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4472, '430511', '北塔区', '430500', 3, 1943, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4473, '430522', '新邵县', '430500', 3, 1944, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4474, '430523', '邵阳县', '430500', 3, 1945, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4475, '430524', '隆回县', '430500', 3, 1946, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4476, '430525', '洞口县', '430500', 3, 1947, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4477, '430527', '绥宁县', '430500', 3, 1948, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4478, '430528', '新宁县', '430500', 3, 1949, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4479, '430529', '城步苗族自治县', '430500', 3, 1950, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4480, '430581', '武冈市', '430500', 3, 1951, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4481, '430582', '邵东市', '430500', 3, 1952, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4482, '430600', '岳阳市', '430000', 2, 1953, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4483, '430602', '岳阳楼区', '430600', 3, 1954, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4484, '430603', '云溪区', '430600', 3, 1955, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4485, '430611', '君山区', '430600', 3, 1956, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4486, '430621', '岳阳县', '430600', 3, 1957, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4487, '430623', '华容县', '430600', 3, 1958, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4488, '430624', '湘阴县', '430600', 3, 1959, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4489, '430626', '平江县', '430600', 3, 1960, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4490, '430671', '岳阳市屈原管理区', '430600', 3, 1961, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4491, '430681', '汨罗市', '430600', 3, 1962, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4492, '430682', '临湘市', '430600', 3, 1963, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4493, '430700', '常德市', '430000', 2, 1964, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4494, '430702', '武陵区', '430700', 3, 1965, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4495, '430703', '鼎城区', '430700', 3, 1966, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4496, '430721', '安乡县', '430700', 3, 1967, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4497, '430722', '汉寿县', '430700', 3, 1968, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4498, '430723', '澧县', '430700', 3, 1969, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4499, '430724', '临澧县', '430700', 3, 1970, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4500, '430725', '桃源县', '430700', 3, 1971, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4501, '430726', '石门县', '430700', 3, 1972, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4502, '430771', '常德市西洞庭管理区', '430700', 3, 1973, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4503, '430781', '津市市', '430700', 3, 1974, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4504, '430800', '张家界市', '430000', 2, 1975, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4505, '430802', '永定区', '430800', 3, 1976, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4506, '430811', '武陵源区', '430800', 3, 1977, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4507, '430821', '慈利县', '430800', 3, 1978, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4508, '430822', '桑植县', '430800', 3, 1979, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4509, '430900', '益阳市', '430000', 2, 1980, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4510, '430902', '资阳区', '430900', 3, 1981, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4511, '430903', '赫山区', '430900', 3, 1982, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4512, '430921', '南县', '430900', 3, 1983, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4513, '430922', '桃江县', '430900', 3, 1984, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4514, '430923', '安化县', '430900', 3, 1985, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4515, '430971', '益阳市大通湖管理区', '430900', 3, 1986, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4516, '430972', '湖南益阳高新技术产业园区', '430900', 3, 1987, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4517, '430981', '沅江市', '430900', 3, 1988, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4518, '431000', '郴州市', '430000', 2, 1989, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4519, '431002', '北湖区', '431000', 3, 1990, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4520, '431003', '苏仙区', '431000', 3, 1991, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4521, '431021', '桂阳县', '431000', 3, 1992, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4522, '431022', '宜章县', '431000', 3, 1993, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4523, '431023', '永兴县', '431000', 3, 1994, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4524, '431024', '嘉禾县', '431000', 3, 1995, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4525, '431025', '临武县', '431000', 3, 1996, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4526, '431026', '汝城县', '431000', 3, 1997, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4527, '431027', '桂东县', '431000', 3, 1998, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4528, '431028', '安仁县', '431000', 3, 1999, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4529, '431081', '资兴市', '431000', 3, 2000, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4530, '431100', '永州市', '430000', 2, 2001, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4531, '431102', '零陵区', '431100', 3, 2002, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4532, '431103', '冷水滩区', '431100', 3, 2003, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4533, '431122', '东安县', '431100', 3, 2004, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4534, '431123', '双牌县', '431100', 3, 2005, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4535, '431124', '道县', '431100', 3, 2006, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4536, '431125', '江永县', '431100', 3, 2007, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4537, '431126', '宁远县', '431100', 3, 2008, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4538, '431127', '蓝山县', '431100', 3, 2009, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4539, '431128', '新田县', '431100', 3, 2010, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4540, '431129', '江华瑶族自治县', '431100', 3, 2011, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4541, '431171', '永州经济技术开发区', '431100', 3, 2012, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4542, '431173', '永州市回龙圩管理区', '431100', 3, 2013, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4543, '431181', '祁阳市', '431100', 3, 2014, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4544, '431200', '怀化市', '430000', 2, 2015, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4545, '431202', '鹤城区', '431200', 3, 2016, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4546, '431221', '中方县', '431200', 3, 2017, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4547, '431222', '沅陵县', '431200', 3, 2018, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4548, '431223', '辰溪县', '431200', 3, 2019, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4549, '431224', '溆浦县', '431200', 3, 2020, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4550, '431225', '会同县', '431200', 3, 2021, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4551, '431226', '麻阳苗族自治县', '431200', 3, 2022, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4552, '431227', '新晃侗族自治县', '431200', 3, 2023, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4553, '431228', '芷江侗族自治县', '431200', 3, 2024, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4554, '431229', '靖州苗族侗族自治县', '431200', 3, 2025, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4555, '431230', '通道侗族自治县', '431200', 3, 2026, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4556, '431271', '怀化市洪江管理区', '431200', 3, 2027, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4557, '431281', '洪江市', '431200', 3, 2028, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4558, '431300', '娄底市', '430000', 2, 2029, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4559, '431302', '娄星区', '431300', 3, 2030, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4560, '431321', '双峰县', '431300', 3, 2031, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4561, '431322', '新化县', '431300', 3, 2032, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4562, '431381', '冷水江市', '431300', 3, 2033, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4563, '431382', '涟源市', '431300', 3, 2034, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4564, '433100', '湘西土家族苗族自治州', '430000', 2, 2035, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4565, '433101', '吉首市', '433100', 3, 2036, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4566, '433122', '泸溪县', '433100', 3, 2037, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4567, '433123', '凤凰县', '433100', 3, 2038, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4568, '433124', '花垣县', '433100', 3, 2039, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4569, '433125', '保靖县', '433100', 3, 2040, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4570, '433126', '古丈县', '433100', 3, 2041, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4571, '433127', '永顺县', '433100', 3, 2042, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4572, '433130', '龙山县', '433100', 3, 2043, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4573, '440000', '广东省', NULL, 1, 2044, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4574, '440100', '广州市', '440000', 2, 2045, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4575, '440103', '荔湾区', '440100', 3, 2046, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4576, '440104', '越秀区', '440100', 3, 2047, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4577, '440105', '海珠区', '440100', 3, 2048, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4578, '440106', '天河区', '440100', 3, 2049, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4579, '440111', '白云区', '440100', 3, 2050, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4580, '440112', '黄埔区', '440100', 3, 2051, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4581, '440113', '番禺区', '440100', 3, 2052, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4582, '440114', '花都区', '440100', 3, 2053, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4583, '440115', '南沙区', '440100', 3, 2054, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4584, '440117', '从化区', '440100', 3, 2055, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4585, '440118', '增城区', '440100', 3, 2056, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4586, '440200', '韶关市', '440000', 2, 2057, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4587, '440203', '武江区', '440200', 3, 2058, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4588, '440204', '浈江区', '440200', 3, 2059, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4589, '440205', '曲江区', '440200', 3, 2060, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4590, '440222', '始兴县', '440200', 3, 2061, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4591, '440224', '仁化县', '440200', 3, 2062, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4592, '440229', '翁源县', '440200', 3, 2063, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4593, '440232', '乳源瑶族自治县', '440200', 3, 2064, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4594, '440233', '新丰县', '440200', 3, 2065, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4595, '440281', '乐昌市', '440200', 3, 2066, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4596, '440282', '南雄市', '440200', 3, 2067, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4597, '440300', '深圳市', '440000', 2, 2068, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4598, '440303', '罗湖区', '440300', 3, 2069, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4599, '440304', '福田区', '440300', 3, 2070, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4600, '440305', '南山区', '440300', 3, 2071, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4601, '440306', '宝安区', '440300', 3, 2072, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4602, '440307', '龙岗区', '440300', 3, 2073, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4603, '440308', '盐田区', '440300', 3, 2074, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4604, '440309', '龙华区', '440300', 3, 2075, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4605, '440310', '坪山区', '440300', 3, 2076, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4606, '440311', '光明区', '440300', 3, 2077, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4607, '440400', '珠海市', '440000', 2, 2078, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4608, '440402', '香洲区', '440400', 3, 2079, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4609, '440403', '斗门区', '440400', 3, 2080, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4610, '440404', '金湾区', '440400', 3, 2081, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4611, '440500', '汕头市', '440000', 2, 2082, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4612, '440507', '龙湖区', '440500', 3, 2083, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4613, '440511', '金平区', '440500', 3, 2084, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4614, '440512', '濠江区', '440500', 3, 2085, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4615, '440513', '潮阳区', '440500', 3, 2086, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4616, '440514', '潮南区', '440500', 3, 2087, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4617, '440515', '澄海区', '440500', 3, 2088, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4618, '440523', '南澳县', '440500', 3, 2089, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4619, '440600', '佛山市', '440000', 2, 2090, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4620, '440604', '禅城区', '440600', 3, 2091, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4621, '440605', '南海区', '440600', 3, 2092, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4622, '440606', '顺德区', '440600', 3, 2093, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4623, '440607', '三水区', '440600', 3, 2094, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4624, '440608', '高明区', '440600', 3, 2095, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4625, '440700', '江门市', '440000', 2, 2096, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4626, '440703', '蓬江区', '440700', 3, 2097, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4627, '440704', '江海区', '440700', 3, 2098, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4628, '440705', '新会区', '440700', 3, 2099, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4629, '440781', '台山市', '440700', 3, 2100, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4630, '440783', '开平市', '440700', 3, 2101, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4631, '440784', '鹤山市', '440700', 3, 2102, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4632, '440785', '恩平市', '440700', 3, 2103, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4633, '440800', '湛江市', '440000', 2, 2104, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4634, '440802', '赤坎区', '440800', 3, 2105, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4635, '440803', '霞山区', '440800', 3, 2106, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4636, '440804', '坡头区', '440800', 3, 2107, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4637, '440811', '麻章区', '440800', 3, 2108, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4638, '440823', '遂溪县', '440800', 3, 2109, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4639, '440825', '徐闻县', '440800', 3, 2110, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4640, '440881', '廉江市', '440800', 3, 2111, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4641, '440882', '雷州市', '440800', 3, 2112, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4642, '440883', '吴川市', '440800', 3, 2113, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4643, '440900', '茂名市', '440000', 2, 2114, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4644, '440902', '茂南区', '440900', 3, 2115, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4645, '440904', '电白区', '440900', 3, 2116, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4646, '440981', '高州市', '440900', 3, 2117, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4647, '440982', '化州市', '440900', 3, 2118, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4648, '440983', '信宜市', '440900', 3, 2119, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4649, '441200', '肇庆市', '440000', 2, 2120, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4650, '441202', '端州区', '441200', 3, 2121, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4651, '441203', '鼎湖区', '441200', 3, 2122, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4652, '441204', '高要区', '441200', 3, 2123, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4653, '441223', '广宁县', '441200', 3, 2124, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4654, '441224', '怀集县', '441200', 3, 2125, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4655, '441225', '封开县', '441200', 3, 2126, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4656, '441226', '德庆县', '441200', 3, 2127, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4657, '441284', '四会市', '441200', 3, 2128, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4658, '441300', '惠州市', '440000', 2, 2129, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4659, '441302', '惠城区', '441300', 3, 2130, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4660, '441303', '惠阳区', '441300', 3, 2131, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4661, '441322', '博罗县', '441300', 3, 2132, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4662, '441323', '惠东县', '441300', 3, 2133, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4663, '441324', '龙门县', '441300', 3, 2134, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4664, '441400', '梅州市', '440000', 2, 2135, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4665, '441402', '梅江区', '441400', 3, 2136, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4666, '441403', '梅县区', '441400', 3, 2137, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4667, '441422', '大埔县', '441400', 3, 2138, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4668, '441423', '丰顺县', '441400', 3, 2139, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4669, '441424', '五华县', '441400', 3, 2140, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4670, '441426', '平远县', '441400', 3, 2141, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4671, '441427', '蕉岭县', '441400', 3, 2142, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4672, '441481', '兴宁市', '441400', 3, 2143, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4673, '441500', '汕尾市', '440000', 2, 2144, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4674, '441502', '城区', '441500', 3, 2145, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4675, '441521', '海丰县', '441500', 3, 2146, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4676, '441523', '陆河县', '441500', 3, 2147, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4677, '441581', '陆丰市', '441500', 3, 2148, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4678, '441600', '河源市', '440000', 2, 2149, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4679, '441602', '源城区', '441600', 3, 2150, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4680, '441621', '紫金县', '441600', 3, 2151, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4681, '441622', '龙川县', '441600', 3, 2152, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4682, '441623', '连平县', '441600', 3, 2153, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4683, '441624', '和平县', '441600', 3, 2154, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4684, '441625', '东源县', '441600', 3, 2155, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4685, '441700', '阳江市', '440000', 2, 2156, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4686, '441702', '江城区', '441700', 3, 2157, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4687, '441704', '阳东区', '441700', 3, 2158, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4688, '441721', '阳西县', '441700', 3, 2159, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4689, '441781', '阳春市', '441700', 3, 2160, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4690, '441800', '清远市', '440000', 2, 2161, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4691, '441802', '清城区', '441800', 3, 2162, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4692, '441803', '清新区', '441800', 3, 2163, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4693, '441821', '佛冈县', '441800', 3, 2164, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4694, '441823', '阳山县', '441800', 3, 2165, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4695, '441825', '连山壮族瑶族自治县', '441800', 3, 2166, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4696, '441826', '连南瑶族自治县', '441800', 3, 2167, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4697, '441881', '英德市', '441800', 3, 2168, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4698, '441882', '连州市', '441800', 3, 2169, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4699, '441900', '东莞市', '440000', 2, 2170, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4700, '441900003', '东城街道', '441900', 3, 2171, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4701, '441900004', '南城街道', '441900', 3, 2172, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4702, '441900005', '万江街道', '441900', 3, 2173, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4703, '441900006', '莞城街道', '441900', 3, 2174, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4704, '441900101', '石碣镇', '441900', 3, 2175, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4705, '441900102', '石龙镇', '441900', 3, 2176, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4706, '441900103', '茶山镇', '441900', 3, 2177, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4707, '441900104', '石排镇', '441900', 3, 2178, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4708, '441900105', '企石镇', '441900', 3, 2179, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4709, '441900106', '横沥镇', '441900', 3, 2180, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4710, '441900107', '桥头镇', '441900', 3, 2181, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4711, '441900108', '谢岗镇', '441900', 3, 2182, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4712, '441900109', '东坑镇', '441900', 3, 2183, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4713, '441900110', '常平镇', '441900', 3, 2184, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4714, '441900111', '寮步镇', '441900', 3, 2185, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4715, '441900112', '樟木头镇', '441900', 3, 2186, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4716, '441900113', '大朗镇', '441900', 3, 2187, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4717, '441900114', '黄江镇', '441900', 3, 2188, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4718, '441900115', '清溪镇', '441900', 3, 2189, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4719, '441900116', '塘厦镇', '441900', 3, 2190, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4720, '441900117', '凤岗镇', '441900', 3, 2191, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4721, '441900118', '大岭山镇', '441900', 3, 2192, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4722, '441900119', '长安镇', '441900', 3, 2193, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4723, '441900121', '虎门镇', '441900', 3, 2194, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4724, '441900122', '厚街镇', '441900', 3, 2195, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4725, '441900123', '沙田镇', '441900', 3, 2196, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4726, '441900124', '道滘镇', '441900', 3, 2197, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4727, '441900125', '洪梅镇', '441900', 3, 2198, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4728, '441900126', '麻涌镇', '441900', 3, 2199, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4729, '441900127', '望牛墩镇', '441900', 3, 2200, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4730, '441900128', '中堂镇', '441900', 3, 2201, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4731, '441900129', '高埗镇', '441900', 3, 2202, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4732, '441900401', '松山湖', '441900', 3, 2203, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4733, '441900402', '东莞港', '441900', 3, 2204, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4734, '441900403', '东莞生态园', '441900', 3, 2205, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4735, '441900404', '东莞滨海湾新区', '441900', 3, 2206, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4736, '442000', '中山市', '440000', 2, 2207, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4737, '442000001', '石岐街道', '442000', 3, 2208, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4738, '442000002', '东区街道', '442000', 3, 2209, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4739, '442000003', '中山港街道', '442000', 3, 2210, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4740, '442000004', '西区街道', '442000', 3, 2211, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4741, '442000005', '南区街道', '442000', 3, 2212, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4742, '442000006', '五桂山街道', '442000', 3, 2213, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4743, '442000007', '民众街道', '442000', 3, 2214, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4744, '442000008', '南朗街道', '442000', 3, 2215, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4745, '442000101', '黄圃镇', '442000', 3, 2216, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4746, '442000103', '东凤镇', '442000', 3, 2217, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4747, '442000105', '古镇镇', '442000', 3, 2218, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4748, '442000106', '沙溪镇', '442000', 3, 2219, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4749, '442000107', '坦洲镇', '442000', 3, 2220, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4750, '442000108', '港口镇', '442000', 3, 2221, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4751, '442000109', '三角镇', '442000', 3, 2222, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4752, '442000110', '横栏镇', '442000', 3, 2223, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4753, '442000111', '南头镇', '442000', 3, 2224, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4754, '442000112', '阜沙镇', '442000', 3, 2225, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4755, '442000114', '三乡镇', '442000', 3, 2226, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4756, '442000115', '板芙镇', '442000', 3, 2227, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4757, '442000116', '大涌镇', '442000', 3, 2228, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4758, '442000117', '神湾镇', '442000', 3, 2229, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4759, '442000118', '小榄镇', '442000', 3, 2230, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4760, '445100', '潮州市', '440000', 2, 2231, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4761, '445102', '湘桥区', '445100', 3, 2232, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4762, '445103', '潮安区', '445100', 3, 2233, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4763, '445122', '饶平县', '445100', 3, 2234, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4764, '445200', '揭阳市', '440000', 2, 2235, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4765, '445202', '榕城区', '445200', 3, 2236, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4766, '445203', '揭东区', '445200', 3, 2237, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4767, '445222', '揭西县', '445200', 3, 2238, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4768, '445224', '惠来县', '445200', 3, 2239, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4769, '445281', '普宁市', '445200', 3, 2240, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4770, '445300', '云浮市', '440000', 2, 2241, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4771, '445302', '云城区', '445300', 3, 2242, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4772, '445303', '云安区', '445300', 3, 2243, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4773, '445321', '新兴县', '445300', 3, 2244, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4774, '445322', '郁南县', '445300', 3, 2245, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4775, '445381', '罗定市', '445300', 3, 2246, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4776, '450000', '广西壮族自治区', NULL, 1, 2247, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4777, '450100', '南宁市', '450000', 2, 2248, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4778, '450102', '兴宁区', '450100', 3, 2249, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4779, '450103', '青秀区', '450100', 3, 2250, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4780, '450105', '江南区', '450100', 3, 2251, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4781, '450107', '西乡塘区', '450100', 3, 2252, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4782, '450108', '良庆区', '450100', 3, 2253, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4783, '450109', '邕宁区', '450100', 3, 2254, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4784, '450110', '武鸣区', '450100', 3, 2255, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4785, '450123', '隆安县', '450100', 3, 2256, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4786, '450124', '马山县', '450100', 3, 2257, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4787, '450125', '上林县', '450100', 3, 2258, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4788, '450126', '宾阳县', '450100', 3, 2259, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4789, '450181', '横州市', '450100', 3, 2260, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4790, '450200', '柳州市', '450000', 2, 2261, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4791, '450202', '城中区', '450200', 3, 2262, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4792, '450203', '鱼峰区', '450200', 3, 2263, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4793, '450204', '柳南区', '450200', 3, 2264, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4794, '450205', '柳北区', '450200', 3, 2265, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4795, '450206', '柳江区', '450200', 3, 2266, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4796, '450222', '柳城县', '450200', 3, 2267, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4797, '450223', '鹿寨县', '450200', 3, 2268, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4798, '450224', '融安县', '450200', 3, 2269, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4799, '450225', '融水苗族自治县', '450200', 3, 2270, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4800, '450226', '三江侗族自治县', '450200', 3, 2271, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4801, '450300', '桂林市', '450000', 2, 2272, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4802, '450302', '秀峰区', '450300', 3, 2273, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4803, '450303', '叠彩区', '450300', 3, 2274, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4804, '450304', '象山区', '450300', 3, 2275, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4805, '450305', '七星区', '450300', 3, 2276, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4806, '450311', '雁山区', '450300', 3, 2277, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4807, '450312', '临桂区', '450300', 3, 2278, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4808, '450321', '阳朔县', '450300', 3, 2279, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4809, '450323', '灵川县', '450300', 3, 2280, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4810, '450324', '全州县', '450300', 3, 2281, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4811, '450325', '兴安县', '450300', 3, 2282, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4812, '450326', '永福县', '450300', 3, 2283, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4813, '450327', '灌阳县', '450300', 3, 2284, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4814, '450328', '龙胜各族自治县', '450300', 3, 2285, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4815, '450329', '资源县', '450300', 3, 2286, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4816, '450330', '平乐县', '450300', 3, 2287, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4817, '450332', '恭城瑶族自治县', '450300', 3, 2288, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4818, '450381', '荔浦市', '450300', 3, 2289, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4819, '450400', '梧州市', '450000', 2, 2290, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4820, '450403', '万秀区', '450400', 3, 2291, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4821, '450405', '长洲区', '450400', 3, 2292, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4822, '450406', '龙圩区', '450400', 3, 2293, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4823, '450421', '苍梧县', '450400', 3, 2294, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4824, '450422', '藤县', '450400', 3, 2295, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4825, '450423', '蒙山县', '450400', 3, 2296, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4826, '450481', '岑溪市', '450400', 3, 2297, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4827, '450500', '北海市', '450000', 2, 2298, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4828, '450502', '海城区', '450500', 3, 2299, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4829, '450503', '银海区', '450500', 3, 2300, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4830, '450512', '铁山港区', '450500', 3, 2301, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4831, '450521', '合浦县', '450500', 3, 2302, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4832, '450600', '防城港市', '450000', 2, 2303, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4833, '450602', '港口区', '450600', 3, 2304, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4834, '450603', '防城区', '450600', 3, 2305, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4835, '450621', '上思县', '450600', 3, 2306, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4836, '450681', '东兴市', '450600', 3, 2307, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4837, '450700', '钦州市', '450000', 2, 2308, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4838, '450702', '钦南区', '450700', 3, 2309, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4839, '450703', '钦北区', '450700', 3, 2310, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4840, '450721', '灵山县', '450700', 3, 2311, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4841, '450722', '浦北县', '450700', 3, 2312, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4842, '450800', '贵港市', '450000', 2, 2313, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4843, '450802', '港北区', '450800', 3, 2314, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4844, '450803', '港南区', '450800', 3, 2315, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4845, '450804', '覃塘区', '450800', 3, 2316, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4846, '450821', '平南县', '450800', 3, 2317, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4847, '450881', '桂平市', '450800', 3, 2318, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4848, '450900', '玉林市', '450000', 2, 2319, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4849, '450902', '玉州区', '450900', 3, 2320, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4850, '450903', '福绵区', '450900', 3, 2321, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4851, '450921', '容县', '450900', 3, 2322, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4852, '450922', '陆川县', '450900', 3, 2323, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4853, '450923', '博白县', '450900', 3, 2324, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4854, '450924', '兴业县', '450900', 3, 2325, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4855, '450981', '北流市', '450900', 3, 2326, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4856, '451000', '百色市', '450000', 2, 2327, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4857, '451002', '右江区', '451000', 3, 2328, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4858, '451003', '田阳区', '451000', 3, 2329, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4859, '451022', '田东县', '451000', 3, 2330, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4860, '451024', '德保县', '451000', 3, 2331, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4861, '451026', '那坡县', '451000', 3, 2332, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4862, '451027', '凌云县', '451000', 3, 2333, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4863, '451028', '乐业县', '451000', 3, 2334, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4864, '451029', '田林县', '451000', 3, 2335, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4865, '451030', '西林县', '451000', 3, 2336, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4866, '451031', '隆林各族自治县', '451000', 3, 2337, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4867, '451081', '靖西市', '451000', 3, 2338, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4868, '451082', '平果市', '451000', 3, 2339, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4869, '451100', '贺州市', '450000', 2, 2340, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4870, '451102', '八步区', '451100', 3, 2341, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4871, '451103', '平桂区', '451100', 3, 2342, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4872, '451121', '昭平县', '451100', 3, 2343, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4873, '451122', '钟山县', '451100', 3, 2344, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4874, '451123', '富川瑶族自治县', '451100', 3, 2345, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4875, '451200', '河池市', '450000', 2, 2346, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4876, '451202', '金城江区', '451200', 3, 2347, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4877, '451203', '宜州区', '451200', 3, 2348, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4878, '451221', '南丹县', '451200', 3, 2349, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4879, '451222', '天峨县', '451200', 3, 2350, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4880, '451223', '凤山县', '451200', 3, 2351, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4881, '451224', '东兰县', '451200', 3, 2352, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4882, '451225', '罗城仫佬族自治县', '451200', 3, 2353, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4883, '451226', '环江毛南族自治县', '451200', 3, 2354, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4884, '451227', '巴马瑶族自治县', '451200', 3, 2355, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4885, '451228', '都安瑶族自治县', '451200', 3, 2356, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4886, '451229', '大化瑶族自治县', '451200', 3, 2357, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4887, '451300', '来宾市', '450000', 2, 2358, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4888, '451302', '兴宾区', '451300', 3, 2359, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4889, '451321', '忻城县', '451300', 3, 2360, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4890, '451322', '象州县', '451300', 3, 2361, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4891, '451323', '武宣县', '451300', 3, 2362, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4892, '451324', '金秀瑶族自治县', '451300', 3, 2363, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4893, '451381', '合山市', '451300', 3, 2364, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4894, '451400', '崇左市', '450000', 2, 2365, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4895, '451402', '江州区', '451400', 3, 2366, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4896, '451421', '扶绥县', '451400', 3, 2367, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4897, '451422', '宁明县', '451400', 3, 2368, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4898, '451423', '龙州县', '451400', 3, 2369, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4899, '451424', '大新县', '451400', 3, 2370, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4900, '451425', '天等县', '451400', 3, 2371, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4901, '451481', '凭祥市', '451400', 3, 2372, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4902, '460000', '海南省', NULL, 1, 2373, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4903, '460100', '海口市', '460000', 2, 2374, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4904, '460105', '秀英区', '460100', 3, 2375, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4905, '460106', '龙华区', '460100', 3, 2376, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4906, '460107', '琼山区', '460100', 3, 2377, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4907, '460108', '美兰区', '460100', 3, 2378, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4908, '460200', '三亚市', '460000', 2, 2379, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4909, '460202', '海棠区', '460200', 3, 2380, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4910, '460203', '吉阳区', '460200', 3, 2381, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4911, '460204', '天涯区', '460200', 3, 2382, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4912, '460205', '崖州区', '460200', 3, 2383, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4913, '460300', '三沙市', '460000', 2, 2384, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4914, '460321', '西沙群岛', '460300', 3, 2385, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4915, '460322', '南沙群岛', '460300', 3, 2386, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4916, '460323', '中沙群岛的岛礁及其海域', '460300', 3, 2387, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4917, '460400', '儋州市', '460000', 2, 2388, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4918, '460400100', '那大镇', '460400', 3, 2389, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4919, '460400101', '和庆镇', '460400', 3, 2390, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4920, '460400102', '南丰镇', '460400', 3, 2391, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4921, '460400103', '大成镇', '460400', 3, 2392, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4922, '460400104', '雅星镇', '460400', 3, 2393, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4923, '460400105', '兰洋镇', '460400', 3, 2394, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4924, '460400106', '光村镇', '460400', 3, 2395, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4925, '460400107', '木棠镇', '460400', 3, 2396, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4926, '460400108', '海头镇', '460400', 3, 2397, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4927, '460400109', '峨蔓镇', '460400', 3, 2398, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4928, '460400111', '王五镇', '460400', 3, 2399, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4929, '460400112', '白马井镇', '460400', 3, 2400, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4930, '460400113', '中和镇', '460400', 3, 2401, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4931, '460400114', '排浦镇', '460400', 3, 2402, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4932, '460400115', '东成镇', '460400', 3, 2403, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4933, '460400116', '新州镇', '460400', 3, 2404, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4934, '460400499', '洋浦经济开发区', '460400', 3, 2405, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4935, '460400500', '华南热作学院', '460400', 3, 2406, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4936, '469000', '省直辖县级行政区划', '460000', 2, 2407, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4937, '469001', '五指山市', '469000', 3, 2408, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4938, '469002', '琼海市', '469000', 3, 2409, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4939, '469005', '文昌市', '469000', 3, 2410, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4940, '469006', '万宁市', '469000', 3, 2411, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4941, '469007', '东方市', '469000', 3, 2412, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4942, '469021', '定安县', '469000', 3, 2413, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4943, '469022', '屯昌县', '469000', 3, 2414, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4944, '469023', '澄迈县', '469000', 3, 2415, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4945, '469024', '临高县', '469000', 3, 2416, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4946, '469025', '白沙黎族自治县', '469000', 3, 2417, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4947, '469026', '昌江黎族自治县', '469000', 3, 2418, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4948, '469027', '乐东黎族自治县', '469000', 3, 2419, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4949, '469028', '陵水黎族自治县', '469000', 3, 2420, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4950, '469029', '保亭黎族苗族自治县', '469000', 3, 2421, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4951, '469030', '琼中黎族苗族自治县', '469000', 3, 2422, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4952, '500000', '重庆市', NULL, 1, 2423, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4953, '500100', '重庆市', '500000', 2, 2424, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4954, '500101', '万州区', '500100', 3, 2425, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4955, '500102', '涪陵区', '500100', 3, 2426, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4956, '500103', '渝中区', '500100', 3, 2427, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4957, '500104', '大渡口区', '500100', 3, 2428, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4958, '500105', '江北区', '500100', 3, 2429, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4959, '500106', '沙坪坝区', '500100', 3, 2430, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4960, '500107', '九龙坡区', '500100', 3, 2431, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4961, '500108', '南岸区', '500100', 3, 2432, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4962, '500109', '北碚区', '500100', 3, 2433, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4963, '500110', '綦江区', '500100', 3, 2434, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4964, '500111', '大足区', '500100', 3, 2435, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4965, '500112', '渝北区', '500100', 3, 2436, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4966, '500113', '巴南区', '500100', 3, 2437, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4967, '500114', '黔江区', '500100', 3, 2438, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4968, '500115', '长寿区', '500100', 3, 2439, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4969, '500116', '江津区', '500100', 3, 2440, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4970, '500117', '合川区', '500100', 3, 2441, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4971, '500118', '永川区', '500100', 3, 2442, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4972, '500119', '南川区', '500100', 3, 2443, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4973, '500120', '璧山区', '500100', 3, 2444, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4974, '500151', '铜梁区', '500100', 3, 2445, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4975, '500152', '潼南区', '500100', 3, 2446, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4976, '500153', '荣昌区', '500100', 3, 2447, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4977, '500154', '开州区', '500100', 3, 2448, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4978, '500155', '梁平区', '500100', 3, 2449, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4979, '500156', '武隆区', '500100', 3, 2450, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4980, '500200', '县', '500000', 2, 2451, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4981, '500229', '城口县', '500200', 3, 2452, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4982, '500230', '丰都县', '500200', 3, 2453, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4983, '500231', '垫江县', '500200', 3, 2454, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4984, '500233', '忠县', '500200', 3, 2455, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4985, '500235', '云阳县', '500200', 3, 2456, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4986, '500236', '奉节县', '500200', 3, 2457, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4987, '500237', '巫山县', '500200', 3, 2458, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4988, '500238', '巫溪县', '500200', 3, 2459, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4989, '500240', '石柱土家族自治县', '500200', 3, 2460, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4990, '500241', '秀山土家族苗族自治县', '500200', 3, 2461, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4991, '500242', '酉阳土家族苗族自治县', '500200', 3, 2462, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4992, '500243', '彭水苗族土家族自治县', '500200', 3, 2463, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4993, '510000', '四川省', NULL, 1, 2464, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4994, '510100', '成都市', '510000', 2, 2465, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4995, '510104', '锦江区', '510100', 3, 2466, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4996, '510105', '青羊区', '510100', 3, 2467, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4997, '510106', '金牛区', '510100', 3, 2468, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4998, '510107', '武侯区', '510100', 3, 2469, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (4999, '510108', '成华区', '510100', 3, 2470, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5000, '510112', '龙泉驿区', '510100', 3, 2471, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5001, '510113', '青白江区', '510100', 3, 2472, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5002, '510114', '新都区', '510100', 3, 2473, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5003, '510115', '温江区', '510100', 3, 2474, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5004, '510116', '双流区', '510100', 3, 2475, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5005, '510117', '郫都区', '510100', 3, 2476, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5006, '510118', '新津区', '510100', 3, 2477, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5007, '510121', '金堂县', '510100', 3, 2478, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5008, '510129', '大邑县', '510100', 3, 2479, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5009, '510131', '蒲江县', '510100', 3, 2480, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5010, '510181', '都江堰市', '510100', 3, 2481, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5011, '510182', '彭州市', '510100', 3, 2482, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5012, '510183', '邛崃市', '510100', 3, 2483, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5013, '510184', '崇州市', '510100', 3, 2484, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5014, '510185', '简阳市', '510100', 3, 2485, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5015, '510300', '自贡市', '510000', 2, 2486, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5016, '510302', '自流井区', '510300', 3, 2487, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5017, '510303', '贡井区', '510300', 3, 2488, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5018, '510304', '大安区', '510300', 3, 2489, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5019, '510311', '沿滩区', '510300', 3, 2490, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5020, '510321', '荣县', '510300', 3, 2491, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5021, '510322', '富顺县', '510300', 3, 2492, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5022, '510400', '攀枝花市', '510000', 2, 2493, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5023, '510402', '东区', '510400', 3, 2494, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5024, '510403', '西区', '510400', 3, 2495, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5025, '510411', '仁和区', '510400', 3, 2496, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5026, '510421', '米易县', '510400', 3, 2497, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5027, '510422', '盐边县', '510400', 3, 2498, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5028, '510500', '泸州市', '510000', 2, 2499, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5029, '510502', '江阳区', '510500', 3, 2500, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5030, '510503', '纳溪区', '510500', 3, 2501, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5031, '510504', '龙马潭区', '510500', 3, 2502, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5032, '510521', '泸县', '510500', 3, 2503, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5033, '510522', '合江县', '510500', 3, 2504, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5034, '510524', '叙永县', '510500', 3, 2505, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5035, '510525', '古蔺县', '510500', 3, 2506, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5036, '510600', '德阳市', '510000', 2, 2507, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5037, '510603', '旌阳区', '510600', 3, 2508, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5038, '510604', '罗江区', '510600', 3, 2509, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5039, '510623', '中江县', '510600', 3, 2510, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5040, '510681', '广汉市', '510600', 3, 2511, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5041, '510682', '什邡市', '510600', 3, 2512, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5042, '510683', '绵竹市', '510600', 3, 2513, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5043, '510700', '绵阳市', '510000', 2, 2514, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5044, '510703', '涪城区', '510700', 3, 2515, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5045, '510704', '游仙区', '510700', 3, 2516, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5046, '510705', '安州区', '510700', 3, 2517, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5047, '510722', '三台县', '510700', 3, 2518, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5048, '510723', '盐亭县', '510700', 3, 2519, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5049, '510725', '梓潼县', '510700', 3, 2520, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5050, '510726', '北川羌族自治县', '510700', 3, 2521, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5051, '510727', '平武县', '510700', 3, 2522, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5052, '510781', '江油市', '510700', 3, 2523, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5053, '510800', '广元市', '510000', 2, 2524, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5054, '510802', '利州区', '510800', 3, 2525, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5055, '510811', '昭化区', '510800', 3, 2526, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5056, '510812', '朝天区', '510800', 3, 2527, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5057, '510821', '旺苍县', '510800', 3, 2528, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5058, '510822', '青川县', '510800', 3, 2529, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5059, '510823', '剑阁县', '510800', 3, 2530, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5060, '510824', '苍溪县', '510800', 3, 2531, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5061, '510900', '遂宁市', '510000', 2, 2532, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5062, '510903', '船山区', '510900', 3, 2533, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5063, '510904', '安居区', '510900', 3, 2534, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5064, '510921', '蓬溪县', '510900', 3, 2535, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5065, '510923', '大英县', '510900', 3, 2536, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5066, '510981', '射洪市', '510900', 3, 2537, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5067, '511000', '内江市', '510000', 2, 2538, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5068, '511002', '市中区', '511000', 3, 2539, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5069, '511011', '东兴区', '511000', 3, 2540, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5070, '511024', '威远县', '511000', 3, 2541, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5071, '511025', '资中县', '511000', 3, 2542, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5072, '511083', '隆昌市', '511000', 3, 2543, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5073, '511100', '乐山市', '510000', 2, 2544, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5074, '511102', '市中区', '511100', 3, 2545, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5075, '511111', '沙湾区', '511100', 3, 2546, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5076, '511112', '五通桥区', '511100', 3, 2547, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5077, '511113', '金口河区', '511100', 3, 2548, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5078, '511123', '犍为县', '511100', 3, 2549, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5079, '511124', '井研县', '511100', 3, 2550, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5080, '511126', '夹江县', '511100', 3, 2551, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5081, '511129', '沐川县', '511100', 3, 2552, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5082, '511132', '峨边彝族自治县', '511100', 3, 2553, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5083, '511133', '马边彝族自治县', '511100', 3, 2554, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5084, '511181', '峨眉山市', '511100', 3, 2555, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5085, '511300', '南充市', '510000', 2, 2556, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5086, '511302', '顺庆区', '511300', 3, 2557, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5087, '511303', '高坪区', '511300', 3, 2558, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5088, '511304', '嘉陵区', '511300', 3, 2559, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5089, '511321', '南部县', '511300', 3, 2560, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5090, '511322', '营山县', '511300', 3, 2561, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5091, '511323', '蓬安县', '511300', 3, 2562, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5092, '511324', '仪陇县', '511300', 3, 2563, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5093, '511325', '西充县', '511300', 3, 2564, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5094, '511381', '阆中市', '511300', 3, 2565, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5095, '511400', '眉山市', '510000', 2, 2566, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5096, '511402', '东坡区', '511400', 3, 2567, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5097, '511403', '彭山区', '511400', 3, 2568, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5098, '511421', '仁寿县', '511400', 3, 2569, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5099, '511423', '洪雅县', '511400', 3, 2570, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5100, '511424', '丹棱县', '511400', 3, 2571, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5101, '511425', '青神县', '511400', 3, 2572, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5102, '511500', '宜宾市', '510000', 2, 2573, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5103, '511502', '翠屏区', '511500', 3, 2574, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5104, '511503', '南溪区', '511500', 3, 2575, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5105, '511504', '叙州区', '511500', 3, 2576, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5106, '511523', '江安县', '511500', 3, 2577, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5107, '511524', '长宁县', '511500', 3, 2578, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5108, '511525', '高县', '511500', 3, 2579, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5109, '511526', '珙县', '511500', 3, 2580, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5110, '511527', '筠连县', '511500', 3, 2581, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5111, '511528', '兴文县', '511500', 3, 2582, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5112, '511529', '屏山县', '511500', 3, 2583, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5113, '511600', '广安市', '510000', 2, 2584, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5114, '511602', '广安区', '511600', 3, 2585, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5115, '511603', '前锋区', '511600', 3, 2586, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5116, '511621', '岳池县', '511600', 3, 2587, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5117, '511622', '武胜县', '511600', 3, 2588, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5118, '511623', '邻水县', '511600', 3, 2589, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5119, '511681', '华蓥市', '511600', 3, 2590, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5120, '511700', '达州市', '510000', 2, 2591, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5121, '511702', '通川区', '511700', 3, 2592, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5122, '511703', '达川区', '511700', 3, 2593, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5123, '511722', '宣汉县', '511700', 3, 2594, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5124, '511723', '开江县', '511700', 3, 2595, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5125, '511724', '大竹县', '511700', 3, 2596, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5126, '511725', '渠县', '511700', 3, 2597, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5127, '511781', '万源市', '511700', 3, 2598, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5128, '511800', '雅安市', '510000', 2, 2599, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5129, '511802', '雨城区', '511800', 3, 2600, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5130, '511803', '名山区', '511800', 3, 2601, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5131, '511822', '荥经县', '511800', 3, 2602, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5132, '511823', '汉源县', '511800', 3, 2603, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5133, '511824', '石棉县', '511800', 3, 2604, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5134, '511825', '天全县', '511800', 3, 2605, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5135, '511826', '芦山县', '511800', 3, 2606, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5136, '511827', '宝兴县', '511800', 3, 2607, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5137, '511900', '巴中市', '510000', 2, 2608, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5138, '511902', '巴州区', '511900', 3, 2609, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5139, '511903', '恩阳区', '511900', 3, 2610, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5140, '511921', '通江县', '511900', 3, 2611, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5141, '511922', '南江县', '511900', 3, 2612, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5142, '511923', '平昌县', '511900', 3, 2613, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5143, '512000', '资阳市', '510000', 2, 2614, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5144, '512002', '雁江区', '512000', 3, 2615, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5145, '512021', '安岳县', '512000', 3, 2616, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5146, '512022', '乐至县', '512000', 3, 2617, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5147, '513200', '阿坝藏族羌族自治州', '510000', 2, 2618, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5148, '513201', '马尔康市', '513200', 3, 2619, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5149, '513221', '汶川县', '513200', 3, 2620, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5150, '513222', '理县', '513200', 3, 2621, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5151, '513223', '茂县', '513200', 3, 2622, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5152, '513224', '松潘县', '513200', 3, 2623, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5153, '513225', '九寨沟县', '513200', 3, 2624, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5154, '513226', '金川县', '513200', 3, 2625, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5155, '513227', '小金县', '513200', 3, 2626, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5156, '513228', '黑水县', '513200', 3, 2627, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5157, '513230', '壤塘县', '513200', 3, 2628, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5158, '513231', '阿坝县', '513200', 3, 2629, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5159, '513232', '若尔盖县', '513200', 3, 2630, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5160, '513233', '红原县', '513200', 3, 2631, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5161, '513300', '甘孜藏族自治州', '510000', 2, 2632, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5162, '513301', '康定市', '513300', 3, 2633, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5163, '513322', '泸定县', '513300', 3, 2634, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5164, '513323', '丹巴县', '513300', 3, 2635, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5165, '513324', '九龙县', '513300', 3, 2636, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5166, '513325', '雅江县', '513300', 3, 2637, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5167, '513326', '道孚县', '513300', 3, 2638, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5168, '513327', '炉霍县', '513300', 3, 2639, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5169, '513328', '甘孜县', '513300', 3, 2640, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5170, '513329', '新龙县', '513300', 3, 2641, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5171, '513330', '德格县', '513300', 3, 2642, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5172, '513331', '白玉县', '513300', 3, 2643, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5173, '513332', '石渠县', '513300', 3, 2644, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5174, '513333', '色达县', '513300', 3, 2645, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5175, '513334', '理塘县', '513300', 3, 2646, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5176, '513335', '巴塘县', '513300', 3, 2647, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5177, '513336', '乡城县', '513300', 3, 2648, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5178, '513337', '稻城县', '513300', 3, 2649, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5179, '513338', '得荣县', '513300', 3, 2650, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5180, '513400', '凉山彝族自治州', '510000', 2, 2651, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5181, '513401', '西昌市', '513400', 3, 2652, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5182, '513402', '会理市', '513400', 3, 2653, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5183, '513422', '木里藏族自治县', '513400', 3, 2654, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5184, '513423', '盐源县', '513400', 3, 2655, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5185, '513424', '德昌县', '513400', 3, 2656, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5186, '513426', '会东县', '513400', 3, 2657, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5187, '513427', '宁南县', '513400', 3, 2658, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5188, '513428', '普格县', '513400', 3, 2659, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5189, '513429', '布拖县', '513400', 3, 2660, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5190, '513430', '金阳县', '513400', 3, 2661, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5191, '513431', '昭觉县', '513400', 3, 2662, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5192, '513432', '喜德县', '513400', 3, 2663, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5193, '513433', '冕宁县', '513400', 3, 2664, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5194, '513434', '越西县', '513400', 3, 2665, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5195, '513435', '甘洛县', '513400', 3, 2666, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5196, '513436', '美姑县', '513400', 3, 2667, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5197, '513437', '雷波县', '513400', 3, 2668, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5198, '520000', '贵州省', NULL, 1, 2669, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5199, '520100', '贵阳市', '520000', 2, 2670, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5200, '520102', '南明区', '520100', 3, 2671, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5201, '520103', '云岩区', '520100', 3, 2672, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5202, '520111', '花溪区', '520100', 3, 2673, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5203, '520112', '乌当区', '520100', 3, 2674, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5204, '520113', '白云区', '520100', 3, 2675, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5205, '520115', '观山湖区', '520100', 3, 2676, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5206, '520121', '开阳县', '520100', 3, 2677, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5207, '520122', '息烽县', '520100', 3, 2678, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5208, '520123', '修文县', '520100', 3, 2679, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5209, '520181', '清镇市', '520100', 3, 2680, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5210, '520200', '六盘水市', '520000', 2, 2681, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5211, '520201', '钟山区', '520200', 3, 2682, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5212, '520203', '六枝特区', '520200', 3, 2683, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5213, '520204', '水城区', '520200', 3, 2684, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5214, '520281', '盘州市', '520200', 3, 2685, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5215, '520300', '遵义市', '520000', 2, 2686, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5216, '520302', '红花岗区', '520300', 3, 2687, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5217, '520303', '汇川区', '520300', 3, 2688, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5218, '520304', '播州区', '520300', 3, 2689, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5219, '520322', '桐梓县', '520300', 3, 2690, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5220, '520323', '绥阳县', '520300', 3, 2691, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5221, '520324', '正安县', '520300', 3, 2692, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5222, '520325', '道真仡佬族苗族自治县', '520300', 3, 2693, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5223, '520326', '务川仡佬族苗族自治县', '520300', 3, 2694, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5224, '520327', '凤冈县', '520300', 3, 2695, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5225, '520328', '湄潭县', '520300', 3, 2696, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5226, '520329', '余庆县', '520300', 3, 2697, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5227, '520330', '习水县', '520300', 3, 2698, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5228, '520381', '赤水市', '520300', 3, 2699, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5229, '520382', '仁怀市', '520300', 3, 2700, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5230, '520400', '安顺市', '520000', 2, 2701, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5231, '520402', '西秀区', '520400', 3, 2702, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5232, '520403', '平坝区', '520400', 3, 2703, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5233, '520422', '普定县', '520400', 3, 2704, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5234, '520423', '镇宁布依族苗族自治县', '520400', 3, 2705, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5235, '520424', '关岭布依族苗族自治县', '520400', 3, 2706, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5236, '520425', '紫云苗族布依族自治县', '520400', 3, 2707, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5237, '520500', '毕节市', '520000', 2, 2708, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5238, '520502', '七星关区', '520500', 3, 2709, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5239, '520521', '大方县', '520500', 3, 2710, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5240, '520523', '金沙县', '520500', 3, 2711, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5241, '520524', '织金县', '520500', 3, 2712, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5242, '520525', '纳雍县', '520500', 3, 2713, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5243, '520526', '威宁彝族回族苗族自治县', '520500', 3, 2714, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5244, '520527', '赫章县', '520500', 3, 2715, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5245, '520581', '黔西市', '520500', 3, 2716, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5246, '520600', '铜仁市', '520000', 2, 2717, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5247, '520602', '碧江区', '520600', 3, 2718, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5248, '520603', '万山区', '520600', 3, 2719, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5249, '520621', '江口县', '520600', 3, 2720, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5250, '520622', '玉屏侗族自治县', '520600', 3, 2721, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5251, '520623', '石阡县', '520600', 3, 2722, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5252, '520624', '思南县', '520600', 3, 2723, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5253, '520625', '印江土家族苗族自治县', '520600', 3, 2724, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5254, '520626', '德江县', '520600', 3, 2725, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5255, '520627', '沿河土家族自治县', '520600', 3, 2726, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5256, '520628', '松桃苗族自治县', '520600', 3, 2727, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5257, '522300', '黔西南布依族苗族自治州', '520000', 2, 2728, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5258, '522301', '兴义市', '522300', 3, 2729, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5259, '522302', '兴仁市', '522300', 3, 2730, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5260, '522323', '普安县', '522300', 3, 2731, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5261, '522324', '晴隆县', '522300', 3, 2732, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5262, '522325', '贞丰县', '522300', 3, 2733, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5263, '522326', '望谟县', '522300', 3, 2734, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5264, '522327', '册亨县', '522300', 3, 2735, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5265, '522328', '安龙县', '522300', 3, 2736, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5266, '522600', '黔东南苗族侗族自治州', '520000', 2, 2737, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5267, '522601', '凯里市', '522600', 3, 2738, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5268, '522622', '黄平县', '522600', 3, 2739, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5269, '522623', '施秉县', '522600', 3, 2740, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5270, '522624', '三穗县', '522600', 3, 2741, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5271, '522625', '镇远县', '522600', 3, 2742, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5272, '522626', '岑巩县', '522600', 3, 2743, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5273, '522627', '天柱县', '522600', 3, 2744, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5274, '522628', '锦屏县', '522600', 3, 2745, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5275, '522629', '剑河县', '522600', 3, 2746, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5276, '522630', '台江县', '522600', 3, 2747, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5277, '522631', '黎平县', '522600', 3, 2748, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5278, '522632', '榕江县', '522600', 3, 2749, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5279, '522633', '从江县', '522600', 3, 2750, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5280, '522634', '雷山县', '522600', 3, 2751, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5281, '522635', '麻江县', '522600', 3, 2752, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5282, '522636', '丹寨县', '522600', 3, 2753, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5283, '522700', '黔南布依族苗族自治州', '520000', 2, 2754, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5284, '522701', '都匀市', '522700', 3, 2755, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5285, '522702', '福泉市', '522700', 3, 2756, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5286, '522722', '荔波县', '522700', 3, 2757, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5287, '522723', '贵定县', '522700', 3, 2758, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5288, '522725', '瓮安县', '522700', 3, 2759, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5289, '522726', '独山县', '522700', 3, 2760, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5290, '522727', '平塘县', '522700', 3, 2761, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5291, '522728', '罗甸县', '522700', 3, 2762, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5292, '522729', '长顺县', '522700', 3, 2763, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5293, '522730', '龙里县', '522700', 3, 2764, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5294, '522731', '惠水县', '522700', 3, 2765, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5295, '522732', '三都水族自治县', '522700', 3, 2766, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5296, '530000', '云南省', NULL, 1, 2767, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5297, '530100', '昆明市', '530000', 2, 2768, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5298, '530102', '五华区', '530100', 3, 2769, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5299, '530103', '盘龙区', '530100', 3, 2770, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5300, '530111', '官渡区', '530100', 3, 2771, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5301, '530112', '西山区', '530100', 3, 2772, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5302, '530113', '东川区', '530100', 3, 2773, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5303, '530114', '呈贡区', '530100', 3, 2774, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5304, '530115', '晋宁区', '530100', 3, 2775, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5305, '530124', '富民县', '530100', 3, 2776, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5306, '530125', '宜良县', '530100', 3, 2777, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5307, '530126', '石林彝族自治县', '530100', 3, 2778, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5308, '530127', '嵩明县', '530100', 3, 2779, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5309, '530128', '禄劝彝族苗族自治县', '530100', 3, 2780, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5310, '530129', '寻甸回族彝族自治县', '530100', 3, 2781, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5311, '530181', '安宁市', '530100', 3, 2782, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5312, '530300', '曲靖市', '530000', 2, 2783, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5313, '530302', '麒麟区', '530300', 3, 2784, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5314, '530303', '沾益区', '530300', 3, 2785, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5315, '530304', '马龙区', '530300', 3, 2786, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5316, '530322', '陆良县', '530300', 3, 2787, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5317, '530323', '师宗县', '530300', 3, 2788, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5318, '530324', '罗平县', '530300', 3, 2789, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5319, '530325', '富源县', '530300', 3, 2790, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5320, '530326', '会泽县', '530300', 3, 2791, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5321, '530381', '宣威市', '530300', 3, 2792, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5322, '530400', '玉溪市', '530000', 2, 2793, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5323, '530402', '红塔区', '530400', 3, 2794, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5324, '530403', '江川区', '530400', 3, 2795, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5325, '530423', '通海县', '530400', 3, 2796, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5326, '530424', '华宁县', '530400', 3, 2797, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5327, '530425', '易门县', '530400', 3, 2798, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5328, '530426', '峨山彝族自治县', '530400', 3, 2799, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5329, '530427', '新平彝族傣族自治县', '530400', 3, 2800, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5330, '530428', '元江哈尼族彝族傣族自治县', '530400', 3, 2801, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5331, '530481', '澄江市', '530400', 3, 2802, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5332, '530500', '保山市', '530000', 2, 2803, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5333, '530502', '隆阳区', '530500', 3, 2804, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5334, '530521', '施甸县', '530500', 3, 2805, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5335, '530523', '龙陵县', '530500', 3, 2806, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5336, '530524', '昌宁县', '530500', 3, 2807, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5337, '530581', '腾冲市', '530500', 3, 2808, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5338, '530600', '昭通市', '530000', 2, 2809, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5339, '530602', '昭阳区', '530600', 3, 2810, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5340, '530621', '鲁甸县', '530600', 3, 2811, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5341, '530622', '巧家县', '530600', 3, 2812, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5342, '530623', '盐津县', '530600', 3, 2813, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5343, '530624', '大关县', '530600', 3, 2814, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5344, '530625', '永善县', '530600', 3, 2815, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5345, '530626', '绥江县', '530600', 3, 2816, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5346, '530627', '镇雄县', '530600', 3, 2817, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5347, '530628', '彝良县', '530600', 3, 2818, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5348, '530629', '威信县', '530600', 3, 2819, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5349, '530681', '水富市', '530600', 3, 2820, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5350, '530700', '丽江市', '530000', 2, 2821, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5351, '530702', '古城区', '530700', 3, 2822, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5352, '530721', '玉龙纳西族自治县', '530700', 3, 2823, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5353, '530722', '永胜县', '530700', 3, 2824, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5354, '530723', '华坪县', '530700', 3, 2825, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5355, '530724', '宁蒗彝族自治县', '530700', 3, 2826, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5356, '530800', '普洱市', '530000', 2, 2827, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5357, '530802', '思茅区', '530800', 3, 2828, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5358, '530821', '宁洱哈尼族彝族自治县', '530800', 3, 2829, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5359, '530822', '墨江哈尼族自治县', '530800', 3, 2830, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5360, '530823', '景东彝族自治县', '530800', 3, 2831, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5361, '530824', '景谷傣族彝族自治县', '530800', 3, 2832, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5362, '530825', '镇沅彝族哈尼族拉祜族自治县', '530800', 3, 2833, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5363, '530826', '江城哈尼族彝族自治县', '530800', 3, 2834, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5364, '530827', '孟连傣族拉祜族佤族自治县', '530800', 3, 2835, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5365, '530828', '澜沧拉祜族自治县', '530800', 3, 2836, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5366, '530829', '西盟佤族自治县', '530800', 3, 2837, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5367, '530900', '临沧市', '530000', 2, 2838, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5368, '530902', '临翔区', '530900', 3, 2839, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5369, '530921', '凤庆县', '530900', 3, 2840, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5370, '530922', '云县', '530900', 3, 2841, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5371, '530923', '永德县', '530900', 3, 2842, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5372, '530924', '镇康县', '530900', 3, 2843, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5373, '530925', '双江拉祜族佤族布朗族傣族自治县', '530900', 3, 2844, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5374, '530926', '耿马傣族佤族自治县', '530900', 3, 2845, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5375, '530927', '沧源佤族自治县', '530900', 3, 2846, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5376, '532300', '楚雄彝族自治州', '530000', 2, 2847, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5377, '532301', '楚雄市', '532300', 3, 2848, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5378, '532302', '禄丰市', '532300', 3, 2849, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5379, '532322', '双柏县', '532300', 3, 2850, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5380, '532323', '牟定县', '532300', 3, 2851, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5381, '532324', '南华县', '532300', 3, 2852, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5382, '532325', '姚安县', '532300', 3, 2853, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5383, '532326', '大姚县', '532300', 3, 2854, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5384, '532327', '永仁县', '532300', 3, 2855, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5385, '532328', '元谋县', '532300', 3, 2856, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5386, '532329', '武定县', '532300', 3, 2857, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5387, '532500', '红河哈尼族彝族自治州', '530000', 2, 2858, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5388, '532501', '个旧市', '532500', 3, 2859, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5389, '532502', '开远市', '532500', 3, 2860, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5390, '532503', '蒙自市', '532500', 3, 2861, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5391, '532504', '弥勒市', '532500', 3, 2862, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5392, '532523', '屏边苗族自治县', '532500', 3, 2863, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5393, '532524', '建水县', '532500', 3, 2864, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5394, '532525', '石屏县', '532500', 3, 2865, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5395, '532527', '泸西县', '532500', 3, 2866, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5396, '532528', '元阳县', '532500', 3, 2867, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5397, '532529', '红河县', '532500', 3, 2868, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5398, '532530', '金平苗族瑶族傣族自治县', '532500', 3, 2869, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5399, '532531', '绿春县', '532500', 3, 2870, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5400, '532532', '河口瑶族自治县', '532500', 3, 2871, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5401, '532600', '文山壮族苗族自治州', '530000', 2, 2872, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5402, '532601', '文山市', '532600', 3, 2873, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5403, '532622', '砚山县', '532600', 3, 2874, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5404, '532623', '西畴县', '532600', 3, 2875, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5405, '532624', '麻栗坡县', '532600', 3, 2876, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5406, '532625', '马关县', '532600', 3, 2877, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5407, '532626', '丘北县', '532600', 3, 2878, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5408, '532627', '广南县', '532600', 3, 2879, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5409, '532628', '富宁县', '532600', 3, 2880, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5410, '532800', '西双版纳傣族自治州', '530000', 2, 2881, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5411, '532801', '景洪市', '532800', 3, 2882, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5412, '532822', '勐海县', '532800', 3, 2883, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5413, '532823', '勐腊县', '532800', 3, 2884, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5414, '532900', '大理白族自治州', '530000', 2, 2885, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5415, '532901', '大理市', '532900', 3, 2886, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5416, '532922', '漾濞彝族自治县', '532900', 3, 2887, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5417, '532923', '祥云县', '532900', 3, 2888, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5418, '532924', '宾川县', '532900', 3, 2889, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5419, '532925', '弥渡县', '532900', 3, 2890, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5420, '532926', '南涧彝族自治县', '532900', 3, 2891, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5421, '532927', '巍山彝族回族自治县', '532900', 3, 2892, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5422, '532928', '永平县', '532900', 3, 2893, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5423, '532929', '云龙县', '532900', 3, 2894, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5424, '532930', '洱源县', '532900', 3, 2895, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5425, '532931', '剑川县', '532900', 3, 2896, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5426, '532932', '鹤庆县', '532900', 3, 2897, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5427, '533100', '德宏傣族景颇族自治州', '530000', 2, 2898, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5428, '533102', '瑞丽市', '533100', 3, 2899, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5429, '533103', '芒市', '533100', 3, 2900, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5430, '533122', '梁河县', '533100', 3, 2901, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5431, '533123', '盈江县', '533100', 3, 2902, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5432, '533124', '陇川县', '533100', 3, 2903, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5433, '533300', '怒江傈僳族自治州', '530000', 2, 2904, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5434, '533301', '泸水市', '533300', 3, 2905, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5435, '533323', '福贡县', '533300', 3, 2906, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5436, '533324', '贡山独龙族怒族自治县', '533300', 3, 2907, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5437, '533325', '兰坪白族普米族自治县', '533300', 3, 2908, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5438, '533400', '迪庆藏族自治州', '530000', 2, 2909, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5439, '533401', '香格里拉市', '533400', 3, 2910, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5440, '533422', '德钦县', '533400', 3, 2911, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5441, '533423', '维西傈僳族自治县', '533400', 3, 2912, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5442, '540000', '西藏自治区', NULL, 1, 2913, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5443, '540100', '拉萨市', '540000', 2, 2914, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5444, '540102', '城关区', '540100', 3, 2915, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5445, '540103', '堆龙德庆区', '540100', 3, 2916, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5446, '540104', '达孜区', '540100', 3, 2917, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5447, '540121', '林周县', '540100', 3, 2918, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5448, '540122', '当雄县', '540100', 3, 2919, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5449, '540123', '尼木县', '540100', 3, 2920, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5450, '540124', '曲水县', '540100', 3, 2921, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5451, '540127', '墨竹工卡县', '540100', 3, 2922, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5452, '540171', '格尔木藏青工业园区', '540100', 3, 2923, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5453, '540172', '拉萨经济技术开发区', '540100', 3, 2924, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5454, '540173', '西藏文化旅游创意园区', '540100', 3, 2925, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5455, '540174', '达孜工业园区', '540100', 3, 2926, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5456, '540200', '日喀则市', '540000', 2, 2927, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5457, '540202', '桑珠孜区', '540200', 3, 2928, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5458, '540221', '南木林县', '540200', 3, 2929, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5459, '540222', '江孜县', '540200', 3, 2930, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5460, '540223', '定日县', '540200', 3, 2931, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5461, '540224', '萨迦县', '540200', 3, 2932, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5462, '540225', '拉孜县', '540200', 3, 2933, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5463, '540226', '昂仁县', '540200', 3, 2934, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5464, '540227', '谢通门县', '540200', 3, 2935, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5465, '540228', '白朗县', '540200', 3, 2936, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5466, '540229', '仁布县', '540200', 3, 2937, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5467, '540230', '康马县', '540200', 3, 2938, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5468, '540231', '定结县', '540200', 3, 2939, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5469, '540232', '仲巴县', '540200', 3, 2940, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5470, '540233', '亚东县', '540200', 3, 2941, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5471, '540234', '吉隆县', '540200', 3, 2942, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5472, '540235', '聂拉木县', '540200', 3, 2943, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5473, '540236', '萨嘎县', '540200', 3, 2944, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5474, '540237', '岗巴县', '540200', 3, 2945, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5475, '540300', '昌都市', '540000', 2, 2946, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5476, '540302', '卡若区', '540300', 3, 2947, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5477, '540321', '江达县', '540300', 3, 2948, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5478, '540322', '贡觉县', '540300', 3, 2949, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5479, '540323', '类乌齐县', '540300', 3, 2950, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5480, '540324', '丁青县', '540300', 3, 2951, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5481, '540325', '察雅县', '540300', 3, 2952, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5482, '540326', '八宿县', '540300', 3, 2953, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5483, '540327', '左贡县', '540300', 3, 2954, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5484, '540328', '芒康县', '540300', 3, 2955, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5485, '540329', '洛隆县', '540300', 3, 2956, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5486, '540330', '边坝县', '540300', 3, 2957, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5487, '540400', '林芝市', '540000', 2, 2958, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5488, '540402', '巴宜区', '540400', 3, 2959, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5489, '540421', '工布江达县', '540400', 3, 2960, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5490, '540423', '墨脱县', '540400', 3, 2961, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5491, '540424', '波密县', '540400', 3, 2962, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5492, '540425', '察隅县', '540400', 3, 2963, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5493, '540426', '朗县', '540400', 3, 2964, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5494, '540481', '米林市', '540400', 3, 2965, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5495, '540500', '山南市', '540000', 2, 2966, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5496, '540502', '乃东区', '540500', 3, 2967, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5497, '540521', '扎囊县', '540500', 3, 2968, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5498, '540522', '贡嘎县', '540500', 3, 2969, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5499, '540523', '桑日县', '540500', 3, 2970, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5500, '540524', '琼结县', '540500', 3, 2971, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5501, '540525', '曲松县', '540500', 3, 2972, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5502, '540526', '措美县', '540500', 3, 2973, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5503, '540527', '洛扎县', '540500', 3, 2974, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5504, '540528', '加查县', '540500', 3, 2975, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5505, '540529', '隆子县', '540500', 3, 2976, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5506, '540531', '浪卡子县', '540500', 3, 2977, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5507, '540581', '错那市', '540500', 3, 2978, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5508, '540600', '那曲市', '540000', 2, 2979, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5509, '540602', '色尼区', '540600', 3, 2980, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5510, '540621', '嘉黎县', '540600', 3, 2981, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5511, '540622', '比如县', '540600', 3, 2982, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5512, '540623', '聂荣县', '540600', 3, 2983, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5513, '540624', '安多县', '540600', 3, 2984, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5514, '540625', '申扎县', '540600', 3, 2985, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5515, '540626', '索县', '540600', 3, 2986, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5516, '540627', '班戈县', '540600', 3, 2987, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5517, '540628', '巴青县', '540600', 3, 2988, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5518, '540629', '尼玛县', '540600', 3, 2989, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5519, '540630', '双湖县', '540600', 3, 2990, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5520, '542500', '阿里地区', '540000', 2, 2991, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5521, '542521', '普兰县', '542500', 3, 2992, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5522, '542522', '札达县', '542500', 3, 2993, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5523, '542523', '噶尔县', '542500', 3, 2994, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5524, '542524', '日土县', '542500', 3, 2995, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5525, '542525', '革吉县', '542500', 3, 2996, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5526, '542526', '改则县', '542500', 3, 2997, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5527, '542527', '措勤县', '542500', 3, 2998, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5528, '610000', '陕西省', NULL, 1, 2999, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5529, '610100', '西安市', '610000', 2, 3000, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5530, '610102', '新城区', '610100', 3, 3001, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5531, '610103', '碑林区', '610100', 3, 3002, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5532, '610104', '莲湖区', '610100', 3, 3003, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5533, '610111', '灞桥区', '610100', 3, 3004, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5534, '610112', '未央区', '610100', 3, 3005, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5535, '610113', '雁塔区', '610100', 3, 3006, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5536, '610114', '阎良区', '610100', 3, 3007, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5537, '610115', '临潼区', '610100', 3, 3008, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5538, '610116', '长安区', '610100', 3, 3009, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5539, '610117', '高陵区', '610100', 3, 3010, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5540, '610118', '鄠邑区', '610100', 3, 3011, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5541, '610122', '蓝田县', '610100', 3, 3012, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5542, '610124', '周至县', '610100', 3, 3013, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5543, '610200', '铜川市', '610000', 2, 3014, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5544, '610202', '王益区', '610200', 3, 3015, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5545, '610203', '印台区', '610200', 3, 3016, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5546, '610204', '耀州区', '610200', 3, 3017, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5547, '610222', '宜君县', '610200', 3, 3018, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5548, '610300', '宝鸡市', '610000', 2, 3019, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5549, '610302', '渭滨区', '610300', 3, 3020, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5550, '610303', '金台区', '610300', 3, 3021, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5551, '610304', '陈仓区', '610300', 3, 3022, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5552, '610305', '凤翔区', '610300', 3, 3023, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5553, '610323', '岐山县', '610300', 3, 3024, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5554, '610324', '扶风县', '610300', 3, 3025, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5555, '610326', '眉县', '610300', 3, 3026, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5556, '610327', '陇县', '610300', 3, 3027, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5557, '610328', '千阳县', '610300', 3, 3028, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5558, '610329', '麟游县', '610300', 3, 3029, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5559, '610330', '凤县', '610300', 3, 3030, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5560, '610331', '太白县', '610300', 3, 3031, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5561, '610400', '咸阳市', '610000', 2, 3032, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5562, '610402', '秦都区', '610400', 3, 3033, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5563, '610403', '杨陵区', '610400', 3, 3034, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5564, '610404', '渭城区', '610400', 3, 3035, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5565, '610422', '三原县', '610400', 3, 3036, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5566, '610423', '泾阳县', '610400', 3, 3037, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5567, '610424', '乾县', '610400', 3, 3038, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5568, '610425', '礼泉县', '610400', 3, 3039, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5569, '610426', '永寿县', '610400', 3, 3040, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5570, '610428', '长武县', '610400', 3, 3041, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5571, '610429', '旬邑县', '610400', 3, 3042, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5572, '610430', '淳化县', '610400', 3, 3043, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5573, '610431', '武功县', '610400', 3, 3044, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5574, '610481', '兴平市', '610400', 3, 3045, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5575, '610482', '彬州市', '610400', 3, 3046, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5576, '610500', '渭南市', '610000', 2, 3047, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5577, '610502', '临渭区', '610500', 3, 3048, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5578, '610503', '华州区', '610500', 3, 3049, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5579, '610522', '潼关县', '610500', 3, 3050, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5580, '610523', '大荔县', '610500', 3, 3051, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5581, '610524', '合阳县', '610500', 3, 3052, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5582, '610525', '澄城县', '610500', 3, 3053, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5583, '610526', '蒲城县', '610500', 3, 3054, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5584, '610527', '白水县', '610500', 3, 3055, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5585, '610528', '富平县', '610500', 3, 3056, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5586, '610581', '韩城市', '610500', 3, 3057, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5587, '610582', '华阴市', '610500', 3, 3058, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5588, '610600', '延安市', '610000', 2, 3059, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5589, '610602', '宝塔区', '610600', 3, 3060, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5590, '610603', '安塞区', '610600', 3, 3061, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5591, '610621', '延长县', '610600', 3, 3062, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5592, '610622', '延川县', '610600', 3, 3063, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5593, '610625', '志丹县', '610600', 3, 3064, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5594, '610626', '吴起县', '610600', 3, 3065, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5595, '610627', '甘泉县', '610600', 3, 3066, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5596, '610628', '富县', '610600', 3, 3067, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5597, '610629', '洛川县', '610600', 3, 3068, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5598, '610630', '宜川县', '610600', 3, 3069, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5599, '610631', '黄龙县', '610600', 3, 3070, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5600, '610632', '黄陵县', '610600', 3, 3071, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5601, '610681', '子长市', '610600', 3, 3072, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5602, '610700', '汉中市', '610000', 2, 3073, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5603, '610702', '汉台区', '610700', 3, 3074, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5604, '610703', '南郑区', '610700', 3, 3075, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5605, '610722', '城固县', '610700', 3, 3076, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5606, '610723', '洋县', '610700', 3, 3077, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5607, '610724', '西乡县', '610700', 3, 3078, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5608, '610725', '勉县', '610700', 3, 3079, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5609, '610726', '宁强县', '610700', 3, 3080, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5610, '610727', '略阳县', '610700', 3, 3081, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5611, '610728', '镇巴县', '610700', 3, 3082, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5612, '610729', '留坝县', '610700', 3, 3083, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5613, '610730', '佛坪县', '610700', 3, 3084, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5614, '610800', '榆林市', '610000', 2, 3085, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5615, '610802', '榆阳区', '610800', 3, 3086, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5616, '610803', '横山区', '610800', 3, 3087, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5617, '610822', '府谷县', '610800', 3, 3088, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5618, '610824', '靖边县', '610800', 3, 3089, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5619, '610825', '定边县', '610800', 3, 3090, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5620, '610826', '绥德县', '610800', 3, 3091, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5621, '610827', '米脂县', '610800', 3, 3092, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5622, '610828', '佳县', '610800', 3, 3093, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5623, '610829', '吴堡县', '610800', 3, 3094, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5624, '610830', '清涧县', '610800', 3, 3095, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5625, '610831', '子洲县', '610800', 3, 3096, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5626, '610881', '神木市', '610800', 3, 3097, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5627, '610900', '安康市', '610000', 2, 3098, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5628, '610902', '汉滨区', '610900', 3, 3099, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5629, '610921', '汉阴县', '610900', 3, 3100, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5630, '610922', '石泉县', '610900', 3, 3101, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5631, '610923', '宁陕县', '610900', 3, 3102, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5632, '610924', '紫阳县', '610900', 3, 3103, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5633, '610925', '岚皋县', '610900', 3, 3104, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5634, '610926', '平利县', '610900', 3, 3105, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5635, '610927', '镇坪县', '610900', 3, 3106, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5636, '610929', '白河县', '610900', 3, 3107, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5637, '610981', '旬阳市', '610900', 3, 3108, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5638, '611000', '商洛市', '610000', 2, 3109, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5639, '611002', '商州区', '611000', 3, 3110, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5640, '611021', '洛南县', '611000', 3, 3111, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5641, '611022', '丹凤县', '611000', 3, 3112, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5642, '611023', '商南县', '611000', 3, 3113, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5643, '611024', '山阳县', '611000', 3, 3114, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5644, '611025', '镇安县', '611000', 3, 3115, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5645, '611026', '柞水县', '611000', 3, 3116, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5646, '620000', '甘肃省', NULL, 1, 3117, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5647, '620100', '兰州市', '620000', 2, 3118, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5648, '620102', '城关区', '620100', 3, 3119, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5649, '620103', '七里河区', '620100', 3, 3120, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5650, '620104', '西固区', '620100', 3, 3121, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5651, '620105', '安宁区', '620100', 3, 3122, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5652, '620111', '红古区', '620100', 3, 3123, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5653, '620121', '永登县', '620100', 3, 3124, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5654, '620122', '皋兰县', '620100', 3, 3125, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5655, '620123', '榆中县', '620100', 3, 3126, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5656, '620171', '兰州新区', '620100', 3, 3127, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5657, '620200', '嘉峪关市', '620000', 2, 3128, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5658, '620201001', '雄关街道', '620200', 3, 3129, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5659, '620201002', '钢城街道', '620200', 3, 3130, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5660, '620201100', '新城镇', '620200', 3, 3131, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5661, '620201101', '峪泉镇', '620200', 3, 3132, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5662, '620201102', '文殊镇', '620200', 3, 3133, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5663, '620300', '金昌市', '620000', 2, 3134, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5664, '620302', '金川区', '620300', 3, 3135, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5665, '620321', '永昌县', '620300', 3, 3136, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5666, '620400', '白银市', '620000', 2, 3137, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5667, '620402', '白银区', '620400', 3, 3138, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5668, '620403', '平川区', '620400', 3, 3139, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5669, '620421', '靖远县', '620400', 3, 3140, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5670, '620422', '会宁县', '620400', 3, 3141, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5671, '620423', '景泰县', '620400', 3, 3142, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5672, '620500', '天水市', '620000', 2, 3143, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5673, '620502', '秦州区', '620500', 3, 3144, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5674, '620503', '麦积区', '620500', 3, 3145, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5675, '620521', '清水县', '620500', 3, 3146, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5676, '620522', '秦安县', '620500', 3, 3147, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5677, '620523', '甘谷县', '620500', 3, 3148, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5678, '620524', '武山县', '620500', 3, 3149, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5679, '620525', '张家川回族自治县', '620500', 3, 3150, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5680, '620600', '武威市', '620000', 2, 3151, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5681, '620602', '凉州区', '620600', 3, 3152, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5682, '620621', '民勤县', '620600', 3, 3153, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5683, '620622', '古浪县', '620600', 3, 3154, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5684, '620623', '天祝藏族自治县', '620600', 3, 3155, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5685, '620700', '张掖市', '620000', 2, 3156, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5686, '620702', '甘州区', '620700', 3, 3157, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5687, '620721', '肃南裕固族自治县', '620700', 3, 3158, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5688, '620722', '民乐县', '620700', 3, 3159, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5689, '620723', '临泽县', '620700', 3, 3160, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5690, '620724', '高台县', '620700', 3, 3161, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5691, '620725', '山丹县', '620700', 3, 3162, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5692, '620800', '平凉市', '620000', 2, 3163, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5693, '620802', '崆峒区', '620800', 3, 3164, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5694, '620821', '泾川县', '620800', 3, 3165, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5695, '620822', '灵台县', '620800', 3, 3166, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5696, '620823', '崇信县', '620800', 3, 3167, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5697, '620825', '庄浪县', '620800', 3, 3168, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5698, '620826', '静宁县', '620800', 3, 3169, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5699, '620881', '华亭市', '620800', 3, 3170, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5700, '620900', '酒泉市', '620000', 2, 3171, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5701, '620902', '肃州区', '620900', 3, 3172, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5702, '620921', '金塔县', '620900', 3, 3173, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5703, '620922', '瓜州县', '620900', 3, 3174, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5704, '620923', '肃北蒙古族自治县', '620900', 3, 3175, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5705, '620924', '阿克塞哈萨克族自治县', '620900', 3, 3176, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5706, '620981', '玉门市', '620900', 3, 3177, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5707, '620982', '敦煌市', '620900', 3, 3178, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5708, '621000', '庆阳市', '620000', 2, 3179, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5709, '621002', '西峰区', '621000', 3, 3180, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5710, '621021', '庆城县', '621000', 3, 3181, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5711, '621022', '环县', '621000', 3, 3182, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5712, '621023', '华池县', '621000', 3, 3183, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5713, '621024', '合水县', '621000', 3, 3184, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5714, '621025', '正宁县', '621000', 3, 3185, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5715, '621026', '宁县', '621000', 3, 3186, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5716, '621027', '镇原县', '621000', 3, 3187, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5717, '621100', '定西市', '620000', 2, 3188, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5718, '621102', '安定区', '621100', 3, 3189, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5719, '621121', '通渭县', '621100', 3, 3190, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5720, '621122', '陇西县', '621100', 3, 3191, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5721, '621123', '渭源县', '621100', 3, 3192, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5722, '621124', '临洮县', '621100', 3, 3193, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5723, '621125', '漳县', '621100', 3, 3194, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5724, '621126', '岷县', '621100', 3, 3195, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5725, '621200', '陇南市', '620000', 2, 3196, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5726, '621202', '武都区', '621200', 3, 3197, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5727, '621221', '成县', '621200', 3, 3198, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5728, '621222', '文县', '621200', 3, 3199, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5729, '621223', '宕昌县', '621200', 3, 3200, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5730, '621224', '康县', '621200', 3, 3201, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5731, '621225', '西和县', '621200', 3, 3202, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5732, '621226', '礼县', '621200', 3, 3203, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5733, '621227', '徽县', '621200', 3, 3204, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5734, '621228', '两当县', '621200', 3, 3205, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5735, '622900', '临夏回族自治州', '620000', 2, 3206, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5736, '622901', '临夏市', '622900', 3, 3207, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5737, '622921', '临夏县', '622900', 3, 3208, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5738, '622922', '康乐县', '622900', 3, 3209, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5739, '622923', '永靖县', '622900', 3, 3210, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5740, '622924', '广河县', '622900', 3, 3211, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5741, '622925', '和政县', '622900', 3, 3212, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5742, '622926', '东乡族自治县', '622900', 3, 3213, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5743, '622927', '积石山保安族东乡族撒拉族自治县', '622900', 3, 3214, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5744, '623000', '甘南藏族自治州', '620000', 2, 3215, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5745, '623001', '合作市', '623000', 3, 3216, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5746, '623021', '临潭县', '623000', 3, 3217, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5747, '623022', '卓尼县', '623000', 3, 3218, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5748, '623023', '舟曲县', '623000', 3, 3219, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5749, '623024', '迭部县', '623000', 3, 3220, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5750, '623025', '玛曲县', '623000', 3, 3221, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5751, '623026', '碌曲县', '623000', 3, 3222, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5752, '623027', '夏河县', '623000', 3, 3223, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5753, '630000', '青海省', NULL, 1, 3224, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5754, '630100', '西宁市', '630000', 2, 3225, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5755, '630102', '城东区', '630100', 3, 3226, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5756, '630103', '城中区', '630100', 3, 3227, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5757, '630104', '城西区', '630100', 3, 3228, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5758, '630105', '城北区', '630100', 3, 3229, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5759, '630106', '湟中区', '630100', 3, 3230, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5760, '630121', '大通回族土族自治县', '630100', 3, 3231, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5761, '630123', '湟源县', '630100', 3, 3232, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5762, '630200', '海东市', '630000', 2, 3233, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5763, '630202', '乐都区', '630200', 3, 3234, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5764, '630203', '平安区', '630200', 3, 3235, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5765, '630222', '民和回族土族自治县', '630200', 3, 3236, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5766, '630223', '互助土族自治县', '630200', 3, 3237, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5767, '630224', '化隆回族自治县', '630200', 3, 3238, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5768, '630225', '循化撒拉族自治县', '630200', 3, 3239, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5769, '632200', '海北藏族自治州', '630000', 2, 3240, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5770, '632221', '门源回族自治县', '632200', 3, 3241, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5771, '632222', '祁连县', '632200', 3, 3242, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5772, '632223', '海晏县', '632200', 3, 3243, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5773, '632224', '刚察县', '632200', 3, 3244, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5774, '632300', '黄南藏族自治州', '630000', 2, 3245, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5775, '632301', '同仁市', '632300', 3, 3246, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5776, '632322', '尖扎县', '632300', 3, 3247, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5777, '632323', '泽库县', '632300', 3, 3248, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5778, '632324', '河南蒙古族自治县', '632300', 3, 3249, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5779, '632500', '海南藏族自治州', '630000', 2, 3250, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5780, '632521', '共和县', '632500', 3, 3251, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5781, '632522', '同德县', '632500', 3, 3252, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5782, '632523', '贵德县', '632500', 3, 3253, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5783, '632524', '兴海县', '632500', 3, 3254, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5784, '632525', '贵南县', '632500', 3, 3255, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5785, '632600', '果洛藏族自治州', '630000', 2, 3256, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5786, '632621', '玛沁县', '632600', 3, 3257, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5787, '632622', '班玛县', '632600', 3, 3258, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5788, '632623', '甘德县', '632600', 3, 3259, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5789, '632624', '达日县', '632600', 3, 3260, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5790, '632625', '久治县', '632600', 3, 3261, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5791, '632626', '玛多县', '632600', 3, 3262, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5792, '632700', '玉树藏族自治州', '630000', 2, 3263, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5793, '632701', '玉树市', '632700', 3, 3264, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5794, '632722', '杂多县', '632700', 3, 3265, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5795, '632723', '称多县', '632700', 3, 3266, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5796, '632724', '治多县', '632700', 3, 3267, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5797, '632725', '囊谦县', '632700', 3, 3268, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5798, '632726', '曲麻莱县', '632700', 3, 3269, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5799, '632800', '海西蒙古族藏族自治州', '630000', 2, 3270, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5800, '632801', '格尔木市', '632800', 3, 3271, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5801, '632802', '德令哈市', '632800', 3, 3272, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5802, '632803', '茫崖市', '632800', 3, 3273, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5803, '632821', '乌兰县', '632800', 3, 3274, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5804, '632822', '都兰县', '632800', 3, 3275, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5805, '632823', '天峻县', '632800', 3, 3276, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5806, '632857', '大柴旦行政委员会', '632800', 3, 3277, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5807, '640000', '宁夏回族自治区', NULL, 1, 3278, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5808, '640100', '银川市', '640000', 2, 3279, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5809, '640104', '兴庆区', '640100', 3, 3280, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5810, '640105', '西夏区', '640100', 3, 3281, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5811, '640106', '金凤区', '640100', 3, 3282, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5812, '640121', '永宁县', '640100', 3, 3283, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5813, '640122', '贺兰县', '640100', 3, 3284, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5814, '640181', '灵武市', '640100', 3, 3285, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5815, '640200', '石嘴山市', '640000', 2, 3286, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5816, '640202', '大武口区', '640200', 3, 3287, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5817, '640205', '惠农区', '640200', 3, 3288, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5818, '640221', '平罗县', '640200', 3, 3289, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5819, '640300', '吴忠市', '640000', 2, 3290, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5820, '640302', '利通区', '640300', 3, 3291, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5821, '640303', '红寺堡区', '640300', 3, 3292, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5822, '640323', '盐池县', '640300', 3, 3293, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5823, '640324', '同心县', '640300', 3, 3294, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5824, '640381', '青铜峡市', '640300', 3, 3295, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5825, '640400', '固原市', '640000', 2, 3296, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5826, '640402', '原州区', '640400', 3, 3297, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5827, '640422', '西吉县', '640400', 3, 3298, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5828, '640423', '隆德县', '640400', 3, 3299, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5829, '640424', '泾源县', '640400', 3, 3300, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5830, '640425', '彭阳县', '640400', 3, 3301, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5831, '640500', '中卫市', '640000', 2, 3302, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5832, '640502', '沙坡头区', '640500', 3, 3303, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5833, '640521', '中宁县', '640500', 3, 3304, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5834, '640522', '海原县', '640500', 3, 3305, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5835, '650000', '新疆维吾尔自治区', NULL, 1, 3306, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5836, '650100', '乌鲁木齐市', '650000', 2, 3307, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5837, '650102', '天山区', '650100', 3, 3308, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5838, '650103', '沙依巴克区', '650100', 3, 3309, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5839, '650104', '新市区', '650100', 3, 3310, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5840, '650105', '水磨沟区', '650100', 3, 3311, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5841, '650106', '头屯河区', '650100', 3, 3312, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5842, '650107', '达坂城区', '650100', 3, 3313, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5843, '650109', '米东区', '650100', 3, 3314, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5844, '650121', '乌鲁木齐县', '650100', 3, 3315, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5845, '650200', '克拉玛依市', '650000', 2, 3316, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5846, '650202', '独山子区', '650200', 3, 3317, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5847, '650203', '克拉玛依区', '650200', 3, 3318, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5848, '650204', '白碱滩区', '650200', 3, 3319, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5849, '650205', '乌尔禾区', '650200', 3, 3320, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5850, '650400', '吐鲁番市', '650000', 2, 3321, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5851, '650402', '高昌区', '650400', 3, 3322, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5852, '650421', '鄯善县', '650400', 3, 3323, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5853, '650422', '托克逊县', '650400', 3, 3324, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5854, '650500', '哈密市', '650000', 2, 3325, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5855, '650502', '伊州区', '650500', 3, 3326, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5856, '650521', '巴里坤哈萨克自治县', '650500', 3, 3327, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5857, '650522', '伊吾县', '650500', 3, 3328, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5858, '652300', '昌吉回族自治州', '650000', 2, 3329, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5859, '652301', '昌吉市', '652300', 3, 3330, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5860, '652302', '阜康市', '652300', 3, 3331, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5861, '652323', '呼图壁县', '652300', 3, 3332, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5862, '652324', '玛纳斯县', '652300', 3, 3333, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5863, '652325', '奇台县', '652300', 3, 3334, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5864, '652327', '吉木萨尔县', '652300', 3, 3335, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5865, '652328', '木垒哈萨克自治县', '652300', 3, 3336, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5866, '652700', '博尔塔拉蒙古自治州', '650000', 2, 3337, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5867, '652701', '博乐市', '652700', 3, 3338, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5868, '652702', '阿拉山口市', '652700', 3, 3339, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5869, '652722', '精河县', '652700', 3, 3340, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5870, '652723', '温泉县', '652700', 3, 3341, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5871, '652800', '巴音郭楞蒙古自治州', '650000', 2, 3342, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5872, '652801', '库尔勒市', '652800', 3, 3343, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5873, '652822', '轮台县', '652800', 3, 3344, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5874, '652823', '尉犁县', '652800', 3, 3345, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5875, '652824', '若羌县', '652800', 3, 3346, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5876, '652825', '且末县', '652800', 3, 3347, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5877, '652826', '焉耆回族自治县', '652800', 3, 3348, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5878, '652827', '和静县', '652800', 3, 3349, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5879, '652828', '和硕县', '652800', 3, 3350, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5880, '652829', '博湖县', '652800', 3, 3351, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5881, '652900', '阿克苏地区', '650000', 2, 3352, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5882, '652901', '阿克苏市', '652900', 3, 3353, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5883, '652902', '库车市', '652900', 3, 3354, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5884, '652922', '温宿县', '652900', 3, 3355, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5885, '652924', '沙雅县', '652900', 3, 3356, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5886, '652925', '新和县', '652900', 3, 3357, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5887, '652926', '拜城县', '652900', 3, 3358, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5888, '652927', '乌什县', '652900', 3, 3359, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5889, '652928', '阿瓦提县', '652900', 3, 3360, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5890, '652929', '柯坪县', '652900', 3, 3361, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5891, '653000', '克孜勒苏柯尔克孜自治州', '650000', 2, 3362, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5892, '653001', '阿图什市', '653000', 3, 3363, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5893, '653022', '阿克陶县', '653000', 3, 3364, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5894, '653023', '阿合奇县', '653000', 3, 3365, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5895, '653024', '乌恰县', '653000', 3, 3366, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5896, '653100', '喀什地区', '650000', 2, 3367, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5897, '653101', '喀什市', '653100', 3, 3368, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5898, '653121', '疏附县', '653100', 3, 3369, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5899, '653122', '疏勒县', '653100', 3, 3370, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5900, '653123', '英吉沙县', '653100', 3, 3371, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5901, '653124', '泽普县', '653100', 3, 3372, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5902, '653125', '莎车县', '653100', 3, 3373, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5903, '653126', '叶城县', '653100', 3, 3374, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5904, '653127', '麦盖提县', '653100', 3, 3375, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5905, '653128', '岳普湖县', '653100', 3, 3376, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5906, '653129', '伽师县', '653100', 3, 3377, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5907, '653130', '巴楚县', '653100', 3, 3378, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5908, '653131', '塔什库尔干塔吉克自治县', '653100', 3, 3379, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5909, '653200', '和田地区', '650000', 2, 3380, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5910, '653201', '和田市', '653200', 3, 3381, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5911, '653221', '和田县', '653200', 3, 3382, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5912, '653222', '墨玉县', '653200', 3, 3383, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5913, '653223', '皮山县', '653200', 3, 3384, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5914, '653224', '洛浦县', '653200', 3, 3385, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5915, '653225', '策勒县', '653200', 3, 3386, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5916, '653226', '于田县', '653200', 3, 3387, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5917, '653227', '民丰县', '653200', 3, 3388, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5918, '654000', '伊犁哈萨克自治州', '650000', 2, 3389, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5919, '654002', '伊宁市', '654000', 3, 3390, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5920, '654003', '奎屯市', '654000', 3, 3391, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5921, '654004', '霍尔果斯市', '654000', 3, 3392, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5922, '654021', '伊宁县', '654000', 3, 3393, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5923, '654022', '察布查尔锡伯自治县', '654000', 3, 3394, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5924, '654023', '霍城县', '654000', 3, 3395, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5925, '654024', '巩留县', '654000', 3, 3396, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5926, '654025', '新源县', '654000', 3, 3397, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5927, '654026', '昭苏县', '654000', 3, 3398, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5928, '654027', '特克斯县', '654000', 3, 3399, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5929, '654028', '尼勒克县', '654000', 3, 3400, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5930, '654200', '塔城地区', '650000', 2, 3401, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5931, '654201', '塔城市', '654200', 3, 3402, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5932, '654202', '乌苏市', '654200', 3, 3403, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5933, '654203', '沙湾市', '654200', 3, 3404, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5934, '654221', '额敏县', '654200', 3, 3405, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5935, '654224', '托里县', '654200', 3, 3406, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5936, '654225', '裕民县', '654200', 3, 3407, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5937, '654226', '和布克赛尔蒙古自治县', '654200', 3, 3408, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5938, '654300', '阿勒泰地区', '650000', 2, 3409, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5939, '654301', '阿勒泰市', '654300', 3, 3410, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5940, '654321', '布尔津县', '654300', 3, 3411, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5941, '654322', '富蕴县', '654300', 3, 3412, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5942, '654323', '福海县', '654300', 3, 3413, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5943, '654324', '哈巴河县', '654300', 3, 3414, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5944, '654325', '青河县', '654300', 3, 3415, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5945, '654326', '吉木乃县', '654300', 3, 3416, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5946, '659000', '自治区直辖县级行政区划', '650000', 2, 3417, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5947, '659001', '石河子市', '659000', 3, 3418, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5948, '659002', '阿拉尔市', '659000', 3, 3419, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5949, '659003', '图木舒克市', '659000', 3, 3420, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5950, '659004', '五家渠市', '659000', 3, 3421, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5951, '659005', '北屯市', '659000', 3, 3422, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5952, '659006', '铁门关市', '659000', 3, 3423, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5953, '659007', '双河市', '659000', 3, 3424, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5954, '659008', '可克达拉市', '659000', 3, 3425, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5955, '659009', '昆玉市', '659000', 3, 3426, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5956, '659010', '胡杨河市', '659000', 3, 3427, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5957, '659011', '新星市', '659000', 3, 3428, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5958, '659012', '白杨市', '659000', 3, 3429, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5959, '810000', '香港特别行政区', NULL, 1, 3430, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5960, '810100', '香港', '810000', 2, 3431, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5961, '810101', '中西区', '810100', 3, 3432, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5962, '810102', '湾仔区', '810100', 3, 3433, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5963, '810103', '东区', '810100', 3, 3434, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5964, '810104', '南区', '810100', 3, 3435, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5965, '820000', '澳门特别行政区', NULL, 1, 3436, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5966, '820100', '澳门', '820000', 2, 3437, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5967, '820101', '花地玛堂区', '820100', 3, 3438, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5968, '820102', '花王堂区', '820100', 3, 3439, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5969, '820103', '望德堂区', '820100', 3, 3440, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5970, '820104', '大堂区', '820100', 3, 3441, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5971, '710000', '台湾省', NULL, 1, 3442, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5972, '710100', '台北市', '710000', 2, 3443, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5973, '710101', '中正区', '710100', 3, 3444, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5974, '710102', '大同区', '710100', 3, 3445, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5975, '710103', '中山区', '710100', 3, 3446, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');
INSERT INTO `region_dict` VALUES (5976, '710104', '松山区', '710100', 3, 3447, 1, '2026-08-31 17:29:51', '2026-08-31 17:29:51');

-- ----------------------------
-- Table structure for relative_binding
-- ----------------------------
DROP TABLE IF EXISTS `relative_binding`;
CREATE TABLE `relative_binding`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '绑定ID',
  `binding_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '绑定编码（业务键）',
  `applicant_user_id` bigint(20) NOT NULL COMMENT '申请人用户ID（查看方）',
  `target_user_id` bigint(20) NOT NULL COMMENT '被绑定用户ID（数据方）',
  `relation` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关系称谓',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态：0待确认 1已确认 2已拒绝 3已解绑',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_binding_code`(`binding_code`) USING BTREE,
  INDEX `idx_applicant`(`applicant_user_id`) USING BTREE,
  INDEX `idx_target`(`target_user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '家属绑定关系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of relative_binding
-- ----------------------------

-- ----------------------------
-- Table structure for repair_order
-- ----------------------------
DROP TABLE IF EXISTS `repair_order`;
CREATE TABLE `repair_order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '工单ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '报修单号（业务键）',
  `user_id` bigint(20) NOT NULL COMMENT '报修用户ID',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '报修人姓名',
  `user_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '报修人手机号',
  `repair_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '报修类型：水电/门窗/电梯/其他',
  `location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '报修位置',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '问题描述',
  `images` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '现场照片JSON数组',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系电话',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '工单状态：1待处理 2处理中 3已完成',
  `handler_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '处理人姓名',
  `handle_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '处理备注',
  `handle_time` datetime(0) NULL DEFAULT NULL COMMENT '处理完成时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_repair_type`(`repair_type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '社区报修工单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of repair_order
-- ----------------------------

-- ----------------------------
-- Table structure for risk
-- ----------------------------
DROP TABLE IF EXISTS `risk`;
CREATE TABLE `risk`  (
  `risk_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '风险记录',
  `risk_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '风险类型（1ip属地风险 2动态评价风险 3聊天风险）',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '触犯原因',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`risk_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 150 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of risk
-- ----------------------------

-- ----------------------------
-- Table structure for robot
-- ----------------------------
DROP TABLE IF EXISTS `robot`;
CREATE TABLE `robot`  (
  `id` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '机器人',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `img_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片',
  `status` int(10) NULL DEFAULT NULL COMMENT '状态',
  `time` varchar(29) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of robot
-- ----------------------------

-- ----------------------------
-- Table structure for room
-- ----------------------------
DROP TABLE IF EXISTS `room`;
CREATE TABLE `room`  (
  `room_id` int(11) NOT NULL COMMENT '房间id',
  `room_no` int(11) NULL DEFAULT NULL COMMENT '房间编号',
  `room_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '房间名称',
  `room_img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '房间图片',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `announcement` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '房间公告',
  `playing_method` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '游戏玩法',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态 1开启 2关闭',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`room_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of room
-- ----------------------------

-- ----------------------------
-- Table structure for room_chat
-- ----------------------------
DROP TABLE IF EXISTS `room_chat`;
CREATE TABLE `room_chat`  (
  `room_chat_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '房间聊天记录id',
  `content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '内容',
  `message_type` int(11) NULL DEFAULT NULL COMMENT '类型类型 1文字 2图片  3语音 4表情包  5礼物  6订单',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `voice_length` int(11) NULL DEFAULT NULL COMMENT '语音时长',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`room_chat_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of room_chat
-- ----------------------------

-- ----------------------------
-- Table structure for room_user
-- ----------------------------
DROP TABLE IF EXISTS `room_user`;
CREATE TABLE `room_user`  (
  `room_user_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '房间人列表',
  `room_id` int(11) NULL DEFAULT NULL COMMENT '房间id',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `is_seat` int(11) NULL DEFAULT NULL COMMENT '是否上麦 1是',
  `seat_no` int(11) NULL DEFAULT NULL COMMENT '上麦编号',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态 1在线 2离开',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`room_user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of room_user
-- ----------------------------

-- ----------------------------
-- Table structure for schedule_job
-- ----------------------------
DROP TABLE IF EXISTS `schedule_job`;
CREATE TABLE `schedule_job`  (
  `job_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务id',
  `bean_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'spring bean名称',
  `params` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参数',
  `cron_expression` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'cron表达式',
  `status` tinyint(4) NULL DEFAULT NULL COMMENT '任务状态  0：正常  1：暂停',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`job_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '定时任务' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of schedule_job
-- ----------------------------

-- ----------------------------
-- Table structure for schedule_job_log
-- ----------------------------
DROP TABLE IF EXISTS `schedule_job_log`;
CREATE TABLE `schedule_job_log`  (
  `log_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务日志id',
  `job_id` bigint(20) NOT NULL COMMENT '任务id',
  `bean_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'spring bean名称',
  `params` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '参数',
  `status` tinyint(4) NOT NULL COMMENT '任务状态    0：成功    1：失败',
  `error` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '失败信息',
  `times` int(11) NOT NULL COMMENT '耗时(单位：毫秒)',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`log_id`) USING BTREE,
  INDEX `job_id`(`job_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4200 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '定时任务日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of schedule_job_log
-- ----------------------------

-- ----------------------------
-- Table structure for search
-- ----------------------------
DROP TABLE IF EXISTS `search`;
CREATE TABLE `search`  (
  `search_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '搜索id',
  `search_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '搜索名称',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`search_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7618 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of search
-- ----------------------------

-- ----------------------------
-- Table structure for self_coupon
-- ----------------------------
DROP TABLE IF EXISTS `self_coupon`;
CREATE TABLE `self_coupon`  (
  `coupon_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券id',
  `coupon_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '优惠券名称',
  `create_time` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `goods_ids` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商品ids(多个)',
  `goods_images` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商品图片(多个)',
  `less_money` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '优惠券面值',
  `min_money` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '优惠券最低消费',
  `sort` int(11) NULL DEFAULT NULL COMMENT '排序',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态（1开启 2关闭）',
  `type` int(11) NULL DEFAULT NULL COMMENT '充值金额',
  `valid_day` int(11) NULL DEFAULT NULL COMMENT '优惠券有效期限(天)',
  PRIMARY KEY (`coupon_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '优惠券规则' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of self_coupon
-- ----------------------------

-- ----------------------------
-- Table structure for self_coupon_issue
-- ----------------------------
DROP TABLE IF EXISTS `self_coupon_issue`;
CREATE TABLE `self_coupon_issue`  (
  `coupon_issue_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券发布id',
  `coupon_id` bigint(20) NULL DEFAULT NULL COMMENT '优惠券id',
  `coupon_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '优惠券名称',
  `create_time` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `end_time` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '领券结束时间',
  `goods_ids` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商品ids(多个)',
  `is_limit` int(11) NULL DEFAULT NULL COMMENT '是否限量（1限量 2不限量）',
  `issue_number` int(11) NULL DEFAULT NULL COMMENT '发布数量',
  `remain_number` int(11) NULL DEFAULT NULL COMMENT '剩余数量',
  `start_time` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '领取开启时间',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态（1开启 2关闭）',
  `type` int(11) NULL DEFAULT NULL COMMENT '优惠券类型（1通用券 2商品券）',
  PRIMARY KEY (`coupon_issue_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '优惠券发布' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of self_coupon_issue
-- ----------------------------

-- ----------------------------
-- Table structure for self_coupon_user
-- ----------------------------
DROP TABLE IF EXISTS `self_coupon_user`;
CREATE TABLE `self_coupon_user`  (
  `coupon_user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券用户id',
  `coupon_id` bigint(20) NULL DEFAULT NULL COMMENT '优惠券id',
  `coupon_issue_id` bigint(20) NULL DEFAULT NULL COMMENT '优惠券发布id',
  `coupon_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '优惠券名称',
  `create_time` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '领取时间',
  `failure_time` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '失效时间',
  `goods_ids` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商品id',
  `less_money` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '优惠券面值',
  `min_money` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '优惠券最低消费',
  `nick_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态（1未使用 2已使用 3已过期）',
  `type` int(11) NULL DEFAULT NULL COMMENT '优惠券类型（1通用券 2商品券）',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`coupon_user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6005 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '优惠券领取记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of self_coupon_user
-- ----------------------------

-- ----------------------------
-- Table structure for service_booking
-- ----------------------------
DROP TABLE IF EXISTS `service_booking`;
CREATE TABLE `service_booking`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `booking_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '预约单号（业务键）',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '关联商城订单号',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户姓名',
  `user_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户手机号',
  `service_id` bigint(20) NOT NULL COMMENT '服务项目ID',
  `service_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '服务编码（冗余）',
  `service_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '服务名称（冗余）',
  `slot_id` bigint(20) NOT NULL COMMENT '时段ID',
  `slot_label` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '时段文案（冗余）',
  `book_date` date NOT NULL COMMENT '预约日期',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `contact_address` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上门地址',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1待支付 2待派单 3已派单 5服务中 4已完成 0已取消',
  `staff_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '指派服务人员姓名',
  `staff_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '指派服务人员电话',
  `staff_user_id` bigint(20) NULL DEFAULT NULL COMMENT '指派上门员用户ID',
  `dispatch_time` datetime(0) NULL DEFAULT NULL COMMENT '派单时间',
  `complete_time` datetime(0) NULL DEFAULT NULL COMMENT '完成时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户备注',
  `review_score` tinyint(4) NULL DEFAULT NULL COMMENT '用户评分1-5',
  `review_content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评价内容',
  `review_time` datetime(0) NULL DEFAULT NULL COMMENT '评价时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_booking_no`(`booking_no`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_service_code`(`service_code`) USING BTREE,
  INDEX `idx_book_date`(`book_date`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_staff_user_id`(`staff_user_id`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '上门服务预约' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service_booking
-- ----------------------------

-- ----------------------------
-- Table structure for service_item
-- ----------------------------
DROP TABLE IF EXISTS `service_item`;
CREATE TABLE `service_item`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '服务项目ID',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `service_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '服务编码（业务键）',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '服务名称',
  `icon` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标URL',
  `price` decimal(10, 2) NOT NULL COMMENT '单价',
  `unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'h' COMMENT '计费单位：h小时 次',
  `duration_hours` int(11) NOT NULL DEFAULT 2 COMMENT '默认服务时长（小时）',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '服务说明',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '上架状态：1上架 0下架',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_service_code`(`service_code`) USING BTREE,
  INDEX `idx_name`(`name`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '上门服务项目' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service_item
-- ----------------------------

-- ----------------------------
-- Table structure for service_time_slot
-- ----------------------------
DROP TABLE IF EXISTS `service_time_slot`;
CREATE TABLE `service_time_slot`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '时段ID',
  `slot_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '时段编码（业务键）',
  `time_label` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '时段文案，如09:00-11:00',
  `start_time` time(0) NOT NULL COMMENT '开始时间',
  `end_time` time(0) NOT NULL COMMENT '结束时间',
  `max_capacity` int(11) NOT NULL DEFAULT 5 COMMENT '每时段最大预约数',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_slot_code`(`slot_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '上门服务时段配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service_time_slot
-- ----------------------------

-- ----------------------------
-- Table structure for sms_template
-- ----------------------------
DROP TABLE IF EXISTS `sms_template`;
CREATE TABLE `sms_template`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `biz_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '业务标识 例如: login register',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '模板内容',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '短信模板' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sms_template
-- ----------------------------
INSERT INTO `sms_template` VALUES (1, 'login', '【%s】验证码：%s,此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息。', '2025-07-09 13:12:39', '2025-12-29 14:51:15');
INSERT INTO `sms_template` VALUES (2, 'register', '【%s】验证码：%s,此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息。', '2025-07-09 13:13:21', '2025-12-29 14:51:18');
INSERT INTO `sms_template` VALUES (3, 'common', '【%s】验证码：%s,此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息。', '2025-07-09 13:14:02', '2026-08-28 09:47:29');

-- ----------------------------
-- Table structure for symptom_tag
-- ----------------------------
DROP TABLE IF EXISTS `symptom_tag`;
CREATE TABLE `symptom_tag`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '标签ID',
  `tag_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标签编码（业务键）',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '症状名称',
  `category` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'common' COMMENT '分类：common/respiratory/digestive 等',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序（升序）',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1启用 2停用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_tag_code`(`tag_code`) USING BTREE,
  INDEX `idx_name`(`name`) USING BTREE,
  INDEX `idx_status_sort`(`status`, `sort_order`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '症状标签库' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of symptom_tag
-- ----------------------------
INSERT INTO `symptom_tag` VALUES (1, 'ST001', '头痛', 'common', 1, 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `symptom_tag` VALUES (2, 'ST002', '发烧', 'common', 2, 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `symptom_tag` VALUES (3, 'ST003', '咳嗽', 'respiratory', 3, 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `symptom_tag` VALUES (4, 'ST004', '乏力', 'common', 4, 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `symptom_tag` VALUES (5, 'ST005', '头晕', 'common', 5, 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `symptom_tag` VALUES (6, 'ST006', '胸闷', 'cardio', 6, 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `symptom_tag` VALUES (7, 'ST007', '腹痛', 'digestive', 7, 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');
INSERT INTO `symptom_tag` VALUES (8, 'ST008', '失眠', 'common', 8, 1, '2026-08-12 14:04:18', '2026-08-12 14:04:18');

-- ----------------------------
-- Table structure for sys_captcha
-- ----------------------------
DROP TABLE IF EXISTS `sys_captcha`;
CREATE TABLE `sys_captcha`  (
  `uuid` char(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'uuid',
  `code` varchar(6) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '验证码',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '过期时间',
  PRIMARY KEY (`uuid`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统验证码' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_captcha
-- ----------------------------

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `param_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'key',
  `param_value` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT 'value',
  `status` tinyint(4) NULL DEFAULT 1 COMMENT '状态   0：隐藏   1：显示',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `param_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型',
  `param_type_desc` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型描述',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `param_key`(`param_key`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 140 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统配置信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, 'file_storage_type', 'ali', 1, '上传文件存储平台 local:本地 s3:s3云存储 ali: 阿里OSS', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (2, 'file_local_upload_path', '/upload', 1, '本地上传路径', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (3, 'sms_platform', '3', 1, '短信平台 1:腾讯云 2: 阿里云 3: 短信宝', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (4, 'sms_smsbao_username', NULL, 1, '短信宝用户名', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (5, 'sms_smsbao_password', NULL, 1, '短信宝密码', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (6, 'sms_ali_access_key', NULL, 1, '阿里云短信accessKeyId', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (7, 'sms_ali_access_secret', NULL, 1, '阿里云短信accessSecret', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (8, 'sys_server_name', '省钱兄', 1, '后台服务名称', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (9, 'sms_tencent_client_id', NULL, 1, '腾讯云短信clientId', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (10, 'sms_tencent_client_secret', NULL, 1, '腾讯云短信clientSecret', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (11, 'sys_h5_domain', NULL, 1, 'h5服务域名配置', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (12, 'sys_admin_domain', NULL, 1, '后台管理平台域名配置', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (18, 'pay_ali_appid', NULL, 1, '支付宝appid', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (19, 'pay_ali_public_key', NULL, 1, '支付宝公钥', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (20, 'pay_ali_private_key', NULL, 1, '支付宝商户秘钥', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (28, 'sys_wechat_app_appid', NULL, 1, '微信APPappId', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (29, 'pay_wechat_mch_key', NULL, 1, '微信商户key', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (30, 'pay_wechat_mch_id', NULL, 1, '微信商户号mchId', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (31, 'sys_wechat_h5_appid', NULL, 1, '微信公众号appId', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (32, 'sys_wechat_jsapi_appid', NULL, 1, '微信小程序appId', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (33, 'mail_host', NULL, 1, '邮箱服务器地址', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (34, 'mail_send_mail', NULL, 1, '发送信息邮箱', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (35, 'mail_port', NULL, 1, '邮箱端口号', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (36, 'mail_auth_code', NULL, 1, '邮箱授权码', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (39, 'file_bt_endpoint', NULL, 1, '宝塔上传地址', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (41, 'sys_domain', NULL, 1, '域名', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (50, 'file_endpoint', NULL, 1, '第三方文件存储endpoint', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (51, 'file_bucket', NULL, 1, '第三方文件存储bucket', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (52, 'file_ali_oss_accessKeyId', NULL, 1, '阿里oss accessKeyId', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (53, 'file_ali_oss_secretAccessKey', NULL, 1, '阿里oss secretAccessKey', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (54, 'pay_ali_app_cert_path', NULL, 1, '支付宝应用公钥证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (59, 'pay_ali_alipay_public_cert_path', NULL, 1, '支付宝公钥证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (60, 'pay_ali_root_cert_path', NULL, 1, '支付宝根证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (61, 'pay_ali_mode', '1', 1, '支付宝支付模式 1: 普通公钥模式 2: 证书模式', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (62, 'pay_ali_sandbox', '2', 1, '支付宝是否开启沙箱模式 1: 是 2: 否', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (63, 'map_platform', 'tencent', 1, '地图平台 tencent: 腾讯地图 tianditu：天地图 google：谷歌地图 amap: 高德地图', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (65, 'map_tianditu_key', NULL, 1, '天地图key', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (66, 'map_tencent_key', NULL, 1, '腾讯地图key', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (68, 'biz_withdraw_max_amount', '1000', 1, '最大提现金额', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (69, 'biz_withdraw_min_amount', '1', 1, '最小提现金额', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (70, 'biz_referral_commission_rate', '0.1', 1, '佣金比例', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (71, 'biz_withdraw_rate', '0.1', 1, '提现手续费', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (72, 'biz_order_timeout', '5', 1, '订单超时取消时间（分钟）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (73, 'biz_order_refund', '1', 1, '律师超时未接单时间（天）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (74, 'file_cdn_domain', NULL, 1, '阿里osscdn域名', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (75, 'biz_platform_commission_rate', '0.10', 1, '平台佣金比例（律师结算扣佣）', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (76, 'sys_withdraw_min', '10', 1, '最低提现金额（元）', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (77, 'sys_withdraw_max', '5000', 1, '最高提现金额（元）', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (78, 'sys_withdraw_rate', '0.01', 1, '提现手续费率', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (79, 'sys_wx_key_path', '6', 1, '微信商户支付路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (81, 'biz_graphic_price_min', '9.90', 1, '图文咨询最低价（元）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (82, 'biz_graphic_price_max', '999.00', 1, '图文咨询最高价（元）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (83, 'biz_phone_price_min', '29.00', 1, '电话咨询最低价（元）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (84, 'biz_phone_price_max', '1999.00', 1, '电话咨询最高价（元）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (86, 'sys_user_ma_secret', NULL, 1, '微信小程序秘钥', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (87, 'sys_wechat_h5_secret', NULL, 1, '微信公众号秘钥', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (88, 'biz_customer_service_type', '1', 1, '客服展示类型：1电话 2客服微信码 3企业微信码', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (89, 'biz_customer_service_phone', '400-000-123456', 1, '客服电话（type=1）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (90, 'biz_customer_service_wx_qrcode', NULL, 1, '客服微信码图片地址（type=2）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (91, 'biz_customer_service_wecom_qrcode', NULL, 1, '企业微信码图片地址（type=3）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (92, 'biz_wx_ma_subscribe_template_id', NULL, 1, '微信小程序通用订阅消息模板 ID（thing1/thing2）', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (93, 'biz_vip_brand_icon', NULL, 1, 'VIP 品牌皇冠图标', 'vip', '会员配置');
INSERT INTO `sys_config` VALUES (94, 'biz_vip_badge_icon', NULL, 1, '用户端 VIP 角标', 'vip', '会员配置');
INSERT INTO `sys_config` VALUES (95, 'biz_vip_card_bg', NULL, 1, 'VIP 卡片背景', 'vip', '会员配置');
INSERT INTO `sys_config` VALUES (96, 'official_invitation_code', '888888', 1, '官方邀请码', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (98, 'app_user_service_agreement', '<h2 style=\"text-align:center;\">用户服务协议</h2><p>欢迎使用社区康养平台。请您在注册、登录或使用服务前仔细阅读本协议。</p><h3>一、服务内容</h3><p>本平台为社区居民提供健康管理、社区服务、生活购物、食堂点餐、志愿活动及相关配套服务。</p><h3>二、账号使用</h3><p>您应妥善保管账号与验证信息，对账号下的操作行为负责。如发现异常，请及时联系社区或平台客服。</p><h3>三、用户义务</h3><p>您应遵守法律法规与社区管理规定，不得利用本平台从事违法违规或损害他人权益的行为。</p><h3>四、服务变更</h3><p>平台可根据运营需要调整服务内容，并将通过合理方式告知用户。</p><h3>五、其他</h3><p>本协议的解释与适用以平台公示版本为准。如有疑问，请联系客服。</p>', 1, '用户服务协议', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (99, 'app_user_payment_agreement', '<h2 style=\"text-align:center;\">支付服务协议</h2><p>您在社区康养平台进行商城购物、食堂点餐、服务预约等支付时，即表示同意本协议。</p><h3>一、支付方式</h3><p>平台支持微信支付、支付宝、零钱等可用支付方式，具体以页面展示为准。</p><h3>二、订单与退款</h3><p>下单成功后请按订单状态履约；符合退款条件的，将按对应业务规则办理。</p><h3>三、安全提示</h3><p>请勿向他人泄露支付密码、验证码。如遇异常扣款，请及时联系客服。</p>', 1, '支付服务协议', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (100, 'app_member_service_agreement', '<h2 style=\"text-align:center;\">会员服务协议</h2><p>开通社区康养会员即表示您已阅读并同意本协议。</p><h3>一、会员权益</h3><p>会员可享受平台公示的优惠、积分、服务优先级等权益，具体以购买页说明为准。</p><h3>二、有效期</h3><p>会员期限自开通成功起算，到期后权益自动失效，已享优惠不予追溯。</p><h3>三、使用规范</h3><p>会员账号仅限本人使用，不得转让、出租或用于违法用途。</p>', 1, '会员服务协议', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (101, 'app_member_cancel_agreement', '<h2 style=\"text-align:center;\">会员注销说明</h2><p>申请注销会员前，请确认已了解以下事项：</p><p>1. 注销后未使用的会员权益将失效且不可恢复；</p><p>2. 已产生的订单、消费记录仍按原业务规则处理；</p><p>3. 如有进行中的售后或争议，请先处理完毕再申请注销。</p>', 1, '会员注销协议', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (102, 'app_privacy_policy', '<h2 style=\"text-align:center;\">隐私权政策</h2><p>社区康养平台重视您的个人信息保护。请在使用服务前仔细阅读本政策。</p><h3>一、信息收集</h3><p>为提供社区服务与健康管理，我们可能收集手机号、社区住址、健康相关数据等必要信息。</p><h3>二、信息使用</h3><p>所收集信息仅用于身份验证、服务履约、健康提醒、客服支持与安全保障，不会用于与服务无关的用途。</p><h3>三、信息共享</h3><p>未经您同意，我们不会向无关第三方出售或泄露您的个人信息，法律法规另有规定或为完成服务所必需的除外。</p><h3>四、您的权利</h3><p>您可查阅、更正个人信息，或按流程申请注销账号。注销后我们将按法规要求处理相关数据。</p>', 1, '隐私权政策', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (103, 'app_informed_consent', '<h2 style=\"text-align:center;\">知情同意书</h2><p>在使用健康档案、体征监测、在线问诊等服务前，请您知悉：</p><p>1. 平台提供的健康信息与咨询仅供参考，不能替代面诊或急诊；</p><p>2. 紧急情况请立即拨打急救电话或前往医疗机构；</p><p>3. 您授权平台在服务必要范围内处理相关健康数据，并承诺所填信息真实准确。</p>', 1, '知情同意书', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (104, 'app_user_cancel_agreement', '<h2 style=\"text-align:center;\">账号注销说明</h2><p>申请注销社区康养账号前，请确认：</p><p>1. 账号内资产、优惠券、积分等将按规则清理或失效；</p><p>2. 未完成的订单、预约、售后需先处理完毕；</p><p>3. 注销后将无法使用原账号登录，且相关数据按法规与隐私政策处理。</p>', 1, '账号注销协议', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (105, 'app_about_content', '社区康养平台致力于为社区居民提供便捷的健康管理、社区服务、生活购物等一站式服务，让长者享受智慧幸福晚年。', 1, '关于我们', 'xieyi', '协议配置');
INSERT INTO `sys_config` VALUES (106, 'first_commission', '0.1', 1, '一级分佣比例', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (107, 'second_commission', '0.05', 1, '二级分佣比例', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (108, 'invite_friends_cover', 'https://tu.mianyazuju.com/2026/08/26/37ed2817-fd18-41db-9187-324954e0909b.png', 1, '邀请背景图', 'image', '图片配置');
INSERT INTO `sys_config` VALUES (109, 'sys_user_ma_appid', NULL, 1, '用户端微信小程序appid', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (110, 'biz_indent_pay_expire_minutes', '30', 1, '咨询订单待支付超时取消（分钟）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (111, 'biz_vip_pay_expire_minutes', '30', 1, '会员订单待支付超时取消（分钟）', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (112, 'biz_vip_expire_soon_days', '3', 1, '会员临期提醒提前天数', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (113, 'biz_coupon_expire_soon_days', '3', 1, '优惠券临期提醒提前天数', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (114, 'default_avatar', NULL, 1, '默认头像', 'biz', '业务配置');
INSERT INTO `sys_config` VALUES (115, 'doubao_model', NULL, 1, '豆包文字模型ID', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (116, 'doubao_url', NULL, 1, '豆包模型路径', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (117, 'huoshan_key', NULL, 1, '火山key', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (126, 'biz_consultation_default_fee', '0', 1, '医生预约全局默认挂号费（元），医生未单独设置时生效；0=免费', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (127, 'biz_consultation_doctor_commission_rate', '0.80', 1, '医生问诊实得比例（0~1）；医生未单独设置时生效', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (128, 'biz_consultation_communicate_days_after_complete', '3', 1, '问诊完成后允许继续聊天/打电话的天数；超时不可沟通', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (129, 'biz_consultation_pay_enabled', '是', 1, '在线问诊是否免费：是（免费），否（需要收费）', 'switch', '开关配置');
INSERT INTO `sys_config` VALUES (130, 'biz_volunteer_points_rate', '10', 1, '志愿服务每1小时赠送积分', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (131, 'biz_order_points_rate', '1', 1, '订单确认收货每1元赠送积分', 'fee', '服务费配置');
INSERT INTO `sys_config` VALUES (132, 'mall_product_assurances', '[\"正品保证\",\"7天无理由\",\"社区极速配送\"]', 1, '商城商品详情页服务保障标签，JSON 字符串数组', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (137, 'baiduyun_apikey', NULL, 1, '百度云apiKey', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (138, 'baiduyun_secretkey', NULL, 1, '百度云secretKey', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (139, 'baiduyun_kaiguan', '1', 1, '是否开启百度云自动审核：1是 2否', 'switch', '开关配置');

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典名称',
  `type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典类型',
  `code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典码',
  `value` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典值',
  `order_num` int(11) NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `del_flag` tinyint(4) NULL DEFAULT 0 COMMENT '删除标记  -1：已删除  0：正常',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `type`(`type`, `code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 44 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '数据字典表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict
-- ----------------------------
INSERT INTO `sys_dict` VALUES (1, '顺丰速运', 'express_company', 'sf', '顺丰速运', 1, NULL, 0);
INSERT INTO `sys_dict` VALUES (2, '圆通速递', 'express_company', 'yt', '圆通速递', 2, NULL, 0);
INSERT INTO `sys_dict` VALUES (3, '中通快递', 'express_company', 'zt', '中通快递', 3, NULL, 0);
INSERT INTO `sys_dict` VALUES (4, '韵达快递', 'express_company', 'yd', '韵达快递', 4, NULL, 0);
INSERT INTO `sys_dict` VALUES (5, '申通快递', 'express_company', 'st', '申通快递', 5, NULL, 0);
INSERT INTO `sys_dict` VALUES (6, 'EMS', 'express_company', 'ems', 'EMS', 6, NULL, 0);
INSERT INTO `sys_dict` VALUES (7, '京东物流', 'express_company', 'jd', '京东物流', 7, NULL, 0);
INSERT INTO `sys_dict` VALUES (8, '其他', 'express_company', 'other', '其他', 8, NULL, 0);
INSERT INTO `sys_dict` VALUES (9, '水电', 'repair_type', 'water_electric', '水电', 1, NULL, 0);
INSERT INTO `sys_dict` VALUES (10, '门窗', 'repair_type', 'door_window', '门窗', 2, NULL, 0);
INSERT INTO `sys_dict` VALUES (11, '电梯', 'repair_type', 'elevator', '电梯', 3, NULL, 0);
INSERT INTO `sys_dict` VALUES (12, '设施故障', 'repair_type', 'facility', '设施故障', 4, NULL, 0);
INSERT INTO `sys_dict` VALUES (13, '环境卫生', 'repair_type', 'sanitation', '环境卫生', 5, NULL, 0);
INSERT INTO `sys_dict` VALUES (14, '噪音投诉', 'repair_type', 'noise', '噪音投诉', 6, NULL, 0);
INSERT INTO `sys_dict` VALUES (15, '其他', 'repair_type', 'other', '其他', 7, NULL, 0);
INSERT INTO `sys_dict` VALUES (16, '文化', '活动类型', '文化', '文化', 1, '社区活动', 0);
INSERT INTO `sys_dict` VALUES (17, '健康', '活动类型', '健康', '健康', 2, '社区活动', 0);
INSERT INTO `sys_dict` VALUES (18, '志愿', '活动类型', '志愿', '志愿', 3, '社区活动', 0);
INSERT INTO `sys_dict` VALUES (19, '健身', '活动类型', '健身', '健身', 4, '社区活动', 0);
INSERT INTO `sys_dict` VALUES (20, '其他', '活动类型', '其他', '其他', 5, '社区活动', 0);
INSERT INTO `sys_dict` VALUES (21, '家政', '岗位分类', '家政', '家政', 1, '灵活就业', 0);
INSERT INTO `sys_dict` VALUES (22, '安保', '岗位分类', '安保', '安保', 2, '灵活就业', 0);
INSERT INTO `sys_dict` VALUES (23, '保洁', '岗位分类', '保洁', '保洁', 3, '灵活就业', 0);
INSERT INTO `sys_dict` VALUES (24, '护理', '岗位分类', '护理', '护理', 4, '灵活就业', 0);
INSERT INTO `sys_dict` VALUES (25, '后勤', '岗位分类', '后勤', '后勤', 5, '灵活就业', 0);
INSERT INTO `sys_dict` VALUES (26, '社区岗位', '岗位分类', '社区岗位', '社区岗位', 6, '灵活就业', 0);
INSERT INTO `sys_dict` VALUES (27, '热菜', '菜品分类', 'hot', '热菜', 1, '食堂', 0);
INSERT INTO `sys_dict` VALUES (28, '凉菜', '菜品分类', 'cold', '凉菜', 2, '食堂', 0);
INSERT INTO `sys_dict` VALUES (29, '主食', '菜品分类', 'staple', '主食', 3, '食堂', 0);
INSERT INTO `sys_dict` VALUES (30, '汤品', '菜品分类', 'soup', '汤品', 4, '食堂', 0);
INSERT INTO `sys_dict` VALUES (31, '早餐', '餐次', 'breakfast', '早餐', 1, '食堂', 0);
INSERT INTO `sys_dict` VALUES (32, '午餐', '餐次', 'lunch', '午餐', 2, '食堂', 0);
INSERT INTO `sys_dict` VALUES (33, '晚餐', '餐次', 'dinner', '晚餐', 3, '食堂', 0);
INSERT INTO `sys_dict` VALUES (34, '闲置', '邻里分类', 'secondhand', '闲置', 1, '邻里', 0);
INSERT INTO `sys_dict` VALUES (35, '求助', '邻里分类', 'help', '求助', 2, '邻里', 0);
INSERT INTO `sys_dict` VALUES (36, '分享', '邻里分类', 'rent', '分享', 3, '邻里', 0);
INSERT INTO `sys_dict` VALUES (37, '日用品', '积分商品分类', '日用品', '日用品', 1, '积分商城', 0);
INSERT INTO `sys_dict` VALUES (38, '食品', '积分商品分类', '食品', '食品', 2, '积分商城', 0);
INSERT INTO `sys_dict` VALUES (39, '健康器械', '积分商品分类', '健康器械', '健康器械', 3, '积分商城', 0);
INSERT INTO `sys_dict` VALUES (40, '血压', '健康指标类型', 'blood_pressure', '血压', 1, '健康监测', 0);
INSERT INTO `sys_dict` VALUES (41, '心率', '健康指标类型', 'heart_rate', '心率', 2, '健康监测', 0);
INSERT INTO `sys_dict` VALUES (42, '血糖', '健康指标类型', 'blood_sugar', '血糖', 3, '健康监测', 0);
INSERT INTO `sys_dict` VALUES (43, '睡眠', '健康指标类型', 'sleep', '睡眠', 4, '健康监测', 0);

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `operation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户操作',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求方法',
  `params` varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求参数',
  `time` bigint(20) NOT NULL COMMENT '执行时长(毫秒)',
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `create_date` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 406 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `parent_id` bigint(20) NULL DEFAULT NULL COMMENT '父菜单ID，一级菜单为0',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单名称',
  `url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单URL',
  `perms` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '授权(多个用逗号分隔，如：user:list,user:create)',
  `type` int(11) NULL DEFAULT NULL COMMENT '类型   0：目录   1：菜单   2：按钮',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单图标',
  `order_num` int(11) NULL DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 182 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '菜单管理' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (2, 126, '管理员列表', 'sys/user', NULL, 1, 'admin', 10);
INSERT INTO `sys_menu` VALUES (3, 126, '角色管理', 'sys/role', NULL, 1, 'role', 11);
INSERT INTO `sys_menu` VALUES (4, 126, '菜单管理', 'sys/menu', NULL, 1, 'menu', 12);
INSERT INTO `sys_menu` VALUES (15, 2, '查看', NULL, 'sys:user:list,sys:user:info', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (16, 2, '新增', NULL, 'sys:user:save,sys:role:select', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (17, 2, '修改', NULL, 'sys:user:update,sys:role:select', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (18, 2, '删除', NULL, 'sys:user:delete', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (19, 3, '查看', NULL, 'sys:role:list,sys:role:info', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (20, 3, '新增', NULL, 'sys:role:save,sys:menu:list', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (21, 3, '修改', NULL, 'sys:role:update,sys:menu:list', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (22, 3, '删除', NULL, 'sys:role:delete', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (23, 4, '查看', NULL, 'sys:menu:list,sys:menu:info', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (24, 4, '新增', NULL, 'sys:menu:save,sys:menu:select', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (25, 4, '修改', NULL, 'sys:menu:update,sys:menu:select', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (26, 4, '删除', NULL, 'sys:menu:delete', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (32, 0, '用户中心', 'userList', '', 1, 'yonghul', 1);
INSERT INTO `sys_menu` VALUES (33, 0, '数据中心', 'home', '', 1, 'shuju', 0);
INSERT INTO `sys_menu` VALUES (34, 0, '财务中心', 'financeList', '', 1, 'caiwu', 2);
INSERT INTO `sys_menu` VALUES (35, 34, '查看', '', 'financeList:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (36, 34, '转账', '', 'financeList:transfer', 2, '', 0);
INSERT INTO `sys_menu` VALUES (37, 34, '退款', '', 'financeList:refund', 2, '', 0);
INSERT INTO `sys_menu` VALUES (38, 34, '退款', '', 'financeList:add', 2, '', 0);
INSERT INTO `sys_menu` VALUES (39, 34, '修改', '', 'financeList:update', 2, '', 0);
INSERT INTO `sys_menu` VALUES (40, 34, '删除', '', 'financeList:delete', 2, '', 0);
INSERT INTO `sys_menu` VALUES (41, 0, '消息中心', 'message', '', 1, 'xiaoxi', 4);
INSERT INTO `sys_menu` VALUES (42, 41, '查看', '', 'message:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (43, 41, '消息推送', '', 'message:push', 2, '', 0);
INSERT INTO `sys_menu` VALUES (50, 0, '首页装修', 'bannerList', '', 1, 'shangpin', 5);
INSERT INTO `sys_menu` VALUES (51, 50, '查看', '', 'bannerList:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (52, 50, '添加', '', 'bannerList:add', 2, '', 0);
INSERT INTO `sys_menu` VALUES (53, 50, '修改', '', 'bannerList:update', 2, '', 0);
INSERT INTO `sys_menu` VALUES (54, 50, '删除', '', 'bannerList:delete', 2, '', 0);
INSERT INTO `sys_menu` VALUES (57, 0, '系统配置', 'allocationList', '', 1, 'menu', 16);
INSERT INTO `sys_menu` VALUES (58, 57, '查看', '', 'allocationList:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (59, 57, '修改', '', 'allocationList:update', 2, '', 0);
INSERT INTO `sys_menu` VALUES (60, 32, '查看', '', 'userList:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (61, 32, '删除', '', 'userList:delete', 2, '', 0);
INSERT INTO `sys_menu` VALUES (62, 0, '订单中心', 'orderCenter', '', 1, 'log', 3);
INSERT INTO `sys_menu` VALUES (63, 62, '查看', '', '', 2, '', 0);
INSERT INTO `sys_menu` VALUES (64, 62, '删除', '', 'orderCenter:delete', 2, '', 0);
INSERT INTO `sys_menu` VALUES (69, 41, '添加', '', 'message:add', 2, '', 0);
INSERT INTO `sys_menu` VALUES (70, 41, '修改', '', 'message:update', 2, '', 0);
INSERT INTO `sys_menu` VALUES (71, 41, '删除', '', 'message:delete', 2, '', 0);
INSERT INTO `sys_menu` VALUES (90, 32, '修改积分', '', 'userList:updatejf', 2, '', 0);
INSERT INTO `sys_menu` VALUES (91, 32, '修改用户状态', '', 'userList:updateStatus', 2, '', 0);
INSERT INTO `sys_menu` VALUES (92, 77, '通过', '', 'autonym:tongguo', 2, '', 0);
INSERT INTO `sys_menu` VALUES (93, 77, '拒绝', '', 'autonym:jujue', 2, '', 0);
INSERT INTO `sys_menu` VALUES (94, 126, '升级配置', 'app', '', 1, 'sql', 9);
INSERT INTO `sys_menu` VALUES (95, 94, '查看', '', 'app:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (96, 94, '添加', '', 'app:add', 2, '', 0);
INSERT INTO `sys_menu` VALUES (97, 94, '修改', '', 'app:update', 2, '', 0);
INSERT INTO `sys_menu` VALUES (98, 94, '删除', '', 'app:delete', 2, '', 0);
INSERT INTO `sys_menu` VALUES (99, 0, '用户中心', 'userListRm', '', 1, 'role', 19);
INSERT INTO `sys_menu` VALUES (100, 99, '查看', '', 'userListRm:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (101, 0, '修改密码', 'updatePasswordRm', '', 1, 'sql', 19);
INSERT INTO `sys_menu` VALUES (102, 101, '修改', '', 'updatePasswordRm:update', 2, '', 0);
INSERT INTO `sys_menu` VALUES (104, 103, '查看', '', 'chatRecord:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (105, 32, '修改积分', '', 'userList:updatebl', 2, '', 0);
INSERT INTO `sys_menu` VALUES (124, 62, '完成订单', '', 'orderCenter:accomplish', 2, '', 0);
INSERT INTO `sys_menu` VALUES (125, 62, '退款订单', '', 'orderCenter:refund', 2, '', 0);
INSERT INTO `sys_menu` VALUES (126, 0, '系统管理', '', '', 0, 'shezhi', 20);
INSERT INTO `sys_menu` VALUES (127, 111, '审核', '', 'dynamic:shenhe', 2, '', 0);
INSERT INTO `sys_menu` VALUES (130, 129, '查看', '', 'IntegralGoods:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (131, 129, '添加', '', 'IntegralGoods:add', 2, '', 0);
INSERT INTO `sys_menu` VALUES (132, 129, '修改', '', 'IntegralGoods:update', 2, '', 0);
INSERT INTO `sys_menu` VALUES (133, 129, '删除', '', 'IntegralGoods:delete', 2, '', 0);
INSERT INTO `sys_menu` VALUES (135, 134, '查看', '', 'exchangeList:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (145, 144, '查看', '', 'materialsList:list', 2, '', 0);
INSERT INTO `sys_menu` VALUES (146, 144, '添加', '', 'materialsList:add', 2, '', 0);
INSERT INTO `sys_menu` VALUES (147, 144, '修改', '', 'materialsList:update', 2, '', 0);
INSERT INTO `sys_menu` VALUES (148, 144, '删除', '', 'materialsList:delete', 2, '', 0);
INSERT INTO `sys_menu` VALUES (171, 32, '修改信息', '', 'userList:update', 2, '', 0);

-- ----------------------------
-- Table structure for sys_oss
-- ----------------------------
DROP TABLE IF EXISTS `sys_oss`;
CREATE TABLE `sys_oss`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'URL地址',
  `create_date` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '文件上传' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_oss
-- ----------------------------

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `role_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色名称',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_user_id` bigint(20) NULL DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', 'super', 2, '2021-06-04 17:38:28');
INSERT INTO `sys_role` VALUES (4, '普通用户', '普通用户', 2, '2021-09-10 15:33:47');

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_id` bigint(20) NULL DEFAULT NULL COMMENT '角色ID',
  `menu_id` bigint(20) NULL DEFAULT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4309 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色与菜单对应关系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (3791, 4, 33);
INSERT INTO `sys_role_menu` VALUES (3792, 4, 32);
INSERT INTO `sys_role_menu` VALUES (3793, 4, 60);
INSERT INTO `sys_role_menu` VALUES (3794, 4, 61);
INSERT INTO `sys_role_menu` VALUES (3795, 4, 90);
INSERT INTO `sys_role_menu` VALUES (3796, 4, 91);
INSERT INTO `sys_role_menu` VALUES (3797, 4, 105);
INSERT INTO `sys_role_menu` VALUES (3798, 4, 35);
INSERT INTO `sys_role_menu` VALUES (3799, 4, 36);
INSERT INTO `sys_role_menu` VALUES (3800, 4, 37);
INSERT INTO `sys_role_menu` VALUES (3801, 4, 38);
INSERT INTO `sys_role_menu` VALUES (3802, 4, 63);
INSERT INTO `sys_role_menu` VALUES (3803, 4, 124);
INSERT INTO `sys_role_menu` VALUES (3804, 4, 125);
INSERT INTO `sys_role_menu` VALUES (3805, 4, 42);
INSERT INTO `sys_role_menu` VALUES (3806, 4, 51);
INSERT INTO `sys_role_menu` VALUES (3807, 4, 73);
INSERT INTO `sys_role_menu` VALUES (3808, 4, 74);
INSERT INTO `sys_role_menu` VALUES (3809, 4, 75);
INSERT INTO `sys_role_menu` VALUES (3810, 4, 150);
INSERT INTO `sys_role_menu` VALUES (3811, 4, 151);
INSERT INTO `sys_role_menu` VALUES (3812, 4, 152);
INSERT INTO `sys_role_menu` VALUES (3813, 4, 155);
INSERT INTO `sys_role_menu` VALUES (3814, 4, 156);
INSERT INTO `sys_role_menu` VALUES (3815, 4, 157);
INSERT INTO `sys_role_menu` VALUES (3816, 4, 158);
INSERT INTO `sys_role_menu` VALUES (3817, 4, 159);
INSERT INTO `sys_role_menu` VALUES (3818, 4, 160);
INSERT INTO `sys_role_menu` VALUES (3819, 4, 161);
INSERT INTO `sys_role_menu` VALUES (3820, 4, 77);
INSERT INTO `sys_role_menu` VALUES (3821, 4, 78);
INSERT INTO `sys_role_menu` VALUES (3822, 4, 92);
INSERT INTO `sys_role_menu` VALUES (3823, 4, 93);
INSERT INTO `sys_role_menu` VALUES (3824, 4, 149);
INSERT INTO `sys_role_menu` VALUES (3825, 4, 162);
INSERT INTO `sys_role_menu` VALUES (3826, 4, 163);
INSERT INTO `sys_role_menu` VALUES (3827, 4, 111);
INSERT INTO `sys_role_menu` VALUES (3828, 4, 112);
INSERT INTO `sys_role_menu` VALUES (3829, 4, 113);
INSERT INTO `sys_role_menu` VALUES (3830, 4, 114);
INSERT INTO `sys_role_menu` VALUES (3831, 4, 115);
INSERT INTO `sys_role_menu` VALUES (3832, 4, 127);
INSERT INTO `sys_role_menu` VALUES (3835, 4, 130);
INSERT INTO `sys_role_menu` VALUES (3836, 4, 131);
INSERT INTO `sys_role_menu` VALUES (3837, 4, 132);
INSERT INTO `sys_role_menu` VALUES (3838, 4, 133);
INSERT INTO `sys_role_menu` VALUES (3840, 4, 135);
INSERT INTO `sys_role_menu` VALUES (3841, 4, 136);
INSERT INTO `sys_role_menu` VALUES (3842, 4, 137);
INSERT INTO `sys_role_menu` VALUES (3843, 4, 138);
INSERT INTO `sys_role_menu` VALUES (3844, 4, 139);
INSERT INTO `sys_role_menu` VALUES (3845, 4, 140);
INSERT INTO `sys_role_menu` VALUES (3846, 4, 141);
INSERT INTO `sys_role_menu` VALUES (3847, 4, 142);
INSERT INTO `sys_role_menu` VALUES (3848, 4, 143);
INSERT INTO `sys_role_menu` VALUES (3849, 4, 153);
INSERT INTO `sys_role_menu` VALUES (3850, 4, 116);
INSERT INTO `sys_role_menu` VALUES (3851, 4, 117);
INSERT INTO `sys_role_menu` VALUES (3852, 4, 118);
INSERT INTO `sys_role_menu` VALUES (3853, 4, 119);
INSERT INTO `sys_role_menu` VALUES (3854, 4, 120);
INSERT INTO `sys_role_menu` VALUES (3855, 4, 121);
INSERT INTO `sys_role_menu` VALUES (3856, 4, 122);
INSERT INTO `sys_role_menu` VALUES (3857, 4, 123);
INSERT INTO `sys_role_menu` VALUES (3858, 4, 80);
INSERT INTO `sys_role_menu` VALUES (3859, 4, 81);
INSERT INTO `sys_role_menu` VALUES (3860, 4, 82);
INSERT INTO `sys_role_menu` VALUES (3861, 4, 83);
INSERT INTO `sys_role_menu` VALUES (3862, 4, 84);
INSERT INTO `sys_role_menu` VALUES (3863, 4, 85);
INSERT INTO `sys_role_menu` VALUES (3864, 4, 86);
INSERT INTO `sys_role_menu` VALUES (3865, 4, 87);
INSERT INTO `sys_role_menu` VALUES (3866, 4, 88);
INSERT INTO `sys_role_menu` VALUES (3867, 4, 89);
INSERT INTO `sys_role_menu` VALUES (3868, 4, 165);
INSERT INTO `sys_role_menu` VALUES (3869, 4, 166);
INSERT INTO `sys_role_menu` VALUES (3870, 4, 167);
INSERT INTO `sys_role_menu` VALUES (3871, 4, 145);
INSERT INTO `sys_role_menu` VALUES (3872, 4, 146);
INSERT INTO `sys_role_menu` VALUES (3873, 4, 147);
INSERT INTO `sys_role_menu` VALUES (3876, 4, 104);
INSERT INTO `sys_role_menu` VALUES (3877, 4, 168);
INSERT INTO `sys_role_menu` VALUES (3878, 4, 169);
INSERT INTO `sys_role_menu` VALUES (3879, 4, 58);
INSERT INTO `sys_role_menu` VALUES (3880, 4, 95);
INSERT INTO `sys_role_menu` VALUES (3881, 4, 15);
INSERT INTO `sys_role_menu` VALUES (3882, 4, 19);
INSERT INTO `sys_role_menu` VALUES (3883, 4, 23);
INSERT INTO `sys_role_menu` VALUES (3884, 4, -666666);
INSERT INTO `sys_role_menu` VALUES (3885, 4, 34);
INSERT INTO `sys_role_menu` VALUES (3886, 4, 62);
INSERT INTO `sys_role_menu` VALUES (3887, 4, 41);
INSERT INTO `sys_role_menu` VALUES (3888, 4, 50);
INSERT INTO `sys_role_menu` VALUES (3889, 4, 72);
INSERT INTO `sys_role_menu` VALUES (3892, 4, 57);
INSERT INTO `sys_role_menu` VALUES (3893, 4, 126);
INSERT INTO `sys_role_menu` VALUES (3894, 4, 94);
INSERT INTO `sys_role_menu` VALUES (3895, 4, 2);
INSERT INTO `sys_role_menu` VALUES (3896, 4, 3);
INSERT INTO `sys_role_menu` VALUES (3897, 4, 4);
INSERT INTO `sys_role_menu` VALUES (4165, 1, 33);
INSERT INTO `sys_role_menu` VALUES (4166, 1, 32);
INSERT INTO `sys_role_menu` VALUES (4167, 1, 60);
INSERT INTO `sys_role_menu` VALUES (4168, 1, 61);
INSERT INTO `sys_role_menu` VALUES (4169, 1, 90);
INSERT INTO `sys_role_menu` VALUES (4170, 1, 91);
INSERT INTO `sys_role_menu` VALUES (4171, 1, 105);
INSERT INTO `sys_role_menu` VALUES (4172, 1, 171);
INSERT INTO `sys_role_menu` VALUES (4173, 1, 34);
INSERT INTO `sys_role_menu` VALUES (4174, 1, 35);
INSERT INTO `sys_role_menu` VALUES (4175, 1, 36);
INSERT INTO `sys_role_menu` VALUES (4176, 1, 37);
INSERT INTO `sys_role_menu` VALUES (4177, 1, 38);
INSERT INTO `sys_role_menu` VALUES (4178, 1, 39);
INSERT INTO `sys_role_menu` VALUES (4179, 1, 40);
INSERT INTO `sys_role_menu` VALUES (4180, 1, 62);
INSERT INTO `sys_role_menu` VALUES (4181, 1, 63);
INSERT INTO `sys_role_menu` VALUES (4182, 1, 64);
INSERT INTO `sys_role_menu` VALUES (4183, 1, 124);
INSERT INTO `sys_role_menu` VALUES (4184, 1, 125);
INSERT INTO `sys_role_menu` VALUES (4185, 1, 41);
INSERT INTO `sys_role_menu` VALUES (4186, 1, 42);
INSERT INTO `sys_role_menu` VALUES (4187, 1, 43);
INSERT INTO `sys_role_menu` VALUES (4188, 1, 69);
INSERT INTO `sys_role_menu` VALUES (4189, 1, 70);
INSERT INTO `sys_role_menu` VALUES (4190, 1, 71);
INSERT INTO `sys_role_menu` VALUES (4191, 1, 50);
INSERT INTO `sys_role_menu` VALUES (4192, 1, 51);
INSERT INTO `sys_role_menu` VALUES (4193, 1, 52);
INSERT INTO `sys_role_menu` VALUES (4194, 1, 53);
INSERT INTO `sys_role_menu` VALUES (4195, 1, 54);
INSERT INTO `sys_role_menu` VALUES (4196, 1, 172);
INSERT INTO `sys_role_menu` VALUES (4197, 1, 173);
INSERT INTO `sys_role_menu` VALUES (4198, 1, 174);
INSERT INTO `sys_role_menu` VALUES (4199, 1, 175);
INSERT INTO `sys_role_menu` VALUES (4200, 1, 176);
INSERT INTO `sys_role_menu` VALUES (4201, 1, 177);
INSERT INTO `sys_role_menu` VALUES (4202, 1, 178);
INSERT INTO `sys_role_menu` VALUES (4203, 1, 179);
INSERT INTO `sys_role_menu` VALUES (4204, 1, 180);
INSERT INTO `sys_role_menu` VALUES (4205, 1, 181);
INSERT INTO `sys_role_menu` VALUES (4206, 1, 72);
INSERT INTO `sys_role_menu` VALUES (4207, 1, 73);
INSERT INTO `sys_role_menu` VALUES (4208, 1, 74);
INSERT INTO `sys_role_menu` VALUES (4209, 1, 75);
INSERT INTO `sys_role_menu` VALUES (4210, 1, 76);
INSERT INTO `sys_role_menu` VALUES (4211, 1, 150);
INSERT INTO `sys_role_menu` VALUES (4212, 1, 151);
INSERT INTO `sys_role_menu` VALUES (4213, 1, 152);
INSERT INTO `sys_role_menu` VALUES (4214, 1, 155);
INSERT INTO `sys_role_menu` VALUES (4215, 1, 156);
INSERT INTO `sys_role_menu` VALUES (4216, 1, 157);
INSERT INTO `sys_role_menu` VALUES (4217, 1, 158);
INSERT INTO `sys_role_menu` VALUES (4218, 1, 159);
INSERT INTO `sys_role_menu` VALUES (4219, 1, 160);
INSERT INTO `sys_role_menu` VALUES (4220, 1, 161);
INSERT INTO `sys_role_menu` VALUES (4221, 1, 77);
INSERT INTO `sys_role_menu` VALUES (4222, 1, 78);
INSERT INTO `sys_role_menu` VALUES (4223, 1, 92);
INSERT INTO `sys_role_menu` VALUES (4224, 1, 93);
INSERT INTO `sys_role_menu` VALUES (4225, 1, 149);
INSERT INTO `sys_role_menu` VALUES (4226, 1, 170);
INSERT INTO `sys_role_menu` VALUES (4227, 1, 162);
INSERT INTO `sys_role_menu` VALUES (4228, 1, 163);
INSERT INTO `sys_role_menu` VALUES (4229, 1, 111);
INSERT INTO `sys_role_menu` VALUES (4230, 1, 112);
INSERT INTO `sys_role_menu` VALUES (4231, 1, 113);
INSERT INTO `sys_role_menu` VALUES (4232, 1, 114);
INSERT INTO `sys_role_menu` VALUES (4233, 1, 115);
INSERT INTO `sys_role_menu` VALUES (4234, 1, 127);
INSERT INTO `sys_role_menu` VALUES (4237, 1, 130);
INSERT INTO `sys_role_menu` VALUES (4238, 1, 131);
INSERT INTO `sys_role_menu` VALUES (4239, 1, 132);
INSERT INTO `sys_role_menu` VALUES (4240, 1, 133);
INSERT INTO `sys_role_menu` VALUES (4242, 1, 135);
INSERT INTO `sys_role_menu` VALUES (4243, 1, 136);
INSERT INTO `sys_role_menu` VALUES (4244, 1, 137);
INSERT INTO `sys_role_menu` VALUES (4245, 1, 138);
INSERT INTO `sys_role_menu` VALUES (4246, 1, 139);
INSERT INTO `sys_role_menu` VALUES (4247, 1, 140);
INSERT INTO `sys_role_menu` VALUES (4248, 1, 141);
INSERT INTO `sys_role_menu` VALUES (4249, 1, 142);
INSERT INTO `sys_role_menu` VALUES (4250, 1, 143);
INSERT INTO `sys_role_menu` VALUES (4251, 1, 153);
INSERT INTO `sys_role_menu` VALUES (4252, 1, 116);
INSERT INTO `sys_role_menu` VALUES (4253, 1, 117);
INSERT INTO `sys_role_menu` VALUES (4254, 1, 118);
INSERT INTO `sys_role_menu` VALUES (4255, 1, 119);
INSERT INTO `sys_role_menu` VALUES (4256, 1, 120);
INSERT INTO `sys_role_menu` VALUES (4257, 1, 121);
INSERT INTO `sys_role_menu` VALUES (4258, 1, 122);
INSERT INTO `sys_role_menu` VALUES (4259, 1, 123);
INSERT INTO `sys_role_menu` VALUES (4260, 1, 80);
INSERT INTO `sys_role_menu` VALUES (4261, 1, 81);
INSERT INTO `sys_role_menu` VALUES (4262, 1, 82);
INSERT INTO `sys_role_menu` VALUES (4263, 1, 83);
INSERT INTO `sys_role_menu` VALUES (4264, 1, 84);
INSERT INTO `sys_role_menu` VALUES (4265, 1, 85);
INSERT INTO `sys_role_menu` VALUES (4266, 1, 86);
INSERT INTO `sys_role_menu` VALUES (4267, 1, 87);
INSERT INTO `sys_role_menu` VALUES (4268, 1, 88);
INSERT INTO `sys_role_menu` VALUES (4269, 1, 89);
INSERT INTO `sys_role_menu` VALUES (4271, 1, 165);
INSERT INTO `sys_role_menu` VALUES (4272, 1, 166);
INSERT INTO `sys_role_menu` VALUES (4273, 1, 167);
INSERT INTO `sys_role_menu` VALUES (4275, 1, 145);
INSERT INTO `sys_role_menu` VALUES (4276, 1, 146);
INSERT INTO `sys_role_menu` VALUES (4277, 1, 147);
INSERT INTO `sys_role_menu` VALUES (4278, 1, 148);
INSERT INTO `sys_role_menu` VALUES (4281, 1, 104);
INSERT INTO `sys_role_menu` VALUES (4282, 1, 168);
INSERT INTO `sys_role_menu` VALUES (4283, 1, 169);
INSERT INTO `sys_role_menu` VALUES (4284, 1, 57);
INSERT INTO `sys_role_menu` VALUES (4285, 1, 58);
INSERT INTO `sys_role_menu` VALUES (4286, 1, 59);
INSERT INTO `sys_role_menu` VALUES (4287, 1, 126);
INSERT INTO `sys_role_menu` VALUES (4288, 1, 94);
INSERT INTO `sys_role_menu` VALUES (4289, 1, 95);
INSERT INTO `sys_role_menu` VALUES (4290, 1, 96);
INSERT INTO `sys_role_menu` VALUES (4291, 1, 97);
INSERT INTO `sys_role_menu` VALUES (4292, 1, 98);
INSERT INTO `sys_role_menu` VALUES (4293, 1, 2);
INSERT INTO `sys_role_menu` VALUES (4294, 1, 15);
INSERT INTO `sys_role_menu` VALUES (4295, 1, 16);
INSERT INTO `sys_role_menu` VALUES (4296, 1, 17);
INSERT INTO `sys_role_menu` VALUES (4297, 1, 18);
INSERT INTO `sys_role_menu` VALUES (4298, 1, 3);
INSERT INTO `sys_role_menu` VALUES (4299, 1, 19);
INSERT INTO `sys_role_menu` VALUES (4300, 1, 20);
INSERT INTO `sys_role_menu` VALUES (4301, 1, 21);
INSERT INTO `sys_role_menu` VALUES (4302, 1, 22);
INSERT INTO `sys_role_menu` VALUES (4303, 1, 4);
INSERT INTO `sys_role_menu` VALUES (4304, 1, 23);
INSERT INTO `sys_role_menu` VALUES (4305, 1, 24);
INSERT INTO `sys_role_menu` VALUES (4306, 1, 25);
INSERT INTO `sys_role_menu` VALUES (4307, 1, 26);
INSERT INTO `sys_role_menu` VALUES (4308, 1, -666666);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `salt` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '盐',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `mobile` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `status` tinyint(4) NULL DEFAULT NULL COMMENT '状态  0：禁用   1：正常',
  `create_user_id` bigint(20) NULL DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `inviter_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统用户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '1cc7f0f4e29524bfbfb2a299dde135e6ebad047b2c0ef70eceb7fbc198293927', 'YKJpTRPDurwTYVsIhd0P', 'root@163.com', '13612345678', 1, 2, '2016-11-11 11:11:11', NULL);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户ID',
  `role_id` bigint(20) NULL DEFAULT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 47 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户与角色对应关系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (2, 4, 1);
INSERT INTO `sys_user_role` VALUES (3, 5, 1);
INSERT INTO `sys_user_role` VALUES (5, 7, 1);
INSERT INTO `sys_user_role` VALUES (7, 9, 1);
INSERT INTO `sys_user_role` VALUES (8, 8, 1);
INSERT INTO `sys_user_role` VALUES (10, 11, 1);
INSERT INTO `sys_user_role` VALUES (20, 10, 1);
INSERT INTO `sys_user_role` VALUES (22, 2, 1);
INSERT INTO `sys_user_role` VALUES (28, 6, 1);
INSERT INTO `sys_user_role` VALUES (33, 15, 1);
INSERT INTO `sys_user_role` VALUES (36, 16, 1);
INSERT INTO `sys_user_role` VALUES (40, 1, 1);
INSERT INTO `sys_user_role` VALUES (44, 13, 1);
INSERT INTO `sys_user_role` VALUES (45, 12, 4);
INSERT INTO `sys_user_role` VALUES (46, 14, 1);

-- ----------------------------
-- Table structure for sys_user_token
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_token`;
CREATE TABLE `sys_user_token`  (
  `user_id` bigint(20) NOT NULL,
  `token` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'token',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '过期时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `token`(`token`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统用户Token' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_token
-- ----------------------------
INSERT INTO `sys_user_token` VALUES (1, '81b9ffddcb36c0c521e86147be757bd1', '2022-06-25 04:23:38', '2022-06-24 16:23:38');

-- ----------------------------
-- Table structure for taking_commnt
-- ----------------------------
DROP TABLE IF EXISTS `taking_commnt`;
CREATE TABLE `taking_commnt`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '接单评论id',
  `order_taking_id` bigint(20) NULL DEFAULT NULL COMMENT '接单id',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评论内容',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `mail` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系方式',
  `score` int(11) NULL DEFAULT NULL COMMENT '评分',
  `orders_id` int(11) NULL DEFAULT NULL COMMENT '评论id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 81 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of taking_commnt
-- ----------------------------

-- ----------------------------
-- Table structure for talk
-- ----------------------------
DROP TABLE IF EXISTS `talk`;
CREATE TABLE `talk`  (
  `talk_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '动态id',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `gambit_id` int(11) NULL DEFAULT NULL COMMENT '话题id',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '内容',
  `img` varchar(5000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '图片',
  `status` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '状态 1待审核 2已发布 3已下架',
  `create_time` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `share_num` int(11) NULL DEFAULT NULL COMMENT '分享次数',
  `audit_content` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `is_delete` int(11) NULL DEFAULT NULL,
  `video_url` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`talk_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 181 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of talk
-- ----------------------------

-- ----------------------------
-- Table structure for talk_reward
-- ----------------------------
DROP TABLE IF EXISTS `talk_reward`;
CREATE TABLE `talk_reward`  (
  `reward_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '打赏id',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `talk_id` int(11) NULL DEFAULT NULL COMMENT '动态id',
  `money` int(11) NULL DEFAULT NULL COMMENT '金额',
  `create_time` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`reward_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 134 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of talk_reward
-- ----------------------------

-- ----------------------------
-- Table structure for tb_user
-- ----------------------------
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user`  (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `user_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `user_email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱号',
  `google_open_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '谷歌登录标识',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像',
  `sex` int(11) NULL DEFAULT NULL COMMENT '性别 1男 2女',
  `age` int(4) NULL DEFAULT NULL COMMENT '年龄',
  `open_id` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信小程序openId',
  `mp_open_id` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信App公众号openId',
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新时间',
  `apple_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '苹果id',
  `sys_phone` int(11) NULL DEFAULT NULL COMMENT '手机类型 1安卓 2ios',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态 1正常 2禁用',
  `platform` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '来源 APP 小程序  公众号',
  `jifen` int(11) NULL DEFAULT NULL COMMENT '积分',
  `invitation_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邀请码',
  `inviter_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邀请人邀请码',
  `superior_invitation_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上级的上级邀请码',
  `clientid` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'app推送id',
  `zhi_fu_bao_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付宝名称',
  `zhi_fu_bao` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付宝账号',
  `is_authentication` int(11) NULL DEFAULT NULL COMMENT '是否认证',
  `is_send_msg` int(11) NULL DEFAULT NULL COMMENT '是否推送消息',
  `wx_img` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信提现图片',
  `msg` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '最近一条信息内容',
  `rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '佣金比例',
  `zhi_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '直属佣金',
  `fei_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '非直属佣金',
  `invite_money` decimal(12, 2) NOT NULL COMMENT '分销收益（累计入账-已提现）',
  `consortia_id` int(11) NULL DEFAULT NULL COMMENT '公会id',
  `consortia_orders_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '公会订单抽成',
  `consortia_gift_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '公会礼物抽成',
  `user_ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户ip',
  `ip_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'ip归属地',
  `risk` int(11) NULL DEFAULT NULL COMMENT '是否是风险账号',
  `recently_data` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '年月日 最近一次登录',
  `on_line` int(11) NULL DEFAULT NULL COMMENT '1在线 2下线',
  `baby_model` int(11) NULL DEFAULT NULL COMMENT '儿童模式 1开启 2关闭',
  `baby_pwd` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '儿童模式开启密码',
  `is_new_user` int(1) NULL DEFAULT NULL COMMENT '是否是新用户 1是 2否',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID',
  `staff_community_id` bigint(20) NULL DEFAULT NULL COMMENT '员工工作社区ID（与居民 community_id 分离）',
  `building_id` bigint(20) NULL DEFAULT NULL COMMENT '所属楼栋ID',
  `room_id` bigint(20) NULL DEFAULT NULL COMMENT '所属房间ID',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `id_card` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号',
  `id_card_front` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证正面照',
  `id_card_back` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证背面照',
  `realname_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '实名状态',
  `realname_reject_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '实名驳回原因',
  `growth_value` int(11) NOT NULL DEFAULT 0 COMMENT '成长值',
  `member_level` tinyint(4) NOT NULL DEFAULT 0 COMMENT '会员等级',
  `points` int(11) NOT NULL DEFAULT 0 COMMENT '可用积分',
  `user_type` int(1) NULL DEFAULT 1 COMMENT '用户类型 1普通用户 2vip用户',
  `is_doctor` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否医生：0否 1是',
  `is_service_staff` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否上门员：0否 1是',
  `is_vip` int(1) NULL DEFAULT 0 COMMENT '是否是会员(0不是 1是)',
  PRIMARY KEY (`user_id`) USING BTREE,
  INDEX `idx_tb_user_staff_community_id`(`staff_community_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1267 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_user
-- ----------------------------

-- ----------------------------
-- Table structure for user_address
-- ----------------------------
DROP TABLE IF EXISTS `user_address`;
CREATE TABLE `user_address`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `receiver_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收货人姓名',
  `receiver_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收货人手机号',
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '市',
  `district` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '区',
  `detail_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '详细地址',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '关联社区ID',
  `is_default` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否默认：0否 1是',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_receiver_phone`(`receiver_phone`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户收货地址' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_address
-- ----------------------------

-- ----------------------------
-- Table structure for user_browse
-- ----------------------------
DROP TABLE IF EXISTS `user_browse`;
CREATE TABLE `user_browse`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `by_browse_id` bigint(20) NULL DEFAULT NULL COMMENT '浏览用户id',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新时间',
  `taking_id` bigint(20) NULL DEFAULT NULL COMMENT '接单id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3088 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_browse
-- ----------------------------

-- ----------------------------
-- Table structure for user_certification
-- ----------------------------
DROP TABLE IF EXISTS `user_certification`;
CREATE TABLE `user_certification`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户实名认证id',
  `name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `id_number` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号码',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `create_time` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  `front` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '正面照',
  `back` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '反面照',
  `status` int(255) NULL DEFAULT NULL COMMENT '0审核中1审核成功2拒绝',
  `remek` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '说明',
  `update_time` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改时间',
  `details` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '个人介绍',
  `video_url` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '视频',
  `skill_img` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '技能图片',
  `service_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '服务类型',
  `life_photo` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '生活照',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 170 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_certification
-- ----------------------------

-- ----------------------------
-- Table structure for user_coupon
-- ----------------------------
DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户券ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `coupon_id` bigint(20) NOT NULL COMMENT '优惠券模板ID',
  `coupon_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '优惠券编码（冗余）',
  `coupon_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '优惠券名称（冗余）',
  `amount` decimal(10, 2) NOT NULL COMMENT '抵扣金额（冗余）',
  `min_order_amount` decimal(10, 2) NOT NULL COMMENT '最低订单金额（冗余）',
  `valid_start` datetime(0) NOT NULL COMMENT '有效期开始',
  `valid_end` datetime(0) NOT NULL COMMENT '有效期结束',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1未使用 2已使用 3已过期',
  `used_order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '使用订单号',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '领取时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_coupon_code`(`coupon_code`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户优惠券' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_coupon
-- ----------------------------

-- ----------------------------
-- Table structure for user_favorite
-- ----------------------------
DROP TABLE IF EXISTS `user_favorite`;
CREATE TABLE `user_favorite`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `target_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收藏类型：product/activity/news/neighbor 等',
  `target_id` bigint(20) NOT NULL COMMENT '收藏目标业务ID',
  `target_title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收藏目标标题（冗余展示）',
  `target_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收藏目标图片（冗余展示）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_target`(`user_id`, `target_type`, `target_id`) USING BTREE,
  INDEX `idx_target_type`(`target_type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户收藏' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_favorite
-- ----------------------------

-- ----------------------------
-- Table structure for user_follow
-- ----------------------------
DROP TABLE IF EXISTS `user_follow`;
CREATE TABLE `user_follow`  (
  `follow_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `follow_user_id` bigint(20) NULL DEFAULT NULL COMMENT '关注用户id',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`follow_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 309 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_follow
-- ----------------------------

-- ----------------------------
-- Table structure for user_money
-- ----------------------------
DROP TABLE IF EXISTS `user_money`;
CREATE TABLE `user_money`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '钱包id',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '钱包金额',
  `user_id` bigint(11) NULL DEFAULT NULL COMMENT '用户id',
  `earnings_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '收益钱包',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1199 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_money
-- ----------------------------

-- ----------------------------
-- Table structure for user_money_details
-- ----------------------------
DROP TABLE IF EXISTS `user_money_details`;
CREATE TABLE `user_money_details`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '钱包详情id',
  `user_id` int(11) NULL DEFAULT NULL COMMENT '用户id',
  `by_user_id` int(11) NULL DEFAULT NULL COMMENT '邀请用户id',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标题',
  `classify` int(11) NULL DEFAULT NULL COMMENT '1注册   2购买 3提现',
  `type` int(11) NULL DEFAULT NULL COMMENT '类型（1充值 2.提现）',
  `state` int(11) NULL DEFAULT 1 COMMENT '状态 1待支付 2已到账 3取消',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '金额',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '内容',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3548 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_money_details
-- ----------------------------

-- ----------------------------
-- Table structure for user_preference
-- ----------------------------
DROP TABLE IF EXISTS `user_preference`;
CREATE TABLE `user_preference`  (
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `elder_mode` tinyint(4) NOT NULL DEFAULT 0 COMMENT '长辈模式：0关 1开',
  `font_size` tinyint(4) NOT NULL DEFAULT 0 COMMENT '字号：0标准 1大字 2超大',
  `notify_enabled` tinyint(4) NOT NULL DEFAULT 1 COMMENT '消息通知：0关 1开',
  `health_visible` tinyint(4) NOT NULL DEFAULT 1 COMMENT '健康数据家属可见：0关 1开',
  `location_enabled` tinyint(4) NOT NULL DEFAULT 1 COMMENT '位置授权：0关 1开',
  `push_enabled` tinyint(4) NOT NULL DEFAULT 1 COMMENT '消息推送：0关 1开',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户偏好设置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_preference
-- ----------------------------

-- ----------------------------
-- Table structure for user_vip
-- ----------------------------
DROP TABLE IF EXISTS `user_vip`;
CREATE TABLE `user_vip`  (
  `vip_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会员id',
  `vip_name_type` int(2) NULL DEFAULT NULL COMMENT '会员类型0月1季2年',
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '用户id',
  `create_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '购买时间',
  `end_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '到期时间',
  `is_vip` int(255) NULL DEFAULT NULL COMMENT '1是会员2不是',
  PRIMARY KEY (`vip_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 75 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_vip
-- ----------------------------

-- ----------------------------
-- Table structure for user_visitor
-- ----------------------------
DROP TABLE IF EXISTS `user_visitor`;
CREATE TABLE `user_visitor`  (
  `id` bigint(32) NOT NULL AUTO_INCREMENT COMMENT '访客id',
  `user_id` bigint(32) NULL DEFAULT NULL COMMENT '用户id',
  `by_user_id` bigint(32) NULL DEFAULT NULL COMMENT '访问用户id',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2537 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_visitor
-- ----------------------------

-- ----------------------------
-- Table structure for user_wallet
-- ----------------------------
DROP TABLE IF EXISTS `user_wallet`;
CREATE TABLE `user_wallet`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '钱包ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID，全局唯一',
  `amount` decimal(12, 2) NOT NULL COMMENT '钱包余额（单位：元）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '最后更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户钱包主表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_wallet
-- ----------------------------

-- ----------------------------
-- Table structure for user_wallet_transaction
-- ----------------------------
DROP TABLE IF EXISTS `user_wallet_transaction`;
CREATE TABLE `user_wallet_transaction`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '交易记录ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `transaction_type` int(11) NULL DEFAULT NULL COMMENT '交易类型: 1=充值, 2=消费, 3=退款, 5=系统调整, 6=退保证金',
  `amount` decimal(12, 2) NOT NULL COMMENT '交易金额（正数）',
  `direction` int(11) NULL DEFAULT NULL COMMENT '资金流向: 1=收入, 2=支出',
  `biz_type` int(11) NULL DEFAULT NULL COMMENT '业务类型: 1=会员购买, 2=订单支付, 3=活动奖励, 5=退款, 6=退保证金',
  `biz_id` bigint(20) NULL DEFAULT NULL COMMENT '关联业务ID（如订单ID、会员订单ID）',
  `status` int(11) NULL DEFAULT 1 COMMENT '状态: 1=待处理, 2=已完成, 3=已取消, 4=失败',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易标题',
  `description` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易描述',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '最后更新时间',
  `extra_data` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '扩展信息（如支付方式、渠道等）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户钱包交易记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_wallet_transaction
-- ----------------------------

-- ----------------------------
-- Table structure for verify_code
-- ----------------------------
DROP TABLE IF EXISTS `verify_code`;
CREATE TABLE `verify_code`  (
  `id` bigint(20) NOT NULL COMMENT '主键（雪花 ASSIGN_ID）',
  `phone` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '手机号或邮箱',
  `code` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '验证码',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1未使用 2已使用',
  `expire_time` datetime(0) NOT NULL COMMENT '过期时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_phone`(`phone`) USING BTREE,
  INDEX `idx_phone_code`(`phone`, `code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '短信验证码' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of verify_code
-- ----------------------------

-- ----------------------------
-- Table structure for vip_details
-- ----------------------------
DROP TABLE IF EXISTS `vip_details`;
CREATE TABLE `vip_details`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `vip_name_type` int(2) NULL DEFAULT NULL COMMENT '会员类型0月1季2年',
  `money` decimal(10, 0) NULL DEFAULT NULL COMMENT '会员价格',
  `vip_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '会员名称',
  `rate` decimal(10, 2) NULL DEFAULT NULL,
  `award` decimal(10, 2) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vip_details
-- ----------------------------

-- ----------------------------
-- Table structure for vip_discount
-- ----------------------------
DROP TABLE IF EXISTS `vip_discount`;
CREATE TABLE `vip_discount`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `discount` decimal(10, 0) NULL DEFAULT NULL COMMENT '优惠金币',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vip_discount
-- ----------------------------

-- ----------------------------
-- Table structure for volunteer_activity
-- ----------------------------
DROP TABLE IF EXISTS `volunteer_activity`;
CREATE TABLE `volunteer_activity`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `activity_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '活动编码（业务键）',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '活动标题',
  `cover` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '活动简介',
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '活动详情',
  `start_time` datetime(0) NOT NULL COMMENT '开始时间',
  `end_time` datetime(0) NOT NULL COMMENT '结束时间',
  `location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '活动地点',
  `organizer` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组织方',
  `community_id` bigint(20) NULL DEFAULT NULL COMMENT '所属社区ID，空=平台级',
  `publisher_user_id` bigint(20) NULL DEFAULT NULL COMMENT '发布人用户ID',
  `service_hours` decimal(5, 1) NOT NULL COMMENT '服务时长（小时）',
  `max_count` int(11) NOT NULL DEFAULT 0 COMMENT '最大名额，0不限',
  `registered_count` int(11) NOT NULL DEFAULT 0 COMMENT '已报名人数',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '活动状态：1报名中 2已满 3已结束',
  `state` tinyint(4) NOT NULL DEFAULT 1 COMMENT '上架状态：1上架 2下架',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_volunteer_activity_code`(`activity_code`) USING BTREE,
  INDEX `idx_title`(`title`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_start_time`(`start_time`) USING BTREE,
  INDEX `idx_community_id`(`community_id`) USING BTREE,
  INDEX `idx_volunteer_activity_publisher_user_id`(`publisher_user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '志愿活动' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of volunteer_activity
-- ----------------------------

-- ----------------------------
-- Table structure for volunteer_apply
-- ----------------------------
DROP TABLE IF EXISTS `volunteer_apply`;
CREATE TABLE `volunteer_apply`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '报名ID',
  `activity_id` bigint(20) NOT NULL COMMENT '活动ID',
  `activity_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '活动编码（冗余）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户姓名',
  `user_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户手机号',
  `checkin_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '签到核销码',
  `checkin_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '签到状态：0未签到 1服务中 2已完成',
  `checkin_time` datetime(0) NULL DEFAULT NULL COMMENT '签到时间',
  `checkout_time` datetime(0) NULL DEFAULT NULL COMMENT '签退时间',
  `service_hours` decimal(5, 1) NULL DEFAULT NULL COMMENT '实际服务时长',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：1已报名 2已取消',
  `apply_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '报名时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_volunteer_activity_user`(`activity_id`, `user_id`) USING BTREE,
  UNIQUE INDEX `uk_checkin_code`(`checkin_code`) USING BTREE,
  INDEX `idx_activity_code`(`activity_code`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '志愿活动报名' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of volunteer_apply
-- ----------------------------

-- ----------------------------
-- Table structure for withdraw_record
-- ----------------------------
DROP TABLE IF EXISTS `withdraw_record`;
CREATE TABLE `withdraw_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `biz_source` tinyint(4) NOT NULL DEFAULT 1 COMMENT '业务来源：1分销佣金 2零钱钱包',
  `amount` decimal(12, 2) NOT NULL COMMENT '提现金额',
  `actual_amount` decimal(12, 2) NULL DEFAULT NULL COMMENT '实际到账金额',
  `service_fee` decimal(12, 2) NULL DEFAULT NULL COMMENT '手续费',
  `account_type` int(11) NULL DEFAULT NULL COMMENT '提现账户 1微信 2支付宝',
  `status` int(11) NULL DEFAULT 1 COMMENT '状态 1发起提现 2提现成功 3拒绝提现',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拒绝理由',
  `withdraw_time` datetime(0) NULL DEFAULT NULL COMMENT '转账时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '提现记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of withdraw_record
-- ----------------------------

-- ----------------------------
-- Table structure for withdrawal_account
-- ----------------------------
DROP TABLE IF EXISTS `withdrawal_account`;
CREATE TABLE `withdrawal_account`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `account_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户名称',
  `account_number` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '账户账号',
  `qr_code` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信收款二维码图片URL',
  `type` int(11) NULL DEFAULT NULL COMMENT '账户类型 1支付宝 2微信',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '提现账号' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of withdrawal_account
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
