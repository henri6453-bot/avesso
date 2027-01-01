from items_blocks import *
import items_blocks as IB
NEW=[]; 
def els_from(boxes):
    els=[]
    for b in boxes:
        fr=[b[0],b[1],b[2]]; to=[b[3],b[4],b[5]]; assert all(-16<=v<=32 for v in fr+to)
        fc={}
        for f in FACES:
            a,c={'north':(0,1),'south':(0,1),'east':(2,1),'west':(2,1),'up':(0,2),'down':(0,2)}[f]
            u0=max(0,min(15,fr[a])); v0=max(0,min(15,fr[c])); u1=max(u0+1,min(16,to[a])); v1=max(v0+1,min(16,to[c]))
            fc[f]={'uv':[u0,16-v1,u1,16-v0] if c==1 else [u0,v0,u1,v1],'texture':'#'+b[6]}
        e={'from':fr,'to':to,'faces':fc}
        if len(b)>7: e['rotation']={'origin':[(fr[i]+to[i])/2 for i in range(3)],'axis':b[7][0],'angle':b[7][1]}
        els.append(e)
    return els
def part(name,texs,boxes,render=None,ao=False):
    els=els_from(boxes)
    mdl={'textures':{**{k:R_(v) for k,v in texs.items()},'particle':R_(list(texs.values())[0])},'elements':els,'ambientocclusion':ao}
    if render: mdl['render_type']='minecraft:'+render
    wj(f'assets/{NS}/models/block/{name}.json',mdl); return els
def reg(name,title,state,itemtex,els,texs,shot=True):
    wj(f'assets/{NS}/blockstates/{name}.json',state)
    wj(f'assets/{NS}/models/item/{name}.json',{'parent':'minecraft:item/generated','textures':{'layer0':R_(itemtex)}} if itemtex else {'parent':R_(name)})
    LANG[f'block.{NS}.{name}']=title
    if shot: NEW.append((title,render_json(els,{k:TEX[v] for k,v in texs.items()},yaw=215,pitch=-38)))
def one(name,title,texs,boxes,state=None,itemtex=None,render=None):
    els=part(name,texs,boxes,render)
    reg(name,title,state or {'variants':{'':{'model':R_(name)}}},itemtex,els,texs)
def facing(name,extra=()):
    rot={'north':{},'east':{'y':90},'south':{'y':180},'west':{'y':270}}
    return {'variants':{f'facing={f}':{'model':R_(name),**r} for f,r in rot.items()}}
def faces6(name):
    r={'floor':{},'ceiling':{'x':180},'wall_north':{'x':90},'wall_south':{'x':90,'y':180},'wall_east':{'x':90,'y':90},'wall_west':{'x':90,'y':270}}
    return {'variants':{f'face={f}':{'model':R_(name),**v} for f,v in r.items()}}
for n,m,k in [('linha_vermelha','thread','yarn'),('linha_clara','white','yarn'),('linha_escura','darkred','yarn'),('no_tex','red','tuft'),('breu','black','plain'),
   ('pano_ambar','amber','stitch'),('pano_verde','green','stitch'),('pano_azul','blue','stitch'),('madeira_escura','darkwood','plain'),('janela_luz','glow_amber','plain'),
   ('tampo','wood','plain'),('latao','gold','plain'),('fio_brilho','glow_white','plain'),('marca_brilho','glow_red','plain')]:
    tx(n,m,k)
def flat_icon(name,draw):
    sprite(name,draw); return name
