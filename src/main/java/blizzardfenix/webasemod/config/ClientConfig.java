package blizzardfenix.webasemod.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ClientConfig {
	public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
	public static final ModConfigSpec SPEC;

	public static final ModConfigSpec.ConfigValue<Boolean> tooltip;
	
	static {
		BUILDER.push("Client config for the Weaponized Baseball Mod");

		tooltip = BUILDER.comment("Show which items are throwable in the tooltip. True by default.").define("Toggle Tooltip", true);
		
		BUILDER.pop();
		SPEC = BUILDER.build();
	}
}
