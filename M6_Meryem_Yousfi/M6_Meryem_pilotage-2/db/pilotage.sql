CREATE TABLE IF NOT EXISTS charge (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    libelle     VARCHAR(150)  NOT NULL,
    categorie   VARCHAR(80)   NOT NULL,
    montant     DECIMAL(10,2) NOT NULL CHECK (montant > 0),
    date_charge DATE          NOT NULL,
    INDEX idx_charge_date (date_charge)
);
