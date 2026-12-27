package com.helicopter.firecontrol.network;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;












































public record FlightStatusPayload(
        boolean active,
        int mode,
        int totalBindings,
        int activeThrusters,
        boolean freeLook,
        boolean limitOverride,
        int balanceStatus,
        int balancePercent,
        String balanceHint,
        int collectivePercent,
        int holdCollectivePercent,
        



        int powerPercent,
        int rpmPercent,
        int leverPercent,
        int leverRatePerSec,
        BlockPos controllerPos,
        
        boolean altitudeLocked,
        
        
        int weaponCount,
        
        String[] weaponNames,
        
        int[] weaponStates,
        
        int[] weaponCooldownMs,
        
        int weaponReadyCount,
        
        int weaponMaxCooldownMs,
        
        String weaponStatusText,
        
        boolean hasMachineGun,
        
        boolean hasRocket,
        
        


        int directorCount,
        
        boolean directorLocked,
        







        boolean directorTargetValid,
        





        boolean directorHasDirector,
        



        int directorQualityPercent,
        
        int directorDistanceM,
        
        double directorTargetX,
        
        double directorTargetY,
        
        double directorTargetZ,
        
        



        float noseX,
        
        float noseY,
        
        float noseZ) implements CustomPacketPayload {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "flight_status");

    public static final Type<FlightStatusPayload> TYPE = new Type<>(ID);

    
    private static final int MAX_HINT_LEN = 120;

    
    private static final int MAX_WEAPON_NAME_LEN = 40;
    
    private static final int MAX_WEAPON_STATUS_LEN = 32;
    




    private static final int MAX_WEAPON_ROWS =
            com.helicopter.firecontrol.control.WeaponHudStatus.MAX_ROWS;

    public static final StreamCodec<RegistryFriendlyByteBuf, FlightStatusPayload> CODEC =
            new StreamCodec<>() {
                @Override
                public FlightStatusPayload decode(RegistryFriendlyByteBuf buf) {
                    boolean active = buf.readBoolean();
                    int mode = buf.readVarInt();
                    int totalBindings = buf.readVarInt();
                    int activeThrusters = buf.readVarInt();
                    boolean freeLook = buf.readBoolean();
                    boolean limitOverride = buf.readBoolean();
                    int balanceStatus = buf.readVarInt();
                    int balancePercent = buf.readVarInt();
                    String balanceHint = buf.readUtf(MAX_HINT_LEN);
                    int collective = buf.readVarInt();
                    int holdCollective = buf.readVarInt();
                    int power = buf.readVarInt();
                    int rpm = buf.readVarInt();
                    
                    
                    int lever = buf.readVarInt();
                    int leverRate = buf.readByte();
                    BlockPos ctrlPos = buf.readBlockPos();
                    boolean altLocked = buf.readBoolean();
                    
                    int wpCount = Math.max(0, buf.readVarInt());
                    int rowCount = Math.max(0, Math.min(MAX_WEAPON_ROWS, buf.readVarInt()));
                    String[] wpNames = new String[rowCount];
                    int[] wpStates = new int[rowCount];
                    int[] wpCds = new int[rowCount];
                    for (int i = 0; i < rowCount; i++) {
                        wpNames[i] = buf.readUtf(MAX_WEAPON_NAME_LEN);
                        wpStates[i] = buf.readVarInt();
                        wpCds[i] = buf.readVarInt();
                    }
                    int wpReady = buf.readVarInt();
                    int wpMaxCd = buf.readVarInt();
                    String wpText = buf.readUtf(MAX_WEAPON_STATUS_LEN);
                    boolean hasMg = buf.readBoolean();
                    boolean hasRocket = buf.readBoolean();
                    
                    int dirCount = Math.max(0, buf.readVarInt());
                    boolean dirLocked = buf.readBoolean();
                    boolean dirTargetValid = buf.readBoolean();
                    boolean dirHasDirector = buf.readBoolean();
                    int dirQuality = buf.readVarInt();
                    int dirDistance = buf.readVarInt();
                    double dirX = buf.readDouble();
                    double dirY = buf.readDouble();
                    double dirZ = buf.readDouble();
                    
                    float noseX = buf.readFloat();
                    float noseY = buf.readFloat();
                    float noseZ = buf.readFloat();
                    return new FlightStatusPayload(active, mode, totalBindings, activeThrusters,
                            freeLook, limitOverride, balanceStatus, balancePercent, balanceHint,
                            collective, holdCollective, power, rpm, lever, leverRate, ctrlPos, altLocked,
                            wpCount, wpNames, wpStates, wpCds, wpReady, wpMaxCd, wpText,
                            hasMg, hasRocket,
                            dirCount, dirLocked, dirTargetValid, dirHasDirector,
                            dirQuality, dirDistance, dirX, dirY, dirZ,
                            noseX, noseY, noseZ);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, FlightStatusPayload p) {
                    buf.writeBoolean(p.active());
                    buf.writeVarInt(p.mode());
                    buf.writeVarInt(p.totalBindings());
                    buf.writeVarInt(p.activeThrusters());
                    buf.writeBoolean(p.freeLook());
                    buf.writeBoolean(p.limitOverride());
                    buf.writeVarInt(p.balanceStatus());
                    buf.writeVarInt(p.balancePercent());
                    
                    String hint = p.balanceHint() == null ? "" : p.balanceHint();
                    if (hint.length() > MAX_HINT_LEN) {
                        hint = hint.substring(0, MAX_HINT_LEN);
                    }
                    buf.writeUtf(hint, MAX_HINT_LEN);
                    buf.writeVarInt(clampPercent(p.collectivePercent()));
                    buf.writeVarInt(clampPercent(p.holdCollectivePercent()));
                    buf.writeVarInt(clampPercent(p.powerPercent()));
                    buf.writeVarInt(clampPercent(p.rpmPercent()));
                    
                    
                    buf.writeVarInt(clampPercent(p.leverPercent()));
                    buf.writeByte(clampSignedPercent(p.leverRatePerSec()));
                    buf.writeBlockPos(p.controllerPos());
                    buf.writeBoolean(p.altitudeLocked());
                    
                    
                    String[] names = p.weaponNames() == null ? new String[0] : p.weaponNames();
                    int[] states = p.weaponStates() == null ? new int[0] : p.weaponStates();
                    int[] cds = p.weaponCooldownMs() == null ? new int[0] : p.weaponCooldownMs();
                    int rowCount = Math.min(names.length, Math.min(states.length, cds.length));
                    rowCount = Math.max(0, Math.min(MAX_WEAPON_ROWS, rowCount));
                    buf.writeVarInt(Math.max(0, Math.max(p.weaponCount(), rowCount)));
                    buf.writeVarInt(rowCount);
                    for (int i = 0; i < rowCount; i++) {
                        String name = names[i] == null ? "武器" : names[i];
                        if (name.length() > MAX_WEAPON_NAME_LEN) {
                            name = name.substring(0, MAX_WEAPON_NAME_LEN);
                        }
                        buf.writeUtf(name, MAX_WEAPON_NAME_LEN);
                        buf.writeVarInt(states[i]);
                        buf.writeVarInt(cds[i]);
                    }
                    buf.writeVarInt(Math.max(0, p.weaponReadyCount()));
                    buf.writeVarInt(Math.max(0, p.weaponMaxCooldownMs()));
                    String wpText = p.weaponStatusText() == null ? "" : p.weaponStatusText();
                    if (wpText.length() > MAX_WEAPON_STATUS_LEN) {
                        wpText = wpText.substring(0, MAX_WEAPON_STATUS_LEN);
                    }
                    buf.writeUtf(wpText, MAX_WEAPON_STATUS_LEN);
                    buf.writeBoolean(p.hasMachineGun());
                    buf.writeBoolean(p.hasRocket());
                    
                    
                    
                    
                    buf.writeVarInt(Math.max(0, p.directorCount()));
                    buf.writeBoolean(p.directorLocked());
                    buf.writeBoolean(p.directorTargetValid());
                    buf.writeBoolean(p.directorHasDirector());
                    buf.writeVarInt(Math.max(-1, Math.min(100, p.directorQualityPercent())));
                    int dirDist = p.directorDistanceM();
                    buf.writeVarInt(dirDist < 0 ? -1 : Math.min(999_999, dirDist));
                    boolean hasDirTarget = p.directorTargetValid()
                            && Double.isFinite(p.directorTargetX())
                            && Double.isFinite(p.directorTargetY())
                            && Double.isFinite(p.directorTargetZ());
                    buf.writeDouble(hasDirTarget ? p.directorTargetX() : Double.NaN);
                    buf.writeDouble(hasDirTarget ? p.directorTargetY() : Double.NaN);
                    buf.writeDouble(hasDirTarget ? p.directorTargetZ() : Double.NaN);
                    
                    
                    
                    buf.writeFloat(p.noseX());
                    buf.writeFloat(p.noseY());
                    buf.writeFloat(p.noseZ());
                }
            };

    
    private static int clampPercent(int v) {
        return Math.max(0, Math.min(100, v));
    }

    
    private static int clampSignedPercent(int v) {
        return Math.max(-100, Math.min(100, v));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    
    public String balanceStatusName() {        return switch (balanceStatus) {
            case 1 -> "正常";
            case 2 -> "吃紧";
            case 3 -> "失衡";
            default -> "无推力器";
        };
    }

    
    public boolean balanceNeedsAttention() {
        return balanceStatus == 2 || balanceStatus == 3;
    }

    
    public Component asPlayerHint() {
        if (balanceHint == null || balanceHint.isEmpty()) {
            return null;
        }
        return Component.literal((balanceStatus == 3 ? "§c[配平] " : "§e[配平] ") + balanceHint);
    }
}
