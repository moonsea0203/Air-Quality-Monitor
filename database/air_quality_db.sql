/*
MySQL Data Transfer - 空气质量检测系统数据库
Source Database: air_quality_db
*/
SET FOREIGN_KEY_CHECKS=0;

DROP TABLE IF EXISTS `admins`;
CREATE TABLE `admins` (
  `admin_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '系统管理员编号',
  `admin_code` varchar(20) NOT NULL COMMENT '系统管理员登录编码',
  `password` varchar(20) NOT NULL COMMENT '系统管理员登录密码',
  `remarks` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`admin_id`),
  UNIQUE KEY `dis_code` (`admin_code`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8;

DROP TABLE IF EXISTS `aqi`;
CREATE TABLE `aqi` (
  `aqi_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '空气质量指数级别(共六级)',
  `chinese_explain` varchar(10) NOT NULL COMMENT '空气质量指数级别汉字表述',
  `aqi_explain` varchar(20) NOT NULL COMMENT '空气质量指数级别描述',
  `color` varchar(7) NOT NULL COMMENT '空气质量指数级别表示颜色',
  `health_impact` varchar(500) NOT NULL COMMENT '对健康影响情况',
  `take_steps` varchar(500) NOT NULL COMMENT '建议采取的措施',
  `so2_min` int(11) NOT NULL COMMENT '本级别二氧化硫浓度最小限值',
  `so2_max` int(11) NOT NULL COMMENT '本级别二氧化硫浓度最大限值',
  `co_min` int(11) NOT NULL COMMENT '本级别一氧化碳浓度最小限值',
  `co_max` int(11) NOT NULL COMMENT '本级别一氧化碳浓度最大限值',
  `spm_min` int(11) NOT NULL COMMENT '本级别悬浮颗粒物浓度最小限值',
  `spm_max` int(11) NOT NULL COMMENT '本级别悬浮颗粒物浓度最大限值',
  `remarks` varchar(100) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`aqi_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8;

DROP TABLE IF EXISTS `aqi_feedback`;
CREATE TABLE `aqi_feedback` (
  `af_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '空气质量公众监督反馈信息编号',
  `tel_id` varchar(20) NOT NULL COMMENT '所属公众监督员编号（即手机号码）',
  `province_id` int(11) NOT NULL COMMENT '反馈信息所在省区域编号',
  `city_id` int(11) NOT NULL COMMENT '反馈信息所在市区域编号',
  `address` varchar(200) NOT NULL COMMENT '反馈信息所在区域详细地址',
  `information` varchar(400) NOT NULL COMMENT '反馈信息描述',
  `estimated_grade` int(11) NOT NULL COMMENT '反馈者对空气质量指数级别的预估等级',
  `af_date` varchar(20) NOT NULL COMMENT '反馈日期',
  `af_time` varchar(20) NOT NULL COMMENT '反馈时间',
  `gm_id` int(11) NOT NULL DEFAULT '0' COMMENT '指派网格员编号',
  `assign_date` varchar(20) DEFAULT NULL COMMENT '指派日期',
  `assign_time` varchar(20) DEFAULT NULL COMMENT '指派时间',
  `state` int(11) NOT NULL COMMENT '信息状态: 0:未指派; 1:已指派; 2:已确认',
  `remarks` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`af_id`)
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8;

DROP TABLE IF EXISTS `grid_city`;
CREATE TABLE `grid_city` (
  `city_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '系统网格覆盖市区域编号',
  `city_name` varchar(20) NOT NULL COMMENT '系统网格覆盖市区域名称',
  `province_id` int(11) NOT NULL COMMENT '所属省区域编号',
  `remarks` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`city_id`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8;

DROP TABLE IF EXISTS `grid_member`;
CREATE TABLE `grid_member` (
  `gm_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '网格员编号',
  `gm_name` varchar(20) NOT NULL COMMENT '网格员名称',
  `gm_code` varchar(20) NOT NULL COMMENT '网格员登录编码',
  `password` varchar(20) NOT NULL COMMENT '格网员登录密码',
  `province_id` int(11) NOT NULL COMMENT '网格区域：省编号',
  `city_id` int(11) NOT NULL COMMENT '网格区域：市编号',
  `tel` varchar(20) NOT NULL COMMENT '联系电话',
  `state` int(11) NOT NULL DEFAULT '0' COMMENT '网格员状态（0:工作状态; 1:非工作状态; 2:其它）',
  `remarks` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`gm_id`),
  UNIQUE KEY `gm_code` (`gm_code`)
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8;

