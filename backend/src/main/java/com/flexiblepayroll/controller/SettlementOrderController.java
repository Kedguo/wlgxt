package com.flexiblepayroll.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flexiblepayroll.entity.SettlementOrder;
import com.flexiblepayroll.service.SettlementOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 结算单控制器
 */
@RestController
@RequestMapping("/api/settlement")
public class SettlementOrderController {

    @Autowired
    private SettlementOrderService settlementOrderService;

    /**
     * 获取结算单列表（分页）
     */
    @GetMapping("/page")
    public ResponseEntity<Page<SettlementOrder>> getSettlementPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                                                @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<SettlementOrder> page = settlementOrderService.page(new Page<>(pageNum, pageSize));
        return ResponseEntity.ok(page);
    }

    /**
     * 获取结算单详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<SettlementOrder> getSettlementById(@PathVariable Long id) {
        SettlementOrder settlement = settlementOrderService.getById(id);
        return ResponseEntity.ok(settlement);
    }

    /**
     * 新增结算单
     */
    @PostMapping
    public ResponseEntity<Boolean> addSettlement(@RequestBody SettlementOrder settlement) {
        boolean success = settlementOrderService.save(settlement);
        return ResponseEntity.ok(success);
    }

    /**
     * 更新结算单信息
     */
    @PutMapping
    public ResponseEntity<Boolean> updateSettlement(@RequestBody SettlementOrder settlement) {
        boolean success = settlementOrderService.updateById(settlement);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除结算单
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteSettlement(@PathVariable Long id) {
        boolean success = settlementOrderService.removeById(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量删除结算单
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = settlementOrderService.removeByIds(ids);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量导入结算名单
     */
    @PostMapping("/import")
    public ResponseEntity<String> importSettlement(@RequestParam("file") MultipartFile file) {
        // TODO: 实现Excel文件导入逻辑
        // 1. 解析Excel文件
        // 2. 自动计算个税
        // 3. 批量保存结算单
        return ResponseEntity.ok("导入成功");
    }

    /**
     * 下载Excel模板
     */
    @GetMapping("/template")
    public ResponseEntity<String> downloadTemplate() {
        // TODO: 实现Excel模板下载逻辑
        return ResponseEntity.ok("模板下载成功");
    }
}
