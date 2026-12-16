package com.camoalabaster.ingestion;

import com.camoalabaster.model.Headline;
import java.util.List;

public interface FeedProvider {
    String sourceName();
    List<Headline> fetch();
}