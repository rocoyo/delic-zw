package com.delic.zwds;

import com.delic.common.utils.DateUtils;
import com.delic.common.utils.StringUtils;
import com.delic.zwds.astro.*;
import com.nlf.calendar.Lunar;

import java.util.*;

/**
 * @Description
 **/
public class ZwCommonUtils {

    // * default: 以《紫微斗数全书》为基础安星
// * zhongzhou: 以中州派安星法为基础安星
    private static final String algorithm = "default";

    private static List<ZwHeavenlyStems> heavenlyStems;
    private static List<ZwEarthlyBranches> earthlyBranches;
    private static List<ZwStarsInfo> starsInfo;

    static {
        heavenlyStems = ZwHeavenlyStems.queryData();
        earthlyBranches = ZwEarthlyBranches.queryData();
        starsInfo = ZwStarsInfo.queryData();
    }

    // 获取 紫微斗数四化
    public static String[] getTargetMutagens(String stemKey) {

        for (ZwHeavenlyStems tmp : heavenlyStems) {
            if (tmp.getStemCode().equals(stemKey)) {
                return tmp.getStemProperties().getMutagen();
            }
        }
        return new String[0];
    }

    /**
     * 用于处理索引，将索引锁定在 0~max 范围内
     *
     * @param index 当前索引
     * @param max   最大循环数，默认为12【因为12用得最多，宫位数量以及十二地支数量都为12，所以将12作为默认值】
     * @returns {number} 处理后的索引
     */
    public static Integer fixIndex(Integer index, Integer max) {
        if (max == null) {
            max = 12;
        }
        if (index < 0) {
            return fixIndex(index + max, max);
        }

        if (index > max - 1) {
            return fixIndex(index - max, max);
        }
        int res = (index == 0) ? 0 : index;
        return res;
    }

    /**
     * 因为宫位是从寅宫开始的排列的，所以需要将目标地支的序号减去寅的序号才能得到宫位的序号
     * fixEarthlyBranchIndex
     *
     * @param {EarthlyBranchName} earthlyBranch 地支
     * @returns {number} 该地支对应的宫位索引序号
     */
    public static Integer earthlyBranchIndexToPalaceIndex(String earthlyBranchName) {
        String branchCode = ZwConstants.zeNameToCode.getOrDefault(earthlyBranchName, "Earthly");
        int earthlyBranch = -1;
        for (ZwEarthlyBranches branches : earthlyBranches) {
            earthlyBranch++;
            if (branches.getBranchCode().equals(branchCode)) {
                break;
            }
        }
        int yin = 2;
        return fixIndex(earthlyBranch - yin, null);
    }

    /**
     * 配置星耀亮度
     *
     * @param {StarName} starName 星耀名字
     * @param {number}   index 所在宫位索引
     * @return Brightness
     */
    public static String getBrightness(String starName, Integer index) {
//        String starCode = ZwConstants.zeNameToCode.getOrDefault(starName, "Earthly");
        ZwStarsInfo star = null;
        int starIndex = -1;
        for (ZwStarsInfo info : starsInfo) {
            starIndex++;
            if (info.getStarCode().equals(starName)) {
                star = info;
                break;
            }
        }
        if (star == null || star.getStarProperties().getBrightness().length <= starIndex) {
            return "";
        }
        String res = star.getStarProperties().getBrightness()[fixIndex(starIndex, null)];

        return res;
    }

    // Mutagen
    public static ZwCodeName getMutagen(String starName, String heavenlyStemName) {
        String starCode = ZwConstants.zeNameToCode.getOrDefault(starName, starName);
        String stemCode = ZwConstants.HEAVENLY_STEMS_NAME_MAP.getOrDefault(heavenlyStemName, heavenlyStemName);

        String[] target = getTargetMutagens(stemCode);

        int targetIndex = -1;
        for (String tmp : target) {
            targetIndex++;
            if (tmp.equals(starCode)) {
                break;
            }
        }
        return new ZwCodeName(ZwConstants.MUTAGEN[targetIndex], ZwConstants.zeCodeToName.get(ZwConstants.MUTAGEN[targetIndex]));
    }

    public static List<ZwCodeName> getMutagensByHeavenlyStem(String heavenlyStemName) {
        String stemCode = ZwConstants.zeNameToCode.getOrDefault(heavenlyStemName, "Heavenly");
        String[] target = getTargetMutagens(stemCode);

        List<ZwCodeName> resList = new ArrayList<>();
        for (String tmp : target) {
            resList.add(new ZwCodeName(tmp, ZwConstants.zeCodeToName.get(tmp)));
        }
        return resList;
    }

    /**
     * 调整农历月份的索引
     * <p>
     * 正月建寅（正月地支为寅），fixLeap为是否调整闰月情况
     * 若调整闰月，则闰月的前15天按上月算，后面天数按下月算
     * 比如 闰二月 时，fixLeap 为 true 时 闰二月十五(含)前
     * 的月份按二月算，之后的按三月算
     *
     * @param {string}   solarDateStr 阳历日期
     * @param {number}   timeIndex 时辰序号
     * @param {vboolean} fixLeap 是否调整闰月
     * @returns {number} 月份索引
     */
    public static Integer fixLunarMonthIndex(String solarDateStr, Integer timeIndex, boolean fixLeap) {
        // 公历转农历
        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDateStr));
        int lunarMonth = lunar.getMonth();
        int lunarDay = lunar.getDay();
        boolean isLeap = lunar.getSolar().isLeapYear();
        // 紫微斗数以`寅`宫为第一个宫位
        int firstIndex = 2;
        boolean needToAdd = isLeap && fixLeap && lunarDay > 15 && timeIndex != 12;

        return fixIndex(lunarMonth + 1 - firstIndex + (needToAdd ? 1 : 0), null);
    }

    /**
     * 获取农历日期【天】的索引，晚子时将加一天，所以如果是晚子时下标不需要减一
     *
     * @param lunarDay  农历日期【天】
     * @param timeIndex 时辰索引
     * @returns {number} 农历日期【天】
     */
    public static Integer fixLunarDayIndex(Integer lunarDay, Integer timeIndex) {
        return timeIndex >= 12 ? lunarDay : lunarDay - 1;
    }

    /**
     * 将多个星耀数组合并到一起
     *
     * @param {FunctionalStar[][][]} stars 星耀数组
     * @returns {FunctionalStar[][]} 合并后的星耀
     */
//    public String[][] mergeStars(String[] FunctionalStar) {
//        String[][] finalStars = new String[12][];
////        stars.forEach((item) => {
////                item.forEach((subItem, index) => {
////                Array.prototype.push.apply(finalStars[index], subItem);
////    });
////  });
//        return finalStars;
//    }

    /**
     * 将时间的小时转化为时辰的索引
     *
     * @param {number} hour 当前时间的小时数
     * @returns {number} 时辰的索引
     */
    public static Integer timeToIndex(Integer hour) {
        if (hour == 0) {
            // 00:00～01:00 为早子时
            return 0;
        }
        if (hour == 23) {
            // 23:00～00:00 为晚子时
            return 12;
        }
        return (int) Math.floor((double) (hour + 1) / 2);
    }

    /**
     * 处理地支相对于十二宫的索引，因为十二宫是以寅宫开始，所以下标需要减去地支寅的索引
     *
     * @param {EarthlyBranchName} earthlyBranch 地支
     * @returns {number} Number(0~11)
     */
    public static Integer fixEarthlyBranchIndex(String earthlyBranchName) {
        if (!earthlyBranchName.endsWith("Earthly")) {
            earthlyBranchName = earthlyBranchName + "Earthly";
        }
//        String branchCode = ZwConstants.zeNameToCode.get(earthlyBranchName);
        int earthlyBranch = -1;
        for (ZwEarthlyBranches branches : earthlyBranches) {
            earthlyBranch++;
            if (branches.getBranchCode().equals(earthlyBranchName)) {
                break;
            }
        }
        int yin = 2;
        return fixIndex(earthlyBranch - yin, null);
    }


    /**
     * 起小限
     * <p>
     * - 小限一年一度逢，男顺女逆不相同，
     * - 寅午戍人辰上起，申子辰人自戍宫，
     * - 巳酉丑人未宫始，亥卯未人起丑宫。
     *
     * @param {EarthlyBranchName} earthlyBranchName 地支
     * @returns {number} 小限开始的宫位索引
     */
    public static Integer getAgeIndex(String earthlyBranchName) {
        String branchCode = ZwConstants.zeNameToCode.getOrDefault(earthlyBranchName, "Earthly");
        int earthlyBranch = -1;
        for (ZwEarthlyBranches branches : earthlyBranches) {
            earthlyBranch++;
            if (branches.getBranchCode().equals(branchCode)) {
                break;
            }
        }
        int ageIdx = -1;

        if (Arrays.asList("yinEarthly", "wuEarthly", "xuEarthly").contains(earthlyBranch)) {
            ageIdx = fixEarthlyBranchIndex("chen");
        } else if (Arrays.asList("shenEarthly", "ziEarthly", "chenEarthly").contains(earthlyBranch)) {
            ageIdx = fixEarthlyBranchIndex("xu");
        } else if (Arrays.asList("siEarthly", "youEarthly", "chouEarthly").contains(earthlyBranch)) {
            ageIdx = fixEarthlyBranchIndex("wei");
        } else if (Arrays.asList("haiEarthly", "maoEarthly", "weiEarthly").contains(earthlyBranch)) {
            ageIdx = fixIndex(fixEarthlyBranchIndex("chou"), null);
        }
        return ageIdx;
    }

    /**
     * 返回翻译后的干支纪年字符串 HeavenlyStemAndEarthlyBranchDate
     *
     * @param chineseDate 干支纪年日期对象 庚辰 甲申 丙午 庚寅
     * @returns 干支纪年字符串
     */
    public static String translateChineseDate(Lunar lunarByDay, Lunar lunarByTime,Integer timeIndex) {

        // 2. 获取日干（用于计算时柱）
        String dayGan = lunarByDay.getDayGan(); // 应该是 "乙"

        // 3. 计算时柱（假设时间在酉时，17:00 - 19:00）
        String timeGan = calculateTimeGan(dayGan, timeIndex); // 10 = 酉时
        String timeZhi = lunarByTime.getTimeZhi(); // 应该是 "酉"

        // 4. 输出完整八字
        return String.format("%s %s %s %s",
                lunarByDay.getYearGan() + lunarByDay.getYearZhi(),
                lunarByDay.getMonthGan() + lunarByDay.getMonthZhi(),
                lunarByDay.getDayGan() + lunarByDay.getDayZhi(),
                timeGan + timeZhi);
    }

    /**
     * 根据日干和时辰计算时干
     * @param dayGan 日干（甲、乙、丙...）
     * @param timeZhiIndex 时辰序号（0=子时，1=丑时...10=酉时...）
     */
    private static String calculateTimeGan(String dayGan, int timeZhiIndex) {
        String[] timeGanStarts = {"甲", "丙", "戊", "庚", "壬"}; // 甲己→甲子，乙庚→丙子，丙辛→戊子...
        int startIndex = "甲乙丙丁戊己庚辛壬癸".indexOf(dayGan) % 5; // 0=甲/己，1=乙/庚...
        String startGan = timeGanStarts[startIndex];

        int ganIndex = ("甲乙丙丁戊己庚辛壬癸".indexOf(startGan) + timeZhiIndex) % 10;
        return "甲乙丙丁戊己庚辛壬癸".substring(ganIndex, ganIndex + 1);
    }

    /**
     * 安杂耀
     *
     * @param {AstrolabeParam} param - 通用排盘参数参数
     *                         solarDate: string 阳历日期，格式为YYYY-MM-DD
     *                         timeIndex: number 时辰索引【0～12】，0为早子时，12为晚子时
     *                         fixLeap?: boolean 是否调整农历闰月（若该月不是闰月则不会生效），调整后闰月十五日之后按下月算
     *                         gender?: GenderName 性别，不是每个方法都需要性别，所以将之设置为可选
     *                         from?: { heavenlyStem: HeavenlyStemName; earthlyBranch: EarthlyBranchName } 五行局起始干支，用于中州派的地盘、人盘排法，不传该参数即为天盘数据
     * @returns 38杂耀
     */
    public static List<List<ZwEntity.Star>> getAdjectiveStar(String solarDate, Integer timeIndex, boolean fixLeap, String gender,
                                                             String heavenlyStem, String earthlyBranch) {
        List<List<ZwEntity.Star>> stars = new ArrayList<>();


//  const { algorithm } = getConfig();
//  const stars = initStars();
//  const { yearly } = getHeavenlyStemAndEarthlyBranchBySolarDate(solarDate, timeIndex, { year: getConfig().yearDivide, });
        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDate));
        String yearly = lunar.getYearGan() + lunar.getYearZhi();

        Integer[] yearlyIndex = getYearlyStarIndex(solarDate, timeIndex, fixLeap, gender);
        Integer[] monthlyIndex = getMonthlyStarIndex(solarDate, timeIndex, fixLeap);
        Integer[] dailyIndex = getDailyStarIndex(solarDate, timeIndex, fixLeap);
        Integer[] timelyIndex = getTimelyStarIndex(timeIndex);
