package dev.tailed.mixin;
import dev.tailed.Tailed;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="net.saberart.ninshuorigins.client.entity.player.jin.JinCloakAppearance",remap=false)
public abstract class HairCloakHook {
    @Inject(method="cloakColor",at=@At("RETURN"),cancellable=true,remap=false)
    private static void tails$color(LivingEntity entity,CallbackInfoReturnable<Integer> cir){
        if(entity instanceof Player p){
            int stage=Tailed.stage(p);
            if(stage>=1 && stage<=2 && cir.getReturnValue()==0) cir.setReturnValue(0xFF6B39);
        }
    }
}
