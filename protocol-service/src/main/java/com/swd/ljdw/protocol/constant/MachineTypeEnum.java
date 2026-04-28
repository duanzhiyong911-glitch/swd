package com.swd.ljdw.protocol.constant;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author LSY
 * @since 2024/5/8
 */
@Slf4j
@Getter
@SuppressWarnings("AlibabaEnumConstantsMustHaveComment")
public enum MachineTypeEnum {
    UN_KNOW("不存在的型号",0),
    S15("S15",1),
    S05("S05",2),
    S06("S06",3),
    SW06("SW06",4),
    S001("S001",5),
    S08("S08",6),
    S09("S09",7),
    GT06("GT06",8),
    S08V("S08V",9),
    S01("S01",10),
    S01T("S01T",11),
    S116("S116",12),
    S119("S119",13),
    TR06("TR06",14),
    GT06N("GT06N",15),
    S101("S101",16),
    S101T("S101T",17),
    S06U("S06U",18),
    S112U("S112U",19),
    S112B("S112B",20),
    SA4("SA4",21),
    SA5("SA5",22),
    S208("S208",23),
    S10("S10",24),
    S101E("S101E",25),
    S709("S709",26),
    S1028("S1028",27),
    S102T1("S102T1",28),
    S288("S288",29),
    S18("S18",30),
    S03("S03",31),
    S08S("S08S",32),
    S06E("S06E",33),
    S20("S20",34),
    S100("S100",35),
    S003("S003",36),
    S003T("S003T",37),
    S701("S701",38),
    S005("S005",39),
    S11("S11",40),
    T2A("T2A",41),
    S06L("S06L",42),
    S13("S13",43),
    GT800("GT800",44),
    S116M("S116M",45),
    S288G("S288G",46),
    S09L("S09L",47),
    S06A("S06A",48),
    S300("S300",49),

    GS03A("GS03A",51),
    GS03B("GS03B",52),
    GS05A("GS05A",53),
    GS05B("GS05B",54),
    S005T("S005T",55),
    AT6("AT6",56),
    GT02A("GT02A",57),
    GT03C("GT03C",58),
    S5E("S5E",59),
    S5L("S5L",60),
    S102L("S102L",61),
    TK103("TK103",62),
    TK303("TK303",63),
    ET300("ET300",64),
    S102A("S102A",65),
    S708("S708",66),
    MT05A("MT05A",67),
    S709N("S709N",68),

    GS03C("GS03C",70),
    GS03D("GS03D",71),
    GS05C("GS05C",72),
    GS05D("GS05D",73),
    S116L("S116L",74),
    S102("S102",75),
    S102T("S102T",76),
    S718("S718",77),
    S19("S19",78),
    S101A("S101A",79),
    VT03D("VT03D",80),
    S5LC("S5L-C",81),
    S710("S710",82),
    S03A("S03A",83),
    C26("C26",84),
    S105L("S105L",85),
    S13B("S13B",86),
    S102M("S102M",87),
    S101B("S101B",88),
    S116B("S116B",89),
    X3("X3",90),
    S102AD("S102A-D",91),
    LK720("LK720",92),
    S05L("S05L",93),
    S309("S309",94),
    S15L("S15L",95),
    S16L("S16L",96),
    S16LA("S16LA",97),
    S16LB("S16LB",98),
    S709L("S709L",99),
    R11("R11",100),
    R12L("R12L",101),
    W15("W15",102),
    W15L("W15L",103),
    S706L("S706L",104),
    R12LS("R12L-S",105),
    R11S("R11-S",106),
    TK102("TK102",107),
    NT20("NT20",108),
    S22("S22",109),
    GT02("GT02",110),
    S309L("S309L",111),
    S716L("S716L",112),
    S310L("S310L",113),
    S311L("S311L",114),
    R16("R16",115),
    R31("R31",116),
    S106("S106",117),
    R12LE("R12L-E",118),
    W15LE("W15L-E",119),
    R56("R56",120),
    R56L("R56L",121),
    ST310U("ST310U",122),
    EV02("EV02",123),
    DWS02("DWS02",124),
    DWS04M("DWS04M",125),
    DWS04AD("DWS04AD",126),
    DWS04SPY("DWS04SPY",127),
    G18("G18",128),
    V8S("V8S",129),
    S711L("S711L",130),
    S718L("S718L",131),
    R31L("R31L",132),
    R16L("R16L",133),
    S05LA("S05L-A",134),
    S420L("S420L",135),
    S108L("S108L",136),
    S21L("S21L",137),
    S722L("S722L",138),
    W16L("W16L",139),
    G510("G510",140),
    G610("G610",141),
    S16LD("S16LD",143),
    S16LX("S16LX",144),
    S16LZ("S16LZ",145),
    S708L("S708L",146),
    S16LQ("S16LQ",147),
    S16LP("S16LP",148),
    S710L("S710L",149),
    WE16("WE16",150),
    WE31("WE31",151),
    G40("G40",152),

