"""conta.py <cartella>... : tutti i cambi fra telaio e tuta di un registro (guarda.log), anche senza film, e quelli con un fotogramma in mezzo. Le corse con i guasti messi apposta si saltano con --fino <numero del fotogramma>... Da buttare."""
import os,sys; sys.dont_write_bytecode=True; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import leggi
def changes(L,skip=()):
    """(che cosa, chi, fotogramma, fotogrammi in mezzo, ms in mezzo, tick dell'apertura) per ogni cambio."""
    ks=sorted(L); out=[]; here=lambda f,p: any(abs(t['x']-p['x'])<.01 and abs(t['z']-p['z'])<.01 for t in f['T'].values())
    for i in range(1,len(ks)):
        a,b=L[ks[i-1]],L[ks[i]]
        for n,p in b['P'].items():
            q=a['P'].get(n)
            if not q or (q['tuta']=='no')==(p['tuta']=='no') or any(lo<=b['n']<=hi for lo,hi in skip): continue
            t=lambda j: L[ks[j]]['t']
            if p['tuta']!='no':
                k=i
                while k<len(ks) and here(L[ks[k]],p): k+=1
                both=k-i; k=i-1; inside=0
                while k>0 and here(L[ks[k]],p) and abs(L[ks[k]]['P'].get(n,p)['x']-p['x'])<.01 and abs(L[ks[k]]['P'].get(n,p)['z']-p['z'])<.01: inside+=1; k-=1
                k=i-1; none=0
                while k>0 and not here(L[ks[k]],p) and none<9: none+=1; k-=1
                out.append(('ingresso',n,b['n'],both,inside,none,t(min(i+both,len(ks)-1))-t(i) if both else t(i)-t(i-inside) if inside else 0,p['dentro'],p['tuta']))
            else:
                k=i-1; both=0
                while k>0 and here(L[ks[k]],q) and L[ks[k]]['P'].get(n,{'tuta':'no'})['tuta']!='no': both+=1; k-=1
                k=i; none=0
                while k<len(ks) and not here(L[ks[k]],q) and none<9: none+=1; k+=1
                out.append(('uscita',n,b['n'],both,0,none,t(i)-t(i-both) if both else 0,q['dentro'],q['tuta']))
    return out
if __name__=='__main__':
    for folder in sys.argv[1:]:
        L=leggi.log(folder); ks=sorted(L); cs=changes(L); dt=sorted(L[b]['t']-L[a]['t'] for a,b in zip(ks[300:],ks[301:]))
        print('#',os.path.basename(folder.rstrip('/')),f"{len(ks)} fotogrammi, uno ogni {dt[len(dt)//2]:.0f} ms (99 su 100 entro {dt[int(.99*len(dt))]:.0f})")
        for w in ('ingresso','uscita'):
            c=[x for x in cs if x[0]==w]; both=[x for x in c if x[3]]; inside=[x for x in c if x[4]]; none=[x for x in c if x[5]]
            print(f"  {w}: {len(c)} cambi; telaio e tuta insieme {len(both)}, il giocatore nel telaio ancora chiuso {len(inside)}, ne' l'uno ne' l'altra {len(none)}")
            for x in both+inside+none: print(f"      {x[1]} g{x[2]} {x[8]}: insieme {x[3]}, dentro senza tuta {x[4]}, vuoti {x[5]} fotogrammi; {x[6]:.0f} ms; tick {x[7]:.2f}")
