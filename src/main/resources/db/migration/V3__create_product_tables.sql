-- Categories, Products, Suppliers

CREATE TABLE categories (
    id                   BIGINT PRIMARY KEY AUTO_INCREMENT,
    name                 VARCHAR(150) NOT NULL,
    description          VARCHAR(500),
    parent_category_id   BIGINT,
    active               BOOLEAN NOT NULL DEFAULT TRUE,
    created_by           BIGINT,
    updated_by           BIGINT,
    created_at           DATETIME(6) NOT NULL,
    updated_at           DATETIME(6) NOT NULL,
    CONSTRAINT fk_cat_parent FOREIGN KEY (parent_category_id) REFERENCES categories(id) ON DELETE SET NULL
);

CREATE TABLE products (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    sku             VARCHAR(100) NOT NULL UNIQUE,
    barcode         VARCHAR(100) UNIQUE,
    name            VARCHAR(255) NOT NULL,
    description     TEXT,
    category_id     BIGINT,
    purchase_price  DECIMAL(15,2) NOT NULL,
    selling_price   DECIMAL(15,2) NOT NULL,
    unit            VARCHAR(50),
    minimum_stock   DECIMAL(12,3) NOT NULL DEFAULT 0,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    version         BIGINT DEFAULT 0,
    created_by      BIGINT,
    updated_by      BIGINT,
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6) NOT NULL,
    INDEX idx_products_sku (sku),
    INDEX idx_products_barcode (barcode),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

CREATE TABLE product_price_history (
    id                        BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id                BIGINT NOT NULL,
    previous_purchase_price   DECIMAL(15,2),
    new_purchase_price        DECIMAL(15,2),
    previous_selling_price    DECIMAL(15,2),
    new_selling_price         DECIMAL(15,2),
    changed_by                BIGINT,
    changed_at                DATETIME(6) NOT NULL,
    reason                    VARCHAR(500),
    CONSTRAINT fk_pph_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE suppliers (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    name             VARCHAR(255) NOT NULL,
    contact_person   VARCHAR(150),
    phone            VARCHAR(50),
    email            VARCHAR(255),
    address          VARCHAR(500),
    notes            TEXT,
    active           BOOLEAN NOT NULL DEFAULT TRUE,
    created_by       BIGINT,
    updated_by       BIGINT,
    created_at       DATETIME(6) NOT NULL,
    updated_at       DATETIME(6) NOT NULL
);

CREATE TABLE purchase_orders (
    id                       BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_number             VARCHAR(50) NOT NULL UNIQUE,
    supplier_id              BIGINT NOT NULL,
    order_date               DATE NOT NULL,
    expected_delivery_date   DATE,
    status                   VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    total_amount             DECIMAL(15,2),
    notes                    TEXT,
    created_by               BIGINT,
    created_at               DATETIME(6) NOT NULL,
    updated_at               DATETIME(6) NOT NULL,
    CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
);

CREATE TABLE purchase_order_items (
    id                   BIGINT PRIMARY KEY AUTO_INCREMENT,
    purchase_order_id    BIGINT NOT NULL,
    product_id           BIGINT NOT NULL,
    ordered_quantity     DECIMAL(12,3) NOT NULL,
    received_quantity    DECIMAL(12,3) NOT NULL DEFAULT 0,
    unit_purchase_price  DECIMAL(15,2) NOT NULL,
    total_amount         DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_poi_order   FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_poi_product FOREIGN KEY (product_id)        REFERENCES products(id)
);
