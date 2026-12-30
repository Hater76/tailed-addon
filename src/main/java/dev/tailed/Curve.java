package dev.tailed;

import static java.lang.Math.*;

public final class Curve {
    public static final int STEPS=28, PERIOD=14;
    public record Point(double x,double y,double z){
        public Point add(Point v){return new Point(x+v.x,y+v.y,z+v.z);}
        public Point scale(double k){return new Point(k*x,k*y,k*z);}
        public Point blend(Point v,double t){return scale(1-t).add(v.scale(t));}
    }
    // Local coordinates: +z forward, origin at the feet.
    public static Point at(int side,double t,double clock,double age,double yaw,double pitch){
        if(side==0) return new Point(.09*t*sin(clock*.1-3*t),.94+1.94*t*t,-.12-2.1*t+1.04*t*t*t+.09*t*cos(clock*.09));
        double phase=clock*.115+side*.9-t*3;
        double curl=sin(PI*t*.84);
        Point idle=new Point(side*(.25+1.02*curl+.15*t*sin(phase)),
            .94-.10*sin(PI*t)+1.43*t*t+.16*t*cos(phase),
            -.12-2.15*t+.76*t*t*t+.18*t*sin(phase));
        if(age<0||age>=PERIOD) return idle;
        double f=max(0,min(1,(age-1.5*t)/4));
        if(age>8) f*=max(0,(PERIOD-age)/6);
        f=f*f*(3-2*f);
        // Travel around the outside of the torso before extending forward.
        double u=max(0,min(1,(t-.10)/.90));
        double turn=min(1,u/.48);
        double angle=side*(PI/2-PI*turn*.50);
        double aim=yaw*min(1,max(0,(u-.48)/.52));
        double sweep=side*.48*sin(PI*u)*cos((age-3)*PI/7);
        double r=.28+.54*sin(PI*min(1,u/.65)/2)+3.55*pow(u,2.7);
        Point hit=new Point(r*sin(angle-aim+sweep),
            .94+.36*u+.18*sin(PI*u)-3.1*pow(u,2.7)*sin(pitch),
            r*cos(angle-aim+sweep)-.12*(1-u));
        double blend=f*(1-pow(1-t,5));
        double startAngle=atan2(idle.x(),idle.z());
        double endAngle=angle-aim+sweep;
        double delta=endAngle-startAngle;
        // Keep the same side of the body throughout the strike.

        double thetaMix=startAngle+delta*blend;
        double radial=hypot(idle.x(),idle.z())*(1-blend)+hypot(hit.x(),hit.z())*blend;
        Point mixed=new Point(radial*sin(thetaMix),idle.y()*(1-blend)+hit.y()*blend,radial*cos(thetaMix));
        // Keep the entire animated centerline outside the player, including recovery.
        double clearance=.28+.42*min(1,t/.20);
        double d=hypot(mixed.x(),mixed.z());
        if(d<clearance && t>0){
            double theta=atan2(mixed.x(),mixed.z());
            if(d<.001) theta=side*PI/2;
            mixed=new Point(clearance*sin(theta),mixed.y(),clearance*cos(theta));
        }
        return mixed;
    }
    public static Point guard(int index,double t,double clock){
        double side=index%2==0?1:-1;
        double row=index/2;
        double phase=index*1.73;
        double angle=side*(PI-(2.5+.31*row)*t)+.22*sin(phase+5*t)*t;
        double r=.30+.43*sin(PI*min(1,t/.75)/2)+.055*sin(phase+7*t)*t;
        double y=.83+(.18+row*.15)*t+side*.27*sin(PI*t)+.14*sin(phase+5*t)*t;
        if(row==0) y-=.46*t;
        if(row==3) y+=.35*t;
        return new Point(r*sin(angle),y+.035*sin(clock*.12+phase+t*4)*t,r*cos(angle));
    }

    // Eight independent idle paths share the same scale as the three-tail form.
    public static Point fourthIdle(int index,double t,double clock){
        int side=index%2==0?1:-1;
        int row=index/2;
        double theta=side*(PI-(.35+.42*row)*sin(PI*t*.72));
        double r=.28+(1.65+.10*row)*sin(PI*t*.68);
        return new Point(r*sin(theta)+.09*t*sin(clock*.12+index*1.7),
            .94+(.72+.39*row)*t*t+.12*t*sin(clock*.10+index*1.4-3*t),
            r*cos(theta));
    }
    public static Point guardTransition(int index,double t,double clock,double amount){
        Point a=fourthIdle(index,t,clock), b=guard(index,t,clock);
        double aa=atan2(a.x(),a.z()), bb=atan2(b.x(),b.z());
        double side=index%2==0?1:-1;
        if(side*aa<0) aa+=side*2*PI;
        if(side*bb<0) bb+=side*2*PI;
        double angle=aa+(bb-aa)*amount;
        double r=hypot(a.x(),a.z())*(1-amount)+hypot(b.x(),b.z())*amount;
        return new Point(r*sin(angle),a.y()*(1-amount)+b.y()*amount,r*cos(angle));
    }
    public static Point strike(int form,int side,double t,double clock,double age,double yaw,double pitch){
        return form==4 ? fourthStrike(side==1?2:3,t,clock,age,yaw,pitch,0) : at(side,t,clock,age,yaw,pitch);
    }
    public static Point fourthStrike(int index,double t,double clock,double age,double yaw,double pitch,double guard){
        Point idle=guardTransition(index,t,clock,guard);
        if(age<0 || age>=PERIOD || (index!=2 && index!=3)) return idle;
        int side=index%2==0?1:-1;
        double f=max(0,min(1,(age-1.5*t)/4));
        if(age>8) f*=max(0,(PERIOD-age)/6);
        f=f*f*(3-2*f)*(1-guard);
        Point hit=at(side,t,clock,age,yaw,pitch);
        return idle.blend(hit,f);
    }
    public static double radius(double t){return .205-.143*pow(t,2.6);}
}
