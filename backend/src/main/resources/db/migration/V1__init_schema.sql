-- China Connect 1.0 — schema ban đầu. Thời gian lưu theo UTC.
-- Không có cột lưu mật khẩu / cookie / token của Facebook.

CREATE TABLE app_users (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  display_name  VARCHAR(100) NOT NULL,
  role          VARCHAR(20)  NOT NULL,
  enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
  created_at    DATETIME(6)  NOT NULL,
  updated_at    DATETIME(6)  NOT NULL,
  CONSTRAINT uk_app_users_username UNIQUE (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tài khoản mạng xã hội được QUẢN LÝ (chỉ là hồ sơ ghi chú, không chứa thông tin đăng nhập)
CREATE TABLE accounts (
  id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
  display_name       VARCHAR(100)  NOT NULL,
  platform           VARCHAR(20)   NOT NULL,
  browser_profile    VARCHAR(100)  NULL,
  note               VARCHAR(1000) NULL,
  connection_status  VARCHAR(20)   NOT NULL,
  session_status     VARCHAR(20)   NOT NULL,
  needs_verification BOOLEAN       NOT NULL DEFAULT FALSE,
  paused             BOOLEAN       NOT NULL DEFAULT FALSE,
  last_active_at     DATETIME(6)   NULL,
  owner_user_id      BIGINT        NULL,
  version            INT           NOT NULL DEFAULT 0,
  created_at         DATETIME(6)   NOT NULL,
  updated_at         DATETIME(6)   NOT NULL,
  CONSTRAINT uk_accounts_platform_name UNIQUE (platform, display_name),
  CONSTRAINT fk_accounts_owner FOREIGN KEY (owner_user_id) REFERENCES app_users (id) ON DELETE SET NULL,
  INDEX idx_accounts_session_status (session_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE account_sessions (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  account_id     BIGINT      NOT NULL,
  started_at     DATETIME(6) NOT NULL,
  ended_at       DATETIME(6) NULL,
  end_reason     VARCHAR(30) NULL,
  opened_by      BIGINT      NULL,
  CONSTRAINT fk_sessions_account FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE CASCADE,
  CONSTRAINT fk_sessions_user FOREIGN KEY (opened_by) REFERENCES app_users (id) ON DELETE SET NULL,
  INDEX idx_sessions_account_started (account_id, started_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Cộng đồng: chỉ thông tin công khai do người vận hành chủ động lưu
CREATE TABLE communities (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  platform        VARCHAR(20)   NOT NULL,
  name            VARCHAR(255)  NOT NULL,
  url             VARCHAR(500)  NOT NULL,
  normalized_url  VARCHAR(500)  NOT NULL,
  topic           VARCHAR(50)   NULL,
  language        VARCHAR(10)   NULL,
  city            VARCHAR(100)  NULL,
  university      VARCHAR(150)  NULL,
  description     TEXT          NULL,
  source          VARCHAR(30)   NOT NULL,
  relevance_score INT           NULL,
  relevance_label VARCHAR(20)   NULL,
  score_detail    VARCHAR(1000) NULL,
  seen            BOOLEAN       NOT NULL DEFAULT FALSE,
  favorite        BOOLEAN       NOT NULL DEFAULT FALSE,
  watched         BOOLEAN       NOT NULL DEFAULT FALSE,
  note            VARCHAR(1000) NULL,
  discovered_at   DATETIME(6)   NOT NULL,
  discovered_by   BIGINT        NULL,
  created_at      DATETIME(6)   NOT NULL,
  updated_at      DATETIME(6)   NOT NULL,
  CONSTRAINT uk_communities_url UNIQUE (platform, normalized_url),
  CONSTRAINT fk_communities_user FOREIGN KEY (discovered_by) REFERENCES app_users (id) ON DELETE SET NULL,
  INDEX idx_communities_score (relevance_score),
  INDEX idx_communities_discovered (discovered_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE community_keywords (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  keyword    VARCHAR(100) NOT NULL,
  language   VARCHAR(10)  NOT NULL,
  topic      VARCHAR(50)  NULL,
  active     BOOLEAN      NOT NULL DEFAULT TRUE,
  created_at DATETIME(6)  NOT NULL,
  CONSTRAINT uk_keywords UNIQUE (keyword, language)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE community_tags (
  community_id BIGINT      NOT NULL,
  tag          VARCHAR(50) NOT NULL,
  PRIMARY KEY (community_id, tag),
  CONSTRAINT fk_tags_community FOREIGN KEY (community_id) REFERENCES communities (id) ON DELETE CASCADE,
  INDEX idx_tags_tag (tag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE community_monitoring (
  id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
  community_id          BIGINT      NOT NULL,
  enabled               BOOLEAN     NOT NULL DEFAULT TRUE,
  frequency_hours       INT         NOT NULL DEFAULT 24,
  last_checked_at       DATETIME(6) NULL,
  last_status           VARCHAR(20) NULL,
  last_http_status      INT         NULL,
  last_description_hash CHAR(64)    NULL,
  next_check_at         DATETIME(6) NULL,
  created_at            DATETIME(6) NOT NULL,
  updated_at            DATETIME(6) NOT NULL,
  CONSTRAINT uk_monitoring_community UNIQUE (community_id),
  CONSTRAINT fk_monitoring_community FOREIGN KEY (community_id) REFERENCES communities (id) ON DELETE CASCADE,
  INDEX idx_monitoring_next (enabled, next_check_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE lead_sources (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  name       VARCHAR(100) NOT NULL,
  kind       VARCHAR(30)  NOT NULL,
  created_at DATETIME(6)  NOT NULL,
  CONSTRAINT uk_lead_sources_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Người quan tâm: chỉ dữ liệu họ tự cung cấp, có ghi nhận đồng ý
CREATE TABLE leads (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name        VARCHAR(150)  NOT NULL,
  contact_channel  VARCHAR(30)   NOT NULL,
  contact_value    VARCHAR(255)  NOT NULL,
  need             VARCHAR(2000) NULL,
  desired_city     VARCHAR(100)  NULL,
  major            VARCHAR(150)  NULL,
  university       VARCHAR(150)  NULL,
  chinese_level    VARCHAR(20)   NULL,
  budget_note      VARCHAR(255)  NULL,
  intake           VARCHAR(20)   NULL,
  status           VARCHAR(30)   NOT NULL,
  score            INT           NOT NULL DEFAULT 0,
  assigned_user_id BIGINT        NULL,
  source_id        BIGINT        NULL,
  consent_at       DATETIME(6)   NOT NULL,
  consent_note     VARCHAR(500)  NULL,
  retention_until  DATE          NULL,
  version          INT           NOT NULL DEFAULT 0,
  created_at       DATETIME(6)   NOT NULL,
  updated_at       DATETIME(6)   NOT NULL,
  CONSTRAINT fk_leads_user FOREIGN KEY (assigned_user_id) REFERENCES app_users (id) ON DELETE SET NULL,
  CONSTRAINT fk_leads_source FOREIGN KEY (source_id) REFERENCES lead_sources (id) ON DELETE SET NULL,
  INDEX idx_leads_status (status),
  INDEX idx_leads_assigned (assigned_user_id),
  INDEX idx_leads_retention (retention_until)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE lead_interests (
  lead_id  BIGINT      NOT NULL,
  interest VARCHAR(30) NOT NULL,
  PRIMARY KEY (lead_id, interest),
  CONSTRAINT fk_interests_lead FOREIGN KEY (lead_id) REFERENCES leads (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE campaigns (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(150)  NOT NULL,
  kind          VARCHAR(30)   NOT NULL,
  audience      VARCHAR(255)  NULL,
  content       TEXT          NULL,
  starts_at     DATETIME(6)   NULL,
  ends_at       DATETIME(6)   NULL,
  owner_user_id BIGINT        NULL,
  status        VARCHAR(20)   NOT NULL,
  result        VARCHAR(2000) NULL,
  created_at    DATETIME(6)   NOT NULL,
  updated_at    DATETIME(6)   NOT NULL,
  CONSTRAINT fk_campaigns_owner FOREIGN KEY (owner_user_id) REFERENCES app_users (id) ON DELETE SET NULL,
  INDEX idx_campaigns_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE campaign_tasks (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  campaign_id BIGINT       NOT NULL,
  title       VARCHAR(255) NOT NULL,
  assignee_id BIGINT       NULL,
  due_at      DATETIME(6)  NULL,
  status      VARCHAR(20)  NOT NULL,
  created_at  DATETIME(6)  NOT NULL,
  updated_at  DATETIME(6)  NOT NULL,
  CONSTRAINT fk_tasks_campaign FOREIGN KEY (campaign_id) REFERENCES campaigns (id) ON DELETE CASCADE,
  CONSTRAINT fk_tasks_user FOREIGN KEY (assignee_id) REFERENCES app_users (id) ON DELETE SET NULL,
  INDEX idx_tasks_campaign (campaign_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE notifications (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    BIGINT        NULL,
  level      VARCHAR(10)   NOT NULL,
  title      VARCHAR(200)  NOT NULL,
  body       VARCHAR(1000) NULL,
  link       VARCHAR(500)  NULL,
  read_at    DATETIME(6)   NULL,
  created_at DATETIME(6)   NOT NULL,
  CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES app_users (id) ON DELETE CASCADE,
  INDEX idx_notifications_user (user_id, read_at),
  INDEX idx_notifications_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE audit_logs (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  username   VARCHAR(50)   NULL,
  action     VARCHAR(50)   NOT NULL,
  entity     VARCHAR(50)   NOT NULL,
  entity_id  VARCHAR(50)   NULL,
  detail     VARCHAR(1000) NULL,
  created_at DATETIME(6)   NOT NULL,
  INDEX idx_audit_created (created_at),
  INDEX idx_audit_entity (entity, entity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE application_settings (
  setting_key   VARCHAR(100)  PRIMARY KEY,
  setting_value VARCHAR(1000) NOT NULL,
  updated_at    DATETIME(6)   NOT NULL,
  updated_by    VARCHAR(50)   NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
