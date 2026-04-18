PROJECT_DIR := $(dir $(abspath $(lastword $(MAKEFILE_LIST))))
SRC_DIR := $(PROJECT_DIR)src
OUT_DIR := $(PROJECT_DIR)out
JAVA_FILES := $(shell find "$(SRC_DIR)" -name '*.java')
JAVAC := $(shell command -v javac 2>/dev/null)

.PHONY: run compile clean submit test

run: compile
	java -cp "$(OUT_DIR)" Main

compile:
	rm -rf "$(OUT_DIR)"
	mkdir -p "$(OUT_DIR)"
	$(JAVAC) -g:lines,vars,source -d "$(OUT_DIR)" $(JAVA_FILES)

clean:
	rm -rf "$(OUT_DIR)"

test: compile
	bash "$(PROJECT_DIR)test/run_tests.sh"

submit:
	mkdir -p submission/src
	rm -rf submission/src/*
	find src -name '*.java' | while read -r file; do mkdir -p "submission/src/$$(dirname "$$file")"; cp "$$file" "submission/src/$$file"; done
	zip -r submission.zip submission
