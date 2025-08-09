package com.delic.zwds;

import com.delic.zwds.astro.ZwEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 星盘类。
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZwResponse {

    //阳历日期
    private String solarDate;
    //性别
    private String gender;
    //农历日期
    private String lunarDate;
    //干支纪年日期
    private String chineseDate;
    //原始日期数据 - lunar 农历日期对象 - chinese 干支纪年日期对象
    private Map<String, Object> rawDates;
    //时辰
    private String time;
    //时辰对应的时间段
    private String timeRange;
    //星座
    private String sign;
    //生肖
    private String zodiac;
    //五行局
    private String fiveElementsClass;
    //命宫地支
    private String earthlyBranchOfSoulPalace;
    //身宫地支
    private String earthlyBranchOfBodyPalace;
    //命主
    private String soul;
    //身主
    private String body;
    //十二宫数据
    private List<ZwEntity.Palace> palaces;

}
