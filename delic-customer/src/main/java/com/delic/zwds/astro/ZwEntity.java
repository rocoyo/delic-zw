package com.delic.zwds.astro;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @Description 公共对象
 **/
@Data
public class ZwEntity {

    /**
     * 紫微斗数星耀
     *
     * @property - name 星耀名字
     * - type 星耀类型
     * - scope 作用范围
     * - brightness 星耀亮度
     * - mutagen 四化
     */
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Star {

        /**
         * 星耀名字 : StarName
         */
        String name;
        /**
         * 星耀类型（主星 | 吉星 | 煞星 | 杂耀 | 桃花星 | 解神 | 禄存 | 天马） : StarType
         */
        @Getter
        @JsonFormat
        ZwStarTypeEnum type;
        /**
         * 作用范围（本命盘 | 大限盘 | 流年盘） : Scope
         */
        @Getter
        ZwScopeEnum scope;
        /**
         * 星耀亮度，若没有亮度数据则此字段为`空字符串`或者 `undefined` : Brightness
         */
        String brightness;
        /**
         * 四化，若未产生四化则此字段为 `undefined` : Mutagen
         */
        String mutagen;

        public String getName() {
            return name;
        }

        public String getType() {
            return type.getName();
        }

        public String getScope() {
            return scope.getName();
        }

        public String getBrightness() {
            return brightness;
        }

        public String getMutagen() {
            return mutagen;
        }
    }

