package com.neusoft.aqm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.neusoft.aqm.po.Statistics;
import java.util.List;

public interface IStatisticsService extends IService<Statistics> {
    List<Statistics> listByProvinceId(Integer provinceId);
    List<Statistics> listByCityId(Integer cityId);
    List<Statistics> listByGmId(Integer gmId);
}
