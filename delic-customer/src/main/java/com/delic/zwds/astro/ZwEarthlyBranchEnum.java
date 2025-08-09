package com.delic.zwds.astro;

import com.delic.common.utils.StringUtils;

import java.util.*;

/**
 * 十天干信息
 */
public enum ZwEarthlyBranchEnum {
    ziEarthly("ziEarthly", 0, "子", "阳", "水", "wuEarthly", "tanlangMaj", "huoxingMin", "胆", "下体", "生殖系统、膀胱、尿道之疾病，听觉障碍"),
    chouEarthly("chouEarthly", 1, "丑", "阴", "土", "weiEarthly", "jumenMaj", "tianxiangMaj", "肝", "小腿、脚（右）", "胸部、肋膜炎、胃病、脚部"),
    yinEarthly("yinEarthly", 2, "寅", "阳", "木", "shenEarthly", "lucunMin", "tianliangMaj", "肺", "大腿（右）", "胆囊、关节、胫部、神经痛、风湿"),
    maoEarthly("maoEarthly", 3, "卯", "阴", "木", "youEarthly", "wenquMin", "tiantongMaj", "大肠", "腰（右）、背", "肝病、颜面神经、失眠、神经衰弱"),
    chenEarthly("chenEarthly", 4, "辰", "阳", "土", "xuEarthly", "lianzhenMaj", "wenchangMin", "胃", "胸、胳膊（右）", "消化系统、脊椎、皮肤疾病"),
    siEarthly("siEarthly", 5, "巳", "阴", "火", "haiEarthly", "wuquMaj", "tianjiMaj", "脾", "左肩", "喉头、牙病、感冒"),
    wuEarthly("wuEarthly", 6, "午", "阳", "火", "ziEarthly", "pojunMaj", "huoxingMin", "心", "头", "心脏、视觉、味觉障碍、火难"),
    weiEarthly("weiEarthly", 7, "未", "阴", "土", "chouEarthly", "wuquMaj", "tianxiangMaj", "小肠", "脸", "消化系统、胰脏、健忘症、疲倦、手腕、嘴唇"),
    shenEarthly("shenEarthly", 8, "申", "阳", "金", "yinEarthly", "lianzhenMaj", "tianliangMaj", "膀胱", "胸、胳膊（左）", "呼吸系统、肺部、消化系统、大肠"),
    youEarthly("youEarthly", 9, "酉", "阴", "金", "maoEarthly", "wenquMin", "tiantongMaj", "肾", "腰（左）、腹", "吐血、痢血、小肠之疾、脑出血、头腕部"),
    xuEarthly("xuEarthly", 10, "戌", "阳", "土", "chenEarthly", "lucunMin", "wenchangMin", "心包", "大腿（左）", "下半身之疾、子宫、痔疮、脚部"),
    haiEarthly("haiEarthly", 11, "亥", "阴", "水", "siEarthly", "jumenMaj", "tianjiMaj", "三焦", "小腿、脚（左）", "排泄机能障碍、肾脏、尿道、偏头痛");


    private String code;
    private Integer sort;
    private String name;
    private String yinYang;
    private String fiveElements;
    private String crash;
    private String soul;
    private String body;
    private String inside;
    private String outside;
    private String healthTip;

    ZwEarthlyBranchEnum(String code, Integer sort, String name, String yinYang, String fiveElements, String crash, String soul, String body, String inside, String outside, String healthTip) {
        this.code = code;
        this.sort = sort;
        this.name = name;
        this.yinYang = yinYang;
        this.fiveElements = fiveElements;
        this.crash = crash;
        this.soul = soul;
        this.body = body;
        this.inside = inside;
        this.outside = outside;
        this.healthTip = healthTip;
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

    public String getSoul() {
        return soul;
    }

    public String getBody() {
        return body;
    }

    public String getInside() {
        return inside;
    }

    public String getOutside() {
        return outside;
    }

    public String getHealthTip() {
        return healthTip;
    }

    public static Map<String, ZwEarthlyBranchEnum> queryMap() {
        Map<String, ZwEarthlyBranchEnum> result = new HashMap<>();
        for (ZwEarthlyBranchEnum tmp : ZwEarthlyBranchEnum.values()) {
            result.put(tmp.getCode(), tmp);
        }
        return result;
    }

    public static List<ZwEarthlyBranchEnum> queryData() {
        return new ArrayList<>(Arrays.asList(ZwEarthlyBranchEnum.values()));
    }

    public static ZwEarthlyBranchEnum getEnumByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        ZwEarthlyBranchEnum result = null;
        for (ZwEarthlyBranchEnum tmp : ZwEarthlyBranchEnum.values()) {
            if (tmp.getName().equals(name)) {
                result = tmp;
                break;
            }
        }
        return result;
    }
}
