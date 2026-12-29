CREATE TABLE building_address (
                                  id BIGSERIAL PRIMARY KEY,
                                  egaid INTEGER,
                                  street VARCHAR(255),
                                  house_number VARCHAR(255),
                                  zip_code VARCHAR(255),
                                  city VARCHAR(255),
                                  canton VARCHAR(255),
                                  bfs_nr INTEGER
);