    ST906("ST906",166),
    G12("G12",167),
    G480X("G480X",168),
    G480Z("G480Z",169),
    G480D("G480D",170),
    G480Q("G480Q",171),
    G480P("G480P",172),
    S24L("S24L",173),
    S25L("S25L",174),
    S26L("S26L",175),
    DWS4GM("DWS4GM",176),
    R58L("R58L",177),
    S109L("S109L",178),
    S08L("S08L",179),
    S27L("S27L",180),
    R12LC("R12L-C",181),
    G612("G612",182),
    G431("G431",183),
    G481X("G481X",184),
    G481Z("G481Z",185),
    G481D("G481D",186),
    G432("G432",187),
    G710("G710",188),
    G440("G440",189),
    G430("G430",190),
    G611("G611",191),
    G511("G511",192),
    S40("S40",193),
    P1("P1",194),
    i1("i1",195),
    BD02("BD02",196),
    BD02A("BD02A",197),
    BD02B("BD02B",198),
    R12LFB("R12L-FB",199),
    V5("V5",200),
    V6("V6",201),
    V6S("V6-S",202),
    V7("V7",203),
    G612A("G612A",204),
    S17L("S17L",205),
    S17LA("S17LA",206),
    S312L("S312L",207),
    W18L("W18L",208),
    Y402("Y402",209),
    S18L("S18L",210),
    S18LX("S18LX",211),
    S18LZ("S18LZ",212),
    S18LQ("S18LQ",213),
    S18LP("S18LP",214),
    FMB920("FMB920",215),
    BD01("BD01",216),
    D10("D10",217),
    D11L("D11L",218),
    R56LF("R56L-F",219),
    WE15("WE15",220),
    WEV5("WEV5",221),
    MT210("MT210",222),

    ST901A("ST901A",224),
    R12LF ("R12L-F",225),
    G416("G416",226),
    G417("G417",227),
    D11("D11",228),
    D21L("D21L",229),
    D20("D20",230),
    S11L("S11L",231),
    G10L("G10L",232),
    F16L("F16L",233),
    F16LA("F16LA",234),
    F16LB("F16LB",235),
    F16LD("F16LD",236),
    F16LX("F16LX",237),
    F16LZ("F16LZ",238),
    F16LQ("F16LQ",239),
    F16LP("F16LP",240),
    S288L("S288L",241),
    G11L("G11L",242),
    R12LD("R12LD",243),
    D13L("D13L",244),
    C7("C7",245),
    C8("C8",246),
    I1("i1",247),
    G30L("G30L",248),
    D21("D21",249),
    G20L("G20L",250),
    G21L("G21L",251),
    GS02N("GS02N",252),
    A1("A1",253),
    HC11("HC11",254),
    iH11("iH11",255),
    V8("V8",256),
    CD11("CD11",257),
    CD12("CD12",258),
    CD15("CD15",259),
    CD17("CD17",260),
    CD18("CD18",261),
    CD71("CD71",262),
    PD11("PD11",263),
    TR11("TR11",264),
    V7PRO("V7PRO",265),
    V8PRO("V8PRO",266),
    V6PRO("V6PRO",267),


