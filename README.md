# Nangor Blast

Game Bomberman berbasis terminal (CLI) yang ditulis dengan Java. Dibuat untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026, Institut Teknologi Bandung.

Kelompok kami mengerjakan **map tipe E: Black Fortress**. Pemain mengendalikan Deeper, memasang bomb untuk menghancurkan blok dan musuh, lalu mengalahkan dua boss berurutan (Cerberus dan Altair) sebelum menuju pintu keluar.

Status saat ini: **Milestone 1** (kerangka kelas dan dokumen). Logika permainan lengkap menyusul di Milestone 2.

## Kebutuhan

- JDK xxx atau lebih baru (versi terendah yang dipakai tim, belum disepakati)
- `make`
- Library terminal xxx (JLine atau Lanterna, belum diputuskan), jar-nya ada di folder `lib/`

Di Windows, jalankan lewat WSL, Git Bash, atau MSYS2 karena Makefile memakai `find` dan `rm`.

## Cara compile dan menjalankan

```
make          # compile semua kode di src/ ke folder out/
make run      # compile lalu jalankan game
make clean    # hapus folder out/
```

Kelas utama: xxx (sementara `Main`). Kalau memakai package, jalankan `make run MAIN=xxx.Main`.

## Kontrol

| Aksi | Pemain 1 | Pemain 2 (mode bonus) |
|---|---|---|
| Gerak atas / kiri / bawah / kanan | W A S D | I J K L |
| Pasang bomb | B | O |
| Pilih jenis bomb | E | U |
| Detonasi Remote Bomb | Q | Y |
| Tendang bomb (bonus) | F | H |
| Pause | P | P |

## Struktur folder

| Folder / file | Isi |
|---|---|
| `src/` | Kode Java |
| `config/` | File peta (peta E) dan konfigurasi lain yang dimuat program |
| `doc/` | Dokumen PDF: pembagian tugas dan class diagram |
| `lib/` | Library pihak ketiga (jar) |
| `Makefile` | Aturan compile, run, dan clean |

## Pembagian tugas

| Anggota | Peran | Tanggung jawab |
|---|---|---|
| Sabrina | A, Engine | Game, GameState, GameLoop, InputHandler, KeyMap, Command, GameTimer, Updatable, Resettable, logging, Makefile, README |
| Kei | B, World | GameMap, Tile, Block, MapLoader, MapValidator, InvalidMapException, MenuScreen, Renderer |
| Jevon | C, Player dan Bomb | Player, Bomb dan turunannya, Explosion, PowerUp, PowerUpSpawner, Score, boss Cerberus |
| Farrel | D, Enemy dan Boss | Enemy, PatrolEnemy, ChaseEnemy, Boss, Altair, tile khusus (Switch, Gate, Laser Trap) |

`Position`, `Direction`, dan `Entity` dibuat bersama dan di-commit oleh Sabrina.

## Daftar fitur dan status

Status: Belum, Kerangka (kelas sudah ada, logika belum), Sebagian, Selesai.

| Fitur | Penanggung jawab | Status |
|---|---|---|
| F00 Inisialisasi, validasi map, restart | A, B | Belum |
| F01 Player | C | Belum |
| F02 Bomb | C | Belum |
| F03 Explosion | C | Belum |
| F04 Block | B | Belum |
| F05 Enemy dan Boss | D (Cerberus: C) | Belum |
| F06 Power-Up | C | Belum |
| F07 Map dan mekanisme Black Fortress | B, D | Belum |
| F08 Score | C | Belum |
| F09 Game flow (menu, state, game over, pause) | A, B | Belum |
| B01 GUI | A, B | Belum |
| B02 Bomb Kick | C | Belum |
| B03 Map Maker | B | Belum |
| B04 Local Multiplayer | C, A | Belum |
| B05 Design Pattern | Semua | Belum |
| BXX Kreativitas (high score) | A | Belum |
