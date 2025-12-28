CREATE DATABASE `sunlightnote-database`;

USE `sunlightnote-database`;

CREATE TABLE `user` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `email` varchar(100) DEFAULT NULL,
   `kakao_id` bigint DEFAULT NULL,
   `password` varchar(255) NOT NULL,
   `nickname` varchar(50) NOT NULL,
   `gender` varchar(10) DEFAULT NULL,
   `birthdate` date DEFAULT NULL,
   `status` tinyint(1) DEFAULT '1',
   `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
   `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
   PRIMARY KEY (`id`),
   UNIQUE KEY `email` (`email`)
 ) ENGINE=InnoDB AUTO_INCREMENT=65 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
 
CREATE TABLE `character` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `type` varchar(10) DEFAULT NULL,
   `name` varchar(50) DEFAULT NULL,
   `image_url` varchar(225) DEFAULT NULL,
   `mbti` varchar(10) DEFAULT NULL,
   `favorites` varchar(255) DEFAULT NULL,
   `hobby` varchar(255) DEFAULT NULL,
   `motto` varchar(255) DEFAULT NULL,
   `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
   PRIMARY KEY (`id`)
 ) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE `daily_log` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `user_id` bigint NOT NULL,
   `date` date NOT NULL,
   `emotion` varchar(20) DEFAULT NULL,
   `sleep_minutes` int DEFAULT NULL,
   `water_intake_cup` int DEFAULT NULL,
   `total_walk_minutes` int DEFAULT NULL,
   `comment` text,
   `comment_short` varchar(255) DEFAULT NULL,
   `daily_summary` text,
   `daily_analysis` tinyint(1) DEFAULT NULL,
   `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
   `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
   `weather_main` varchar(20) DEFAULT NULL,
   `weather_icon` varchar(10) DEFAULT NULL,
   `weather_temp` double DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `uq_user_date` (`user_id`,`date`),
   KEY `idx_user` (`user_id`),
   KEY `idx_date` (`date`),
   CONSTRAINT `daily_log_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
 ) ENGINE=InnoDB AUTO_INCREMENT=87 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `egg` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `type` varchar(50) DEFAULT NULL,
   `name` varchar(50) DEFAULT NULL,
   `image_url` varchar(255) DEFAULT NULL,
   `required_login_days` int DEFAULT '7',
   PRIMARY KEY (`id`)
 ) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `meal` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `name` varchar(100) NOT NULL,
   `carbs` decimal(6,2) DEFAULT NULL,
   `pro` decimal(6,2) DEFAULT NULL,
   `fat` decimal(6,2) DEFAULT NULL,
   `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
   `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
   PRIMARY KEY (`id`),
   UNIQUE KEY `name` (`name`)
 ) ENGINE=InnoDB AUTO_INCREMENT=3436 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `monthly_summary` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `user_id` bigint DEFAULT NULL,
   `year` int DEFAULT NULL,
   `month` int DEFAULT NULL,
   `emotion_map` text,
   `monthly_comment` text,
   `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
   `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
   PRIMARY KEY (`id`),
   KEY `fk__monthly_user` (`user_id`),
   CONSTRAINT `fk__monthly_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
 ) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `user_character` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `user_id` bigint DEFAULT NULL,
   `character_id` bigint DEFAULT NULL,
   `character_type` varchar(10) DEFAULT NULL,
   `is_main` tinyint(1) DEFAULT '0',
   `acquired_date` datetime DEFAULT CURRENT_TIMESTAMP,
   PRIMARY KEY (`id`),
   KEY `fk_character_id` (`character_id`),
   KEY `fk_character_user_id` (`user_id`),
   CONSTRAINT `fk_character_id` FOREIGN KEY (`character_id`) REFERENCES `character` (`id`),
   CONSTRAINT `fk_character_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
 ) ENGINE=InnoDB AUTO_INCREMENT=105 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `user_egg` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `user_id` bigint NOT NULL,
   `egg_id` bigint NOT NULL,
   `type` varchar(50) DEFAULT NULL,
   `required_login_days` int DEFAULT '7',
   `obtained_at` datetime DEFAULT CURRENT_TIMESTAMP,
   `hatched_yn` char(1) DEFAULT 'N',
   `hatched_character_id` bigint NOT NULL,
   PRIMARY KEY (`id`),
   KEY `fk_egg_id` (`egg_id`),
   KEY `fk_hatched_character_id` (`hatched_character_id`),
   KEY `fk_egg_user_id` (`user_id`),
   CONSTRAINT `fk_egg_id` FOREIGN KEY (`egg_id`) REFERENCES `egg` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
   CONSTRAINT `fk_egg_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
   CONSTRAINT `fk_hatched_character_id` FOREIGN KEY (`hatched_character_id`) REFERENCES `character` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
 ) ENGINE=InnoDB AUTO_INCREMENT=53 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `walk_log` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `daily_log_id` bigint NOT NULL,
   `user_id` bigint NOT NULL,
   `start_time` datetime NOT NULL,
   `end_time` datetime DEFAULT NULL,
   `duration_minutes` int DEFAULT NULL,
   `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
   `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
   PRIMARY KEY (`id`),
   KEY `idx_walklog_daily_log` (`daily_log_id`),
   KEY `fk_walklog_user` (`user_id`),
   CONSTRAINT `fk_walklog_dailylog` FOREIGN KEY (`daily_log_id`) REFERENCES `daily_log` (`id`) ON DELETE CASCADE,
   CONSTRAINT `fk_walklog_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
 ) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


  
  CREATE TABLE `weekly_summary_score` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `user_id` bigint DEFAULT NULL,
   `year` int DEFAULT NULL,
   `month` int DEFAULT NULL,
   `week` int DEFAULT NULL,
   `sleep_score` int DEFAULT NULL,
   `water_score` int DEFAULT NULL,
   `walk_score` int DEFAULT NULL,
   `meal_score` int DEFAULT NULL,
   `top_score_type` varchar(10) DEFAULT NULL,
   `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
   `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
   PRIMARY KEY (`id`),
   KEY `fk_user_id` (`user_id`),
   CONSTRAINT `fk_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE dailymeal (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `daily_log_id` bigint NOT NULL,
   `date` date NOT NULL,
   `meal_type` enum('BREAKFAST','LUNCH','DINNER','SNACK') NOT NULL,
   `image_path` varchar(500) DEFAULT NULL,
   PRIMARY KEY (`id`),
   UNIQUE KEY `uq_daily_log_meal` (`daily_log_id`,`meal_type`),
   CONSTRAINT `dailymeal_ibfk_1` FOREIGN KEY (`daily_log_id`) REFERENCES `daily_log` (`id`) ON DELETE CASCADE
 ) ENGINE=InnoDB AUTO_INCREMENT=265 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `dailymeal_food` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `dailymeal_id` bigint NOT NULL,
   `meal_id` bigint DEFAULT NULL,
   `custom_meal` varchar(255) DEFAULT NULL,
   `carbs` int DEFAULT NULL,
   `pro` int DEFAULT NULL,
   `fat` int DEFAULT NULL,
   PRIMARY KEY (`id`),
   KEY `meal_id` (`meal_id`),
   KEY `dailymeal_food_ibfk_1` (`dailymeal_id`),
   CONSTRAINT `dailymeal_food_ibfk_1` FOREIGN KEY (`dailymeal_id`) REFERENCES `dailymeal` (`id`) ON DELETE CASCADE,
   CONSTRAINT `dailymeal_food_ibfk_2` FOREIGN KEY (`meal_id`) REFERENCES `meal` (`id`)
 ) ENGINE=InnoDB AUTO_INCREMENT=65 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `daily_recommend` (
   `id` bigint NOT NULL AUTO_INCREMENT,
   `user_id` bigint NOT NULL,
   `daily_log_id` bigint DEFAULT NULL,
   `date` date NOT NULL,
   `character_type` varchar(10) NOT NULL,
   `category` varchar(20) NOT NULL,
   `payload_json` json NOT NULL,
   `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
   `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
   PRIMARY KEY (`id`),
   UNIQUE KEY `uq_user_date_category` (`user_id`,`date`,`category`),
   KEY `fk_daily_recommend_log` (`daily_log_id`),
   CONSTRAINT `fk_daily_recommend_log` FOREIGN KEY (`daily_log_id`) REFERENCES `daily_log` (`id`) ON DELETE CASCADE,
   CONSTRAINT `fk_daily_recommend_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
 ) ENGINE=InnoDB AUTO_INCREMENT=76 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
