# ShareMe Backend

API REST backend pour ShareMe - une plateforme de partage de contacts via QR codes.

## Technologies

- **Framework**: Spring Boot 4.0.0 (Java 17)
- **Base de données**: PostgreSQL
- **Cache**: Redis
- **Authentification**: JWT (JJWT 0.11.5)
- **QR Code**: ZXing
- **Rate Limiting**: Bucket4j + Caffeine
- **Documentation API**: SpringDoc OpenAPI (Swagger)

## Prérequis

- Java 17+
- PostgreSQL
- Redis
- Maven

## Installation

1. **Cloner le projet**
```bash
git clone <repository-url>
cd ShareMe-backend
```

2. **Configurer la base de données**

Créer une base de données PostgreSQL :
```sql
CREATE DATABASE shareme;
```

3. **Configurer les secrets**

Créer/modifier `src/main/resources/application-secrets.yml` :
```yaml
spring:
  datasource:
    password: votre_mot_de_passe_db

app:
  jwt:
    secret-key: votre_cle_secrete_jwt_256bits
```

4. **Lancer l'application**
```bash
mvn spring-boot:run
```

L'API sera accessible sur `http://localhost:8081`

## Structure du Projet

```
src/main/java/net/landry/sharemebackend/
├── auth/              # Authentification & JWT
├── user/              # Gestion des utilisateurs
├── contactprofile/    # Profils de contact
├── share/             # Génération QR & partage
├── device/            # Gestion des appareils
├── audit/             # Tracking & analytics
├── security/          # Rate limiting & protection
├── common/            # Exceptions & erreurs
└── config/            # Configuration
```

## Fonctionnalités Principales

### Authentification
- Inscription/Connexion avec email ou username
- JWT avec refresh tokens
- Protection contre les attaques brute-force

### Profils de Contact
- Types: `PRO`, `PRIVATE`, `SOCIAL`, `DATING`, `EVENT`
- Champs: téléphone, email, réseaux sociaux, adresse, etc.
- Visibilité configurable par champ
- Support multi-langue

### Partage QR Code
- Types de tokens: `STANDARD`, `GHOST`, `RENCONTRE`, `EVENT`
- Génération QR en PNG/SVG
- Signature HMAC-SHA256
- Mode fantôme (auto-suppression)
- Expiration configurable

### Gestion des Appareils
- Enregistrement multi-appareils
- Tracking des capacités (Bluetooth, NFC, UWB)
- Support Android/iOS

### Analytics
- Historique des scans
- Géolocalisation
- Détection d'activités suspectes
- Dashboard d'activité

### Tiers de Compte
- **FREE**: Limites sur profils, tokens et appareils
- **PRO**: Ressources illimitées + analytics avancés

## API Endpoints

### Auth (`/api/v1/auth`)
| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/register` | Inscription |
| POST | `/login` | Connexion |
| POST | `/refresh` | Rafraîchir le token |
| POST | `/logout` | Déconnexion |
| GET | `/me` | Utilisateur courant |

### Users (`/api/v1/users`)
| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/{id}` | Obtenir un profil |
| PATCH | `/{id}` | Modifier un utilisateur |
| POST | `/{id}/upgrade` | Passer en PRO |

### Contact Profiles (`/api/v1/contact-profiles`)
| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/users/{userId}` | Créer un profil |
| GET | `/users/{userId}` | Lister les profils |
| GET | `/users/{userId}/{profileId}` | Obtenir un profil |
| PATCH | `/users/{userId}/{profileId}` | Modifier un profil |
| POST | `/users/{userId}/{profileId}/default` | Définir par défaut |

### Share (`/api/v1/share`)
| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/users/{userId}/tokens` | Créer un token |
| POST | `/users/{userId}/tokens/{token}/revoke` | Révoquer |
| GET | `/users/{userId}/tokens/{tokenId}/qr` | Générer QR |
| GET | `/tokens/{token}/profile` | Résoudre un token (public) |
| POST | `/tokens/{token}/scan` | Enregistrer un scan (public) |

### Devices (`/api/v1/devices`)
| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/users/{userId}/register` | Enregistrer un appareil |
| GET | `/users/{userId}` | Lister les appareils |
| POST | `/users/{userId}/{deviceId}/deactivate` | Désactiver |

### Audit (`/api/v1/audit`)
| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/users/{userId}/scans` | Historique des scans |
| GET | `/users/{userId}/matches` | Historique des matchs |
| GET | `/{userId}/dashboard` | Dashboard d'activité |

### Account (`/api/v1/account`)
| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | `/{userId}/usage` | Statistiques d'utilisation |
| GET | `/plans` | Liste des plans (public) |

## Sécurité

- **JWT**: Tokens d'accès avec expiration configurable
- **Rate Limiting**: Multi-buckets (auth, API, scans, tokens)
- **Brute Force Protection**: Blocage après tentatives échouées
- **CORS**: Configuration restrictive
- **Signatures**: Vérification HMAC-SHA256 des tokens QR

## Configuration

Fichier `application.yml` :
```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/shareme
    username: postgres

  data:
    redis:
      host: localhost
      port: 6379

app:
  jwt:
    expiration: 464000000  # ~5.3 jours
    refresh-expiration: 604800000  # 7 jours

  qr:
    base-url: https://shareme.app/s/
```

## Documentation API

Swagger UI disponible sur : `http://localhost:8081/swagger-ui.html`

## Tests

```bash
mvn test
```

Tests avec TestContainers pour PostgreSQL et Redis.

## Licence

Propriétaire - Tous droits réservés
