package com.delic.zwds.astro;

/**
 * 性别对应阴阳，男为阳，女为阴
 *
 * @author club
 */
public enum ZwGenderEnum {
    male("男", "阳"),

    female("女", "阴");

    private String name;
    private String YinYang;

    ZwGenderEnum(String name, String yinYang) {
        this.name = name;
        YinYang = yinYang;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getYinYang() {
        return YinYang;
    }

    public void setYinYang(String yinYang) {
        YinYang = yinYang;
    }
}
