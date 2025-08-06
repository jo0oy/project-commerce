USE point_db;

CREATE TABLE IF NOT EXISTS point_balance (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    balance INT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    PRIMARY KEY (id)
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS point (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    amount INT NOT NULL ,
    type varchar(20) NOT NULL,
    description varchar(100),
    balance_snapshot INT NOT NULL,
    point_balance_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    PRIMARY KEY (id),
    FOREIGN KEY (point_balance_id) REFERENCES point_balance(id)
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS daily_point_report (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    report_date DATE,
    earned_amount INT,
    used_amount INT,
    cancelled_amount INT,
    net_amount INT,
    PRIMARY KEY (id)
) ENGINE=InnoDB;
