package dev.tailed.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tailed.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="net.saberart.ninshuorigins.client.entity.player.jin.JinAppendageRenderer",remap=false)
public abstract class MantleHook {
    // Only change the visual lookup. The server and wheel still see Gyuki stage four.
    @ModifyArgs(method="render",at=@At(value="INVOKE",
        target="Lnet/saberart/ninshuorigins/client/entity/player/jin/JinAppendageRenderer;profile(II)Lnet/saberart/ninshuorigins/client/entity/player/jin/JinAppendageRenderer$Profile;"),remap=false)
    private void tails$original(org.spongepowered.asm.mixin.injection.invoke.arg.Args args){
        int beast=args.get(0), stage=args.get(1);
        if(beast==8 && stage==4) args.set(1,2);
    }

    @Inject(method="render",at=@At("HEAD"),cancellable=true,remap=false)
    private void tails$render(LivingEntity e, HumanoidModel<?> model, PoseStack pose,
            MultiBufferSource buffers,int light,float walk,float amount,float partial,CallbackInfo ci){
        if(!(e instanceof Player p)) return;
        int stage=Tailed.stage(p);
        if(stage<1 || stage>3) return;
        ci.cancel();
        if(!p.isInvisible() && !p.isSpectator())
            Mantle.draw(p,model,pose,buffers,light,walk,amount,partial,stage);
    }
}
