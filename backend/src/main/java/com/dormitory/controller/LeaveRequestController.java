package com.dormitory.controller;

import com.dormitory.model.LeaveRequest;
import com.dormitory.service.LeaveRequestService;
import com.dormitory.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 请假申请管理控制器
 */
@RestController
@RequestMapping("/api/leave-requests")
@CrossOrigin
public class LeaveRequestController {

    @Autowired
    private LeaveRequestService leaveRequestService;
    
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 提交请假申请
     */
    @PostMapping
    public ResponseEntity<?> submit(@RequestBody LeaveRequest request,
                                    @RequestHeader("Authorization") String token) {
        try {
            LeaveRequest submitted = leaveRequestService.submit(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "请假申请提交成功",
                "data", submitted
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * 审批请假申请
     */
    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id,
                                    @RequestBody Map<String, Object> body,
                                    @RequestHeader("Authorization") String token) {
        try {
            Integer status = (Integer) body.get("status");
            String note = (String) body.get("note");
            
            // 从token获取审批人信息
            Long approverId = jwtUtils.getUserIdFromToken(token.replace("Bearer ", ""));
            String username = jwtUtils.getUsernameFromToken(token.replace("Bearer ", ""));
            
            LeaveRequest approved = leaveRequestService.approve(id, status, approverId, username, note);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", status == 1 ? "请假申请已批准" : "请假申请已拒绝",
                "data", approved
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * 撤销请假申请
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable Long id,
                                    @RequestHeader("Authorization") String token) {
        try {
            Long studentId = jwtUtils.getUserIdFromToken(token.replace("Bearer ", ""));
            leaveRequestService.cancel(id, studentId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "请假申请已撤销"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * 销假（确认返回）
     */
    @PostMapping("/{id}/confirm-return")
    public ResponseEntity<?> confirmReturn(@PathVariable Long id,
                                          @RequestHeader("Authorization") String token) {
        try {
            Long studentId = jwtUtils.getUserIdFromToken(token.replace("Bearer ", ""));
            leaveRequestService.confirmReturn(id, studentId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "销假成功"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * 获取请假申请详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        LeaveRequest request = leaveRequestService.findById(id);
        if (request == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("data", request));
    }

    /**
     * 获取当前学生的请假记录
     */
    @GetMapping("/my")
    public ResponseEntity<?> getMyRequests(@RequestHeader("Authorization") String token) {
        Long studentId = jwtUtils.getUserIdFromToken(token.replace("Bearer ", ""));
        List<LeaveRequest> requests = leaveRequestService.findByStudentId(studentId);
        return ResponseEntity.ok(Map.of("data", requests));
    }

    /**
     * 按状态查询
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getByStatus(@PathVariable Integer status) {
        List<LeaveRequest> requests = leaveRequestService.findByStatus(status);
        return ResponseEntity.ok(Map.of("data", requests));
    }

    /**
     * 获取待审批列表
     */
    @GetMapping("/pending")
    public ResponseEntity<?> getPending(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        List<LeaveRequest> requests = leaveRequestService.findByStatus(0); // 0=待审批
        int total = requests.size();
        
        // 简单分页
        int start = (page - 1) * size;
        int end = Math.min(start + size, total);
        List<LeaveRequest> pagedRequests = start < total ? 
            requests.subList(start, end) : List.of();
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", pagedRequests);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        
        return ResponseEntity.ok(result);
    }

    /**
     * 拒绝请假申请
     */
    @PostMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id,
                                   @RequestBody Map<String, Object> body,
                                   @RequestHeader("Authorization") String token) {
        try {
            String reason = (String) body.get("reason");
            
            // 从token获取审批人信息
            Long approverId = jwtUtils.getUserIdFromToken(token.replace("Bearer ", ""));
            String username = jwtUtils.getUsernameFromToken(token.replace("Bearer ", ""));
            
            LeaveRequest rejected = leaveRequestService.approve(id, 2, approverId, username, reason);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "请假申请已拒绝",
                "data", rejected
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * 分页查询所有请假申请
     */
    @GetMapping
    public ResponseEntity<?> getAll(@RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        List<LeaveRequest> requests = leaveRequestService.findAll(page, size);
        int total = leaveRequestService.count();
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", requests);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        
        return ResponseEntity.ok(result);
    }

    /**
     * 获取请假统计（待审批数量等）
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics() {
        return ResponseEntity.ok(leaveRequestService.getStatistics());
    }
}