package com.flexiblepayroll.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flexiblepayroll.entity.SysUser;
import com.flexiblepayroll.service.SysUserService;
import com.flexiblepayroll.util.PasswordEncoderUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统用户控制器
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 获取用户列表（分页）
     */
    @GetMapping("/page")
    public ResponseEntity<Page<SysUser>> getUserPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<SysUser> page = sysUserService.page(new Page<>(pageNum, pageSize));
        return ResponseEntity.ok(page);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<SysUser> getUserById(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * 新增用户
     */
    @PostMapping
    public ResponseEntity<Boolean> addUser(@RequestBody SysUser user) {
        // 对密码进行加密
        if (user.getPassword() != null) {
            user.setPassword(PasswordEncoderUtil.encodePassword(user.getPassword()));
        }
        // 设置创建时间
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        boolean success = sysUserService.save(user);
        return ResponseEntity.ok(success);
    }

    /**
     * 更新用户信息
     */
    @PutMapping
    public ResponseEntity<Boolean> updateUser(@RequestBody SysUser user) {
        // 如果更新时提供了新密码，则加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            // 检查是否已经是加密密码（BCrypt密码通常以$2a$开头，长度固定）
            if (!user.getPassword().startsWith("$2a$") || user.getPassword().length() != 60) {
                user.setPassword(PasswordEncoderUtil.encodePassword(user.getPassword()));
            }
        }
        // 设置更新时间
        user.setUpdateTime(LocalDateTime.now());
        boolean success = sysUserService.updateById(user);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteUser(@PathVariable Long id) {
        boolean success = sysUserService.removeById(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = sysUserService.removeByIds(ids);
        return ResponseEntity.ok(success);
    }
}