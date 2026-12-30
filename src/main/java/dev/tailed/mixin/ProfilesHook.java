package dev.tailed.mixin;

import java.util.Arrays;
import net.saberart.ninshuorigins.common.data.tailedbeast.JinForms.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="net.saberart.ninshuorigins.common.data.tailedbeast.JinFormProfiles",remap=false)
public abstract class ProfilesHook {
    @Shadow @Final private static Profile[][] FORMS;

    @Inject(method="<clinit>",at=@At("RETURN"),remap=false)
    private static void tails$profile(CallbackInfo ci){
        if(FORMS[8].length!=2) return;
        Profile[] stages=Arrays.copyOf(FORMS[8],4);
        stages[2]=new Profile(15,.26,8,4,.45,80,2.3f,18,15,1.38f,1.35f,.87,
                              2400,210,new TaijutsuBonuses(7,5,10,8));
        stages[3]=new Profile(17,.28,9,4.5,.5,92,2.5f,16,18,1.42f,1.4f,.85,
                              2800,240,new TaijutsuBonuses(8,6,11,9));
        FORMS[8]=stages;
    }
}
