"""tabella.py <cartella>... : una riga per ingresso e una per uscita di ogni film, con il registro del client e i pixel dello schermo insieme. Da buttare.

Ingresso: quanto sta lontana la tuta dal posto del telaio nel primo fotogramma in cui c'e' e poi al piu' finche' si muove; lo scarto di corpo e testa dallo yaw del telaio; le gambe; la posa;
quanto dura il movimento e quante volte parte; il tick del colpo di chiusura; i fotogrammi con piu' o meno telai e tute del solito; la vernice sullo schermo, dal primo fotogramma del film all'uscita, in % di quella del telaio fermo.
"""
import os,sys; sys.dont_write_bytecode=True; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import leggi,re
def near(a,b): return abs((a-b+180)%360-180)
def row(folder,film):
    rs=[r for r in leggi.read(folder,film) if r['log']]; out=[]
    if not rs: return [f'{film}: niente']
    tot=[len(r['log']['T'])+sum(p['tuta']!='no' for p in r['log']['P'].values()) for r in rs]; usual=max(set(tot),key=tot.count); odd=sum(k!=usual for k in tot)
    names=sorted({n for r in rs for n in r['log']['P']})
    colour={'Comparsa':'magenta','Primo':'blu' if film.startswith('propria') else 'magenta','Secondo':'blu'}
    for n in names:
        P=lambda k: rs[k]['log']['P'].get(n)
        for k in range(1,len(rs)):
            a,b=P(k-1),P(k)
            if not a or not b or (a['tuta']=='no')==(b['tuta']=='no'): continue
            if b['tuta']!='no':
                gone=[t for i,t in rs[k-1]['log']['T'].items() if i not in rs[k]['log']['T']]; t=min(gone,key=lambda t: abs(t['x']-b['x'])+abs(t['z']-b['z'])) if gone else None
                end=next((j for j in range(k+1,len(rs)) if P(j) and P(j)['tuta']=='no'),len(rs)); span=[P(j) for j in range(k,end) if P(j)]; op=[(rs[j],P(j)) for j in range(k,min(end,k+19)) if P(j)]  # 19 fotogrammi: i dodici tick, anche quando il conto non e' partito
                if t is None: out.append(f'  {n} entra ma nessun telaio sparisce in quel fotogramma'); t=dict(x=b['x'],y=b['y'],z=b['z'],yaw=b['corpo'])
                d=lambda p: max(abs(p['x']-t['x']),abs(p['y']-t['y']),abs(p['z']-t['z']))
                mv=[r for r,p in op if max(map(abs,p['apre']))>0]; on=[max(map(abs,p['apre']))>0 for p in span]; humps=sum(y and not x for x,y in zip([False]+on,on))
                v=[r['v'].get(colour[n],(0,))[0] or 1 for r in rs[:end]]; hit=[re.search(r'adesso=([\d.]+)',e)[1] for r in rs for e in r['log']['E'] if e.startswith('COLPO '+n)]
                out.append(f"  {n:8s} entra {rs[k]['t']:5.0f} ms f{rs[k]['i']} da {abs(a['x']-t['x'])+abs(a['z']-t['z']):.2f} blocchi, corpo a {near(a['corpo'],t['yaw']):.0f}°, gambe {a['gambe']:.2f}, {a['posa']}, testa {near(a['testa'],t['yaw']):.0f}° | primo: {d(b):.3f} blocchi, corpo {near(b['corpo'],t['yaw']):.1f}°, testa {near(b['testa'],t['yaw']):.1f}°, gambe {b['gambe']:.2f}, {b['posa']}, nuoto {b['nuoto']:.2f} | aperta: {max(d(p) for _,p in op):.3f} blocchi, corpo {max(near(p['corpo'],t['yaw']) for _,p in op):.1f}°, gambe {max(p['gambe'] for _,p in op):.2f} | si muove {humps} volta, {(mv[-1]['log']['t']-rs[k]['log']['t']) if mv else 0:.0f} ms | colpo al tick {','.join(hit) or 'nessuno'} | vernice {100*min(v)/v[0]:.1f}-{100*max(v)/v[0]:.1f} %")
            else:
                new=[t for i,t in rs[k]['log']['T'].items() if i not in rs[k-1]['log']['T']]; t=min(new,key=lambda t: abs(t['x']-a['x'])+abs(t['z']-a['z'])) if new else None
                last=P(len(rs)-1) or b
                out.append(f"  {n:8s} esce  {rs[k]['t']:5.0f} ms f{rs[k]['i']} | "+(f"il telaio compare nello stesso fotogramma a {max(abs(t['x']-a['x']),abs(t['z']-a['z'])):.3f} blocchi dalla tuta, girato {near(t['yaw'],a['corpo']):.1f}° rispetto a lei" if t else 'nessun telaio compare in quel fotogramma')+f"; chi esce finisce a {max(abs(last['x']-a['x']),abs(last['z']-a['z'])):.2f} blocchi")
    gaps=sum(b!=a+1 for a,b in zip([r['n'] for r in rs],[r['n'] for r in rs][1:]))
    return [f"{film}: {len(rs)} fotogrammi del gioco, {gaps} saltati dal film; telai e tute {usual}, fotogrammi con un conto diverso: {odd}"]+out
for folder in sys.argv[1:]:
    print('#',os.path.basename(folder.rstrip('/')))
    films=sorted((f[:-4] for f in os.listdir(folder) if f.endswith('.mkv')),key=lambda f: os.path.getmtime(os.path.join(folder,f+'.mkv')))
    for f in films: print('\n'.join(row(folder,f)),flush=True)
