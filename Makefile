SRC_DIR := src
OUT_DIR := out
JAVAC ?= javac

.PHONY: run compile clean submit test

run: compile
	java -cp $(OUT_DIR) Main

ifeq ($(OS),Windows_NT)
compile:
	powershell -NoProfile -Command "if (Test-Path '$(OUT_DIR)') { Remove-Item '$(OUT_DIR)' -Recurse -Force }; New-Item -ItemType Directory -Path '$(OUT_DIR)' | Out-Null; $$javaFiles = Get-ChildItem -Path '$(SRC_DIR)' -Filter '*.java' -Recurse | Select-Object -ExpandProperty FullName; & '$(JAVAC)' -g:lines,vars,source -d '$(OUT_DIR)' $$javaFiles"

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
	powershell -NoProfile -Command "if (Test-Path 'submission') { Remove-Item 'submission' -Recurse -Force }; New-Item -ItemType Directory -Path 'submission/src' -Force | Out-Null; Copy-Item 'src/*' 'submission/src' -Recurse -Force; if (Test-Path 'submission.zip') { try { Remove-Item 'submission.zip' -Force -ErrorAction Stop } catch { Write-Error 'submission.zip 被占用，无法覆盖。请关闭占用该文件的程序后重试。'; exit 1 } }; tar -a -cf submission.zip -C . submission; if ($$LASTEXITCODE -ne 0) { exit $$LASTEXITCODE }; Write-Output 'Created submission.zip'"
else
submit:
	mkdir -p submission/src
	rm -rf submission/src/*
	cp -r src/* submission/src/
	zip -r submission.zip submission
endif
