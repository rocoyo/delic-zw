package com.delic.zwds.astro;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 星耀信息
 * 其中包含：
 * 1. 亮度（bright）, 按照宫位地支排序（从寅开始）
 * 2. 五行（fiveElements）
 * 3. 阴阳（yinYang）
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZwStarsInfo {

    //分支code
    private String starCode;

    //分支属性
    private StarProperties starProperties;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StarProperties {
        private String[] brightness;
        private String yinYang;
        private String fiveElements;

    }

    public static List<ZwStarsInfo> queryData() {
        List<ZwStarsInfo> result = new ArrayList<>();

        result.add(new ZwStarsInfo("ziweiMaj", new StarProperties(
                new String[]{"wang", "wang", "de", "wang", "miao", "miao", "wang", "wang", "de", "wang", "ping", "miao"}, "阴", "土"
        )));

        result.add(new ZwStarsInfo("tianjiMaj", new StarProperties(
                new String[]{"de", "wang", "li", "ping", "miao", "xian", "de", "wang", "li", "ping", "miao", "xian"}, "阴", "木"
        )));

        result.add(new ZwStarsInfo("taiyangMaj", new StarProperties(
                new String[]{"wang", "miao", "wang", "wang", "wang", "de", "de", "xian", "bu", "xian", "xian", "bu"}, "", ""
        )));

        result.add(new ZwStarsInfo("wuquMaj", new StarProperties(
                new String[]{"de", "li", "miao", "ping", "wang", "miao", "de", "li", "miao", "ping", "wang", "miao"}, "阴", "金"
        )));

        result.add(new ZwStarsInfo("tiantongMaj", new StarProperties(
                new String[]{"li", "ping", "ping", "miao", "xian", "bu", "wang", "ping", "ping", "miao", "wang", "bu"}, "阳", "水"
        )));

        result.add(new ZwStarsInfo("lianzhenMaj", new StarProperties(
                new String[]{"miao", "ping", "li", "xian", "ping", "li", "miao", "ping", "li", "xian", "ping", "li"}, "阴", "火"
        )));

        result.add(new ZwStarsInfo("tianfuMaj", new StarProperties(
                new String[]{"miao", "de", "miao", "de", "wang", "miao", "de", "wang", "miao", "de", "miao", "miao"}, "阳", "土"
        )));

        result.add(new ZwStarsInfo("taiyinMaj", new StarProperties(
                new String[]{"wang", "xian", "xian", "xian", "bu", "bu", "li", "bu", "wang", "miao", "miao", "miao"}, "阴", "水"
        )));

        result.add(new ZwStarsInfo("tanlangMaj", new StarProperties(
                new String[]{"ping", "li", "miao", "xian", "wang", "miao", "ping", "li", "miao", "xian", "wang", "miao"}, "", "水"
        )));

        result.add(new ZwStarsInfo("jumenMaj", new StarProperties(
                new String[]{"miao", "miao", "xian", "wang", "wang", "bu", "miao", "miao", "xian", "wang", "wang", "bu"}, "阴", "土"
        )));

        result.add(new ZwStarsInfo("tianxiangMaj", new StarProperties(
                new String[]{"miao", "xian", "de", "de", "miao", "de", "miao", "xian", "de", "de", "miao", "miao"}, "", "水"
        )));

        result.add(new ZwStarsInfo("tianliangMaj", new StarProperties(
                new String[]{"miao", "miao", "miao", "xian", "miao", "wang", "xian", "de", "miao", "xian", "miao", "wang"}, "", "土"
        )));

        result.add(new ZwStarsInfo("qishaMaj", new StarProperties(
                new String[]{"miao", "wang", "miao", "ping", "wang", "miao", "miao", "miao", "miao", "ping", "wang", "miao"}, "", ""
        )));

        result.add(new ZwStarsInfo("pojunMaj", new StarProperties(
                new String[]{"de", "xian", "wang", "ping", "miao", "wang", "de", "xian", "wang", "ping", "miao", "wang"}, "", "水"
        )));

        result.add(new ZwStarsInfo("wenchangMin", new StarProperties(
                new String[]{"xian", "li", "de", "miao", "xian", "li", "de", "miao", "xian", "li", "de", "miao"}, null, null
        )));

        result.add(new ZwStarsInfo("wenquMin", new StarProperties(
                new String[]{"ping", "wang", "de", "miao", "xian", "wang", "de", "miao", "xian", "wang", "de", "miao"}, null, null
        )));

        result.add(new ZwStarsInfo("huoxingMin", new StarProperties(
                new String[]{"miao", "li", "xian", "de", "miao", "li", "xian", "de", "miao", "li", "xian", "de"}, null, null
        )));

        result.add(new ZwStarsInfo("lingxingMin", new StarProperties(
                new String[]{"miao", "li", "xian", "de", "miao", "li", "xian", "de", "miao", "li", "xian", "de"}, null, null
        )));

        result.add(new ZwStarsInfo("qingyangMin", new StarProperties(
                new String[]{"", "xian", "miao", "", "xian", "miao", "", "xian", "miao", "", "xian", "miao"}, null, null
        )));

        result.add(new ZwStarsInfo("tuoluoMin", new StarProperties(
                new String[]{"xian", "", "miao", "xian", "", "miao", "xian", "", "miao", "xian", "", "miao"}, null, null
        )));

        return result;

    }
}
