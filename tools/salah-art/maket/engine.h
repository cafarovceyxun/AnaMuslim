// Maket mühərriki: SDF (məsafə sahəsi) ilə qurulan 3D fiqur → xətti çəkiliş.
// Xətlər yalnız həqiqi sərhədlərdən çıxır: siluet, dərinlik fərqi, hissələrin görüşdüyü qırış, saç xətti.
#pragma once
#include <cmath>
#include <vector>
#include <string>
#include <functional>
#include <thread>
#include <atomic>
#include <algorithm>
#include <cstdio>
#include <cstdlib>
#include <cstdint>
#include <zlib.h>
using std::vector; using std::function; using std::string;
typedef double D;
const D PI = M_PI;
struct V { D x=0,y=0,z=0; };
inline V operator+(V a,V b){return{a.x+b.x,a.y+b.y,a.z+b.z};}
inline V operator-(V a,V b){return{a.x-b.x,a.y-b.y,a.z-b.z};}
inline V operator*(V a,D s){return{a.x*s,a.y*s,a.z*s};}
inline V operator-(V a){return{-a.x,-a.y,-a.z};}
inline D dot(V a,V b){return a.x*b.x+a.y*b.y+a.z*b.z;}
inline V cross(V a,V b){return{a.y*b.z-a.z*b.y,a.z*b.x-a.x*b.z,a.x*b.y-a.y*b.x};}
inline D len(V a){return sqrt(dot(a,a));}
inline V norm(V a){D l=len(a);return l>1e-12?a*(1/l):V{0,1,0};}
inline V mix(V a,V b,D t){return a+(b-a)*t;}
inline D clamp(D x,D a,D b){return x<a?a:x>b?b:x;}
inline D smooth(D a,D b,D x){D t=clamp((x-a)/(b-a),0,1);return t*t*(3-2*t);}
struct M { V x{1,0,0},y{0,1,0},z{0,0,1}; };               // sütunlar = lokal oxlar
inline V mul(const M&m,V v){return m.x*v.x+m.y*v.y+m.z*v.z;}
inline V tmul(const M&m,V v){return{dot(m.x,v),dot(m.y,v),dot(m.z,v)};}
inline M mul(const M&a,const M&b){return{mul(a,b.x),mul(a,b.y),mul(a,b.z)};}
inline M rotX(D d){D a=d*PI/180,c=cos(a),s=sin(a);return{{1,0,0},{0,c,s},{0,-s,c}};}
inline M rotY(D d){D a=d*PI/180,c=cos(a),s=sin(a);return{{c,0,-s},{0,1,0},{s,0,c}};}
inline M rotZ(D d){D a=d*PI/180,c=cos(a),s=sin(a);return{{c,s,0},{-s,c,0},{0,0,1}};}
inline V rotAx(V v,V k,D deg){D a=deg*PI/180;return v*cos(a)+cross(k,v)*sin(a)+k*(dot(k,v)*(1-cos(a)));}
struct Frame { M R; V o; V at(D x,D y,D z)const{return o+mul(R,V{x,y,z});} V dir(D x,D y,D z)const{return mul(R,V{x,y,z});} V loc(V p)const{return tmul(R,p-o);} };

