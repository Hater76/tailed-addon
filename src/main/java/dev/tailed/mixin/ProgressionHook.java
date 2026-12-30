package dev.tailed.mixin;

import java.util.Arrays;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="net.saberart.ninshuorigins.common.config.JinProgressionConfig",remap=false)
public abstract class ProgressionHook {
    @Shadow @Final private static int[][] DEFAULT_REQUIREMENTS;

    // The config builder and both wheel implementations read the row length.
    @Inject(method="<clinit>",at=@At("RETURN"),remap=false)
    private static void tails$register(CallbackInfo ci){
        if(DEFAULT_REQUIREMENTS[8].length!=2) return;
        int[] stages=Arrays.copyOf(DEFAULT_REQUIREMENTS[8],4);
        stages[2]=240;
        stages[3]=320;
        DEFAULT_REQUIREMENTS[8]=stages;
    }
}
