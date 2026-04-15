CREATE DATABASE IF NOT EXISTS moviebook;
USE moviebook;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  email VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS movies (
  id INT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  genre VARCHAR(100),
  duration_mins INT,
  language VARCHAR(50),
  description TEXT
);

INSERT INTO movies (title, genre, duration_mins, language, description) VALUES
('Dune: Part Two', 'Sci-Fi', 166, 'English', 'Paul Atreides unites with Chani and the Fremen while seeking revenge against those who destroyed his family.'),
('Oppenheimer', 'Biography', 180, 'English', 'The story of American scientist J. Robert Oppenheimer and his role in the development of the atomic bomb.'),
('12th Fail', 'Drama', 146, 'Hindi', 'Based on the real-life story of IPS officer Manoj Kumar Sharma.'),
('Kantara', 'Action', 150, 'Kannada', 'A tribal community protects their land and traditions.'),
('Interstellar', 'Sci-Fi', 169, 'English', 'Explorers travel through a wormhole in space in an attempt to ensure humanity''s survival.'),
('Barbie', 'Comedy', 114, 'English', 'Barbie suffers a crisis that leads her to question her world and her existence.'),
('Jawan', 'Action', 169, 'Hindi', 'A man seeks to correct societal wrongs while dealing with a personal vendetta.'),
('Leo', 'Action', 164, 'Tamil', 'A café owner in Kashmir is forced to confront his violent past.');
