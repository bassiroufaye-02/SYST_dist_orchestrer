# 📚 Gestion Étudiants et Notes

Application Java complète de gestion d'étudiants et de notes,
réalisée dans le cadre du **module Systèmes Distribués**.

**Stack :** Java 17 · JDBC · MySQL 8 · Java Swing · Docker Compose

---

## 🏗 Structure du projet

```
mini-projet/
├── docker-compose.yml          ← Orchestration Docker (MySQL + App)
├── db/
│   └── init.sql                ← Schéma SQL + données de test (8 étudiants, 24 notes)
├── app/
│   ├── Dockerfile              ← Build multi-stage Maven → JRE
│   ├── pom.xml                 ← Dépendances Maven (mysql-connector-j)
│   └── src/main/java/com/miniprojet/
│       ├── Main.java                    ← Point d'entrée (lance Swing sur EDT)
│       ├── db/
│       │   └── DatabaseConnection.java  ← Connexion JDBC + retry (5 tentatives)
│       ├── model/
│       │   ├── Etudiant.java            ← Modèle étudiant
│       │   └── Note.java                ← Modèle note
│       ├── dao/
│       │   ├── EtudiantDAO.java         ← CRUD étudiants (PreparedStatement)
│       │   └── NoteDAO.java             ← CRUD notes (PreparedStatement + JOIN)
│       └── ui/
│           ├── MainFrame.java           ← Fenêtre principale (onglets)
│           ├── EtudiantPanel.java       ← Tableau + recherche + boutons
│           ├── NotePanel.java           ← Tableau notes + recherche + boutons
│           └── FormulaireAjout.java     ← JDialog modal (étudiant ou note)
└── README.md
```

---

## 🗄 Structure de la base de données

```
etudiants
├── id             INT AUTO_INCREMENT PK
├── nom            VARCHAR(100) NOT NULL
├── prenom         VARCHAR(100) NOT NULL
├── email          VARCHAR(150) NOT NULL UNIQUE
└── date_naissance DATE NOT NULL

notes
├── id              INT AUTO_INCREMENT PK
├── etudiant_id     INT NOT NULL  → FK etudiants(id) ON DELETE CASCADE
├── matiere         VARCHAR(100) NOT NULL
├── note            DECIMAL(4,2) NOT NULL  CHECK (0 ≤ note ≤ 20)
└── date_evaluation DATE NOT NULL
```

**Relation :** Un étudiant possède plusieurs notes (1→N).
**CASCADE :** La suppression d'un étudiant entraîne la suppression de toutes ses notes.

---

## ✅ Prérequis

| Outil | Version minimale | Pourquoi |
|-------|-----------------|----------|
| Docker Desktop | 24+ | Lance MySQL + compile le jar |
| Docker Compose | v2 (intégré à Docker Desktop) | Orchestre les services |
| Java JDK | 17+ | Affiche la fenêtre Swing |

> ✅ **Maven n'est pas nécessaire** sur ta machine — Docker s'en charge.

---

## 🚀 Démarrage — Windows (CMD)

> ⚠️ **Swing nécessite un environnement graphique.** Un conteneur Docker Linux n'en a pas.
> La solution : **Docker compile le jar**, et **Java local affiche la fenêtre**.
> Maven n'est pas nécessaire sur ta machine.

---

### Étape 1 — Lancer MySQL

```cmd
cd C:\Users\<ton-nom>\Desktop\mini-projet
docker compose up -d db
```

Vérifier que MySQL est prêt (**healthy**) :
```cmd
docker compose ps
```

---

### Étape 2 — Compiler l'application avec Docker

Docker utilise Maven **à l'intérieur du conteneur** — rien à installer.

```cmd
docker compose build app
```

> La première fois, Docker télécharge Maven et les dépendances (~2-3 min). Les fois suivantes c'est instantané grâce au cache.

---

### Étape 3 — Trouver le nom de l'image générée

```cmd
docker images
```

Tu verras une ligne comme :
```
REPOSITORY          TAG       IMAGE ID
mini-projet-app     latest    29ef7116be8d
```

> Le nom dépend du nom de ton dossier. Dans l'exemple ci-dessus c'est `mini-projet-app`.

---

### Étape 4 — Extraire le jar compilé

