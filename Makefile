# LL(1) Predictive Parser - Makefile
# Compiler Construction - Assignment 02

JAVAC = javac
JAVA = java
SRC_DIR = src
OUT_DIR = bin
OUTPUT_DIR = output

# Source files
SOURCES = $(SRC_DIR)/Main.java \
          $(SRC_DIR)/Grammar.java \
          $(SRC_DIR)/FirstFollow.java \
          $(SRC_DIR)/Parser.java \
          $(SRC_DIR)/Stack.java \
          $(SRC_DIR)/Tree.java \
          $(SRC_DIR)/ErrorHandler.java

.PHONY: all compile run clean

all: compile run

compile:
	@echo "Compiling..."
	@mkdir -p $(OUT_DIR)
	@mkdir -p $(OUTPUT_DIR)
	$(JAVAC) -d $(OUT_DIR) $(SOURCES)
	@echo "Compilation successful."

run:
	@echo "Running LL(1) Parser..."
	cd $(OUT_DIR) && $(JAVA) Main ../input/grammar2.txt ../input/input_valid.txt

run-grammar1:
	cd $(OUT_DIR) && $(JAVA) Main ../input/grammar1.txt ../input/input_valid.txt

run-grammar2:
	cd $(OUT_DIR) && $(JAVA) Main ../input/grammar2.txt ../input/input_valid.txt

run-grammar3:
	cd $(OUT_DIR) && $(JAVA) Main ../input/grammar3.txt ../input/input_valid.txt

clean:
	@echo "Cleaning..."
	rm -rf $(OUT_DIR)
	rm -f $(OUTPUT_DIR)/*.txt
	@echo "Clean complete."
