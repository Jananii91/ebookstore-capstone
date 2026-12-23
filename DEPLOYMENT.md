# Production Deployment Playbook — E-Bookstore Platform

This guide outlines the production deployment strategy for the E-Bookstore Capstone Project. By containerizing our application and generating cloud-native orchestration manifests, we guarantee complete portable deployability onto standard Docker engines, Kubernetes, and managed enterprise Red Hat OpenShift platforms (such as **Red Hat OpenShift on AWS — AWS ROSA** and **IBM Cloud Red Hat OpenShift — IBM ROKS**).

---

## 🏗️ Deployment Architecture

```mermaid
graph TD
    User[Client Browser] -->|Public Routing| Router[OpenShift Router / Ingress Controller]
    Router -->|Load Balances Traffic| BackendService[Kubernetes Service: ebookstore-backend-service]
    BackendService -->|Routes Requests| Pod1[Pod: Backend Replica 1]
    BackendService -->|Routes Requests| Pod2[Pod: Backend Replica 2]
    Pod1 -.->|Eats/Writes Data| DBService[Kubernetes Service: postgres-service]
    Pod2 -.->|Eats/Writes Data| DBService
    DBService -->|Routes TCP| DBPod[Pod: PostgreSQL Database]
    DBPod -->|Saves Records| PVC[PersistentVolumeClaim: postgres-pvc]
```

---

## 🐳 Option 1: Local Orchestration with Docker Compose

Docker Compose packages both the Spring Boot web application and the PostgreSQL database into a isolated network environment, allowing multi-container execution with a single command.

### Prerequisites
*   **Docker Desktop** installed and running on Windows.
*   **Docker Compose** installed (bundled with Docker Desktop).

### 1. Build and Start the Containers
Open your terminal in the directory where `docker-compose.yml` resides and run:
```bash
docker compose up -d --build
```
*   `--build` forces Docker to compile the Spring Boot jar inside the builder container image.
*   `-d` runs the container stack in detached (background) mode.

### 2. Verify Container Execution
Check running containers and verify their health status:
```bash
docker compose ps
```
The database container (`ebookstore-db`) will spin up first, run its health check, and once healthy, the backend server (`ebookstore-backend`) will launch on port `8080`.

### 3. Test Connection
Open your browser and navigate to:
👉 **`http://localhost:8080/api/categories`**

Open **[`index.html`](index.html)**, switch the toggle at the top to **"Live Connection Mode"**, and test the checkout flow. All data changes are persisted securely inside the `postgres_data` volume.

### 4. Shut Down the Stack
To stop the services and release ports, run:
```bash
docker compose down -v
```
*`-v` deletes the database volumes to perform a clean reset of all seeded database records.*

---

## ☸️ Option 2: Production Cloud Deployment (Kubernetes / Red Hat OpenShift)

AWS ROSA and IBM ROKS are leading enterprise-managed Red Hat OpenShift systems. Deploying onto OpenShift involves compiling container layers, hosting them on a container registry, provisioning Persistent Volumes, deploying instances, and mapping router routes.

### Prerequisites
*   Access to an OpenShift cluster (ROSA or ROKS).
*   OpenShift CLI (`oc`) or Kubernetes CLI (`kubectl`) installed.
*   Docker or Podman installed on your development machine.

---

### Step 1: Authenticate with the Cluster
Log in to your cluster console, click your user dropdown, copy the login command, and paste it into your terminal:
```bash
oc login --token=YOUR_API_TOKEN --server=https://YOUR_CLUSTER_URL:6443
```
Create or select a dedicated project namespace for the bookstore:
```bash
oc new-project applied-ai-capstone-ebookstore
```

---

### Step 2: Push the Container Image to your Registry
Build the production Docker image and tag it for your Container Registry (e.g., IBM Cloud Container Registry or AWS Elastic Container Registry):

1.  **Build the production image locally:**
    ```bash
    docker build -t your-registry/ebookstore-backend:1.0.0 .
    ```
2.  **Authenticate with your Container Registry:**
    ```bash
    docker login your-registry
    ```
3.  **Push the image to the registry:**
    ```bash
    docker push your-registry/ebookstore-backend:1.0.0
    ```

---

### Step 3: Provision PostgreSQL Storage and Database
Execute the database deployment manifest. This configures a PersistentVolumeClaim of `2Gi` (requesting storage dynamically from the cluster's storage class) and deploys PostgreSQL:
```bash
kubectl apply -f k8s/postgres-db.yaml
```
**Verify database startup:**
```bash
kubectl get pods -l app=postgres-db
```

---

### Step 4: Configure and Deploy the Backend Application
1.  Open [**`k8s/backend-app.yaml`**](k8s/backend-app.yaml) and update the `image:` parameter to point to your registry path (e.g., `your-registry/ebookstore-backend:1.0.0`).
2.  Apply the backend deployment manifest:
    ```bash
    kubectl apply -f k8s/backend-app.yaml
    ```
This spins up **2 backend replicas** behind a Rolling Update deployment strategy (guaranteeing zero-downtime upgrades) and initializes the self-healing health check probes.

---

### Step 5: Route Public Traffic to the Services

#### Option A: Expose via Red Hat OpenShift Router (AWS ROSA & IBM ROKS)
OpenShift natively leverages **`Route`** resources to handle ingress and secure SSL handshakes. Expose the service using:
```bash
oc apply -f k8s/openshift-route.yaml
```
**Get the public URL:**
```bash
oc get route ebookstore-backend-route
```
Copy the host address (e.g., `ebookstore-backend-route.applied-ai.app.cirrus.ibm.com`) and connect your frontend client index.html to it!

#### Option B: Expose via Standard Kubernetes Ingress (Generic K8s / AWS EKS / IBM IKS)
If running on standard, non-OpenShift Kubernetes engines, apply the Ingress controller manifest:
```bash
kubectl apply -f k8s/ingress.yaml
```
**Get the Ingress endpoint:**
```bash
kubectl get ingress ebookstore-backend-ingress
```

---

### Step 6: Validate Cloud Deployment Health
Perform an end-to-end endpoint check on your newly exposed public URL:
```bash
curl -X GET https://YOUR_PUBLIC_ROUTER_URL/api/categories
```
The endpoint will output your JSON categories. At this point, your bookstore fullstack platform is running in an enterprise, high-availability, production cloud cluster!
