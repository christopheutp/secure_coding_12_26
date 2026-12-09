CREATE TABLE evenement
(
    id            VARCHAR(20) PRIMARY KEY,
    titre         VARCHAR(120) NOT NULL,
    prix_centimes INT          NOT NULL CHECK (prix_centimes >= 0),
    places        INT          NOT NULL CHECK (places >= 0),
    publie        BOOLEAN      NOT NULL
);
CREATE TABLE reservation
(
    reference                VARCHAR(24) PRIMARY KEY,
    client                   VARCHAR(40)  NOT NULL,
    evenement_id             VARCHAR(20)  NOT NULL REFERENCES evenement (id),
    quantite                 INT          NOT NULL CHECK (quantite BETWEEN 1 AND 4),
    total_centimes           INT          NOT NULL CHECK (total_centimes >= 0),
    courriel                 VARCHAR(120) NOT NULL,
    statut                   VARCHAR(30)  NOT NULL,
    demandeur_remboursement  VARCHAR(40),
    validateur_remboursement VARCHAR(40)
);
