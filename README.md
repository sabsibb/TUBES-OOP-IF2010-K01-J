# Nangor Blast

Game Bomberman berbasis CLI, dibuat dengan Java untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026 (ITB). Map yang dikerjakan: tipe E (Black Fortress).

Status: Milestone 1 (kerangka kelas dan dokumen). Logika game menyusul di Milestone 2.

## Struktur Folder

```
.
├── Makefile      # compile, run, clean
├── src/          # kode Java
├── config/       # file peta dan konfigurasi
├── doc/          # dokumen PDF
└── lib/          # library (.jar)
```

## Persyaratan

- JDK (versi nanti diisi)
- make
- Library terminal (nanti diisi: JLine atau Lanterna), taruh jar-nya di `lib/`

Di Windows, pakai WSL atau Git Bash.

## How to Run

Build:

```
make build
```

atau cukup `make`.

Run (build lalu jalankan):

```
make run
```

Clean (hapus hasil compile):

```
make clean
```

Kelas utama: `Main` (nanti diubah kalau pakai package). Kalau pakai package: `make run MAIN=nama.Main`.

## Kontrol

| Aksi | Pemain 1 | Pemain 2 (bonus) |
|---|---|---|
| Gerak | W A S D | I J K L |
| Pasang bomb | B | O |
| Pilih jenis bomb | E | U |
| Detonasi Remote Bomb | Q | Y |
| Tendang bomb (bonus) | F | H |
| Pause | P | P |

## Pembagian Tugas

| Anggota | Peran | Tanggung jawab |
|---|---|---|
| Sabrina | A, Engine | Game, GameState, GameLoop, InputHandler, KeyMap, Command, GameTimer, logging, Makefile, README |
| Kei | B, World | GameMap, Tile, Block, MapLoader, MapValidator, MenuScreen, Renderer |
| Jevon | C, Player dan Bomb | Player, Bomb, Explosion, PowerUp, Score, boss Cerberus |
| Farrel | D, Enemy dan Boss | Enemy, Boss, Altair, tile khusus (Switch, Gate, Laser Trap) |

`Position`, `Direction`, dan `Entity` dibuat bersama.

## Fitur dan Status

Status: Belum, Kerangka, Sebagian, Selesai.

| Fitur | Pemilik | Status |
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
