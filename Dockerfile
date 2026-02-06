# 1. Use an official Java Development Kit (JDK) base image
FROM eclipse-temurin:21-jdk-alpine

# 2. Set the working directory inside the container
WORKDIR /app

# 3. Copy your local 'src' folder to the container's '/app/src' folder
COPY src ./src

# 4. Compile the Java code
# We navigate into src and compile all files, placing .class files in /app/out
WORKDIR /app/src
RUN javac -d /app/out main/SmartLibrary.java models/*.java services/*.java exceptions/*.java

# 5. Set the directory where the compiled code lives
WORKDIR /app/out

# 6. The command to run your app
CMD ["java", "main.SmartLibrary"]