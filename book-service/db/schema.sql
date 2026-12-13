-- Book Service schema (MySQL 8). Matches the JPA entities Book and BookCopy (class diagram CD-02).
CREATE DATABASE IF NOT EXISTS book_db;
USE book_db;

CREATE TABLE IF NOT EXISTS books (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    title       VARCHAR(200)  NOT NULL,
    author      VARCHAR(150)  NOT NULL,
    isbn        VARCHAR(20)   NOT NULL,
    category    VARCHAR(100)  NOT NULL,
    description VARCHAR(1000) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_book_isbn UNIQUE (isbn)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS book_copies (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    book_id        BIGINT       NOT NULL,
    barcode        VARCHAR(50)  NOT NULL,
    copy_status    VARCHAR(20)  NOT NULL,
    shelf_location VARCHAR(100) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_copy_book FOREIGN KEY (book_id) REFERENCES books (id),
    CONSTRAINT uq_copy_barcode UNIQUE (barcode),
    CONSTRAINT chk_copy_status CHECK (copy_status IN ('AVAILABLE', 'BORROWED')),
    INDEX idx_copy_book_status (book_id, copy_status)
) ENGINE=InnoDB;
