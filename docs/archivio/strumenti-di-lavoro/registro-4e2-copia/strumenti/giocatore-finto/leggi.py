"""leggi.py: i film di scene.sh letti con guarda.log accanto.

  leggi.py righe <cartella> <film>                 una riga per fotogramma del gioco: film, ms, che cosa si disegna, la vernice
  leggi.py striscia <cartella> <film> <png> <da> <a> [colonne] [ritaglio x0,y0,x1,y1] [larghezza cella]
                                                   i fotogrammi del gioco fra due istanti (ms dall'inizio del film), numerati
  leggi.py esame <cartella> [film...]              gli ingressi e le uscite di ogni film, e che cosa non torna

Un fotogramma del film porta in alto a sinistra il numero del fotogramma del gioco (GuardaClient). Da buttare.
"""
import json,os,subprocess,sys
import numpy as np
W,H=960,540

def frames(film):
    """I fotogrammi del film, uno alla volta, con il loro istante in ms."""
    t=[float(x.strip(',')) for x in subprocess.run(['ffprobe','-v','error','-select_streams','v','-show_entries','packet=pts_time','-of','csv=p=0',film],stdout=subprocess.PIPE,text=True,check=True).stdout.split()]
    p=subprocess.Popen(['ffmpeg','-v','error','-i',film,'-fps_mode','passthrough','-f','rawvideo','-pix_fmt','rgb24','-'],stdout=subprocess.PIPE)
    i=0
    while True:
        b=p.stdout.read(W*H*3)
        if len(b)<W*H*3: break
        yield i,1000*(t[i]-t[0]),np.frombuffer(b,np.uint8).reshape(H,W,3); i+=1
    p.wait()

def number(im):
    """Il numero scritto sullo schermo, o None."""
    b=[int(im[4,8*i+4].mean()>127) for i in range(24)]
    if b[0]!=1 or b[1]!=0 or b[22]!=0 or b[23]!=1: return None
    return int(''.join(map(str,b[2:22])),2)

def log(folder):
    """guarda.log: per ogni fotogramma del gioco il suo istante, i giocatori, i telai e gli eventi appena prima."""
    out={}; cur=None; pending=[]
    for l in open(os.path.join(folder,'guarda.log'),encoding='utf-8',errors='replace'):
        w=l.rstrip('\n').split(' ')
        if w[0]=='E': pending.append(l[2:].rstrip('\n'))
        elif w[0]=='F':
            cur=dict(n=int(w[1]),t=float(w[2]),P={},T={},E=pending); out[cur['n']]=cur; pending=[]
        elif cur is None: continue
        elif w[0]=='P':
            d=dict(x.split('=',1) for x in w[2:]); q={k:(v if k in('tuta','posa','apre') else float(v)) for k,v in d.items()}
            q['apre']=[float(x) for x in d['apre'].split(',')]; cur['P'][w[1]]=q
        elif w[0]=='T':
            d=dict(x.split('=',1) for x in w[3:]); cur['T'][int(w[1])]=dict(build=w[2],x=float(d['x']),y=float(d['y']),z=float(d['z']),yaw=float(d['yaw']))
    return out

def masks(im,water=False):
    r,g,b=[im[...,i].astype(np.int32) for i in range(3)]
    if water: return dict(magenta=(r>g+15)&(b>g+25))  # la vernice vista attraverso l'acqua, che e' blu
    return dict(magenta=(r>51)&(b>51)&(10*g<3*r)&(10*g<3*b), blu=(b>51)&(10*r<3*b)&(10*g<3*b), giallo=(r>51)&(g>51)&(10*b<3*r)&(10*b<3*g))

def box(m):
    m=m.copy(); m[:9,:200]=False
    ys=np.nonzero(m.any(1))[0]; xs=np.nonzero(m.any(0))[0]
    return (int(m.sum()),)+((int(xs[0]),int(xs[-1]),int(ys[0]),int(ys[-1])) if len(xs) else (-1,-1,-1,-1))

def read(folder,film,keep=False):
    """Ogni fotogramma nuovo del gioco nel film: indice nel film, ms, numero, registro, vernici (e il fotogramma)."""
    L=log(folder); last=None; out=[]
    for i,t,im in frames(os.path.join(folder,film+'.mkv')):
        n=number(im)
        if n==last: continue
        last=n
        out.append(dict(i=i,t=t,n=n,log=L.get(n),v={k:box(m) for k,m in masks(im,film.startswith('nuoto')).items()},im=im.copy() if keep else None))
    return out

