SRC_DIR := src
OUT_DIR := out
JAVAC ?= javac

.PHONY: run compile clean submit test

run: compile
	java -cp $(OUT_DIR) Main

ifeq ($(OS),Windows_NT)
compile:
	powershell -NoProfile -Command "if (Test-Path '$(OUT_DIR)') { Remove-Item '$(OUT_DIR)' -Recurse -Force }; New-Item -ItemType Directory -Path '$(OUT_DIR)' | Out-Null; & '$(JAVAC)' -g:lines,vars,source -d '$(OUT_DIR)' (Get-ChildItem -Path '$(SRC_DIR)' -Filter '*.java' | Select-Object -ExpandProperty FullName)"

clean:
	powershell -NoProfile -Command "if (Test-Path '$(OUT_DIR)') { Remove-Item '$(OUT_DIR)' -Recurse -Force }"
else
JAVA_FILES := $(wildcard $(SRC_DIR)/*.java)

compile:
	rm -rf $(OUT_DIR)
	mkdir -p $(OUT_DIR)
	$(JAVAC) -g:lines,vars,source -d $(OUT_DIR) $(JAVA_FILES)

clean:
	rm -rf $(OUT_DIR)
endif

test: compile
	bash test/run_tests.sh

ifeq ($(OS),Windows_NT)
submit:
	powershell -NoProfile -Command "if (Test-Path 'submission') { Remove-Item 'submission' -Recurse -Force }; if (Test-Path 'submission.zip') { Remove-Item 'submission.zip' -Force }; New-Item -ItemType Directory -Path 'submission/src' -Force | Out-Null; Get-ChildItem -Path 'src' -Filter '*.java' | ForEach-Object { Copy-Item $$_.FullName (Join-Path 'submission/src' $$_.Name) -Force }; Compress-Archive -Path 'submission' -DestinationPath 'submission.zip' -Force"
else
submit:
	mkdir -p submission/src
	rm -rf submission/src/*
	cp src/*.java submission/src/
	zip -r submission.zip submission
endif
