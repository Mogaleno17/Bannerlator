package com.winlator.star.core;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GPUInformationDriverPolicyTest {
    @Test
    public void panvkIsAllowedOnMali() {
        assertTrue(GpuDriverPolicy.isCustomDriverAllowedForGpu("PanVK r11", "ARM", "Mali-G77"));
    }

    @Test
    public void nonPanvkDriverIsNotProbedOnMali() {
        assertFalse(GpuDriverPolicy.isCustomDriverAllowedForGpu("custom-vulkan", "Mesa", "Mali-G77"));
    }

    @Test
    public void turnipIsNotOfferedOnMaliOrXclipse() {
        assertFalse(GpuDriverPolicy.isCustomDriverAllowedForGpu("turnip25.1.0", "Mesa", "Mali-G77"));
        assertFalse(GpuDriverPolicy.isCustomDriverAllowedForGpu("turnip25.1.0", "Mesa", "Xclipse 920"));
    }

    @Test
    public void customNonQualcommDriverCanBeProbedOnXclipse() {
        assertTrue(GpuDriverPolicy.isCustomDriverAllowedForGpu("xclipse-custom", "Samsung", "Xclipse 920"));
    }

    @Test
    public void qualcommBlobIsNotProbedOnXclipse() {
        assertFalse(GpuDriverPolicy.isCustomDriverAllowedForGpu("v819", "Qualcomm", "Xclipse 920"));
    }

    @Test
    public void turnipRemainsAllowedOnAdreno() {
        assertTrue(GpuDriverPolicy.isCustomDriverAllowedForGpu("turnip25.1.0", "Mesa", "Adreno 750"));
    }

    @Test
    public void unknownNonAdrenoGpuDoesNotAcceptCustomDriver() {
        assertFalse(GpuDriverPolicy.isCustomDriverAllowedForGpu("custom", "Mesa", "Unknown GPU"));
    }
}
