package com.example.feedreader.rss.ui.nodes;

import com.example.rss.ui.model.FeedEntryVm;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.Children;
import org.openide.util.lookup.Lookups;

public class FeedEntryNode extends AbstractNode {

    private final FeedEntryVm entry;

    public FeedEntryNode(FeedEntryVm entry) {
        super(Children.LEAF, Lookups.singleton(entry));
        this.entry = entry;
        setDisplayName(entry.title());
    }

    public FeedEntryVm getEntry() {
        return entry;
    }
}
