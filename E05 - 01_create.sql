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