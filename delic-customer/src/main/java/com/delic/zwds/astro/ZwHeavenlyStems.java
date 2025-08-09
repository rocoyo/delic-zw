package com.delic.zwds.astro;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 十天干信息
 * 其中包含：
 * 1. 阴阳（yinYang）
 * 2. 五行（fiveElements）
 * 3. 天干相冲（crash）
 * - 甲庚相冲
 * - 乙辛相冲
 * - 壬丙相冲
 * - 癸丁相冲
 * - 戊己土居中央，故无冲。
 * 4. 紫微斗数十天干四化(mutagen)
 * <p>
 * 顺序为【禄，权，科，忌】
 * - 甲:【廉，破，武，阳】
 * - 乙:【机，梁，紫，月】
 * - 丙:【同，机，昌，廉】
 * - 丁:【阴，同，机，巨】
 * - 戊:【贪，月，弼，机】
 * - 己:【武，贪，梁，曲】
 * - 庚:【阳，武，阴，同】
 * - 辛:【巨，日，曲，昌】
 * - 壬:【梁，紫，左，武】
 * - 癸:【破，巨，阴，贪】
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZwHeavenlyStems {

    //分支code
    private String stemCode;

    //分支属性
    private StemProperties stemProperties;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StemProperties {
        private String yinYang;
        private String fiveElements;
        private String crash;
        private String[] mutagen;

    }

    public static List<ZwHeavenlyStems> queryData() {
        List<ZwHeavenlyStems> result = new ArrayList<>();

        result.add(new ZwHeavenlyStems("jiaHeavenly", new StemProperties(
                "阳", "木", "gengHeavenly", new String[]{"lianzhenMaj", "pojunMaj", "wuquMaj", "taiyangMaj"}
        )));

        result.add(new ZwHeavenlyStems("yiHeavenly", new StemProperties(
                "阴", "木", "xinHeavenly", new String[]{"tianjiMaj", "tianliangMaj", "ziweiMaj", "taiyinMaj"}
        )));

        result.add(new ZwHeavenlyStems("bingHeavenly", new StemProperties(
                "阳", "火", "renHeavenly", new String[]{"tiantongMaj", "tianjiMaj", "wenchangMin", "lianzhenMaj"}
        )));

        result.add(new ZwHeavenlyStems("dingHeavenly", new StemProperties(
                "阴", "火", "guiHeavenly", new String[]{"taiyinMaj", "tiantongMaj", "tianjiMaj", "jumenMaj"}
        )));

        result.add(new ZwHeavenlyStems("wuHeavenly", new StemProperties(
                "阳", "土", null, new String[]{"tanlangMaj", "taiyinMaj", "youbiMin", "tianjiMaj"}
        )));

        result.add(new ZwHeavenlyStems("jiHeavenly", new StemProperties(
                "阴", "土", null, new String[]{"wuquMaj", "tanlangMaj", "tianliangMaj", "wenquMin"}
        )));

        result.add(new ZwHeavenlyStems("gengHeavenly", new StemProperties(
                "阳", "金", "jiaHeavenly", new String[]{"taiyangMaj", "wuquMaj", "taiyinMaj", "tiantongMaj"}
        )));

        result.add(new ZwHeavenlyStems("xinHeavenly", new StemProperties(
                "阴", "金", "yiHeavenly", new String[]{"jumenMaj", "taiyangMaj", "wenquMin", "wenchangMin"}
        )));

        result.add(new ZwHeavenlyStems("renHeavenly", new StemProperties(
                "阳", "水", "bingHeavenly", new String[]{"tianliangMaj", "ziweiMaj", "zuofuMin", "wuquMaj"}
        )));

        result.add(new ZwHeavenlyStems("guiHeavenly", new StemProperties(
                "阴", "水", "dingHeavenly", new String[]{"pojunMaj", "jumenMaj", "taiyinMaj", "tanlangMaj"}
        )));


        return result;

    }
}
