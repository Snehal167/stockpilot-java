# StockPilot – AWS Three-Tier Application Deployment with Load Balancing, Auto Scaling & Monitoring

## 📌 Project Overview

StockPilot is a Java-based inventory management web application deployed on Amazon Web Services (AWS) using a three-tier architecture.

The application is built using Java 17, JSP, Servlets, Apache Tomcat and MySQL. Amazon RDS MySQL is used for database management.

The infrastructure is hosted inside a custom Amazon VPC with public and private subnets. An Application Load Balancer (ALB) distributes incoming application traffic across EC2 instances managed by an Auto Scaling Group (ASG).

Amazon CloudWatch is used for infrastructure monitoring, dashboards and alarms, while Amazon SNS is configured for email notifications.

---

## 🏗️ Architecture Overview

StockPilot follows a three-tier architecture within a custom Amazon VPC.

### Infrastructure Components

- **Public Subnet:** Hosts the Proxy EC2 instance, which is used as a Bastion Host for secure SSH access to private instances.
- **Public Subnets:** Host the Application Load Balancer, which receives incoming HTTP requests.
- **Private Subnet 1:** Hosts the Java application EC2 instances managed by the Auto Scaling Group.
- **Private Database Subnet:** Amazon RDS MySQL is deployed within a private DB subnet group.
- **Internet Gateway:** Provides internet connectivity to public resources.
- **NAT Gateway:** Enables outbound internet access from private subnets.
- **Security Groups:** Control inbound and outbound traffic between AWS resources.
- **Route Tables:** Manage network traffic routing between subnets.

### Application Request Flow

Internet → Internet Gateway → Application Load Balancer → Target Group → Auto Scaling Group → Application EC2 Instances → Amazon RDS MySQL.

### Administrative Access Flow

Local Machine → Proxy EC2 (Bastion Host) → Private Application EC2.

### Architecture Diagram

<img width="1536" height="1024" alt="image" src="https://github.com/user-attachments/assets/8007cade-e829-4495-ac8a-1b13c86cfdaf" />


---

## 🛠️ Technologies Used

### Cloud & Infrastructure

- Amazon Web Services (AWS)
- Amazon EC2
- Amazon VPC
- Application Load Balancer (ALB)
- Auto Scaling Group (ASG)
- Launch Template
- Target Groups
- Internet Gateway (IGW)
- NAT Gateway
- Security Groups
- Route Tables

### Monitoring & Notifications

- Amazon CloudWatch
- CloudWatch Dashboards
- CloudWatch Alarms
- Amazon SNS

### Application & Database

- Java 17
- JSP
- Servlets
- Apache Tomcat 10.1
- Apache Maven 3.8.4
- Amazon RDS MySQL
- MySQL Connector/J

### Tools

- Git
- GitHub
- Linux
- SSH

---

## 🖥️ Server-wise Configuration & Deployment

### 1. Proxy Server – Public Subnet

The Proxy EC2 instance is deployed in the public subnet.

Initially, this instance was configured as a reverse proxy using Nginx and also used as a Bastion Host.

After implementing the Application Load Balancer, incoming application traffic is handled directly by the ALB. The Proxy EC2 instance is retained for secure SSH access to private instances.

**Configuration Steps:**

1. Launched an EC2 instance in the public subnet.
2. Configured the instance with a public IP address.
3. Installed and configured Nginx during the initial deployment.
4. Used the instance as a Bastion Host to access private EC2 instances.
5. Configured security groups to allow secure SSH access.
6. Verified that the application continued running through ALB even after stopping the Proxy EC2 instance.

**Commands:**

```bash
# Install Nginx
sudo dnf install nginx -y

# Enable and start Nginx
sudo systemctl enable nginx
sudo systemctl start nginx

# Check Nginx status
sudo systemctl status nginx

# Edit Nginx configuration
sudo nano /etc/nginx/nginx.conf
```

**Bastion Host Connectivity:**

