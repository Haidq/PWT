CREATE TABLE approvals (
    id BIGSERIAL PRIMARY KEY,
    time_entry_id BIGINT NOT NULL REFERENCES time_entries(id),
    action VARCHAR(20) NOT NULL CHECK (action IN ('APPROVE', 'REJECT', 'OVERRIDE')),
    actor_id BIGINT NOT NULL REFERENCES users(id),
    comment TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_approvals_time_entry_id ON approvals(time_entry_id);
CREATE INDEX idx_approvals_actor_id ON approvals(actor_id);
