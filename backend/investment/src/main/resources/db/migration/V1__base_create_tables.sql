CREATE TABLE category (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE cost_center (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    category_id UUID NOT NULL,
    CONSTRAINT fk_cost_center_category 
        FOREIGN KEY (category_id)
        REFERENCES category(id) 
);

CREATE TABLE investment_application (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1024) NOT NULL,
    amount DECIMAL(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(50) NOT NULL,
    requester_id UUID NOT NULL,
    cost_center_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_investment_application_cost_center 
        FOREIGN KEY (cost_center_id)
        REFERENCES cost_center(id)
);

CREATE TABLE approval_decision (
    id UUID PRIMARY KEY,
    investment_application_id UUID NOT NULL,
    approver_id UUID NOT NULL,
    decision_type VARCHAR(50) NOT NULL,
    comment VARCHAR(1024),
    created_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_approval_decision_investment_application 
        FOREIGN KEY (investment_application_id)
        REFERENCES investment_application(id)
);

CREATE TABLE outbox_event (
    id              UUID PRIMARY KEY,
    application_id  UUID NOT NULL,
    event_type      VARCHAR(100) NOT NULL,
    payload         JSONB NOT NULL,
    created_at      TIMESTAMP NOT NULL,
    sent_at         TIMESTAMP
);

CREATE INDEX idx_outbox_unsent
    ON outbox_event (created_at)
    WHERE sent_at IS NULL;
