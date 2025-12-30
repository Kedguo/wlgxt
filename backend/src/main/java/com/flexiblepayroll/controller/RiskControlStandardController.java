package com.flexiblepayroll.controller;

import com.flexiblepayroll.common.Result;
import com.flexiblepayroll.entity.RiskControlStandard;
import com.flexiblepayroll.service.RiskControlStandardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 风控标准管理控制器
 */
@RestController
@RequestMapping("/admin/risk-control/standard")
public class RiskControlStandardController {
    
    @Autowired
    private RiskControlStandardService riskControlStandardService;
    
    /**
     * 获取所有风控标准
     */
    @GetMapping("/list")
    public Result<List<RiskControlStandard>> getStandardList() {
        List<RiskControlStandard> standards = riskControlStandardService.list();
        return Result.ok(standards);
    }
    
    /**
     * 获取默认风控标准
     */
    @GetMapping("/default")
    public Result<RiskControlStandard> getDefaultStandard() {
        RiskControlStandard standard = riskControlStandardService.getDefaultStandard();
        return Result.ok(standard);
    }
    
    /**
     * 根据行业获取适用标准
     */
    @GetMapping("/by-industry")
    public Result<List<RiskControlStandard>> getStandardsByIndustry(@RequestParam("industry") String industry) {
        List<RiskControlStandard> standards = riskControlStandardService.getStandardsByIndustry(industry);
        return Result.ok(standards);
    }
    
    /**
     * 添加风控标准
     */
    @PostMapping("/add")
    public Result<Boolean> addStandard(@RequestBody RiskControlStandard standard) {
        boolean result = riskControlStandardService.save(standard);
        return Result.ok(result);
    }
    
    /**
     * 更新风控标准
     */
    @PutMapping("/update")
    public Result<Boolean> updateStandard(@RequestBody RiskControlStandard standard) {
        boolean result = riskControlStandardService.updateById(standard);
        return Result.ok(result);
    }
    
    /**
     * 删除风控标准
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteStandard(@PathVariable("id") Long id) {
        boolean result = riskControlStandardService.removeById(id);
        return Result.ok(result);
    }
    
    /**
     * 启用风控标准（同时禁用其他默认标准）
     */
    @PutMapping("/enable/{id}")
    public Result<Boolean> enableStandard(@PathVariable("id") Long id) {
        boolean result = riskControlStandardService.enableStandard(id);
        return Result.ok(result);
    }
}
