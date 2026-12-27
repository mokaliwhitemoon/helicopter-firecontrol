package com.helicopter.firecontrol.control;

import java.util.Set;







public final class ThrusterClassAudit {

    private ThrusterClassAudit() {
    }

    
    public static final Set<String> FLIGHT_CONTROL_TARGET_BES = Set.of(
            "GyroscopicPropellerBearingBlockEntity",
            "PropellerBearingBlockEntity",
            "HotAirBurnerBlockEntity",
            "SteamVentBlockEntity",
            "RcsThrusterBlockEntity",
            "SwivelBearingBlockEntity",
            "CompactSwivelFlapBlockEntity",
            "AnalogSwivelBearingBlockEntity"
    );

    
    public static final Set<String> OUR_BLOCK_NAMES = Set.of(
            "GyroscopicPropellerBearingBlock",
            "PropellerBearingBlock",
            "HotAirBurnerBlock",
            "SteamVentBlock",
            "RcsThrusterBlock",
            "SwivelBearingBlock",
            "CompactSwivelFlapBlock",
            "AnalogSwivelBearingBlock"
    );

    




    public static boolean audit() {
        boolean allOk = true;
        for (String be : FLIGHT_CONTROL_TARGET_BES) {
            String blockName = be.replace("BlockEntity", "Block");
            boolean ok = OUR_BLOCK_NAMES.contains(blockName);
            System.out.printf("  %-42s -> %-38s %s%n",
                    be, blockName, ok ? "OK" : "MISS");
            if (!ok) {
                allOk = false;
            }
        }
        return allOk;
    }

    public static void main(String[] args) {
        System.out.println("=== 推力器类名一致性核对 ===");
        boolean ok = audit();
        System.out.println(ok ? "全部匹配" : "有未匹配项");
        if (!ok) {
            System.exit(1);
        }
    }
}
