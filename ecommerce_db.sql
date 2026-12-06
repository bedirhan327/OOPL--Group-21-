-- =====================================================================
--  CMPE343 First Project - Terminal E-Commerce Application
--  MySQL veritabanı şeması + örnek (test) verisi  -- İLK VERSİYON (v0.1)
--
--  Çalıştırma:   mysql -u myuser -p < ecommerce_db.sql
--  Gereken:      MySQL 8.0.16+ (CHECK kısıtları için). MariaDB 10.4+ ile de test edildi.
--
--  [TAHMİN] ile işaretli yerler PDF'te grubun kararına bırakılmış konulardır.
--  Grup olarak konuşup gerekirse değiştirin.
--
--  Not: Buradaki tüm kullanıcılar, e-postalar ve telefonlar SAHTEDİR (example.com).
--  Repoda gerçek veri olmamalı (mentor kuralı).
-- =====================================================================

-- Dosya UTF-8; istemci bağlantısını da UTF-8 yap ki Türkçe karakterler bozulmasın.
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS cmpe343_ecommerce;
-- utf8mb4 + Türkçe sıralama: "Çekyat", "Şule", "Göktuğ" gibi isimler doğru saklanır ve sıralanır.
CREATE DATABASE cmpe343_ecommerce
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_turkish_ci;
USE cmpe343_ecommerce;

