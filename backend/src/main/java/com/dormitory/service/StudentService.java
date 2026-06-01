package com.dormitory.service;

import com.dormitory.mapper.BuildingMapper;
import com.dormitory.mapper.RoomMapper;
import com.dormitory.mapper.StudentMapper;
import com.dormitory.mapper.BedMapper;
import com.dormitory.model.Building;
import com.dormitory.model.Room;
import com.dormitory.model.Student;
import com.dormitory.model.Bed;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StudentService {
    
    private final StudentMapper studentMapper;
    private final RoomMapper roomMapper;
    private final BuildingMapper buildingMapper;
    private final BedMapper bedMapper;

    public StudentService(StudentMapper studentMapper, RoomMapper roomMapper,
                          BuildingMapper buildingMapper, BedMapper bedMapper) {
        this.studentMapper = studentMapper;
        this.roomMapper = roomMapper;
        this.buildingMapper = buildingMapper;
        this.bedMapper = bedMapper;
    }
    
    public List<Student> findAll() {
        return studentMapper.findAll();
    }
    
    public Student findById(Long id) {
        return studentMapper.findById(id);
    }
    
    public Student findByStudentNo(String studentNo) {
        return studentMapper.findByStudentNo(studentNo);
    }
    
    public List<Student> findByRoomId(Long roomId) {
        return studentMapper.findByRoomId(roomId);
    }
    
    public List<Student> searchByName(String name) {
        return studentMapper.findByName(name);
    }
    
    @Transactional
    public Long create(Student student) {
        // 检查学号是否已存在
        Student existing = studentMapper.findByStudentNo(student.getStudentNo());
        if (existing != null) {
            throw new RuntimeException("学号已存在");
        }
        
        // 如果分配了房间，检查房间是否有效
        if (student.getRoomId() != null) {
            Room room = roomMapper.findById(student.getRoomId());
            if (room == null) {
                throw new RuntimeException("房间不存在");
            }
            
            // 检查房间是否已满
            if (room.getCurrentCount() >= room.getCapacity()) {
                throw new RuntimeException("房间已满，无法入住");
            }
            
            // 检查性别匹配
            Building building = buildingMapper.findById(room.getBuildingId());
            if (!isGenderMatch(student.getGender(), building.getGenderType())) {
                throw new RuntimeException("性别与楼栋类型不匹配");
            }
            
            // 增加房间入住人数
            roomMapper.incrementCount(room.getId());
        }
        
        student.setStatus(1);
        if (student.getCheckInDate() == null) {
            student.setCheckInDate(LocalDateTime.now());
        }
        
        studentMapper.insert(student);
        return student.getId();
    }
    
    @Transactional
    public void update(Student student) {
        Student existing = studentMapper.findById(student.getId());
        if (existing == null) {
            throw new RuntimeException("学生不存在");
        }
        
        // 检查学号是否被其他学生使用
        Student duplicate = studentMapper.findByStudentNo(student.getStudentNo());
        if (duplicate != null && !duplicate.getId().equals(student.getId())) {
            throw new RuntimeException("学号已存在");
        }
        
        // 如果更换房间
        if (student.getRoomId() != null && !student.getRoomId().equals(existing.getRoomId())) {
            // 减少原房间人数
            if (existing.getRoomId() != null) {
                roomMapper.decrementCount(existing.getRoomId());
            }
            
            // 增加新房间人数
            Room newRoom = roomMapper.findById(student.getRoomId());
            if (newRoom != null) {
                if (newRoom.getCurrentCount() >= newRoom.getCapacity()) {
                    throw new RuntimeException("新房间已满");
                }
                roomMapper.incrementCount(newRoom.getId());
            }
        }
        
        studentMapper.update(student);
    }
    
    @Transactional
    public void checkOut(Long id) {
        Student student = studentMapper.findById(id);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        if (student.getStatus() == 0) {
            throw new RuntimeException("学生已退宿");
        }
        
        // 减少房间入住人数
        if (student.getRoomId() != null) {
            roomMapper.decrementCount(student.getRoomId());
        }
        
        student.setStatus(0);
        student.setCheckOutDate(LocalDateTime.now());
        studentMapper.update(student);
    }
    
    @Transactional
    public void delete(Long id) {
        Student student = studentMapper.findById(id);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }
        
        // 如果学生还在住，先退宿
        if (student.getStatus() == 1 && student.getRoomId() != null) {
            roomMapper.decrementCount(student.getRoomId());
        }
        
        studentMapper.deleteById(id);
    }
    
    @Transactional
    public void relocate(Long studentId, Long newRoomId, Long newBedId) {
        Student student = studentMapper.findById(studentId);
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }

        Room newRoom = roomMapper.findById(newRoomId);
        if (newRoom == null) {
            throw new RuntimeException("目标房间不存在");
        }
        if (newRoom.getCurrentCount() >= newRoom.getCapacity()) {
            throw new RuntimeException("目标房间已满");
        }
        if (newRoom.getIsActive() != 1) {
            throw new RuntimeException("目标房间已停用");
        }

        // 校验性别匹配
        Building building = buildingMapper.findById(newRoom.getBuildingId());
        if (!isGenderMatch(student.getGender(), building.getGenderType())) {
            throw new RuntimeException("学生性别与目标楼栋类型不匹配");
        }

        Bed bed = bedMapper.findById(newBedId);
        if (bed == null || !bed.getRoomId().equals(newRoomId)) {
            throw new RuntimeException("床位不存在或不属于目标房间");
        }
        if (bed.getIsOccupied() == 1) {
            throw new RuntimeException("该床位已被占用");
        }

        // 释放旧房间/床位
        if (student.getRoomId() != null) {
            roomMapper.decrementCount(student.getRoomId());
            List<Bed> oldBeds = bedMapper.findByRoomId(student.getRoomId());
            for (Bed oldBed : oldBeds) {
                if (student.getBedNumber() != null && student.getBedNumber().equals(oldBed.getBedNumber())) {
                    bedMapper.updateOccupied(oldBed.getId(), 0);
                    break;
                }
            }
        }

        // 占用新房间/床位
        roomMapper.incrementCount(newRoomId);
        bedMapper.updateOccupied(newBedId, 1);

        student.setRoomId(newRoomId);
        student.setBedNumber(bed.getBedNumber());
        student.setCheckInDate(LocalDateTime.now());
        studentMapper.update(student);
    }

    /**
     * 检查学生性别是否与楼栋类型匹配
     */
    private boolean isGenderMatch(String studentGender, String buildingType) {
        if (buildingType == null) return true;
        String buildingTypeLower = buildingType.toLowerCase();
        if ("男".equals(studentGender) && "male".equals(buildingTypeLower)) return true;
        if ("女".equals(studentGender) && "female".equals(buildingTypeLower)) return true;
        if ("mixed".equals(buildingTypeLower)) return true;
        return false;
    }
}