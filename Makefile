ifeq ($(OS),Windows_NT)
GRADLEW ?= gradlew.bat
NPM ?= npm.cmd
else
GRADLEW ?= ./gradlew
NPM ?= npm
endif
PROFILE ?= local

# Имя образа и volume для docker-целей
IMAGE ?= receiptbook:local
DATA_VOLUME ?= receiptbook-data

.PHONY: help run test jacoco build dist create-all-txt-java \
        install frontend-build frontend-test frontend-dev check ci \
        docker-build docker-run

help:
	@echo make run            - запустить приложение (профиль $(PROFILE))
	@echo make test           - прогнать тесты бэкенда
	@echo make jacoco         - обновить отчёт JaCoCo
	@echo make build          - собрать frontend + bootJar
	@echo make dist           - собрать переносимый dist/
	@echo
	@echo make install        - установить зависимости фронтенда (npm ci)
	@echo make frontend-build - собрать фронтенд без переустановки зависимостей
	@echo make frontend-test  - прогнать тесты фронтенда (Vitest)
	@echo make frontend-dev   - запустить Vite dev-сервер (блокирующая команда)
	@echo
	@echo make check          - все тесты: бэкенд + фронтенд
	@echo make ci             - check + build (как в CI/Docker)
	@echo
	@echo make docker-build   - собрать Docker-образ $(IMAGE)
	@echo make docker-run     - запустить образ $(IMAGE) на :8080
	@echo
	@echo Переопределение: make run PROFILE=web, make docker-run IMAGE=my:tag
	@echo Для Windows: make GRADLEW=gradlew.bat NPM=npm.cmd ...

run:
	$(GRADLEW) bootRun --args="--spring.profiles.active=$(PROFILE)"

test:
	$(GRADLEW) test

jacoco:
	$(GRADLEW) jacocoTestReport
	@echo JaCoCo: build/reports/jacoco/test/html/index.html

install:
	cd frontend && $(NPM) ci

frontend-build:
	cd frontend && $(NPM) run build

frontend-test:
	cd frontend && $(NPM) test

frontend-dev:
	cd frontend && $(NPM) run dev

check: test frontend-test

build:
	cd frontend && $(NPM) ci
	cd frontend && $(NPM) run build
	$(GRADLEW) clean bootJar

ci: check build

dist: build
	$(GRADLEW) dist

docker-build:
	docker build -t $(IMAGE) .

docker-run:
	docker run --rm -p 8080:8080 -v $(DATA_VOLUME):/app/data $(IMAGE)

create-all-txt-java:
	find src -type f -name "*.java" -exec cat {} + > all_code.txt
