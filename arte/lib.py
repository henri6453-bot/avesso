import json, os, math, random, zlib
import numpy as np
from PIL import Image
OUT='/home/claude/art/pack'; NS='oavesso'
def wj(p,o):
    p=os.path.join(OUT,p); os.makedirs(os.path.dirname(p),exist_ok=True)
    json.dump(o,open(p,'w',encoding='utf-8'),ensure_ascii=False,indent=1)
def wi(p,a):
    p=os.path.join(OUT,p); os.makedirs(os.path.dirname(p),exist_ok=True)
    (a if isinstance(a,Image.Image) else Image.fromarray(a,'RGBA')).save(p)
def rgb(h): return np.array([int(h[i:i+2],16) for i in (0,2,4)],float)
# material: (cor, padrao)
M={}
def mat(n,c,p='cloth',c2=None): M[n]=(c,p,c2)
for n,c,p in [('linen','d8c3a0','cloth'),('skin','e3c7a1','cloth'),('cream','efe3c6','cloth'),('red','a8323a','cloth'),('darkred','6e1f2a','cloth'),
 ('amber','d99a3a','cloth'),('gold','d9b348','metal'),('green','5d7a3f','cloth'),('moss','3f5a33','felt'),('blue','3f5f8f','cloth'),('navy','22305a','cloth'),
 ('lilac','9a86b0','cloth'),('wine','5a1f38','cloth'),('silver','b9c0cc','metal'),('iron','7d8494','metal'),('darkiron','444a58','metal'),
 ('wood','8a5a32','wood'),('darkwood','543620','wood'),('brown','6e4a2c','fur'),('lightbrown','a9794a','fur'),('gray','8d8782','fur'),('darkgray','4a4644','felt'),
 ('black','1c1a20','felt'),('white','f1ece2','felt'),('stuffing','ece7da','fur'),('porcelain','efe9e4','porc'),('pink','c96f86','cloth'),('tulle','e9e2f2','tulle'),
 ('thread','c0303a','metal'),('leather','7a4a28','felt')]: mat(n,c,p)
for n,c in [('glow_amber','ffc65a'),('glow_red','ff5a4a'),('glow_white','f4f0ff'),('glow_green','a8ff9a'),('glow_blue','8ad8ff')]: mat(n,c,'glow')
mat('stripe_red','a8323a','stripes','efe3c6'); mat('stripe_gray','8d8782','stripes','4a4644'); mat('patch','d99a3a','patch')
mat('lace','cfc6b8','lace'); mat('stripe_blue','3f5f8f','stripes','efe3c6')

