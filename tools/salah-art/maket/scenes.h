// Bütün kadrlar. Hər funksiya bir şəkildir; mətnlə uyğunluq SalahGuideContent.kt-dəki addımlardan gəlir.
#pragma once
#include "body.h"
#define CL S.parts[B.cloth]
struct Fig { Scene S; Boy B; };
// Beldən yuxarı: ayaq üstə duran uşaq (dəstəmaz kadrları).
static void bust(Scene&S,Boy&B,Arm r,Arm l,D lean,D pitch,D yaw,D nose=0,D roll=0,V at={0,0,0}){ clothInit(S,B); Frame hip; hip.o=at+V{0,1.45,0}; addTorso(CL,B,hip,lean); Frame f; f.o=at; CL.ccs(0,f,{1,1,.78},{0,.50,0},{0,1.9,0},.39,.27,.02); addHead(S,B,headFrame(B,pitch,yaw,roll),neckOf(B),nose); addArm(S,B,CL,0,r); addArm(S,B,CL,1,l); }
static void kneel(Scene&S,Boy&B,Arm r,Arm l,D lean,D pitch,D yaw,D nose=0,V at={0,0,0},D turn=0){ clothInit(S,B); Frame hip; hip.R=rotY(turn); hip.o=at+V{0,.44,0}; addTorso(CL,B,hip,lean); legsKneel(S,B,CL); addHead(S,B,headFrame(B,pitch,yaw),neckOf(B),nose); addArm(S,B,CL,0,r); addArm(S,B,CL,1,l); }
static Arm T(Arm a){ a.touch=true; return a; }
static void cam(Scene&S,V t,D yaw,D pitch,D h,D asp){ S.cam.tgt=t;S.cam.yaw=yaw;S.cam.pitch=pitch;S.cam.h=h;S.cam.aspect=asp; }

// ===== Dəstəmaz =====
Scene wudu_hands(){ Scene S; Boy B; bust(S,B, A({-.20,1.86,.72},{-1.2,1.3,-.2},HP({.62,-.10,.75},{.10,-1,-.1},16,8,5,40,20),true), A({.24,1.74,.72},{1.2,1.2,-.2},HP({-.62,.0,.75},{-.1,1,.1},14,6,4,40,20),true),8,16,-6);
  tap(S,{.04,2.36,1.06},{1,0,-.25},.62); stream(S,{.04,2.36,1.06},{.04,1.97,1.04},.042); drops(S,{{.10,1.58,1.05},{.30,1.66,1.05},{.22,1.42,1.05},{.40,1.48,1.05}}); cam(S,{.16,2.50,.3},-30,6,2.60,1.0); return S; }
Scene wudu_mouth(){ Scene S; Boy B; bust(S,B, A({-.13,2.56,.86},{-.8,1.6,.9},HP({.10,.42,-1},{.0,1,.40},22,8,2,30,30),true), A({.40,1.50,.05},{1.0,1.8,-.6},HP({-.05,-1,.12},{-1,0,.1},16,8),true),3,2,0,2.2); torsoFolds(S,B);
  drops(S,{{-.45,2.60,.60},{-.45,2.46,.54},{-.45,2.28,.86},{-.45,2.12,.76}}); cam(S,{0,2.68,.28},-72,3,2.45,1.0); return S; }
Scene wudu_nose(){ Scene S; Boy B; HandPose h=HP({.12,.42,-1},{.10,-1,-.42},30,4,2,14,42,6); h.curl[0]=12; h.curl[2]=34; h.curl[3]=38; bust(S,B, A({-.11,2.80,.84},{-.8,1.6,.9},h,true), A({.40,1.50,.05},{1.0,1.8,-.6},HP({-.05,-1,.12},{-1,0,.1},16,8),true),3,-2,0,2.2); torsoFolds(S,B);
  drops(S,{{-.45,2.50,.94},{-.45,2.34,.84},{-.45,2.18,.96}}); cam(S,{0,2.68,.28},-72,3,2.45,1.0); return S; }
