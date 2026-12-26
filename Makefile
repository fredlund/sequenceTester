# For building the sequenceTester.jar jar file the normal way.
# Requires a JDK 25 toolchain (see .tool-versions / build.gradle).

all:
	sh ./gradlew build

# For building the javadocs

javadoc:
	sh ./gradlew javadoc


# For running the example test

test:
	sh ./gradlew test

clean:
	sh ./gradlew clean