    /**
     * 命宫、身宫对象
     * <p>
     * - soulIndex 命宫索引
     * - bodyIndex 身宫索引
     * - heavenlyStemOfSoul 命宫天干
     * - earthlyBranchOfSoul 命宫地支
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public class SoulAndBody {
        /**
         * 命宫索引
         */
        Integer soulIndex;
        /**
         * 身宫索引
         */
        Integer bodyIndex;
        /**
         * 命宫天干 : HeavenlyStemName
         */
        String heavenlyStemOfSoul;
        /**
         * 命宫地支 : EarthlyBranchName
         */
        String earthlyBranchOfSoul;
    }

    ;

    /**
     * 宫位对象
     * <p>
     * - name 宫位名称
     * - isBodyPalace 是否身宫
     * - isOriginalPalace 是否来因宫
     * - heavenlyStem 宫位天干
     * - earthlyBranch 宫位地支
     * - majorStars 主星
     * - minorStars 辅星
     * - adjectiveStars 杂耀
     * - changsheng12 长生12神之一
     * - boshi12 博士12神之一
     * - jiangqian12 将前12神之一
     * - suiqian12 岁前12神之一
     * - decadal 大限
     * - ages 小限
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Palace {
        /**
         * 宫位索引
         */
        Integer index;
        /**
         * 宫位名称 : PalaceName
         */
        String name;
        /**
         * 是否身宫
         */
        boolean isBodyPalace;
        /**
         * 是否来因宫
         */
        boolean isOriginalPalace;
        /**
         * 宫位天干 : HeavenlyStemName
         */
        String heavenlyStem;
        /**
         * 宫位地支 : EarthlyBranchName
         */
        String earthlyBranch;
        /**
         * 主星 : FunctionalStar[]
         */
        List<Star> majorStars;
        /**
         * 辅星 : FunctionalStar[]
         */
        List<Star> minorStars;
        /**
         * 杂耀 : FunctionalStar[]
         */
        List<Star> adjectiveStars;
        /**
         * 长生12神 : StarName
         */
        String changsheng12;
        /**
         * 博士12神 : StarName
         */
        String boshi12;
        /**
         * 流年将前12神 : StarName
         */
        String jiangqian12;
        /**
         * 流年岁前12神 : StarName
         */
        String suiqian12;
        /**
         * 大限 : Decadal
         */
        Decadal decadal;
        /**
         * 小限 : number[]
         */
        List<Integer> ages;
    }

    ;

    /**
     * 三方四正宫位
     *
     * @property - target 目标宫位
     * - career 三方位（官禄位）
     * - opposite 对宫
     * - wealth 三方位（财帛位）
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public class SurroundedPalaces {
        /**
         * 本宫 IFunctionalPalace
         */
        Palace target;
        /**
         * 对宫IFunctionalPalace
         */
        Palace opposite;
        /**
         * 财帛位 IFunctionalPalace
         */
        Palace wealth;
        /**
         * 官禄位 IFunctionalPalace
         */
        Palace career;
    }

    ;


    /**
     * 运限对象
     * <p>
     * - index 所在宫位的索引
     * - heavenlyStem 该运限天干
     * - palaceNames 该运限的十二宫
     * - mutagen 四化星
     * - stars 流耀
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public class HoroscopeItem {

        /**
         * 所在宫位的索引
         */
        Integer index;
        /**
         * 运限名称
         */
        String name;
        /**
         * 该运限天干 HeavenlyStemName
         */
        String heavenlyStem;
        /**
         * 该运限地支 EarthlyBranchName
         */
        String earthlyBranch;
        /**
         * 该运限的十二宫 PalaceName
         */
        String[] palaceNames;
        /**
         * 四化星 StarName
         */
        String[] mutagen;
        /**
         * 流耀 ?:FunctionalStar[][]
         */
        Star[][] stars;

        /**
         * 小限: 虚岁
         */
        Integer nominalAge;

        /**
         * 流年  { jiangqian12: StarName[]; suiqian12: StarName[] }
         */
        Map<String, String[]> yearlyDecStar;

    }


    /**
     * 大限
     *
     * @property - range 大限起止年龄 [起始年龄, 截止年龄]
     * - heavenlyStem 大限天干
     * - earthlyBranch 大限地支
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Decadal {
        /**
         * 大限起止年龄 [起始年龄, 截止年龄] :[number,number]
         */
        Integer[] range;
        /**
         * 大限天干 :HeavenlyStemName
         */
        String heavenlyStem;
        /**
         * 大限地支 :EarthlyBranchName
         */
        String earthlyBranch;
    }


    /**
     * 运限
     *
     * @property - lunarDate 农历日期
     * - solarDate 阳历日期
     * - decadal 大限
     * - age 小限
     * - yearly 流年
     * - monthly 流月
     * - daily 流日
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public class Horoscope {
        /**
         * 农历日期
         */
        String lunarDate;
        /**
         * 阳历日期
         */
        String solarDate;
        /**
         * 大限 :HoroscopeItem
         */
        HoroscopeItem decadal;
        /**
         * 小限
         *
         * @property - nominalAge 虚岁
         */
        HoroscopeItem age;
        /**
         * 流年 { yearlyDecStar: { jiangqian12: StarName[]; suiqian12: StarName[] } }
         */
        HoroscopeItem yearly;
        /**
         * 流月
         */
        HoroscopeItem monthly;
        /**
         * 流日
         */
        HoroscopeItem daily;
        /**
         * 流时
         */
        HoroscopeItem hourly;
    }


    /**
     * 星盘对象
     *
     * @property - solarDate 阳历日期
     * - lunarDate 农历日期
     * - chineseDate 干支纪年日期
     * - time 时辰
     * - timeRange 时辰对应的时间段
     * - sign 星座
     * - zodiac 生肖
     * - earthlyBranchOfSoulPalace 命宫地支
     * - earthlyBranchOfBodyPalace 身宫地支
     * - soul 命主
     * - body 身主
     * - palaces 十二宫数据
     * @function - horoscope() 获取运限数据
     * - palace() 获取宫位数据
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public class Astrolabe {
        /**
         * 性别
         */
        String gender;
        /**
         * 阳历日期
         */
        String solarDate;
        /**
         * 农历日期
         */
        String lunarDate;
        /**
         * 干支纪年日期
         */
        String chineseDate;
        /**
         * 原始日期数据，用于今后内部方法使用
         * {  农历日期对象  lunarDate: LunarDate;   干支纪年日期对象  chineseDate: HeavenlyStemAndEarthlyBranchDate; }
         *
         * @property - lunar 农历日期对象
         * - chinese 干支纪年日期对象
         */
        Map<String, Object> rawDates;
        /**
         * 时辰
         */
        String time;
        /**
         * 时辰对应的时间段
         */
        String timeRange;
        /**
         * 星座
         */
        String sign;
        /**
         * 生肖
         */
        String zodiac;
        /**
         * 命宫地支 EarthlyBranchName
         */
        String earthlyBranchOfSoulPalace;
        /**
         * 身宫地支 EarthlyBranchName
         */
        String earthlyBranchOfBodyPalace;
        /**
         * 命主 StarName
         */
        String soul;
        /**
         * 身主 StarName
         */
        String body;
        /**
         * 五行局 FiveElementsClassName
         */
        String fiveElementsClass;
        /**
         * 十二宫数据 :IFunctionalPalace[]
         */
        Palace[] palaces;
        /**
         * 版权
         */
        String copyright;
    }


}
