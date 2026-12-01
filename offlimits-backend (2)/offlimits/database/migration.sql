-- Off Limits: kiegészítések a fitness.sql-hez.
-- FUTTASD EGYSZER, a fitness.sql importálása UTÁN (phpMyAdmin -> fitness adatbázis -> SQL fül).
USE `fitness`;

-- 1) Felhasználók: letiltás (admin panel) + utolsó belépés
ALTER TABLE `users`
  ADD COLUMN `is_active` tinyint(1) NOT NULL DEFAULT 1,
  ADD COLUMN `last_login_at` datetime NULL DEFAULT NULL;

-- 2) Egyéni gyakorlatok (a felhasználó által beírt, nem könyvtári gyakorlatok)
ALTER TABLE `exercises`
  ADD COLUMN `created_by` bigint(20) UNSIGNED NULL DEFAULT NULL,
  ADD CONSTRAINT `fk_exercises_creator` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE CASCADE;

-- 3) Heti terv: melyik napra szól a gyakorlat + a tervezett súly (kg)
ALTER TABLE `workout_plan_exercises`
  ADD COLUMN `day_of_week` tinyint(3) UNSIGNED NOT NULL DEFAULT 1 COMMENT '1=hétfő ... 7=vasárnap',
  ADD COLUMN `weight` decimal(6,2) NOT NULL DEFAULT 0 COMMENT 'kg';

-- 4) Napló: a terv melyik napját teljesítette
ALTER TABLE `workout_logs`
  ADD COLUMN `day_of_week` tinyint(3) UNSIGNED NULL DEFAULT NULL COMMENT '1=hétfő ... 7=vasárnap';

-- 5) Közösség: megosztott tervek, értékelés (1-10), kommentek
CREATE TABLE `shared_plans` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) UNSIGNED NOT NULL,
  `title` varchar(60) NOT NULL,
  `description` varchar(200) NOT NULL DEFAULT '',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_shared_plans_user` (`user_id`),
  CONSTRAINT `fk_shared_plans_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `shared_plan_exercises` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `shared_plan_id` bigint(20) UNSIGNED NOT NULL,
  `name` varchar(100) NOT NULL,
  `muscle` varchar(20) NOT NULL,
  `sets` smallint(5) UNSIGNED NOT NULL,
  `reps` smallint(5) UNSIGNED NOT NULL,
  `weight` decimal(6,2) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_spe_plan` (`shared_plan_id`),
  CONSTRAINT `fk_spe_plan` FOREIGN KEY (`shared_plan_id`) REFERENCES `shared_plans` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `shared_plan_ratings` (
  `shared_plan_id` bigint(20) UNSIGNED NOT NULL,
  `user_id` bigint(20) UNSIGNED NOT NULL,
  `rating` tinyint(3) UNSIGNED NOT NULL,
  PRIMARY KEY (`shared_plan_id`,`user_id`),
  CONSTRAINT `fk_spr_plan` FOREIGN KEY (`shared_plan_id`) REFERENCES `shared_plans` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_spr_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `shared_plan_comments` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `shared_plan_id` bigint(20) UNSIGNED NOT NULL,
  `user_id` bigint(20) UNSIGNED NOT NULL,
  `comment` varchar(300) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_spc_plan` (`shared_plan_id`),
  CONSTRAINT `fk_spc_plan` FOREIGN KEY (`shared_plan_id`) REFERENCES `shared_plans` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_spc_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6) Kapcsolat űrlap üzenetei (admin felület)
CREATE TABLE `contact_messages` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) UNSIGNED NULL DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(255) NOT NULL,
  `subject` varchar(150) NOT NULL,
  `message` text NOT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_contact_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
