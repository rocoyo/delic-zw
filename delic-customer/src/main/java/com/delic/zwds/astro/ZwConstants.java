package com.delic.zwds.astro;

import java.util.*;

/**
 * @Description
 **/
public class ZwConstants {

    /**
     * 支持的语言
     */
    public static final List<String> LANGUAGES = new ArrayList<String>() {{
        add("en-US");
        add("ja-JP");
        add("ko-KR");
        add("zh-CN");
        add("zh-TW");
        add("vi-VN");
    }};

    /**
     * 十天干
     */
    public static final String[] HEAVENLY_STEMS = new String[]{
            "jiaHeavenly",
            "yiHeavenly",
            "bingHeavenly",
            "dingHeavenly",
            "wuHeavenly",
            "jiHeavenly",
            "gengHeavenly",
            "xinHeavenly",
            "renHeavenly",
            "guiHeavenly"
    };
    public static final List<String> HEAVENLY_STEMS_LIST = new ArrayList<String>() {
        {
            add("jiaHeavenly");
            add("yiHeavenly");
            add("bingHeavenly");
            add("dingHeavenly");
            add("wuHeavenly");
            add("jiHeavenly");
            add("gengHeavenly");
            add("xinHeavenly");
            add("renHeavenly");
            add("guiHeavenly");
        }

    };

    public static final Map<String, String> HEAVENLY_STEMS_NAME_MAP = new HashMap<String, String>() {
        {
            put("甲", "jiaHeavenly");
            put("乙", "yiHeavenly");
            put("丙", "bingHeavenly");
            put("丁", "dingHeavenly");
            put("戊", "wuHeavenly");
            put("己", "jiHeavenly");
            put("庚", "gengHeavenly");
            put("辛", "xinHeavenly");
            put("壬", "renHeavenly");
            put("癸", "guiHeavenly");
        }
    };

    /**
     * 十二地支
     */
    public static final String[] EARTHLY_BRANCHES = new String[]{
            "ziEarthly",
            "chouEarthly",
            "yinEarthly",
            "maoEarthly",
            "chenEarthly",
            "siEarthly",
            "wuEarthly",
            "weiEarthly",
            "shenEarthly",
            "youEarthly",
            "xuEarthly",
            "haiEarthly"
    };
    public static final List<String> EARTHLY_BRANCHES_LIST = new ArrayList<String>() {{
        add("ziEarthly");
        add("chouEarthly");
        add("yinEarthly");
        add("maoEarthly");
        add("chenEarthly");
        add("siEarthly");
        add("wuEarthly");
        add("weiEarthly");
        add("shenEarthly");
        add("youEarthly");
        add("xuEarthly");
        add("haiEarthly");
    }};

    /**
     * 十二生肖（按地支顺序）
     */
    public static final String[] ZODIAC = new String[]{
            "rat",
            "ox",
            "tiger",
            "rabbit",
            "dragon",
            "snake",
            "horse",
            "sheep",
            "monkey",
            "rooster",
            "dog",
            "pig"
    };

    /**
     * 紫微斗数十二宫名称
     */
    public static final String[] PALACES = new String[]{
            "soulPalace",
            "parentsPalace",
            "spiritPalace",
            "propertyPalace",
            "careerPalace",
            "friendsPalace",
            "surfacePalace",
            "healthPalace",
            "wealthPalace",
            "childrenPalace",
            "spousePalace",
            "siblingsPalace"
    };

    public static final List<String> PALACES_LIST = new ArrayList<String>() {{
        add("soulPalace");
        add("parentsPalace");
        add("spiritPalace");
        add("propertyPalace");
        add("careerPalace");
        add("friendsPalace");
        add("surfacePalace");
        add("healthPalace");
        add("wealthPalace");
        add("childrenPalace");
        add("spousePalace");
        add("siblingsPalace");
    }};