inline D smin(D a,D b,D k){ if(k<=0) return std::min(a,b); D h=std::max(k-fabs(a-b),0.0)/k; return std::min(a,b)-h*h*k*0.25; }
inline D sdRoundCone(V p,V a,V b,D r1,D r2){
  V ba=b-a; D l2=dot(ba,ba); if(l2<1e-10) return len(p-a)-std::max(r1,r2);
  D rr=r1-r2,a2=l2-rr*rr; if(a2<=0) return r1>r2?len(p-a)-r1:len(p-b)-r2; D il2=1/l2;
  V pa=p-a; D y=dot(pa,ba),z=y-l2; V q=pa*l2-ba*y; D x2=dot(q,q),y2=y*y*l2,z2=z*z*l2;
  D k=(rr>0?1:rr<0?-1:0)*rr*rr*x2; auto sg=[](D v){return v>0?1.0:v<0?-1.0:0.0;};
  if(sg(z)*a2*z2>k) return sqrt(x2+z2)*il2-r2; if(sg(y)*a2*y2<k) return sqrt(x2+y2)*il2-r1;
  return (sqrt(x2*a2*il2)+y*rr)*il2-r1;
}
inline D sdCappedCone(V p,V a,V b,D ra,D rb){
  D rba=rb-ra,baba=dot(b-a,b-a),papa=dot(p-a,p-a),paba=dot(p-a,b-a)/baba;
  D x=sqrt(std::max(0.0,papa-paba*paba*baba)); D cax=std::max(0.0,x-(paba<0.5?ra:rb)),cay=fabs(paba-0.5)-0.5;
  D k=rba*rba+baba,f=clamp((rba*(x-ra)+paba*baba)/k,0,1),cbx=x-ra-f*rba,cby=paba-f; D s=(cbx<0&&cay<0)?-1:1;
  return s*sqrt(std::min(cax*cax+cay*cay*baba,cbx*cbx+cby*cby*baba));
}
inline D sdEll(V p,V r){ D k0=len({p.x/r.x,p.y/r.y,p.z/r.z}),k1=len({p.x/(r.x*r.x),p.y/(r.y*r.y),p.z/(r.z*r.z)}); return k1<1e-9?-std::min(r.x,std::min(r.y,r.z)):k0*(k0-1)/k1; }
inline D sdBox(V p,V h,D r){ V q{fabs(p.x)-h.x,fabs(p.y)-h.y,fabs(p.z)-h.z}; V m{std::max(q.x,0.0),std::max(q.y,0.0),std::max(q.z,0.0)}; return len(m)+std::min(std::max(q.x,std::max(q.y,q.z)),0.0)-r; }

enum Kind{RC,CC,EL,BX,FN};
struct Prim { Kind k; int sub; V a,b; D r1=0,r2=0; Frame f; V s{1,1,1}; D rnd=0; function<D(V)> fn;
  D d(V p)const{
    switch(k){
      case RC: return sdRoundCone(p,a,b,r1,r2);
      case CC: { if(s.x==1&&s.y==1&&s.z==1) return sdCappedCone(p,a,b,r1,r2)-rnd; V q=f.loc(p); q={q.x/s.x,q.y/s.y,q.z/s.z}; return (sdCappedCone(q,a,b,r1,r2)-rnd)*std::min(s.x,std::min(s.y,s.z)); }
      case EL: return sdEll(f.loc(p),s);
      case BX: return sdBox(f.loc(p),s,rnd);
      default: return fn(p);
    } } };
struct Part { string name; vector<function<int(V,D&)>> creases; /* qırış sahələri: nömrə dəyişən yerdə xətt, D& — çəkisi (0..1) */ D k=0.03; D k0=-1; /* əsas alt hissənin öz yumşaltması */ bool hole=false; V ha,hb; D hr=0; /* yaxalıq oyuğu */ D line=1; bool crease=true; D fine=0; /* barmaq arası xəttin əlavə çəkisi */ vector<Prim> p; function<int(V)> paint; V bc; D br=1e9; int nsub=1; vector<D> ks; V cutN; D cutD=0; bool cut=false; int soft=-1; /* bu alt hissə ilə sərhəddə qırış çəkilmir */
  void rc(int s,V a,V b,D r1,D r2){Prim q;q.k=RC;q.sub=s;q.a=a;q.b=b;q.r1=r1;q.r2=r2;p.push_back(q);}
  void cc(int s,V a,V b,D r1,D r2,D rnd=0){Prim q;q.k=CC;q.sub=s;q.a=a;q.b=b;q.r1=r1-rnd;q.r2=r2-rnd;q.rnd=rnd;V u=norm(b-a);q.a=a+u*rnd;q.b=b-u*rnd;p.push_back(q);}
  void ccs(int s,Frame f,V sc,V a,V b,D r1,D r2,D rnd=0){cc(s,a,b,r1,r2,rnd);p.back().f=f;p.back().s=sc;}
  void el(int s,Frame f,V c,V r){Prim q;q.k=EL;q.sub=s;q.f=f;q.f.o=f.at(c.x,c.y,c.z);q.s=r;p.push_back(q);}
  void bx(int s,Frame f,V c,V h,D r){Prim q;q.k=BX;q.sub=s;q.f=f;q.f.o=f.at(c.x,c.y,c.z);q.s=h;q.rnd=r;p.push_back(q);}
  void fn(int s,function<D(V)> g){Prim q;q.k=FN;q.sub=s;q.fn=g;p.push_back(q);}
  D eval(V q,int&sub)const{
    D ds[24]; for(int i=0;i<nsub;i++) ds[i]=1e9;
    for(auto&r:p){ D d=r.d(q); ds[r.sub]=ds[r.sub]>1e8?d:smin(ds[r.sub],d,r.sub==0&&k0>=0?k0:k); }
    D best=ds[0]; sub=0; D raw=ds[0];
    for(int i=1;i<nsub;i++){ if(ds[i]>1e8)continue; D kk=i<(int)ks.size()&&ks[i]>=0?ks[i]:k; best=std::min(best,smin(ds[i],ds[0],kk)); if(ds[i]<raw){raw=ds[i];sub=i;} }
    if(hole) best=std::max(best,-sdRoundCone(q,ha,hb,hr,hr));
    if(cut) best=std::max(best,dot(q,cutN)-cutD);
    return best; }
};
struct Stroke { vector<V> pts; D w=1; int mask=-1; bool screen=false; bool dash=false; D tol=0.05; bool taper=true; };
struct Glyph { V at; string s; D size; };
struct Cam { V tgt{0,1.8,0}; D yaw=0,pitch=0,dist=14; D h=4; D aspect=1; };   // h — kadrın hündürlüyü (vahid)