The Proxy EC2 instance provides SSH access to private application instances.

```bash
# Connect to the Proxy Server
ssh -i key.pem ec2-user@<PROXY_PUBLIC_IP>

# Connect to the App Server from Proxy
ssh -i key.pem ec2-user@<APP_PRIVATE_IP>
```

*Note: These are command templates. Replace the placeholders with your actual IP addresses and key file location.*

---

### 2. Application Server – Private Subnet

The Application EC2 instances are deployed in private subnets and host the StockPilot Java application using Apache Tomcat.

The application is deployed using a Launch Template, and the Auto Scaling Group manages the application instances.

**Configuration Steps:**

1. Launched an EC2 instance in a private subnet.
2. Accessed the instance through the Proxy/Bastion Host.
3. Installed Java 17.
4. Installed and configured Maven 3.8.4.
5. Installed and configured Apache Tomcat 10.1.
6. Built the StockPilot project using Maven.
7. Deployed the generated WAR file on Tomcat.
8. Configured Amazon RDS MySQL connection details.
9. Started Tomcat and verified application deployment.
10. Created an AMI from the configured application instance.
11. Created a Launch Template using the application AMI.
12. Configured the Auto Scaling Group to launch application instances.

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
DB_HOST=<RDS_ENDPOINT>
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

*Note: Database credentials should be kept secure and should never be committed to GitHub.*

---

### 3. Database Configuration – Amazon RDS MySQL

Amazon RDS MySQL is used as the managed relational database service for StockPilot.

The database is deployed in a private DB subnet group and is not publicly accessible.

**Configuration Steps:**

1. Created an Amazon RDS MySQL database instance.
2. Configured the database in the private VPC.
3. Configured the DB subnet group.
4. Created the database named `stockpilot`.
5. Configured database credentials.
6. Configured the RDS security group to allow MySQL traffic on port 3306 from the application EC2 security group.
7. Connected the Java application to RDS using its endpoint.
8. Verified database connectivity from the application server.

**Database Details:**

| Configuration | Value |
|---|---|
| Database Engine | MySQL |
| Database Name | `stockpilot` |
| Database Port | 3306 |
| Database Service | Amazon RDS |
| Connectivity | Private VPC |
| Application Server | Apache Tomcat |

**MySQL Database Commands:**

```sql
-- Show available databases
SHOW DATABASES;

-- Select the StockPilot database
USE stockpilot;

-- Show tables
SHOW TABLES;

-- View inventory records
SELECT * FROM inventory_items;
```

<img width="1366" height="765" alt="Screenshot 2026-11-30 154814" src="https://github.com/user-attachments/assets/7a1c494a-f8ce-4952-aac0-414ff1443acd" />


## ⚖️ 4. Application Load Balancer Configuration

An Application Load Balancer was configured to distribute incoming application requests across multiple application EC2 instances.

It acts as the entry point for incoming HTTP traffic and forwards requests to the registered application instances through a Target Group.

**Configuration Steps:**

1. Created an Application Load Balancer.
2. Selected Internet-facing as the scheme.
3. Configured the ALB in the VPC.
4. Selected the public subnets.
5. Configured an ALB security group allowing HTTP traffic on port 80.
6. Created a Target Group with instance target type.
7. Configured HTTP port 8080 for the application instances.
8. Configured health checks.
9. Created an HTTP listener on port 80.
10. Configured the listener to forward requests to the StockPilot Target Group.
11. Attached the Target Group to the Auto Scaling Group.
12. Verified that application instances were registered as healthy targets.

**Load Balancer Configuration:**

| Setting | Value |
|---|---|
| Load Balancer Type | Application Load Balancer |
| Scheme | Internet-facing |
| Listener | HTTP |
| Listener Port | 80 |
| Target Type | Instances |
| Target Group | StockPilot-TG |
| Target Port | 8080 |
| Health Check Protocol | HTTP |

**ALB Request Flow:**

