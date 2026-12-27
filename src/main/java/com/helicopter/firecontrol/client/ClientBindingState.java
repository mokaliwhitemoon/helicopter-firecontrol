package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.binding.BindingCandidate;
import com.helicopter.firecontrol.network.BindingSessionPayload;

import java.util.List;








public final class ClientBindingState {

    private ClientBindingState() {
    }

    private static volatile boolean active = false;
    private static volatile List<BindingCandidate> candidates = List.of();

    
    public static void accept(BindingSessionPayload payload) {
        active = payload.active();
        candidates = payload.candidates();
    }

    
    public static void clear() {
        active = false;
        candidates = List.of();
    }

    public static boolean isActive() {
        return active;
    }

    public static List<BindingCandidate> getCandidates() {
        return candidates;
    }
}
