package com.dutra;

import com.dutra.client.CraftmineClient;
import com.dutra.client.WindowSettings;

public class Main {
	public static final int CLIENT_WIN_WIDTH = 1280;
	public static final int CLIENT_WIN_HEIGHT = CLIENT_WIN_WIDTH * 9 / 16;

	public static void main(String[] args) {
		CraftmineClient client = new CraftmineClient(new WindowSettings(CLIENT_WIN_WIDTH, CLIENT_WIN_HEIGHT));

		client.run();
	}
}