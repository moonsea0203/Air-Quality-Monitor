package com.neusoft.aqm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.neusoft.aqm.po.GridMember;
import java.util.List;

public interface IGridMemberService extends IService<GridMember> {
    GridMember login(GridMember gridMember);
    List<GridMember> listByProvinceId(Integer provinceId);
}