def paint(name,w,h,seed=0,seam=True,face='north'):
    c,p,c2=M[name]; rng=np.random.default_rng(seed%(2**32)); base=rgb(c)
    a=np.zeros((h,w,3))+base
    yy,xx=np.mgrid[0:h,0:w]
    n=rng.normal(0,1,(h,w))
    if p=='cloth': a+=((xx+yy)%2*7-3)[...,None]+n[...,None]*4
    elif p=='felt': a+=n[...,None]*6
    elif p=='fur': a+=(rng.normal(0,1,(1,w))*9)[...,None]+n[...,None]*7
    elif p=='wood': a+=(rng.normal(0,1,(1,w))*14)[...,None]+n[...,None]*3
    elif p=='metal': a+=(np.linspace(22,-20,h)[:,None]+((xx-yy)%7==0)*24)[...,None]+n[...,None]*3
    elif p=='porc':
        a+=np.linspace(8,-12,h)[:,None,None]+n[...,None]*1.5
    elif p=='glow': a+=n[...,None]*10
    elif p=='stripes': a[(yy//2)%2==1]=rgb(c2); a+=n[...,None]*4
    elif p=='lace': a+=n[...,None]*5; a[((xx%4==1)&(yy%4==1))|((xx%4==3)&(yy%4==3))]-=55
    elif p=='tulle': a+=n[...,None]*4; a[(xx+yy)%3==0]-=22
    elif p=='patch':
        cols=['d99a3a','7a8f3a','a8323a','3f5f8f','efe3c6','9a5a3a']
        k=4
        for j in range(0,h,k):
            for i in range(0,w,k): a[j:j+k,i:i+k]=rgb(cols[rng.integers(len(cols))])
        a[(xx%k==0)|(yy%k==0)]*=0.62; a+=n[...,None]*4
    if p!='glow':
        if face=='up': a*=1.08
        if face=='down': a*=0.78
        if seam and w>=4 and h>=4:
            a[0,:]*=0.82; a[-1,:]*=0.74; a[:,0]*=0.84; a[:,-1]*=0.84
            if w>=6 and h>=6 and p in('cloth','felt','stripes','patch'):
                st=np.clip(base*1.18+10,0,255)
                a[1,2:w-2:3]=st; a[h-2,2:w-2:3]=st
    out=np.zeros((h,w,4),np.uint8); out[...,:3]=np.clip(a,0,255); out[...,3]=255
    return out

# ------------- modelos de entidade (geo) -------------
class Model:
    def __init__(s,name,title): s.name=name; s.title=title; s.bones=[]; s.by={}; s.anims={}; s.group='criaturas'
    def bone(s,n,parent=None,pivot=(0,0,0),rot=None):
        b={'name':n,'pivot':list(pivot),'cubes':[]}
        if parent: b['parent']=parent
        if rot: b['rotation']=list(rot)
        s.bones.append(b); s.by[n]=b; return n
    def cube(s,bone,o,sz,m,rot=None,pivot=None):
        c={'origin':[round(v,2) for v in o],'size':list(sz),'mat':m}
        if rot: c['rotation']=list(rot); c['pivot']=list(pivot) if pivot else [o[i]+sz[i]/2 for i in range(3)]
        s.by[bone]['cubes'].append(c); return c
    def c(s,bone,cx,y,cz,w,h,d,m,**k):  # centrado em x e z
        return s.cube(bone,(cx-w/2,y,cz-d/2),(w,h,d),m,**k)
    def pack(s):
        cubes=[c for b in s.bones for c in b['cubes']]
        def foot(c):
            w,h,d=[max(1,int(math.ceil(v))) for v in c['size']]; return (2*(w+d), d+h)
        order=sorted(cubes,key=lambda c:(-foot(c)[1],-foot(c)[0]))
        for W,H in [(64,64),(128,64),(128,128),(256,128),(256,256),(512,256),(512,512)]:
            x=y=row=0; pos={}; ok=True
            for c in order:
                fw,fh=foot(c)
                if x+fw>W: x=0; y+=row; row=0
                if fw>W or y+fh>H: ok=False; break
                pos[id(c)]=(x,y); x+=fw; row=max(row,fh)
            if ok: s.tw,s.th=W,H; break
        else: raise SystemExit('textura grande demais '+s.name)
        tex=np.zeros((s.th,s.tw,4),np.uint8)
        for i,c in enumerate(cubes):
            u,v=pos[id(c)]; c['uv']=[u,v]
            w,h,d=[max(1,int(math.ceil(q))) for q in c['size']]
            for face,(fx,fy,fw,fh) in faces(u,v,w,h,d).items():
                tex[fy:fy+fh,fx:fx+fw]=paint(c['mat'],fw,fh,zlib.crc32(f'{s.name}{i}{face}'.encode()),face=face)
        s.tex=tex
    def export(s):
        s.pack()
        ys=[c['origin'][1]+c['size'][1] for b in s.bones for c in b['cubes']]
        xs=[abs(c['origin'][0]) for b in s.bones for c in b['cubes']]+[abs(c['origin'][0]+c['size'][0]) for b in s.bones for c in b['cubes']]
        geo={'format_version':'1.12.0','minecraft:geometry':[{'description':{'identifier':'geometry.'+s.name,'texture_width':s.tw,'texture_height':s.th,
             'visible_bounds_width':math.ceil(max(xs)/8)+1,'visible_bounds_height':math.ceil(max(ys)/16)+1,'visible_bounds_offset':[0,math.ceil(max(ys)/32),0]},
             'bones':[{**{k:v for k,v in b.items() if k!='cubes'},**({'cubes':[geocube(c) for c in b['cubes']]} if b['cubes'] else {})} for b in s.bones]}]}
        wj(f'assets/{NS}/geo/entity/{s.name}.geo.json',geo)
        wi(f'assets/{NS}/textures/entity/{s.name}.png',s.tex)
        an={}
        for k,(length,loop,bones) in s.anims.items():
            missing=set(bones)-set(s.by); assert not missing,(s.name,k,missing)
            e={'animation_length':length,'bones':bones}
            if loop: e['loop']=True if loop is True else loop
            an[f'animation.{s.name}.{k}']=e
        wj(f'assets/{NS}/animations/entity/{s.name}.animation.json',{'format_version':'1.8.0','animations':an,'geckolib_format_version':2})
        bbmodel(s)

def faces(u,v,w,h,d):
    return {'up':(u+d,v,w,d),'down':(u+d+w,v,w,d),'east':(u,v+d,d,h),'north':(u+d,v+d,w,h),'west':(u+d+w,v+d,d,h),'south':(u+2*d+w,v+d,w,h)}

# ------------- animacoes -------------
def K(*frames): return {f'{t:.2f}':list(map(float,v)) for t,v in frames}
def R(*f): return {'rotation':K(*f)}
def P(*f): return {'position':K(*f)}
def S(*f): return {'scale':K(*f)}
def merge(*ds):
    o={}
    for d in ds:
        for b,v in d.items(): o.setdefault(b,{}).update(v)
    return o
def swing(bone,axis,amp,T,phase=1,base=0):
    def v(x): r=[0,0,0]; r[axis]=x; return r
    return {bone:R((0,v(base)),(T*.25,v(base+amp*phase)),(T*.5,v(base)),(T*.75,v(base-amp*phase)),(T,v(base)))}
def pose(bone,T,a,peak=.5,kind='rotation',rest=(0,0,0)):
    return {bone:{kind:K((0,rest),(T*peak,a),(T,rest))}}

def std(m,arms=('arm_l','arm_r'),legs=('leg_l','leg_r'),head='head',body='body',wings=(),gait=1.0,fly=False):
    has=lambda b:b in m.by
    idle={body:P((0,(0,0,0)),(1,(0,.5 if not fly else 1.6,0)),(2,(0,0,0)))}
    if has(head): idle[head]=R((0,(0,0,0)),(1,(2,3,0)),(2,(0,0,0)))
    for i,a in enumerate(arms):
        if has(a): idle.update(swing(a,2,3,2,(-1)**i))
    walk={}
    for i,a in enumerate(arms):
        if has(a): walk.update(swing(a,0,28,gait,-(-1)**i))
    for i,l in enumerate(legs):
        if has(l): walk.update(swing(l,0,32,gait,(-1)**i))
    walk[body]=P((0,(0,0,0)),(gait*.25,(0,.8,0)),(gait*.5,(0,0,0)),(gait*.75,(0,.8,0)),(gait,(0,0,0)))
    for i,w in enumerate(wings):
        s=(-1)**i; idle.update(swing(w,2,30,2,s)); idle[w]=R(*[(t*.25,(0,0,s*(30 if t%2 else -20))) for t in range(9)])
        walk[w]=R((0,(0,0,-25*s)),(gait*.25,(0,0,40*s)),(gait*.5,(0,0,-25*s)),(gait*.75,(0,0,40*s)),(gait,(0,0,-25*s)))
    atk={}
    if arms and has(arms[-1]): atk.update(pose(arms[-1],.6,(-100,0,0),.45))
    atk.update(pose(body,.6,(12,0,0),.55))
    hurt=merge(pose(body,.4,(-14,0,0),.3),pose(head,.4,(-18,8,0),.3) if has(head) else {})
    death={'root':{'rotation':K((0,(0,0,0)),(.5,(0,0,25)),(1.2,(0,0,90))),'position':K((0,(0,0,0)),(1.2,(0,3,0)))}}
    m.anims.update(idle=(2,True,idle),walk=(gait,True,walk),attack=(.6,False,atk),hurt=(.4,False,hurt),death=(1.2,'hold_on_last_frame',death))

# ------------- renderizador (conferencia) -------------
def rmat(r):
    rx,ry,rz=[math.radians(a) for a in r]
    X=np.array([[1,0,0],[0,math.cos(rx),-math.sin(rx)],[0,math.sin(rx),math.cos(rx)]])
    Y=np.array([[math.cos(ry),0,math.sin(ry)],[0,1,0],[-math.sin(ry),0,math.cos(ry)]])
    Z=np.array([[math.cos(rz),-math.sin(rz),0],[math.sin(rz),math.cos(rz),0],[0,0,1]])
    return Z@Y@X
def raster(quads,size=260,yaw=32,pitch=-20,bg=(38,30,40)):
    V=rmat((pitch,0,0))@rmat((0,yaw,0))
    pts=[( (V@np.array(q[0]).T).T, q[1], q[2], q[3]) for q in quads]
    allp=np.concatenate([p[0] for p in pts]); lo=allp.min(0); hi=allp.max(0)
    sc=(size-16)/max(hi[0]-lo[0],hi[1]-lo[1],1e-3); mid=(lo+hi)/2
    img=np.zeros((size,size,3),np.uint8)+np.array(bg,np.uint8); zb=np.full((size,size),1e18)
    for P3,uv,tex,shade in pts:
        xy=np.stack([(P3[:,0]-mid[0])*sc+size/2, size/2-(P3[:,1]-mid[1])*sc],1)
        for tri in ((0,1,2),(0,2,3)):
            p=xy[list(tri)]; z=P3[list(tri),2]; t=np.array(uv,float)[list(tri)]
            x0,y0=np.floor(p.min(0)).astype(int); x1,y1=np.ceil(p.max(0)).astype(int)
            x0,y0=max(x0,0),max(y0,0); x1,y1=min(x1,size-1),min(y1,size-1)
            if x1<x0 or y1<y0: continue
            gx,gy=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5)
            den=(p[1,1]-p[2,1])*(p[0,0]-p[2,0])+(p[2,0]-p[1,0])*(p[0,1]-p[2,1])
            if abs(den)<1e-9: continue
            a=((p[1,1]-p[2,1])*(gx-p[2,0])+(p[2,0]-p[1,0])*(gy-p[2,1]))/den
            b=((p[2,1]-p[0,1])*(gx-p[2,0])+(p[0,0]-p[2,0])*(gy-p[2,1]))/den
            c=1-a-b; inside=(a>=-1e-6)&(b>=-1e-6)&(c>=-1e-6)
            if not inside.any(): continue
            depth=a*z[0]+b*z[1]+c*z[2]   # menor z = mais perto (frente e -z)
            tu=a*t[0,0]+b*t[1,0]+c*t[2,0]; tv=a*t[0,1]+b*t[1,1]+c*t[2,1]
            tx=np.clip(tu.astype(int),0,tex.shape[1]-1); ty=np.clip(tv.astype(int),0,tex.shape[0]-1)
            col=tex[ty,tx]; reg=zb[y0:y1+1,x0:x1+1]
            m=inside&(depth<reg)&(col[...,3]>10)
            reg[m]=depth[m]; img[y0:y1+1,x0:x1+1][m]=np.clip(col[...,:3][m]*shade,0,255)
    return Image.fromarray(img)
# cantos: cada face na ordem sup-esq, sup-dir, inf-dir, inf-esq vista de fora
def boxfaces(o,e):
    x0,y0,z0=o; x1,y1,z1=e
    return {'north':[(x1,y1,z0),(x0,y1,z0),(x0,y0,z0),(x1,y0,z0)],'south':[(x0,y1,z1),(x1,y1,z1),(x1,y0,z1),(x0,y0,z1)],
     'east':[(x1,y1,z1),(x1,y1,z0),(x1,y0,z0),(x1,y0,z1)],'west':[(x0,y1,z0),(x0,y1,z1),(x0,y0,z1),(x0,y0,z0)],
     'up':[(x1,y1,z1),(x0,y1,z1),(x0,y1,z0),(x1,y1,z0)],'down':[(x1,y0,z0),(x0,y0,z0),(x0,y0,z1),(x1,y0,z1)]}
SH={'north':.95,'south':.8,'east':.75,'west':.82,'up':1.08,'down':.6}
def render_entity(m,**kw):
    mx=lambda p: np.array([-p[0],p[1],p[2]],float)
    quads=[]
    for b in m.bones:
        chain=[]; x=b
        while x:
            chain.append(x); x=m.by.get(x.get('parent'))
        for c in b['cubes']:
            o=np.array(c['origin'],float); sz=np.array(c['size'],float)
            O=np.array([-(o[0]+sz[0]),o[1],o[2]]); E=O+sz
            w,h,d=[max(1,int(math.ceil(v))) for v in c['size']]
            fr=faces(c['uv'][0],c['uv'][1],w,h,d)
            for f,corn in boxfaces(O,E).items():
                P3=np.array(corn,float)
                for node in ([c] if 'rotation' in c else [])+chain:
                    if 'rotation' in node:
                        r=node['rotation']; Mr=rmat((-r[0],-r[1],r[2])); pv=mx(node['pivot'])
                        P3=(Mr@(P3-pv).T).T+pv
                fx,fy,fw,fh=fr[f]
                quads.append((P3,[(fx,fy),(fx+fw-.01,fy),(fx+fw-.01,fy+fh-.01),(fx,fy+fh-.01)],m.tex,SH[f]))
    return raster(quads,**kw)
def sheet(items,path,cols=5,cell=260):
    from PIL import ImageDraw
    rows=math.ceil(len(items)/cols); s=Image.new('RGB',(cols*cell,rows*(cell+18)),(24,20,28)); d=ImageDraw.Draw(s)
    for i,(label,img) in enumerate(items):
        x,y=i%cols*cell,i//cols*(cell+18); s.paste(img.resize((cell,cell),Image.NEAREST),(x,y)); d.text((x+6,y+cell+3),label,fill=(235,220,190))
    os.makedirs(os.path.dirname(path),exist_ok=True); s.save(path)

def facerects(c):
    w,h,d=[max(1,int(math.ceil(v))) for v in c['size']]
    return faces(c['uv'][0],c['uv'][1],w,h,d)
def geocube(c):
    o={k:v for k,v in c.items() if k not in('mat','uv')}
    o['uv']={f:{'uv':[x,y],'uv_size':[w,h]} for f,(x,y,w,h) in facerects(c).items()}
    return o
import uuid, base64, io
def bbmodel(m):
    U=lambda *a:str(uuid.uuid5(uuid.NAMESPACE_URL,'/'.join(map(str,(m.name,)+a))))
    els=[]; groups={}
    for b in m.bones:
        px,py,pz=b['pivot']; r=b.get('rotation',[0,0,0])
        groups[b['name']]={'name':b['name'],'uuid':U('g',b['name']),'origin':[-px,py,pz],'rotation':[-r[0],-r[1],r[2]],'export':True,'isOpen':False,'visibility':True,'autouv':0,'children':[]}
        for i,c in enumerate(b['cubes']):
            o=c['origin']; sz=c['size']; fr=[round(-(o[0]+sz[0]),3),o[1],o[2]]; to=[round(fr[k]+sz[k],3) for k in range(3)]
            e={'name':f"{b['name']}_{i}",'type':'cube','uuid':U('c',b['name'],i),'box_uv':False,'from':fr,'to':to,'autouv':0,'color':0,
               'origin':[-c['pivot'][0],c['pivot'][1],c['pivot'][2]] if 'pivot' in c else [-px,py,pz],
               'faces':{f:{'uv':[x,y,x+w,y+h],'texture':0} for f,(x,y,w,h) in facerects(c).items()}}
            if 'rotation' in c: e['rotation']=[-c['rotation'][0],-c['rotation'][1],c['rotation'][2]]
            els.append(e); groups[b['name']]['children'].append(e['uuid'])
    top=[]
    for b in m.bones:
        (groups[b['parent']]['children'] if b.get('parent') else top).append(groups[b['name']])
    buf=io.BytesIO(); Image.fromarray(m.tex,'RGBA').save(buf,'PNG')
    anims=[]
    for k,(length,loop,bones) in m.anims.items():
        an={}
        for bn,ch in bones.items():
            kfs=[]
            for cname,frames in ch.items():
                for j,(t,v) in enumerate(frames.items()):
                    kfs.append({'channel':cname,'time':float(t),'uuid':U('k',k,bn,cname,j),'interpolation':'linear','data_points':[{'x':v[0],'y':v[1],'z':v[2]}]})
            an[groups[bn]['uuid']]={'name':bn,'type':'bone','keyframes':kfs}
        anims.append({'uuid':U('a',k),'name':f'animation.{m.name}.{k}','loop':'loop' if loop is True else ('hold' if loop else 'once'),'length':length,'override':False,'snapping':20,'animators':an})
    wj(f'blockbench/{m.name}.bbmodel',{'meta':{'format_version':'4.10','model_format':'geckolib_model','box_uv':False},'name':m.name,'model_identifier':m.name,
       'visible_box':[4,4,1],'resolution':{'width':m.tw,'height':m.th},'elements':els,'outliner':top,
       'textures':[{'name':m.name+'.png','id':'0','uuid':U('t'),'uv_width':m.tw,'uv_height':m.th,'width':m.tw,'height':m.th,'mode':'bitmap','render_mode':'default','saved':False,
                    'source':'data:image/png;base64,'+base64.b64encode(buf.getvalue()).decode()}],'animations':anims})
