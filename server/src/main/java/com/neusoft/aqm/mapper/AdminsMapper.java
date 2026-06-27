package com.neusoft.aqm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.aqm.po.Admins;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AdminsMapper extends BaseMapper<Admins> {
    Admins selectByAdminCode(String adminCode);
}