    /**
     * 时辰, 子时分早晚。
     * * 其中 00:00-01:00 为早子时，23:00-00:00 为晚子时
     */
    public static final String[] CHINESE_TIME = new String[]{
            "earlyRatHour", // : '00:00~01:00',
            "oxHour", // : '01:00~03:00',
            "tigerHour", // : '03:00~05:00',
            "rabbitHour", // : '05:00~07:00',
            "dragonHour", // : '07:00~09:00',
            "snakeHour", // : '09:00~11:00',
            "horseHour", // : '11:00~13:00',
            "goatHour", // : '13:00~15:00',
            "monkeyHour", // : '15:00~17:00',
            "roosterHour", // : '17:00~19:00',
            "dogHour", // : '19:00~21:00',
            "pigHour", // : '21:00~23:00',
            "lateRatHour", // : '23:00~00:00',
    };

    /**
     * 时辰序号所对应的时间段，与 `CHINESE_TIME` 一一对应
     */
    public static final String[] TIME_RANGE = new String[]{
            "00:00~01:00",
            "01:00~03:00",
            "03:00~05:00",
            "05:00~07:00",
            "07:00~09:00",
            "09:00~11:00",
            "11:00~13:00",
            "13:00~15:00",
            "15:00~17:00",
            "17:00~19:00",
            "19:00~21:00",
            "21:00~23:00",
            "23:00~00:00",
    };


    /**
     * 五虎遁 从年干算月干。
     * <p>
     * “五虎遁元”年上起月法，简称 `五虎遁`。
     * 因为正月建寅，所以正月的地支为寅，寅属虎，所以叫五虎盾。
     * <p>
     * - 甲己之年丙作首
     * - 乙庚之岁戊为头
     * - 丙辛必定寻庚起
     * - 丁壬壬位顺行流
     * - 若问戊癸何方发
     * - 甲寅之上好追求
     */
    public static final Map<String, String> TIGER_RULE = new LinkedHashMap<String, String>() {{
        put("jiaHeavenly", "bingHeavenly");
        put("yiHeavenly", "wuHeavenly");
        put("bingHeavenly", "gengHeavenly");
        put("dingHeavenly", "renHeavenly");
        put("wuHeavenly", "jiaHeavenly");
        put("jiHeavenly", "bingHeavenly");
        put("gengHeavenly", "wuHeavenly");
        put("xinHeavenly", "gengHeavenly");
        put("renHeavenly", "renHeavenly");
        put("guiHeavenly", "jiaHeavenly");
    }};

    /**
     * 五鼠遁 以日干算时干。
     * <p>
     * “五鼠遁元”日上起时法，简称 `五鼠遁`。
     * 因为日支全部以“子”时打头来排列的，子为鼠，所以叫五鼠遁。
     * <p>
     * - 甲己还加甲，乙庚丙作初。
     * - 丙辛从戊起，丁壬庚子居。
     * - 戊癸起壬子，周而复始求。
     */
    public static final Map<String, String> RAT_RULE = new LinkedHashMap<String, String>() {{
        put("jiaHeavenly", "jiaHeavenly");
        put("yiHeavenly", "bingHeavenly");
        put("bingHeavenly", "wuHeavenly");
        put("dingHeavenly", "gengHeavenly");
        put("wuHeavenly", "renHeavenly");
        put("jiHeavenly", "jiaHeavenly");
        put("gengHeavenly", "bingHeavenly");
        put("xinHeavenly", "wuHeavenly");
        put("renHeavenly", "gengHeavenly");
        put("guiHeavenly", "renHeavenly");
    }};

    /**
     * 紫微斗数四化
     */
    public static final String[] MUTAGEN = new String[]{
            "sihuaLu", "sihuaQuan", "sihuaKe", "sihuaJi"
    };


