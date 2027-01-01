"""strada.py <cartella> <film>: dove sta Primo a ogni fotogramma attorno all'ingresso, con gli annunci."""
import os,sys; sys.dont_write_bytecode=True; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import leggi
f,film=sys.argv[1:3]; rs=[r for r in leggi.read(f,film) if r['log'] and 'Primo' in r['log']['P']]
k=next(i for i,r in enumerate(rs) if r['log']['P']['Primo']['tuta']!='no')
for r in rs[k-3:k+26]:
    for e in r['log']['E']: print('   >>',e[:230])
    p=r['log']['P']['Primo']; print(f"f{r['i']:4d} {r['t']:5.0f} ms g{r['n']} T={len(r['log']['T'])} tuta={p['tuta'][:4]:4s} x={p['x']:6.3f} z={p['z']:6.3f} corpo={p['corpo']:7.1f} gambe={p['gambe']:.2f} dentro={p['dentro']:5.2f} tick={p['tick']:.0f}")
