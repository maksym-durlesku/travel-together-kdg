INSERT INTO users (id, first_name, last_name, email, user_role, original_id)
VALUES
    (1, 'Raoul', 'Van den Berge', 'raoul.vandenberge@kdg.be', 'ADMIN', 'GOOGLE-1'),
    (2, 'Alice', 'Smith', 'alice@example.com', 'USER', 'GOOGLE-2'),
    (3, 'Bob', 'Johnson', 'bob@example.com', 'USER', 'GOOGLE-3'),
    (4, 'Emma', 'Brown', 'emma@example.com', 'USER', 'GOOGLE-4'),
    (5, 'Liam', 'Davis', 'liam@example.com', 'USER', 'GOOGLE-5'),
    (6, 'Olivia', 'Miller', 'olivia@example.com', 'USER', 'GOOGLE-6'),
    (7, 'Noah', 'Wilson', 'noah@example.com', 'USER', 'GOOGLE-7'),
    (8, 'Ava', 'Moore', 'ava@example.com', 'USER', 'GOOGLE-8'),
    (9, 'Lucas', 'Taylor', 'lucas@example.com', 'USER', 'GOOGLE-9'),
    (10, 'Sophia', 'Anderson', 'sophia@example.com', 'USER', 'GOOGLE-10');


INSERT INTO locations (id,x,y) VALUES
(1,51.2194,4.4025),
(2,50.8503,4.3517),
(3,51.0543,3.7174),
(4,50.8798,4.7005),
(5,51.0259,4.4775),
(6,50.9375,6.9603),
(7,52.3676,4.9041),
(8,48.8566,2.3522),
(9,51.5074,-0.1278),
(10,52.5200,13.4050);


INSERT INTO routes (id,baseline_emission,actual_emission) VALUES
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


INSERT INTO activities (id,title,description,location_id,start_time,end_time,verified,created_at,creator_id) VALUES
(1,'University Event','Travel together to university',1,NOW(),NOW()+INTERVAL '2 hour',true,NOW(),1),
(2,'City Trip','Trip to Brussels',2,NOW(),NOW()+INTERVAL '3 hour',false,NOW(),2),
(3,'Museum Visit','Visit museum together',3,NOW(),NOW()+INTERVAL '2 hour',true,NOW(),3),
(4,'Study Session','Study at library',4,NOW(),NOW()+INTERVAL '4 hour',false,NOW(),4),
(5,'Bike Ride','Cycling in park',5,NOW(),NOW()+INTERVAL '1 hour',true,NOW(),5),
(6,'Coffee Meetup','Morning coffee',6,NOW(),NOW()+INTERVAL '1 hour',false,NOW(),6),
(7,'Shopping Trip','Shopping in city',7,NOW(),NOW()+INTERVAL '3 hour',true,NOW(),7),
(8,'Tech Meetup','Tech event',8,NOW(),NOW()+INTERVAL '2 hour',true,NOW(),8),
(9,'Music Festival','Festival visit',9,NOW(),NOW()+INTERVAL '6 hour',false,NOW(),9),
(10,'Startup Meetup','Startup networking',10,NOW(),NOW()+INTERVAL '2 hour',true,NOW(),10),
(11,'Football Match','Watch football together',1,NOW(),NOW()+INTERVAL '2 hour',false,NOW(),2),
(12,'Gaming Night','Play games',2,NOW(),NOW()+INTERVAL '4 hour',true,NOW(),3),
(13,'Cinema Trip','Go to cinema',3,NOW(),NOW()+INTERVAL '3 hour',false,NOW(),4),
(14,'Coding Session','Coding together',4,NOW(),NOW()+INTERVAL '3 hour',true,NOW(),5),
(15,'Hiking','Nature hiking',5,NOW(),NOW()+INTERVAL '5 hour',true,NOW(),6),
(16,'Art Exhibition','Modern art exhibition',6,NOW(),NOW()+INTERVAL '2 hour',false,NOW(),7),
(17,'Library Study','Group study',7,NOW(),NOW()+INTERVAL '4 hour',true,NOW(),8),
(18,'Board Games','Play board games',8,NOW(),NOW()+INTERVAL '3 hour',false,NOW(),9),
(19,'Networking','Professional networking',9,NOW(),NOW()+INTERVAL '2 hour',true,NOW(),10),
(20,'City Walk','Walk through city',10,NOW(),NOW()+INTERVAL '2 hour',false,NOW(),1);


INSERT INTO travel_groups (id,transport_type,created_at,activity_id,route_id,creator_id) VALUES
(1,'WALK',NOW(),1,1,1),
(2,'PUBLIC_TRANSPORT',NOW(),2,2,2),
(3,'CYCLE',NOW(),3,3,3),
(4,'CARPOOL',NOW(),4,4,4),
(5,'WALK',NOW(),5,5,5),
(6,'PUBLIC_TRANSPORT',NOW(),6,6,6),
(7,'CYCLE',NOW(),7,7,7),
(8,'CARPOOL',NOW(),8,8,8),
(9,'WALK',NOW(),9,9,9),
(10,'PUBLIC_TRANSPORT',NOW(),10,10,10),
(11,'CYCLE',NOW(),11,11,1),
(12,'CARPOOL',NOW(),12,12,2),
(13,'WALK',NOW(),13,13,3),
(14,'PUBLIC_TRANSPORT',NOW(),14,14,4),
(15,'CYCLE',NOW(),15,15,5),
(16,'CARPOOL',NOW(),16,16,6),
(17,'WALK',NOW(),17,17,7),
(18,'PUBLIC_TRANSPORT',NOW(),18,18,8),
(19,'CYCLE',NOW(),19,19,9),
(20,'CARPOOL',NOW(),20,20,10);


INSERT INTO travel_group_members (id,user_id,travel_group_id,route_id) VALUES
(1,1,1,1),
(2,2,2,2),
(3,3,3,3),
(4,4,4,4),
(5,5,5,5),
(6,6,6,6),
(7,7,7,7),
(8,8,8,8),
(9,9,9,9),
(10,10,10,10),
(11,1,11,11),
(12,2,12,12),
(13,3,13,13),
(14,4,14,14),
(15,5,15,15),
(16,6,16,16),
(17,7,17,17),
(18,8,18,18),
(19,9,19,19),
(20,10,20,20);

ALTER TABLE users ALTER COLUMN id RESTART WITH 11;
ALTER TABLE locations ALTER COLUMN id RESTART WITH 11;
ALTER TABLE routes ALTER COLUMN id RESTART WITH 21;
ALTER TABLE activities ALTER COLUMN id RESTART WITH 21;
ALTER TABLE travel_groups ALTER COLUMN id RESTART WITH 21;
ALTER TABLE travel_group_members ALTER COLUMN id RESTART WITH 21;