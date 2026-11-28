package com.siteecho;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(SiteEcho.ID)
public class SiteEcho {
    public static final String ID = "siteecho";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final RegistryObject<Block> PANEL = decorative("containment_panel", 0);
    public static final RegistryObject<Block> TILE = decorative("reinforced_tile", 0);
    public static final RegistryObject<Block> HAZARD = decorative("hazard_tile", 0);
    public static final RegistryObject<Block> VENT = decorative("vent_panel", 0);
    public static final RegistryObject<Block> LAMP = decorative("emergency_lamp", 7);
    public static final RegistryObject<Block> ARCHIVE = decorative("archive_rack", 0);
    public static final RegistryObject<Block> SIGIL = decorative("sigil_floor", 4);

    private static RegistryObject<Block> decorative(String name, int light) {
        RegistryObject<Block> block = BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL).strength(3, 8).sound(net.minecraft.world.level.block.SoundType.METAL)
                .lightLevel(state -> light)));
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    public static final RegistryObject<Block> CONSOLE = BLOCKS.register("security_console",
            () -> new StoryBlock(false, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(-1, 3600000)));
    public static final RegistryObject<Block> CORE = BLOCKS.register("echo_core",
            () -> new StoryBlock(true, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(-1, 3600000).lightLevel(s -> 12)));

    public static final RegistryObject<Item> JOURNAL = ITEMS.register("field_journal",
            () -> new JournalItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> KEYCARD = ITEMS.register("site_keycard",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BLADE = ITEMS.register("resonance_blade",
            () -> new ResonanceBladeItem(Tiers.DIAMOND, 4, -2.2f, new Item.Properties().durability(750)));
    public static final RegistryObject<Item> TUNING_FORK = ITEMS.register("tuning_fork",
            () -> new com.siteecho.magic.TuningForkItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CONSOLE_ITEM = ITEMS.register("security_console",
            () -> new BlockItem(CONSOLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CORE_ITEM = ITEMS.register("echo_core",
            () -> new BlockItem(CORE.get(), new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("siteecho", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.siteecho"))
            .icon(() -> new net.minecraft.world.item.ItemStack(CORE_ITEM.get()))
            .displayItems((parameters, output) -> ITEMS.getEntries().forEach(item -> output.accept(item.get())))
            .build());

    public SiteEcho() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener(com.siteecho.story.StoryCapabilities::register);
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON,
                com.siteecho.core.SiteConfig.COMMON);
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.CLIENT,
                com.siteecho.core.SiteConfig.CLIENT);
        com.siteecho.network.StoryNetwork.register();
        ITEMS.register(bus);
        BLOCKS.register(bus);
        TABS.register(bus);
    }
}
