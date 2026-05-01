TRUNCATE TABLE travel_group_members CASCADE;
TRUNCATE TABLE travel_groups CASCADE;
TRUNCATE TABLE activities CASCADE;
TRUNCATE TABLE users CASCADE;
TRUNCATE TABLE routes CASCADE;

-- FOR CHANGING ROLES (TEST)
UPDATE users
SET user_role = 'SUPER_ADMIN'
WHERE email = 'maksym.durlesku@student.kdg.be';

INSERT INTO users (id, first_name, last_name, email, user_role, original_id, banned) VALUES
(1,'Maksym','Durlesku','maksym.durlesku@student.kdg.be','SUPER_ADMIN','GOOGLE-1',false),
(2,'Liam','Anderson','liam.anderson@student.kdg.be','USER','GOOGLE-2',false),
(3,'Emma','Johnson','emma.johnson@student.kdg.be','USER','GOOGLE-3',false),
(4,'Noah','Williams','noah.williams@student.kdg.be','USER','GOOGLE-4',false),
(5,'Olivia','Brown','olivia.brown@student.kdg.be','USER','GOOGLE-5',false),
(6,'Lucas','Jones','lucas.jones@student.kdg.be','USER','GOOGLE-6',false),
(7,'Ava','Garcia','ava.garcia@student.kdg.be','USER','GOOGLE-7',false),
(8,'Ethan','Miller','ethan.miller@student.kdg.be','USER','GOOGLE-8',false),
(9,'Sophia','Davis','sophia.davis@student.kdg.be','USER','GOOGLE-9',false),
(10,'Mason','Rodriguez','mason.rodriguez@student.kdg.be','USER','GOOGLE-10',false),
(11,'Isabella','Martinez','isabella.martinez@student.kdg.be','USER','GOOGLE-11',false),
(12,'Logan','Hernandez','logan.hernandez@student.kdg.be','USER','GOOGLE-12',false),
(13,'Mia','Lopez','mia.lopez@student.kdg.be','USER','GOOGLE-13',false),
(14,'James','Gonzalez','james.gonzalez@student.kdg.be','USER','GOOGLE-14',false),
(15,'Charlotte','Wilson','charlotte.wilson@student.kdg.be','USER','GOOGLE-15',false),
(16,'Benjamin','Anderson','benjamin.anderson@student.kdg.be','USER','GOOGLE-16',false),
(17,'Amelia','Thomas','amelia.thomas@student.kdg.be','USER','GOOGLE-17',false),
(18,'Elijah','Taylor','elijah.taylor@student.kdg.be','USER','GOOGLE-18',false),
(19,'Harper','Moore','harper.moore@student.kdg.be','USER','GOOGLE-19',false),
(20,'Daniel','Jackson','daniel.jackson@student.kdg.be','USER','GOOGLE-20',false),
(21,'Evelyn','Martin','evelyn.martin@student.kdg.be','USER','GOOGLE-21',false),
(22,'Matthew','Lee','matthew.lee@student.kdg.be','USER','GOOGLE-22',false),
(23,'Abigail','Perez','abigail.perez@student.kdg.be','USER','GOOGLE-23',false),
(24,'Henry','Thompson','henry.thompson@student.kdg.be','USER','GOOGLE-24',false),
(25,'Emily','White','emily.white@student.kdg.be','USER','GOOGLE-25',false),
(26,'Jackson','Harris','jackson.harris@student.kdg.be','USER','GOOGLE-26',false),
(27,'Ella','Sanchez','ella.sanchez@student.kdg.be','USER','GOOGLE-27',false),
(28,'Sebastian','Clark','sebastian.clark@student.kdg.be','USER','GOOGLE-28',false),
(29,'Avery','Ramirez','avery.ramirez@student.kdg.be','USER','GOOGLE-29',false),
(30,'Jack','Lewis','jack.lewis@student.kdg.be','USER','GOOGLE-30',false);

