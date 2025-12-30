package com.flexiblepayroll.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flexiblepayroll.dto.FreelancerExcelDTO;
import com.flexiblepayroll.entity.Freelancer;
import com.flexiblepayroll.service.FreelancerService;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 灵工档案控制器
 */
@RestController
@RequestMapping("/api/freelancer")
public class FreelancerController {

    @Autowired
    private FreelancerService freelancerService;

    /**
     * 获取灵工列表（分页）
     */
    @GetMapping("/page")
    public ResponseEntity<Page<Freelancer>> getFreelancerPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Freelancer> page = freelancerService.page(new Page<>(pageNum, pageSize));
        return ResponseEntity.ok(page);
    }

    /**
     * 获取灵工详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Freelancer> getFreelancerById(@PathVariable Long id) {
        Freelancer freelancer = freelancerService.getById(id);
        return ResponseEntity.ok(freelancer);
    }

    /**
     * 新增灵工
     */
    @PostMapping
    public ResponseEntity<Boolean> addFreelancer(@RequestBody Freelancer freelancer) {
        boolean success = freelancerService.save(freelancer);
        return ResponseEntity.ok(success);
    }

    /**
     * 更新灵工信息
     */
    @PutMapping
    public ResponseEntity<Boolean> updateFreelancer(@RequestBody Freelancer freelancer) {
        boolean success = freelancerService.updateById(freelancer);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除灵工
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteFreelancer(@PathVariable Long id) {
        boolean success = freelancerService.removeById(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量删除灵工
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = freelancerService.removeByIds(ids);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 导入灵工Excel
     */
    @PostMapping("/import-excel")
    public ResponseEntity<Boolean> importExcel(@RequestParam("file") MultipartFile file, 
                                             @RequestParam(value = "requireIdCardVerification", defaultValue = "false") boolean requireIdCardVerification) {
        try {
            // 读取Excel文件
            List<FreelancerExcelDTO> excelDataList = new ArrayList<>();
            
            EasyExcel.read(file.getInputStream(), FreelancerExcelDTO.class, new PageReadListener<FreelancerExcelDTO>(dataList -> {
                excelDataList.addAll(dataList);
            })).sheet().doRead();
            
            // 转换为实体类并保存
            List<Freelancer> freelancerList = new ArrayList<>();
            for (FreelancerExcelDTO dto : excelDataList) {
                Freelancer freelancer = new Freelancer();
                BeanUtils.copyProperties(dto, freelancer);
                
                // 处理性别字段（Excel中可能是"男"/"女"，转换为1/0）
                if ("男".equals(dto.getGender())) {
                    freelancer.setGender(1);
                } else if ("女".equals(dto.getGender())) {
                    freelancer.setGender(0);
                } else {
                    freelancer.setGender(1); // 默认男性
                }
                
                // 处理状态字段（Excel中可能是"正常"/"禁用"，转换为1/0）
                if ("正常".equals(dto.getStatus())) {
                    freelancer.setStatus(1);
                } else if ("禁用".equals(dto.getStatus())) {
                    freelancer.setStatus(0);
                } else {
                    freelancer.setStatus(1); // 默认正常
                }
                
                // 身份证正反面验证开关处理
                if (requireIdCardVerification) {
                    // 这里可以添加身份证验证逻辑
                    // 例如：验证身份证号码格式、调用第三方接口验证身份证信息等
                    // 目前仅作简单示例
                    if (dto.getIdCard() == null || dto.getIdCard().length() != 18) {
                        throw new IllegalArgumentException("身份证号码格式不正确: " + dto.getIdCard());
                    }
                }
                
                // 处理结算金额和是否可结算状态
                freelancer.setSettlementAmount(dto.getSettlementAmount());
                if (dto.getSettlementAmount() != null && dto.getSettlementAmount().compareTo(BigDecimal.ZERO) > 0) {
                    freelancer.setCanSettle(true);
                } else {
                    freelancer.setCanSettle(false);
                }
                
                freelancerList.add(freelancer);
            }
            
            // 批量保存
            boolean success = freelancerService.saveBatch(freelancerList);
            return ResponseEntity.ok(success);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(false);
        }
    }
    
    /**
     * 下载Excel模板
     */
    @GetMapping("/download-template")
    public ResponseEntity<InputStreamResource> downloadTemplate() throws IOException {
        // 创建模板数据
        List<FreelancerExcelDTO> templateData = new ArrayList<>();
        FreelancerExcelDTO template = new FreelancerExcelDTO();
        template.setName("张三");
        template.setIdCard("110101198001011234");
        template.setGender("男");
        template.setPhone("13800138000");
        template.setBankName("中国工商银行北京朝阳支行");
        template.setBankCard("6222021101001234567");
        template.setSettlementAmount(new BigDecimal(10000));
        templateData.add(template);

        // 写入Excel到字节流
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        EasyExcel.write(out, FreelancerExcelDTO.class).sheet("灵工导入模板").doWrite(templateData);
        ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());

        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=灵工导入模板.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(new InputStreamResource(in));
    }
}
