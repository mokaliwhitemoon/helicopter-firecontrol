package com.helicopter.firecontrol.control;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;







class FlightRuntimeTest {

    @Test
    void ThrustSink_可以注入() {
        
        FlightRuntime.ThrustSink sink = new FlightRuntime.ThrustSink() {
            @Override
            public void apply(net.minecraft.core.BlockPos pos, double[] force) {
            }

            @Override
            public void cutAll() {
            }
        };
        assertNotNull(sink);
    }
}
