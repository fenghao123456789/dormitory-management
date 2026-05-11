package com.dormitory.service;

import com.dormitory.mapper.CheckRuleMapper;
import com.dormitory.model.CheckRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CheckRuleService {

    @Autowired
    private CheckRuleMapper checkRuleMapper;

    public CheckRule findById(Long id) {
        return checkRuleMapper.findById(id);
    }

    public List<CheckRule> findAll() {
        return checkRuleMapper.findAll();
    }

    public List<CheckRule> findActive() {
        return checkRuleMapper.findActive();
    }

    public CheckRule findByBuildingId(Long buildingId) {
        return checkRuleMapper.findByBuildingId(buildingId);
    }

    public CheckRule findDefault() {
        return checkRuleMapper.findDefault();
    }

    @Transactional
    public CheckRule create(CheckRule rule) {
        // 如果设置为默认规则，先清除其他默认
        if (rule.getIsDefault() != null && rule.getIsDefault() == 1) {
            checkRuleMapper.clearDefault();
        }
        
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        if (rule.getIsDefault() == null) {
            rule.setIsDefault(0);
        }
        
        checkRuleMapper.insert(rule);
        return checkRuleMapper.findById(rule.getId());
    }

    @Transactional
    public CheckRule update(CheckRule rule) {
        CheckRule existing = checkRuleMapper.findById(rule.getId());
        if (existing == null) {
            throw new RuntimeException("规则不存在");
        }
        
        // 如果设置为默认规则，先清除其他默认
        if (rule.getIsDefault() != null && rule.getIsDefault() == 1) {
            checkRuleMapper.clearDefault();
        }
        
        checkRuleMapper.update(rule);
        return checkRuleMapper.findById(rule.getId());
    }

    @Transactional
    public void delete(Long id) {
        checkRuleMapper.delete(id);
    }

    @Transactional
    public CheckRule setDefault(Long id) {
        CheckRule rule = checkRuleMapper.findById(id);
        if (rule == null) {
            throw new RuntimeException("规则不存在");
        }
        
        checkRuleMapper.clearDefault();
        rule.setIsDefault(1);
        checkRuleMapper.update(rule);
        
        return checkRuleMapper.findById(id);
    }
}