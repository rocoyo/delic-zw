package com.delic.zwds;

import com.alibaba.fastjson2.JSON;
import com.delic.common.exception.ServiceException;
import com.delic.common.utils.DateUtils;
import com.delic.common.utils.StringUtils;
import com.delic.zwds.astro.*;
import com.delic.zwds.dto.ZwSoulAndBodyDto;
import com.nlf.calendar.Lunar;
import com.nlf.calendar.Solar;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @Description
 **/
@Service
public class ZwService {

    private static final String algorithm = "default";

    private static List<ZwHeavenlyStemEnum> HEAVENLY_STEM_LIST;
    private static List<ZwEarthlyBranchEnum> EARTHLY_BRANCH_LIST;
    private static List<ZwStarEnum> STAR_LIST;

    private static Map<String, ZwHeavenlyStemEnum> HEAVENLY_STEM_MAP;
    private static Map<String, ZwEarthlyBranchEnum> EARTHLY_BRANCH_MAP;

    private static Map<String, ZwStarEnum> STAR_MAP;

    static {
        HEAVENLY_STEM_LIST = ZwHeavenlyStemEnum.queryData();
        EARTHLY_BRANCH_LIST = ZwEarthlyBranchEnum.queryData();
        STAR_LIST = ZwStarEnum.queryData();

        HEAVENLY_STEM_MAP = ZwHeavenlyStemEnum.queryMap();
        EARTHLY_BRANCH_MAP = ZwEarthlyBranchEnum.queryMap();
        STAR_MAP = ZwStarEnum.queryMap();
    }

    /**
     * 通过阳历获取星盘信息
     *
     * @param zwRequest 请求
     *                  solarDate 阳历日期【YYYY-M-D】
     *                  timeIndex 出生时辰序号【0~12】
     *                  gender    性别【男|女】
     *                  fixLeap   是否调整闰月情况【默认 true】，假入调整闰月，则闰月的前半个月算上个月，后半个月算下个月
     *                  language  输出语言
     * @returns 星盘信息
     */
    public ZwResponse bySolar(ZwRequest zwRequest) {

        String solarDate = zwRequest.getSolarDate();
        Integer timeIndex = zwRequest.getTimeIndex();
        boolean fixLeap = true;
        String gender = zwRequest.getGender();

        // 获取年月日
        int year = Integer.parseInt(solarDate.substring(0, 4));
        int month = Integer.parseInt(solarDate.substring(5, 7));
        int day = Integer.parseInt(solarDate.substring(8));
        int hour = timeIndex <= 0 ? 0 : (2 * timeIndex - 1);


        List<ZwEntity.Palace> palaces = new ArrayList<>();

        //阳历转农历
//        Lunar lunarByDay = Lunar.fromDate(DateUtils.parseDate(zwRequest.getSolarDate()));
//
//        LocalDateTime lunarDate = LocalDateTime.parse(zwRequest.getSolarDate() + " 00:00:00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
//        Lunar lunarByTime = Lunar.fromYmdHms(lunarDate.getYear(), lunarDate.getMonthValue(), lunarDate.getDayOfMonth(),
//                timeIndex <= 0 ? 0 : (2 * timeIndex - 1), 30, 0);

        Lunar lunarByDay = new Lunar(Solar.fromYmdHms(year, month, day, 0, 0, 0));
        Lunar lunarByTime = new Lunar(Solar.fromYmdHms(year, month, day, hour, 30, 0));


        //获取年的天干
        ZwHeavenlyStemEnum yearStemEnum = ZwHeavenlyStemEnum.getEnumByName(lunarByDay.getYearGanExact());
        if (yearStemEnum == null) {
            throw new ServiceException("时间读取天干失败");
        }
        //获取年的地支
        ZwEarthlyBranchEnum yearBranchEnum = ZwEarthlyBranchEnum.getEnumByName(lunarByDay.getYearZhiExact());
        if (yearBranchEnum == null) {
            throw new ServiceException("时间读取地支失败");
        }

        ZwSoulAndBodyDto soulList = getSoulAndBody(lunarByDay, lunarByTime, yearStemEnum, yearBranchEnum, timeIndex, fixLeap, null, null);
        int bodyIndex = soulList.getBodyIndex();
        int soulIndex = soulList.getSoulIndex();

        ZwPalaceEnum[] palaceEnums = ZwPalaceEnum.values();
        ZwPalaceEnum[] palaceNames = new ZwPalaceEnum[palaceEnums.length];

        for (int i = 0; i < palaceEnums.length; i++) {
            int idx = fixIndex(i - soulIndex, null);
            palaceNames[i] = palaceEnums[idx];
        }

        List<List<ZwEntity.Star>> majorStars = getMajorStar(lunarByDay, lunarByTime, yearStemEnum, yearBranchEnum, timeIndex, fixLeap, null, null);
        List<List<ZwEntity.Star>> minorStars = getMinorStar(lunarByDay, yearStemEnum, yearBranchEnum, timeIndex, fixLeap);
        List<List<ZwEntity.Star>> adjectiveStars = getAdjectiveStar(lunarByDay, lunarByTime, yearStemEnum, yearBranchEnum, timeIndex, fixLeap, gender);
        String[] changsheng12 = getchangsheng12(lunarByDay, lunarByTime, yearStemEnum, yearBranchEnum, timeIndex, fixLeap, gender);
        String[] boshi12 = getBoShi12(yearStemEnum, yearBranchEnum, gender);

        String[][] yearlyStrs = getYearly12(yearBranchEnum);
        String[] suiqian12 = yearlyStrs[0];
        String[] jiangqian12 = yearlyStrs[1];

        Map<String, Object> horoscopeStrs = getHoroscope(lunarByDay, lunarByTime, yearStemEnum, yearBranchEnum, timeIndex, fixLeap, gender);
        List<ZwEntity.Decadal> decadals = (List<ZwEntity.Decadal>) horoscopeStrs.get("decadals");
        List<List<Integer>> ages = (List<List<Integer>>) horoscopeStrs.get("ages");

        List<String> isOriginalPalace = Arrays.asList("ziEarthly", "chouEarthly");

        for (int i = 0; i < 12; i++) {
            ZwHeavenlyStemEnum heavenlyStemOfPalace = HEAVENLY_STEM_LIST.get(fixIndex(soulList.getHeavenlyStemOfSoul().getSort() - soulIndex + i, 10));
            ZwEarthlyBranchEnum earthlyBranchOfPalace = EARTHLY_BRANCH_LIST.get(fixIndex(2 + i, null));

            palaces.add(new ZwEntity.Palace(i,
                    palaceNames[i].getName(),
                    bodyIndex == i,
                    !isOriginalPalace.contains(earthlyBranchOfPalace.getCode()) && Objects.equals(heavenlyStemOfPalace.getCode(), yearStemEnum.getCode()),
                    heavenlyStemOfPalace.getName(),
                    earthlyBranchOfPalace.getName(),
                    majorStars.get(i),
                    minorStars.get(i),
                    adjectiveStars.get(i),
                    changsheng12[i],
                    boshi12[i],
                    jiangqian12[i],
                    suiqian12[i],
                    decadals.get(i),
                    ages.get(i)));
        }

        // 宫位是从寅宫开始，而寅的索引是2，所以需要+2
        ZwEarthlyBranchEnum earthlyBranchOfSoulPalace = EARTHLY_BRANCH_LIST.get(fixIndex(soulIndex + 2, null));
        ZwEarthlyBranchEnum earthlyBranchOfBodyPalace = EARTHLY_BRANCH_LIST.get(fixIndex(bodyIndex + 2, null));

//  const chineseDate = getHeavenlyStemAndEarthlyBranchBySolarDate(solarDate, timeIndex, { year:getConfig().yearDivide,  });
//  const lunarDate = solar2lunar(solarDate);

        //earthlyBrancheMap.get(earthlyBranchOfSoulPalace).getBranchProperties().getSoul()
        //ZwConstants.zeCodeToName.get(earthlyBranchOfYear.getBranchProperties().getBody())

        return new ZwResponse(
                solarDate,
                gender,
                lunarByDay.toString(),
                ZwCommonUtils.translateChineseDate(lunarByDay, lunarByTime, timeIndex),
                new HashMap<String, Object>() {{
                    put("lunarDate", lunarByDay.toString());
//                    put("chineseDate", lunar);
                }},
                ZwConstants.zeCodeToName.get(ZwConstants.CHINESE_TIME[timeIndex]),
                ZwConstants.TIME_RANGE[timeIndex],
                getConstellation(lunarByDay.getSolar()),
                lunarByDay.getYearShengXiao(),
                getFiveElementsClass(soulList.getHeavenlyStemOfSoul(), soulList.getEarthlyBranchOfSoul()).getName(),
                earthlyBranchOfSoulPalace.getName(),
                earthlyBranchOfBodyPalace.getName(),
                ZwConstants.zeCodeToName.get(earthlyBranchOfSoulPalace.getSoul()),
                ZwConstants.zeCodeToName.get(yearBranchEnum.getBody()),
                palaces
        );
    }


