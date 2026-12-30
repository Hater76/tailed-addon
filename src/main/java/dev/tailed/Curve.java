package dev.tailed;

import static java.lang.Math.*;

public final class Curve {
    public static final int STEPS=28, PERIOD=10;
    public record Point(double x,double y,double z){
        public Point add(Point v){return new Point(x+v.x,y+v.y,z+v.z);}
        public Point scale(double k){return new Point(k*x,k*y,k*z);}
        public Point blend(Point v,double t){return scale(1-t).add(v.scale(t));}
    }
    // Local coordinates: +z forward, origin at the feet.
    public static Point at(int side,double t,double clock,double age,double yaw,double pitch){
        double phase=clock*.115+side*.9-t*3;
        double curl=sin(PI*t*.84);
        Point idle=new Point(side*(.14+1.15*curl+.15*t*sin(phase)),
            .89-.28*sin(PI*t)+1.34*t*t+.16*t*cos(phase),
            -.18-2.15*t+.76*t*t*t+.18*t*sin(phase));
        if(age<0||age>=PERIOD) return idle;
        double f=min(1,age/4);
        if(age>5) f=(PERIOD-age)/5;
        f=f*f*(3-2*f);
        double reach=4.35*t*t;
        double flank=side*(.14*(1-t)+.93*sin(PI*t)*pow(1-t,1.6)+1.32*sin(PI*f)*t);
        double forward=reach*cos(pitch)-.18*(1-t);
        Point hit=new Point(flank*cos(yaw)-forward*sin(yaw),
            .89+.42*t+.26*sin(PI*t)-reach*sin(pitch),
            forward*cos(yaw)+flank*sin(yaw));
        return idle.blend(hit,f*(1-pow(1-t,5)));
    }
    public static double radius(double t){return .205-.143*pow(t,2.6);}
}
