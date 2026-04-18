package com.example.seat.controller;

import com.example.seat.common.ApiResponse;
import com.example.seat.model.dto.SeatAssignmentRequest;
import com.example.seat.model.dto.SeatInfoDto;
import com.example.seat.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 座位管理 REST Controller
 * Base URL: /api/seats
 */
@RestController
@RequestMapping("/api/seats")
public class SeatController {

    @Autowired
    private SeatService seatService;

    /**
     * GET /api/seats
     * 取得所有座位狀態 (含員工指派資訊)
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<SeatInfoDto>>> getAllSeats() {
        List<SeatInfoDto> seats = seatService.getAllSeats();
        return ResponseEntity.ok(ApiResponse.ok(seats));
    }

    /**
     * POST /api/seats/submit
     * 批次提交座位指派異動
     *
     * Request Body:
     * {
     *   "assignments": [
     *     { "empId": "12006", "floorSeatSeq": 3 }
     *   ]
     * }
     */
    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<Void>> submitSeatChanges(
            @RequestBody SeatAssignmentRequest request) {

        if (request == null || request.getAssignments() == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("請求資料不得為空"));
        }

        try {
            seatService.submitSeatChanges(request);
            return ResponseEntity.ok(ApiResponse.ok());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("座位更新失敗：" + e.getMessage()));
        }
    }
}
