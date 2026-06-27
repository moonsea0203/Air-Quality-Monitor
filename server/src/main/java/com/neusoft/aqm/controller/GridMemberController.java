package com.neusoft.aqm.controller;

import com.neusoft.aqm.po.GridMember;
import com.neusoft.aqm.service.IGridMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gridMember")
public class GridMemberController {

    @Autowired
    private IGridMemberService gridMemberService;

    @PostMapping("/getGridMemberByCodeByPass")
    public Map<String, Object> login(@RequestBody GridMember gridMember) {
        Map<String, Object> result = new HashMap<>();
        if (gridMember.getGmCode() == null || gridMember.getGmCode().isEmpty()
                || gridMember.getPassword() == null || gridMember.getPassword().isEmpty()) {
            result.put("code", 0); result.put("msg", "登录编码或密码不能为空"); result.put("data", null);
            return result;
        }
        GridMember loginMember = gridMemberService.login(gridMember);
        if (loginMember != null) {
            result.put("code", 1); result.put("msg", null); result.put("data", loginMember);
        } else {
            result.put("code", 0); result.put("msg", "登录编码或密码错误"); result.put("data", null);
        }
        return result;
    }

    @GetMapping("/listGridMemberByProvinceld")
    public Map<String, Object> listByProvinceId(@RequestParam Integer provinceId) {
        Map<String, Object> result = new HashMap<>();
        if (provinceId == null) {
            result.put("code", 0); result.put("msg", "省编号不能为空"); result.put("data", null);
            return result;
        }
        List<GridMember> list = gridMemberService.listByProvinceId(provinceId);
        list.forEach(m -> m.setPassword(null));
        if (!list.isEmpty()) {
            result.put("code", 1); result.put("msg", null); result.put("data", list);
        } else {
            result.put("code", 0); result.put("msg", "该省暂无网格员"); result.put("data", null);
        }
        return result;
    }
}
