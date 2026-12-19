package com.camoalabaster;

import com.camoalabaster.mind.OracleDeck;
import com.camoalabaster.mind.StandardTarotDeck;
import com.camoalabaster.model.TarotCard;

// Ingestion imports to sanity check calls.
import com.camoalabaster.ingestion.DrudgeProvider;
import com.camoalabaster.ingestion.RssFeedProvider;
import com.camoalabaster.ingestion.RedditProvider;

public class Main {
    public static void main(String[] args) {
        OracleDeck<TarotCard> deck = new StandardTarotDeck();

        System.out.println("=== Camo Alabaster: Morning Tarot Pull ===");
        for (int i = 1; i <= 3; i++) {
            TarotCard pull = deck.draw();
            System.out.println("Pull " + i + ": " + pull.description());
        }

        // Just making sure some of the basic calls work before moving forward.
        // Also, I know my git commit message is kinda terrible.
        // Basic Drudge call:
        // DrudgeProvider drudgeTestCall = new DrudgeProvider(2);
        // System.out.println(drudgeTestCall.fetch());
        // This works.

        // Example RSS call:
        // RssFeedProvider rssTestCall = new RssFeedProvider("Nature", "https://nature.com", 1);
        // System.out.println(rssTestCall.fetch());
        // Runtime exception; HTTP 301

        // Works, but this warning is displayed.
        // SLF4J: No SLF4J providers were found.
        //        SLF4J: Defaulting to no-operation (NOP) logger implementation
        // SLF4J: See https://www.slf4j.org/codes.html#noProviders for further details.

        // RssFeedProvider anotherRssTestCall = new RssFeedProvider("Nature", "https://www.nature.com/nature.rss", 1);
        // System.out.println(anotherRssTestCall.fetch());
        // Works but displays this error. (I don't even know if this is the rss feed "we" will end up using.)
        // SLF4J: No SLF4J providers were found.
        //        SLF4J: Defaulting to no-operation (NOP) logger implementation
        // SLF4J: See https://www.slf4j.org/codes.html#noProviders for further details.

        // Ugh... psychology today's rss feed is dead too. Hm...
        // Forget it, just need to refactor ingestion for the right combination of content.

        // Wtf did I push yesterday?
         RssFeedProvider anotherRssTestCall = new RssFeedProvider("Science", "https://www.science.org/rss/news_current.xml", 1);
         System.out.println(anotherRssTestCall.fetch());
         // (Works.)

        // So... the list so far.
            // drudge
            // npr
            // hnrss.org
            // arxiv
            // nasa
            // usgs
            // nature
            // science
            // wikipedia's main page/featured

        // For weirdness:
            // the occult encyclopedia main page/featured
            // erowid?
            // uncyclopedia?

        // Hm... just gotta go slow.
        // Maybe just drudge with tarot filter first.
        //
        // I also need to add either a tarot card api or build a little database myself for her
        // for filtering interpretations.
        // Also, my Gem is sta rting to hallucinate and/or glitch on the given thread.
        // So, setting the thread up again is going to be pure hell.
        // https://www.youtube.com/watch?v=QI8VrXkffcg


        RssFeedProvider nextRssTestCall = new RssFeedProvider("Science", "https://www.science.org/rss/news_current.xml", 1);
        System.out.println(nextRssTestCall.fetch());

        // Basic reddit call:
        // RedditProvider redditTestCall = new RedditProvider("Reddit", "https://reddit.com", 1);
        // System.out.println(redditTestCall.fetch());
        // Nope. reddit murdered their rss feed. Nevermind. Can't keep that.

        // Also also, just going let this branch dangle...
    }
}