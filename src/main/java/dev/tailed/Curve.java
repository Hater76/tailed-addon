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
        return at(side,t,clock,age,yaw,pitch,0);
    }
    public static Point at(int side,double t,double clock,double age,double yaw,double pitch,double run){
        double phase=clock*.12-4*t+side;
        Point idle=new Point(side*(.12+.85*t)+.08*t*sin(phase),
            .94+1.12*t*t+.10*t*sin(phase),-.10-1.65*t+.35*t*t);
        idle=running(idle,side,1,t,clock,run);
        return side==0?idle:attack(idle,side,t,age,yaw,pitch);
    }
    private static Point running(Point idle,int side,int row,double t,double clock,double run){
        Point straight=new Point(idle.x()*(1-t)+side*(.20+.24*row)*t,
            .94+(.12+.22*row)*t+.08*t*sin(clock*.23-5*t+row),
            idle.z()*(1-t)+(-.10-2.15*t)*t);
        return idle.blend(straight,run);
    }
    private static Point attack(Point idle,int side,double t,double age,double yaw,double pitch){
        if(age<=0 || age>=PERIOD) return idle;
        double f=pow(sin(PI*age/PERIOD),2);
        double u=t*t*(3-2*t);
        double wave=sin(PI*t)*sin(2*PI*age/PERIOD-3*t);
        // Smooth polynomial path: no polar wrap or hard tip clamp.
        double x=side*(.12*(1-t)+1.65*sin(PI*t)*(.85+.15*wave)+.18*t);
        double z=-.10+4.05*u;
        double y=.94+.30*sin(PI*t)+.22*wave-.65*t*sin(pitch);
        double turn=max(-.45,min(.45,yaw))*u;
        Point target=new Point(x*cos(turn)-z*sin(turn),y,z*cos(turn)+x*sin(turn));
        return idle.blend(target,f*t*t*(3-2*t));
    }
    public static Point guard(int index,double t,double clock){
        double side=index%2==0?1:-1;
        double row=index/2;
        double phase=index*1.73;
        double angle=side*(PI-(2.5+.31*row)*t)+.22*sin(phase+5*t)*t;
        double r=.12+.61*sin(PI*min(1,t/.75)/2)+.055*sin(phase+7*t)*t;
        double y=.83+(.18+row*.15)*t+side*.27*sin(PI*t)+.14*sin(phase+5*t)*t;
        if(row==0) y-=.46*t;
        if(row==3) y+=.35*t;
        return new Point(r*sin(angle),y+.035*sin(clock*.12+phase+t*4)*t,r*cos(angle));
    }

    // Eight independent idle paths share the same scale as the three-tail form.
    public static Point fourthIdle(int index,double t,double clock){return fourthIdle(index,t,clock,0);}
    public static Point fourthIdle(int index,double t,double clock,double run){
        int side=index%2==0?1:-1;
        int row=index/2;
        double theta=side*(PI-(.35+.42*row)*sin(PI*t*.72));
        double r=.12+(1.65+.10*row)*sin(PI*t*.68);
        Point idle=new Point(r*sin(theta)+.09*t*sin(clock*.12+index*1.7),
            .94+(.72+.39*row)*t*t+.12*t*sin(clock*.10+index*1.4-3*t),
            r*cos(theta));
        return running(idle,side,row,t,clock,run);
    }
    public static Point guardTransition(int index,double t,double clock,double amount){
        return guardTransition(index,t,clock,amount,0);
    }
    public static Point guardTransition(int index,double t,double clock,double amount,double run){
        Point a=fourthIdle(index,t,clock,run), b=guard(index,t,clock);
        double aa=atan2(a.x(),a.z()), bb=atan2(b.x(),b.z());
        double side=index%2==0?1:-1;
        if(side*aa<0) aa+=side*2*PI;
        if(side*bb<0) bb+=side*2*PI;
        double angle=aa+(bb-aa)*amount;
        double r=hypot(a.x(),a.z())*(1-amount)+hypot(b.x(),b.z())*amount;
        return new Point(r*sin(angle),a.y()*(1-amount)+b.y()*amount,r*cos(angle));
    }
    public static Point strike(int form,int side,double t,double clock,double age,double yaw,double pitch){
        return form==4 ? fourthStrike(side==1?6:7,t,clock,age,yaw,pitch,0) : at(side,t,clock,age,yaw,pitch);
    }
    public static Point fourthStrike(int index,double t,double clock,double age,double yaw,double pitch,double guard){
        return fourthStrike(index,t,clock,age,yaw,pitch,guard,0);
    }
    public static Point fourthStrike(int index,double t,double clock,double age,double yaw,double pitch,double guard,double run){
        Point idle=guardTransition(index,t,clock,guard,run);
        if(age<0 || age>=PERIOD || (index!=6 && index!=7)) return idle;
        int side=index%2==0?1:-1;
        return idle.blend(attack(idle,side,t,age,yaw,pitch),1-guard);
    }
    public static double radius(double t){return .205-.143*pow(t,2.6);}
}
