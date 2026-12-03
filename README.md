# Nangor Blast

Game Bomberman yang kami buat dengan Java untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026 (ITB), kelompok K01-J. Map yang kami kerjakan adalah tipe E, The Black Fortress.

Pemain memasang bom untuk mengalahkan 5 musuh dan 2 boss (Cerberus, lalu Altair), kemudian keluar lewat pintu sebelum waktu 300 detik habis. Game bisa dijalankan di terminal atau di GUI.

## Kebutuhan

- JDK 17 atau lebih baru
- `make` (opsional, cara tanpa make ada di bawah)

Library (Lanterna dan SLF4J) sudah ada di folder `lib/`.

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

Hapus `--gui` kalau mau versi terminal. Di Windows lebih enak pakai `--gui`. Di Linux atau macOS, ganti `;` di classpath dengan `:`.

Log game disimpan di `logs/nangor-blast.log`, tidak ditampilkan di layar.

## Kontrol

Di menu, ketik angka pilihan atau pakai `W`/`S` (atau panah) lalu Enter.

| Aksi | Pemain 1 | Pemain 2 (co-op) |
|---|---|---|
| Gerak | W A S D | I J K L atau panah |
| Pasang bom | B | N |
| Ganti jenis bom | E | M |
| Meledakkan Remote Bomb | Q | U |
| Tendang bom | F | O |
| Pause | P atau ESC | P atau ESC |

Co-op dimainkan berdua di satu keyboard. Kalau dua tombol yang ditekan bersamaan tidak terbaca, itu batasan keyboard atau sistem operasinya.

Map Maker ada di menu utama. Tombolnya: `W A S D` gerak, `Spasi` pasang, `E` ganti brush, `F` simpan dan lihat rute tercepat, `R` ganti rute, `P` simpan lalu main, `ESC` keluar. Peta cuma bisa disimpan kalau lolos validasi.

## Cara Main Singkat

- Awalnya ada 3 nyawa (maksimal 5), 1 bom, dan jangkauan ledakan 1.
- Block `D` bisa dihancurkan dan punya peluang 30% menjatuhkan power-up: Bomb Up, Fire Up, Speed Up, Remote Detonator, atau Heart.
- Injak Switch untuk membuka Gate dan mematikan Laser Trap selama 6 detik. Sebelum laser menyala lagi ada peringatan 1 detik.
- Boss cuma bisa dilukai selama 4 detik pertama setelah selesai menyerang.
- Skor: 100 per musuh biasa, 250 per boss, plus bonus 100 per nyawa sisa dan 10 per detik sisa.

## Pembagian Tugas

| Anggota | Peran | Mengerjakan |
|---|---|---|
| Sabrina | A, Engine | Game, GameLoop, input terminal dan GUI, KeyMap, Command, logging, Makefile, README |
| Kei | B, World | GameMap, Tile, MapLoader, MapValidator, MenuScreen, Map Maker, renderer terminal dan GUI |
| Jevon | C, Player dan Bomb | Player, Bomb, Explosion, PowerUp, Score, boss Cerberus |
| Farrel | D, Enemy dan Boss | Enemy, Boss, Altair, Switch, Gate, Laser Trap |

## Fitur

Yang bertanda [x] sudah jadi.

- [x] F00 Inisialisasi, validasi map, restart
- [x] F01 Player
- [x] F02 Bomb
- [x] F03 Explosion
- [x] F04 Block (Indestructible dan Destructible)
- [x] F05 Enemy dan Boss
- [x] F06 Power-Up
- [x] F07 Map dan mekanisme Black Fortress
- [x] F08 Score
- [x] F09 Game flow (menu, pause, game over)
- [x] B01 GUI dengan Swing
- [x] B02 Bomb Kick
- [x] B03 Map Maker
- [x] B04 Local Co-op
- [x] B05 Design Pattern (Command, Factory, Strategy, State, Template Method)
- [x] BXX Rute tercepat di Map Maker

Reinforced Block, Water, Lava, dan Ice Tile tidak kami buat karena dipakai di map lain, bukan map E.

BXX: Map Maker bisa menghitung rute tercepat ke pintu keluar dan ke boss (algoritma Dijkstra, sudah memperhitungkan Gate dan Laser Trap). Hasilnya dipakai juga untuk memastikan peta bisa diselesaikan.
