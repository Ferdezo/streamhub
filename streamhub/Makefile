.PHONY: install build generate run-backend run-frontend run clean test help

help:
	@echo "StreamHub - Schema-Driven Architecture"
	@echo ""
	@echo "Usage: make <target>"
	@echo ""
	@echo "Targets:"
	@echo "  install       Install frontend dependencies"
	@echo "  build         Build backend and generate all types"
	@echo "  generate      Regenerate Java and TypeScript from schemas"
	@echo "  run-backend   Start Spring Boot backend (port 8080)"
	@echo "  run-frontend  Start React frontend (port 3000)"
	@echo "  run           Start both backend and frontend"
	@echo "  test          Run backend tests"
	@echo "  clean         Clean build artifacts"

install:
	cd frontend && npm install

build: generate
	mvn compile

generate:
	mvn clean compile
	cd frontend && npm run generate-types

run-backend:
	mvn spring-boot:run

run-frontend:
	cd frontend && npm start

run:
	@echo "Starting backend and frontend..."
	@echo "Backend: http://localhost:8080"
	@echo "Frontend: http://localhost:3000"
	@make -j2 run-backend run-frontend

test:
	mvn test

clean:
	mvn clean
	rm -rf frontend/node_modules/.cache
