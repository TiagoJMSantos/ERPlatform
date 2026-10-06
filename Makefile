CP = erp/po-uilib.jar:.
SOURCES = $(shell find erp -name "*.java")

.PHONY: all compile run clean

all: compile

compile:
	javac -cp $(CP) $(SOURCES)

run: compile
	java -cp $(CP) erp.app.App

clean:
	find erp -name "*.class" -delete
