package com.flexiblepayroll.controller;

import com.flexiblepayroll.entity.Contract;
import com.flexiblepayroll.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 合同控制器
 */
@RestController
@RequestMapping("/api/contract")
public class ContractController {

    @Autowired
    private ContractService contractService;
    
    /**
     * 根据企业ID获取合同列表
     */
    @GetMapping("/enterprise/{enterpriseId}")
    public ResponseEntity<List<Contract>> getContractsByEnterpriseId(@PathVariable Long enterpriseId) {
        List<Contract> contracts = contractService.getContractsByEnterpriseId(enterpriseId);
        return ResponseEntity.ok(contracts);
    }
    
    /**
     * 生成合同
     */
    @PostMapping("/generate")
    public ResponseEntity<Boolean> generateContract(@RequestParam Long enterpriseId, @RequestParam Integer contractType) {
        boolean success = contractService.generateContract(enterpriseId, contractType);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 导出合同
     */
    @GetMapping("/export/{contractId}")
    public ResponseEntity<String> exportContract(@PathVariable Long contractId) {
        String fileUrl = contractService.exportContract(contractId);
        return ResponseEntity.ok(fileUrl);
    }
    
    /**
     * 确认合同
     */
    @PutMapping("/confirm/{contractId}")
    public ResponseEntity<Boolean> confirmContract(@PathVariable Long contractId, @RequestParam String confirmer, @RequestParam String confirmerPhone) {
        boolean success = contractService.confirmContract(contractId, confirmer, confirmerPhone);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 发送签约短信
     */
    @PostMapping("/send-sms/{contractId}")
    public ResponseEntity<Boolean> sendSignSms(@PathVariable Long contractId) {
        boolean success = contractService.sendSignSms(contractId);
        return ResponseEntity.ok(success);
    }

    /**
     * 上传最终版本合同
     */
    @PostMapping("/upload-final/{contractId}")
    public ResponseEntity<Boolean> uploadFinalContract(@PathVariable Long contractId, @RequestParam String finalFileUrl, @RequestParam String adminConfirmer) {
        boolean success = contractService.uploadFinalContract(contractId, finalFileUrl, adminConfirmer);
        return ResponseEntity.ok(success);
    }
}
