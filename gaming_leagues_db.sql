
DROP TABLE IF EXISTS Matches CASCADE;
DROP TABLE IF EXISTS Team_Players CASCADE;
DROP TABLE IF EXISTS Leagues_Games CASCADE;
DROP TABLE IF EXISTS Players_Game_Ranking CASCADE;
DROP TABLE IF EXISTS Teams CASCADE;
DROP TABLE IF EXISTS Leagues CASCADE;
DROP TABLE IF EXISTS Games CASCADE;
DROP TABLE IF EXISTS Players CASCADE;



CREATE TABLE Players (
    player_id     SERIAL PRIMARY KEY,
    first_name    VARCHAR(50)  NOT NULL,
    last_name     VARCHAR(50)  NOT NULL,
    gender        CHAR(1)      NOT NULL DEFAULT 'O',
    address       VARCHAR(150),
    other_details TEXT         DEFAULT 'Sin detalles adicionales',
    CONSTRAINT chk_players_gender CHECK (gender IN ('M', 'F', 'O'))
);

CREATE TABLE Games (
    game_code        VARCHAR(15)  PRIMARY KEY,
    game_name        VARCHAR(100) NOT NULL UNIQUE,
    game_description TEXT,
    other_details    TEXT,
    CONSTRAINT chk_games_code_format
        CHECK (game_code = UPPER(game_code) AND LENGTH(TRIM(game_code)) >= 2)
);

CREATE TABLE Leagues (
    league_id      SERIAL PRIMARY KEY,
    league_name    VARCHAR(100) NOT NULL UNIQUE,
    league_details TEXT         DEFAULT 'Liga oficial de temporada'
);



CREATE TABLE Teams (
    team_id              SERIAL PRIMARY KEY,
    created_by_player_id INT,
    team_name            VARCHAR(80) NOT NULL UNIQUE,
    date_created         DATE        NOT NULL DEFAULT CURRENT_DATE,
    date_disbanded       DATE,
    other_details        TEXT,
    CONSTRAINT fk_teams_creator
        FOREIGN KEY (created_by_player_id)
        REFERENCES Players(player_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    CONSTRAINT chk_teams_dates
        CHECK (date_disbanded IS NULL OR date_disbanded >= date_created)
);

CREATE TABLE Players_Game_Ranking (
    player_id INT         NOT NULL,
    game_code VARCHAR(15) NOT NULL,
    ranking   INT         NOT NULL DEFAULT 1,
    PRIMARY KEY (player_id, game_code),
    CONSTRAINT fk_ranking_player
        FOREIGN KEY (player_id)
        REFERENCES Players(player_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_ranking_game
        FOREIGN KEY (game_code)
        REFERENCES Games(game_code)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_ranking_positive
        CHECK (ranking >= 1)
);

CREATE TABLE Leagues_Games (
    league_id INT         NOT NULL,
    game_code VARCHAR(15) NOT NULL,
    PRIMARY KEY (league_id, game_code),
    CONSTRAINT fk_lg_league
        FOREIGN KEY (league_id)
        REFERENCES Leagues(league_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_lg_game
        FOREIGN KEY (game_code)
        REFERENCES Games(game_code)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE Team_Players (
    team_id       INT  NOT NULL,
    player_id     INT  NOT NULL,
    date_from     DATE NOT NULL DEFAULT CURRENT_DATE,
    date_to       DATE,
    other_details TEXT,
    PRIMARY KEY (team_id, player_id, date_from),
    CONSTRAINT fk_tp_team
        FOREIGN KEY (team_id)
        REFERENCES Teams(team_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_tp_player
        FOREIGN KEY (player_id)
        REFERENCES Players(player_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_tp_dates
        CHECK (date_to IS NULL OR date_to >= date_from)
);

CREATE TABLE Matches (
    match_id      SERIAL PRIMARY KEY,
    game_code     VARCHAR(15) NOT NULL,
    player_1_id   INT         NOT NULL,
    player_2_id   INT         NOT NULL,
    match_date    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    result        VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    other_details TEXT,
    CONSTRAINT fk_matches_game
        FOREIGN KEY (game_code)
        REFERENCES Games(game_code)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_matches_player1
        FOREIGN KEY (player_1_id)
        REFERENCES Players(player_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_matches_player2
        FOREIGN KEY (player_2_id)
        REFERENCES Players(player_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_matches_distinct_players
        CHECK (player_1_id <> player_2_id),
    CONSTRAINT chk_matches_result
        CHECK (result IN ('Gana Jugador 1', 'Gana Jugador 2', 'Empate', 'Pendiente', 'Cancelado'))
);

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

-- ============================================================================
-- SECCIÓN 4: CONSULTA DE VERIFICACIÓN
-- ============================================================================
SELECT 
    m.match_id,
    g.game_name AS juego,
    p1.first_name || ' ' || p1.last_name AS jugador_1,
    p2.first_name || ' ' || p2.last_name AS jugador_2,
    m.result AS resultado,
    m.match_date AS fecha
FROM Matches m
JOIN Games g ON m.game_code = g.game_code
JOIN Players p1 ON m.player_1_id = p1.player_id
JOIN Players p2 ON m.player_2_id = p2.player_id
ORDER BY m.match_date;
