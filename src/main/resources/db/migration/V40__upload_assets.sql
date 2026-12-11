CREATE TABLE upload_assets (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    object_key  varchar(255) NOT NULL UNIQUE,
    public_url  varchar(500) NOT NULL UNIQUE,
    scope       varchar(30) NOT NULL,
    uploaded_by bigint REFERENCES users(id) ON DELETE SET NULL,
    status      varchar(20) NOT NULL,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX idx_upload_assets_status_updated ON upload_assets(status, updated_at);
