# Makefile Nangor Blast
# make / make build : compile src/ ke out/
# make run          : compile lalu jalankan
# make clean        : hapus out/
# Opsi: RELEASE=17 (versi Java), MAIN=nama.Main (kelas utama)

JAVAC   ?= javac
JAVA    ?= java
SRC_DIR := src
OUT_DIR := out
LIB_DIR := lib
MAIN    ?= Main
# xxx: isi versi Java terendah di tim setelah disepakati
RELEASE ?=

# semua .jar di lib/ masuk classpath
LIBS     := $(wildcard $(LIB_DIR)/*.jar)
empty    :=
space    := $(empty) $(empty)
LIB_CP   := $(subst $(space),:,$(LIBS))
CP       := $(OUT_DIR)$(if $(LIBS),:$(LIB_CP))

SOURCES  := $(shell find $(SRC_DIR) -name '*.java')

.PHONY: all build compile run clean

all: build

build: compile

compile: $(SOURCES)
	@mkdir -p $(OUT_DIR)
	$(JAVAC) $(if $(RELEASE),--release $(RELEASE)) -d $(OUT_DIR) -cp "$(CP)" $(SOURCES)

run: compile
	$(JAVA) -cp "$(CP)" $(MAIN)

clean:
	rm -rf $(OUT_DIR)
