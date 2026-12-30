package com.gali.ae2_auto_pattern_upload.client.gui;
import java.util.*; import net.minecraft.client.gui.*;
public class GuiProviderSelect {
    static class GroupEntry {
        int count,totalSlots;
        boolean pinned,canInstallCard;
        String name;
    }
    int page;
    String query;
    List<GroupEntry> filtered;
    GuiTextField searchBox,mappingField;
    protected String translate(String k){return k;}
}
