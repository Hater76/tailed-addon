import dev.tailed.Curve;
import dev.tailed.Gait;
class Test{
 public static void main(String[] a){
 for(int index=0;index<8;index++) for(int j=0;j<=100;j++){
  double t=j/100.;
  var idle=Curve.fourthIdle(index,t,12); var guard=Curve.guard(index,t,12);
  var start=Curve.guardTransition(index,t,12,0); var end=Curve.guardTransition(index,t,12,1);
  assert Math.abs(start.x()-idle.x())+Math.abs(start.z()-idle.z())<1e-8;
  assert Math.abs(end.x()-guard.x())+Math.abs(end.z()-guard.z())<1e-8;
  for(int k=0;k<=100;k++){
   var v=Curve.guardTransition(index,t,12,k/100.);
   assert Double.isFinite(v.x()+v.y()+v.z());
   assert Math.hypot(v.x(),v.z())>=Math.min(Math.hypot(idle.x(),idle.z()),Math.hypot(guard.x(),guard.z()))-1e-8;
  }
 }
 for(int side:new int[]{-1,1}){
  Gait g=new Gait();
  g.update(0,0,false,true,0);
  var rest=g.chakra(side,1,0,0,1);
  for(int i=1;i<=20;i++)g.update(i,.65,false,true,0);
  var walk=g.chakra(side,1,0,0,1);
  for(int i=21;i<=40;i++)g.update(i,1,true,true,0);
  var run=g.chakra(side,1,0,0,1);
  assert rest.z()>walk.z() && walk.z()>run.z();
  assert Math.abs(run.y()-.94)<.25;
  assert !run.equals(g.chakra(side,1,0,3,1));
  g.update(41,1,true,false,.42);
  var rise=g.chakra(side,1,0,0,1);
  assert rise.y()<run.y();
  for(int i=42;i<=50;i++)g.update(i,1,true,false,-.4);
  var drop=g.chakra(side,1,0,0,1);
  assert drop.y()>run.y();
  g.update(51,1,true,true,0);
  assert g.chakra(side,1,0,0,1).y()<drop.y();
  assert g.chakra(side,0,12,5,1).equals(new Curve.Point(.125*side,.94,-.12));
 }
 for(int i=0;i<=100;i++){double t=i/100.; var mid=Curve.at(0,t,12,4,1,1);assert mid.equals(Curve.at(0,t,12,-1,0,0));assert mid.z()<0;}
 for(int s:new int[]{-1,1}){
  for(int i=0;i<=100;i++){
   double age=i*.1;var root=Curve.at(s,0,0,age,0,0);
   assert Math.abs(root.x()-.12*s)<1e-6;
   assert Math.abs(root.z()+.10)<1e-6;
   for(int j=0;j<=Curve.STEPS;j++){
    double t=j/(double)Curve.STEPS;
    var v=Curve.at(s,t,0,age,0,0);
    assert Double.isFinite(v.x()+v.y()+v.z()) && Curve.radius(t)>0;
    if(t>=.20) assert Math.hypot(v.x(),v.z())>=.69;
   }
  }
  for(int i=1;i<=4;i++){
    double gap=100;
    for(int age=4;age<=9;age++) for(int j=12;j<=Curve.STEPS;j++){
      double t=j/(double)Curve.STEPS;var v=Curve.at(s,t,0,age,0,0);
      gap=Math.min(gap,Math.hypot(v.x(),v.z()-i)-Curve.radius(t)-.08-.3);
    }
    assert gap<0 : "distance "+i+" gap "+gap;
  }
  assert Curve.at(s,1,0,14,0,0).z()<0;
  for(int i=0;i<8;i++) for(int j=0;j<=28;j++){
    var v=Curve.guard(i,j/28.,0);
    assert Double.isFinite(v.x()+v.y()+v.z());
    assert Math.hypot(v.x(),v.z())<.8;
  }
 }
 }}
