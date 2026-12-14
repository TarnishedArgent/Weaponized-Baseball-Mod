package blizzardfenix.webasemod;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import blizzardfenix.webasemod.config.ClientConfig;
import blizzardfenix.webasemod.config.ServerConfig;
import blizzardfenix.webasemod.init.ModCreativeModeTabs;
import blizzardfenix.webasemod.init.ModEntityTypes;
import blizzardfenix.webasemod.init.ModItems;
import blizzardfenix.webasemod.server.WebasePacketHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(BaseballMod.MODID)
public class BaseballMod
{
    public static final String MODID = "webasemod";
    public static final Logger LOGGER = LogManager.getLogger();
    	
	public BaseballMod(IEventBus modEventBus, ModContainer modContainer) {
		modEventBus.addListener(WebasePacketHandler::register);

		ModItems.ITEMS.register(modEventBus);
		ModCreativeModeTabs.register(modEventBus);
		ModEntityTypes.ENTITY_TYPES.register(modEventBus);
		
		modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC, "webasemod-client.toml");
		modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC, "webasemod-server.toml");
    }
}
