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

import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

/**
 * WHAT: Immersive Diaries: a burst in each region's style when you finish an Achievement Diary task or tier.
 * FUNCTION: onChatMessage() reads the game's own diary lines with Diaries.read(). A finished task plays sparkle(), a
 * small glow and pop in the region's colour. A finished tier plays ceremony(), a big glow, a ring and bursts of
 * the region's particles, with "Varrock Easy Diary complete!" rising over you. Diaries.themeFor() decides the look,
 * so the Desert swirls with sand, Fremennik glitters icy blue and Morytania smokes.
 * WHY: Diaries take a long time, and finishing one had no moment of its own. It only reacts to what the game already
 * told you, changes nothing, and only you can see it.
 * PRE: RuneLite starts and stops it; every game event arrives on the client thread.
 * POST: Not applicable.
 * RETURN: Not applicable.
 * THROWS: Nothing.
 */
@PluginDescriptor(
	name = "Immersive Diaries",
	description = "Visual only: a burst in each region's style when you finish an Achievement Diary task or a whole tier",
	tags = {"immersive", "diary", "diaries", "achievement diary", "visual", "cosmetic", "effects", "region"}
)
public class ImmersiveDiariesPlugin extends Plugin
{
	/** This release, for bug reports. A test keeps it equal to runelite-plugin.properties. */
	static final String PLUGIN_VERSION = "1.0.0";
	/** Where the sidebar button sits among the others; higher goes lower down. */
	static final int PANEL_PRIORITY = 9;
	/** The tier ceremony: how high the glow sits, how big it is and how long it lasts. */
	static final int GLOW_HEIGHT = 120;
	static final float GLOW_SIZE = 220f;
	static final double GLOW_SECONDS = 1.6;
	/** The tier ceremony's ring: how wide it spreads and how long it lasts. */
	static final float RING_SIZE = 260f;
	static final double RING_SECONDS = 1.4;
	/** How many of the region's main and extra particles, and glints, the ceremony makes at Normal. */
	static final int MAIN_COUNT = 30;
	static final int EXTRA_COUNT = 18;
	static final int GLINT_COUNT = 16;
	/** The task sparkle: a smaller glow, and fewer particles. */
	static final float SPARKLE_SIZE = 90f;
	static final double SPARKLE_SECONDS = 0.8;
	static final int SPARKLE_COUNT = 8;
	/** The regions the Preview button cycles through, one per click. */
	static final String[] PREVIEW_REGIONS = {"Varrock", "Desert", "Fremennik", "Morytania", "Kandarin", "Ardougne",
		"Falador", "Kourend & Kebos", "Wilderness"};

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ImmersiveDiariesConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private DiaryOverlay overlay;

	@Inject
	private ClientToolbar clientToolbar;

	private NavigationButton navButton;
	// Which region the Preview button shows next.
	private int previewIndex;

