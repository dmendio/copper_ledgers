package dev.dmendio.copper_ledgers.client;

import dev.dmendio.copper_ledgers.ModMenuTypes;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;

public class CopperLedgersClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Register the Copper Ledger screen factory
		MenuScreens.register(
			(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN,
			ModMenuTypes.COPPER_LEDGER_MENU,
			CopperLedgerScreen::new
		);
	}
}