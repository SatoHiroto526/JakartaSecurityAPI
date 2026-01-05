CREATE TABLE jakartaee.user(
    id INTEGER NOT NULL,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(200) NOT NULL,
    role VARCHAR(10) NOT NULL,
    PRIMARY KEY(id)
);

BEGIN;
TRUNCATE TABLE jakartaee.user;
INSERT INTO jakartaee.user(id, username, password, role) VALUES(1, 'admin', 'PBKDF2WithHmacSHA512:3072:2HGLSDAMeF5Q/w4McDkDcNBTkvq/+cidxaVK91h6GyZ5ef6CJJ5lIOrxwVbKwNjLfC82Ix5GTlFmnnfr80FZuQ==:29lV51ZypMIUoBxKscRChy6nJvVnQfGRYWxp+GzZWC8=', 'admin');
INSERT INTO jakartaee.user(id, username, password, role) VALUES(2, 'user', 'PBKDF2WithHmacSHA512:3072:lL1WOHhks6f/DDbL3stq1+YX/7DrZru4pMLuvPcxQO5/PEwr4AbUwGctwISwS8rowRIFU8ARQq3r+VqXyTX2Ow==:oESU7suFvkruiwxxff1NZWk+Mk2s8b7rhIT8jCbtWnY=', 'user');
COMMIT;