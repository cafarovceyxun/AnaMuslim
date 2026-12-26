// Maketin bədəni: «Namazın qılınışı» kadrlarındakı uşaq — yumru baş, dişli çolka, üzsüz, uzun köynək.
// Ölçü: tam boy 3.7 vahid. Uşaq +z-ə baxır, onun sağı −x-dir.
#pragma once
#include "engine.h"
struct HandPose { V f{0,1,0}, p{0,0,1}; D curl[4]={12,12,12,12}; D mcp=8; D spread=5; D tSpread=48,tOpp=25,tCurl=14; };
struct Arm { V wrist; V hint; HandPose h; bool rolled=false; D len=1; bool touch=false; /* əl başa toxunur: içinə girmir, havada da qalmır */ };
struct Leg { V ankle; V fwd{0,0,1}; V up{0,1,0}; V knee; };
struct Boy { Frame hip; D lean=0; Frame chest; Frame head; int cloth=-1,headP=-1,armP[2]={-1,-1},legP[2]={-1,-1}; V shoulder[2]; V elbow[2]; };
const D UA=0.52,FA=0.47;
inline V ik(V s,V w,V hint,D a,D b,V&w2){ V d=w-s; D L=len(d); D mx=(a+b)*0.999; w2=w; if(L>mx){w2=s+d*(mx/L);L=mx;d=w2-s;} V u=norm(d); D x=(a*a-b*b+L*L)/(2*L); D h=sqrt(std::max(0.0,a*a-x*x)); V n=hint-s; n=norm(n-u*dot(n,u)); return s+u*x+n*h; }

inline Frame handFrame(V wrist,const HandPose&h,int side){ V f=norm(h.f); V p=norm(h.p-f*dot(h.p,f)); V x=cross(f,p)*(side==0?1:-1); return {{x,f,p},wrist}; }   // side 0 = sağ
const D HS=1.24;
inline void addHand(Part&P,V wrist,const HandPose&h,int side){
  Frame F=handFrame(wrist,h,side); size_t n0=P.p.size(); struct Sc{Part&P;size_t n;V o;~Sc(){for(size_t i=n;i<P.p.size();i++){auto&q=P.p[i];if(q.k==RC){q.a=o+(q.a-o)*HS;q.b=o+(q.b-o)*HS;q.r1*=HS;q.r2*=HS;}else{q.f.o=o+(q.f.o-o)*HS;q.s=q.s*HS;q.rnd*=HS;}}}} sc{P,n0,wrist};
  P.bx(0,F,{0.002,0.088,0},{0.050,0.050,0.006},0.028);
  P.el(0,F,{0.050,0.062,0.018},{0.032,0.054,0.026});
  D bx[4]={0.062,0.021,-0.020,-0.059},by[4]={0.142,0.152,0.147,0.130},ln[4]={0.158,0.176,0.164,0.128},r0[4]={0.0236,0.0244,0.0236,0.0208};
  D sp[4]={1.0,0.3,-0.45,-1.3};
  for(int i=0;i<4;i++){ D a=0; V q=F.at(bx[i],by[i]-0.02,0.002); D c[3]={h.mcp+h.curl[i]*0.6,h.curl[i],h.curl[i]*0.8}; D l[3]={ln[i]*0.46+0.02,ln[i]*0.30,ln[i]*0.24}; D r=r0[i]; D s=h.spread*sp[i]*PI/180;
    for(int j=0;j<3;j++){ a+=c[j]*PI/180; V d=F.dir(sin(s)*cos(a),cos(s)*cos(a),sin(a)); V e=q+d*l[j]; P.rc(i+1,q,e,r,r*0.93); q=e; r*=0.93; } }
  D ts=h.tSpread*PI/180,to=h.tOpp*PI/180; V q=F.at(0.044,0.030,0.010); V d=norm(F.dir(sin(ts)*cos(to),cos(ts)*cos(to),sin(to))); V ax=norm(cross(d,F.dir(-0.5,0.3,1))); D l[3]={0.078,0.062,0.050}; D r=0.027; for(int j=0;j<3;j++){ V e=q+d*l[j]; P.rc(5,q,e,r,r*0.92); q=e; r*=0.92; d=rotAx(d,ax,h.tCurl); }
}
const D FS=1.15;
inline void addFoot(Part&P,V an,V fwd,V up,int side){ size_t n0=P.p.size(); struct Sc{Part&P;size_t n;V o;~Sc(){for(size_t i=n;i<P.p.size();i++){auto&q=P.p[i];q.a=o+(q.a-o)*FS;q.b=o+(q.b-o)*FS;q.r1*=FS;q.r2*=FS;}}} sc{P,n0,an}; V z=norm(fwd); V y=norm(up-z*dot(up,z)); V x=cross(y,z)*(side==0?1:-1); Frame F{{x,y,z},an};  // x = baş barmaq tərəfi
  P.rc(0,F.at(0,0.02,0),F.at(0,-0.045,-0.045),0.062,0.060);
  P.rc(0,F.at(0,-0.03,0.01),F.at(0.012,-0.062,0.165),0.060,0.040);
  P.rc(0,F.at(0,-0.055,-0.03),F.at(-0.030,-0.070,0.155),0.045,0.033);
  D tx[5]={0.040,0.004,-0.024,-0.049,-0.070},tz[5]={0.165,0.180,0.172,0.158,0.140},r[5]={0.036,0.026,0.025,0.023,0.021},l[5]={0.075,0.060,0.052,0.045,0.036};
  for(int i=0;i<5;i++) P.rc(i+1,F.at(tx[i],-0.066,tz[i]),F.at(tx[i]*1.08,-0.074,tz[i]+l[i]),r[i]*0.94,r[i]);
}
// Gövdədə yüngül qırışlar (yan və qabaq) — makedakı kimi seyrək.
inline void torsoFolds(Scene&S,Boy&B){ Frame T=B.chest; for(int k=-1;k<=1;k+=2){ S.strokes.push_back({{T.at(k*.21,.62,.12),T.at(k*.17,.46,.19),T.at(k*.15,.30,.22)},.55,B.cloth,false,false,.12}); } S.strokes.push_back({{T.at(.03,.34,.27),T.at(.02,.02,.27)},.55,B.cloth,false,false,.2}); }
inline int hairPaint(V q){ static const D T[][2]={{-180,.17},{-120,.17},{-110,.25},{-102,.40},{-78,.40},{-71,.60},{-60,.68},{-52,.55},{-42,.74},{-33,.59},{-22,.78},{-13,.65},{-4,.82},{8,.58},{17,.79},{27,.62},{37,.77},{48,.55},{60,.69},{71,.60},{78,.40},{102,.40},{110,.25},{120,.17},{180,.17}};
  D th=atan2(q.x,q.z+0.02)*180/PI; int n=sizeof(T)/sizeof(T[0]); for(int i=0;i+1<n;i++) if(th<=T[i+1][0]){ D t=(th-T[i][0])/(T[i+1][0]-T[i][0]); return q.y>T[i][1]+(T[i+1][1]-T[i][1])*t?1:0; } return 1; }

