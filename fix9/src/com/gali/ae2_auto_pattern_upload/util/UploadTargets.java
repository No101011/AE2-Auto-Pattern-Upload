package com.gali.ae2_auto_pattern_upload.util;

import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.helpers.IInterfaceHost;
import java.util.ArrayList;
import java.util.List;

/** Upload-only view. Duplicate detection and recall still use the full catalog. */
public final class UploadTargets {
    private UploadTargets() {}

    private static boolean eligible(ICraftingProvider provider) {
        // Normal and AE2FC dual interfaces inherit the same terminal display setting.
        return !(provider instanceof IInterfaceHost) || ((IInterfaceHost) provider).shouldDisplay();
    }

    public static List<ProviderCatalog.Entry> collect(IGrid grid) {
        List<ProviderCatalog.Entry> candidates = new ArrayList<>();
        // P2P outputs have already been resolved to the owner of the patterns.
        for (ProviderCatalog.Entry entry : ProviderCatalog.collect(grid)) {
            if (eligible(entry.provider)) candidates.add(entry);
        }
        return candidates;
    }
}