Scene wudu_face(){ Scene S; Boy B; bust(S,B, T(A({-.14,2.70,.53},{-1.3,1.45,.75},HP({.0,1,-.04},{.22,.0,-1},10,3,3,22,10),true)), T(A({.14,2.70,.53},{1.3,1.45,.75},HP({.0,1,-.04},{-.22,.0,-1},10,3,3,22,10),true)),4,8,0); torsoFolds(S,B);
  drops(S,{{-.62,3.02,.3},{-.68,2.80,.32},{.62,3.02,.3},{.68,2.80,.32},{-.12,2.36,.62},{.14,2.30,.62},{.0,2.16,.6}}); cam(S,{0,2.68,.15},-16,3,2.45,1.0); return S; }
Scene wudu_arm_right(){ Scene S; Boy B; bust(S,B, A({-.72,2.68,.50},{-1.0,1.0,.3},HP({-.05,1,.02},{.8,0,.6},8,4,5,32,10),true), A({-.26,2.32,.70},{1.0,1.3,.5},HP({-.96,.10,-.10},{.1,.0,-1},24,18,3,46,20),true),4,8,-16); torsoFolds(S,B);
  drops(S,{{-.98,2.62,.5},{-1.02,2.36,.5},{-.70,1.92,.5},{-.84,1.74,.5}}); cam(S,{-.16,2.68,.15},-10,3,2.45,1.0); return S; }
Scene wudu_head(){ Scene S; Boy B; bust(S,B, T(A({-.27,3.02,.50},{-1.5,2.0,1.0},HP({.24,.92,-.30},{.35,-.35,-1},16,8,5,30,10),true)), T(A({.27,3.02,.50},{1.5,2.0,1.0},HP({-.24,.92,-.30},{-.35,-.35,-1},16,8,5,30,10),true)),4,4,0); torsoFolds(S,B);
  headArrow(S,B,62,178); cam(S,{0,2.78,.10},-62,4,2.60,1.0); return S; }
Scene wudu_head_back(){ Scene S; Boy B; bust(S,B, T(A({-.44,2.86,-.14},{-1.2,1.9,.6},HP({.62,.45,-.62},{.80,.0,.55},14,8,5,30,10),true)), T(A({.44,2.86,-.14},{1.2,1.9,.6},HP({-.62,.45,-.62},{-.80,.0,.55},14,8,5,30,10),true)),4,4,0); torsoFolds(S,B);
  headArrow(S,B,150,34); cam(S,{0,2.78,.10},-92,4,2.60,1.0); return S; }
static void seat(Scene&S,Boy&B,Arm r,Arm l,bool boots){ clothInit(S,B); Frame hip; hip.o={0,.60,0}; addTorso(CL,B,hip,40); legsSit(S,B,CL,0,.86,boots); addArm(S,B,CL,0,r); addArm(S,B,CL,1,l); addHead(S,B,headFrame(B,2,0),neckOf(B)); stool(S,{0,0,-.05},.27,.36); }
Scene wudu_foot_right(){ Scene S; Boy B; seat(S,B, A({-.44,.42,.74},{-1.4,1.2,.2},HP({.45,-.45,.65},{.75,.1,-.45},24,14,5,45,30),true), A({.10,.36,1.00},{1.2,1.3,.6},HP({-.80,-.35,.10},{-.2,-.6,-.6},24,14,5,45,30),true),false);
  puddle(S,{-.05,0,.90},.66,.40); cam(S,{.03,1.13,.42},-52,9,2.80,1.0); return S; }
Scene khuff(){ Scene S; Boy B; seat(S,B, A({-.20,.40,.84},{-1.4,1.2,.2},HP({.08,-.30,1},{.05,-1,-.30},8,3,8,40,10)), A({.24,1.02,.62},{1.4,.8,.0},HP({-.10,-.30,1},{.0,-1,-.30},16,4,6,36,10)),true); cam(S,{.03,1.13,.42},-52,9,2.80,1.0); return S; }

