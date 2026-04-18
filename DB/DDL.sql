-- ============================================================
--  座位管理系統 DDL
--  資料庫: MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS seat_management
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE seat_management;

-- ------------------------------------------------------------
-- 樓層座位表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS Employee;
DROP TABLE IF EXISTS SeatingChart;

CREATE TABLE SeatingChart (
    FLOOR_SEAT_SEQ INT          NOT NULL AUTO_INCREMENT COMMENT '序號',
    FLOOR_NO       INT          NOT NULL                COMMENT '樓層編號',
    SEAT_NO        INT          NOT NULL                COMMENT '座位編號',
    CONSTRAINT pk_seating     PRIMARY KEY (FLOOR_SEAT_SEQ),
    CONSTRAINT uq_floor_seat  UNIQUE (FLOOR_NO, SEAT_NO)
) COMMENT = '樓層座位表';

-- ------------------------------------------------------------
-- 員工資料表
-- ------------------------------------------------------------
CREATE TABLE Employee (
    EMP_ID         CHAR(5)      NOT NULL COMMENT '員編 (固定5碼)',
    NAME           VARCHAR(50)  NOT NULL COMMENT '員工姓名',
    EMAIL          VARCHAR(100)          COMMENT '員工電子郵件',
    FLOOR_SEAT_SEQ INT                   COMMENT '座位資訊 (Foreign Key)',
    CONSTRAINT pk_employee     PRIMARY KEY (EMP_ID),
    CONSTRAINT uq_emp_seat     UNIQUE (FLOOR_SEAT_SEQ),           -- 一個座位只能一人
    CONSTRAINT fk_emp_seat     FOREIGN KEY (FLOOR_SEAT_SEQ)
        REFERENCES SeatingChart(FLOOR_SEAT_SEQ)
        ON UPDATE CASCADE ON DELETE SET NULL
) COMMENT = '員工資料';

-- ============================================================
--  Stored Procedures
-- ============================================================

DELIMITER $$

-- ------------------------------------------------------------
-- 查詢所有座位 (含員工資訊)
-- ------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_get_all_seats $$
CREATE PROCEDURE sp_get_all_seats()
BEGIN
    SELECT
        sc.FLOOR_SEAT_SEQ,
        sc.FLOOR_NO,
        sc.SEAT_NO,
        e.EMP_ID,
        e.NAME AS EMP_NAME
    FROM SeatingChart sc
    LEFT JOIN Employee e ON sc.FLOOR_SEAT_SEQ = e.FLOOR_SEAT_SEQ
    ORDER BY sc.FLOOR_NO, sc.SEAT_NO;
END $$

-- ------------------------------------------------------------
-- 查詢所有員工
-- ------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_get_all_employees $$
CREATE PROCEDURE sp_get_all_employees()
BEGIN
    SELECT
        EMP_ID,
        NAME,
        EMAIL,
        FLOOR_SEAT_SEQ
    FROM Employee
    ORDER BY EMP_ID;
END $$

-- ------------------------------------------------------------
-- 批次提交座位異動 (Transaction)
-- p_assignments: JSON 陣列，格式 [{"empId":"12345","floorSeatSeq":3}, ...]
--   空陣列 [] 代表全部清空
-- ------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_submit_seat_changes $$
CREATE PROCEDURE sp_submit_seat_changes(IN p_assignments JSON)
BEGIN
    DECLARE i        INT DEFAULT 0;
    DECLARE v_count  INT;
    DECLARE v_emp_id CHAR(5);
    DECLARE v_seq    INT;

    -- 任何 SQL 例外 → ROLLBACK 並重新拋出
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    -- Step 1: 清除全部員工的座位指派
    UPDATE Employee SET FLOOR_SEAT_SEQ = NULL;

    -- Step 2: 依傳入的 JSON 重新指派
    SET v_count = JSON_LENGTH(p_assignments);

    WHILE i < v_count DO
        SET v_emp_id = JSON_UNQUOTE(
            JSON_EXTRACT(p_assignments, CONCAT('$[', i, '].empId'))
        );
        SET v_seq = JSON_EXTRACT(
            p_assignments, CONCAT('$[', i, '].floorSeatSeq')
        );

        UPDATE Employee
        SET    FLOOR_SEAT_SEQ = v_seq
        WHERE  EMP_ID = v_emp_id;

        SET i = i + 1;
    END WHILE;

    COMMIT;
END $$

DELIMITER ;
