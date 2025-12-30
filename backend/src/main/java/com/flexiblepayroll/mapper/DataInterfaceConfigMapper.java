package com.flexiblepayroll.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flexiblepayroll.entity.DataInterfaceConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 数据接口配置Mapper接口
 */
@Mapper
public interface DataInterfaceConfigMapper extends BaseMapper<DataInterfaceConfig> {
    /**
     * 根据接口类型查询配置
     */
    DataInterfaceConfig selectByInterfaceType(Integer interfaceType);
}