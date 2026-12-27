package com.helicopter.firecontrol.runtime;

import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

































public final class HandlingLogger {

    private static final Logger LOG = LoggerFactory.getLogger("HelicopterFireControl");

    
    private static final int FLUSH_EVERY = 20;

    
    private static final String LOG_DIR = "logs";

    
    private static final String FILE_PREFIX = "hfc-handling-";

    private static final String HEADER = "tick,mode,inputWS,inputAD,inputQE,"
            + "pitchDeg,rollDeg,yawRateDegS,pitchRateDegS,rollRateDegS,"
            + "vyMps,collectivePct,shapedCollectivePct,note";

    
    private static BufferedWriter writer;

    
    private static File currentFile;

    
    private static int rowCount;

    
    private static int sinceFlush;

    
    private static long lastLoggedTick = Long.MIN_VALUE;

    
    private static boolean failureReported;

    
    
    
    
    private static boolean autoSession;

    
    private static int autoLimitRows;

    
    private static int autoRows;

    private HandlingLogger() {
    }

    
    public static synchronized boolean isRunning() {
        return writer != null;
    }

    
    public static synchronized boolean isAutoSession() {
        return writer != null && autoSession;
    }

    






    public static synchronized String startAuto(int limitRows) {
        if (writer != null) {
            return currentFile == null ? "" : currentFile.getAbsolutePath();
        }
        String path = start();
        if (writer != null) {
            autoSession = true;
            autoLimitRows = Math.max(0, limitRows);
            autoRows = 0;
        }
        return path;
    }

    
    public static synchronized String currentFilePath() {
        return currentFile == null ? null : currentFile.getAbsolutePath();
    }

    




    public static synchronized String start() {
        if (writer != null) {
            return currentFile == null ? "" : currentFile.getAbsolutePath();
        }
        File dir = new File(FMLPaths.GAMEDIR.get().toFile(), LOG_DIR);
        if (!dir.isDirectory() && !dir.mkdirs()) {
            reportFailureOnce("创建日志目录失败: " + dir.getAbsolutePath());
            return null;
        }
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(new Date());
        File file = new File(dir, FILE_PREFIX + stamp + ".csv");
        try {
            writer = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(file), StandardCharsets.UTF_8));
            writer.write(HEADER);
            writer.newLine();
            writer.flush();
        } catch (IOException | RuntimeException e) {
            closeQuietly();
            reportFailureOnce("打开测量文件失败: " + file.getAbsolutePath() + " 原因=" + e);
            return null;
        }
        currentFile = file;
        rowCount = 0;
        sinceFlush = 0;
        lastLoggedTick = Long.MIN_VALUE;
        failureReported = false;
        
        autoSession = false;
        autoLimitRows = 0;
        autoRows = 0;
        LOG.info("[手感测量] 开始 文件={}", file.getAbsolutePath());
        return file.getAbsolutePath();
    }

    




    public static synchronized int stop() {
        if (writer == null) {
            return -1;
        }
        int rows = rowCount;
        closeQuietly();
        LOG.info("[手感测量] 停止 行数={}", rows);
        return rows;
    }

    




















    public static synchronized void sample(long tick,
                                           String mode,
                                           double inputWS, double inputAD, double inputQE,
                                           double pitchDeg, double rollDeg,
                                           double yawRateDegS, double pitchRateDegS,
                                           double rollRateDegS,
                                           double vyMps,
                                           double collectivePct,
                                           double shapedCollectivePct,
                                           String note) {
        if (writer == null) {
            return;
        }
        if (tick == lastLoggedTick) {
            return;   
        }
        try {
            StringBuilder sb = new StringBuilder(160);
            sb.append(tick).append(',');
            sb.append(mode == null ? "" : mode).append(',');
            num(sb, inputWS, 4);
            num(sb, inputAD, 4);
            num(sb, inputQE, 4);
            num(sb, pitchDeg, 2);
            num(sb, rollDeg, 2);
            num(sb, yawRateDegS, 2);
            num(sb, pitchRateDegS, 2);
            num(sb, rollRateDegS, 2);
            num(sb, vyMps, 3);
            num(sb, collectivePct, 2);
            num(sb, shapedCollectivePct, 2);
            sb.append(sanitizeNote(note));
            writer.write(sb.toString());
            writer.newLine();
            lastLoggedTick = tick;
            rowCount++;
            autoRows++;
            if (++sinceFlush >= FLUSH_EVERY) {
                sinceFlush = 0;
                writer.flush();
            }
            
            if (autoSession && autoLimitRows > 0 && autoRows > autoLimitRows) {
                int rows = rowCount;
                closeQuietly();
                LOG.info("[手感测量] 自动停止（到 {} 行上限）行数={}", autoLimitRows, rows);
            }
        } catch (IOException | RuntimeException e) {
            reportFailureOnce("写测量行失败（已自动停止测量）: " + e);
            closeQuietly();
        }
    }

    
    
    

    
    private static void num(StringBuilder sb, double v, int decimals) {
        if (Double.isFinite(v)) {
            sb.append(String.format(Locale.ROOT, "%." + decimals + "f", v));
        }
        sb.append(',');
    }

    
    private static String sanitizeNote(String note) {
        if (note == null || note.isEmpty()) {
            return "";
        }
        return note.replace(',', ';').replace('\n', ' ').replace('\r', ' ');
    }

    
    private static void closeQuietly() {
        BufferedWriter w = writer;
        writer = null;
        currentFile = null;
        rowCount = 0;
        sinceFlush = 0;
        lastLoggedTick = Long.MIN_VALUE;
        autoSession = false;
        autoLimitRows = 0;
        autoRows = 0;
        if (w != null) {
            try {
                w.flush();
                w.close();
            } catch (IOException | RuntimeException ignored) {
                
            }
        }
    }

    
    private static void reportFailureOnce(String message) {
        if (failureReported) {
            return;
        }
        failureReported = true;
        LOG.error("[手感测量] {}", message);
    }
}
