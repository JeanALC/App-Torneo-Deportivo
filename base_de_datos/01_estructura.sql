-- Esquema de las tablas de la aplicación, versión 6.
-- Para una base de práctica fuera de la app. Room administra su propia base en Android.
PRAGMA foreign_keys = ON;
BEGIN;

CREATE TABLE IF NOT EXISTS `jugadores` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT, `correo` TEXT, `posicion` TEXT, `capitan` INTEGER NOT NULL, `disponible` INTEGER NOT NULL);

CREATE TABLE IF NOT EXISTS `torneos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT, `deporte` TEXT, `modalidad` TEXT, `formato` TEXT, `fechaInicio` TEXT, `maxParticipantes` INTEGER NOT NULL);

CREATE TABLE IF NOT EXISTS `inscripciones` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `torneoId` INTEGER NOT NULL, `jugadorId` INTEGER NOT NULL);

CREATE TABLE IF NOT EXISTS `partidos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `torneoId` INTEGER NOT NULL, `jugador1Id` INTEGER NOT NULL, `jugador2Id` INTEGER NOT NULL, `fecha` TEXT, `hora` TEXT, `estado` TEXT, `equipo1Id` INTEGER, `equipo2Id` INTEGER, `marcador1` INTEGER, `marcador2` INTEGER, `avisoEnviado` INTEGER);

CREATE TABLE IF NOT EXISTS `equipos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT);

CREATE TABLE IF NOT EXISTS `integrantes` (`equipoId` INTEGER NOT NULL, `jugadorId` INTEGER NOT NULL, PRIMARY KEY(`equipoId`, `jugadorId`), FOREIGN KEY(`equipoId`) REFERENCES `equipos`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION , FOREIGN KEY(`jugadorId`) REFERENCES `jugadores`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION );

CREATE INDEX IF NOT EXISTS `index_integrantes_jugadorId` ON `integrantes` (`jugadorId`);

CREATE TABLE IF NOT EXISTS `inscripciones_equipos` (`torneoId` INTEGER NOT NULL, `equipoId` INTEGER NOT NULL, PRIMARY KEY(`torneoId`, `equipoId`), FOREIGN KEY(`torneoId`) REFERENCES `torneos`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION , FOREIGN KEY(`equipoId`) REFERENCES `equipos`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION );

CREATE INDEX IF NOT EXISTS `index_inscripciones_equipos_equipoId` ON `inscripciones_equipos` (`equipoId`);
COMMIT;
