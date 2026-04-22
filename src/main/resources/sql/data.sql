-- data for application-dev.properties

INSERT INTO users (id, first_name, last_name, email, user_role, original_id)
VALUES
    (1, 'Max', 'Ivanov', 'max@example.com', 'USER', 'GOOGLE-1'),
    (2, 'Alice', 'Smith', 'alice@example.com', 'USER', 'GOOGLE-2'),
    (3, 'Bob', 'Johnson', 'bob@example.com', 'USER', 'GOOGLE-3'),
    (4, 'Emma', 'Brown', 'emma@example.com', 'USER', 'GOOGLE-4'),
    (5, 'Liam', 'Davis', 'liam@example.com', 'USER', 'GOOGLE-5'),
    (6, 'Olivia', 'Miller', 'olivia@example.com', 'USER', 'GOOGLE-6'),
    (7, 'Noah', 'Wilson', 'noah@example.com', 'USER', 'GOOGLE-7'),
    (8, 'Ava', 'Moore', 'ava@example.com', 'USER', 'GOOGLE-8'),
    (9, 'Lucas', 'Taylor', 'lucas@example.com', 'USER', 'GOOGLE-9'),
    (10, 'Sophia', 'Anderson', 'sophia@example.com', 'USER', 'GOOGLE-10');


INSERT INTO routes (id, baseline_emission, actual_emission) VALUES
(1,10,6),
(2,9,5),
(3,11,7),
(4,8,4),
(5,12,8),
(6,10,5),
(7,13,9),
(8,7,3),
(9,14,10),
(10,9,4),
(11,10,6),
(12,8,4),
(13,12,7),
(14,11,6),
(15,13,8),
(16,9,5),
(17,7,3),
(18,15,10),
(19,12,7),
(20,10,6);


INSERT INTO activities (id,title,description,latitude,longitude,location_label,start_time,end_time,verified,created_at,creator_id) VALUES
(1, 'University Event', 'Travel together to university', 51.2028276, 4.3875078, 'Karel de Grote Hogeschool, Antwerp', NOW(), NOW() + INTERVAL '2 hour', true, NOW(), 1),
(2, 'City Trip', 'Trip to Brussels', 50.8503, 4.3517, 'Brussels, Belgium', NOW(), NOW() + INTERVAL '3 hour', false, NOW(), 2),
(3, 'Museum Visit', 'Visit museum together', 51.0543, 3.7174, 'Ghent City Museum, Ghent', NOW(), NOW() + INTERVAL '2 hour', true, NOW(), 3),
(4, 'Study Session', 'Study at library', 50.8798, 4.7005, 'KU Leuven Library, Leuven', NOW(), NOW() + INTERVAL '4 hour', false, NOW(), 4),
(5, 'Bike Ride', 'Cycling in park', 51.0259, 4.4775, 'Vrijbroekpark, Mechelen', NOW(), NOW() + INTERVAL '1 hour', true, NOW(), 5),
(6, 'Coffee Meetup', 'Morning coffee', 50.9375, 6.9603, 'Cologne Cathedral Square, Cologne', NOW(), NOW() + INTERVAL '1 hour', false, NOW(), 6),
(7, 'Shopping Trip', 'Shopping in city', 52.3676, 4.9041, 'Amsterdam City Center, Amsterdam', NOW(), NOW() + INTERVAL '3 hour', true, NOW(), 7),
(8, 'Tech Meetup', 'Tech event', 48.8566, 2.3522, 'Paris Expo, Paris', NOW(), NOW() + INTERVAL '2 hour', true, NOW(), 8),
(9, 'Music Festival', 'Festival visit', 51.5074, -0.1278, 'Central London, London', NOW(), NOW() + INTERVAL '6 hour', false, NOW(), 9),
(10, 'Startup Meetup', 'Startup networking', 52.5200, 13.4050, 'Berlin Mitte, Berlin', NOW(), NOW() + INTERVAL '2 hour', true, NOW(), 10),
(11, 'Football Match', 'Watch football together', 51.2194, 4.4025, 'Antwerp City Center, Antwerp', NOW(), NOW() + INTERVAL '2 hour', false, NOW(), 2),
(12, 'Gaming Night', 'Play games', 50.8503, 4.3517, 'Brussels Gaming Hub, Brussels', NOW(), NOW() + INTERVAL '4 hour', true, NOW(), 3),
(13, 'Cinema Trip', 'Go to cinema', 51.0543, 3.7174, 'Kinepolis Ghent, Ghent', NOW(), NOW() + INTERVAL '3 hour', false, NOW(), 4),
(14, 'Coding Session', 'Coding together', 50.8798, 4.7005, 'Leuven Tech Campus, Leuven', NOW(), NOW() + INTERVAL '3 hour', true, NOW(), 5),
(15, 'Hiking', 'Nature hiking', 51.0259, 4.4775, 'Mechelen Park Area, Mechelen', NOW(), NOW() + INTERVAL '5 hour', true, NOW(), 6),
(16, 'Art Exhibition', 'Modern art exhibition', 50.9375, 6.9603, 'Museum Ludwig, Cologne', NOW(), NOW() + INTERVAL '2 hour', false, NOW(), 7),
(17, 'Library Study', 'Group study', 52.3676, 4.9041, 'Amsterdam Public Library, Amsterdam', NOW(), NOW() + INTERVAL '4 hour', true, NOW(), 8),
(18, 'Board Games', 'Play board games', 48.8566, 2.3522, 'Paris Board Game Café, Paris', NOW(), NOW() + INTERVAL '3 hour', false, NOW(), 9),
(19, 'Networking', 'Professional networking', 51.5074, -0.1278, 'London Business District, London', NOW(), NOW() + INTERVAL '2 hour', true, NOW(), 10),
(20, 'City Walk', 'Walk through city', 52.5200, 13.4050, 'Berlin, Germany', NOW(), NOW() + INTERVAL '2 hour', false, NOW(), 1);


