SRC_DIR := src
OUT_DIR := out
JAVAC ?= javac

.PHONY: run compile clean submit test

run: compile
	java -cp $(OUT_DIR) Main

ifeq ($(OS),Windows_NT)
compile:
	powershell -NoProfile -Command "if (Test-Path '$(OUT_DIR)') { Remove-Item '$(OUT_DIR)' -Recurse -Force }; New-Item -ItemType Directory -Path '$(OUT_DIR)' | Out-Null; & '$(JAVAC)' -g:lines,vars,source -d '$(OUT_DIR)' (Get-ChildItem -Recurse -Path '$(SRC_DIR)' -Filter '*.java' | Select-Object -ExpandProperty FullName)"

clean:
	powershell -NoProfile -Command "if (Test-Path '$(OUT_DIR)') { Remove-Item '$(OUT_DIR)' -Recurse -Force }"
else
JAVA_FILES := $(shell find $(SRC_DIR) -name '*.java')

compile:
	rm -rf $(OUT_DIR)
	mkdir -p $(OUT_DIR)
	$(JAVAC) -g:lines,vars,source -d $(OUT_DIR) $(JAVA_FILES)

clean:
	rm -rf $(OUT_DIR)
endif

test: compile
	bash test/run_tests.sh

submit:
	mkdir -p submission/src
	rm -rf submission/src/*
	find src -name '*.java' | while read -r file; do mkdir -p "submission/src/$$(dirname "$$file")"; cp "$$file" "submission/src/$$file"; done
	zip -r submission.zip submission