INSERT INTO activities
(id, title, description, latitude, longitude, location_label, start_time, end_time, verified, created_at, creator_id)
VALUES
    (1,'University Event','Travel together to university',51.22,4.40,'Antwerp University',NOW()-INTERVAL '90 day',NOW()-INTERVAL '90 day'+INTERVAL '2 hour',true,NOW()-INTERVAL '90 day',1),
    (2,'City Trip Brussels','Trip to Brussels',50.85,4.35,'Brussels, Belgium',NOW()-INTERVAL '85 day',NOW()-INTERVAL '85 day'+INTERVAL '3 hour',false,NOW()-INTERVAL '85 day',2),
    (3,'Museum Visit Ghent','Visit museum together',51.05,3.72,'Ghent Museum',NOW()-INTERVAL '80 day',NOW()-INTERVAL '80 day'+INTERVAL '2 hour',true,NOW()-INTERVAL '80 day',3),
    (4,'Study Session Leuven','Study at library',50.88,4.70,'Leuven Library',NOW()-INTERVAL '75 day',NOW()-INTERVAL '75 day'+INTERVAL '4 hour',false,NOW()-INTERVAL '75 day',4),
    (5,'Bike Ride Mechelen','Cycling in park',51.03,4.48,'Mechelen Park',NOW()-INTERVAL '70 day',NOW()-INTERVAL '70 day'+INTERVAL '1 hour',true,NOW()-INTERVAL '70 day',5),
    (6,'Coffee Meetup Cologne','Morning coffee',50.94,6.96,'Cologne Center',NOW()-INTERVAL '65 day',NOW()-INTERVAL '65 day'+INTERVAL '1 hour',false,NOW()-INTERVAL '65 day',6),
    (7,'Shopping Amsterdam','Shopping trip',52.37,4.90,'Amsterdam Center',NOW()-INTERVAL '60 day',NOW()-INTERVAL '60 day'+INTERVAL '3 hour',true,NOW()-INTERVAL '60 day',7),
    (8,'Tech Meetup Paris','Tech event',48.85,2.35,'Paris Expo',NOW()-INTERVAL '55 day',NOW()-INTERVAL '55 day'+INTERVAL '2 hour',true,NOW()-INTERVAL '55 day',8),
    (9,'Music Festival London','Festival visit',51.50,-0.12,'London Center',NOW()-INTERVAL '50 day',NOW()-INTERVAL '50 day'+INTERVAL '6 hour',false,NOW()-INTERVAL '50 day',9),
    (10,'Startup Meetup Berlin','Startup networking',52.52,13.40,'Berlin Center',NOW()-INTERVAL '45 day',NOW()-INTERVAL '45 day'+INTERVAL '2 hour',true,NOW()-INTERVAL '45 day',10),
    (11,'Beach Trip Ostend','Trip to beach',51.23,2.92,'Ostend Beach',NOW()-INTERVAL '40 day',NOW()-INTERVAL '40 day'+INTERVAL '3 hour',false,NOW()-INTERVAL '40 day',11),
    (12,'Hiking Ardennes','Nature hiking',50.20,5.70,'Ardennes',NOW()-INTERVAL '35 day',NOW()-INTERVAL '35 day'+INTERVAL '5 hour',true,NOW()-INTERVAL '35 day',12),
    (13,'Cinema Night Antwerp','Go to cinema',51.22,4.40,'Kinepolis Antwerp',NOW()-INTERVAL '30 day',NOW()-INTERVAL '30 day'+INTERVAL '3 hour',false,NOW()-INTERVAL '30 day',13),
    (14,'Gaming Event Brussels','Gaming event',50.85,4.35,'Brussels Gaming Hub',NOW()-INTERVAL '28 day',NOW()-INTERVAL '28 day'+INTERVAL '4 hour',true,NOW()-INTERVAL '28 day',14),
    (15,'Yoga Session Ghent','Yoga session',51.05,3.72,'Ghent Yoga Center',NOW()-INTERVAL '26 day',NOW()-INTERVAL '26 day'+INTERVAL '2 hour',true,NOW()-INTERVAL '26 day',15),
    (16,'Coding Meetup Leuven','Coding together',50.88,4.70,'Leuven Tech Hub',NOW()-INTERVAL '24 day',NOW()-INTERVAL '24 day'+INTERVAL '3 hour',false,NOW()-INTERVAL '24 day',16),
    (17,'Park Picnic Mechelen','Picnic in park',51.03,4.48,'Mechelen Park',NOW()-INTERVAL '22 day',NOW()-INTERVAL '22 day'+INTERVAL '2 hour',true,NOW()-INTERVAL '22 day',17),
    (18,'Startup Pitch Cologne','Startup pitch',50.94,6.96,'Cologne Hub',NOW()-INTERVAL '20 day',NOW()-INTERVAL '20 day'+INTERVAL '2 hour',false,NOW()-INTERVAL '20 day',18),
    (19,'Art Expo Amsterdam','Art exhibition',52.37,4.90,'Amsterdam Expo',NOW()-INTERVAL '18 day',NOW()-INTERVAL '18 day'+INTERVAL '3 hour',true,NOW()-INTERVAL '18 day',19),
    (20,'AI Conference Paris','AI conference',48.85,2.35,'Paris Conference Hall',NOW()-INTERVAL '16 day',NOW()-INTERVAL '16 day'+INTERVAL '5 hour',false,NOW()-INTERVAL '16 day',20),
    (21,'Concert London','Music concert',51.50,-0.12,'London Arena',NOW()-INTERVAL '14 day',NOW()-INTERVAL '14 day'+INTERVAL '4 hour',true,NOW()-INTERVAL '14 day',21),
    (22,'Hackathon Berlin','Coding hackathon',52.52,13.40,'Berlin Tech Hub',NOW()-INTERVAL '12 day',NOW()-INTERVAL '12 day'+INTERVAL '6 hour',true,NOW()-INTERVAL '12 day',22),
    (23,'Football Match Antwerp','Watch football',51.22,4.40,'Antwerp Stadium',NOW()-INTERVAL '10 day',NOW()-INTERVAL '10 day'+INTERVAL '2 hour',false,NOW()-INTERVAL '10 day',23),
    (24,'Library Study Brussels','Study session',50.85,4.35,'Brussels Library',NOW()-INTERVAL '8 day',NOW()-INTERVAL '8 day'+INTERVAL '3 hour',true,NOW()-INTERVAL '8 day',24),
    (25,'Museum Tour Ghent','Museum tour',51.05,3.72,'Ghent Museum',NOW()-INTERVAL '6 day',NOW()-INTERVAL '6 day'+INTERVAL '2 hour',false,NOW()-INTERVAL '6 day',25),
    (26,'Cycling Leuven','Cycling trip',50.88,4.70,'Leuven Park',NOW()-INTERVAL '5 day',NOW()-INTERVAL '5 day'+INTERVAL '2 hour',true,NOW()-INTERVAL '5 day',26),
    (27,'Food Festival Mechelen','Food festival',51.03,4.48,'Mechelen Center',NOW()-INTERVAL '4 day',NOW()-INTERVAL '4 day'+INTERVAL '5 hour',true,NOW()-INTERVAL '4 day',27),
    (28,'Business Meetup Cologne','Business meetup',50.94,6.96,'Cologne Business Hub',NOW()-INTERVAL '3 day',NOW()-INTERVAL '3 day'+INTERVAL '2 hour',false,NOW()-INTERVAL '3 day',28),
    (29,'Tech Expo Amsterdam','Tech expo',52.37,4.90,'Amsterdam Expo',NOW()-INTERVAL '2 day',NOW()-INTERVAL '2 day'+INTERVAL '3 hour',true,NOW()-INTERVAL '2 day',29),
    (30,'Startup Pitch Paris','Startup pitch',48.85,2.35,'Paris Hub',NOW()-INTERVAL '1 day',NOW()-INTERVAL '1 day'+INTERVAL '2 hour',false,NOW()-INTERVAL '1 day',30);

