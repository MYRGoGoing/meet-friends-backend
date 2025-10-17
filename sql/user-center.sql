/*
 Navicat Premium Dump SQL

 Source Server         : myr
 Source Server Type    : MySQL
 Source Server Version : 80300 (8.3.0)
 Source Host           : localhost:3306
 Source Schema         : user_center

 Target Server Type    : MySQL
 Target Server Version : 80300 (8.3.0)
 File Encoding         : 65001

 Date: 07/04/2025 09:37:56
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `userAccount` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '账号',
  `avatarUrl` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '用户头像',
  `gender` tinyint NULL DEFAULT NULL COMMENT '性别',
  `userPassword` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NOT NULL COMMENT '密码',
  `phone` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '电话',
  `email` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `userStatus` int NULL DEFAULT 0 COMMENT '状态（0正常）',
  `createTime` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `isDetele` tinyint NOT NULL DEFAULT 0,
  `userRole` int NOT NULL DEFAULT 0 COMMENT '0-普通用户 1-vip',
  `planetCode` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '星球编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;


create table tag
(
    id         bigint auto_increment comment 'id'
        primary key,
    tagName    varchar(255)      null comment '用户昵称',
    userId     bigint            null comment '用户 id',
    parentId   bigint            null comment '父标签 id',
    isParent   tinyint           null comment '0-不是 1-是',
    createTime datetime          null on update CURRENT_TIMESTAMP comment '创建时间',
    updateTime datetime          null on update CURRENT_TIMESTAMP comment '更新时间',
    isDetele   tinyint default 0 not null,
    constraint uniIdx_tagName
        unique (tagName),
    constraint unique_tagName
        unique (tagName)
)
    comment '标签';

create index idx_userId
    on tag (userId);


create table user_team
(
    id           bigint auto_increment
        primary key,
    userId       bigint  comment '用户id',
    teamId       bigint comment '队伍id',
    joinTime     datetime          null comment '加入时间',
    createTime   datetime          null on update CURRENT_TIMESTAMP comment '创建时间',
    updateTime   datetime          null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint default 0 not null
);


create table team
(
    id           bigint auto_increment
        primary key,
    name     varchar(255)     not null comment '队伍名称',
    description    varchar(1024)      null comment '描述',
    maxNum   int     default 1  not null comment '队伍最大人数',
    expireTime datetime   null comment '过期时间',
    userId   bigint  comment  '用户id',
    status   int     default 0 not null comment '(0-公开，1-私有，2-加密)',
    password varchar(255)        null comment '密码',
    createTime   datetime          null on update CURRENT_TIMESTAMP comment '创建时间',
    updateTime   datetime          null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint default 0 not null
);

-- ----------------------------
-- Table structure for chat
-- ----------------------------
DROP TABLE IF EXISTS `chat`;
CREATE TABLE `chat` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '聊天ID',
  `user1Id` bigint NOT NULL COMMENT '用户1 ID',
  `user2Id` bigint NOT NULL COMMENT '用户2 ID',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `isDelete` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_user1Id` (`user1Id`),
  KEY `idx_user2Id` (`user2Id`),
  KEY `idx_updateTime` (`updateTime`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_general_ci COMMENT='聊天表';

-- ----------------------------
-- Table structure for chat_message
-- ----------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `chatId` bigint NOT NULL COMMENT '聊天ID',
  `senderId` bigint NOT NULL COMMENT '发送者ID',
  `content` text NOT NULL COMMENT '消息内容',
  `sentAt` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `isRead` tinyint NOT NULL DEFAULT '0' COMMENT '是否已读',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `isDelete` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_chatId` (`chatId`),
  KEY `idx_senderId` (`senderId`),
  KEY `idx_sentAt` (`sentAt`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_general_ci COMMENT='聊天消息表';
