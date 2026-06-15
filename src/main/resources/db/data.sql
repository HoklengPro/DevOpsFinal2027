-- Sample seed data (runs only when tables are empty)

INSERT INTO users (name, email)
SELECT 'Field Owner', 'owner@example.com'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'owner@example.com');

INSERT INTO users (name, email)
SELECT 'Football Renter', 'renter@example.com'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'renter@example.com');

INSERT INTO terrains (
    owner_id, title, description, location,
    area_size, price_per_day, available_from, available_to, is_available
)
SELECT
    (SELECT id FROM users WHERE email = 'owner@example.com'),
    'Premium Football Field',
    'Full-size grass field with floodlights',
    'Phnom Penh',
    7000.00,
    150.00,
    NOW(),
    DATE_ADD(NOW(), INTERVAL 6 MONTH),
    TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM terrains WHERE title = 'Premium Football Field'
);

INSERT INTO terrain_images (terrain_id, image_path)
SELECT
    (SELECT id FROM terrains WHERE title = 'Premium Football Field'),
    '/images/terrains/main.jpg'
WHERE NOT EXISTS (
    SELECT 1 FROM terrain_images WHERE image_path = '/images/terrains/main.jpg'
);

UPDATE terrains
SET main_image_id = (
    SELECT id FROM terrain_images WHERE image_path = '/images/terrains/main.jpg' LIMIT 1
)
WHERE title = 'Premium Football Field'
  AND main_image_id IS NULL;

INSERT INTO terrain_images (terrain_id, image_path)
SELECT
    (SELECT id FROM terrains WHERE title = 'Premium Football Field'),
    '/images/terrains/side-view.jpg'
WHERE NOT EXISTS (
    SELECT 1 FROM terrain_images WHERE image_path = '/images/terrains/side-view.jpg'
);

INSERT INTO bookings (
    terrain_id, renter_id, start_date, end_date, total_price, status
)
SELECT
    (SELECT id FROM terrains WHERE title = 'Premium Football Field'),
    (SELECT id FROM users WHERE email = 'renter@example.com'),
    DATE_ADD(NOW(), INTERVAL 1 DAY),
    DATE_ADD(NOW(), INTERVAL 3 DAY),
    300.00,
    'APPROVED'
WHERE NOT EXISTS (
    SELECT 1
    FROM bookings
    WHERE terrain_id = (SELECT id FROM terrains WHERE title = 'Premium Football Field')
      AND renter_id = (SELECT id FROM users WHERE email = 'renter@example.com')
);

INSERT INTO payments (
    booking_id, payment_method, amount_paid, payment_date, status, transaction_id
)
SELECT
    (
        SELECT b.id
        FROM bookings b
        JOIN terrains t ON t.id = b.terrain_id
        JOIN users u ON u.id = b.renter_id
        WHERE t.title = 'Premium Football Field'
          AND u.email = 'renter@example.com'
        LIMIT 1
    ),
    'ABA Pay',
    300.00,
    NOW(),
    'PAID',
    'TXN-001'
WHERE NOT EXISTS (
    SELECT 1 FROM payments WHERE transaction_id = 'TXN-001'
);

INSERT INTO reviews (terrain_id, user_id, rating, comment)
SELECT
    (SELECT id FROM terrains WHERE title = 'Premium Football Field'),
    (SELECT id FROM users WHERE email = 'renter@example.com'),
    5,
    'Excellent field and great facilities.'
WHERE NOT EXISTS (
    SELECT 1
    FROM reviews
    WHERE terrain_id = (SELECT id FROM terrains WHERE title = 'Premium Football Field')
      AND user_id = (SELECT id FROM users WHERE email = 'renter@example.com')
);

INSERT INTO favorites (user_id, terrain_id)
SELECT
    (SELECT id FROM users WHERE email = 'renter@example.com'),
    (SELECT id FROM terrains WHERE title = 'Premium Football Field')
WHERE NOT EXISTS (
    SELECT 1
    FROM favorites
    WHERE user_id = (SELECT id FROM users WHERE email = 'renter@example.com')
      AND terrain_id = (SELECT id FROM terrains WHERE title = 'Premium Football Field')
);