W=(230,224,214,255); Rc=(192,48,58,255)
# 1) LINHA NO CHAO: conecta como um rastro (multipart)
T_={'t':'linha_vermelha','n':'no_tex'}
C=part('linha_no_chao_centro',T_,[(6.5,0,6.5,9.5,1.6,9.5,'n')])
A=part('linha_no_chao_braco',T_,[(7.25,0,0,8.75,1,7,'t'),(6.6,0,2,9.4,1.3,3,'n')])
U=part('linha_no_chao_subida',T_,[(7.25,0,0,8.75,16,1,'t'),(6.6,8,0,9.4,9,1.3,'n')])
mp=[{'apply':{'model':R_('linha_no_chao_centro')}}]
for d,y in [('north',0),('east',90),('south',180),('west',270)]:
    mp.append({'when':{d:'side|up'},'apply':{'model':R_('linha_no_chao_braco'),**({'y':y} if y else {})}})
    mp.append({'when':{d:'up'},'apply':{'model':R_('linha_no_chao_subida'),**({'y':y} if y else {})}})
flat_icon('linha_no_chao_icone',lambda d,r:(d.line((1,13,6,8,9,10,15,3),fill=Rc,width=2),d.ellipse((5,7,8,10),fill=Rc)))
demo=C+A+els_from([(9.5,0,7.25,16,1,8.75,'t')])
reg('linha_no_chao','Linha no Chão (rastro)',{'multipart':mp},'linha_no_chao_icone',demo,T_)
# 2) LINHAS ESTICADAS (alarme, seda, invisivel)
def axis(name): return {'variants':{'axis=x':{'model':R_(name),'y':90},'axis=z':{'model':R_(name)},'axis=y':{'model':R_(name),'x':90}}}
flat_icon('icone_linha_vermelha',lambda d,r:d.line((2,14,14,2),fill=Rc,width=2))
flat_icon('icone_corda_seda',lambda d,r:d.line((2,14,14,2),fill=W,width=2))
one('fio_de_alarme','Fio de Alarme',{'t':'linha_vermelha','b':'latao','n':'no_tex'},[(7.6,7.6,0,8.4,8.4,16,'t'),(6.5,4,7,9.5,7,10,'b'),(7.5,3,8,8.5,4,9,'n'),(7.7,7,8.2,8.3,7.6,8.8,'n')],axis('fio_de_alarme'),'icone_linha_vermelha')
one('corda_de_seda','Corda de Seda',{'t':'linha_clara'},[(6.8,6.8,0,9.2,9.2,16,'t')]+[(6.4,6.4,z,9.6,9.6,z+1,'t') for z in(3,11)],axis('corda_de_seda'),'icone_corda_seda')
def ghost(d,r):
    for x in range(16):
        for y in range(16):
            if (x+y)%5==0: d.point((x,y),fill=(220,235,255,70))
