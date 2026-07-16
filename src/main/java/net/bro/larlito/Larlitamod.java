package net.bro.larlito; // КРИТИЧЕСКИ ВАЖНО: Строка пакета на месте!

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

@SuppressWarnings("unused") // Отключает предупреждение о том, что RESEARCH_NOTE "не используется"
public class Larlitamod implements ModInitializer {
	public static final String MOD_ID = "larlitamod";

	// ИСПРАВЛЕНО: Используем .stacksTo(16) вместо приватного maxStackSize
	public static final Item RESEARCH_NOTE = Registry.register(
			BuiltInRegistries.ITEM,
			new ResourceLocation(MOD_ID, "research_note"),
			new ResearchNoteItem(new FabricItemSettings().stacksTo(16))
	);

	@Override
	public void onInitialize() {
		LarlitaCommands.register();
		LarlitaEvents.register();

		// ИСПРАВЛЕНО: Упростили лямбду в одну строку (Expression Lambda), IDEA теперь довольна!
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> KnowledgeManager.sync(handler.getPlayer()));
	}
}