// ===== Təyəmmüm =====
static void tcam(Scene&S){ earth(S,{0,0,1.28},.52,.21); cam(S,{0,1.23,.50},-55,8,2.95,1.0); }
Scene tayammum_strike(){ Scene S; Boy B; kneel(S,B, A({-.20,.32,.92},{-1.2,.9,.2},HP({.03,-.12,1},{0,-1,-.12},3,0,8,40,5)), A({.20,.32,.92},{1.2,.9,.2},HP({-.03,-.12,1},{0,-1,-.12},3,0,8,40,5)),36,0,0); tcam(S); return S; }
Scene tayammum_blow(){ Scene S; Boy B; kneel(S,B, A({-.17,1.28,.72},{-1.2,.6,.0},HP({.16,.30,.95},{.25,1,-.35},14,8,3,30,10)), A({.17,1.28,.72},{1.2,.6,.0},HP({-.16,.30,.95},{-.25,1,-.35},14,8,3,30,10)),6,14,0,1); 
  for(int i=0;i<3;i++){ D a=-.09+i*.09; S.strokes.push_back({{V{a*.7,1.70-i*.02,.64},V{a,1.64-i*.02,.71}},.75}); S.strokes.push_back({{V{a*1.1,1.61-i*.02,.73},V{a*1.3,1.55-i*.02,.80}},.75}); } tcam(S); return S; }
Scene tayammum_face(){ Scene S; Boy B; kneel(S,B, T(A({-.14,1.70,.56},{-1.3,.7,.6},HP({.0,1,-.04},{.22,.0,-1},10,3,3,22,10))), T(A({.14,1.70,.56},{1.3,.7,.6},HP({.0,1,-.04},{-.22,.0,-1},10,3,3,22,10))),6,8,0); tcam(S); return S; }
Scene tayammum_hands(){ Scene S; Boy B; kneel(S,B, A({-.14,1.12,.74},{-1.2,.6,.0},HP({.45,.02,.85},{.1,-1,0},6,3,5,36,10)), A({.32,1.30,.74},{1.4,.9,.2},HP({-.92,-.12,.20},{.0,-1,-.1},18,12,4,40,20)),6,16,0); tcam(S); return S; }

// ===== Qüsl =====
Scene ghusl_hands(){ Scene S; Boy B; kneel(S,B, A({-.20,1.06,.76},{-1.2,.6,-.1},HP({.62,-.10,.75},{.10,-1,-.1},16,8,5,40,20),true), A({.24,.95,.76},{1.2,.5,-.1},HP({-.62,.0,.75},{-.1,1,.1},14,6,4,40,20),true),10,16,0);
  V o{.04,1.66,1.10}; tap(S,o,{.62,0,.78},.95); stream(S,o,{.04,1.18,1.08},.042); drops(S,{{-.16,.82,1.05},{.06,.74,1.08},{.22,.86,1.08},{-.02,.56,1.08},{.18,.58,1.08}}); basin(S,{.42,0,1.78},.46,.34); cam(S,{.22,1.17,.78},-42,9,2.85,1.2); return S; }
