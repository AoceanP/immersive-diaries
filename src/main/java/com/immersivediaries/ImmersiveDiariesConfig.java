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

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

/**
 * WHAT: Every setting Immersive Diaries has, grouped into Ceremony, Look, Rewards and Messages.
 * FUNCTION: Each method is one setting, grouped into sections by @ConfigSection. The @ConfigItem above it gives its
 * keyName (how it's saved), its name and description (what you see) and its section, and the body, like
 * return true;, is the default. RuneLite builds the settings screen from this and saves your choices per player.
 * WHY: A few simple switches, so people can keep the parts they like and tune the look.
 * PRE: Not applicable.
 * POST: Not applicable.
 * RETURN: Not applicable.
 * THROWS: Nothing.
 */
@ConfigGroup(ImmersiveDiariesConfig.CONFIG_GROUP)
public interface ImmersiveDiariesConfig extends Config
{
	/** The name every setting is saved under. Never change it, or people lose their settings. */
	String CONFIG_GROUP = "immersivediaries";
	/** The smallest and biggest the Effect size slider goes, in percent. */
	int MIN_EFFECT_SIZE = 25;
	int MAX_EFFECT_SIZE = 300;

	/**
	 * WHAT: The ceremony styles you can pick from.
	 * FUNCTION: Each value has the label you see: Classic, Fireworks or Starfall. Ceremonies.play() draws each one.
	 * WHY: People like different looks; more styles can be added here later.
	 * PRE: Not applicable.
	 * POST: Not applicable.
	 * RETURN: Not applicable.
	 * THROWS: Nothing.
	 */
	enum EffectStyle
	{
		CLASSIC("Classic"), FIREWORKS("Fireworks"), STARFALL("Starfall");

		private final String label;

		/**
		 * WHAT: Sets up one style.
		 * FUNCTION: It stores the label shown in the settings and the panel.
		 * WHY: Each constant passes its own label.
		 * PRE: label is not null.
		 * POST: The style is ready to use.
		 * RETURN: Nothing (a constructor).
		 * THROWS: Nothing.
		 */
		EffectStyle(String label)
		{
			this.label = label;
		}

		/**
		 * WHAT: The text shown for this style.
		 * FUNCTION: return label; so the dropdown shows "Fireworks" instead of FIREWORKS.
		 * WHY: It reads nicer in the settings.
		 * PRE: None.
		 * POST: Nothing changes.
		 * RETURN: the label
		 * THROWS: Nothing.
		 */
		@Override
		public String toString()
		{
			return label;
		}
	}

	/** Settings section: Task sparkles, tier ceremonies and how big they are */
	@ConfigSection(name = "Ceremony", description = "Task sparkles, tier ceremonies and how big they are", position = 0)
	String ceremonySection = "ceremony";

	/** Settings section: Region colours, your own colour, and the ring on the ground */
	@ConfigSection(name = "Look", description = "Region colours, your own colour, and the ring on the ground", position = 1)
	String lookSection = "look";

	/** Settings section: Your diary reward arriving */
	@ConfigSection(name = "Rewards", description = "Your diary reward arriving", position = 2)
	String rewardSection = "reward";

	/** Settings section: Region complete messages and the sidebar panel */
	@ConfigSection(name = "Messages and panel", description = "Region complete messages and the sidebar panel", position = 3)
	String messageSection = "message";

