from lib import *
import lib, math
LANG={}; ITEMSHOTS=[]; BLOCKSHOTS=[]
SWN=['wood','darkwood','iron','silver','darkiron','gold','red','darkred','thread','cream','linen','amber','green','blue','navy','lilac','wine','black','white','porcelain','leather','stuffing','glow_amber','glow_red','glow_white','glow_green','glow_blue','moss','pink','stripe_red','stripe_blue','patch']
mat('rust','8a4b2a','metal'); SWN.append('rust')
def palette(name):
    a=np.zeros((32,48,4),np.uint8) if False else np.zeros((32,32,4),np.uint8)
    used={}
    return a,used
def E(x,y,z,w,h,d,m,rot=None):  # centrado em x,z (8 = meio)
    return {'o':(x-w/2,y,z-d/2),'s':(w,h,d),'m':m,'r':rot}
def item3d(name,title,elems,handheld=True,extra=None,gui_rot=-45,shot=True,lang=True):
    mats=list(dict.fromkeys(e['m'] for e in elems)); assert len(mats)<=64
    tex=np.zeros((32,32,4),np.uint8); uv={}
    for i,m in enumerate(mats):
        px,py=(i%8)*4,(i//8)*4
        tex[py:py+4,px:px+4]=paint(m,4,4,zlib.crc32((name+m).encode()),seam=False); uv[m]=[px/2,py/2,px/2+2,py/2+2]
    wi(f'assets/{NS}/textures/item/{name}.png',tex)
    els=[]
    for e in elems:
        o=e['o']; to=[round(o[i]+e['s'][i],3) for i in range(3)]; fr=[round(v,3) for v in o]
        assert all(-16<=v<=32 for v in fr+to),(name,fr,to)
        j={'from':fr,'to':to,'faces':{f:{'uv':uv[e['m']],'texture':'#t'} for f in ['north','south','east','west','up','down']}}
        if e['r']:
            axis,ang=e['r']; assert ang in(-45,-22.5,22.5,45)
            j['rotation']={'angle':ang,'axis':axis,'origin':[round((fr[i]+to[i])/2,3) for i in range(3)]}
        els.append(j)
    ys=[v for e in els for v in (e['from'][1],e['to'][1])]; xs=[v for e in els for v in (e['from'][0],e['to'][0])]
    lo,hi=min(ys),max(ys); L=max(hi-lo,max(xs)-min(xs)); d=(lo+hi)/2-8
    s=round(min(1.0,20/L),3); k=math.radians(-gui_rot); t=[round(-d*math.sin(k)*s,2),round(-d*math.cos(k)*s,2),0]
    disp={'thirdperson_righthand':{'rotation':[0,0,0],'translation':[0,3,1],'scale':[.8]*3},
          'thirdperson_lefthand':{'rotation':[0,0,0],'translation':[0,3,1],'scale':[.8]*3},
          'firstperson_righthand':{'rotation':[0,-90,18],'translation':[1.1,3.2,1.1],'scale':[.62]*3},
          'firstperson_lefthand':{'rotation':[0,90,-18],'translation':[1.1,3.2,1.1],'scale':[.62]*3},
          'gui':{'rotation':[0,0,gui_rot],'translation':t,'scale':[s]*3},
          'ground':{'rotation':[0,0,0],'translation':[0,3,0],'scale':[.45]*3},
          'fixed':{'rotation':[0,180,gui_rot],'translation':[-t[0],t[1],0],'scale':[s]*3}}
    model={'textures':{'t':f'{NS}:item/{name}','particle':f'{NS}:item/{name}'},'elements':els,'display':disp,'gui_light':'front'}
    if extra: model.update(extra)
    wj(f'assets/{NS}/models/item/{name}.json',model)
    if lang: LANG[f'item.{NS}.{name}']=title
    if shot: ITEMSHOTS.append((title,render_json(els,{'t':tex},yaw=205,pitch=-8,roll=gui_rot)))

def render_json(els,texs,yaw=30,pitch=-28,roll=0,size=200):
    quads=[]
    for e in els:
        O=np.array(e['from'],float); End=np.array(e['to'],float)
        for f,corn in boxfaces(O,End).items():
            if f not in e['faces']: continue
            fc=e['faces'][f]; tx=texs[fc['texture'][1:]]
            P3=np.array(corn,float)
            if 'rotation' in e:
                r=e['rotation']; a=r['angle']; rv={'x':(a,0,0),'y':(0,a,0),'z':(0,0,a)}[r['axis']]; pv=np.array(r['origin'])
                P3=(rmat(rv)@(P3-pv).T).T+pv
            if roll: P3=(rmat((0,0,roll))@(P3-8).T).T+8
            u=fc.get('uv',[0,0,16,16]); k=np.array([tx.shape[1],tx.shape[0]])/16
            u0,v0,u1,v1=u[0]*k[0],u[1]*k[1],u[2]*k[0]-.01,u[3]*k[1]-.01
            quads.append((P3,[(u0,v0),(u1,v0),(u1,v1),(u0,v1)],tx[:16] if tx.shape[0]>tx.shape[1] else tx,SH[f]))
    return raster(quads,size=size,yaw=yaw,pitch=pitch)

# ============ armas e ferramentas 3D ============
def needle(m1,m2,extra):
    return [E(8,0,8,1.6,3,1.6,m2),E(8,3,8,1,18,1,m1),E(8,21,8,.6,3,.6,m1),E(8,-4,8,3,1,1,m1),E(6.9,-3,8,1,3,1,m1),E(9.1,-3,8,1,3,1,m1),E(8,0,8,3,1,1,m1)]+extra
item3d('agulha_enferrujada','Agulha Enferrujada',needle('rust','darkwood',[E(8,-2.4,8,.5,4,.5,'thread'),E(9.6,-6,8,.5,3.6,.5,'thread',('z',22.5)),E(8,9,8,1.3,1.4,1.3,'darkiron')]))
item3d('agulha_espada','Agulha-Espada',needle('silver','leather',[E(8,3,8,6,1.2,2,'gold'),E(5,3.2,8,1.6,1.6,1.6,'thread'),E(11,3.2,8,1.6,1.6,1.6,'thread'),E(8,5,8,.3,14,1.3,'white'),E(10,-6,8,.6,5,.6,'thread',('z',45))]))
item3d('martelo_de_dedal','Martelo de Dedal',[E(8,-4,8,2,17,2,'wood'),E(8,-4,8,2.6,2,2.6,'leather'),E(8,0,8,2.3,1,2.3,'thread'),E(8,2,8,2.3,1,2.3,'thread'),
   E(8,12,8,11,7,7,'iron'),E(1.8,11.6,8,1.6,7.8,7.8,'silver'),E(14.2,11.6,8,1.6,7.8,7.8,'silver'),E(8,19,8,9,1,5,'silver')]+[E(x,y,4.3,1,1,.5,'darkiron') for x in(5,7,9,11) for y in(13.5,16)]+[E(x,y,11.7,1,1,.5,'darkiron') for x in(5,7,9,11) for y in(13.5,16)])
item3d('chicote_de_linha','Chicote de Linha',[E(8,-3,8,2.4,8,2.4,'leather'),E(8,5,8,3,1.2,3,'gold'),E(8,6,8,1.4,6,1.4,'thread'),E(9.6,11,8,1.3,5,1.3,'thread',('z',-45)),E(12,14.4,8,1.1,4,1.1,'thread'),E(10.6,17.8,8,1,5,1,'thread',('z',45)),E(8,20.4,8,.9,3,.9,'thread'),E(5.8,20,8,.8,5,.8,'thread',('z',-45)),E(3.8,17.6,8,1.8,1.8,1.8,'silver')])
item3d('estilingue_de_botoes','Estilingue de Botões',[E(8,-3,8,2.4,11,2.4,'wood'),E(8,-3,8,3,2,3,'leather'),E(8,7,8,9,2.4,2.4,'wood'),E(4.2,9,8,2.2,8,2.2,'wood'),E(11.8,9,8,2.2,8,2.2,'wood'),E(4.2,15,8,2.8,1.2,2.8,'thread'),E(11.8,15,8,2.8,1.2,2.8,'thread'),
   E(6,13,9.6,.6,4,.6,'black',('z',45)),E(10,13,9.6,.6,4,.6,'black',('z',-45)),E(8,10.6,9.6,3.6,3.6,1.2,'blue'),E(7.2,11.6,10.4,.8,.8,.4,'cream'),E(8.8,12.4,10.4,.8,.8,.4,'cream')])
def bow(name,pull,lang=True,shot=True,extra=None):
    off=[0,1.2,2.6,4][pull]
    els=[E(8,5,8,2.6,6,2.6,'leather'),E(8,4,8,3,1,3,'gold'),E(8,11,8,3,1,3,'gold'),E(8.9,12,8,1.6,6,1.6,'silver',('z',-22.5)),E(8.9,-2,8,1.6,6,1.6,'silver',('z',22.5)),E(11,17,8,1.4,5,1.4,'silver',('z',-45)),E(11,-6,8,1.4,5,1.4,'silver',('z',45)),
         E(12.6,20.4,8,2.2,2.2,2.2,'glow_red'),E(12.6,-6.6,8,2.2,2.2,2.2,'glow_amber')]
    x=12.6+off
    els+= [E(x,-5,8,.35,26,.35,'white')]
    if pull: els+=[E(x-6,7.7,8,12,.6,.6,'silver'),E(x-12.2,7.3,8,1.4,1.4,1.4,'glow_red')]
    item3d(name,'Arco de Alfinetes',els,extra=extra,gui_rot=-45,lang=lang,shot=shot)
for i in(1,2,3): bow(f'arco_de_alfinetes_puxando_{i-1}',i,lang=False,shot=False)
bow('arco_de_alfinetes',0,extra={'overrides':[{'predicate':{'pulling':1},'model':f'{NS}:item/arco_de_alfinetes_puxando_0'},{'predicate':{'pulling':1,'pull':.65},'model':f'{NS}:item/arco_de_alfinetes_puxando_1'},{'predicate':{'pulling':1,'pull':.9},'model':f'{NS}:item/arco_de_alfinetes_puxando_2'}]})
def disc(y,r,z,d,m):
    return [E(8,y-r,z,r*1.2,r*2,d,m),E(8,y-r*.6,z,r*2,r*1.2,d,m),E(8,y-r*.83,z,r*1.66,r*1.66,d*.98,m)]
item3d('ioio_de_carretel','Ioiô de Carretel',disc(8,6,5.6,2,'red')+disc(8,6,10.4,2,'blue')+disc(8,3,8,3,'wood')+[E(8,7,4.4,2,2,.6,'gold'),E(8,7,11.6,2,2,.6,'gold'),E(8,11,8,.4,12,.4,'white'),E(8,22.6,8,2.4,.8,.8,'white')],gui_rot=-22.5)
item3d('cajado_de_caixinha','Cajado de Caixinha de Música',[E(8,-8,8,1.8,24,1.8,'darkwood'),E(8,-8,8,2.6,1.6,2.6,'gold'),E(8,15,8,3,1.2,3,'gold'),E(8,16,8,8,6,6,'wine'),E(8,22,8,8.6,1.2,6.6,'gold'),E(8,17.4,4.8,3,3,.5,'glow_amber'),
   E(12.8,18.6,8,1.6,.8,.8,'silver'),E(13.8,17,8,.8,3.6,.8,'silver'),E(8,23,8,1,3,1,'silver'),E(8,25.6,8,2.6,2.6,1,'porcelain'),E(8,28.2,8,1.6,1.6,1.6,'glow_white')])
item3d('tesoura_do_destino','Tesoura do Destino',[E(10.2,7,8,2,19,.9,'silver',('z',-22.5)),E(5.8,7,8.9,2,19,.9,'silver',('z',22.5)),E(8,8.6,8.4,2.2,2.2,2.6,'gold'),E(8,9.2,6.8,1,1,.6,'glow_red'),
   E(5.6,3,8,1.6,7,1.4,'gold',('z',-22.5)),E(10.4,3,8.9,1.6,7,1.4,'gold',('z',22.5))]+[e for cx,z in((3.6,8),(12.4,8.9)) for e in (E(cx,3,z,5,1.4,1.4,'gold'),E(cx,-3,z,5,1.4,1.4,'gold'),E(cx-2.3,-1.6,z,1.4,4.6,1.4,'gold'),E(cx+2.3,-1.6,z,1.4,4.6,1.4,'gold'))],gui_rot=-45)
item3d('carretel_gancho','Carretel-Gancho',[E(8,-2,8,2.6,7,2.6,'leather'),E(8,5,8,9,1.6,9,'wood'),E(8,6.6,8,6.4,6,6.4,'thread'),E(8,12.6,8,9,1.6,9,'wood'),E(8,14,8,1.6,7,1.6,'silver'),E(8,20,8,7,1.4,1.4,'silver'),E(4.4,17.4,8,1.4,3.4,1.4,'silver'),E(11.6,17.4,8,1.4,3.4,1.4,'silver'),E(8,21,8,1.6,2.4,1.6,'silver')])
item3d('lampiao_de_retalhos','Lampião de Retalhos',[E(8,0,8,9,1.6,9,'darkiron'),E(8,1.6,8,6,8,6,'glow_amber'),E(8,9.6,8,9,1.6,9,'darkiron'),E(8,11.2,8,6,1.6,6,'patch')]+[E(x,1.6,z,1.2,8,1.2,'patch') for x in(4.4,11.6) for z in(4.4,11.6)]+[E(5.6,12.8,8,.8,3,.8,'silver'),E(10.4,12.8,8,.8,3,.8,'silver'),E(8,15.4,8,5.6,.8,.8,'silver')],gui_rot=0)
item3d('dedal_encolhedor','Dedal Encolhedor',[E(8,1,8,9,2,9,'gold'),E(8,3,8,8,7,8,'silver'),E(8,10,8,7,2,7,'silver'),E(8,12,8,5,1.4,5,'iron')]+[E(x,y,3.8,1,1,.4,'darkiron') for x in(5.5,8,10.5) for y in(4.5,6.8,9)],handheld=False,gui_rot=0)
item3d('casulo_pulsante','Casulo Pulsante',[E(8,1,8,5,2,5,'lilac'),E(8,3,8,8,4,8,'cream'),E(8,7,8,9,4,9,'white'),E(8,11,8,7,3,7,'cream'),E(8,14,8,4,2,4,'lilac'),E(8,16,8,.6,4,.6,'white'),E(8,8,3.4,2,3,.4,'glow_red'),E(8,6,8,9.4,.8,9.4,'linen'),E(8,11,8,9.4,.8,9.4,'linen')],gui_rot=-22.5)

# ============ icones 2D ============
from PIL import Image, ImageDraw
def icon(name,title,draw,lang=True,handheld=False):
    im=Image.new('RGBA',(16,16),(0,0,0,0)); d=ImageDraw.Draw(im); draw(d)
    a=np.array(im); solid=a[...,3]>0; edge=np.zeros_like(solid)
    for dy,dx in((1,0),(-1,0),(0,1),(0,-1)): edge|=np.roll(solid,(dy,dx),(0,1))
    out=a.copy(); out[edge&~solid]=(34,22,30,255)
    rng=np.random.default_rng(zlib.crc32(name.encode())); n=rng.integers(-9,10,(16,16))
    out[...,:3][solid]=np.clip(out[...,:3][solid].astype(int)+n[solid][:,None],0,255)
    wi(f'assets/{NS}/textures/item/{name}.png',out)
    wj(f'assets/{NS}/models/item/{name}.json',{'parent':'minecraft:item/'+('handheld' if handheld else 'generated'),'textures':{'layer0':f'{NS}:item/{name}'}})
    if lang: LANG[f'item.{NS}.{name}']=title
    ITEMSHOTS.append((title,Image.alpha_composite(Image.new('RGBA',(16,16),(38,30,40,255)),Image.fromarray(out)).resize((200,200),Image.NEAREST).convert('RGB')))
def button(c1,c2,mark=None):
    def f(d):
        d.ellipse((2,2,13,13),fill=c1); d.ellipse((4,4,11,11),fill=c2)
        for p in((6,6),(9,6),(6,9),(9,9)): d.point(p,fill='#22141c')
        if mark: d.line((6,6,9,9),fill=mark); d.line((9,6,6,9),fill=mark)
    return f
icon('botao_de_retorno','Botão de Retorno',button('#a9742a','#e7bd62','#c0303a'))
icon('botao_da_visao','Botão da Visão',button('#2a4a6a','#5fb0e0','#eefcff'))
icon('botao_do_silencio','Botão do Silêncio',button('#35502f','#6f9a58'))
icon('botao_do_salto','Botão do Salto',button('#7a2030','#d0505a','#ffd0a0'))
icon('botao_raro','Botão Raro',button('#8a6ab0','#e9d8ff','#d9b348'))
def diary(d):
    d.rectangle((3,2,12,13),fill='#7a2a38'); d.rectangle((4,13,12,14),fill='#efe3c6'); d.line((3,2,3,13),fill='#4a1822'); d.ellipse((6,5,9,8),fill='#d9b348'); d.line((11,2,11,15),fill='#e05060')
    for y in(3,6,9,12): d.point((5,y),fill='#efe3c6')
icon('diario_da_costureira','Diário da Costureira',diary)
def spool(c):
    def f(d):
        d.rectangle((3,2,12,3),fill='#a9743a'); d.rectangle((3,12,12,13),fill='#8a5a2a'); d.rectangle((5,4,10,11),fill=c)
        for y in(5,7,9): d.line((5,y,10,y+1),fill='#f4ecec')
        d.line((10,8,14,14),fill=c)
    return f
icon('linha_de_seda','Linha de Seda',spool('#d8d2f0'))
def fio(c,core):
    def f(d):
        d.arc((2,2,13,13),20,340,fill=c,width=2); d.arc((5,5,11,11),180,90,fill=c); d.rectangle((7,7,9,9),fill=core); d.line((12,11,15,15),fill=c)
    return f
icon('fio_mestre_traca','Fio-Mestre da Rainha',fio('#b89ad8','#fff0a0'))
icon('fio_mestre_mola','Fio-Mestre do Palhaço',fio('#e05a50','#8ad8ff'))
icon('fio_mestre_urso','Fio-Mestre do Urso-Mãe',fio('#d9a441','#a8ff9a'))
def wings(d):
    for s in(0,1):
        P=lambda pts:[(15-x if s else x,y) for x,y in pts]
        d.polygon(P([(7,4),(1,1),(1,8),(7,9)]),fill='#d99a3a'); d.polygon(P([(7,9),(2,10),(3,14),(7,12)]),fill='#3f5f8f'); d.point(P([(3,4)])[0],fill='#a8323a'); d.line(P([(2,3),(6,7)]),fill='#efe3c6')
    d.rectangle((7,3,8,13),fill='#4a3a3a')
icon('asas_de_retalho','Asas de Retalho',wings)
def boots(d):
    for x in(1,9):
        d.rectangle((x+1,2,x+4,7),fill='#b02a2a'); d.rectangle((x,6,x+5,8),fill='#8a1a20')
        for y in(9,11,13): d.line((x+1,y,x+4,y+1),fill='#c9cfdd')
icon('botas_de_mola','Botas de Mola',boots)
def mirror(d):
    d.ellipse((3,0,12,10),fill='#d9b348'); d.ellipse((5,2,10,8),fill='#bfe0f0'); d.line((6,3,7,3),fill='#ffffff'); d.rectangle((7,11,8,15),fill='#8a5a32')
icon('espelho_de_bolso','Espelho de Bolso',mirror,handheld=True)
def toy(d):
    d.ellipse((5,1,11,7),fill='#c96f86'); d.rectangle((6,8,10,12),fill='#3f5f8f'); d.line((6,9,3,11),fill='#e3c7a1'); d.line((10,9,13,11),fill='#e3c7a1'); d.line((7,13,6,15),fill='#e3c7a1'); d.line((9,13,10,15),fill='#e3c7a1'); d.point((7,4),fill='#22141c'); d.point((9,4),fill='#22141c')
icon('brinquedo_velho','Brinquedo Velho',toy)
def lure(d):
    d.line((8,0,8,5),fill='#efe3c6'); d.ellipse((4,5,11,13),fill='#ffd060'); d.ellipse((6,7,9,10),fill='#fff6c0'); d.line((2,9,4,9),fill='#ffd060'); d.line((11,9,13,9),fill='#ffd060')
icon('isca_luminosa','Isca Luminosa',lure)
def oil(d):
    d.rectangle((6,1,9,3),fill='#8a5a32'); d.rectangle((4,5,11,14),fill='#8fb8c0'); d.rectangle((4,8,11,14),fill='#d9902a'); d.rectangle((6,3,9,5),fill='#8fb8c0')
icon('oleo_de_lampiao','Óleo de Lampião',oil)
def pin(d):
    d.line((3,13,11,5),fill='#c9cfdd'); d.ellipse((10,2,14,6),fill='#d0404a'); d.point((11,3),fill='#ffffff')
icon('alfinete','Alfinete',pin)
def lint(d):
    for x,y,r in((5,9,3),(9,7,3),(10,11,2),(7,5,2)): d.ellipse((x-r,y-r,x+r,y+r),fill='#d8d0c4')
icon('fiapo','Fiapo',lint)

# ============ armaduras ============
SETS=[('retalhos','Retalhos','patch','thread'),('novelo','Novelo','moss','green'),('botoes','Botões','blue','gold'),('enchimento','Enchimento','stuffing','lilac'),('dedal_de_ferro','Dedal de Ferro','iron','silver'),('costureira','Costureira','wine','gold')]
PIECE={'capacete':('Capuz',[(4,4,11,7),(3,6,5,12),(10,6,12,12)]),'peitoral':('Colete',[(2,3,5,7),(10,3,13,7),(5,3,10,13)]),'calca':('Calça',[(4,2,11,5),(4,6,6,14),(9,6,11,14)]),'botas':('Botas',[(3,7,6,13),(2,11,6,13),(9,7,12,13),(9,11,13,13)])}
def layer(m,m2,key,legs):
    a=np.zeros((32,64,4),np.uint8)
    def part(u,v,w,h,d,rows=None,skip=()):
        for f,(x,y,fw,fh) in faces(u,v,w,h,d).items():
            if f in skip: continue
            t=paint(m,fw,fh,zlib.crc32(f'{key}{u}{v}{f}'.encode()))
            if f not in('up','down') and rows:
                t[:rows[0]]=0; t[rows[1]:]=0
                if rows[1]-rows[0]>1: t[rows[0]]=paint(m2,fw,1,3,seam=False)[0]
            a[y:y+fh,x:x+fw]=t
    if not legs:
        part(0,0,8,8,8,skip=('down',)); a[11:16,9:15]=0
        a[9,8:16]=paint(m2,8,1,5,seam=False)[0]
        part(16,16,8,12,4); part(40,16,4,12,4,rows=(0,6),skip=('down',)); part(0,16,4,12,4,rows=(7,12),skip=('up',))
    else:
        part(16,16,8,12,4,rows=(8,12),skip=('up','down')); part(0,16,4,12,4,rows=(0,9),skip=('down',))
    return a
for sid,sname,m,m2 in SETS:
    wi(f'assets/{NS}/textures/models/armor/{sid}_layer_1.png',layer(m,m2,sid+'1',False))
    wi(f'assets/{NS}/textures/models/armor/{sid}_layer_2.png',layer(m,m2,sid+'2',True))
    for pid,(pname,rects) in PIECE.items():
        c=M[m][0]; c2=M[m2][0]
        def f(d,rects=rects,c=c,c2=c2,m=m):
            for i,r in enumerate(rects): d.rectangle(r,fill='#'+c)
            x0,y0,x1,y1=rects[0]; d.line((x0,y0+1,x1,y0+1),fill='#'+c2)
            if m=='patch':
                for i,r in enumerate(rects):
                    x0,y0,x1,y1=r; d.rectangle((x0,y1-2,min(x0+1,x1),y1),fill=['#a8323a','#3f5f8f','#7a8f3a'][i%3])
        icon(f'{pid}_{sid}',f'{pname} de {sname}',f)

# ============ blocos ============
def T(name,a,frames=None):
    wi(f'assets/{NS}/textures/block/{name}.png',a); return name
TEX={}
def tx(name,m,kind='plain',seed=None,m2='thread'):
    rng=np.random.default_rng(zlib.crc32(name.encode()))
    a=paint(m,16,16,zlib.crc32(name.encode()),seam=False).astype(int)
    yy,xx=np.mgrid[0:16,0:16]
    def put(mask,col): a[mask,:3]=rgb(M[col][0]).astype(int)
    if kind=='patch4':
        cols={'retalho_ambar':['d99a3a','c4742c','e3b45a','a8603a'],'retalho_creme':['efe3c6','d8c3a0','e8d0b0','c9b08a']}.get(name,['d99a3a','7a8f3a','a8323a','3f5f8f'])
        for k,(oy,ox) in enumerate([(0,0),(0,8),(8,0),(8,8)]):
            a[oy:oy+8,ox:ox+8,:3]=rgb(cols[k]).astype(int)+rng.integers(-7,8,(8,8,1))+((xx[:8,:8]+yy[:8,:8])%2*6)[...,None]
        a[(yy%8==0)|(xx%8==0),:3]=(a[(yy%8==0)|(xx%8==0),:3]*.6).astype(int)
        put(((yy==1)|(yy==9))&(xx%3==1),'cream'); put(((xx==1)|(xx==9))&(yy%3==1),'cream')
    elif kind=='stitch':
        a[7:9,:,:3]=(a[7:9,:,:3]*.55).astype(int)
        for i in range(0,16,4):
            for k in range(3): put((yy==6+k)&(xx==i+k),m2); put((yy==8-k+1)&(xx==i+k),m2)
    elif kind=='tuft':
        for _ in range(14):
            cx,cy=rng.integers(16,size=2); d=((xx-cx+8)%16-8)**2+((yy-cy+8)%16-8)**2
            a[d<5,:3]+=14; a[(d>=5)&(d<9),:3]-=10
    elif kind=='yarn':
        for i in range(16): a[(xx+yy//2+i*0)%4==0,:3]-=3
        band=((yy+(xx//3))%4)==0; a[band,:3]=(a[band,:3]*.68).astype(int); a[((yy+(xx//3))%4)==2,:3]+=16
    elif kind=='rings':
        r=np.maximum(abs(xx-7.5),abs(yy-7.5)).astype(int); a[r%3==1,:3]=(a[r%3==1,:3]*.65).astype(int); a[r<1.5,:3]=rgb(M['darkwood'][0]).astype(int)
    elif kind=='buttons':
        a[...,:3]=(a[...,:3]*.5).astype(int)
        for i,(cx,cy) in enumerate([(3,3),(11,2),(7,8),(14,9),(2,12),(10,14),(15,15)]):
            col=['red','amber','blue','cream','green','lilac','navy'][(i+rng.integers(7))%7]
            dx=(xx-cx+8)%16-8; dy=(yy-cy+8)%16-8; d=dx*dx+dy*dy
            put(d<=13,col); a[(d>8)&(d<=13),:3]=(a[(d>8)&(d<=13),:3]*.72).astype(int)
            put(((dx==-1)|(dx==1))&(dy==0),'black')
    elif kind=='bricks':
        a[(yy%5==0),:3]=(a[(yy%5==0),:3]*.55).astype(int); a[((xx+((yy//5)%2)*4)%8==0),:3]=(a[((xx+((yy//5)%2)*4)%8==0),:3]*.6).astype(int); a[(yy%5==2)&(xx%3==1),:3]-=30
    elif kind=='wet':
        for _ in range(7):
            cx,cy=rng.integers(16,size=2); d=((xx-cx+8)%16-8)**2+((yy-cy+8)%16-8)**2; a[d<10,:3]=(a[d<10,:3]*.78).astype(int); a[d<1,:3]+=60
    a[...,:3]=np.clip(a[...,:3],0,255); a[...,3]=255
    T(name,a.astype(np.uint8)); TEX[name]=a.astype(np.uint8); return name
def sprite(name,draw):
    im=Image.new('RGBA',(16,16),(0,0,0,0)); draw(ImageDraw.Draw(im),np.random.default_rng(zlib.crc32(name.encode())))
    a=np.array(im); T(name,a); TEX[name]=a; return name
FACES=['north','south','east','west','up','down']
def cube_els(tex):
    return [{'from':[0,0,0],'to':[16,16,16],'faces':{f:{'texture':'#'+tex.get(f,'side')} for f in FACES}}]
def block(name,title,model,refs,els,state=None,item=None,shot=True):
    wj(f'assets/{NS}/models/block/{name}.json',model)
    wj(f'assets/{NS}/blockstates/{name}.json',state or {'variants':{'':{'model':f'{NS}:block/{name}'}}})
    wj(f'assets/{NS}/models/item/{name}.json',item or {'parent':f'{NS}:block/{name}'})
    LANG[f'block.{NS}.{name}']=title
    if shot: BLOCKSHOTS.append((title,render_json(els,{k:TEX[v] for k,v in refs.items()},yaw=215,pitch=-28)))
R_=lambda t:f'{NS}:block/{t}'
def simple(name,title,m,kind='plain'):
    tx(name,m,kind); els=cube_els({f:'all' for f in FACES})
    block(name,title,{'parent':'minecraft:block/cube_all','textures':{'all':R_(name)}},{'all':name},els)
def column(name,title,side,end,axis=True):
    els=cube_els({'up':'end','down':'end','north':'side','south':'side','east':'side','west':'side'})
    st={'variants':{'axis=y':{'model':R_(name)},'axis=z':{'model':R_(name),'x':90},'axis=x':{'model':R_(name),'x':90,'y':90}}} if axis else None
    block(name,title,{'parent':'minecraft:block/cube_column','textures':{'side':R_(side),'end':R_(end)}},{'side':side,'end':end},els,st)
def cross(name,title,draw):
    sprite(name,draw)
    els=[{'from':[0.8,0,8],'to':[15.2,16,8],'rotation':{'origin':[8,8,8],'axis':'y','angle':a},'faces':{f:{'uv':[0,0,16,16],'texture':'#cross'} for f in('north','south')}} for a in(45,-45)]
    block(name,title,{'parent':'minecraft:block/cross','render_type':'minecraft:cutout','textures':{'cross':R_(name)}},{'cross':name},els,
          item={'parent':'minecraft:item/generated','textures':{'layer0':R_(name)}})
def custom(name,title,texs,boxes,light_off=None,state=None,render=None):
    els=[{'from':[b[0],b[1],b[2]],'to':[b[3],b[4],b[5]],'faces':{f:{'texture':'#'+b[6]} for f in FACES}} for b in boxes]
    for e in els:
        f0,t0=e['from'],e['to']; assert all(-16<=v<=32 for v in f0+t0)
        for f,fc in e['faces'].items():
            u={'north':(0,2),'south':(0,2),'east':(2,0),'west':(2,0),'up':(0,0),'down':(0,0)}
            ax=(0,1) if f in('north','south') else (2,1) if f in('east','west') else (0,2)
            uv=[]
            for k in ax: 
                lo=max(0,min(15,f0[k])); uv.append((lo,max(lo+1,min(16,t0[k]))))
            (a0,a1),(b0,b1)=uv
            fc['uv']=[a0,16-b1,a1,16-b0] if ax[1]==1 else [a0,b0,a1,b1]
    mdl={'textures':{**{k:R_(v) for k,v in texs.items()},'particle':R_(list(texs.values())[0])},'elements':els,'parent':'minecraft:block/block'}
    if render: mdl['render_type']=render
    block(name,title,mdl,texs,els,state)
    return els
# texturas auxiliares
for n,m,k in [('metal_escuro','darkiron','plain'),('metal_prata','silver','plain'),('luz_ambar','glow_amber','plain'),('luz_apagada','darkgray','plain'),('madeira_clara','wood','rings'),('fio_vermelho_tex','thread','yarn'),('cabeca_vermelha','red','tuft'),('pano_vinho','wine','plain'),('pano_dourado','gold','plain')]: tx(n,m,k)
# Campos de Retalho
simple('retalho_ambar','Bloco de Retalhos Âmbar','amber','patch4'); simple('retalho_creme','Bloco de Retalhos Creme','cream','patch4')
simple('bloco_costurado','Terra Costurada','brown','stitch'); simple('enchimento','Bloco de Enchimento','stuffing','tuft'); simple('la_magica','Lã Mágica','glow_blue','yarn')
def lantern(name,title,glow):
    boxes=[(4,0,4,12,2,12,'m'),(5,2,5,11,9,11,'g'),(4,9,4,12,11,12,'m'),(5,11,5,11,13,11,'s'),(6,13,6,10,14,10,'m')]+[(x,2,z,x+1,9,z+1,'m') for x in(4,11) for z in(4,11)]
    custom(name,title,{'m':'metal_escuro','g':glow,'s':'metal_prata'},boxes)
lantern('lanterna_de_dedal','Lanterna de Dedal','luz_ambar'); lantern('lanterna_de_dedal_apagada','Lanterna de Dedal Apagada','luz_apagada')
custom('botoes_soltos','Botões Soltos',{'a':'cabeca_vermelha','b':'pano_dourado','c':'madeira_clara'},[(2,0,3,6,1,7,'a'),(9,0,2,13,1,6,'b'),(6,0,9,11,1.5,14,'c'),(12,0,10,15,1,13,'a')])
def thread_on_floor(d,rng):
    d.line((8,0,8,4),fill=(192,48,58,255),width=2); d.line((8,4,6,8),fill=(192,48,58,255),width=2); d.line((6,8,9,12),fill=(192,48,58,255),width=2); d.line((9,12,8,15),fill=(192,48,58,255),width=2)
sprite('fio_solto',thread_on_floor)
els=[{'from':[0,.25,0],'to':[16,.25,16],'faces':{'up':{'uv':[0,0,16,16],'texture':'#t'},'down':{'uv':[0,16,16,0],'texture':'#t'}}}]
block('fio_solto','Fio Solto',{'render_type':'minecraft:cutout','ambientocclusion':False,'textures':{'t':R_('fio_solto'),'particle':R_('fio_solto')},'elements':els},{'t':'fio_solto'},els,
      {'variants':{f'facing={f}':({'model':R_('fio_solto'),**({'y':y} if y else {})}) for f,y in [('north',0),('east',90),('south',180),('west',270)]}},
      {'parent':'minecraft:item/generated','textures':{'layer0':R_('fio_solto')}})
# Floresta de Novelos
tx('tronco_de_novelo','moss','yarn'); tx('tronco_de_novelo_topo','moss','rings'); column('tronco_de_novelo','Tronco de Novelo','tronco_de_novelo','tronco_de_novelo_topo')
def leaves(d,rng):
    for i in range(34):
        x,y=rng.integers(16),rng.integers(16); c=[(93,122,63),(63,90,53),(122,150,80)][rng.integers(3)]
        d.line((x,y,x+rng.integers(-4,5),y+rng.integers(-4,5)),fill=c+(255,),width=1+int(i%3==0))
sprite('folhagem_de_linha',leaves)
block('folhagem_de_linha','Folhagem de Linha',{'parent':'minecraft:block/cube_all','render_type':'minecraft:cutout','textures':{'all':R_('folhagem_de_linha')}},{'all':'folhagem_de_linha'},cube_els({f:'all' for f in FACES}))
tx('feltro_musgo_topo','moss','tuft'); tx('feltro_musgo_lado','brown','stitch',m2='green'); tx('terra_de_retalho','brown','tuft')
a=TEX['terra_de_retalho'].copy(); a[:4]=TEX['feltro_musgo_topo'][:4]; a[4,::2]=TEX['feltro_musgo_topo'][4,::2]; T('feltro_musgo_lado',a); TEX['feltro_musgo_lado']=a
block('feltro_musgo','Feltro Musgoso',{'parent':'minecraft:block/cube_bottom_top','textures':{'top':R_('feltro_musgo_topo'),'side':R_('feltro_musgo_lado'),'bottom':R_('terra_de_retalho')}},
      {'top':'feltro_musgo_topo','side':'feltro_musgo_lado','bottom':'terra_de_retalho'},cube_els({'up':'top','down':'bottom','north':'side','south':'side','east':'side','west':'side'}))
def web(d,rng):
    for p in [(0,0,15,15),(15,0,0,15),(8,0,8,15),(0,8,15,8)]: d.line(p,fill=(225,218,232,255))
    for r in(3,6): d.polygon([(8,8-r),(8+r,8),(8,8+r),(8-r,8)],outline=(200,190,212,255))
cross('teia_de_linha','Teia de Linha',web)
def shroom(d,rng):
    for x,h in((4,6),(8,11),(12,8)):
        d.line((x,15,x,15-h),fill=(200,206,220,255)); d.ellipse((x-2,13-h,x+2,17-h),fill=(208,64,74,255)); d.point((x-1,14-h),fill=(255,230,200,255))
cross('fungo_de_alfinete','Fungo de Alfinete',shroom)
def glowthread(d,rng):
    for x in(3,7,11,13):
        y=15; px=x
        for k in range(rng.integers(6,15)):
            px+=int(rng.integers(-1,2)); d.point((px,y-k),fill=(168,255,154,255))
        d.point((px,y-k-1),fill=(240,255,225,255))
cross('fio_luminoso','Fio Luminoso',glowthread)
def tuft(d,rng):
    for i in range(11):
        x=rng.integers(3,13); d.line((8,15,x+rng.integers(-2,3),rng.integers(4,11)),fill=[(122,150,80,255),(93,122,63,255),(216,180,90,255)][rng.integers(3)])
cross('tufo_de_linha','Tufo de Linha',tuft)
tx('casulo_lado','white','yarn'); tx('casulo_topo','white','rings'); column('casulo_de_seda','Casulo de Seda','casulo_lado','casulo_topo',axis=False)
# Mar de Botoes
simple('mar_de_botoes','Mar de Botões','navy','buttons'); simple('botoes_compactados','Botões Compactados','wood','buttons')
tx('botao_grande','blue','tuft'); tx('botao_furo','black')
custom('botao_gigante','Botão Gigante',{'b':'botao_grande','f':'botao_furo'},[(3,0,0,13,4,16,'b'),(0,0,3,16,4,13,'b'),(1.5,0,1.5,14.5,4,14.5,'b'),(5,4,5,7,4.2,7,'f'),(9,4,5,11,4.2,7,'f'),(5,4,9,7,4.2,11,'f'),(9,4,9,11,4.2,11,'f')])
simple('tabua_de_costura','Tábua da Caixa de Costura','wood','bricks')
# Pantano
simple('enchimento_encharcado','Enchimento Encharcado','lilac','wet'); simple('lama_de_pano','Lama de Pano','darkgray','wet')
def cotton(d,rng):
    d.line((8,15,8,6),fill=(110,78,50,255)); d.line((8,11,4,7),fill=(110,78,50,255)); d.line((8,10,12,6),fill=(110,78,50,255))
    for x,y in((8,4),(4,5),(12,4),(10,9)): d.ellipse((x-2,y-2,x+2,y+2),fill=(238,234,224,255))
cross('algodao','Algodão',cotton)
# Cemiterio
tx('agulha_gigante_tex','silver','plain')
custom('agulha_gigante','Agulha Gigante',{'s':'agulha_gigante_tex'},[(5,0,5,11,16,11,'s')])
custom('ponta_de_agulha','Ponta de Agulha Gigante',{'s':'agulha_gigante_tex'},[(5,0,5,11,6,11,'s'),(6,6,6,10,11,10,'s'),(7,11,7,9,16,9,'s')])
custom('buraco_de_agulha','Buraco de Agulha Gigante',{'s':'agulha_gigante_tex','r':'fio_vermelho_tex'},[(5,0,5,11,4,11,'s'),(5,4,5,7,13,11,'s'),(9,4,5,11,13,11,'s'),(5,13,5,11,16,11,'s'),(7,7,4,9,9,12,'r')])
tx('almofada_lado','wine','stitch',m2='gold'); tx('almofada_topo','wine','tuft'); column('almofada_de_alfinetes','Almofada de Alfinetes','almofada_lado','almofada_topo',axis=False)
custom('alfinete_cravado','Alfinete Cravado',{'s':'metal_prata','r':'cabeca_vermelha'},[(7.5,0,7.5,8.5,12,8.5,'s'),(6,12,6,10,16,10,'r')])
simple('lapide_de_tecido','Lápide de Tecido','darkgray','stitch')
# Torre, estruturas e portal
simple('tijolo_de_dedal','Tijolo de Dedal','iron','bricks')
column('carretel_vermelho','Carretel de Linha','fio_vermelho_tex','madeira_clara')
tx('caixa_surpresa_lado','stripe_red'); tx('caixa_surpresa_topo','gold','rings'); column('caixa_surpresa','Caixa Surpresa','caixa_surpresa_lado','caixa_surpresa_topo',axis=False)
def anim(name,fn,frames=8):
    a=np.concatenate([fn(i) for i in range(frames)],0); T(name,a); TEX[name]=a[:16]
    wj(f'assets/{NS}/textures/block/{name}.png.mcmeta',{'animation':{'frametime':3,'interpolate':True}})
def seam(i):
    a=np.zeros((16,16,4),np.uint8)
    for y in range(16):
        w=2+int(1.6*abs(math.sin((y+i*2)/16*math.tau))); c=8+int(round(1.5*math.sin((y*2+i*2)/16*math.tau)))
        a[y,max(0,c-w-1):c+w+1]=(150,24,44,200); a[y,max(0,c-w):c+w]=(30,8,30,235)
        if (y+i)%4==0: a[y,max(0,c-w-3):c+w+3]=(230,70,80,255)
    return a
anim('costura_portal',seam)
def rift(i):
    a=np.zeros((16,16,4),np.uint8)
    for y in range(1,15):
        w=max(0,int(3.6-abs(y-7.5)/2+ .9*math.sin(y*2.3+i*.8))); c=8+[0,1,2,1,-1,-2,-1,0][y%8]
        a[y,c-w-1:c+w+2]=(190,120,255,190); a[y,c-w:c+w+1]=(14,4,22,240)
    return a
anim('fenda',rift)
for name,title in (('costura_portal','Costura (portal)'),('fenda','Fenda')):
    els=[{'from':[0,0,8],'to':[16,16,8],'faces':{'north':{'uv':[0,0,16,16],'texture':'#t'},'south':{'uv':[0,0,16,16],'texture':'#t'}}}]
    block(name,title,{'render_type':'minecraft:translucent','ambientocclusion':False,'textures':{'t':R_(name),'particle':R_(name)},'elements':els},{'t':name},els,
          {'variants':{'axis=x':{'model':R_(name)},'axis=z':{'model':R_(name),'y':90}}},{'parent':'minecraft:item/generated','textures':{'layer0':R_(name)}})
wj(f'assets/{NS}/lang/pt_br.json',LANG); wj(f'assets/{NS}/lang/en_us.json',LANG)
sheet(ITEMSHOTS,OUT+'/previews/itens.png',cols=8,cell=150)
sheet(BLOCKSHOTS,OUT+'/previews/blocos.png',cols=7,cell=170)
print('itens',len(ITEMSHOTS),'blocos',len(BLOCKSHOTS))
