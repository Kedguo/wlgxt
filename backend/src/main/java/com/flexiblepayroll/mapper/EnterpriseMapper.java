package com.flexiblepayroll.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flexiblepayroll.entity.Enterprise;
import org.apache.ibatis.annotations.Mapper;

/**
 * 企业信息Mapper接口
 */
@Mapper
public interface EnterpriseMapper extends BaseMapper<Enterprise> {

}