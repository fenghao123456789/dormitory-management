package com.dormitory.mapper;

import com.dormitory.model.InspectionPlan;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface InspectionPlanMapper {
    
    @Select("SELECT ip.*, b.name as building_name, u.nickname as creator_name " +
            "FROM inspection_plans ip " +
            "LEFT JOIN buildings b ON ip.building_id = b.id " +
            "LEFT JOIN users u ON ip.creator_id = u.id " +
            "WHERE ip.id = #{id}")
    InspectionPlan findById(Long id);
    
    @Select("SELECT ip.*, b.name as building_name, u.nickname as creator_name " +
            "FROM inspection_plans ip " +
            "LEFT JOIN buildings b ON ip.building_id = b.id " +
            "LEFT JOIN users u ON ip.creator_id = u.id " +
            "ORDER BY ip.plan_date DESC, ip.create_time DESC")
    List<InspectionPlan> findAll();
    
    @Select("SELECT ip.*, b.name as building_name, u.nickname as creator_name " +
            "FROM inspection_plans ip " +
            "LEFT JOIN buildings b ON ip.building_id = b.id " +
            "LEFT JOIN users u ON ip.creator_id = u.id " +
            "WHERE ip.status = #{status} " +
            "ORDER BY ip.plan_date ASC")
    List<InspectionPlan> findByStatus(Integer status);
    
    @Select("SELECT ip.*, b.name as building_name, u.nickname as creator_name " +
            "FROM inspection_plans ip " +
            "LEFT JOIN buildings b ON ip.building_id = b.id " +
            "LEFT JOIN users u ON ip.creator_id = u.id " +
            "WHERE ip.type = #{type} " +
            "ORDER BY ip.plan_date DESC")
    List<InspectionPlan> findByType(String type);
    
    @Insert("INSERT INTO inspection_plans (title, type, building_id, floor_range, plan_date, status, description, creator_id, create_time, update_time) " +
            "VALUES (#{title}, #{type}, #{buildingId}, #{floorRange}, #{planDate}, #{status}, #{description}, #{creatorId}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(InspectionPlan plan);
    
    @Update("UPDATE inspection_plans SET title = #{title}, type = #{type}, building_id = #{buildingId}, " +
            "floor_range = #{floorRange}, plan_date = #{planDate}, status = #{status}, " +
            "description = #{description}, update_time = NOW() WHERE id = #{id}")
    int update(InspectionPlan plan);
    
    @Update("UPDATE inspection_plans SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Delete("DELETE FROM inspection_plans WHERE id = #{id}")
    int delete(Long id);
}