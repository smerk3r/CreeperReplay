package dev.creeperreplay.mixin.client;

import dev.creeperreplay.client.CreeperReplayClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void creeperReplay$clientTick(CallbackInfo ci) {
        CreeperReplayClient.onClientTick((Minecraft) (Object) this);
    }
}
