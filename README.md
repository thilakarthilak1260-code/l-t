# Student Management System — Java, Maven, Jenkins and AWS EC2

A Java 17 console application to add, view, search, update and delete student records. Maven builds and tests the application. Jenkins runs the CI pipeline and, for builds of the `main` branch, copies the runnable JAR to an AWS EC2 instance.

> **Deployment note:** This project is an interactive console program, not a web server. The pipeline deploys the JAR to EC2 and updates a `current.jar` symlink. It does not start an always-on web service. Connect to the EC2 instance and run the JAR interactively when you want to use the menu.

## Features

- Add, view, search, update and delete student records
- Store records in a local `students.txt` file
- Maven build and JUnit 5 tests
- Jenkins CI on repository changes
- Automatic JAR copy to EC2 from the `main` branch

## Requirements

- Java 17
- Apache Maven 3.8+
- Jenkins with Pipeline, Git and SSH Agent plugins
- An AWS EC2 Linux instance with Java 17 installed
- A Jenkins SSH private-key credential that can log in to the EC2 instance

## Run locally

Build and test:

```bash
mvn clean verify
```

Run the packaged application:

```bash
java -jar target/student-management.jar
```

The program stores its records in `students.txt` in its current working directory. Keep this file in a persistent directory and back it up if the records matter. It is intentionally excluded from Git.

## AWS EC2 preparation

1. Launch an Amazon Linux 2023 or Ubuntu EC2 instance.
2. Create or choose a login user (`ec2-user` on Amazon Linux, commonly `ubuntu` on Ubuntu).
3. Install Java 17 on the instance. For Amazon Linux 2023:

   ```bash
   sudo dnf install -y java-17-amazon-corretto-headless
   java -version
   ```

   For Ubuntu:

   ```bash
   sudo apt update
   sudo apt install -y openjdk-17-jre-headless
   java -version
   ```

4. In the EC2 security group, allow inbound SSH (TCP 22) only from the Jenkins server's public IP or network. Do not open SSH to the whole internet.
5. Ensure the EC2 login user can write to its home directory. The pipeline creates `~/student-management/releases` automatically.

## Jenkins configuration

### 1. Install plugins

In **Manage Jenkins → Plugins**, install/confirm:

- Pipeline
- Git
- SSH Agent
- JUnit

### 2. Configure build tools

In **Manage Jenkins → Tools**:

- Add a JDK installation named exactly `JDK17` (Java 17).
- Add a Maven installation named exactly `Maven3` (Maven 3.8 or later).

These names must match the `tools` section in the Jenkinsfile.

### 3. Add the EC2 SSH credential

In **Manage Jenkins → Credentials**, add:

- Kind: **SSH Username with private key**
- ID: `ec2-ssh-key`
- Username: your EC2 login user (for example, `ec2-user` or `ubuntu`)
- Private key: the private key corresponding to the EC2 instance's authorized public key

The credential ID must be exactly `ec2-ssh-key`. Restrict its scope to this pipeline/folder where possible. Never commit a private key to this repository.

### 4. Set EC2 environment variables

In **Manage Jenkins → System → Global properties → Environment variables**, add:

- `EC2_HOST` = EC2 public IPv4 address or public DNS name
- `EC2_USER` = EC2 login user (for example, `ec2-user` or `ubuntu`)

Keep the host value current if the instance does not have an Elastic IP.

### 5. Create the pipeline job

Recommended: create a **Multibranch Pipeline** job, connect this GitHub repository, and configure the Git branch source to discover branches. Jenkins will read the root-level `Jenkinsfile`.

For a simple Pipeline job, configure the Git repository URL and branch `*/main`, then select **Pipeline script from SCM** and script path `Jenkinsfile`.

## Pipeline stages

1. Checkout source from GitHub.
2. Check Java and Maven availability.
3. Run `mvn -B clean verify` and publish JUnit test results.
4. Package and archive `target/student-management.jar`.
5. On the `main` branch only, securely copy the JAR to EC2 and update `~/student-management/current.jar`.

The deployed versioned JARs are kept under `~/student-management/releases/`. Old releases are not automatically deleted.

## Run the deployed application on EC2

SSH into the instance and run:

```bash
java -jar ~/student-management/current.jar
```

The menu is interactive, so run it in an SSH terminal. The `students.txt` data file is created in the directory from which the command is launched. To keep data in the application directory, run:

```bash
cd ~/student-management
java -jar current.jar
```

## Repository structure

```text
.
├── Jenkinsfile
├── pom.xml
├── README.md
└── src
    ├── main/java/com/lt/studentmanagement
    │   ├── Main.java
    │   ├── Student.java
    │   └── StudentManager.java
    └── test/java/com/lt/studentmanagement
        └── StudentTest.java
```

## Troubleshooting

- **Jenkins cannot find Java/Maven:** check the tool names `JDK17` and `Maven3` in Jenkins Tools.
- **SSH permission denied:** verify `ec2-ssh-key`, the credential username, and the matching public key in the EC2 user's `~/.ssh/authorized_keys`.
- **SSH timeout:** check that EC2 is running and its security group allows port 22 from the Jenkins server.
- **Deployment stage is skipped:** deployment runs only for the `main` branch. Use a Multibranch Pipeline or a Pipeline job configured for `main`.
- **No interactive menu in Jenkins:** expected. Jenkins builds and deploys the artifact; use an SSH terminal on EC2 to interact with this console application.
