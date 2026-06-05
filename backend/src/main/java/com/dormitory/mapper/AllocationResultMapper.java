package com.dormitory.mapper;

import com.dormitory.model.AllocationResult;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AllocationResultMapper {

    @Select("SELECT ar.*, s.name as student_name, s.student_no, " +
            "r.room_number, bk.bed_number, db.name as batch_name " +
            "FROM allocation_result ar " +
            "LEFT JOIN students s ON ar.student_id = s.id " +
            "LEFT JOIN rooms r ON ar.room_id = r.id " +
            "LEFT JOIN bed bk ON ar.bed_id = bk.id " +
            "LEFT JOIN dorm_batch db ON ar.batch_id = db.id " +
            "ORDER BY ar.id DESC")
    List<AllocationResult> findAll();

    @Select("SELECT ar.*, s.name as student_name, s.student_no, " +
            "r.room_number, bk.bed_number, db.name as batch_name " +
            "FROM allocation_result ar " +
            "LEFT JOIN students s ON ar.student_id = s.id " +
            "LEFT JOIN rooms r ON ar.room_id = r.id " +
            "LEFT JOIN bed bk ON ar.bed_id = bk.id " +
            "LEFT JOIN dorm_batch db ON ar.batch_id = db.id " +
            "WHERE ar.id = #{id}")
    AllocationResult findById(Long id);

    @Select("SELECT ar.*, s.name as student_name, s.student_no, " +
            "r.room_number, bk.bed_number, db.name as batch_name " +
            "FROM allocation_result ar " +
            "LEFT JOIN students s ON ar.student_id = s.id " +
            "LEFT JOIN rooms r ON ar.room_id = r.id " +
            "LEFT JOIN bed bk ON ar.bed_id = bk.id " +
            "LEFT JOIN dorm_batch db ON ar.batch_id = db.id " +
            "WHERE ar.student_id = #{studentId} " +
            "ORDER BY ar.id DESC")
    List<AllocationResult> findByStudentId(Long studentId);

    @Select("SELECT ar.*, s.name as student_name, s.student_no, " +
            "r.room_number, bk.bed_number, db.name as batch_name " +
            "FROM allocation_result ar " +
            "LEFT JOIN students s ON ar.student_id = s.id " +
            "LEFT JOIN rooms r ON ar.room_id = r.id " +
            "LEFT JOIN bed bk ON ar.bed_id = bk.id " +
            "LEFT JOIN dorm_batch db ON ar.batch_id = db.id " +
            "WHERE ar.batch_id = #{batchId} " +
            "ORDER BY ar.match_score DESC")
    List<AllocationResult> findByBatchId(Long batchId);

    @Select("SELECT ar.*, s.name as student_name, s.student_no, " +
            "r.room_number, bk.bed_number, db.name as batch_name " +
            "FROM allocation_result ar " +
            "LEFT JOIN students s ON ar.student_id = s.id " +
            "LEFT JOIN rooms r ON ar.room_id = r.id " +
            "LEFT JOIN bed bk ON ar.bed_id = bk.id " +
            "LEFT JOIN dorm_batch db ON ar.batch_id = db.id " +
            "WHERE ar.batch_id = #{batchId} AND ar.status = #{status} " +
            "ORDER BY ar.match_score DESC")
    List<AllocationResult> findByBatchIdAndStatus(@Param("batchId") Long batchId, @Param("status") String status);

    @Select("SELECT ar.*, s.name as student_name, s.student_no, " +
            "r.room_number, bk.bed_number, db.name as batch_name " +
            "FROM allocation_result ar " +
            "LEFT JOIN students s ON ar.student_id = s.id " +
            "LEFT JOIN rooms r ON ar.room_id = r.id " +
            "LEFT JOIN bed bk ON ar.bed_id = bk.id " +
            "LEFT JOIN dorm_batch db ON ar.batch_id = db.id " +
            "WHERE ar.room_id = #{roomId} " +
            "ORDER BY ar.id DESC")
    List<AllocationResult> findByRoomId(Long roomId);

    @Insert("INSERT INTO allocation_result(student_id, batch_id, roommate_group_id, room_id, bed_id, " +
            "match_score, reallocation_count, status, created_at, updated_at) " +
            "VALUES(#{studentId}, #{batchId}, #{roommateGroupId}, #{roomId}, #{bedId}, " +
            "#{matchScore}, #{reallocationCount}, #{status}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AllocationResult result);

    @Update("UPDATE allocation_result SET student_id = #{studentId}, batch_id = #{batchId}, " +
            "roommate_group_id = #{roommateGroupId}, room_id = #{roomId}, bed_id = #{bedId}, " +
            "match_score = #{matchScore}, reallocation_count = #{reallocationCount}, " +
            "status = #{status}, updated_at = NOW() WHERE id = #{id}")
    int update(AllocationResult result);

    @Update("UPDATE allocation_result SET status = #{status}, updated_at = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Delete("DELETE FROM allocation_result WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM allocation_result WHERE batch_id = #{batchId}")
    int deleteByBatchId(Long batchId);

    @Select("SELECT ar.*, s.name as student_name, s.student_no, " +
            "r.room_number, bk.bed_number, db.name as batch_name " +
            "FROM allocation_result ar " +
            "LEFT JOIN students s ON ar.student_id = s.id " +
            "LEFT JOIN rooms r ON ar.room_id = r.id " +
            "LEFT JOIN bed bk ON ar.bed_id = bk.id " +
            "LEFT JOIN dorm_batch db ON ar.batch_id = db.id " +
            "WHERE ar.student_id = #{studentId} AND ar.batch_id = #{batchId}")
    AllocationResult findByStudentIdAndBatchId(@Param("studentId") Long studentId, @Param("batchId") Long batchId);

    @Select("SELECT ar.*, s.name as student_name, s.student_no, " +
            "r.room_number, bk.bed_number, db.name as batch_name " +
            "FROM allocation_result ar " +
            "LEFT JOIN students s ON ar.student_id = s.id " +
            "LEFT JOIN rooms r ON ar.room_id = r.id " +
            "LEFT JOIN bed bk ON ar.bed_id = bk.id " +
            "LEFT JOIN dorm_batch db ON ar.batch_id = db.id " +
            "WHERE ar.room_id = #{roomId} AND ar.batch_id = #{batchId} " +
            "ORDER BY ar.id")
    List<AllocationResult> findByRoomIdAndBatchId(@Param("roomId") Long roomId, @Param("batchId") Long batchId);

}
