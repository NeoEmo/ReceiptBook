ifeq ($(OS),Windows_NT)
GRADLEW ?= gradlew.bat
NPM ?= npm.cmd
else
GRADLEW ?= ./gradlew
NPM ?= npm
endif
PROFILE ?= local

.PHONY: help run test jacoco build dist create-all-txt-java

help:
	@echo make run     - запустить приложение (профиль $(PROFILE))
	@echo make test    - прогнать тесты
	@echo make jacoco  - обновить отчёт JaCoCo
	@echo make build   - собрать frontend + bootJar
	@echo make dist    - собрать переносимый dist/
	@echo
	@echo Переопределение: make run PROFILE=web
	@echo Для Windows: make GRADLEW=gradlew.bat NPM=npm.cmd ...

run:
	$(GRADLEW) bootRun --args="--spring.profiles.active=$(PROFILE)"

test:
	$(GRADLEW) test

jacoco:
	$(GRADLEW) jacocoTestReport
	@echo JaCoCo: build/reports/jacoco/test/html/index.html

build:
	cd frontend && $(NPM) ci
	cd frontend && $(NPM) run build
	$(GRADLEW) clean bootJar

dist: build
	$(GRADLEW) dist

create-all-txt-java:
	find src -type f -name "*.java" -exec cat {} + > all_code.txt