inline void addHead(Scene&S,Boy&B,Frame hd,V neckBase,D nose=0.0,function<D(V)> hairBump=nullptr){ B.head=hd; Part P; P.name="head"; P.k=0.12;
  P.rc(0,hd.at(0,.60,-.035),hd.at(0,.62,-.005),.415,.405);
  P.el(0,hd,{0,.365,.080},{.312,.342,.300});
  if(nose>0) P.rc(0,hd.at(0,.36,.335),hd.at(0,.325,.355+nose*0.02),.030,.034);
  { Part N; N.name="neck"; N.rc(0,neckBase+mul(B.chest.R,V{0,-.10,.035}),hd.at(0,.26,-.07),.132,.132); S.add(N); auto&C=S.parts[B.cloth]; C.ha=N.p[0].a; C.hb=N.p[0].b; C.hr=.150; } Frame ears[2];
  for(int s=-1;s<=1;s+=2){ Frame e{mul(hd.R,mul(rotY(s*24),rotZ(-s*8))),hd.at(s*.400,.415,-.045)}; P.el(s<0?1:2,e,{0,0,0},{.055,.118,.080}); ears[s>0]=e; }
  P.ks={-1,0.012,0.012}; Frame e0=ears[0],e1=ears[1]; P.paint=[hd,e0,e1](V p){ V r{.055,.118,.080}; if(sdEll(e0.loc(p),r)<.006||sdEll(e1.loc(p),r)<.006) return 0; return hairPaint(hd.loc(p)); };
  B.headP=S.add(P);
  for(int s=-1;s<=1;s+=2){ Frame e{mul(hd.R,mul(rotY(s*24),rotZ(-s*8))),hd.at(s*.400,.415,-.045)};
    S.strokes.push_back({{e.at(s*.040,.055,.030),e.at(s*.050,.066,-.012),e.at(s*.051,.020,-.036),e.at(s*.050,-.030,-.014),e.at(s*.045,-.050,.018)},0.6,-1,false,false,0.13}); }
}
// Qol: çiyindən biləyə. rolled → qol çırmalı, dirsək açıqdır.
inline void addArm(Scene&S,Boy&B,Part&cloth,int side,Arm A){ V s=B.shoulder[side]; V w; if(A.touch&&B.headP>=0){ auto&HP_=S.parts[B.headP]; int n=1; for(auto&q:HP_.p)n=std::max(n,q.sub+1); HP_.nsub=n; V pn=handFrame(A.wrist,A.h,side).R.z; for(int it=0;it<8;it++){ Part T; T.k=.045; addHand(T,A.wrist,A.h,side); D g=1e9; int ss; for(auto&q:T.p){ if(q.k==RC){ g=std::min(g,HP_.eval(q.a,ss)-q.r1); g=std::min(g,HP_.eval(q.b,ss)-q.r2); } else g=std::min(g,HP_.eval(q.f.o,ss)-q.rnd-.012); } A.wrist=A.wrist+pn*(g*.8+.004); } }
   V e=ik(s,A.wrist,A.hint,UA*A.len,FA*A.len,w); B.elbow[side]=e; Part P; P.name=side?"armL":"armR"; P.k=0; P.k0=.06; P.fine=.06; P.ks={-1,.022,.022,.022,.022,.045}; int cs=side+1;
  addHand(P,w,A.h,side); Frame hf=handFrame(w,A.h,side);
  if(A.rolled){ V c=mix(s,e,0.60); P.rc(0,mix(s,e,0.4),e,.090,.078); P.rc(0,e,mix(e,w,.92),.084,.058); P.rc(0,mix(e,w,.9),hf.at(0,.06,0),.058,.046);
    cloth.rc(cs,s,mix(s,e,0.35),.150,.135); cloth.cc(cs,mix(s,e,0.2),c,.140,.132,.03); Part RL; RL.name="cuff"; RL.k=.01; RL.cc(0,mix(s,e,.52),mix(s,e,.70),.146,.146,.045); S.add(RL); }
  else { P.rc(0,mix(e,w,.6),w,.062,.055); P.rc(0,w,hf.at(0,.06,0),.055,.046); cloth.rc(cs,s,e,.150,.122); V c=mix(e,w,.93); cloth.cc(cs,e-norm(c-e)*0.02,c,.122,.098,.02); cloth.rc(cs,e,mix(e,c,.5),.122,.110); }
  // dirsəyin içindən yayılan iki uzun qırış (ekran müstəvisində)
  { int cl=B.cloth; if(!A.rolled) S.late.push_back([=](Scene&Z){ auto Q=[&](V p){V q=Z.proj(p);return V{(q.x-Z.W*.5)/Z.H,q.y/Z.H,0};}; V E=Q(e),u=Q(s)-E,f=Q(w)-E; D k=1/Z.cam.h; if(len(u)<.25*k||len(f)<.25*k)return; u=norm(u);f=norm(f); V in=u+f; if(len(in)<.45)return; in=norm(in); V c=E+in*(.13*k);
      Stroke a; a.screen=true;a.mask=cl;a.w=.62; a.pts={c+u*(.05*k),c-in*(.05*k)+u*(.13*k),c-in*(.13*k)+u*(.30*k)}; Z.strokes.push_back(a); a.w=.55; a.pts={c+f*(.02*k),c-in*(.10*k)+f*(.03*k),c-in*(.19*k)+f*(.0*k)}; Z.strokes.push_back(a); }); }
  B.armP[side]=S.add(P);
}
inline Part& clothInit(Scene&S,Boy&B){ if(S.parts.capacity()<200) S.parts.reserve(200); /* istinadlar köhnəlməsin */ Part P; P.name="cloth"; P.k=0.05; P.k0=0.28; P.ks={-1,.07,.07,.10,.10,.05,.05}; B.cloth=S.add(P); return S.parts[B.cloth]; }
// Gövdə: hip — çanaq, lean — irəli əyilmə (dərəcə).
inline void addTorso(Part&C,Boy&B,Frame hip,D lean,D twist=0){ B.hip=hip; B.lean=lean; Frame T{mul(hip.R,rotX(lean)),hip.o}; B.chest=T;
  C.rc(0,T.at(0,.10,0),T.at(0,.78,0),.245,.195); C.rc(0,T.at(-.10,.12,0),T.at(-.12,.84,0),.185,.150); C.rc(0,T.at(.10,.12,0),T.at(.12,.84,0),.185,.150);
  C.rc(0,T.at(-.18,.93,-.01),T.at(.18,.93,-.01),.118,.118); Frame U{mul(T.R,rotY(twist)),T.o}; C.hole=true; B.shoulder[0]=U.at(-.235,.955,0); B.shoulder[1]=U.at(.235,.955,0); }
