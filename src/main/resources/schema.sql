CREATE TABLE IF NOT EXISTS player
(
    id
    INTEGER
    PRIMARY
    KEY,
    name
    TEXT
    NOT
    NULL,
    coins
    INTEGER
    NOT
    NULL
    DEFAULT
    0
    CHECK
(
    coins
    >=
    0
),experience INTEGER NOT NULL DEFAULT 0);
CREATE TABLE IF NOT EXISTS cue
(
    id
    INTEGER
    PRIMARY
    KEY,
    name
    TEXT
    NOT
    NULL
    UNIQUE,
    color
    TEXT
    NOT
    NULL,
    price
    INTEGER
    NOT
    NULL
    CHECK
(
    price
    >=
    0
));
CREATE TABLE IF NOT EXISTS owned_cue
(
    player_id
    INTEGER
    NOT
    NULL
    REFERENCES
    player
(
    id
) ON DELETE CASCADE,cue_id INTEGER NOT NULL REFERENCES cue
(
    id
)
  ON DELETE CASCADE, PRIMARY KEY
(
    player_id,
    cue_id
));
CREATE TABLE IF NOT EXISTS game_result
(
    id
    INTEGER
    PRIMARY
    KEY,
    player_id
    INTEGER
    NOT
    NULL
    REFERENCES
    player
(
    id
) ON DELETE CASCADE,mode TEXT NOT NULL,won INTEGER NOT NULL CHECK
(
    won
    IN
(
    0,
    1
)),shots INTEGER NOT NULL,played_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP);
CREATE TABLE IF NOT EXISTS settings
(
    id
    INTEGER
    PRIMARY
    KEY
    CHECK
(
    id=
    1
),animations INTEGER NOT NULL DEFAULT 1,sound INTEGER NOT NULL DEFAULT 1);
INSERT
OR IGNORE INTO cue(id,name,color,price) VALUES(1,'Classic','#d7b17a',0); INSERT
OR IGNORE INTO cue(id,name,color,price) VALUES(2,'Ocean','#38a6d8',250); INSERT
OR IGNORE INTO cue(id,name,color,price) VALUES(3,'Royal','#d8b63d',500); INSERT
OR IGNORE INTO settings(id) VALUES(1);