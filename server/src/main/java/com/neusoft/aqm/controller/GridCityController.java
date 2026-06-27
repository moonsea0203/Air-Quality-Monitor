package com.neusoft.aqm.controller;

import com.neusoft.aqm.po.GridCity;
import com.neusoft.aqm.service.IGridCityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gridCity")
public class GridCityController {

    @Autowired
    private IGridCityService gridCityService;

    @GetMapping("/listByProvinceId")
    public Map<String, Object> listByProvinceId(@RequestParam Integer provinceId) {
        Map<String, Object> result = new HashMap<>();
        List<GridCity> list = gridCityService.listByProvinceId(provinceId);
        if (!list.isEmpty()) {
            result.put("code", 1); result.put("msg", null); result.put("data", list);
        } else {
            result.put("code", 0); result.put("msg", "暂无城市数据"); result.put("data", null);
        }
        return result;
    }
}