    public static final Map<String, String> zeCodeToName = new HashMap<String, String>() {{
        put("miao", "庙");
        put("wang", "旺");
        put("de", "得");
        put("li", "利");
        put("ping", "平");
        put("bu", "不");
        put("xian", "陷");
        put("decadal", "大限");
        put("childhood", "童限");
        put("yearly", "流年");
        put("monthly", "流月");
        put("daily", "流日");
        put("hourly", "流时");
        put("turn", "小限");
        put("rat", "鼠");
        put("ox", "牛");
        put("tiger", "虎");
        put("rabbit", "兔");
        put("dragon", "龙");
        put("snake", "蛇");
        put("horse", "马");
        put("sheep", "羊");
        put("monkey", "猴");
        put("rooster", "鸡");
        put("dog", "狗");
        put("pig", "猪");
        put("earlyRatHour", "早子时");
        put("oxHour", "丑时");
        put("tigerHour", "寅时");
        put("rabbitHour", "卯时");
        put("dragonHour", "辰时");
        put("snakeHour", "巳时");
        put("horseHour", "午时");
        put("goatHour", "未时");
        put("monkeyHour", "申时");
        put("roosterHour", "酉时");
        put("dogHour", "戌时");
        put("pigHour", "亥时");
        put("lateRatHour", "晚子时");
        put("aries", "白羊座");
        put("taurus", "金牛座");
        put("gemini", "双子座");
        put("cancer", "巨蟹座");
        put("leo", "狮子座");
        put("virgo", "处女座");
        put("libra", "天秤座");
        put("scorpio", "天蝎座");
        put("sagittarius", "射手座");
        put("capricorn", "摩羯座");
        put("aquarius", "水瓶座");
        put("pisces", "双鱼座");
        put("ziEarthly", "子");
        put("chouEarthly", "丑");
        put("yinEarthly", "寅");
        put("maoEarthly", "卯");
        put("chenEarthly", "辰");
        put("siEarthly", "巳");
        put("wuEarthly", "午");
        put("weiEarthly", "未");
        put("shenEarthly", "申");
        put("youEarthly", "酉");
        put("xuEarthly", "戌");
        put("haiEarthly", "亥");
        put("sihuaLu", "禄");
        put("sihuaQuan", "权");
        put("sihuaKe", "科");
        put("sihuaJi", "忌");
        put("soulPalace", "命宫");
        put("bodyPalace", "身宫");
        put("siblingsPalace", "兄弟");
        put("spousePalace", "夫妻");
        put("childrenPalace", "子女");
        put("wealthPalace", "财帛");
        put("healthPalace", "疾厄");
        put("surfacePalace", "迁移");
        put("friendsPalace", "仆役");
        put("careerPalace", "官禄");
        put("propertyPalace", "田宅");
        put("spiritPalace", "福德");
        put("parentsPalace", "父母");
        put("originalPalace", "来因");
        put("ziweiMaj", "紫微");
        put("tianjiMaj", "天机");
        put("taiyangMaj", "太阳");
        put("wuquMaj", "武曲");
        put("tiantongMaj", "天同");
        put("lianzhenMaj", "廉贞");
        put("tianfuMaj", "天府");
        put("taiyinMaj", "太阴");
        put("tanlangMaj", "贪狼");
        put("jumenMaj", "巨门");
        put("tianxiangMaj", "天相");
        put("tianliangMaj", "天梁");
        put("qishaMaj", "七杀");
        put("pojunMaj", "破军");
        put("zuofuMin", "左辅");
        put("youbiMin", "右弼");
        put("wenchangMin", "文昌");
        put("wenquMin", "文曲");
        put("lucunMin", "禄存");
        put("tianmaMin", "天马");
        put("qingyangMin", "擎羊");
        put("tuoluoMin", "陀罗");
        put("huoxingMin", "火星");
        put("lingxingMin", "铃星");
        put("tiankuiMin", "天魁");
        put("tianyueMin", "天钺");
        put("dikongMin", "地空");
        put("dijieMin", "地劫");
        put("jieshaAdj", "劫杀");
        put("tiankong", "天空");
        put("tianxing", "天刑");
        put("tianyao", "天姚");
        put("jieshen", "解神");
        put("yinsha", "阴煞");
        put("tianxi", "天喜");
        put("tianguan", "天官");
        put("tianfu", "天福");
        put("tianku", "天哭");
        put("tianxu", "天虚");
        put("longchi", "龙池");
        put("fengge", "凤阁");
        put("hongluan", "红鸾");
        put("guchen", "孤辰");
        put("guasu", "寡宿");
        put("feilian", "蜚廉");
        put("posui", "破碎");
        put("taifu", "台辅");
        put("fenggao", "封诰");
        put("tianwu", "天巫");
        put("tianyue", "天月");
        put("santai", "三台");
        put("bazuo", "八座");
        put("engguang", "恩光");
        put("tiangui", "天贵");
        put("tiancai", "天才");
        put("tianshou", "天寿");
        put("jiekong", "截空");
        put("xunzhong", "旬中");
        put("xunkong", "旬空");
        put("kongwang", "空亡");
        put("jielu", "截路");
        put("yuede", "月德");
        put("tianshang", "天伤");
        put("tianshi", "天使");
        put("tianchu", "天厨");
        put("changsheng", "长生");
        put("muyu", "沐浴");
        put("guandai", "冠带");
        put("linguan", "临官");
        put("diwang", "帝旺");
        put("shuai", "衰");
        put("bing", "病");
        put("si", "死");
        put("mu", "墓");
        put("jue", "绝");
        put("tai", "胎");
        put("yang", "养");
        put("boshi", "博士");
        put("lishi", "力士");
        put("qinglong", "青龙");
        put("xiaohao", "小耗");
        put("jiangjun", "将军");
        put("zhoushu", "奏书");
        put("faylian", "飞廉");
        put("xishen", "喜神");
        put("bingfu", "病符");
        put("dahao", "大耗");
        put("suipo", "岁破");
        put("fubing", "伏兵");
        put("guanfu", "官府");
        put("suijian", "岁建");
        put("huiqi", "晦气");
        put("sangmen", "丧门");
        put("guansuo", "贯索");
        put("gwanfu", "官符");
        put("longde", "龙德");
        put("baihu", "白虎");
        put("tiande", "天德");
        put("diaoke", "吊客");
        put("jiangxing", "将星");
        put("panan", "攀鞍");
        put("suiyi", "岁驿");
        put("xiishen", "息神");
        put("huagai", "华盖");
        put("jiesha", "劫煞");
        put("zhaisha", "灾煞");
        put("tiansha", "天煞");
        put("zhibei", "指背");
        put("xianchi", "咸池");
        put("yuesha", "月煞");
        put("wangshen", "亡神");
        put("yunkui", "运魁");
        put("yunyue", "运钺");
        put("yunchang", "运昌");
        put("yunqu", "运曲");
        put("yunluan", "运鸾");
        put("yunxi", "运喜");
        put("yunlu", "运禄");
        put("yunyang", "运羊");
        put("yuntuo", "运陀");
        put("yunma", "运马");
        put("liukui", "流魁");
        put("liuyue", "流钺");
        put("liuchang", "流昌");
        put("liuqu", "流曲");
        put("liuluan", "流鸾");
        put("liuxi", "流喜");
        put("liulu", "流禄");
        put("liuyang", "流羊");
        put("liutuo", "流陀");
        put("liuma", "流马");
        put("nianjie", "年解");
        put("yuekui", "月魁");
        put("yueyue", "月钺");
        put("yuechang", "月昌");
        put("yuequ", "月曲");
        put("yueluan", "月鸾");
        put("yuexi", "月喜");
        put("yuelu", "月禄");
        put("yueyang", "月羊");
        put("yuetuo", "月陀");
        put("yuema", "月马");
        put("rikui", "日魁");
        put("riyue", "日钺");
        put("richang", "日昌");
        put("riqu", "日曲");
        put("riluan", "日鸾");
        put("rixi", "日喜");
        put("rilu", "日禄");
        put("riyang", "日羊");
        put("rituo", "日陀");
        put("rima", "日马");
        put("shikui", "时魁");
        put("shiyue", "时钺");
        put("shichang", "时昌");
        put("shiqu", "时曲");
        put("shiluan", "时鸾");
        put("shixi", "时喜");
        put("shilu", "时禄");
        put("shiyang", "时羊");
        put("shituo", "时陀");
        put("shima", "时马");
        put( "jiaHeavenly","甲");
        put( "yiHeavenly","乙");
        put( "bingHeavenly","丙");
        put( "dingHeavenly","丁");
        put( "wuHeavenly","戊");
        put( "jiHeavenly","己");
        put( "gengHeavenly","庚");
        put( "xinHeavenly","辛");
        put( "renHeavenly","壬");
        put( "guiHeavenly","癸");
    }};

