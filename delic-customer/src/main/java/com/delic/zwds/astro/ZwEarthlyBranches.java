package com.delic.zwds.astro;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 十二地支信息
 * 其中包含：
 * 1. 阴阳（yinYang）
 * 2. 五行（fiveElements）
 * 3. 六冲（crash）
 * - 子午相冲
 * - 丑未相冲
 * - 寅申相冲
 * - 卯酉相冲
 * - 辰戌相冲
 * - 巳亥相冲
 * 4. 紫微斗数命主（soul）
 * - 命主以命宫所在宫位地支定之
 * 5. 紫微斗数身主（body）
 * - 身主以生年年支定之
 * 6. 身体部位【内】（inside）
 * 7. 身体部位【外】（outside）
 * 8. 健康提示（healthTip）
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZwEarthlyBranches {

    //分支code
    private String branchCode;

    //分支属性
    private BranchProperties branchProperties;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BranchProperties {
        private String yinYang;
        private String fiveElements;
        private String crash;
        private String soul;
        private String body;
        private String inside;
        private String outside;
        private String healthTip;
    }

    public static List<ZwEarthlyBranches> queryData() {
        List<ZwEarthlyBranches> result = new ArrayList<>();

        result.add(new ZwEarthlyBranches("ziEarthly", new BranchProperties(
                "阳", "水", "wuEarthly", "tanlangMaj", "huoxingMin", "胆", "下体", "生殖系统、膀胱、尿道之疾病，听觉障碍"
        )));

        result.add(new ZwEarthlyBranches("chouEarthly", new BranchProperties(
                "阴", "土", "weiEarthly", "jumenMaj", "tianxiangMaj", "肝", "小腿、脚（右）", "胸部、肋膜炎、胃病、脚部"
        )));

        result.add(new ZwEarthlyBranches("yinEarthly", new BranchProperties(
                "阳", "木", "shenEarthly", "lucunMin", "tianliangMaj", "肺", "大腿（右）", "胆囊、关节、胫部、神经痛、风湿"
        )));

        result.add(new ZwEarthlyBranches("maoEarthly", new BranchProperties(
                "阴", "木", "youEarthly", "wenquMin", "tiantongMaj", "大肠", "腰（右）、背", "肝病、颜面神经、失眠、神经衰弱"
        )));

        result.add(new ZwEarthlyBranches("chenEarthly", new BranchProperties(
                "阳", "土", "xuEarthly", "lianzhenMaj", "wenchangMin", "胃", "胸、胳膊（右）", "消化系统、脊椎、皮肤疾病"
        )));

        result.add(new ZwEarthlyBranches("siEarthly", new BranchProperties(
                "阴", "火", "haiEarthly", "wuquMaj", "tianjiMaj", "脾", "左肩", "喉头、牙病、感冒"
        )));

        result.add(new ZwEarthlyBranches("wuEarthly", new BranchProperties(
                "阳", "火", "ziEarthly", "pojunMaj", "huoxingMin", "心", "头", "心脏、视觉、味觉障碍、火难"
        )));

        result.add(new ZwEarthlyBranches("weiEarthly", new BranchProperties(
                "阴", "土", "chouEarthly", "wuquMaj", "tianxiangMaj", "小肠", "脸", "消化系统、胰脏、健忘症、疲倦、手腕、嘴唇"
        )));

        result.add(new ZwEarthlyBranches("shenEarthly", new BranchProperties(
                "阳", "金", "yinEarthly", "lianzhenMaj", "tianliangMaj", "膀胱", "胸、胳膊（左）", "呼吸系统、肺部、消化系统、大肠"
        )));

        result.add(new ZwEarthlyBranches("youEarthly", new BranchProperties(
                "阴", "金", "maoEarthly", "wenquMin", "tiantongMaj", "肾", "腰（左）、腹", "吐血、痢血、小肠之疾、脑出血、头腕部"
        )));

        result.add(new ZwEarthlyBranches("xuEarthly", new BranchProperties(
                "阳", "土", "chenEarthly", "lucunMin", "wenchangMin", "心包", "大腿（左）", "下半身之疾、子宫、痔疮、脚部"
        )));

        result.add(new ZwEarthlyBranches("haiEarthly", new BranchProperties(
                "阴", "水", "siEarthly", "jumenMaj", "tianjiMaj", "三焦", "小腿、脚（左）", "排泄机能障碍、肾脏、尿道、偏头痛"
        )));

        return result;

    }
}
