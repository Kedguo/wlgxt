package com.flexiblepayroll.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flexiblepayroll.entity.Invoice;
import com.flexiblepayroll.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 发票控制器
 */
@RestController
@RequestMapping("/api/invoice")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    /**
     * 获取发票列表（分页）
     */
    @GetMapping("/page")
    public ResponseEntity<Page<Invoice>> getInvoicePage(@RequestParam(defaultValue = "1") Integer pageNum,
                                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Invoice> page = invoiceService.page(new Page<>(pageNum, pageSize));
        return ResponseEntity.ok(page);
    }

    /**
     * 获取发票详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Invoice> getInvoiceById(@PathVariable Long id) {
        Invoice invoice = invoiceService.getById(id);
        return ResponseEntity.ok(invoice);
    }

    /**
     * 新增发票
     */
    @PostMapping
    public ResponseEntity<Boolean> addInvoice(@RequestBody Invoice invoice) {
        boolean success = invoiceService.save(invoice);
        return ResponseEntity.ok(success);
    }

    /**
     * 更新发票信息
     */
    @PutMapping
    public ResponseEntity<Boolean> updateInvoice(@RequestBody Invoice invoice) {
        boolean success = invoiceService.updateById(invoice);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除发票
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteInvoice(@PathVariable Long id) {
        boolean success = invoiceService.removeById(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量删除发票
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = invoiceService.removeByIds(ids);
        return ResponseEntity.ok(success);
    }

    /**
     * 自动匹配开票类目
     */
    @PostMapping("/match-category")
    public ResponseEntity<String> matchInvoiceCategory(@RequestParam String serviceType) {
        // TODO: 实现开票类目自动匹配逻辑
        return ResponseEntity.ok("匹配成功");
    }
}
