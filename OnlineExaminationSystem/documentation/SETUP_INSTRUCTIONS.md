# Online Examination System - Setup Instructions

## System Requirements

- **Operating System**: Windows, Mac, or Linux
- **Java**: JDK 8 or higher
- **Apache Tomcat**: Version 8.0 or higher
- **MySQL**: Version 5.7 or higher
- **Browser**: Chrome, Firefox, Safari, or Edge (latest versions)
- **RAM**: Minimum 4GB
- **Disk Space**: 2GB free space

---

## Installation Steps

### Step 1: Download and Install JDK

1. Visit [Oracle Java Downloads](https://www.oracle.com/java/technologies/downloads/)
2. Download JDK 8 or higher for your operating system
3. Install JDK and set JAVA_HOME environment variable

**For Windows:**
```
JAVA_HOME: C:\Program Files\Java\jdk1.8.0_xxx
PATH: Add %JAVA_HOME%\bin
```

**For Mac/Linux:**
```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk1.8.0_xxx.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH
```

### Step 2: Download and Install Apache Tomcat

1. Visit [Apache Tomcat Downloads](http://tomcat.apache.org/)
2. Download Tomcat 8.0 or higher (Core distribution)
3. Extract to a directory (e.g., C:\tomcat or /opt/tomcat)
4. Set CATALINA_HOME environment variable

**For Windows:**
```
CATALINA_HOME: C:\tomcat
```

**For Mac/Linux:**
```bash
export CATALINA_HOME=/opt/tomcat
export PATH=$CATALINA_HOME/bin:$PATH
```

### Step 3: Download and Install MySQL

1. Visit [MySQL Downloads](https://dev.mysql.com/downloads/mysql/)
2. Download MySQL Community Server for your OS
3. Install and start MySQL service
4. Set root password during installation

**Verify Installation:**
```bash
mysql --version
mysql -u root -p
```

### Step 4: Create Database

1. Open MySQL Command Line or MySQL Workbench
2. Run the database schema script:

```bash
mysql -u root -p < database_schema.sql
```

3. Load sample data:

```bash
mysql -u root -p < sample_data.sql
```

4. Verify database creation:

```bash
mysql -u root -p -e "USE online_exam_system; SHOW TABLES;"
```

### Step 5: Configure Database Connection

Edit `src/main/java/com/oes/utils/DatabaseConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/online_exam_system";
private static final String USER = "root";
private static final String PASSWORD = "your_mysql_password";
```

### Step 6: Download and Configure IDE

**Option A: Using Eclipse**
1. Download Eclipse IDE for Java Developers
2. Import project as "Existing Maven Project"
3. Configure Apache Tomcat runtime in Eclipse

**Option B: Using NetBeans**
1. Download NetBeans IDE
2. Open project from File → Open Project
3. Configure Tomcat server in NetBeans

### Step 7: Add MySQL JDBC Driver

1. Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/)
2. Copy `mysql-connector-java-x.x.x.jar` to:
   - `WebContent/WEB-INF/lib/`
   - Or `$CATALINA_HOME/lib/`

### Step 8: Build and Deploy Project

**Using Eclipse:**
1. Right-click project → Run As → Run on Server
2. Select Apache Tomcat
3. Project will be deployed automatically

**Using NetBeans:**
1. Right-click project → Run
2. NetBeans will build and deploy automatically

**Using Maven (Command Line):**
```bash
mvn clean install
mvn tomcat7:deploy
```

### Step 9: Start Tomcat Server

**For Windows:**
```bash
cd C:\tomcat\bin
startup.bat
```

**For Mac/Linux:**
```bash
cd /opt/tomcat/bin
./startup.sh
```

### Step 10: Access Application

Open web browser and navigate to:
```
http://localhost:8080/OnlineExaminationSystem/
```

---

## Configuration Files

### web.xml (Context Configuration)
Located in `WebContent/WEB-INF/web.xml`

### context.xml (Connection Pool)
Located in `$CATALINA_HOME/conf/context.xml`

---

## Database Connection Troubleshooting

### Issue: Connection refused
**Solution:**
- Verify MySQL service is running
- Check database credentials
- Ensure MySQL port (3306) is accessible

### Issue: JDBC driver not found
**Solution:**
- Verify MySQL JDBC jar is in WEB-INF/lib/
- Restart Tomcat server

### Issue: Database not found
**Solution:**
- Run database schema script
- Verify database name matches in DatabaseConnection.java

---

## Deployment to Production

### Step 1: Create WAR File

**Using Maven:**
```bash
mvn clean package
```

**Using Eclipse:**
- Right-click project → Export → WAR file

### Step 2: Deploy WAR File

1. Copy WAR file to `$CATALINA_HOME/webapps/`
2. Restart Tomcat server
3. Application auto-deploys

### Step 3: Configure MySQL for Remote Access

Edit `/etc/mysql/mysql.conf.d/mysqld.cnf`:
```
bind-address = 0.0.0.0
```

---

## Performance Optimization

### Database:
```sql
-- Create indexes for faster queries
CREATE INDEX idx_user_id ON answers(user_id);
CREATE INDEX idx_exam_id ON results(exam_id);
```

### Tomcat:
Edit `$CATALINA_HOME/conf/server.xml`:
```xml
<Executor name="tomcatThreadPool" namePrefix="catalina-exec-"
    maxThreads="150" minSpareThreads="4"/>
```

---

## Backup and Recovery

### Backup Database:
```bash
mysqldump -u root -p online_exam_system > backup.sql
```

### Restore Database:
```bash
mysql -u root -p online_exam_system < backup.sql
```

---

## SSL/HTTPS Configuration

### Generate SSL Certificate:
```bash
keytool -genkey -alias tomcat -keyalg RSA -keystore keystore.jks -validity 365
```

### Configure in server.xml:
```xml
<Connector port="8443" protocol="HTTP/1.1" SSLEnabled="true"
    maxThreads="150" scheme="https" secure="true"
    keystoreFile="keystore.jks" keystorePass="password"/>
```

---

## Logging and Monitoring

### Enable Logging:
Edit `$CATALINA_HOME/conf/logging.properties`

### Monitor Application:
- Check logs: `$CATALINA_HOME/logs/catalina.out`
- Use JVM monitoring tools
- Monitor database performance

---

## Troubleshooting Checklist

- [ ] JDK installed and JAVA_HOME set
- [ ] Tomcat installed and CATALINA_HOME set
- [ ] MySQL running and accessible
- [ ] Database and tables created
- [ ] DatabaseConnection.java configured
- [ ] MySQL JDBC driver in classpath
- [ ] Tomcat server started
- [ ] Application accessible via browser
- [ ] Login works with demo credentials
- [ ] Can create exams and questions

---

## Support and Resources

- **Java Documentation**: https://docs.oracle.com/javase/
- **Tomcat Documentation**: http://tomcat.apache.org/tomcat-8.0-doc/
- **MySQL Documentation**: https://dev.mysql.com/doc/
- **JDBC Tutorial**: https://docs.oracle.com/javase/tutorial/jdbc/
