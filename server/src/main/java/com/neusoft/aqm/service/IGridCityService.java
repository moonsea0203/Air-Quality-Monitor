package com.neusoft.aqm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.neusoft.aqm.po.GridCity;
import java.util.List;

public interface IGridCityService extends IService<GridCity> {
    List<GridCity> listByProvinceId(Integer provinceId);
}
