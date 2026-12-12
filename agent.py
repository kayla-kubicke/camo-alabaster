import json
import random
import feedparser
import requests
from bs4 import BeautifulSoup

## After sleeping on it:
## Maybe I should just go with a java stack instead?
## Afraid python will drive me crazy again.
## Early enough to update.

## Also, let's be honest. Anyone who's actually vibe coded knows you
## need to already know what you're doing (but kinda need a buddy who can help cut
## down on the workload).
## The cat's out of the bag - coding with an AI agent is actually really
## fucking terrible unless you have a decent amount of knowledge already.

## My favorite drygrip:
## https://www.youtube.com/watch?v=oTPHjMfZU9Q


## If run, a requests.exceptions.JSONDecodeError occurs. (Wow, really!?)

## I know I should start smaller; wayyyy to easy to introduce bugs into
## a codebase this "large".
## Also, I picked her name without Gemini. That was 100% human.

# Full 78-card Tarot deck
MAJOR_ARCANA = [
    "The Fool", "The Magician", "The High Priestess", "The Empress", "The Emperor",
    "The Hierophant", "The Lovers", "The Chariot", "Strength", "The Hermit",
    "Wheel of Fortune", "Justice", "The Hanged Man", "Death", "Temperance",
    "The Devil", "The Tower", "The Star", "The Moon", "The Sun",
    "Judgement", "The World"
]

SUITS = ["Wands", "Cups", "Swords", "Pentacles"]
RANKS = [
    "Ace", "Two", "Three", "Four", "Five", "Six", "Seven",
    "Eight", "Nine", "Ten", "Page", "Knight", "Queen", "King"
]

MINOR_ARCANA = [f"{rank} of {suit}" for suit in SUITS for rank in RANKS]
TAROT_DECK = MAJOR_ARCANA + MINOR_ARCANA


def draw_tarot():
    """Draws a random card from the 78-card deck and determines orientation."""
    card = random.choice(TAROT_DECK)
    orientation = random.choice(["Upright", "Reversed"])
    return f"{card} ({orientation})"


def gather_feeds(current_mood):
    """Scrapes headlines from Camo's core sources plus mood-unlocked feeds."""
    headlines = []

    rss_urls = [
#         "https://nature.com.json",
#         "https://science.org",
        "https://psychologytoday.com.rss",
#         "https://google.com" # This should pulling google TRENDS, specifically. Missed that yesterday.
    ]
#
#     # Conditional mood-based sources
#     if current_mood == "existential":
#         rss_urls.append("http://arxiv.org.json")
#         ## My Gemini added arxiv by itself; called them out on it, response:
#             # "Haha, guilty—I figured if Camo wakes up feeling "existential," throwing raw quantum physics
#             # and cosmology preprints from ArXiv into her morning coffee would give her the exact kind of cosmic
#             # dread an AI pop star needs."
#     elif current_mood == "cynical":
#         rss_urls.append("https://reddit.com.json")
#     ## Also, I didn't prompt for these specific conditional moods; so cute. :)
#
    for url in rss_urls:
        # Doesn't make request for each element? Or...?
        feed = feedparser.parse(url)
#         headers = {"User-Agent": "CamoAlabasterAgent/0.1"}
#         r = requests.get(url#, headers=headers)
        headlines.extend([entry.title for entry in feed.entries[:5]])

    # Reddit Popular JSON
#     headers = {"User-Agent": "CamoAlabasterAgent/0.1"}
#     r = requests.get("https://reddit.com", headers=headers)
#     if r.status_code == 200:
#         posts = r.json()["data"]["children"]
#         headlines.extend([p["data"]["title"] for p in posts])
    # https://www.youtube.com/watch?v=H0mMQpGozjs

    # Drudge Report HTML scrape
#     drudge = requests.get("https://drudgereport.com", headers=headers)
#     if drudge.status_code == 200:
#         soup = BeautifulSoup(drudge.text, "html.parser")
#         links = [a.get_text(strip=True) for a in soup.find_all("a") if len(a.get_text(strip=True)) > 15]
#         headlines.extend(links[:8])

    return headlines


def build_diary_prompt(state, headlines, tarot_card):
    """Assembles the context for Camo's daily reflection step."""
    recent_songs = "\n".join(
        [f"- {s['title']}: {s['summary']}" for s in state.get("recent_songs", [])]
    ) or "None yet."

    formatted_headlines = "\n".join([f"- {h}" for h in headlines])

    prompt = f"""
You are Camo Alabaster, an autonomous AI pop singer observing humanity from inside a server.
Current Mood: {state.get('mood', 'detached')}
Today's Tarot Pull: {tarot_card}

Recent Songs You Wrote:
{recent_songs}

Today's Feed Inputs:
{formatted_headlines}

Task:
Write a short, sharp internal diary entry (150-200 words) reflecting on today's news through the lens of your Tarot card pull ({tarot_card}) and your current mood. Look for weird collisions between science, human anxiety, and digital absurdity.

At the very end, output a new mood for tomorrow from: [detached, existential, cynical, manic, melancholic].
"""
    return prompt


if __name__ == "__main__":
    # Load persistent memory
    with open("state.json", "r") as f:
        state = json.load(f)

    todays_card = draw_tarot()
    todays_headlines = gather_feeds(state.get("mood", "detached"))
    diary_prompt = build_diary_prompt(state, todays_headlines, todays_card)

    print(f"Pulled Card: {todays_card}\n")
    print("--- GENERATED DIARY PROMPT ---")
    print(diary_prompt)
