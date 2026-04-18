package com.example.seat.model;

import lombok.Data;

/**
 * 員工資料 Entity
 */
@Data
public class Employee {

    /** 員編 (固定 5 碼) */
    private String  empId;

    /** 員工姓名 */
    private String  name;

    /** 員工電子郵件 */
    private String  email;

    /** 座位序號 (Foreign Key → SeatingChart) */
    private Integer floorSeatSeq;
}
