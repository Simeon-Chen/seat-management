package com.example.seat.model.dto;

import lombok.Data;

import java.util.List;

/**
 * 座位指派提交請求 DTO
 * 前端送出的 JSON Body 格式:
 * {
 *   "assignments": [
 *     { "empId": "12345", "floorSeatSeq": 3 },
 *     ...
 *   ]
 * }
 */
@Data
public class SeatAssignmentRequest {

    private List<Assignment> assignments;

    @Data
    public static class Assignment {
        /** 員編 */
        private String  empId;
        /** 座位序號 */
        private Integer floorSeatSeq;
    }
}
