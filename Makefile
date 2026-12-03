# Nangor Blast - IF2010 K01 J
# Butuh JDK 17+ dan jar di folder lib: lanterna, slf4j-api, slf4j-simple.
# Di Windows jalankan lewat Git Bash atau WSL.

JAVAC := javac
JAVA  := java
SRC   := src
BIN   := bin
LIB   := lib
MAIN  := nangorblast.Main

ifeq ($(OS),Windows_NT)
  SEP := ;
else
  SEP := :
endif

SOURCES := $(shell find $(SRC) -name '*.java')
CP      := $(BIN)$(SEP)$(LIB)/*

# log ditulis ke file, bukan ke layar, supaya tampilan terminal tidak berantakan
LOG_LEVEL ?= info
JVM_OPTS  := -Dorg.slf4j.simpleLogger.logFile=logs/nangor-blast.log \
             -Dorg.slf4j.simpleLogger.defaultLogLevel=$(LOG_LEVEL) \
             -Dorg.slf4j.simpleLogger.showThreadName=true \
             -Dorg.slf4j.simpleLogger.showDateTime=true \
             -Dorg.slf4j.simpleLogger.dateTimeFormat=HH:mm:ss.SSS

.PHONY: all build run run-gui debug clean

all: build

build:
	@mkdir -p $(BIN)
	$(JAVAC) -encoding UTF-8 -Xlint:all -Xlint:-serial -d $(BIN) -cp "$(LIB)/*" $(SOURCES)

run: build
	@mkdir -p logs
	$(JAVA) $(JVM_OPTS) -cp "$(CP)" $(MAIN)

run-gui: build
	@mkdir -p logs
	$(JAVA) $(JVM_OPTS) -cp "$(CP)" $(MAIN) --gui

debug:
	$(MAKE) run LOG_LEVEL=debug

clean:
	rm -rf $(BIN) logs
