package dev.tailed;

import static java.lang.Math.*;

public final class Gait {
    private double speed,lift,bounce,previousSpeed,previousLift,previousBounce,fall;
    private boolean airborne;
    private int last=Integer.MIN_VALUE;
    public void update(int tick,double amount,boolean sprint,boolean ground,double dy){
        if(last==tick) return;
        if(last!=tick-1){speed=lift=bounce=fall=0;airborne=false;}
        last=tick;
        previousSpeed=speed;previousLift=lift;previousBounce=bounce;
        speed+=.35*(min(1,abs(amount)*(sprint?1.55:1.05))*(sprint?1:.65)-speed);
        lift+=.45*((ground?0:max(-1,min(1,dy*3)))-lift);
        bounce*=.68;
        if(!ground) fall=max(fall,min(1,-dy*3));
        else if(airborne){bounce=fall;fall=0;}
        airborne=!ground;
    }
    private static double lerp(double a,double b,double t){return a+(b-a)*t;}
    public double run(double partial){return min(1,1.18*lerp(previousSpeed,speed,partial));}
    public Curve.Point chakra(int side,double t,double clock,double walk,double partial){
        double run=lerp(previousSpeed,speed,partial);
        run=min(1,run*1.18);
        double jump=lerp(previousLift,lift,partial);
        double land=lerp(previousBounce,bounce,partial);
        double stride=walk*.6662-3.4*t+side*.85;
        double wave=clock*.14-4.3*t+side*.9;
        double spread=sin(2.38*t);
        double x=.125+(.86-.32*run)*spread+.12*t*sin(wave)+.17*run*t*sin(stride);
        double y=.94+1.48*t*t-.12*sin(PI*t)+.12*t*cos(wave)
            +t*(run*(.23*cos(stride)-.86)-.55*jump-.36*land);
        double z=-.12-2.05*t+.86*t*t*t+t*(.12*sin(wave)-.84*run-.15*jump);
        Curve.Point idle=new Curve.Point(side*x,y,z);
        Curve.Point straight=new Curve.Point(side*(.125+.32*t+.065*t*sin(stride)),
            .94+.12*t+.10*t*cos(stride)-.55*t*jump-.36*t*land,
            -.12-2.75*t+.055*t*sin(wave)-.15*t*jump);
        return idle.blend(straight,run*run);
    }
}
