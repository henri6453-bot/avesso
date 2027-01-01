from lib import *
mat('moth','8d8782','moth'); mat('mothqueen','cfc6b8','moth')
import lib
_p=lib.paint
def paint2(name,w,h,seed=0,seam=True,face='north'):
    c,p,_=M[name]
    if p!='moth': return _p(name,w,h,seed,seam,face)
    M['_m']=(c,'fur',None); a=_p('_m',w,h,seed,seam,face); rng=np.random.default_rng(seed%2**32)
    if w>6 and h>6:
        yy,xx=np.mgrid[0:h,0:w]
        for i in range(1,w,3): a[(xx==i)&(yy%2==0),:3]=(a[(xx==i)&(yy%2==0),:3]*.7).astype(np.uint8)
        for k in range(max(2,w*h//90)):
            cx,cy,r=rng.integers(1,w-1),rng.integers(1,h-1),rng.uniform(.8,2.2)
            a[(xx-cx)**2+(yy-cy)**2<r*r,3]=0
        for x in range(w):  # borda roida
            a[h-rng.integers(0,3):,x,3]=0
    return a
lib.paint=paint2
ALL=[]
def new(name,title,group='criaturas'):
    m=Model(name,title); m.group=group; m.bone('root'); ALL.append(m); return m
def sp(m,n,T,bones,loop=False): m.anims[n]=(T,loop,bones)
def btn(m,bone,cx,cy,zf,s,color='navy'):
    m.c(bone,cx,cy-s/2,zf-.5,s,s,1,color)
    if s>=3:
        for dx in(-.6,.6): m.c(bone,cx+dx,cy-.4,zf-1.05,.8,.8,.2,'black')
def cross(m,bone,cx,cy,zf,color='red'):
    for dx,dy in [(-1,-1),(0,0),(1,1),(-1,1),(1,-1)]: m.c(bone,cx+dx*.9,cy+dy*.9-.5,zf-.2,1,1,.4,color)
def limbs(m,hipx,hipy,shx,shy,leg,arm,legm,armm,parent='root',handm=None,footm=None):
    for s,n in [(1,'l'),(-1,'r')]:
        w,h,d=leg; m.bone('leg_'+n,parent,(s*hipx,hipy,0)); m.c('leg_'+n,s*hipx,hipy-h,0,w,h,d,legm)
        if footm: m.c('leg_'+n,s*hipx,0,-.6,w+.6,3,d+1.6,footm)
        w,h,d=arm; m.bone('arm_'+n,parent,(s*shx,shy,0)); m.c('arm_'+n,s*shx,shy-h+1,0,w,h,d,armm)
        if handm: m.c('arm_'+n,s*shx,shy-h-1,0,w+.4,2.4,d+.4,handm)

# ---- Remendado (29 px)
m=new('remendado','Remendado')
m.bone('body','root',(0,8,0)); m.c('body',0,8,0,10,10,7,'linen'); m.c('body',0,8,-3.8,8,8,1,'green')
for x,c in [(-2,'amber'),(2,'blue')]: m.c('body',x,9,-4.5,3,3,.6,c)
m.c('body',-3,13,3.7,4,4,.6,'pink'); limbs(m,3,8,6.6,17,(4,8,4),(3,10,3),'brown','linen',handm='skin',footm='leather')
m.bone('head','body',(0,18,0)); m.c('head',0,18,0,12,11,11,'skin'); m.c('head',0,28,0,13,2,12,'wine'); m.c('head',0,23,5.6,13,6,1,'wine')
btn(m,'head',-2.8,24,-5.5,3.4,'navy'); cross(m,'head',2.8,24,-5.6,'darkwood')
for i in range(5): m.c('head',-3+i*1.5,20+(i%2)*.5,-5.6,1,1,.4,'red')
std(m)
sp(m,'wave',1.6,{'arm_l':R((0,(0,0,0)),(.3,(0,0,-140)),(.55,(0,0,-110)),(.8,(0,0,-150)),(1.05,(0,0,-110)),(1.6,(0,0,0)))})
sp(m,'sew',1.2,merge({'arm_r':R((0,(-70,0,0)),(.3,(-95,-20,0)),(.6,(-70,0,0)),(1.2,(-70,0,0))),'arm_l':R((0,(-65,15,0)),(1.2,(-65,15,0))),'head':R((0,(18,0,0)),(1.2,(18,0,0)))}),True)
sp(m,'hide',1.0,{'arm_l':R((0,(0,0,0)),(.4,(-135,25,0)),(1,(-135,25,0))),'arm_r':R((0,(0,0,0)),(.4,(-135,-25,0)),(1,(-135,-25,0))),'head':R((0,(0,0,0)),(.4,(25,0,0)),(1,(25,0,0)))})

# ---- Vaga-Botao
m=new('vaga_botao','Vaga-Botão')
m.bone('body','root',(0,4,0)); m.c('body',0,2,0,6,4,2,'amber'); m.c('body',0,1,0,4,6,2,'amber'); m.c('body',0,3,-1.2,4,2,.5,'gold')
m.bone('lights','body',(0,4,-1.5))
for x in(-1.2,1.2):
    for y in(2.6,4.6): m.c('lights',x,y,-1.5,1,1,.6,'glow_white')
for s,n in [(1,'l'),(-1,'r')]:
    m.bone('wing_'+n,'body',(s*2,5,1)); m.cube('wing_'+n,(2 if s>0 else -8,3,1.2),(6,5,.4),'tulle')
    m.c('body',s*1.5,7,0,.6,3,.6,'black'); m.c('body',s*1.5,9.6,0,1.2,1.2,1.2,'glow_amber')
std(m,arms=(),legs=(),wings=('wing_l','wing_r'),gait=.6,fly=True)
sp(m,'blink',1.0,{'lights':S((0,(1,1,1)),(.4,(1,1,1)),(.5,(.1,.1,.1)),(.6,(1,1,1)),(1,(1,1,1)))},True)
sp(m,'guide',2.0,{'root':merge({'x':P((0,(0,0,0)),(.5,(5,2,0)),(1,(0,0,0)),(1.5,(-5,2,0)),(2,(0,0,0)))})['x']},True)

# ---- Cavalo de Pau (26 px)
m=new('cavalo_de_pau','Cavalo de Pau')
m.bone('body','root',(0,11,0)); m.c('body',0,10,1,4,4,24,'wood'); m.c('body',0,14,2,8,3,8,'leather'); m.c('body',0,17,5,8,2,2,'darkwood')
m.bone('tail','body',(0,13,13))
for i,x in enumerate((-1.2,0,1.2)): m.c('tail',x,6+i,14,1,7,1,'red' if i!=1 else 'amber')
m.bone('head','body',(0,13,-10)); m.c('head',0,12,-10,5,10,5,'stripe_red'); m.c('head',0,19,-11.5,8,7,8,'cream'); m.c('head',0,19,-17,6,5,4,'linen')
for s in(1,-1):
    m.cube('head',(4 if s>0 else -5,22,-13),(1,3,3),'navy'); m.c('head',s*2.6,26,-9,2,3,1,'cream'); m.c('head',s*1.5,21,-19.2,.8,.8,.4,'black')
for i in range(6): m.c('head',0,12+i*2.4,-6.6+(.4*(i%2)),2,2,3,'red' if i%2 else 'darkred')
for i,(x,z) in enumerate([(3,-7),(-3,-7),(3,9),(-3,9)]):
    n=['leg_l','leg_r','leg_bl','leg_br'][i]; m.bone(n,'root',(x,10,z))
    for k in range(4): m.c(n,x+(.8 if k%2 else -.8),2+k*2,z,3,1,3,'silver'); m.c(n,x,3+k*2,z,1,1,1,'darkiron')
    m.c(n,x,0,z,4,2,4,'darkwood')
std(m,arms=(),legs=('leg_l','leg_r','leg_br','leg_bl'),gait=.8)
sp(m,'gallop',.7,{'root':merge({'x':P((0,(0,0,0)),(.35,(0,6,0)),(.7,(0,0,0))),},{'x':R((0,(-8,0,0)),(.35,(8,0,0)),(.7,(-8,0,0)))})['x'],
  **{n:S((0,(1,.7,1)),(.2,(1,1.25,1)),(.7,(1,.7,1))) for n in('leg_l','leg_r','leg_bl','leg_br')}},True)
sp(m,'neigh',1.2,{'head':R((0,(0,0,0)),(.3,(-28,0,0)),(.5,(-22,8,0)),(.7,(-28,-8,0)),(1.2,(0,0,0)))})

# ---- Gato de Meia (11 px)
m=new('gato_de_meia','Gato de Meia')
m.bone('body','root',(0,6,0)); m.c('body',0,3.5,0,6,5,10,'stripe_gray')
for n,x,z in [('leg_l',2,-3.5),('leg_r',-2,-3.5),('leg_bl',2,3.5),('leg_br',-2,3.5)]:
    m.bone(n,'root',(x,4,z)); m.c(n,x,0,z,2,4,2,'stripe_gray'); m.c(n,x,0,z-.3,2.4,1.4,2.6,'cream')
m.bone('head','body',(0,7,-5)); m.c('head',0,6,-6.5,8,6,5,'gray'); m.c('head',0,6,-9.3,4,2,1,'cream'); m.c('head',0,7.3,-10,1,1,.5,'pink')
m.c('head',2.5,12,-6,2,3,1,'darkgray'); m.cube('head',(-3.6,11.6,-6.5),(2,2,1),'darkgray',rot=(0,0,22))
btn(m,'head',2,10,-9,2,'glow_amber'); btn(m,'head',-2.2,9.6,-9,1.4,'black')
m.bone('tail','body',(0,7,5)); m.c('tail',0,6.5,5.5,1,6,1,'darkgray')
m.bone('tail_tip','tail',(0,12.5,5.5)); m.c('tail_tip',0,12.5,5.5,1,4,1,'red')
std(m,arms=(),legs=('leg_l','leg_r','leg_br','leg_bl'),gait=.8)
m.anims['idle'][2].update(swing('tail',2,18,2))
sp(m,'bristle',1.0,{'body':S((0,(1,1,1)),(.3,(1.3,1.4,1)),(1,(1.3,1.4,1))),'tail':S((0,(1,1,1)),(.3,(2.2,1.2,2.2)),(1,(2.2,1.2,2.2)))})
sp(m,'purr',1.0,{'body':S(*[(i*.125,(1,1+(i%2)*.04,1)) for i in range(9)]),'head':R((0,(8,0,8)),(1,(8,0,8)))},True)
sp(m,'scratch',.6,{'leg_r':R((0,(0,0,0)),(.2,(-95,0,0)),(.35,(-40,0,0)),(.45,(-90,0,0)),(.6,(0,0,0)))})

# ---- Traca (10 px)
m=new('traca','Traça')
m.bone('body','root',(0,5,0)); m.c('body',0,3,1,5,5,9,'gray'); m.c('body',0,3.5,6.5,4,4,3,'darkgray'); m.c('body',0,2.6,-2.5,6,6,3,'stuffing')
for z in(-2,1,4):
    for s in(1,-1): m.c('body',s*2.6,0,z,.6,3,.6,'black')
m.bone('head','body',(0,6,-3.5)); m.c('head',0,4,-5.5,4,4,3,'darkgray')
for s,n in [(1,'l'),(-1,'r')]:
    btn(m,'head',s*1.4,6.4,-6.8,1.6,'glow_red')
    m.cube('head',(s*1.2-.3,8,-6),(.6,6,.6),'linen',rot=(25,0,-s*25),pivot=(s*1.2,8,-6))
    m.bone('wing_'+n,'body',(s*2.5,7,0)); m.cube('wing_'+n,(2.5 if s>0 else -14.5,7,-5),(12,.4,11),'moth')
std(m,arms=(),legs=(),wings=('wing_l','wing_r'),gait=.3,fly=True)
sp(m,'gnaw',.6,{'head':R(*[(i*.1,(18 if i%2 else -4,0,0)) for i in range(7)])},True)
sp(m,'perch',1.0,{'wing_l':R((0,(0,0,0)),(1,(0,0,-55))),'wing_r':R((0,(0,0,0)),(1,(0,0,55)))})

# ---- Ursos
def bear(name,title,k,thin=1.0,cub=False):
    m=new(name,title)
    u=lambda v:v*k
    m.bone('body','root',(0,u(6),0)); m.c('body',0,u(5.5),0,u(12)*thin,u(10),u(9)*thin,'lightbrown'); m.c('body',0,u(7),-u(4.7)*thin,u(7)*thin,u(7),max(1,u(1)),'cream')
    for s,n in [(1,'l'),(-1,'r')]:
        m.bone('leg_'+n,'root',(s*u(3.5),u(6),0)); m.c('leg_'+n,s*u(3.5),0,-u(.5),u(5)*thin,u(6),u(6)*thin,'brown')
        m.bone('arm_'+n,'body',(s*u(7),u(14),0)); m.c('arm_'+n,s*u(8),u(5),0,u(4)*thin,u(10),u(4)*thin,'brown')
    m.bone('head','body',(0,u(15),0)); m.c('head',0,u(15),0,u(11),u(9),u(9),'lightbrown'); m.c('head',0,u(16),-u(5.3),u(6),u(4),u(2),'cream'); m.c('head',0,u(18.2),-u(6.5),u(2),u(1.6),u(.8),'black')
    for s in(1,-1): m.c('head',s*u(4.5),u(23),0,u(4),u(3.5),u(2),'brown')
    zf=-u(4.5)
    btn(m,'head',u(2.8),u(21),zf,max(1,u(2.6)),'navy')
    if not cub:
        m.c('head',-u(2.8),u(20),zf-.1,u(2.4),u(2.4),.3,'black')
        m.bone('loose_eye','head',(-u(2.8),u(21),zf-.5)); m.c('loose_eye',-u(2.8),u(16),zf-1.2,.6,u(5),.6,'thread'); btn(m,'loose_eye',-u(2.8),u(15),zf-1,u(2.4),'navy')
        for x,y,z,s in [(5.5,14,-3,3),(6.4,12.6,-1,2),(-1,9,-5.6,2.4),(-6,6,3,2),(2,23.6,2,2.4)]:
            m.c('body' if y<15 else 'head',u(x)*thin,u(y),u(z)*thin,u(s),u(s),u(s),'stuffing')
    else: btn(m,'head',-u(2.8),u(21),zf,max(1,u(2.6)),'navy')
    std(m); return m
m=bear('urso_descosturado','Urso Descosturado',1.0)
sp(m,'wither',1.0,{'root':S((0,(1,1,1)),(.3,(1.1,.9,1.1)),(1,(.66,.66,.66))),'body':S((0,(1,1,1)),(1,(.8,1,.8)))})
sp(m,'charge',.5,merge({'body':R((0,(22,0,0)),(.5,(22,0,0)))},swing('leg_l',0,55,.5),swing('leg_r',0,55,.5,-1),swing('arm_l',0,60,.5,-1),swing('arm_r',0,60,.5)),True)
bear('urso_murcho','Urso Descosturado (murcho)',.66,.72)
bear('ursinho','Ursinho (Urso-Mãe)',.45,1.0,cub=True)

# ---- Soldado de Chumbo (31 px)
m=new('soldado_de_chumbo','Soldado de Chumbo')
m.bone('body','root',(0,11,0)); m.c('body',0,11,0,9,11,5,'red'); m.c('body',0,11,0,9.6,2,5.6,'black'); m.c('body',0,11.2,-3,2,1.6,.6,'gold')
for y in(14,16.5,19):
    for x in(-1.6,1.6): m.c('body',x,y,-2.8,1,1,.6,'gold')
for s in(1,-1): m.c('body',s*5,21,0,4,1.6,5.4,'gold')
limbs(m,2.3,11,6,21,(4,11,4),(3,10,3),'darkiron','red',handm='porcelain',footm='black')
m.bone('head','body',(0,22,0)); m.c('head',0,22,0,8,7,8,'porcelain'); m.c('head',0,28.5,0,8.6,6,8.6,'black'); m.c('head',0,28.5,0,9,1.4,9,'gold'); m.c('head',0,34.5,0,2,3,2,'darkred')
for s in(1,-1): m.c('head',s*1.8,25.4,-4.1,1,1.4,.3,'black'); m.c('head',s*2.6,23.6,-4.1,1.4,1.2,.2,'pink')
m.c('head',0,23,-4.1,2,.6,.3,'darkred')
m.bone('key','body',(0,17,2.5)); m.c('key',0,16.5,4,1,1,3,'silver')
for s in(1,-1): m.c('key',s*2,15.5,6,3,3,1,'gold'); 
m.c('arm_r',-6,9,-2.5,1,1,3,'darkwood'); m.c('arm_r',-6,9,-4,.8,18,.8,'silver'); m.c('arm_r',-6,27,-4,1.8,1.8,1.8,'thread')
std(m,gait=.9)
sp(m,'freeze',.1,{'arm_l':R((0,(-25,0,-8)),(.1,(-25,0,-8))),'head':R((0,(0,28,6)),(.1,(0,28,6))),'leg_l':R((0,(-22,0,0)),(.1,(-22,0,0))),'leg_r':R((0,(18,0,0)),(.1,(18,0,0)))},True)
sp(m,'march',.4,merge(swing('leg_l',0,48,.4),swing('leg_r',0,48,.4,-1),swing('arm_l',0,40,.4,-1),swing('key',2,180,.4)),True)
sp(m,'wind_up',1.5,{'key':R((0,(0,0,0)),(1.5,(0,0,1080))),'head':R((0,(20,0,0)),(1.3,(20,0,0)),(1.5,(-6,0,0)))})

# ---- Marionete (29 px)
m=new('marionete','Marionete')
m.bone('body','root',(0,12,0)); m.c('body',0,12,0,8,8,5,'wood'); m.c('body',0,10,0,6,2,4,'darkwood'); m.c('body',0,14,-2.8,4,4,.6,'stripe_blue')
for s,n in [(1,'l'),(-1,'r')]:
    m.bone('leg_'+n,'root',(s*2,10,0)); m.c('leg_'+n,s*2,5.5,0,3,4.5,3,'wood'); m.c('leg_'+n,s*2,4.6,0,1.6,1.4,1.6,'iron')
    m.bone('shin_'+n,'leg_'+n,(s*2,5,0)); m.c('shin_'+n,s*2,1.6,0,2.6,3.2,2.6,'wood'); m.c('shin_'+n,s*2,0,-.8,3.4,1.6,4.4,'darkwood')
    m.bone('arm_'+n,'body',(s*5,19,0)); m.c('arm_'+n,s*5.6,14.5,0,2.4,5,2.4,'wood')
    m.bone('fore_'+n,'arm_'+n,(s*5.6,14,0)); m.c('fore_'+n,s*5.6,8.5,0,2,5,2,'wood'); m.c('fore_'+n,s*5.6,6.6,0,2.6,2,2.6,'skin')
    m.bone('string_'+n,'fore_'+n,(s*5.6,8,0)); m.c('string_'+n,s*5.6,9,-1.6,.3,31,.3,'glow_white')
m.bone('head','body',(0,21,0)); m.c('head',0,20,0,2,2,2,'iron'); m.c('head',0,21.6,0,8,8,7,'wood'); m.c('head',0,29,0,9,1.6,8,'darkred')
for s in(1,-1): btn(m,'head',s*2,26,-3.5,1.6,'black'); m.c('head',s*2.6,23.6,-3.6,1.6,1.2,.2,'red')
m.c('head',0,22.4,-3.6,4,.8,.2,'darkwood')
m.bone('string_head','head',(0,30,0)); m.c('string_head',0,30.6,0,.3,16,.3,'glow_white')
std(m,gait=.9)
m.anims['walk'][2]['head']=R((0,(0,0,-10)),(.45,(0,0,10)),(.9,(0,0,-10)))
sp(m,'lifted',1.6,{'root':P((0,(0,0,0)),(.5,(0,14,0)),(1.1,(0,14,0)),(1.6,(0,0,0))),'arm_l':R((0,(0,0,0)),(.5,(0,0,-110)),(1.6,(0,0,0))),'arm_r':R((0,(0,0,0)),(.5,(0,0,110)),(1.6,(0,0,0)))})
sp(m,'collapse',.9,{'root':P((0,(0,0,0)),(.9,(0,-8,0))),'body':R((0,(0,0,0)),(.9,(55,0,12))),'head':R((0,(0,0,0)),(.9,(45,30,25))),'fore_l':R((0,(0,0,0)),(.9,(-80,0,-20))),'shin_l':R((0,(0,0,0)),(.9,(70,0,0))),'string_l':S((0,(1,1,1)),(.2,(0,0,0))),'string_r':S((0,(1,1,1)),(.2,(0,0,0))),'string_head':S((0,(1,1,1)),(.2,(0,0,0)))})

# ---- Manequim (32 px)
m=new('manequim','Manequim')
for s,n in [(1,'l'),(-1,'r')]:
    m.bone('leg_'+n,'root',(s*2.5,14,0)); m.c('leg_'+n,s*2.5,3,0,2,11,2,'darkwood'); m.c('leg_'+n,s*2.5,0,0,1,3,3,'darkiron')
m.bone('body','root',(0,14,0)); m.c('body',0,14,0,7,4,5,'linen'); m.c('body',0,18,0,9,6,6,'linen'); m.c('body',0,24,0,12,4,6,'linen'); m.c('body',0,28,0,8,1,5,'linen'); m.c('body',0,18,-3.2,.8,10,.4,'darkred')
for s,n in [(1,'l'),(-1,'r')]:
    m.bone('arm_'+n,'body',(s*6.5,27,0)); m.c('arm_'+n,s*7,15,0,2,12,2,'darkwood'); m.c('arm_'+n,s*7,13,0,2.6,2.6,2.6,'wood')
m.bone('head','body',(0,29,0)); m.c('head',0,29,0,3,2,3,'darkwood'); m.c('head',0,31,0,4,3,4,'wood'); m.c('head',0,34,0,2,1,2,'darkwood')
m.c('body',0,28.9,0,5,1,5,'amber')
for s in(1,-1): m.c('body',s*2,19,-3.6,1.4,10,.4,'amber')
std(m,gait=.8)
sp(m,'copy',1.0,{'arm_l':R((0,(0,0,0)),(.5,(0,0,-90)),(1,(0,0,0))),'arm_r':R((0,(0,0,0)),(.5,(0,0,90)),(1,(0,0,0))),'body':S((0,(1,1,1)),(.5,(1.1,1.05,1.1)),(1,(1,1,1)))})
sp(m,'torso_spin',.8,{'body':R((0,(0,0,0)),(.8,(0,360,0)))})

# ---- Alfaiate Sem Rosto (45 px)
m=new('alfaiate_sem_rosto','Alfaiate Sem Rosto')
limbs(m,2.6,17,6,30,(3,17,3),(2,19,2),'black','navy',footm='black')
m.bone('body','root',(0,17,0)); m.c('body',0,17,0,9,14,5,'navy'); m.c('body',0,20,-2.8,3,11,.6,'cream'); m.c('body',0,28,-3.2,1.6,1.6,.4,'darkred')
m.c('body',0,6,2.8,10,11,1,'navy')
for s in(1,-1): m.c('body',s*3.4,9,-2.6,3,8,1,'navy'); m.c('body',s*1.9,24,-3.1,.8,7,.6,'darkgray')
for y in(19,22): m.c('body',0,y,-3.2,1,1,.4,'gold')
for s,n in [(1,'l'),(-1,'r')]:
    for i,dx in enumerate((-.8,0,.8)): m.c('arm_'+n,s*6+dx,4+i%2,-.3+i*.3,.4,8,.4,'silver')
m.bone('head','body',(0,31,0)); m.c('head',0,31,0,8,8,8,'black'); m.c('head',0,32,0,9,1,9,'darkgray'); m.c('head',0,35,0,9,1,9,'darkgray'); m.cube('head',(-4.5,30.6,-4.6),(9,.8,9),'thread',rot=(0,0,30))
m.c('head',0,39,0,12,1,12,'black'); m.c('head',0,40,0,8,8,8,'black'); m.c('head',0,40,0,8.4,1.6,8.4,'darkred')
std(m,gait=1.4)
sp(m,'tilt_head',1.5,{'head':R((0,(0,0,0)),(.6,(0,0,38)),(1.2,(0,0,38)),(1.5,(0,0,0)))})
sp(m,'unravel',1.4,{'body':S((0,(1,1,1)),(1.4,(.05,1.2,.05))),'head':merge({'x':R((0,(0,0,0)),(1.4,(0,720,0))),},{'x':S((0,(1,1,1)),(1.4,(.05,.05,.05)))})['x'],'leg_l':S((.2,(1,1,1)),(1.4,(.05,1,.05))),'leg_r':S((.2,(1,1,1)),(1.4,(.05,1,.05)))})

# ---- Boneco Mensageiro (16 px)
m=new('boneco_mensageiro','Boneco Mensageiro')
m.bone('body','root',(0,4,0)); m.c('body',0,4,0,6,5,4,'blue'); limbs(m,1.6,4,4,8.5,(2,4,2),(2,5,2),'darkwood','blue',handm='skin')
m.bone('head','body',(0,9,0)); m.c('head',0,9,0,8,6,7,'skin'); m.c('head',0,14,0,8.6,2,7.6,'navy'); m.c('head',0,14,-4.4,6,1,2,'navy')
btn(m,'head',1.8,12,-3.5,2,'black'); btn(m,'head',-1.8,12,-3.5,2,'black'); m.c('head',0,10,-3.6,2,.8,.3,'red')
m.c('body',4,3,-.5,3,4,4,'leather'); m.cube('body',(-.5,3,-2.4),(1,7,.4),'leather',rot=(0,0,40)); m.c('body',4,6,-2.7,2,1.6,.3,'cream')
m.c('arm_r',-4,.5,-1,.4,3.5,.4,'thread'); m.c('arm_r',-4,4,0,2.6,.8,2.6,'thread')
std(m,gait=.6)
sp(m,'emerge',1.2,{'root':merge({'x':P((0,(0,-16,0)),(.8,(0,3,0)),(1.2,(0,0,0)))},{'x':S((0,(.2,1.4,.2)),(1.2,(1,1,1)))})['x']})
sp(m,'deliver',1.0,{'arm_l':R((0,(0,0,0)),(.4,(-85,0,0)),(1,(-85,0,0))),'body':R((0,(0,0,0)),(.4,(12,0,0)),(1,(12,0,0)))})
sp(m,'pulled',.7,{'root':P((0,(0,0,0)),(.2,(0,0,-2)),(.7,(0,4,30))),'body':R((0,(0,0,0)),(.7,(-40,0,0))),'arm_r':R((0,(0,0,0)),(.2,(100,0,0)),(.7,(100,0,0)))})

# ---- Boneco de Memoria
m=new('boneco_de_memoria','Boneco de Memória')
m.bone('body','root',(0,2,0)); m.c('body',0,0,0,7,7,5,'linen'); m.c('body',0,2.4,-2.9,2.6,2.6,.6,'glow_red')
for s,n in [(1,'l'),(-1,'r')]:
    m.bone('leg_'+n,'root',(s*2.4,1.5,0)); m.c('leg_'+n,s*2.6,0,-4.5,3,3,5,'linen')
    m.bone('arm_'+n,'body',(s*4,6,0)); m.c('arm_'+n,s*4.6,1,0,2,5,2,'linen')
m.bone('head','body',(0,7,0)); m.c('head',0,7,0,9,7,7,'skin'); btn(m,'head',2,10.6,-3.5,2,'navy'); cross(m,'head',-2,10.6,-3.6,'darkwood')
std(m,arms=(),legs=())

# ================= CHEFES =================
# ---- Rainha das Tracas
m=new('rainha_das_tracas','Rainha das Traças','chefes')
m.bone('body','root',(0,24,0)); m.c('body',0,18,0,10,13,9,'gray'); m.c('body',0,28,-1,13,5,11,'stuffing')
m.bone('abdomen','body',(0,20,3)); m.c('abdomen',0,12,5,9,10,9,'darkgray'); m.c('abdomen',0,6,8,7,8,8,'gray'); m.c('abdomen',0,1,10,4,6,5,'darkgray')
for y in(14,19): m.c('abdomen',0,y,5,9.6,1.4,9.6,'lilac')
m.bone('head','body',(0,32,0)); m.c('head',0,32,-2,10,9,8,'gray')
for s in(1,-1):
    m.c('head',s*2.8,35,-6.5,3,3,1.4,'glow_red'); m.cube('head',(s*3-.5,40,-4),(1,12,1),'linen',rot=(15,0,-s*32),pivot=(s*3,40,-4))
for i,(x,h,c) in enumerate([(-4,4,'glow_amber'),(-2,6,'glow_red'),(0,8,'glow_white'),(2,6,'glow_red'),(4,4,'glow_amber')]):
    m.c('head',x,41,0,.8,h,.8,'silver'); m.c('head',x,41+h,0,2,2,2,c)
for s in(1,-1):
    for k,y in enumerate((16,19,22)): m.c('body',s*(5.5+k),y-9,-4,1,10,1,'black')
for s,n in [(1,'l'),(-1,'r')]:
    m.bone('wing_'+n,'body',(s*5,28,3))
    x0=lambda x,w:x if s>0 else -x-w
    m.cube('wing_'+n,(x0(5,20),22,3),(20,22,1),'mothqueen'); m.cube('wing_'+n,(x0(25,20),27,3),(20,20,1),'mothqueen')
    m.cube('wing_'+n,(x0(41,7),40,3),(7,9,1),'mothqueen')
    for x,y,sz,c in [(27,37,12,'gold'),(27,37,8,'wine')]:
        d=2.2 if sz==12 else 1.6; m.cube('wing_'+n,(x0(x-sz/2,sz),y-sz/2,3-d+1),(sz,sz,d-1),c)
    for dx in(-1.8,1.8): m.cube('wing_'+n,(x0(27+dx-1,2),36,1.0),(2,2,.6),'black')
    m.bone('hind_'+n,'body',(s*4,22,4)); m.cube('hind_'+n,(x0(5,22),4,4),(22,18,1),'mothqueen')
def flap(amp,T,n=4):
    o={}
    for s,nm in [(1,'l'),(-1,'r')]:
        for b,f in (('wing_',1.0),('hind_',.7)):
            o[b+nm]=R(*[(T*i/(2*n),(0,s*(amp*f if i%2 else -amp*.6*f),0)) for i in range(2*n+1)])
    return o
def qsp(n,T,b,loop=False): sp(m,n,T,b,loop)
qsp('idle',2,merge(flap(28,2,2),{'body':P((0,(0,0,0)),(1,(0,3,0)),(2,(0,0,0))),'abdomen':R((0,(0,0,0)),(1,(8,0,0)),(2,(0,0,0)))}),True)
qsp('walk',1,flap(42,1,2),True)
qsp('attack',.8,merge(flap(50,.8,1),{'root':P((0,(0,0,0)),(.4,(0,-6,-10)),(.8,(0,0,0)))}))
qsp('hurt',.4,{'body':R((0,(0,0,0)),(.15,(-16,0,8)),(.4,(0,0,0)))})
qsp('death',2.4,{'root':merge({'x':P((0,(0,0,0)),(2.4,(0,-6,0)))},{'x':R((0,(0,0,0)),(2.4,(0,0,75)))})['x'],'wing_l':R((0,(0,0,0)),(2.4,(0,70,0))),'wing_r':R((0,(0,0,0)),(2.4,(0,-70,0)))})
qsp('descend',2.5,merge(flap(35,2.5,3),{'root':merge({'x':P((0,(0,80,0)),(2.5,(0,0,0)))},{'x':S((0,(.3,1,.3)),(1.5,(.3,1,.3)),(2.5,(1,1,1)))})['x']}))
qsp('dive',1.2,{'root':merge({'x':P((0,(0,0,0)),(.4,(0,14,8)),(.8,(0,-14,-26)),(1.2,(0,0,0)))},{'x':R((0,(0,0,0)),(.4,(-20,0,0)),(.8,(35,0,0)),(1.2,(0,0,0)))})['x'],'wing_l':R((0,(0,0,0)),(.6,(0,65,0)),(1.2,(0,0,0))),'wing_r':R((0,(0,0,0)),(.6,(0,-65,0)),(1.2,(0,0,0)))})
qsp('dust',1.6,merge(flap(55,1.6,6),{'body':R((0,(0,0,0)),(.4,(-15,0,0)),(1.6,(0,0,0)))}))
qsp('lights_out',1.8,{'wing_l':R((0,(0,0,0)),(.6,(0,-40,0)),(1,(0,80,0)),(1.8,(0,0,0))),'wing_r':R((0,(0,0,0)),(.6,(0,40,0)),(1,(0,-80,0)),(1.8,(0,0,0)))})
qsp('weave',2,{'wing_l':R((0,(0,75,0)),(2,(0,75,0))),'wing_r':R((0,(0,-75,0)),(2,(0,-75,0))),'body':R(*[(i*.25,(0,0,(8 if i%2 else -8))) for i in range(9)])},True)
qsp('fall',1,{'root':merge({'x':P((0,(0,0,0)),(1,(0,-10,0)))},{'x':R((0,(0,0,0)),(1,(70,0,20)))})['x']})

# ---- Palhaco de Mola
m=new('palhaco_de_mola','Palhaço de Mola','chefes')
m.bone('box','root',(0,0,0)); m.c('box',0,0,0,20,2,20,'darkwood'); m.c('box',0,2,0,18,11,18,'stripe_red')
for s in(1,-1):
    for t in(1,-1): m.c('box',s*9,0,t*9,2.4,14,2.4,'gold')
m.c('box',0,5,-9.4,8,6,.8,'blue'); m.c('box',0,6.5,-10,3,3,.6,'glow_amber')
m.bone('crank','box',(10,7,0)); m.c('crank',10,6.5,0,3,1,1,'silver'); m.c('crank',11.8,3,0,1,4.5,1,'silver'); m.c('crank',13.5,3,0,3,1.4,1.4,'red')
m.bone('lid','box',(0,13,9)); m.cube('lid',(-9,13,9),(18,16,1.6),'stripe_blue',rot=(-18,0,0),pivot=(0,13,9))
prev='box'
for i in range(3):
    n=f'spring{i+1}'; m.bone(n,prev,(0,13+i*4,0))
    m.c(n,0,13+i*4,0,12,1.4,12,'silver'); m.c(n,0,14.6+i*4,0,3,1,3,'darkiron'); m.c(n,0,15.4+i*4,0,9,1.4,9,'iron'); prev=n
m.bone('body','spring3',(0,25,0)); m.c('body',0,25,0,13,11,9,'stripe_blue'); m.c('body',0,35,0,18,2,13,'cream'); m.c('body',0,33.6,0,14,1.6,15,'red')
for y in(27,31): m.c('body',0,y,-5,2.6,2.6,1,'gold')
for s,n in [(1,'l'),(-1,'r')]:
    m.bone('arm_'+n,'body',(s*7,33,0))
    for k in range(4): m.c('arm_'+n,s*(8+k*2.6),31-k*2.2,0,3.4,1.6,3.4,'silver')
    m.c('arm_'+n,s*18.5,19,0,6,6,6,'white')
m.bone('head','body',(0,37,0)); m.c('head',0,37,0,13,11,11,'porcelain')
for s in(1,-1):
    m.c('head',s*3.2,42,-5.7,3.4,3.4,.4,'navy'); m.c('head',s*3.2,42.8,-6,1.4,1.4,.4,'glow_amber'); m.c('head',s*7,39,0,2,6,6,'thread')
m.c('head',0,40,-6.4,2.6,2.6,2,'red'); m.c('head',0,38,-5.7,7,1.4,.4,'darkred')
for i,(x,y) in enumerate([(3,47),(3.8,46),(3.2,45),(4.4,44.2),(5,43)]): m.c('head',x,y,-5.7,.8,1.2,.3,'black')
for i,(w,y,c) in enumerate([(11,48,'red'),(8,50.5,'gold'),(5,53,'red'),(2.6,55.5,'gold')]): m.c('head',i*.8,y,0,w,2.6,w,c)
m.bone('key','body',(0,30,4.5)); m.c('key',0,29.4,7,1.4,1.4,5,'gold')
for s in(1,-1): m.c('key',s*3.4,27,10,5,6,1.4,'gold')
def qsp(n,T,b,loop=False): sp(m,n,T,b,loop)
qsp('idle',1.6,{'spring1':R((0,(0,0,4)),(.8,(0,0,-4)),(1.6,(0,0,4))),'spring2':R((0,(0,0,4)),(.8,(0,0,-4)),(1.6,(0,0,4))),'head':R((0,(0,0,-8)),(.8,(0,0,8)),(1.6,(0,0,-8))),'crank':R((0,(0,0,0)),(1.6,(360,0,0))),'key':R((0,(0,0,0)),(1.6,(0,0,360)))},True)
qsp('walk',.8,{'root':merge({'x':P((0,(0,0,0)),(.4,(0,9,0)),(.8,(0,0,0)))})['x'],'spring2':S((0,(1,.6,1)),(.3,(1,1.6,1)),(.8,(1,.6,1)))},True)
qsp('attack',.9,{'arm_r':merge({'x':R((0,(0,0,0)),(.3,(45,0,0)),(.5,(-90,0,0)),(.9,(0,0,0)))},{'x':S((0,(1,1,1)),(.3,(.6,.6,.6)),(.5,(1.5,1.5,1.5)),(.9,(1,1,1)))})['x'],'body':R((0,(0,0,0)),(.5,(18,0,0)),(.9,(0,0,0)))})
qsp('hurt',.4,{'spring1':R((0,(0,0,0)),(.15,(-14,0,0)),(.4,(0,0,0))),'head':R((0,(0,0,0)),(.15,(-20,0,14)),(.4,(0,0,0)))})
qsp('open_box',1.2,{'lid':R((0,(-72,0,0)),(.5,(-72,0,0)),(.8,(10,0,0)),(1.2,(0,0,0))),'spring1':S((0,(1,.1,1)),(.5,(1,.1,1)),(.9,(1,1.8,1)),(1.2,(1,1,1))),'body':S((0,(.1,.1,.1)),(.5,(.1,.1,.1)),(.9,(1,1,1)))})
qsp('sway',2,{'spring1':R((0,(0,0,0)),(.5,(0,0,16)),(1.5,(0,0,-16)),(2,(0,0,0))),'spring2':R((0,(0,0,0)),(.5,(0,0,14)),(1.5,(0,0,-14)),(2,(0,0,0)))},True)
qsp('laugh',1.2,{'head':R(*[(i*.15,(-16 if i%2 else -4,0,0)) for i in range(9)]),'body':P(*[(i*.15,(0,1.4 if i%2 else 0,0)) for i in range(9)])})
qsp('shrink_cast',1.4,{'arm_l':R((0,(0,0,0)),(.6,(-150,0,-30)),(1,(-60,0,0)),(1.4,(0,0,0))),'arm_r':R((0,(0,0,0)),(.6,(-150,0,30)),(1,(-60,0,0)),(1.4,(0,0,0)))})
qsp('grow',2,{'root':S((0,(1,1,1)),(.5,(.85,.85,.85)),(2,(2,2,2)))})
qsp('death',2,{'spring1':S((0,(1,1,1)),(1,(1,.1,1))),'spring2':S((0,(1,1,1)),(1,(1,.1,1))),'spring3':S((0,(1,1,1)),(1,(1,.1,1))),'head':merge({'x':P((0,(0,0,0)),(.8,(0,4,0)),(2,(0,-18,-14)))},{'x':R((0,(0,0,0)),(2,(80,0,40)))})['x'],'lid':R((0,(0,0,0)),(2,(-60,0,0)))})

# ---- Urso-Mae (64 px)
m=new('urso_mae','Urso-Mãe','chefes')
for s,n in [(1,'l'),(-1,'r')]:
    m.bone('leg_'+n,'root',(s*9,16,0)); m.c('leg_'+n,s*10,0,-1,13,16,15,'brown'); m.c('leg_'+n,s*10,0,-9,9,7,1,'pink')
m.bone('body','root',(0,16,0)); m.c('body',0,14,0,30,28,20,'patch')
m.c('body',0,18,-10.4,1,23,.8,'silver')
for y in range(19,41,2): m.c('body',0,y,-10.8,3,1,.6,'iron')
m.bone('zipper','body',(0,40,-11)); m.c('zipper',0,37,-11.6,2.4,4,1,'gold')
for s,n in [(1,'l'),(-1,'r')]:
    m.bone('flap_'+n,'body',(s*8,28,-10.2)); m.c('body',s*4.3,18,-10.05,8,22,.3,'darkred'); m.cube('flap_'+n,(.6 if s>0 else -8.6,18,-10.7),(8,22,.6),'patch')
    m.bone('arm_'+n,'body',(s*17,40,0)); m.c('arm_'+n,s*20,16,0,10,26,11,'brown'); m.c('arm_'+n,s*20,14,-1,11,6,13,'lightbrown')
    for k in(-3,0,3): m.c('arm_'+n,s*20+k,14,-8.4,1.6,1.6,2,'silver')
m.bone('head','body',(0,42,0)); m.c('head',0,42,-1,24,19,18,'lightbrown'); m.c('head',0,43,-12,13,9,4,'cream'); m.c('head',0,49,-14.6,4.4,3,1.4,'black'); m.c('head',0,45,-14.2,7,1,.4,'darkwood')
for s in(1,-1): m.c('head',s*10,59,0,8,7,4,'brown'); m.c('head',s*10,60.5,-2.2,4,4,.6,'pink')
btn(m,'head',6.5,55,-10,6,'navy'); btn(m,'head',-6.5,55,-10,6,'darkred')
for x,y in [(-8,57),(-7,56),(-6.6,54.6),(-5.6,53.6),(-5,52.4)]: m.c('head',x,y,-11.4,1,1.4,.4,'glow_white')
for i,(x,y,z) in enumerate([(9,30,12),(-9,22,12)]):
    n=f'cub{i+1}'; m.bone(n,'body',(x,y,10))
    m.c(n,x,y,z,8,8,6,'lightbrown'); m.c(n,x,y+7,z+1,8,7,6,'brown'); m.c(n,x-3,y+13,z+1,2.6,2.6,2,'brown'); m.c(n,x+3,y+13,z+1,2.6,2.6,2,'brown')
    for s in(1,-1): m.c(n,x+s*5,y+2,z,3,6,3,'brown'); m.c(n,x+s*2,y+10,z+4,1.4,1.4,.6,'black')
std(m,gait=1.6)
def qsp(n,T,b,loop=False): sp(m,n,T,b,loop)
qsp('sniff',1.6,{'head':R((0,(0,0,0)),(.4,(18,20,0)),(.6,(10,20,0)),(.8,(18,0,0)),(1,(10,-20,0)),(1.2,(18,-20,0)),(1.6,(0,0,0)))})
qsp('listen',2,{'head':R((0,(0,0,0)),(.5,(-6,0,22)),(1.5,(-6,0,22)),(2,(0,0,0)))})
qsp('swipe',1,{'arm_r':R((0,(0,0,0)),(.4,(-130,-30,40)),(.6,(-60,50,0)),(1,(0,0,0))),'body':R((0,(0,0,0)),(.4,(0,-18,0)),(.6,(10,22,0)),(1,(0,0,0)))})
qsp('open_zipper',1.4,{'zipper':P((0,(0,0,0)),(.8,(0,-20,0)),(1.4,(0,-20,0))),'flap_l':R((.3,(0,0,0)),(1.4,(0,-105,0))),'flap_r':R((.3,(0,0,0)),(1.4,(0,105,0)))})
qsp('release_cubs',1.5,{'cub1':P((0,(0,0,0)),(.5,(4,8,6)),(1.5,(16,-30,10))),'cub2':P((0,(0,0,0)),(.6,(-4,8,6)),(1.5,(-16,-22,10))),'body':R((0,(0,0,0)),(.4,(20,0,0)),(1.5,(0,0,0)))})
qsp('chase',.7,merge({'body':R((0,(18,0,0)),(.7,(18,0,0)))},swing('leg_l',0,45,.7),swing('leg_r',0,45,.7,-1),swing('arm_l',0,60,.7,-1),swing('arm_r',0,60,.7)),True)
qsp('trapped',1.2,{'arm_l':R(*[(i*.2,(0,0,-30-(i%2)*14)) for i in range(7)]),'arm_r':R(*[(i*.2,(0,0,30+(i%2)*14)) for i in range(7)]),'head':R(*[(i*.3,(0,18 if i%2 else -18,0)) for i in range(5)])},True)
qsp('sleep',3,{'root':P((0,(0,-9,0)),(1.5,(0,-8,0)),(3,(0,-9,0))),'head':R((0,(32,0,14)),(3,(32,0,14))),'leg_l':R((0,(-85,-12,0)),(3,(-85,-12,0))),'leg_r':R((0,(-85,12,0)),(3,(-85,12,0)))},True)

# ---- A Costureira (56 px)
m=new('costureira','A Costureira','chefes')
m.bone('dress','root',(0,0,0))
for y,h,w,c,trim in [(0,8,32,'wine','silver'),(8,7,27,'lilac','stuffing'),(15,6,22,'blue','gold'),(21,6,17,'moss','glow_green'),(27,5,13,'amber','cream')]:
    m.c('dress',0,y,0,w,h,w*.82,c); m.c('dress',0,y,0,w+1,1,w*.82+1,trim)
m.bone('body','dress',(0,32,0)); m.c('body',0,32,0,9,11,6,'black'); m.c('body',0,32,0,9.6,1.4,6.6,'thread'); m.c('body',0,37,-3.3,2.4,3,.6,'glow_red'); m.c('body',0,42,0,11,2,7,'darkred')
m.bone('head','body',(0,44,0)); m.c('head',0,44,0,3,2,3,'porcelain'); m.c('head',0,46,0,9,9,8,'porcelain'); m.c('head',0,54,.5,10,3,9,'black'); m.c('head',0,48,3.5,10,7,2,'black'); m.c('head',0,57,2,5,4,5,'black')
m.c('head',0,50,-4.2,9.6,2.4,.6,'amber')
for x in range(-4,5,2): m.c('head',x,50.8,-4.6,.5,1.4,.2,'black')
m.c('head',0,47.4,-4.1,2.6,.8,.3,'darkred')
for x,z in [(-2,3),(2,3),(0,4)]: m.c('head',x,58,z,.6,5,.6,'silver'); m.c('head',x,63,z,1.6,1.6,1.6,'glow_red')
m.bone('veil','head',(0,55,5))
for i,x in enumerate(range(-7,8,2)): m.c('veil',x,28+(i%3)*4,6+(i%2),.8,27-(i%3)*4,.4,'tulle')
for nm,s,ys,xo,za in [('arm_l',1,42,6,0),('arm_r',-1,42,6,0),('arm2_l',1,37,5,1.5),('arm2_r',-1,37,5,1.5)]:
    m.bone(nm,'body',(s*4.5,ys,za)); m.cube(nm,(4.5 if s>0 else -13.5,ys-1.6,za-1),(9,2.4,2.4),'black')
    m.c(nm,s*13.5,ys-11,za,2,11,2,'porcelain'); m.c(nm,s*13.5,ys-13,za,2.6,2.6,2.6,'porcelain')
# agulha (mao direita), tesoura (esquerda), carretel e dedal (inferiores)
m.c('arm_r',-13.5,18,-2,1.2,30,1.2,'silver'); m.c('arm_r',-13.5,48,-2,3,4,1,'silver'); m.c('arm_r',-13.5,49,-2.6,1,2,.4,'black')
for s,a in [(1,14),(-1,-14)]:
    m.cube('arm_l',(12.9,30,-2.4+s*.3),(1.2,16,.8),'silver',rot=(0,0,a),pivot=(13.5,30,-2)); m.cube('arm_l',(11.6+s*2,24,-2.4),(4,5,1),'gold')
m.c('arm2_r',-13.5,20,0,5,1,5,'wood'); m.c('arm2_r',-13.5,21,0,4,4,4,'thread'); m.c('arm2_r',-13.5,25,0,5,1,5,'wood')
m.c('arm2_l',13.5,20,0,4,5,4,'silver'); m.c('arm2_l',13.5,24.6,0,3,1.4,3,'iron')
def qsp(n,T,b,loop=False): sp(m,n,T,b,loop)
def arms(a,b,c,d,T,peak=.5): return {k:R((0,(0,0,0)),(T*peak,v),(T,(0,0,0))) for k,v in zip(('arm_l','arm_r','arm2_l','arm2_r'),(a,b,c,d))}
qsp('idle',2.4,{'body':P((0,(0,0,0)),(1.2,(0,1,0)),(2.4,(0,0,0))),'arm_l':R((0,(0,0,-8)),(1.2,(-6,0,-14)),(2.4,(0,0,-8))),'arm_r':R((0,(0,0,8)),(1.2,(-6,0,14)),(2.4,(0,0,8))),'arm2_l':R((0,(-20,0,-10)),(1.2,(-30,0,-6)),(2.4,(-20,0,-10))),'arm2_r':R((0,(-20,0,10)),(1.2,(-30,0,6)),(2.4,(-20,0,10))),'veil':R((0,(0,0,0)),(1.2,(8,0,0)),(2.4,(0,0,0))),'head':R((0,(0,0,0)),(1.2,(0,0,6)),(2.4,(0,0,0)))},True)
qsp('walk',1.6,{'dress':R((0,(0,0,-3)),(.8,(0,0,3)),(1.6,(0,0,-3))),'veil':R((0,(18,0,0)),(1.6,(18,0,0)))},True)
qsp('attack',.8,arms((-70,30,0),(-110,-20,0),(0,0,0),(0,0,0),.8))
qsp('hurt',.4,{'body':R((0,(0,0,0)),(.15,(-14,0,0)),(.4,(0,0,0)))})
qsp('death',3,{'root':P((0,(0,0,0)),(3,(0,-20,0))),'body':R((0,(0,0,0)),(3,(38,0,0))),'head':R((0,(0,0,0)),(3,(30,0,14)))})
qsp('rise',2.5,{'root':merge({'x':P((0,(0,-52,0)),(2.5,(0,0,0)))},{'x':R((0,(0,720,0)),(2.5,(0,0,0)))})['x']})
qsp('lunge',.9,merge(arms((0,0,-40),(-95,0,0),(0,0,0),(0,0,0),.9),{'root':P((0,(0,0,0)),(.3,(0,0,6)),(.5,(0,0,-18)),(.9,(0,0,0)))}))
qsp('sew_floor',1.8,{'body':R((0,(0,0,0)),(.4,(35,0,0)),(1.5,(35,0,0)),(1.8,(0,0,0))),'arm_r':R(*[(i*.3,(-20 if i%2 else -75,0,0)) for i in range(7)]),'arm_l':R(*[(i*.3,(-75 if i%2 else -20,0,0)) for i in range(7)])})
qsp('raise_puppets',2,arms((0,0,-155),(0,0,155),(0,0,-120),(0,0,120),2,.6))
qsp('unmake',2.5,merge(arms((0,0,-100),(0,0,100),(0,0,-80),(0,0,80),2.5,.7),{'dress':S((0,(1,1,1)),(1.8,(1.35,.85,1.35)),(2.5,(1,1,1))),'veil':S((0,(1,1,1)),(1.8,(2,1.3,2)),(2.5,(1,1,1)))}))
qsp('kneel',1.5,{'root':P((0,(0,0,0)),(1.5,(0,-14,0))),'body':R((0,(0,0,0)),(1.5,(28,0,0))),'head':R((0,(0,0,0)),(1.5,(24,0,0))),'arm_l':R((0,(0,0,0)),(1.5,(12,0,-4))),'arm_r':R((0,(0,0,0)),(1.5,(12,0,4)))})
qsp('end_cut',2.5,{'root':S((0,(1,1,1)),(1.2,(1.08,1.08,1.08)),(2.5,(0,0,0))),'veil':S((0,(1,1,1)),(1,(0,1,0)))})
qsp('end_mend',2.5,{'head':R((0,(24,0,0)),(1.5,(-8,0,0)),(2.5,(0,0,0))),'arm_l':R((0,(0,0,0)),(1,(-60,25,0)),(2.5,(0,0,-8))),'arm_r':R((0,(0,0,0)),(1,(-60,-25,0)),(2.5,(0,0,8)))})

# ---- projeteis
def proj(name,title):
    m=new(name,title,'projeteis'); m.bone('body','root',(0,3,0)); return m
m=proj('botao_projetil','Botão (projétil)'); m.c('body',0,0,0,4,6,1,'amber'); m.c('body',0,1,0,6,4,1,'amber')
for x in(-1,1):
    for y in(2,4): m.c('body',x,y-.5,-.7,1,1,.4,'black')
sp(m,'fly',.4,{'body':R((0,(0,0,0)),(.4,(0,0,360)))},True)
m=proj('alfinete_projetil','Alfinete (projétil)'); m.c('body',0,2.6,0,.8,.8,12,'silver'); m.c('body',0,1.8,6.5,2.4,2.4,2.4,'glow_red')
sp(m,'fly',.3,{'body':R((0,(0,0,0)),(.3,(0,0,360)))},True)
m=proj('ioio_lancado','Ioiô lançado'); m.c('body',0,0,-1.5,6,6,1.4,'red'); m.c('body',0,0,1.5,6,6,1.4,'blue'); m.c('body',0,1.5,0,3,3,2,'wood')
sp(m,'spin',.3,{'body':R((0,(0,0,0)),(.3,(0,0,360)))},True)
m=proj('gancho_do_carretel','Gancho do Carretel'); m.c('body',0,2.4,1,1.2,1.2,6,'silver')
for x in(-2.4,2.4): m.c('body',x,2.4,-2,3.6,1.2,1.2,'silver'); m.c('body',x*1.6,2.4,-.6,1,1.2,2.6,'silver')
m.c('body',0,2.6,4.4,1.8,1.8,1.2,'thread')
sp(m,'fly',.5,{'body':R((0,(0,0,0)),(.5,(0,0,360)))},True)

# ---- elementos de luta e de clima
m=new('olhos_na_escuridao','Olhos na escuridão','mundo')
m.bone('body','root',(0,20,0))
for s,n in [(1,'l'),(-1,'r')]:
    m.bone('eye_'+n,'body',(s*2.5,20,0)); m.c('eye_'+n,s*2.5,19,0,3,3,.6,'glow_white'); m.c('eye_'+n,s*2.5,20,-.5,1,1,.3,'black')
sp(m,'blink',2.4,{n:S((0,(1,1,1)),(1.8,(1,1,1)),(1.95,(1,.05,1)),(2.1,(1,1,1)),(2.4,(1,1,1))) for n in('eye_l','eye_r')},True)
sp(m,'vanish',.6,{'body':S((0,(1,1,1)),(.6,(0,0,0)))})
m=new('casulo_da_rainha','Casulo da Rainha','mundo')
m.bone('cord','root',(0,48,0)); m.c('cord',0,36,0,1,12,1,'white')
m.bone('body','cord',(0,36,0))
for y,h,w,c in [(32,4,8,'lilac'),(27,5,14,'cream'),(17,10,18,'white'),(9,8,15,'cream'),(4,5,9,'lilac')]: m.c('body',0,y,0,w,h,w,c)
for y in(14,23): m.c('body',0,y,0,18.6,1,18.6,'linen')
m.c('body',0,19,-9.4,4,6,.6,'glow_red')
sp(m,'pulse',1.6,{'body':S((0,(1,1,1)),(.4,(1.06,.97,1.06)),(.8,(1,1,1)),(1.6,(1,1,1))),'cord':R((0,(0,0,3)),(.8,(0,0,-3)),(1.6,(0,0,3)))},True)
sp(m,'hurt',.4,{'cord':R((0,(0,0,0)),(.15,(10,0,12)),(.4,(0,0,0)))})
sp(m,'break',1.0,{'body':S((0,(1,1,1)),(.5,(1.35,.8,1.35)),(1,(0,0,0)))})
m=new('fios_de_controle','Fios de controle (marionetes)','mundo')
m.bone('bar','root',(0,80,0)); m.c('bar',0,80,0,34,2,3,'darkwood'); m.c('bar',0,80,0,3,2,20,'darkwood')
for i,(x,z) in enumerate([(-16,0),(16,0),(0,-9),(0,9)]):
    n=f'string_{i+1}'; m.bone(n,'bar',(x,80,z)); m.c(n,x,32,z,.5,48,.5,'glow_white')
sp(m,'sway',2,{'bar':R((0,(0,0,-6)),(.5,(5,0,0)),(1,(0,0,6)),(1.5,(-5,0,0)),(2,(0,0,-6)))},True)
for i in range(1,5): sp(m,f'cut_{i}',.5,{f'string_{i}':S((0,(1,1,1)),(.5,(1,0,1)))})
m=new('ancora_de_seda','Ponta da Linha de Seda','projeteis')
m.bone('body','root',(0,3,0)); m.c('body',0,1.5,0,3,3,3,'white'); m.c('body',0,2.5,3,1,1,4,'white'); m.c('body',0,2,-2.4,2,2,2,'silver')
sp(m,'fly',.4,{'body':R((0,(0,0,0)),(.4,(0,0,360)))},True)
