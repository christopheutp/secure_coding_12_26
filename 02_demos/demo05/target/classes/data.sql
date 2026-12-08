INSERT INTO product VALUES (1,'Clavier',49.90,TRUE),(2,'Souris',19.90,TRUE),(3,'Prototype confidentiel',999.00,FALSE);
INSERT INTO product_vulnerable SELECT * FROM product;
INSERT INTO product_secure SELECT * FROM product;
