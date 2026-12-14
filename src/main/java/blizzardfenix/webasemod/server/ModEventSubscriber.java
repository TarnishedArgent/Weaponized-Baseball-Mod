package blizzardfenix.webasemod.server;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import blizzardfenix.webasemod.BaseballMod;
import blizzardfenix.webasemod.commands.SetThrowableVarCommand;
import blizzardfenix.webasemod.config.ServerConfig;
import blizzardfenix.webasemod.entity.BouncyBallEntity;
import blizzardfenix.webasemod.init.ModEntityTypes;
import blizzardfenix.webasemod.items.BallItem;
import blizzardfenix.webasemod.items.ItemHelperFunctions;
import blizzardfenix.webasemod.items.tools.BaseballBat;
import net.minecraft.Util;
import net.minecraft.core.Position;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.server.command.ConfigCommand;

@EventBusSubscriber(modid = BaseballMod.MODID)
public class ModEventSubscriber {

	private static final Logger LOGGER = LogManager.getLogger(BaseballMod.MODID + " Mod Event Subscriber");
    @SubscribeEvent
    public static void onCommandsRegisterEvent(RegisterCommandsEvent event) {
		SetThrowableVarCommand.setThrowableVarCommand(event.getDispatcher());

        ConfigCommand.register(event.getDispatcher());
		LOGGER.info("Registered commands");
    }
    
    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
    	// Set the ability for dispensers to shoot balls
    	BuiltInRegistries.ITEM.getTagOrEmpty(ItemHelperFunctions.THROWABLEITEMTAG).forEach((holder) -> {
			Item item = holder.value();
			// Fireballs and eggs already have different dispenser behaviour. Also ignore any throwable items from other mods, as they might have different use functionality defined already.
			String namespace = BuiltInRegistries.ITEM.getKey(item).getNamespace();
            if (item == Items.FIRE_CHARGE || item == Items.EGG || (!namespace.equals("minecraft") && !namespace.equals(BaseballMod.MODID)))
    			return;
    		DispenserBlock.registerBehavior(item, new DefaultDispenseItemBehavior() {
				@Override
				protected ItemStack execute(BlockSource source, ItemStack itemStack) {
					Position position = DispenserBlock.getDispensePosition(source);
					Level level = source.level();
					BouncyBallEntity ballEntity = itemStack.is(ItemHelperFunctions.NUGGETTAG)
							? new BouncyBallEntity(ModEntityTypes.SMALL_THROWABLE_ITEM_ENTITY.get(), level, position.x(), position.y(), position.z())
							: (ItemHelperFunctions.isMediumThrowable(item)
									? new BouncyBallEntity(ModEntityTypes.MEDIUM_THROWABLE_ITEM_ENTITY.get(), level, position.x(), position.y(), position.z())
									: new BouncyBallEntity(ModEntityTypes.THROWABLE_ITEM_ENTITY.get(), level, position.x(), position.y(), position.z()));
					ballEntity.setItem(itemStack);
					ballEntity.comboDmg += 0.125F * 4 + ballEntity.batHitDmg;
					ballEntity.hitbybat = true;
					ballEntity.Pickup = AbstractArrow.Pickup.ALLOWED;
					Direction direction = source.state().getValue(DispenserBlock.FACING);
					ballEntity.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
					level.addFreshEntity(ballEntity);
					itemStack.shrink(1);
					return itemStack;
				}
			});
    	});
    }
    
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Post event) {
    	LivingEntity target = event.getEntity();
		// Apply extra knockback if the target was hit with a bat
		// (There don't seem to be any hooks for when an item is used to hit something that aren't limited to player attacks)
		Entity sourceEntity = event.getSource().getEntity();
		if (!(sourceEntity instanceof LivingEntity))
			return;
		LivingEntity attacker = (LivingEntity) sourceEntity;
		Item item = attacker.getMainHandItem().getItem();
		if(item instanceof BaseballBat && target.invulnerableTime == 20 && event.getNewDamage() > 0) { // Otherwise the entity would not normally have knockback applied in the hurt function
			target.knockback(0.3F * ((BaseballBat)item).getBatDamage() - 0.2F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
		}
    }

	@SubscribeEvent
	public static void onRightClickItemEvent(final PlayerInteractEvent.RightClickItem event) {
		Level level = event.getLevel();
		ItemStack itemStack = event.getItemStack();
		Item item = itemStack.getItem();
				
		// If the player right clicked and if either the held item is a newly made throwable item, 
		// or if the held item is a vanilla throwable and those should be overridden, then try to throw the held item.
		boolean isVanillaThrowable = itemStack.is(ItemHelperFunctions.VANILLATHROWABLETAG);
		// (Modded) eggs can be included in throwable_items, but vanilla eggs are not new throwables
		boolean isNewThrowable = (itemStack.is(ItemHelperFunctions.THROWABLEITEMTAG) && !isVanillaThrowable);
		if (isNewThrowable || (isVanillaThrowable && ServerConfig.override_vanilla_throwables.get())) {
			if (level.isClientSide()) {
				Player player = event.getEntity();

				InteractionResult result = ItemHelperFunctions.tryThrow(level, player, event.getHand(), !(item instanceof BallItem));
				if (result.consumesAction()) {
					
				}
				event.setCanceled(true);
				event.setCancellationResult(result);
			} else {
				event.setCanceled(true);
				event.setCancellationResult(InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide()).getResult());
			}
		}
	}
}
