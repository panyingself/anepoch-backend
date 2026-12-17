-- ============================================================
-- anepoch-backend 数据库初始化脚本（表结构 + 现有数据）
-- 数据库: manager_center    字符集: utf8mb4
-- 说明: 包含 DROP TABLE IF EXISTS，可重复执行（会覆盖同名表）
-- 生成时间: 2026-12-17 22:07:04
-- ============================================================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
DROP TABLE IF EXISTS `menu_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `menu_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `menu_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单code',
  `parent_menu_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '父级菜单code',
  `menu_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '出单名称',
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '菜单路径',
  `http_method` varchar(10) DEFAULT NULL COMMENT '接口请求方法：GET/POST/PUT/DELETE，仅按钮/接口资源使用',
  `icon_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '菜单icon地址',
  `sort` int DEFAULT NULL COMMENT '排序字段，越小越靠前',
  `type` tinyint(1) DEFAULT NULL COMMENT '菜单类型:  0 - 目录, 1 - 菜单 , 2 - 按钮',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '' COMMENT '描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_user` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_user` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uniq_index_menu_code` (`menu_code`) USING BTREE COMMENT '菜单code唯一索引'
) ENGINE=InnoDB AUTO_INCREMENT=96 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `menu_info` WRITE;
/*!40000 ALTER TABLE `menu_info` DISABLE KEYS */;
INSERT INTO `menu_info` (`id`, `menu_code`, `parent_menu_code`, `menu_name`, `path`, `http_method`, `icon_url`, `sort`, `type`, `description`, `create_time`, `create_user`, `update_time`, `update_user`) VALUES (1,'admin','-1','用户管理中台','/admin',NULL,NULL,1,0,'','2026-10-19 17:08:34','admin','2026-12-06 16:28:38',NULL),(2,'data','-1','数据中台','/data',NULL,NULL,2,0,'','2026-10-19 17:08:34','admin','2026-12-06 16:28:39',NULL),(3,'admin:dashboard','admin','中台首页','/admin/dashboard',NULL,NULL,1,1,'','2026-10-19 17:08:34','admin','2026-12-06 16:28:39',NULL),(4,'admin:system','admin','组织与权限','/admin/system',NULL,NULL,2,0,'','2026-10-19 17:08:34','admin','2026-12-06 16:28:39',NULL),(5,'admin:system:users','admin:system','用户管理','/admin/system/users',NULL,NULL,1,1,'','2026-10-19 17:08:34','admin','2026-12-06 16:28:39',NULL),(6,'admin:system:roles','admin:system','角色管理','/admin/system/roles',NULL,NULL,2,1,'','2026-10-19 17:08:34','admin','2026-12-06 16:28:39',NULL),(7,'admin:system:departments','admin:system','组织管理','/admin/system/departments',NULL,NULL,3,1,'','2026-10-19 17:08:34','admin','2026-12-06 16:28:39',NULL),(8,'admin:system:resources','admin:system','资源管理','/admin/system/resources',NULL,NULL,4,1,'','2026-10-19 17:08:34','admin','2026-12-06 16:28:39',NULL),(9,'data:overview','data','数据概览','/data/overview',NULL,NULL,1,1,'','2026-10-19 17:08:34','admin','2026-12-06 16:28:39',NULL),(10,'data:sources','data','数据源管理','/data/sources',NULL,NULL,2,1,'','2026-10-19 17:08:34','admin','2026-12-06 16:28:39',NULL),(12,'admin:system:users:pageList','admin:system:users','分页列表','/api/admin/users/pageList','GET',NULL,20,3,'','2026-10-22 18:46:04','admin','2026-12-06 17:25:50',NULL),(13,'marketing','-1','营销中台','/marketing',NULL,NULL,3,0,'','2026-11-17 20:52:48','admin','2026-12-06 16:28:39',NULL),(14,'marketing:dashboard','marketing','中台首页','/marketing/dashboard',NULL,NULL,1,1,'','2026-11-17 20:52:48','admin','2026-12-06 16:28:39',NULL),(15,'marketing:campaign','marketing','活动管理','/marketing/campaign',NULL,NULL,2,0,'','2026-11-17 20:52:48','admin','2026-12-06 16:28:39',NULL),(17,'marketing:campaign:list:create','marketing:campaign:list','新建活动','',NULL,NULL,1,2,'','2026-11-17 20:52:49','admin','2026-12-06 16:28:39',NULL),(18,'marketing:campaign:list:update','marketing:campaign:list','编辑活动','',NULL,NULL,2,2,'','2026-11-17 20:53:09','admin','2026-12-06 16:28:39',NULL),(19,'marketing:campaign:list:delete','marketing:campaign:list','删除活动','',NULL,NULL,3,2,'','2026-11-17 20:53:09','admin','2026-12-06 16:28:39',NULL),(20,'marketing:campaign:list:pageList','marketing:campaign:list','活动分页列表','/marketing/campaign/list/pageList',NULL,NULL,4,3,'','2026-11-17 20:53:10','admin','2026-12-06 16:28:39',NULL),(24,'marketing:campaign:list','marketing:campaign','活动列表','/marketing/campaign/list',NULL,NULL,2,1,'','2026-11-17 21:26:03','admin','2026-12-06 16:28:39',NULL),(25,'marketing:campaign:templates','marketing:campaign','活动模板管理','/marketing/campaign/templates',NULL,NULL,3,1,'','2026-11-17 21:26:03','admin','2026-12-06 16:28:39',NULL),(26,'marketing:material','marketing','物料管理','/marketing/material',NULL,NULL,3,0,'','2026-11-17 21:26:06','admin','2026-12-06 16:28:39',NULL),(27,'marketing:material:exchange','marketing:material','兑换券','/marketing/material/exchange',NULL,NULL,1,1,'','2026-11-17 21:26:06','admin','2026-12-06 16:28:39',NULL),(28,'marketing:material:discount','marketing:material','折扣券','/marketing/material/discount',NULL,NULL,2,1,'','2026-11-17 21:26:06','admin','2026-12-06 16:28:39',NULL),(29,'marketing:material:points','marketing:material','积分','/marketing/material/points',NULL,NULL,3,1,'','2026-11-17 21:26:06','admin','2026-12-06 16:28:39',NULL),(30,'marketing:material:exchange:toggle','marketing:material:exchange','启用停用兑换券','',NULL,NULL,1,2,'','2026-11-17 21:26:06','admin','2026-12-06 16:28:39',NULL),(31,'marketing:material:exchange:delete','marketing:material:exchange','删除兑换券','',NULL,NULL,2,2,'','2026-11-17 21:26:06','admin','2026-12-06 16:28:39',NULL),(32,'marketing:material:exchange:pageList','marketing:material:exchange','兑换券分页列表','/marketing/material/exchange/pageList',NULL,NULL,3,3,'','2026-11-17 21:26:07','admin','2026-12-06 16:28:39',NULL),(33,'marketing:material:discount:toggle','marketing:material:discount','启用停用折扣券','',NULL,NULL,1,2,'','2026-11-17 21:26:07','admin','2026-12-06 16:28:39',NULL),(34,'marketing:material:discount:delete','marketing:material:discount','删除折扣券','',NULL,NULL,2,2,'','2026-11-17 21:26:07','admin','2026-12-06 16:28:39',NULL),(35,'marketing:material:discount:pageList','marketing:material:discount','折扣券分页列表','/marketing/material/discount/pageList',NULL,NULL,3,3,'','2026-11-17 21:26:07','admin','2026-12-06 16:28:39',NULL),(36,'marketing:material:points:adjust','marketing:material:points','调整积分','',NULL,NULL,1,2,'','2026-11-17 21:26:07','admin','2026-12-06 16:28:39',NULL),(37,'marketing:material:points:pageList','marketing:material:points','积分流水分页','/marketing/material/points/pageList',NULL,NULL,2,3,'','2026-11-17 21:26:07','admin','2026-12-06 16:28:39',NULL),(38,'marketing:channel','marketing','渠道管理','/marketing/channel',NULL,NULL,4,0,'','2026-11-17 21:26:08','admin','2026-12-06 16:28:39',NULL),(39,'marketing:channel:list','marketing:channel','投放渠道','/marketing/channel/list',NULL,NULL,1,1,'','2026-11-17 21:26:08','admin','2026-12-06 16:28:39',NULL),(40,'marketing:channel:list:create','marketing:channel:list','新增渠道','',NULL,NULL,1,2,'','2026-11-17 21:26:08','admin','2026-12-06 16:28:39',NULL),(41,'marketing:channel:list:delete','marketing:channel:list','删除渠道','',NULL,NULL,2,2,'','2026-11-17 21:26:08','admin','2026-12-06 16:28:39',NULL),(42,'marketing:channel:list:pageList','marketing:channel:list','渠道分页列表','/marketing/channel/list/pageList',NULL,NULL,3,3,'','2026-11-17 21:26:08','admin','2026-12-06 16:28:39',NULL),(43,'marketing:campaign:templates:config','marketing:campaign:templates','配置活动模板','',NULL,NULL,1,2,'','2026-11-17 22:01:18','admin','2026-12-06 16:28:39',NULL),(44,'marketing:campaign:configTemplates','marketing:campaign','活动配置模板管理','/marketing/campaign/config-templates',NULL,NULL,3,1,'','2026-11-18 09:46:26','admin','2026-12-06 16:28:39',NULL),(45,'marketing:campaign:configTemplates:edit','marketing:campaign:configTemplates','配置平台模板','',NULL,NULL,1,2,'','2026-11-18 09:46:26','admin','2026-12-06 16:28:39',NULL),(46,'marketing:campaign:configTemplates:create','marketing:campaign:configTemplates','新建配置模板','',NULL,NULL,2,2,'','2026-11-18 11:01:17','admin','2026-12-06 16:28:39',NULL),(47,'marketing:campaign:configTemplates:update','marketing:campaign:configTemplates','编辑配置模板','',NULL,NULL,3,2,'','2026-11-18 11:29:34','admin','2026-12-06 16:28:39',NULL),(48,'marketing:campaign:configTemplates:delete','marketing:campaign:configTemplates','删除配置模板','',NULL,NULL,4,2,'','2026-11-18 11:29:36','admin','2026-12-06 16:28:39',NULL),(49,'marketing:campaign:materials','marketing:campaign','活动物料管理','/marketing/campaign/materials',NULL,NULL,3,1,'','2026-11-18 16:30:13','admin','2026-12-06 16:28:39',NULL),(50,'marketing:campaign:materials:create','marketing:campaign:materials','新增活动物料','',NULL,NULL,1,2,'','2026-11-18 16:30:20','admin','2026-12-06 16:28:39',NULL),(51,'marketing:campaign:materials:update','marketing:campaign:materials','编辑活动物料','',NULL,NULL,2,2,'','2026-11-18 16:30:28','admin','2026-12-06 16:28:39',NULL),(52,'marketing:campaign:materials:delete','marketing:campaign:materials','移除活动物料','',NULL,NULL,3,2,'','2026-11-18 16:30:30','admin','2026-12-06 16:28:39',NULL),(53,'marketing:material:detail','marketing:material','物料明细','/marketing/material/detail',NULL,NULL,4,1,'','2026-11-18 18:21:41','admin','2026-12-06 16:28:39',NULL),(54,'supply','-1','供应链中台','/supply',NULL,NULL,7,0,'','2026-11-18 22:12:51','admin','2026-12-06 16:28:39',NULL),(55,'supply:material','supply','物料供应商管理','/supply/material',NULL,NULL,1,1,'','2026-11-18 22:12:52','admin','2026-12-06 16:28:39',NULL),(56,'supply:material:suppliers','supply:material','物料供应商管理','/supply/material/suppliers',NULL,NULL,1,1,'','2026-11-18 22:12:59','admin','2026-12-06 16:28:39',NULL),(57,'content','-1','内容中台','/content',NULL,NULL,8,0,'','2026-11-18 22:12:59','admin','2026-12-06 16:28:39',NULL),(58,'content:notification','content','通知消息管理','/content/notification',NULL,NULL,1,1,'','2026-11-18 22:13:00','admin','2026-12-06 16:28:39',NULL),(59,'content:notification:list','content:notification','通知消息列表','/content/notification/list',NULL,NULL,1,1,'','2026-11-18 22:13:01','admin','2026-12-06 16:28:39',NULL),(60,'content:agreement','content','用户协议管理','/content/agreement',NULL,NULL,2,1,'','2026-11-18 22:13:01','admin','2026-12-06 16:28:39',NULL),(61,'content:agreement:list','content:agreement','用户协议列表','/content/agreement/list',NULL,NULL,1,1,'','2026-11-18 22:13:01','admin','2026-12-06 16:28:39',NULL),(62,'content:sms','content','短信管理','/content/sms',NULL,NULL,3,1,'','2026-11-18 22:13:01','admin','2026-12-06 16:28:39',NULL),(63,'content:sms:list','content:sms','短信记录','/content/sms/list',NULL,NULL,1,1,'','2026-11-18 22:13:01','admin','2026-12-06 16:28:39',NULL),(64,'content:sms:templates','content:sms','短信模板管理','/content/sms/templates',NULL,NULL,2,1,'','2026-11-18 22:39:24','admin','2026-12-06 16:28:39',NULL),(65,'admin:security','admin','安全管理','/admin/security',NULL,NULL,2,1,'','2026-11-22 13:56:25','admin','2026-12-06 16:28:39',NULL),(66,'admin:security:login','admin:security','登录安全','/admin/security/login',NULL,NULL,1,1,'','2026-11-22 14:04:36','admin','2026-12-06 16:28:39',NULL),(67,'admin:security:visit','admin:security','访问安全','/admin/security/visit',NULL,NULL,2,1,'','2026-11-22 14:16:40','admin','2026-12-06 16:28:39',NULL),(68,'admin:system:users:add','admin:system:users','新增用户','/api/admin/users/add','POST',NULL,10,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(69,'admin:system:users:edit','admin:system:users','编辑用户','/api/admin/users/editById','PUT',NULL,11,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(70,'admin:system:users:resetPassword','admin:system:users','重置密码','/api/admin/users/resetPassword','POST',NULL,12,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(71,'admin:system:users:delete','admin:system:users','删除用户','/api/admin/users/remove','DELETE',NULL,13,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(72,'admin:system:roles:list','admin:system:roles','角色列表','/api/admin/roles/list','GET',NULL,20,3,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(73,'admin:system:roles:add','admin:system:roles','新增角色','/api/admin/roles/add','POST',NULL,10,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(74,'admin:system:roles:edit','admin:system:roles','编辑角色','/api/admin/roles/editById','PUT',NULL,11,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(75,'admin:system:roles:delete','admin:system:roles','删除角色','/api/admin/roles/remove','DELETE',NULL,12,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(76,'admin:system:roles:resourceIds','admin:system:roles','查询角色资源','/api/admin/roles/*/resource-ids','GET',NULL,13,3,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(77,'admin:system:roles:assign','admin:system:roles','分配权限','/api/admin/roles/*/resources','PUT',NULL,14,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(78,'admin:system:departments:tree','admin:system:departments','组织树','/api/admin/depts/tree','GET',NULL,20,3,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(79,'admin:system:departments:add','admin:system:departments','新增组织','/api/admin/depts/add','POST',NULL,10,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(80,'admin:system:departments:edit','admin:system:departments','编辑组织','/api/admin/depts/editById','PUT',NULL,11,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(81,'admin:system:departments:delete','admin:system:departments','删除组织','/api/admin/depts/remove','DELETE',NULL,12,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:50',NULL),(82,'admin:system:departments:members','admin:system:departments','组织成员列表','/api/admin/depts/*/members/listMembers','GET',NULL,13,3,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(83,'admin:system:departments:addMember','admin:system:departments','添加成员','/api/admin/depts/*/members/addMember','POST',NULL,14,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(84,'admin:system:departments:removeMember','admin:system:departments','移除成员','/api/admin/dept-members/*/removeMember','DELETE',NULL,15,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(85,'admin:system:resources:tree','admin:system:resources','资源树','/api/admin/resources/tree','GET',NULL,20,3,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(86,'admin:system:resources:add','admin:system:resources','新增资源','/api/admin/resources/add','POST',NULL,10,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(87,'admin:system:resources:edit','admin:system:resources','编辑资源','/api/admin/resources/editById','PUT',NULL,11,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(88,'admin:system:resources:delete','admin:system:resources','删除资源','/api/admin/resources/remove','DELETE',NULL,12,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(89,'admin:security:login:view','admin:security:login','查看登录安全','/api/admin/security/login-settings','GET',NULL,10,3,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(90,'admin:security:login:edit','admin:security:login','修改登录安全','/api/admin/security/login-settings','PUT',NULL,11,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(91,'admin:security:visit:pageList','admin:security:visit','IP规则分页','/api/admin/security/ip-rules/page','GET',NULL,10,3,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(92,'admin:security:visit:add','admin:security:visit','新增IP规则','/api/admin/security/ip-rules/add','POST',NULL,11,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(93,'admin:security:visit:edit','admin:security:visit','编辑IP规则','/api/admin/security/ip-rules/editById','PUT',NULL,12,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL),(94,'admin:security:visit:delete','admin:security:visit','删除IP规则','/api/admin/security/ip-rules/remove','DELETE',NULL,13,2,'','2026-12-06 16:53:21','admin','2026-12-06 17:25:51',NULL);
/*!40000 ALTER TABLE `menu_info` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `menu_permission_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `menu_permission_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `menu_code` varchar(255) NOT NULL COMMENT '菜单编码',
  `permission_code_list` varchar(255) NOT NULL COMMENT '权限编码集合',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_user` varchar(255) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` varchar(255) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uniq_idx_menu_code` (`menu_code`) USING BTREE COMMENT 'menuCode唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `menu_permission_info` WRITE;
/*!40000 ALTER TABLE `menu_permission_info` DISABLE KEYS */;
/*!40000 ALTER TABLE `menu_permission_info` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `organization_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `organization_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `code` varchar(255) NOT NULL COMMENT '组织编码',
  `parent_code` varchar(255) NOT NULL COMMENT '父级组织编码(根节点-1)',
  `name` varchar(255) NOT NULL COMMENT '组织名称',
  `show_order` int NOT NULL COMMENT '展示顺序(同级)',
  `active_status` tinyint(1) DEFAULT NULL COMMENT '激活状态 0未激活 1已激活',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_user` varchar(255) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` varchar(255) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='组织信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `organization_info` WRITE;
/*!40000 ALTER TABLE `organization_info` DISABLE KEYS */;
INSERT INTO `organization_info` (`id`, `code`, `parent_code`, `name`, `show_order`, `active_status`, `remark`, `create_user`, `create_time`, `update_user`, `update_time`) VALUES (1,'ORG_ANEPOCH','-1','AnEpoch 科技',1,1,NULL,'admin','2026-10-19 17:08:34',NULL,NULL),(2,'ORG_ANEPOCH_TECH','ORG_ANEPOCH','技术部',1,1,NULL,'admin','2026-10-19 17:08:34',NULL,NULL),(3,'ORG_ANEPOCH_TECH_FE','ORG_ANEPOCH_TECH','前端组',1,1,NULL,'admin','2026-10-19 17:08:34',NULL,NULL),(4,'ORG_ANEPOCH_TECH_BE','ORG_ANEPOCH_TECH','后端组',2,1,NULL,'admin','2026-10-19 17:08:34',NULL,NULL),(5,'ORG_ANEPOCH_PRODUCT','ORG_ANEPOCH','产品部',2,1,NULL,'admin','2026-10-19 17:08:34',NULL,NULL),(6,'ORG_ANEPOCH_OPS','ORG_ANEPOCH','运营部',3,1,NULL,'admin','2026-10-19 17:08:34',NULL,NULL),(7,'ORG_ANEPOCH_MARKET','ORG_ANEPOCH','市场部',4,1,NULL,'admin','2026-10-19 17:08:34',NULL,NULL);
/*!40000 ALTER TABLE `organization_info` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `permission_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permission_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `permission_code` varchar(255) NOT NULL COMMENT '权限code',
  `permission_name` varchar(255) NOT NULL COMMENT '权限名称',
  `uri` varchar(255) DEFAULT NULL COMMENT 'api接口路径',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_user` varchar(255) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_user` varchar(255) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uniq_idx_permission_code` (`permission_code`) USING BTREE COMMENT '权限编码唯一索引',
  UNIQUE KEY `uniq_idx_uri` (`uri`) USING BTREE COMMENT 'uri唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `permission_info` WRITE;
/*!40000 ALTER TABLE `permission_info` DISABLE KEYS */;
/*!40000 ALTER TABLE `permission_info` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `role_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `role_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色code',
  `role_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `active_status` tinyint(1) DEFAULT '0' COMMENT '激活状态',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '备注',
  `create_user` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='角色信息';
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `role_info` WRITE;
/*!40000 ALTER TABLE `role_info` DISABLE KEYS */;
INSERT INTO `role_info` (`id`, `role_code`, `role_name`, `active_status`, `remark`, `create_user`, `create_time`, `update_user`, `update_time`) VALUES (1,'RBAC_ADMIN','超级管理员',1,'拥有系统全部权限，可管理所有中台数据','admin','2026-10-19 17:08:34',NULL,'2026-10-19 17:08:34'),(2,'RBAC_OPERATOR','运营人员',1,'负责日常内容与数据运营','admin','2026-10-19 17:08:34',NULL,'2026-10-19 17:08:34'),(3,'RBAC_PRODUCT','产品经理',1,'可查看产品相关数据与报表','admin','2026-10-19 17:08:34',NULL,'2026-10-19 17:08:34'),(4,'RBAC_VIEWER','只读访客',1,'仅可查看，不可修改数据','admin','2026-10-19 17:08:34',NULL,'2026-10-19 17:08:34');
/*!40000 ALTER TABLE `role_info` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `role_menu_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_menu_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `role_code` varchar(255) NOT NULL COMMENT '角色code',
  `menu_codes` mediumtext COMMENT '角色拥有的菜单code集，全选: menu_code *  (10*)',
  `create_user` varchar(255) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` varchar(255) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `role_menu_info` WRITE;
/*!40000 ALTER TABLE `role_menu_info` DISABLE KEYS */;
INSERT INTO `role_menu_info` (`id`, `role_code`, `menu_codes`, `create_user`, `create_time`, `update_user`, `update_time`) VALUES (1,'RBAC_ADMIN','admin,data,admin:dashboard,admin:system,admin:system:users,admin:system:roles,admin:system:departments,admin:system:resources,data:overview,data:sources,admin:system:users:pageList,marketing,marketing:dashboard,marketing:campaign,marketing:campaign:list:create,marketing:campaign:list:update,marketing:campaign:list:delete,marketing:campaign:list:pageList,marketing:campaign:list,marketing:campaign:templates,marketing:material,marketing:material:exchange,marketing:material:discount,marketing:material:points,marketing:material:exchange:toggle,marketing:material:exchange:delete,marketing:material:exchange:pageList,marketing:material:discount:toggle,marketing:material:discount:delete,marketing:material:discount:pageList,marketing:material:points:adjust,marketing:material:points:pageList,marketing:channel,marketing:channel:list,marketing:channel:list:create,marketing:channel:list:delete,marketing:channel:list:pageList,marketing:campaign:templates:config,marketing:campaign:configTemplates,marketing:campaign:configTemplates:edit,marketing:campaign:configTemplates:create,marketing:campaign:configTemplates:update,marketing:campaign:configTemplates:delete,marketing:campaign:materials,marketing:campaign:materials:create,marketing:campaign:materials:update,marketing:campaign:materials:delete,marketing:material:detail,supply,supply:material,supply:material:suppliers,content,content:notification,content:notification:list,content:agreement,content:agreement:list,content:sms,content:sms:list,content:sms:templates,admin:security,admin:security:login,admin:security:visit,admin:system:users:add,admin:system:users:edit,admin:system:users:resetPassword,admin:system:users:delete,admin:system:roles:list,admin:system:roles:add,admin:system:roles:edit,admin:system:roles:delete,admin:system:roles:resourceIds,admin:system:roles:assign,admin:system:departments:tree,admin:system:departments:add,admin:system:departments:edit,admin:system:departments:delete,admin:system:departments:members,admin:system:departments:addMember,admin:system:departments:removeMember,admin:system:resources:tree,admin:system:resources:add,admin:system:resources:edit,admin:system:resources:delete,admin:security:login:view,admin:security:login:edit,admin:security:visit:pageList,admin:security:visit:add,admin:security:visit:edit,admin:security:visit:delete','admin','2026-10-19 17:08:34',NULL,'2026-12-06 16:53:21'),(2,'RBAC_OPERATOR','marketing,marketing:dashboard,marketing:campaign,marketing:campaign:list,marketing:campaign:list:create,marketing:campaign:list:update,marketing:campaign:list:delete,marketing:campaign:list:pageList,marketing:campaign:templates,marketing:material,marketing:material:exchange,marketing:material:exchange:toggle,marketing:material:exchange:delete,marketing:material:exchange:pageList,marketing:material:discount,marketing:material:discount:toggle,marketing:material:discount:delete,marketing:material:discount:pageList,marketing:material:points,marketing:material:points:adjust,marketing:material:points:pageList,marketing:channel,marketing:channel:list,marketing:channel:list:create,marketing:channel:list:delete,marketing:channel:list:pageList,marketing:campaign:templates:config,marketing:campaign:configTemplates,marketing:campaign:configTemplates:edit,marketing:campaign:configTemplates:create,marketing:campaign:configTemplates:update,marketing:campaign:configTemplates:delete,marketing:campaign:materials,marketing:campaign:materials:create,marketing:campaign:materials:update,marketing:campaign:materials:delete,marketing:material:detail,supply,supply:material,supply:material:suppliers,content,content:notification,content:notification:list,content:agreement,content:agreement:list,content:sms,content:sms:list,content:sms:templates,admin:dashboard,admin:system:users:pageList','admin','2026-10-19 17:08:34',NULL,'2026-12-06 17:45:24'),(3,'RBAC_PRODUCT','data,data:overview,data:sources,marketing,marketing:dashboard,marketing:campaign,marketing:campaign:list,marketing:campaign:templates,marketing:campaign:list:pageList,marketing:material,marketing:material:exchange,marketing:material:discount,marketing:material:points,marketing:material:exchange:pageList,marketing:material:discount:pageList,marketing:material:points:pageList,marketing:channel,marketing:channel:list,marketing:channel:list:pageList,marketing:campaign:configTemplates,marketing:campaign:configTemplates:edit,marketing:campaign:materials,marketing:material:detail,supply,supply:material,supply:material:suppliers,content,content:notification,content:notification:list,content:agreement,content:agreement:list,content:sms,content:sms:list,content:sms:templates','admin','2026-10-19 17:08:34',NULL,'2026-12-06 16:28:39'),(4,'RBAC_VIEWER','admin,admin:dashboard,data,data:overview,marketing,marketing:dashboard,marketing:campaign,marketing:campaign:list,marketing:campaign:templates,marketing:campaign:list:pageList,marketing:material,marketing:material:exchange,marketing:material:discount,marketing:material:points,marketing:material:exchange:pageList,marketing:material:discount:pageList,marketing:material:points:pageList,marketing:channel,marketing:channel:list,marketing:channel:list:pageList,marketing:campaign:configTemplates,marketing:campaign:configTemplates:edit,marketing:campaign:materials,marketing:material:detail,supply,supply:material,supply:material:suppliers,content,content:notification,content:notification:list,content:agreement,content:agreement:list,content:sms,content:sms:list,content:sms:templates','admin','2026-10-19 17:08:34',NULL,'2026-12-06 17:34:08');
/*!40000 ALTER TABLE `role_menu_info` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `security_ip_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_ip_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `ip_value` varchar(128) NOT NULL COMMENT 'IP或CIDR网段',
  `rule_type` varchar(32) NOT NULL COMMENT '规则类型：whitelist 白名单 / blacklist 黑名单',
  `enabled` tinyint(1) DEFAULT '1' COMMENT '是否启用：1启用 0禁用',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_rule_type` (`rule_type`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='IP访问规则表';
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `security_ip_rule` WRITE;
/*!40000 ALTER TABLE `security_ip_rule` DISABLE KEYS */;
INSERT INTO `security_ip_rule` (`id`, `ip_value`, `rule_type`, `enabled`, `remark`, `create_user`, `create_time`, `update_user`, `update_time`) VALUES (1,'127.0.0.1','whitelist',1,'测试','admin','2026-11-22 16:21:13','admin','2026-12-06 14:16:57');
/*!40000 ALTER TABLE `security_ip_rule` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `security_login_setting`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_login_setting` (
  `id` bigint NOT NULL COMMENT '主键id，固定为1',
  `sms_login_enabled` tinyint(1) DEFAULT NULL COMMENT '是否启用短信验证码登录：1是 0否',
  `geetest_enabled` tinyint(1) DEFAULT NULL COMMENT '是否启用极验行为验证：1是 0否',
  `password_min_length` int DEFAULT NULL COMMENT '密码最小长度',
  `password_expire_days` int DEFAULT NULL COMMENT '密码有效期(天)',
  `password_complexity` varchar(64) DEFAULT NULL COMMENT '密码复杂度，逗号分隔：upper,lower,digit,special',
  `password_prohibit_reuse` tinyint(1) DEFAULT NULL COMMENT '是否禁止重复使用密码：1是 0否',
  `password_reuse_count` int DEFAULT NULL COMMENT '允许重复使用的历史密码个数',
  `lockout_enabled` tinyint(1) DEFAULT NULL COMMENT '是否启用登录锁定：1是 0否',
  `lockout_max_fail_count` int DEFAULT NULL COMMENT '最大登录失败次数',
  `lockout_lock_minutes` int DEFAULT NULL COMMENT '锁定时长(分钟)',
  `totp_enabled` tinyint(1) DEFAULT NULL COMMENT '是否启用动态口令：1是 0否',
  `totp_force_bind` tinyint(1) DEFAULT NULL COMMENT '是否强制绑定动态口令：1是 0否',
  `totp_allow_self_bind` tinyint(1) DEFAULT NULL COMMENT '是否允许自助绑定：1是 0否',
  `totp_allow_unbind` tinyint(1) DEFAULT NULL COMMENT '是否允许解绑：1是 0否',
  `session_timeout_minutes` int DEFAULT NULL COMMENT '会话超时时间(分钟)',
  `session_max_sessions` int DEFAULT NULL COMMENT '最大会话数',
  `session_single_sign_on` tinyint(1) DEFAULT NULL COMMENT '是否单点登录：1是 0否',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='登录安全设置表';
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `security_login_setting` WRITE;
/*!40000 ALTER TABLE `security_login_setting` DISABLE KEYS */;
INSERT INTO `security_login_setting` (`id`, `sms_login_enabled`, `geetest_enabled`, `password_min_length`, `password_expire_days`, `password_complexity`, `password_prohibit_reuse`, `password_reuse_count`, `lockout_enabled`, `lockout_max_fail_count`, `lockout_lock_minutes`, `totp_enabled`, `totp_force_bind`, `totp_allow_self_bind`, `totp_allow_unbind`, `session_timeout_minutes`, `session_max_sessions`, `session_single_sign_on`, `create_user`, `create_time`, `update_user`, `update_time`) VALUES (1,0,0,9,90,'upper,lower,digit',1,5,1,5,30,1,0,1,0,120,1,1,'admin','2026-11-22 16:01:59','U_ADMIN','2026-12-06 17:14:44');
/*!40000 ALTER TABLE `security_login_setting` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `user_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `organization_code` varchar(255) DEFAULT NULL COMMENT '组织编码',
  `user_code` varchar(255) NOT NULL COMMENT '用户编码',
  `login_name` varchar(255) NOT NULL COMMENT '登录名',
  `login_pwd` varchar(255) NOT NULL COMMENT '登录密码',
  `user_name` varchar(255) NOT NULL COMMENT '用户名',
  `phone` varchar(255) DEFAULT NULL COMMENT '手机号',
  `email` varchar(255) DEFAULT NULL COMMENT '邮箱',
  `gender` tinyint(1) DEFAULT '1' COMMENT '性别，0 女 1 男',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `active_status` tinyint(1) DEFAULT NULL COMMENT '激活状态 0未激活，1激活',
  `create_user` varchar(255) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` varchar(255) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `totp_secret` varchar(128) DEFAULT NULL COMMENT 'TOTP 共享密钥（RFC 6238，绑定 FreeOTP 后填写）',
  `totp_enabled` tinyint(1) DEFAULT '0' COMMENT '是否已启用 TOTP 二次验证 0=否 1=是',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uniq_idx_login_name` (`login_name`) USING BTREE COMMENT '登录名唯一索引',
  UNIQUE KEY `uniq_idx_phone` (`phone`) USING BTREE COMMENT '手机号唯一索引'
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='用户信息';
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `user_info` WRITE;
/*!40000 ALTER TABLE `user_info` DISABLE KEYS */;
INSERT INTO `user_info` (`id`, `organization_code`, `user_code`, `login_name`, `login_pwd`, `user_name`, `phone`, `email`, `gender`, `remark`, `active_status`, `create_user`, `create_time`, `update_user`, `update_time`, `totp_secret`, `totp_enabled`) VALUES (1,'ORG_ANEPOCH','U_ADMIN','admin','$2a$10$mAUaa3tVNgI7Iwb89F5tv.sCmNLHUlGN4f/n.bczm72CsRD5XgW5e','超级管理员','13900000000','admin@anepoch.com',1,NULL,1,'admin','2026-10-19 17:08:34',NULL,NULL,'JBSWY3DPEHPK3PXP',0),(2,'ORG_ANEPOCH_TECH_FE','U_ZHAOWEI','zhaowei','$2a$10$10Z9BINOsvmcEtVCWt0VS.asGi4.bzm8okw5z17WZZI7vMe4XUXv6','张伟','13900000001','zhaowei@anepoch.com',1,NULL,1,'admin','2026-10-19 17:08:34',NULL,NULL,NULL,0),(3,'ORG_ANEPOCH_OPS','U_XIAOMING','xiaoming','$2a$10$dMp4slnR.aJjt74MOCGQ0O50n6AkpBvbCMb3RYUyNJXAqEk.6HwCy','小明','13900000002','xiaoming@anepoch.com',1,NULL,1,'admin','2026-10-19 17:08:34',NULL,NULL,NULL,0),(4,'ORG_ANEPOCH_PRODUCT','U_LILI','lili','$2a$10$mAUaa3tVNgI7Iwb89F5tv.sCmNLHUlGN4f/n.bczm72CsRD5XgW5e','丽丽','13900000003','lili@anepoch.com',0,NULL,1,'admin','2026-10-19 17:08:34',NULL,NULL,NULL,0),(5,NULL,'U_VIEWER','viewer','$2a$10$mAUaa3tVNgI7Iwb89F5tv.sCmNLHUlGN4f/n.bczm72CsRD5XgW5e','只读访客',NULL,NULL,1,NULL,1,NULL,NULL,NULL,NULL,NULL,0);
/*!40000 ALTER TABLE `user_info` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `user_role_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_role_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `user_code` varchar(255) NOT NULL COMMENT '用户编码',
  `role_code_list` varchar(255) NOT NULL COMMENT '用户拥有的角色',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_user` varchar(255) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_user` varchar(255) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `user_role_info` WRITE;
/*!40000 ALTER TABLE `user_role_info` DISABLE KEYS */;
INSERT INTO `user_role_info` (`id`, `user_code`, `role_code_list`, `remark`, `create_user`, `create_time`, `update_user`, `update_time`) VALUES (1,'U_ADMIN','RBAC_ADMIN',NULL,'admin','2026-10-19 17:08:34',NULL,'2026-10-19 17:08:34'),(2,'U_ZHAOWEI','RBAC_OPERATOR',NULL,'admin','2026-10-19 17:08:34',NULL,'2026-10-19 17:08:34'),(3,'U_XIAOMING','RBAC_OPERATOR,RBAC_PRODUCT',NULL,'admin','2026-10-19 17:08:34',NULL,'2026-10-19 17:08:34'),(4,'U_LILI','RBAC_VIEWER',NULL,'admin','2026-10-19 17:08:34',NULL,'2026-10-19 17:08:34'),(5,'U_VIEWER','RBAC_VIEWER',NULL,NULL,'2026-10-22 18:26:36',NULL,'2026-10-22 18:26:36');
/*!40000 ALTER TABLE `user_role_info` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `verification_code`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `verification_code` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `biz_type` varchar(32) NOT NULL COMMENT 'SMS / CAPTCHA',
  `target` varchar(128) NOT NULL COMMENT '手机号 / 会话 key',
  `code` varchar(255) NOT NULL COMMENT '验证码或会话 token',
  `ext` varchar(1024) DEFAULT NULL COMMENT '扩展信息(JSON)',
  `expire_time` datetime NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_biz_target` (`biz_type`,`target`),
  KEY `idx_expire` (`expire_time`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='验证码/会话临时表';
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `verification_code` WRITE;
/*!40000 ALTER TABLE `verification_code` DISABLE KEYS */;
INSERT INTO `verification_code` (`id`, `biz_type`, `target`, `code`, `ext`, `expire_time`, `created_at`) VALUES (6,'CAPTCHA','66e3aa34bb6146dda8a7ee7d63af9336','66e3aa34bb6146dda8a7ee7d63af9336','{\"targetX\":219}','2026-10-22 17:47:58','2026-10-22 17:42:58'),(8,'CAPTCHA','59a35ab1de5540c6929565bb738244dc','59a35ab1de5540c6929565bb738244dc','{\"targetX\":89}','2026-10-22 17:49:00','2026-10-22 17:43:59'),(9,'CAPTCHA','760ec4f3d15d49efa022dbbb91a748c2','760ec4f3d15d49efa022dbbb91a748c2','{\"targetX\":202}','2026-10-22 17:49:06','2026-10-22 17:44:06'),(10,'CAPTCHA','244d20271fe94f6caf54acd7fbd3bf99','244d20271fe94f6caf54acd7fbd3bf99','{\"targetX\":250}','2026-10-22 17:49:08','2026-10-22 17:44:07'),(11,'CAPTCHA','84a55e2492744a608cb0395a0a3d72d1','84a55e2492744a608cb0395a0a3d72d1','{\"targetX\":91}','2026-10-22 17:49:09','2026-10-22 17:44:08'),(13,'CAPTCHA','d10c86f0a0594fa6aeada90c0511c159','d10c86f0a0594fa6aeada90c0511c159','{\"targetX\":194}','2026-10-22 17:57:56','2026-10-22 17:52:56'),(17,'SMS','13900000000','565802',NULL,'2026-12-06 14:23:53','2026-12-06 14:18:53');
/*!40000 ALTER TABLE `verification_code` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;


SET FOREIGN_KEY_CHECKS = 1;