Internet → ALB → Target Group → Application EC2 Instances.

### ALB Resource Mapping


<img width="1345" height="525" alt="Screenshot 2026-12-04 210122" src="https://github.com/user-attachments/assets/b41bab89-e313-43d6-b571-c83560fc77b9" />



### Application Verification Through ALB

The StockPilot application was accessed successfully using the Application Load Balancer DNS name.->http://stockpilot-alb-1062233830.us-east-1.elb.amazonaws.com/stockpilot/inventory?message=added


<img width="1366" height="768" alt="image" src="https://github.com/user-attachments/assets/1d061f93-2769-462d-a9d5-92f9a63d2294" />


## 📈 5. Auto Scaling Group Configuration

An Auto Scaling Group was configured to automatically manage the application EC2 instances based on the defined scaling policy.

The group uses a Launch Template containing the configured application server AMI.

**Configuration Steps:**

1. Created an AMI from the configured application EC2 instance.
2. Created a Launch Template using the application AMI.
3. Selected the required EC2 instance type.
4. Configured the application security group.
5. Created an Auto Scaling Group using the Launch Template.
6. Selected the required VPC and private subnets.
7. Configured minimum, desired and maximum capacity.
8. Attached the StockPilot Target Group to the Auto Scaling Group.
9. Configured a Target Tracking Scaling Policy.
10. Verified that newly launched instances automatically registered with the Target Group.

**Auto Scaling Configuration:**

| Setting | Description |
|---|---|
| Launch Template | StockPilot application template |
| Minimum Capacity | Configured minimum instances |
| Desired Capacity | Configured desired instances |
| Maximum Capacity | Configured maximum instances |
| Scaling Policy | Target Tracking |
| Load Balancer | StockPilot ALB |
| Target Group | StockPilot-TG |


## 📊 6. Amazon CloudWatch Monitoring

Amazon CloudWatch is used to monitor the performance and health of the StockPilot AWS infrastructure.

A custom CloudWatch Dashboard was created to provide a centralized view of important application infrastructure metrics.

**Monitoring Components:**

- EC2 CPU Utilization
- EC2 Network In and Network Out
- ALB Request Count
- ALB Target Response Time
- ALB Healthy Host Count
- ALB Unhealthy Host Count
- Auto Scaling Group capacity
- RDS CPU Utilization
- RDS Database Connections

**Configuration Steps:**

1. Opened Amazon CloudWatch.
2. Accessed CloudWatch Dashboards.
3. Created and configured the StockPilot dashboard.
4. Added relevant EC2 monitoring metrics.
5. Added Application Load Balancer monitoring metrics.
6. Configured Auto Scaling monitoring metrics.
7. Added RDS monitoring metrics.
8. Saved the dashboard for centralized monitoring.

### StockPilot CloudWatch Dashboard

<img width="1359" height="767" alt="Screenshot 2026-12-04 205820" src="https://github.com/user-attachments/assets/fd02d6de-4356-456b-97b0-920cd1258b53" />


## 🚨 7. CloudWatch Alarms

CloudWatch Alarms are used to monitor selected metrics and identify changes in the infrastructure.

Target Tracking Scaling Policy automatically creates and manages CloudWatch alarms to support scaling decisions.

**Alarm Configuration:**

- Configured Target Tracking Scaling Policy for the Auto Scaling Group.
- AWS automatically created associated high and low CloudWatch alarms.
- High alarm monitors conditions that can require scaling out.
- Low alarm monitors conditions that can allow scaling in.

These alarms work with the Auto Scaling policy to maintain the configured scaling target.

### CloudWatch Alarm Screenshots

<img width="1366" height="396" alt="Screenshot 2026-12-04 205920" src="https://github.com/user-attachments/assets/d151696c-80d3-43dd-bfb7-a8b447bac16e" />


### Alarm Monitoring

