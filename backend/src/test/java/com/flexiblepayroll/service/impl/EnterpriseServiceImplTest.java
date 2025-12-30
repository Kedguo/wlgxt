package com.flexiblepayroll.service.impl;

import com.flexiblepayroll.entity.Enterprise;
import com.flexiblepayroll.mapper.EnterpriseMapper;
import com.flexiblepayroll.service.SmsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EnterpriseServiceImplTest {

    @Mock
    private EnterpriseMapper enterpriseMapper;

    @Mock
    private SmsService smsService;

    @InjectMocks
    private EnterpriseServiceImpl enterpriseService;

    private Enterprise enterprise;

    @BeforeEach
    void setUp() {
        // Initialize test data
        enterprise = new Enterprise();
        enterprise.setId(1L);
        enterprise.setEnterpriseName("测试企业");
        enterprise.setContactPhone("13800138000");
        enterprise.setStatus(0); // 0-待审核
        enterprise.setUpdateTime(LocalDateTime.now());
    }

    @Test
    void testApproveEnterprise_Success() {
        // Mock getById
        when(enterpriseMapper.selectById(1L)).thenReturn(enterprise);
        
        // Mock updateById
        when(enterpriseMapper.updateById(any(Enterprise.class))).thenReturn(1);
        
        // Mock smsService.sendOnboardingSuccessSms
        when(smsService.sendOnboardingSuccessSms(
                eq("13800138000"),
                eq("测试企业"),
                anyString(),
                anyString(),
                eq("https://www.example.com/enterprise/login")
        )).thenReturn(true);
        
        // Call the method to test
        boolean result = enterpriseService.approveEnterprise(1L);
        
        // Verify the result
        assertTrue(result);
        
        // Verify the enterprise status was updated
        assertEquals(1, enterprise.getStatus()); // 1-审核通过
        
        // Verify login credentials were generated
        assertNotNull(enterprise.getLoginAccount());
        assertNotNull(enterprise.getLoginPassword());
        assertFalse(enterprise.getLoginAccount().isEmpty());
        assertFalse(enterprise.getLoginPassword().isEmpty());
        
        // Verify login URL was set
        assertEquals("https://www.example.com/enterprise/login", enterprise.getClientLoginUrl());
        
        // Verify AI recruitment authorization default value
        assertEquals(0, enterprise.getAiRecruitmentAuthorized());
        
        // Verify that smsService.sendOnboardingSuccessSms was called
        verify(smsService, times(1)).sendOnboardingSuccessSms(
                eq("13800138000"),
                eq("测试企业"),
                anyString(),
                anyString(),
                eq("https://www.example.com/enterprise/login")
        );
        
        // Verify that enterpriseMapper.updateById was called
        verify(enterpriseMapper, times(1)).updateById(enterprise);
    }

    @Test
    void testApproveEnterprise_EnterpriseNotFound() {
        // Mock getById to return null
        when(enterpriseMapper.selectById(1L)).thenReturn(null);
        
        // Call the method to test
        boolean result = enterpriseService.approveEnterprise(1L);
        
        // Verify the result
        assertFalse(result);
        
        // Verify that smsService.sendOnboardingSuccessSms was not called
        verify(smsService, never()).sendOnboardingSuccessSms(anyString(), anyString(), anyString(), anyString(), anyString());
        
        // Verify that enterpriseMapper.updateById was not called
        verify(enterpriseMapper, never()).updateById(any(Enterprise.class));
    }

    @Test
    void testApproveEnterprise_UpdateFailed() {
        // Mock getById
        when(enterpriseMapper.selectById(1L)).thenReturn(enterprise);
        
        // Mock updateById to return 0 (update failed)
        when(enterpriseMapper.updateById(any(Enterprise.class))).thenReturn(0);
        
        // Call the method to test
        boolean result = enterpriseService.approveEnterprise(1L);
        
        // Verify the result
        assertFalse(result);
        
        // Verify that smsService.sendOnboardingSuccessSms was not called
        verify(smsService, never()).sendOnboardingSuccessSms(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testGetAiRecruitmentAuthorizationStatus() {
        // Set up AI recruitment authorization status
        enterprise.setAiRecruitmentAuthorized(1);
        
        // Mock getById
        when(enterpriseMapper.selectById(1L)).thenReturn(enterprise);
        
        // Call the method to test
        Integer status = enterpriseService.getAiRecruitmentAuthorizationStatus(1L);
        
        // Verify the result
        assertEquals(1, status);
    }

    @Test
    void testGetAiRecruitmentAuthorizationStatus_EnterpriseNotFound() {
        // Mock getById to return null
        when(enterpriseMapper.selectById(1L)).thenReturn(null);
        
        // Call the method to test
        Integer status = enterpriseService.getAiRecruitmentAuthorizationStatus(1L);
        
        // Verify the result
        assertNull(status);
    }

    @Test
    void testUpdateAiRecruitmentAuthorizationStatus_Success() {
        // Mock getById
        when(enterpriseMapper.selectById(1L)).thenReturn(enterprise);
        
        // Mock updateById
        when(enterpriseMapper.updateById(any(Enterprise.class))).thenReturn(1);
        
        // Call the method to test
        boolean result = enterpriseService.updateAiRecruitmentAuthorizationStatus(1L, 1);
        
        // Verify the result
        assertTrue(result);
        assertEquals(1, enterprise.getAiRecruitmentAuthorized());
        
        // Verify that enterpriseMapper.updateById was called
        verify(enterpriseMapper, times(1)).updateById(enterprise);
    }

    @Test
    void testUpdateAiRecruitmentAuthorizationStatus_EnterpriseNotFound() {
        // Mock getById to return null
        when(enterpriseMapper.selectById(1L)).thenReturn(null);
        
        // Call the method to test
        boolean result = enterpriseService.updateAiRecruitmentAuthorizationStatus(1L, 1);
        
        // Verify the result
        assertFalse(result);
        
        // Verify that enterpriseMapper.updateById was not called
        verify(enterpriseMapper, never()).updateById(any(Enterprise.class));
    }

    @Test
    void testGetRecruitmentMatchingSystemUrl() {
        // Call the method to test
        String url = enterpriseService.getRecruitmentMatchingSystemUrl(1L);
        
        // Verify the result
        assertEquals("https://www.example.com/recruitment-matching?enterpriseId=1", url);
    }
}
