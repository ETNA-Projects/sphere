CREATE DATABASE IF NOT EXISTS quest_web;

CREATE USER IF NOT EXISTS 'application'@'localhost' IDENTIFIED BY 'password';

GRANT ALL PRIVILEGES ON quest_web.* TO 'application'@'localhost';

FLUSH PRIVILEGES;
