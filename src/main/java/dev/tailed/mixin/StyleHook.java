package dev.tailed.mixin;
import dev.tailed.Tailed;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
    @Mixin(targets="net.saberart.ninshuorigins.common.combat.JinFightingStyle",remap=false)
    public abstract class StyleHook {
        @Inject(method="stage",at=@At("RETURN"),cancellable=true,remap=false)
        private static void tails$fourth(net.minecraft.world.entity.LivingEntity e, CallbackInfoReturnable<Integer> result){
            if(e instanceof net.minecraft.world.entity.player.Player p && p.isAlive() && !p.isSpectator() && !p.isPassenger() && Tailed.stage(p)==4){
                var vars=net.saberart.ninshuorigins.common.utils.CapabilityUtils.getPlayerVariables(p);
                if(vars!=null && !vars.data.getBoolean("Downed")) result.setReturnValue(3);
            }
        }
    }
