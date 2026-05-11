package com.dormitory.service;

import com.dormitory.mapper.CheckInMapper;
import com.dormitory.mapper.CheckRuleMapper;
import com.dormitory.mapper.LeaveRequestMapper;
import com.dormitory.mapper.CheckExceptionMapper;
import com.dormitory.mapper.StudentMapper;
import com.dormitory.model.CheckInRecord;
import com.dormitory.model.CheckRule;
import com.dormitory.model.CheckException;
import com.dormitory.model.LeaveRequest;
import com.dormitory.model.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CheckInService {

    @Autowired
    private CheckInMapper checkInMapper;
    
    @Autowired
    private CheckRuleMapper checkRuleMapper;
    
    @Autowired
    private LeaveRequestMapper leaveRequestMapper;
    
    @Autowired
    private CheckExceptionMapper checkExceptionMapper;
    
    @Autowired
    private StudentMapper studentMapper;

    /**
     * 学生打卡
     */
    @Transactional
    public CheckInRecord checkIn(Long studentId, Integer checkType, BigDecimal latitude, 
                                  BigDecimal longitude, BigDecimal locationAccuracy,
                                  String deviceInfo, String ipAddress) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        LocalTime currentTime = now.toLocalTime();
        
        // 检查是否已打卡
        CheckInRecord existing = checkInMapper.findByStudentAndDate(studentId, today);
        if (existing != null) {
            throw new RuntimeException("今日已打卡");
        }
        
        // 获取学生信息
        Student student = studentMapper.findById(studentId);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        
        // 获取归寝规则
        CheckRule rule = getCheckRule(student);
        
        // 位置验证
        validateLocation(latitude, longitude, rule);
        
        // 计算打卡状态
        Integer status = calculateStatus(studentId, today, currentTime, rule);
        
        // 创建打卡记录
        CheckInRecord record = new CheckInRecord();
        record.setStudentId(studentId);
        record.setRoomId(student.getRoomId());
        record.setCheckDate(today);
        record.setCheckTime(now);
        record.setCheckType(checkType);
        record.setLatitude(latitude);
        record.setLongitude(longitude);
        record.setLocationAccuracy(locationAccuracy);
        record.setDeviceInfo(deviceInfo);
        record.setIpAddress(ipAddress);
        record.setStatus(status);
        
        checkInMapper.insert(record);
        
        // 如果是晚归或未归，创建异常记录
        if (status == 1 || status == 2) {
            createException(studentId, today, status, record.getId());
        }
        
        return checkInMapper.findById(record.getId());
    }
    
    /**
     * 获取适用的归寝规则
     */
    private CheckRule getCheckRule(Student student) {
        CheckRule rule = null;
        if (student.getRoomId() != null) {
            // 尝试获取楼栋专属规则
            // 需要通过room获取buildingId
            // 这里简化处理，使用默认规则
        }
        if (rule == null) {
            rule = checkRuleMapper.findDefault();
        }
        return rule;
    }
    
    /**
     * 计算打卡状态
     */
    private Integer calculateStatus(Long studentId, LocalDate date, LocalTime currentTime, CheckRule rule) {
        // 检查是否有有效请假
        LeaveRequest leave = leaveRequestMapper.findActiveLeaveByStudent(studentId, LocalDateTime.now());
        if (leave != null) {
            return 3; // 请假
        }
        
        if (rule == null) {
            return 0; // 无规则，默认正常
        }
        
        // 检查是否在适用日期
        int dayOfWeek = date.getDayOfWeek().getValue(); // 1-7
        if (rule.getApplyDays() != null && !rule.getApplyDays().isEmpty()) {
            String[] days = rule.getApplyDays().split(",");
            boolean applyToday = false;
            for (String day : days) {
                if (Integer.parseInt(day.trim()) == dayOfWeek) {
                    applyToday = true;
                    break;
                }
            }
            if (!applyToday) {
                return 0; // 今天不适用归寝规则
            }
        }
        
        // 判断是否晚归
        if (rule.getLateThreshold() != null && currentTime.isAfter(rule.getLateThreshold())) {
            return 1; // 晚归
        }
        
        return 0; // 正常
    }
    
    /**
     * 验证位置是否在允许范围内
     */
    private void validateLocation(BigDecimal latitude, BigDecimal longitude, CheckRule rule) {
        // 如果没有规则或规则没有配置位置验证，跳过
        if (rule == null || rule.getAllowedLatitude() == null || rule.getAllowedLongitude() == null) {
            return;
        }
        
        // 如果用户没有提供位置信息，跳过验证（兼容旧版本）
        if (latitude == null || longitude == null) {
            return;
        }
        
        // 计算距离（使用 Haversine 公式）
        double distance = calculateDistance(
            latitude.doubleValue(), longitude.doubleValue(),
            rule.getAllowedLatitude().doubleValue(), rule.getAllowedLongitude().doubleValue()
        );
        
        int radius = rule.getAllowedRadius() != null ? rule.getAllowedRadius() : 500;
        
        if (distance > radius) {
            throw new RuntimeException(
                String.format("您不在允许打卡范围内，当前距离：%.0f米，允许范围：%d米", distance, radius)
            );
        }
    }
    
    /**
     * 计算两点之间的距离（米），使用 Haversine 公式
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final double EARTH_RADIUS = 6371000; // 地球半径（米）
        
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS * c;
    }
    
    /**
     * 创建异常记录
     */
    private void createException(Long studentId, LocalDate date, Integer exceptionType, Long checkRecordId) {
        CheckException exception = new CheckException();
        exception.setStudentId(studentId);
        exception.setExceptionDate(date);
        exception.setExceptionType(exceptionType);
        exception.setCheckRecordId(checkRecordId);
        checkExceptionMapper.insert(exception);
    }
    
    /**
     * 批量生成未归异常（定时任务调用）
     */
    @Transactional
    public int generateMissingCheckIns(LocalDate date) {
        CheckRule rule = checkRuleMapper.findDefault();
        if (rule == null) {
            return 0;
        }
        
        // 获取当天应打卡但未打卡的学生
        List<Student> allStudents = studentMapper.findAll();
        int count = 0;
        
        for (Student student : allStudents) {
            if (student.getRoomId() == null) continue;
            
            CheckInRecord record = checkInMapper.findByStudentAndDate(student.getId(), date);
            if (record == null) {
                // 检查是否有请假
                LeaveRequest leave = leaveRequestMapper.findActiveLeaveByStudent(
                    student.getId(), 
                    date.atTime(LocalTime.MAX)
                );
                
                if (leave == null) {
                    // 创建未归异常
                    CheckException exception = new CheckException();
                    exception.setStudentId(student.getId());
                    exception.setExceptionDate(date);
                    exception.setExceptionType(2); // 未归
                    checkExceptionMapper.insert(exception);
                    count++;
                }
            }
        }
        
        return count;
    }
    
    public CheckInRecord findById(Long id) {
        return checkInMapper.findById(id);
    }
    
    public List<CheckInRecord> findByStudentId(Long studentId) {
        return checkInMapper.findByStudentId(studentId);
    }
    
    public List<CheckInRecord> findByDate(LocalDate date) {
        return checkInMapper.findByDate(date);
    }
    
    public List<CheckInRecord> search(LocalDate startDate, LocalDate endDate, Long buildingId, Integer status) {
        return checkInMapper.search(startDate, endDate, buildingId, status);
    }
    
    public Map<String, Object> getStatistics(LocalDate date) {
        Map<String, Object> stats = new HashMap<>();
        
        // 当天打卡统计
        List<Map<String, Object>> statusCounts = checkInMapper.countByDateGroupByStatus(date);
        int normalCount = 0, lateCount = 0, absentCount = 0, leaveCount = 0;
        
        for (Map<String, Object> item : statusCounts) {
            Integer status = (Integer) item.get("status");
            Long count = (Long) item.get("count");
            switch (status) {
                case 0: normalCount = count.intValue(); break;
                case 1: lateCount = count.intValue(); break;
                case 2: absentCount = count.intValue(); break;
                case 3: leaveCount = count.intValue(); break;
            }
        }
        
        stats.put("normalCount", normalCount);
        stats.put("lateCount", lateCount);
        stats.put("absentCount", absentCount);
        stats.put("leaveCount", leaveCount);
        stats.put("totalCount", normalCount + lateCount + absentCount + leaveCount);
        
        return stats;
    }
}