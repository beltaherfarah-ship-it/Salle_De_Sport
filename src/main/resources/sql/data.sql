-- =====================================================================
--  Gym Management System - sample data
--  Inserted only when the members table is empty (first launch).
--  Dates are relative to the current day so that the demo always works.
--  Course capacities are consistent: available_places = max_capacity - confirmed reservations.
-- =====================================================================

-- ---------------------------------------------------------------------
-- Members
-- ---------------------------------------------------------------------
INSERT INTO members (id, first_name, last_name, email, phone, membership_type, registration_date, status) VALUES
    (1, 'Alice', 'Martin',  'alice.martin@email.com',  '+33612345678', 'STUDENT',  date('now', 'localtime', '-40 days'),  'ACTIVE'),
    (2, 'Bruno', 'Dubois',  'bruno.dubois@email.com',  '+33623456789', 'STANDARD', date('now', 'localtime', '-90 days'),  'ACTIVE'),
    (3, 'Chloe', 'Bernard', 'chloe.bernard@email.com', '+33634567890', 'PREMIUM',  date('now', 'localtime', '-120 days'), 'ACTIVE'),
    (4, 'David', 'Petit',   'david.petit@email.com',   '+33645678901', 'STANDARD', date('now', 'localtime', '-200 days'), 'SUSPENDED'),
    (5, 'Emma',  'Leroy',   'emma.leroy@email.com',    '+33656789012', 'PREMIUM',  date('now', 'localtime', '-15 days'),  'ACTIVE'),
    (6, 'Felix', 'Moreau',  'felix.moreau@email.com',  '+33667890123', 'STUDENT',  date('now', 'localtime', '-240 days'), 'ACTIVE');

