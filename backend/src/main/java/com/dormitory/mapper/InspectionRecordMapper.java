package com.dormitory.mapper;

import com.dormitory.model.InspectionRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface InspectionRecordMapper {
    
    @Select("SELECT ir.*, r.room_number, b.name as building_name, u.nickname as inspector_name " +
            "FROM inspection_records ir " +
            "LEFT JOIN rooms r ON ir.room_id = r.id " +
            "LEFT JOIN buildings b ON r.building_id = b.id " +
            "LEFT JOIN users u ON ir.inspector_id = u.id " +
            "WHERE ir.id = #{id}")
    InspectionRecord findById(Long id);
    
    @Select("SELECT ir.*, r.room_number, b.name as building_name, u.nickname as inspector_name " +
            "FROM inspection_records ir " +
            "LEFT JOIN rooms r ON ir.room_id = r.id " +
            "LEFT JOIN buildings b ON r.building_id = b.id " +
            "LEFT JOIN users u ON ir.inspector_id = u.id " +
            "ORDER BY ir.inspect_time DESC")
    List<InspectionRecord> findAll();
    
    @Select("SELECT ir.*, r.room_number, b.name as building_name, u.nickname as inspector_name " +
            "FROM inspection_records ir " +
            "LEFT JOIN rooms r ON ir.room_id = r.id " +
            "LEFT JOIN buildings b ON r.building_id = b.id " +
            "LEFT JOIN users u ON ir.inspector_id = u.id " +
            "WHERE ir.plan_id = #{planId} " +
            "ORDER BY ir.inspect_time DESC")
    List<InspectionRecord> findByPlanId(Long planId);
    
    @Select("SELECT ir.*, r.room_number, b.name as building_name, u.nickname as inspector_name " +
            "FROM inspection_records ir " +
            "LEFT JOIN rooms r ON ir.room_id = r.id " +
            "LEFT JOIN buildings b ON r.building_id = b.id " +
            "LEFT JOIN users u ON ir.inspector_id = u.id " +
            "WHERE ir.room_id = #{roomId} " +
            "ORDER BY ir.inspect_time DESC")
    List<InspectionRecord> findByRoomId(Long roomId);
    
    @Select("SELECT ir.*, r.room_number, b.name as building_name, u.nickname as inspector_name " +
            "FROM inspection_records ir " +
            "LEFT JOIN rooms r ON ir.room_id = r.id " +
            "LEFT JOIN buildings b ON r.building_id = b.id " +
            "LEFT JOIN users u ON ir.inspector_id = u.id " +
            "WHERE ir.status = #{status} " +
            "ORDER BY ir.inspect_time DESC")
    List<InspectionRecord> findByStatus(Integer status);
    
    @Select("SELECT ir.*, r.room_number, b.name as building_name, u.nickname as inspector_name " +
            "FROM inspection_records ir " +
            "LEFT JOIN rooms r ON ir.room_id = r.id " +
            "LEFT JOIN buildings b ON r.building_id = b.id " +
            "LEFT JOIN users u ON ir.inspector_id = u.id " +
            "WHERE ir.result = #{result} " +
            "ORDER BY ir.inspect_time DESC")
    List<InspectionRecord> findByResult(Integer result);
    
    @Insert("INSERT INTO inspection_records (plan_id, room_id, inspector_id, type, score, result, items, photos, remark, status, inspect_time, rectify_deadline, create_time, update_time) " +
            "VALUES (#{planId}, #{roomId}, #{inspectorId}, #{type}, #{score}, #{result}, #{items}, #{photos}, #{remark}, #{status}, #{inspectTime}, #{rectifyDeadline}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(InspectionRecord record);
    
    @Update("UPDATE inspection_records SET score = #{score}, result = #{result}, items = #{items}, " +
            "photos = #{photos}, remark = #{remark}, status = #{status}, " +
            "rectify_deadline = #{rectifyDeadline}, update_time = NOW() WHERE id = #{id}")
    int update(InspectionRecord record);
    
    @Update("UPDATE inspection_records SET status = #{status}, rectify_time = #{rectifyTime}, " +
            "rectify_photos = #{rectifyPhotos}, rectify_remark = #{rectifyRemark}, update_time = NOW() " +
            "WHERE id = #{id}")
    int updateRectify(InspectionRecord record);
    
    @Delete("DELETE FROM inspection_records WHERE id = #{id}")
    int delete(Long id);
}