//  const { hongluanIndex, tianxiIndex } = getLuanXiIndex(yearly[1]);
//  const { suiqian12 } = getYearly12(solarDate);
        Integer[] luanXiList = getLuanXiIndex(java.lang.String.valueOf(yearly.charAt(1)));
        String[] suiqian12 = getYearly12(solarDate)[0];

        for (int i = 0; i < 24; i++) {
            stars.add(new ArrayList<>());
        }
        Map<String, Integer> yearStarIndexMap = new HashMap<String, Integer>() {{
            put("xianchiIndex", 0);
            put("huagaiIndex", 1);
            put("guchenIndex", 2);
            put("guasuIndex", 3);
            put("tiancaiIndex", 4);
            put("tianshouIndex", 5);
            put("tianchuIndex", 6);
            put("posuiIndex", 7);
            put("feilianIndex", 8);
            put("longchiIndex", 9);
            put("fenggeIndex", 10);
            put("tiankuIndex", 11);
            put("tianxuIndex", 12);
            put("tianguanIndex", 13);
            put("tianfuIndex", 14);
            put("tiandeIndex", 15);
            put("yuedeIndex", 16);
            put("tiankongIndex", 17);
            put("jieluIndex", 18);
            put("kongwangIndex", 19);
            put("xunkongIndex", 20);
            put("tianshangIndex", 21);
            put("tianshiIndex", 22);
            put("jiekongIndex", 23);
            put("jieshaAdjIndex", 24);
            put("nianjieIndex", 25);
            put("dahaoAdjIndex", 26);
        }};

        Map<String, Integer> monthStarIndexMap = new HashMap<String, Integer>() {{
            put("yuejieIndex", 0);
            put("tianyaoIndex", 1);
            put("tianxingIndex", 2);
            put("yinshaIndex", 3);
            put("tianyueIndex", 4);
            put("tianwuIndex", 5);
        }};


        stars.get(luanXiList[0]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("hongluan"), ZwStarTypeEnum.flower, ZwScopeEnum.origin, null, null));
        stars.get(luanXiList[1]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianxi"), ZwStarTypeEnum.flower, ZwScopeEnum.origin, null, null));
        stars.get(monthlyIndex[monthStarIndexMap.get("tianyaoIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianyao"), ZwStarTypeEnum.flower, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("xianchiIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("xianchi"), ZwStarTypeEnum.flower, ZwScopeEnum.origin, null, null));

        stars.get(monthlyIndex[monthStarIndexMap.get("yuejieIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("jieshen"), ZwStarTypeEnum.helper, ZwScopeEnum.origin, null, null));
        stars.get(dailyIndex[0]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("santai"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(dailyIndex[1]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("bazuo"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(dailyIndex[2]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("engguang"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(dailyIndex[3]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tiangui"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("longchiIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("longchi"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("fenggeIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("fengge"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("tiancaiIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tiancai"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("tianshouIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianshou"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(timelyIndex[0]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("taifu"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(timelyIndex[1]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("fenggao"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(monthlyIndex[monthStarIndexMap.get("tianwuIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianwu"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("huagaiIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("huagai"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("tianguanIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianguan"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("tianfuIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianfu"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("tianchuIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianchu"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(monthlyIndex[monthStarIndexMap.get("tianyueIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianyue"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("tiandeIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tiande"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("yuedeIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("yuede"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("tiankongIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tiankong"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("xunkongIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("xunkong"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));

        if (!"zhongzhou".equals(algorithm)) {
            // 中州派没有的星耀
            stars.get(yearlyIndex[yearStarIndexMap.get("jieluIndex")]).add(new ZwEntity.Star(
                    ZwConstants.zeCodeToName.get("jielu"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
            stars.get(yearlyIndex[yearStarIndexMap.get("kongwangIndex")]).add(new ZwEntity.Star(
                    ZwConstants.zeCodeToName.get("kongwang"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        } else {
            // 中州派特有的星耀
            stars.get(Arrays.asList(suiqian12).indexOf("longde")).add(new ZwEntity.Star(
                    ZwConstants.zeCodeToName.get("longde"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
            stars.get(yearlyIndex[yearStarIndexMap.get("jiekongIndex")]).add(new ZwEntity.Star(
                    ZwConstants.zeCodeToName.get("jiekong"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
            stars.get(yearlyIndex[yearStarIndexMap.get("jieshaAdjIndex")]).add(new ZwEntity.Star(
                    ZwConstants.zeCodeToName.get("jieshaAdj"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
            stars.get(yearlyIndex[yearStarIndexMap.get("dahaoAdjIndex")]).add(new ZwEntity.Star(
                    ZwConstants.zeCodeToName.get("dahao"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        }

        stars.get(yearlyIndex[yearStarIndexMap.get("guchenIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("guchen"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("guasuIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("guasu"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("feilianIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("feilian"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("posuiIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("posui"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(monthlyIndex[monthStarIndexMap.get("tianxingIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianxing"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(monthlyIndex[monthStarIndexMap.get("yinshaIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("yinsha"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("tiankuIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianku"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("tianxuIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianxu"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("tianshiIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianshi"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));
        stars.get(yearlyIndex[yearStarIndexMap.get("tianshangIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianshang"), ZwStarTypeEnum.adjective, ZwScopeEnum.origin, null, null));

        // 生年年解
        stars.get(yearlyIndex[yearStarIndexMap.get("nianjieIndex")]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("nianjie"), ZwStarTypeEnum.helper, ZwScopeEnum.origin, null, null));

//        stars[hongluanIndex].push(new FunctionalStar({ name: t("hongluan"), type: "flower", scope: "origin" }));
//        stars[tianxiIndex].push(new FunctionalStar({ name: t("tianxi"), type: "flower", scope: "origin" }));
//        stars[monthlyIndex.tianyaoIndex].push(new FunctionalStar({ name: t("tianyao"), type: "flower", scope: "origin" }));
//        stars[yearlyIndex.xianchiIndex].push(new FunctionalStar({ name: t("xianchi"), type: "flower", scope: "origin" }));
//        stars[monthlyIndex.yuejieIndex].push(new FunctionalStar({ name: t("jieshen"), type: "helper", scope: "origin" }));
//        stars[dailyIndex.santaiIndex].push(new FunctionalStar({ name: t("santai"), type: "adjective", scope: "origin" }));
//        stars[dailyIndex.bazuoIndex].push(new FunctionalStar({ name: t("bazuo"), type: "adjective", scope: "origin" }));
//        stars[dailyIndex.enguangIndex].push(new FunctionalStar({ name: t("engguang"), type: "adjective", scope: "origin" }));
//        stars[dailyIndex.tianguiIndex].push(new FunctionalStar({ name: t("tiangui"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.longchiIndex].push(new FunctionalStar({ name: t("longchi"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.fenggeIndex].push(new FunctionalStar({ name: t("fengge"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.tiancaiIndex].push(new FunctionalStar({ name: t("tiancai"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.tianshouIndex].push( new FunctionalStar({ name: t("tianshou"), type: "adjective", scope: "origin" }), );
//        stars[timelyIndex.taifuIndex].push(new FunctionalStar({ name: t("taifu"), type: "adjective", scope: "origin" }));
//        stars[timelyIndex.fenggaoIndex].push(new FunctionalStar({ name: t("fenggao"), type: "adjective", scope: "origin" }));
//        stars[monthlyIndex.tianwuIndex].push(new FunctionalStar({ name: t("tianwu"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.huagaiIndex].push(new FunctionalStar({ name: t("huagai"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.tianguanIndex].push(  new FunctionalStar({ name: t("tianguan"), type: "adjective", scope: "origin" }), );
//        stars[yearlyIndex.tianfuIndex].push(new FunctionalStar({ name: t("tianfu"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.tianchuIndex].push(new FunctionalStar({ name: t("tianchu"), type: "adjective", scope: "origin" }));
//        stars[monthlyIndex.tianyueIndex].push(new FunctionalStar({ name: t("tianyue"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.tiandeIndex].push(new FunctionalStar({ name: t("tiande"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.yuedeIndex].push(new FunctionalStar({ name: t("yuede"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.tiankongIndex].push( new FunctionalStar({ name: t("tiankong"), type: "adjective", scope: "origin" }), );
//        stars[yearlyIndex.xunkongIndex].push(new FunctionalStar({ name: t("xunkong"), type: "adjective", scope: "origin" }));
//
//        if (algorithm !== "zhongzhou") {
//            // 中州派没有的星耀
//            stars[yearlyIndex.jieluIndex].push(new FunctionalStar({ name: t("jielu"), type: "adjective", scope: "origin" }));
//            stars[yearlyIndex.kongwangIndex].push( new FunctionalStar({ name: t("kongwang"), type: "adjective", scope: "origin" }), );
//        } else {
//            // 中州派特有的星耀
//            stars[suiqian12.indexOf(t(kot("longde")))].push( new FunctionalStar({ name: t("longde"), type: "adjective", scope: "origin" }), );
//            stars[yearlyIndex.jiekongIndex].push( new FunctionalStar({ name: t("jiekong"), type: "adjective", scope: "origin" }), );
//            stars[yearlyIndex.jieshaAdjIndex].push(  new FunctionalStar({ name: t("jieshaAdj"), type: "adjective", scope: "origin" }),  );
//            stars[yearlyIndex.dahaoAdjIndex].push(new FunctionalStar({ name: t("dahao"), type: "adjective", scope: "origin" }));
//        }
//
//        stars[yearlyIndex.guchenIndex].push(new FunctionalStar({ name: t("guchen"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.guasuIndex].push(new FunctionalStar({ name: t("guasu"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.feilianIndex].push(new FunctionalStar({ name: t("feilian"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.posuiIndex].push(new FunctionalStar({ name: t("posui"), type: "adjective", scope: "origin" }));
//        stars[monthlyIndex.tianxingIndex].push( new FunctionalStar({ name: t("tianxing"), type: "adjective", scope: "origin" }), );
//        stars[monthlyIndex.yinshaIndex].push(new FunctionalStar({ name: t("yinsha"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.tiankuIndex].push(new FunctionalStar({ name: t("tianku"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.tianxuIndex].push(new FunctionalStar({ name: t("tianxu"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.tianshiIndex].push(new FunctionalStar({ name: t("tianshi"), type: "adjective", scope: "origin" }));
//        stars[yearlyIndex.tianshangIndex].push( new FunctionalStar({ name: t("tianshang"), type: "adjective", scope: "origin" }), );
//
//        // 生年年解
//        stars[yearlyIndex.nianjieIndex].push(new FunctionalStar({ name: t("nianjie"), type: "helper", scope: "origin" }));

        return stars;
    }

    /**
     * 获取长生12神开始的宫位索引
     * <p>
     * - 水二局长生在申
     * - 木三局长生在亥
     * - 金四局长生在巳
     * - 土五局长生在申
     * - 火六局长生在寅，
     *
     * @param fiveElementClassName 五行局
     * @returns 长生12神开始的索引
     */
    public static Integer getChangesheng12StartIndex(String fiveElementClassName) {

        ZwFiveElementsEnum fiveElementClass = null;
        for (ZwFiveElementsEnum tmp : ZwFiveElementsEnum.values()) {
            if (tmp.getName().equals(fiveElementClassName)) {
                fiveElementClass = tmp;
                break;
            }
        }
        int startIdx = 0;
        if (fiveElementClass != null) {
            switch (fiveElementClass.getCode()) {
                case 2:
                case 5: {
                    startIdx = fixEarthlyBranchIndex("shen");
                    break;
                }
                case 3: {
                    startIdx = fixEarthlyBranchIndex("hai");
                    break;
                }
                case 4: {
                    startIdx = fixEarthlyBranchIndex("si");
                    break;
                }
                case 6: {
                    startIdx = fixEarthlyBranchIndex("yin");
                    break;
                }
            }
        }
        return startIdx;
    }

    /**
     * 长生12神。
     * <p>
     * 阳男阴女顺行，阴男阳女逆行，安长生、沐浴、冠带、临官、帝旺、衰、病、死、墓、绝 、胎、养。
     *
     * @param {AstrolabeParam} param 通用排盘参数
     * @returns 长生12神从寅宫开始的顺序
     */
    public static String[] getchangsheng12(String solarDate, Integer timeIndex, boolean fixLeap, String gender,
                                           String heavenlyStem, String earthlyBranch) {
//  const { solarDate, gender } = param;
        //StarName[]
        String[] changsheng12 = new String[12];
        ZwGenderEnum genderEnum = null;
        if (StringUtils.isNoneBlank(gender)) {
            for (ZwGenderEnum tmp : ZwGenderEnum.values()) {
                if (tmp.getName().equals(gender)) {
                    genderEnum = tmp;
                    break;
                }
            }
        }

        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDate));
        String yearly = lunar.getYearGan() + lunar.getYearZhi();

        //获取年的地支
        String branchCode = ZwConstants.zeNameToCode.getOrDefault(java.lang.String.valueOf(yearly.charAt(1)), "Earthly");
        ZwEarthlyBranches.BranchProperties earthlyBranchOfYear = null;
        for (ZwEarthlyBranches tmp : earthlyBranches) {
            if (tmp.getBranchCode().equals(branchCode)) {
                earthlyBranchOfYear = tmp.getBranchProperties();
                break;
            }
        }


        // 获取命宫干支，需要通过命宫干支计算五行局
//  const { heavenlyStemOfSoul, earthlyBranchOfSoul } = getSoulAndBody(param);
        String[] soulList = getSoulAndBody(solarDate, timeIndex, fixLeap, gender, heavenlyStem, earthlyBranch);
        // 获取五行局，通过五行局获取起运年龄
        ZwFiveElementsEnum fiveElementClass = getFiveElementsClass(soulList[2], soulList[3]);
        // 长生12神顺序 StarKey
        String[] stars = new String[]{
                "changsheng",
                "muyu",
                "guandai",
                "linguan",
                "diwang",
                "shuai",
                "bing",
                "si",
                "mu",
                "jue",
                "tai",
                "yang"};
        Integer startIdx = getChangesheng12StartIndex(fiveElementClass.getName());

        for (int i = 0; i < stars.length; i++) {
            int idx = 0;

            if (Objects.equals(genderEnum.getYinYang(), earthlyBranchOfYear.getYinYang())) {
                idx = fixIndex(i + startIdx, null);
            } else {
                idx = fixIndex(startIdx - i, null);
            }

            changsheng12[idx] = ZwConstants.zeCodeToName.get(stars[i]);
        }

        return changsheng12;
    }

    /**
     * 博士12神。
     * <p>
     * 从禄存起，阳男阴女顺行，阴男阳女逆行。安博士、力士、青龙、小耗、将军、奏书、飞廉、喜神、病符、大耗、伏兵、官府。
     *
     * @param solarDateStr 阳历日期字符串
     * @param gender       性别【男｜女】 GenderName
     * @returns 博士12神从寅宫开始的顺序 StarName[]
     */
    public static String[] getBoShi12(String solarDateStr, String gender) {
        ZwGenderEnum genderEnum = null;
        if (StringUtils.isNoneBlank(gender)) {
            for (ZwGenderEnum tmp : ZwGenderEnum.values()) {
                if (tmp.getName().equals(gender)) {
                    genderEnum = tmp;
                    break;
                }
            }
        }

        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDateStr));
        String yearly = lunar.getYearGan() + lunar.getYearZhi();

        //获取年的天干
        String stemCode = ZwConstants.zeNameToCode.getOrDefault(java.lang.String.valueOf(yearly.charAt(0)), "Heavenly");
        ZwHeavenlyStems.StemProperties heavenlyStemOfYear;
        int heavenlyStemOfYearIndex = -1;
        for (ZwHeavenlyStems tmp : heavenlyStems) {
            heavenlyStemOfYearIndex++;
            if (tmp.getStemCode().equals(stemCode)) {
                heavenlyStemOfYear = tmp.getStemProperties();
                break;
            }
        }

        //获取年的地支
        String branchCode = ZwConstants.zeNameToCode.getOrDefault(java.lang.String.valueOf(yearly.charAt(1)), "Earthly");
        ZwEarthlyBranches.BranchProperties earthlyBranchOfYear = null;
        for (ZwEarthlyBranches tmp : earthlyBranches) {
            if (tmp.getBranchCode().equals(branchCode)) {
                earthlyBranchOfYear = tmp.getBranchProperties();
                break;
            }
        }


//  const [heavenlyStemNameOfYear, earthlyBranchNameOfYear] =yearly;
//  const earthlyBranchOfYear = kot < EarthlyBranchKey > (earthlyBranchNameOfYear, "Earthly");
        // 博士12神的顺序StarKey[]
        String[] stars = new String[]{
                "boshi",
                "lishi",
                "qinglong",
                "xiaohao",
                "jiangjun",
                "zhoushu",
                "faylian",
                "xishen",
                "bingfu",
                "dahao",
                "fubing",
                "guanfu"
        };
        Integer[] luIndexList = getLuYangTuoMaIndex(java.lang.String.valueOf(yearly.charAt(0)), java.lang.String.valueOf(yearly.charAt(1)));
        int luIndex = luIndexList[0];
        //StarName[]
        String[] boshi12 = new String[12];

        for (int i = 0; i < stars.length; i++) {
            // 阳男阴女顺行，阴男阳女逆部
            int idx = fixIndex(Objects.equals(genderEnum.getYinYang(), earthlyBranchOfYear.getYinYang()) ? luIndex + i : luIndex - i, null
            );
            boshi12[idx] = ZwConstants.zeCodeToName.get(stars[i]);
        }
        return boshi12;
    }


    /**
     * 安流年将前诸星（按流年地支起将星）
     * - 寅午戍年将星午，申子辰年子将星，
     * - 巳酉丑将酉上驻，亥卯未将卯上停。
     * - 攀鞍岁驿并息神，华盖劫煞灾煞轻，
     * - 天煞指背咸池续，月煞亡神次第行。
     *
     * @param earthlyBranchName 地支
     * @returns 将前诸星起始索引
     */
    public static Integer getJiangqian12StartIndex(String earthlyBranchName) {
        int jqStartIdx = -1;
        String earthlyBranchOfYear = ZwConstants.zeNameToCode.get(earthlyBranchName);
        //kot < EarthlyBranchKey > (earthlyBranchName, "Earthly");

        if (Arrays.asList("yinEarthly", "wuEarthly", "xuEarthly").contains(earthlyBranchOfYear)) {
            jqStartIdx = fixEarthlyBranchIndex("woo");
        } else if (Arrays.asList("shenEarthly", "ziEarthly", "chenEarthly").contains(earthlyBranchOfYear)) {
            jqStartIdx = fixEarthlyBranchIndex("zi");
        } else if (Arrays.asList("siEarthly", "youEarthly", "chouEarthly").contains(earthlyBranchOfYear)) {
            jqStartIdx = fixEarthlyBranchIndex("you");
        } else if (Arrays.asList("haiEarthly", "maoEarthly", "weiEarthly").contains(earthlyBranchOfYear)) {
            jqStartIdx = fixEarthlyBranchIndex("mao");
        }

        return fixIndex(jqStartIdx, null);
    }


    /**
     * 流年诸星。
     * <p>
     * - 流年岁前诸星
     * - 流年地支起岁建，岁前首先是晦气，
     * - 丧门贯索及官符，小耗大耗龙德继，
     * - 白虎天德连吊客，病符居后须当记。
     * <p>
     * - 安流年将前诸星（按流年地支起将星）
     * - 寅午戍年将星午，申子辰年子将星，
     * - 巳酉丑将酉上驻，亥卯未将卯上停。
     * - 攀鞍岁驿并息神，华盖劫煞灾煞轻，
     * - 天煞指背咸池续，月煞亡神次第行。
     *
     * @param solarDateStr 阳历日期字符串
     * @returns 流年诸星从寅宫开始的顺序
     * suiqian12:  StarName[];  jiangqian12:  StarName[]
     */
    public static String[][] getYearly12(String solarDateStr) {
        // StarName[] = [];
        String[] jiangqian12 = new String[12];

        // suiqian12[] = [];
        String[] suiqian12 = new String[12];

//  const{ algorithm } =getConfig();

        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDateStr));
        String yearly = lunar.getYearGan() + lunar.getYearZhi();

        //获取年的天干
        String stemCode = ZwConstants.zeNameToCode.getOrDefault(java.lang.String.valueOf(yearly.charAt(0)), "Heavenly");
        ZwHeavenlyStems.StemProperties heavenlyStemOfYear;
        int heavenlyStemOfYearIndex = -1;
        for (ZwHeavenlyStems tmp : heavenlyStems) {
            heavenlyStemOfYearIndex++;
            if (tmp.getStemCode().equals(stemCode)) {
                heavenlyStemOfYear = tmp.getStemProperties();
                break;
            }
        }
//  const{ yearly } =getHeavenlyStemAndEarthlyBranchBySolarDate(solarDateStr, 0, {
//            // 流年神煞应该用立春为界，但为了满足不同流派的需求允许配置
//            year:getConfig().horoscopeDivide,
//  });


        // 中州派的大耗叫岁破 StarKey[]
        String[] ts12shen
                =
                Objects.equals(algorithm, "zhongzhou")
                        ? new String[]{
                        "suijian",
                        "huiqi",
                        "sangmen",
                        "guansuo",
                        "gwanfu",
                        "xiaohao",
                        "suipo",
                        "longde",
                        "baihu",
                        "tiande",
                        "diaoke",
                        "bingfu",
                }
                        : new String[]{
                        "suijian",
                        "huiqi",
                        "sangmen",
                        "guansuo",
                        "gwanfu",
                        "xiaohao",
                        "dahao",
                        "longde",
                        "baihu",
                        "tiande",
                        "diaoke",
                        "bingfu",
                };

        for (int i = 0; i < ts12shen.length; i++) {
            int idx = fixIndex(fixEarthlyBranchIndex(java.lang.String.valueOf(yearly.charAt(1))) + i, null);

            suiqian12[idx] = ZwConstants.zeCodeToName.get(ts12shen[i]);
        }

        //StarKey[]
        String[] jq12shen
                = new String[]{
                "jiangxing",
                "panan",
                "suiyi",
                "xiishen",
                "huagai",
                "jiesha",
                "zhaisha",
                "tiansha",
                "zhibei",
                "xianchi",
                "yuesha",
                "wangshen",
        };

        Integer jiangqian12StartIndex = getJiangqian12StartIndex(java.lang.String.valueOf(yearly.charAt(1)));

        for (int i = 0; i < jq12shen.length; i++) {
            int idx = fixIndex(jiangqian12StartIndex + i, null);

            jiangqian12[idx] = ZwConstants.zeCodeToName.get(jq12shen[i]);
        }

        return new String[][]{suiqian12, jiangqian12};

    }

    /**
     * 获取流耀
     * <p>
     * 魁钺昌曲禄羊陀马鸾喜
     *
     * @param heavenlyStem  天干 HeavenlyStemName
     * @param earthlyBranch 地支 EarthlyBranchName
     * @param scope         Scope
     * @return :FunctionalStar[][]
     */
    public static List<List<ZwEntity.Star>> getHoroscopeStar(String heavenlyStem, String earthlyBranch, ZwScopeEnum scope) {
//  const{ kuiIndex, yueIndex } =getKuiYueIndex(heavenlyStem);
//  const{  changIndex, quIndex } =getChangQuIndexByHeavenlyStem(heavenlyStem);
//  const{ luIndex, yangIndex, tuoIndex, maIndex  } =getLuYangTuoMaIndex(heavenlyStem, earthlyBranch);
//  const{  hongluanIndex, tianxiIndex  } =getLuanXiIndex(earthlyBranch);
//  const stars = initStars();

        Integer[] kuiYueList = getKuiYueIndex(heavenlyStem);
        Integer[] changQuIndexList = getChangQuIndexByHeavenlyStem(heavenlyStem);
        Integer[] luYangTuoMaIndexList = getLuYangTuoMaIndex(heavenlyStem, earthlyBranch);
        Integer[] luanXiIndexeList = getLuanXiIndex(earthlyBranch);

//        String[] transList = new String[]{"tiankui" ,"tianyue" , "wenchang" , "wenqu" , "lucun" , "qingyang" , "tuoluo" , "tianma" , "hongluan" , "tianxi"};
        Map<String, Map<String, String>> transMap = new HashMap<String, Map<String, String>>() {{
            put("origin", new HashMap<String, String>() {{
                put("tiankui", "tiankuiMin");
                put("tianyue", "tianyueMin");
                put("wenchang", "wenchangMin");
                put("wenqu", "wenquMin");
                put("lucun", "lucunMin");
                put("qingyang", "qingyangMin");
                put("tuoluo", "tuoluoMin");
                put("tianma", "tianmaMin");
                put("hongluan", "hongluanMin");
                put("tianxi", "tianxi");
            }});
            put("decadal", new HashMap<String, String>() {{
                put("tiankui", "yunkui");
                put("tianyue", "yunyue");
                put("wenchang", "yunchang");
                put("wenqu", "yunqu");
                put("lucun", "yunlu");
                put("qingyang", "yunyang");
                put("tuoluo", "yuntuo");
                put("tianma", "yunma");
                put("hongluan", "yunluan");
                put("tianxi", "yunxi");
            }});
            put("yearly", new HashMap<String, String>() {{
                put("tiankui", "liukui");
                put("tianyue", "liuyue");
                put("wenchang", "liuchang");
                put("wenqu", "liuqu");
                put("lucun", "liulu");
                put("qingyang", "liuyang");
                put("tuoluo", "liutuo");
                put("tianma", "liuma");
                put("hongluan", "liuluan");
                put("tianxi", "liuxi");
            }});
            put("monthly", new HashMap<String, String>() {{
                put("tiankui", "yuekui");
                put("tianyue", "yueyue");
                put("wenchang", "yuechang");
                put("wenqu", "yuequ");
                put("lucun", "yuelu");
                put("qingyang", "yueyang");
                put("tuoluo", "yuetuo");
                put("tianma", "yuema");
                put("hongluan", "yueluan");
                put("tianxi", "yuexi");
            }});
            put("daily", new HashMap<String, String>() {{
                put("tiankui", "rikui");
                put("tianyue", "riyue");
                put("wenchang", "richang");
                put("wenqu", "riqu");
                put("lucun", "rilu");
                put("qingyang", "riyang");
                put("tuoluo", "rituo");
                put("tianma", "rima");
                put("hongluan", "riluan");
                put("tianxi", "rixi");
            }});
            put("hourly", new HashMap<String, String>() {{
                put("tiankui", "shikui");
                put("tianyue", "shiyue");
                put("wenchang", "shichang");
                put("wenqu", "shiqu");
                put("lucun", "shilu");
                put("qingyang", "shiyang");
                put("tuoluo", "shituo");
                put("tianma", "shima");
                put("hongluan", "shiluan");
                put("tianxi", "shixi");
            }});
        }};

        List<List<ZwEntity.Star>> stars = new ArrayList<>(16);
        for (int i = 0; i < 16; i++) {
            stars.add(new ArrayList<>());
        }
        //"yearly"
        if (scope == ZwScopeEnum.yearly) {
            int nianjieIndex = getNianjieIndex(earthlyBranch);
            if (stars.get(nianjieIndex) == null) {
                stars.set(nianjieIndex, new ArrayList<>());
            }
            stars.get(nianjieIndex).add(new ZwEntity.Star(
                    ZwConstants.zeCodeToName.get("nianjie"), ZwStarTypeEnum.helper, ZwScopeEnum.yearly, null, null));
//            stars[nianjieIndex].push(new FunctionalStar({name:t("nianjie"), type:"helper", scope:"yearly" }));
        }

//        stars[kuiIndex].push(new FunctionalStar({name:trans[scope].tiankui, type:"soft", scope }));
//        stars[yueIndex].push(new FunctionalStar({name:trans[scope].tianyue, type:"soft", scope }));
//        stars[changIndex].push(new FunctionalStar({name:trans[scope].wenchang, type:"soft", scope }));
//        stars[quIndex].push(new FunctionalStar({name:trans[scope].wenqu, type:"soft", scope }));
//        stars[luIndex].push(new FunctionalStar({name:trans[scope].lucun, type:"lucun", scope }));
//        stars[yangIndex].push(new FunctionalStar({name:trans[scope].qingyang, type:"tough", scope }));
//        stars[tuoIndex].push(new FunctionalStar({name:trans[scope].tuoluo, type:"tough", scope }));
//        stars[maIndex].push(new FunctionalStar({name:trans[scope].tianma, type:"tianma", scope }));
//        stars[hongluanIndex].push(new FunctionalStar({name:trans[scope].hongluan, type:"flower", scope }));
//        stars[tianxiIndex].push(new FunctionalStar({name:trans[scope].tianxi, type:"flower", scope }));

        stars.get(kuiYueList[0]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tiankui"), ZwStarTypeEnum.soft, scope, null, null));
        stars.get(kuiYueList[1]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianyue"), ZwStarTypeEnum.soft, scope, null, null));
        stars.get(changQuIndexList[0]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("wenchang"), ZwStarTypeEnum.soft, scope, null, null));
        stars.get(changQuIndexList[1]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("wenqu"), ZwStarTypeEnum.soft, scope, null, null));
        stars.get(luYangTuoMaIndexList[0]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("lucun"), ZwStarTypeEnum.lucun, scope, null, null));
        stars.get(luYangTuoMaIndexList[1]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("qingyang"), ZwStarTypeEnum.tough, scope, null, null));
        stars.get(luYangTuoMaIndexList[2]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tuoluo"), ZwStarTypeEnum.tough, scope, null, null));
        stars.get(luYangTuoMaIndexList[3]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianma"), ZwStarTypeEnum.tianma, scope, null, null));
        stars.get(luanXiIndexeList[0]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("hongluan"), ZwStarTypeEnum.flower, scope, null, null));
        stars.get(luanXiIndexeList[1]).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianxi"), ZwStarTypeEnum.flower, scope, null, null));

        return stars;
    }

    /**
     * 获取指定农历月份的总天数
     */
    public static int getTotalDaysOfLunarMonth(int lunarYear, int lunarMonth) {
        // 1. 找到该月的最后一天（通过下个月的第1天往前推1天）
        if (lunarMonth == 12) {
            Lunar nextMonthFirstDay = new Lunar(lunarYear + 1, 1, 1);
            Lunar lastDayOfMonth = nextMonthFirstDay.next(-1); // 前一天即为当月最后一天

            // 2. 返回最后一天的日期（即总天数）
            return lastDayOfMonth.getDay();
        } else {
            Lunar nextMonthFirstDay = new Lunar(lunarYear, lunarMonth + 1, 1);
            Lunar lastDayOfMonth = nextMonthFirstDay.next(-1); // 前一天即为当月最后一天

            // 2. 返回最后一天的日期（即总天数）
            return lastDayOfMonth.getDay();
        }

    }


    /**
     * 起紫微星诀算法
     * <p>
     * - 六五四三二，酉午亥辰丑，
     * - 局数除日数，商数宫前走；
     * - 若见数无余，便要起虎口，
     * - 日数小於局，还直宫中守。
     * <p>
     * 举例：
     * - 例一：27日出生木三局，以三除27，循环0次就可以整除，27➗3=9，从寅进9格，在戍安紫微。
     * - 例二：13日出生火六局，以六除13，最少需要加5才能整除， 18➗8=3，从寅进3格为辰，添加数为5（奇数），故要逆回五宫，在亥安紫微。
     * - 例三：6日出生土五局，以五除6，最少需要加4才能整除，10➗5=2，从寅进2格为卯，添加数为4（偶数），顺行4格为未，在未安紫微。
     * param:AstrolabeParam
     *
     * @param solarDateStr     公历日期 YYYY-MM-DD
     * @param timeIndex        时辰索引【0～12】
     * @param fixLeap          是否调整农历闰月（若该月不是闰月则不会生效）
     * @param heavenlyStemName earthlyBranchName         根据传入的干支起五行局来计算紫微星和天府星位置
     * @returns 紫微和天府星所在宫位索引
     */
    public static Integer[] getStartIndex(String solarDateStr, Integer timeIndex, boolean fixLeap, String heavenlyStemName, String earthlyBranchName) {
//  const{ heavenlyStemOfSoul, earthlyBranchOfSoul  } =getSoulAndBody({solarDate, timeIndex, fixLeap});
//  const{  lunarDay } =solar2lunar(solarDate);
        String[] soulList = getSoulAndBody(solarDateStr, timeIndex, fixLeap, null, null, null);
        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDateStr));
        Integer lunarDay = lunar.getDay();
        // 如果已传入干支，则用传入干支起五行局
        // 确定用于起五行局的地盘干支
        String baseHeavenlyStem = StringUtils.isNoneBlank(heavenlyStemName) ? heavenlyStemName : soulList[2];
        String baseEarthlyBranch = StringUtils.isNoneBlank(earthlyBranchName) ? earthlyBranchName : soulList[3];

        // 获取五行局
//  const fiveElements = kot < FiveElementsClassKey > (getFiveElementsClass(baseHeavenlyStem, baseEarthlyBranch));
//  const fiveElementsValue = FiveElementsClass[fiveElements];
        ZwFiveElementsEnum fiveElementClass = getFiveElementsClass(soulList[2], soulList[3]);

        int remainder = -1; // 余数
        int quotient; // 商
        int offset = -1; // 循环次数

        // 获取当月最大天数 getTotalDaysOfLunarMonth(solarDateStr);
        int maxDays = getTotalDaysOfLunarMonth(lunar.getYear(), lunar.getMonth());

        // 如果timeIndex等于12说明是晚子时，需要加一天
        int _day = timeIndex == 12 ? lunarDay + 1 : lunarDay;

        if (_day > maxDays) {
            // 假如日期超过当月最大天数，说明跨月了，需要处理为合法日期
            _day -= maxDays;
        }

        do {
            // 农历出生日（初一为1，以此类推）加上偏移量作为除数，以这个数处以五行局的数向下取整
            // 需要一直运算到余数为0为止
            offset++;

            int divisor = _day + offset;

            quotient = (int) Math.floor(divisor / fiveElementClass.getCode());
            remainder = divisor % fiveElementClass.getCode();
        } while (remainder != 0);

        // 将商除以12取余数
        quotient %= 12;

        // 以商减一（因为需要从0开始）作为起始位置
        int ziweiIndex = quotient - 1;

        if (offset % 2 == 0) {
            // 若循环次数为偶数，则索引逆时针数到循环数
            ziweiIndex += offset;
        } else {
            // 若循环次数为偶数，则索引顺时针数到循环数
            ziweiIndex -= offset;
        }

        ziweiIndex = fixIndex(ziweiIndex, null);

        // 天府星位置与紫微星相对
        int tianfuIndex = fixIndex(12 - ziweiIndex, null);

        return new Integer[]{ziweiIndex, tianfuIndex};
    }


    /**
     * 按年干支计算禄存、擎羊，陀罗、天马的索引
     * <p>
     * 定禄存、羊、陀诀（按年干）
     * <p>
     * - 甲禄到寅宫，乙禄居卯府。
     * - 丙戊禄在巳，丁己禄在午。
     * - 庚禄定居申，辛禄酉上补。
     * - 壬禄亥中藏，癸禄居子户。
     * - 禄前羊刃当，禄后陀罗府。
     * <p>
     * 安天马（按年支），天马只会出现在四马地【寅申巳亥】
     * <p>
     * - 寅午戍流马在申，申子辰流马在寅。
     * - 巳酉丑流马在亥，亥卯未流马在巳。
     *
     * @param heavenlyStemName  天干
     * @param earthlyBranchName 地支
     * @returns 禄存、擎羊，陀罗、天马的索引
     */
    public static Integer[] getLuYangTuoMaIndex(String heavenlyStemName, String earthlyBranchName) {
        int luIndex = -1; // 禄存索引
        int maIndex = 0; // 天马索引
        //kot < HeavenlyStemKey > (heavenlyStemName, "Heavenly");
        String heavenlyStem = ZwConstants.HEAVENLY_STEMS_NAME_MAP.get(heavenlyStemName);
        //kot < EarthlyBranchKey > (earthlyBranchName, "Earthly");
        String earthlyBranch = ZwConstants.zeNameToCode.get(earthlyBranchName);

        switch (earthlyBranch) {
            case "yinEarthly":
            case "wuEarthly":
            case "xuEarthly":
                maIndex = fixEarthlyBranchIndex("shen");
                break;
            case "shenEarthly":
            case "ziEarthly":
            case "chenEarthly":
                maIndex = fixEarthlyBranchIndex("yin");
                break;
            case "siEarthly":
            case "youEarthly":
            case "chouEarthly":
                maIndex = fixEarthlyBranchIndex("hai");
                break;
            case "haiEarthly":
            case "maoEarthly":
            case "weiEarthly":
                maIndex = fixEarthlyBranchIndex("si");
                break;
        }

        switch (heavenlyStem) {
            case "jiaHeavenly": {
                luIndex = fixEarthlyBranchIndex("yin");
                break;
            }
            case "yiHeavenly": {
                luIndex = fixEarthlyBranchIndex("mao");
                break;
            }
            case "bingHeavenly":
            case "wuHeavenly": {
                luIndex = fixEarthlyBranchIndex("si");
                break;
            }
            case "dingHeavenly":
            case "jiHeavenly": {
                luIndex = fixEarthlyBranchIndex("woo");
                break;
            }
            case "gengHeavenly": {
                luIndex = fixEarthlyBranchIndex("shen");
                break;
            }
            case "xinHeavenly": {
                luIndex = fixEarthlyBranchIndex("you");
                break;
            }
            case "renHeavenly": {
                luIndex = fixEarthlyBranchIndex("hai");
                break;
            }
            case "guiHeavenly": {
                luIndex = fixEarthlyBranchIndex("zi");
                break;
            }
        }
//luIndex,
//                maIndex,
//                yangIndex:fixIndex(luIndex + 1,null),
//            tuoIndex:fixIndex(luIndex - 1,null),
        return new Integer[]{
                luIndex,
                maIndex,
                fixIndex(luIndex + 1, null),
                fixIndex(luIndex - 1, null)};
    }

    /**
     * 获取天魁天钺所在宫位索引（按年干）
     * <p>
     * - 甲戊庚之年丑未
     * - 乙己之年子申
     * - 辛年午寅
     * - 壬癸之年卯巳
     * - 丙丁之年亥酉
     *
     * @param heavenlyStemName 天干
     * @returns
     */
    public static Integer[] getKuiYueIndex(String heavenlyStemName) {
        int kuiIndex = -1;
        int yueIndex = -1;
        String heavenlyStem = ZwConstants.HEAVENLY_STEMS_NAME_MAP.getOrDefault(heavenlyStemName, heavenlyStemName);

        switch (heavenlyStem) {
            case "jiaHeavenly":
            case "wuHeavenly":
            case "gengHeavenly":
                kuiIndex = fixEarthlyBranchIndex("chou");
                yueIndex = fixEarthlyBranchIndex("wei");
                break;
            case "yiHeavenly":
            case "jiHeavenly":
                kuiIndex = fixEarthlyBranchIndex("zi");
                yueIndex = fixEarthlyBranchIndex("shen");
                break;
            case "xinHeavenly":
                kuiIndex = fixEarthlyBranchIndex("woo");
                yueIndex = fixEarthlyBranchIndex("yin");
                break;
            case "bingHeavenly":
            case "dingHeavenly":
                kuiIndex = fixEarthlyBranchIndex("hai");
                yueIndex = fixEarthlyBranchIndex("you");
                break;
            case "renHeavenly":
            case "guiHeavenly":
                kuiIndex = fixEarthlyBranchIndex("mao");
                yueIndex = fixEarthlyBranchIndex("si");
                break;
        }

        return new Integer[]{kuiIndex, yueIndex};
    }

    /**
     * 获取左辅右弼的索引（按生月）
     * <p>
     * - 辰上顺正寻左辅
     * - 戌上逆正右弼当
     * <p>
     * 解释：
     * <p>
     * - 从辰顺数农历月份数是左辅的索引
     * - 从戌逆数农历月份数是右弼的索引
     *
     * @param lunarMonth 农历月份
     * @returns 左辅、右弼索引
     */
    public static Integer[] getZuoYouIndex(Integer lunarMonth) {
        int zuoIndex = fixIndex(fixEarthlyBranchIndex("chen") + (lunarMonth - 1), null);
        int youIndex = fixIndex(fixEarthlyBranchIndex("xu") - (lunarMonth - 1), null);

        return new Integer[]{zuoIndex, youIndex};
    }

    ;

    /**
     * 获取文昌文曲的索引（按时支）
     * <p>
     * - 辰上顺时文曲位
     * - 戌上逆时觅文昌
     * <p>
     * 解释：
     * <p>
     * - 从辰顺数到时辰地支索引是文曲的索引
     * - 从戌逆数到时辰地支索引是文昌的索引
     * <p>
     * 由于时辰地支的索引即是时辰的序号，所以可以直接使用时辰的序号
     *
     * @param timeIndex 时辰索引【0～12】
     * @returns 文昌、文曲索引
     */
    public static Integer[] getChangQuIndex(Integer timeIndex) {
        int changIndex = fixIndex(fixEarthlyBranchIndex("xu") - fixIndex(timeIndex, null), null);
        int quIndex = fixIndex(fixEarthlyBranchIndex("chen") + fixIndex(timeIndex, null), null);

        return new Integer[]{changIndex, quIndex};
    }

    ;

    /**
     * 获取日系星索引，包括
     * <p>
     * 三台，八座，恩光，天贵
     * <p>
     * - 安三台八座
     * - 由左辅之宫位起初一，顺行至生日安三台。
     * - 由右弼之宫位起初一，逆行至生日安八座。
     * <p>
     * - 安恩光天贵
     * - 由文昌之宫位起初一，顺行至生日再退一步起恩光。
     * - 由文曲之宫位起初一，顺行至生日再退一步起天贵。
     *
     * @param solarDateStr 阳历日期
     * @param timeIndex    时辰索引【0～12】
     * @returns 三台，八座索引
     */
    public static Integer[] getDailyStarIndex(String solarDateStr, Integer timeIndex, boolean fixLeap) {
        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDateStr));
        int lunarDay = lunar.getDay();
//  const { lunarDay } = solar2lunar(solarDateStr);
        int monthIndex = fixLunarMonthIndex(solarDateStr, timeIndex, fixLeap);

        // 此处获取到的是索引，下标是从0开始的，所以需要加1
//      int{ zuoIndex, youIndex  } =getZuoYouIndex(monthIndex + 1);
//      int{ changIndex, quIndex } =getChangQuIndex(timeIndex);
        Integer[] zuoYouList = getZuoYouIndex(monthIndex + 1);
        Integer[] changQuList = getChangQuIndex(timeIndex);


        int dayIndex = fixLunarDayIndex(lunarDay, timeIndex);
        int santaiIndex = fixIndex((zuoYouList[0] + dayIndex) % 12, null);
        int bazuoIndex = fixIndex((zuoYouList[0] - dayIndex) % 12, null);
        int enguangIndex = fixIndex(((changQuList[0] + dayIndex) % 12) - 1, null);
        int tianguiIndex = fixIndex(((changQuList[1] + dayIndex) % 12) - 1, null);

        return new Integer[]{santaiIndex, bazuoIndex, enguangIndex, tianguiIndex};
    }

    ;

    /**
     * 获取时系星耀索引，包括台辅，封诰
     *
     * @param timeIndex 时辰序号【0～12】
     * @returns 台辅，封诰索引
     */
    public static Integer[] getTimelyStarIndex(Integer timeIndex) {
        int taifuIndex = fixIndex(fixEarthlyBranchIndex("woo") + fixIndex(timeIndex, null), null);
        int fenggaoIndex = fixIndex(fixEarthlyBranchIndex("yin") + fixIndex(timeIndex, null), null);

        return new Integer[]{taifuIndex, fenggaoIndex};
    }

    /**
     * 获取地空地劫的索引（按时支）
     * <p>
     * - 亥上子时顺安劫
     * - 逆回便是地空亡
     * <p>
     * 解释：
     * <p>
     * - 从亥顺数到时辰地支索引是地劫的索引
     * - 从亥逆数到时辰地支索引是地空的索引
     * <p>
     * 由于时辰地支的索引即是时辰的序号，所以可以直接使用时辰的序号
     *
     * @param timeIndex 时辰索引【0～12】
     * @returns 地空、地劫索引
     */
    public static Integer[] getKongJieIndex(Integer timeIndex) {
        int fixedTimeIndex = fixIndex(timeIndex, null);
        int haiIndex = fixEarthlyBranchIndex("hai");
        int kongIndex = fixIndex(haiIndex - fixedTimeIndex, null);
        int jieIndex = fixIndex(haiIndex + fixedTimeIndex, null);

        return new Integer[]{kongIndex, jieIndex};
    }

    /**
     * 获取火星铃星索引（按年支以及时支）
     * <p>
     * - 申子辰人寅戌扬
     * - 寅午戌人丑卯方
     * - 巳酉丑人卯戌位
     * - 亥卯未人酉戌房
     * <p>
     * 起火铃二耀先据出生年支，依口诀定火铃起子时位。
     * <p>
     * 例如壬辰年卯时生人，据[申子辰人寅戌扬]口诀，故火星在寅宫起子时，铃星在戌宫起子时，顺数至卯时，即火星在巳，铃星在丑。
     *
     * @param earthlyBranchName 地支
     * @param timeIndex         时辰序号
     * @returns 火星、铃星索引
     */
    public static Integer[] getHuoLingIndex(String earthlyBranchName, Integer timeIndex) {
        int huoIndex = -1;
        int lingIndex = -1;
        int fixedTimeIndex = fixIndex(timeIndex, null);
        String earthlyBranch = ZwConstants.zeNameToCode.get(earthlyBranchName);

        switch (earthlyBranch) {
            case "yinEarthly":
            case "wuEarthly":
            case "xuEarthly": {
                huoIndex = fixEarthlyBranchIndex("chou") + fixedTimeIndex;
                lingIndex = fixEarthlyBranchIndex("mao") + fixedTimeIndex;
                break;
            }
            case "shenEarthly":
            case "ziEarthly":
            case "chenEarthly": {
                huoIndex = fixEarthlyBranchIndex("yin") + fixedTimeIndex;
                lingIndex = fixEarthlyBranchIndex("xu") + fixedTimeIndex;
                break;
            }
            case "siEarthly":
            case "youEarthly":
            case "chouEarthly": {
                huoIndex = fixEarthlyBranchIndex("mao") + fixedTimeIndex;
                lingIndex = fixEarthlyBranchIndex("xu") + fixedTimeIndex;
                break;
            }
            case "haiEarthly":
            case "weiEarthly":
            case "maoEarthly": {
                huoIndex = fixEarthlyBranchIndex("you") + fixedTimeIndex;
                lingIndex = fixEarthlyBranchIndex("xu") + fixedTimeIndex;
                break;
            }
        }

        //huoIndex: fixIndex(huoIndex),
        //                lingIndex: fixIndex(lingIndex),
        return new Integer[]{
                fixIndex(huoIndex, null),
                fixIndex(lingIndex, null),
        };
    }

    /**
     * 获取红鸾天喜所在宫位索引
     * <p>
     * - 卯上起子逆数之
     * - 数到当生太岁支
     * - 坐守此宫红鸾位
     * - 对宫天喜不差移
     *
     * @param earthlyBranchName 年支
     * @returns 红鸾、天喜索引
     */
    public static Integer[] getLuanXiIndex(String earthlyBranchName) {
        String earthlyBranch = ZwConstants.zeNameToCode.get(earthlyBranchName);
        int hongluanIndex = fixIndex(fixEarthlyBranchIndex("mao") - ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch), null);
        int tianxiIndex = fixIndex(hongluanIndex + 6, null);

        return new Integer[]{hongluanIndex, tianxiIndex};
    }

    /**
     * 安华盖
     * - 子辰申年在辰，丑巳酉年在丑
     * - 寅午戍年在戍，卯未亥年在未。
     * <p>
     * 安咸池
     * - 子辰申年在酉，丑巳酉年在午
     * - 寅午戍年在卯，卯未亥年在子。
     *
     * @param earthlyBranchName 地支
     * @returns 华盖、咸池索引
     */
    public static Integer[] getHuagaiXianchiIndex(String earthlyBranchName) {
        int hgIdx = -1;
        int xcIdx = -1;
        String earthlyBranch = ZwConstants.zeNameToCode.get(earthlyBranchName);

        switch (earthlyBranch) {
            case "yinEarthly":
            case "wuEarthly":
            case "xuEarthly": {
                hgIdx = fixEarthlyBranchIndex("xu");
                xcIdx = fixEarthlyBranchIndex("mao");
                break;
            }
            case "shenEarthly":
            case "ziEarthly":
            case "chenEarthly": {
                hgIdx = fixEarthlyBranchIndex("chen");
                xcIdx = fixEarthlyBranchIndex("you");
                break;
            }
            case "siEarthly":
            case "youEarthly":
            case "chouEarthly": {
                hgIdx = fixEarthlyBranchIndex("chou");
                xcIdx = fixEarthlyBranchIndex("woo");
                break;
            }
            case "haiEarthly":
            case "weiEarthly":
            case "maoEarthly": {
                hgIdx = fixEarthlyBranchIndex("wei");
                xcIdx = fixEarthlyBranchIndex("zi");
                break;
            }
        }

        //  huagaiIndex: fixIndex(hgIdx),
        //                xianchiIndex: fixIndex(xcIdx),
        return new Integer[]{
                fixIndex(hgIdx, null),
                fixIndex(xcIdx, null),
        };
    }

    /**
     * 安孤辰寡宿
     * - 寅卯辰年安巳丑
     * - 巳午未年安申辰
     * - 申酉戍年安亥未
     * - 亥子丑年安寅戍。
     *
     * @param earthlyBranchName 地支
     * @returns 孤辰、寡宿索引
     */
    public static Integer[] getGuGuaIndex(String earthlyBranchName) {
        int guIdx = -1;
        int guaIdx = -1;
        String earthlyBranch = ZwConstants.zeNameToCode.get(earthlyBranchName);

        switch (earthlyBranch) {
            case "yinEarthly":
            case "maoEarthly":
            case "chenEarthly": {
                guIdx = fixEarthlyBranchIndex("si");
                guaIdx = fixEarthlyBranchIndex("chou");
                break;
            }
            case "siEarthly":
            case "wuEarthly":
            case "weiEarthly": {
                guIdx = fixEarthlyBranchIndex("shen");
                guaIdx = fixEarthlyBranchIndex("chen");
                break;
            }
            case "shenEarthly":
            case "youEarthly":
            case "xuEarthly": {
                guIdx = fixEarthlyBranchIndex("hai");
                guaIdx = fixEarthlyBranchIndex("wei");
                break;
            }
            case "haiEarthly":
            case "ziEarthly":
            case "chouEarthly": {
                guIdx = fixEarthlyBranchIndex("yin");
                guaIdx = fixEarthlyBranchIndex("xu");
                break;
            }
        }
// guchenIndex: fixIndex(guIdx),
//                guasuIndex: fixIndex(guaIdx),
        return new Integer[]{
                fixIndex(guIdx, null),
                fixIndex(guaIdx, null),
        };
    }

    /**
     * 安劫杀诀（年支）
     * 申子辰人蛇开口、亥卯未人猴速走
     * 寅午戌人猪面黑、巳酉丑人虎咆哮
     *
     * @param earthlyBranchKey 生年地支
     * @version v2.5.0
     * @returns {number} 劫杀索引
     */
    public static Integer getJieshaAdjIndex(String earthlyBranchKey) {
        switch (earthlyBranchKey) {
            case "shenEarthly":
            case "ziEarthly":
            case "chenEarthly":
                return 3;
            case "haiEarthly":
            case "maoEarthly":
            case "weiEarthly":
                return 6;
            case "yinEarthly":
            case "wuEarthly":
            case "xuEarthly":
                return 9;
            case "siEarthly":
            case "youEarthly":
            case "chouEarthly":
                return 0;
        }
        return 0;
    }

    /**
     * 安大耗诀（年支）
     * 但用年支去对冲、阴阳移位过一宫
     * 阳顺阴逆移其位、大耗原来不可逢
     * <p>
     * 大耗安法，是在年支之对宫，前一位或后一位安星。阳支顺行前一位，阴支逆行后一位。
     *
     * @param earthlyBranchKey 生年地支
     * @returns {number} 大耗索引
     */
    public static Integer getDahaoIndex(String earthlyBranchKey) {
        String[] strs = new String[]{"weiEarthly",
                "wuEarthly",
                "youEarthly",
                "shenEarthly",
                "haiEarthly",
                "xuEarthly",
                "chouEarthly",
                "ziEarthly",
                "maoEarthly",
                "yinEarthly",
                "siEarthly",
                "chenEarthly"};

        String matched = strs[ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranchKey)];

        // 因为宫位是以寅宫开始排的，所以需要 -2 来对齐
        return fixIndex(ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(matched) - 2, null);
    }


    /**
     * 获取年系星的索引，包括
     * 咸池，华盖，孤辰，寡宿, 天厨，破碎，天才，天寿，蜚蠊, 龙池，凤阁，天哭，天虚，
     * 天官，天福
     * <p>
     * - 安天才天寿
     * - 天才由命宫起子，顺行至本生年支安之。天寿由身宫起子，顺行至本生年支安之。
     * <p>
     * - 安破碎
     * - 子午卯酉年安巳宫，寅申巳亥年安酉宫，辰戍丑未年安丑宫。
     * <p>
     * - 安天厨
     * - 甲丁食蛇口，乙戊辛马方。丙从鼠口得，己食于猴房。庚食虎头上，壬鸡癸猪堂。
     * <p>
     * - 安蜚蠊
     * - 子丑寅年在申酉戍，卯辰巳年在巳午未，午未申年在寅卯辰，酉戍亥年在亥子丑。
     * <p>
     * - 安龙池凤阁
     * - 龙池从辰宫起子，顺至本生年支安之。凤阁从戍宫起子，逆行至本生年支安之。
     * <p>
     * - 安天哭天虚
     * - 天哭天虚起午宫，午宫起子两分踪，哭逆行兮虚顺转，数到生年便停留。
     * <p>
     * - 安天官天福
     * - 甲喜羊鸡乙龙猴，丙年蛇鼠一窝谋。丁虎擒猪戊玉兔，
     * - 己鸡居然与虎俦。庚猪马辛鸡蛇走，壬犬马癸马蛇游。
     * <p>
     * - 安截路空亡（截空）
     * - 甲己之年申酉，乙庚之年午未，
     * - 丙辛之年辰巳，丁壬之年寅卯，
     * - 戊癸之年子丑。
     * <p>
     * - 安天空
     * - 生年支顺数的前一位就是。
     * param:AstrolabeParam
     *
     * @param solarDateStr 阳历日期
     * @param timeIndex    时辰序号
     * @param gender       性别
     * @param fixLeap      是否修复闰月，假如当月不是闰月则不生效
     */
    public static Integer[] getYearlyStarIndex(String solarDateStr, Integer timeIndex, boolean fixLeap, String gender) {
//  const{ solarDate, timeIndex, gender, fixLeap } =param;
//  const{ horoscopeDivide, algorithm  } =getConfig();
//  const{ yearly  } =getHeavenlyStemAndEarthlyBranchBySolarDate(solarDate, timeIndex, {
//            // 流耀应该用立春为界，但为了满足不同流派的需求允许配置
//            year:horoscopeDivide,
//  });
//  const{  soulIndex, bodyIndex  } =getSoulAndBody({solarDate, timeIndex, fixLeap});
//  const heavenlyStem = kot < HeavenlyStemKey > (yearly[0], "Heavenly");
//  const earthlyBranch = kot < EarthlyBranchKey > (yearly[1], "Earthly");
//  const{  huagaiIndex, xianchiIndex  } =getHuagaiXianchiIndex(yearly[1]);
//  const{  guchenIndex, guasuIndex } =getGuGuaIndex(yearly[1]);
        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDateStr));
        String yearly = lunar.getYearGan() + lunar.getYearZhi();
        String[] soulAndBodyList = getSoulAndBody(solarDateStr, timeIndex, fixLeap, null, null, null);
        int soulIndex = Integer.parseInt(soulAndBodyList[0]);
        int bodyIndex = Integer.parseInt(soulAndBodyList[1]);
        String heavenlyStem = ZwConstants.HEAVENLY_STEMS_NAME_MAP.get(java.lang.String.valueOf(yearly.charAt(0)));
        String earthlyBranch = ZwConstants.zeNameToCode.get(java.lang.String.valueOf(yearly.charAt(1)));
        Integer[] huagaiXianchiList = getHuagaiXianchiIndex(java.lang.String.valueOf(yearly.charAt(1)));
        Integer[] guGuaList = getGuGuaIndex(java.lang.String.valueOf(yearly.charAt(1)));
        int huagaiIndex = huagaiXianchiList[0];
        int xianchiIndex = huagaiXianchiList[1];
        int guchenIndex = guGuaList[0];
        int guasuIndex = guGuaList[1];


        String[] tianchuTmp = new String[]{"si", "woo", "zi", "si", "woo", "shen", "yin", "woo", "you", "hai"};

        int tiancaiIndex = fixIndex(soulIndex + ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch), null);
        int tianshouIndex = fixIndex(bodyIndex + ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch), null);
        int tianchuIndex = fixIndex(
                fixEarthlyBranchIndex(tianchuTmp[ZwConstants.HEAVENLY_STEMS_LIST.indexOf(heavenlyStem)]), null
        );
        int posuiIndex = fixIndex(
                fixEarthlyBranchIndex(new String[]{"si", "chou", "you"}[ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch) % 3]), null
        );
        int feilianIndex = fixIndex(
                fixEarthlyBranchIndex(
                        new String[]{"shen", "you", "xu", "si", "woo", "wei", "yin", "mao", "chen", "hai", "zi", "chou"}[
                                ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch)]), null
        );
        int longchiIndex = fixIndex(fixEarthlyBranchIndex("chen") + ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch), null);
        int fenggeIndex = fixIndex(fixEarthlyBranchIndex("xu") - ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch), null);
        int tiankuIndex = fixIndex(fixEarthlyBranchIndex("woo") - ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch), null);
        int tianxuIndex = fixIndex(fixEarthlyBranchIndex("woo") + ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch), null);
        int tianguanIndex = fixIndex(
                fixEarthlyBranchIndex(
                        new String[]{"wei", "chen", "si", "yin", "mao", "you", "hai", "you", "xu", "woo"}[
                                ZwConstants.HEAVENLY_STEMS_LIST.indexOf(heavenlyStem)]), null
        );
        int tianfuIndex = fixIndex(
                fixEarthlyBranchIndex(
                        new String[]{"you", "shen", "zi", "hai", "mao", "yin", "woo", "si", "woo", "si"}[ZwConstants.HEAVENLY_STEMS_LIST.indexOf(heavenlyStem)]), null
        );
        int tiandeIndex = fixIndex(fixEarthlyBranchIndex("you") + ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch), null);
        int yuedeIndex = fixIndex(fixEarthlyBranchIndex("si") + ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch),
                null);
        int tiankongIndex = fixIndex(fixEarthlyBranchIndex(java.lang.String.valueOf(yearly.charAt(1)) + 1), null);
        int jieluIndex = fixIndex(
                fixEarthlyBranchIndex(
                        new String[]{"shen", "woo", "chen", "yin", "zi"}[ZwConstants.HEAVENLY_STEMS_LIST.indexOf(heavenlyStem) % 5]), null
        );
        int kongwangIndex = fixIndex(
                fixEarthlyBranchIndex(
                        new String[]{"you", "wei", "si", "mao", "chou"}[ZwConstants.HEAVENLY_STEMS_LIST.indexOf(heavenlyStem) % 5]
                ), null
        );
        int xunkongIndex = fixIndex(
                fixEarthlyBranchIndex(java.lang.String.valueOf(yearly.charAt(1))) + ZwConstants.HEAVENLY_STEMS_LIST.indexOf("guiHeavenly")
                        - ZwConstants.HEAVENLY_STEMS_LIST.indexOf(heavenlyStem) + 1, null
        );

        // 判断命主出生年年支阴阳属性，如果结果为 0 则为阳，否则为阴
        int yinyang = ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch) % 2;

        if (yinyang != xunkongIndex % 2) {
            // 若命主出生年支阴阳属性与初始旬空宫位的阴阳属性不同，则+1
            xunkongIndex = fixIndex(xunkongIndex + 1, null);
        }

        // 中州派没有截路空亡，只有一颗截空星
        // 生年阳干在阳宫，阴干在阴宫
        int jiekongIndex = yinyang == 0 ? jieluIndex : kongwangIndex;

        int jieshaAdjIndex = getJieshaAdjIndex(earthlyBranch);
        int nianjieIndex = getNianjieIndex(java.lang.String.valueOf(yearly.charAt(1)));
        int dahaoAdjIndex = getDahaoIndex(earthlyBranch);

//        int genderYinyang = ["male", "female"]; genderYinyang.indexOf(kot(gender !))
        boolean sameYinyang = yinyang == 0 ? ("男".equals(gender)) : ("女".equals(gender));

        int tianshangIndex = fixIndex(ZwConstants.PALACES_LIST.indexOf("friendsPalace") + soulIndex, null);
        int tianshiIndex = fixIndex(ZwConstants.PALACES_LIST.indexOf("healthPalace") + soulIndex, null);

        if (algorithm == "zhongzhou" && !sameYinyang) {
            // 中州派的天使天伤与通行版本不一样
            // 天伤奴仆、天使疾厄、夹迁移宫最易寻得
            // 凡阳男阴女，皆依此诀，但若为阴男阳女，则改为天伤居疾厄、天使居奴仆。
            int tmp = tianshiIndex;
            tianshiIndex = tianshangIndex;
            tianshangIndex = tmp;
            //    [tianshiIndex, tianshangIndex] = [tianshangIndex, tianshiIndex];
        }

        return new Integer[]{
                xianchiIndex,
                huagaiIndex,
                guchenIndex,
                guasuIndex,
                tiancaiIndex,
                tianshouIndex,
                tianchuIndex,
                posuiIndex,
                feilianIndex,
                longchiIndex,
                fenggeIndex,
                tiankuIndex,
                tianxuIndex,
                tianguanIndex,
                tianfuIndex,
                tiandeIndex,
                yuedeIndex,
                tiankongIndex,
                jieluIndex,
                kongwangIndex,
                xunkongIndex,
                tianshangIndex,
                tianshiIndex,
                jiekongIndex,
                jieshaAdjIndex,
                nianjieIndex,
                dahaoAdjIndex,
        };
    }


    /**
     * 获取年解的索引
     * <p>
     * - 年解（按年支）
     * - 解神从戌上起子，逆数至当生年太岁上是也
     *
     * @param earthlyBranchName 地支（年）
     * @returns 年解索引
     */
    public static Integer getNianjieIndex(String earthlyBranchName) {
        String branchCode = ZwConstants.zeNameToCode.get(earthlyBranchName);
        String[] strs = new String[]{"xu", "you", "shen", "wei", "woo", "si", "chen", "mao", "yin", "chou", "zi", "hai"};
        return fixIndex(
                fixEarthlyBranchIndex(
                        strs[ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(branchCode)]
                ), null
        );
    }

    /**
     * 获取以月份索引为基准的星耀索引，包括解神，天姚，天刑，阴煞，天月，天巫
     * 解神分为年解和月解，月解作用更加直接快速，年解稍迟钝，且作用力没有月解那么大
     * <p>
     * - 月解（按生月）
     * - 正二在申三四在戍，五六在子七八在寅，九十月坐於辰宫，十一十二在午宫。
     * <p>
     * - 安天刑天姚（三合必见）
     * - 天刑从酉起正月，顺至生月便安之。天姚丑宫起正月，顺到生月即停留。
     * <p>
     * - 安阴煞
     * - 正七月在寅，二八月在子，三九月在戍，四十月在申，五十一在午，六十二在辰。
     * <p>
     * - 安天月
     * - 一犬二蛇三在龙，四虎五羊六兔宫。七猪八羊九在虎，十马冬犬腊寅中。
     * <p>
     * - 安天巫
     * - 正五九月在巳，二六十月在申，三七十一在寅，四八十二在亥。
     *
     * @param solarDate 阳历日期
     * @param timeIndex 时辰序号
     * @param fixLeap   是否修复闰月，假如当月不是闰月则不生效
     * @returns
     */
    public static Integer[] getMonthlyStarIndex(String solarDate, Integer timeIndex, boolean fixLeap) {
        int monthIndex = fixLunarMonthIndex(solarDate, timeIndex, fixLeap);

        int jieshenIndex = fixIndex(
                fixEarthlyBranchIndex(new String[]{"shen", "xu", "zi", "yin", "chen", "woo"}[(int) Math.floor(monthIndex / 2)]), null
        );
        int tianyaoIndex = fixIndex(fixEarthlyBranchIndex("chou") + monthIndex, null);
        int tianxingIndex = fixIndex(fixEarthlyBranchIndex("you") + monthIndex, null);
        int yinshaIndex = fixIndex(
                fixEarthlyBranchIndex(new String[]{"yin", "zi", "xu", "shen", "woo", "chen"}[monthIndex % 6]), null
        );
        int tianyueIndex = fixIndex(
                fixEarthlyBranchIndex(
                        new String[]{"xu", "si", "chen", "yin", "wei", "mao", "hai", "wei", "yin", "woo", "xu", "yin"}[
                                monthIndex
                                ]
                ), null
        );
        int tianwuIndex = fixIndex(
                fixEarthlyBranchIndex(new String[]{"si", "shen", "yin", "hai"}[monthIndex % 4]), null
        );
//        yuejieIndex:jieshenIndex, tianyaoIndex, tianxingIndex,  yinshaIndex, tianyueIndex,  tianwuIndex,
        return new Integer[]{
                jieshenIndex,
                tianyaoIndex,
                tianxingIndex,
                yinshaIndex,
                tianyueIndex,
                tianwuIndex,
        };
    }


    /**
     * 通过 大限/流年 天干获取流昌流曲
     * <p>
     * - 流昌起巳位	甲乙顺流去
     * - 不用四墓宫	日月同年岁
     * - 流曲起酉位	甲乙逆行踪
     * - 亦不用四墓	年日月相同
     *
     * @param heavenlyStemName 天干
     * @returns 文昌、文曲索引
     */
    public static Integer[] getChangQuIndexByHeavenlyStem(String heavenlyStemName) {
        int changIndex = -1;
        int quIndex = -1;
        String heavenlyStem = ZwConstants.zeNameToCode.get(heavenlyStemName);

        switch (heavenlyStem) {
            case "jiaHeavenly":
                changIndex = fixIndex(fixEarthlyBranchIndex("si"), null);
                quIndex = fixIndex(fixEarthlyBranchIndex("you"), null);
                break;
            case "yiHeavenly":
                changIndex = fixIndex(fixEarthlyBranchIndex("woo"), null);
                quIndex = fixIndex(fixEarthlyBranchIndex("shen"), null);
                break;
            case "bingHeavenly":
            case "wuHeavenly":
                changIndex = fixIndex(fixEarthlyBranchIndex("shen"), null);
                quIndex = fixIndex(fixEarthlyBranchIndex("woo"), null);
                break;
            case "dingHeavenly":
            case "jiHeavenly":
                changIndex = fixIndex(fixEarthlyBranchIndex("you"), null);
                quIndex = fixIndex(fixEarthlyBranchIndex("si"), null);
                break;
            case "gengHeavenly":
                changIndex = fixIndex(fixEarthlyBranchIndex("hai"), null);
                quIndex = fixIndex(fixEarthlyBranchIndex("mao"), null);
                break;
            case "xinHeavenly":
                changIndex = fixIndex(fixEarthlyBranchIndex("zi"), null);
                quIndex = fixIndex(fixEarthlyBranchIndex("yin"), null);
                break;
            case "renHeavenly":
                changIndex = fixIndex(fixEarthlyBranchIndex("yin"), null);
                quIndex = fixIndex(fixEarthlyBranchIndex("zi"), null);
                break;
            case "guiHeavenly":
                changIndex = fixIndex(fixEarthlyBranchIndex("mao"), null);
                quIndex = fixIndex(fixEarthlyBranchIndex("hai"), null);
                break;
        }

        return new Integer[]{changIndex, quIndex};
    }

    /**
     * 安14辅星，寅宫下标为0，若下标对应的数组为空数组则表示没有星耀
     *
     * @param solarDateStr 阳历日期字符串
     * @param timeIndex    时辰索引【0～12】
     * @param fixLeap      是否修复闰月，假如当月不是闰月则不生效
     * @returns 14辅星
     */
    public static List<List<ZwEntity.Star>> getMinorStar(String solarDateStr, Integer timeIndex, boolean fixLeap) {
        List<List<ZwEntity.Star>> stars = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            stars.add(new ArrayList<>());
        }

        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDateStr));
        String yearly = lunar.getYearGan() + lunar.getYearZhi();
        Integer monthIndex = fixLunarMonthIndex(solarDateStr, timeIndex, fixLeap);


        // 此处获取到的是索引，下标是从0开始的，所以需要加1
//          const{ zuoIndex, youIndex } =getZuoYouIndex(monthIndex + 1);
//          const{  changIndex, quIndex } =getChangQuIndex(timeIndex);
//          const{ kuiIndex, yueIndex } =getKuiYueIndex(yearly[0]);
//          const{  huoIndex, lingIndex } =getHuoLingIndex(yearly[1], timeIndex);
//          const{  kongIndex, jieIndex } =getKongJieIndex(timeIndex);
//          const{  luIndex, yangIndex, tuoIndex, maIndex } =getLuYangTuoMaIndex(yearly[0], yearly[1]);
        Integer[] zuoYouList = getZuoYouIndex(monthIndex + 1);
        Integer[] changQuList = getChangQuIndex(timeIndex);
        Integer[] kuiYueList = getKuiYueIndex(java.lang.String.valueOf(yearly.charAt(0)));
        Integer[] hoLingList = getHuoLingIndex(java.lang.String.valueOf(yearly.charAt(1)), timeIndex);
        Integer[] kongJieList = getKongJieIndex(timeIndex);
        Integer[] luYangTuoList = getLuYangTuoMaIndex(java.lang.String.valueOf(yearly.charAt(0)), java.lang.String.valueOf(yearly.charAt(1)));
        int zuoIndex = zuoYouList[0];
        int youIndex = zuoYouList[1];
        int changIndex = changQuList[0];
        int quIndex = changQuList[1];
        int kuiIndex = kuiYueList[0];
        int yueIndex = kuiYueList[1];
        int huoIndex = hoLingList[0];
        int lingIndex = hoLingList[1];
        int kongIndex = kongJieList[0];
        int jieIndex = kongJieList[1];
        int luIndex = luYangTuoList[0];
        int yangIndex = luYangTuoList[1];
        int tuoIndex = luYangTuoList[2];
        int maIndex = luYangTuoList[3];

        stars.get(zuoIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("zuofuMin"), ZwStarTypeEnum.soft, ZwScopeEnum.origin,
                getBrightness("左辅", zuoIndex), getMutagen("左辅", java.lang.String.valueOf(yearly.charAt(0))).getName()));

        stars.get(youIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("youbiMin"), ZwStarTypeEnum.soft, ZwScopeEnum.origin,
                getBrightness("右弼", youIndex), getMutagen("右弼", java.lang.String.valueOf(yearly.charAt(0))).getName()));

        stars.get(changIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("wenchangMin"), ZwStarTypeEnum.soft, ZwScopeEnum.origin,
                getBrightness("文昌", changIndex), getMutagen("文昌", java.lang.String.valueOf(yearly.charAt(0))).getName()));

        stars.get(quIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("wenquMin"), ZwStarTypeEnum.soft, ZwScopeEnum.origin,
                getBrightness("文曲", quIndex), getMutagen("文曲", java.lang.String.valueOf(yearly.charAt(0))).getName()));

        stars.get(kuiIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tiankuiMin"), ZwStarTypeEnum.soft, ZwScopeEnum.origin,
                getBrightness("天魁", kuiIndex), null));

        stars.get(yueIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianyueMin"), ZwStarTypeEnum.soft, ZwScopeEnum.origin,
                getBrightness("天钺", yueIndex), null));

        stars.get(luIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("lucunMin"), ZwStarTypeEnum.lucun, ZwScopeEnum.origin,
                getBrightness("禄存", luIndex), null));

        stars.get(maIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tianmaMin"), ZwStarTypeEnum.tianma, ZwScopeEnum.origin,
                getBrightness("天马", maIndex), null));

        stars.get(kongIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("dikongMin"), ZwStarTypeEnum.tough, ZwScopeEnum.origin,
                getBrightness("地空", kongIndex), null));

        stars.get(jieIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("dijieMin"), ZwStarTypeEnum.tough, ZwScopeEnum.origin,
                getBrightness("地劫", jieIndex), null));

        stars.get(huoIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("huoxingMin"), ZwStarTypeEnum.tough, ZwScopeEnum.origin,
                getBrightness("火星", huoIndex), null));

        stars.get(lingIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("lingxingMin"), ZwStarTypeEnum.tough, ZwScopeEnum.origin,
                getBrightness("铃星", lingIndex), null));

        stars.get(yangIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("qingyangMin"), ZwStarTypeEnum.tough, ZwScopeEnum.origin,
                getBrightness("擎羊", yangIndex), null));

        stars.get(tuoIndex).add(new ZwEntity.Star(
                ZwConstants.zeCodeToName.get("tuoluoMin"), ZwStarTypeEnum.tough, ZwScopeEnum.origin,
                getBrightness("陀罗", tuoIndex), null));
        return stars;
    }

    /**
     * 安主星，寅宫下标为0，若下标对应的数组为空数组则表示没有星耀
     * <p>
     * 安紫微诸星诀
     * - 紫微逆去天机星，隔一太阳武曲辰，
     * - 连接天同空二宫，廉贞居处方是真。
     * <p>
     * 安天府诸星诀
     * - 天府顺行有太阴，贪狼而后巨门临，
     * - 随来天相天梁继，七杀空三是破军。
     *
     * @param {AstrolabeParam} param 通用排盘参数
     * @returns {Array<Star[]>} 从寅宫开始每一个宫的星耀
     */
    public static List<List<ZwEntity.Star>> getMajorStar(String solarDate, Integer timeIndex, boolean fixLeap, String gender,
                                                         String heavenlyStem, String earthlyBranch) {
//  const{  solarDate, timeIndex  } =param;
//  const{  ziweiIndex, tianfuIndex  } =getStartIndex(param);
//  const{ yearly } =getHeavenlyStemAndEarthlyBranchBySolarDate(solarDate, timeIndex, { year:getConfig().yearDivide,  });
//  const stars = initStars();
        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDate));
        String yearlyStr = lunar.getYearGan() + lunar.getYearZhi();
        String[] yearly = yearlyStr.split("");
        Integer[] startIndexList = getStartIndex(solarDate, timeIndex, fixLeap, heavenlyStem, earthlyBranch);

        int ziweiIndex = startIndexList[0];
        int tianfuIndex = startIndexList[1];

        List<List<ZwEntity.Star>> stars = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            stars.add(new ArrayList<>());
        }

        String[] ziweiGroup = new String[]{
                "ziweiMaj",
                "tianjiMaj",
                "",
                "taiyangMaj",
                "wuquMaj",
                "tiantongMaj",
                "",
                "",
                "lianzhenMaj",
        };
        String[] tianfuGroup = new String[]{
                "tianfuMaj",
                "taiyinMaj",
                "tanlangMaj",
                "jumenMaj",
                "tianxiangMaj",
                "tianliangMaj",
                "qishaMaj",
                "",
                "",
                "",
                "pojunMaj",
        };

        for (int i = 0; i < ziweiGroup.length; i++) {
            // 安紫微星系，起始宫逆时针安
            if (ziweiGroup[i] != "") {
                stars.get(fixIndex(ziweiIndex - i, null)).add(
                        new ZwEntity.Star(ZwConstants.zeCodeToName.get(ziweiGroup[i]),
                                ZwStarTypeEnum.major,
                                ZwScopeEnum.origin,
                                Optional.ofNullable(getBrightness(ziweiGroup[i], fixIndex(ziweiIndex - i, null)))
                                        .map(ZwConstants.zeCodeToName::get).orElse(""),
                                getMutagen(ziweiGroup[i], yearly[0]).getName()
                        ));
            }
        }

        for (int i = 0; i < tianfuGroup.length; i++) {
            // 安紫微星系，起始宫逆时针安
            if (tianfuGroup[i] != "") {
                stars.get(fixIndex(tianfuIndex - i, null)).add(
                        new ZwEntity.Star(ZwConstants.zeCodeToName.get(tianfuGroup[i]),
                                ZwStarTypeEnum.major,
                                ZwScopeEnum.origin,
                                Optional.ofNullable(getBrightness(tianfuGroup[i], fixIndex(tianfuIndex - i, null)))
                                        .map(ZwConstants.zeCodeToName::get).orElse(""),
                                getMutagen(tianfuGroup[i], yearly[0]).getName()
                        ));
            }
        }
        return stars;
    }

    /**
     * 获取命宫以及身宫数据
     * <p>
     * 1. 定寅首
     * - 甲己年生起丙寅，乙庚年生起戊寅，
     * - 丙辛年生起庚寅，丁壬年生起壬寅，
     * - 戊癸年生起甲寅。
     * <p>
     * 2. 安命身宫诀
     * - 寅起正月，顺数至生月，逆数生时为命宫。
     * - 寅起正月，顺数至生月，顺数生时为身宫。
     *
     * @param {AstrolabeParam} param 通用排盘参数
     * @returns {SoulAndBody} 命宫和身宫数据
     */
    public static String[] getSoulAndBody(String solarDate, Integer timeIndex, boolean fixLeap, String gender,
                                          String heavenlyStem, String earthlyBranch) {
//  const { solarDate, timeIndex, fixLeap, from } = param;
        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDate));
        String yearly = lunar.getYearGan() + lunar.getYearZhi();


        //获取年的天干
        String stemCode = ZwConstants.zeNameToCode.getOrDefault(java.lang.String.valueOf(yearly.charAt(0)), "Heavenly");
        ZwHeavenlyStems.StemProperties heavenlyStemOfYear;
        int heavenlyStemOfYearIndex = -1;
        for (ZwHeavenlyStems tmp : heavenlyStems) {
            heavenlyStemOfYearIndex++;
            if (tmp.getStemCode().equals(stemCode)) {
                heavenlyStemOfYear = tmp.getStemProperties();
                break;
            }
        }

        String hourly = lunar.getTimeInGanZhi();
        //获取时的地支
        String branchCode = ZwConstants.zeNameToCode.getOrDefault(java.lang.String.valueOf(hourly.charAt(1)), "Earthly");
        ZwEarthlyBranches.BranchProperties earthlyBranchOfTime;
        int earthlyBranchOfTimeIndex = -1;
        for (ZwEarthlyBranches tmp : earthlyBranches) {
            earthlyBranchOfTimeIndex++;
            if (tmp.getBranchCode().equals(branchCode)) {
                earthlyBranchOfTime = tmp.getBranchProperties();
                break;
            }
        }


        // 紫微斗数以`寅`宫为第一个宫位 "yinEarthly"
        int firstIndex = 2;

        int monthIndex = fixLunarMonthIndex(solarDate, timeIndex, fixLeap);

        // 命宫索引，以寅宫为0，顺时针数到生月地支索引，再逆时针数到生时地支索引
        // 此处数到生月地支索引其实就是农历月份，所以不再计算生月地支索引
        int soulIndex = fixIndex(monthIndex - earthlyBranchOfTimeIndex, null);

        // 身宫索引，以寅宫为0，顺时针数到生月地支索引，再顺时针数到生时地支索引
        // 与命宫索引一样，不再赘述
        int bodyIndex = fixIndex(monthIndex + earthlyBranchOfTimeIndex, null);

        if (StringUtils.isNotBlank(heavenlyStem) && StringUtils.isNotBlank(earthlyBranch)) {
            // 以传入地支为命宫
            soulIndex = fixEarthlyBranchIndex(earthlyBranch);

            Integer[] bodyOffset = new Integer[]{0, 2, 4, 6, 8, 10, 0, 2, 4, 6, 8, 10, 0};

            bodyIndex = fixIndex(bodyOffset[timeIndex] + soulIndex, null);
        }

        // 用五虎遁取得寅宫的天干
        String startHevenlyStem = ZwConstants.TIGER_RULE.get(stemCode);

        // 获取命宫天干索引，起始天干索引加上命宫的索引即是
        // 天干循环数为10
        int heavenlyStemOfSoulIndex = fixIndex(ZwConstants.HEAVENLY_STEMS_LIST.indexOf(startHevenlyStem) + soulIndex, 10);

        // 命宫的天干
        String heavenlyStemOfSoul = ZwConstants.HEAVENLY_STEMS[heavenlyStemOfSoulIndex];

        // 命宫地支，命宫索引 + `寅`的索引（因为紫微斗数里寅宫是第一个宫位）
        String earthlyBranchOfSoul = ZwConstants.EARTHLY_BRANCHES[fixIndex(soulIndex + firstIndex, null)];

        return new String[]{
                java.lang.String.valueOf(soulIndex),
                java.lang.String.valueOf(bodyIndex),
                ZwConstants.zeCodeToName.get(heavenlyStemOfSoul),
                ZwConstants.zeCodeToName.get(earthlyBranchOfSoul),
        };
    }

    /**
     * 定五行局法（以命宫天干地支而定）
     * <p>
     * 纳音五行计算取数巧记口诀：
     * <p>
     * - 甲乙丙丁一到五，子丑午未一来数，
     * - 寅卯申酉二上走，辰巳戌亥三为足。
     * - 干支相加多减五，五行木金水火土。
     * <p>
     * 注解：
     * <p>
     * 1、五行取数：木1 金2 水3 火4 土5
     * <p>
     * 天干取数：
     * - 甲乙 ——> 1
     * - 丙丁 ——> 2
     * - 戊己 ——> 3
     * - 庚辛 ——> 4
     * - 壬癸 ——> 5
     * <p>
     * 地支取数：
     * - 子午丑未 ——> 1
     * - 寅申卯酉 ——> 2
     * - 辰戌巳亥 ——> 3
     * <p>
     * 2、计算方法：
     * <p>
     * 干支数相加，超过5者减去5，以差论之。
     * - 若差为1则五行属木
     * - 若差为2则五行属金
     * - 若差为3则五行属水
     * - 若差为4则五行属火
     * - 若差为5则五行属土
     * <p>
     * 3、举例：
     * - 丙子：丙2 子1=3 ——> 水 ——> 水二局
     * - 辛未：辛4 未1=5 ——> 土 ——> 土五局
     * - 庚申：庚4 申2=6 ——> 6-5=1 ——> 木 ——> 木三局
     *
     * @param heavenlyStemName  天干
     * @param earthlyBranchName 地支
     * @returns 水二局 ｜ 木三局 ｜ 金四局 ｜ 土五局 ｜ 火六局
     */
    public static ZwFiveElementsEnum getFiveElementsClass(String heavenlyStemName, String earthlyBranchName) {
        String[] fiveElementsTable = new String[]{"wood3rd", "metal4th", "water2nd", "fire6th", "earth5th"};
        String heavenlyStem = ZwConstants.zeNameToCode.getOrDefault(heavenlyStemName, "Heavenly");
        String earthlyBranch = ZwConstants.zeNameToCode.getOrDefault(earthlyBranchName, "Earthly");

        int heavenlyStemNumber = (int) (Math.floor(ZwConstants.HEAVENLY_STEMS_LIST.indexOf(heavenlyStem) / 2) + 1);
        int earthlyBranchNumber = (int) (Math.floor(fixIndex(ZwConstants.EARTHLY_BRANCHES_LIST.indexOf(earthlyBranch), 6) / 2) + 1);
        int index = heavenlyStemNumber + earthlyBranchNumber;

        while (index > 5) {
            index -= 5;
        }
        return ZwFiveElementsEnum.valueOf(fiveElementsTable[index - 1]);
    }

    /**
     * 获取从寅宫开始的各个宫名
     *
     * @param fromIndex 命宫索引
     * @returns 从寅宫开始的各个宫名 PalaceName[]
     */
    public static String[] getPalaceNames(Integer fromIndex) {
        String[] names = new String[ZwConstants.PALACES.length];

        for (int i = 0; i < ZwConstants.PALACES.length; i++) {
            int idx = fixIndex(i - fromIndex, null);
            names[i] = ZwConstants.zeCodeToName.get(ZwConstants.PALACES[idx]);
        }

        return names;
    }


    /**
     * 起大限
     * <p>
     * - 大限由命宫起，阳男阴女顺行；
     * - 阴男阳女逆行，每十年过一宫限。
     * param:AstrolabeParam
     *
     * @param solarDate 公历日期
     * @param timeIndex 出生时索引
     * @param gender    性别
     * @param fixLeap   是否修正闰月，若修正，则闰月前15天按上月算，后15天按下月算
     *                  decadals: Decadal[];
     *                  ages: number[][]} =>
     * @returns 从寅宫开始的大限年龄段
     */
    public static Map<String, Object> getHoroscope(String solarDate, Integer timeIndex, boolean fixLeap, String gender, String heavenlyStemName, String earthlyBranchName) {
//  const{ solarDate, timeIndex, gender, from } =param;
        Map<String, Object> res = new HashMap<>();
//  const decadals: Decadal[] = [];
//  const genderKey = kot < GenderKey > (gender !);
//  const{  yearly } =getHeavenlyStemAndEarthlyBranchBySolarDate(solarDate, timeIndex, {
//            // 起大限应该与配置同步
//            year:getConfig().yearDivide,
//  });
//  const heavenlyStem = kot < HeavenlyStemKey > (yearly[0], "Heavenly");
//  const earthlyBranch = kot < EarthlyBranchKey > (yearly[1], "Earthly");
//  const{ soulIndex, heavenlyStemOfSoul, earthlyBranchOfSoul  } =getSoulAndBody(param);
//  const fiveElementsClass = kot < FiveElementsClassKey > ( getFiveElementsClass(from ?.heavenlyStem ? ? heavenlyStemOfSoul, from ?.earthlyBranch ?? earthlyBranchOfSoul),  );
        Lunar lunar = Lunar.fromDate(DateUtils.parseDate(solarDate));
        String yearlyStr = lunar.getYearGan() + lunar.getYearZhi();
        String[] yearly = yearlyStr.split("");

        String heavenlyStem = ZwConstants.zeNameToCode.get(yearly[0]);
        String earthlyBranch = ZwConstants.zeNameToCode.get(yearly[1]);

        ZwGenderEnum genderEnum = null;
        if (StringUtils.isNoneBlank(gender)) {
            for (ZwGenderEnum tmp : ZwGenderEnum.values()) {
                if (tmp.getName().equals(gender)) {
                    genderEnum = tmp;
                    break;
                }
            }
        }

        //获取年的地支
        ZwEarthlyBranches.BranchProperties earthlyBranchOfYear = null;
        for (ZwEarthlyBranches tmp : earthlyBranches) {
            if (tmp.getBranchCode().equals(earthlyBranch)) {
                earthlyBranchOfYear = tmp.getBranchProperties();
                break;
            }
        }

        String[] soulList = getSoulAndBody(solarDate, timeIndex, fixLeap, gender, heavenlyStemName, earthlyBranchName);
        int soulIndex = Integer.parseInt(soulList[0]);


        ZwFiveElementsEnum fiveElementsClass = getFiveElementsClass(
                StringUtils.isNotBlank(heavenlyStemName) ? heavenlyStemName : soulList[2],
                StringUtils.isNotBlank(earthlyBranchName) ? earthlyBranchName : soulList[3]);

        // 用五虎遁获取大限起始天干
        String startHeavenlyStem = ZwConstants.TIGER_RULE.get(heavenlyStem);

        List<ZwEntity.Decadal> decadals = new ArrayList<>();
        List<List<Integer>> ages = new ArrayList<>();

        for (int i = 0; i < 16; i++) {
            decadals.add(null);
        }
        for (int i = 0; i < 16; i++) {
            ages.add(null);
        }

        for (int i = 0; i < 12; i++) {
            int idx = Objects.equals(genderEnum.getYinYang(), earthlyBranchOfYear.getYinYang())
                    ? fixIndex(soulIndex + i, null) : fixIndex(soulIndex - i, null);
            int start = fiveElementsClass.getCode() + 10 * i;
            int heavenlyStemIndex = fixIndex(ZwConstants.HEAVENLY_STEMS_LIST.indexOf(startHeavenlyStem) + idx, 10);
            int earthlyBranchIndex = fixIndex(ZwConstants.EARTHLY_BRANCHES_LIST.indexOf("yinEarthly") + idx, null);

            decadals.set(idx, new ZwEntity.Decadal(new Integer[]{start, start + 9},
                    ZwConstants.zeCodeToName.get(ZwConstants.HEAVENLY_STEMS[heavenlyStemIndex]),
                    ZwConstants.zeCodeToName.get(ZwConstants.EARTHLY_BRANCHES[earthlyBranchIndex])));

        }

        int ageIdx = getAgeIndex(yearly[1]);

        for (int i = 0; i < 12; i++) {
            List<Integer> age = new ArrayList<>();

            for (int j = 0; j < 10; j++) {
                age.add(12 * j + i + 1);
            }

            int idx = genderEnum == ZwGenderEnum.male ? fixIndex(ageIdx + i, null) : fixIndex(ageIdx - i, null);

            ages.set(idx, age);
        }

        res.put("decadals", decadals);
        res.put("ages", ages);
        return res;
//        return new Integer[]{decadals, ages};
    }

}
