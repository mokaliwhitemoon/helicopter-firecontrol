package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.registry.SoundRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.EnumMap;
import java.util.Map;












@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID, value = Dist.CLIENT)
public final class HelicopterSoundController {

    private HelicopterSoundController() {
    }

    private enum Layer {
        ROTOR, TAIL, ENGINE_IDLE, ENGINE_LOW, ENGINE_FULL
    }

    private static final Map<Layer, LoopSound> ACTIVE = new EnumMap<>(Layer.class);
    private static final float VOLUME_STEP = 0.04f;
    private static final float PITCH_STEP = 0.02f;
    
    private static final double EXTERIOR_RANGE = 48.0;
    private static long logTicks;
    private static boolean wasActive;
    private static boolean exteriorMode;
    private static boolean modeInitialized;
    private static int soundAssetsState;

    



    private static boolean soundAssetsAvailable() {
        if (soundAssetsState == 0) {
            boolean present = HelicopterSoundController.class.getResource(
                    "/assets/helicopter_firecontrol/sounds/heli/rotor_main_loop.ogg") != null;
            soundAssetsState = present ? 1 : -1;
            if (!present) {
                HelicopterFireControl.LOGGER.info("[音效] 未发现本地音频资源，音效保持静默");
            }
        }
        return soundAssetsState == 1;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!soundAssetsAvailable()) {
            stopAll();
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            stopAll();
            return;
        }

        boolean driving = ClientPilotState.amDriving() && ClientFlightStatus.isActive();
        int rpm;
        int collective;
        boolean exterior;
        Vec3 sourcePos = null;
        double distance = 0.0;
        if (driving) {
            rpm = ClientFlightStatus.getRpmPercent();
            collective = ClientFlightStatus.getCollectivePercent();
            exterior = false;
        } else {
            ClientAcousticState.Snapshot snap =
                    ClientAcousticState.nearest(mc.player.position(), EXTERIOR_RANGE);
            if (snap == null) {
                if (!ACTIVE.isEmpty()) {
                    stopAll();
                }
                wasActive = false;
                modeInitialized = false;
                return;
            }
            rpm = snap.rpmPercent();
            collective = snap.collectivePercent();
            exterior = true;
            sourcePos = new Vec3(snap.x(), snap.y(), snap.z());
            distance = mc.player.position().distanceTo(sourcePos);
        }

        if (!modeInitialized || exterior != exteriorMode) {
            stopAll();
            exteriorMode = exterior;
            modeInitialized = true;
            HelicopterFireControl.LOGGER.info(
                    "[音效] 切换模式={} rpm={} 总距={} 距离={}",
                    exterior ? "外放" : "内舱", rpm, collective, fmt((float) distance));
        }

        float rpmNorm = clamp01(rpm / 100.0f);
        float collectiveNorm = clamp01(collective / 100.0f);
        
        
        float load = 0.65f * collectiveNorm + 0.35f * rpmNorm;
        boolean running = rpm > 3 || collective > 3;

        
        float gain = exterior ? clamp01(1.0f - (float) (distance / EXTERIOR_RANGE)) : 1.0f;
        float rotorBase = exterior ? 0.90f : 0.70f;
        float tailBase = exterior ? 0.50f : 0.42f;
        float idleBase = exterior ? 0.62f : 0.50f;
        float lowBase = exterior ? 0.55f : 0.60f;
        float fullBase = exterior ? 0.78f : 0.58f;

        float rotorTarget = running ? rotorBase * gain * (0.35f + 0.65f * rpmNorm) : 0.0f;
        float tailTarget = running ? tailBase * gain * rpmNorm : 0.0f;
        
        float idleOut = 1.0f - clamp01((load - 0.28f) / 0.22f);
        float lowIn = clamp01((load - 0.25f) / 0.20f);
        float lowOut = 1.0f - clamp01((load - 0.50f) / 0.20f);
        float lowShape = Math.min(lowIn, lowOut);
        float fullShape = clamp01((load - 0.55f) / 0.25f);
        float idleTarget = running ? idleBase * gain * idleOut : 0.0f;
        float lowTarget = running ? lowBase * gain * lowShape : 0.0f;
        float fullTarget = running ? fullBase * gain * fullShape : 0.0f;

        float rotorPitch = 0.72f + 0.28f * rpmNorm;
        float tailPitch = 0.78f + 0.22f * rpmNorm;
        float idlePitch = 0.92f + 0.10f * rpmNorm;
        float lowPitch = 0.90f + 0.12f * rpmNorm;
        float fullPitch = 0.88f + 0.12f * collectiveNorm;

