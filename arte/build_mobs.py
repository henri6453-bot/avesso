from mobs import *
import lib
shots=[]
for m in ALL:
    m.export(); shots.append((f'{m.title}  [{m.tw}x{m.th}]',render_entity(m,size=300)))
sheet([s for s,m in zip(shots,ALL) if m.group=='criaturas'],OUT+'/previews/criaturas.png',cols=4,cell=300)
sheet([s for s,m in zip(shots,ALL) if m.group=='chefes'],OUT+'/previews/chefes.png',cols=2,cell=450)
sheet([s for s,m in zip(shots,ALL) if m.group=='projeteis'],OUT+'/previews/projeteis.png',cols=4,cell=200)
sheet([s for s,m in zip(shots,ALL) if m.group=='mundo'],OUT+'/previews/lutas_e_clima.png',cols=3,cell=260)
# variantes marionete dos chefes (fase 2 da Costureira)
for m in ALL:
    if m.name in('rainha_das_tracas','palhaco_de_mola','urso_mae'):
        a=m.tex.astype(float); g=a[...,:3].mean(-1,keepdims=True); a[...,:3]=g*np.array([1.05,.74,.5])+10
        a[...,:3][(np.indices(a.shape[:2])[1]%7)==0]*=.7
        wi(f'assets/{NS}/textures/entity/{m.name}_marionete.png',np.clip(a,0,255).astype(np.uint8))
# texturas extras de fase da Rainha
q=[m for m in ALL if m.name=='rainha_das_tracas'][0]
for k in(2,3):
    a=q.tex.copy(); rng=np.random.default_rng(k); yy,xx=np.mgrid[0:q.th,0:q.tw]
    wingpx=(a[...,3]>0)&(np.abs(a[...,0].astype(int)-207)<40)&(np.abs(a[...,2].astype(int)-184)<40)
    for i in range(60*(k-1)):
        cx,cy=rng.integers(q.tw),rng.integers(q.th); a[((xx-cx)**2+(yy-cy)**2<rng.uniform(2,9))&wingpx,3]=0
    wi(f'assets/{NS}/textures/entity/rainha_das_tracas_fase{k}.png',a)
print(len(ALL),'modelos;',sum(len(m.anims) for m in ALL),'animacoes')
