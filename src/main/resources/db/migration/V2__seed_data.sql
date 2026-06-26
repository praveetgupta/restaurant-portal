-- Seed runs only on a fresh database; skipped if any restaurant already exists.
DO $$
DECLARE
    r_id BIGINT;
    c1   BIGINT;   -- Starters
    c2   BIGINT;   -- Mains
    c3   BIGINT;   -- Desserts
    m1   BIGINT;   -- Paneer Tikka    180.00  veg
    m2   BIGINT;   -- Chicken 65      220.00  non-veg
    m3   BIGINT;   -- Butter Chicken  320.00  non-veg
    m4   BIGINT;   -- Dal Makhani     260.00  veg
    m5   BIGINT;   -- Mutton Rogan Josh 420.00 non-veg
    m6   BIGINT;   -- Gulab Jamun     120.00  veg
    o1   BIGINT;   -- PLACED          440.00
    o2   BIGINT;   -- PREPARING       540.00
    o3   BIGINT;   -- DELIVERED       660.00  → shows in today's revenue
BEGIN
    IF NOT EXISTS (SELECT 1 FROM restaurant LIMIT 1) THEN

        -- ── Restaurant ────────────────────────────────────────────
        INSERT INTO restaurant (name, address, cuisine, contact_phone, online, created_at, updated_at)
        VALUES ('Spice Garden',
                '42 MG Road, Koramangala, Bangalore 560034',
                'Indian',
                '+91-80-4567-8901',
                TRUE, NOW(), NOW())
        RETURNING id INTO r_id;

        -- ── Categories ────────────────────────────────────────────
        INSERT INTO category (restaurant_id, name, display_order)
        VALUES (r_id, 'Starters', 1) RETURNING id INTO c1;

        INSERT INTO category (restaurant_id, name, display_order)
        VALUES (r_id, 'Mains', 2) RETURNING id INTO c2;

        INSERT INTO category (restaurant_id, name, display_order)
        VALUES (r_id, 'Desserts', 3) RETURNING id INTO c3;

        -- ── Menu items ────────────────────────────────────────────
        INSERT INTO menu_item (category_id, name, description, price, vegetarian, available, created_at, updated_at)
        VALUES (c1, 'Paneer Tikka',
                'Grilled cottage cheese marinated in spiced yoghurt',
                180.00, TRUE, TRUE, NOW(), NOW())
        RETURNING id INTO m1;

        INSERT INTO menu_item (category_id, name, description, price, vegetarian, available, created_at, updated_at)
        VALUES (c1, 'Chicken 65',
                'Deep-fried chicken with curry leaves and green chilli',
                220.00, FALSE, TRUE, NOW(), NOW())
        RETURNING id INTO m2;

        INSERT INTO menu_item (category_id, name, description, price, vegetarian, available, created_at, updated_at)
        VALUES (c2, 'Butter Chicken',
                'Tender chicken simmered in a rich tomato-cream gravy',
                320.00, FALSE, TRUE, NOW(), NOW())
        RETURNING id INTO m3;

        INSERT INTO menu_item (category_id, name, description, price, vegetarian, available, created_at, updated_at)
        VALUES (c2, 'Dal Makhani',
                'Overnight slow-cooked black lentils in butter and cream',
                260.00, TRUE, TRUE, NOW(), NOW())
        RETURNING id INTO m4;

        INSERT INTO menu_item (category_id, name, description, price, vegetarian, available, created_at, updated_at)
        VALUES (c2, 'Mutton Rogan Josh',
                'Slow-cooked Kashmiri lamb with whole aromatic spices',
                420.00, FALSE, TRUE, NOW(), NOW())
        RETURNING id INTO m5;

        INSERT INTO menu_item (category_id, name, description, price, vegetarian, available, created_at, updated_at)
        VALUES (c3, 'Gulab Jamun',
                'Soft milk-solid dumplings soaked in rose sugar syrup',
                120.00, TRUE, TRUE, NOW(), NOW())
        RETURNING id INTO m6;

        -- ── Orders ───────────────────────────────────────────────
        -- Order 1 · PLACED · 180 + 260 = 440.00
        INSERT INTO orders (restaurant_id, customer_name, status, total, created_at)
        VALUES (r_id, 'Priya Sharma', 'PLACED', 440.00, NOW())
        RETURNING id INTO o1;
        INSERT INTO order_item (order_id, menu_item_name, unit_price, quantity)
        VALUES (o1, 'Paneer Tikka', 180.00, 1);
        INSERT INTO order_item (order_id, menu_item_name, unit_price, quantity)
        VALUES (o1, 'Dal Makhani',  260.00, 1);

        -- Order 2 · PREPARING · 320 + 220 = 540.00
        INSERT INTO orders (restaurant_id, customer_name, status, total, created_at)
        VALUES (r_id, 'Rahul Verma', 'PREPARING', 540.00, NOW())
        RETURNING id INTO o2;
        INSERT INTO order_item (order_id, menu_item_name, unit_price, quantity)
        VALUES (o2, 'Butter Chicken', 320.00, 1);
        INSERT INTO order_item (order_id, menu_item_name, unit_price, quantity)
        VALUES (o2, 'Chicken 65',     220.00, 1);

        -- Order 3 · DELIVERED · 420 + (120×2) = 660.00 → counts in today's revenue
        INSERT INTO orders (restaurant_id, customer_name, status, total, created_at)
        VALUES (r_id, 'Ananya Iyer', 'DELIVERED', 660.00, NOW())
        RETURNING id INTO o3;
        INSERT INTO order_item (order_id, menu_item_name, unit_price, quantity)
        VALUES (o3, 'Mutton Rogan Josh', 420.00, 1);
        INSERT INTO order_item (order_id, menu_item_name, unit_price, quantity)
        VALUES (o3, 'Gulab Jamun',       120.00, 2);

    END IF;
END $$;
