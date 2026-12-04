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
