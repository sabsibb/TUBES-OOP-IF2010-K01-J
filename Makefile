# Makefile Nangor Blast
# Pemakaian:
#   make          compile semua kode di src/ ke out/
#   make run      compile (kalau perlu) lalu jalankan game
#   make clean    hapus folder out/
#
# Butuh JDK dan make. Di Windows pakai WSL, Git Bash, atau MSYS2.
# Contoh: make RELEASE=17   atau   make run MAIN=xxx.Main

JAVAC   ?= javac
JAVA    ?= java
SRC_DIR := src
OUT_DIR := out
LIB_DIR := lib
MAIN    ?= Main
# xxx: isi versi Java terendah di tim (misal 17 atau 21) setelah disepakati.
# Selama kosong, javac memakai versi JDK yang terpasang.
RELEASE ?=

# Semua .jar di lib/ otomatis ikut ke classpath (kosong kalau lib/ belum ada isinya).
LIBS     := $(wildcard $(LIB_DIR)/*.jar)
empty    :=
space    := $(empty) $(empty)
LIB_CP   := $(subst $(space),:,$(LIBS))
CP       := $(OUT_DIR)$(if $(LIBS),:$(LIB_CP))

SOURCES  := $(shell find $(SRC_DIR) -name '*.java')

.PHONY: all compile run clean

all: compile

compile: $(SOURCES)
	@mkdir -p $(OUT_DIR)
	$(JAVAC) $(if $(RELEASE),--release $(RELEASE)) -d $(OUT_DIR) -cp "$(CP)" $(SOURCES)

run: compile
	$(JAVA) -cp "$(CP)" $(MAIN)

clean:
	rm -rf $(OUT_DIR)
