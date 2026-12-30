package dev.tailed;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

public final class Mantle {
    private static final RenderType TYPE=RenderType.entityTranslucent(
        new ResourceLocation("minecraft","textures/block/white_concrete.png"));
    private static final int LIGHT=0xf000f0, N=12;
    public static void draw(Player p,HumanoidModel<?> m,PoseStack pose,MultiBufferSource source,
                            float partial,int stage){
        VertexConsumer out=source.getBuffer(TYPE);
        double clock=p.tickCount+partial;
        if(stage==2){
            Tailed.Motion motion=Tailed.visuals.get(p.getUUID());
            float body=Mth.rotLerp(partial,p.yBodyRotO,p.yBodyRot);
            for(int side=-1;side<=1;side+=2){
                boolean use=motion!=null && motion.side()==side;
                double age=use?p.level().getGameTime()-motion.time()+partial:-1;
                tail(pose.last(),out,side,clock,age,use?toRadians(motion.yaw()-body):0,
                    use?toRadians(motion.pitch()):0,p.isCrouching());
            }
        }
        float wave=(float)sin(clock*.23);
        for(int layer=0;layer<2;layer++){
            float extra=layer==0?.045f:.095f+.016f*wave;
            float alpha=layer==0?.48f:.19f+.04f*wave;
            shell(m.head,pose,out,extra,.5f,alpha,layer);
            shell(m.body,pose,out,extra,.5f,alpha,layer);
            shell(m.rightArm,pose,out,extra,.25f,alpha,layer);
            shell(m.leftArm,pose,out,extra,.25f,alpha,layer);
            shell(m.rightLeg,pose,out,extra,.25f,alpha,layer);
            shell(m.leftLeg,pose,out,extra,.25f,alpha,layer);
        }
    }
    private static void shell(ModelPart part,PoseStack pose,VertexConsumer out,float extra,
                              float width,float alpha,int layer){
        pose.pushPose();
        pose.translate(part.x/16f,part.y/16f,part.z/16f);
        pose.scale(1+extra/width,1+extra/.78f,1+extra/.32f);
        pose.translate(-part.x/16f,-part.y/16f,-part.z/16f);
        part.render(pose,out,LIGHT,OverlayTexture.NO_OVERLAY,1f,layer==0?.22f:.49f,.07f,alpha);
        pose.popPose();
    }
    private static void tail(PoseStack.Pose pose,VertexConsumer out,int side,double clock,
                             double age,double yaw,double pitch,boolean crouch){
        Vec3[] path=new Vec3[Curve.STEPS+1];
        for(int i=0;i<path.length;i++){
            double t=i/(double)Curve.STEPS;
            Curve.Point p=Curve.at(side,t,clock,age,yaw,pitch);
            path[i]=new Vec3(p.x(),1.501-p.y()+(crouch?.12*(1-t):0),-p.z());
        }
        Vec3 axis=new Vec3(-side,0,0);
        Vec3[] prev=null;
        for(int i=0;i<path.length;i++){
            double t=i/(double)Curve.STEPS, radius=Curve.radius(t);
            Vec3 c=path[i],dir=path[min(i+1,Curve.STEPS)].subtract(path[max(0,i-1)]).normalize();
            Vec3 b=dir.cross(axis).normalize();
            axis=b.cross(dir).normalize();
            Vec3[] ring=ring(c,axis,b,radius);
            if(prev!=null){
                for(int j=0;j<N;j++){
                    int k=(j+1)%N;
                    int tint=j<2||j>=10?0xed9b86:j==2||j==9?0xbd5961:j==5||j==6?0x772d4e:0x983b54;
                    quad(pose,out,prev[j],prev[k],ring[k],ring[j],tint);
                }
            }
            if(i==Curve.STEPS || i==0)
                for(int j=0;j<N;j++) quad(pose,out,ring[j],ring[(j+1)%N],c,c,0xa44351);
            if(i>=3 && i%2==1){
                for(int row:new int[]{-1,1}){
                    Vec3 normal=axis.scale(.91).add(b.scale(.41*row)).normalize();
                    Vec3 across=dir.cross(normal);
                    Vec3 base=c.add(normal.scale(radius*.94));
                    Vec3 lip=base.add(normal.scale(radius*.23));
                    Vec3[] outer=ring(base,dir,across,radius*.35);
                    Vec3[] rim=ring(lip,dir,across,radius*.32);
                    Vec3[] inner=ring(lip,dir,across,radius*.19);
                    for(int j=0;j<N;j++){
                        int k=(j+1)%N;
                        quad(pose,out,outer[j],outer[k],rim[k],rim[j],0xda8076);
                        quad(pose,out,rim[j],rim[k],inner[k],inner[j],0xffd4ad);
                        quad(pose,out,inner[j],inner[k],base,base,0x873049);
                    }
                }
            }
            prev=ring;
        }
    }
    private static Vec3[] ring(Vec3 center,Vec3 a,Vec3 b,double r){
        Vec3[] points=new Vec3[N];
        for(int j=0;j<N;j++){
            double angle=j*2*PI/N;
            points[j]=center.add(a.scale(r*cos(angle))).add(b.scale(r*sin(angle)));
        }
        return points;
    }
    private static void quad(PoseStack.Pose pose,VertexConsumer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int tint){
        Vec3 n=b.subtract(a).cross(c.subtract(a)).normalize();
        vertex(pose,out,a,n,tint,0,0); vertex(pose,out,b,n,tint,1,0);
        vertex(pose,out,c,n,tint,1,1); vertex(pose,out,d,n,tint,0,1);
    }
    private static void vertex(PoseStack.Pose pose,VertexConsumer out,Vec3 p,Vec3 n,int tint,float u,float v){
        out.vertex(pose.pose(),(float)p.x,(float)p.y,(float)p.z)
           .color(tint>>16,(tint>>8)&255,tint&255,255).uv(u,v)
           .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LIGHT)
           .normal(pose.normal(),(float)n.x,(float)n.y,(float)n.z).endVertex();
    }
}
