CREATE TABLE product (id INTEGER PRIMARY KEY, name VARCHAR(100), price DECIMAL(10,2), published BOOLEAN);
CREATE TABLE product_vulnerable AS SELECT * FROM product;
CREATE TABLE product_secure AS SELECT * FROM product;