inline V neckOf(Boy&B){ return B.chest.at(0,1.02,0); }
inline Frame headFrame(Boy&B,D pitch,D yaw=0,D roll=0){ M base=mul(B.hip.R,rotX(B.lean*0.55)); return {mul(base,mul(rotY(yaw),mul(rotX(pitch),rotZ(roll)))),B.chest.at(0,1.13,.03)}; }
inline void legsStand(Scene&S,Boy&B,Part&C,D hem=.50){ Frame f; f.o={B.hip.o.x,0,B.hip.o.z}; f.R=B.hip.R; C.ccs(0,f,{1,1,.78},{0,hem,0},{0,B.hip.o.y+.45,0},.39,.27,.02);
  S.strokes.push_back({{f.at(.01,1.55,.28),f.at(.0,1.15,.29)},.6,B.cloth,false,false,.3}); S.strokes.push_back({{f.at(-.20,1.35,.22),f.at(-.235,.95,.24)},.55,B.cloth,false,false,.3}); S.strokes.push_back({{f.at(.22,1.05,.22),f.at(.25,.66,.24)},.55,B.cloth,false,false,.3});
  for(int s=0;s<2;s++){ D x=s?.165:-.165; Part P; P.name="leg"; P.k=.03; P.rc(0,f.at(x,.85,0),f.at(x,.13,-.01),.085,.060); addFoot(P,f.at(x,.115,-.01),f.dir(s?.38:-.38,0,1),{0,1,0},s); P.ks={-1,.012,.012,.012,.012,.012}; B.legP[s]=S.add(P);} }
