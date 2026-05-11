package com.dormitory.controller;

import com.dormitory.model.CheckInRecord;
import com.dormitory.model.Student;
import com.dormitory.service.CheckInService;
import com.dormitory.mapper.StudentMapper;
import com.dormitory.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/checkin")
public class CheckInController {

    @Autowired
    private CheckInService checkInService;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private StudentMapper studentMapper;

    /**
     * 学生打卡
     */
    @PostMapping
    public ResponseEntity<?> checkIn(
            @RequestParam(required = false) Integer checkType,
            @RequestParam(required = false) BigDecimal latitude,
            @RequestParam(required = false) BigDecimal longitude,
            @RequestParam(required = false) BigDecimal locationAccuracy,
            @RequestParam(required = false) String deviceInfo,
            HttpServletRequest request) {
        try {
            Long studentId = getStudentIdFromRequest(request);
            
            if (checkType == null) checkType = 0; // 默认定位打卡
            String ipAddress = getClientIp(request);
            
            CheckInRecord record = checkInService.checkIn(
                studentId, checkType, latitude, longitude, locationAccuracy, deviceInfo, ipAddress
            );
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "打卡成功",
                "data", record
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * 获取打卡记录
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        CheckInRecord record = checkInService.findById(id);
        if (record == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(record);
    }
    
    /**
     * 获取当前学生的打卡记录
     */
    @GetMapping("/my")
    public ResponseEntity<?> getMyRecords(HttpServletRequest request) {
        Long studentId = getStudentIdFromRequest(request);
        List<CheckInRecord> records = checkInService.findByStudentId(studentId);
        return ResponseEntity.ok(records);
    }
    
    /**
     * 获取指定日期的打卡记录
     */
    @GetMapping("/date/{date}")
    public ResponseEntity<?> getByDate(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<CheckInRecord> records = checkInService.findByDate(date);
        return ResponseEntity.ok(records);
    }
    
    /**
     * 搜索打卡记录
     */
    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Integer status) {
        List<CheckInRecord> records = checkInService.search(startDate, endDate, buildingId, status);
        return ResponseEntity.ok(records);
    }
    
    /**
     * 获取打卡统计
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        Map<String, Object> stats = checkInService.getStatistics(date);
        return ResponseEntity.ok(stats);
    }
    
    /**
     * 手动生成未归异常（管理员操作）
     */
    @PostMapping("/generate-exceptions")
    public ResponseEntity<?> generateExceptions(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        try {
            int count = checkInService.generateMissingCheckIns(date);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "生成异常记录成功",
                "count", count
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
    
    private Long getStudentIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 通过用户名（学号）查找学生
        String username = jwtUtils.getUsernameFromToken(token);
        Student student = studentMapper.findByStudentNo(username);
        if (student == null) {
            throw new RuntimeException("当前账号未关联学生信息，请使用学生账号登录");
        }
        return student.getId();
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}