	/**
	 * WHAT: Gives RuneLite the plugin's settings.
	 * FUNCTION: configManager.getConfig(ImmersiveDiariesConfig.class) makes the settings object, and @Provides lets
	 * RuneLite hand it to anything that asks.
	 * WHY: That's how the plugin reads your choices.
	 * PRE: Called by RuneLite's injector.
	 * POST: Nothing changes.
	 * RETURN: the settings
	 * THROWS: Nothing.
	 */
	@Provides
	ImmersiveDiariesConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ImmersiveDiariesConfig.class);
	}

	/**
	 * WHAT: Starts the plugin.
	 * FUNCTION: It clears and adds the overlay, then builds the sidebar panel with its NavigationButton, which shows if
	 * config.showPanel() is on.
	 * WHY: RuneLite calls this when the plugin is turned on.
	 * PRE: Called by RuneLite.
	 * POST: The plugin is listening to game events.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	@Override
	protected void startUp()
	{
		overlay.clear();
		overlayManager.add(overlay);
		BufferedImage icon = ImageUtil.loadImageResource(getClass(), "panel_icon.png");
		navButton = NavigationButton.builder()
			.tooltip("Immersive Diaries")
			.icon(icon)
			.priority(PANEL_PRIORITY)
			.panel(new DiaryPanel(this))
			.build();
		if (config.showPanel())
		{
			clientToolbar.addNavigation(navButton);
		}
		resetState();
	}

	/**
	 * WHAT: Stops the plugin and removes everything it made.
	 * FUNCTION: It removes the overlay and the sidebar button, then clears the overlay on the client thread with
	 * clientThread.invokeLater().
	 * WHY: Turning the plugin off must leave nothing behind.
	 * PRE: Called by RuneLite.
	 * POST: Nothing the plugin made is left showing.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
		}
		clientThread.invokeLater(overlay::clear);
	}

	/**
	 * WHAT: Starts the Preview button from the first region again.
	 * FUNCTION: previewIndex = 0;
	 * WHY: A fresh start whenever the plugin starts.
	 * PRE: None.
	 * POST: The next preview is Varrock.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	private void resetState()
	{
		previewIndex = 0;
	}

	/**
	 * WHAT: Clears effects when you log out, hop or load a new area.
	 * FUNCTION: Anything other than LOGGED_IN means old positions are useless, so overlay.clear() removes everything.
	 * WHY: Effects only make sense in the area that was loaded.
	 * PRE: Client thread.
	 * POST: Effects are cleared.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() != GameState.LOGGED_IN)
		{
			overlay.clear();
		}
	}

	/**
	 * WHAT: Reads the game's diary chat lines.
	 * FUNCTION: Only game messages are checked. Diaries.read() tells us the tier, the region, and whether it was the
	 * whole tier. A whole tier calls ceremony() if Tier ceremony is on; a single task calls sparkle() if Task sparkle
	 * is on.
	 * WHY: The game announces every finished task and tier in chat, so nothing has to be guessed.
	 * PRE: Client thread.
	 * POST: An effect may play.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}
		Diaries.Completion c = Diaries.read(event.getMessage());
		if (c == null)
		{
			return;
		}
		if (c.wholeTier && config.tierCeremony())
		{
			ceremony(c);
		}
		else if (!c.wholeTier && config.taskSparkle())
		{
			sparkle(c);
		}
	}

	/**
	 * WHAT: Shows or hides the sidebar button when "Sidebar panel" changes.
	 * FUNCTION: It ignores other plugins' settings (CONFIG_GROUP). For showPanel, clientToolbar.addNavigation() or
	 * removeNavigation() puts the button in or takes it out.
	 * WHY: The setting should work straight away.
	 * PRE: Any thread.
	 * POST: The sidebar matches the setting.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!ImmersiveDiariesConfig.CONFIG_GROUP.equals(event.getGroup()) || !"showPanel".equals(event.getKey())
			|| navButton == null)
		{
			return;
		}
		if (config.showPanel())
		{
			clientToolbar.addNavigation(navButton);
		}
		else
		{
			clientToolbar.removeNavigation(navButton);
		}
	}

	/**
	 * WHAT: Plays a tier ceremony where you stand, for the panel's Preview button.
	 * FUNCTION: clientThread.invokeLater() hops to the client thread. If you're logged in, it plays ceremony() for the
	 * next region in PREVIEW_REGIONS, so each click shows a different region's style.
	 * WHY: So you can see every region's look without finishing a diary.
	 * PRE: Any thread.
	 * POST: A ceremony plays when you're logged in; the next click shows the next region.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	void previewDiary()
	{
		clientThread.invokeLater(() ->
		{
			if (client.getGameState() != GameState.LOGGED_IN)
			{
				return;
			}
			String region = PREVIEW_REGIONS[previewIndex++ % PREVIEW_REGIONS.length];
			ceremony(new Diaries.Completion("Easy", region, true));
		});
	}

	/**
	 * WHAT: The tier ceremony, in the region's style.
	 * FUNCTION: Diaries.themeFor(c.region) picks the look. A big GLOW and RIPPLE in the theme's colour appear around
	 * you, then bursts of the theme's main particle (MAIN_COUNT) and extra particle (EXTRA_COUNT) plus GLINT, all
	 * scaled by the Effect amount. Diaries.popText(c) rises over you, like "Varrock Easy Diary complete!".
	 * WHY: Finishing a whole tier deserves a big moment that feels like the region.
	 * PRE: Client thread.
	 * POST: Particles and a pop are added.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	private void ceremony(Diaries.Completion c)
	{
		Player player = client.getLocalPlayer();
		if (player == null || player.getLocalLocation() == null)
		{
			return;
		}
		WorldView wv = viewOf(player);
		overlay.setView(wv.getId(), wv.getPlane());
		LocalPoint at = player.getLocalLocation();
		Diaries.Theme theme = Diaries.themeFor(c.region);
		double amount = config.amount().getScale();
		Particles p = overlay.getParticles();
		p.single(Particles.Kind.GLOW, at.getX(), at.getY(), GLOW_HEIGHT, theme.colour, GLOW_SIZE, GLOW_SECONDS);
		p.single(Particles.Kind.RIPPLE, at.getX(), at.getY(), 0, theme.colour, RING_SIZE, RING_SECONDS);
		p.burst(theme.main, at.getX(), at.getY(), GLOW_HEIGHT, MAIN_COUNT, amount);
		p.burst(theme.extra, at.getX(), at.getY(), GLOW_HEIGHT, EXTRA_COUNT, amount);
		p.burst(Particles.Kind.GLINT, at.getX(), at.getY(), GLOW_HEIGHT, GLINT_COUNT, amount);
		overlay.addPop(new DiaryOverlay.Pop(-1, Diaries.popText(c), at.getX(), at.getY(), wv.getPlane(), seconds()));
	}

	/**
	 * WHAT: A small sparkle for one finished task.
	 * FUNCTION: A small GLOW (SPARKLE_SIZE) in the region's colour and a burst of SPARKLE_COUNT of its main particle,
	 * with a pop like "Varrock easy task done".
	 * WHY: Each task is a small win; it gets a small moment, not the full ceremony.
	 * PRE: Client thread.
	 * POST: Particles and a pop are added.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	private void sparkle(Diaries.Completion c)
	{
		Player player = client.getLocalPlayer();
		if (player == null || player.getLocalLocation() == null)
		{
			return;
		}
		WorldView wv = viewOf(player);
		overlay.setView(wv.getId(), wv.getPlane());
		LocalPoint at = player.getLocalLocation();
		Diaries.Theme theme = Diaries.themeFor(c.region);
		Particles p = overlay.getParticles();
		p.single(Particles.Kind.GLOW, at.getX(), at.getY(), GLOW_HEIGHT, theme.colour, SPARKLE_SIZE, SPARKLE_SECONDS);
		p.burst(theme.main, at.getX(), at.getY(), GLOW_HEIGHT, SPARKLE_COUNT, config.amount().getScale());
		overlay.addPop(new DiaryOverlay.Pop(-1, Diaries.popText(c), at.getX(), at.getY(), wv.getPlane(), seconds()));
	}

	/**
	 * WHAT: The worldview you're in: the main world, or your Sailing boat.
	 * FUNCTION: player.getWorldView(), or client.getTopLevelWorldView() if that's missing.
	 * WHY: On a boat, positions belong to the boat.
	 * PRE: Client thread.
	 * POST: Nothing changes.
	 * RETURN: the worldview
	 * THROWS: Nothing.
	 */
	private WorldView viewOf(Player player)
	{
		WorldView wv = player == null ? null : player.getWorldView();
		return wv != null ? wv : client.getTopLevelWorldView();
	}

	/**
	 * WHAT: The current time in seconds.
	 * FUNCTION: System.nanoTime() / 1e9 turns nanoseconds into seconds.
	 * WHY: Every animation is timed on this one clock.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: seconds, with fractions
	 * THROWS: Nothing.
	 */
	private static double seconds()
	{
		return System.nanoTime() / 1e9;
	}
}
