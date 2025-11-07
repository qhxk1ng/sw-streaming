# SmallWorlds Server - Development Environment Setup

This repository contains the SmallWorlds multiplayer game server built with Red5 Media Server, Spring Boot, and integrates with Laravel/AMFPHP functionality.

## 🏗️ Architecture Overview

- **Backend**: Red5 Media Server + Spring Boot integration
- **Database**: MySQL/MariaDB with jOOQ code generation
- **Real-time Communication**: Red5 for Flash/ActionScript clients
- **Web Services**: Spring Boot REST APIs
- **Frontend Integration**: Laravel/AMFPHP compatibility layer

## 📋 Prerequisites

### Required Software

1. **Java Development Kit (JDK) 23**
   ```bash
   # macOS (using Homebrew)
   brew install openjdk@23
   
   # Ubuntu/Debian
   sudo apt install openjdk-23-jdk
   
   # Windows - Download from Oracle or use OpenJDK
   ```

2. **Apache Maven 3.8+**
   ```bash
   # macOS
   brew install maven
   
   # Ubuntu/Debian
   sudo apt install maven
   
   # Windows - Download from Apache Maven website
   ```

3. **Red5 Media Server 1.2.3**
   ```bash
   # Download from: https://github.com/Red5/red5-server/releases/tag/v1.2.3
   # Extract to ~/SmallWorlds/boarhat_swms/red5-server
   ```

4. **MySQL/MariaDB Database**
   ```bash
   # macOS
   brew install mariadb
   brew services start mariadb
   
   # Ubuntu/Debian
   sudo apt install mariadb-server
   sudo systemctl start mariadb
   
   # Windows - Download MariaDB installer
   ```

5. **Git**
   ```bash
   # Most systems have git pre-installed
   git --version
   ```

## 🚀 Initial Setup

### 1. Clone the Repository

```bash
git clone https://github.com/justhecool/SW-Red5.git
cd SW-Red5

# Ensure .env files are ignored by git
echo ".env" >> .gitignore
echo ".env.*" >> .gitignore
```

### 2. Environment Configuration

Create a `.env` file in the Red5 server directory (`~/SmallWorlds/boarhat_swms/red5-server/.env`):

```bash
# Server Configuration
SERVERIP=your_server_ip
LOCALIP=127.0.0.1
TS_NAS=your_tailscale_ip
LOCAL_NAS=your_local_nas_ip
WEBSITE=https://your-domain.com
LOCAL=http://localhost:9000
WS_SECRET=your_websocket_secret

# Database Configuration
DB_HOST=your_db_host
DB_PORT=3306
DB_NAME=sw
DB_USER=your_db_user
DB_PASSWORD=your_secure_password
```

**Important**: Never commit the `.env` file to version control! Add it to `.gitignore`.

### 3. Database Setup

Go to the `Database/` directory and follow the instructions in the `README.md` file to set up your database schema and initial data.
[Database/README.md](../Database/README.md)



### 4. System Environment Variables

Set up your Java environment:

```bash
# Add to ~/.bash_profile or ~/.zshrc
export JAVA_HOME=/opt/homebrew/opt/openjdk@23/bin/java  # macOS with Homebrew
export RED5_HOME=~/SmallWorlds/boarhat_swms/red5-server
export PATH=$JAVA_HOME:$RED5_HOME:$PATH
```

**Note**: The application now uses a `.env` file for configuration instead of hardcoded values. Make sure your `.env` file is properly configured in the Red5 server directory.

### 5. Build the Project

```bash
# Navigate to server directory
cd server

# Clean and package the application
mvn clean package

# This will create target/swms-server-0.7.jar
```

## 🔧 Development Setup

### IDE Configuration

