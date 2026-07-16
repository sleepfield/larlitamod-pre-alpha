package net.bro.larlito;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import java.util.HashSet;
import java.util.Set;

public class LarlitamodClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // 1. Приёмник пакетов знаний от сервера
        ClientPlayNetworking.registerGlobalReceiver(KnowledgeManager.SYNC_PACKET_ID, (client, handler, buf, responseSender) -> {
            int size = buf.readInt();
            Set<String> techs = new HashSet<>();
            for (int i = 0; i < size; i++) {
                techs.add(buf.readUtf());
            }
            client.execute(() -> ClientKnowledge.setUnlocked(techs));
        });

        // 2. Приёмник пакета открытия книги (Обходит любые проверки ванильной книги в руке!)
        ClientPlayNetworking.registerGlobalReceiver(ResearchNoteItem.OPEN_BOOK_PACKET_ID, (client, handler, buf, responseSender) -> {
            String tech = buf.readUtf();
            client.execute(() -> {
                if (client.player != null) {
                    ItemStack bookStack = createBookStack(tech);
                    // Напрямую открываем экран книги с нашим заготовленным стаком
                    client.setScreen(new net.minecraft.client.gui.screens.inventory.BookViewScreen(
                            new net.minecraft.client.gui.screens.inventory.BookViewScreen.WrittenBookAccess(bookStack)
                    ));
                }
            });
        });
    }

    private static ItemStack createBookStack(String tech) {
        ItemStack bookStack = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = bookStack.getOrCreateTag();
        tag.putString("title", "Рецепт: " + getTechNameInRussian(tech));
        tag.putString("author", "Неизвестный исследователь");

        ListTag pages = new ListTag();

        if ("iron".equals(tech)) {
            // Страница 1
            pages.add(StringTag.valueOf("{\"text\":\"§1§lЖЕЛЕЗНЫЙ ВЕК§r\\n\\nЖелезо — тяжелый, но невероятно прочный металл.\\n\\nИзучив этот рецепт, ваш разум наконец постиг тайны его обработки. Теперь вам доступны новые чертежи!\"}"));
            // Страница 2
            pages.add(StringTag.valueOf("{\"text\":\"§0§lНовые рецепты:§r\\n\\n- §2Инструменты§0 (Кирка, Топор, Лопата, Мотыга)\\n- §2Оружие§0 (Меч, Щит)\\n- §2Броня§0 (Полный комплект лат)\\n- §2Приспособления§0 (Ведро, Поршни, Рельсы, Вагонетка)\"}"));
            // Страница 3
            pages.add(StringTag.valueOf("{\"text\":\"§4§lВнимание!§r\\n\\nТеперь вы можете безопасно добывать железную руду, плавить ее в печи и ковать изделия на верстаке.\\n\\nИспользуйте знания с умом!\"}"));
        } else if ("copper".equals(tech)) {
            pages.add(StringTag.valueOf("{\"text\":\"§6§lМЕДНЫЙ ВЕК§r\\n\\nМедь — мягкий, но гибкий металл.\\n\\nВы научились ковать медные сплавы, громоотводы и подзорные трубы.\"}"));
        } else {
            pages.add(StringTag.valueOf("{\"text\":\"§8§lНЕИЗВЕСТНАЯ ЗАПИСЬ§r\\n\\nСтранные символы, которые ваш разум пока не способен расшифровать...\"}"));
        }

        tag.put("pages", pages);
        return bookStack;
    }

    private static String getTechNameInRussian(String tech) {
        if ("iron".equals(tech)) return "Железный Век";
        if ("copper".equals(tech)) return "Медный Век";
        return tech;
    }
}