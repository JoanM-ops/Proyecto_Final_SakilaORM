-- Parche opcional (la aplicación también lo aplica desde: Utilidades > Preparar borrado lógico).
-- Agrega la columna active a las tablas de Sakila que no la tienen, para que DELETE = marcar inactivo.
USE sakila;
ALTER TABLE actor         ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE address       ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE category      ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE city          ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE country       ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE film          ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE film_actor    ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE film_category ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE inventory     ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE language      ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE payment       ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE rental        ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
ALTER TABLE store         ADD COLUMN active TINYINT(1) NOT NULL DEFAULT 1;
-- customer y staff ya traen la columna active; film_text la mantienen triggers.
