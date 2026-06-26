CREATE TABLE restaurant (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    address      VARCHAR(500) NOT NULL,
    cuisine      VARCHAR(100) NOT NULL,
    contact_phone VARCHAR(50) NOT NULL,
    online       BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE category (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    restaurant_id BIGINT       NOT NULL REFERENCES restaurant (id),
    display_order INT          NOT NULL DEFAULT 0
);

CREATE TABLE menu_item (
    id          BIGSERIAL PRIMARY KEY,
    category_id BIGINT        NOT NULL REFERENCES category (id),
    name        VARCHAR(255)  NOT NULL,
    description VARCHAR(1000),
    price       NUMERIC(10,2) NOT NULL,
    vegetarian  BOOLEAN       NOT NULL DEFAULT FALSE,
    available   BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE orders (
    id            BIGSERIAL PRIMARY KEY,
    restaurant_id BIGINT        NOT NULL REFERENCES restaurant (id),
    customer_name VARCHAR(255)  NOT NULL,
    status        VARCHAR(20)   NOT NULL
        CONSTRAINT orders_status_check
            CHECK (status IN ('PLACED','ACCEPTED','PREPARING','READY','OUT_FOR_DELIVERY','DELIVERED','REJECTED')),
    total         NUMERIC(10,2) NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE order_item (
    id             BIGSERIAL PRIMARY KEY,
    order_id       BIGINT        NOT NULL REFERENCES orders (id),
    menu_item_name VARCHAR(255)  NOT NULL,
    unit_price     NUMERIC(10,2) NOT NULL,
    quantity       INT           NOT NULL
);
