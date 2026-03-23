/*
SQLyog Professional v12.09 (64 bit)
MySQL - 5.7.24-log 
*********************************************************************
* 通知记录表结构
* 用于存储通知发送记录、状态追踪和重试机制
*********************************************************************
*/

/*Table structure for table `tongzhijilu` */

CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yuyuebianhao` varchar(200) DEFAULT NULL COMMENT '预约编号',
  `yishengzhanghao` varchar(200) DEFAULT NULL COMMENT '医生账号',
  `zhanghao` varchar(200) DEFAULT NULL COMMENT '用户账号',
  `tongzhileixing` int(11) DEFAULT NULL COMMENT '通知类型（1-预约成功通知 2-就诊前一天提醒 3-就诊当天提醒）',
  `tongzhineirong` longtext COMMENT '通知内容',
  `fasongzhuangtai` int(11) DEFAULT '0' COMMENT '发送状态（0-待发送 1-发送成功 2-发送失败）',
  `fasongshijian` datetime DEFAULT NULL COMMENT '发送时间',
  `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数',
  `shibaiyuanyin` varchar(500) DEFAULT NULL COMMENT '失败原因',
  `jieshouzhuangtai` int(11) DEFAULT '0' COMMENT '用户接收状态（0-未接收 1-已接收 2-已读）',
  `jieshoushijian` datetime DEFAULT NULL COMMENT '用户接收时间',
  `jiuzhenshijian` datetime DEFAULT NULL COMMENT '就诊时间',
  PRIMARY KEY (`id`),
  KEY `idx_yuyuebianhao` (`yuyuebianhao`),
  KEY `idx_zhanghao` (`zhanghao`),
  KEY `idx_fasongzhuangtai` (`fasongzhuangtai`),
  KEY `idx_jieshouzhuangtai` (`jieshouzhuangtai`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='通知记录';

/*Data for the table `tongzhijilu` */

/* 添加注释说明 */
/* 
通知类型说明：
1 - 预约成功通知：用户预约审核通过后立即发送
2 - 就诊前一天提醒：就诊前一天发送的提醒
3 - 就诊当天提醒：就诊当天发送的提醒

发送状态说明：
0 - 待发送：通知已创建但尚未发送
1 - 发送成功：通知已成功发送
2 - 发送失败：通知发送失败，等待重试

接收状态说明：
0 - 未接收：用户尚未接收通知
1 - 已接收：用户已接收通知（如短信已送达、推送已到达）
2 - 已读：用户已阅读通知
*/
