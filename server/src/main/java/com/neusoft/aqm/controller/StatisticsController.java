package com.neusoft.aqm.controller;

import com.neusoft.aqm.po.Statistics;
import com.neusoft.aqm.service.IStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private IStatisticsService statisticsService;

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        List<Statistics> list = statisticsService.list();
        if (!list.isEmpty()) {
            result.put("code", 1); result.put("msg", null); result.put("data", list);
        } else {
            result.put("code", 0); result.put("msg", "暂无统计信息"); result.put("data", null);
        }
        return result;
    }

    @PostMapping("/list")
    public Map<String, Object> listPost() { return list(); }

    @GetMapping("/getById")
    public Map<String, Object> getById(@RequestParam Integer id) {
        Map<String, Object> result = new HashMap<>();
        Statistics statistics = statisticsService.getById(id);
        if (statistics != null) {
            result.put("code", 1); result.put("msg", null); result.put("data", statistics);
        } else {
            result.put("code", 0); result.put("msg", "未找到该统计信息"); result.put("data", null);
        }
        return result;
    }

    /** Save statistics (POST - for Grid compatibility, returns raw int) */
    @PostMapping("/saveStatistics")
    public int saveStatistics(@RequestBody Statistics statistics) {
        return statisticsService.save(statistics) ? 1 : 0;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Statistics statistics) {
        Map<String, Object> result = new HashMap<>();
        boolean success = statisticsService.save(statistics);
        if (success) {
            result.put("code", 1); result.put("msg", "保存成功"); result.put("data", statistics);
        } else {
            result.put("code", 0); result.put("msg", "保存失败"); result.put("data", null);
        }
        return result;
    }

    @GetMapping("/listByProvinceId")
    public Map<String, Object> listByProvinceId(@RequestParam Integer provinceId) {
        Map<String, Object> result = new HashMap<>();
        List<Statistics> list = statisticsService.listByProvinceId(provinceId);
        if (!list.isEmpty()) {
            result.put("code", 1); result.put("msg", null); result.put("data", list);
        } else {
            result.put("code", 0); result.put("msg", "暂无统计信息"); result.put("data", null);
        }
        return result;
    }

    @GetMapping("/listByCityId")
    public Map<String, Object> listByCityId(@RequestParam Integer cityId) {
        Map<String, Object> result = new HashMap<>();
        List<Statistics> list = statisticsService.listByCityId(cityId);
        if (!list.isEmpty()) {
            result.put("code", 1); result.put("msg", null); result.put("data", list);
        } else {
            result.put("code", 0); result.put("msg", "暂无统计信息"); result.put("data", null);
        }
        return result;
    }

    @GetMapping("/listByGmId")
    public Map<String, Object> listByGmId(@RequestParam Integer gmId) {
        Map<String, Object> result = new HashMap<>();
        List<Statistics> list = statisticsService.listByGmId(gmId);
        if (!list.isEmpty()) {
            result.put("code", 1); result.put("msg", null); result.put("data", list);
        } else {
            result.put("code", 0); result.put("msg", "暂无统计信息"); result.put("data", null);
        }
        return result;
    }
}
