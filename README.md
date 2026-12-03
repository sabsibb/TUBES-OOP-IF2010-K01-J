# Nangor Blast

Game Bomberman bertema kafe tersembunyi di bawah Nangor Falls, dibuat dengan Java untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026 (ITB) oleh kelompok K01-J.

Kami mengerjakan map tipe E, The Black Fortress. Kamu jadi Deeper: pasang bom, kalahkan 5 musuh, hadapi dua boss (Cerberus dan Altair), lalu keluar lewat pintu sebelum 300 detik habis. Game bisa dimainkan di terminal atau di jendela GUI.

## Kebutuhan

- JDK 17 atau lebih baru
- `make` (opsional, ada cara tanpa make di bawah)

Library (Lanterna dan SLF4J) sudah ada di folder `lib/`, tidak perlu download apa-apa.

## Cara Menjalankan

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

Hapus `--gui` untuk versi terminal. Kami sarankan mode GUI di Windows. Di Linux atau macOS, ganti `;` pada classpath dengan `:`.

Log game ditulis ke `logs/nangor-blast.log`, bukan ke layar.

## Kontrol

Menu: ketik angka pilihan, atau pakai `W`/`S` (atau panah) lalu Enter.

| Aksi | Pemain 1 | Pemain 2 (co-op) |
|---|---|---|
| Gerak | W A S D | I J K L atau panah |
| Pasang bom | B | N |
| Ganti jenis bom | E | M |
| Meledakkan Remote Bomb | Q | U |
| Tendang bom | F | O |
| Pause | P atau ESC | P atau ESC |

Mode co-op memakai satu keyboard. Menekan banyak tombol sekaligus bergantung pada keyboard dan sistem operasi.

Map Maker ada di menu utama: `W A S D` gerak, `Spasi` pasang, `E` ganti brush, `F` simpan dan lihat rute tercepat, `R` ganti rute, `P` simpan lalu main, `ESC` keluar. Peta hanya tersimpan kalau lolos validasi.

## Aturan Singkat

- Mulai dengan 3 nyawa (maksimal 5), 1 bom, dan jangkauan 1.
- Hancurkan block `D` untuk peluang 30% dapat power-up: Bomb Up, Fire Up, Speed Up, Remote Detonator, atau Heart.
- Injak Switch untuk membuka Gate dan mematikan Laser Trap selama 6 detik. Laser memberi peringatan 1 detik sebelum menyala lagi.
- Boss hanya bisa dilukai 4 detik pertama setelah selesai menyerang.
- Skor: 100 per musuh biasa, 250 per boss, ditambah bonus 100 per nyawa sisa dan 10 per detik sisa.

## Pembagian Tugas

| Anggota | Peran | Mengerjakan |
|---|---|---|
| Sabrina | A, Engine | Game, GameLoop, input terminal dan GUI, KeyMap, Command, logging, Makefile, README |
| Kei | B, World | GameMap, Tile, MapLoader, MapValidator, MenuScreen, Map Maker, renderer terminal dan GUI |
| Jevon | C, Player dan Bomb | Player, Bomb, Explosion, PowerUp, Score, boss Cerberus |
| Farrel | D, Enemy dan Boss | Enemy, Boss, Altair, Switch, Gate, Laser Trap |

## Fitur dan Status

| Fitur | Status |
|---|---|
| F00 Inisialisasi, validasi map, restart | Selesai |
| F01 Player | Selesai |
| F02 Bomb | Selesai |
| F03 Explosion | Selesai |
| F04 Block | Selesai |
| F05 Enemy dan Boss | Selesai |
| F06 Power-Up | Selesai |
| F07 Map dan mekanisme Black Fortress | Selesai |
| F08 Score | Selesai |
| F09 Game flow (menu, pause, game over) | Selesai |
| B01 GUI (Swing) | Selesai |
| B02 Bomb Kick | Selesai |
| B03 Map Maker | Selesai |
| B04 Local Co-op | Selesai |
| B05 Design Pattern (Command, Factory, Strategy, State, Template Method) | Selesai |
| BXX Analisis rute tercepat di Map Maker | Selesai |

Reinforced Block, Water, Lava, dan Ice Tile tidak kami buat karena hanya dipakai di map lain (F07.1.6).

BXX: setelah peta disimpan, Map Maker menghitung rute tercepat ke pintu keluar dan ke boss dengan algoritma Dijkstra yang memperhitungkan Gate dan Laser Trap. Algoritma yang sama dipakai untuk memastikan peta bisa diselesaikan.