DROP TABLE IF EXISTS `grid_province`;
CREATE TABLE `grid_province` (
  `province_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '系统网格覆盖省区域编号',
  `province_name` varchar(20) NOT NULL COMMENT '系统网格覆盖省区域名称',
  `province_abbr` varchar(2) NOT NULL COMMENT '系统网格覆盖省区域简称',
  `remarks` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`province_id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8;

DROP TABLE IF EXISTS `statistics`;
CREATE TABLE `statistics` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '统计信息编号',
  `province_id` int(11) NOT NULL COMMENT '所属省区域编号',
  `city_id` int(11) NOT NULL COMMENT '所属市区域编号',
  `address` varchar(200) NOT NULL COMMENT '反馈信息所在区域详细地址',
  `so2_value` int(11) NOT NULL COMMENT '空气二氧化硫浓度值（单位：μg/m3）',
  `so2_level` int(11) NOT NULL COMMENT '空气二氧化硫指数级别',
  `co_value` int(11) NOT NULL COMMENT '空气一氧化碳浓度值（单位：μg/m3）',
  `co_level` int(11) NOT NULL COMMENT '空气一氧化碳指数级别',
  `spm_value` int(11) NOT NULL COMMENT '空气悬浮颗粒物浓度值（单位：μg/m3）',
  `spm_level` int(11) NOT NULL COMMENT '空气PM2.5指数级别',
  `aqi_id` int(11) NOT NULL COMMENT '空气质量指数级别',
  `confirm_date` varchar(20) NOT NULL COMMENT '确认日期',
  `confirm_time` varchar(20) NOT NULL COMMENT '确认时间',
  `gm_id` int(11) NOT NULL COMMENT '所属网格员编号',
  `fd_id` varchar(20) NOT NULL COMMENT '反馈者编号（公众监督员电话号码）',
  `information` varchar(400) NOT NULL COMMENT '反馈信息描述',
  `remarks` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=43 DEFAULT CHARSET=utf8;

DROP TABLE IF EXISTS `supervisor`;
CREATE TABLE `supervisor` (
  `tel_id` varchar(11) NOT NULL COMMENT '公众监督员编号（即手机号码）',
  `password` varchar(20) NOT NULL COMMENT '公众监督员登录密码',
  `real_name` varchar(20) NOT NULL COMMENT '公众监督员真实姓名',
  `birthday` varchar(20) NOT NULL COMMENT '公众监督员出生日期',
  `sex` int(11) NOT NULL DEFAULT '1' COMMENT '公众监督员性别（1：男；0：女）',
  `remarks` varchar(100) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`tel_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- Seed Data
INSERT INTO `admins` VALUES ('1', 'admin', '123', null);
INSERT INTO `aqi` VALUES ('1', '一', '优', '#02E300', '空气质量令人满意，基本无空气污染', '各类人群可正常活动', '0', '50', '0', '5', '0', '35', null);
INSERT INTO `aqi` VALUES ('2', '二', '良', '#FFFF00', '空气质量可接受，但某些污染物可能对极少数异常敏感人群健康有较弱影响', '极少数异常敏感人群应减少户外活动', '51', '150', '6', '10', '36', '75', null);
INSERT INTO `aqi` VALUES ('3', '三', '轻度污染', '#FF7E00', '易感人群症状有轻度加剧，健康人群出现刺激症状', '儿童、老年人及心脏病、呼吸系统疾病患者应减少长时间、高强度的户外锻炼', '151', '475', '11', '35', '76', '115', null);
INSERT INTO `aqi` VALUES ('4', '四', '中度污染', '#FE0000', '进一步加剧易感人群症状，可能对健康人群心脏、呼吸系统有影响', '儿童、老年人及心脏病、呼吸系统疾病患者避免长时间、高强度的户外锻练，一般人群适量减少户外运动', '476', '800', '36', '60', '116', '150', null);
INSERT INTO `aqi` VALUES ('5', '五', '重度污染', '#98004B', '心脏病和肺病患者症状显著加剧，运动耐受力降低，健康人群普遍出现症状', '儿童、老年人和心脏病、肺病患者应停留在室内，停止户外运动，一般人群减少户外运动', '801', '1600', '61', '90', '151', '250', null);
INSERT INTO `aqi` VALUES ('6', '六', '严重污染', '#7E0123', '健康人群运动耐受力降低，有明显强烈症状，提前出现某些疾病', '儿童、老年人和病人应当留在室内，避免体力消耗，一般人群应避免户外活动', '1601', '2620', '91', '150', '251', '500', null);

INSERT INTO `grid_province` VALUES ('1', '北京市', '京', null),('2', '天津市', '津', null),('3', '河北省', '冀', null),('4', '山西省', '晋', null),('5', '内蒙古', '蒙', null),('6', '辽宁省', '辽', null),('7', '吉林省', '吉', null),('8', '黑龙江省', '黑', null),('9', '上海市', '沪', null),('10', '江苏省', '苏', null),('11', '浙江省', '浙', null),('12', '安徽省', '皖', null),('13', '福建省', '闽', null),('14', '江西省', '赣', null),('15', '山东省', '鲁', null),('16', '河南省', '豫', null);

INSERT INTO `grid_city` VALUES ('1', '北京市', '1', null),('2', '天津市', '2', null),('3', '石家庄市', '3', null),('4', '太原市', '4', null),('5', '呼和浩特市', '5', null),('6', '沈阳市', '6', null),('7', '长春市', '7', null),('8', '哈尔滨市', '8', null),('9', '上海市', '9', null),('10', '南京市', '10', null),('11', '杭州市', '11', null),('12', '合肥市', '12', null),('13', '福州市', '13', null),('14', '南昌市', '14', null),('15', '济南市', '15', null),('16', '郑州市', '16', null),('17', '大连市', '6', null);

INSERT INTO `grid_member` VALUES ('1', '曹操', 'caocao', '123', '1', '1', '12687643458', '0', null),('2', '刘备', 'liubei', '123', '2', '2', '12687643458', '0', null),('3', '孙权', 'sunquan', '123', '3', '3', '12687643458', '0', null),('4', '关羽', 'guanyu', '123', '4', '4', '12687643458', '0', null),('5', '张飞', 'zhangfei', '123', '5', '5', '12687643458', '0', null),('6', '诸葛亮', 'zhugeliang', '123', '6', '6', '12687643458', '0', null);

INSERT INTO `supervisor` VALUES ('13147859658', '123', '柯镇恶', '1984-12-09', '1', null),('13245871254', '123', '朱聪', '1985-02-07', '1', null),('13369852458', '123', '郭靖', '2000-10-12', '1', null);
