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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/**
 * WHAT: Tests reading the diary chat lines, the pops and each region's look, without a game client.
 * FUNCTION: Each test feeds Diaries a chat line or a region and checks what comes back.
 * WHY: If a chat line stops matching, nothing would play, so it's worth checking.
 * PRE: None.
 * POST: Nothing changes.
 * RETURN: Nothing.
 * THROWS: Nothing.
 */
public class DiariesTest
{
	@Test
	public void aFinishedTaskIsRead()
	{
		Diaries.Completion c = Diaries.read("Well done! You have completed an easy task in the Varrock area. Your Achievement Diary has been updated.");
		assertEquals("Easy", c.tier);
		assertEquals("Varrock", c.region);
		assertFalse(c.wholeTier);
		assertEquals("Varrock easy task done", Diaries.popText(c));
	}

	@Test
	public void aFinishedTierIsRead()
	{
		Diaries.Completion c = Diaries.read("Congratulations! You have completed all of the <col=ff0000>hard</col> tasks in the "
			+ "Lumbridge & Draynor area. Speak to Hatius Cosaintus to claim your reward.");
		assertEquals("Hard", c.tier);
		assertEquals("Lumbridge & Draynor", c.region);
		assertTrue(c.wholeTier);
		assertEquals("Lumbridge & Draynor Hard Diary complete!", Diaries.popText(c));
	}

	@Test
	public void otherMessagesAreIgnored()
	{
		assertNull(Diaries.read("Welcome to Old School RuneScape."));
		assertNull(Diaries.read(null));
	}

	@Test
	public void eachRegionHasItsOwnLook()
	{
		assertEquals(Diaries.SAND_COLOUR, Diaries.themeFor("Desert").colour);
		assertEquals(Particles.Kind.DUST, Diaries.themeFor("Desert").main);
		assertEquals(Diaries.ICE_COLOUR, Diaries.themeFor("Fremennik").colour);
		assertEquals(Particles.Kind.SMOKE, Diaries.themeFor("Morytania").main);
		assertEquals("unknown regions are gold", Diaries.GOLD_COLOUR, Diaries.themeFor("Somewhere new").colour);
		assertEquals(Diaries.GOLD_COLOUR, Diaries.themeFor(null).colour);
	}

	@Test
	public void bugReportsCarryTheVersion()
	{
		String link = DiaryPanel.bugLink();
		assertTrue(link, link.startsWith("https://github.com/AoceanP/immersive-diaries/issues/new?labels=bug&body="));
		assertTrue(link, link.contains("Plugin%20version%3A%20" + ImmersiveDiariesPlugin.PLUGIN_VERSION));
	}
}
