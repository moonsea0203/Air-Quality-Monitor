package com.neusoft.aqm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.aqm.mapper.GridCityMapper;
import com.neusoft.aqm.po.GridCity;
import com.neusoft.aqm.service.IGridCityService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GridCityServiceImpl extends ServiceImpl<GridCityMapper, GridCity> implements IGridCityService {
    @Override
    public List<GridCity> listByProvinceId(Integer provinceId) {
        return this.baseMapper.selectByProvinceId(provinceId);
    }
}
