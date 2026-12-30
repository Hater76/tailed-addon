package dev.tailed;

import java.util.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.saberart.ninshuorigins.common.utils.CapabilityUtils;
import net.saberart.ninshuorigins.common.data.tailedbeast.JinForms;

@Mod("tailedaddon")
@Mod.EventBusSubscriber(modid="tailedaddon")
public final class Tailed {
    private static final SimpleChannel NET=NetworkRegistry.newSimpleChannel(
        new ResourceLocation("tailedaddon","motion"),()->"4","4"::equals,"4"::equals);
    public record Motion(UUID id,long time,int side,float yaw,float pitch){
        void write(FriendlyByteBuf b){
            b.writeUUID(id); b.writeLong(time); b.writeByte(side); b.writeFloat(yaw); b.writeFloat(pitch);
        }
        static Motion read(FriendlyByteBuf b){
            return new Motion(b.readUUID(),b.readLong(),b.readByte(),b.readFloat(),b.readFloat());
        }
    }
    static final Map<UUID,Motion> visuals=new LinkedHashMap<>(){
        protected boolean removeEldestEntry(Map.Entry<UUID,Motion> entry){return size()>256;}
    };
    private static final class Strike {
        Motion motion;
        boolean hit;
    }
    private static final Map<ServerPlayer,Strike> strikes=new WeakHashMap<>();
    public Tailed(){
        NET.messageBuilder(Motion.class,0,NetworkDirection.PLAY_TO_CLIENT)
            .encoder(Motion::write).decoder(Motion::read)
            .consumerMainThread((msg,ctx)->{visuals.put(msg.id(),msg);}).add();
    }
    public static int stage(Player p){
        if(p==null || JinForms.beast(p)!=8) return 0;
        if(!p.level().isClientSide) return JinForms.activeStage(p);
        var vars=CapabilityUtils.getPlayerVariables(p);
        return vars!=null && vars.data.getBoolean("JinActive") ? vars.data.getInt("JinAppliedStage") : 0;
    }
    public static boolean blocking(Player p){
        var vars=CapabilityUtils.getPlayerVariables(p);
        return vars!=null && Boolean.TRUE.equals(vars.getData("isBlocking",Boolean.class.getName()));
    }
    public static boolean busy(ServerPlayer p){
        Strike s=strikes.get(p);
        return s!=null && p.level().getGameTime()-s.motion.time()<Curve.PERIOD && stage(p)==3;
    }
    public static void start(ServerPlayer p){
        if(busy(p)) return;
        Strike s=strikes.computeIfAbsent(p,k->new Strike());
        s.hit=false;
        s.motion=new Motion(p.getUUID(),p.level().getGameTime(),s.motion==null?1:-s.motion.side(),
            p.getYRot(),p.getXRot());
        NET.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),s.motion);
        p.level().playSound(null,p.blockPosition(),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,.8f,.73f);
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event){
        if(event.phase!=TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)) return;
        Strike s=strikes.get(p);
        if(s==null || s.hit) return;
        Motion m=s.motion;
        long age=p.level().getGameTime()-m.time();
        if(age>9 || stage(p)!=3 || p.isPassenger() || !p.isAlive()){s.hit=true;return;}
        if(age<4) return;
        Vec3 prev=p.position().add(0,.9,0);
        for(int i=1;i<=Curve.STEPS;i++){
            double t=(double)i/Curve.STEPS;
            Curve.Point v=Curve.at(m.side(),t,p.tickCount,age,
                Math.toRadians(m.yaw()-p.yBodyRot),Math.toRadians(m.pitch()));
            Vec3 end=p.position().add(new Vec3(v.x(),v.y(),v.z()).yRot((float)-Math.toRadians(p.yBodyRot)));
            if(!clear(p,prev,end)) break;
            if(t>=.42){
                AABB box=new AABB(prev,end).inflate(Curve.radius(t)+.08);
                for(LivingEntity target:p.level().getEntitiesOfClass(LivingEntity.class,box)){
                    if(target==p || !target.isAlive() || target.isSpectator() || p.isAlliedTo(target)
                        || (target instanceof Player other && !p.canHarmPlayer(other))
                        || !p.hasLineOfSight(target)) continue;
                    s.hit=true;
                    if(target.hurt(p.damageSources().playerAttack(p),8f)){
                        target.knockback(.48,p.getX()-target.getX(),p.getZ()-target.getZ());
                        p.level().playSound(null,target.blockPosition(),SoundEvents.PLAYER_ATTACK_STRONG,
                            SoundSource.PLAYERS,.9f,.78f);
                    }
                    return;
                }
            }
            prev=end;
        }
    }
    private static boolean clear(Player p,Vec3 a,Vec3 b){
        return p.level().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS;
    }
}
