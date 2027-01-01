"""passi.py <cartella>: il passo 1. Dove il client disegna Primo nel film finto-cammina, accanto ai punti che il comando gli ha dato."""
import os,sys; sys.dont_write_bytecode=True; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import math, leggi
f=sys.argv[1]; rs=[r for r in leggi.read(f,'finto-cammina') if r['log'] and 'Primo' in r['log']['P']]
ps=[(r['t'],r['log']['P']['Primo']) for r in rs]
for name,(x,z) in dict(partenza=(3.5,.5),primo=(.5,-1.5),secondo=(-.5,2.5),arrivo=(5.5,2.5)).items():
    t,p=min(ps,key=lambda q: math.hypot(q[1]['x']-x,q[1]['z']-z)); print(f"{name} ({x},{z}): il piu' vicino a {math.hypot(p['x']-x,p['z']-z):.3f} blocchi, a {t:.0f} ms")
v=[(math.hypot(b['x']-a['x'],b['z']-a['z'])/((rs[i+1]['log']['t']-rs[i]['log']['t'])/1000),a) for i,((_,a),(_,b)) in enumerate(zip(ps,ps[1:]))]
import statistics as S
print('andatura sul primo tratto (comandata 4,32 blocchi al secondo):',round(S.median([s for s,p in v if p['x']>1 and p['z']<.3 and s>1]),2),'sul terzo, di corsa (5,61):',round(S.median([s for s,p in v if 1<p['x']<4.5 and p['z']>2.4 and s>1]),2))
print('y sempre',{p['y'] for _,p in ps},'pose',{p['posa'] for _,p in ps},'gambe al piu',max(p['gambe'] for _,p in ps),'ultimo',ps[-1][1]['x'],ps[-1][1]['z'],'corpo',ps[-1][1]['corpo'],'testa',ps[-1][1]['testa'])
