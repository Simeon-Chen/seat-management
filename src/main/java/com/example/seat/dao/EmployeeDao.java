package com.example.seat.dao;

import com.example.seat.model.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 員工資料存取層 — 透過 Stored Procedure 存取資料庫
 */
@Repository
public class EmployeeDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 呼叫 sp_get_all_employees()
     * 取得所有員工清單
     */
    public List<Employee> getAllEmployees() {
        return jdbcTemplate.query("CALL sp_get_all_employees()", (rs, rowNum) -> {
            Employee emp = new Employee();
            emp.setEmpId(rs.getString("EMP_ID"));
            emp.setName(rs.getString("NAME"));
            emp.setEmail(rs.getString("EMAIL"));
            int seq = rs.getInt("FLOOR_SEAT_SEQ");
            emp.setFloorSeatSeq(rs.wasNull() ? null : seq);
            return emp;
        });
    }
}
