-- Datos ficticios para la demostración. Ejecutar una vez en una base de práctica vacía.
PRAGMA foreign_keys = ON;
BEGIN;
INSERT INTO jugadores (id,nombre,correo,posicion,capitan,disponible) VALUES
(1,'Alex de Prueba','','',0,1),(2,'Valeria de Prueba','','',0,1),
(3,'Mateo de Prueba','','',0,1),(4,'Lucía de Prueba','','',0,1),
(5,'Daniel de Prueba','','',0,1),(6,'Sofía de Prueba','','',0,1);
INSERT INTO equipos (id,nombre) VALUES (1,'AC Milan'),(2,'Bayern Múnich'),(3,'Liverpool');
INSERT INTO integrantes (equipoId,jugadorId) VALUES (1,1),(1,2),(2,3),(2,4),(3,5),(3,6);
INSERT INTO torneos (id,nombre,deporte,modalidad,formato,fechaInicio,maxParticipantes) VALUES
(1,'Copa de la Amistad','Fútbol','Equipos','Todos contra todos',date('now','localtime','-1 day'),4),
(2,'Copa Interbarrios','Fútbol','Individual','Todos contra todos',date('now','localtime','-1 day'),4);
INSERT INTO inscripciones_equipos (torneoId,equipoId) VALUES (1,1),(1,2),(1,3);
INSERT INTO inscripciones (torneoId,jugadorId) VALUES (2,1),(2,3);
INSERT INTO partidos
(id,torneoId,jugador1Id,jugador2Id,fecha,hora,estado,equipo1Id,equipo2Id,marcador1,marcador2) VALUES
(1,1,0,0,date('now','localtime'),'16:00','Finalizado',1,2,2,1),
(2,1,0,0,date('now','localtime','+1 day'),'17:00','Programado',2,3,NULL,NULL),
(3,2,1,3,date('now','localtime','+1 day'),'18:00','Programado',NULL,NULL,NULL,NULL);
COMMIT;
