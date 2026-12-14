package blizzardfenix.webasemod.server;

import blizzardfenix.webasemod.items.ItemHelperFunctions;
import blizzardfenix.webasemod.items.tools.BaseballBat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record WebaseMessage(InteractionHand hand, Vec3 shooterVelocity, boolean throwUp, boolean tryUse)
		implements CustomPacketPayload {
	public static final Type<WebaseMessage> TYPE = new Type<>(
			ResourceLocation.fromNamespaceAndPath("webasemod", "main"));
	public static final StreamCodec<RegistryFriendlyByteBuf, WebaseMessage> STREAM_CODEC = StreamCodec.of(
			WebaseMessage::encode, WebaseMessage::decode);

	private static void encode(RegistryFriendlyByteBuf buffer, WebaseMessage message) {
		buffer.writeEnum(message.hand);
		buffer.writeFloat((float) message.shooterVelocity.x);
		buffer.writeFloat((float) message.shooterVelocity.y);
		buffer.writeFloat((float) message.shooterVelocity.z);
		buffer.writeByte((message.throwUp ? 2 : 0) | (message.tryUse ? 1 : 0));
	}

	private static WebaseMessage decode(RegistryFriendlyByteBuf buffer) {
		InteractionHand hand = buffer.readEnum(InteractionHand.class);
		Vec3 shooterVelocity = new Vec3(buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
		byte flags = buffer.readByte();
		return new WebaseMessage(hand, shooterVelocity, (flags & 2) != 0, (flags & 1) != 0);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(WebaseMessage message, IPayloadContext context) {
		context.enqueueWork(() -> {
			ServerPlayer player = (ServerPlayer) context.player();
			player.setDeltaMovement(message.shooterVelocity);
			if (message.throwUp) {
				ItemStack throwableItem = BaseballBat.getProjectile(player.getItemInHand(message.hand), player);
				InteractionResult result = ItemHelperFunctions.throwBallUp(player.level(), player, message.hand, throwableItem);
				if (result.consumesAction()) {
					ItemStack itemStack = player.getItemInHand(InteractionHand.MAIN_HAND);
					Item item = itemStack.getItem();
					if (item instanceof BaseballBat batItem) {
						if (batItem.consecutiveUse) {
							itemStack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
						} else {
							batItem.consecutiveUse = true;
						}
					}
				}
			} else {
				ItemHelperFunctions.tryThrow(player.level(), player, message.hand, message.tryUse);
			}
		});
	}
}
