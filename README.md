# VenueVoyage

### Prerequisites
- **Java 11** or higher
- **Maven 3.6+**

### Installing Maven

#### Windows
1. Download Maven from [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi)
2. Extract the zip file to `C:\Program Files\Maven` Create the folder in Program Files
3. Add Maven to your PATH:
   - Right-click "This PC" → Properties → Advanced system settings
   - Click "Environment Variables"
   - Under "System Variables", find "Path", click "Edit"
   - Click "New" and add: `C:\Program Files\Maven\apache-maven-3.9.11\bin`
   - Click OK to close all dialogs
4. Open a new Command Prompt and verify: `mvn --version`

### Running the Application

#### Using Maven

# Build the project
mvn clean compile

# Run the application
mvn spring-boot:run
