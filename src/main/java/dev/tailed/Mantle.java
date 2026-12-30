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
    private static final ResourceLocation[] FIRE={null,null,texture("secondform_redtail"),texture("thirdform_redtail")};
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
    public static void draw(Player p,HumanoidModel<?> m,PoseStack pose,MultiBufferSource source,
                            float partial,int stage){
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
        if(stage==1) return;
        Tailed.Motion motion=stage==3?Tailed.visuals.get(p.getUUID()):null;
        float body=Mth.rotLerp(partial,p.yBodyRotO,p.yBodyRot);
        Vec3[][] paths=new Vec3[stage][];
        for(int i=0;i<stage;i++){
            int side=i==0?-1:i==1?1:0;
            boolean use=motion!=null && motion.side()==side && side!=0;
            double age=use?p.level().getGameTime()-motion.time()+partial:-1;
            Vec3[] path=paths[i]=new Vec3[Z.length];
            for(int j=0;j<Z.length;j++){
                double t=(Z[j]-Z[0])/(Z[5]-Z[0]);
                Curve.Point v=Curve.at(side,t,tick+partial,age,use?toRadians(motion.yaw()-body):0,
                                        use?toRadians(motion.pitch()):0);
                path[j]=new Vec3(v.x()-(stage==2?.125*side*(1-t):0),
                    1.501-v.y()+(p.isCrouching()?.14*(1-t):0),-v.z());
            }
            tail(path,new Paint(pose.last(),out,(tick+i*4)%24,24,235),false);
        }
        VertexConsumer flames=source.getBuffer(RenderType.entityTranslucent(FIRE[stage]));
        for(int i=0;i<stage;i++)
            tail(paths[i],new Paint(pose.last(),flames,(tick+i*3)%9,9,200),true);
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