        SoundEvent rotorEvent = exterior ? SoundRegistry.HELI_ROTOR_EXT_LOOP.get()
                : SoundRegistry.HELI_ROTOR_LOOP.get();
        SoundEvent idleEvent = exterior ? SoundRegistry.HELI_ENGINE_EXT_IDLE_LOOP.get()
                : SoundRegistry.HELI_ENGINE_IDLE_LOOP.get();
        SoundEvent lowEvent = exterior ? SoundRegistry.HELI_ENGINE_EXT_LOW_LOOP.get()
                : SoundRegistry.HELI_ENGINE_LOW_LOOP.get();
        SoundEvent fullEvent = exterior ? SoundRegistry.HELI_ENGINE_EXT_FULL_LOOP.get()
                : SoundRegistry.HELI_ENGINE_FULL_LOOP.get();

        update(Layer.ROTOR, rotorEvent, rotorTarget, rotorPitch, exterior, sourcePos);
        update(Layer.TAIL, SoundRegistry.HELI_TAIL_LOOP.get(), tailTarget, tailPitch,
                exterior, sourcePos);
        update(Layer.ENGINE_IDLE, idleEvent, idleTarget, idlePitch, exterior, sourcePos);
        update(Layer.ENGINE_LOW, lowEvent, lowTarget, lowPitch, exterior, sourcePos);
        update(Layer.ENGINE_FULL, fullEvent, fullTarget, fullPitch, exterior, sourcePos);

        wasActive = true;
        if (++logTicks % 40 == 0) {
            HelicopterFireControl.LOGGER.info(
                    "[音效] {} rpm={} 总距={} 距离={} 旋翼目标={} 尾桨目标={} 引擎怠速目标={} 引擎低载目标={} 引擎满载目标={} 活动层={}",
                    exterior ? "外放中" : "驾驶中", rpm, collective, fmt((float) distance),
                    fmt(rotorTarget), fmt(tailTarget), fmt(idleTarget),
                    fmt(lowTarget), fmt(fullTarget), ACTIVE.size());
        }
    }

    private static void update(Layer layer, SoundEvent event,
                               float targetVolume, float targetPitch,
                               boolean exterior, Vec3 sourcePos) {
        Minecraft mc = Minecraft.getInstance();
        SoundManager soundManager = mc.getSoundManager();
        LoopSound sound = ACTIVE.get(layer);
        
        if (sound != null && !soundManager.isActive(sound)) {
            ACTIVE.remove(layer);
            sound = null;
        }
        if (sound == null) {
            if (targetVolume <= 0.002f) {
                return;
            }
            sound = new LoopSound(event, Math.max(0.01f, targetVolume), targetPitch,
                    exterior, sourcePos);
            ACTIVE.put(layer, sound);
            soundManager.play(sound);
            boolean accepted = soundManager.isActive(sound);
            HelicopterFireControl.LOGGER.info(
                    "[音效] 启动层={} 模式={} 事件={} 初音量={} 初音高={} 引擎接收={}",
                    layer, exterior ? "外放" : "内舱", event.getLocation(),
                    fmt(sound.getVolume()), fmt(sound.getPitch()), accepted);
            return;
        }

        if (exterior && sourcePos != null) {
            sound.setWorldPosition(sourcePos);
        }
        sound.easeToward(targetVolume, targetPitch, VOLUME_STEP, PITCH_STEP);
        if (targetVolume <= 0.002f && sound.getVolume() <= 0.003f) {
            sound.stopNow();
            ACTIVE.remove(layer);
            HelicopterFireControl.LOGGER.info("[音效] 淡出停止层={} 模式={}",
                    layer, exterior ? "外放" : "内舱");
        }
    }

    
    public static void stopAll() {
        for (LoopSound sound : ACTIVE.values()) {
            sound.stopNow();
        }
        ACTIVE.clear();
        wasActive = false;
        modeInitialized = false;
    }

    private static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    private static String fmt(float value) {
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    




    private static final class LoopSound extends AbstractTickableSoundInstance {
        LoopSound(SoundEvent event, float volume, float pitch,
                  boolean exterior, Vec3 pos) {
            super(event, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.looping = true;
            this.relative = !exterior;
            this.attenuation = SoundInstance.Attenuation.NONE;
            this.delay = 0;
            if (exterior && pos != null) {
                this.x = pos.x;
                this.y = pos.y;
                this.z = pos.z;
            }
            this.volume = clamp01(volume);
            this.pitch = Math.max(0.5f, Math.min(1.5f, pitch));
        }

        void setWorldPosition(Vec3 pos) {
            if (pos == null) {
                return;
            }
            this.x = pos.x;
            this.y = pos.y;
            this.z = pos.z;
        }

        void easeToward(float targetVolume, float targetPitch,
                        float volumeStep, float pitchStep) {
            float dv = Math.max(-volumeStep, Math.min(volumeStep, targetVolume - this.volume));
            this.volume = clamp01(this.volume + dv);
            float dp = Math.max(-pitchStep, Math.min(pitchStep, targetPitch - this.pitch));
            this.pitch = Math.max(0.5f, Math.min(1.5f, this.pitch + dp));
        }

        void stopNow() {
            stop();
        }

        @Override
        public void tick() {
            
        }
    }
}
