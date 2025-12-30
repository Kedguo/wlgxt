package com.flexiblepayroll.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flexiblepayroll.entity.Contract;
import com.flexiblepayroll.entity.ContractTemplate;
import com.flexiblepayroll.entity.Enterprise;
import com.flexiblepayroll.mapper.ContractMapper;
import com.flexiblepayroll.service.ContractService;
import com.flexiblepayroll.service.ContractTemplateService;
import com.flexiblepayroll.service.EnterpriseService;
import com.flexiblepayroll.service.SmsService;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.property.TextAlignment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 合同Service实现类
 */
@Service
public class ContractServiceImpl extends ServiceImpl<ContractMapper, Contract> implements ContractService {

    @Autowired
    private EnterpriseService enterpriseService;
    
    @Autowired
    private ContractTemplateService contractTemplateService;
    
    @Autowired
    private SmsService smsService;
    
    @Override
    public List<Contract> getContractsByEnterpriseId(Long enterpriseId) {
        return baseMapper.selectList(
                com.baomidou.mybatisplus.core.conditions.query.QueryWrapper.<Contract>lambdaQuery()
                .eq(Contract::getEnterpriseId, enterpriseId)
                .orderByDesc(Contract::getCreateTime)
        );
    }
    
    @Override
    public boolean generateContract(Long enterpriseId, Integer contractType) {
        try {
            // 获取企业信息
            Enterprise enterprise = enterpriseService.getById(enterpriseId);
            if (enterprise == null) {
                return false;
            }
            
            // 获取合同模板
            ContractTemplate template = contractTemplateService.getDefaultTemplate(contractType);
            if (template == null) {
                return false;
            }
            
            // 生成合同内容（替换模板变量）
            String contractContent = fillTemplate(template.getTemplateContent(), enterprise);
            
            // 生成合同文件URL（实际项目中应该生成真实的PDF文件）
            String contractUrl = "contracts/" + UUID.randomUUID().toString() + ".pdf";
            
            // 创建合同记录
            Contract contract = new Contract();
            contract.setEnterpriseId(enterpriseId);
            contract.setContractType(contractType);
            contract.setContractName(template.getTemplateName());
            contract.setContractContent(contractContent);
            contract.setContractUrl(contractUrl);
            contract.setStatus(1); // 待确认
            contract.setCreateTime(LocalDateTime.now());
            contract.setUpdateTime(LocalDateTime.now());
            
            return save(contract);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public String exportContract(Long contractId) {
        try {
            // 根据合同ID获取合同信息
            Contract contract = getById(contractId);
            if (contract == null) {
                return null;
            }
            
            // 创建合同导出目录
            String exportDir = "exported_contracts/";
            File dir = new File(exportDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 生成PDF文件路径
            String fileName = UUID.randomUUID().toString() + ".pdf";
            String filePath = exportDir + fileName;
            
            // 创建PDF文件
            PdfWriter writer = new PdfWriter(filePath);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);
            
            // 添加合同内容
            document.add(new Paragraph(contract.getContractName())
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(20f));
            
            document.add(new Paragraph("\n合同内容：\n" + contract.getContractContent())
                    .setFontSize(12f));
            
            document.add(new Paragraph("\n生成时间：" + LocalDateTime.now().toString())
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setFontSize(10f));
            
            // 关闭文档
            document.close();
            
            // 返回PDF文件URL
            return filePath;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    @Override
    public boolean confirmContract(Long contractId, String confirmer, String confirmerPhone) {
        try {
            Contract contract = getById(contractId);
            if (contract == null) {
                return false;
            }
            
            // 更新合同状态
            contract.setStatus(2); // 已确认
            contract.setClientConfirmer(confirmer);
            contract.setClientConfirmerPhone(confirmerPhone);
            contract.setConfirmTime(LocalDateTime.now());
            contract.setUpdateTime(LocalDateTime.now());
            
            return updateById(contract);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean sendSignSms(Long contractId) {
        try {
            // 1. 根据合同ID获取合同信息
            Contract contract = getById(contractId);
            if (contract == null) {
                return false;
            }
            
            // 2. 获取企业信息，包括联系人电话
            Enterprise enterprise = enterpriseService.getById(contract.getEnterpriseId());
            if (enterprise == null) {
                return false;
            }
            
            // 3. 调用短信服务发送签约短信
            String phoneNumber = enterprise.getContactPhone();
            String contractName = contract.getContractName();
            
            return smsService.sendSignSms(phoneNumber, contractName);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean uploadFinalContract(Long contractId, String finalFileUrl, String adminConfirmer) {
        try {
            Contract contract = getById(contractId);
            if (contract == null) {
                return false;
            }

            // 更新合同信息
            contract.setFinalFileUrl(finalFileUrl);
            contract.setAdminConfirmer(adminConfirmer);
            contract.setStatus(3); // 已签署
            contract.setUpdateTime(LocalDateTime.now());

            return updateById(contract);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 填充合同模板
     */
    private String fillTemplate(String templateContent, Enterprise enterprise) {
        // 简单的字符串替换，实际项目中可能需要使用模板引擎
        return templateContent
                .replace("${enterpriseName}", enterprise.getEnterpriseName())
                .replace("${unifiedSocialCreditCode}", enterprise.getUnifiedSocialCreditCode())
                .replace("${legalPerson}", enterprise.getLegalPerson())
                .replace("${contactName}", enterprise.getContactName())
                .replace("${contactPhone}", enterprise.getContactPhone())
                .replace("${bankName}", enterprise.getBankName())
                .replace("${bankAccount}", enterprise.getBankAccount())
                .replace("${createTime}", LocalDateTime.now().toString());
    }
}
