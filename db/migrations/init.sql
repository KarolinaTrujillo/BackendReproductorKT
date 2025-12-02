-- db/migrations/init.sql
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Function for updated_at trigger
CREATE OR REPLACE FUNCTION trigger_set_timestamp()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- ARTISTAS
CREATE TABLE IF NOT EXISTS artistas (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  name text NOT NULL,
  genre text,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TRIGGER artistas_set_timestamp
BEFORE UPDATE ON artistas
FOR EACH ROW
EXECUTE PROCEDURE trigger_set_timestamp();

-- ALBUMES
CREATE TABLE IF NOT EXISTS albumes (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  title text NOT NULL,
  release_year integer CHECK (release_year >= 1900),
  artist_id uuid NOT NULL,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT fk_album_artist FOREIGN KEY (artist_id)
    REFERENCES artistas (id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_albumes_artist_id ON albumes (artist_id);

CREATE TRIGGER albumes_set_timestamp
BEFORE UPDATE ON albumes
FOR EACH ROW
EXECUTE PROCEDURE trigger_set_timestamp();

-- TRACKS
CREATE TABLE IF NOT EXISTS tracks (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  title text NOT NULL,
  duration integer NOT NULL CHECK (duration > 0),
  album_id uuid NOT NULL,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT fk_track_album FOREIGN KEY (album_id)
    REFERENCES albumes (id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_tracks_album_id ON tracks (album_id);

CREATE TRIGGER tracks_set_timestamp
BEFORE UPDATE ON tracks
FOR EACH ROW
EXECUTE PROCEDURE trigger_set_timestamp();