INSERT INTO travel_groups (id, transport_type, created_at, activity_id, route_id, creator_id) VALUES
(1, 'WALK', NOW(), 1, 1, 1),
(2, 'PUBLIC_TRANSPORT', NOW(), 2, 2, 2),
(3, 'CYCLE', NOW(), 3, 3, 3),
(4, 'CARPOOL', NOW(), 4, 4, 4),
(5, 'WALK', NOW(), 5, 5, 5),
(6, 'PUBLIC_TRANSPORT', NOW(), 6, 6, 6),
(7, 'CYCLE', NOW(), 7, 7, 7),
(8, 'CARPOOL', NOW(), 8, 8, 8),
(9, 'WALK', NOW(), 9, 9, 9),
(10, 'PUBLIC_TRANSPORT', NOW(), 10, 10, 10),
(11, 'CYCLE', NOW(), 11, 11, 1),
(12, 'CARPOOL', NOW(), 12, 12, 2),
(13, 'WALK', NOW(), 13, 13, 3),
(14, 'PUBLIC_TRANSPORT', NOW(), 14, 14, 4),
(15, 'CYCLE', NOW(), 15, 15, 5),
(16, 'CARPOOL', NOW(), 16, 16, 6),
(17, 'WALK', NOW(), 17, 17, 7),
(18, 'PUBLIC_TRANSPORT', NOW(), 18, 18, 8),
(19, 'CYCLE', NOW(), 19, 19, 9),
(20, 'CARPOOL', NOW(), 20, 20, 10);


INSERT INTO travel_group_members (user_id, travel_group_id, route_id) VALUES
(1,1,1),
(2,2,2),
(3,3,3),
(4,4,4),
(5,5,5),
(6,6,6),
(7,7,7),
(8,8,8),
(9,9,9),
(10,10,10),
(1,11,11),
(2,12,12),
(3,13,13),
(4,14,14),
(5,15,15),
(6,16,16),
(7,17,17),
(8,18,18),
(9,19,19),
(10,20,20);


ALTER TABLE users ALTER COLUMN id RESTART WITH 11;
ALTER TABLE routes ALTER COLUMN id RESTART WITH 21;
ALTER TABLE activities ALTER COLUMN id RESTART WITH 21;
ALTER TABLE travel_groups ALTER COLUMN id RESTART WITH 21;
