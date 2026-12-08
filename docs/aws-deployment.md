# Online Cinemas With AWS Deployment
## Overview
My online cinemas website project showcasing backend deployment on Amazon EC2.

## Technical Specification
For backend deployment using the AWS Management Console is preferred, but can be achieved using the [AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html).

## Amazon EC2
Launch an EC2 instance. This example uses an Ubuntu Server 26.04 (64-bit) VM image, and the t3.small instance type is needed for running three Docker containers. Create a login key pair, then use these inbound security group rules:
- `SSH` for your IP, to SSH only from your current machine for security. Note that this will break CD, as the GitHub Actions runner will not be able to SSH into the instance. If using CD, then open it for anywhere instead.
- `Custom TCP`: port 8080 for anywhere, so any machine can connect to the website through the application port
- `Custom TCP`: port 9000 for your IP, to admin the MySQL database from your current machine only
- `All ICMP - IPv4` for your IP, to diagnose instance connectivity issues from your current machine

## Customising Instance
Set the private key permissions to read only for owners only for SSH:
#### macOS/Linux
```bash
chmod 400 "/path/to/private/key/file.pem"
```
#### Windows
```bash
icacls "C:\path\to\private\key\file.pem" /reset
icacls "C:\path\to\private\key\file.pem" /grant:r "$($env:username):(r)"
icacls "C:\path\to\private\key\file.pem" /inheritance:r
```
Then copy the Public IPv4 DNS address of the running instance and SSH into it by running this command in a terminal:
```bash
ssh -i "/path/to/private/key/file.pem" ubuntu@<public_instance_public_dns_address>
```

Once inside the instance, update the package list and upgrade core linux components:
```bash
sudo apt update
sudo apt upgrade -y
```
Install Docker with the compose plugin to run the [`docker-compose-prod.yaml`](../docker-compose-prod.yaml) file. First set up Docker's repository:
```bash
# Update package lists and install required certificates/tools
sudo apt update && sudo apt install -y ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings

# Add Docker's official GPG key and repository configuration
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt update
```
Then install the engine with the necessary plugins:
```bash
sudo apt install docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin -y
```
Make Docker run without `sudo`:
```bash
sudo usermod -aG docker $USER
newgrp docker
```
Now Docker is automatically setup to run on startup, so if instance restarts the containers also restart, because [`docker-compose-prod.yaml`](../docker-compose-prod.yaml) defines `restart: unless-stopped` for each service.

# Author
`alexd-ev` (Alex Davidson)

Copyright Alex Davidson (c) 2026