INSERT INTO routes (id,distance_km,baseline_emission_kg,actual_emission_kg,saved_emission_kg,from_lat,from_lon,to_lat,to_lon) VALUES
(1,5,20,15,5,51.2,4.4,51.2,4.3),
(2,6,25,18,7,51.2,4.4,50.8,4.3),
(3,7,30,20,10,51.2,4.4,51.0,3.7),
(4,5,28,16,12,51.2,4.4,50.8,4.7),
(5,6,35,22,13,51.2,4.4,51.0,4.4),
(6,5,40,30,10,51.2,4.4,50.9,6.9),
(7,8,45,32,13,51.2,4.4,52.3,4.9),
(8,4,38,25,13,51.2,4.4,48.8,2.3),
(9,9,50,35,15,51.2,4.4,51.5,-0.1),
(10,6,42,28,14,51.2,4.4,52.5,13.4),
(11,5,15,10,5,51.2,4.4,51.2,4.3),
(12,6,18,12,6,51.2,4.4,50.8,4.3),
(13,7,22,15,7,51.2,4.4,51.0,3.7),
(14,5,20,13,7,51.2,4.4,50.8,4.7),
(15,6,24,17,7,51.2,4.4,51.0,4.4),
(16,5,60,40,20,51.2,4.4,50.9,6.9),
(17,8,70,50,20,51.2,4.4,52.3,4.9),
(18,4,55,35,20,51.2,4.4,48.8,2.3),
(19,9,80,60,20,51.2,4.4,51.5,-0.1),
(20,6,65,45,20,51.2,4.4,52.5,13.4),
(21,5,10,7,3,51.2,4.4,51.2,4.3),
(22,6,12,8,4,51.2,4.4,50.8,4.3),
(23,7,14,9,5,51.2,4.4,51.0,3.7),
(24,5,13,8,5,51.2,4.4,50.8,4.7),
(25,6,16,10,6,51.2,4.4,51.0,4.4),
(26,5,90,60,30,51.2,4.4,50.9,6.9),
(27,8,100,70,30,51.2,4.4,52.3,4.9),
(28,4,85,55,30,51.2,4.4,48.8,2.3),
(29,9,110,80,30,51.2,4.4,51.5,-0.1),
(30,6,95,65,30,51.2,4.4,52.5,13.4);

