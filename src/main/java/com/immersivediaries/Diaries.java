/*
 * Copyright (c) 2026, AoceanP <https://github.com/AoceanP>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.immersivediaries;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.runelite.client.util.Text;

/**
 * WHAT: Reads the game's diary chat lines, and gives each region its own look.
 * FUNCTION: read() turns a chat line like "You have completed an easy task in the Varrock area" into a Completion
 * (which tier, which region, and whether it was one task or the whole tier). themeFor() gives that region's colour
 * and particles, so Varrock glitters gold while the Desert swirls with sand.
 * WHY: Kept apart from the plugin as plain logic, so it can all be tested without a game client.
 * PRE: Not applicable.
 * POST: Not applicable.
 * RETURN: Not applicable.
 * THROWS: Nothing.
 */
final class Diaries
{
	/** The game's line when you finish one task; group 1 is the tier, group 2 the region. */
	private static final Pattern TASK_PATTERN = Pattern.compile("completed an? (easy|medium|hard|elite) task in the (.+?) area");
	/** The game's line when you finish every task in a tier; group 1 is the tier, group 2 the region. */
	private static final Pattern TIER_PATTERN = Pattern.compile("completed all of the (easy|medium|hard|elite) tasks in the (.+?) area");

	/** How big the tier ceremony is for each tier, 1.0 being normal. */
	static final double EASY_SCALE = 0.8;
	static final double MEDIUM_SCALE = 1.0;
	static final double HARD_SCALE = 1.35;
	static final double ELITE_SCALE = 1.8;

	/** Each region's diary reward (its name starts with these words) and the region it belongs to. */
	private static final String[][] REWARDS = {
		{"varrock armour", "Varrock"}, {"explorer's ring", "Lumbridge & Draynor"}, {"karamja gloves", "Karamja"},
		{"ardougne cloak", "Ardougne"}, {"desert amulet", "Desert"}, {"falador shield", "Falador"},
		{"fremennik sea boots", "Fremennik"}, {"kandarin headgear", "Kandarin"}, {"rada's blessing", "Kourend & Kebos"},
		{"morytania legs", "Morytania"}, {"western banner", "Western Provinces"}, {"wilderness sword", "Wilderness"}};

	/** Region colours, as 0xRRGGBB. */
	static final int GOLD_COLOUR = 0xFFD84A;
	static final int SAND_COLOUR = 0xE8B060;
	static final int ICE_COLOUR = 0xBFE6FF;
	static final int LEAF_COLOUR = 0x8CD870;
	static final int CRIMSON_COLOUR = 0xE0484A;
	static final int SHADOW_COLOUR = 0x7CC080;
	static final int ROYAL_COLOUR = 0xB070FF;
	static final int WHITE_COLOUR = 0xF0F5FF;
	static final int EMBER_COLOUR = 0xFF7A30;

	/**
	 * WHAT: One finished diary task or tier: which tier, which region, and whether it was the whole tier.
	 * FUNCTION: Plain final fields; read() makes these.
	 * WHY: The plugin plays a small sparkle for a task and a full ceremony for a whole tier.
	 * PRE: Not applicable.
	 * POST: Not applicable.
	 * RETURN: Not applicable.
	 * THROWS: Nothing.
	 */
	static final class Completion
	{
		final String tier;
		final String region;
		final boolean wholeTier;

		/**
		 * WHAT: Records one completion.
		 * FUNCTION: It stores the tier, the region and wholeTier.
		 * WHY: Made by read().
		 * PRE: tier and region are not null.
		 * POST: The completion exists.
		 * RETURN: Nothing (a constructor).
		 * THROWS: Nothing.
		 */
		Completion(String tier, String region, boolean wholeTier)
		{
			this.tier = tier;
			this.region = region;
			this.wholeTier = wholeTier;
		}
	}

