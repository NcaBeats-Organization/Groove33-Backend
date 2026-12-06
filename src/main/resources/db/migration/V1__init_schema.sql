-- Groove33 initial schema
CREATE TABLE users (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email           varchar(100) NOT NULL,
    password_hash   varchar(255),
    role            varchar(20) NOT NULL DEFAULT 'CLIENTE',
    active          boolean NOT NULL DEFAULT true,
    email_verified  boolean NOT NULL DEFAULT false,
    profile_completed boolean NOT NULL DEFAULT false,
    token_version   integer NOT NULL DEFAULT 0,
    created_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now(),
    deleted_at      timestamptz,
    CONSTRAINT ck_users_role CHECK (role IN ('CLIENTE', 'VENDEDOR', 'ADMIN'))
);
CREATE UNIQUE INDEX uk_users_email_lower ON users (lower(email));

CREATE TABLE user_profiles (
    user_id             bigint PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    run                 varchar(9) UNIQUE,
    first_name          varchar(50),
    last_name           varchar(100),
    phone               varchar(30),
    birth_date          date,
    avatar_url          varchar(500),
    newsletter_opt_in   boolean NOT NULL DEFAULT true,
    price_alerts_opt_in boolean NOT NULL DEFAULT false,
    created_at          timestamptz NOT NULL DEFAULT now(),
    updated_at          timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE oauth_identities (
    id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id            bigint NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    provider           varchar(20) NOT NULL,
    provider_user_id   varchar(255) NOT NULL,
    email_at_provider  varchar(100),
    linked_at          timestamptz NOT NULL DEFAULT now(),
    created_at         timestamptz NOT NULL DEFAULT now(),
    updated_at         timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uk_oauth_provider_subject UNIQUE (provider, provider_user_id),
    CONSTRAINT uk_oauth_user_provider UNIQUE (user_id, provider)
);

CREATE TABLE refresh_tokens (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id         bigint NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    jti             uuid NOT NULL UNIQUE,
    token_hash      varchar(64) NOT NULL UNIQUE,
    expires_at      timestamptz NOT NULL,
    revoked_at      timestamptz,
    replaced_by_id  bigint,
    user_agent      varchar(500),
    ip              varchar(80),
    created_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_expires ON refresh_tokens(expires_at);

CREATE TABLE regions (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        varchar(100) NOT NULL UNIQUE,
    code        varchar(10),
    position    integer NOT NULL DEFAULT 0,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE comunas (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    region_id   bigint NOT NULL REFERENCES regions(id),
    name        varchar(100) NOT NULL,
    position    integer NOT NULL DEFAULT 0,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uk_comuna_region_name UNIQUE (region_id, name)
);

CREATE TABLE addresses (
    id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id      bigint NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    label        varchar(50),
    recipient    varchar(100),
    phone        varchar(30),
    street       varchar(300) NOT NULL,
    region_id    bigint NOT NULL REFERENCES regions(id),
    comuna_id    bigint NOT NULL REFERENCES comunas(id),
    is_default   boolean NOT NULL DEFAULT false,
    created_at   timestamptz NOT NULL DEFAULT now(),
    updated_at   timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_addresses_user ON addresses(user_id);
CREATE UNIQUE INDEX uk_addresses_default ON addresses(user_id) WHERE is_default;

CREATE TABLE wallets (
    user_id    bigint PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    balance    numeric(12,2) NOT NULL DEFAULT 0,
    version    bigint NOT NULL DEFAULT 0,
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_wallet_balance CHECK (balance >= 0)
);

CREATE TABLE categories (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    slug        varchar(120) NOT NULL UNIQUE,
    name        varchar(100) NOT NULL UNIQUE,
    color       varchar(7) NOT NULL DEFAULT '#D9D2C0',
    position    integer NOT NULL DEFAULT 0,
    active      boolean NOT NULL DEFAULT true,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE products (
    id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sku               varchar(64) NOT NULL UNIQUE,
    slug              varchar(160) NOT NULL UNIQUE,
    title             varchar(100) NOT NULL,
    artist            varchar(100) NOT NULL,
    description       varchar(500),
    price             numeric(12,2) NOT NULL,
    discount_percent  integer NOT NULL DEFAULT 0,
    stock             integer NOT NULL DEFAULT 0,
    critical_stock    integer NOT NULL DEFAULT 0,
    category_id       bigint NOT NULL REFERENCES categories(id),
    condition         varchar(5) NOT NULL,
    format            varchar(20) NOT NULL,
    weight            varchar(20),
    rpm               varchar(20),
    release_year      integer,
    label             varchar(100),
    country           varchar(100),
    cover_color       varchar(7) NOT NULL DEFAULT '#111111',
    cover_text_color  varchar(7) NOT NULL DEFAULT '#EFEAE0',
    image_url         varchar(500),
    used              boolean NOT NULL DEFAULT false,
    featured          boolean NOT NULL DEFAULT false,
    active            boolean NOT NULL DEFAULT true,
    seller_id         bigint REFERENCES users(id),
    version           bigint NOT NULL DEFAULT 0,
    created_at        timestamptz NOT NULL DEFAULT now(),
    updated_at        timestamptz NOT NULL DEFAULT now(),
    deleted_at        timestamptz,
    CONSTRAINT ck_product_price CHECK (price >= 0),
    CONSTRAINT ck_product_stock CHECK (stock >= 0),
    CONSTRAINT ck_product_critical_stock CHECK (critical_stock >= 0),
    CONSTRAINT ck_product_discount CHECK (discount_percent BETWEEN 0 AND 100),
    CONSTRAINT ck_product_condition CHECK (condition IN ('M', 'NM', 'VG+', 'VG')),
    CONSTRAINT ck_product_format CHECK (format IN ('LP 12"', '7"', 'Doble LP', 'Box Set')),
    CONSTRAINT ck_product_rpm CHECK (rpm IS NULL OR rpm IN ('33⅓ RPM', '45 RPM'))
);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_seller ON products(seller_id);
CREATE INDEX idx_products_active ON products(active);
CREATE INDEX idx_products_featured ON products(featured);
CREATE INDEX idx_products_discount ON products(discount_percent);

CREATE TABLE product_tracks (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id  bigint NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    side        varchar(1) NOT NULL,
    position    integer NOT NULL,
    title       varchar(200) NOT NULL,
    duration    varchar(10),
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uk_product_track UNIQUE (product_id, side, position)
);

CREATE TABLE cart_items (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     bigint NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    product_id  bigint NOT NULL REFERENCES products(id),
    quantity    integer NOT NULL,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uk_cart_user_product UNIQUE (user_id, product_id),
    CONSTRAINT ck_cart_quantity CHECK (quantity > 0)
);
CREATE INDEX idx_cart_items_user ON cart_items(user_id);

CREATE TABLE wishlist_items (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     bigint NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    product_id  bigint NOT NULL REFERENCES products(id),
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uk_wishlist_user_product UNIQUE (user_id, product_id)
);
CREATE INDEX idx_wishlist_user ON wishlist_items(user_id);

CREATE TABLE orders (
    id                  bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_number        varchar(32) NOT NULL UNIQUE,
    user_id             bigint NOT NULL REFERENCES users(id),
    status              varchar(30) NOT NULL DEFAULT 'PENDING_PAYMENT',
    payment_status      varchar(20) NOT NULL DEFAULT 'PENDING',
    subtotal            numeric(12,2) NOT NULL,
    shipping_cost       numeric(12,2) NOT NULL,
    wallet_amount       numeric(12,2) NOT NULL DEFAULT 0,
    gateway_amount      numeric(12,2) NOT NULL DEFAULT 0,
    total               numeric(12,2) NOT NULL,
    shipping_recipient  varchar(100) NOT NULL,
    shipping_phone      varchar(30),
    shipping_address    varchar(300) NOT NULL,
    shipping_city       varchar(100) NOT NULL,
    shipping_region_id  bigint REFERENCES regions(id),
    shipping_comuna_id  bigint REFERENCES comunas(id),
    notes               varchar(500),
    version             bigint NOT NULL DEFAULT 0,
    created_at          timestamptz NOT NULL DEFAULT now(),
    updated_at          timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_order_status CHECK (status IN ('PENDING_PAYMENT','PAID','PREPARING','SHIPPED','DELIVERED','PAYMENT_FAILED','CANCELLED','REFUNDED')),
    CONSTRAINT ck_order_payment_status CHECK (payment_status IN ('PENDING','SUCCEEDED','FAILED','CANCELLED','REFUNDED')),
    CONSTRAINT ck_order_amounts CHECK (subtotal >= 0 AND shipping_cost >= 0 AND wallet_amount >= 0 AND gateway_amount >= 0 AND total >= 0)
);
CREATE INDEX idx_orders_user_created ON orders(user_id, created_at DESC);
CREATE INDEX idx_orders_status ON orders(status);

CREATE TABLE order_items (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id    bigint NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id  bigint NOT NULL REFERENCES products(id),
    sku         varchar(64) NOT NULL,
    title       varchar(100) NOT NULL,
    artist      varchar(100) NOT NULL,
    condition   varchar(5) NOT NULL,
    unit_price  numeric(12,2) NOT NULL,
    quantity    integer NOT NULL,
    subtotal    numeric(12,2) NOT NULL,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uk_order_item_product UNIQUE (order_id, product_id),
    CONSTRAINT ck_order_item_quantity CHECK (quantity > 0)
);
CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_items_product ON order_items(product_id);

CREATE TABLE payments (
    id                          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id                    bigint NOT NULL REFERENCES orders(id),
    provider                    varchar(30) NOT NULL,
    provider_session_id         varchar(120),
    provider_payment_intent_id  varchar(120),
    status                      varchar(20) NOT NULL DEFAULT 'PENDING',
    amount                      numeric(12,2) NOT NULL,
    currency                    varchar(3) NOT NULL DEFAULT 'CLP',
    redirect_url                varchar(500),
    raw_response                text,
    paid_at                     timestamptz,
    failure_reason              varchar(300),
    created_at                  timestamptz NOT NULL DEFAULT now(),
    updated_at                  timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_payment_status CHECK (status IN ('PENDING','SUCCEEDED','FAILED','CANCELLED','REFUNDED'))
);
CREATE INDEX idx_payments_order ON payments(order_id);
CREATE INDEX idx_payments_session ON payments(provider_session_id);

CREATE TABLE payment_events (
    id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    provider           varchar(30) NOT NULL DEFAULT 'FINTOC',
    provider_event_id  varchar(120) NOT NULL UNIQUE,
    type               varchar(80) NOT NULL,
    payload            text,
    processed_at       timestamptz,
    created_at         timestamptz NOT NULL DEFAULT now(),
    updated_at         timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE reservations (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     bigint NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    product_id  bigint NOT NULL REFERENCES products(id),
    quantity    integer NOT NULL,
    status      varchar(20) NOT NULL DEFAULT 'PENDING',
    expires_at  timestamptz NOT NULL,
    order_id    bigint REFERENCES orders(id),
    version     bigint NOT NULL DEFAULT 0,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_reservation_status CHECK (status IN ('PENDING','CONFIRMED','EXPIRED','CANCELLED')),
    CONSTRAINT ck_reservation_quantity CHECK (quantity > 0)
);
CREATE INDEX idx_reservations_user ON reservations(user_id);
CREATE INDEX idx_reservations_expires ON reservations(expires_at);

CREATE TABLE wallet_transactions (
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    wallet_id     bigint NOT NULL REFERENCES wallets(user_id) ON DELETE CASCADE,
    type          varchar(20) NOT NULL,
    amount        numeric(12,2) NOT NULL,
    balance_after numeric(12,2) NOT NULL,
    order_id      bigint REFERENCES orders(id),
    payment_id    bigint REFERENCES payments(id),
    description   varchar(300),
    created_by_id bigint REFERENCES users(id),
    created_at    timestamptz NOT NULL DEFAULT now(),
    updated_at    timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_wallet_transaction_type CHECK (type IN ('TOPUP','PURCHASE','REFUND','ADJUSTMENT'))
);
CREATE INDEX idx_wallet_transactions_wallet ON wallet_transactions(wallet_id, created_at DESC);

CREATE TABLE blog_posts (
    id                  bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    slug                varchar(180) NOT NULL UNIQUE,
    title               varchar(200) NOT NULL,
    excerpt             varchar(500) NOT NULL,
    category            varchar(30) NOT NULL,
    status              varchar(20) NOT NULL DEFAULT 'DRAFT',
    author_name         varchar(120) NOT NULL,
    published_at        timestamptz,
    read_time           integer NOT NULL DEFAULT 5,
    cover_color         varchar(7) NOT NULL DEFAULT '#111111',
    cover_text_color    varchar(7) NOT NULL DEFAULT '#EFEAE0',
    quote               varchar(500),
    related_product_id  bigint REFERENCES products(id) ON DELETE SET NULL,
    created_by_id       bigint REFERENCES users(id),
    deleted_at          timestamptz,
    created_at          timestamptz NOT NULL DEFAULT now(),
    updated_at          timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_blog_status CHECK (status IN ('DRAFT','PUBLISHED','ARCHIVED')),
    CONSTRAINT ck_blog_category CHECK (category IN ('Entrevistas','Reseñas','Guías','Cultura'))
);
CREATE INDEX idx_blog_status_published ON blog_posts(status, published_at DESC);
CREATE INDEX idx_blog_category ON blog_posts(category);

CREATE TABLE blog_paragraphs (
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    blog_post_id  bigint NOT NULL REFERENCES blog_posts(id) ON DELETE CASCADE,
    position      integer NOT NULL,
    body          text NOT NULL,
    created_at    timestamptz NOT NULL DEFAULT now(),
    updated_at    timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uk_blog_paragraph_position UNIQUE (blog_post_id, position)
);

CREATE TABLE contact_messages (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        varchar(100) NOT NULL,
    email       varchar(100) NOT NULL,
    subject     varchar(120) NOT NULL,
    message     varchar(500) NOT NULL,
    status      varchar(20) NOT NULL DEFAULT 'NEW',
    handled_at  timestamptz,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_contact_status CHECK (status IN ('NEW','READ','ARCHIVED'))
);

CREATE TABLE newsletter_subscribers (
    id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email            varchar(100) NOT NULL,
    user_id          bigint REFERENCES users(id) ON DELETE SET NULL,
    active           boolean NOT NULL DEFAULT true,
    unsubscribed_at  timestamptz,
    created_at       timestamptz NOT NULL DEFAULT now(),
    updated_at       timestamptz NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX uk_newsletter_email_lower ON newsletter_subscribers(lower(email));