<img width="1054" height="571" alt="Screenshot 2026-12-04 212026" src="https://github.com/user-attachments/assets/9c568591-3460-4752-8f3f-823bc11d6dee" />


## 📩 8. Amazon SNS Notifications

Amazon Simple Notification Service (SNS) is used for email-based notifications.

**Configuration Steps:**

1. Created an SNS topic for StockPilot.
2. Added an email subscription.
3. Confirmed the email subscription using the confirmation link.
4. Verified the subscription status.

SNS can be used with CloudWatch alarm notification actions to send email alerts when configured alarm states are reached.

### Email Notification

<img width="1054" height="571" alt="Screenshot 2026-12-04 212026" src="https://github.com/user-attachments/assets/3680e709-188e-4809-b4ac-3ba55e1ae0b5" />


## 🔍 9. Application and Database Connectivity

The Java application running on Apache Tomcat communicates with Amazon RDS MySQL using MySQL Connector/J.

**Connection Details:**

- Database: Amazon RDS MySQL
- Database Name: `stockpilot`
- Database Port: `3306`
- Application Server: Apache Tomcat
- Application Port: `8080`
- Database Endpoint: Amazon RDS Endpoint

**Connectivity Test from Application Server:**

```bash
source /opt/tomcat/bin/setenv.sh

timeout 5 bash -c "echo > /dev/tcp/$DB_HOST/$DB_PORT"
```

The application logs were checked to verify database connection and deployment status.

---

## ✅ 10. Final Deployment Verification

The following checks were performed after deployment:

1. Verified the initial Proxy/Bastion Host configuration.
2. Verified Java, Maven and Tomcat configuration on the application server.
3. Verified successful WAR deployment on Tomcat.
4. Checked Tomcat logs for deployment errors.
5. Verified the Amazon RDS MySQL database named `stockpilot`.
6. Tested application and database connectivity.
7. Created an AMI and Launch Template for the application server.
8. Configured the Auto Scaling Group.
9. Attached the Target Group to the Auto Scaling Group.
10. Verified healthy application targets.
11. Accessed the application through the ALB DNS name.
12. Verified that the application continued running after stopping the Proxy EC2 instance.
13. Configured CloudWatch monitoring and alarms.
14. Configured an SNS email subscription.

---

## 📸 11. Application Dashboard

The StockPilot application was successfully deployed using Java and Apache Tomcat.

The dashboard demonstrates the working inventory management application hosted on AWS.


<img width="1363" height="768" alt="StockPilot Application Dashboard" src="https://github.com/user-attachments/assets/37b2e9ed-ae20-46ff-8908-efe2cdfe7da6" />


## 🗄️ 12. Database Data Insertion

The data was successfully inserted into the StockPilot MySQL database hosted on Amazon RDS.

The screenshot below demonstrates the inserted records retrieved using SQL queries, confirming successful database operations.

<!-- Existing Database Data Insertion Screenshot -->

<img width="1366" height="765" alt="StockPilot Database Data Insertion" src="https://github.com/user-attachments/assets/1e485697-abb1-4f29-b0da-5916223070e9" />

---

## 🎯 13. Key Learning Outcomes

Through this project, I gained practical experience in:

- Deploying Java web applications on AWS EC2.
- Configuring a custom Amazon VPC with public and private subnets.
- Implementing secure network communication using Security Groups and Route Tables.
- Configuring Amazon RDS MySQL.
- Deploying applications using Apache Tomcat.
- Creating AMIs and Launch Templates.
- Implementing Application Load Balancing.
- Configuring Auto Scaling Groups.
- Monitoring infrastructure using Amazon CloudWatch.
- Creating CloudWatch Dashboards and Alarms.
- Configuring Amazon SNS email subscriptions.
- Managing Linux servers and application deployments.
- Understanding high availability, scalability and cloud infrastructure monitoring.

---

## 👩‍💻 Author

**Snehal Jagtap**

GitHub: [Snehal167](https://github.com/Snehal167)