struct Scene {
  vector<Part> parts; vector<Stroke> strokes; Cam cam; D lw=.0098; D partW=.86; D ink=0; /* >0 → kölgə tərəfdə xətt qalınlaşır */ bool mirror=false; vector<function<void(Scene&)>> late; /* kamera bilinəndən sonra çəkilənlər */
  int add(Part p){ parts.push_back(p); return (int)parts.size()-1; }
  void finish(){ for(auto&P:parts){ P.nsub=1; for(auto&q:P.p) P.nsub=std::max(P.nsub,q.sub+1);
      V lo{1e9,1e9,1e9},hi{-1e9,-1e9,-1e9}; bool inf=false;
      auto g=[&](V c,D r){lo={std::min(lo.x,c.x-r),std::min(lo.y,c.y-r),std::min(lo.z,c.z-r)};hi={std::max(hi.x,c.x+r),std::max(hi.y,c.y+r),std::max(hi.z,c.z+r)};};
      for(auto&q:P.p){ if(q.k==RC){g(q.a,q.r1);g(q.b,q.r2);} else if(q.k==CC){ D ms=std::max(q.s.x,std::max(q.s.y,q.s.z)); bool id=q.s.x==1&&q.s.y==1&&q.s.z==1; if(id){g(q.a,q.r1+q.rnd);g(q.b,q.r2+q.rnd);} else {g(q.f.at(q.a.x*q.s.x,q.a.y*q.s.y,q.a.z*q.s.z),(q.r1+q.rnd)*ms);g(q.f.at(q.b.x*q.s.x,q.b.y*q.s.y,q.b.z*q.s.z),(q.r2+q.rnd)*ms);} } else if(q.k==FN) inf=true; else g(q.f.o,len(q.s)+q.rnd); }
      if(!inf){P.bc=(lo+hi)*0.5;P.br=len(hi-lo)*0.5+P.k;} } }
  D map(V p,int&part,int&sub)const{ D m=1e9; part=-1; sub=0;
    for(int i=0;i<(int)parts.size();i++){ auto&P=parts[i]; if(P.br<1e8){ D b=len(p-P.bc)-P.br; if(b>m) continue; if(b>0.4){ if(b<m){m=b;part=i;} continue; } } int s; D d=P.eval(p,s); if(d<m){m=d;part=i;sub=s;} }
    return m; }
  // kamera
  V ro,fw,rt,up; D scale; int W,H;
  void setup(int h){ H=h; W=(int)lround(h*cam.aspect); D a=cam.yaw*PI/180,e=cam.pitch*PI/180; V d{sin(a)*cos(e),sin(e),cos(a)*cos(e)}; ro=cam.tgt+d*cam.dist; fw=-d; rt=norm(cross(fw,{0,1,0})); up=cross(rt,fw); scale=cam.h/H/cam.dist; }
  V ray(D px,D py)const{ return norm(fw+rt*((px-W*0.5)*scale)+up*((H*0.5-py)*scale)); }
  V proj(V p)const{ V q=p-ro; D z=dot(q,fw); return {W*0.5+dot(q,rt)/z/scale,H*0.5-dot(q,up)/z/scale,len(q)}; }
};
struct Hit { float t=1e9f; int16_t part=-1; int16_t sub=0; int16_t paint=0; float nx=0,ny=0,nz=0; };

