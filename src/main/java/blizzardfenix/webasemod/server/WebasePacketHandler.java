package blizzardfenix.webasemod.server;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class WebasePacketHandler {
	private static final String PROTOCOL_VERSION = "1";

	public static void register(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
		registrar.playToServer(WebaseMessage.TYPE, WebaseMessage.STREAM_CODEC, WebaseMessage::handle);
	}
}