sprite('fio_invisivel_tex',ghost)
one('fio_invisivel','Fio Invisível (armadilha)',{'t':'fio_invisivel_tex'},[(7.7,7.7,0,8.3,8.3,16,'t')],axis('fio_invisivel'),None,'translucent')
# 3) LINHA PENDENTE do teto
TP={'t':'linha_vermelha','b':'latao','h':'breu'}
part('linha_pendente_meio',TP,[(7.5,0,7.5,8.5,16,8.5,'t')])
E_=part('linha_pendente',TP,[(7.5,6,7.5,8.5,16,8.5,'t'),(5,1,7,11,7,9,'b'),(6.5,3,6.7,7.5,4,7,'h'),(8.5,4,6.7,9.5,5,7,'h')])
reg('linha_pendente','Linha Pendente',{'variants':{'end=true':{'model':R_('linha_pendente')},'end=false':{'model':R_('linha_pendente_meio')}}},None,E_,TP)
# 4) COSTURAS sobre chao, parede e teto
TS={'t':'linha_vermelha','l':'linha_clara'}
one('costura_reta','Costura Reta',TS,[(7.6,0,0,8.4,.3,16,'l')]+[(4,0,z,12,.8,z+1.2,'t') for z in(1,5,9,13)],faces6('costura_reta'))
one('costura_cruz','Costura em Cruz',TS,[(x0,0,z0,x0+1.2,.8,z0+1.2,'t') for cx,cz in((4,4),(12,12),(12,4),(4,12)) for i in(-2,-1,0,1,2) for x0,z0 in((cx+i-.6,cz+i-.6),(cx+i-.6,cz-i-.6))],faces6('costura_cruz'))
one('costura_zigue_zague','Costura em Zigue-zague',TS,[(x,0,z,x+1.6,.8,z+1.6,'t') for z,x in enumerate([3,4.4,5.8,7.2,8.6,10,11.4,10,8.6,7.2,5.8,4.4]) for z in[z*1.3]],faces6('costura_zigue_zague'))
# 5) RASGOS no chao, 3 estagios
TR={'k':'breu','t':'linha_vermelha','p':'retalho_creme'}
st={}
for i,w in enumerate((1.4,3.4,6)):
    b=[]
    for k,z in enumerate(range(0,16,2)):
        off=[0,1,.3,-1,.5,1.2,-.6,0][k]; ww=w*(1 if 1<k<6 else .55)
        b+=[(8+off-ww/2,0,z,8+off+ww/2,.2+k*.001,z+2,'k'),(8+off-ww/2-1,0,z,8+off-ww/2,1+i*.5,z+2,'p'),(8+off+ww/2,0,z,8+off+ww/2+1,1+i*.5,z+2,'p')]
        if k%2 and i<2: b.append((8+off-ww/2-1.4,1+i*.5,z+.6,8+off+ww/2+1.4,1.6+i*.5,z+1.4,'t'))
        elif k%2: b+=[(8+off-ww/2-.5,1.6,z+.6,8+off-ww/2+1.6,2.2,z+1.2,'t'),(8+off+ww/2-1.6,1.6,z+1,8+off+ww/2+.5,2.2,z+1.6,'t')]
    st[i]=part(f'rasgo_no_chao_{i}',TR,b)
reg('rasgo_no_chao','Rasgo no Chão',{'variants':{f'stage={i},facing={f}':{'model':R_(f'rasgo_no_chao_{i}'),**({'y':y} if y else {})} for i in range(3) for f,y in [('north',0),('east',90),('south',180),('west',270)]}},None,st[2],TR)
wj(f'assets/{NS}/models/item/rasgo_no_chao.json',{'parent':R_('rasgo_no_chao_2')})
for i,t in ((0,'Rasgo (começando)'),(1,'Rasgo (abrindo)')): NEW.append((t,render_json(st[i],{k:TEX[v] for k,v in TR.items()},yaw=215,pitch=-38)))
# 6) REMENDOS
for n,title,tex in [('remendo_ambar','Remendo Âmbar','pano_ambar'),('remendo_verde','Remendo Verde','pano_verde'),('remendo_azul','Remendo Azul','pano_azul')]:
    one(n,title,{'p':tex,'t':'linha_clara'},[(2,0,2,14,.4,14,'p')]+[(x,0,z,x+2,.7,z+.7,'t') for x in(3,7,11) for z in(2.6,12.8)]+[(x,0,z,x+.7,.7,z+2,'t') for x in(2.6,12.8) for z in(4.5,9.5)],faces6(n))
# 7) fio preso na cama, no de ancoragem, marca da Costureira
one('fio_na_cama','Fio Preso na Cama',{'t':'linha_vermelha','n':'no_tex'},[(6,0,9,10,3,13,'n'),(5,0,10,11,1,11.5,'t'),(7.3,0,0,8.7,1,9,'t'),(4,0,12,6,1,14,'t'),(10,0,13,12,1,15,'t')],facing('fio_na_cama'))
one('no_de_ancoragem','Nó de Ancoragem',{'t':'linha_vermelha','n':'no_tex','m':'metal_escuro'},[(3,0,3,13,2,13,'m'),(6.5,2,6.5,9.5,5,9.5,'m'),(4,5,7,12,12,9,'t'),(7,6,4,9,11,12,'t'),(5,7,5,11,10,11,'n')])
def mark(i):
    a=np.zeros((16,16,4),np.uint8)
    for k in range(16):
        for x,y in((k,k),(k,15-k)):
            if 2<=k<14: a[y,x]=(255,90,74,120+i*18)
    for k in range(16):
        if (k+i)%4<2:
            for x,y in((k,0),(k,15),(0,k),(15,k)): a[y,x]=(255,200,120,240)
    return a