INSERT INTO travel_groups (id, transport_type, created_at, activity_id, route_id, creator_id) VALUES
(1,'WALK',NOW()-INTERVAL '90 day',1,1,1),
(2,'PUBLIC_TRANSPORT',NOW()-INTERVAL '85 day',2,2,2),
(3,'CYCLE',NOW()-INTERVAL '80 day',3,3,3),
(4,'CARPOOL',NOW()-INTERVAL '75 day',4,4,4),
(5,'WALK',NOW()-INTERVAL '70 day',5,5,5),
(6,'PUBLIC_TRANSPORT',NOW()-INTERVAL '65 day',6,6,6),
(7,'CYCLE',NOW()-INTERVAL '60 day',7,7,7),
(8,'CARPOOL',NOW()-INTERVAL '55 day',8,8,8),
(9,'WALK',NOW()-INTERVAL '50 day',9,9,9),
(10,'PUBLIC_TRANSPORT',NOW()-INTERVAL '45 day',10,10,10),
(11,'CYCLE',NOW()-INTERVAL '40 day',11,11,11),
(12,'CARPOOL',NOW()-INTERVAL '35 day',12,12,12),
(13,'WALK',NOW()-INTERVAL '30 day',13,13,13),
(14,'PUBLIC_TRANSPORT',NOW()-INTERVAL '28 day',14,14,14),
(15,'CYCLE',NOW()-INTERVAL '26 day',15,15,15),
(16,'CARPOOL',NOW()-INTERVAL '24 day',16,16,16),
(17,'WALK',NOW()-INTERVAL '22 day',17,17,17),
(18,'PUBLIC_TRANSPORT',NOW()-INTERVAL '20 day',18,18,18),
(19,'CYCLE',NOW()-INTERVAL '18 day',19,19,19),
(20,'CARPOOL',NOW()-INTERVAL '16 day',20,20,20),
(21,'WALK',NOW()-INTERVAL '14 day',21,21,21),
(22,'PUBLIC_TRANSPORT',NOW()-INTERVAL '12 day',22,22,22),
(23,'CYCLE',NOW()-INTERVAL '10 day',23,23,23),
(24,'CARPOOL',NOW()-INTERVAL '8 day',24,24,24),
(25,'WALK',NOW()-INTERVAL '6 day',25,25,25),
(26,'PUBLIC_TRANSPORT',NOW()-INTERVAL '5 day',26,26,26),
(27,'CYCLE',NOW()-INTERVAL '4 day',27,27,27),
(28,'CARPOOL',NOW()-INTERVAL '3 day',28,28,28),
(29,'WALK',NOW()-INTERVAL '2 day',29,29,29),
(30,'PUBLIC_TRANSPORT',NOW()-INTERVAL '1 day',30,30,30);

INSERT INTO travel_group_members (user_id, travel_group_id, route_id) VALUES
(1,1,1),(2,1,1),(3,1,1),
(4,2,2),(5,2,2),
(6,3,3),(7,3,3),(8,3,3),
(9,4,4),(10,4,4),
(11,5,5),(12,5,5),(13,5,5),
(14,6,6),(15,6,6),
(16,7,7),(17,7,7),(18,7,7),
(19,8,8),(20,8,8),
(21,9,9),(22,9,9),(23,9,9),
(24,10,10),(25,10,10),
(26,11,11),(27,11,11),(28,11,11),
(29,12,12),(30,12,12),
(1,13,13),
(2,14,14),
(3,15,15),
(4,16,16),
(5,17,17),
(6,18,18),
(7,19,19),
(8,20,20),
(9,21,21),
(10,22,22),
(11,23,23),
(12,24,24),
(13,25,25),
(14,26,26),
(15,27,27),
(16,28,28),
(17,29,29),
(18,30,30);

SELECT setval('users_id_seq', 1000);
SELECT setval('routes_id_seq', 1000);
SELECT setval('activities_id_seq', 1000);
SELECT setval('travel_groups_id_seq', 1000);

UPDATE activities SET verified = false WHERE verified IS NULL;

ALTER TABLE activities ALTER COLUMN verified SET DEFAULT false;

ALTER TABLE activities ALTER COLUMN verified SET NOT NULL;