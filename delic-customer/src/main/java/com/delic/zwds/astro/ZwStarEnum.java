package com.delic.zwds.astro;

import com.delic.common.utils.StringUtils;

import java.util.*;

/**
 * 十天干信息
 */
public enum ZwStarEnum {
    ziweiMaj("ziweiMaj", 0, "紫微", "阴", "土", new String[]{"wang", "wang", "de", "wang", "miao", "miao", "wang", "wang", "de", "wang", "ping", "miao"}),
    tianjiMaj("tianjiMaj", 0, "天机", "阴", "木", new String[]{"de", "wang", "li", "ping", "miao", "xian", "de", "wang", "li", "ping", "miao", "xian"}),
    taiyangMaj("taiyangMaj", 0, "太阳", "", "", new String[]{"wang", "miao", "wang", "wang", "wang", "de", "de", "xian", "bu", "xian", "xian", "bu"}),
    wuquMaj("wuquMaj", 0, "武曲", "阴", "金", new String[]{"de", "li", "miao", "ping", "wang", "miao", "de", "li", "miao", "ping", "wang", "miao"}),
    tiantongMaj("tiantongMaj", 0, "天同", "阳", "水", new String[]{"li", "ping", "ping", "miao", "xian", "bu", "wang", "ping", "ping", "miao", "wang", "bu"}),
    lianzhenMaj("lianzhenMaj", 0, "廉贞", "阴", "火", new String[]{"miao", "ping", "li", "xian", "ping", "li", "miao", "ping", "li", "xian", "ping", "li"}),
    tianfuMaj("tianfuMaj", 0, "天府", "阳", "土", new String[]{"miao", "de", "miao", "de", "wang", "miao", "de", "wang", "miao", "de", "miao", "miao"}),
    taiyinMaj("taiyinMaj", 0, "太阴", "阴", "水", new String[]{"wang", "xian", "xian", "xian", "bu", "bu", "li", "bu", "wang", "miao", "miao", "miao"}),
    tanlangMaj("tanlangMaj", 0, "贪狼", "", "水", new String[]{"ping", "li", "miao", "xian", "wang", "miao", "ping", "li", "miao", "xian", "wang", "miao"}),
    jumenMaj("jumenMaj", 0, "巨门", "阴", "土", new String[]{"miao", "miao", "xian", "wang", "wang", "bu", "miao", "miao", "xian", "wang", "wang", "bu"}),
    tianxiangMaj("tianxiangMaj", 0, "天相", "", "水", new String[]{"miao", "xian", "de", "de", "miao", "de", "miao", "xian", "de", "de", "miao", "miao"}),
    tianliangMaj("tianliangMaj", 0, "天梁", "", "土", new String[]{"miao", "miao", "miao", "xian", "miao", "wang", "xian", "de", "miao", "xian", "miao", "wang"}),
    qishaMaj("qishaMaj", 0, "七杀", "", "", new String[]{"miao", "wang", "miao", "ping", "wang", "miao", "miao", "miao", "miao", "ping", "wang", "miao"}),
    pojunMaj("pojunMaj", 0, "破军", "", "水", new String[]{"de", "xian", "wang", "ping", "miao", "wang", "de", "xian", "wang", "ping", "miao", "wang"}),
    wenchangMin("wenchangMin", 0, "文昌", null, null, new String[]{"xian", "li", "de", "miao", "xian", "li", "de", "miao", "xian", "li", "de", "miao"}),
    wenquMin("wenquMin", 0, "文曲", null, null, new String[]{"ping", "wang", "de", "miao", "xian", "wang", "de", "miao", "xian", "wang", "de", "miao"}),
    huoxingMin("huoxingMin", 0, "火星", null, null, new String[]{"miao", "li", "xian", "de", "miao", "li", "xian", "de", "miao", "li", "xian", "de"}),
    lingxingMin("lingxingMin", 0, "铃星", null, null, new String[]{"miao", "li", "xian", "de", "miao", "li", "xian", "de", "miao", "li", "xian", "de"}),
    qingyangMin("qingyangMin", 0, "擎羊", null, null, new String[]{"", "xian", "miao", "", "xian", "miao", "", "xian", "miao", "", "xian", "miao"}),
    tuoluoMin("tuoluoMin", 0, "陀罗", null, null, new String[]{"xian", "", "miao", "xian", "", "miao", "xian", "", "miao", "xian", "", "miao"});


    private String code;
    private Integer sort;
    private String name;
    private String yinYang;
    private String fiveElements;
    private String[] brightness;

    ZwStarEnum(String code, Integer sort, String name, String yinYang, String fiveElements, String[] brightness) {
        this.code = code;
        this.sort = sort;
        this.name = name;
        this.yinYang = yinYang;
        this.fiveElements = fiveElements;
        this.brightness = brightness;
    }

    public String getCode() {
        return code;
    }

    public Integer getSort() {
        return sort;
    }

    public String getName() {
        return name;
    }

    public String getYinYang() {
        return yinYang;
    }

    public String getFiveElements() {
        return fiveElements;
    }

    public String[] getBrightness() {
        return brightness;
    }

    public static Map<String, ZwStarEnum> queryMap() {
        Map<String, ZwStarEnum> result = new HashMap<>();
        for (ZwStarEnum tmp : ZwStarEnum.values()) {
            result.put(tmp.getCode(), tmp);
        }
        return result;
    }

    public static List<ZwStarEnum> queryData() {
        return new ArrayList<>(Arrays.asList(ZwStarEnum.values()));
    }

    public static ZwStarEnum getEnumByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        ZwStarEnum result = null;
        for (ZwStarEnum tmp : ZwStarEnum.values()) {
            if (tmp.getName().equals(name)) {
                result = tmp;
                break;
            }
        }
        return result;
    }
}
