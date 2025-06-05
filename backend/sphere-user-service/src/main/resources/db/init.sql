CREATE DATABASE IF NOT EXISTS `sphere-user-service`;

CREATE USER IF NOT EXISTS 'application'@'localhost' IDENTIFIED BY 'password';

GRANT ALL PRIVILEGES ON `sphere-user-service`.* TO 'application'@'localhost';

FLUSH PRIVILEGES;
