# Nangor Blast

<p align="center">
  <img src="readme-assets/header.png" alt="Nangor Blast - Kelompok J K01" width="800">
</p>

Game Bomberman ini dibuat menggunakan Java untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek. Kelompok K01-J menggunakan map tipe E, yaitu The Black Fortress.

Pemain harus memasang bom untuk mengalahkan 5 musuh dan 2 boss, yaitu Cerberus dan Altair. Setelah itu, pemain harus menemukan pintu keluar dalam waktu 300 detik. Game ini bisa dimainkan melalui terminal maupun GUI.

## Tampilan

<!-- Cara menambah gambar: simpan file PNG di folder readme-assets/, lalu tulis baris ![keterangan](readme-assets/nama-file.png) di sini -->

**Menu utama.** Pilihan permainan, co-op, Map Maker, dan cara bermain.

![Menu utama](readme-assets/menu.png)

**Gameplay.** Peta Black Fortress dengan Switch, Gate, Laser Trap, dan boss Cerberus.

![Gameplay](readme-assets/gameplay.png)

**Co-op.** Dua pemain pada satu keyboard.

![Co-op](readme-assets/coop.png)

**Map Maker.** Peta buatan sendiri dengan rute tercepat ke pintu keluar (titik merah).

![Map Maker](readme-assets/map-maker.png)

## Tim dan Pembagian Tugas

<!-- Ganti [NIM] dan USERNAME dengan data asli. Tulis nama lengkap untuk Kei, Jevon, dan Farrel. Hapus komentar ini setelah selesai. -->

| Nama | NIM | Peran | Mengerjakan |
|---|---|---|---|
| [Sabrina Aurelyn Sibarani](https://github.com/sabsibb) | [NIM] | A, Engine | Game, GameLoop, input terminal dan GUI, KeyMap, Command, logging, Makefile, README |
| [Keisha Nazla Ananta Putri](https://github.com/keishaanazla-glitch) | [18225059] | B, World | GameMap, Tile, MapLoader, MapValidator, MenuScreen, Map Maker, renderer terminal dan GUI |
| [Jevon Cleverivello Aritonang](https://github.com/jevoncleverr) | [18225051] | C, Player dan Bomb | Player, Bomb, Explosion, PowerUp, Score, boss Cerberus |
| [Farrel Garuda Haryono](https://github.com/Fargudd) | [18225121] | D, Enemy dan Boss | Enemy, Boss, Altair, Switch, Gate, Laser Trap |

## Fitur yang Sudah Selesai

- F00 Inisialisasi, validasi map, dan restart
- F01 Player
- F02 Bomb
- F03 Explosion
- F04 Block (Indestructible dan Destructible)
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
- BXX Rute tercepat di Map Maker: setelah peta disimpan, Map Maker menghitung rute tercepat ke pintu keluar dan ke boss dengan algoritma Dijkstra, termasuk Gate dan Laser Trap

Reinforced Block, Water, Lava, dan Ice Tile tidak diimplementasikan karena hanya digunakan pada map lain, bukan map E.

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

Hapus `--gui` untuk menjalankan versi terminal. Di Windows disarankan memakai `--gui`. Di Linux atau macOS, ganti `;` pada classpath dengan `:`. Game harus dijalankan dari folder repo supaya folder `assets/` dan `config/` terbaca.

## Kontrol

Di menu, ketik angka pilihan atau gunakan `W`/`S` (atau panah) lalu Enter.

| Aksi | Pemain 1 | Pemain 2 (co-op) |
|---|---|---|
| Gerak | W A S D | I J K L atau panah |
| Pasang bom | B | N |
| Ganti jenis bom | E | M |
| Meledakkan Remote Bomb | Q | U |
| Tendang bom | F | O |
| Pause | P atau ESC | P atau ESC |

Mode co-op dimainkan berdua pada satu keyboard. Jika dua tombol yang ditekan bersamaan tidak terbaca, hal itu merupakan batasan keyboard atau sistem operasi.

Map Maker dibuka dari menu utama. Tombolnya: `W A S D` untuk gerak, `Spasi` untuk memasang, `E` untuk ganti brush, `F` untuk menyimpan dan melihat rute tercepat, `R` untuk ganti rute, `P` untuk menyimpan lalu bermain, dan `ESC` untuk keluar. Peta hanya dapat disimpan jika lolos validasi.

## Cara Bermain

- Pemain mulai dengan 3 nyawa (maksimal 5), 1 bom, dan jangkauan ledakan 1.
- Block `D` dapat dihancurkan dan punya peluang 30% menjatuhkan power-up: Bomb Up, Fire Up, Speed Up, Remote Detonator, atau Heart.
- Switch yang diinjak membuka Gate dan mematikan Laser Trap selama 6 detik. Sebelum laser menyala lagi ada peringatan selama 1 detik.
- Boss hanya bisa dilukai selama 4 detik pertama setelah selesai menyerang.
- Skor: 100 per musuh biasa, 250 per boss, ditambah bonus 100 per nyawa sisa dan 10 per detik sisa.

## Aset dan Kredit

Gambar GUI memakai aset berlisensi CC0. Daftar sumbernya ada di [`assets/CREDITS.txt`](assets/CREDITS.txt).

## Dokumen

<!-- Setelah PDF masuk ke folder doc/, ubah baris di bawah menjadi tautan, contoh: [Buklet](doc/nama-file-buklet.pdf) -->

Buklet dan log activity (PDF) ada di folder `doc/`.
