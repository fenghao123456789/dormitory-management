package com.dormitory.service;

import com.dormitory.mapper.InspectionPlanMapper;
import com.dormitory.model.InspectionPlan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InspectionPlanService {

    @Autowired
    private InspectionPlanMapper planMapper;

    public InspectionPlan findById(Long id) {
        return planMapper.findById(id);
    }

    public List<InspectionPlan> findAll() {
        return planMapper.findAll();
    }

    public List<InspectionPlan> findByStatus(Integer status) {
        return planMapper.findByStatus(status);
    }

    public List<InspectionPlan> findByType(String type) {
        return planMapper.findByType(type);
    }

    @Transactional
    public InspectionPlan create(InspectionPlan plan) {
        plan.setStatus(0); // 默认待执行
        planMapper.insert(plan);
        return plan;
    }

    @Transactional
    public InspectionPlan update(InspectionPlan plan) {
        planMapper.update(plan);
        return planMapper.findById(plan.getId());
    }

    @Transactional
    public InspectionPlan updateStatus(Long id, Integer status) {
        planMapper.updateStatus(id, status);
        return planMapper.findById(id);
    }

    @Transactional
    public void delete(Long id) {
        planMapper.delete(id);
    }
}