CREATE DATABASE `aspen`;

use aspen;
-- aspen.alert definition

CREATE TABLE `alert` (
  `alert_id` bigint NOT NULL AUTO_INCREMENT,
  `trade_id` bigint NOT NULL,
  `alert_type` varchar(32) NOT NULL,
  `severity` varchar(16) NOT NULL COMMENT 'LOW/MEDIUM/HIGH',
  `message` varchar(255) DEFAULT NULL,
  `status` varchar(16) NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`alert_id`),
  KEY `idx_trade` (`trade_id`),
  KEY `idx_severity` (`severity`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='交易告警表';


-- aspen.alert_event_dedup definition

CREATE TABLE `alert_event_dedup` (
  `event_id` varchar(64) NOT NULL,
  `topic` varchar(100) DEFAULT NULL,
  `partition_id` int DEFAULT NULL,
  `offset_id` bigint DEFAULT NULL,
  `consume_time` datetime DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`event_id`),
  KEY `idx_ced_consume_time` (`consume_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- aspen.announcement definition

CREATE TABLE `announcement` (
  `announcement_id` bigint NOT NULL AUTO_INCREMENT,
  `trade_id` bigint NOT NULL,
  `channel` varchar(32) NOT NULL COMMENT 'EMAIL/SYSTEM',
  `content` text NOT NULL,
  `status` varchar(16) NOT NULL,
  `retry_count` int NOT NULL DEFAULT '0',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`announcement_id`),
  UNIQUE KEY `uk_trade` (`trade_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='交易公告表';


-- aspen.announcement_event_dedup definition

CREATE TABLE `announcement_event_dedup` (
  `event_id` varchar(64) NOT NULL,
  `topic` varchar(100) DEFAULT NULL,
  `partition_id` int DEFAULT NULL,
  `offset_id` bigint DEFAULT NULL,
  `consume_time` datetime DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`event_id`),
  KEY `idx_ced_consume_time` (`consume_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- aspen.ca_event definition

CREATE TABLE `ca_event` (
  `ca_event_id` varchar(50) NOT NULL,
  `instrument_id` varchar(50) NOT NULL,
  `ca_type` varchar(30) NOT NULL,
  `announce_date` datetime DEFAULT NULL,
  `effective_date` datetime NOT NULL,
  `param1` decimal(18,6) DEFAULT NULL,
  `param2` decimal(18,6) DEFAULT NULL,
  `param3` varchar(100) DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  `source_system` varchar(50) DEFAULT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `version` int DEFAULT NULL,
  PRIMARY KEY (`ca_event_id`),
  KEY `idx_ca_symbol` (`instrument_id`),
  KEY `idx_ca_effective` (`effective_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- aspen.ca_event_dedup definition

CREATE TABLE `ca_event_dedup` (
  `event_id` varchar(64) NOT NULL,
  `topic` varchar(100) DEFAULT NULL,
  `partition_id` int DEFAULT NULL,
  `offset_id` bigint DEFAULT NULL,
  `consume_time` datetime DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`event_id`),
  KEY `idx_ced_consume_time` (`consume_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- aspen.derived_trade definition

CREATE TABLE `derived_trade` (
  `derived_trade_id` varchar(50) NOT NULL,
  `source_trade_id` varchar(50) NOT NULL,
  `ca_event_id` varchar(50) NOT NULL,
  `account_id` varchar(50) NOT NULL,
  `instrument_id` varchar(50) NOT NULL,
  `new_instrument_id` varchar(50) DEFAULT NULL,
  `original_qty` decimal(18,6) DEFAULT NULL,
  `adjusted_qty` decimal(18,6) DEFAULT NULL,
  `original_price` decimal(18,6) DEFAULT NULL,
  `adjusted_price` decimal(18,6) DEFAULT NULL,
  `effective_date` datetime NOT NULL,
  `ca_type` varchar(30) NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`derived_trade_id`),
  KEY `idx_dt_source_trade` (`source_trade_id`),
  KEY `idx_dt_ca_event` (`ca_event_id`),
  KEY `idx_dt_symbol` (`instrument_id`),
  KEY `idx_dt_effective` (`effective_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- aspen.derived_trade_event_dedup definition

CREATE TABLE `derived_trade_event_dedup` (
  `event_id` varchar(64) NOT NULL,
  `topic` varchar(100) DEFAULT NULL,
  `partition_id` int DEFAULT NULL,
  `offset_id` bigint DEFAULT NULL,
  `consume_time` datetime DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`event_id`),
  KEY `idx_ced_consume_time` (`consume_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- aspen.notification definition

CREATE TABLE `notification` (
  `notification_id` bigint NOT NULL AUTO_INCREMENT,
  `trade_id` bigint NOT NULL,
  `target` varchar(64) NOT NULL COMMENT 'userId / system',
  `channel` varchar(32) NOT NULL COMMENT 'SMS/PUSH/EMAIL',
  `status` varchar(16) NOT NULL,
  `retry_count` int NOT NULL DEFAULT '0',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_id`),
  UNIQUE KEY `uk_trade_channel` (`trade_id`,`channel`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='交易通知表';


-- aspen.notification_event_dedup definition

CREATE TABLE `notification_event_dedup` (
  `event_id` varchar(64) NOT NULL,
  `topic` varchar(100) DEFAULT NULL,
  `partition_id` int DEFAULT NULL,
  `offset_id` bigint DEFAULT NULL,
  `consume_time` datetime DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`event_id`),
  KEY `idx_ced_consume_time` (`consume_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- aspen.`position` definition

CREATE TABLE `position` (
  `position_id` bigint NOT NULL AUTO_INCREMENT,
  `trade_id` bigint NOT NULL,
  `account_id` varchar(64) NOT NULL,
  `instrument_id` varchar(64) NOT NULL,
  `quantity` decimal(18,6) NOT NULL,
  `status` varchar(16) NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`position_id`),
  UNIQUE KEY `uk_trade` (`trade_id`),
  KEY `idx_account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='持仓变更表';


-- aspen.position_event_dedup definition

CREATE TABLE `position_event_dedup` (
  `event_id` varchar(64) NOT NULL,
  `topic` varchar(100) DEFAULT NULL,
  `partition_id` int DEFAULT NULL,
  `offset_id` bigint DEFAULT NULL,
  `consume_time` datetime DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`event_id`),
  KEY `idx_ced_consume_time` (`consume_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- aspen.settlement definition

CREATE TABLE `settlement` (
  `settlement_id` bigint NOT NULL AUTO_INCREMENT,
  `trade_id` bigint NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `currency` varchar(10) NOT NULL,
  `status` varchar(16) NOT NULL,
  `error_code` varchar(64) DEFAULT NULL,
  `error_message` varchar(255) DEFAULT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`settlement_id`),
  UNIQUE KEY `uk_trade` (`trade_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='交易清算表';


-- aspen.settlement_event_dedup definition

CREATE TABLE `settlement_event_dedup` (
  `event_id` varchar(64) NOT NULL,
  `topic` varchar(100) DEFAULT NULL,
  `partition_id` int DEFAULT NULL,
  `offset_id` bigint DEFAULT NULL,
  `consume_time` datetime DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`event_id`),
  KEY `idx_ced_consume_time` (`consume_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- aspen.trade_aggregate definition

CREATE TABLE `trade_aggregate` (
  `trade_id` bigint NOT NULL COMMENT '交易唯一ID',
  `settlement_status` varchar(16) NOT NULL DEFAULT 'INIT',
  `position_status` varchar(16) NOT NULL DEFAULT 'INIT',
  `announcement_status` varchar(16) NOT NULL DEFAULT 'INIT',
  `alert_status` varchar(16) NOT NULL DEFAULT 'INIT',
  `notification_status` varchar(16) NOT NULL DEFAULT 'INIT',
  `final_status` varchar(16) NOT NULL DEFAULT 'PROCESSING',
  `version` int NOT NULL DEFAULT '0',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`trade_id`),
  KEY `idx_final_status` (`final_status`),
  KEY `idx_update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='交易下游处理状态聚合表';


-- aspen.trade_event definition

CREATE TABLE `trade_event` (
  `trade_id` varchar(50) NOT NULL,
  `account_id` varchar(50) NOT NULL,
  `instrument_id` varchar(50) NOT NULL,
  `event_type` varchar(30) NOT NULL,
  `quantity` decimal(18,6) DEFAULT NULL,
  `price` decimal(18,6) DEFAULT NULL,
  `amount` decimal(18,2) DEFAULT NULL,
  `currency` varchar(10) DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  `source_system` varchar(50) DEFAULT NULL,
  `trade_date` datetime NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `version` int DEFAULT NULL,
  PRIMARY KEY (`trade_id`),
  KEY `idx_te_trade` (`trade_id`),
  KEY `idx_te_symbol` (`instrument_id`),
  KEY `idx_te_tradedate` (`trade_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- aspen.trade_event_dedup definition

CREATE TABLE `trade_event_dedup` (
  `topic` varchar(100) DEFAULT NULL,
  `partition_id` int DEFAULT NULL,
  `offset_id` bigint DEFAULT NULL,
  `consume_time` datetime DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  `trade_id` varchar(64) DEFAULT NULL,
  KEY `idx_ted_consume_time` (`consume_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;