**IntelliJ IDEA (Recommended)**
1. Open the project root folder (`SW-Red5`)
2. IDE should auto-detect Maven project in `server/` directory
3. Set Project SDK to Java 23
4. Configure `build.sh` as an External Tool:
   - Go to **File → Settings → Tools → External Tools**
   - Click **+** to add new tool
   - **Name**: `Build & Deploy`
   - **Program**: `bash`
   - **Arguments**: `$ProjectFileDir$/misc/build.sh`
   - **Working directory**: `$ProjectFileDir$`
5. Enable annotation processing for Spring Boot
6. Install Spring Boot plugin if not already installed

**Visual Studio Code**
1. Install Java Extension Pack
2. Install Spring Boot Extension Pack  
3. Open project folder
4. Configure Java path in settings

### Database Schema Generation

The project uses jOOQ for type-safe database access. To regenerate database classes:

```bash
# Run jOOQ code generation (if you have jOOQ configured)
mvn jooq:generate

# Or manually update the database schema and rebuild
```

### Red5 Plugin Deployment

#### Preferred Method: IntelliJ Build Script
The `build.sh` script automates the entire build and deployment process:

**In IntelliJ IDEA:**
1. Use the configured External Tool: **Tools → External Tools → Build & Deploy**
2. Or run directly from terminal: `bash misc/build.sh`

This script will:
- Set correct JAVA_HOME and RED5_HOME paths
- Navigate to server directory
- Run `mvn clean package`
- Move the generated `swms-server-0.7.jar` to Red5 plugins directory
- Confirm successful deployment

**Manual deployment (if needed):**
```bash
# 1. Navigate to server directory
cd server

# 2. Build project
mvn clean package

# 3. Copy plugin to Red5
cp target/swms-server-0.7.jar ~/SmallWorlds/boarhat_swms/red5-server/plugins/

# 4. Start Red5 server
cd ~/SmallWorlds/boarhat_swms/red5-server
./red5.sh start
```

## 🏃‍♂️ Running the Application

### Development Mode

1. **Build and Deploy Plugin:**
   ```bash
   # Use IntelliJ External Tool or run directly
   bash misc/build.sh
   ```

2. **Start Red5 Server:**
   ```bash
   cd ~/SmallWorlds/boarhat_swms/red5-server
   ./red5.sh start
   ```

3. **Access Points:**
   - Red5 Server: `rtmp://localhost:1935/swms`
   - Red5 Console: `http://localhost:5080/`
   - Plugin Status: Check Red5 logs for successful plugin loading

### Production Deployment

1. **Create Production .env file:**
   ```bash
   # Copy and modify .env file for production
   cp ~/SmallWorlds/boarhat_swms/red5-server/.env ~/SmallWorlds/boarhat_swms/red5-server/.env.prod
   # Edit .env.prod with production values
   ```

2. **Build production JAR:**
   ```bash
   mvn clean package -Pprod
   ```

3. **Deploy to production server:**
   - Copy `.env.prod` to production Red5 server directory as `.env`
   - Deploy `swms-server-0.7.jar` to Red5 plugins directory
   - Ensure production database is accessible
   - Start Red5 with production configuration

**Security**: Never commit `.env` files to version control. Use secure methods to transfer production environment files.

## 🧪 Testing

### Unit Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserDaoImplTest
```

### Integration Tests
```bash
# Run integration tests
mvn verify

# Test Red5 connectivity
# Use Flash/ActionScript client or Red5 demos
```

## 📁 Project Structure

```
SW-Red5/
├── misc/
│   └── build.sh             # Automated build and deployment script
├── server/
│   ├── pom.xml              # Maven configuration
│   ├── src/main/java/com/smallworlds/
│   │   ├── README.md        # This file
│   │   ├── SwmsCore.java    # Main Red5 application adapter
│   │   ├── ActionHandler.java # Game action processing
│   │   ├── HandlerChat.java # Chat system handler
│   │   ├── daoimpl/         # Database access objects
│   │   ├── entities/        # JPA entities
│   │   ├── service/         # Business logic services
│   │   ├── listeners/       # Red5 event listeners
│   │   ├── util/            # Utility classes (includes ConnectionConfiguration)
│   │   └── db/              # jOOQ generated database classes
│   └── target/              # Built artifacts (swms-server-0.7.jar)
└── red5-server/             # Red5 Media Server installation
    ├── .env                 # Environment configuration (DO NOT COMMIT!)
    └── plugins/             # Plugin deployment directory
