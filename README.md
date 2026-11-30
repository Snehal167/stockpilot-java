### Architecture Overview

StockPilot is deployed on AWS using a three-tier architecture within a custom Amazon VPC with one public subnet and two private subnets.

- **Public Subnet:** Hosts the Proxy EC2 instance to handle incoming user requests.
- **Private Subnet 1:** Hosts the Application EC2 instance running the Java application on Apache Tomcat.
- **Private Subnet 2:** Hosts the Database Server running MySQL.
- **Internet Gateway:** Provides internet connectivity to the public subnet.
- **NAT Gateway:** Enables outbound internet access from private subnets.
- **Security Groups & Route Tables:** Control network access and traffic routing between resources.

**Request Flow:** Internet → Internet Gateway → Proxy Server → Application Server → Database Server.
<img width="1536" height="1024" alt="StockPilot AWS Three-Tier Architecture (1)" src="https://github.com/user-attachments/assets/3c2d337d-85df-4c54-8188-7deee4a849e7" />

## 🛠️ Technologies Used

The StockPilot project uses AWS cloud services for infrastructure and deployment, Java 17 and Apache Tomcat for application hosting, Maven for dependency management, and MySQL for database management. Linux is used for server administration, while Git and GitHub are used for version control and project management.

## 🛠️ Technologies Used

### Cloud & Infrastructure
- Amazon Web Services (AWS)
- Amazon EC2
- Amazon VPC
- Internet Gateway (IGW)
- NAT Gateway
- Security Groups
- Route Tables

### Application & Database
- Java 17
- Apache Tomcat
- Apache Maven 3.8.4
- MySQL

### Tools
- Git
- GitHub
- Linux

## 🖥️ Server-wise Configuration & Deployment

### 1. Proxy Server – Public Subnet

The Proxy EC2 instance is deployed in the public subnet. It handles incoming application traffic through Nginx and also works as a Bastion Host to access private EC2 instances securely.

**Configuration Steps:**
1. Launched an EC2 instance in the public subnet.
2. Configured the instance with a public IP address.
3. Installed and configured Nginx as the proxy server.
4. Used this instance as a Bastion Host to connect to private EC2 instances.
5. Configured network access through Security Groups.

**Commands:**

```bash
# Install Nginx
sudo dnf install nginx -y

# Enable and start Nginx
sudo systemctl enable nginx
sudo systemctl start nginx

# Check Nginx status
sudo systemctl status nginx
#changing the nginx configuration file```
sudo cd /etc/nginx
sudo nano nginx.conf

**Bastion Host Connectivity:**
The Proxy EC2 instance provides SSH access to the private App and DB servers.

```bash
# Connect to the Proxy Server
#First Copy .Pem File From Local to Virtual machine
scp -i ".pem" ".pem" ec2-user@ip:/home/ec2-user
ssh -i key.pem ec2-user@<PROXY_PUBLIC_IP>

# Connect to the App Server from Proxy
ssh -i key.pem ec2-user@<APP_PRIVATE_IP>

# Connect to the DB Server from Proxy
ssh -i key.pem ec2-user@<DB_PRIVATE_IP>
```

*Note: These SSH commands are connection templates. Use the actual key location, username and private IPs configured in your setup.*

---

### 2. Application Server – Private Subnet 1

The Application EC2 instance is deployed in the first private subnet. It hosts the StockPilot Java application using Apache Tomcat.

**Configuration Steps:**
1. Launched an EC2 instance in Private Subnet 1.
2. Accessed the instance through the Proxy/Bastion Host.
3. Installed Java 17.
4. Installed and configured Maven 3.8.4.
5. Installed and configured Apache Tomcat 10.1.
6. Built the StockPilot project using Maven.
7. Deployed the generated WAR file on Tomcat.
8. Configured MySQL database connection details.
9. Started Tomcat and verified application deployment.

**Commands:**

```bash
# Verify Java installation
java -version

# Verify Maven installation
mvn -version

# Build the StockPilot project
mvn clean package

# Verify MySQL Connector in WAR
jar tf target/stockpilot.war | grep mysql
```

**Tomcat Configuration:**

Tomcat was configured under `/opt/tomcat`.

```bash
# Start Tomcat
sudo /opt/tomcat/bin/startup.sh

# Stop Tomcat
sudo /opt/tomcat/bin/shutdown.sh

# Check Tomcat logs
sudo tail -n 100 /opt/tomcat/logs/catalina.out

# Monitor logs continuously
sudo tail -f /opt/tomcat/logs/catalina.out
```

**Database Environment Configuration:**

Database connection details were configured in:

`/opt/tomcat/bin/setenv.sh`

The following environment variables were used:

```bash
DB_HOST=<DATABASE_SERVER_PRIVATE_IP>
DB_PORT=3306
DB_NAME=stockpilot
DB_USER=admin
DB_PASSWORD=<DATABASE_PASSWORD>
```

After configuring the database details, Tomcat was restarted to apply the changes.

```bash
sudo /opt/tomcat/bin/shutdown.sh
sudo /opt/tomcat/bin/startup.sh
```

---

### 3. Database Server – Private Subnet 2

The Database Server is deployed in the second private subnet. MySQL is used to store and manage the StockPilot application data.

**Configuration Steps:**
1. Launched an EC2 instance in Private Subnet 2.
2. Accessed the DB Server through the Proxy/Bastion Host.
3. Configured MySQL database services.
4. Created and verified the `stockpilot` database.
5. Configured database access for the application server.
6. Verified database connectivity from the application.

**MySQL Database Commands:**

```sql
-- Show available databases
SHOW DATABASES;

-- Select the StockPilot database
USE stockpilot;

-- Show tables
SHOW TABLES;
```

**Database Connectivity:**

The application server connects to the MySQL database using the database server's private IP address and port `3306`.

---

### 4. Application and Database Connectivity

The Java application running on Tomcat communicates with the MySQL database using MySQL Connector/J.

**Connection Details:**

- Database: MySQL
- Database Name: `stockpilot`
- Database Port: `3306`
- Application Server: Apache Tomcat
- Application Port: `8080`

**Connectivity Test from App Server:**

```bash
source /opt/tomcat/bin/setenv.sh

timeout 5 bash -c "echo > /dev/tcp/$DB_HOST/$DB_PORT"
```

The application logs were checked to verify database connection and deployment status.

---

### 5. Final Deployment Verification

The following checks were performed after deployment:

1. Verified that the Proxy Server and Nginx service were running.
2. Verified Java, Maven and Tomcat configuration on the App Server.
3. Verified successful WAR deployment on Tomcat.
4. Checked Tomcat logs for deployment errors.
5. Verified the MySQL database named `stockpilot`.
6. Tested application and database connectivity.
7. Accessed the StockPilot application through the configured proxy server.
8. 
## 📸 Application Dashboard

The StockPilot application was successfully deployed and is accessible through the configured Proxy Server. The dashboard screenshot below demonstrates the successfully running Java web application hosted on Apache Tomcat, with backend connectivity to the MySQL database.
- <img width="1363" height="768" alt="image" src="https://github.com/user-attachments/assets/37b2e9ed-ae20-46ff-8908-efe2cdfe7da6" />

## 🗄️ Database Data Insertion

The data was successfully inserted into the StockPilot MySQL database. The screenshot below shows the inserted records retrieved using SQL queries, confirming successful database operations and connectivity between the Java application and the MySQL database server.

<img width="1366" height="765" alt="Screenshot 2026-11-30 154814" src="https://github.com/user-attachments/assets/1e485697-abb1-4f29-b0da-5916223070e9" />

