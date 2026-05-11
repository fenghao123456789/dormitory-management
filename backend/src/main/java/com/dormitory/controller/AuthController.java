package com.dormitory.controller;

import com.dormitory.model.User;
import com.dormitory.service.UserService;
import com.dormitory.utils.JwtUtils;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final UserService userService;
    private final JwtUtils jwtUtils;
    
    public AuthController(UserService userService, JwtUtils jwtUtils) {
        this.userService = userService;
        this.jwtUtils = jwtUtils;
    }
    
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        
        if (userService.exists(user.getUsername())) {
            result.put("code", 400);
            result.put("message", "用户名已存在");
            return ResponseEntity.badRequest().body(result);
        }
        
        Long userId = userService.register(user);
        
        result.put("code", 201);
        result.put("message", "注册成功");
        result.put("data", Map.of("userId", userId));
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        Map<String, Object> result = new HashMap<>();
        String username = loginData.get("username");
        String password = loginData.get("password");
        
        User user = userService.findByUsername(username);
        
        if (user == null) {
            result.put("code", 401);
            result.put("message", "用户名或密码错误");
            return ResponseEntity.status(401).body(result);
        }
        
        if (user.getStatus() == 0) {
            result.put("code", 401);
            result.put("message", "账号已被禁用，请联系管理员");
            return ResponseEntity.status(401).body(result);
        }
        
        if (!userService.verifyPassword(password, user.getPassword())) {
            result.put("code", 401);
            result.put("message", "用户名或密码错误");
            return ResponseEntity.status(401).body(result);
        }
        
        String token = jwtUtils.generateToken(user);
        
        result.put("code", 200);
        result.put("message", "登录成功");
        
        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("username", user.getUsername());
        userData.put("nickname", user.getNickname() != null ? user.getNickname() : user.getUsername());
        userData.put("role", user.getRole());
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", userData);
        
        result.put("data", data);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", user);
        return ResponseEntity.ok(result);
    }
    
    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(@RequestBody Map<String, String> profileData) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username);
        
        user.setNickname(profileData.get("nickname"));
        user.setPhone(profileData.get("phone"));
        user.setEmail(profileData.get("email"));
        
        userService.updateProfile(user);
        
        User updated = userService.findById(user.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "信息更新成功");
        result.put("data", updated);
        return ResponseEntity.ok(result);
    }
    
    @PutMapping("/password")
    public ResponseEntity<Map<String, Object>> changePassword(@RequestBody Map<String, String> passwordData) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username);
        
        String oldPassword = passwordData.get("oldPassword");
        String newPassword = passwordData.get("newPassword");
        
        if (!userService.verifyPassword(oldPassword, user.getPassword())) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400);
            result.put("message", "原密码错误");
            return ResponseEntity.badRequest().body(result);
        }
        
        userService.updatePassword(user.getId(), newPassword);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "密码修改成功");
        return ResponseEntity.ok(result);
    }
}