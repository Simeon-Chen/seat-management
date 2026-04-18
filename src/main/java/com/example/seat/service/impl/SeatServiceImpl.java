package com.example.seat.service.impl;

import com.example.seat.dao.SeatDao;
import com.example.seat.model.dto.SeatAssignmentRequest;
import com.example.seat.model.dto.SeatInfoDto;
import com.example.seat.service.SeatService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 座位管理業務層實作
 */
@Service
public class SeatServiceImpl implements SeatService {

    @Autowired
    private SeatDao seatDao;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public List<SeatInfoDto> getAllSeats() {
        return seatDao.getAllSeats();
    }

    /**
     * 批次提交座位異動
     * Transaction 由 Stored Procedure 內部管理 (START TRANSACTION / COMMIT / ROLLBACK)
     * 此處 @Transactional 作為外層保護，確保 SP 呼叫本身的連線一致性
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitSeatChanges(SeatAssignmentRequest request) {
        // 驗證: 每位員工只能佔用一個座位 (前端應已保障，後端再次確認)
        long distinctEmployees = request.getAssignments().stream()
                .map(SeatAssignmentRequest.Assignment::getEmpId)
                .distinct()
                .count();

        if (distinctEmployees != request.getAssignments().size()) {
            throw new IllegalArgumentException("每位員工只能佔用一個座位");
        }

        // 序列化為 JSON 傳入 Stored Procedure
        String json;
        try {
            json = objectMapper.writeValueAsString(request.getAssignments());
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON 序列化失敗", e);
        }

        seatDao.submitSeatChanges(json);
    }
}
