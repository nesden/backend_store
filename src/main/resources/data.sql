-- Create users table
CREATE TABLE users (
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(255),
    username VARCHAR(255),
    password VARCHAR(255) NOT NULL,
    role VARCHAR(255) DEFAULT 'USER',
    PRIMARY KEY (username)
);

INSERT INTO users (first_name, last_name, email, phone, address, username, password, role) VALUES
('Miki', 'Gabay', 'mikigabay@gmail.com', '0585236376', '45 Ben Eliezer St', 'mikigabay', '$2a$10$24P9JHWZJm8yRsJRpP4a.e11OvU9ynMvz6XAKJOrxl8Nhph7mojJ2', 'USER'), -- pass MikiG@23
('nes', 'denon', 'nesdenon@gmail.com', '0584466637', '127 nofHarim St', 'nesden', '$2a$10$K78Qy75RrDNQcAolPojuM.sI.otXpP23xhZYJ7p2fXrIMoI.k2ehO', 'ADMIN');-- pass Amitay@27


CREATE TABLE items (-- the list of items in the shop
    id INT AUTO_INCREMENT,
    name VARCHAR(255) UNIQUE NOT NULL,
    image VARCHAR(255) NOT NULL,
    price INT NOT NULL,
    amount INT NOT NULL,
    PRIMARY KEY (id)
);

INSERT INTO items (name,image, price,amount) VALUES
('goku poster','https://i.pinimg.com/736x/f1/50/68/f1506824eb8b77d75d3ae98c2557f617.jpg',30,3),
('basketball','https://upload.wikimedia.org/wikipedia/commons/7/7a/Basketball.png',20,10);



CREATE TABLE favorite_to_users (
    id INT AUTO_INCREMENT,
    item_id INT NOT NULL,
    user_username VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY(item_id) REFERENCES items(id),
    FOREIGN KEY(user_username) REFERENCES users(username)
);

--CREATE TABLE cart (-- needs to go
--    id INT AUTO_INCREMENT,
--    item_id INT NOT NULL,
--    amount INT NOT NULL,
--    user_username VARCHAR(255) NOT NULL,
--    price INT NOT NULL;
--    PRIMARY KEY (id),
--    FOREIGN KEY(item_id) REFERENCES items(id),
--    FOREIGN KEY(user_username) REFERENCES users(username)
--);

--cart info will insert to both order and order items
CREATE TABLE orders (
    id INT AUTO_INCREMENT,
    order_id INT ,-- will be for each user
    user_username VARCHAR(255) NOT NULL,
    order_date DATE NOT NULL DEFAULT CURRENT_DATE,
    order_shipping_address VARCHAR(255),
    order_status VARCHAR(255) DEFAULT 'TEMP',
    full_price INT NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY(user_username) REFERENCES users(username)
);

CREATE TABLE order_items (-- list of items in each order
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT,
    item_id INT,
    amount INT,
    price INT,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (item_id) REFERENCES items(id)
);




