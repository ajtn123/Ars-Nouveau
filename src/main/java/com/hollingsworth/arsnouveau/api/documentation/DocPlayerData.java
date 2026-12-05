package com.hollingsworth.arsnouveau.api.documentation;

import com.hollingsworth.arsnouveau.client.gui.documentation.BaseDocScreen;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public class DocPlayerData {

    public static Identifier lastOpenedEntry = null;
    public static int lastOpenedPage = 0;
    public static BaseDocScreen previousScreen = null;

    public static List<Identifier> bookmarks = new ArrayList<>();


}
