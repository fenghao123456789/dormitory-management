package com.dormitory.mapper;

import com.dormitory.model.InspectionItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface InspectionItemMapper {
    
    @Select("SELECT * FROM inspection_items WHERE id = #{id}")
    InspectionItem findById(Long id);
    
    @Select("SELECT * FROM inspection_items WHERE status = 1 ORDER BY category, sort_order")
    List<InspectionItem> findAllActive();
    
    @Select("SELECT * FROM inspection_items WHERE category = #{category} AND status = 1 ORDER BY sort_order")
    List<InspectionItem> findByCategory(String category);
    
    @Select("SELECT * FROM inspection_items ORDER BY category, sort_order")
    List<InspectionItem> findAll();
    
    @Insert("INSERT INTO inspection_items (category, item_name, description, max_score, sort_order, status) " +
            "VALUES (#{category}, #{itemName}, #{description}, #{maxScore}, #{sortOrder}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(InspectionItem item);
    
    @Update("UPDATE inspection_items SET category = #{category}, item_name = #{itemName}, " +
            "description = #{description}, max_score = #{maxScore}, sort_order = #{sortOrder}, " +
            "status = #{status} WHERE id = #{id}")
    int update(InspectionItem item);
    
    @Delete("DELETE FROM inspection_items WHERE id = #{id}")
    int delete(Long id);
}