package com.dormitory.controller;

import com.dormitory.mapper.UserMapper;
import com.dormitory.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    
    public UserController(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }
    
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.findByUsername(username);
        
        Map<String, Object> result = new HashMap<>();
        if (user == null) {
            result.put("code", 404);
            result.put("message", "用户不存在");
            return ResponseEntity.status(404).body(result);
        }
        
        // 不返回密码
        user.setPassword(null);
        
        result.put("code", 200);
        result.put("data", user);
        return ResponseEntity.ok(result);
    }
    
    @PutMapping("/me")
    public ResponseEntity<Map<String, Object>> updateCurrentUser(
            Authentication authentication,
            @RequestBody User userUpdate) {
        
        String username = authentication.getName();
        User existingUser = userMapper.findByUsername(username);
        
        if (existingUser == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 404);
            result.put("message", "用户不存在");
            return ResponseEntity.status(404).body(result);
        }
        
        // 只允许更新特定字段
        existingUser.setNickname(userUpdate.getNickname());
        existingUser.setPhone(userUpdate.getPhone());
        existingUser.setEmail(userUpdate.getEmail());
        
        // 如果要更新密码
        if (userUpdate.getPassword() != null && !userUpdate.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userUpdate.getPassword()));
        }
        
        userMapper.update(existingUser);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "更新成功");
        return ResponseEntity.ok(result);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> list() {
        List<User> users = userMapper.findAll();
        
        // 不返回密码
        users.forEach(u -> u.setPassword(null));
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", users);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        User user = userMapper.findById(id);
        
        Map<String, Object> result = new HashMap<>();
        if (user == null) {
            result.put("code", 404);
            result.put("message", "用户不存在");
            return ResponseEntity.status(404).body(result);
        }
        
        user.setPassword(null);
        result.put("code", 200);
        result.put("data", user);
        return ResponseEntity.ok(result);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateUser(
            @PathVariable Long id,
            @RequestBody User userUpdate) {
        
        User existingUser = userMapper.findById(id);
        if (existingUser == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 404);
            result.put("message", "用户不存在");
            return ResponseEntity.status(404).body(result);
        }
        
        existingUser.setNickname(userUpdate.getNickname());
        existingUser.setPhone(userUpdate.getPhone());
        existingUser.setEmail(userUpdate.getEmail());
        
        if (userUpdate.getRole() != null) {
            existingUser.setRole(userUpdate.getRole());
        }
        
        if (userUpdate.getPassword() != null && !userUpdate.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userUpdate.getPassword()));
        }
        
        userMapper.update(existingUser);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "更新成功");
        return ResponseEntity.ok(result);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 404);
            result.put("message", "用户不存在");
            return ResponseEntity.status(404).body(result);
        }
        
        userMapper.deleteById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "删除成功");
        return ResponseEntity.ok(result);
    }
}