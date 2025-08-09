package com.delic.zwds.astro;

import com.delic.common.utils.StringUtils;

import java.util.*;

/**
 * 十天干信息
 */
public enum ZwHeavenlyStemEnum {
    jiaHeavenly("jiaHeavenly", 0, "甲", "阳", "木", "gengHeavenly", new String[]{"lianzhenMaj", "pojunMaj", "wuquMaj", "taiyangMaj"}),
    yiHeavenly("yiHeavenly", 1, "乙", "阴", "木", "xinHeavenly", new String[]{"tianjiMaj", "tianliangMaj", "ziweiMaj", "taiyinMaj"}),
    bingHeavenly("bingHeavenly", 2, "丙", "阳", "火", "renHeavenly", new String[]{"tiantongMaj", "tianjiMaj", "wenchangMin", "lianzhenMaj"}),
    dingHeavenly("dingHeavenly", 3, "丁", "阴", "火", "guiHeavenly", new String[]{"taiyinMaj", "tiantongMaj", "tianjiMaj", "jumenMaj"}),
    wuHeavenly("wuHeavenly", 4, "戊", "阳", "土", null, new String[]{"tanlangMaj", "taiyinMaj", "youbiMin", "tianjiMaj"}),
    jiHeavenly("jiHeavenly", 5, "己", "阴", "土", null, new String[]{"wuquMaj", "tanlangMaj", "tianliangMaj", "wenquMin"}),
    gengHeavenly("gengHeavenly", 6, "庚", "阳", "金", "jiaHeavenly", new String[]{"taiyangMaj", "wuquMaj", "taiyinMaj", "tiantongMaj"}),
    xinHeavenly("xinHeavenly", 7, "辛", "阴", "金", "yiHeavenly", new String[]{"jumenMaj", "taiyangMaj", "wenquMin", "wenchangMin"}),
    renHeavenly("renHeavenly", 8, "壬", "阳", "水", "bingHeavenly", new String[]{"tianliangMaj", "ziweiMaj", "zuofuMin", "wuquMaj"}),
    guiHeavenly("guiHeavenly", 9, "癸", "阴", "水", "dingHeavenly", new String[]{"pojunMaj", "jumenMaj", "taiyinMaj", "tanlangMaj"});

    private String code;
    private Integer sort;
    private String name;
    private String yinYang;
    private String fiveElements;
    private String crash;
    private String[] mutagen;

    ZwHeavenlyStemEnum(String code, Integer sort, String name, String yinYang, String fiveElements, String crash, String[] mutagen) {
        this.code = code;
        this.sort = sort;
        this.name = name;
        this.yinYang = yinYang;
        this.fiveElements = fiveElements;
        this.crash = crash;
        this.mutagen = mutagen;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Integer getSort() {
        return sort;
    }

    public String getYinYang() {
        return yinYang;
    }

    public String getFiveElements() {
        return fiveElements;
    }

    public String getCrash() {
        return crash;
    }

    public String[] getMutagen() {
        return mutagen;
    }

    public static Map<String, ZwHeavenlyStemEnum> queryMap() {
        Map<String, ZwHeavenlyStemEnum> result = new HashMap<>();
        for (ZwHeavenlyStemEnum tmp : ZwHeavenlyStemEnum.values()) {
            result.put(tmp.getCode(), tmp);
        }
        return result;
    }

    public static List<ZwHeavenlyStemEnum> queryData() {
        return new ArrayList<>(Arrays.asList(ZwHeavenlyStemEnum.values()));
    }

    public static ZwHeavenlyStemEnum getEnumByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        ZwHeavenlyStemEnum result = null;
        for (ZwHeavenlyStemEnum tmp : ZwHeavenlyStemEnum.values()) {
            if (tmp.getName().equals(name)) {
                result = tmp;
                break;
            }
        }
        return result;
    }
}
