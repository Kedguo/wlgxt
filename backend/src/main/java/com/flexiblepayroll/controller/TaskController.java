package com.flexiblepayroll.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flexiblepayroll.entity.Task;
import com.flexiblepayroll.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 任务控制器
 */
@RestController
@RequestMapping("/api/task")
public class TaskController {

    @Autowired
    private TaskService taskService;

    /**
     * 获取任务列表（分页）
     */
    @GetMapping("/page")
    public ResponseEntity<Page<Task>> getTaskPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Task> page = taskService.page(new Page<>(pageNum, pageSize));
        return ResponseEntity.ok(page);
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        Task task = taskService.getById(id);
        return ResponseEntity.ok(task);
    }

    /**
     * 新增任务
     */
    @PostMapping
    public ResponseEntity<Boolean> addTask(@RequestBody Task task) {
        boolean success = taskService.save(task);
        return ResponseEntity.ok(success);
    }

    /**
     * 更新任务信息
     */
    @PutMapping
    public ResponseEntity<Boolean> updateTask(@RequestBody Task task) {
        boolean success = taskService.updateById(task);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除任务
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteTask(@PathVariable Long id) {
        boolean success = taskService.removeById(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量删除任务
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = taskService.removeByIds(ids);
        return ResponseEntity.ok(success);
    }
}
