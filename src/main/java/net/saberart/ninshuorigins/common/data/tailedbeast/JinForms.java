package net.saberart.ninshuorigins.common.data.tailedbeast;
public class JinForms {
    public record TaijutsuBonuses(int a,int b,int c,int d){}
    public record Profile(double attack,double speed,double armor,double toughness,double knockback,double health,float healAmount,int healInterval,int chakraPerSecond,float taijutsuMultiplier,float kenjutsuMultiplier,double cooldownMultiplier,int chakraBonus,int staminaBonus,TaijutsuBonuses bonuses){}
    public static int beast(net.minecraft.world.entity.player.Player player){return -1;}
    public static int activeStage(net.minecraft.world.entity.player.Player player){return 0;}
}
