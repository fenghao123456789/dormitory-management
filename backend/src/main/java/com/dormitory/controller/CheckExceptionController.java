package com.dormitory.controller;

import com.dormitory.model.CheckException;
import com.dormitory.service.CheckExceptionService;
import com.dormitory.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 归寝异常记录控制器
 */
@RestController
@RequestMapping("/api/check-exceptions")
@CrossOrigin
public class CheckExceptionController {

    @Autowired
    private CheckExceptionService checkExceptionService;
    
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 分页查询所有异常记录
     */
    @GetMapping
    public ResponseEntity<?> getAll(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        List<CheckException> exceptions = checkExceptionService.findAll(page, size);
        int total = checkExceptionService.count();
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", exceptions);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        
        return ResponseEntity.ok(result);
    }

    /**
     * 获取异常记录详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        CheckException exception = checkExceptionService.findById(id);
        if (exception == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("data", exception));
    }

    /**
     * 按日期查询
     */
    @GetMapping("/date/{date}")
    public ResponseEntity<?> getByDate(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<CheckException> exceptions = checkExceptionService.findByDate(date);
        return ResponseEntity.ok(Map.of("data", exceptions));
    }

    /**
     * 按学生查询
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getByStudent(@PathVariable Long studentId) {
        List<CheckException> exceptions = checkExceptionService.findByStudentId(studentId);
        return ResponseEntity.ok(Map.of("data", exceptions));
    }

    /**
     * 按处理状态查询
     */
    @GetMapping("/handled/{handled}")
    public ResponseEntity<?> getByHandled(@PathVariable Integer handled) {
        List<CheckException> exceptions = checkExceptionService.findByHandled(handled);
        return ResponseEntity.ok(Map.of("data", exceptions));
    }

    /**
     * 多条件搜索
     */
    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Integer exceptionType,
            @RequestParam(required = false) Integer handled) {
        
        List<CheckException> exceptions = checkExceptionService.search(
            startDate, endDate, buildingId, exceptionType, handled
        );
        return ResponseEntity.ok(Map.of("data", exceptions));
    }

    /**
     * 处理异常记录
     */
    @PostMapping("/{id}/handle")
    public ResponseEntity<?> handle(@PathVariable Long id,
                                   @RequestBody Map<String, Object> body,
                                   @RequestHeader("Authorization") String token) {
        try {
            String handleNote = (String) body.get("handleNote");
            Long handlerId = jwtUtils.getUserIdFromToken(token.replace("Bearer ", ""));
            
            checkExceptionService.handle(id, handlerId, handleNote);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "异常记录已处理"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * 获取异常统计
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        Map<String, Object> stats = checkExceptionService.getStatistics(date);
        return ResponseEntity.ok(stats);
    }

    /**
     * 获取日期范围内的异常数量
     */
    @GetMapping("/count")
    public ResponseEntity<?> countBetweenDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        int count = checkExceptionService.countBetweenDates(startDate, endDate);
        return ResponseEntity.ok(Map.of("count", count));
    }
}