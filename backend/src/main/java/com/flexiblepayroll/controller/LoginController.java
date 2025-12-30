package com.flexiblepayroll.controller;

import com.flexiblepayroll.entity.SysUser;
import com.flexiblepayroll.service.SysUserService;
import com.flexiblepayroll.util.PasswordEncoderUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录控制器
 * 处理用户登录、登出等认证相关功能
 */
@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private SysUserService sysUserService;
    
    // 登录失败记录，用于实现账户锁定
    private static final ConcurrentHashMap<String, LoginFailureRecord> LOGIN_FAILURE_RECORDS = new ConcurrentHashMap<>();
    private static final int MAX_LOGIN_ATTEMPTS = 5; // 最大登录尝试次数
    private static final long LOCKOUT_DURATION = 60 * 1000; // 锁定时长（毫秒）
    
    // 登录失败记录类
    private static class LoginFailureRecord {
        private int failureCount;
        private long lockoutTime;
        
        public void incrementFailure() {
            this.failureCount++;
        }
        
        public boolean isLocked() {
            if (failureCount < MAX_LOGIN_ATTEMPTS) {
                return false;
            }
            // 如果已锁定但锁定时间已过期，则重置
            if (System.currentTimeMillis() > lockoutTime) {
                reset();
                return false;
            }
            return true;
        }
        
        public void lockAccount() {
            this.lockoutTime = System.currentTimeMillis() + LOCKOUT_DURATION;
        }
        
        public long getRemainingLockoutTime() {
            if (!isLocked()) return 0;
            return (lockoutTime - System.currentTimeMillis()) / 1000; // 返回秒数
        }
        
        public void reset() {
            this.failureCount = 0;
            this.lockoutTime = 0;
        }
    }

    /**
     * 用户登录
     * @param loginInfo 登录信息（用户名、密码和角色）
     * @param session HttpSession
     * @return 登录结果
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginInfo, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取用户名、密码和角色
        String username = loginInfo.get("username");
        String password = loginInfo.get("password");
        String role = loginInfo.get("role");
        
        // 参数校验
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password) || !StringUtils.hasText(role)) {
            result.put("success", false);
            result.put("message", "用户名、密码和角色不能为空");
            return ResponseEntity.badRequest().body(result);
        }
        
        // 检查账户是否被锁定（基于用户名）
        LoginFailureRecord failureRecord = LOGIN_FAILURE_RECORDS.computeIfAbsent(username, k -> new LoginFailureRecord());
        
        if (failureRecord.isLocked()) {
            long remainingTime = failureRecord.getRemainingLockoutTime();
            result.put("success", false);
            result.put("message", "账户已被临时锁定，请" + remainingTime + "秒后再试");
            result.put("lockout", true);
            result.put("remainingTime", remainingTime);
            return ResponseEntity.ok(result);
        }
        
        // 根据用户名查询用户
        SysUser user = sysUserService.lambdaQuery()
                .eq(SysUser::getUsername, username)
                .one();
        
        // 验证用户是否存在
        if (user == null) {
            // 增加失败次数
            failureRecord.incrementFailure();
            // 检查是否需要锁定账户
            if (failureRecord.failureCount >= MAX_LOGIN_ATTEMPTS) {
                failureRecord.lockAccount();
                result.put("success", false);
                result.put("message", "密码错误次数过多，账户已被临时锁定60秒");
                result.put("lockout", true);
                return ResponseEntity.ok(result);
            }
            result.put("success", false);
            result.put("message", "用户名、密码或角色不匹配");
            result.put("remainingAttempts", MAX_LOGIN_ATTEMPTS - failureRecord.failureCount);
            return ResponseEntity.ok(result);
        }
        
        // 验证用户状态
        if (user.getStatus() == 0) {
            result.put("success", false);
            result.put("message", "用户已被禁用");
            return ResponseEntity.ok(result);
        }
        
        // 验证角色
        if (!role.equals(user.getRoleId())) {
            // 增加失败次数
            failureRecord.incrementFailure();
            // 检查是否需要锁定账户
            if (failureRecord.failureCount >= MAX_LOGIN_ATTEMPTS) {
                failureRecord.lockAccount();
                result.put("success", false);
                result.put("message", "密码错误次数过多，账户已被临时锁定60秒");
                result.put("lockout", true);
                return ResponseEntity.ok(result);
            }
            result.put("success", false);
            result.put("message", "用户名、密码或角色不匹配");
            result.put("remainingAttempts", MAX_LOGIN_ATTEMPTS - failureRecord.failureCount);
            return ResponseEntity.ok(result);
        }
        
        // 验证密码 - 支持密码加密升级
        boolean passwordMatch = false;
        String storedPassword = user.getPassword();
        
        if (storedPassword != null) {
            // BCrypt加密密码以$2a$开头
            if (storedPassword.startsWith("$2a$")) {
                passwordMatch = PasswordEncoderUtil.matches(password, storedPassword);
            } else {
                // 兼容旧的明文密码
                passwordMatch = password.equals(storedPassword);
                // 如果明文密码匹配，自动升级为加密存储
                if (passwordMatch) {
                    user.setPassword(PasswordEncoderUtil.encodePassword(password));
                    sysUserService.updateById(user);
                }
            }
        }
        
        if (!passwordMatch) {
            // 增加失败次数
            failureRecord.incrementFailure();
            // 检查是否需要锁定账户
            if (failureRecord.failureCount >= MAX_LOGIN_ATTEMPTS) {
                failureRecord.lockAccount();
                result.put("success", false);
                result.put("message", "密码错误次数过多，账户已被临时锁定60秒");
                result.put("lockout", true);
                return ResponseEntity.ok(result);
            }
            result.put("success", false);
            result.put("message", "用户名、密码或角色不匹配");
            result.put("remainingAttempts", MAX_LOGIN_ATTEMPTS - failureRecord.failureCount);
            return ResponseEntity.ok(result);
        }
        
        // 登录成功，重置失败记录
        LOGIN_FAILURE_RECORDS.remove(username);
        
        // 登录成功，将用户信息存入session
        session.setAttribute("user", user);
        
        // 生成token
        String token = "token-" + System.currentTimeMillis() + "-" + user.getId();
        
        // 构建返回结果，不包含敏感信息
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("name", user.getRealName()); // 与前端保持一致
        userInfo.put("role", user.getRoleId()); // 与前端保持一致
        
        result.put("success", true);
        result.put("message", "登录成功");
        result.put("userInfo", userInfo); // 与前端保持一致
        result.put("token", token); // 添加token字段
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 用户登出
     * @param session HttpSession
     * @return 登出结果
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        // 清除session中的用户信息
        session.removeAttribute("user");
        session.invalidate();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "登出成功");
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取当前登录用户信息（GET方式）
     * 支持前端通过GET请求获取用户信息
     * @param session HttpSession
     * @return 用户信息
     */
    @GetMapping("/user/info")
    public ResponseEntity<Map<String, Object>> getUserInfo(HttpSession session) {
        return getCurrentUserInfo(session);
    }
    
    /**
     * 获取当前登录用户信息（POST方式）
     * 支持前端通过POST请求获取用户信息
     * @param session HttpSession
     * @return 用户信息
     */
    @PostMapping("/currentUser")
    public ResponseEntity<Map<String, Object>> getCurrentUser(HttpSession session) {
        return getCurrentUserInfo(session);
    }
    
    /**
     * 获取当前登录用户信息的公共方法
     * @param session HttpSession
     * @return 用户信息
     */
    private ResponseEntity<Map<String, Object>> getCurrentUserInfo(HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("user");
        Map<String, Object> result = new HashMap<>();
        
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户未登录");
            return ResponseEntity.ok(result);
        }
        
        // 构建返回结果，不包含敏感信息
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("name", user.getRealName()); // 与前端保持一致
        userInfo.put("role", user.getRoleId()); // 与前端保持一致
        
        result.put("success", true);
        result.put("userInfo", userInfo); // 与前端保持一致
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 修改密码
     * @param passwordInfo 密码信息（旧密码和新密码）
     * @param session HttpSession
     * @return 修改结果
     */
    @PostMapping("/changePassword")
    public ResponseEntity<Map<String, Object>> changePassword(@RequestBody Map<String, String> passwordInfo, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("user");
        Map<String, Object> result = new HashMap<>();
        
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户未登录");
            return ResponseEntity.ok(result);
        }
        
        // 获取旧密码和新密码
        String oldPassword = passwordInfo.get("oldPassword");
        String newPassword = passwordInfo.get("newPassword");
        
        // 参数校验
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            result.put("success", false);
            result.put("message", "密码不能为空");
            return ResponseEntity.badRequest().body(result);
        }
        
        // 验证旧密码 - 支持密码加密升级
        boolean passwordMatch = false;
        String storedPassword = user.getPassword();
        
        if (storedPassword != null) {
            if (storedPassword.startsWith("$2a$")) {
                passwordMatch = PasswordEncoderUtil.matches(oldPassword, storedPassword);
            } else {
                passwordMatch = oldPassword.equals(storedPassword);
            }
        }
        
        if (!passwordMatch) {
            result.put("success", false);
            result.put("message", "旧密码错误");
            return ResponseEntity.ok(result);
        }
        
        // 更新密码为加密格式
        user.setPassword(PasswordEncoderUtil.encodePassword(newPassword));
        boolean success = sysUserService.updateById(user);
        
        if (success) {
            result.put("success", true);
            result.put("message", "密码修改成功");
        } else {
            result.put("success", false);
            result.put("message", "密码修改失败");
        }
        
        return ResponseEntity.ok(result);
    }
}
