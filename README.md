# Draghetti e Dadini

Strumento per preparare e giocare mini sessioni di gioco di ruolo fantasy con i bambini (da 2 a 12 giocatori, anche gruppi misti), da 20 minuti fino a campagne lunghe. Tono allegro e buffo: scontri classici ma anche sfide pazze, enigmi semplici e quest simpatiche.

## Cosa c'è

| Cartella | Contenuto |
| --- | --- |
| `assets/` | Icona dell'app (512 px) |
| `docs/` | Prompt per generare le illustrazioni con ChatGPT |
| `materiali/illustrazioni/originali/` | Immagini generate (line art da colorare) |
| `materiali/illustrazioni/elementi/` | Elementi ritagliati con sfondo trasparente (`crop.py` li rigenera) |
| `materiali/schede/` | Schede A4 da stampare e colorare (sorgente HTML + PDF) |
| `materiali/font/` | Font usati nelle schede (Luckiest Guy, Fredoka, Patrick Hand: licenze libere Google Fonts) |

Il regolamento completo è in un documento separato: [Regolamento Draghetti e Dadini](https://claude.ai/artifact/BKRupW5Y3E6am5b11waXqt).

## Generare il PDF di una scheda

```bash
google-chrome --headless=new --allow-file-access-from-files --virtual-time-budget=6000 \
  --no-pdf-header-footer --print-to-pdf=scheda_eroe.pdf materiali/schede/eroe.html
```

## Piano

1. Regolamento (fatto)
2. Schede da colorare A4 (in corso: illustrazioni con ChatGPT)
3. App Android: 30 avventure pronte offline + generazione AI, schede personaggio, campagne salvate, mappa concettuale per il master
4. Stampa delle carte (PNG, mostri, oggetti) sulla stampante termica Bluetooth NetumScan 58 mm
