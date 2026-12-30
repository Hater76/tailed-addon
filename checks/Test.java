import dev.tailed.Curve;
class Test{
 public static void main(String[] a){
 for(int i=0;i<=100;i++){double t=i/100.; var mid=Curve.at(0,t,12,4,1,1);assert mid.equals(Curve.at(0,t,12,-1,0,0));assert mid.z()<0;}
 for(int s:new int[]{-1,1}){
  for(int i=0;i<=100;i++){
   double age=i*.1;var root=Curve.at(s,0,0,age,0,0);
   assert Math.abs(root.x()-.25*s)<1e-6;
   assert Math.abs(root.z()+.12)<1e-6;
   for(int j=0;j<=Curve.STEPS;j++){
    double t=j/(double)Curve.STEPS;
    var v=Curve.at(s,t,0,age,0,0);
    assert Double.isFinite(v.x()+v.y()+v.z()) && Curve.radius(t)>0;
   }
  }
  for(int i=1;i<=4;i++){
    double gap=100;
    for(int j=12;j<=Curve.STEPS;j++){
     double t=j/(double)Curve.STEPS;var v=Curve.at(s,t,0,4,0,0);
     gap=Math.min(gap,Math.hypot(v.x(),v.z()-i)-Curve.radius(t)-.08-.3);
    }
    System.out.println("side "+s+" distance "+i+" clearance "+gap);
    assert gap<0;
  }
  assert Curve.at(s,1,0,4,0,0).z()==4.35;
  assert Curve.at(s,1,0,10,0,0).z()<0;
 }
 }}