	/**
	 * WHAT: A full ceremony in the region's style when you finish every task in a diary tier.
	 * FUNCTION: RuneLite calls this to read what you picked. return true; is the default.
	 * WHY: Finishing a whole tier takes a lot of work, so it deserves a big moment.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "tierCeremony", name = "Tier ceremony", description = "A burst of light and particles in the region's style when you finish a whole diary tier", section = ceremonySection, position = 0)
	default boolean tierCeremony()
	{
		return true;
	}

	/**
	 * WHAT: A small sparkle and pop for each diary task you finish.
	 * FUNCTION: RuneLite calls this to read what you picked. return true; is the default.
	 * WHY: Each task is a small win on the way to the tier.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "taskSparkle", name = "Task sparkle", description = "A small sparkle and pop in the region's colour for each diary task you finish", section = ceremonySection, position = 1)
	default boolean taskSparkle()
	{
		return true;
	}

	/**
	 * WHAT: Harder diary tiers get a bigger ceremony.
	 * FUNCTION: RuneLite calls this to read what you picked. return true; is the default.
	 * WHY: An Elite diary is far more work than an Easy one, so it should feel like it.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "scaleWithTier", name = "Scale with the tier", description = "Harder tiers get a bigger ceremony: Easy is the smallest, Elite the biggest", section = ceremonySection, position = 2)
	default boolean scaleWithTier()
	{
		return true;
	}

	/**
	 * WHAT: How big every effect is, from 25% to 300%. It's also a slider in the sidebar panel.
	 * FUNCTION: RuneLite calls this to read what you picked. return 100; is the default.
	 * WHY: Some like a huge celebration, some like it quiet; this lets anyone tune it.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@Range(min = MIN_EFFECT_SIZE, max = MAX_EFFECT_SIZE)
	@Units(Units.PERCENT)
	@ConfigItem(keyName = "effectSize", name = "Effect size", description = "How big every effect is, from 25% to 300%. Also a slider in the sidebar panel.", section = ceremonySection, position = 3)
	default int effectSize()
	{
		return 100;
	}

	/**
	 * WHAT: Each region uses its own colour.
	 * FUNCTION: RuneLite calls this to read what you picked. return true; is the default.
	 * WHY: The region colours make each diary feel different, but some prefer one colour everywhere.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "useRegionColours", name = "Use region colours", description = "Each region uses its own colour: sand for the Desert, ice for Fremennik. Turn off to use your own colour everywhere.", section = lookSection, position = 4)
	default boolean useRegionColours()
	{
		return true;
	}

	/**
	 * WHAT: The colour used for every region when Use region colours is off. Gold unless you pick another.
	 * FUNCTION: RuneLite calls this to read what you picked. return new Color(0xFFD84A); is the default.
	 * WHY: Lets people pick their own colour.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "customColour", name = "Your colour", description = "The colour used everywhere when Use region colours is off", section = lookSection, position = 5)
	default Color customColour()
	{
		return new Color(0xFFD84A);
	}

	/**
	 * WHAT: The ring that spreads across the ground around you during a ceremony.
	 * FUNCTION: RuneLite calls this to read what you picked. return true; is the default.
	 * WHY: Some people don't like the circles (it was asked for in Immersive Skilling too), so they can be hidden.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "groundRings", name = "Ground rings", description = "The ring that spreads across the ground around you. Turn off to hide it; everything else still plays.", section = lookSection, position = 6)
	default boolean groundRings()
	{
		return true;
	}

	/**
	 * WHAT: Your diary reward flies from the person who hands it over to you.
	 * FUNCTION: RuneLite calls this to read what you picked. return true; is the default.
	 * WHY: Getting the reward is the payoff of the whole tier.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "rewardFlight", name = "Reward arrives", description = "Your diary reward, like Varrock armour, flies from the person who gives it to you", section = rewardSection, position = 7)
	default boolean rewardFlight()
	{
		return true;
	}

	/**
	 * WHAT: Finishing a region's Elite tier gets an even bigger ceremony and a chat message.
	 * FUNCTION: RuneLite calls this to read what you picked. return true; is the default.
	 * WHY: Completing every tier of a region is a huge milestone.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "regionComplete", name = "Region complete", description = "Finishing a region's Elite tier gets an even bigger ceremony and a chat message", section = messageSection, position = 8)
	default boolean regionComplete()
	{
		return true;
	}

	/**
	 * WHAT: Shows the Immersive Diaries panel in RuneLite's sidebar.
	 * FUNCTION: RuneLite calls this to read what you picked. return true; is the default.
	 * WHY: The panel has the slider and buttons, but some people like a tidy sidebar.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "showPanel", name = "Sidebar panel", description = "Show the Immersive Diaries panel, with the size slider, Preview, Report bug and Suggest", section = messageSection, position = 9)
	default boolean showPanel()
	{
		return true;
	}

	/**
	 * WHAT: Which ceremony style plays: Classic, Fireworks or Starfall.
	 * FUNCTION: RuneLite calls this to read what you picked. return EffectStyle.CLASSIC; is the default. It's also three
	 * buttons in the sidebar panel.
	 * WHY: People like different looks; the colour, size and ring settings work with every style.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "effectStyle", name = "Style", description = "How the ceremony looks: Classic, Fireworks or Starfall. Also buttons in the sidebar panel.", section = ceremonySection, position = 1)
	default EffectStyle effectStyle()
	{
		return EffectStyle.CLASSIC;
	}
}
