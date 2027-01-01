import json,glob,os,uuid,base64,io,shutil,subprocess
from PIL import Image
P='pack'; A=P+'/assets/oavesso'
def load(p): return json.load(open(p))
def cube(tex):  # tex: face->variavel
    return [{'from':[0,0,0],'to':[16,16,16],'faces':{f:{'uv':[0,0,16,16],'texture':'#'+v} for f,v in tex.items()}}]
S=['north','south','east','west']
def resolve(m):
    if 'elements' in m: return m['elements']
    par=m.get('parent','').split('/')[-1]
    if par=='cube_all': return cube({f:'all' for f in S+['up','down']})
    if par=='cube_column': return cube({**{f:'side' for f in S},'up':'end','down':'end'})
    if par=='cube_bottom_top': return cube({**{f:'side' for f in S},'up':'top','down':'bottom'})
    if par=='cross': return [{'from':[.8,0,8],'to':[15.2,16,8],'rotation':{'origin':[8,8,8],'axis':'y','angle':a},'faces':{f:{'uv':[0,0,16,16],'texture':'#cross'} for f in('north','south')}} for a in(45,-45)]
    return None
def write(name,m,els,out):
    U=lambda *a:str(uuid.uuid5(uuid.NAMESPACE_URL,'/'.join(map(str,(out,name)+a))))
    used=list(dict.fromkeys(f['texture'][1:] for e in els for f in e['faces'].values()))
    texs=[]; files=[]
    for var in used:
        ref=m['textures'][var]; rel=ref.split(':')[1]; path=f'{A}/textures/{rel}.png'
        if path not in files:
            im=Image.open(path).convert('RGBA'); w,h=im.size
            if h>w: im=im.crop((0,0,w,w))
            b=io.BytesIO(); im.save(b,'PNG'); files.append(path)
            texs.append({'name':os.path.basename(path),'id':str(len(texs)),'uuid':U('t',len(texs)),'width':im.width,'height':im.height,'uv_width':16,'uv_height':16,
                         'mode':'bitmap','saved':False,'source':'data:image/png;base64,'+base64.b64encode(b.getvalue()).decode()})
    idx={v:files.index(f"{A}/textures/{m['textures'][v].split(':')[1]}.png") for v in used}
    elements=[]
    for i,e in enumerate(els):
        c={'name':f'peca_{i+1}','type':'cube','uuid':U('c',i),'box_uv':False,'from':e['from'],'to':e['to'],'autouv':0,'color':i%8,'origin':[8,8,8],
           'faces':{f:({'uv':e['faces'][f].get('uv',[0,0,16,16]),'texture':idx[e['faces'][f]['texture'][1:]]} if f in e['faces'] else {'uv':[0,0,0,0],'texture':None}) for f in S+['up','down']}}
        r=e.get('rotation')
        if r: c['origin']=r['origin']; c['rotation']=[r['angle'] if r['axis']==k else 0 for k in 'xyz']
        elements.append(c)
    d={'meta':{'format_version':'4.10','model_format':'java_block','box_uv':False},'name':name,'resolution':{'width':16,'height':16},
       'elements':elements,'outliner':[c['uuid'] for c in elements],'textures':texs}
    if 'display' in m: d['display']=m['display']
    os.makedirs(f'{P}/blockbench/{out}',exist_ok=True); json.dump(d,open(f'{P}/blockbench/{out}/{name}.bbmodel','w'),ensure_ascii=False)
n={'blocos':0,'itens':0}; vazios=[]
for kind,out in(('block','blocos'),('item','itens')):
    for p in sorted(glob.glob(f'{A}/models/{kind}/*.json')):
        m=load(p); name=os.path.basename(p)[:-5]; els=resolve(m)
        if els is None:
            if kind=='block': vazios.append(name)
            continue
        assert els,name
        write(name,m,els,out); n[out]+=1
print(n,'| sem geometria:',vazios)
r=open(P+'/README.md',encoding='utf-8').read()
r=r.replace('Itens e blocos: abra o .json em assets/oavesso/models/.','''Blocos e itens 3D: abra os arquivos de blockbench/blocos/ e blockbench/itens/.
Os .json de assets/oavesso/models/ são para o jogo. Vários só apontam para outro arquivo e aparecem vazios no Blockbench.
Itens planos (botões, ícones de armadura etc.) são só uma imagem em assets/oavesso/textures/item/.''')
open(P+'/README.md','w',encoding='utf-8').write(r.replace('(v2)','(v3)'))
shutil.copy('bbblocks.py',P+'/fontes/')
out='/mnt/user-data/outputs/oavesso-modelos-v3.zip'
if os.path.exists(out): os.remove(out)
subprocess.run(f'cd {P} && zip -qr {out} .',shell=True,check=True)