    public static final Map<String, String> zeNameToCode = new HashMap<String, String>() {
        {
            put("日陀", "rituo");
            put("流禄", "liulu");
            put("巳", "siEarthly");
            put("财帛", "wealthPalace");
            put("文昌", "wenchangMin");
            put("岁破", "suipo");
            put("流马", "liuma");
            put("兔", "rabbit");
            put("狮子座", "leo");
            put("迁移", "surfacePalace");
            put("命宫", "soulPalace");
            put("天机", "tianjiMaj");
            put("铃星", "lingxingMin");
            put("时喜", "shixi");
            put("丑", "chouEarthly");
            put("天才", "tiancai");
            put("鼠", "rat");
            put("天巫", "tianwu");
            put("日昌", "richang");
            put("虎", "tiger");
            put("兄弟", "siblingsPalace");
            put("运羊", "yunyang");
            put("天蝎座", "scorpio");
            put("马", "horse");
            put("旺", "wang");
            put("忌", "sihuaJi");
            put("天喜", "tianxi");
            put("力士", "lishi");
            put("日禄", "rilu");
            put("天虚", "tianxu");
            put("病符", "bingfu");
            put("日马", "rima");
            put("亡神", "wangshen");
            put("流陀", "liutuo");
            put("息神", "xiishen");
            put("天空", "tiankong");
            put("巳时", "snakeHour");
            put("凤阁", "fengge");
            put("擎羊", "qingyangMin");
            put("小限", "turn");
            put("劫杀", "jieshaAdj");
            put("早子时", "earlyRatHour");
            put("科", "sihuaKe");
            put("不", "bu");
            put("陀罗", "tuoluoMin");
            put("天福", "tianfu");
            put("死", "si");
            put("月煞", "yuesha");
            put("龙池", "longchi");
            put("截空", "jiekong");
            put("童限", "childhood");
            put("酉", "youEarthly");
            put("戌时", "dogHour");
            put("八座", "bazuo");
            put("恩光", "engguang");
            put("衰", "shuai");
            put("病", "bing");
            put("月曲", "yuequ");
            put("福德", "spiritPalace");
            put("月钺", "yueyue");
            put("三台", "santai");
            put("绝", "jue");
            put("天马", "tianmaMin");
            put("得", "de");
            put("寅时", "tigerHour");
            put("天梁", "tianliangMaj");
            put("天德", "tiande");
            put("月昌", "yuechang");
            put("白羊座", "aries");
            put("文曲", "wenquMin");
            put("天刑", "tianxing");
            put("巨门", "jumenMaj");
            put("飞廉", "faylian");
            put("金牛座", "taurus");
            put("红鸾", "hongluan");
            put("天伤", "tianshang");
            put("吊客", "diaoke");
            put("卯", "maoEarthly");
            put("太阳", "taiyangMaj");
            put("流曲", "liuqu");
            put("天魁", "tiankuiMin");
            put("运曲", "yunqu");
            put("帝旺", "diwang");
            put("日曲", "riqu");
            put("日鸾", "riluan");
            put("摩羯座", "capricorn");
            put("子女", "childrenPalace");
            put("流年", "yearly");
            put("月马", "yuema");
            put("天府", "tianfuMaj");
            put("月禄", "yuelu");
            put("天姚", "tianyao");
            put("晚子时", "lateRatHour");
            put("官符", "gwanfu");
            put("身宫", "bodyPalace");
            put("博士", "boshi");
            put("丧门", "sangmen");
            put("日魁", "rikui");
            put("运陀", "yuntuo");
            put("陷", "xian");
            put("未时", "goatHour");
            put("喜神", "xishen");
            put("流魁", "liukui");
            put("时陀", "shituo");
            put("水瓶座", "aquarius");
            put("禄存", "lucunMin");
            put("时鸾", "shiluan");
            put("沐浴", "muyu");
            put("庙", "miao");
            put("养", "yang");
            put("巨蟹座", "cancer");
            put("阴煞", "yinsha");
            put("蜚廉", "feilian");
            put("流鸾", "liuluan");
            put("天煞", "tiansha");
            put("贯索", "guansuo");
            put("天厨", "tianchu");
            put("运禄", "yunlu");
            put("白虎", "baihu");
            put("流昌", "liuchang");
            put("将军", "jiangjun");
            put("截路", "jielu");
            put("龙", "dragon");
            put("地劫", "dijieMin");
            put("仆役", "friendsPalace");
            put("天使", "tianshi");
            put("天钺", "tianyueMin");
            put("贪狼", "tanlangMaj");
            put("岁驿", "suiyi");
            put("天寿", "tianshou");
            put("辰时", "dragonHour");
            put("临官", "linguan");
            put("子", "ziEarthly");
            put("伏兵", "fubing");
            put("时魁", "shikui");
            put("亥时", "pigHour");
            put("左辅", "zuofuMin");
            put("地空", "dikongMin");
            put("空亡", "kongwang");
            put("父母", "parentsPalace");
            put("天月", "tianyue");
            put("奏书", "zhoushu");
            put("疾厄", "healthPalace");
            put("运魁", "yunkui");
            put("寡宿", "guasu");
            put("运马", "yunma");
            put("酉时", "roosterHour");
            put("狗", "dog");
            put("劫煞", "jiesha");
            put("申时", "monkeyHour");
            put("平", "ping");
            put("丑时", "oxHour");
            put("月羊", "yueyang");
            put("日钺", "riyue");
            put("华盖", "huagai");
            put("破军", "pojunMaj");
            put("封诰", "fenggao");
            put("午", "wuEarthly");
            put("来因", "originalPalace");
            put("火星", "huoxingMin");
            put("天秤座", "libra");
            put("大耗", "dahao");
            put("日喜", "rixi");
            put("时曲", "shiqu");
            put("时昌", "shichang");
            put("官禄", "careerPalace");
            put("紫微", "ziweiMaj");
            put("龙德", "longde");
            put("旬中", "xunzhong");
            put("双鱼座", "pisces");
            put("武曲", "wuquMaj");
            put("大限", "decadal");
            put("年解", "nianjie");
            put("流钺", "liuyue");
            put("利", "li");
            put("旬空", "xunkong");
            put("岁建", "suijian");
            put("解神", "jieshen");
            put("猴", "monkey");
            put("射手座", "sagittarius");
            put("寅", "yinEarthly");
            put("太阴", "taiyinMaj");
            put("月鸾", "yueluan");
            put("午时", "horseHour");
            put("权", "sihuaQuan");
            put("禄", "sihuaLu");
            put("猪", "pig");
            put("长生", "changsheng");
            put("时羊", "shiyang");
            put("天贵", "tiangui");
            put("戌", "xuEarthly");
            put("亥", "haiEarthly");
            put("运喜", "yunxi");
            put("胎", "tai");
            put("将星", "jiangxing");
            put("咸池", "xianchi");
            put("月喜", "yuexi");
            put("墓", "mu");
            put("运钺", "yunyue");
            put("流喜", "liuxi");
            put("天哭", "tianku");
            put("青龙", "qinglong");
            put("灾煞", "zhaisha");
            put("流羊", "liuyang");
            put("双子座", "gemini");
            put("辰", "chenEarthly");
            put("右弼", "youbiMin");
            put("指背", "zhibei");
            put("卯时", "rabbitHour");
            put("破碎", "posui");
            put("流日", "daily");
            put("流月", "monthly");
            put("时禄", "shilu");
            put("流时", "hourly");
            put("时钺", "shiyue");
            put("月陀", "yuetuo");
            put("冠带", "guandai");
            put("运昌", "yunchang");
            put("天官", "tianguan");
            put("蛇", "snake");
            put("天同", "tiantongMaj");
            put("官府", "guanfu");
            put("月魁", "yuekui");
            put("时马", "shima");
            put("攀鞍", "panan");
            put("七杀", "qishaMaj");
            put("月德", "yuede");
            put("申", "shenEarthly");
            put("羊", "sheep");
            put("孤辰", "guchen");
            put("鸡", "rooster");
            put("晦气", "huiqi");
            put("天相", "tianxiangMaj");
            put("牛", "ox");
            put("廉贞", "lianzhenMaj");
            put("田宅", "propertyPalace");
            put("日羊", "riyang");
            put("运鸾", "yunluan");
            put("未", "weiEarthly");
            put("小耗", "xiaohao");
            put("处女座", "virgo");
            put("台辅", "taifu");
            put("夫妻", "spousePalace");
        }
    };

}
