CREATE TYPE investigation_status  AS ENUM('OPEN','INVESTIGATING','INVESTIGATED','FAILED');

CREATE TABLE incidents(
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
fingerprint VARCHAR(64) NOT NULL UNIQUE,
service_name TEXT NOT NULL,
endpoint TEXT NOT NULL,
error_message TEXT,
http_status SMALLINT NOT NULL CHECK (http_status BETWEEN 100 AND 599),
occurrence_count INTEGER NOT NULL DEFAULT 1 CHECK (occurrence_count>=1),
status investigation_status NOT NULL DEFAULT 'OPEN',
first_seen_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
last_seen_at TIMESTAMPTZ NOT NULL DEFAULT NOW() CHECK (last_seen_at>=first_seen_at)  
);

CREATE TABLE investigation_reports(
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
incident_id UUID NOT NULL REFERENCES incidents(id)  ON DELETE CASCADE,
root_cause_summary TEXT NOT NULL,
confidence_score NUMERIC(3,2) NOT NULL CHECK (confidence_score BETWEEN 0 AND 1),
report_payload JSONB NOT NULL CHECK (jsonb_typeof(report_payload)= 'object'),
model_name TEXT NOT NULL,
created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


CREATE INDEX idx_incidents_status_last_seen_at ON incidents (status, last_seen_at DESC);
CREATE INDEX idx_investigation_reports_incident_id ON investigation_reports(incident_id);