package com.dutra.client;

import com.dutra.client.render.GameRenderer;
import com.dutra.client.util.Keyboard;
import com.dutra.client.util.Mouse;
import com.dutra.client.util.Window;
import com.dutra.entity.PlayerEntity;
import com.dutra.world.World;

public class CraftmineClient {
	private static CraftmineClient instance;
	private static final String TITLE = "Craftmine v0.0.1";

	// TODO: Change TPS when more logic is added to the tick system.
	private static final int TPS = 20;
	private static final long NS_PER_TICK = 1_000_000_000 / TPS;

	private final Window window;
	public final GameRenderer gameRenderer;
	public final PlayerEntity player;
	public final Mouse mouse;
	public final Keyboard keyboard;

	private final World world;

	private float fov = 60;
	private int renderDistance = 4;

	public CraftmineClient(WindowSettings settings) {
		instance = this;
		window = new Window(settings.width, settings.height, TITLE);
		gameRenderer = new GameRenderer(this);
		mouse = new Mouse(this);
		keyboard = new Keyboard(this);
		world = new World(this);
		player = new PlayerEntity(world);

		mouse.setup(getWindow());
		keyboard.setup(getWindow());

		world.initWorld();
		//window.setVsync(true);
	}

	public void onJumpPressed() {
		player.jump();
	}

	public void onNoClipButtonPressed() {
		player.setNoClip(!player.isNoClipping());
	}

	public void setRenderDistance(int renderDistance) {
		this.renderDistance = renderDistance;
	}

	public World getWorld() {
		return world;
	}

	public int getRenderDistance() {
		return renderDistance;
	}

	public void setFov(float fov) {
		this.fov = fov;
	}

	public float getFov() {
		return fov;
	}

	public Window getWindow() {
		return window;
	}

	public static CraftmineClient getInstance() {
		return instance;
	}

	private void tick() {
		keyboard.handleMovementInput();

		world.tick();
		player.tick();
	}

	public void run() {
		long lastTime = System.nanoTime();
		long unprocessed = 0;

		while (!window.shouldClose()) {
			long curr = System.nanoTime();
			long dt = curr - lastTime;
			lastTime = curr;

			mouse.updateMouse();

			unprocessed += dt;

			while (unprocessed >= NS_PER_TICK) {
				tick();
				unprocessed -= NS_PER_TICK;
			}

			float partialTicks = (float) unprocessed / NS_PER_TICK;

			gameRenderer.render(partialTicks);

			window.swapBuffers();
		}

		gameRenderer.close();
	}

	public void onEscapePressed() {
		if (mouse.isCursorLocked()) {
			mouse.unlockCursor();
		} else {
			mouse.lockCursor();
		}
	}
}
