.PHONY: all help setup-client setup-server server client run-all test clean

all: help

help:
	@echo "========================================================"
	@echo "        THE LABYRINTH OF ALEXANDRIA - MAKEFILE"
	@echo "========================================================"
	@echo "  make setup-client  - Install Angular frontend dependencies"
	@echo "  make setup-server  - Verify Java & build backend wrapper"
	@echo "  make server        - Start Spring Boot backend (Port 8080)"
	@echo "  make client        - Start Angular frontend (Port 4200)"
	@echo "  make run-all       - Start BOTH backend and frontend at once"
	@echo "  make test          - Run JUnit tests & JaCoCo coverage"
	@echo "  make clean         - Clean build artifacts and dependencies"
	@echo "========================================================"

# Setup Frontend
setup-client:
	@echo "Installing Angular dependencies..."
	cd client && npm install

# Setup Backend
setup-server:
	@echo "Checking Java environment..."
	@if ! command -v java >/dev/null 2>&1; then \
		echo "Error: Java 17+ is not installed. Please install JDK 17."; \
		exit 1; \
	fi
	@echo "Verifying Maven Wrapper..."
	cd server && mvn -v
	@echo "Backend setup verified successfully!"

server:
	cd server && mvn spring-boot:run

client:
	cd client && npm run ng serve

# Runs both backend and frontend concurrently
run-all:
	@echo "Starting Spring Boot backend and Angular frontend concurrently..."
	@(cd server && mvn spring-boot:run) & (cd client && npm run ng serve)

test:
	cd server && mvn clean test jacoco:report

clean:
	cd server && mvn clean
	rm -rf client/node_modules client/dist