	/**
	 * WHAT: A region's look: its colour and its two kinds of particle.
	 * FUNCTION: colour tints the glow and ring, main is the region's signature particle (like DUST for sand) and
	 * extra adds a second touch (like EMBER for the desert sun).
	 * WHY: So finishing a diary in each region feels different.
	 * PRE: Not applicable.
	 * POST: Not applicable.
	 * RETURN: Not applicable.
	 * THROWS: Nothing.
	 */
	static final class Theme
	{
		final int colour;
		final Particles.Kind main;
		final Particles.Kind extra;

		/**
		 * WHAT: Sets up a region's look.
		 * FUNCTION: It stores the colour and the two particle kinds.
		 * WHY: Made by themeFor().
		 * PRE: main and extra are not null.
		 * POST: The theme exists.
		 * RETURN: Nothing (a constructor).
		 * THROWS: Nothing.
		 */
		Theme(int colour, Particles.Kind main, Particles.Kind extra)
		{
			this.colour = colour;
			this.main = main;
			this.extra = extra;
		}
	}

	/**
	 * WHAT: A private constructor, so nobody makes a Diaries object.
	 * FUNCTION: It's empty on purpose; the class only has static helpers.
	 * WHY: There's nothing to create.
	 * PRE: None.
	 * POST: Nothing changes; this is never called.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	private Diaries()
	{
	}

	/**
	 * WHAT: Reads a diary chat line.
	 * FUNCTION: Text.removeTags() strips the game's colour tags first. TIER_PATTERN is checked before TASK_PATTERN,
	 * since finishing a whole tier is the bigger news. Whichever matches gives the tier and the region; the tier is
	 * capitalised, so "easy" becomes "Easy".
	 * WHY: The game says exactly what you finished, so nothing has to be guessed.
	 * PRE: message may be null.
	 * POST: Nothing changes.
	 * RETURN: the completion, or null when it isn't a diary line
	 * THROWS: Nothing.
	 */
	static Completion read(String message)
	{
		if (message == null)
		{
			return null;
		}
		String text = Text.removeTags(message);
		Matcher tier = TIER_PATTERN.matcher(text);
		if (tier.find())
		{
			return new Completion(capitalise(tier.group(1)), tier.group(2).trim(), true);
		}
		Matcher task = TASK_PATTERN.matcher(text);
		if (task.find())
		{
			return new Completion(capitalise(task.group(1)), task.group(2).trim(), false);
		}
		return null;
	}

	/**
	 * WHAT: The pop for a finished task or tier.
	 * FUNCTION: A whole tier reads "Varrock Easy Diary complete!", and a single task reads "Varrock easy task done".
	 * WHY: Kept on its own so it can be tested.
	 * PRE: c is not null.
	 * POST: Nothing changes.
	 * RETURN: the text
	 * THROWS: Nothing.
	 */
	static String popText(Completion c)
	{
		return c.wholeTier ? c.region + " " + c.tier + " Diary complete!"
			: c.region + " " + c.tier.toLowerCase(Locale.ROOT) + " task done";
	}

	/**
	 * WHAT: A region's look.
	 * FUNCTION: It lowercases the region and checks which one it contains. For example "desert" gets SAND_COLOUR with
	 * DUST and EMBER, "fremennik" gets ICE_COLOUR with MOTE and DROPLET, and "morytania" gets SHADOW_COLOUR with SMOKE
	 * and MAGIC. Anything it doesn't know gets gold glints.
	 * WHY: Each region feels like its own place.
	 * PRE: region may be null.
	 * POST: Nothing changes.
	 * RETURN: the theme
	 * THROWS: Nothing.
	 */
	static Theme themeFor(String region)
	{
		String r = region == null ? "" : region.toLowerCase(Locale.ROOT);
		if (r.contains("desert"))
		{
			return new Theme(SAND_COLOUR, Particles.Kind.DUST, Particles.Kind.EMBER);
		}
		if (r.contains("fremennik"))
		{
			return new Theme(ICE_COLOUR, Particles.Kind.MOTE, Particles.Kind.DROPLET);
		}
		if (r.contains("morytania"))
		{
			return new Theme(SHADOW_COLOUR, Particles.Kind.SMOKE, Particles.Kind.MAGIC);
		}
		if (r.contains("wilderness"))
		{
			return new Theme(EMBER_COLOUR, Particles.Kind.EMBER, Particles.Kind.SMOKE);
		}
		if (r.contains("kourend"))
		{
			return new Theme(CRIMSON_COLOUR, Particles.Kind.GLINT, Particles.Kind.EMBER);
		}
		if (r.contains("karamja") || r.contains("kandarin") || r.contains("western") || r.contains("lumbridge"))
		{
			return new Theme(LEAF_COLOUR, Particles.Kind.LEAF, Particles.Kind.FALLING_LEAF);
		}
		if (r.contains("ardougne"))
		{
			return new Theme(ROYAL_COLOUR, Particles.Kind.GLINT, Particles.Kind.MAGIC);
		}
		if (r.contains("falador"))
		{
			return new Theme(WHITE_COLOUR, Particles.Kind.MOTE, Particles.Kind.GLINT);
		}
		return new Theme(GOLD_COLOUR, Particles.Kind.GLINT, Particles.Kind.SPARK);
	}

