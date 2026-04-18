package com.example.seat.model.dto;

import lombok.Data;

/**
 * 座位資訊 DTO (座位 + 員工資料合併)
 * 對應 sp_get_all_seats 查詢結果
 */
@Data
public class SeatInfoDto {

    /** 座位序號 */
    private Integer floorSeatSeq;

    /** 樓層編號 */
    private Integer floorNo;

    /** 座位編號 */
    private Integer seatNo;

    /** 員編 (NULL = 空位) */
    private String empId;

    /** 員工姓名 */
    private String empName;

    /** 是否已被佔用 */
    public boolean isOccupied() {
        return empId != null && !empId.isBlank();
    }
}
