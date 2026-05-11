package com.dormitory.controller;

import com.dormitory.model.InspectionRecord;
import com.dormitory.service.InspectionRecordService;
import com.dormitory.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 安全卫生检查记录管理
 */
@RestController
@RequestMapping("/api/inspection/records")
public class InspectionRecordController {

    @Autowired
    private InspectionRecordService recordService;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 获取所有检查记录
     */
    @GetMapping
    public ResponseEntity<?> getAll() {
        List<InspectionRecord> records = recordService.findAll();
        return ResponseEntity.ok(Map.of("data", records));
    }

    /**
     * 获取待整改记录
     */
    @GetMapping("/pending")
    public ResponseEntity<?> getPending() {
        List<InspectionRecord> records = recordService.findByStatus(0);
        return ResponseEntity.ok(Map.of("data", records));
    }

    /**
     * 按检查计划查询
     */
    @GetMapping("/plan/{planId}")
    public ResponseEntity<?> getByPlanId(@PathVariable Long planId) {
        List<InspectionRecord> records = recordService.findByPlanId(planId);
        return ResponseEntity.ok(Map.of("data", records));
    }

    /**
     * 按房间查询
     */
    @GetMapping("/room/{roomId}")
    public ResponseEntity<?> getByRoomId(@PathVariable Long roomId) {
        List<InspectionRecord> records = recordService.findByRoomId(roomId);
        return ResponseEntity.ok(Map.of("data", records));
    }

    /**
     * 按状态查询
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getByStatus(@PathVariable Integer status) {
        List<InspectionRecord> records = recordService.findByStatus(status);
        return ResponseEntity.ok(Map.of("data", records));
    }

    /**
     * 按结果查询
     */
    @GetMapping("/result/{result}")
    public ResponseEntity<?> getByResult(@PathVariable Integer result) {
        List<InspectionRecord> records = recordService.findByResult(result);
        return ResponseEntity.ok(Map.of("data", records));
    }

    /**
     * 获取单个检查记录
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        InspectionRecord record = recordService.findById(id);
        if (record == null) {
            return ResponseEntity.status(404).body(Map.of("message", "检查记录不存在"));
        }
        return ResponseEntity.ok(Map.of("data", record));
    }

    /**
     * 创建检查记录（提交检查结果）
     */
    @PostMapping
    public ResponseEntity<?> create(@RequestBody InspectionRecord record,
                                   @RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtils.getUserIdFromToken(token.replace("Bearer ", ""));
            record.setInspectorId(userId);
            
            InspectionRecord created = recordService.create(record);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "检查记录创建成功",
                "data", created
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * 更新检查记录
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody InspectionRecord record) {
        try {
            record.setId(id);
            InspectionRecord updated = recordService.update(record);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "检查记录更新成功",
                "data", updated
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * 提交整改
     */
    @PostMapping("/{id}/rectify")
    public ResponseEntity<?> submitRectify(@PathVariable Long id,
                                           @RequestBody Map<String, String> body) {
        try {
            String rectifyPhotos = body.get("rectifyPhotos");
            String rectifyRemark = body.get("rectifyRemark");
            
            InspectionRecord updated = recordService.submitRectify(id, rectifyPhotos, rectifyRemark);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "整改提交成功",
                "data", updated
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * 审核整改
     */
    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approveRectify(@PathVariable Long id) {
        try {
            InspectionRecord updated = recordService.approveRectify(id);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "整改审核通过",
                "data", updated
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * 删除检查记录
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            recordService.delete(id);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "检查记录删除成功"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
}