    /**
     * 用于处理索引，将索引锁定在 0~max 范围内
     *
     * @param index 当前索引
     * @param max   最大循环数，默认为12【因为12用得最多，宫位数量以及十二地支数量都为12，所以将12作为默认值】
     * @returns {number} 处理后的索引
     */
    public Integer fixIndex(Integer index, Integer max) {
        if (max == null) {
            max = 12;
        }
        if (index < 0) {
            return fixIndex(index + max, max);
        }

        if (index > max - 1) {
            return fixIndex(index - max, max);
        }
        return index;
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
    public Integer fixLunarMonthIndex(Lunar lunarByDay, Integer timeIndex, boolean fixLeap) {
        // 公历转农历
        int lunarMonth = Math.abs(lunarByDay.getMonth());
        int lunarDay = lunarByDay.getDay();
        boolean isLeap = lunarByDay.getMonth() < 0;
        // 紫微斗数以`寅`宫为第一个宫位
        int firstIndex = 2;
        boolean needToAdd = isLeap && fixLeap && lunarDay > 15 && timeIndex != 12;
        return fixIndex(lunarMonth + 1 - firstIndex + (needToAdd ? 1 : 0), null);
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
    public ZwSoulAndBodyDto getSoulAndBody(Lunar lunarByDay,
                                           Lunar lunarByTime,
                                           ZwHeavenlyStemEnum yearStemEnum,
                                           ZwEarthlyBranchEnum yearBranchEnum,
                                           Integer timeIndex,
                                           boolean fixLeap,
                                           ZwHeavenlyStemEnum stemEnum,
                                           ZwEarthlyBranchEnum branchEnum) {
        //获取时的地支
        ZwEarthlyBranchEnum hourBranchEnum = ZwEarthlyBranchEnum.getEnumByName(lunarByTime.getTimeZhi());
        if (hourBranchEnum == null) {
            throw new ServiceException("获取时间地支失败");
        }
        // 紫微斗数以`寅`宫为第一个宫位 "yinEarthly"
        int firstIndex = 2;
        int monthIndex = fixLunarMonthIndex(lunarByDay, timeIndex, fixLeap);
        // 命宫索引，以寅宫为0，顺时针数到生月地支索引，再逆时针数到生时地支索引
        // 此处数到生月地支索引其实就是农历月份，所以不再计算生月地支索引
        int soulIndex = fixIndex(monthIndex - hourBranchEnum.getSort(), null);
        // 身宫索引，以寅宫为0，顺时针数到生月地支索引，再顺时针数到生时地支索引
        // 与命宫索引一样，不再赘述
        int bodyIndex = fixIndex(monthIndex + hourBranchEnum.getSort(), null);
        if (stemEnum != null && branchEnum != null) {
            // 以传入地支为命宫
            soulIndex = fixIndex(branchEnum.getSort() - 2, null);
            Integer[] bodyOffset = new Integer[]{0, 2, 4, 6, 8, 10, 0, 2, 4, 6, 8, 10, 0};
            bodyIndex = fixIndex(bodyOffset[timeIndex] + soulIndex, null);
        }
        // 用五虎遁取得寅宫的天干
        String startHevenlyStem = ZwConstants.TIGER_RULE.get(yearStemEnum.getCode());
        // 获取命宫天干索引，起始天干索引加上命宫的索引即是
        // 天干循环数为10
        int heavenlyStemOfSoulIndex = fixIndex(HEAVENLY_STEM_MAP.get(startHevenlyStem).getSort() + soulIndex, 10);
        // 命宫的天干
        ZwHeavenlyStemEnum heavenlyStemOfSoul = HEAVENLY_STEM_LIST.get(heavenlyStemOfSoulIndex);
        // 命宫地支，命宫索引 + `寅`的索引（因为紫微斗数里寅宫是第一个宫位）
        ZwEarthlyBranchEnum earthlyBranchOfSoul = EARTHLY_BRANCH_LIST.get(fixIndex(soulIndex + firstIndex, null));
        return new ZwSoulAndBodyDto(soulIndex, bodyIndex, heavenlyStemOfSoul, earthlyBranchOfSoul);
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
     *
     * @param heavenlyStem  天干
     * @param earthlyBranch 地支
     * @returns 水二局 ｜ 木三局 ｜ 金四局 ｜ 土五局 ｜ 火六局
     */
    public ZwFiveElementsEnum getFiveElementsClass(ZwHeavenlyStemEnum heavenlyStem,
                                                   ZwEarthlyBranchEnum earthlyBranch) {
        String[] fiveElementsTable = new String[]{"wood3rd", "metal4th", "water2nd", "fire6th", "earth5th"};
        int heavenlyStemNumber = (int) (Math.floor(heavenlyStem.getSort() / 2) + 1);
        int earthlyBranchNumber = (int) (Math.floor(fixIndex(earthlyBranch.getSort(), 6) / 2) + 1);
        int index = heavenlyStemNumber + earthlyBranchNumber;
        while (index > 5) {
            index -= 5;
        }
        return ZwFiveElementsEnum.valueOf(fiveElementsTable[index - 1]);
    }

    /**
     * 获取指定农历月份的总天数
     */
    public static int getTotalDaysOfLunarMonth(int lunarYear, int lunarMonth) {
        if (lunarMonth < 0) {
            // 处理闰月情况
            int absMonth = Math.abs(lunarMonth);
            // 找到闰月后的第一个非闰月的第一天
            Lunar nextMonthFirstDay;
            if (absMonth == 12) {
                nextMonthFirstDay = new Lunar(lunarYear + 1, 1, 1);
            } else {
                // 注意这里要传入正数的月份
                nextMonthFirstDay = new Lunar(lunarYear, absMonth + 1, 1);
            }
            Lunar lastDayOfMonth = nextMonthFirstDay.next(-1);
            return lastDayOfMonth.getDay();
        } else if (lunarMonth == 12) {
            // 正常12月的情况
            Lunar nextMonthFirstDay = new Lunar(lunarYear + 1, 1, 1);
            Lunar lastDayOfMonth = nextMonthFirstDay.next(-1);
            return lastDayOfMonth.getDay();
        } else {
            // 其他正常月份
            Lunar nextMonthFirstDay = new Lunar(lunarYear, lunarMonth + 1, 1);
            Lunar lastDayOfMonth = nextMonthFirstDay.next(-1);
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
     * @param lunarByDay 公历日期 YYYY-MM-DD
     * @param timeIndex  时辰索引【0～12】
     * @param fixLeap    是否调整农历闰月（若该月不是闰月则不会生效）
     * @param stemEnum   branchEnum         根据传入的干支起五行局来计算紫微星和天府星位置
     * @returns 紫微和天府星所在宫位索引
     */
    public Integer[] getStartIndex(Lunar lunarByDay,
                                   Lunar lunarByTime,
                                   ZwHeavenlyStemEnum yearStemEnum,
                                   ZwEarthlyBranchEnum yearBranchEnum,
                                   Integer timeIndex,
                                   boolean fixLeap,
                                   ZwHeavenlyStemEnum stemEnum,
                                   ZwEarthlyBranchEnum branchEnum) {
        ZwSoulAndBodyDto soulList = getSoulAndBody(lunarByDay, lunarByTime, yearStemEnum, yearBranchEnum, timeIndex, fixLeap, null, null);
        Integer lunarDay = lunarByDay.getDay();
        // 如果已传入干支，则用传入干支起五行局
        // 确定用于起五行局的地盘干支
        ZwHeavenlyStemEnum baseHeavenlyStem = stemEnum != null ? stemEnum : soulList.getHeavenlyStemOfSoul();
        ZwEarthlyBranchEnum baseEarthlyBranch = branchEnum != null ? branchEnum : soulList.getEarthlyBranchOfSoul();

        // 获取五行局
//  const fiveElements = kot < FiveElementsClassKey > (getFiveElementsClass(baseHeavenlyStem, baseEarthlyBranch));
//  const fiveElementsValue = FiveElementsClass[fiveElements];
        ZwFiveElementsEnum fiveElementClass = getFiveElementsClass(baseHeavenlyStem, baseEarthlyBranch);

        int remainder = -1; // 余数
        int quotient; // 商
        int offset = -1; // 循环次数

        // 获取当月最大天数 getTotalDaysOfLunarMonth(solarDateStr);
        int maxDays = getTotalDaysOfLunarMonth(lunarByDay.getYear(), lunarByDay.getMonth());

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
     * 配置星耀亮度
     *
     * @param {StarName} starName 星耀名字
     * @param {number}   index 所在宫位索引
     * @return Brightness
     */
    public String getBrightness(ZwStarEnum starEnum, Integer index) {
        if (starEnum == null || starEnum.getBrightness().length <= index) {
            return "";
        }
        return starEnum.getBrightness()[fixIndex(index, null)];
    }

    // Mutagen
    public ZwCodeName getMutagen(String starCode, ZwHeavenlyStemEnum heavenlyStem) {
        String[] target = heavenlyStem.getMutagen();

        int targetIndex = -1;
        for (int i = 0; i < target.length; i++) {
            if (target[i].equals(starCode)) {
                targetIndex = i;
                break;
            }
        }
        if (targetIndex == -1) {
            return new ZwCodeName("", "");
        }
        return new ZwCodeName(ZwConstants.MUTAGEN[targetIndex], ZwConstants.zeCodeToName.get(ZwConstants.MUTAGEN[targetIndex]));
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
    public List<List<ZwEntity.Star>> getMajorStar(Lunar lunarByDay,
                                                  Lunar lunarByTime,
                                                  ZwHeavenlyStemEnum yearStemEnum,
                                                  ZwEarthlyBranchEnum yearBranchEnum,
                                                  Integer timeIndex,
                                                  boolean fixLeap,
                                                  ZwHeavenlyStemEnum heavenlyStem,
                                                  ZwEarthlyBranchEnum earthlyBranch) {


        Integer[] startIndexList = getStartIndex(lunarByDay, lunarByTime, yearStemEnum, yearBranchEnum, timeIndex, fixLeap, heavenlyStem, earthlyBranch);

        int ziweiIndex = startIndexList[0];
        int tianfuIndex = startIndexList[1];

        List<List<ZwEntity.Star>> stars = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            stars.add(new ArrayList<>());
        }

        String[] ziweiGroup = new String[]{
                "ziweiMaj", "tianjiMaj", "", "taiyangMaj", "wuquMaj", "tiantongMaj", "", "", "lianzhenMaj",
        };
        String[] tianfuGroup = new String[]{"tianfuMaj", "taiyinMaj", "tanlangMaj", "jumenMaj", "tianxiangMaj", "tianliangMaj", "qishaMaj", "", "", "", "pojunMaj",};

        for (int i = 0; i < ziweiGroup.length; i++) {
            // 安紫微星系，起始宫逆时针安
            if (StringUtils.isNotBlank(ziweiGroup[i])) {
                ZwStarEnum starEnum = STAR_MAP.get(ziweiGroup[i]);
                stars.get(fixIndex(ziweiIndex - i, null)).add(
                        new ZwEntity.Star(
                                starEnum.getName(),
                                ZwStarTypeEnum.major,
                                ZwScopeEnum.origin,
                                Optional.ofNullable(getBrightness(starEnum, fixIndex(ziweiIndex - i, null)))
                                        .map(ZwConstants.zeCodeToName::get).orElse(""),
                                getMutagen(starEnum.getCode(), yearStemEnum).getName()
                        ));
            }
        }

        for (int i = 0; i < tianfuGroup.length; i++) {
            // 安紫微星系，起始宫逆时针安
            if (StringUtils.isNotBlank(tianfuGroup[i])) {
                ZwStarEnum starEnum = STAR_MAP.get(tianfuGroup[i]);
                stars.get(fixIndex(tianfuIndex + i, null)).add(
                        new ZwEntity.Star(
                                starEnum.getName(),
                                ZwStarTypeEnum.major,
                                ZwScopeEnum.origin,
                                Optional.ofNullable(getBrightness(starEnum, fixIndex(tianfuIndex + i, null)))
                                        .map(ZwConstants.zeCodeToName::get).orElse(""),
                                getMutagen(starEnum.getCode(), yearStemEnum).getName()
                        ));
            }
        }
        return stars;
    }

    /**
     * 处理地支相对于十二宫的索引，因为十二宫是以寅宫开始，所以下标需要减去地支寅的索引
     *
     * @param {EarthlyBranchName} earthlyBranch 地支
     * @returns {number} Number(0~11)
     */
//    public  Integer fixEarthlyBranchIndex(ZwEarthlyBranchEnum earthlyBranchEnum) {
//        if (!earthlyBranchName.endsWith("Earthly")) {
//            earthlyBranchName = earthlyBranchName + "Earthly";
//        }
////        String branchCode = ZwConstants.zeNameToCode.get(earthlyBranchName);
//        int earthlyBranch = -1;
//        for (ZwEarthlyBranches branches : earthlyBranches) {
//            earthlyBranch++;
//            if (branches.getBranchCode().equals(earthlyBranchName)) {
//                break;
//            }
//        }
//        int yin = 2;
//        return fixIndex(earthlyBranchEnum.getSort() - 2, null);
//    }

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
    public Integer[] getZuoYouIndex(Integer lunarMonth) {
        int zuoIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.chenEarthly.getSort() - 2, null) + (lunarMonth - 1), null);
        int youIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.xuEarthly.getSort() - 2, null) - (lunarMonth - 1), null);
        return new Integer[]{zuoIndex, youIndex};
    }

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
    public Integer[] getChangQuIndex(Integer timeIndex) {
        int changIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.xuEarthly.getSort() - 2, null) - fixIndex(timeIndex, null), null);
        int quIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.chenEarthly.getSort() - 2, null) + fixIndex(timeIndex, null), null);
        return new Integer[]{changIndex, quIndex};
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
     * @param heavenlyStemEnum 天干
     * @returns
     */
    public Integer[] getKuiYueIndex(ZwHeavenlyStemEnum heavenlyStemEnum) {
        int kuiIndex = -1;
        int yueIndex = -1;

        switch (heavenlyStemEnum.getCode()) {
            case "jiaHeavenly":
            case "wuHeavenly":
            case "gengHeavenly":
                kuiIndex = fixIndex(ZwEarthlyBranchEnum.chouEarthly.getSort() - 2, null);
                yueIndex = fixIndex(ZwEarthlyBranchEnum.weiEarthly.getSort() - 2, null);
                break;
            case "yiHeavenly":
            case "jiHeavenly":
                kuiIndex = fixIndex(ZwEarthlyBranchEnum.ziEarthly.getSort() - 2, null);
                yueIndex = fixIndex(ZwEarthlyBranchEnum.shenEarthly.getSort() - 2, null);
                break;
            case "xinHeavenly":
                kuiIndex = fixIndex(ZwEarthlyBranchEnum.wuEarthly.getSort() - 2, null);
                yueIndex = fixIndex(ZwEarthlyBranchEnum.yinEarthly.getSort() - 2, null);
                break;
            case "bingHeavenly":
            case "dingHeavenly":
                kuiIndex = fixIndex(ZwEarthlyBranchEnum.haiEarthly.getSort() - 2, null);
                yueIndex = fixIndex(ZwEarthlyBranchEnum.youEarthly.getSort() - 2, null);
                break;
            case "renHeavenly":
            case "guiHeavenly":
                kuiIndex = fixIndex(ZwEarthlyBranchEnum.maoEarthly.getSort() - 2, null);
                yueIndex = fixIndex(ZwEarthlyBranchEnum.siEarthly.getSort() - 2, null);
                break;
        }

        return new Integer[]{kuiIndex, yueIndex};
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
     * @param earthlyBranchEnum 地支
     * @param timeIndex         时辰序号
     * @returns 火星、铃星索引
     */
    public Integer[] getHuoLingIndex(ZwEarthlyBranchEnum earthlyBranchEnum, Integer timeIndex) {
        int huoIndex = -1;
        int lingIndex = -1;
        int fixedTimeIndex = fixIndex(timeIndex, null);

        switch (earthlyBranchEnum.getCode()) {
            case "yinEarthly":
            case "wuEarthly":
            case "xuEarthly": {
                huoIndex = fixIndex(ZwEarthlyBranchEnum.chouEarthly.getSort() - 2, null) + fixedTimeIndex;
                lingIndex = fixIndex(ZwEarthlyBranchEnum.maoEarthly.getSort() - 2, null) + fixedTimeIndex;
                break;
            }
            case "shenEarthly":
            case "ziEarthly":
            case "chenEarthly": {
                huoIndex = fixIndex(ZwEarthlyBranchEnum.yinEarthly.getSort() - 2, null) + fixedTimeIndex;
                lingIndex = fixIndex(ZwEarthlyBranchEnum.xuEarthly.getSort() - 2, null) + fixedTimeIndex;
                break;
            }
            case "siEarthly":
            case "youEarthly":
            case "chouEarthly": {
                huoIndex = fixIndex(ZwEarthlyBranchEnum.maoEarthly.getSort() - 2, null) + fixedTimeIndex;
                lingIndex = fixIndex(ZwEarthlyBranchEnum.xuEarthly.getSort() - 2, null) + fixedTimeIndex;
                break;
            }
            case "haiEarthly":
            case "weiEarthly":
            case "maoEarthly": {
                huoIndex = fixIndex(ZwEarthlyBranchEnum.youEarthly.getSort() - 2, null) + fixedTimeIndex;
                lingIndex = fixIndex(ZwEarthlyBranchEnum.xuEarthly.getSort() - 2, null) + fixedTimeIndex;
                break;
            }
        }
        //huoIndex: fixIndex(huoIndex),
        //                lingIndex: fixIndex(lingIndex),
        return new Integer[]{fixIndex(huoIndex, null), fixIndex(lingIndex, null)};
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
    public Integer[] getKongJieIndex(Integer timeIndex) {
        int fixedTimeIndex = fixIndex(timeIndex, null);
        int haiIndex = fixIndex(ZwEarthlyBranchEnum.haiEarthly.getSort() - 2, null);
        int kongIndex = fixIndex(haiIndex - fixedTimeIndex, null);
        int jieIndex = fixIndex(haiIndex + fixedTimeIndex, null);
        return new Integer[]{kongIndex, jieIndex};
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
     * @param heavenlyStem  天干
     * @param earthlyBranch 地支
     * @returns 禄存、擎羊，陀罗、天马的索引
     */
    public Integer[] getLuYangTuoMaIndex(ZwHeavenlyStemEnum heavenlyStem, ZwEarthlyBranchEnum earthlyBranch) {
        int luIndex = -1; // 禄存索引
        int maIndex = 0; // 天马索引
        switch (earthlyBranch.getCode()) {
            case "yinEarthly":
            case "wuEarthly":
            case "xuEarthly":
                maIndex = fixIndex(ZwEarthlyBranchEnum.shenEarthly.getSort() - 2, null);
                break;
            case "shenEarthly":
            case "ziEarthly":
            case "chenEarthly":
                maIndex = fixIndex(ZwEarthlyBranchEnum.yinEarthly.getSort() - 2, null);
                break;
            case "siEarthly":
            case "youEarthly":
            case "chouEarthly":
                maIndex = fixIndex(ZwEarthlyBranchEnum.haiEarthly.getSort() - 2, null);
                break;
            case "haiEarthly":
            case "maoEarthly":
            case "weiEarthly":
                maIndex = fixIndex(ZwEarthlyBranchEnum.siEarthly.getSort() - 2, null);
                break;
        }

        switch (heavenlyStem.getCode()) {
            case "jiaHeavenly": {
                luIndex = fixIndex(ZwEarthlyBranchEnum.yinEarthly.getSort() - 2, null);
                break;
            }
            case "yiHeavenly": {
                luIndex = fixIndex(ZwEarthlyBranchEnum.maoEarthly.getSort() - 2, null);
                break;
            }
            case "bingHeavenly":
            case "wuHeavenly": {
                luIndex = fixIndex(ZwEarthlyBranchEnum.siEarthly.getSort() - 2, null);
                break;
            }
            case "dingHeavenly":
            case "jiHeavenly": {
                luIndex = fixIndex(ZwEarthlyBranchEnum.weiEarthly.getSort() - 2, null);
                break;
            }
            case "gengHeavenly": {
                luIndex = fixIndex(ZwEarthlyBranchEnum.shenEarthly.getSort() - 2, null);
                break;
            }
            case "xinHeavenly": {
                luIndex = fixIndex(ZwEarthlyBranchEnum.youEarthly.getSort() - 2, null);
                break;
            }
            case "renHeavenly": {
                luIndex = fixIndex(ZwEarthlyBranchEnum.haiEarthly.getSort() - 2, null);
                break;
            }
            case "guiHeavenly": {
                luIndex = fixIndex(ZwEarthlyBranchEnum.ziEarthly.getSort() - 2, null);
                break;
            }
        }
        return new Integer[]{luIndex, maIndex, fixIndex(luIndex + 1, null), fixIndex(luIndex - 1, null)};
    }

    /**
     * 安14辅星，寅宫下标为0，若下标对应的数组为空数组则表示没有星耀
     *
     * @param lunar     阳历日期字符串
     * @param timeIndex 时辰索引【0～12】
     * @param fixLeap   是否修复闰月，假如当月不是闰月则不生效
     * @returns 14辅星
     */
    public List<List<ZwEntity.Star>> getMinorStar(Lunar lunar,
                                                  ZwHeavenlyStemEnum yearStemEnum,
                                                  ZwEarthlyBranchEnum yearBranchEnum,
                                                  Integer timeIndex,
                                                  boolean fixLeap) {
        List<List<ZwEntity.Star>> stars = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            stars.add(new ArrayList<>());
        }
        Integer monthIndex = fixLunarMonthIndex(lunar, timeIndex, fixLeap);


        // 此处获取到的是索引，下标是从0开始的，所以需要加1
//          const{ zuoIndex, youIndex } =getZuoYouIndex(monthIndex + 1);
//          const{  changIndex, quIndex } =getChangQuIndex(timeIndex);
//          const{ kuiIndex, yueIndex } =getKuiYueIndex(yearly[0]);
//          const{  huoIndex, lingIndex } =getHuoLingIndex(yearly[1], timeIndex);
//          const{  kongIndex, jieIndex } =getKongJieIndex(timeIndex);
//          const{  luIndex, yangIndex, tuoIndex, maIndex } =getLuYangTuoMaIndex(yearly[0], yearly[1]);
        Integer[] zuoYouList = getZuoYouIndex(monthIndex + 1);
        Integer[] changQuList = getChangQuIndex(timeIndex);
        Integer[] kuiYueList = getKuiYueIndex(yearStemEnum);
        Integer[] hoLingList = getHuoLingIndex(yearBranchEnum, timeIndex);
        Integer[] kongJieList = getKongJieIndex(timeIndex);
        Integer[] luYangTuoList = getLuYangTuoMaIndex(yearStemEnum, yearBranchEnum);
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
        int maIndex = luYangTuoList[1];
        int yangIndex = luYangTuoList[2];
        int tuoIndex = luYangTuoList[3];

        stars.get(zuoIndex).add(new ZwEntity.Star("左辅", ZwStarTypeEnum.soft, ZwScopeEnum.origin, "", getMutagen("zuofuMin", yearStemEnum).getName()));
        stars.get(youIndex).add(new ZwEntity.Star("右弼", ZwStarTypeEnum.soft, ZwScopeEnum.origin, "", getMutagen("youbiMin", yearStemEnum).getName()));
        stars.get(changIndex).add(new ZwEntity.Star("文昌", ZwStarTypeEnum.soft, ZwScopeEnum.origin, ZwConstants.zeCodeToName.get(getBrightness(ZwStarEnum.wenchangMin, changIndex)), getMutagen("wenchangMin", yearStemEnum).getName()));
        stars.get(quIndex).add(new ZwEntity.Star("文曲", ZwStarTypeEnum.soft, ZwScopeEnum.origin, ZwConstants.zeCodeToName.get(getBrightness(ZwStarEnum.wenquMin, quIndex)), getMutagen("wenquMin", yearStemEnum).getName()));
        stars.get(kuiIndex).add(new ZwEntity.Star("天魁", ZwStarTypeEnum.soft, ZwScopeEnum.origin, "", null));
        stars.get(yueIndex).add(new ZwEntity.Star("天钺", ZwStarTypeEnum.soft, ZwScopeEnum.origin, "", null));
        stars.get(luIndex).add(new ZwEntity.Star("禄存", ZwStarTypeEnum.lucun, ZwScopeEnum.origin, "", null));
        stars.get(maIndex).add(new ZwEntity.Star("天马", ZwStarTypeEnum.tianma, ZwScopeEnum.origin, "", null));
        stars.get(kongIndex).add(new ZwEntity.Star("地空", ZwStarTypeEnum.tough, ZwScopeEnum.origin, "", null));
        stars.get(jieIndex).add(new ZwEntity.Star("地劫", ZwStarTypeEnum.tough, ZwScopeEnum.origin, "", null));
        stars.get(huoIndex).add(new ZwEntity.Star("火星", ZwStarTypeEnum.tough, ZwScopeEnum.origin, ZwConstants.zeCodeToName.get(getBrightness(ZwStarEnum.huoxingMin, huoIndex)), null));
        stars.get(lingIndex).add(new ZwEntity.Star("铃星", ZwStarTypeEnum.tough, ZwScopeEnum.origin, ZwConstants.zeCodeToName.get(getBrightness(ZwStarEnum.lingxingMin, lingIndex)), null));
        stars.get(yangIndex).add(new ZwEntity.Star("擎羊", ZwStarTypeEnum.tough, ZwScopeEnum.origin, ZwConstants.zeCodeToName.get(getBrightness(ZwStarEnum.qingyangMin, yangIndex)), null));
        stars.get(tuoIndex).add(new ZwEntity.Star("陀罗", ZwStarTypeEnum.tough, ZwScopeEnum.origin, ZwConstants.zeCodeToName.get(getBrightness(ZwStarEnum.tuoluoMin, tuoIndex)), null));
        return stars;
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
    public List<List<ZwEntity.Star>> getAdjectiveStar(Lunar lunarByDay,
                                                      Lunar lunarByTime,
                                                      ZwHeavenlyStemEnum yearStemEnum,
                                                      ZwEarthlyBranchEnum yearBranchEnum,
                                                      Integer timeIndex,
                                                      boolean fixLeap,
                                                      String gender) {
        List<List<ZwEntity.Star>> stars = new ArrayList<>();

        Integer[] yearlyIndex = getYearlyStarIndex(lunarByDay, lunarByTime, yearStemEnum, yearBranchEnum, timeIndex, fixLeap, gender);
        Integer[] monthlyIndex = getMonthlyStarIndex(lunarByDay, timeIndex, fixLeap);
        Integer[] dailyIndex = getDailyStarIndex(lunarByDay, timeIndex, fixLeap);
        Integer[] timelyIndex = getTimelyStarIndex(timeIndex);
        Integer[] luanXiList = getLuanXiIndex(yearBranchEnum);
        String[] suiqian12 = getYearly12(yearBranchEnum)[0];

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
        return stars;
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
     * @param earthlyBranchEnum 阳历日期字符串
     * @returns 流年诸星从寅宫开始的顺序
     * suiqian12:  StarName[];  jiangqian12:  StarName[]
     */
    public String[][] getYearly12(ZwEarthlyBranchEnum earthlyBranchEnum) {
        String[] jiangqian12 = new String[12];
        String[] suiqian12 = new String[12];

        // 中州派的大耗叫岁破 StarKey[]
        String[] ts12shen
                =
                Objects.equals(algorithm, "zhongzhou")
                        ? new String[]{"suijian", "huiqi", "sangmen", "guansuo", "gwanfu", "xiaohao", "suipo", "longde", "baihu", "tiande", "diaoke", "bingfu",}
                        : new String[]{"suijian", "huiqi", "sangmen", "guansuo", "gwanfu", "xiaohao", "dahao", "longde", "baihu", "tiande", "diaoke", "bingfu",};

        for (int i = 0; i < ts12shen.length; i++) {
            int idx = fixIndex(fixIndex(earthlyBranchEnum.getSort() - 2, null) + i, null);
            suiqian12[idx] = ZwConstants.zeCodeToName.get(ts12shen[i]);
        }

        //StarKey[]
        String[] jq12shen = new String[]{"jiangxing", "panan", "suiyi", "xiishen", "huagai", "jiesha", "zhaisha", "tiansha", "zhibei", "xianchi", "yuesha", "wangshen",};

        Integer jiangqian12StartIndex = getJiangqian12StartIndex(earthlyBranchEnum);
        for (int i = 0; i < jq12shen.length; i++) {
            int idx = fixIndex(jiangqian12StartIndex + i, null);

            jiangqian12[idx] = ZwConstants.zeCodeToName.get(jq12shen[i]);
        }

        return new String[][]{suiqian12, jiangqian12};

    }

    /**
     * 安流年将前诸星（按流年地支起将星）
     * - 寅午戍年将星午，申子辰年子将星，
     * - 巳酉丑将酉上驻，亥卯未将卯上停。
     * - 攀鞍岁驿并息神，华盖劫煞灾煞轻，
     * - 天煞指背咸池续，月煞亡神次第行。
     *
     * @param earthlyBranchEnum 地支
     * @returns 将前诸星起始索引
     */
    public Integer getJiangqian12StartIndex(ZwEarthlyBranchEnum earthlyBranchEnum) {
        int jqStartIdx = -1;
        String earthlyBranchOfYear = earthlyBranchEnum.getCode();
        //kot < EarthlyBranchKey > (earthlyBranchName, "Earthly");

        if (Arrays.asList("yinEarthly", "wuEarthly", "xuEarthly").contains(earthlyBranchOfYear)) {
            jqStartIdx = fixIndex(ZwEarthlyBranchEnum.wuEarthly.getSort() - 2, null);
        } else if (Arrays.asList("shenEarthly", "ziEarthly", "chenEarthly").contains(earthlyBranchOfYear)) {
            jqStartIdx = fixIndex(ZwEarthlyBranchEnum.ziEarthly.getSort() - 2, null);
        } else if (Arrays.asList("siEarthly", "youEarthly", "chouEarthly").contains(earthlyBranchOfYear)) {
            jqStartIdx = fixIndex(ZwEarthlyBranchEnum.youEarthly.getSort() - 2, null);
        } else if (Arrays.asList("haiEarthly", "maoEarthly", "weiEarthly").contains(earthlyBranchOfYear)) {
            jqStartIdx = fixIndex(ZwEarthlyBranchEnum.maoEarthly.getSort() - 2, null);
        }

        return fixIndex(jqStartIdx, null);
    }

    /**
     * 获取红鸾天喜所在宫位索引
     * <p>
     * - 卯上起子逆数之
     * - 数到当生太岁支
     * - 坐守此宫红鸾位
     * - 对宫天喜不差移
     *
     * @param yearBranchEnum 年支
     * @returns 红鸾、天喜索引
     */
    public Integer[] getLuanXiIndex(ZwEarthlyBranchEnum yearBranchEnum) {
        int hongluanIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.maoEarthly.getSort() - 2, null) - yearBranchEnum.getSort(), null);
        int tianxiIndex = fixIndex(hongluanIndex + 6, null);

        return new Integer[]{hongluanIndex, tianxiIndex};
    }

    /*  * 获取日系星索引，包括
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
    public Integer[] getDailyStarIndex(Lunar lunarByDay, Integer timeIndex, boolean fixLeap) {
        int lunarDay = lunarByDay.getDay();
        int monthIndex = fixLunarMonthIndex(lunarByDay, timeIndex, fixLeap);

        // 此处获取到的是索引，下标是从0开始的，所以需要加1
//      int{ zuoIndex, youIndex  } =getZuoYouIndex(monthIndex + 1);
//      int{ changIndex, quIndex } =getChangQuIndex(timeIndex);
        Integer[] zuoYouList = getZuoYouIndex(monthIndex + 1);
        Integer[] changQuList = getChangQuIndex(timeIndex);

        int dayIndex = timeIndex >= 12 ? lunarDay : lunarDay - 1;
        int santaiIndex = fixIndex((zuoYouList[0] + dayIndex) % 12, null);
        int bazuoIndex = fixIndex((zuoYouList[1] - dayIndex) % 12, null);
        int enguangIndex = fixIndex(((changQuList[0] + dayIndex) % 12) - 1, null);
        int tianguiIndex = fixIndex(((changQuList[1] + dayIndex) % 12) - 1, null);

        return new Integer[]{santaiIndex, bazuoIndex, enguangIndex, tianguiIndex};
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
     * @param lunarByDay 阳历日期
     * @param timeIndex  时辰序号
     * @param fixLeap    是否修复闰月，假如当月不是闰月则不生效
     * @returns
     */
    public Integer[] getMonthlyStarIndex(Lunar lunarByDay,
                                         Integer timeIndex,
                                         boolean fixLeap) {
        int monthIndex = fixLunarMonthIndex(lunarByDay, timeIndex, fixLeap);

        ZwEarthlyBranchEnum[] jieshenTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.shenEarthly, ZwEarthlyBranchEnum.xuEarthly, ZwEarthlyBranchEnum.ziEarthly, ZwEarthlyBranchEnum.yinEarthly,
                ZwEarthlyBranchEnum.chenEarthly, ZwEarthlyBranchEnum.wuEarthly};

        int jieshenIndex = fixIndex(
                fixIndex(jieshenTmp[(int) Math.floor(monthIndex / 2)].getSort() - 2, null), null
        );
        int tianyaoIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.chouEarthly.getSort() - 2, null) + monthIndex, null);
        int tianxingIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.youEarthly.getSort() - 2, null) + monthIndex, null);

        ZwEarthlyBranchEnum[] yinshaTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.yinEarthly, ZwEarthlyBranchEnum.ziEarthly, ZwEarthlyBranchEnum.xuEarthly, ZwEarthlyBranchEnum.shenEarthly,
                ZwEarthlyBranchEnum.wuEarthly, ZwEarthlyBranchEnum.chenEarthly};
        int yinshaIndex = fixIndex(
                fixIndex(yinshaTmp[monthIndex % 6].getSort() - 2, null), null
        );

        ZwEarthlyBranchEnum[] tianyueTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.xuEarthly, ZwEarthlyBranchEnum.siEarthly, ZwEarthlyBranchEnum.chenEarthly, ZwEarthlyBranchEnum.yinEarthly,
                ZwEarthlyBranchEnum.weiEarthly, ZwEarthlyBranchEnum.maoEarthly, ZwEarthlyBranchEnum.haiEarthly, ZwEarthlyBranchEnum.weiEarthly,
                ZwEarthlyBranchEnum.yinEarthly, ZwEarthlyBranchEnum.wuEarthly, ZwEarthlyBranchEnum.xuEarthly, ZwEarthlyBranchEnum.yinEarthly};
        int tianyueIndex = fixIndex(
                fixIndex(tianyueTmp[monthIndex].getSort() - 2, null), null
        );

        ZwEarthlyBranchEnum[] tianwuTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.siEarthly, ZwEarthlyBranchEnum.shenEarthly, ZwEarthlyBranchEnum.yinEarthly, ZwEarthlyBranchEnum.haiEarthly};
        int tianwuIndex = fixIndex(fixIndex(tianwuTmp[monthIndex % 4].getSort() - 2, null), null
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
     * 获取时系星耀索引，包括台辅，封诰
     *
     * @param timeIndex 时辰序号【0～12】
     * @returns 台辅，封诰索引
     */
    public Integer[] getTimelyStarIndex(Integer timeIndex) {
        int taifuIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.wuEarthly.getSort() - 2, null) + fixIndex(timeIndex, null), null);
        int fenggaoIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.yinEarthly.getSort() - 2, null) + fixIndex(timeIndex, null), null);

        return new Integer[]{taifuIndex, fenggaoIndex};
    }

    /**
     * 获取年系星的索引，包括
     * 咸池，华盖，孤辰，寡宿, 天厨，破碎，天才，天寿，蜚蠊, 龙池，凤阁，天哭，天虚，
     *
     * @param lunarByDay 阳历日期
     * @param timeIndex  时辰序号
     * @param gender     性别
     * @param fixLeap    是否修复闰月，假如当月不是闰月则不生效
     */
    public Integer[] getYearlyStarIndex(Lunar lunarByDay,
                                        Lunar lunarByTime,
                                        ZwHeavenlyStemEnum yearStemEnum,
                                        ZwEarthlyBranchEnum yearBranchEnum,
                                        Integer timeIndex,
                                        boolean fixLeap,
                                        String gender) {
        ZwSoulAndBodyDto soulAndBodyList = getSoulAndBody(lunarByDay, lunarByTime, yearStemEnum, yearBranchEnum, timeIndex, fixLeap, null, null);
        int soulIndex = soulAndBodyList.getSoulIndex();
        int bodyIndex = soulAndBodyList.getBodyIndex();

        Integer[] huagaiXianchiList = getHuagaiXianchiIndex(yearBranchEnum);
        Integer[] guGuaList = getGuGuaIndex(yearBranchEnum);
        int huagaiIndex = huagaiXianchiList[0];
        int xianchiIndex = huagaiXianchiList[1];
        int guchenIndex = guGuaList[0];
        int guasuIndex = guGuaList[1];

        //'si', 'woo', 'zi', 'si', 'woo', 'shen', 'yin', 'woo', 'you', 'hai'
        ZwEarthlyBranchEnum[] tianchuTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.siEarthly, ZwEarthlyBranchEnum.wuEarthly, ZwEarthlyBranchEnum.ziEarthly, ZwEarthlyBranchEnum.siEarthly,
                ZwEarthlyBranchEnum.wuEarthly, ZwEarthlyBranchEnum.shenEarthly, ZwEarthlyBranchEnum.yinEarthly, ZwEarthlyBranchEnum.wuEarthly,
                ZwEarthlyBranchEnum.youEarthly, ZwEarthlyBranchEnum.haiEarthly};

        int tiancaiIndex = fixIndex(soulIndex + yearBranchEnum.getSort(), null);
        int tianshouIndex = fixIndex(bodyIndex + yearBranchEnum.getSort(), null);
        int tianchuIndex = fixIndex(tianchuTmp[yearStemEnum.getSort()].getSort() - 2, null);
        int posuiIndex = fixIndex(new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.siEarthly, ZwEarthlyBranchEnum.chouEarthly, ZwEarthlyBranchEnum.youEarthly}[yearBranchEnum.getSort() % 3].getSort() - 2, null);

        //"shen", "you", "xu", "si", "woo", "wei", "yin", "mao", "chen", "hai", "zi", "chou"
        ZwEarthlyBranchEnum[] feilianTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.shenEarthly, ZwEarthlyBranchEnum.youEarthly, ZwEarthlyBranchEnum.xuEarthly, ZwEarthlyBranchEnum.siEarthly,
                ZwEarthlyBranchEnum.wuEarthly, ZwEarthlyBranchEnum.weiEarthly, ZwEarthlyBranchEnum.yinEarthly, ZwEarthlyBranchEnum.maoEarthly,
                ZwEarthlyBranchEnum.chenEarthly, ZwEarthlyBranchEnum.haiEarthly, ZwEarthlyBranchEnum.ziEarthly, ZwEarthlyBranchEnum.chouEarthly};
        int feilianIndex = fixIndex(feilianTmp[yearBranchEnum.getSort()].getSort() - 2, null);
        int longchiIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.chenEarthly.getSort() - 2, null) + yearBranchEnum.getSort(), null);
        int fenggeIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.xuEarthly.getSort() - 2, null) - yearBranchEnum.getSort(), null);
        int tiankuIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.wuEarthly.getSort() - 2, null) - yearBranchEnum.getSort(), null);
        int tianxuIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.wuEarthly.getSort() - 2, null) + yearBranchEnum.getSort(), null);

        ZwEarthlyBranchEnum[] tianguanTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.weiEarthly, ZwEarthlyBranchEnum.chenEarthly, ZwEarthlyBranchEnum.siEarthly, ZwEarthlyBranchEnum.yinEarthly,
                ZwEarthlyBranchEnum.maoEarthly, ZwEarthlyBranchEnum.youEarthly, ZwEarthlyBranchEnum.haiEarthly, ZwEarthlyBranchEnum.youEarthly,
                ZwEarthlyBranchEnum.xuEarthly, ZwEarthlyBranchEnum.wuEarthly};
        int tianguanIndex = fixIndex(tianguanTmp[yearStemEnum.getSort()].getSort() - 2, null);

        ZwEarthlyBranchEnum[] tianfuTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.youEarthly, ZwEarthlyBranchEnum.shenEarthly, ZwEarthlyBranchEnum.ziEarthly, ZwEarthlyBranchEnum.haiEarthly,
                ZwEarthlyBranchEnum.maoEarthly, ZwEarthlyBranchEnum.yinEarthly, ZwEarthlyBranchEnum.wuEarthly, ZwEarthlyBranchEnum.siEarthly,
                ZwEarthlyBranchEnum.wuEarthly, ZwEarthlyBranchEnum.siEarthly};
        int tianfuIndex = fixIndex(tianfuTmp[yearStemEnum.getSort()].getSort() - 2, null);
        int tiandeIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.youEarthly.getSort() - 2, null) + yearBranchEnum.getSort(), null);
        int yuedeIndex = fixIndex(fixIndex(ZwEarthlyBranchEnum.siEarthly.getSort() - 2, null) + yearBranchEnum.getSort(), null);
        int tiankongIndex = fixIndex(fixIndex(yearBranchEnum.getSort() - 2, null) + 1, null);

        ZwEarthlyBranchEnum[] jieluTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.shenEarthly, ZwEarthlyBranchEnum.wuEarthly, ZwEarthlyBranchEnum.chenEarthly, ZwEarthlyBranchEnum.yinEarthly,
                ZwEarthlyBranchEnum.ziEarthly};
        int jieluIndex = fixIndex(
                fixIndex(jieluTmp[yearStemEnum.getSort() % 5].getSort() - 2, null), null
        );

        ZwEarthlyBranchEnum[] kongwangTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.youEarthly, ZwEarthlyBranchEnum.weiEarthly, ZwEarthlyBranchEnum.siEarthly, ZwEarthlyBranchEnum.maoEarthly,
                ZwEarthlyBranchEnum.chouEarthly};
        int kongwangIndex = fixIndex(
                fixIndex(kongwangTmp[yearStemEnum.getSort() % 5].getSort() - 2, null), null
        );
        int xunkongIndex = fixIndex(fixIndex(yearBranchEnum.getSort() - 2, null) + ZwHeavenlyStemEnum.guiHeavenly.getSort() - yearStemEnum.getSort() + 1, null);

        // 判断命主出生年年支阴阳属性，如果结果为 0 则为阳，否则为阴
        int yinyang = yearBranchEnum.getSort() % 2;

        if (yinyang != xunkongIndex % 2) {
            // 若命主出生年支阴阳属性与初始旬空宫位的阴阳属性不同，则+1
            xunkongIndex = fixIndex(xunkongIndex + 1, null);
        }

        // 中州派没有截路空亡，只有一颗截空星
        // 生年阳干在阳宫，阴干在阴宫
        int jiekongIndex = yinyang == 0 ? jieluIndex : kongwangIndex;

        int jieshaAdjIndex = ZwCommonUtils.getJieshaAdjIndex(yearBranchEnum.getCode());

        ZwEarthlyBranchEnum[] nianjieTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.xuEarthly, ZwEarthlyBranchEnum.youEarthly, ZwEarthlyBranchEnum.shenEarthly, ZwEarthlyBranchEnum.weiEarthly,
                ZwEarthlyBranchEnum.wuEarthly, ZwEarthlyBranchEnum.siEarthly, ZwEarthlyBranchEnum.chenEarthly, ZwEarthlyBranchEnum.maoEarthly,
                ZwEarthlyBranchEnum.yinEarthly, ZwEarthlyBranchEnum.chouEarthly, ZwEarthlyBranchEnum.ziEarthly, ZwEarthlyBranchEnum.haiEarthly};
        int nianjieIndex = fixIndex(
                fixIndex(nianjieTmp[yearBranchEnum.getSort()].getSort() - 2, null), null
        );

        ZwEarthlyBranchEnum[] dahaoAdjTmp = new ZwEarthlyBranchEnum[]{
                ZwEarthlyBranchEnum.weiEarthly, ZwEarthlyBranchEnum.wuEarthly, ZwEarthlyBranchEnum.youEarthly, ZwEarthlyBranchEnum.shenEarthly,
                ZwEarthlyBranchEnum.haiEarthly, ZwEarthlyBranchEnum.xuEarthly, ZwEarthlyBranchEnum.chouEarthly, ZwEarthlyBranchEnum.ziEarthly,
                ZwEarthlyBranchEnum.maoEarthly, ZwEarthlyBranchEnum.yinEarthly, ZwEarthlyBranchEnum.siEarthly, ZwEarthlyBranchEnum.chenEarthly};
        int dahaoAdjIndex = fixIndex(dahaoAdjTmp[yearBranchEnum.getSort()].getSort() - 2, null);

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
     * 安孤辰寡宿
     * - 寅卯辰年安巳丑
     * - 巳午未年安申辰
     * - 申酉戍年安亥未
     * - 亥子丑年安寅戍。
     *
     * @param earthlyBranchEnum 地支
     * @returns 孤辰、寡宿索引
     */
    public Integer[] getGuGuaIndex(ZwEarthlyBranchEnum earthlyBranchEnum) {
        int guIdx = -1;
        int guaIdx = -1;
        String earthlyBranch = earthlyBranchEnum.getCode();

        switch (earthlyBranch) {
            case "yinEarthly":
            case "maoEarthly":
            case "chenEarthly": {
                guIdx = fixIndex(ZwEarthlyBranchEnum.siEarthly.getSort() - 2, null);
                guaIdx = fixIndex(ZwEarthlyBranchEnum.chouEarthly.getSort() - 2, null);
                break;
            }
            case "siEarthly":
            case "wuEarthly":
            case "weiEarthly": {
                guIdx = fixIndex(ZwEarthlyBranchEnum.shenEarthly.getSort() - 2, null);
                guaIdx = fixIndex(ZwEarthlyBranchEnum.chenEarthly.getSort() - 2, null);
                break;
            }
            case "shenEarthly":
            case "youEarthly":
            case "xuEarthly": {
                guIdx = fixIndex(ZwEarthlyBranchEnum.haiEarthly.getSort() - 2, null);
                guaIdx = fixIndex(ZwEarthlyBranchEnum.weiEarthly.getSort() - 2, null);
                break;
            }
            case "haiEarthly":
            case "ziEarthly":
            case "chouEarthly": {
                guIdx = fixIndex(ZwEarthlyBranchEnum.yinEarthly.getSort() - 2, null);
                guaIdx = fixIndex(ZwEarthlyBranchEnum.xuEarthly.getSort() - 2, null);
                break;
            }
        }
// guchenIndex: fixIndex(guIdx),
//                guasuIndex: fixIndex(guaIdx),
        return new Integer[]{fixIndex(guIdx, null), fixIndex(guaIdx, null)};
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
     * @param earthlyBranchEnum 地支
     * @returns 华盖、咸池索引
     */
    public Integer[] getHuagaiXianchiIndex(ZwEarthlyBranchEnum earthlyBranchEnum) {
        int hgIdx = -1;
        int xcIdx = -1;

        switch (earthlyBranchEnum.getCode()) {
            case "yinEarthly":
            case "wuEarthly":
            case "xuEarthly": {
                hgIdx = fixIndex(ZwEarthlyBranchEnum.xuEarthly.getSort() - 2, null);
                xcIdx = fixIndex(ZwEarthlyBranchEnum.maoEarthly.getSort() - 2, null);
                break;
            }
            case "shenEarthly":
            case "ziEarthly":
            case "chenEarthly": {
                hgIdx = fixIndex(ZwEarthlyBranchEnum.chenEarthly.getSort() - 2, null);
                xcIdx = fixIndex(ZwEarthlyBranchEnum.youEarthly.getSort() - 2, null);
                break;
            }
            case "siEarthly":
            case "youEarthly":
            case "chouEarthly": {
                hgIdx = fixIndex(ZwEarthlyBranchEnum.chouEarthly.getSort() - 2, null);
                xcIdx = fixIndex(ZwEarthlyBranchEnum.wuEarthly.getSort() - 2, null);
                break;
            }
            case "haiEarthly":
            case "weiEarthly":
            case "maoEarthly": {
                hgIdx = fixIndex(ZwEarthlyBranchEnum.weiEarthly.getSort() - 2, null);
                xcIdx = fixIndex(ZwEarthlyBranchEnum.ziEarthly.getSort() - 2, null);
                break;
            }
        }

        //  huagaiIndex: fixIndex(hgIdx),
        //                xianchiIndex: fixIndex(xcIdx),
        return new Integer[]{fixIndex(hgIdx, null), fixIndex(xcIdx, null)};
    }

    /**
     * 长生12神。
     * <p>
     * 阳男阴女顺行，阴男阳女逆行，安长生、沐浴、冠带、临官、帝旺、衰、病、死、墓、绝 、胎、养。
     *
     * @param {AstrolabeParam} param 通用排盘参数
     * @returns 长生12神从寅宫开始的顺序
     */
    public String[] getchangsheng12(Lunar lunarByDay,
                                    Lunar lunarByTime,
                                    ZwHeavenlyStemEnum heavenlyStemEnum,
                                    ZwEarthlyBranchEnum earthlyBranchEnum,
                                    Integer timeIndex,
                                    boolean fixLeap,
                                    String gender
    ) {
        String[] changsheng12 = new String[12];
        String yingyang = Objects.equals(gender, "男") ? "阳" : "阴";

        // 获取命宫干支，需要通过命宫干支计算五行局
        ZwSoulAndBodyDto soulList = getSoulAndBody(lunarByDay, lunarByTime, heavenlyStemEnum, earthlyBranchEnum, timeIndex, fixLeap, null, null);

        // 获取五行局，通过五行局获取起运年龄
        ZwFiveElementsEnum fiveElementClass = getFiveElementsClass(soulList.getHeavenlyStemOfSoul(), soulList.getEarthlyBranchOfSoul());
        // 长生12神顺序 StarKey
        String[] stars = new String[]{"changsheng", "muyu", "guandai", "linguan", "diwang", "shuai", "bing", "si", "mu", "jue", "tai", "yang"};
        Integer startIdx = getChangesheng12StartIndex(fiveElementClass);

        for (int i = 0; i < stars.length; i++) {
            int idx = 0;
            if (Objects.equals(yingyang, earthlyBranchEnum.getYinYang())) {
                idx = fixIndex(i + startIdx, null);
            } else {
                idx = fixIndex(startIdx - i, null);
            }
            changsheng12[idx] = ZwConstants.zeCodeToName.get(stars[i]);
        }
        return changsheng12;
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
     * @param fiveElementClass 五行局
     * @returns 长生12神开始的索引
     */
    public Integer getChangesheng12StartIndex(ZwFiveElementsEnum fiveElementClass) {

        int startIdx = 0;
        if (fiveElementClass != null) {
            switch (fiveElementClass.getCode()) {
                case 2:
                case 5: {
                    startIdx = fixIndex(ZwEarthlyBranchEnum.shenEarthly.getSort() - 2, null);
                    break;
                }
                case 3: {
                    startIdx = fixIndex(ZwEarthlyBranchEnum.haiEarthly.getSort() - 2, null);
                    break;
                }
                case 4: {
                    startIdx = fixIndex(ZwEarthlyBranchEnum.siEarthly.getSort() - 2, null);
                    break;
                }
                case 6: {
                    startIdx = fixIndex(ZwEarthlyBranchEnum.yinEarthly.getSort() - 2, null);
                    break;
                }
            }
        }
        return startIdx;
    }

    /**
     * 博士12神。
     * <p>
     * 从禄存起，阳男阴女顺行，阴男阳女逆行。安博士、力士、青龙、小耗、将军、奏书、飞廉、喜神、病符、大耗、伏兵、官府。
     *
     * @param heavenlyStemEnum 阳历日期字符串
     * @param gender           性别【男｜女】 GenderName
     * @returns 博士12神从寅宫开始的顺序 StarName[]
     */
    public String[] getBoShi12(ZwHeavenlyStemEnum heavenlyStemEnum, ZwEarthlyBranchEnum earthlyBranchEnum, String gender) {

        String yingyang = Objects.equals(gender, "男") ? "阳" : "阴";
        // 博士12神的顺序StarKey[]
        String[] stars = new String[]{"boshi", "lishi", "qinglong", "xiaohao", "jiangjun", "zhoushu", "faylian", "xishen", "bingfu", "dahao", "fubing", "guanfu"};
        Integer[] luIndexList = getLuYangTuoMaIndex(heavenlyStemEnum, earthlyBranchEnum);
        int luIndex = luIndexList[0];
        //StarName[]
        String[] boshi12 = new String[12];

        for (int i = 0; i < stars.length; i++) {
            // 阳男阴女顺行，阴男阳女逆部
            int idx = fixIndex(Objects.equals(yingyang, earthlyBranchEnum.getYinYang()) ? luIndex + i : luIndex - i, null
            );
            boshi12[idx] = ZwConstants.zeCodeToName.get(stars[i]);
        }
        return boshi12;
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
    public Map<String, Object> getHoroscope(Lunar lunarByDay,
                                            Lunar lunarByTime,
                                            ZwHeavenlyStemEnum heavenlyStemEnum,
                                            ZwEarthlyBranchEnum earthlyBranchEnum,
                                            Integer timeIndex, boolean fixLeap, String gender) {
        Map<String, Object> res = new HashMap<>();
        String yingyang = Objects.equals(gender, "男") ? "阳" : "阴";
        // 获取命宫干支，需要通过命宫干支计算五行局
        ZwSoulAndBodyDto soulList = getSoulAndBody(lunarByDay, lunarByTime, heavenlyStemEnum, earthlyBranchEnum, timeIndex, fixLeap, null, null);
        int soulIndex = soulList.getSoulIndex();

        // 获取五行局，通过五行局获取起运年龄
        ZwFiveElementsEnum fiveElementsClass = getFiveElementsClass(soulList.getHeavenlyStemOfSoul(), soulList.getEarthlyBranchOfSoul());

        // 用五虎遁获取大限起始天干
        String startHeavenlyStem = ZwConstants.TIGER_RULE.get(heavenlyStemEnum.getCode());

        List<ZwEntity.Decadal> decadals = new ArrayList<>();
        List<List<Integer>> ages = new ArrayList<>();

        for (int i = 0; i < 16; i++) {
            decadals.add(null);
        }
        for (int i = 0; i < 16; i++) {
            ages.add(null);
        }

        for (int i = 0; i < 12; i++) {
            int idx = Objects.equals(yingyang, earthlyBranchEnum.getYinYang())
                    ? fixIndex(soulIndex + i, null) : fixIndex(soulIndex - i, null);
            int start = fiveElementsClass.getCode() + 10 * i;
            int heavenlyStemIndex = fixIndex(ZwConstants.HEAVENLY_STEMS_LIST.indexOf(startHeavenlyStem) + idx, 10);
            int earthlyBranchIndex = fixIndex(ZwConstants.EARTHLY_BRANCHES_LIST.indexOf("yinEarthly") + idx, null);

            decadals.set(idx, new ZwEntity.Decadal(new Integer[]{start, start + 9},
                    ZwConstants.zeCodeToName.get(ZwConstants.HEAVENLY_STEMS[heavenlyStemIndex]),
                    ZwConstants.zeCodeToName.get(ZwConstants.EARTHLY_BRANCHES[earthlyBranchIndex])));

        }

        int ageIdx = getAgeIndex(earthlyBranchEnum);
        for (int i = 0; i < 12; i++) {
            List<Integer> age = new ArrayList<>();
            for (int j = 0; j < 10; j++) {
                age.add(12 * j + i + 1);
            }
            int idx = Objects.equals(gender, "男") ? fixIndex(ageIdx + i, null) : fixIndex(ageIdx - i, null);
            ages.set(idx, age);
        }

        res.put("decadals", decadals);
        res.put("ages", ages);
        return res;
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
    public Integer getAgeIndex(ZwEarthlyBranchEnum earthlyBranchEnum) {

        int ageIdx = -1;
        String earthlyBranch = earthlyBranchEnum.getCode();

        if (Arrays.asList("yinEarthly", "wuEarthly", "xuEarthly").contains(earthlyBranch)) {
            ageIdx = fixIndex(ZwEarthlyBranchEnum.chouEarthly.getSort() - 2, null);
        } else if (Arrays.asList("shenEarthly", "ziEarthly", "chenEarthly").contains(earthlyBranch)) {
            ageIdx = fixIndex(ZwEarthlyBranchEnum.xuEarthly.getSort() - 2, null);
        } else if (Arrays.asList("siEarthly", "youEarthly", "chouEarthly").contains(earthlyBranch)) {
            ageIdx = fixIndex(ZwEarthlyBranchEnum.weiEarthly.getSort() - 2, null);
        } else if (Arrays.asList("haiEarthly", "maoEarthly", "weiEarthly").contains(earthlyBranch)) {
            ageIdx = fixIndex(ZwEarthlyBranchEnum.chouEarthly.getSort() - 2, null);
        }
        return ageIdx;
    }


    public static void main(String[] args) throws Exception {
        ZwService zwService = new ZwService();


//        int year = 1960, month = 1, day = 1;
//        for (; year < 2026; ) {
//            if (month > 12) {
//                month = 1;
//                year++;
//            }
//            String data = year + "-" + String.format("%02d", month) + "-15";
////            ZwRequest zwRequest = new ZwRequest(data, 1, "男", "");
////            ZwResponse zwResponse = zwService.bySolar(zwRequest);
////            System.out.println(data + " : 成功");
//            Lunar lunarTmp = Lunar.fromDate(DateUtils.parseDate(data));
//            System.out.println(data+" : " + lunarTmp.getMonth() + " , " + lunarTmp.getDay() + " , " + lunarTmp.getSolar().isLeapYear()
//                    +" , "+ lunarTmp.getSolar().getMonth() + " , " + lunarTmp.getSolar().getDay() + " , " );
//            month++;
//        }


        ZwRequest zwRequest = new ZwRequest("1986-06-17", 8, "男", "");

        LocalDateTime lunarDate = LocalDateTime.parse("1986-06-17 00:00:00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println(lunarDate.getYear() + " " + lunarDate.getMonthValue() + " " + lunarDate.getDayOfMonth());


        Lunar lunarTime = Lunar.fromYmdHms(lunarDate.getYear(), lunarDate.getMonthValue(), lunarDate.getDayOfMonth(), 15, 30, 0);

        System.out.println("=====带time");
        System.out.println("luar: " + lunarTime.getYear() + " " + lunarTime.getMonth() + " " + lunarTime.getDay());
        System.out.println("toString: " + lunarTime.toString());
        System.out.println("translateChineseDate: " + ZwCommonUtils.translateChineseDate(lunarTime, lunarTime, zwRequest.getTimeIndex()));
        System.out.println("getYearShengXiao: " + lunarTime.getYearShengXiao());
        System.out.println("getConstellation: " + zwService.getConstellation(lunarTime.getSolar()));
        System.out.println("getYearInGanZhi: " + lunarTime.getYearInGanZhi());
        System.out.println("getYearInGanZhiByLiChun: " + lunarTime.getYearInGanZhiByLiChun());
        System.out.println("getYearInGanZhiExact: " + lunarTime.getYearInGanZhiExact());

        System.out.println("lunarTime : " + lunarTime.getMonth() + " , " + lunarTime.getDay() + " , " + lunarTime.getSolar().isLeapYear()
                + " , " + lunarTime.getSolar().getMonth() + " , " + lunarTime.getSolar().getDay() + " , ");

//        Lunar lunar = new Lunar(Solar.fromYmdHms(1986, 6, 17, 0, 0, 0));
        Lunar lunar = new Lunar(Solar.fromDate(DateUtils.parseDate(zwRequest.getSolarDate())));
//        Lunar.fromDate(DateUtils.parseDate(zwRequest.getSolarDate()));
        System.out.println("=====不带time");
        System.out.println("luar: " + lunar.getYear() + " " + lunar.getMonth() + " " + lunar.getDay());
        System.out.println("toString: " + lunar.toString());
        System.out.println("translateChineseDate: " + ZwCommonUtils.translateChineseDate(lunar, lunarTime, zwRequest.getTimeIndex()));
        System.out.println("getYearShengXiao: " + lunar.getYearShengXiao());
        System.out.println("getConstellation: " + zwService.getConstellation(lunar.getSolar()));
        System.out.println("getYearInGanZhi: " + lunar.getYearInGanZhi());
        System.out.println("getYearInGanZhiByLiChun: " + lunar.getYearInGanZhiByLiChun());
        System.out.println("getYearInGanZhiExact: " + lunar.getYearInGanZhiExact());

        System.out.println("lunar : " + lunar.getMonth() + " , " + lunar.getDay() + " , " + lunar.getSolar().isLeapYear()
                + " , " + lunar.getSolar().getMonth() + " , " + lunar.getSolar().getDay() + " , ");
//
        System.out.println("-------------------");

        //获取年的天干
        ZwHeavenlyStemEnum yearStemEnum = ZwHeavenlyStemEnum.getEnumByName(lunar.getYearGanExact());
        if (yearStemEnum == null) {
            throw new ServiceException("时间读取天干失败");
        }
        System.out.println("yearStemEnum = " + yearStemEnum);
        //获取年的地支
        ZwEarthlyBranchEnum yearBranchEnum = ZwEarthlyBranchEnum.getEnumByName(lunar.getYearZhiExact());
        if (yearBranchEnum == null) {
            throw new ServiceException("时间读取地支失败");
        }
        System.out.println("yearBranchEnum = " + yearBranchEnum);

        ZwSoulAndBodyDto soulList = zwService.getSoulAndBody(lunar, lunarTime, yearStemEnum, yearBranchEnum, zwRequest.getTimeIndex(), true, null, null);
        System.out.println("getStartIndex :" + JSON.toJSONString(soulList));


        Integer[] getStartIndex = zwService.getStartIndex(lunar, lunarTime, yearStemEnum, yearBranchEnum, zwRequest.getTimeIndex(), true, null, null);

        System.out.println("getStartIndex :" + Arrays.asList(getStartIndex));

        List<List<ZwEntity.Star>> zwSoulAndBodyDto = zwService.getMajorStar(lunar, lunarTime, yearStemEnum, yearBranchEnum, zwRequest.getTimeIndex(), true, null, null);
        System.out.println("getMajorStar :");
        zwSoulAndBodyDto.forEach(s -> {
            System.out.println("==== : " + JSON.toJSONString(s));
        });


        List<List<ZwEntity.Star>> getMinorStar = zwService.getMinorStar(lunar, yearStemEnum, yearBranchEnum, zwRequest.getTimeIndex(), true);

        System.out.println("getMinorStar :");
        getMinorStar.forEach(s -> {
            System.out.println("==== : " + JSON.toJSONString(s));
        });


        List<List<ZwEntity.Star>> getAdjectiveStar = zwService.getAdjectiveStar(lunar, lunarTime, yearStemEnum, yearBranchEnum, zwRequest.getTimeIndex(), true, "男");

        System.out.println("getAdjectiveStar :");
        getAdjectiveStar.forEach(s -> {
            System.out.println("==== : " + JSON.toJSONString(s));
        });

        int monthIndex = zwService.fixLunarMonthIndex(lunar, zwRequest.getTimeIndex(), true);
        System.out.println("monthIndex = " + monthIndex);

        Integer[] zuoYouList = zwService.getZuoYouIndex(monthIndex + 1);
        Integer[] changQuList = zwService.getChangQuIndex(zwRequest.getTimeIndex());
        Integer[] kuiYueList = zwService.getKuiYueIndex(yearStemEnum);
        Integer[] hoLingList = zwService.getHuoLingIndex(yearBranchEnum, zwRequest.getTimeIndex());
        Integer[] kongJieList = zwService.getKongJieIndex(zwRequest.getTimeIndex());
        Integer[] luYangTuoList = zwService.getLuYangTuoMaIndex(yearStemEnum, yearBranchEnum);
        System.out.println("zuoYouList = " + Arrays.asList(zuoYouList));
        System.out.println("changQuList = " + Arrays.asList(changQuList));
        System.out.println("kuiYueList = " + Arrays.asList(kuiYueList));
        System.out.println("hoLingList = " + Arrays.asList(hoLingList));
        System.out.println("kongJieList = " + Arrays.asList(kongJieList));
        System.out.println("luYangTuoList = " + Arrays.asList(luYangTuoList));

        Integer[] yearlyIndex = zwService.getYearlyStarIndex(lunar, lunarTime, yearStemEnum, yearBranchEnum, zwRequest.getTimeIndex(), true, "男");
        Integer[] monthlyIndex = zwService.getMonthlyStarIndex(lunar, zwRequest.getTimeIndex(), true);
        Integer[] dailyIndex = zwService.getDailyStarIndex(lunar, zwRequest.getTimeIndex(), true);
        Integer[] timelyIndex = zwService.getTimelyStarIndex(zwRequest.getTimeIndex());
        Integer[] luanXiList = zwService.getLuanXiIndex(yearBranchEnum);
        String[] suiqian12 = zwService.getYearly12(yearBranchEnum)[0];
        System.out.println("yearlyIndex = " + Arrays.asList(yearlyIndex));
        System.out.println("monthlyIndex = " + Arrays.asList(monthlyIndex));
        System.out.println("dailyIndex = " + Arrays.asList(dailyIndex));
        System.out.println("timelyIndex = " + Arrays.asList(timelyIndex));
        System.out.println("luanXiList = " + Arrays.asList(luanXiList));
        System.out.println("suiqian12 = " + Arrays.asList(suiqian12));


    }

    public String getConstellation(Solar solar) {
        int month = solar.getMonth();
        int day = solar.getDay();

        if ((month == 3 && day >= 21) || (month == 4 && day <= 19)) return "白羊座";
        if ((month == 4 && day >= 20) || (month == 5 && day <= 20)) return "金牛座";
        if ((month == 5 && day >= 21) || (month == 6 && day <= 21)) return "双子座";
        if ((month == 6 && day >= 22) || (month == 7 && day <= 22)) return "巨蟹座";
        if ((month == 7 && day >= 23) || (month == 8 && day <= 22)) return "狮子座";
        if ((month == 8 && day >= 23) || (month == 9 && day <= 22)) return "处女座";
        if ((month == 9 && day >= 23) || (month == 10 && day <= 23)) return "天秤座";
        if ((month == 10 && day >= 24) || (month == 11 && day <= 22)) return "天蝎座";
        if ((month == 11 && day >= 23) || (month == 12 && day <= 21)) return "射手座";
        if ((month == 12 && day >= 22) || (month == 1 && day <= 19)) return "摩羯座";
        if ((month == 1 && day >= 20) || (month == 2 && day <= 18)) return "水瓶座";
        if ((month == 2 && day >= 19) || (month == 3 && day <= 20)) return "双鱼座";
        return "未知";
    }


}
