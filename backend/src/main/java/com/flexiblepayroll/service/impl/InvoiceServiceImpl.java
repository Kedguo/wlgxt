package com.flexiblepayroll.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flexiblepayroll.entity.Invoice;
import com.flexiblepayroll.mapper.InvoiceMapper;
import com.flexiblepayroll.service.InvoiceService;
import org.springframework.stereotype.Service;

/**
 * 发票Service实现类
 */
@Service
public class InvoiceServiceImpl extends ServiceImpl<InvoiceMapper, Invoice> implements InvoiceService {

}