// Diz üstə oturuş: çanaq dabanların üstündə.
inline void legsKneel(Scene&S,Boy&B,Part&C){ Frame h=B.hip; for(int s=0;s<2;s++){ D x=s?1:-1; V kn=h.at(x*.20,-.20,.66),hp=h.at(x*.13,-.03,.02),an=h.at(x*.27,-.31,-.10); C.rc(3+s,hp,kn,.235,.180); C.rc(3+s,kn,h.at(x*.17,-.25,.05),.160,.150);
    Part P; P.name="leg"; P.k=.03; P.ks={-1,.012,.012,.012,.012,.012}; P.rc(0,h.at(x*.24,-.28,.16),an,.085,.066); addFoot(P,an,h.dir(x*.30,-.08,-1),h.dir(0,-1,0),s); B.legP[s]=S.add(P);} { for(int k=-1;k<=1;k+=2){ S.strokes.push_back({{h.at(k*.30,-.02,.16),h.at(k*.34,-.12,.34),h.at(k*.34,-.16,.46)},.55,B.cloth,false,false,.3}); S.strokes.push_back({{h.at(k*.36,-.22,.12),h.at(k*.37,-.27,.30)},.5,B.cloth,false,false,.3}); } } C.rc(0,h.at(-.10,-.10,.02),h.at(.10,-.10,.02),.25,.25); }

