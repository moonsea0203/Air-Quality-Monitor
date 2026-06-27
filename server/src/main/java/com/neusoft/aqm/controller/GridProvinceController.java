package com.neusoft.aqm.controller;

import com.neusoft.aqm.po.GridProvince;
import com.neusoft.aqm.service.IGridProvinceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gridProvince")
public class GridProvinceController {

    @Autowired
    private IGridProvinceService gridProvinceService;

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        List<GridProvince> list = gridProvinceService.list();
        if (!list.isEmpty()) {
            result.put("code", 1); result.put("msg", null); result.put("data", list);
        } else {
            result.put("code", 0); result.put("msg", "暂无省份数据"); result.put("data", null);
        }
        return result;
    }

    @GetMapping("/getById")
    public Map<String, Object> getById(@RequestParam Integer provinceId) {
        Map<String, Object> result = new HashMap<>();
        GridProvince province = gridProvinceService.getById(provinceId);
        if (province != null) {
            result.put("code", 1); result.put("msg", null); result.put("data", province);
        } else {
            result.put("code", 0); result.put("msg", "未找到该省份"); result.put("data", null);
        }
        return result;
    }
}