Scene ghusl_wudu(){ Scene S; Boy B; kneel(S,B, A({-.46,1.42,.62},{-1.0,.3,.4},HP({.30,.80,.45},{.8,-.1,-.4},10,4,5,36,10),true), A({-.04,1.14,.72},{1.1,.5,.4},HP({-.96,.0,.0},{.1,.1,-1},24,16,3,46,20),true),12,14,-8); drops(S,{{-.60,.86,.8},{-.36,.80,.9},{-.10,.90,.95},{-.24,.62,.98}}); basin(S,{.05,0,1.48},.46,.34); cam(S,{.0,1.17,.60},-42,9,2.85,1.1); return S; }
static void wetHair(Scene&S,Boy&B){ Frame h=B.head; D a[7]={-70,-45,-22,0,24,47,72}; for(int i=0;i<7;i++){ D t=a[i]*PI/180; auto pt=[&](D y,D k){ D c=sqrt(std::max(0.0,1-pow((y-.61)/.415,2)))*.415*k; return h.at(sin(t)*c,y,cos(t)*c-.02); }; S.strokes.push_back({{pt(.98,1.02),pt(.90,1.02),pt(.80,1.02)},.5,B.headP,false,false,.10}); } }
Scene ghusl_hair(){ Scene S; Boy B; bust(S,B, T(A({-.34,3.06,.44},{-1.8,2.0,.5},HP({.36,.90,-.22},{.40,-.35,-.9},20,10,14,34,10),true)), T(A({.34,3.06,.44},{1.8,2.0,.5},HP({-.36,.90,-.22},{-.40,-.35,-.9},20,10,14,34,10),true)),4,14,0); wetHair(S,B); torsoFolds(S,B);
  drops(S,{{-.70,3.40,.2},{.70,3.40,.2},{-.66,3.66,.2},{.64,3.68,.2},{-.05,2.30,.62},{-.90,3.2,.2},{.92,3.2,.2}}); cam(S,{0,2.75,.15},-16,5,2.55,1.25); return S; }
// Su: ovucdan başa axır, saçın üstü ilə hamar dillər kimi yayılır.
static void pourOn(Scene&S,Boy&B,V from,V hit){ stream(S,from,hit,.075,.07); Part P; P.name="splash"; P.line=.72; P.k=.09; V c0=B.head.at(0,.605,-.02); V n=norm(hit-c0); V a=norm(cross(n,V{0,0,1})),b=cross(n,a); P.el(0,lookAt(c0+n*.40,n),{0,0,0},{.17,.17,.055}); D Ls[7]={.27,.36,.24,.40,.28,.38,.25}; for(int i=0;i<7;i++){ D t=(i+.5)*2*PI/7; V d=a*cos(t)+b*sin(t); V p=c0+n*.42; int m=5; for(int j=1;j<=m;j++){ D g=Ls[i]*2.2*j/m; V q=c0+(n*cos(g)+d*sin(g))*.415; P.rc(0,p,q,.052-.006*(j-1),.052-.006*j); p=q; } } S.add(P); }
static void two(Scene&S,V c,D s,int n){ vector<vector<V>> g; if(n==1) g={{{-.12,-.26},{.04,-.42},{.04,-.42},{.04,.42}}}; if(n==2) g={{{-.22,-.24},{-.10,-.40},{.12,-.38},{.20,-.20},{.08,.04},{-.24,.40},{-.24,.40},{.26,.40}}}; if(n==3) g={{{-.22,-.34},{.02,-.42},{.20,-.26},{.12,-.06},{-.04,-.03},{.16,.04},{.22,.22},{.04,.41},{-.24,.32}}}; if(n==9) g={{{-.2,-.2},{.2,.2}},{{-.2,.2},{.2,-.2}}}; for(auto&k:g){ Stroke t; t.screen=true; t.taper=false; t.w=1.15; for(auto&p:k) t.pts.push_back({c.x+p.x*s,c.y+p.y*s,0}); S.strokes.push_back(t);} }
Scene ghusl_three(){ Scene S; Boy B; Arm r=A({-.33,3.92,.26},{-1.9,3.0,.2},HP({.72,-.10,.20},{.30,.80,-.35},22,12,2,28,20),true),l=A({.33,3.92,.26},{1.9,3.0,.2},HP({-.72,-.10,.20},{-.30,.80,-.35},22,12,2,28,20),true); r.len=l.len=1.68; bust(S,B,r,l,0,6,0); V hit=B.head.at(0,1.0,.06); pourOn(S,B,hit+V{0,.42,.04},hit); cam(S,{0,3.12,.15},-10,2,2.80,1.25); two(S,{.38,.15,0},.17,3); two(S,{.50,.175,0},.17,9); return S; }
static void sideBoy(Scene&S,D ox,int w){ Boy B; V o{ox,0,0}; Arm r=A(o+V{-.40,1.5,.1},o+V{-1,1.6,-.6},HP({0,-1,.1},{1,0,0})),l=A(o+V{.40,1.5,.1},o+V{1,1.6,-.6},HP({0,-1,.1},{-1,0,0})); bust(S,B,r,l,2,8,0,0,0,o); D x=w==0?-1:w==1?1:0; V hit=B.head.at(x*.27,x?.90:1.0,.05); V top=hit+V{x*.02,x?.42:.32,.02}; pourOn(S,B,top,hit);
  Part H; H.name="palm"; H.k=0; H.k0=.06; H.fine=.06; H.ks={-1,.022,.022,.022,.022,.045}; int sd=w==1?1:0; D q=sd?1:-1; HandPose h=HP(V{-q*.86,-.50,.10},V{-q*.45,.75,.45},22,14,2,30,20); V wr=top+V{q*.32,.17,-.04}; addHand(H,wr,h,sd); H.rc(0,wr,wr+V{q*.30,.50,-.08},.058,.075); S.add(H); }