// Çömbəlib oturuş (kətil üstə): fs ayağı qabaqda, balaq dizədək çırmalı.
inline void legsSit(Scene&S,Boy&B,Part&C,int fs,D fz=.80,bool boots=false){ Frame h=B.hip; for(int s=0;s<2;s++){ D x=s?1:-1; bool fr=s==fs; V an{h.o.x+x*(fr?.17:.16),.125,h.o.z+(fr?fz:.34)}; V hp=h.at(x*.14,-.02,.05),wn; V kn=ik(hp,an,hp+V{x*(fr?.35:.05),1.4,.9},.62,.60,wn);
    C.rc(3+s,hp,kn,.215,.150); V c=mix(kn,an,.30); C.rc(3+s,kn,mix(kn,an,.12),.150,.150); C.cc(3+s,mix(kn,an,.02),c,.150,.158,.03);
    Part P; P.name="leg"; P.k=.03; P.ks={-1,.012,.012,.012,.012,.012}; V fwd{x*.12,0,1};
    if(boots){ P.name="boot"; P.k=.07; V z=norm(fwd),y{0,1,0}; P.rc(0,mix(kn,an,.45),an,.120,.100); P.rc(0,an+y*-.03,an+z*.20+y*-.045,.095,.078); P.rc(0,an+y*-.045-z*.02,an+z*.24+y*-.050,.075,.072); P.cut=true; P.cutN={0,-1,0}; P.cutD=.0; V t0=mix(kn,an,.62); V ax=norm(kn-an); P.paint=[=](V p){ if(p.y<.050) return 2; return dot(p-t0,ax)>0?1:0; }; }
    else { P.rc(0,kn,an,.092,.060); addFoot(P,an,fwd,{0,1,0},s); }
    B.legP[s]=S.add(P);} C.rc(0,h.at(-.10,-.05,-.02),h.at(.10,-.05,-.02),.25,.25); }
// ---- əşyalar ----
inline Frame lookAt(V o,V z,V u={0,1,0}){ z=norm(z); V x=norm(cross(u,z)); return {{x,cross(z,x),z},o}; }
inline void drop(Scene&S,V p,D r=.030,V dir={0,-1,0}){ Part P; P.name="drop"; P.k=.02; P.line=.72; V d=norm(dir); P.rc(0,p-d*r*2.1,p,r*.12,r); S.add(P); }
inline void drops(Scene&S,vector<V> v,D r=.030){ for(auto&p:v) drop(S,p,r); }
inline int stream(Scene&S,V a,V b,D r,D wob=.10){ Part P; P.name="water"; P.line=.72; P.fn(0,[=](V p){ D t=clamp(dot(p-a,b-a)/dot(b-a,b-a),0,1); V c=mix(a,b,t); D w=r*(1+wob*sin(t*17+1)+wob*.6*sin(t*31)); return (len(p-c)-w)*.8; }); P.bc=(a+b)*.5; P.br=len(b-a)*.5+r*1.6; int i=S.add(P); S.strokes.push_back({{mix(a,b,.12)+V{r*.25,0,r},mix(a,b,.62)+V{r*.1,0,r}},.45,i,false,false,.3}); return i; }
// Kran: çıxış nöqtəsi o, boru dir istiqamətinə gedir.
inline void tap(Scene&S,V o,V dir,D L=.6){ V d=norm(dir),y{0,1,0}; Part P; P.name="tap"; P.k=.03; P.rc(0,o+y*.10,o+y*.16+d*.07,.055,.055); P.rc(0,o+y*.16+d*.07,o+y*.17+d*L,.060,.060); P.cc(1,o,o+y*.09,.066,.060,.012); P.cc(2,o+y*.16+d*.20,o+y*.29+d*.20,.045,.036,.01); V x=norm(cross(y,d)); P.rc(3,o+y*.32+d*.20-x*.02-d*.12,o+y*.32+d*.20+d*.12,.032,.032); P.ks={-1,0,0,0}; S.add(P);
  Part R; R.name="rosette"; R.cc(0,o+y*.17+d*(L-.02),o+y*.17+d*(L+.05),.13,.13,.015); S.add(R); }
// Ləyən: ağzı açıq qab, içində su.
inline void basin(Scene&S,V c,D R,D h,bool water=true){ Part P; P.name="basin"; P.fn(0,[=](V p){ V q=p-c; D o=sdCappedCone(q,V{0,0,0},V{0,h,0},R*.74,R)-.012,i=sdCappedCone(q,V{0,.05,0},V{0,h+.3,0},R*.72,R*1.10); D rim=len(V{hypot(q.x,q.z)-R,q.y-h,0})-.034; return std::min(std::max(o,-i),rim)*.9; }); P.paint=[=](V p){ V q=p-c; return len(V{hypot(q.x,q.z)-R,q.y-h,0})<.045?1:0; }; P.bc=c+V{0,h*.5,0}; P.br=hypot(R*1.12,h*.7); S.add(P);
  if(water){ Part W; W.name="surf"; W.line=.7; W.cc(0,c+V{0,h*.60,0},c+V{0,h*.70,0},R*.90,R*.92); S.add(W); } }
