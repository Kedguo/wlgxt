package com.flexiblepayroll.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flexiblepayroll.entity.Enterprise;
import com.flexiblepayroll.service.ContractService;
import com.flexiblepayroll.service.EnterpriseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 企业信息控制器
 */
@RestController
@RequestMapping("/api/company")
public class CompanyController {

    @Autowired
    private EnterpriseService enterpriseService;
    
    @Autowired
    private ContractService contractService;

    /**
     * 获取企业列表（分页）
     */
    @GetMapping("/page")
    public ResponseEntity<Page<Enterprise>> getCompanyPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                                      @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Enterprise> page = enterpriseService.page(new Page<>(pageNum, pageSize));
        return ResponseEntity.ok(page);
    }

    /**
     * 获取企业详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Enterprise> getCompanyById(@PathVariable Long id) {
        Enterprise enterprise = enterpriseService.getById(id);
        return ResponseEntity.ok(enterprise);
    }

    /**
     * 新增企业
     */
    @PostMapping
    public ResponseEntity<Boolean> addCompany(@ModelAttribute Enterprise enterprise, 
                                             @RequestParam(value = "businessLicense", required = false) MultipartFile businessLicense,
                                             @RequestParam(value = "openingLicense", required = false) MultipartFile openingLicense,
                                             @RequestParam(value = "storeFrontPhotos", required = false) MultipartFile[] storeFrontPhotos,
                                             @RequestParam(value = "officePhotos", required = false) MultipartFile[] officePhotos,
                                             @RequestParam(value = "invoicePhotos", required = false) MultipartFile[] invoicePhotos,
                                             @RequestParam(value = "contractPdfs", required = false) MultipartFile[] contractPdfs,
                                             @RequestParam(value = "companyIntroductionPdfs", required = false) MultipartFile[] companyIntroductionPdfs) {
        try {
            // 处理文件上传
            handleFileUploads(enterprise, businessLicense, openingLicense, storeFrontPhotos, officePhotos, invoicePhotos, contractPdfs, companyIntroductionPdfs);
            
            // 设置创建和更新时间
            enterprise.setCreateTime(LocalDateTime.now());
            enterprise.setUpdateTime(LocalDateTime.now());
            
            boolean success = enterpriseService.save(enterprise);
            return ResponseEntity.ok(success);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(false);
        }
    }

    /**
     * 更新企业信息
     */
    @PutMapping
    public ResponseEntity<Boolean> updateCompany(@ModelAttribute Enterprise enterprise, 
                                               @RequestParam(value = "businessLicense", required = false) MultipartFile businessLicense,
                                               @RequestParam(value = "openingLicense", required = false) MultipartFile openingLicense,
                                               @RequestParam(value = "storeFrontPhotos", required = false) MultipartFile[] storeFrontPhotos,
                                               @RequestParam(value = "officePhotos", required = false) MultipartFile[] officePhotos,
                                               @RequestParam(value = "invoicePhotos", required = false) MultipartFile[] invoicePhotos,
                                               @RequestParam(value = "contractPdfs", required = false) MultipartFile[] contractPdfs,
                                               @RequestParam(value = "companyIntroductionPdfs", required = false) MultipartFile[] companyIntroductionPdfs) {
        try {
            // 处理文件上传
            handleFileUploads(enterprise, businessLicense, openingLicense, storeFrontPhotos, officePhotos, invoicePhotos, contractPdfs, companyIntroductionPdfs);
            
            // 设置更新时间
            enterprise.setUpdateTime(LocalDateTime.now());
            
            boolean success = enterpriseService.updateById(enterprise);
            return ResponseEntity.ok(success);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(false);
        }
    }

    /**
     * 删除企业
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteCompany(@PathVariable Long id) {
        boolean success = enterpriseService.removeById(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量删除企业
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> deleteBatch(@RequestBody List<Long> ids) {
        boolean success = enterpriseService.removeByIds(ids);
        return ResponseEntity.ok(success);
    }

    /**
     * 审核企业
     */
    @PutMapping("/audit/{id}")
    public ResponseEntity<Boolean> auditCompany(@PathVariable Long id, @RequestParam Integer status, @RequestParam(required = false) String auditReason) {
        try {
            if (status == 1) {
                // 审核通过，调用新的approveEnterprise方法，该方法会处理登录信息生成和短信发送
                boolean success = enterpriseService.approveEnterprise(id);
                
                // 如果审核通过，触发合同生成逻辑
                if (success) {
                    // 生成灵活用工确认单（合同类型1）
                    contractService.generateContract(id, 1);
                    // 生成正式合同（合同类型2）
                    contractService.generateContract(id, 2);
                }
                
                return ResponseEntity.ok(success);
            } else {
                // 审核不通过，直接更新状态
                Enterprise enterprise = enterpriseService.getById(id);
                if (enterprise == null) {
                    return ResponseEntity.notFound().build();
                }
                
                // 更新审核状态
                enterprise.setStatus(status);
                enterprise.setUpdateTime(LocalDateTime.now());
                
                boolean success = enterpriseService.updateById(enterprise);
                return ResponseEntity.ok(success);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(false);
        }
    }

    /**
     * 上传企业资质文件
     */
    @PostMapping("/upload资质")
    public ResponseEntity<String> uploadQualification(@RequestParam("file") MultipartFile file,
                                                    @RequestParam("companyId") Long companyId,
                                                    @RequestParam("fileType") String fileType) {
        // TODO: 实现文件上传逻辑
        // 1. 保存文件到服务器
        // 2. 调用OCR识别服务
        // 3. 更新企业信息
        return ResponseEntity.ok("文件上传成功");
    }
    
    /**
     * 企业入驻申请
     * 公开接口，无需认证
     */
    @PostMapping("/register")
    public ResponseEntity<String> registerCompany(@ModelAttribute Enterprise enterprise, 
                                                 @RequestParam(value = "businessLicense", required = false) MultipartFile businessLicense,
                                                 @RequestParam(value = "openingLicense", required = false) MultipartFile openingLicense,
                                                 @RequestParam(value = "storeFrontPhotos", required = false) MultipartFile[] storeFrontPhotos,
                                                 @RequestParam(value = "officePhotos", required = false) MultipartFile[] officePhotos,
                                                 @RequestParam(value = "invoicePhotos", required = false) MultipartFile[] invoicePhotos,
                                                 @RequestParam(value = "contractPdfs", required = false) MultipartFile[] contractPdfs,
                                                 @RequestParam(value = "companyIntroductionPdfs", required = false) MultipartFile[] companyIntroductionPdfs) {
        try {
            // 处理文件上传
            handleFileUploads(enterprise, businessLicense, openingLicense, storeFrontPhotos, officePhotos, invoicePhotos, contractPdfs, companyIntroductionPdfs);
            
            // 设置默认状态为待审核
            enterprise.setStatus(0);
            enterprise.setCreateTime(LocalDateTime.now());
            enterprise.setUpdateTime(LocalDateTime.now());
            
            // 设置申请日期
            enterprise.setApplicationDate(LocalDateTime.now().toLocalDate());
            
            // 保存企业信息
            enterpriseService.save(enterprise);
            
            return ResponseEntity.ok("企业入驻申请提交成功！我们将尽快与您联系。");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("提交失败，请稍后重试");
        }
    }

    /**
     * 获取企业AI招募匹配授权状态
     */
    @GetMapping("/ai-recruitment-authorization/{id}")
    public ResponseEntity<Integer> getAiRecruitmentAuthorizationStatus(@PathVariable Long id) {
        Integer status = enterpriseService.getAiRecruitmentAuthorizationStatus(id);
        if (status == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(status);
    }
    
    /**
     * 更新企业AI招募匹配授权状态
     */
    @PutMapping("/ai-recruitment-authorization/{id}")
    public ResponseEntity<Boolean> updateAiRecruitmentAuthorizationStatus(@PathVariable Long id, @RequestParam Integer authorized) {
        boolean success = enterpriseService.updateAiRecruitmentAuthorizationStatus(id, authorized);
        return ResponseEntity.ok(success);
    }
    
    /**
     * 获取AI招募匹配系统链接
     */
    @GetMapping("/recruitment-matching-url/{id}")
    public ResponseEntity<String> getRecruitmentMatchingUrl(@PathVariable Long id) {
        String url = enterpriseService.getRecruitmentMatchingSystemUrl(id);
        return ResponseEntity.ok(url);
    }
    
    /**
     * 处理文件上传
     */
    private void handleFileUploads(Enterprise enterprise, MultipartFile businessLicense, MultipartFile openingLicense,
                                  MultipartFile[] storeFrontPhotos, MultipartFile[] officePhotos, MultipartFile[] invoicePhotos,
                                  MultipartFile[] contractPdfs, MultipartFile[] companyIntroductionPdfs) throws IOException {
        // 文件存储路径
        String uploadDir = "uploads/";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        // 处理营业执照
        if (businessLicense != null && !businessLicense.isEmpty()) {
            String fileName = saveFile(businessLicense, uploadDir);
            enterprise.setBusinessLicenseUrl(uploadDir + fileName);
        }
        
        // 处理开户许可证
        if (openingLicense != null && !openingLicense.isEmpty()) {
            String fileName = saveFile(openingLicense, uploadDir);
            enterprise.setAccountPermitUrl(uploadDir + fileName);
        }
        
        // 处理门头照片
        if (storeFrontPhotos != null && storeFrontPhotos.length > 0) {
            List<String> fileUrls = new ArrayList<>();
            for (MultipartFile file : storeFrontPhotos) {
                if (!file.isEmpty()) {
                    String fileName = saveFile(file, uploadDir);
                    fileUrls.add(uploadDir + fileName);
                }
            }
            if (!fileUrls.isEmpty()) {
                enterprise.setStoreFrontPhotoUrls(String.join(",", fileUrls));
            }
        }
        
        // 处理办公场景照片
        if (officePhotos != null && officePhotos.length > 0) {
            List<String> fileUrls = new ArrayList<>();
            for (MultipartFile file : officePhotos) {
                if (!file.isEmpty()) {
                    String fileName = saveFile(file, uploadDir);
                    fileUrls.add(uploadDir + fileName);
                }
            }
            if (!fileUrls.isEmpty()) {
                enterprise.setOfficePhotoUrls(String.join(",", fileUrls));
            }
        }
        
        // 处理发票图片
        if (invoicePhotos != null && invoicePhotos.length > 0) {
            List<String> fileUrls = new ArrayList<>();
            for (MultipartFile file : invoicePhotos) {
                if (!file.isEmpty()) {
                    String fileName = saveFile(file, uploadDir);
                    fileUrls.add(uploadDir + fileName);
                }
            }
            if (!fileUrls.isEmpty()) {
                enterprise.setInvoicePhotoUrls(String.join(",", fileUrls));
            }
        }
        
        // 处理合同PDF
        if (contractPdfs != null && contractPdfs.length > 0) {
            List<String> fileUrls = new ArrayList<>();
            for (MultipartFile file : contractPdfs) {
                if (!file.isEmpty()) {
                    String fileName = saveFile(file, uploadDir);
                    fileUrls.add(uploadDir + fileName);
                }
            }
            if (!fileUrls.isEmpty()) {
                enterprise.setContractPdfUrl(String.join(",", fileUrls));
            }
        }
        
        // 处理公司介绍PDF
        if (companyIntroductionPdfs != null && companyIntroductionPdfs.length > 0) {
            List<String> fileUrls = new ArrayList<>();
            for (MultipartFile file : companyIntroductionPdfs) {
                if (!file.isEmpty()) {
                    String fileName = saveFile(file, uploadDir);
                    fileUrls.add(uploadDir + fileName);
                }
            }
            if (!fileUrls.isEmpty()) {
                enterprise.setCompanyIntroductionPdfUrl(String.join(",", fileUrls));
            }
        }
    }
    
    /**
     * 保存单个文件
     */
    private String saveFile(MultipartFile file, String uploadDir) throws IOException {
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = StringUtils.getFilenameExtension(originalFileName);
        String fileName = UUID.randomUUID().toString() + "." + fileExtension;
        
        File targetFile = new File(uploadDir + fileName);
        file.transferTo(targetFile);
        
        return fileName;
    }
}