	/**
	 * WHAT: How big the tier ceremony is for a tier.
	 * FUNCTION: A switch on the lowercased tier: "easy" is EASY_SCALE, "hard" HARD_SCALE, "elite" ELITE_SCALE, and
	 * anything else (medium) MEDIUM_SCALE.
	 * WHY: Elite takes far more work than Easy, so it gets the biggest moment.
	 * PRE: tier may be null.
	 * POST: Nothing changes.
	 * RETURN: the size multiplier
	 * THROWS: Nothing.
	 */
	static double tierScale(String tier)
	{
		switch (tier == null ? "" : tier.toLowerCase(Locale.ROOT))
		{
			case "easy":
				return EASY_SCALE;
			case "hard":
				return HARD_SCALE;
			case "elite":
				return ELITE_SCALE;
			default:
				return MEDIUM_SCALE;
		}
	}

	/**
	 * WHAT: Whether a tier is Elite, the last tier of a region.
	 * FUNCTION: "elite".equalsIgnoreCase(tier).
	 * WHY: Finishing Elite means you've reached the end of that region's diary.
	 * PRE: tier may be null.
	 * POST: Nothing changes.
	 * RETURN: true for Elite
	 * THROWS: Nothing.
	 */
	static boolean isElite(String tier)
	{
		return "elite".equalsIgnoreCase(tier);
	}

	/**
	 * WHAT: The chat line for finishing a whole region.
	 * FUNCTION: It puts the region's name into the sentence.
	 * WHY: Kept on its own so it can be tested.
	 * PRE: region is not null.
	 * POST: Nothing changes.
	 * RETURN: the line, like "You've completed the Varrock Achievement Diary, all the way to Elite!"
	 * THROWS: Nothing.
	 */
	static String regionCompleteText(String region)
	{
		return "You've completed the " + region + " Achievement Diary, all the way to Elite!";
	}

	/**
	 * WHAT: Which region a diary reward belongs to, from the item's name.
	 * FUNCTION: It lowercases the name and checks it against REWARDS, so "Varrock armour 3" starts with "varrock
	 * armour" and belongs to Varrock.
	 * WHY: The reward flies in with its own region's particles.
	 * PRE: itemName may be null.
	 * POST: Nothing changes.
	 * RETURN: the region, or null when it isn't a diary reward
	 * THROWS: Nothing.
	 */
	static String rewardRegion(String itemName)
	{
		String n = itemName == null ? "" : itemName.toLowerCase(Locale.ROOT);
		for (String[] reward : REWARDS)
		{
			if (n.startsWith(reward[0]))
			{
				return reward[1];
			}
		}
		return null;
	}

	/**
	 * WHAT: Capitalises the first letter.
	 * FUNCTION: The first character goes to upper case and the rest stays as it was.
	 * WHY: The game writes tiers in lower case, but "Easy Diary" reads better.
	 * PRE: s is not null or empty.
	 * POST: Nothing changes.
	 * RETURN: the capitalised text
	 * THROWS: Nothing.
	 */
	private static String capitalise(String s)
	{
		return s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1);
	}
}
