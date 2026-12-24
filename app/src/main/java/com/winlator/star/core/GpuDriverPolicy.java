package com.winlator.star.core;

/**
 * Pure GPU/driver compatibility gate used before probing an Android Vulkan ICD.
 *
 * Keep proprietary Qualcomm ICDs off non-Adreno devices: some vendor libraries can abort during
 * initialization. PanVK is the Mali custom-driver path; Xclipse can use System or a custom Android
 * ICD after the real Vulkan probe confirms it loads. Turnip is Adreno-only.
 */
final class GpuDriverPolicy {
    private GpuDriverPolicy() {}

    static boolean isCustomDriverAllowedForGpu(String identity, String vendor, String systemRenderer) {
        String id = identity == null ? "" : identity.toLowerCase(java.util.Locale.ROOT);
        String gpu = systemRenderer == null ? "" : systemRenderer.toLowerCase(java.util.Locale.ROOT);
        boolean adreno = gpu.contains("adreno");
        boolean mali = gpu.contains("mali");
        boolean xclipse = gpu.contains("xclipse");

        if (adreno) return true;
        if (id.contains("turnip")) return false;
        if ("qualcomm".equalsIgnoreCase(vendor)) return false;
        if (mali) return id.contains("panvk");
        return xclipse;
    }
}
