package com.flexiblepayroll.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flexiblepayroll.entity.FundFlow;
import com.flexiblepayroll.service.FundFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资金流水控制器
 */
@RestController
@RequestMapping("/api/fund")
public class FundFlowController {

    @Autowired
    private FundFlowService fundFlowService;

    /**
     * 获取资金流水列表（分页）
     */
    @GetMapping("/page")
    public ResponseEntity<Page<FundFlow>> getFundFlowPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                                       @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<FundFlow> page = fundFlowService.page(new Page<>(pageNum, pageSize));
        return ResponseEntity.ok(page);
    }

    /**
     * 获取资金流水详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<FundFlow> getFundFlowById(@PathVariable Long id) {
        FundFlow fundFlow = fundFlowService.getById(id);
        return ResponseEntity.ok(fundFlow);
    }

    /**
     * 新增资金流水
     */
    @PostMapping
    public ResponseEntity<Boolean> addFundFlow(@RequestBody FundFlow fundFlow) {
        boolean success = fundFlowService.save(fundFlow);
        return ResponseEntity.ok(success);
    }

    /**
     * 更新资金流水信息
     */
    @PutMapping
    public ResponseEntity<Boolean> updateFundFlow(@RequestBody FundFlow fundFlow) {
        boolean success = fundFlowService.updateById(fundFlow);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除资金流水
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteFundFlow(@PathVariable Long id) {
        boolean success = fundFlowService.removeById(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量删除资金流水
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = fundFlowService.removeByIds(ids);
        return ResponseEntity.ok(success);
    }

    /**
     * 生成打款记录
     */
    @PostMapping("/generate-payment")
    public ResponseEntity<String> generatePayment(@RequestParam Long settlementId) {
        // TODO: 实现打款记录生成逻辑
        return ResponseEntity.ok("打款记录生成成功");
    }
}