anim('ponto_marcado',mark)
els=[{'from':[0,.3,0],'to':[16,.3,16],'faces':{'up':{'uv':[0,0,16,16],'texture':'#t'}}}]
wj(f'assets/{NS}/models/block/ponto_marcado.json',{'render_type':'minecraft:translucent','ambientocclusion':False,'textures':{'t':R_('ponto_marcado'),'particle':R_('ponto_marcado')},'elements':els})
reg('ponto_marcado','Ponto Marcado (ataque da Costureira)',{'variants':{'':{'model':R_('ponto_marcado')}}},'ponto_marcado_icone' if False else None,els,{'t':'ponto_marcado'})
# ============ cenario das estruturas ============
TF={'m':'madeira_escura','w':'tampo','l':'latao','j':'janela_luz','s':'metal_prata','r':'linha_vermelha','c':'retalho_creme','a':'pano_ambar','v':'pano_verde','z':'pano_azul','k':'breu','e':'luz_apagada'}
def F(*ks): return {k:TF[k] for k in ks}
one('abajur','Abajur de Retalhos',F('m','j','a'),[(5,0,5,11,1,11,'m'),(7,1,7,9,8,9,'m'),(4,8,4,12,13,12,'j'),(3,8,3,13,9,13,'a'),(4,12.5,4,12,13.5,12,'a'),(5,13.5,5,11,15,11,'a')])
one('janela_acesa','Janela Acesa',F('m','j'),[(1,1,7.5,15,15,8.5,'j'),(0,0,6,16,2,10,'m'),(0,14,6,16,16,10,'m'),(0,2,6,2,14,10,'m'),(14,2,6,16,14,10,'m'),(7.25,2,7,8.75,14,9,'m'),(2,7.25,7,14,8.75,9,'m')],facing('janela_acesa'))
one('bancada_de_costura','Bancada de Costura',F('w','m','r','s','c'),[(0,11,1,16,13,15,'w'),(1,0,2,3,11,4,'m'),(13,0,2,15,11,4,'m'),(1,0,12,3,11,14,'m'),(13,0,12,15,11,14,'m'),(2,3,3,14,4,13,'m'),(2,13,3,9,13.4,10,'c'),(11,13,4,14,14,7,'m'),(11.5,14,4.5,13.5,16,6.5,'r'),(11,16,4,14,17,7,'m'),(4,13.4,11,10,13.9,11.6,'s')],facing('bancada_de_costura'))
one('maquina_de_costura','Máquina de Costura',F('w','k','l','s','r'),[(0,0,3,16,3,13,'w'),(11,3,5,15,13,11,'k'),(2,11,6,11,14,10,'k'),(2,6,6,5,11,10,'k'),(3.2,3.5,7.6,3.8,6,8.4,'s'),(15,8,6,16,12,10,'l'),(5,11.5,5.8,10,13,6,'l'),(12,13,7,14,15,9,'r'),(1,3,5,7,3.3,11,'s')],facing('maquina_de_costura'))
one('gaveta_de_botoes','Gaveta-Armadilha',F('w','m','l','k'),[(0,0,1,16,16,16,'w'),(1.5,9,.2,14.5,14.5,1,'m'),(1.5,2,.2,14.5,7.5,1,'m'),(6,11,-.8,10,12.5,.2,'l'),(6,4,-.8,10,5.5,.2,'l'),(7,13.2,.1,9,13.8,.2,'k')],facing('gaveta_de_botoes'))
for n,t,tex in [('botao_enigma_vermelho','vermelho','linha_vermelha'),('botao_enigma_azul','azul','botao_grande'),('botao_enigma_verde','verde','feltro_musgo_topo'),('botao_enigma_amarelo','amarelo','pano_dourado')]:
    TE={'b':tex,'h':'breu','m':'madeira_escura'}
    up=[(2,0,2,14,1,14,'m'),(4,1,3,12,3,13,'b'),(3,1,4,13,3,12,'b')]+[(x,3,z,x+1.4,3.2,z+1.4,'h') for x in(5.8,8.8) for z in(5.8,8.8)]
    dn=[(2,0,2,14,1,14,'m'),(4,1,3,12,1.8,13,'b'),(3,1,4,13,1.8,12,'b')]
    a=part(n,TE,up); part(n+'_pressionado',TE,dn)
    reg(n,'Botão do Enigma '+t,{'variants':{'powered=false':{'model':R_(n)},'powered=true':{'model':R_(n+'_pressionado')}}},None,a,TE)
