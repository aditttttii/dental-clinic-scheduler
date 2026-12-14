INSERT INTO dentists (full_name, specialization, room_number) VALUES
('Др. Азамат Беков', 'Терапевт-стоматолог', 'Кабинет 101'),
('Др. Елена Смирнова', 'Хирург-имплантолог', 'Кабинет 102'),
('Др. Тимур Алишеров', 'Ортодонт', 'Кабинет 204');

INSERT INTO dental_services (name, price, duration_minutes) VALUES
('Первичный осмотр и консультация', 1000.00, 30),
('Профессиональная чистка ', 3500.00, 45),
('Лечение кариеса (пломба)', 4500.00, 60),
('Рентген-снимок зуба', 800.00, 15),
('Удаление зуба мудрости', 6000.00, 60);

INSERT INTO patients (full_name, phone, medical_notes) VALUES
('Айгерим Касымова', '+996555123456', 'Аллергия на лидокаин'),
('Максат Алтынбеков', '+996700987654', 'Без особенностей');

INSERT INTO appointments (dentist_id, patient_id, appointment_time, status, total_price) VALUES
(1, 1, '2026-12-20 10:00:00', 'BOOKED', 5300.00),
(2, 2, '2026-12-20 14:00:00', 'BOOKED', 6000.00);

INSERT INTO appointment_services (appointment_id, service_id) VALUES
(1, 3),
(1, 4),
(2, 5);
