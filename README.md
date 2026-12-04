# Nangor Blast

<p align="center">
  <img src="readme-assets/header.png" alt="Nangor Blast - Kelompok J K01" width="800">
</p>

Game Bomberman ini dibuat menggunakan Java untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek. Kelompok K01-J menggunakan map tipe E, yaitu The Black Fortress.

Pemain harus memasang bom untuk mengalahkan 5 musuh dan 2 boss, yaitu Cerberus dan Altair. Setelah itu, pemain harus menemukan pintu keluar dalam waktu 300 detik. Game ini bisa dimainkan melalui terminal maupun GUI.

## Tampilan

**Menu utama.** Pilihan permainan, co-op, Map Maker, dan cara bermain.

![Menu utama](readme-assets/menu.png)

**Gameplay.** Peta Black Fortress dengan Switch, Gate, Laser Trap, dan boss Cerberus.

![Gameplay](readme-assets/gameplay.png)

**Co-op.** Dua pemain pada satu keyboard.

![Co-op](readme-assets/coop.png)

**Map Maker.** Peta buatan sendiri dengan rute tercepat ke pintu keluar (titik merah).

![Map Maker](readme-assets/map-maker.png)

## Tim dan Pembagian Tugas

| Nama | NIM | Peran | Mengerjakan |
|---|---|---|---|
| [Sabrina Aurelyn Sibarani](https://github.com/sabsibb) | [18225073] | A, Engine | Game, GameLoop, input terminal dan GUI, KeyMap, Command, logging, Makefile, README |
| [Keisha Nazla Ananta Putri](https://github.com/keishaanazla-glitch) | [18225059] | B, World | GameMap, Tile, MapLoader, MapValidator, MenuScreen, Map Maker, renderer terminal dan GUI |
| [Jevon Cleverivello Aritonang](https://github.com/jevoncleverr) | [18225051] | C, Player dan Bomb | Player, Bomb, Explosion, PowerUp, Score, boss Cerberus |
| [Farrel Garuda Haryono](https://github.com/Fargudd) | [18225121] | D, Enemy dan Boss | Enemy, Boss, Altair, Switch, Gate, Laser Trap |

## Fitur yang Diimplementasikan

- F00 Inisialisasi, validasi map, dan restart
- F01 Player
- F02 Bomb
- F03 Explosion
- F04 Block (Indestructible dan Destructible, sesuai map E)
- F05 Enemy dan Boss
- F06 Power-Up
- F07 Map dan mekanisme Black Fortress
- F08 Score
- F09 Game flow (menu, pause, game over)
- B01 GUI dengan Swing
- B02 Bomb Kick
- B03 Map Maker
- B04 Local Co-op
- B05 Design Pattern: Command, Factory, Strategy, State, dan Template Method
- BXX Rute tercepat di Map Maker (algoritma Dijkstra)

## Cara Menjalankan

Butuh JDK 17 atau lebih baru. Library sudah ada di folder `lib/`.

Dengan make (Linux, macOS, WSL, atau Git Bash):

```
make run        # versi terminal
make run-gui    # versi GUI
make clean      # hapus hasil compile dan log
```

Di Windows tanpa make, buka PowerShell di folder repo:

```powershell
mkdir bin, logs -Force
javac -encoding UTF-8 -d bin -cp "lib/*" (Get-ChildItem src -Recurse -Filter *.java).FullName
java "-Dorg.slf4j.simpleLogger.logFile=logs/nangor-blast.log" -cp "bin;lib/*" nangorblast.Main --gui
```

Hapus `--gui` untuk versi terminal, dan di Windows disarankan memakai `--gui`. Di Linux atau macOS, ganti `;` pada classpath dengan `:`. Jalankan dari folder repo supaya `assets/` dan `config/` terbaca.

## Kontrol

- Pemain 1: `W A S D` gerak, `B` pasang bom, `E` ganti jenis bom, `Q` meledakkan Remote Bomb, `F` tendang bom.
- Pemain 2 (co-op): `I J K L` atau panah untuk gerak, `N`, `M`, `U`, `O` untuk aksi yang sama.
- Pause: `P` atau `ESC`.
- Map Maker (dari menu utama): `W A S D` gerak, `Spasi` pasang, `E` ganti brush, `F` simpan, `R` ganti rute, `P` simpan lalu main, `ESC` keluar.

Penjelasan lengkap dan arti simbol ada di menu How to Play di dalam game.

## Catatan

- Aset gambar berlisensi CC0, sumbernya ada di [`assets/CREDITS.txt`](assets/CREDITS.txt).
- Buklet dan log activity (PDF) ada di folder `doc/`.