inline void parallel(int n,function<void(int)> f){ std::atomic<int> c{0}; vector<std::thread> th; int k=std::max(1u,std::thread::hardware_concurrency()); for(int i=0;i<k;i++) th.emplace_back([&]{ int j; while((j=c++)<n) f(j); }); for(auto&t:th) t.join(); }

inline void writePNG(const char*fn,int W,int H,const vector<uint8_t>&g){ vector<uint8_t> raw; raw.reserve((size_t)(W+1)*H); for(int y=0;y<H;y++){raw.push_back(0);raw.insert(raw.end(),g.begin()+(size_t)y*W,g.begin()+(size_t)(y+1)*W);} uLongf n=compressBound(raw.size()); vector<uint8_t> z(n); compress2(z.data(),&n,raw.data(),raw.size(),6); FILE*f=fopen(fn,"wb"); const uint8_t sig[8]={137,80,78,71,13,10,26,10}; fwrite(sig,1,8,f);
  auto be=[](uint8_t*b,uint32_t v){b[0]=v>>24;b[1]=v>>16;b[2]=v>>8;b[3]=v;}; auto chunk=[&](const char*t,const uint8_t*d,uint32_t l){uint8_t b[4];be(b,l);fwrite(b,1,4,f);uint32_t c=crc32(0,(const Bytef*)t,4);if(l)c=crc32(c,d,l);fwrite(t,1,4,f);if(l)fwrite(d,1,l,f);be(b,c);fwrite(b,1,4,f);};
  uint8_t h[13];be(h,W);be(h+4,H);h[8]=8;h[9]=0;h[10]=h[11]=h[12]=0;chunk("IHDR",h,13);chunk("IDAT",z.data(),(uint32_t)n);chunk("IEND",nullptr,0);fclose(f);}

inline vector<V> spline(const vector<V>&p,int n=24){ if(p.size()<3) {vector<V> o; for(int i=0;i<=n;i++)o.push_back(mix(p[0],p.back(),(D)i/n)); return o;} vector<V> o; int m=p.size(); for(int i=0;i+1<m;i++){V a=p[std::max(0,i-1)],b=p[i],c=p[i+1],d=p[std::min(m-1,i+2)];for(int j=0;j<n;j++){D t=(D)j/n,t2=t*t,t3=t2*t;o.push_back((b*2+(c-a)*t+(a*2-b*5+c*4-d)*t2+(b*3-a-c*3+d)*t3)*0.5);}} o.push_back(p.back()); return o; }

