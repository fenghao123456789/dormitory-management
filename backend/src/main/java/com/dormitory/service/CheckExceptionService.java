package com.dormitory.service;

import com.dormitory.mapper.CheckExceptionMapper;
import com.dormitory.model.CheckException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CheckExceptionService {

    @Autowired
    private CheckExceptionMapper checkExceptionMapper;

    public CheckException findById(Long id) {
        return checkExceptionMapper.findById(id);
    }

    public List<CheckException> findAll(int page, int size) {
        int offset = (page - 1) * size;
        return checkExceptionMapper.findAll(offset, size);
    }

    public int count() {
        return checkExceptionMapper.count();
    }

    public List<CheckException> findByDate(LocalDate date) {
        return checkExceptionMapper.findByDate(date);
    }

    public List<CheckException> findByStudentId(Long studentId) {
        return checkExceptionMapper.findByStudentId(studentId);
    }

    public List<CheckException> findByHandled(Integer handled) {
        return checkExceptionMapper.findByHandled(handled);
    }

    public List<CheckException> search(LocalDate startDate, LocalDate endDate, 
                                       Long buildingId, Integer exceptionType, Integer handled) {
        return checkExceptionMapper.search(startDate, endDate, buildingId, exceptionType, handled);
    }

    @Transactional
    public void handle(Long id, Long handlerId, String handleNote) {
        CheckException exception = checkExceptionMapper.findById(id);
        if (exception == null) {
            throw new RuntimeException("异常记录不存在");
        }
        
        if (exception.getHandled() == 1) {
            throw new RuntimeException("该异常已处理");
        }
        
        checkExceptionMapper.handle(id, handlerId, handleNote);
    }

    /**
     * 获取异常统计
     */
    public Map<String, Object> getStatistics(LocalDate date) {
        Map<String, Object> stats = new HashMap<>();
        
        List<Map<String, Object>> typeCounts = checkExceptionMapper.countByDateGroupByType(date);
        int lateCount = 0, absentCount = 0, missingCount = 0;
        
        for (Map<String, Object> item : typeCounts) {
            Integer type = (Integer) item.get("exception_type");
            Long count = (Long) item.get("count");
            switch (type) {
                case 1: lateCount = count.intValue(); break;
                case 2: absentCount = count.intValue(); break;
                case 3: missingCount = count.intValue(); break;
            }
        }
        
        stats.put("lateCount", lateCount);
        stats.put("absentCount", absentCount);
        stats.put("missingCount", missingCount);
        stats.put("totalCount", lateCount + absentCount + missingCount);
        
        // 未处理数量
        List<CheckException> unhandled = checkExceptionMapper.findByHandled(0);
        stats.put("unhandledCount", unhandled.size());
        
        return stats;
    }
    
    /**
     * 获取日期范围内的异常数量
     */
    public int countBetweenDates(LocalDate startDate, LocalDate endDate) {
        return checkExceptionMapper.countBetweenDates(startDate, endDate);
    }
}