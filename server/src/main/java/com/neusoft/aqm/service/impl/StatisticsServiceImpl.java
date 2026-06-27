package com.neusoft.aqm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.aqm.mapper.StatisticsMapper;
import com.neusoft.aqm.po.Statistics;
import com.neusoft.aqm.service.IStatisticsService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StatisticsServiceImpl extends ServiceImpl<StatisticsMapper, Statistics> implements IStatisticsService {
    @Override
    public List<Statistics> listByProvinceId(Integer provinceId) {
        return this.baseMapper.selectByProvinceId(provinceId);
    }

    @Override
    public List<Statistics> listByCityId(Integer cityId) {
        return this.baseMapper.selectByCityId(cityId);
    }

    @Override
    public List<Statistics> listByGmId(Integer gmId) {
        return this.baseMapper.selectByGmId(gmId);
    }
}
