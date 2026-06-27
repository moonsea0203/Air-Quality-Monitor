package com.neusoft.aqm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.aqm.po.GridCity;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface GridCityMapper extends BaseMapper<GridCity> {
    List<GridCity> selectByProvinceId(Integer provinceId);
}
