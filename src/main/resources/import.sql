CREATE INDEX idx_verification_jobs_user_id ON verification_job(user_id);
CREATE INDEX idx_verification_jobs_status ON verification_job(status);
CREATE INDEX idx_verification_jobs_retry ON verification_job(next_retry_at, retry_count) WHERE status = 'failed' AND retry_count < 3;

CREATE INDEX idx_documents_job_id ON document(job_id);
CREATE INDEX idx_documents_user_id ON document(user_id);
CREATE INDEX idx_documents_status ON document(status);
CREATE INDEX idx_documents_last_accessed ON document(last_accessed);
CREATE INDEX idx_documents_expiry ON document(expiry_date);
CREATE INDEX idx_documents_status_expiry ON document(status, expiry_date);

CREATE INDEX idx_verification_reports_job_id ON verification_report(job_id);
CREATE INDEX idx_verification_reports_document_id ON verification_report(document_id);

CREATE INDEX idx_notifications_user_id ON notification(user_id);
CREATE INDEX idx_notifications_related_document_id ON notification(related_document_id);
CREATE INDEX idx_notifications_created ON notification(created_at);
CREATE INDEX idx_audit_logs_created ON audit_log(created_at);

CREATE INDEX idx_audit_logs_user_id ON audit_log(user_id);
--CREATE INDEX idx_users_locked_until ON user(locked_until) WHERE is_locked = TRUE;