Scene ghusl_sides(){ Scene S; for(int i=0;i<3;i++) sideBoy(S,(i-1)*1.75,i); cam(S,{0,3.29,.15},0,3,2.14,2.45); S.cam.dist=40; for(int i=0;i<3;i++) two(S,{(i-1)*.818+(i==1?-.29:.30),.42,0},.13,i+1); return S; }
Scene ghusl_body(){ Scene S; Boy B; Part&C=clothInit(S,B); Frame hip; hip.o={0,1.45,0}; addTorso(C,B,hip,0); legsStand(S,B,C); addArm(S,B,CL,0,A({-.16,2.06,.44},{-1.2,1.5,.0},HP({.80,.42,.05},{.1,0,-1},10,4,5,40,10))); addArm(S,B,CL,1,A({.50,1.52,.16},{1.0,1.6,-.4},HP({.05,-1,.1},{-1,0,.1},14,6))); addHead(S,B,headFrame(B,6),neckOf(B)); puddle(S,{0,0,.05},.95,.42);
  Part H; H.name="shower"; H.k=.03; V y{0,1,0},sh{0,4.22,.05}; H.cc(0,sh,sh+y*.10,.30,.16,.02); H.rc(0,sh+y*.10,sh+y*.22,.06,.06); H.rc(0,sh+y*.22,sh+y*.24+V{.95,0,0},.055,.055); S.add(H);
  D xs[7]={-.66,-.44,-.24,0,.24,.44,.66}; for(int i=0;i<7;i++){ D k=xs[i]; auto L=[&](D t){return V{k*.40+k*.62*t,4.13-2.3*t,.10+.35*(1-fabs(k))};}; D ends=fabs(k)>.4?.95:.22; for(D t=.03+.03*(i%2);t<ends;t+=.15) S.strokes.push_back({{L(t),L(t+.075)},.62,-1,false,false,.02}); }
  drops(S,{{-.74,1.45,.2},{.84,1.30,.2},{-.66,.92,.2},{.72,.80,.2}},.042); S.lw=.0088; cam(S,{.12,2.16,0},-14,6,4.80,.66); return S; }
Scene wudu_arm_left(){ Scene S=wudu_arm_right(); S.mirror=true; return S; }
Scene wudu_foot_left(){ Scene S=wudu_foot_right(); S.mirror=true; return S; }
inline void reg(std::map<string,Scene(*)()>&m){
#define R(n) m[#n]=n;
R(wudu_hands)R(wudu_mouth)R(wudu_nose)R(wudu_face)R(wudu_arm_right)R(wudu_head)R(wudu_head_back)R(wudu_foot_right)R(wudu_arm_left)R(wudu_foot_left)R(tayammum_strike)R(tayammum_blow)R(tayammum_face)R(tayammum_hands)R(khuff)R(ghusl_hands)R(ghusl_wudu)R(ghusl_hair)R(ghusl_three)R(ghusl_sides)R(ghusl_body)
}
