package com.delic.zwds.astro;

import com.delic.common.utils.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 紫微斗数十二宫名称
 */
public enum ZwPalaceEnum {
    soulPalace("soulPalace", 0, "命宫"),
    parentsPalace("parentsPalace", 1, "父母"),
    spiritPalace("spiritPalace", 2, "福德"),
    propertyPalace("propertyPalace", 3, "田宅"),
    careerPalace("careerPalace", 4, "官禄"),
    friendsPalace("friendsPalace", 5, "仆役"),
    surfacePalace("surfacePalace", 6, "迁移"),
    healthPalace("healthPalace", 7, "疾厄"),
    wealthPalace("wealthPalace", 8, "财帛"),
    childrenPalace("childrenPalace", 9, "子女"),
    spousePalace("spousePalace", 10, "夫妻"),
    siblingsPalace("siblingsPalace", 11, "兄弟"),
    ;


    private String code;
    private Integer sort;
    private String name;

    ZwPalaceEnum(String code, Integer sort, String name) {
        this.code = code;
        this.sort = sort;
        this.name = name;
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

    public static Map<String, ZwPalaceEnum> queryMap() {
        Map<String, ZwPalaceEnum> result = new HashMap<>();
        for (ZwPalaceEnum tmp : ZwPalaceEnum.values()) {
            result.put(tmp.getCode(), tmp);
        }
        return result;
    }

    public static ZwPalaceEnum getEnumByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        ZwPalaceEnum result = null;
        for (ZwPalaceEnum tmp : ZwPalaceEnum.values()) {
            if (tmp.getName().equals(name)) {
                result = tmp;
                break;
            }
        }
        return result;
    }
}
