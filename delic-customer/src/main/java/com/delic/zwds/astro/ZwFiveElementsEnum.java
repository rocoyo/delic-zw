package com.delic.zwds.astro;

/**
 * 五行局，用于定紫微星和算起运年龄
 * 几局就从几岁（虚岁）开始起运
 * 比如 木三局 就从3岁开始起运
 *
 * @author club
 * @enum - 2 水二局
 * - 3 木三局
 * - 4 金四局
 * - 5 土五局
 * - 6 火六局
 */
public enum ZwFiveElementsEnum {
    water2nd(2, "水", "水二局"),
    wood3rd(3, "木", "木三局"),
    metal4th(4, "金", "金四局"),
    earth5th(5, "土", "土五局"),
    fire6th(6, "火", "火六局");

    private int code;

    private String five;
    private String name;

    ZwFiveElementsEnum(int code, String five, String name) {
        this.code = code;
        this.five = five;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
