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

	/**
	 * WHAT: How many particles the diary effects make.
	 * FUNCTION: Each value has the label you see and a multiplier: 0.5, 1.0 or 1.8.
	 * WHY: Some like a big burst, some like it quiet.
	 * PRE: Not applicable.
	 * POST: Not applicable.
	 * RETURN: Not applicable.
	 * THROWS: Nothing.
	 */
	enum Amount
	{
		SUBTLE("Subtle", 0.5), NORMAL("Normal", 1.0), LOTS("Lots", 1.8);

		private final String label;
		private final double scale;

		/**
		 * WHAT: Sets up one option.
		 * FUNCTION: It stores the values each option above is listed with.
		 * WHY: Each constant passes its own label and multiplier.
		 * PRE: scale is more than 0.
		 * POST: The option is ready to use.
		 * RETURN: Nothing (a constructor).
		 * THROWS: Nothing.
		 */
		Amount(String label, double scale)
		{
			this.label = label;
			this.scale = scale;
		}

		/**
		 * WHAT: How much this option scales the particles.
		 * FUNCTION: return scale; hands back the multiplier.
		 * WHY: Every burst is multiplied by it.
		 * PRE: None.
		 * POST: Nothing changes.
		 * RETURN: 0.5, 1.0 or 1.8
		 * THROWS: Nothing.
		 */
		double getScale()
		{
			return scale;
		}

		/**
		 * WHAT: The text shown for this option.
		 * FUNCTION: return label; so the dropdown shows "Normal" instead of NORMAL.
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
	 * WHAT: How many particles the diary effects make: Subtle, Normal or Lots.
	 * FUNCTION: RuneLite calls this to read what you picked. return Amount.NORMAL; is the default.
	 * WHY: Lets people dial the effect up or down.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: your choice
	 * THROWS: Nothing.
	 */
	@ConfigItem(keyName = "amount", name = "Effect amount", description = "How many particles the diary effects make", position = 3)
	default Amount amount()
	{
		return Amount.NORMAL;
	}
}
