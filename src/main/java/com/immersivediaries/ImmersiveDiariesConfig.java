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

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

/**
 * WHAT: Every setting Immersive Diaries has.
 * FUNCTION: Each method is one setting. The @ConfigItem above it gives its keyName (how it's saved), its name and
 * description (what you see), and the body, like return true;, is the default. RuneLite builds the settings
 * screen from this and saves your choices per player.
 * WHY: A few simple switches, so people can keep the parts they like.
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
	 * WHAT: A full ceremony in the region's style when you finish every task in a diary tier.
	 * FUNCTION: RuneLite calls this to read what you picked. return true; is the default.
	 * WHY: Finishing a whole tier takes a lot of work, so it deserves a big moment.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "tierCeremony", name = "Tier ceremony", description = "A burst of light and particles in the region's style when you finish a whole diary tier", position = 0)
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
	@ConfigItem(keyName = "taskSparkle", name = "Task sparkle", description = "A small sparkle and pop in the region's colour for each diary task you finish", position = 1)
	default boolean taskSparkle()
	{
		return true;
	}

	/**
	 * WHAT: Shows the Immersive Diaries panel in RuneLite's sidebar.
	 * FUNCTION: RuneLite calls this to read what you picked. return true; is the default.
	 * WHY: The panel has the Preview, Report bug and Suggest buttons, but some people like a tidy sidebar.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "showPanel", name = "Sidebar panel", description = "Show the Immersive Diaries panel, with Preview, Report bug and Suggest buttons", position = 2)
	default boolean showPanel()
	{
		return true;
	}

	/**
	 * WHAT: How big every effect is, from 25% to 300%. It's a slider in the sidebar panel.
	 * FUNCTION: RuneLite calls this to read what you picked. return 100; is the default. The @Range keeps it between
	 * MIN_EFFECT_SIZE and MAX_EFFECT_SIZE, and the plugin multiplies every glow and burst by it.
	 * WHY: Some like a huge celebration, some like it quiet; this lets anyone tune it.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@Range(min = MIN_EFFECT_SIZE, max = MAX_EFFECT_SIZE)
	@Units(Units.PERCENT)
	@ConfigItem(keyName = "effectSize", name = "Effect size", description = "How big every effect is, from 25% to 300%. Also a slider in the sidebar panel.", position = 3)
	default int effectSize()
	{
		return 100;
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
	@ConfigItem(keyName = "scaleWithTier", name = "Scale with the tier", description = "Harder tiers get a bigger ceremony: Easy is the smallest, Elite the biggest", position = 4)
	default boolean scaleWithTier()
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
	@ConfigItem(keyName = "rewardFlight", name = "Reward arrives", description = "Your diary reward, like Varrock armour, flies from the person who gives it to you", position = 5)
	default boolean rewardFlight()
	{
		return true;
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
	@ConfigItem(keyName = "groundRings", name = "Ground rings", description = "The ring that spreads across the ground around you. Turn off to hide it; everything else still plays.", position = 6)
	default boolean groundRings()
	{
		return true;
	}
}
