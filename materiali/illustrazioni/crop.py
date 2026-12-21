import numpy as np, sys
from PIL import Image
def alpha(img):
    g = np.array(img.convert('L')).astype(np.float32)
    g = np.clip((g - 30) / (225 - 30), 0, 1)  # pulizia: quasi-bianco -> bianco, scuro -> nero
    a = (1 - g) * 255
    out = np.zeros((g.shape[0], g.shape[1], 4), np.uint8)
    out[..., 3] = a.astype(np.uint8)
    return Image.fromarray(out, 'RGBA')
from scipy import ndimage
def clean(a):
    A = np.array(a); m = A[..., 3] > 40
    lab, n = ndimage.label(ndimage.binary_dilation(m, iterations=2))
    if n < 2: return a
    sizes = ndimage.sum(m, lab, range(1, n + 1)); main = np.argmax(sizes) + 1
    H, W = m.shape
    border = set(np.unique(np.concatenate([lab[0], lab[-1], lab[:, 0], lab[:, -1]]))) - {0}
    for l in border:
        if l != main: A[lab == l, 3] = 0
    return Image.fromarray(A, 'RGBA')
src = Image.open('originali/02_Elementi_v2.png')
boxes = {  # x, y, w, h
 'riquadro': (36, 21, 323, 387), 'cartello': (386, 19, 568, 203), 'pergamena': (395, 225, 551, 192),
 'scudo_forza': (56, 421, 289, 316), 'scudo_furbizia': (366, 421, 291, 319), 'scudo_fantasia': (679, 422, 288, 317),
 'forziere1': (55, 739, 269, 240), 'forziere2': (373, 739, 271, 240), 'forziere3': (686, 739, 274, 240),
 'cielo': (57, 982, 910, 213), 'collana': (48, 1190, 928, 134),
 'nuvola1': (69, 1326, 270, 189), 'nuvola2': (374, 1327, 290, 203), 'medaglia': (744, 1313, 208, 223)}
p = 4
for k, (x, y, w, h) in boxes.items():
    c = src.crop((max(x - p, 0), max(y - p, 0), x + w + p, y + h + p))
    a = clean(alpha(c)); bb = a.getchannel('A').point(lambda v: 255 if v > 40 else 0).getbbox(); a = a.crop(bb)
    a.save(f'elementi/{k}.png'); print(k, a.size)
fr = Image.open('originali/01_Cornice_bis.png'); alpha(fr).save('elementi/cornice_eroe.png')
d = Image.open('originali/03_Draghetto.png'); W, H = d.size
for i, n in enumerate(['drago_saluta', 'drago_d20', 'drago_mappa', 'drago_ride']):
    c = d.crop(((i % 2) * W // 2, (i // 2) * H // 2, (i % 2 + 1) * W // 2, (i // 2 + 1) * H // 2))
    a = alpha(c); a = a.crop(a.getchannel('A').point(lambda v: 255 if v > 40 else 0).getbbox()); a.save(f'elementi/{n}.png'); print(n, a.size)
