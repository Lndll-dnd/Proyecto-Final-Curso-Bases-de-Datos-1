-- DATOS DE MUESTRA

-- 1. Jugadores (IDs generados: 1 al 5)
INSERT INTO Players (first_name, last_name, gender, address, other_details) VALUES
('Carlos', 'Mendoza', 'M', 'Av. Reforma 120, Hermosillo', 'Capitán veterano de FPS'),
('Valeria', 'Ríos', 'F', 'Calle Juárez 45, Guadalajara', 'Especialista en estrategia'),
('Diego', 'Salazar', 'M', 'Blvd. Kino 890, Hermosillo', 'Jugador competitivo desde 2022'),
('Sofía', 'Navarro', 'F', 'Av. Insurgentes 310, CDMX', 'Analista y jugadora soporte'),
('Alex', 'Torres', 'O', 'Calle Hidalgo 77, Monterrey', 'Jugador revelación de temporada');

-- 2. Videojuegos
INSERT INTO Games (game_code, game_name, game_description, other_details) VALUES
('VAL', 'Valorant', 'Shooter táctico 5v5 basado en personajes y habilidades', 'Servidor Latinoamérica Norte'),
('CS2', 'Counter-Strike 2', 'Shooter competitivo en primera persona por rondas', 'Formato MR12 oficial'),
('LOL', 'League of Legends', 'MOBA competitivo de estrategia por equipos', 'Grieta del Invocador'),
('RL', 'Rocket League', 'Fútbol arcade con vehículos propulsados por cohetes', 'Modalidad 1v1 y 3v3');

-- 3. Ligas (IDs generados: 1 al 3)
INSERT INTO Leagues (league_name, league_details) VALUES
('Liga Norte Apertura 2026', 'Torneo regional de shooters tácticos'),
('Copa Universitaria MOBA', 'Competencia interuniversitaria de estrategia'),
('Grand Prix Vehicular', 'Circuito rápido de partidos 1v1');

-- 4. Equipos (IDs generados: 1 al 3)
INSERT INTO Teams (created_by_player_id, team_name, date_created, date_disbanded, other_details) VALUES
(1, 'Sonora Vipers', '2025-01-10', NULL, 'Equipo activo de primera división'),
(2, 'Jalisco Titans', '2025-02-01', NULL, 'Escuadra multijuego'),
(4, 'Legacy Squad', '2024-05-15', '2025-12-20', 'Equipo disuelto tras cierre de temporada');

-- 5. Clasificación de Jugadores por Juego
INSERT INTO Players_Game_Ranking (player_id, game_code, ranking) VALUES
(1, 'VAL', 1),
(2, 'VAL', 2),
(1, 'CS2', 2),
(4, 'CS2', 1),
(3, 'LOL', 1),
(5, 'RL', 1);

-- 6. Juegos asociados a Ligas
INSERT INTO Leagues_Games (league_id, game_code) VALUES
(1, 'VAL'),
(1, 'CS2'),
(2, 'LOL'),
(3, 'RL');

-- 7. Historial de Jugadores en Equipos
INSERT INTO Team_Players (team_id, player_id, date_from, date_to, other_details) VALUES
(1, 1, '2025-01-10', NULL, 'Fundador y capitán actual'),
(1, 2, '2025-01-15', '2025-06-30', 'Transferida posteriormente a Jalisco Titans'),
(2, 2, '2025-07-01', NULL, 'Capitán tras transferencia'),
(2, 3, '2025-02-05', NULL, 'Titular en línea central'),
(3, 4, '2024-05-15', '2025-12-20', 'Miembro hasta la disolución del equipo'),
(1, 5, '2026-01-12', NULL, 'Nuevo refuerzo de temporada');

-- 8. Partidas (Matches)
INSERT INTO Matches (game_code, player_1_id, player_2_id, match_date, result, other_details) VALUES
('VAL', 1, 2, '2026-10-12 18:00:00', 'Gana Jugador 1', 'Marcador 13-10 en mapa Ascent'),
('CS2', 4, 1, '2026-10-18 20:30:00', 'Gana Jugador 1', 'Victoria en tiempo extra 16-14'),
('LOL', 3, 5, '2026-10-25 17:00:00', 'Empate', 'Serie de exhibición 1-1'),
('RL',  5, 4, '2026-11-02 19:15:00', 'Gana Jugador 1', 'Partido de liga 4-2'),
('VAL', 2, 3, '2026-11-20 21:00:00', 'Pendiente', 'Jornada 5 programada');
