DROP TABLE IF EXISTS verification_jobs CASCADE;
DROP TABLE IF EXISTS verification_reports CASCADE;
DROP TABLE IF EXISTS revoked_tokens CASCADE;
DROP TABLE IF EXISTS notifications CASCADE;
DROP TABLE IF EXISTS documents CASCADE;
DROP TABLE IF EXISTS audit_logs CASCADE;

ALTER TABLE users ALTER COLUMN failed_login_attempts SET DEFAULT 0;
ALTER TABLE verification_job ALTER COLUMN retry_count SET DEFAULT 0;

ALTER TABLE verification_job RENAME TO verification_jobs;
ALTER TABLE verification_report RENAME TO verification_reports;
ALTER TABLE revoked_token RENAME TO revoked_tokens;
ALTER TABLE notification RENAME TO notifications;
ALTER TABLE document RENAME TO documents;
ALTER TABLE audit_log RENAME TO audit_logs;
