package com.flexiblepayroll.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flexiblepayroll.entity.SysRole;
import com.flexiblepayroll.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统角色控制器
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 获取角色列表（分页）
     */
    @GetMapping("/page")
    public ResponseEntity<Page<SysRole>> getRolePage(@RequestParam(defaultValue = "1") Integer pageNum,
                                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<SysRole> page = sysRoleService.page(new Page<>(pageNum, pageSize));
        return ResponseEntity.ok(page);
    }

    /**
     * 获取角色详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<SysRole> getRoleById(@PathVariable Long id) {
        SysRole role = sysRoleService.getById(id);
        return ResponseEntity.ok(role);
    }

    /**
     * 新增角色
     */
    @PostMapping
    public ResponseEntity<Boolean> addRole(@RequestBody SysRole role) {
        boolean success = sysRoleService.save(role);
        return ResponseEntity.ok(success);
    }

    /**
     * 更新角色信息
     */
    @PutMapping
    public ResponseEntity<Boolean> updateRole(@RequestBody SysRole role) {
        boolean success = sysRoleService.updateById(role);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteRole(@PathVariable Long id) {
        boolean success = sysRoleService.removeById(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量删除角色
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = sysRoleService.removeByIds(ids);
        return ResponseEntity.ok(success);
    }
}
