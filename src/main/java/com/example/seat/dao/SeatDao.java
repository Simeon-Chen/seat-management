package com.example.seat.dao;

import com.example.seat.model.dto.SeatInfoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCallback;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 座位資料存取層 — 透過 Stored Procedure 存取資料庫
 */
@Repository
public class SeatDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 呼叫 sp_get_all_seats()
     * 取得所有座位及其員工資訊
     */
    public List<SeatInfoDto> getAllSeats() {
        return jdbcTemplate.query("CALL sp_get_all_seats()", (rs, rowNum) -> {
            SeatInfoDto dto = new SeatInfoDto();
            dto.setFloorSeatSeq(rs.getInt("FLOOR_SEAT_SEQ"));
            dto.setFloorNo(rs.getInt("FLOOR_NO"));
            dto.setSeatNo(rs.getInt("SEAT_NO"));
            dto.setEmpId(rs.getString("EMP_ID"));
            dto.setEmpName(rs.getString("EMP_NAME"));
            return dto;
        });
    }

    /**
     * 呼叫 sp_submit_seat_changes(p_assignments)
     * 以 Transaction 批次更新座位指派
     *
     * @param jsonAssignments JSON 字串，格式: [{"empId":"12345","floorSeatSeq":3},...]
     */
    public void submitSeatChanges(String jsonAssignments) {
        jdbcTemplate.execute(
            "CALL sp_submit_seat_changes(?)",
            (PreparedStatementCallback<Void>) ps -> {
                ps.setString(1, jsonAssignments);
                ps.execute();
                return null;
            }
        );
    }
}
