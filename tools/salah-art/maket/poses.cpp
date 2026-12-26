#include "body.h"
#include "trace.h"
#include <map>
#include <cstring>
Scene test_stand(){ Scene S; Boy B; Part&C=clothInit(S,B); Frame hip; hip.o={0,1.45,0}; addTorso(C,B,hip,0); legsStand(S,B,C);
  for(int s=0;s<2;s++){ D x=s?1:-1; Arm A; A.wrist={x*.60,2.15,.30}; A.hint={x*.8,1.2,-.1}; A.h.f={0,1,0}; A.h.p={0,0,1}; A.h.curl[0]=A.h.curl[1]=A.h.curl[2]=A.h.curl[3]=4; A.h.tSpread=30; addArm(S,B,S.parts[B.cloth],s,A);} addHead(S,B,headFrame(B,0),neckOf(B)); S.cam.tgt={0,1.88,0}; S.cam.h=4.1; S.cam.aspect=.6; return S; }
Scene test_kneel(){ Scene S; Boy B; clothInit(S,B); Frame hip; hip.o={0,.44,0}; addTorso(S.parts[B.cloth],B,hip,4); legsKneel(S,B,S.parts[B.cloth]);
  for(int s=0;s<2;s++){ D x=s?1:-1; Arm A; A.wrist={x*.24,.60,.50}; A.hint={x*.9,.7,-.2}; A.h.f={-x*.1,-.15,1}; A.h.p={0,-1,-.15}; addArm(S,B,S.parts[B.cloth],s,A);} addHead(S,B,headFrame(B,14),neckOf(B),1); S.cam.tgt={0,1.25,.25}; S.cam.yaw=55; S.cam.pitch=6; S.cam.h=2.9; S.cam.aspect=.8; return S; }
Scene test_hand(){ Scene S; for(int i=0;i<4;i++){ Part P; P.name="h"; P.k=.045; P.ks={-1,.018,.018,.018,.018,.03}; HandPose h; h.f={0,1,0}; D a=i*70; h.p={sin(a*PI/180),0,cos(a*PI/180)}; if(i==3){for(auto&c:h.curl)c=55;h.mcp=45;h.p={0,0,1};} V w{-.75+i*.5,0,0}; addHand(P,w,h,0); P.rc(0,w-V{0,.4,0},w,.07,.047); S.add(P);} S.cam.tgt={0,.1,0}; S.cam.h=.9; S.cam.aspect=2.4; return S; }
Scene test_foot(){ Scene S; for(int i=0;i<3;i++){ Part P; P.name="f"; P.k=.03; P.ks={-1,.012,.012,.012,.012,.012}; V a{-.55+i*.55,.115,0}; V d=i==0?V{0,0,1}:i==1?V{1,0,.6}:V{-.3,0,-1}; addFoot(P,a,d,{0,1,0},0); P.rc(0,a+V{0,.5,0},a,.085,.06); S.add(P);} S.cam.tgt={0,.2,0}; S.cam.pitch=25; S.cam.h=.9; S.cam.aspect=2; return S; }
#include "scenes.h"
int main(int c,char**v){ std::map<string,Scene(*)()> m{{"t_stand",test_stand},{"t_kneel",test_kneel},{"t_hand",test_hand},{"t_foot",test_foot}}; reg(m);
  if(c<4){ for(auto&k:m) if(k.first[0]!='t'||k.first[1]!='_') puts(k.first.c_str()); return 0; }   // maket <ad> <çıxış.png> <hündürlük> [xəttin eni]
  // maket <ad> <çıxış.png|.svg|.xml> <render hündürlüyü> [xəttin eni]
  auto it=m.find(v[1]); if(it==m.end()){fprintf(stderr,"yoxdur: %s\n",v[1]);return 1;} Scene S=it->second(); int H=atoi(v[3]); D lw=c>4?atof(v[4]):S.lw; vector<float> f; auto o=renderInk(S,H,lw,&f); if(S.mirror) for(int y=0;y<H;y++){ std::reverse(f.begin()+(size_t)y*S.W,f.begin()+(size_t)(y+1)*S.W); std::reverse(o.begin()+(size_t)y*S.W,o.begin()+(size_t)(y+1)*S.W); } string fn=v[2],ext=fn.substr(fn.size()-3);
  if(ext=="png"){ writePNG(v[2],S.W,H,o); return 0; } Vec t=trace(f,S.W,H,lw*H*.5,240); FILE*F=fopen(v[2],"w"); if(!F) return 1;
  if(ext=="svg") fprintf(F,"<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%.2f\" height=\"%.2f\" viewBox=\"0 0 %.2f %.2f\"><path fill=\"#1b1b1f\" fill-rule=\"evenodd\" d=\"%s\"/></svg>\n",t.w,t.h,t.w,t.h,t.d.c_str());
  else fprintf(F,"<!-- tools/salah-art/maket ilə yaradılıb (%s), əl ilə dəyişmə. -->\n<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"\n    android:width=\"%.2fdp\"\n    android:height=\"%.2fdp\"\n    android:viewportWidth=\"%.2f\"\n    android:viewportHeight=\"%.2f\">\n    <path\n        android:fillColor=\"#FF1B1B1F\"\n        android:fillType=\"evenOdd\"\n        android:pathData=\"%s\" />\n</vector>\n",v[1],t.w,t.h,t.w,t.h,t.d.c_str());
  fclose(F); fprintf(stderr,"%s %.0fx%.0f, %d əyri, %zu KB\n",v[1],t.w,t.h,t.n,t.d.size()/1024); return 0; }
