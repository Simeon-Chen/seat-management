package com.example.seat.service;

import com.example.seat.model.dto.SeatAssignmentRequest;
import com.example.seat.model.dto.SeatInfoDto;

import java.util.List;

/**
 * 座位管理業務層介面
 */
public interface SeatService {

    /**
     * 取得所有座位資訊 (含員工指派狀態)
     */
    List<SeatInfoDto> getAllSeats();

    /**
     * 批次提交座位異動
     *
     * @param request 前端送來的指派清單
     */
    void submitSeatChanges(SeatAssignmentRequest request);
}