    FOUR_G17H_001("4G17H_001", 271),
    G02H_001("G02H_001", 272),
    FOUR_G07_001("4G07_001", 273),
    FOUR_G107_001("4G107_001", 274),
    FOUR_G07("4G07", 275),
    FOUR_G07L("4G07L", 276),
    GW005("GW005", 277),
    G07("G07", 278),

    S28L("S28L", 279),
    M3D("M3D",280),
    W18LE("W18LE",281),
    W18LU("W18LU",282),
    R31L6X("R31L-6X",283),

    P3("P3",340),
    P2("P2",341),

    W18LC("W18LC",346),
    S22L("S22L", 347),

    ST901("ST901", 351),
    ST901M("ST901M", 352),

    CVA1("CVA1", 355),
    CVA2("CVA2", 385),
    _4G17H("_4G17H",356),
    G02H("G02H",  357),
    _4G28("4G28", 358),
    GX02("GX02", 359),
    _4G107("4G107", 360),
    G05A("G05A", 361),
    C2("C2", 371),
    C31("C31", 372),
    C32("C32", 373),
    C33("C33", 374),
    C35("C35", 375),
    P5("P5", 378),
    G11LSE("G11L-SE",376),
    CX11("CX11",386),
    IX106("IX106",395),
    IX608("IX608",396),
    IX609("IX609",397),


    D80L("D80L", 382),

    XMV8("XM-V8", 387),
    S208L("S208L",390),
    V5Pro("V5Pro", 393),

    iX103("iX103",398),
    CX601("CX601",399),
    W21L("W21L",401),
    W20L("W20L",403),
    R12L_GB32("R12L-GB32",404),
    MH40("MH40",413),
    CX301("CX301",411),
    CX306("CX306",412),
    MH100("MH100",414),
    CZ01("CZ01",415),
    CZ02("CZ02",416),
    iZ01("iZ01",417),
    iZ02("iZ02",418)
    ;

