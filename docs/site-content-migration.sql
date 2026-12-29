-- Apply to the website MySQL database before starting the updated API.
CREATE TABLE IF NOT EXISTS site_content (
 id BIGINT NOT NULL PRIMARY KEY, version BIGINT NOT NULL,
 draft_content LONGTEXT NOT NULL, published_content LONGTEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS site_media (
 id VARCHAR(32) NOT NULL PRIMARY KEY, image_data LONGBLOB NOT NULL
);
CREATE TABLE IF NOT EXISTS control_settings (
 id BIGINT NOT NULL PRIMARY KEY, otp_email VARCHAR(512) NOT NULL
);
CREATE TABLE IF NOT EXISTS private_uploads (
 id VARCHAR(32) NOT NULL PRIMARY KEY, file_data LONGBLOB NOT NULL,
 created_at DATETIME(6) NOT NULL
);

-- Run this once if the existing career_applications table lacks terms_accepted.
ALTER TABLE career_applications ADD COLUMN terms_accepted BOOLEAN NULL;
