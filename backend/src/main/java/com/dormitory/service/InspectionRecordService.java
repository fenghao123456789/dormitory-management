package com.dormitory.service;

import com.dormitory.mapper.InspectionRecordMapper;
import com.dormitory.model.InspectionRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InspectionRecordService {

    @Autowired
    private InspectionRecordMapper recordMapper;

    public InspectionRecord findById(Long id) {
        return recordMapper.findById(id);
    }

    public List<InspectionRecord> findAll() {
        return recordMapper.findAll();
    }

    public List<InspectionRecord> findByPlanId(Long planId) {
        return recordMapper.findByPlanId(planId);
    }

    public List<InspectionRecord> findByRoomId(Long roomId) {
        return recordMapper.findByRoomId(roomId);
    }

    public List<InspectionRecord> findByStatus(Integer status) {
        return recordMapper.findByStatus(status);
    }

    public List<InspectionRecord> findByResult(Integer result) {
        return recordMapper.findByResult(result);
    }

    @Transactional
    public InspectionRecord create(InspectionRecord record) {
        record.setInspectTime(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        recordMapper.insert(record);
        return record;
    }

    @Transactional
    public InspectionRecord update(InspectionRecord record) {
        record.setUpdateTime(LocalDateTime.now());
        recordMapper.update(record);
        return recordMapper.findById(record.getId());
    }

    @Transactional
    public InspectionRecord submitRectify(Long id, String rectifyPhotos, String rectifyRemark) {
        InspectionRecord record = recordMapper.findById(id);
        if (record == null) {
            throw new RuntimeException("检查记录不存在");
        }
        record.setStatus(1); // 已整改
        record.setRectifyTime(LocalDateTime.now());
        record.setRectifyPhotos(rectifyPhotos);
        record.setRectifyRemark(rectifyRemark);
        record.setUpdateTime(LocalDateTime.now());
        recordMapper.updateRectify(record);
        return recordMapper.findById(id);
    }

    @Transactional
    public InspectionRecord approveRectify(Long id) {
        InspectionRecord record = recordMapper.findById(id);
        if (record == null) {
            throw new RuntimeException("检查记录不存在");
        }
        record.setStatus(2); // 已审核
        record.setUpdateTime(LocalDateTime.now());
        recordMapper.updateRectify(record);
        return recordMapper.findById(id);
    }

    @Transactional
    public void delete(Long id) {
        recordMapper.delete(id);
    }
}