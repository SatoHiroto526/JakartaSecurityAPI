CREATE TABLE jakartaee.user(
    id INTEGER NOT NULL,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(200) NOT NULL,
    role VARCHAR(10) NOT NULL,
    PRIMARY KEY(id)
);

BEGIN;
INSERT INTO jakartaee.user(id, username, password, role) VALUES(1, 'admin', 'adminpassword', 'admin');
INSERT INTO jakartaee.user(id, username, password, role) VALUES(2, 'user', 'userpassword', 'user');
COMMIT;