```

## 🐛 Troubleshooting

### Common Issues

**1. Database Connection Failed**
```bash
# Check if MariaDB is running
brew services list | grep mariadb  # macOS
sudo systemctl status mariadb      # Linux

# Verify .env file exists and has correct permissions
ls -la ~/SmallWorlds/boarhat_swms/red5-server/.env

# Test connection manually (use values from your .env file)
mysql -u your_db_user -p -h your_db_host -P your_db_port api

# Check Red5 logs for connection errors
tail -f ~/SmallWorlds/boarhat_swms/red5-server/log/red5.log
```

**2. Red5 Plugin Not Loading**
```bash
# Check Red5 logs
tail -f ~/SmallWorlds/boarhat_swms/red5-server/log/red5.log

# Verify plugin deployment
ls -la ~/SmallWorlds/boarhat_swms/red5-server/plugins/

# Check if swms-server-0.7.jar exists
file ~/SmallWorlds/boarhat_swms/red5-server/plugins/swms-server-0.7.jar
```

**3. Java Version Issues**
```bash
# Check Java version
java -version
javac -version

# Ensure JAVA_HOME is set correctly
echo $JAVA_HOME
```

**4. Maven Build Failures**
```bash
# Clean Maven cache
mvn dependency:purge-local-repository

# Reload dependencies
mvn dependency:resolve
```

### Debug Mode

Enable debug logging by adding to your IDE or command line:
```bash
java -jar -Dlogging.level.com.smallworlds=DEBUG target/smallworlds-integrated-1.0.0.jar
```

## 🤝 Contributing

### Code Style
- Use 4 spaces for indentation
- Follow Java naming conventions
- Add JavaDoc comments for public methods
- Use SLF4J for logging (avoid System.out.println)

### Pull Request Process
1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature-name`
3. Make your changes and commit: `git commit -m "Add your feature"`
4. Run tests: `mvn test`
5. Push to your fork: `git push origin feature/your-feature-name`
6. Create a Pull Request

### Development Workflow
1. Pull latest changes: `git pull origin master`
2. Create feature branch: `git checkout -b feature/your-feature-name`
3. Make changes to Java code
4. Build and deploy: Use **Tools → External Tools → Build & Deploy** in IntelliJ
5. Test with Red5 server
6. Commit changes: `git commit -m "Your changes"`
7. Push and create PR

## 📚 Additional Resources

- [Red5 Documentation](https://red5pro.com/docs/)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [jOOQ Documentation](https://www.jooq.org/doc/latest/manual/)
- [Maven Documentation](https://maven.apache.org/guides/)

## 🔐 Security Notes

- **Never commit `.env` files to version control** - Add `.env` to `.gitignore`
- **Use strong passwords** for database and WS_SECRET
- **Rotate secrets regularly**, especially WS_SECRET and DB_PASSWORD  
- **Restrict database access** - Use specific user accounts, not root
- **Secure file permissions** - Set `.env` file to `chmod 600` (owner read/write only)
- **Use HTTPS/TLS** in production for all web endpoints
- **Regularly update dependencies** for security patches

### Environment File Security
```bash
# Set secure permissions on .env file
chmod 600 ~/SmallWorlds/boarhat_swms/red5-server/.env

# Verify permissions
ls -la ~/SmallWorlds/boarhat_swms/red5-server/.env
# Should show: -rw------- (600)
```

## 📞 Support

For development questions or issues:
1. Check existing GitHub issues
2. Create a new issue with reproduction steps
3. Include relevant log files and configuration

---

**Happy Coding! 🎮**