-- ---------------------------------------------------------------------
-- 1) USERS : Tüm kullanıcılar (Customer / Seller / Admin)
--    PDF'in istediği alanlar: user_id, username, password_hash, name,
--    surname, role, seller_status, created_at.
--    [TAHMİN] Ayrı bir "roles" tablosu yerine ENUM kullandık; sadece 3 sabit
--    rol olduğu için daha basit ve PDF de role'ü users içinde bir alan olarak sayıyor.
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id          INT AUTO_INCREMENT PRIMARY KEY,
    username         VARCHAR(50)  NOT NULL UNIQUE,
    password_hash    VARCHAR(100) NOT NULL,              -- BCrypt hash (60 karakter). Asla düz şifre yok!
    name             VARCHAR(50)  NOT NULL,
    surname          VARCHAR(50)  NOT NULL,
    email            VARCHAR(100) NOT NULL UNIQUE,
    phone            VARCHAR(20)  NULL,
    address          VARCHAR(255) NULL,
    role             ENUM('CUSTOMER','SELLER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    -- NONE: hiç başvurmadı, PENDING: başvurdu bekliyor, APPROVED/REJECTED: admin karar verdi
    seller_status    ENUM('NONE','PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'NONE',
    -- Her tamamlanan alışveriş 1 çark hakkı verir; çark çevrilince 1 azalır. [TAHMİN: çark mekanizması]
    coupon_spins     INT NOT NULL DEFAULT 0,
    created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_users_spins CHECK (coupon_spins >= 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2) CATEGORIES : PDF'teki 3 sabit kategori
-- ---------------------------------------------------------------------
CREATE TABLE categories (
    category_id  INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3) PRODUCTS
--    Not: "condition" MySQL'de ayrılmış (reserved) kelime, bu yüzden "item_condition".
--    Fiyat KDV HARİÇ tutulur, KDV oranı ayrı alanda (vat_rate = 20.00 -> %20).
--    Ürün silme: Satılmış bir ürün order_items'ta referans edildiği için fiziksel
--    silinemez; satıcı "sildiğinde" is_active = FALSE yapılır (soft delete). [TAHMİN]
-- ---------------------------------------------------------------------
CREATE TABLE products (
    product_id      INT AUTO_INCREMENT PRIMARY KEY,
    seller_id       INT NOT NULL,
    category_id     INT NOT NULL,
    name            VARCHAR(100)  NOT NULL,
    description     VARCHAR(500)  NULL,
    price           DECIMAL(10,2) NOT NULL,              -- KDV hariç birim fiyat (TL)
    vat_rate        DECIMAL(5,2)  NOT NULL DEFAULT 20.00,-- yüzde olarak
    item_condition  ENUM('NEW','SECOND_HAND') NOT NULL DEFAULT 'NEW',
    stock_quantity  INT NOT NULL DEFAULT 0,
    avg_rating      DECIMAL(3,2)  NOT NULL DEFAULT 0.00, -- 1-5 arası ortalama, oy yoksa 0
    rating_count    INT NOT NULL DEFAULT 0,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_seller   FOREIGN KEY (seller_id)   REFERENCES users(user_id),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(category_id),
    CONSTRAINT chk_products_price   CHECK (price >= 0),
    CONSTRAINT chk_products_vat     CHECK (vat_rate >= 0 AND vat_rate <= 100),
    CONSTRAINT chk_products_stock   CHECK (stock_quantity >= 0),
    CONSTRAINT chk_products_rating  CHECK (avg_rating >= 0 AND avg_rating <= 5)
) ENGINE=InnoDB;

CREATE INDEX idx_products_name ON products(name);   -- isimle arama için

-- ---------------------------------------------------------------------
-- 4) CART_ITEMS : Sepet. Her kullanıcının tek bir sepeti var, bu yüzden
--    ayrı "carts" tablosu yerine (user_id, product_id) birleşik anahtar.
-- ---------------------------------------------------------------------
CREATE TABLE cart_items (
    user_id     INT NOT NULL,
    product_id  INT NOT NULL,
    quantity    INT NOT NULL,
    added_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, product_id),
    CONSTRAINT fk_cart_user    FOREIGN KEY (user_id)    REFERENCES users(user_id)    ON DELETE CASCADE,
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    CONSTRAINT chk_cart_qty    CHECK (quantity > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 5) COUPONS : Çarktan kazanılan kuponlar (yüzde veya sabit tutar indirim)
--    Kupon sahibine özeldir ve tek kullanımlıktır. [TAHMİN: kullanım kuralları]
-- ---------------------------------------------------------------------
CREATE TABLE coupons (
    coupon_id             INT AUTO_INCREMENT PRIMARY KEY,
    user_id               INT NOT NULL,                     -- kuponun sahibi
    code                  VARCHAR(20) NOT NULL UNIQUE,
    discount_type         ENUM('PERCENTAGE','FIXED') NOT NULL,
    discount_value        DECIMAL(10,2) NOT NULL,           -- PERCENTAGE ise 10 = %10, FIXED ise 100 = 100 TL
    min_cart_total        DECIMAL(10,2) NOT NULL DEFAULT 0, -- kuponun geçerli olduğu minimum sepet tutarı
    is_used               BOOLEAN NOT NULL DEFAULT FALSE,
    earned_from_order_id  INT NULL,                         -- hangi siparişin hakkıyla kazanıldı (FK aşağıda ALTER ile)
    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at            DATETIME NULL,
    CONSTRAINT fk_coupons_user  FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT chk_coupon_value CHECK (discount_value > 0),
    CONSTRAINT chk_coupon_pct   CHECK (discount_type = 'FIXED' OR discount_value <= 100)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 6) ORDERS : Tamamlanan alışverişler. Ödeme sadece Kapıda Ödeme (COD).
--    Kurye yok -> tamamlanan sipariş direkt DELIVERED kabul edilir.
--    Tutarlar sipariş anında kaydedilir (ürün fiyatı sonradan değişse bile geçmiş bozulmaz).
--    total_amount = subtotal + vat_total - discount_amount + shipping_fee
-- ---------------------------------------------------------------------
CREATE TABLE orders (
    order_id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT NOT NULL,                       -- alıcı
    subtotal         DECIMAL(10,2) NOT NULL,             -- KDV hariç ara toplam
    vat_total        DECIMAL(10,2) NOT NULL,
    discount_amount  DECIMAL(10,2) NOT NULL DEFAULT 0,
    shipping_fee     DECIMAL(10,2) NOT NULL DEFAULT 0,
    total_amount     DECIMAL(10,2) NOT NULL,
    coupon_id        INT NULL,
    payment_method   ENUM('COD') NOT NULL DEFAULT 'COD',
    status           ENUM('DELIVERED') NOT NULL DEFAULT 'DELIVERED',
    created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_user   FOREIGN KEY (user_id)   REFERENCES users(user_id),
    CONSTRAINT fk_orders_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(coupon_id),
    CONSTRAINT chk_orders_total CHECK (total_amount >= 0)
) ENGINE=InnoDB;

-- coupons <-> orders birbirine referans verdiği için bu FK tablo oluşturulduktan sonra ekleniyor.
ALTER TABLE coupons
    ADD CONSTRAINT fk_coupons_order FOREIGN KEY (earned_from_order_id) REFERENCES orders(order_id);

-- ---------------------------------------------------------------------
-- 7) ORDER_ITEMS : Siparişteki ürünler.
--    seller_id ve product_name kopyalanır -> satıcının "satış geçmişi" kolay sorgulanır.
-- ---------------------------------------------------------------------
CREATE TABLE order_items (
    order_item_id  INT AUTO_INCREMENT PRIMARY KEY,
    order_id       INT NOT NULL,
    product_id     INT NOT NULL,
    seller_id      INT NOT NULL,
    product_name   VARCHAR(100)  NOT NULL,
    unit_price     DECIMAL(10,2) NOT NULL,   -- KDV hariç, sipariş anındaki fiyat
    vat_rate       DECIMAL(5,2)  NOT NULL,
    quantity       INT NOT NULL,
    line_total     DECIMAL(10,2) NOT NULL,   -- KDV dahil satır toplamı = unit_price * quantity * (1 + vat_rate/100)
    CONSTRAINT fk_oi_order   FOREIGN KEY (order_id)   REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_oi_product FOREIGN KEY (product_id) REFERENCES products(product_id),
    CONSTRAINT fk_oi_seller  FOREIGN KEY (seller_id)  REFERENCES users(user_id),
    CONSTRAINT chk_oi_qty    CHECK (quantity > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 8) RATINGS : 1-5 yıldız. Bir kullanıcı bir ürünü bir kez puanlar.
--    "Sadece satın alan puanlayabilir" kuralı Java tarafında şu sorguyla kontrol edilir:
--    SELECT COUNT(*) FROM order_items oi JOIN orders o ON o.order_id = oi.order_id
--     WHERE o.user_id = ? AND oi.product_id = ?;
-- ---------------------------------------------------------------------
CREATE TABLE ratings (
    rating_id   INT AUTO_INCREMENT PRIMARY KEY,
    product_id  INT NOT NULL,
    user_id     INT NOT NULL,
    score       TINYINT NOT NULL,
    comment     VARCHAR(500) NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ratings_product FOREIGN KEY (product_id) REFERENCES products(product_id),
    CONSTRAINT fk_ratings_user    FOREIGN KEY (user_id)    REFERENCES users(user_id),
    CONSTRAINT uq_ratings_once    UNIQUE (product_id, user_id),
    CONSTRAINT chk_ratings_score  CHECK (score BETWEEN 1 AND 5)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 9) SELLER_APPLICATIONS : Satıcı olma başvuruları (Admin onaylar/reddeder)
-- ---------------------------------------------------------------------
CREATE TABLE seller_applications (
    application_id  INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    store_name      VARCHAR(100) NOT NULL,
    reason          VARCHAR(500) NULL,
    status          ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
    applied_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_by     INT NULL,                -- kararı veren admin
    reviewed_at     DATETIME NULL,
    CONSTRAINT fk_sa_user  FOREIGN KEY (user_id)     REFERENCES users(user_id),
    CONSTRAINT fk_sa_admin FOREIGN KEY (reviewed_by) REFERENCES users(user_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 10) ACTION_LOG (Undo log) : Geri alınabilir işlemlerin kaydı.
--     - Kullanıcı hesap ayarı değiştirince: ACCOUNT_UPDATE (field_name, old_value, new_value)
--     - Admin başvuru onay/red: SELLER_APPROVE / SELLER_REJECT
--     Undo = old_value'yu geri yazmak + is_undone = TRUE. [TAHMİN: undo tasarımı]
--     Şifre değişikliğinde old_value/new_value'ya HASH yazılır, düz şifre asla yazılmaz.
-- ---------------------------------------------------------------------
CREATE TABLE action_log (
    action_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT NOT NULL,              -- işlemi yapan kişi (yalnızca kendi işlemini geri alabilir)
    action_type   ENUM('ACCOUNT_UPDATE','SELLER_APPROVE','SELLER_REJECT') NOT NULL,
    target_table  VARCHAR(50)  NOT NULL,     -- örn. 'users', 'seller_applications'
    target_id     INT NOT NULL,              -- etkilenen satırın id'si
    field_name    VARCHAR(50)  NULL,         -- örn. 'email'
    old_value     VARCHAR(255) NULL,
    new_value     VARCHAR(255) NULL,
    is_undone     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    undone_at     DATETIME NULL,
    CONSTRAINT fk_log_user FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 11) APP_SETTINGS : Kargo ücreti, ücretsiz kargo limiti gibi ayarlar.
--     Kodda sabit yazmak yerine buradan okunur. [TAHMİN: değerler]
-- ---------------------------------------------------------------------
CREATE TABLE app_settings (
    setting_key    VARCHAR(50) PRIMARY KEY,
    setting_value  VARCHAR(100) NOT NULL,
    description    VARCHAR(255) NULL
) ENGINE=InnoDB;


-- =====================================================================
--                          ÖRNEK VERİLER
-- =====================================================================

INSERT INTO app_settings (setting_key, setting_value, description) VALUES
('SHIPPING_FEE',            '49.90', 'Standart kargo ücreti (TL)'),
('FREE_SHIPPING_THRESHOLD', '750.00','Bu tutar ve üzeri (KDV dahil, indirim sonrası) sepette kargo bedava'),
('RATING_MIN',              '1',     'En düşük puan'),
('RATING_MAX',              '5',     'En yüksek puan');

INSERT INTO categories (category_id, name) VALUES
(1, 'Home and Furniture'),
(2, 'Stationery and Office'),
(3, 'Electronics');

-- ---------------------------------------------------------------------
-- Kullanıcılar. Şifreler BCrypt ($2a$, cost 10) ile hashlendi.
-- Giriş bilgileri (PDF'in istediği ilk 3 + test için 2 ekstra):
--   cust  / cust   -> Customer
--   sell  / sell   -> Seller (onaylı)
--   admin / admin  -> Admin
--   sell2 / sell2  -> İkinci satıcı ("sadece kendi ürününü düzenleyebilir" demosu için)
--   aday  / aday   -> Satıcılık başvurusu bekleyen müşteri (admin onay demosu için)
-- ---------------------------------------------------------------------
INSERT INTO users (user_id, username, password_hash, name, surname, email, phone, address, role, seller_status, coupon_spins) VALUES
(1, 'cust',  '$2a$10$HYL2DYvH4bg72dUeqen7LefhyACwLCoWz8jEDdLKFYRDz/ajuIRre', 'Ayşe',   'Yılmaz', 'ayse.yilmaz@example.com',  '05550000001', 'Kadir Has Cad. No:1, Fatih/İstanbul', 'CUSTOMER', 'NONE',     1),
(2, 'sell',  '$2a$10$Zcgvl6Jdb/EO9n6lbj/6Oeab5tQbJ4PYWRnajy5Uw7mhzn9W0g/OO', 'Mehmet', 'Çelik',  'mehmet.celik@example.com', '05550000002', 'Atatürk Bulvarı No:5, Çankaya/Ankara', 'SELLER',   'APPROVED', 1),
(3, 'admin', '$2a$10$GERIrgQo59fuXaCTLBxxgeIAUDsr4CIBB65eYXOaJRL5cZysFFvGe', 'Şule',   'Doğan',  'sule.dogan@example.com',   '05550000003', NULL,                                   'ADMIN',    'NONE',     0),
(4, 'sell2', '$2a$10$uZ2VXHRR1SI2Au0ROmgy/uFPAkHRJMPAMLGBkmd7d8f3pjS737eXe', 'Göktuğ', 'Ateş',   'goktug.ates@example.com',  '05550000004', 'Kordon Boyu No:9, Konak/İzmir',        'SELLER',   'APPROVED', 0),
(5, 'aday',  '$2a$10$72r7qEf7C36872tUFy0Auuauw5sumRPhcy47XQtFIoMKzVSWkOmm6', 'İrem',   'Öztürk', 'irem.ozturk@example.com',  '05550000005', 'Cumhuriyet Mah. No:3, Nilüfer/Bursa',  'CUSTOMER', 'PENDING',  0);

INSERT INTO seller_applications (application_id, user_id, store_name, reason, status, reviewed_by, reviewed_at) VALUES
(1, 2, 'Çelik Ticaret',  'Ev ve elektronik ürünleri satmak istiyorum.', 'APPROVED', 3, '2026-11-20 10:00:00'),
(2, 4, 'Ateş Store',     'İkinci el ve kırtasiye ürünleri satacağım.',  'APPROVED', 3, '2026-11-21 14:30:00'),
(3, 5, 'İrem Kırtasiye', 'Kırtasiye dükkanım var, online satmak istiyorum.', 'PENDING', NULL, NULL);

-- ---------------------------------------------------------------------
-- Ürünler: her kategoride 16 ürün (toplam 48, PDF en az 15'er istiyor).
-- Fiyatlar KDV hariç, TL. Fiyat ve KDV oranları gerçekçi tahmindir. [TAHMİN]
-- seller_id 2 = sell, 4 = sell2
-- ---------------------------------------------------------------------
INSERT INTO products (product_id, seller_id, category_id, name, description, price, vat_rate, item_condition, stock_quantity) VALUES
-- Home and Furniture (category_id = 1)
(1,  2, 1, 'Ahşap Yemek Masası (6 Kişilik)', 'Masif meşe, 180x90 cm',               8499.00, 20.00, 'NEW',         12),
(2,  2, 1, 'Çekyat Kanepe Gri',              'Yataklı, 3 kişilik',                 12999.00, 20.00, 'NEW',          5),
(3,  2, 1, 'Kitaplık 5 Raflı Beyaz',         '80x180 cm, MDF',                      1899.90, 20.00, 'NEW',         20),
(4,  2, 1, 'Ortopedik Yastık',               'Visco, boyun destekli',                449.90, 20.00, 'NEW',         60),
(5,  2, 1, 'Pamuk Nevresim Takımı Çift Kişilik', '%100 pamuk ranforce',              899.00, 20.00, 'NEW',         40),
(6,  2, 1, 'Seramik Yemek Takımı 24 Parça',  '6 kişilik, bulaşık makinesine uygun', 1749.00, 20.00, 'NEW',         25),
(7,  2, 1, 'Döküm Tencere Seti 3''lü',       'Emaye kaplı döküm',                   2299.00, 20.00, 'NEW',         18),
(8,  2, 1, 'Halı 160x230 Lacivert',          'Makine halısı, yıkanabilir',          3199.00, 20.00, 'NEW',         10),
(9,  2, 1, 'Abajur Pirinç Ayaklı',           'E27 duy, kumaş başlık',               1299.00, 20.00, 'NEW',         15),
(10, 2, 1, 'Banyo Paspas Seti',              '2 parça, kaymaz taban',                349.90, 20.00, 'NEW',         50),
(11, 2, 1, 'Duvar Saati Metal',              '40 cm, sessiz mekanizma',              599.00, 20.00, 'NEW',         30),
(12, 2, 1, 'Gardırop 3 Kapaklı',             'Aynalı, 120 cm',                      9799.00, 20.00, 'NEW',          4),
(13, 4, 1, 'Berjer Koltuk',                  'İkinci el, temiz kullanılmış',         2500.00, 20.00, 'SECOND_HAND',  1),
(14, 4, 1, 'Ahşap Orta Sehpa',               'İkinci el, ufak çizikler var',          750.00, 20.00, 'SECOND_HAND',  2),
(15, 4, 1, 'Tül Perde 300x260',              'Beyaz, hazır dikili',                   699.00, 20.00, 'NEW',         35),
(16, 4, 1, 'Seramik Saksı Seti 3''lü',       'Tabaklı, mat beyaz',                    279.90, 20.00, 'NEW',         45),
-- Stationery and Office (category_id = 2)
(17, 2, 2, 'Spiralli Defter A4 100 Yaprak',  'Kareli',                                 89.90, 20.00, 'NEW',        198),
(18, 2, 2, 'Tükenmez Kalem 10''lu Mavi',     '1.0 mm uç',                             129.90, 20.00, 'NEW',        150),
(19, 2, 2, 'Kurşun Kalem HB 12''li',         'Silgili',                                74.90, 20.00, 'NEW',        180),
(20, 2, 2, 'Fosforlu Kalem 6 Renk',          'Kesik uç',                              149.00, 20.00, 'NEW',         90),
(21, 2, 2, 'Fotokopi Kâğıdı A4 500''lü',     '80 g/m²',                               219.90, 20.00, 'NEW',        120),
(22, 2, 2, 'Zımba Makinesi',                 '24/6 zımba teli uyumlu',                189.00, 20.00, 'NEW',         40),
(23, 2, 2, 'Delgeç Metal',                   '30 sayfa kapasiteli',                   159.00, 20.00, 'NEW',         35),
(24, 2, 2, 'Klasör Geniş Mavi',              'Plastik kaplı, 8 cm sırt',               59.90, 20.00, 'NEW',        100),
(25, 2, 2, 'Ofis Koltuğu Ergonomik',         'Bel destekli, file sırt',              4999.00, 20.00, 'NEW',          8),
(26, 2, 2, 'Çalışma Masası 120 cm',          'Metal ayak, ceviz desen',              3499.00, 20.00, 'NEW',          7),
(27, 2, 2, 'Hesap Makinesi Bilimsel',        '252 fonksiyon',                         649.00, 20.00, 'NEW',         25),
(28, 2, 2, 'Yapışkan Not Kâğıdı 76x76',      '100 yaprak, sarı',                       39.90, 20.00, 'NEW',        300),
(29, 4, 2, 'Beyaz Tahta 90x120',             'Manyetik, alüminyum çerçeve',          1199.00, 20.00, 'NEW',         12),
(30, 4, 2, 'Dolma Kalem Çelik Uç',           'Kartuşlu, hediye kutulu',               899.00, 20.00, 'NEW',         20),
(31, 4, 2, 'Ajanda 2027 Deri Kapak',         'Günlük, A5',                            349.00, 20.00, 'NEW',         60),
(32, 4, 2, 'Masa Düzenleyici',               'İkinci el, ahşap',                      120.00, 20.00, 'SECOND_HAND',  3),
-- Electronics (category_id = 3)
(33, 2, 3, 'Kablosuz Kulaklık Bluetooth 5.3','Gürültü engelleme, 30 saat pil',       1499.00, 20.00, 'NEW',         29),
(34, 2, 3, 'Akıllı Telefon 128 GB',          '6.5" ekran, 8 GB RAM',                18999.00, 20.00, 'NEW',         10),
(35, 2, 3, 'Dizüstü Bilgisayar 15.6"',       'i5, 16 GB RAM, 512 GB SSD',           32999.00, 20.00, 'NEW',          6),
(36, 2, 3, 'Kablosuz Mouse',                 '2.4 GHz, sessiz tık',                   399.00, 20.00, 'NEW',         69),
(37, 2, 3, 'Mekanik Klavye Türkçe Q',        'Kırmızı switch, RGB',                  1899.00, 20.00, 'NEW',         25),
(38, 2, 3, 'Monitör 27" IPS',                '2560x1440, 75 Hz',                     6499.00, 20.00, 'NEW',          9),
(39, 2, 3, 'Powerbank 20000 mAh',            'PD 22.5W hızlı şarj',                   899.00, 20.00, 'NEW',         40),
(40, 2, 3, 'USB-C Şarj Adaptörü 65W',        'GaN teknolojisi',                       549.00, 20.00, 'NEW',         55),
(41, 2, 3, 'Akıllı Saat',                    'Nabız ve uyku takibi',                 3299.00, 20.00, 'NEW',         15),
(42, 2, 3, 'Harici SSD 1 TB',                'USB 3.2, 1050 MB/s',                   2799.00, 20.00, 'NEW',         20),
(43, 2, 3, 'Web Kamerası 1080p',             'Dahili mikrofon',                       999.00, 20.00, 'NEW',         18),
(44, 2, 3, 'Bluetooth Hoparlör',             'Suya dayanıklı IPX7',                  1299.00, 20.00, 'NEW',         22),
(45, 4, 3, 'Tablet 10.9"',                   'İkinci el, kutulu, 64 GB',             7500.00, 20.00, 'SECOND_HAND',  1),
(46, 4, 3, 'Oyun Konsolu',                   'İkinci el, 2 kollu',                  14000.00, 20.00, 'SECOND_HAND',  1),
(47, 4, 3, 'HDMI Kablo 2 m',                 '4K destekli',                           149.90, 20.00, 'NEW',        100),
(48, 4, 3, 'Kablolu Kulak İçi Kulaklık',     '3.5 mm jak, mikrofonlu',                249.00, 20.00, 'NEW',         34);

-- ---------------------------------------------------------------------
-- Örnek siparişler (geçmiş, istatistik ve puanlama demosu için).
-- Stoklar yukarıda bu satışlar düşülmüş halde yazıldı.
--
-- Sipariş 1 (cust): 2 x Defter + 1 x Mouse
--   subtotal = 2*89.90 + 399.00 = 578.80 ; KDV %20 = 115.76 ; 694.56 < 750 -> kargo 49.90
--   total = 578.80 + 115.76 - 0 + 49.90 = 744.46
-- Sipariş 2 (cust): 1 x Kablosuz Kulaklık, Sipariş 1'den kazanılan %10 kuponla
--   subtotal = 1499.00 ; KDV = 299.80 ; KDV dahil 1798.80 ; indirim %10 = 179.88
--   1618.92 >= 750 -> kargo 0 ; total = 1618.92
-- Sipariş 3 (sell, satıcı da alışveriş yapabilir): 1 x Kulak İçi Kulaklık (sell2'nin ürünü)
--   subtotal = 249.00 ; KDV = 49.80 ; 298.80 < 750 -> kargo 49.90 ; total = 348.70
-- ---------------------------------------------------------------------
INSERT INTO orders (order_id, user_id, subtotal, vat_total, discount_amount, shipping_fee, total_amount, coupon_id, created_at) VALUES
(1, 1,  578.80, 115.76,   0.00, 49.90,  744.46, NULL, '2026-11-25 15:10:00'),
(2, 1, 1499.00, 299.80, 179.88,  0.00, 1618.92, NULL, '2026-11-28 11:45:00'),
(3, 2,  249.00,  49.80,   0.00, 49.90,  348.70, NULL, '2026-11-29 20:05:00');

INSERT INTO order_items (order_id, product_id, seller_id, product_name, unit_price, vat_rate, quantity, line_total) VALUES
(1, 17, 2, 'Spiralli Defter A4 100 Yaprak',   89.90, 20.00, 2,  215.76),
(1, 36, 2, 'Kablosuz Mouse',                 399.00, 20.00, 1,  478.80),
(2, 33, 2, 'Kablosuz Kulaklık Bluetooth 5.3',1499.00, 20.00, 1, 1798.80),
(3, 48, 4, 'Kablolu Kulak İçi Kulaklık',     249.00, 20.00, 1,  298.80);

-- Kuponlar: Sipariş 1'in çark hakkıyla %10 kupon kazanıldı ve Sipariş 2'de kullanıldı.
-- Sipariş 2 ve 3'ün hakları henüz kullanılmadı (users.coupon_spins = 1).
-- Ek olarak cust için kullanılmamış 100 TL'lik bir kupon (test için).
INSERT INTO coupons (coupon_id, user_id, code, discount_type, discount_value, min_cart_total, is_used, earned_from_order_id, expires_at) VALUES
(1, 1, 'CARK-7K2Q9A', 'PERCENTAGE', 10.00,   0.00, TRUE,  1,    '2026-12-31 23:59:59'),
(2, 1, 'HOSGELDIN100','FIXED',     100.00, 500.00, FALSE, NULL, '2026-12-31 23:59:59');

UPDATE orders SET coupon_id = 1 WHERE order_id = 2;

-- Puanlar: sadece satın alınan ürünler puanlandı.
INSERT INTO ratings (product_id, user_id, score, comment) VALUES
(17, 1, 5, 'Kâğıdı kaliteli, çok memnunum.'),
(36, 1, 4, 'Güzel ama biraz küçük.'),
(48, 2, 3, 'Fiyatına göre idare eder.');

-- Ürünlerdeki ortalama puanı ratings tablosundan hesaplayıp güncelle.
-- (Java tarafında da yeni puan eklenince aynı sorgu çalıştırılabilir.)
UPDATE products p
   SET p.avg_rating   = (SELECT ROUND(AVG(r.score), 2) FROM ratings r WHERE r.product_id = p.product_id),
       p.rating_count = (SELECT COUNT(*)               FROM ratings r WHERE r.product_id = p.product_id)
 WHERE p.product_id IN (SELECT DISTINCT product_id FROM ratings);

-- Geri alma (undo) kayıtları örnekleri
INSERT INTO action_log (user_id, action_type, target_table, target_id, field_name, old_value, new_value) VALUES
(3, 'SELLER_APPROVE', 'seller_applications', 1, 'status', 'PENDING', 'APPROVED'),
(3, 'SELLER_APPROVE', 'seller_applications', 2, 'status', 'PENDING', 'APPROVED'),
(1, 'ACCOUNT_UPDATE', 'users', 1, 'phone', '05559999999', '05550000001');

-- AUTO_INCREMENT değerlerini elle verdiğimiz id'lerden sonra devam ettirmek için
-- (InnoDB bunu kendisi yapar, ek bir şey gerekmez.)
