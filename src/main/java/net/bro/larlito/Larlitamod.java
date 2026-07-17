package net.bro.larlito;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation; // ИСПРАВЛЕНО: правильный импорт
import net.minecraft.world.item.*;

@SuppressWarnings("unused")
public class Larlitamod implements ModInitializer {
	public static final String MOD_ID = "larlitamod";

	// Твои технические предметы
	public static final Item RESEARCH_NOTE = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "research_note"), new ResearchNoteItem(new FabricItemSettings().stacksTo(16)));
	public static final Item QUESTION_MARK = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "question_mark"), new Item(new FabricItemSettings()));

	// МЕДНЫЕ ИНСТРУМЕНТЫ
	public static final Item COPPER_SWORD = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "copper_sword"), new SwordItem(CopperToolMaterial.INSTANCE, 3, -2.4F, new FabricItemSettings()));
	public static final Item COPPER_PICKAXE = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "copper_pickaxe"), new PickaxeItem(CopperToolMaterial.INSTANCE, 1, -2.8F, new FabricItemSettings()));
	public static final Item COPPER_AXE = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "copper_axe"), new AxeItem(CopperToolMaterial.INSTANCE, 6.0F, -3.1F, new FabricItemSettings()));
	public static final Item COPPER_SHOVEL = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "copper_shovel"), new ShovelItem(CopperToolMaterial.INSTANCE, 1.5F, -3.0F, new FabricItemSettings()));
	public static final Item COPPER_HOE = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "copper_hoe"), new HoeItem(CopperToolMaterial.INSTANCE, -1, -2.0F, new FabricItemSettings()));

	// МЕДНАЯ БРОНЯ
	public static final Item COPPER_HELMET = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "copper_helmet"), new ArmorItem(CopperArmorMaterial.INSTANCE, ArmorItem.Type.HELMET, new FabricItemSettings()));
	public static final Item COPPER_CHESTPLATE = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "copper_chestplate"), new ArmorItem(CopperArmorMaterial.INSTANCE, ArmorItem.Type.CHESTPLATE, new FabricItemSettings()));
	public static final Item COPPER_LEGGINGS = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "copper_leggings"), new ArmorItem(CopperArmorMaterial.INSTANCE, ArmorItem.Type.LEGGINGS, new FabricItemSettings()));
	public static final Item COPPER_BOOTS = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "copper_boots"), new ArmorItem(CopperArmorMaterial.INSTANCE, ArmorItem.Type.BOOTS, new FabricItemSettings()));
	// Блок стола
	public static final Block RESEARCH_TABLE = Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation(MOD_ID, "research_table"), new ResearchTableBlock(FabricBlockSettings.copyOf(Blocks.LECTERN).nonOpaque()));// Свойства как у аналоя (деревянный)

	// Предмет стола для инвентаря
	public static final Item RESEARCH_TABLE_ITEM = Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "research_table"), new BlockItem(RESEARCH_TABLE, new FabricItemSettings()));

	@Override
	public void onInitialize() {
		LarlitaCommands.register();
		LarlitaEvents.register();
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> KnowledgeManager.sync(handler.getPlayer()));

		// Добавляем оружие и броню во вкладку "Борьба" (Combat)
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(content -> {
			content.accept(COPPER_SWORD);
			content.accept(COPPER_HELMET);
			content.accept(COPPER_CHESTPLATE);
			content.accept(COPPER_LEGGINGS);
			content.accept(COPPER_BOOTS);
		});

		// Добавляем инструменты во вкладку "Инструменты и утилиты" (Tools & Utilities)
		// ИСПРАВЛЕНО: правильное название вкладки для 1.20.1
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(content -> {
			content.accept(COPPER_PICKAXE);
			content.accept(COPPER_AXE);
			content.accept(COPPER_SHOVEL);
			content.accept(COPPER_HOE);

			content.accept(RESEARCH_TABLE_ITEM); // Добавили стол в креатив!
		});
	}
}