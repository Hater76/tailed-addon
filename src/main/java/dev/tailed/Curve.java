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
        double sweep=side*(1.15-2.3*max(0,min(1,(age-3)/7)))*t*t;
        double reach=4.35*t*t;
        double flank=side*.25*(1-t)+sweep;
        double forward=reach*cos(pitch)-.12*(1-t);
        Point hit=new Point(flank*cos(yaw)-forward*sin(yaw),
            .94+.37*t+.26*sin(PI*t)-reach*sin(pitch),
            forward*cos(yaw)+flank*sin(yaw));
        return idle.blend(hit,f*(1-pow(1-t,5)));
    }
    public static Point guard(int index,double t,double clock){
        double side=index%2==0?1:-1;
        double row=index/2;
        double angle=side*(PI-3.8*t);
        double r=.32+.43*sin(PI*t*.8);
        return new Point(r*sin(angle),.65+row*.24+.30*t+.035*sin(clock*.12+t*4),r*cos(angle));
    }

    public static double radius(double t){return .205-.143*pow(t,2.6);}
}
