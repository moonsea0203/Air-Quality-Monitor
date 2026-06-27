package com.neusoft.aqm.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;

@Data
@TableName("aqi")
public class Aqi implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Integer aqiId;
    private String chineseExplain;
    private String aqiExplain;
    private String color;
    private String healthImpact;
    private String takeSteps;
    private Integer so2Min;
    private Integer so2Max;
    private Integer coMin;
    private Integer coMax;
    private Integer spmMin;
    private Integer spmMax;
    private String remarks;
}
