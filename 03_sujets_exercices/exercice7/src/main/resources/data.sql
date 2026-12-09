INSERT INTO evenement
VALUES ('EV-100', 'Jazz du vendredi', 2500, 20, TRUE);
INSERT INTO evenement
VALUES ('EV-200', 'L''atelier des cordes', 1800, 12, TRUE);
INSERT INTO evenement
VALUES ('EV-300', 'Répétition privée', 4000, 8, FALSE);
INSERT INTO evenement
VALUES ('EV-400', 'Concert complet', 3200, 0, TRUE);
INSERT INTO reservation
VALUES ('RES-ALICE', 'alice', 'EV-100', 2, 5000, 'alice@example.invalid', 'CONFIRMEE', NULL, NULL);
INSERT INTO reservation
VALUES ('RES-BOB', 'bob', 'EV-200', 1, 1800, 'bob@example.invalid', 'CONFIRMEE', NULL, NULL);
