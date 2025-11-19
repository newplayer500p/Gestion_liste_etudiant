CREATE DATABASE IF NOT EXISTS javafxdb;
USE javafxdb;


CREATE TABLE IF NOT EXISTS etudiants (
  numero_inscription VARCHAR(20) PRIMARY KEY,
  nom VARCHAR(50) NOT NULL,
  prenom VARCHAR(50) NOT NULL,
  date_naissance DATE,
  niveau VARCHAR(30),
  numero_tel VARCHAR(30),
  sexe VARCHAR(10)
);