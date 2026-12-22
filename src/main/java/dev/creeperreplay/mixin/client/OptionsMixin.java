package dev.creeperreplay.mixin.client;

import dev.creeperreplay.client.CreeperReplayClient;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void creeperReplay$registerKeys(CallbackInfo ci) {
        CreeperReplayClient.registerKeyMappings((Options) (Object) this);
    }
}
