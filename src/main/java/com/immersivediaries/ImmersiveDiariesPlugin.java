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
import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.NPC;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.WidgetClosed;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
	/** Logs at debug level only, as the Plugin Hub asks. */
	private static final Logger LOG = LoggerFactory.getLogger(ImmersiveDiariesPlugin.class);

	/** The size of the blank sidebar icon used if the real one can't be loaded. */
	static final int FALLBACK_ICON_PIXELS = 16;
	/** This release, for bug reports. A test keeps it equal to runelite-plugin.properties. */
	static final String PLUGIN_VERSION = "1.0.1";
	/** Where the sidebar button sits among the others; higher goes lower down. */
	static final int PANEL_PRIORITY = 9;
	/** How high above you the glow sits, for the task sparkle. */
	static final int GLOW_HEIGHT = 120;
	/** The task sparkle: a smaller glow, and fewer particles. */
	static final float SPARKLE_SIZE = 90f;
	static final double SPARKLE_SECONDS = 0.8;
	static final int SPARKLE_COUNT = 8;
	/** Percent to a multiplier: the Effect size slider is in percent. */
	static final double PERCENT = 100.0;
	/** The reward's flight: how high it starts, the height of your hands, how high it arcs and how long it takes. */
	static final int REWARD_START_HEIGHT = 90;
	static final int HAND_HEIGHT = 80;
	static final double REWARD_ARC = 70;
	static final double REWARD_SECONDS = 0.9;
	/** How fast the reward spins, and how long it takes to grow in and shrink away. */
	static final double REWARD_SPIN = 400;
	static final double REWARD_GROW_SECONDS = 0.15;
	static final double REWARD_SHRINK_SECONDS = 0.15;
	/** How many of the region's particles burst where the reward starts, and glints where it lands. */
	static final int REWARD_BURST = 12;
	static final int REWARD_GLINTS = 8;

	/** The region and tier the Preview button shows on each click, so every region and every size gets a turn. */
	static final String[][] PREVIEW_STEPS = {{"Varrock", "Easy"}, {"Desert", "Medium"}, {"Fremennik", "Hard"},
		{"Morytania", "Elite"}, {"Kandarin", "Easy"}, {"Ardougne", "Medium"}, {"Falador", "Hard"},
		{"Kourend & Kebos", "Elite"}, {"Wilderness", "Hard"}};
	/** How big the ceremony is when you finish a region's Elite tier: bigger than any single tier. */
	static final double REGION_COMPLETE_SCALE = 2.4;
	/** Keeps only the red, green and blue of a colour, as 0xRRGGBB. */
	static final int RGB_MASK = 0xFFFFFF;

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

	@Inject
	private ConfigManager configManager;

	@Inject
	private ChatMessageManager chatMessageManager;

	private NavigationButton navButton;
	private DiaryPanel panel;
	private Props props;
	// Your inventory last time, so a new diary reward can be spotted, and whether the bank is open (to skip withdrawals).
	private Map<Integer, Integer> lastInventory;
	private boolean bankOpen;
	// Which region the Preview button shows next.
	private int previewIndex;

	/**
	 * WHAT: Runs a piece of the plugin and catches anything unexpected, so one surprise can't break the game client.
	 * FUNCTION: job.run() does the work inside a try. A RuntimeException (a bug, or game data that wasn't what we
	 * expected) is caught and logged at debug level with what, the name of the step, so it can be traced without
	 * filling anyone's log. Errors like running out of memory are not caught; those should never be hidden.
	 * WHY: Every event and button goes through here. It's a visual-only plugin, so the right response to a surprise is
	 * to skip that one effect and carry on.
	 * PRE: what names the step, for the log.
	 * POST: The job has run, or was skipped after an error.
	 * RETURN: Nothing.
	 * THROWS: Nothing; RuntimeExceptions are caught.
	 */
	private static void safely(String what, Runnable job)
	{
		try
		{
			job.run();
		}
		catch (RuntimeException e)
		{
			LOG.debug("Skipped {} after an error", what, e);
		}
	}

	/**
	 * WHAT: Runs a piece of the plugin on the client thread, inside safely().
	 * FUNCTION: clientThread.invokeLater() moves the job to the client thread, where game data may be read, and
	 * safely() catches anything unexpected there.
	 * WHY: The panel's buttons run on Swing's thread, and shutting down tidies props that only the client thread may
	 * touch.
	 * PRE: Any thread.
	 * POST: The job is queued.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	private void onClientThread(String what, Runnable job)
	{
		clientThread.invokeLater(() -> safely(what, job));
	}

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
	 * FUNCTION: It makes the prop manager, clears and adds the overlay, then builds the sidebar panel with its NavigationButton, which shows if
	 * config.showPanel() is on.
	 * WHY: RuneLite calls this when the plugin is turned on.
	 * PRE: Called by RuneLite.
	 * POST: The plugin is listening to game events.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	/**
	 * WHAT: The sidebar button's picture, or a blank one if it can't be loaded.
	 * FUNCTION: ImageUtil.loadImageResource(getClass(), "panel_icon.png") reads the picture from the plugin's jar. If that
	 * throws, or gives null, it logs at debug level and returns a blank FALLBACK_ICON_PIXELS square instead.
	 * WHY: A missing or broken picture should cost you the icon, not the whole plugin failing to start.
	 * PRE: Called from startUp().
	 * POST: Nothing changes.
	 * RETURN: the icon, never null
	 * THROWS: Nothing; RuntimeExceptions are caught.
	 */
	private BufferedImage panelIcon()
	{
		try
		{
			BufferedImage icon = ImageUtil.loadImageResource(getClass(), "panel_icon.png");
			if (icon != null)
			{
				return icon;
			}
		}
		catch (RuntimeException e)
		{
			LOG.debug("Could not load the sidebar icon", e);
		}
		return new BufferedImage(FALLBACK_ICON_PIXELS, FALLBACK_ICON_PIXELS, BufferedImage.TYPE_INT_ARGB);
	}

	@Override
	protected void startUp()
	{
		props = new Props(client);
		overlay.clear();
		overlayManager.add(overlay);
		BufferedImage icon = panelIcon();
		overlay.getParticles().rings = config.groundRings();
		panel = new DiaryPanel(this, config, configManager);
		navButton = NavigationButton.builder()
			.tooltip("Immersive Diaries")
			.icon(icon)
			.priority(PANEL_PRIORITY)
			.panel(panel)
			.build();
		if (config.showPanel())
		{
			clientToolbar.addNavigation(navButton);
		}
		resetState();
	}

	/**
	 * WHAT: Stops the plugin and removes everything it made.
	 * FUNCTION: It removes the overlay and the sidebar button, then removes every prop and clears the overlay on the
	 * client thread with clientThread.invokeLater().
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
		Props toClear = props;
		onClientThread("shutDown", () ->
		{
			if (toClear != null)
			{
				toClear.shutDown();
			}
			overlay.clear();
		});
	}

	/**
	 * WHAT: Starts fresh: the Preview button from the first region, and no remembered inventory.
	 * FUNCTION: previewIndex = 0, lastInventory = null and bankOpen = false.
	 * WHY: A fresh start whenever the plugin starts.
	 * PRE: None.
	 * POST: The next preview is Varrock.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	private void resetState()
	{
		previewIndex = 0;
		lastInventory = null;
		bankOpen = false;
	}

	/**
	 * WHAT: Clears effects when you log out, hop or load a new area.
	 * FUNCTION: Anything other than LOGGED_IN means old positions are useless, so props.clear(null) and overlay.clear()
	 * remove everything, and a logout or hop forgets your inventory too.
	 * WHY: Effects only make sense in the area that was loaded.
	 * PRE: Client thread.
	 * POST: Effects are cleared.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		safely("onGameStateChanged", () ->
		{
			if (event.getGameState() == GameState.LOGGED_IN)
			{
				return;
			}
			if (props != null)
			{
				props.clear(null);
			}
			overlay.clear();
			if (event.getGameState() != GameState.LOADING)
			{
				lastInventory = null;
			}
		});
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
		safely("onChatMessage", () ->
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
			if (!c.wholeTier)
			{
				if (config.taskSparkle())
				{
					sparkle(c);
				}
				return;
			}
			if (config.tierCeremony())
			{
				ceremony(c);
			}
			if (Diaries.isElite(c.tier) && config.regionComplete())
			{
				say(Diaries.regionCompleteText(c.region));
			}
		});
	}

	/**
	 * WHAT: Notes when the bank opens.
	 * FUNCTION: InterfaceID.BANKMAIN opening sets bankOpen, so a reward you withdraw doesn't fly.
	 * WHY: Only a reward handed to you by its diary person should get the effect.
	 * PRE: Client thread.
	 * POST: bankOpen may be set.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		safely("onWidgetLoaded", () ->
		{
			if (event.getGroupId() == InterfaceID.BANKMAIN)
			{
				bankOpen = true;
			}
		});
	}

	/**
	 * WHAT: Notes when the bank closes.
	 * FUNCTION: InterfaceID.BANKMAIN closing clears bankOpen.
	 * WHY: Rewards can fly again once you're away from the bank.
	 * PRE: Client thread.
	 * POST: bankOpen may be cleared.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	@Subscribe
	public void onWidgetClosed(WidgetClosed event)
	{
		safely("onWidgetClosed", () ->
		{
			if (event.getGroupId() == InterfaceID.BANKMAIN)
			{
				bankOpen = false;
			}
		});
	}

	/**
	 * WHAT: Spots a diary reward arriving in your inventory.
	 * FUNCTION: counts() is compared with lastInventory. For each item you gained, Diaries.rewardRegion() checks its name.
	 * If it's a diary reward, the bank isn't open and Reward arrives is on, flyReward() sends it to you.
	 * WHY: The reward is the payoff of a whole tier.
	 * PRE: Client thread.
	 * POST: lastInventory is updated; a reward may fly.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		safely("onItemContainerChanged", () ->
		{
			if (event.getContainerId() != InventoryID.INV)
			{
				return;
			}
			Map<Integer, Integer> now = counts(event.getItemContainer());
			Map<Integer, Integer> before = lastInventory;
			lastInventory = now;
			if (before == null || bankOpen || !config.rewardFlight())
			{
				return;
			}
			for (Map.Entry<Integer, Integer> e : now.entrySet())
			{
				if (e.getValue() > before.getOrDefault(e.getKey(), 0))
				{
					String name = client.getItemDefinition(e.getKey()).getName();
					String region = Diaries.rewardRegion(name);
					if (region != null)
					{
						flyReward(e.getKey(), name, region);
					}
				}
			}
		});
	}

	/**
	 * WHAT: Moves the flying reward, once a frame.
	 * FUNCTION: props.update(seconds()) moves it along its path, spins and shrinks it, and removes it when done.
	 * WHY: Running every frame keeps it gliding smoothly.
	 * PRE: Client thread.
	 * POST: Props are in their new places.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	@Subscribe
	public void onBeforeRender(BeforeRender event)
	{
		safely("onBeforeRender", () ->
		{
			if (props != null)
			{
				props.update(seconds());
			}
		});
	}

	/**
	 * WHAT: Applies Ground rings at once, and shows or hides the sidebar button when "Sidebar panel" changes.
	 * FUNCTION: It ignores other plugins' settings (CONFIG_GROUP). For groundRings, the particles' rings flag follows it
	 * and the panel's switch is updated on Swing's thread. For showPanel, clientToolbar.addNavigation() or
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
		safely("onConfigChanged", () ->
		{
			if (!ImmersiveDiariesConfig.CONFIG_GROUP.equals(event.getGroup()))
			{
				return;
			}
			if ("groundRings".equals(event.getKey()))
			{
				// Applies at once: new rings stop, rings already showing vanish, and the panel's switch agrees.
				boolean on = config.groundRings();
				overlay.getParticles().rings = on;
				DiaryPanel shown = panel;
				if (shown != null)
				{
					SwingUtilities.invokeLater(() -> safely("ring switch", () -> shown.showRings(on)));
				}
				return;
			}
			if (!"showPanel".equals(event.getKey()) || navButton == null)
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
		});
	}

	/**
	 * WHAT: Plays a tier ceremony where you stand, for the panel's Preview button.
	 * FUNCTION: onClientThread() hops to the client thread. If you're logged in, it plays ceremony() for the
	 * next region and tier in PREVIEW_STEPS, so each click shows a different region and size, including Elite (region
	 * complete). Previews never post chat messages.
	 * WHY: So you can see every region's look without finishing a diary.
	 * PRE: Any thread.
	 * POST: A ceremony plays when you're logged in; the next click shows the next region.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	void previewDiary()
	{
		onClientThread("previewDiary", () ->
		{
			if (client.getGameState() != GameState.LOGGED_IN)
			{
				return;
			}
			String[] step = PREVIEW_STEPS[previewIndex++ % PREVIEW_STEPS.length];
			ceremony(new Diaries.Completion(step[1], step[0], true));
		});
	}

	/**
	 * WHAT: The tier ceremony, in the region's style.
	 * FUNCTION: Diaries.themeFor(c.region) picks the look, and size is the Effect size slider times Diaries.tierScale()
	 * (if Scale with the tier is on), so Elite is much bigger than Easy. Finishing Elite with Region complete on uses
	 * REGION_COMPLETE_SCALE instead, the biggest of all. Ceremonies.play() draws the style you picked (Classic,
	 * Fireworks or Starfall) with the region's colour (or yours) and particles, and p.rings follows the Ground rings
	 * setting. The pop reads \"Varrock Easy Diary complete!\", or \"Varrock complete!\" for a whole region.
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
		boolean regionDone = Diaries.isElite(c.tier) && config.regionComplete();
		double tierSize = regionDone ? REGION_COMPLETE_SCALE : config.scaleWithTier() ? Diaries.tierScale(c.tier) : 1.0;
		double size = effectSize() * tierSize;
		int colour = colourFor(theme);
		Particles p = overlay.getParticles();
		p.rings = config.groundRings();
		Ceremonies.play(config.effectStyle(), p, at.getX(), at.getY(), colour, size, theme.main, theme.extra);
		String text = regionDone ? c.region + " complete!" : Diaries.popText(c);
		overlay.addPop(new DiaryOverlay.Pop(-1, text, at.getX(), at.getY(), wv.getPlane(), seconds()));
	}

	/**
	 * WHAT: The colour to use for a region: its own, or yours.
	 * FUNCTION: With Use region colours on it's theme.colour. Otherwise it's config.customColour().getRGB() & RGB_MASK,
	 * keeping just the colour.
	 * WHY: Region colours by default, one colour everywhere if you prefer.
	 * PRE: theme is not null.
	 * POST: Nothing changes.
	 * RETURN: the colour, as 0xRRGGBB
	 * THROWS: Nothing.
	 */
	private int colourFor(Diaries.Theme theme)
	{
		java.awt.Color mine = config.customColour();
		return config.useRegionColours() || mine == null ? theme.colour : mine.getRGB() & RGB_MASK;
	}

	/**
	 * WHAT: Posts a line in your chat box.
	 * FUNCTION: ChatMessageBuilder with ChatColorType.HIGHLIGHT colours the text, and chatMessageManager.queue() adds it
	 * to the chat box as a game message. It's only shown to you.
	 * WHY: Completing a whole region is worth a note in chat.
	 * PRE: line is not null.
	 * POST: The line is queued for the chat box.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	private void say(String line)
	{
		String message = new ChatMessageBuilder().append(ChatColorType.HIGHLIGHT).append(line).build();
		chatMessageManager.queue(QueuedMessage.builder().type(ChatMessageType.GAMEMESSAGE).runeLiteFormattedMessage(message).build());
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
		p.single(Particles.Kind.GLOW, at.getX(), at.getY(), GLOW_HEIGHT, colourFor(theme), SPARKLE_SIZE, SPARKLE_SECONDS);
		p.burst(theme.main, at.getX(), at.getY(), GLOW_HEIGHT, SPARKLE_COUNT, effectSize());
		overlay.addPop(new DiaryOverlay.Pop(-1, Diaries.popText(c), at.getX(), at.getY(), wv.getPlane(), seconds()));
	}

	/**
	 * WHAT: Your diary reward flies from the person who hands it over to you.
	 * FUNCTION: from is the person you're talking to (player.getInteracting(), and only if it's an NPC). If nobody is
	 * handing it over, it returns: taking a reward off, picking it up or trading it isn't claiming it.
	 * props.launch() throws the item's model from there to HAND_HEIGHT in an arc, spinning, growing in and shrinking
	 * into your pack. The region's main particle bursts where it starts, glints sparkle where it lands, and a pop with
	 * its icon shows its name.
	 * WHY: The reward is the payoff of a whole tier; seeing it handed over makes that real.
	 * PRE: Client thread. region is the reward's region, from Diaries.rewardRegion().
	 * POST: A prop, particles and a pop are added.
	 * RETURN: Nothing.
	 * THROWS: Nothing.
	 */
	private void flyReward(int itemId, String name, String region)
	{
		Player player = client.getLocalPlayer();
		if (player == null || player.getLocalLocation() == null || props == null)
		{
			return;
		}
		WorldView wv = viewOf(player);
		overlay.setView(wv.getId(), wv.getPlane());
		props.setView(wv.getId());
		LocalPoint at = player.getLocalLocation();
		Actor giver = player.getInteracting();
		LocalPoint from = giver instanceof NPC && giver.getWorldView() != null && giver.getWorldView().getId() == wv.getId()
			? giver.getLocalLocation() : null;
		if (from == null)
		{
			// Nobody is handing it over: taken off, picked up or traded, so it isn't a reward being claimed.
			return;
		}
		double now = seconds();
		Props.Prop p = props.launch(props.itemModel(itemId, Units.NORMAL_SCALE, 0), Props.Group.FLOATING, wv.getPlane(),
			from.getX(), from.getY(), REWARD_START_HEIGHT, at.getX(), at.getY(), HAND_HEIGHT, REWARD_ARC, REWARD_SECONDS, false, 0, now);
		if (p != null)
		{
			p.spinPerSecond = REWARD_SPIN;
			p.expires = now + REWARD_SECONDS;
			Props.resize(p, itemId, Units.NORMAL_SCALE, REWARD_GROW_SECONDS, REWARD_SHRINK_SECONDS);
		}
		Diaries.Theme theme = Diaries.themeFor(region);
		overlay.getParticles().burst(theme.main, from.getX(), from.getY(), REWARD_START_HEIGHT, REWARD_BURST, effectSize());
		overlay.getParticles().burst(Particles.Kind.GLINT, at.getX(), at.getY(), HAND_HEIGHT, REWARD_GLINTS, effectSize());
		overlay.addPop(new DiaryOverlay.Pop(itemId, "+1 " + name, at.getX(), at.getY(), wv.getPlane(), now + REWARD_SECONDS));
	}

	/**
	 * WHAT: The Effect size slider as a multiplier.
	 * FUNCTION: config.effectSize() is kept between MIN_EFFECT_SIZE and MAX_EFFECT_SIZE (a hand-edited settings file
	 * could hold anything), then / PERCENT turns 150% into 1.5.
	 * WHY: Every glow and burst is multiplied by it.
	 * PRE: None.
	 * POST: Nothing changes.
	 * RETURN: the multiplier
	 * THROWS: Nothing.
	 */
	private double effectSize()
	{
		int clamped = Math.max(ImmersiveDiariesConfig.MIN_EFFECT_SIZE, Math.min(ImmersiveDiariesConfig.MAX_EFFECT_SIZE,
			config.effectSize()));
		return clamped / PERCENT;
	}

	/**
	 * WHAT: How many of each item a container holds.
	 * FUNCTION: counts.merge(id, quantity, Integer::sum) adds up stacks of the same item, skipping empty slots.
	 * WHY: Comparing two of these is how a new reward is found.
	 * PRE: container may be null.
	 * POST: Nothing changes.
	 * RETURN: item id to count; empty when there's no container
	 * THROWS: Nothing.
	 */
	private static Map<Integer, Integer> counts(ItemContainer container)
	{
		Map<Integer, Integer> counts = new HashMap<>();
		if (container == null)
		{
			return counts;
		}
		for (Item item : container.getItems())
		{
			if (item.getId() > 0 && item.getQuantity() > 0)
			{
				counts.merge(item.getId(), item.getQuantity(), Integer::sum);
			}
		}
		return counts;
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
