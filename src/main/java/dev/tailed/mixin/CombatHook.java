package dev.tailed.mixin;

import dev.tailed.Tailed;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="net.saberart.ninshuorigins.common.combat.JinCombat",remap=false)
public abstract class CombatHook {
    // This field is first read after canAttack and the existing attack check.
    @Inject(method="tryAttack",at=@At(value="FIELD",ordinal=0,
        target="Lnet/saberart/ninshuorigins/common/combat/JinCombat;GUARD_RESPONSES:Ljava/util/Map;"),
        cancellable=true,remap=false)
    private static void tails$strike(ServerPlayer p, boolean heavy, CallbackInfoReturnable<Boolean> result){
        if(Tailed.stage(p)==3 || Tailed.stage(p)==4){
            Tailed.start(p);
            result.setReturnValue(true);
        }
    }
    @Inject(method="isAttacking",at=@At("HEAD"),cancellable=true,remap=false)
    private static void tails$busy(ServerPlayer p, CallbackInfoReturnable<Boolean> result){
        if(Tailed.busy(p)) result.setReturnValue(true);
    }
}
