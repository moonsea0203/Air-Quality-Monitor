package com.neusoft.aqm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.aqm.po.Statistics;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface StatisticsMapper extends BaseMapper<Statistics> {
    List<Statistics> selectByProvinceId(Integer provinceId);
    List<Statistics> selectByCityId(Integer cityId);
    List<Statistics> selectByGmId(Integer gmId);
}
