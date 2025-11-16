/*
 Navicat Premium Data Transfer

 Source Server         : yhd
 Source Server Type    : MySQL
 Source Server Version : 50744
 Source Host           : localhost:3306
 Source Schema         : photographer_order-taking_system

 Target Server Type    : MySQL
 Target Server Version : 50744
 File Encoding         : 65001

 Date: 16/11/2025 16:07:54
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类名称（如约拍、婚礼跟拍、旅拍）',
  `category_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分类编码（唯一标识，如WEDDING_SHOOT）',
  `is_enabled` tinyint(4) NOT NULL DEFAULT 1 COMMENT '是否启用（1=启用，0=禁用）',
  `cover_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分类封面图URL',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分类描述',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_category_code`(`category_code`) USING BTREE COMMENT '分类编码唯一'
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '摄影内容分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '婚礼跟拍', 'WEDDING_SHOOT', 1, 'https://example.com/images/wedding.jpg', '专业婚礼现场拍摄服务', '2025-07-24 19:46:49');
INSERT INTO `category` VALUES (2, '旅拍', 'TRAVEL_PHOTO', 1, 'https://example.com/images/travel.jpg', '国内外旅拍套餐，记录美好旅程', '2025-07-24 19:46:49');
INSERT INTO `category` VALUES (3, '宝宝写真', 'BABY_PHOTO', 1, 'https://example.com/images/baby.jpg', '新生儿及儿童成长写真拍摄', '2025-07-24 19:46:49');
INSERT INTO `category` VALUES (4, '情侣写真', 'COUPLE_PHOTO', 1, 'https://example.com/images/couple.jpg', '情侣专属写真拍摄套餐', '2025-07-24 19:46:49');
INSERT INTO `category` VALUES (5, '商业摄影', 'COMMERCIAL_PHOTO', 1, 'https://example.com/images/commercial.jpg', '产品、广告、企业宣传类拍摄服务', '2025-07-24 19:46:49');
INSERT INTO `category` VALUES (6, '个人写真', 'PERSONAL_PHOTO', 1, 'https://example.com/images/personal.jpg', '个人形象照、职业照拍摄服务', '2025-07-24 19:46:49');

-- ----------------------------
-- Table structure for content_audit
-- ----------------------------
DROP TABLE IF EXISTS `content_audit`;
CREATE TABLE `content_audit`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '审核记录ID',
  `post_id` bigint(20) NOT NULL COMMENT '帖子ID（整体审核的核心对象）',
  `related_image_ids` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '关联图片ID列表（用逗号分隔，如“1,2,3”）',
  `audit_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '审核状态：0=待审核，1=通过，2=拒绝（同步到帖子和所有图片）',
  `audit_user_id` bigint(20) DEFAULT NULL COMMENT '审核人ID（关联管理员表）',
  `audit_rule` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '触发的审核规则（如“图片涉黄”“文案敏感词”）',
  `reject_reason` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '拒绝原因（详细说明，可包含图片问题）',
  `audit_time` datetime(0) DEFAULT NULL COMMENT '审核完成时间',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '审核记录创建时间',
  `ext_info` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '扩展信息（如“违规图片ID：1”“敏感词位置”）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_post_id`(`post_id`) USING BTREE,
  INDEX `idx_audit_status`(`audit_status`) USING BTREE,
  INDEX `idx_audit_user_id`(`audit_user_id`) USING BTREE,
  INDEX `idx_audit_time`(`audit_time`) USING BTREE,
  CONSTRAINT `fk_audit_post` FOREIGN KEY (`post_id`) REFERENCES `posts` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 28 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '帖子整体审核表（含图片）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of content_audit
-- ----------------------------
INSERT INTO `content_audit` VALUES (16, 20, '', 1, 1, '通过', '', '2025-11-08 23:23:46', '2025-11-08 23:23:46', '');
INSERT INTO `content_audit` VALUES (17, 21, '', 1, 1, '通过', '', '2025-11-09 01:04:38', '2025-11-09 01:04:38', '');
INSERT INTO `content_audit` VALUES (18, 22, '', 1, 1, '通过', '', '2025-11-09 01:07:35', '2025-11-09 01:07:35', '');
INSERT INTO `content_audit` VALUES (19, 23, '', 1, 1, '通过', '', '2025-11-09 01:10:14', '2025-11-09 01:10:14', '');
INSERT INTO `content_audit` VALUES (20, 24, '', 1, 1, '通过', '', '2025-11-09 01:15:17', '2025-11-09 01:15:17', '');
INSERT INTO `content_audit` VALUES (21, 25, '', 1, 1, '通过', '', '2025-11-09 01:18:32', '2025-11-09 01:18:32', '');
INSERT INTO `content_audit` VALUES (22, 26, '', 1, 1, '通过', '', '2025-11-11 22:20:57', '2025-11-11 22:20:57', '不错');
INSERT INTO `content_audit` VALUES (23, 27, '', 1, 1, '通过', '', '2025-11-12 18:30:30', '2025-11-12 18:30:30', '好');
INSERT INTO `content_audit` VALUES (24, 28, '', 1, 1, '通过', '', '2025-11-12 22:53:06', '2025-11-12 22:53:06', '好');
INSERT INTO `content_audit` VALUES (25, 29, '', 1, 1, '通过', '', '2025-11-12 22:54:48', '2025-11-12 22:54:48', '好');
INSERT INTO `content_audit` VALUES (26, 30, '', 1, 1, '通过', '', '2025-11-13 10:35:32', '2025-11-13 10:35:32', '我');
INSERT INTO `content_audit` VALUES (27, 31, '', 1, 1, '通过', '', '2025-11-13 11:07:31', '2025-11-13 11:07:31', '我');

-- ----------------------------
-- Table structure for image_library
-- ----------------------------
DROP TABLE IF EXISTS `image_library`;
CREATE TABLE `image_library`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '图片ID',
  `user_id` bigint(20) NOT NULL COMMENT '上传用户ID',
  `post_id` bigint(20) DEFAULT NULL COMMENT '所属帖子ID（关联帖子，明确图片归属）',
  `original_filename` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '原始文件名',
  `storage_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '存储路径',
  `file_size` bigint(20) NOT NULL COMMENT '文件大小（字节）',
  `width` int(11) DEFAULT NULL COMMENT '图片宽度（像素）',
  `height` int(11) DEFAULT NULL COMMENT '图片高度（像素）',
  `format` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '图片格式（JPG/PNG等）',
  `hash` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '图片哈希值（用于去重）',
  `order_num` int(11) NOT NULL DEFAULT 0 COMMENT '图片顺序',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态：0=待审核，1=已通过，2=已拒绝（由帖子审核结果同步）',
  `upload_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `related_id` bigint(20) DEFAULT NULL COMMENT '关联id',
  `related_style` int(11) DEFAULT NULL COMMENT '来源类型（1.帖子，2.评论，3.套餐图片，4.审核图片 , 5.套餐封面图片）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_post_id`(`post_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  CONSTRAINT `fk_image_post` FOREIGN KEY (`post_id`) REFERENCES `posts` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 124 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '图片资源库（关联帖子）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of image_library
-- ----------------------------
INSERT INTO `image_library` VALUES (74, 6, 20, 'iyjaqBdljQwzf1353388fd0952f7cb691adb22ebc09c.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/covers810c686cec2b4f1ca29c4a51995fe4fa.jpg', 12052961, 5994, 3996, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-08 23:23:21', 20, 6);
INSERT INTO `image_library` VALUES (75, 6, 20, 'sKSC3dhV2cmo37aa794e37a9153cc58ec0571672adf2.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents5557347f7a6a4ab780f9195b8d9109d3.jpg', 13712026, 3996, 5994, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-08 23:23:21', 20, 1);
INSERT INTO `image_library` VALUES (76, 6, 20, 'B2SSU9UFt5GNf0eb9cd5cd1abfee8f5e666d1ffbbd52.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contentse54aa997e5b7467ea7ffcb949cadef38.jpg', 15664823, 5804, 3869, 'image/jpeg', 'image/jpeg', 1, 0, '2025-11-08 23:23:21', 20, 1);
INSERT INTO `image_library` VALUES (77, 6, 20, 'GQxcjjukVxGi2ed421439835d7dd6777595327449f52.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents1a65a6fd189b42e487f0a3ba6b161e00.jpg', 12230411, 4955, 3303, 'image/jpeg', 'image/jpeg', 2, 0, '2025-11-08 23:23:21', 20, 1);
INSERT INTO `image_library` VALUES (78, 6, 20, 'ioh6ioXfYkKS851990c82ed89be55e92321107353aeb.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contentsb5ebff862ee74ff8b958e8c0001163c6.jpg', 13564661, 4000, 6000, 'image/jpeg', 'image/jpeg', 3, 0, '2025-11-08 23:23:21', 20, 1);
INSERT INTO `image_library` VALUES (79, 6, 20, '6ajVIRKtme89a7166d88d2c452af211c13836bccd43e.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents5dde6518748643cd9b51a484150dda11.jpg', 9236879, 5994, 3996, 'image/jpeg', 'image/jpeg', 4, 0, '2025-11-08 23:23:21', 20, 1);
INSERT INTO `image_library` VALUES (80, 6, 20, 'PCGw6WkQg0zV6183ae764555bdbaa48339f2397c39e9.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents8a3b8173d60949b0a01df16480485681.jpg', 12895374, 5723, 3815, 'image/jpeg', 'image/jpeg', 5, 0, '2025-11-08 23:23:21', 20, 1);
INSERT INTO `image_library` VALUES (81, 6, 21, 'hts2IXRwcFTi34efed0b919446943422611e17af2e8e.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/coversdf584f5d894f4b46824aa515f55ba795.jpg', 8630940, 5736, 3226, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-09 01:03:59', 21, 6);
INSERT INTO `image_library` VALUES (82, 6, 21, 'TeFp8Ym7AAgsb1ad21dd018114414b3d8a2fb1885e46.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contentsaac3cfee595f48bfb227a4c946ef0e9c.jpg', 9206884, 5965, 3355, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-09 01:03:59', 21, 1);
INSERT INTO `image_library` VALUES (83, 6, 21, 'ZPOFT0aSGIPtd539e992d360142b4b870a808ece5407.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents0adc3035477846aba42fdaa118cb15f4.jpg', 15124898, 6000, 3375, 'image/jpeg', 'image/jpeg', 1, 0, '2025-11-09 01:03:59', 21, 1);
INSERT INTO `image_library` VALUES (84, 6, 22, 'Yj161YpAlyz0ab5ba5ddf1e68f4b5137500ef9fa7ec0.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/covers1e936e64522c4fe18c42d9eb0164cd02.jpg', 5957133, 6000, 3375, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-09 01:07:22', 22, 6);
INSERT INTO `image_library` VALUES (85, 6, 22, 'GEOPZnOB3vsg0505241ee211189fa3bf8caa28ed726a.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents24f28f60dfe444098cf8365fdb7621ef.jpg', 9058968, 6000, 3375, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-09 01:07:22', 22, 1);
INSERT INTO `image_library` VALUES (86, 6, 23, 'RhrwPxczfCvw401c275c7d1166335e5361b2209bded4.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/coverse3217cb8188d46df94995b54a28f510a.jpg', 7701422, 3088, 4632, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-09 01:10:00', 23, 6);
INSERT INTO `image_library` VALUES (87, 6, 23, 'Y6xHGxJylMzm04d3cb175c9b93ab4deed511b6cd859c.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents5c05abb8cf3443b18c413b69adb2b03a.jpg', 13790273, 3405, 5108, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-09 01:10:00', 23, 1);
INSERT INTO `image_library` VALUES (88, 6, 24, 'ywRLzzSPjF0Dabf13bf5896d07c58c13a6a0dc167dd9.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/covers0959ff6180af479685064c0809401270.jpg', 9013205, 6000, 2553, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-09 01:14:45', 24, 6);
INSERT INTO `image_library` VALUES (89, 6, 24, '214vRqTqk8a3ea728e8e87e0d7e0864b6aec7bda05a1.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contentsfd4e14fdf51c40a5b4eaac6a4bdb6a67.jpg', 5912325, 6000, 2553, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-09 01:14:45', 24, 1);
INSERT INTO `image_library` VALUES (90, 6, 24, 'fQ7vUTY2Rnb0ee128c9269a27da2e6fc87b8a22bcb80.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents7a486606c80b44d6b204c89507718707.jpg', 6919073, 6000, 2553, 'image/jpeg', 'image/jpeg', 1, 0, '2025-11-09 01:14:45', 24, 1);
INSERT INTO `image_library` VALUES (91, 6, 25, '7mlMzgI53s1pab71b6b6fe3ebd9e21164b1f1285e227.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/coversa49ac2c4efa54fae8597a2c36ca1beda.jpg', 10562848, 5608, 3739, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-09 01:18:18', 25, 6);
INSERT INTO `image_library` VALUES (92, 6, 25, 'NEFeOGBTUd53c119e6b60b470cdfaa8902c18e9ffcc5.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contentsef1d164bb5174828ba4f150de3fa71fa.jpg', 12995533, 6000, 4000, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-09 01:18:18', 25, 1);
INSERT INTO `image_library` VALUES (93, 6, NULL, 'sEto6d2fMmwNf1353388fd0952f7cb691adb22ebc09c.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/covers73645ba87fb14be98421d027f89bdb37.jpg', 12052961, 5994, 3996, 'image/jpeg', 'image/jpeg', 0, 1, '2025-11-11 20:30:24', 17, 5);
INSERT INTO `image_library` VALUES (94, 6, NULL, 'LkcVQ3d6LmT62fae97c5efa2cd455a7a9e783fc89809.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/images40947ad2906f4808affd808c9da25d15.jpg', 9691483, 3702, 5553, 'image/jpeg', 'image/jpeg', 0, 1, '2025-11-11 20:30:30', 17, 3);
INSERT INTO `image_library` VALUES (95, 6, NULL, 'xqHcX329PY5z57df44e73020d792b58c1c1b06fe5899.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/covers8084dd0a4eeb484fae2c15615b94ee8b.jpg', 11196343, 6000, 3375, 'image/jpeg', 'image/jpeg', 0, 1, '2025-11-11 20:43:05', 18, 5);
INSERT INTO `image_library` VALUES (96, 6, NULL, 'dT2wNyTN66Odf42a56df9a5067a6305f6b6c07125bb2.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/images5fe73b2b268a4c16b78f520308d4cdbd.jpg', 9753413, 5969, 3358, 'image/jpeg', 'image/jpeg', 0, 1, '2025-11-11 20:43:12', 18, 3);
INSERT INTO `image_library` VALUES (97, 6, NULL, 'xc8MKXc52XhB3dc83347e5fcf4b4def37213f13c4630.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/covers112a444bf8c948f88fccaf9e84d8b215.jpg', 11191185, 3376, 5064, 'image/jpeg', 'image/jpeg', 0, 1, '2025-11-11 20:53:21', 19, 5);
INSERT INTO `image_library` VALUES (98, 6, NULL, 'zw5hW1C1cU6n423dfaac24603bc5dd880ee277fe2b5f.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/images84b1bc6125714e76bc8df3d3d1e094f2.jpg', 6957434, 3376, 5064, 'image/jpeg', 'image/jpeg', 0, 1, '2025-11-11 20:53:27', 19, 3);
INSERT INTO `image_library` VALUES (99, 6, NULL, 'wlSlk9zaZoANf93a37035c8cf7240582be9ce5b29bcf.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/images0c1b928f1e12499ba8b270dabe54e795.jpg', 8206628, 3376, 5064, 'image/jpeg', 'image/jpeg', 1, 1, '2025-11-11 20:53:33', 19, 3);
INSERT INTO `image_library` VALUES (100, 6, NULL, 'N9ZlKmZ70LSE2c7f6a4ba75dd8fff2119ea36c87a566.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/imagesa79d3688c1a1469092386802b8dbf318.jpg', 8913117, 5064, 3376, 'image/jpeg', 'image/jpeg', 2, 1, '2025-11-11 20:53:45', 19, 3);
INSERT INTO `image_library` VALUES (101, 6, 26, 'eICebExpVUAb423dfaac24603bc5dd880ee277fe2b5f.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/covers384c9162b7ea40ac963876ce4b29de98.jpg', 6957434, 3376, 5064, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-11 22:20:03', 26, 6);
INSERT INTO `image_library` VALUES (102, 6, 26, '1YVeQCCxC7Ri3dc83347e5fcf4b4def37213f13c4630.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents5a37a710061444db88a0615e111660e2.jpg', 11191185, 3376, 5064, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-11 22:20:03', 26, 1);
INSERT INTO `image_library` VALUES (103, 6, 26, 'Qx1orYnzA0zY6d1ffc99a2602ff1c844ad29696ad192.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents8ed3e2f8191840f1b11717a41e692418.jpg', 9455446, 5064, 3376, 'image/jpeg', 'image/jpeg', 1, 0, '2025-11-11 22:20:03', 26, 1);
INSERT INTO `image_library` VALUES (104, 6, 26, 'ZQoQYp3cqwDPf93a37035c8cf7240582be9ce5b29bcf.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contentsa2f5344cb0c945c8ba61110416ad6568.jpg', 8206628, 3376, 5064, 'image/jpeg', 'image/jpeg', 2, 0, '2025-11-11 22:20:03', 26, 1);
INSERT INTO `image_library` VALUES (105, 6, NULL, 'I4MrYsWMWrbgdaf7268d270a3f0a88a83f085d271a6c.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/covers160d5aaed255466bb53d70b927a48d27.jpg', 15873728, 4000, 6000, 'image/jpeg', 'image/jpeg', 0, 1, '2025-11-12 18:27:10', 20, 5);
INSERT INTO `image_library` VALUES (106, 6, NULL, 'rr239D7MzZQy74a59dee70bce8937da0c7d6c7f43c8b.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/images9fced305dc1a4c54b106e5df6c0e3e33.jpg', 14127718, 6000, 4000, 'image/jpeg', 'image/jpeg', 0, 1, '2025-11-12 18:27:50', 20, 3);
INSERT INTO `image_library` VALUES (107, 6, NULL, 'o5Q6KfmHSiixbd9ffea87d1d0de8bdaaeb05ca4e4fe9.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/images00bdb38454f34caabb6c42ee11a88a63.jpg', 12886159, 4000, 6000, 'image/jpeg', 'image/jpeg', 1, 1, '2025-11-12 18:27:56', 20, 3);
INSERT INTO `image_library` VALUES (108, 6, NULL, 'BOFDpd1gEBBfa68e8c8b4703e0e518d38b2ae82d1315.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/imagesc60be54a6c6a427d85c9d17da2cfd08a.jpg', 13212403, 6000, 4000, 'image/jpeg', 'image/jpeg', 2, 1, '2025-11-12 18:28:09', 20, 3);
INSERT INTO `image_library` VALUES (109, 6, 27, '5O5mh7kpY5vOd64d1e51be95dde7bd6869fe14136746.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/covers481c1f0998014d608e8153558d33330c.jpg', 19947860, 4000, 6000, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-12 18:29:54', 27, 6);
INSERT INTO `image_library` VALUES (110, 6, 27, 'D9An6XgsQrQh74a59dee70bce8937da0c7d6c7f43c8b.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents6754712369bf44cc946f172b18a8569e.jpg', 14127718, 6000, 4000, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-12 18:29:54', 27, 1);
INSERT INTO `image_library` VALUES (111, 6, 27, 'EuJCDsmL0fwRbd9ffea87d1d0de8bdaaeb05ca4e4fe9.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents4333d09c447b4e09a3f1f0d1b4508e87.jpg', 12886159, 4000, 6000, 'image/jpeg', 'image/jpeg', 1, 0, '2025-11-12 18:29:55', 27, 1);
INSERT INTO `image_library` VALUES (112, 7, 28, 'tmp_20644e2d83cdf55eb48e9560417c7cbd.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/covers85f863e9046b436f90cb37fa196cf2e1.jpg', 205538, 1707, 1280, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-12 22:51:35', 28, 6);
INSERT INTO `image_library` VALUES (113, 7, 28, 'tmp_2cb4ba160699c93c4b1c9998fcca8eb1.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contentsb9cc3a601b9c41b5be26d71cbb55ab98.jpg', 192292, 1280, 1707, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-12 22:51:35', 28, 1);
INSERT INTO `image_library` VALUES (114, 7, 29, 'tmp_4407b1ee2291a01238c53fdceb4b76be.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/covers738558f7d2254f049512c6c852383ddc.jpg', 326726, 1280, 1707, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-12 22:54:18', 29, 6);
INSERT INTO `image_library` VALUES (115, 7, 29, 'tmp_8e886390629a1ebe9f7da250be0510f8.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents62dc6c41f52741cc8f18928215b8e051.jpg', 280468, 1280, 1707, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-12 22:54:18', 29, 1);
INSERT INTO `image_library` VALUES (116, 6, 30, '7at67i2Qngqqa81bfe5f81161b5505e692ae89149a0f.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/covers2aad8f67ac9c49bb9d678e5463b867cc.jpg', 15638278, 6000, 4000, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-13 10:35:07', 30, 6);
INSERT INTO `image_library` VALUES (117, 6, 30, 'QmN2s3xNYZni9a89297066b0c8e2c2a7b75be04ca2f2.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents9a0125e7a5ed4a939af599ce9a3f5ecb.jpg', 10217647, 5251, 3501, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-13 10:35:07', 30, 1);
INSERT INTO `image_library` VALUES (118, 6, 30, 'f04fWMovmUp72517bcf4d609b5e9bc63cdfbeb7240fc.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents8a2ee62b075a455287947e7c8ea2c16e.jpg', 13364246, 6000, 4000, 'image/jpeg', 'image/jpeg', 1, 0, '2025-11-13 10:35:07', 30, 1);
INSERT INTO `image_library` VALUES (119, 6, 30, 'xHCRd6nqpq5ie6434fbe4b518a68383334feef79cf26.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contentsd9c2ca5a68d441df96cabbedf96dfda9.jpg', 10962865, 5465, 3643, 'image/jpeg', 'image/jpeg', 2, 0, '2025-11-13 10:35:07', 30, 1);
INSERT INTO `image_library` VALUES (120, 6, NULL, 'kjkpD9CS2wV2e0ba3489dfcdd1e90743ec08c864699b.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/covers77c98b1ffae94c57b57f664c2c0c6167.jpg', 16831128, 6000, 4000, 'image/jpeg', 'image/jpeg', 0, 1, '2025-11-13 11:05:24', 21, 5);
INSERT INTO `image_library` VALUES (121, 6, NULL, '1yPTPKaVPZS2ab71b6b6fe3ebd9e21164b1f1285e227.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/package/imagesc616f32ac3364a21a7bb09ba003ca16d.jpg', 10562848, 5608, 3739, 'image/jpeg', 'image/jpeg', 0, 1, '2025-11-13 11:05:38', 21, 3);
INSERT INTO `image_library` VALUES (122, 6, 31, 'VF38Md7XgQda924c2d9ff51138477e6548d490679200.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/covers601c371ff7e04cdb91bbd2fa01f1ddaa.jpg', 12997713, 6000, 4000, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-13 11:06:37', 31, 6);
INSERT INTO `image_library` VALUES (123, 6, 31, 'KtyLKUzcfDqVa74c374982bcdb43a7cdccf57aa5b0f4.jpg', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/contents20f22aa6b62c41868c1e3da3a8f202fd.jpg', 12369587, 6000, 4000, 'image/jpeg', 'image/jpeg', 0, 0, '2025-11-13 11:06:37', 31, 1);

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '订单编号（唯一，格式：YYYYMMDD+随机数）',
  `customer_id` bigint(20) NOT NULL COMMENT '客户用户ID（关联user表）',
  `photographer_id` bigint(20) NOT NULL COMMENT '摄影师ID（关联photographer表）',
  `package_id` bigint(20) NOT NULL COMMENT '套餐ID（关联packages表）',
  `package_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '套餐标题（冗余存储，避免关联查询）',
  `price` decimal(10, 2) DEFAULT NULL COMMENT '实际支付金额',
  `original_price` decimal(10, 2) DEFAULT NULL COMMENT '套餐原价',
  `people_count` int(11) NOT NULL DEFAULT 1 COMMENT '实际参与人数',
  `service_date` date DEFAULT NULL COMMENT '预约服务日期',
  `service_time` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '预约服务时间（如\"14:00-16:00\"）',
  `service_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '服务地点',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '订单状态：0=待支付，1=已支付，2=服务中，3=已完成，4=已取消，5=退款中，6=已退款',
  `payment_type` tinyint(4) DEFAULT NULL COMMENT '支付方式：1=微信，2=支付宝',
  `payment_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '第三方支付单号（如微信支付单号）',
  `payment_time` datetime(0) DEFAULT NULL COMMENT '支付时间',
  `cancel_reason` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '取消原因',
  `cancel_time` datetime(0) DEFAULT NULL COMMENT '取消时间',
  `refund_amount` decimal(10, 2) DEFAULT NULL COMMENT '退款金额',
  `refund_reason` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '退款原因',
  `refund_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '退款单号',
  `refund_time` datetime(0) DEFAULT NULL COMMENT '退款完成时间',
  `admin_note` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '管理员备注（用于异常处理）',
  `contact_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '联系人电话',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '订单创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '订单更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no`) USING BTREE COMMENT '订单编号唯一',
  INDEX `idx_customer_id`(`customer_id`) USING BTREE COMMENT '按客户查询订单',
  INDEX `idx_photographer_id`(`photographer_id`) USING BTREE COMMENT '按摄影师查询订单',
  INDEX `idx_package_id`(`package_id`) USING BTREE COMMENT '按套餐查询订单',
  INDEX `idx_status`(`status`) USING BTREE COMMENT '按订单状态筛选',
  INDEX `idx_create_time`(`create_time`) USING BTREE COMMENT '按创建时间排序',
  INDEX `idx_service_date`(`service_date`) USING BTREE COMMENT '按服务日期筛选',
  CONSTRAINT `fk_order_customer` FOREIGN KEY (`customer_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_order_package` FOREIGN KEY (`package_id`) REFERENCES `packages` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_order_photographer` FOREIGN KEY (`photographer_id`) REFERENCES `photographer` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 40 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '摄影套餐订单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of orders
-- ----------------------------
INSERT INTO `orders` VALUES (13, '20250815001', 1, 8, 6, '高端婚纱摄影套餐', 6999.00, 8999.00, 2, '2025-08-12', '09:00-19:00', '上海市黄浦区外滩婚纱基地', 0, 1, 'WX20250801001', '2025-08-01 16:30:00', NULL, NULL, NULL, NULL, NULL, NULL, '客户确认成片满意', '陈小姐', '13812345678', '2025-08-13 16:15:23', '2025-08-20 01:23:34');
INSERT INTO `orders` VALUES (14, '20250815002', 2, 8, 7, '亲子互动写真套餐', 1299.00, 1699.00, 3, '2025-08-15', '14:00-16:00', '北京市朝阳区亲子摄影馆', 2, 2, 'ALIPAY20250805002', '2025-08-05 10:15:00', NULL, NULL, NULL, NULL, NULL, NULL, '摄影师已到店，拍摄进行中', '李先生', '13987654321', '2025-08-13 16:15:23', '2025-08-13 16:15:23');
INSERT INTO `orders` VALUES (15, '20250815003', 3, 9, 8, '电商产品摄影套餐', 2680.00, 3280.00, 1, '2025-08-20', '09:00-17:00', '广州市天河区电商摄影工作室', 1, 1, 'WX20250810003', '2025-08-10 09:40:00', NULL, NULL, NULL, NULL, NULL, NULL, '样品已邮寄，等待拍摄', '王经理', '13756789012', '2025-08-13 16:15:23', '2025-08-13 16:15:23');
INSERT INTO `orders` VALUES (16, '20250815004', 4, 10, 9, '轻氧风个人写真', 1899.00, 2399.00, 1, '2025-08-25', '15:00-18:00', '深圳市南山区艺术空间', 4, NULL, NULL, NULL, '临时出差无法前往', '2025-08-12 11:20:00', NULL, NULL, NULL, NULL, NULL, '张女士', '13623456789', '2025-08-13 16:15:23', '2025-08-13 16:15:23');
INSERT INTO `orders` VALUES (17, '20250815005', 5, 10, 10, '企业团队形象拍摄', 3980.00, 4580.00, 20, '2025-08-05', '09:00-12:00', '杭州市西湖区某公司总部', 1, 2, 'ALIPAY20250728005', '2025-07-28 16:30:00', NULL, NULL, 3980.00, '团队活动取消', 'REFUND20250801005', '2025-08-01 14:20:00', '企业申请全额退款，审核通过', '刘经理', '13589012345', '2025-08-13 16:15:23', '2025-08-19 01:49:54');
INSERT INTO `orders` VALUES (18, '20250815006', 5, 8, 15, '夏日清新写真套餐-更新版', 1399.00, 1799.00, 2, '2025-09-01', '10:00-13:00', '成都市锦江区摄影工作室', 1, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '赵女士', '13467890123', '2025-08-13 16:15:23', '2025-08-19 01:50:01');
INSERT INTO `orders` VALUES (19, 'ORD17629196399444489', 6, 12, 17, '昆明jk', NULL, NULL, 1, '2025-11-12', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 11:53:59', '2025-11-12 11:53:59');
INSERT INTO `orders` VALUES (20, 'ORD17629302060047095', 6, 12, 19, '垂丝海棠套餐', NULL, NULL, 1, '2025-11-12', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 14:50:06', '2025-11-12 14:50:06');
INSERT INTO `orders` VALUES (21, 'ORD17629309333448800', 6, 12, 19, '垂丝海棠套餐', NULL, NULL, 1, '2025-11-12', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 15:02:13', '2025-11-12 15:02:13');
INSERT INTO `orders` VALUES (22, 'ORD17629314686295847', 6, 12, 19, '垂丝海棠套餐', NULL, NULL, 1, '2025-11-12', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 15:11:08', '2025-11-12 15:11:08');
INSERT INTO `orders` VALUES (23, 'ORD17629358161222369', 6, 12, 17, '昆明jk', NULL, NULL, 1, '2025-11-12', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 16:23:36', '2025-11-12 16:23:36');
INSERT INTO `orders` VALUES (24, 'ORD17629360535137544', 6, 12, 17, '昆明jk', NULL, NULL, 1, '2025-11-12', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 16:27:33', '2025-11-12 16:27:33');
INSERT INTO `orders` VALUES (25, 'ORD17629363876462519', 6, 12, 19, '垂丝海棠套餐', NULL, NULL, 1, '2025-11-12', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 16:33:07', '2025-11-12 16:33:07');
INSERT INTO `orders` VALUES (26, 'ORD17629429971178854', 6, 12, 19, '垂丝海棠套餐', NULL, NULL, 1, '2025-11-12', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 18:23:17', '2025-11-12 18:23:17');
INSERT INTO `orders` VALUES (27, 'ORD17629430197679636', 6, 12, 19, '垂丝海棠套餐', NULL, NULL, 1, '2025-11-12', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 18:23:39', '2025-11-12 18:23:39');
INSERT INTO `orders` VALUES (28, 'ORD17629434571548319', 6, 12, 20, '氛围感跟拍', NULL, NULL, 1, '2025-11-13', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 18:30:57', '2025-11-12 18:30:57');
INSERT INTO `orders` VALUES (29, 'ORD17629588614026841', 6, 12, 20, '氛围感跟拍', NULL, NULL, 1, '2025-11-13', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 22:47:41', '2025-11-12 22:47:41');
INSERT INTO `orders` VALUES (30, 'ORD17629589141446036', 6, 12, 17, '昆明jk', NULL, NULL, 1, '2025-11-13', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 22:48:34', '2025-11-12 22:48:34');
INSERT INTO `orders` VALUES (31, 'ORD17629594181475408', 7, 8, 6, '高端婚纱摄影套餐', NULL, NULL, 2, '2025-11-12', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 22:56:58', '2025-11-12 22:56:58');
INSERT INTO `orders` VALUES (32, 'ORD17629594821709442', 8, 8, 6, '高端婚纱摄影套餐', NULL, NULL, 38, '2025-11-18', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-12 22:58:02', '2025-11-12 22:58:02');
INSERT INTO `orders` VALUES (33, 'ORD17629985218742191', 6, 12, 20, '氛围感跟拍', NULL, NULL, 1, '2025-11-13', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-13 09:48:41', '2025-11-13 09:48:41');
INSERT INTO `orders` VALUES (34, 'ORD17630030261259133', 6, 12, 20, '氛围感跟拍', NULL, NULL, 1, '2025-11-13', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-13 11:03:46', '2025-11-13 11:03:46');
INSERT INTO `orders` VALUES (35, 'ORD17630033431408840', 6, 12, 21, '测试', NULL, NULL, 1, '2025-11-13', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-13 11:09:03', '2025-11-13 11:09:03');
INSERT INTO `orders` VALUES (36, 'ORD17632782961566833', 6, 12, 18, '测试', NULL, NULL, 1, '2025-11-16', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-16 15:31:36', '2025-11-16 15:31:36');
INSERT INTO `orders` VALUES (37, 'ORD17632783208703681', 6, 12, 18, '测试', NULL, NULL, 1, '2025-11-16', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-16 15:32:00', '2025-11-16 15:32:00');
INSERT INTO `orders` VALUES (38, 'ORD17632787466754113', 6, 12, 21, '测试', NULL, NULL, 1, '2025-11-16', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-16 15:39:06', '2025-11-16 15:39:06');
INSERT INTO `orders` VALUES (39, 'ORD17632789225029250', 6, 12, 21, '测试', NULL, NULL, 1, '2025-11-16', NULL, NULL, 7, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-11-16 15:42:02', '2025-11-16 15:42:02');

-- ----------------------------
-- Table structure for packages
-- ----------------------------
DROP TABLE IF EXISTS `packages`;
CREATE TABLE `packages`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '套餐ID',
  `photographer_id` bigint(20) NOT NULL COMMENT '所属摄影师ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '套餐标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '套餐详情描述（包含服务项，如HTML格式）',
  `price` decimal(10, 2) NOT NULL COMMENT '套餐价格',
  `original_price` decimal(10, 2) DEFAULT NULL COMMENT '原价（用于显示折扣）',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态：0=草稿，1=上架，2=下架',
  `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序权重（越大越靠前）',
  `valid_days` int(11) DEFAULT NULL COMMENT '有效期（天，NULL表示永久有效）',
  `min_people` int(11) NOT NULL DEFAULT 1 COMMENT '最低人数',
  `max_people` int(11) DEFAULT NULL COMMENT '最高人数（NULL表示无限制）',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '标签（逗号分隔，如\"婚纱,外景\"）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `online_time` datetime(0) DEFAULT NULL COMMENT '上架时间',
  `offline_time` datetime(0) DEFAULT NULL COMMENT '下架时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_photographer_id`(`photographer_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_price`(`price`) USING BTREE,
  CONSTRAINT `fk_package_photographer` FOREIGN KEY (`photographer_id`) REFERENCES `photographer` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '摄影师套餐主表（含图片ID列表，单表实现）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of packages
-- ----------------------------
INSERT INTO `packages` VALUES (6, 8, '高端婚纱摄影套餐', '<p>【套餐内容】</p><ul><li>首席摄影师全程跟拍10小时</li><li>内外景双场景拍摄</li><li>精修照片50张+相册2本</li><li>提供婚纱礼服3套</li></ul><p>需提前15天预约，有效期1年</p>', 6999.00, 8999.00, 1, 10, 365, 2, 2, '婚纱,外景,高端', '2025-08-01 15:47:30', '2025-08-01 16:05:34', '2025-01-10 00:00:00', NULL);
INSERT INTO `packages` VALUES (7, 8, '亲子互动写真套餐', '<p>【套餐内容】</p><ul><li>专业摄影师拍摄2小时</li><li>精修照片20张+8寸相册</li><li>提供亲子服装各1套</li><li>赠送电子相册1份</li></ul><p>适合2-4人家庭，周末可约</p>', 1299.00, 1699.00, 1, 8, 180, 2, 4, '亲子,儿童,室内', '2025-08-01 15:47:30', '2025-08-01 16:05:34', '2025-02-15 00:00:00', NULL);
INSERT INTO `packages` VALUES (8, 9, '电商产品摄影套餐', '<p>【套餐内容】</p><ul><li>产品主图5张+场景图10张</li><li>专业修图+白底图处理</li><li>支持服装/饰品/小家电类产品</li><li>7天内交付成片</li></ul><p>提供拍摄方案参考，需邮寄样品</p>', 2680.00, 3280.00, 1, 5, 90, 1, 1, '商业,产品,电商', '2025-08-01 15:47:30', '2025-08-01 16:05:34', '2025-03-01 00:00:00', NULL);
INSERT INTO `packages` VALUES (9, 10, '轻氧风个人写真', '<p>【套餐内容】</p><ul><li>3小时拍摄+3组造型</li><li>精修18张+10寸摆台</li><li>含化妆造型服务</li><li>赠送所有原片</li></ul><p>适合少女/职场女性，无隐形消费</p>', 1899.00, 2399.00, 1, 7, 120, 1, 1, '个人,艺术,清新', '2025-08-01 15:47:30', '2025-08-01 16:05:34', '2025-01-20 00:00:00', NULL);
INSERT INTO `packages` VALUES (10, 10, '企业团队形象拍摄', '<p>【套餐内容】</p><ul><li>团队合影+个人形象照组合</li><li>精修照片30张+排版设计</li><li>可上门拍摄（市区内）</li><li>提供简单补光设备</li></ul><p>适合10-50人团队，需提前7天预约</p>', 3980.00, 4580.00, 1, 6, 60, 10, 50, '企业,团队,商务', '2025-08-01 15:47:30', '2025-08-01 16:05:34', '2025-02-05 00:00:00', NULL);
INSERT INTO `packages` VALUES (15, 8, '夏日清新写真套餐-更新版', '<p>包含：</p><ul><li>室内拍摄3组</li><li>精修照片40张</li><li>8寸相册一本</li><li>电子相册一份</li></ul>', 1399.00, 1799.00, 1, 0, 365, 1, 3, '写真,清新,夏日,限时优惠', '2025-08-06 21:21:12', '2025-08-13 01:33:24', '2025-08-13 00:00:00', '2025-12-31 23:59:59');
INSERT INTO `packages` VALUES (17, 12, '昆明jk', '可以', 100.00, 200.00, 0, 0, 1, 1, 2, 'jk', '2025-11-11 20:39:41', '2025-11-11 20:39:41', NULL, NULL);
INSERT INTO `packages` VALUES (18, 12, '测试', '过年', 100.00, 200.00, 0, 0, 2, 1, 2, '测试无', '2025-11-11 20:43:22', '2025-11-11 20:43:22', NULL, NULL);
INSERT INTO `packages` VALUES (19, 12, '垂丝海棠套餐', '特别出片的垂丝海棠', 200.00, 300.00, 0, 0, 2, 1, 1, '垂丝海棠花拍摄', '2025-11-11 21:03:42', '2025-11-11 21:03:42', NULL, NULL);
INSERT INTO `packages` VALUES (20, 12, '氛围感跟拍', '乐队跟拍我们是专业的', 200.00, 400.00, 0, 0, 2, 1, 2, '酒吧', '2025-11-12 18:28:24', '2025-11-12 18:28:24', NULL, NULL);
INSERT INTO `packages` VALUES (21, 12, '测试', '欢迎预约', 100.00, 200.00, 0, 0, NULL, 1, 2, '苗服', '2025-11-13 11:05:50', '2025-11-13 11:05:50', NULL, NULL);

-- ----------------------------
-- Table structure for photographer
-- ----------------------------
DROP TABLE IF EXISTS `photographer`;
CREATE TABLE `photographer`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `real_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '真实姓名（用于资质认证）',
  `id_card` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '身份证号（需加密存储）',
  `gender` tinyint(4) DEFAULT NULL COMMENT '性别：0-女，1-男，2-保密',
  `working_years` tinyint(4) DEFAULT NULL COMMENT '从业时间（年）',
  `certification_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '审核状态：0-未提交，1-审核中，2-已通过，3-已拒绝',
  `specialty` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '擅长领域（如“婚礼摄影”“商业写真”，多个用逗号分隔）',
  `location` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '常驻地点（如“北京市朝阳区”）',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '个人简述（摄影师自我介绍）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `user_id` bigint(20) DEFAULT NULL COMMENT '关联用户表的ID',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '电话',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_id_card`(`id_card`) USING BTREE COMMENT '身份证号唯一约束',
  INDEX `idx_certification_status`(`certification_status`) USING BTREE COMMENT '按审核状态筛选',
  INDEX `idx_location`(`location`) USING BTREE COMMENT '按常驻地点筛选',
  INDEX `idx_working_years`(`working_years`) USING BTREE COMMENT '按从业时间筛选',
  INDEX `fk_photographer_user`(`user_id`) USING BTREE,
  CONSTRAINT `fk_photographer_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '摄影师信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photographer
-- ----------------------------
INSERT INTO `photographer` VALUES (8, '张三', '310101199505056789', 0, 5, 1, '旅拍,风光摄影,人像写真', '上海市黄浦区', '专注旅拍5年，走过20+城市，擅长结合风景与人物情绪，风格清新自然', '2025-07-25 15:04:23', '2025-07-29 13:14:22', 1, '');
INSERT INTO `photographer` VALUES (9, '李四', '440101199203034567', 1, 3, 3, '商业摄影,产品拍摄', '广州市天河区', '曾任职于广告公司，擅长商业产品拍摄，现独立接单', '2025-07-25 15:04:23', '2025-07-29 13:14:22', 2, '');
INSERT INTO `photographer` VALUES (10, '王五', '510101199807078901', 0, 2, 0, '个人写真,情侣写真,古风摄影', '成都市锦江区', '新锐摄影师，擅长古风和日系写真，风格细腻，注重光影层次', '2025-07-25 15:04:23', '2025-07-29 13:14:22', 3, '');
INSERT INTO `photographer` VALUES (11, '赵六', '330101198810102345', 1, 10, 2, '商业摄影,产品拍摄,企业形象照', '杭州市西湖区', '10年商业摄影经验，服务过华为、阿里等企业，擅长用光影突出产品质感', '2025-07-25 15:04:23', '2025-07-29 13:14:22', 4, '');
INSERT INTO `photographer` VALUES (12, '游航燈', '500234200405201732', 1, 3, 2, NULL, NULL, NULL, '2025-07-25 17:43:50', '2025-11-12 11:04:02', 6, '17830311879');

-- ----------------------------
-- Table structure for photographer_schedule
-- ----------------------------
DROP TABLE IF EXISTS `photographer_schedule`;
CREATE TABLE `photographer_schedule`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '档期ID',
  `photographer_id` bigint(20) NOT NULL COMMENT '关联摄影师ID',
  `date` date NOT NULL COMMENT '档期日期（按天维度）',
  `start_time` time(0) NOT NULL COMMENT '开始时间（如 09:00:00）',
  `end_time` time(0) NOT NULL COMMENT '结束时间（如 18:00:00）',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态：0=可预约，1=已预订，2=休息/不可用，3=已过期',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '关联订单ID（若已被预订，则记录订单编号）',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注信息（例如：拍摄类型、节假日说明等）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_schedule_photographer`(`photographer_id`) USING BTREE,
  INDEX `fk_schedule_order`(`order_no`) USING BTREE,
  CONSTRAINT `fk_schedule_photographer` FOREIGN KEY (`photographer_id`) REFERENCES `photographer` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 48 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '摄影师档期表（用于预约与订单绑定）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photographer_schedule
-- ----------------------------
INSERT INTO `photographer_schedule` VALUES (31, 12, '2024-01-15', '09:00:00', '12:00:00', 0, '13', '上午档期', '2025-11-10 21:40:59', '2025-11-10 21:40:59');
INSERT INTO `photographer_schedule` VALUES (32, 12, '2024-01-15', '14:00:00', '18:00:00', 1, '14', '下午已被预订', '2025-11-10 21:40:59', '2025-11-10 21:40:59');
INSERT INTO `photographer_schedule` VALUES (33, 12, '2024-01-16', '10:00:00', '16:00:00', 0, '15', '全天可预约', '2025-11-10 21:40:59', '2025-11-10 21:40:59');
INSERT INTO `photographer_schedule` VALUES (34, 12, '2024-01-17', '09:00:00', '12:00:00', 2, '16', '上午休息', '2025-11-10 21:40:59', '2025-11-10 21:40:59');
INSERT INTO `photographer_schedule` VALUES (35, 12, '2024-01-17', '13:00:00', '18:00:00', 0, '17', '下午可预约', '2025-11-10 21:40:59', '2025-11-10 21:40:59');
INSERT INTO `photographer_schedule` VALUES (36, 12, '2025-11-12', '18:00:00', '19:00:00', 0, '18', '摄影师2上午档期', '2025-11-10 21:40:59', '2025-11-12 16:34:52');
INSERT INTO `photographer_schedule` VALUES (37, 12, '2025-11-12', '14:15:00', '14:15:00', 1, 'ORD17629429971178854', '垂丝海棠套餐', '2025-11-12 18:23:17', '2025-11-12 18:23:17');
INSERT INTO `photographer_schedule` VALUES (38, 12, '2025-11-12', '16:30:00', '16:30:00', 1, 'ORD17629430197679636', '垂丝海棠套餐', '2025-11-12 18:23:39', '2025-11-12 18:23:39');
INSERT INTO `photographer_schedule` VALUES (39, 12, '2025-11-13', '18:15:00', '18:15:00', 1, 'ORD17629434571548319', '氛围感跟拍', '2025-11-12 18:30:57', '2025-11-12 18:30:57');
INSERT INTO `photographer_schedule` VALUES (40, 12, '2025-11-13', '17:30:00', '17:30:00', 1, 'ORD17629588614026841', '氛围感跟拍', '2025-11-12 22:47:41', '2025-11-12 22:47:41');
INSERT INTO `photographer_schedule` VALUES (41, 12, '2025-11-13', '13:00:00', '13:00:00', 1, 'ORD17629589141446036', '昆明jk', '2025-11-12 22:48:34', '2025-11-12 22:48:34');
INSERT INTO `photographer_schedule` VALUES (42, 8, '2025-11-12', '10:15:00', '10:15:00', 1, 'ORD17629594181475408', '高端婚纱摄影套餐', '2025-11-12 22:56:58', '2025-11-12 22:56:58');
INSERT INTO `photographer_schedule` VALUES (43, 8, '2025-11-18', '20:15:00', '20:15:00', 1, 'ORD17629594821709442', '高端婚纱摄影套餐', '2025-11-12 22:58:02', '2025-11-12 22:58:02');
INSERT INTO `photographer_schedule` VALUES (44, 12, '2025-11-13', '15:15:00', '15:15:00', 1, 'ORD17629985218742191', '氛围感跟拍', '2025-11-13 09:48:41', '2025-11-13 09:48:41');
INSERT INTO `photographer_schedule` VALUES (45, 12, '2025-11-13', '16:45:00', '16:45:00', 1, 'ORD17630030261259133', '氛围感跟拍', '2025-11-13 11:03:46', '2025-11-13 11:03:46');
INSERT INTO `photographer_schedule` VALUES (46, 12, '2025-11-13', '19:30:00', '19:30:00', 1, 'ORD17630033431408840', '测试', '2025-11-13 11:09:03', '2025-11-13 11:09:03');
INSERT INTO `photographer_schedule` VALUES (47, 12, '2025-11-16', '18:30:00', '18:30:00', 1, 'ORD17632789225029250', '测试', '2025-11-16 15:42:02', '2025-11-16 15:42:02');

-- ----------------------------
-- Table structure for posts
-- ----------------------------
DROP TABLE IF EXISTS `posts`;
CREATE TABLE `posts`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `user_id` bigint(20) NOT NULL COMMENT '发布用户ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '帖子标题',
  `package_id` bigint(20) DEFAULT NULL COMMENT '套餐id',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '帖子描述',
  `post_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '帖子类型：1=客户晒照/攻略，2=摄影师客片/套餐',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '帖子状态：0=草稿，1=待审核，2=已发布，3=已下架',
  `category_id` int(11) DEFAULT NULL COMMENT '分类ID',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '标签，逗号分隔',
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '拍摄地点',
  `view_count` int(11) NOT NULL DEFAULT 0 COMMENT '浏览量',
  `like_count` int(11) NOT NULL DEFAULT 0 COMMENT '点赞数',
  `comment_count` int(11) NOT NULL DEFAULT 0 COMMENT '评论数',
  `share_count` int(11) NOT NULL DEFAULT 0 COMMENT '分享数',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `publish_time` datetime(0) DEFAULT NULL COMMENT '发布时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_post_type`(`post_type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户帖子表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of posts
-- ----------------------------
INSERT INTO `posts` VALUES (20, 6, '昆明jk', 17, '昆明一座充满鲜花的城市', 1, 2, NULL, '昆明', '昆明炮仗花', 0, 0, 0, 0, '2025-11-08 23:23:21', '2025-11-11 20:44:27', NULL);
INSERT INTO `posts` VALUES (21, 6, '挂对联，过大年', 18, '过年', 1, 2, NULL, '年味', '开州', 0, 0, 0, 0, '2025-11-09 01:03:59', '2025-11-11 20:44:26', NULL);
INSERT INTO `posts` VALUES (22, 6, '生命', 8, '生命的种子', 1, 2, NULL, '农村', '开州', 0, 0, 0, 0, '2025-11-09 01:07:22', '2025-11-11 19:36:04', NULL);
INSERT INTO `posts` VALUES (23, 6, '雄伟的桥', 8, '桥', 1, 2, NULL, '桥', '朝天门', 0, 0, 0, 0, '2025-11-09 01:10:00', '2025-11-11 19:36:04', NULL);
INSERT INTO `posts` VALUES (24, 6, '川西美景', 6, '川西', 1, 2, NULL, '川西', '川西', 0, 0, 0, 0, '2025-11-09 01:14:45', '2025-11-11 19:36:04', NULL);
INSERT INTO `posts` VALUES (25, 6, '大九湖美景', 7, '大九湖我一定会再来的', 1, 2, NULL, '大九湖', '大九湖', 0, 0, 0, 0, '2025-11-09 01:18:18', '2025-11-11 19:36:04', NULL);
INSERT INTO `posts` VALUES (26, 6, '垂丝海棠人像', 19, '垂丝海棠', 1, 2, NULL, '人像，花', '重庆科技大学', 0, 0, 0, 0, '2025-11-11 22:20:03', '2025-11-11 22:20:57', NULL);
INSERT INTO `posts` VALUES (27, 6, '落日花园跟拍客片', 20, '乐队跟拍', 1, 2, NULL, '落日花园', '沙坪坝酒吧', 0, 0, 0, 0, '2025-11-12 18:29:54', '2025-11-12 18:30:30', NULL);
INSERT INTO `posts` VALUES (28, 7, '翡翠湖', NULL, '翡翠湖', 1, 2, NULL, '翡翠湖', '翡翠湖', 0, 0, 0, 0, '2025-11-12 22:51:35', '2025-11-12 22:53:06', NULL);
INSERT INTO `posts` VALUES (29, 7, '狗', NULL, '发财', 1, 1, NULL, '', '新药的家', 0, 0, 0, 0, '2025-11-12 22:54:18', '2025-11-13 10:22:09', NULL);
INSERT INTO `posts` VALUES (30, 6, '人工智能活动', 18, '重庆科技大学人工智能培训活动', 1, 2, NULL, '活动', '重庆科技大学', 0, 0, 0, 0, '2025-11-13 10:35:07', '2025-11-13 10:35:32', NULL);
INSERT INTO `posts` VALUES (31, 6, '测试', 21, '测试', 1, 2, NULL, '测试', '测试', 0, 0, 0, 0, '2025-11-13 11:06:37', '2025-11-13 11:07:31', NULL);

-- ----------------------------
-- Table structure for role_definition
-- ----------------------------
DROP TABLE IF EXISTS `role_definition`;
CREATE TABLE `role_definition`  (
  `id` tinyint(4) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '角色描述',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色定义表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role_definition
-- ----------------------------
INSERT INTO `role_definition` VALUES (1, '客户', '普通用户角色，可浏览摄影师、下单、评价', 1, '2025-07-26 16:12:43', '2025-07-26 16:12:43');
INSERT INTO `role_definition` VALUES (2, '摄影师', '内容创作者角色，可发布作品、接单、管理订单', 1, '2025-07-26 16:12:43', '2025-07-26 16:12:43');
INSERT INTO `role_definition` VALUES (3, '管理员', '系统管理员，拥有所有权限', 1, '2025-07-26 16:12:43', '2025-07-26 16:12:43');
INSERT INTO `role_definition` VALUES (4, '工作室', '机构角色，可管理多名摄影师并承接订单', 1, '2025-07-26 16:12:43', '2025-07-26 16:12:43');
INSERT INTO `role_definition` VALUES (5, '模特', '平台模特，可发布个人资料并接受拍摄邀请', 1, '2025-07-26 16:12:43', '2025-07-26 16:12:43');

-- ----------------------------
-- Table structure for sys_admin
-- ----------------------------
DROP TABLE IF EXISTS `sys_admin`;
CREATE TABLE `sys_admin`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '管理员ID（自增主键）',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录用户名（唯一，如“admin”“editor”）',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '加密后的密码（建议用BCrypt算法，不可逆加密）',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '管理员昵称（显示用，如“张管理员”）',
  `role_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '角色类型：1=超级管理员，2=普通管理员，3=内容审核员（直接存储角色类型，简化权限控制）',
  `permissions` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '权限列表（JSON格式存储，如[\"user:manage\",\"order:view\"]，替代独立权限表）',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '联系电话（用于找回密码或紧急通知）',
  `last_login_time` datetime(0) DEFAULT NULL COMMENT '最后登录时间（用于审计）',
  `last_login_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '最后登录IP（用于安全审计）',
  `password_update_time` datetime(0) DEFAULT NULL COMMENT '密码最后更新时间（强制定期改密时使用）',
  `is_enabled` tinyint(4) NOT NULL DEFAULT 1 COMMENT '账号启用状态：1=启用，0=禁用（禁用后无法登录）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '账号创建时间',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建人ID（关联sys_admin.id，记录谁创建了此账号）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE COMMENT '用户名唯一，避免重复注册',
  INDEX `idx_role_type`(`role_type`) USING BTREE COMMENT '按角色类型快速筛选管理员',
  INDEX `idx_is_enabled`(`is_enabled`) USING BTREE COMMENT '快速筛选启用/禁用的管理员'
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '后台管理员表（简化版，不依赖独立权限表）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_admin
-- ----------------------------
INSERT INTO `sys_admin` VALUES (1, '管理员1', '$2a$10$Tn/HR4npeoBTrkZmeKdyTu/J6nrIhdsEl2Ql1UPWc/MIb6AxLiKP6', 'yhd', 1, NULL, '17830311879', NULL, NULL, '2025-07-23 20:54:00', 1, '2025-07-23 20:54:00', NULL);
INSERT INTO `sys_admin` VALUES (2, '管理员2', '$2a$10$lQdHttn.7USraViH4KxdkO9Ii9uAGwIjQmXzu6Gt38etx01w6xat6', '阿燈', 1, NULL, '17830311879', NULL, NULL, '2025-09-03 18:46:33', 1, '2025-09-03 18:46:33', NULL);
INSERT INTO `sys_admin` VALUES (3, 'liulf-admin', '$2a$10$NTm.scl7ywbIUOndSnjfqOHjfMhdkCSv1FBCSzCKZNdIK/u0W98Ti', NULL, 1, NULL, NULL, NULL, NULL, '2025-09-07 01:38:06', 1, '2025-09-07 01:38:06', NULL);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键（业务唯一标识，用于内部关联）',
  `openid` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '微信用户在当前小程序的唯一标识（微信登录后返回，唯一不重复）',
  `unionid` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '微信用户在同一开放平台下多应用的唯一标识（若接入开放平台则存储）',
  `wx_nickname` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '微信昵称（可从微信登录接口获取）',
  `wx_avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '微信头像URL（可从微信登录接口获取）',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '手机号（可选，通过微信手机号授权获取，用于业务联系）',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '账号状态：0-正常，1-禁用（用于后台管理冻结账号）',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间（首次登录时间）',
  `update_time` datetime(0) NOT NULL COMMENT '更新时间',
  `last_login_time` datetime(0) DEFAULT NULL COMMENT '最后登录时间（每次登录更新）',
  `longitude` decimal(10, 7) DEFAULT NULL COMMENT '用户位置经度',
  `latitude` decimal(10, 7) DEFAULT NULL COMMENT '用户位置纬度',
  `location` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '地址信息',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_openid`(`openid`) USING BTREE COMMENT 'openid唯一，确保同一用户不会重复注册'
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户基础表（关联微信登录身份和角色）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'o6_bmjrPTlm6_2sgVt7hMZOPfL2M1', 'o6_bmjrPTlm6_2sgVt7hMZOPfL2M2', '游航燈', 'https://yhd-big-event.oss-cn-beijing.aliyuncs.com/packetImage764940f989744126937c9ba087d38896.png', '17830311879', 1, '2025-07-28 16:44:49', '2025-07-28 17:37:39', '2025-07-28 10:00:00', NULL, NULL, NULL);
INSERT INTO `user` VALUES (2, 'o6_bmjrPTlm6_2sgVt7hMZOPfL2M3', 'o6_bmjrPTlm6_2sgVt7hMZOPfL2M4', '李四', 'https://example.com/avatar/2.jpg', '13800138002', 0, '2025-07-28 16:44:49', '2025-07-28 16:44:49', '2025-07-28 11:00:00', NULL, NULL, NULL);
INSERT INTO `user` VALUES (3, 'o6_bmjrPTlm6_2sgVt7hMZOPfL2M5', 'o6_bmjrPTlm6_2sgVt7hMZOPfL2M6', '王五', 'https://example.com/avatar/3.jpg', '13800138003', 1, '2025-07-28 16:44:49', '2025-07-28 16:44:49', '2025-07-28 12:00:00', NULL, NULL, NULL);
INSERT INTO `user` VALUES (4, 'o6_bmjrPTlm6_2sgVt7hMZOPfL2M7', 'o6_bmjrPTlm6_2sgVt7hMZOPfL2M8', '赵六', 'https://example.com/avatar/4.jpg', '13800138004', 0, '2025-07-28 17:04:20', '2025-07-28 17:04:20', NULL, NULL, NULL, NULL);
INSERT INTO `user` VALUES (5, 'o6_bmjrPTlm6_2sgVt7hMZOPfL2M9', 'o6_bmjrPTlm6_2sgVt7hMZOPfL2M10', '孙七', 'https://example.com/avatar/5.jpg', '13800138005', 0, '2025-07-28 17:04:20', '2025-07-28 17:04:20', NULL, NULL, NULL, NULL);
INSERT INTO `user` VALUES (6, 'oc_di7IcKQhmJObaQJZHzmxj9TIs', NULL, '游航', NULL, NULL, 0, '2025-09-04 16:17:28', '2025-09-04 16:17:28', '2025-11-16 15:22:07', 106.4577300, 29.5409800, '重庆市沙坪坝区覃家岗街道凤天大道重庆市沙坪坝区人民政府');
INSERT INTO `user` VALUES (7, 'oc_di7PjrDSSo1P9rh1f9u4d1G6k', NULL, '新药', NULL, NULL, 0, '2025-09-06 19:08:58', '2025-09-06 19:08:57', '2025-11-12 22:56:36', NULL, NULL, NULL);
INSERT INTO `user` VALUES (8, 'oc_di7F1wuoO8zu2FjUCCco1h86Y', NULL, '林飞', NULL, NULL, 0, '2025-09-07 00:53:53', '2025-09-07 00:53:53', '2025-11-12 22:57:27', 106.3067256, 29.6069610, '经纬度: 29.60696104849628, 106.30672563636367');

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID（关联user表）',
  `role_id` tinyint(4) NOT NULL COMMENT '角色ID（关联role_definition表）',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建人ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_role`(`user_id`, `role_id`) USING BTREE COMMENT '用户角色唯一约束',
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_role_id`(`role_id`) USING BTREE,
  CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `role_definition` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_role
-- ----------------------------
INSERT INTO `user_role` VALUES (1, 1, 1, 1, '2025-07-28 16:44:56', 1);
INSERT INTO `user_role` VALUES (2, 2, 2, 1, '2025-07-28 16:44:56', 1);
INSERT INTO `user_role` VALUES (3, 3, 3, 1, '2025-07-28 16:44:56', 1);
INSERT INTO `user_role` VALUES (4, 4, 1, 1, '2025-07-28 17:04:20', 1);
INSERT INTO `user_role` VALUES (5, 5, 1, 1, '2025-07-28 17:04:20', 1);
INSERT INTO `user_role` VALUES (6, 5, 2, 1, '2025-07-28 17:04:20', 1);

SET FOREIGN_KEY_CHECKS = 1;
