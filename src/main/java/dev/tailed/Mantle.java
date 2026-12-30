package dev.tailed;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

public final class Mantle {
    private static ResourceLocation texture(String file){
        return new ResourceLocation("ninshuorigins","textures/item/geo/forms/"+file+".png");
    }
    private static final ResourceLocation[] CORE={null,texture("firstform_bijuu2"),
        texture("secondform_bijuu"),texture("thirdform_bijuu")};
    private static final ResourceLocation[] FIRE={null,texture("firstform_redtail"),texture("secondform_redtail"),texture("thirdform_redtail")};
    private static final int LIGHT=0xf000f0;
    // Longitudinal pivots and core widths in redtailcloak2/3, in model pixels.
    private static final double[] Z={1.92188,10.48438,17.79688,24.39063,31.70313,35.5625};
    private static final double[] WIDTH={6,5,4.15625,3.125,1.78125,1};
    private static final double[] FLARE={17,15,12,9,4};
    private record Paint(PoseStack.Pose pose,VertexConsumer out,int frame,int frames,int alpha){
        void point(Vec3 p,Vec3 n,float u,float v){
            out.vertex(pose.pose(),(float)p.x,(float)p.y,(float)p.z)
                .color(255,255,255,alpha).uv(.008f+.984f*u,(frame+.008f+.984f*v)/frames)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LIGHT)
                .normal(pose.normal(),(float)n.x,(float)n.y,(float)n.z).endVertex();
        }
        void face(Vec3 a,Vec3 b,Vec3 c,Vec3 d){
            Vec3 n=b.subtract(a).cross(c.subtract(a)).normalize();
            point(a,n,0,0); point(b,n,1,0); point(c,n,1,1); point(d,n,0,1);
        }
    }
    private static final java.util.Map<Player,Gait> GAITS=new java.util.WeakHashMap<>();
    public static void draw(Player p,HumanoidModel<?> m,PoseStack pose,MultiBufferSource source,
                            int light,float walk,float amount,float partial,int stage){
        if(stage==3){
            Gait gait=GAITS.computeIfAbsent(p,key->new Gait());
            gait.update(p.tickCount,amount,p.isSprinting(),p.onGround(),p.getY()-p.yo);
            double clock=p.tickCount+partial;
            Tailed.Motion motion=Tailed.visuals.get(p.getUUID());
            float body=Mth.rotLerp(partial,p.yBodyRotO,p.yBodyRot);
            for(int side=-1;side<=1;side++){
                boolean use=side!=0 && motion!=null && motion.form()==3 && motion.side()==side;
                double age=use?p.level().getGameTime()-motion.time()+partial:-1;
                Physical.draw(pose.last(),source,light,side,clock,age,
                    use?toRadians(motion.yaw()-body):0,use?toRadians(motion.pitch()):0,p.isCrouching(),0,side+1,gait.run(partial));
            }
            return;
        }
        int tick=p.tickCount;
        VertexConsumer out=source.getBuffer(RenderType.entityTranslucentCull(CORE[stage]));
        boolean slim=p instanceof AbstractClientPlayer client && "slim".equals(client.getModelName());
        double w=slim?3:4, y=slim?-2.5:-2;
        // Inflate equally on every side in each limb's own axes. Never reuse skin UVs.
        shell(m.head,pose,out,tick,-4,-8,-4,8,8,8,.85);
        shell(m.body,pose,out,tick,-4,0,-2,8,12,4,.55);
        shell(m.rightArm,pose,out,tick,1-w,y,-2,w,12,4,.5);
        shell(m.leftArm,pose,out,tick,-1,y,-2,w,12,4,.5);
        shell(m.rightLeg,pose,out,tick,-2,0,-2,4,12,4,.5);
        shell(m.leftLeg,pose,out,tick,-2,0,-2,4,12,4,.5);
        double clock=tick+partial;
        Vec3[][] paths=new Vec3[2][Z.length];
        if(stage==2){
            Gait gait=GAITS.computeIfAbsent(p,key->new Gait());
            gait.update(tick,amount,p.isSprinting(),p.onGround(),p.getY()-p.yo);
            for(int i=0;i<2;i++){
                for(int j=0;j<Z.length;j++){
                    double t=(Z[j]-Z[0])/(Z[5]-Z[0]);
                    Curve.Point v=gait.chakra(i==0?-1:1,t,clock,walk,partial);
                    paths[i][j]=new Vec3(v.x(),1.501-v.y()+(p.isCrouching()?.14*(1-t):0),-v.z());
                }
                tail(paths[i],new Paint(pose.last(),out,(tick+i*4)%24,24,235),false);
            }
        }
        VertexConsumer flames=source.getBuffer(RenderType.entityTranslucent(FIRE[stage]));
        if(stage==2) for(int i=0;i<2;i++)
            tail(paths[i],new Paint(pose.last(),flames,(tick+i*3)%9,9,200),true);
        // Stagger wisps and attach each to a local model pivot.
        for(int side:new int[]{-1,1}){
            wisp(m.body,pose,flames,clock,side*.255,.22,.145,.16,.52,side+2);
            wisp(m.body,pose,flames,clock,side*.20,.62,.18,.18,.46,side+4);
            wisp(side<0?m.rightArm:m.leftArm,pose,flames,clock,side*.14,.45,.065,.13,.43,side+6);
            wisp(side<0?m.rightLeg:m.leftLeg,pose,flames,clock,side*.125,.6,.12,.11,.38,side+8);
            wisp(m.head,pose,flames,clock,side*.21,-.27,.24,.12,.37,side+10);
            wisp(m.body,pose,flames,clock,side*.24,.35,-.17,.095,.35,side+14);
            wisp(m.body,pose,flames,clock,side*.12,.58,.20,.085,.30,side+18);
            wisp(side<0?m.rightArm:m.leftArm,pose,flames,clock,side*.13,.22,-.14,.075,.32,side+22);
            wisp(m.head,pose,flames,clock,side*.15,-.38,-.19,.09,.32,side+26);
            sparks(m.body,pose,flames,clock,side,stage);

        }
    }
    private static final java.util.Map<Player,double[]> GUARDS=new java.util.WeakHashMap<>();
    public static boolean guard(Player p,PoseStack pose,MultiBufferSource source,int light,float partial,float walkAmount){
        Gait gait=GAITS.computeIfAbsent(p,key->new Gait());
        gait.update(p.tickCount,walkAmount,p.isSprinting(),p.onGround(),p.getY()-p.yo);
        double[] state=GUARDS.computeIfAbsent(p,k->new double[]{-1,0,0});
        if(state[0]!=p.tickCount){
            state[0]=p.tickCount; state[2]=state[1];
            state[1]+= .35*((Tailed.blocking(p)?1:0)-state[1]);
        }
        double amount=state[2]+(state[1]-state[2])*partial;
        amount=max(0,min(1,amount));
        amount=amount*amount*(3-2*amount);
        Tailed.Motion motion=Tailed.visuals.get(p.getUUID());
        float body=Mth.rotLerp(partial,p.yBodyRotO,p.yBodyRot);
        for(int i=0;i<8;i++){
            boolean use=motion!=null && motion.form()==4 && i==(motion.side()==1?6:7) && !Tailed.blocking(p);
            double age=use?p.level().getGameTime()-motion.time()+partial:-1;
            Physical.draw(pose.last(),source,light,i%2==0?1:-1,p.tickCount+partial,age,
                use?toRadians(motion.yaw()-body):0,use?toRadians(motion.pitch()):0,p.isCrouching(),amount,i+10,gait.run(partial));
        }
        return true;
    }
    private static void sparks(ModelPart part,PoseStack stack,VertexConsumer out,double clock,int side,int stage){
        if(!part.visible) return;
        stack.pushPose(); part.translateAndRotate(stack);
        for(int i=0;i<6+stage*3;i++){
            double life=((clock*.045+i*.173+(side+1)*.13)%1);
            double angle=i*2.399+clock*.045;
            double r=.28+.18*life;
            Vec3 c=new Vec3(side*.08+r*cos(angle),.68-1.15*life,r*sin(angle));
            double size=.018+.025*sin(PI*life);
            Paint paint=new Paint(stack.last(),out,((int)clock+i)%9,9,(int)(190*sin(PI*life)));
            for(Vec3 axis:new Vec3[]{new Vec3(size,0,0),new Vec3(0,0,size)})
                paint.face(c.subtract(axis),c.add(0,-size*2,0),c.add(axis),c.add(0,size*2,0));
        }
        stack.popPose();
    }
    private static void wisp(ModelPart part,PoseStack stack,VertexConsumer out,double clock,
                             double x,double y,double z,double w,double h,int seed){
        if(!part.visible) return;
        stack.pushPose();
        part.translateAndRotate(stack);
        double phase=clock*.15+seed*1.7;
        Vec3 foot=new Vec3(x,y,z),top=foot.add(.075*sin(phase),-h*(1+.23*cos(phase)),.07+.06*sin(phase));
        Paint paint=new Paint(stack.last(),out,((int)clock+seed*2)%9,9,210);
        for(Vec3 axis:new Vec3[]{new Vec3(w,0,0),new Vec3(0,0,w)}){
            Vec3 mid=foot.lerp(top,.52).add(.04*sin(phase+1),0,.025*cos(phase));
            Vec3 waist=axis.scale(.68),tip=axis.scale(.10);
            paint.face(mid.subtract(waist),mid.add(waist),foot.add(axis),foot.subtract(axis));
            paint.face(top.subtract(tip),top.add(tip),mid.add(waist),mid.subtract(waist));
        }
        stack.popPose();
    }
    private static void shell(ModelPart part,PoseStack stack,VertexConsumer out,int tick,
                              double x,double y,double z,double w,double h,double d,double r){
        if(!part.visible) return;
        stack.pushPose();
        part.translateAndRotate(stack);
        Paint paint=new Paint(stack.last(),out,tick%24,24,180);
        Vec3 a=new Vec3((x+w/2)/16,(y+h/2)/16,(z-r)/16);
        Vec3 b=a.add(0,0,(d+2*r)/16);
        Vec3 right=new Vec3((w/2+r)/16,0,0),down=new Vec3(0,(h/2+r)/16,0);
        tube(paint,ring(a,right,down),ring(b,right,down),true,true);
        stack.popPose();
    }
    private static Vec3[] ring(Vec3 p,Vec3 x,Vec3 y){
        return new Vec3[]{p.subtract(x).subtract(y),p.add(x).subtract(y),p.add(x).add(y),p.subtract(x).add(y)};
    }
    private static void tube(Paint paint,Vec3[] a,Vec3[] b,boolean start,boolean end){
        if(start) paint.face(a[3],a[2],a[1],a[0]);
        for(int i=0;i<4;i++){
            int j=(i+1)%4;
            paint.face(a[i],a[j],b[j],b[i]);
        }
        if(end) paint.face(b[0],b[1],b[2],b[3]);
    }
    private static void tail(Vec3[] path,Paint paint,boolean fire){
        Vec3 axis=new Vec3(1,0,0);
        Vec3[] prev=null;
        for(int i=0;i<path.length;i++){
            Vec3 c=path[i],dir=path[min(i+1,5)].subtract(path[max(i-1,0)]).normalize();
            Vec3 up=dir.cross(axis);
            if(up.lengthSqr()<1e-7) up=dir.cross(new Vec3(0,1,0));
            up=up.normalize();
            axis=up.cross(dir).normalize();
            if(fire){
                if(i==5) break;
                Vec3 next=path[i+1],offset=next.subtract(c).scale(.2);
                for(Vec3 basis:new Vec3[]{axis,up}){
                    Vec3 r=basis.scale(FLARE[i]/32);
                    paint.face(c.subtract(r).subtract(offset),c.add(r).subtract(offset),
                               next.add(r).add(offset),next.subtract(r).add(offset));
                }
            }else{
                double r=WIDTH[i]/32;
                Vec3[] curr=ring(c,axis.scale(r),up.scale(r));
                if(i>0) tube(paint,prev,curr,i==1,i==5);
                prev=curr;
            }
        }
    }
}
