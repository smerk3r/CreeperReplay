package dev.creeperreplay.mixin.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Options.class)
public interface OptionsKeyMappingsAccessor {
    @Mutable
    @Accessor("keyMappings")
    void creeperReplay$setKeyMappings(KeyMapping[] mappings);
}
