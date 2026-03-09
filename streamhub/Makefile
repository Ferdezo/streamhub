.PHONY: install build run-backend run-frontend run clean test help

help:
	@echo "StreamHub - Manual Implementation (No Code Generation)"
	@echo ""
	@echo "Usage: make <target>"
	@echo ""
	@echo "Targets:"
	@echo "  install       Install frontend dependencies"
	@echo "  build         Build backend"
	@echo "  run-backend   Start Spring Boot backend (port 8080)"
	@echo "  run-frontend  Start React frontend (port 3000)"
	@echo "  run           Start both backend and frontend"
	@echo "  test          Run backend tests"
	@echo "  clean         Clean build artifacts"
	@echo ""
	@echo "NOTE: This is manual implementation - no code generation."
	@echo "Adding a field requires changes to multiple files:"
	@echo "  - Java session class (e.g., NetflixSession.java)"
	@echo "  - Java enum if needed (e.g., VideoQuality.java)"
	@echo "  - TypeScript types (generated.ts)"
	@echo "  - TypeScript config (PROVIDER_CONFIG, SESSION_FIELDS)"

install:
	cd frontend && npm install

build:
	mvn compile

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