one('sino_de_alarme','Sino de Alarme',F('m','l','r'),[(2,14,7,14,16,9,'m'),(7.4,12,7.4,8.6,14,8.6,'r'),(5,9,5,11,12,11,'l'),(4,5,4,12,9,12,'l'),(3,4,3,13,5,13,'l'),(7,2,7,9,4,9,'m')])
one('manivela_de_caixinha','Manivela de Caixinha',F('w','s','r','l'),[(3,0,3,13,8,13,'w'),(4,8,4,12,9,12,'l'),(13,3.5,7.5,15,4.5,8.5,'s'),(14.5,4,7.5,15.5,11,8.5,'s'),(14,10,6.5,17,12,9.5,'r')],facing('manivela_de_caixinha'))
one('espelho_de_pe','Espelho de Pé',F('m','s','l'),[(3,0,5,5,3,11,'m'),(11,0,5,13,3,11,'m'),(3,3,7,4,18,9,'m'),(12,3,7,13,18,9,'m'),(4,5,7.5,12,20,8.5,'s'),(4,4,7,12,5,9,'l'),(4,20,7,12,21,9,'l'),(6,21,7,10,22,9,'l')],facing('espelho_de_pe'))
one('bau_de_brinquedos','Baú de Brinquedos',F('v','w','l','a','z','r'),[(1,0,3,15,9,13,'z'),(1,9,3,15,11,13,'w'),(0,0,2,2,11,4,'l'),(14,0,2,16,11,4,'l'),(7,6,2,9,9,3,'l'),(3,11,6,6,14,9,'a'),(9,10.5,5,13,12,11,'v'),(7,11,8,8,16,9,'r')],facing('bau_de_brinquedos'))
# ============ ceu, particulas e telas ============
def big(path,size,draw):
    im=Image.new('RGBA',size,(0,0,0,0)); draw(ImageDraw.Draw(im),np.random.default_rng(zlib.crc32(path.encode()))); wi(f'assets/{NS}/textures/{path}.png',im); return im
def moon(d,r):
    d.ellipse((4,4,59,59),fill=(214,206,184,255)); d.ellipse((10,10,53,53),outline=(170,160,140,255),width=3)
    for x,y in((23,23),(40,23),(23,40),(40,40)): d.ellipse((x-5,y-5,x+5,y+5),fill=(30,22,34,255))
    d.line((23,23,40,40),fill=(168,50,58,255),width=3); d.line((40,23,23,40),fill=(168,50,58,255),width=3)
moon_im=big('environment/botao_lua',(64,64),moon)
def closed(d,r):
    moon(d,r); d.pieslice((4,4,59,59),180,360,fill=(62,44,70,255)); d.line((5,32,58,32),fill=(168,50,58,255),width=3)
