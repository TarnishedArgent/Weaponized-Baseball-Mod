package blizzardfenix.webasemod.init;

import blizzardfenix.webasemod.BaseballMod;
import blizzardfenix.webasemod.items.BallItem;
import blizzardfenix.webasemod.items.CatcherGlove;
import blizzardfenix.webasemod.items.tools.BaseballBat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BaseballMod.MODID);

	public static final DeferredItem<BallItem> BASIC_BASEBALL = ITEMS.register("basic_baseball", () -> new BallItem(new Item.Properties()));
	public static final DeferredItem<Item> CORK = ITEMS.register("cork", () -> new Item(new Item.Properties()));
	public static final DeferredItem<Item> BASEBALL_CORE = ITEMS.register("baseball_core", () -> new Item(new Item.Properties()));
	public static final DeferredItem<Item> BASEBALL_HALF = ITEMS.register("baseball_half", () -> new Item(new Item.Properties()));

	public static final DeferredItem<BallItem> DIRTBALL = ITEMS.register("dirtball", () -> new BallItem(new BallItem.Properties()));
	public static final DeferredItem<BallItem> STONEBALL = ITEMS.register("stoneball", () -> new BallItem(new BallItem.Properties()));
	public static final DeferredItem<BallItem> GOLFBALL = ITEMS.register("golfball", () -> new BallItem(new BallItem.Properties()));
	public static final DeferredItem<BallItem> SUPER_SLIMEBALL = ITEMS.register("super_slimeball", () -> new BallItem(new BallItem.Properties()));
	
	public static final DeferredItem<CatcherGlove> CATCHER_GLOVE = ITEMS.register("catcher_glove", () -> new CatcherGlove(new CatcherGlove.Properties()));

	public static final DeferredItem<BaseballBat> WOODEN_BASEBALL_BAT = ITEMS.register("wooden_bat", () -> new BaseballBat(Tiers.WOOD, new BaseballBat.Properties()));
	public static final DeferredItem<BaseballBat> STONE_BASEBALL_BAT = ITEMS.register("stone_bat", () -> new BaseballBat(Tiers.STONE, new BaseballBat.Properties()));
	public static final DeferredItem<BaseballBat> GOLDEN_BASEBALL_BAT = ITEMS.register("golden_bat", () -> new BaseballBat(Tiers.GOLD, new BaseballBat.Properties()));
	public static final DeferredItem<BaseballBat> IRON_BASEBALL_BAT = ITEMS.register("iron_bat", () -> new BaseballBat(Tiers.IRON, new BaseballBat.Properties()));
	public static final DeferredItem<BaseballBat> DIAMOND_BASEBALL_BAT = ITEMS.register("diamond_bat", () -> new BaseballBat(Tiers.DIAMOND, new BaseballBat.Properties()));
	public static final DeferredItem<BaseballBat> NETHERITE_BASEBALL_BAT = ITEMS.register("netherite_bat", () -> new BaseballBat(Tiers.NETHERITE, new BaseballBat.Properties()));
}

//.tab(ModItemGroups.MOD_ITEM_GROUP)