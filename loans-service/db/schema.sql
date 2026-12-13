
CREATE DATABASE IF NOT EXISTS loan_db;
USE loan_db;

CREATE TABLE IF NOT EXISTS borrow_requests (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    member_id     BIGINT      NOT NULL,
    book_copy_id  BIGINT      NOT NULL,
    book_id       BIGINT      NULL,
    request_date  DATETIME(6) NOT NULL,
    status        VARCHAR(20) NOT NULL,
    decision_by   BIGINT      NULL,
    decision_date DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_borrow_request_status
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')),
    INDEX idx_borrow_requests_member (member_id),
    INDEX idx_borrow_requests_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS loans (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    member_id           BIGINT      NOT NULL,
    book_copy_id        BIGINT      NOT NULL,
    book_id             BIGINT      NULL,
    borrow_request_id   BIGINT      NULL,
    borrow_date         DATE        NOT NULL,
    due_date            DATE        NOT NULL,
    return_date         DATE        NULL,
    return_confirmed_by BIGINT      NULL,
    status              VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY(borrow_request_id) REFERENCES borrow_requests(id),
    UNIQUE(borrow_request_id),
    CONSTRAINT chk_loan_status
        CHECK (status IN ('ACTIVE', 'RETURN_REQUESTED', 'RETURNED')),
    INDEX idx_loans_member (member_id),
    INDEX idx_loans_status_due (status, due_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS renewal_requests (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    loan_id       BIGINT      NOT NULL,
    member_id     BIGINT      NOT NULL,
    request_date  DATETIME(6) NOT NULL,
    status        VARCHAR(20) NOT NULL,
    decision_by   BIGINT      NULL,
    decision_date DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_renewal_loan FOREIGN KEY (loan_id) REFERENCES loans (id),
    CONSTRAINT chk_renewal_status
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    INDEX idx_renewal_member (member_id),
    INDEX idx_renewal_status (status)
) ENGINE=InnoDB;