Remplace `mini-projet-app` par le nom trouvé à l'étape 3 :

```cmd
docker create --name temp mini-projet-app
docker cp temp:/app/app.jar ./app.jar
docker rm temp
```

Le fichier `app.jar` apparaît à la racine du projet.

---

### Étape 5 — Lancer l'interface Swing

```cmd
set DB_HOST=localhost
set DB_PORT=3306
set DB_NAME=gestion_etudiants
set DB_USER=root
set DB_PASSWORD=rootpassword
java -jar app.jar
```

✅ La fenêtre s'ouvre avec les 8 étudiants et 24 notes déjà chargés.

---

### ⚡ Redémarrage rapide (le jar est déjà compilé)

```cmd
cd C:\Users\<ton-nom>\Desktop\mini-projet
docker compose up -d db
java -jar app.jar
```

> Plus besoin de rebuild sauf si tu modifies le code Java.

---

### 🔬 Option avancée — X11 Forwarding (Linux)

Permet d'afficher Swing **depuis l'intérieur** du conteneur sur Linux avec serveur X.

**1. Autoriser les connexions X11 :**
```bash
xhost +local:docker
```

**2. Modifier `docker-compose.yml` pour le service `app` :**
```yaml
environment:
  DISPLAY: :0
volumes:
  - /tmp/.X11-unix:/tmp/.X11-unix
```

**3. Relancer :**
```bash
docker compose up --build
```

> Sur Windows avec WSL2, utilisez VcXsrv ou Xming et définissez `DISPLAY=host.docker.internal:0`.

---

### 🔬 Option 2 — X11 Forwarding (Linux avancé)

Cette option permet d'afficher une fenêtre Swing depuis l'intérieur d'un conteneur Docker sur un système Linux avec un serveur X.

**1. Autoriser les connexions X11 locales :**
```bash
xhost +local:docker
```

**2. Modifier `docker-compose.yml` pour le service `app` :**
```yaml
environment:
  DISPLAY: :0        # ou $DISPLAY sur votre machine hôte
volumes:
  - /tmp/.X11-unix:/tmp/.X11-unix
```

**3. Relancer :**
```bash
docker compose up --build
```

> Sur Windows avec WSL2, utilisez VcXsrv ou Xming comme serveur X et définissez `DISPLAY=host.docker.internal:0`.

---

## 🔄 Fonctionnalités de l'application

| Fonctionnalité | Description |
|----------------|-------------|
| Afficher étudiants | Liste complète avec tri par nom |
| Afficher notes | Liste avec nom de l'étudiant (JOIN SQL) |
| Recherche | Filtrage par mot-clé (nom/prénom/email pour étudiants, nom/matière pour notes) |
| Ajouter étudiant | Formulaire avec validation (email, format de date) |
| Ajouter note | Sélection dans liste déroulante + validation (0-20) |
| Supprimer étudiant | Avec confirmation + suppression cascade des notes |
| Supprimer note | Avec confirmation |
| Messages de statut | Succès (vert) et erreurs (rouge) visibles dans l'interface |

---

## 🔧 Variables d'environnement

| Variable | Valeur par défaut | Description |
|----------|------------------|-------------|
| `DB_HOST` | `localhost` | Adresse du serveur MySQL |
| `DB_PORT` | `3306` | Port MySQL |
| `DB_NAME` | `gestion_etudiants` | Nom de la base de données |
| `DB_USER` | `root` | Utilisateur MySQL |
| `DB_PASSWORD` | `rootpassword` | Mot de passe MySQL |

---

## 🔁 Forcer la ré-exécution de init.sql

`init.sql` n'est exécuté qu'une seule fois, au premier démarrage du conteneur, **si le volume de données est vide**.

Pour forcer sa ré-exécution (ex : après modification du fichier) :
```bash
# Stoppe les conteneurs et supprime le volume de données
docker compose down -v

# Relance : MySQL recréera la BDD depuis init.sql
docker compose up --build
```

> ⚠️ Cette commande **supprime toutes les données** enregistrées. À n'utiliser qu'en développement.

---

## 🛑 Arrêter les services

```bash
docker compose down          # Arrête et supprime les conteneurs (données conservées)
docker compose down -v       # Arrête ET supprime le volume (données perdues)
```
