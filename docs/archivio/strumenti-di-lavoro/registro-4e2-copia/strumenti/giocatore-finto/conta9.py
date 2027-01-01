"""conta9.py <cartella>...: i cambi di conta.py, i due finti e chi guarda ognuno per se'; quanto si sposta chi e' entrato nei primi otto fotogrammi con la tuta; e quante volte l'annuncio ha trovato gli slot gia' arrivati. Da buttare."""
import os,sys; sys.dont_write_bytecode=True; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import leggi,conta
for folder in sys.argv[1:]:
    L=leggi.log(folder); ks=sorted(L); cs=conta.changes(L); at={k:i for i,k in enumerate(ks)}
    dt=sorted(L[b]['t']-L[a]['t'] for a,b in zip(ks[300:],ks[301:]))
    print('#',os.path.basename(folder.rstrip('/')),f"{len(ks)} fotogrammi, uno ogni {dt[len(dt)//2]:.0f} ms (99 su 100 entro {dt[int(.99*len(dt))]:.0f})")
    for who,mine in (('i due finti',False),('chi guarda, in terza persona',True)):
        mineof=lambda n: (n=='Comparsa')==mine
        if not any(mineof(x[1]) for x in cs): continue
        print(f'  {who}')
        for w in ('ingresso','uscita'):
            c=[x for x in cs if x[0]==w and mineof(x[1])]; both=[x for x in c if x[3]]; inside=[x for x in c if x[4]]; none=[x for x in c if x[5]]
            line=f"    {w}: {len(c)} cambi; telaio e tuta insieme {len(both)}, il giocatore nel telaio ancora chiuso {len(inside)}, ne' l'uno ne' l'altra {len(none)}"
            if w=='ingresso':
                far=turn=legs=0.; near=lambda u,v: abs((u-v+180)%360-180)
                for x in c:
                    i=at[x[2]]; p0=L[ks[i]]['P'][x[1]]; t=min(L[ks[i-1]]['T'].values(),key=lambda t: abs(t['x']-p0['x'])+abs(t['z']-p0['z']))
                    for k in ks[i:i+8]:
                        p=L[k]['P'].get(x[1])
                        if p: far=max(far,abs(p['x']-t['x']),abs(p['y']-t['y']),abs(p['z']-t['z'])); turn=max(turn,near(p['corpo'],t['yaw']),near(p['testa'],t['yaw'])); legs=max(legs,p['gambe'])
                line+=f"; nei primi otto fotogrammi con la tuta, al piu' a {far:.3f} blocchi dal telaio, corpo e testa girati di {turn:.1f} gradi, gambe {legs:.2f}"
            print(line)
            for x in both+inside+none: print(f"        {x[1]} g{x[2]} {x[8]}: insieme {x[3]}, dentro senza tuta {x[4]}, vuoti {x[5]} fotogrammi; {x[6]:.0f} ms; tick {x[7]:.2f}")
    ann=[e for k in ks for e in L[k]['E'] if e.startswith('ANNUNCIO')]
    print(f"  annunci {len(ann)}; girati dopo gli slot dello stesso ingresso {sum('tuta=true' in e.split(' ora ')[0] for e in ann)}")
    s=os.path.join(folder,'guarda-server.txt')
    if os.path.exists(s):
        t=open(s,encoding='utf-8',errors='replace').read(); print(f"  sul server: ingressi dei finti {t.count(' entra si ')}, rifiutati {t.count(' entra NO ')}")
