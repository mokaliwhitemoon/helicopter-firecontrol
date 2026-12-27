package com.helicopter.firecontrol.control;


















public final class UiBindingGeometry {

    private UiBindingGeometry() {
    }

    
    public static final int ROW_H = 11;
    
    public static final int MAX_BINDING_ROWS = 8;
    
    public static final int MAX_CANDIDATE_ROWS = 6;
    
    public static final int EMPTY_BLOCK_H = 26;
    
    public static final int OVERFLOW_H = 11;
    
    public static final int SECTION_HEADER_H = 16;
    
    public static final int TOP_GAP = 4;
    
    public static final int CANDIDATE_GAP = 3;
    
    public static final int CANDIDATE_NO_MODE_H = 26;
    public static final int CANDIDATE_EMPTY_H = 20;
    
    public static final int FOOTER_PAD = 20;

    
    public static int bindingBlockHeight(int bindingCount) {
        if (bindingCount <= 0) {
            return EMPTY_BLOCK_H;
        }
        int shown = Math.min(bindingCount, MAX_BINDING_ROWS);
        return shown * ROW_H + (bindingCount > MAX_BINDING_ROWS ? OVERFLOW_H : 0);
    }

    
    public static int bindingBlockTopOffset(int headerH) {
        return headerH + TOP_GAP + SECTION_HEADER_H;
    }

    
    public static int bindingBlockEndOffset(int headerH, int bindingCount) {
        return bindingBlockTopOffset(headerH) + bindingBlockHeight(bindingCount);
    }

    


    public static int candidateBlockHeight(boolean bindingActive, int unboundCount) {
        if (!bindingActive) {
            return CANDIDATE_NO_MODE_H;
        }
        if (unboundCount <= 0) {
            return CANDIDATE_EMPTY_H;
        }
        int shown = Math.min(unboundCount, MAX_CANDIDATE_ROWS);
        return shown * ROW_H + (unboundCount > MAX_CANDIDATE_ROWS ? OVERFLOW_H : 0);
    }

    



    public static int candidateBlockTopOffset(int headerH, int bindingCount) {
        return bindingBlockEndOffset(headerH, bindingCount) + CANDIDATE_GAP + SECTION_HEADER_H;
    }

    


    public static int leftColumnHeight(int headerH, int bindingCount, boolean bindingActive, int unboundCount) {
        return TOP_GAP + SECTION_HEADER_H
                + bindingBlockHeight(bindingCount)
                + CANDIDATE_GAP + SECTION_HEADER_H
                + candidateBlockHeight(bindingActive, unboundCount)
                + FOOTER_PAD;
    }

    
    public static int visibleCandidateRows(boolean bindingActive, int unboundCount) {
        if (!bindingActive || unboundCount <= 0) {
            return 0;
        }
        return Math.min(unboundCount, MAX_CANDIDATE_ROWS);
    }
}