// Ovdan (qulplu su qabı): F.y — ağzı yuxarı, F.z — lüləyə tərəf.
inline void ewer(Scene&S,Frame F){ Part P; P.name="ewer"; P.k=.05; P.ks={-1,.03,.02}; P.el(0,F,{0,0,0},{.150,.165,.150}); P.rc(0,F.at(0,.10,0),F.at(0,.26,0),.075,.062); P.cc(0,F.at(0,.24,0),F.at(0,.30,0),.070,.092,.012); P.rc(1,F.at(0,.0,.12),F.at(0,.14,.27),.040,.026); P.rc(1,F.at(0,.14,.27),F.at(0,.20,.33),.026,.024);
  vector<V> h{{0,.24,-.07},{0,.27,-.17},{0,.18,-.24},{0,.04,-.23},{0,-.03,-.14}}; auto c=spline(h,4); for(size_t i=0;i+1<c.size();i++) P.rc(2,F.at(c[i].x,c[i].y,c[i].z),F.at(c[i+1].x,c[i+1].y,c[i+1].z),.022,.022); P.cc(0,F.at(0,-.17,0),F.at(0,-.13,0),.095,.085,.01); S.add(P); }
inline void earth(Scene&S,V c,D R,D h){ Part P; P.name="earth"; P.line=.9; P.fn(0,[=](V p){ V q=p-c; D a=atan2(q.z,q.x),r=hypot(q.x,q.z); D rr=R*(1+.07*sin(a*3+1)+.05*sin(a*7)); D u=clamp(r/rr,0,1); D y=h*pow(1-u*u,1.1)*(1+.16*sin(q.x*13+q.z*5)+.10*sin(q.z*17-q.x*7)); return std::max((q.y-y)*.42,-q.y-.02)+ (r>rr?(r-rr)*.6:0); }); P.bc=c; P.br=R*1.35; S.add(P); }
static D PUD=.004;   // gölməçənin qalınlığı (rəngli variantda artırılır)
inline void puddle(Scene&S,V c,D rx,D rz){ Part P; P.name="puddle"; P.line=.72; P.fn(0,[=](V p){ V q=p-c; D a=atan2(q.z/rz,q.x/rx),r=hypot(q.x/rx,q.z/rz); D rr=1+.09*sin(a*3+.6)+.06*sin(a*5+2)+.03*sin(a*9); return std::max((r-rr)*std::min(rx,rz)*.6,fabs(q.y)-PUD); }); P.bc=c; P.br=std::max(rx,rz)*1.25; S.add(P); }
inline void stool(Scene&S,V c,D w,D h){ Part P; P.name="stool"; Frame f; f.o=c; P.bx(0,f,{0,h-.04,0},{w,.025,w*.8},.02); for(int i=0;i<4;i++){D x=i&1?1:-1,z=i&2?1:-1; P.rc(0,c+V{x*w*.85,h-.05,z*w*.65},c+V{x*w*1.0,.03,z*w*.8},.035,.03);} P.k=.01; S.add(P); }
inline HandPose HP(V f,V p,D curl=12,D mcp=8,D spread=5,D ts=48,D to=25,D tc=14){ HandPose h; h.f=f;h.p=p;for(auto&c:h.curl)c=curl;h.mcp=mcp;h.spread=spread;h.tSpread=ts;h.tOpp=to;h.tCurl=tc;return h; }
inline Arm A(V w,V hint,HandPose h,bool roll=false){ Arm a; a.wrist=w;a.hint=hint;a.h=h;a.rolled=roll;return a; }
// Başın üstündə nöqtəli ox: məshin istiqaməti (qabaqdan arxaya və geri).
inline void headArrow(Scene&S,Boy&B,D a0,D a1,D R=.60){ auto P=[&](D a,D r){D t=a*PI/180;return B.head.at(0,.60+sin(t)*r,cos(t)*r-.02);}; vector<V> v; for(int i=0;i<=12;i++) v.push_back(P(a0+(a1-a0)*i/12,R)); S.strokes.push_back({v,1.0,-1,false,true,.05,false}); D s=a1>a0?1:-1; V tip=P(a1+s*7,R); S.strokes.push_back({{tip,P(a1-s*5,R+.085)},1.0,-1,false,false,.05,false}); S.strokes.push_back({{tip,P(a1-s*5,R-.085)},1.0,-1,false,false,.05,false}); }
