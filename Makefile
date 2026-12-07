# Makefile de commodite pour le POC bancaire
# Cibles principales : build, test, package, compose-up, rapports

MVN ?= mvn
TECTONIC ?= tectonic

.PHONY: help build test package run-infra compose-up compose-down report diagrams clean

help:
	@echo "Cibles disponibles :"
	@echo "  make build        Compilation de tous les modules"
	@echo "  make test         Tests unitaires et d'integration"
	@echo "  make package      Construction des jars"
	@echo "  make compose-up   Infrastructure complete (Docker Compose)"
	@echo "  make compose-down Arret de l'infrastructure"
	@echo "  make report       Compilation du rapport LaTeX (Tectonic)"
	@echo "  make diagrams     Rendu des diagrammes Mermaid en PNG"
	@echo "  make clean        Nettoyage Maven"

build:
	$(MVN) -B -DskipTests compile

test:
	$(MVN) -B clean test

package:
	$(MVN) -B -DskipTests package

compose-up:
	docker compose up -d --build

compose-down:
	docker compose down --remove-orphans

report:
	cd docs/rapport && $(TECTONIC) -X compile rapport.tex

diagrams:
	powershell -ExecutionPolicy Bypass -File docs/diagrams/render.ps1

clean:
	$(MVN) -B clean
