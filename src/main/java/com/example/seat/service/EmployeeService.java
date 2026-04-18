package com.example.seat.service;

import com.example.seat.model.Employee;

import java.util.List;

/**
 * 員工管理業務層介面
 */
public interface EmployeeService {

    /**
     * 取得所有員工清單
     */
    List<Employee> getAllEmployees();
}
