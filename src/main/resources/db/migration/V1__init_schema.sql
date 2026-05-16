-- ═══════════════════════════════════════════════════════════════════
-- V1 — Schema inicial del microservicio ms-usuarios
-- Migración gestionada por Flyway — NO modificar una vez ejecutada.
-- Para cambios, crear V2__descripcion.sql
-- ═══════════════════════════════════════════════════════════════════

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
SET time_zone = "+00:00";

-- ── Tabla de tipos de usuario (catálogo) ────────────────────────────
CREATE TABLE IF NOT EXISTS `USR_TIPO_USUARIO` (
    `ID`   INT          NOT NULL AUTO_INCREMENT,
    `TIPO` VARCHAR(80)  NOT NULL,
    PRIMARY KEY (`ID`),
    UNIQUE KEY `UK_TIPO` (`TIPO`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Datos seed — tipos base del sistema
INSERT INTO `USR_TIPO_USUARIO` (`ID`, `TIPO`) VALUES
(1, 'ADMIN'),
(2, 'EMPLEADO');

-- ── Tabla de clientes ────────────────────────────────────────────────
-- NOTA: MAX_CTA_CTE y SALDO_CTA_CTE usan DECIMAL(18,2), no DOUBLE.
-- DOUBLE tiene imprecisión en punto flotante — nunca usarlo para dinero.
CREATE TABLE IF NOT EXISTS `USR_CLIENTES` (
    `ID`                 INT             NOT NULL AUTO_INCREMENT,
    `RAZON_SOCIAL`       VARCHAR(250)    NOT NULL,
    `CUIT`               VARCHAR(11)     NOT NULL,
    `CORREO_ELECTRONICO` VARCHAR(255)    NOT NULL,
    `MAX_CTA_CTE`        DECIMAL(18, 2)  NOT NULL DEFAULT 0.00,
    `SALDO_CTA_CTE`      DECIMAL(18, 2)  NOT NULL DEFAULT 0.00,
    `HABILITADO_ONLINE`  TINYINT(1)      NOT NULL DEFAULT 0,
    PRIMARY KEY (`ID`),
    UNIQUE KEY `UK_CUIT` (`CUIT`),
    UNIQUE KEY `UK_CLIENTE_CORREO` (`CORREO_ELECTRONICO`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ── Tabla de usuarios ────────────────────────────────────────────────
-- IMPORTANTE: La columna PASSWORD almacena el hash BCrypt (no texto plano).
CREATE TABLE IF NOT EXISTS `USR_USUARIOS` (
    `ID`                  INT          NOT NULL AUTO_INCREMENT,
    `USER_NAME`           VARCHAR(80)  NOT NULL,
    `PASSWORD`            VARCHAR(255) NOT NULL COMMENT 'Hash BCrypt — NUNCA texto plano',
    `CORREO_ELECTRONICO`  VARCHAR(255) NOT NULL,
    `ID_CLIENTE`          INT          NOT NULL,
    `ID_TIPO_USUARIO`     INT          NOT NULL,
    PRIMARY KEY (`ID`),
    UNIQUE KEY `UK_USERNAME` (`USER_NAME`),
    UNIQUE KEY `UK_USUARIO_CORREO` (`CORREO_ELECTRONICO`),
    CONSTRAINT `FK_CLIENTE`
        FOREIGN KEY (`ID_CLIENTE`) REFERENCES `USR_CLIENTES` (`ID`)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `FK_TIPO_USUARIO`
        FOREIGN KEY (`ID_TIPO_USUARIO`) REFERENCES `USR_TIPO_USUARIO` (`ID`)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
