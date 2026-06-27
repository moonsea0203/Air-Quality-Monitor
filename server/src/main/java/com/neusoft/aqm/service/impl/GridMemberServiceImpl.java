package com.neusoft.aqm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.neusoft.aqm.mapper.GridMemberMapper;
import com.neusoft.aqm.po.GridMember;
import com.neusoft.aqm.service.IGridMemberService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GridMemberServiceImpl extends ServiceImpl<GridMemberMapper, GridMember> implements IGridMemberService {
    @Override
    public GridMember login(GridMember gridMember) {
        GridMember db = this.baseMapper.selectByGmCodeAndPassword(gridMember.getGmCode(), gridMember.getPassword());
        if (db != null) db.setPassword(null);
        return db;
    }

    @Override
    public List<GridMember> listByProvinceId(Integer provinceId) {
        return this.baseMapper.selectByProvinceId(provinceId);
    }
}
