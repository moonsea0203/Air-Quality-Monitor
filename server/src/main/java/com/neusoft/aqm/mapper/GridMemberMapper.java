package com.neusoft.aqm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.aqm.po.GridMember;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface GridMemberMapper extends BaseMapper<GridMember> {
    GridMember selectByGmCodeAndPassword(String gmCode, String password);
    List<GridMember> selectByProvinceId(Integer provinceId);
}
