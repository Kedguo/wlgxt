package com.flexiblepayroll.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flexiblepayroll.entity.SettlementOrder;
import com.flexiblepayroll.mapper.SettlementOrderMapper;
import com.flexiblepayroll.service.SettlementOrderService;
import org.springframework.stereotype.Service;

/**
 * 结算单Service实现类
 */
@Service
public class SettlementOrderServiceImpl extends ServiceImpl<SettlementOrderMapper, SettlementOrder> implements SettlementOrderService {

}