-- ---------------------------------------------------------------------
-- Memberships (Felix's membership is expired: he cannot book)
-- ---------------------------------------------------------------------
INSERT INTO memberships (member_id, type, description, monthly_price, duration_months, benefits, start_date, end_date, active) VALUES
    (1, 'STUDENT', 'Affordable membership for students', 25.0, 6,
        'Access to the fitness area | Access to all group courses | Student discount on every course session',
        date('now', 'localtime', '-40 days'), date('now', 'localtime', '-40 days', '+6 months'), 1),
    (2, 'STANDARD', 'Regular membership with full access during opening hours', 40.0, 12,
        'Unlimited access to the fitness area | Access to all group courses | Locker room access',
        date('now', 'localtime', '-90 days'), date('now', 'localtime', '-90 days', '+12 months'), 1),
    (3, 'PREMIUM', 'All-inclusive membership with 24/7 access + Personal coaching (2 sessions per month) + Unlimited spa and sauna access', 85.0, 12,
        'Unlimited 24/7 access | Access to all group courses | Priority booking | One free guest pass per month | Personal coaching (2 sessions per month) (+15.00 EUR/month) | Unlimited spa and sauna access (+10.00 EUR/month)',
        date('now', 'localtime', '-120 days'), date('now', 'localtime', '-120 days', '+12 months'), 1),
    (4, 'STANDARD', 'Regular membership with full access during opening hours', 40.0, 12,
        'Unlimited access to the fitness area | Access to all group courses | Locker room access',
        date('now', 'localtime', '-200 days'), date('now', 'localtime', '-200 days', '+12 months'), 1),
    (5, 'PREMIUM', 'All-inclusive membership with 24/7 access + Personal coaching (2 sessions per month) + Unlimited spa and sauna access + Personalised nutrition plan', 93.0, 12,
        'Unlimited 24/7 access | Access to all group courses | Priority booking | One free guest pass per month | Personal coaching (2 sessions per month) (+15.00 EUR/month) | Unlimited spa and sauna access (+10.00 EUR/month) | Personalised nutrition plan (+8.00 EUR/month)',
        date('now', 'localtime', '-15 days'), date('now', 'localtime', '-15 days', '+12 months'), 1),
    (6, 'STUDENT', 'Affordable membership for students', 25.0, 6,
        'Access to the fitness area | Access to all group courses | Student discount on every course session',
        date('now', 'localtime', '-240 days'), date('now', 'localtime', '-240 days', '+6 months'), 1);

-- ---------------------------------------------------------------------
-- Courses (peak hours: 07:00-09:00 and 17:00-21:00)
-- ---------------------------------------------------------------------
INSERT INTO courses (id, name, description, coach, course_date, start_time, end_time, max_capacity, available_places) VALUES
    (1, 'Morning Yoga',  'Gentle yoga to start the day',           'Sophie Laurent', date('now', 'localtime', '+2 days'), '07:30', '08:30', 15, 13),
    (2, 'HIIT Training', 'High intensity interval training',       'Marc Fontaine',  date('now', 'localtime', '+2 days'), '18:00', '19:00', 12, 11),
    (3, 'Pilates',       'Core strengthening and posture',         'Sophie Laurent', date('now', 'localtime', '+3 days'), '10:00', '11:00', 10, 9),
    (4, 'Spinning',      'Indoor cycling with music',              'Julien Moreau',  date('now', 'localtime', '+4 days'), '19:00', '20:00', 20, 20),
    (5, 'Body Pump',     'Weight training with barbells',          'Marc Fontaine',  date('now', 'localtime', '+5 days'), '12:30', '13:30', 15, 15),
    (6, 'Boxing Basics', 'Introduction to boxing (small group)',   'Karim Haddad',   date('now', 'localtime', '+6 days'), '14:00', '15:30', 2, 0);

-- ---------------------------------------------------------------------
-- Reservations (prices computed with the pricing strategies)
-- ---------------------------------------------------------------------
INSERT INTO reservations (member_id, course_id, status, price, time_period, created_at, updated_at) VALUES
    (1, 1, 'CONFIRMED',  7.0,  'PEAK',     datetime('now', 'localtime', '-1 day'),  datetime('now', 'localtime', '-1 day')),
    (3, 1, 'CONFIRMED', 12.0,  'PEAK',     datetime('now', 'localtime', '-1 day'),  datetime('now', 'localtime', '-1 day')),
    (2, 2, 'CONFIRMED', 10.0,  'PEAK',     datetime('now', 'localtime', '-2 days'), datetime('now', 'localtime', '-2 days')),
    (5, 3, 'CONFIRMED',  9.6,  'OFF_PEAK', datetime('now', 'localtime', '-2 days'), datetime('now', 'localtime', '-2 days')),
    (2, 6, 'CONFIRMED',  8.0,  'OFF_PEAK', datetime('now', 'localtime', '-3 days'), datetime('now', 'localtime', '-3 days')),
    (3, 6, 'CONFIRMED',  9.6,  'OFF_PEAK', datetime('now', 'localtime', '-3 days'), datetime('now', 'localtime', '-3 days')),
    (1, 5, 'PENDING',    5.6,  'OFF_PEAK', datetime('now', 'localtime', '-4 hours'), datetime('now', 'localtime', '-4 hours')),
    (2, 3, 'CANCELLED',  8.0,  'OFF_PEAK', datetime('now', 'localtime', '-5 days'), datetime('now', 'localtime', '-4 days'));

-- ---------------------------------------------------------------------
-- Notification history
-- ---------------------------------------------------------------------
INSERT INTO notifications (member_id, channel, event_type, recipient, message, created_at) VALUES
    (5, 'EMAIL',    'MEMBER_REGISTERED',     'emma.leroy@email.com',
        'Subject: [Gym] New member registration | Welcome Emma Leroy! Your registration is complete. Membership: Premium Membership', datetime('now', 'localtime', '-15 days')),
    (5, 'INTERNAL', 'MEMBER_REGISTERED',     'Gym staff',
        'New member registration (member #5): Welcome Emma Leroy! Your registration is complete. Membership: Premium Membership', datetime('now', 'localtime', '-15 days')),
    (2, 'SMS',      'RESERVATION_CANCELLED', '+33623456789',
        'Hello Bruno Dubois, your reservation has been cancelled. Course: Pilates', datetime('now', 'localtime', '-4 days'));