def short(p):
    return f"{p['tuta'][:1] if p['tuta']!='no' else '-'} x={p['x']:.3f} y={p['y']:.3f} z={p['z']:.3f} corpo={p['corpo']:.1f} testa={p['testa']:.1f} gambe={p['gambe']:.3f} nuoto={p['nuoto']:.2f} {p['posa'][:4]} dentro={p['dentro']:.2f} apre={'/'.join('%.2f'%a for a in p['apre'])}"

def righe(folder,film):
    for r in read(folder,film):
        l=r['log']
        if l is None: print(f"{r['i']:4d} {r['t']:6.0f} n={r['n']} senza registro"); continue
        for e in l['E']: print('        >>',e)
        v=' '.join(f"{k[:3]} {b[0]}@{b[1]}-{b[2]},{b[3]}-{b[4]}" for k,b in r['v'].items() if b[0]>30)
        print(f"{r['i']:4d} {r['t']:6.0f} n={r['n']} T={sorted((t['build'][:1],t['x'],t['z'],t['yaw']) for t in l['T'].values())} {v}")
        for name,p in l['P'].items(): print('             ',name,short(p))

def striscia(folder,film,png,a,b,cols=6,crop=(0,0,W,H),cell=320,rs=None):
    from PIL import Image,ImageDraw,ImageFont
    font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf',11)
    rs=[r for r in (rs or read(folder,film,True)) if a<=r['t']<=b]
    w=cell; h=round(cell*(crop[3]-crop[1])/(crop[2]-crop[0])); rows=(len(rs)+cols-1)//cols
    sheet=Image.new('RGB',(cols*(w+2),rows*(h+16)),(20,20,20)); d=ImageDraw.Draw(sheet)
    first=next((r['t'] for r in rs if r['log'] and any('ANNUNCIO' in e for e in r['log']['E'])),None)
    for k,r in enumerate(rs):
        x,y=(k%cols)*(w+2),(k//cols)*(h+16)
        sheet.paste(Image.fromarray(r['im']).crop(crop).resize((w,h),Image.LANCZOS),(x,y+15))
        what=''
        if r['log']: what=f"{len(r['log']['T'])}tel {sum(p['tuta']!='no' for p in r['log']['P'].values())}tute"
        rel='' if first is None else f" {r['t']-first:+.0f}"
        d.text((x+2,y+1),f"f{r['i']} {r['t']:.0f}ms{rel} g{r['n']} {what}",font=font,fill=(255,255,120) if r['log'] and r['log']['E'] else (220,220,220))
    sheet.quantize(200,method=Image.Quantize.FASTOCTREE,dither=Image.Dither.NONE).save(png,optimize=True) if png.endswith('.png') else sheet.save(png)
    print(png,len(rs),'fotogrammi del gioco',sheet.size,os.path.getsize(png)//1024,'KB')


def esame(folder,films):
    """Per ogni film: quanti telai piu' tute si disegnano a ogni fotogramma (devono restare gli stessi), e ogni ingresso e ogni uscita."""
    films=films or sorted((f[:-4] for f in os.listdir(folder) if f.endswith('.mkv')),key=lambda f: os.path.getmtime(os.path.join(folder,f+'.mkv')))
    for film in films:
        rs=[r for r in read(folder,film) if r['log']]
        if not rs: print('==',film,'nessun fotogramma letto'); continue
        ns=[r['n'] for r in rs]; gaps=[(a,b) for a,b in zip(ns,ns[1:]) if b!=a+1]
        tot=[len(r['log']['T'])+sum(p['tuta']!='no' for p in r['log']['P'].values()) for r in rs]
        usual=max(set(tot),key=tot.count); odd=[(r['i'],r['n'],k) for r,k in zip(rs,tot) if k!=usual]
        dt=np.diff([r['log']['t'] for r in rs])
        print(f"== {film}: {len(rs)} fotogrammi del gioco in {rs[-1]['t']:.0f} ms (fra l'uno e l'altro al piu' {dt.max():.0f} ms), saltati {gaps or 'nessuno'}; telai e tute insieme {usual} in tutti" + (f", tranne {odd}" if odd else ''))
        for name in sorted({n for r in rs for n in r['log']['P']}):
            at=[k for k in range(1,len(rs)) if name in rs[k]['log']['P'] and name in rs[k-1]['log']['P'] and (rs[k]['log']['P'][name]['tuta']!='no')!=(rs[k-1]['log']['P'][name]['tuta']!='no')]
            for j,k in enumerate(at):
                end=at[j+1] if j+1<len(at) else len(rs); before=rs[k-1]['log']['P'][name]; span=[(r,r['log']['P'][name]) for r in rs[k:end] if name in r['log']['P']]; p0=span[0][1]
                head=f"   {name} {'entra' if p0['tuta']!='no' else 'esce'} a {rs[k]['t']:.0f} ms (film {rs[k]['i']}, gioco {rs[k]['n']})"
                if p0['tuta']=='no':
                    new=set(rs[k]['log']['T'])-set(rs[k-1]['log']['T']); ts=[rs[k]['log']['T'][i] for i in new]
                    yaws={round(r['log']['T'][i]['yaw'],2) for r in rs[k:] for i in new if i in r['log']['T']}
                    print(head,'il telaio compare in',[(t['x'],t['y'],t['z']) for t in ts],'yaw sempre',sorted(yaws),f"; chi esce da {before['x']:.3f},{before['z']:.3f} a {span[-1][1]['x']:.3f},{span[-1][1]['z']:.3f}"); continue
                rng=lambda f,q=span: (min(f(p) for _,p in q),max(f(p) for _,p in q))
                # finche' non si muove da se' (la scena "dopo"): i fotogrammi dell'apertura
                op=[(r,p) for r,p in span if p['dentro']<12]
                f=lambda v: f"{v[0]:.3f}..{v[1]:.3f}"
                amount=[max(abs(a) for a in p['apre']) for _,p in op]; humps=sum(1 for a,b in zip([0]+[x>0 for x in amount],[x>0 for x in amount]+[0]) if b and not a)
                moving=[r for r,p in op if max(abs(a) for a in p['apre'])>0]
                print(head,f"da {before['x']:.3f},{before['y']:.3f},{before['z']:.3f} corpo {before['corpo']:.1f} gambe {before['gambe']:.2f} {before['posa']}; primo fotogramma dentro={p0['dentro']:.2f} {short(p0)}")
                print(f"      apertura, {len(op)} fotogrammi: x {f(rng(lambda p:p['x'],op))} y {f(rng(lambda p:p['y'],op))} z {f(rng(lambda p:p['z'],op))} corpo {f(rng(lambda p:abs(p['corpo']),op))} testa {f(rng(lambda p:abs(p['testa']),op))} gambe {f(rng(lambda p:p['gambe'],op))} nuoto {f(rng(lambda p:p['nuoto'],op))} braccio {f(rng(lambda p:p['braccio'],op))} pose {sorted({p['posa'] for _,p in op})}")
                print(f"      si muove {humps} volta/e, da {moving[0]['log']['t']-rs[k]['log']['t']:.0f} a {moving[-1]['log']['t']-rs[k]['log']['t']:.0f} ms dal primo fotogramma con la tuta; massimi {['%.2f'%max(p['apre'][i] for _,p in op) for i in range(4)]}; dopo, fino alla fine: x {f(rng(lambda p:p['x']))} z {f(rng(lambda p:p['z']))} corpo {f(rng(lambda p:abs(p['corpo'])))} gambe {f(rng(lambda p:p['gambe']))}" if moving else '      non si muove')
        for r in rs:
            for e in r['log']['E']: print(f"      >> {r['t']:.0f} ms, prima del fotogramma {r['n']}: {e}")


def fermo(folder,films):
    """Nei film con il telaio giallo fermo in mezzo: quanti pixel del suo riquadro (colonne 405-554, da sopra la testa a sotto i piedi) cambiano, a ogni fotogramma, dal primo."""
    for film in films:
        rs=read(folder,film,True); y0,y1,x0,x1=80,400,405,555; b=box(masks(rs[0]['im'])['giallo'][:,x0:x1]); b=(b[0],b[1]+x0,b[2]+x0,b[3],b[4])
        first=rs[0]['im'][y0:y1,x0:x1]; d=[int((r['im'][y0:y1,x0:x1]!=first).any(2).sum()) for r in rs]
        print(f"{film}: giallo {b[0]} pixel, colonne {b[1]}-{b[2]}, righe {b[3]}-{b[4]}; pixel diversi dal primo fotogramma, su {len(rs)} fotogrammi: al piu' {max(d)}, fotogrammi con almeno uno: {sum(x>0 for x in d)}")

def larghezze(folder,film):
    """Quanto e' larga e alta ogni tuta dipinta, accanto al suo conto dall'ingresso."""
    rs=[r for r in read(folder,film) if r['log']]
    for r in rs:
        ps={n:p for n,p in r['log']['P'].items() if p['tuta']!='no' and p['dentro']<13}
        if ps: print(f"f{r['i']:4d} {r['t']:6.0f} "+'  '.join(f"{n} dentro {p['dentro']:5.2f} apre {max(p['apre'][0],p['apre'][1]):5.2f}/{p['apre'][2]:4.2f}/{p['apre'][3]:5.2f}" for n,p in ps.items())+'   '+'  '.join(f"{k} {v[0]:6d} px, colonne {v[1]}-{v[2]} ({v[2]-v[1]+1}), righe {v[3]}-{v[4]}" for k,v in r['v'].items() if v[0]>30))

CROP=[('oggi-davanti',(180,150,660,400)),('oggi-trequarti',(300,150,680,400)),('oggi-dietro',(300,150,720,400)),('pesante-davanti',(160,30,680,400)),('pesante-trequarti',(280,30,700,400)),('pesante-dietro',(280,30,740,400)),
    ('due-oggi',(100,170,860,390)),('due-pesante',(60,80,900,390)),('propria',(200,60,960,540)),('nuoto-oggi',(240,120,720,400)),('nuoto-pesante',(240,30,720,400)),('dopo',(120,30,880,460)),('guasto',(180,150,660,400)),('singhiozzo',(120,30,880,460)),('vestito-oggi',(280,150,700,400)),('vestito-pesante',(260,30,700,400)),('barca-oggi',(180,150,660,400)),('barca-pesante',(160,30,680,400)),('passo15-oggi',(370,150,820,400)),('passo15-pesante',(370,90,820,390)),('finto',(0,100,960,460))]
def crop_of(film): return next(c for k,c in CROP if film.startswith(k))

def prove(folder,out,films):
    """Di ogni film una striscia dell'ingresso, da due fotogrammi prima a 750 ms dopo, e una dell'uscita."""
    for film in films:
        rs=read(folder,film,True); ps=lambda r,n: r['log']['P'].get(n) if r['log'] else None
        names=sorted({n for r in rs if r['log'] for n in r['log']['P']}); c=crop_of(film); wide=c[2]-c[0]>600
        ins=[k for k in range(1,len(rs)) for n in names if ps(rs[k],n) and ps(rs[k-1],n) and ps(rs[k],n)['tuta']!='no' and ps(rs[k-1],n)['tuta']=='no']
        outs=[k for k in range(1,len(rs)) for n in names if ps(rs[k],n) and ps(rs[k-1],n) and ps(rs[k],n)['tuta']=='no' and ps(rs[k-1],n)['tuta']!='no']
        if ins: striscia(folder,film,f'{out}/{film}-ingresso.png',rs[max(0,min(ins)-2)]['t'],rs[max(ins)]['t']+720,5 if wide else 7,c,380 if wide else 270,rs)
        if outs: striscia(folder,film,f'{out}/{film}-uscita.png',rs[max(0,min(outs)-2)]['t'],rs[max(outs)]['t']+260,5 if wide else 7,c,380 if wide else 270,rs)

if __name__=='__main__':
    k=sys.argv[1]
    if k=='righe': righe(*sys.argv[2:4])
    elif k=='striscia':
        a=sys.argv[2:]; striscia(a[0],a[1],a[2],float(a[3]),float(a[4]),int(a[5]) if len(a)>5 else 6,tuple(int(x) for x in a[6].split(',')) if len(a)>6 else (0,0,W,H),int(a[7]) if len(a)>7 else 320)
    elif k=='prove': prove(sys.argv[2],sys.argv[3],sys.argv[4:])
    elif k=='fermo': fermo(sys.argv[2],sys.argv[3:])
    elif k=='larghezze': larghezze(*sys.argv[2:4])
    elif k=='esame': esame(sys.argv[2],sys.argv[3:])
    else: sys.exit(__doc__)
