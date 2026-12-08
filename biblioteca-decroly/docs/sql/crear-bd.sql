CREATE DATABASE IF NOT EXISTS biblioteca;

CREATE USER IF NOT EXISTS 'biblioteca'@'localhost'
IDENTIFIED BY 'biblioteca';

GRANT ALL PRIVILEGES ON biblioteca.*
TO 'biblioteca'@'localhost';

FLUSH PRIVILEGES;