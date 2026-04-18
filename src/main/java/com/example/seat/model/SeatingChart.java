package com.example.seat.model;

import lombok.Data;

/**
 * 樓層座位表 Entity
 */
@Data
public class SeatingChart {

    /** 序號 (PK) */
    private Integer floorSeatSeq;

    /** 樓層編號 */
    private Integer floorNo;

    /** 座位編號 */
    private Integer seatNo;
}