    public static final List<Integer> BLUETOOTH_MACHINE_LIST = Stream.of(S5L, W20L).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());

    public static final List<Integer> VEDIA_DEVICE = Stream.of(CVA1, CVA2, V5, V6, V6S, V6PRO, V7, V7PRO, V8, V8PRO,V5Pro).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());

    public static final List<Integer> VEDIA_DEVICE_CONTAIN = Stream.of(V5, V6, V6S, V6PRO, V7, V7PRO, V8, V8PRO).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());

    public static final List<Integer> WIFI_LOCATION_MACHINE_IDS = Stream.of(S13, S706L, S11, W15LE, S101B,
            S116B, S309, S05, S05LA, S05L, S40, W16L, S15L, W15L, S16L, S16LP, S16LQ,
            S420L, S16LA, S16LB, S112B, S102A, EV02, R11, R11S, S22, S22L,C31,C32,C33,C35, S309L, S716L, S311L, R12L, S718L, S708L, S310L, R16L,S21L, G510, G610, S16LD, S16LX, S16LZ, S722L,S24L,S25L,S26L, S27L,
            G612, G431, G481X, G481Z, G481D, G432, G710, G440, G430, G611, G511, P1,P3, I1,BD02, BD02A, BD02B,G612A,S17L,S17LA,S312L,D80L,W18L,W18LC,C2,W18LE,Y402,S18L,S18LX,S18LZ,S18LQ,S18LP,BD01,G416,G417,
            F16L,F16LA,F16LB,F16LD,F16LX,F16LZ,F16LQ,F16LP,i1, GS02N, HC11,iH11, M3D, CX11, IX106, IX608, IX609, iX103, CX601,W21L,W20L,MH40,MH100, CX301, CX306, CZ01, CZ02, iZ01, iZ02).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());

    public static final List<Integer> WIFI_LOCATION_INCLUDE_LNG_LAT = Stream.of(S13,S706L, S05, S05LA, S05L, S40, S15L, W15L, S716L,BD01).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());

    public static final List<Integer> UNKNOWN_POINT_TYPE_WITHOUT_FILTERING = Stream.of(S13B, S105L, R12L, S718L,
            S708L, V8S, R16L, V5, S21L, S711L, S722L,V6,V6S,V6PRO,V7PRO,V8,V8PRO,S24L,S25L,S26L,V7,P3,P1,I1,BD02,BD02A,BD02B,WEV5,i1, M3D, G11L,CX11, IX106, IX608, IX609, iX103, CX601, CX301, CX306, CZ01, CZ02, iZ01, iZ02).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());
    public static final List<Integer> UNKNOWN_POINT_TYPE_REUSE_LAST_POS = Stream.of(S105L, R12L, S718L, S708L,
            S21L, V8S, R16L, V5, S711L, S722L,V6,V6S,V6PRO,V7PRO,V8,V8PRO,S24L,S25L,S26L,V7,P3,P1,I1,BD02,BD02A,BD02B,WEV5,i1,W18L,W18LC, M3D,W18LE, C2,CX11,IX106,W21L, CX301, CX306, CZ01, CZ02, iZ01, iZ02).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());
    public static final List<Integer> CELL_POINT_TYPE_REUSE_LAST_POS = Stream.of(S105L, R12L, S718L, S708L,
            S21L, V8S, R16L, V5,V6,V6S,V6PRO,V7PRO,V8,V8PRO,S24L,S25L,S26L,V7,P3,P1,I1,BD02, BD02A, BD02B,WEV5,i1, M3D,CX11,IX106, IX608, IX609, iX103, CX601, CX301, CX306, CZ01, CZ02, iZ01, iZ02).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());
    public static final List<Integer> LBS_LOCATION_MACHINE_IDS = Stream.of(S05, S05LA, S05L, S40, W16L,
            S101B, S102A, EV02, S708, S102, S102T, S116B, S309, S16L, S16LP, S16LQ, S420L, S16LA, S16LB, S105L, R12L, S718L, S708L, S21L, V8S,
            R12LS, R11, R11S, S112B, TK102, S709, S709N, R56, R56L, S709L, S116M, R16, WE16, S06A, DWS02, R31, WE31, R31L, S116L,
            DWS04M, S5E, S5L, DWS04AD, DWS04SPY, W15, W15L, S15, G18, S22, S22L,C31,C32,C33,C35, S309L, S03, S03A, S18, R12LE, S710L, GT02, S106,
            S310L, S311L, NT20, R16L, G510, G610, S16LD, S16LX, S16LZ, G480X, G480Z, G480D, G480Q, G480P, G40, S24L, S25L, S26L, DWS4GM, S109L, S08L, W18LU, S27L,
            R12LC, G612, G431, G481X, G481Z, G481D, G432, G710, G440, G430, G611, G511, P3,P1, I1,BD02, BD02A, BD02B, R12LFB,G612A,S17L,S17LA,S312L,D80L,W18L,W18LC,W18LE,C2,Y402,
            S18L,S18LX,S18LZ,S18LQ,S18LP, D10, D11L,BD01,R56LF,R12LF,D13L,WE15,G416,G417,F16L,F16LA,F16LB,F16LD,F16LX,F16LZ,F16LQ,F16LP,R12LD,C7,C8,i1, GS02N,
            HC11,iH11, M3D, R31L6X,CX11,XMV8,IX106, IX608, IX609, iX103, CX601,W21L,W20L,MH40,MH100, CX301, CX306, CZ01, CZ02, iZ01, iZ02).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());

    public static final List<Integer> M3D_PROTOCOL_MACHINE_IDS = Stream.of(M3D).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());

    public static final List<Integer> G480_SERIES = Stream.of(G480X,G480Z,G480D,G480Q,G480P).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());

    // 自适应时区型号
    public static final List<Integer> ADAPTIVE_DEVICES = Stream.of(V7PRO, V8PRO).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());

    //支持RFID解析型号
    public static final List<Integer> RFID_DECODE_MACHINE_IDS = Stream.of(G30L).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());

    public static final List<Integer> XYR_JT808_2013_LIST = Stream.of(FOUR_G17H_001, G02H_001, FOUR_G07_001, FOUR_G107_001).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());

    public static final List<Integer> XYR_BSJS05_LIST = Stream.of(FOUR_G07, FOUR_G07L, GW005, G07).map(MachineTypeEnum::getMachineTypeId).collect(Collectors.toList());


    /** 设备型号 */
    private final String machineType;
    /** 设备型号id */
    private final Integer machineTypeId;

    MachineTypeEnum(String machineType, Integer machineTypeId) {
        this.machineType = machineType;
        this.machineTypeId = machineTypeId;
    }

    /**
     * machineTypeId是否匹配指定枚举
     * @param machineTypeId 设备类型id
     * @param machineTypeDef 指定枚举
     * @return 匹配指定枚举返回true，否则返回false
     */
    public static boolean matchById(Integer machineTypeId, MachineTypeEnum machineTypeDef) {
        return anyMatchById(machineTypeId, machineTypeDef);
    }

    /**
     * machineTypeId是否不匹配指定枚举
     * @param machineTypeId 设备类型id
     * @param machineTypeDef 指定枚举
     * @return 不匹配指定枚举返回true，否则返回false
     */
    public static boolean notMatchById(Integer machineTypeId, MachineTypeEnum machineTypeDef) {
        return noneMatchById(machineTypeId, machineTypeDef);
    }

    /**
     * machineTypeId是否匹配任意一个指定枚举
     * @param machineTypeId 设备类型id
     * @param machineTypeDefs 指定枚举列表
     * @return 匹配任意一个返回true，否则返回false
     */
    public static boolean anyMatchById(Integer machineTypeId, MachineTypeEnum... machineTypeDefs) {
        Assert.notNull(machineTypeDefs,"machineTypeDefs不能为空");
        return Arrays.stream(machineTypeDefs)
                .filter(Objects::nonNull)
                .anyMatch(machineTypeDef -> Objects.equals(machineTypeId, machineTypeDef.getMachineTypeId()));
    }

    /**
     * machineTypeId不匹配任何一个指定枚举
     * @param machineTypeId 设备类型id
     * @param machineTypeDefs 指定枚举列表
     * @return 不匹配任何一个返回true，否则返回false
     */
    public static boolean noneMatchById(Integer machineTypeId, MachineTypeEnum... machineTypeDefs) {
        Assert.notNull(machineTypeDefs,"machineTypeDefs不能为空");
        return Arrays.stream(machineTypeDefs)
                .filter(Objects::nonNull)
                .noneMatch(machineTypeDef -> Objects.equals(machineTypeId, machineTypeDef.getMachineTypeId()));
    }

    /**
     * 依据设备类型id获取对应枚举
     * @param machineTypeId 设备类型id
     * @return 对应枚举
     */
    public static MachineTypeEnum of(Integer machineTypeId) {
        for (MachineTypeEnum value : MachineTypeEnum.values()) {
            if (Objects.equals(machineTypeId, value.machineTypeId)) {
                return value;
            }
        }
        log.warn("型号{}未配置",machineTypeId);
        return UN_KNOW;
    }

    public boolean equalByMachineId(Integer machineTypeId){
        return this.machineTypeId.equals(machineTypeId);
    }
}