big('environment/botao_lua_fechada',(64,64),closed)
def sky(d,r):
    cols=[(30,20,40),(38,24,44),(26,20,36),(44,28,42)]
    for j in range(4):
        for i in range(4):
            c=cols[r.integers(4)]; d.rectangle((i*64,j*64,i*64+63,j*64+63),fill=c+(255,))
    for k in range(0,257,64):
        for t in range(2,256,10):
            d.line((k%256,t,k%256,t+4),fill=(96,70,100,255)); d.line((t,k%256,t+4,k%256),fill=(96,70,100,255))
    for _ in range(70):
        x,y=int(r.integers(256)),int(r.integers(256)); d.point((x,y),fill=(240,225,180,255))
sky_im=big('environment/ceu_de_tecido',(256,256),sky)
PART={'fiapo':lambda d,r:[d.point((int(x),int(y)),fill=(216,208,196,230)) for x,y in r.integers(2,6,(9,2))],
 'po_de_traca':lambda d,r:[d.point((int(x),int(y)),fill=(190,160,215,220)) for x,y in r.integers(0,8,(14,2))],
 'ponto_de_costura':lambda d,r:(d.line((1,1,6,6),fill=Rc),d.line((6,1,1,6),fill=Rc)),
 'nota_musical':lambda d,r:(d.line((5,1,5,5),fill=(255,226,150,255)),d.line((5,1,7,3),fill=(255,226,150,255)),d.ellipse((2,4,5,7),fill=(255,226,150,255))),
 'faisca_de_botao':lambda d,r:(d.line((4,0,4,7),fill=(255,214,110,255)),d.line((0,4,7,4),fill=(255,214,110,255)),d.point((4,4),fill=(255,255,240,255))),
 'onda_de_impacto':lambda d,r:d.ellipse((0,0,7,7),outline=(230,230,240,230))}
for n,f in PART.items():
    big('particle/'+n,(8,8),f); wj(f'assets/{NS}/particles/{n}.json',{'textures':[f'{NS}:{n}']})
def bar(fill):
    def f(d,r):
        d.rectangle((0,1,181,8),fill=(52,36,40,255))
        if fill: d.rectangle((2,3,179,6),fill=fill)
        for x in range(1,182,5): d.line((x,0,x+2,0),fill=(230,214,180,255)); d.line((x,9,x+2,9),fill=(230,214,180,255))
    return f
for n,c in [('fundo',None),('rainha',(154,122,200,255)),('palhaco',(216,72,66,255)),('urso_mae',(217,164,65,255)),('costureira',(192,48,90,255))]:
    big(f'gui/barra_de_chefe_{n}',(182,10),bar(c))
def page(d,r):
    d.rectangle((0,0,145,179),fill=(122,42,56,255)); d.rectangle((8,6,137,173),fill=(236,224,198,255))
    for y in range(8,172,6): d.line((4,y,4,y+2),fill=(230,214,180,255)); d.line((141,y,141,y+2),fill=(230,214,180,255))
    for _ in range(500): d.point((int(r.integers(9,137)),int(r.integers(7,173))),fill=(218,204,176,255))
big('gui/diario_pagina',(146,180),page)
def mapa(d):
    d.rectangle((2,2,13,13),fill='#e0d0a8'); d.line((4,11,6,8,9,9,11,5),fill='#a8323a'); d.line((10,4,12,6),fill='#5a1f38'); d.line((12,4,10,6),fill='#5a1f38'); d.line((7,2,7,13),fill='#c9b890')
icon('mapa_dos_remendados','Mapa dos Remendados',mapa)
wj(f'assets/{NS}/lang/pt_br.json',LANG); wj(f'assets/{NS}/lang/en_us.json',LANG)
sheet(NEW,OUT+'/previews/linhas_costuras_e_cenario.png',cols=6,cell=190)
extra=[('lua-botão',moon_im.resize((190,190),Image.NEAREST)),('céu de tecido',sky_im.resize((190,190)))]
sheet([(t,Image.alpha_composite(Image.new('RGBA',i.size,(38,30,40,255)),i).convert('RGB')) for t,i in extra],OUT+'/previews/ceu.png',cols=2,cell=190)
print('pecas novas',len(NEW))