// Kadr → mürəkkəb maskası (0 = xətt, 255 = boş). lineW — siluet xəttinin eni, kadr hündürlüyünün payı.
inline vector<uint8_t> renderInk(Scene&S,int H,D lineW,vector<float>*field=nullptr){
  S.finish(); S.setup(H); for(auto&f:S.late) f(S); int W=S.W; vector<Hit> G((size_t)W*H);
  parallel(H,[&](int y){ for(int x=0;x<W;x++){ V d=S.ray(x+0.5,y+0.5); D t=S.cam.dist-6; if(t<0.1)t=0.1; Hit h; int part=-1,sub=0;
      for(int i=0;i<260;i++){ V p=S.ro+d*t; D m=S.map(p,part,sub); if(m<0.0006){ h.t=t; h.part=part; 
            // vahid hissənin normalı
            auto&P=S.parts[part]; int s2; D e=0.0012; auto ev=[&](V q){int s;return P.eval(q,s);}; P.eval(p,s2); h.sub=s2;
            V n=norm(V{ev({p.x+e,p.y,p.z})-ev({p.x-e,p.y,p.z}),ev({p.x,p.y+e,p.z})-ev({p.x,p.y-e,p.z}),ev({p.x,p.y,p.z+e})-ev({p.x,p.y,p.z-e})});
            h.nx=n.x;h.ny=n.y;h.nz=n.z; h.paint=P.paint?P.paint(p):0; break; } t+=m*0.8; if(t>S.cam.dist+8) break; }
      G[(size_t)y*W+x]=h; } });
  auto at=[&](int x,int y)->Hit&{x=clamp(x,0,W-1);y=clamp(y,0,H-1);return G[(size_t)y*W+x];};
  auto pos=[&](int x,int y,const Hit&h){return S.ro+S.ray(x+0.5,y+0.5)*h.t;};
  D R=lineW*H*0.5; vector<float> rad((size_t)W*H,0.f); D unit=S.cam.h/H; int off=std::max(2,(int)lround(R*0.9)); D T=0.018*std::min(1.0,S.cam.h/2.2);
  parallel(H,[&](int y){ for(int x=0;x<W;x++){ const Hit&a=G[(size_t)y*W+x]; D r=0;
      for(int k=0;k<2;k++){ int x2=x+(k==0),y2=y+(k==1); if(x2>=W||y2>=H)continue; const Hit&b=at(x2,y2); if(a.part<0&&b.part<0)continue; D ls=1; if(a.part>=0)ls=S.parts[a.part].line; if(b.part>=0)ls=a.part>=0?std::min(ls,S.parts[b.part].line):S.parts[b.part].line;
        if(a.part<0||b.part<0){r=std::max(r,1.0*ls);continue;}
        if(a.part!=b.part){r=std::max(r,S.partW*ls);continue;}
        if(a.paint!=b.paint){ V vd=S.ray(x+.5,y+.5); if(fabs(dot(vd,V{a.nx,a.ny,a.nz}))<.36) continue; r=std::max(r,0.74*ls);continue;}
        V pa=pos(x,y,a),pb=pos(x2,y2,b),na{a.nx,a.ny,a.nz},nb{b.nx,b.ny,b.nz};
        D gap=std::min(fabs(dot(na,pb-pa)),fabs(dot(nb,pb-pa))); D far=len(pb-pa); if(far<unit*6) gap=0;
        if(gap>T){ r=std::max(r,ls*(0.30+0.52*smooth(T,T*4,gap))); continue; }
        if(!S.parts[a.part].creases.empty()){ D wm=0; for(auto&f:S.parts[a.part].creases){ D w1=0,w2=0; int i1=f(pa,w1),i2=f(pb,w2); if(i1!=i2) wm=std::max(wm,std::min(w1,w2)); } if(wm>.12) r=std::max(r,ls*(.16+.46*wm)); }
        if(a.sub!=b.sub&&S.parts[a.part].crease&&a.sub!=S.parts[a.part].soft&&b.sub!=S.parts[a.part].soft){ int dx=(k==0)*off,dy=(k==1)*off; const Hit&c=at(x-dx,y-dy),&e=at(x2+dx,y2+dy); if(c.part==a.part&&e.part==a.part){ V nc{c.nx,c.ny,c.nz},ne{e.nx,e.ny,e.nz}; D ca=dot(nc,ne); V pc=pos(x-dx,y-dy,c),pe=pos(x2+dx,y2+dy,e); if(dot(ne-nc,pe-pc)<0){ D ang=acos(clamp(ca,-1,1))*180/PI; D q=S.parts[a.part].fine; if(ang>38-q*50) r=std::max(r,ls*(0.22+q+(q>0?0.24:0.55)*smooth(38-q*50,95,ang))); } } }
      }
      if(r>0&&S.ink>0){ const Hit*q=&a; if(a.part<0||(x+1<W&&at(x+1,y).part>=0&&at(x+1,y).t<q->t-.01))q=&at(x+1,y); if(q->part<0||(y+1<H&&at(x,y+1).part>=0&&at(x,y+1).t<q->t-.01))q=&at(x,y+1); if(q->part>=0){ V n{q->nx,q->ny,q->nz}; r*=1+S.ink*(.55*dot(n,S.rt)-.83*dot(n,S.up)); } }
      rad[(size_t)y*W+x]=r*R; } });
  // qırıqları at: qısa komponentlər
  { vector<int> lab((size_t)W*H,0); int L=0; vector<int> st; for(int i=0;i<W*H;i++) if(rad[i]>0&&!lab[i]){ L++; vector<int> c; st={i}; lab[i]=L; while(!st.empty()){int j=st.back();st.pop_back();c.push_back(j);int cx=j%W,cy=j/W;for(int dy=-2;dy<=2;dy++)for(int dx=-2;dx<=2;dx++){int nx=cx+dx,ny=cy+dy;if(nx<0||ny<0||nx>=W||ny>=H)continue;int q=ny*W+nx;if(rad[q]>0&&!lab[q]){lab[q]=L;st.push_back(q);}}} if((int)c.size()<R*7) for(int j:c) rad[j]=0; } }
  vector<float> F((size_t)W*H,-9.f);
  auto stamp=[&](D cx,D cy,D r){ int m=(int)ceil(r)+2; for(int y=std::max(0,(int)cy-m);y<=std::min(H-1,(int)cy+m);y++)for(int x=std::max(0,(int)cx-m);x<=std::min(W-1,(int)cx+m);x++){ float v=(float)(r-hypot(x-cx,y-cy)); float&f=F[(size_t)y*W+x]; if(v>f)f=v; } };
  // radiusları xətt boyu yumşalt (pillələr itsin)
  { vector<float> r2=rad; int m=std::max(1,(int)(R*0.8)); parallel(H,[&](int y){for(int x=0;x<W;x++) if(rad[(size_t)y*W+x]>0){D s=0;int n=0;for(int dy=-m;dy<=m;dy++)for(int dx=-m;dx<=m;dx++){int nx=x+dx,ny=y+dy;if(nx<0||ny<0||nx>=W||ny>=H)continue;float v=rad[(size_t)ny*W+nx];if(v>0){s+=v;n++;}} r2[(size_t)y*W+x]=(float)(s/n);}}); rad=r2; }
  for(int y=0;y<H;y++)for(int x=0;x<W;x++){float r=rad[(size_t)y*W+x];if(r>0)stamp(x+0.5,y+0.5,r);}
  // əl ilə verilən cizgilər: qırış, qulaq içi, nöqtəli ox
  for(auto&s:S.strokes){ vector<V> q; if(s.screen) for(auto p:s.pts) q.push_back({p.x*H+W*0.5,p.y*H,0}); else for(auto p:s.pts) q.push_back(S.proj(p)); auto c=spline(q,60); D L=0; vector<D> cum{0}; for(size_t i=1;i<c.size();i++){L+=hypot(c[i].x-c[i-1].x,c[i].y-c[i-1].y);cum.push_back(L);} 
    for(size_t i=0;i+1<c.size();i++){ int n=std::max(1,(int)ceil(hypot(c[i+1].x-c[i].x,c[i+1].y-c[i].y))); for(int j=0;j<n;j++){ V p=mix(c[i],c[i+1],(D)j/n); D u=(cum[i]+(cum[i+1]-cum[i])*j/n)/L; int px=(int)p.x,py=(int)p.y; if(px<0||py<0||px>=W||py>=H)continue; auto&h=G[(size_t)py*W+px]; if(!s.screen&&h.t<p.z-s.tol)continue; if(s.mask>=0&&h.part!=s.mask)continue; if(s.dash){D l=u*L/(R*2);if(fmod(l,4.6)>2.5)continue;} D w=s.w*(s.taper?0.28+0.72*pow(sin(PI*clamp(u,0,1)),0.7):1); stamp(p.x,p.y,R*w); } } }
  // hamarlama + hədd
  vector<float> A((size_t)W*H),B((size_t)W*H); D sg=std::max(0.7,R*0.42); int m=(int)ceil(sg*2.6); vector<D> kr; D ks=0; for(int i=-m;i<=m;i++){D v=exp(-i*i/(2*sg*sg));kr.push_back(v);ks+=v;}
  for(size_t i=0;i<F.size();i++)A[i]=(float)clamp(F[i]+0.5,0,1);
  parallel(H,[&](int y){for(int x=0;x<W;x++){D s=0;for(int i=-m;i<=m;i++)s+=kr[i+m]*A[(size_t)y*W+(int)clamp(x+i,0,W-1)];B[(size_t)y*W+x]=(float)(s/ks);}});
  parallel(H,[&](int y){for(int x=0;x<W;x++){D s=0;for(int i=-m;i<=m;i++)s+=kr[i+m]*B[(size_t)(int)clamp(y+i,0,H-1)*W+x];A[(size_t)y*W+x]=(float)(s/ks);}});
  vector<uint8_t> o((size_t)W*H); for(size_t i=0;i<o.size();i++) o[i]=(uint8_t)lround(255*(1-clamp((A[i]-0.42)*6+0.5,0,1)));
  if(field)*field=A; return o;
}
