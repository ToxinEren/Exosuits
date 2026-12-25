"""Le due sceneggiature dell'ingresso in movimento, A accanto a B, da due punti di vista: prima a velocita' vera, poi
rallentate tre volte. uso: anima.py <oggi|pesante> <uscita.gif>"""
import os, sys, time
sys.dont_write_bytecode = True
os.nice(19)
for v in ("OMP_NUM_THREADS", "OPENBLAS_NUM_THREADS", "MKL_NUM_THREADS"):
    os.environ[v] = "1"
sys.path.insert(0, "@BLOCCO@/m4e/proposta/py")
from multiprocessing import Pool
from PIL import Image, ImageDraw, ImageFont
from scena import cell, PIL as PILOTA
import curve

QUALE, USCITA = sys.argv[1:3]
VISTE = {"oggi": (("da terra, di tre quarti", "-3.0,0,-3.4,-41,-8"), ("da davanti (F5)", "0,1.05,-4.2,0,-1")),
         "pesante": (("da terra, di tre quarti", "-4.0,0,-4.4,-42,-17"), ("da davanti (F5)", "0,2.85,-6.2,0,2"))}[QUALE]
TAGLIO = {"oggi": (240, 30, 730, 540), "pesante": (200, 0, 760, 540)}[QUALE]
L = 380
H = round(L * (TAGLIO[3] - TAGLIO[1]) / (TAGLIO[2] - TAGLIO[0]))
FPS, LENTO = 25, 3
PASSO = 20 / FPS / LENTO                       # tick fra due fotogrammi rallentati
TITOLI = {"A": "A, sobria: 0,6 secondi", "B": "B, ricca: 0,9 secondi"}
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"

def disegna(chiave):
    alt, vista, k = chiave
    p = curve.pose(QUALE, alt, k * PASSO)
    pilota = () if QUALE == "pesante" else (PILOTA if p["up"] > 2.0 else ("body", "rarm", "larm"))
    im = Image.fromarray(cell(QUALE, p, VISTE[vista][1], QUALE == "oggi", pilot=pilota))
    return chiave, im.crop(TAGLIO).resize((L, H), Image.LANCZOS)

def main():
    t0 = time.time()
    durata = {a: curve.S[QUALE, a]["dur"] for a in "AB"}
    fine = {a: round(durata[a] / PASSO) for a in "AB"}
    chiavi = [(a, v, k) for a in "AB" for v in (0, 1) for k in range(fine[a] + 1)]
    with Pool(3) as pool:
        quadri = dict(pool.imap_unordered(disegna, chiavi, 4))
    f1, f2 = ImageFont.truetype(FONT, 17), ImageFont.truetype(FONT, 13)
    TESTA, RIGA = 54, 20
    def tela(k, velocita):
        im = Image.new("RGB", (2 * L + 6, TESTA + 2 * (H + RIGA)), (28, 30, 34))
        d = ImageDraw.Draw(im)
        d.text((8, 5), {"oggi": "Il telaio di oggi", "pesante": "Il pesante"}[QUALE] + ", l'ingresso", fill=(255, 255, 255), font=f1)
        d.text((2 * L - 2, 7), velocita, fill=(255, 205, 90), font=f2, anchor="ra")
        for i, a in enumerate("AB"):
            x = i * (L + 6)
            d.text((x + 8, 31), TITOLI[a], fill=(215, 220, 228), font=f2)
            for v in (0, 1):
                y = TESTA + v * (H + RIGA)
                im.paste(quadri[a, v, min(k, fine[a])], (x, y))
                d.text((x + 8, y + H + 2), VISTE[v][0], fill=(170, 176, 186), font=f2)
        return im
    ultimo = max(fine.values())
    vera, lenta = "velocità vera", "rallentata 3 volte"
    film = [tela(0, vera)] * 15 + [tela(k, vera) for k in range(0, ultimo + LENTO, LENTO)] + [tela(ultimo, vera)] * 15
    film += [tela(0, lenta)] * 8 + [tela(k, lenta) for k in range(ultimo + 1)] + [tela(ultimo, lenta)] * 20
    campione = Image.new("RGB", (film[0].width, film[0].height * 4))
    for i, k in enumerate((0, ultimo // 3, ultimo // 2, 2 * ultimo // 3)):
        campione.paste(tela(k, vera if i % 2 else lenta), (0, i * film[0].height))
    tavola = campione.quantize(255, Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
    gif = [f.quantize(palette=tavola, dither=Image.Dither.NONE) for f in film]
    gif[0].save(USCITA, save_all=True, append_images=gif[1:], duration=1000 // FPS, loop=0, optimize=False, disposal=1)
    tela(round(ultimo * 0.4), lenta).save(USCITA.replace(".gif", "-meta.png"))
    print(USCITA, film[0].size, len(film), "fotogrammi", len(chiavi), "disegni", os.path.getsize(USCITA) // 1024, "KB",
          round(time.time() - t0), "s")
if __name__ == "__main__":
    main()
