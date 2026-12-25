package com.xyby.moreballs;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(XybyMod.MODID)
public class XybyMod {
    public static final String MODID = "xyby";

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<Item> DIRT_BALL = ITEMS.register("dirt_ball",
            () -> new DirtBallItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<EntityType<DirtBallEntity>> DIRT_BALL_ENTITY =
            ENTITY_TYPES.register("dirt_ball", () ->
                    EntityType.Builder.<DirtBallEntity>of(DirtBallEntity::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .clientTrackingRange(4)
                            .updateInterval(10)
                            .build("dirt_ball"));

    public static final RegistryObject<CreativeModeTab> XYBY_TAB =
            CREATIVE_MODE_TABS.register("xyby_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.xyby.more_balls"))
                    .icon(() -> new ItemStack(DIRT_BALL.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(DIRT_BALL.get());
                        // 以后每加一个新球，就在这里多加一行 output.accept(新球.get());
                    })
                    .build());

    public XybyMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modEventBus);
        ENTITY_TYPES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
