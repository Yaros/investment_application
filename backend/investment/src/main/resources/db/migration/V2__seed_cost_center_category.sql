INSERT INTO category (id, name) VALUES ('01a270de-fb69-756a-9ae6-ccc48ea13e35', 'IT');
INSERT INTO category (id, name) VALUES ('01a270de-fb69-756a-9ae6-d02786550d82', 'Marketing');
INSERT INTO category (id, name) VALUES ('01a270de-fb69-756a-9ae6-d5c139f8bac5', 'Operations');

INSERT INTO cost_center (id, name, category_id) VALUES ('01a270de-fb69-756a-9ae6-da92c2608cfb', 'Infrastructure', '01a270de-fb69-756a-9ae6-ccc48ea13e35');
INSERT INTO cost_center (id, name, category_id) VALUES ('01a270de-fb69-756a-9ae6-dc132a4720c7', 'Software', '01a270de-fb69-756a-9ae6-ccc48ea13e35');
INSERT INTO cost_center (id, name, category_id) VALUES ('01a270de-fb69-756a-9ae6-e1200706bb11', 'Hardware', '01a270de-fb69-756a-9ae6-ccc48ea13e35');

INSERT INTO cost_center (id, name, category_id) VALUES ('01a270de-fb69-756a-9ae6-e742aed32be0', 'Advertising', '01a270de-fb69-756a-9ae6-d02786550d82');
INSERT INTO cost_center (id, name, category_id) VALUES ('01a270de-fb69-756a-9ae6-e9a7d8149d10', 'Events', '01a270de-fb69-756a-9ae6-d02786550d82');

INSERT INTO cost_center (id, name, category_id) VALUES ('01a270de-fb69-756a-9ae6-ef8a1433b428', 'Office', '01a270de-fb69-756a-9ae6-d5c139f8bac5');
INSERT INTO cost_center (id, name, category_id) VALUES ('01a270de-fb69-756a-9ae6-f22c962d0018', 'Logistics', '01a270de-fb69-756a-9ae6-d5c139f8bac5');
