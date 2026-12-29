CREATE TABLE ortschaft (
                           id BIGSERIAL PRIMARY KEY,
                           ortschaftsname VARCHAR(255) NOT NULL,
                           plz4 VARCHAR(4) NOT NULL,
                           zusatzziffer INTEGER NOT NULL,
                           zip_id INTEGER NOT NULL,
                           bfs_nr INTEGER NOT NULL,
                           adressenanteil VARCHAR(20),
                           ostkoordinate DECIMAL(14,10) NOT NULL,
                           nordkoordinate DECIMAL(14,10) NOT NULL,
                           gueltig_ab DATE NOT NULL,
                           CONSTRAINT fk_ortschaft_gemeinde
                               FOREIGN KEY (bfs_nr) REFERENCES gemeinde(bfs_nr)
);