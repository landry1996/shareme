# TODO LIST - Tests ShareMe Backend

## Statut: COMPLETE

Ce document liste toutes les taches realisees pour la creation des tests unitaires et d'integration du projet ShareMe-backend.

---

## 1. Tests Unitaires des Services

### 1.1 AuthServiceTest
- [x] Test register - enregistrement reussi
- [x] Test register - email deja existant
- [x] Test register - username deja existant
- [x] Test register - type de compte demande (FREE/PRO)
- [x] Test login - connexion avec email
- [x] Test login - connexion avec username
- [x] Test login - utilisateur non trouve
- [x] Test login - mot de passe incorrect
- [x] Test refresh - rafraichissement token reussi
- [x] Test refresh - token manquant
- [x] Test refresh - token invalide
- [x] Test logout - deconnexion reussie
- [x] Test logout - gestion token null/blank

**Fichier:** `src/test/java/net/landry/sharemebackend/auth/service/AuthServiceTest.java`

### 1.2 UserServiceTest
- [x] Test getById - utilisateur trouve
- [x] Test getById - utilisateur non trouve
- [x] Test getByEmail - utilisateur trouve
- [x] Test getByEmail - utilisateur non trouve
- [x] Test updateUser - mise a jour reussie
- [x] Test updateUser - utilisateur non trouve
- [x] Test upgradeAccount - upgrade FREE vers PRO
- [x] Test upgradeAccount - deja PRO
- [x] Test setDefaultProfile - succes
- [x] Test setDefaultProfile - utilisateur non trouve

**Fichier:** `src/test/java/net/landry/sharemebackend/user/service/UserServiceTest.java`

### 1.3 ContactProfileServiceTest
- [x] Test createProfile - creation reussie
- [x] Test createProfile - utilisateur non trouve
- [x] Test createProfile - limite de profils atteinte
- [x] Test createProfile - gestion du profil par defaut
- [x] Test getProfilesForUser - liste des profils
- [x] Test getProfilesForUser - liste vide
- [x] Test getProfileForUser - profil trouve
- [x] Test getProfileForUser - profil non trouve
- [x] Test getProfileForUser - profil n'appartient pas a l'utilisateur
- [x] Test updateProfile - mise a jour reussie
- [x] Test setDefaultProfile - succes
- [x] Test setDefaultProfile - profil non trouve

**Fichier:** `src/test/java/net/landry/sharemebackend/contactprofile/service/ContactProfileServiceTest.java`

### 1.4 DeviceServiceTest
- [x] Test registerOrUpdateDevice - nouvel appareil
- [x] Test registerOrUpdateDevice - mise a jour appareil existant
- [x] Test registerOrUpdateDevice - utilisateur non trouve
- [x] Test registerOrUpdateDevice - limite d'appareils atteinte
- [x] Test registerOrUpdateDevice - reactivation avec limite
- [x] Test registerOrUpdateDevice - gestion boolean null
- [x] Test getActiveDevicesForUser - liste des appareils
- [x] Test getActiveDevicesForUser - liste vide
- [x] Test deactivateDevice - succes
- [x] Test deactivateDevice - appareil non trouve
- [x] Test updateCapabilities - mise a jour reussie
- [x] Test updateCapabilities - champs null non modifies
- [x] Test updateCapabilities - label vide devient null

**Fichier:** `src/test/java/net/landry/sharemebackend/device/service/DeviceServiceTest.java`

### 1.5 ShareServiceTest
- [x] Test createShareToken - creation reussie
- [x] Test createShareToken - utilisateur non trouve
- [x] Test createShareToken - profil non trouve
- [x] Test createShareToken - profil n'appartient pas a l'utilisateur
- [x] Test createShareToken - limite de tokens atteinte
- [x] Test createShareToken - autoDelete pour RENCONTRE
- [x] Test revokeToken - revocation reussie
- [x] Test revokeToken - token non trouve
- [x] Test revokeToken - token n'appartient pas a l'utilisateur
- [x] Test resolveToken - resolution et retour profil
- [x] Test resolveToken - token revoque
- [x] Test resolveToken - token expire
- [x] Test resolveToken - max uses atteint
- [x] Test resolveToken - autoDeleteOnUse
- [x] Test resolveToken - langue forcee
- [x] Test resolveToken - numero de telephone alias
- [x] Test createMatchForToken - succes
- [x] Test createMatchForToken - token non trouve

**Fichier:** `src/test/java/net/landry/sharemebackend/share/service/ShareServiceTest.java`

### 1.6 AuditServiceTest
- [x] Test recordScanEvent - enregistrement reussi
- [x] Test recordScanEvent - champs optionnels null
- [x] Test recordMatchEvent - enregistrement reussi
- [x] Test recordMatchEvent - localisation null
- [x] Test getScanHistoryForUser - historique retourne
- [x] Test getScanHistoryForUser - liste vide
- [x] Test getMatchesForUser - matches retournes
- [x] Test getDashboardForUser - resultats limites
- [x] Test getRomanticMatchesForUser - groupes retournes
- [x] Test getRomanticMatchesForUser - liste vide
- [x] Test getRomanticMatchesForUser - token manquant ignore
- [x] Test getScanStatsByDeviceForUser - stats triees
- [x] Test getScanStatsByDeviceForUser - deviceId null filtre
- [x] Test getScanStatsByDeviceForUser - liste vide

**Fichier:** `src/test/java/net/landry/sharemebackend/audit/service/AuditServiceTest.java`

### 1.7 AccountPlanServiceTest
- [x] Test getPlan - plan FREE avec limites correctes
- [x] Test getPlan - plan FREE avec features desactivees
- [x] Test getPlan - plan PRO avec limites correctes
- [x] Test getPlan - plan PRO avec toutes features activees
- [x] Test getPlan - liste de features
- [x] Test getAllPlans - tous les plans retournes
- [x] Test getAllPlans - contient FREE et PRO

**Fichier:** `src/test/java/net/landry/sharemebackend/user/service/AccountPlanServiceTest.java`

### 1.8 AccountUsageServiceTest
- [x] Test getUsageForUser - utilisateur FREE
- [x] Test getUsageForUser - utilisateur PRO
- [x] Test getUsageForUser - limites illimitees
- [x] Test getUsageForUser - nouvel utilisateur (zero usage)
- [x] Test getUsageForUser - utilisateur non trouve

**Fichier:** `src/test/java/net/landry/sharemebackend/user/service/AccountUsageServiceTest.java`

### 1.9 AccountLimitsServiceTest
- [x] Test getLimits - limites FREE
- [x] Test getLimits - limites PRO
- [x] Test getLimits - limites illimitees pour type inconnu
- [x] Test getLimits - FREE plus restrictif que PRO
- [x] Test getLimits - coherence sur appels multiples
- [x] Test AccountLimits.unlimited()
- [x] Test AccountLimits custom

**Fichier:** `src/test/java/net/landry/sharemebackend/user/service/AccountLimitsServiceTest.java`

---

## 2. Tests Unitaires des Controllers

### 2.1 AuthControllerTest
- [x] POST /api/v1/auth/register - enregistrement reussi (201)
- [x] POST /api/v1/auth/register - requete invalide (400)
- [x] POST /api/v1/auth/login - connexion reussie (200)
- [x] POST /api/v1/auth/login - credentials invalides (401)
- [x] POST /api/v1/auth/refresh - rafraichissement reussi (200)
- [x] POST /api/v1/auth/refresh - token invalide (401)
- [x] POST /api/v1/auth/logout - deconnexion reussie (204)

**Fichier:** `src/test/java/net/landry/sharemebackend/auth/controller/AuthControllerTest.java`

### 2.2 UserControllerTest
- [x] GET /api/v1/users/{id} - utilisateur retourne (200)
- [x] GET /api/v1/users/{id} - utilisateur non trouve (404)
- [x] PATCH /api/v1/users/{id} - mise a jour reussie (200)
- [x] PATCH /api/v1/users/{id} - utilisateur non trouve (404)
- [x] POST /api/v1/users/{id}/upgrade - upgrade reussi (200)
- [x] POST /api/v1/users/{id}/upgrade - utilisateur non trouve (404)

**Fichier:** `src/test/java/net/landry/sharemebackend/user/controller/UserControllerTest.java`

### 2.3 ContactProfileControllerTest
- [x] POST /api/v1/contact-profiles/users/{userId} - creation reussie (201)
- [x] POST /api/v1/contact-profiles/users/{userId} - limite atteinte (409)
- [x] GET /api/v1/contact-profiles/users/{userId} - profils retournes (200)
- [x] GET /api/v1/contact-profiles/users/{userId} - liste vide (200)
- [x] GET /api/v1/contact-profiles/users/{userId}/{profileId} - profil retourne (200)
- [x] GET /api/v1/contact-profiles/users/{userId}/{profileId} - profil non trouve (404)
- [x] PATCH /api/v1/contact-profiles/users/{userId}/{profileId} - mise a jour (200)
- [x] PATCH /api/v1/contact-profiles/users/{userId}/{profileId} - non trouve (404)
- [x] POST /api/v1/contact-profiles/users/{userId}/{profileId}/default - succes (204)
- [x] POST /api/v1/contact-profiles/users/{userId}/{profileId}/default - non trouve (404)

**Fichier:** `src/test/java/net/landry/sharemebackend/contactprofile/controller/ContactProfileControllerTest.java`

### 2.4 DeviceControllerTest
- [x] POST /api/v1/devices/users/{userId}/register - enregistrement (201)
- [x] POST /api/v1/devices/users/{userId}/register - limite (409)
- [x] GET /api/v1/devices/users/{userId} - appareils actifs (200)
- [x] GET /api/v1/devices/users/{userId} - liste vide (200)
- [x] POST /api/v1/devices/users/{userId}/{deviceId}/deactivate - succes (204)
- [x] POST /api/v1/devices/users/{userId}/{deviceId}/deactivate - non trouve (404)
- [x] PATCH /api/v1/devices/users/{userId}/{deviceId} - mise a jour (200)
- [x] PATCH /api/v1/devices/users/{userId}/{deviceId} - non trouve (404)

**Fichier:** `src/test/java/net/landry/sharemebackend/device/controller/DeviceControllerTest.java`

### 2.5 ShareControllerTest
- [x] POST /api/v1/share/users/{userId}/tokens - creation token (201)
- [x] POST /api/v1/share/users/{userId}/tokens - limite atteinte (409)
- [x] POST /api/v1/share/users/{userId}/tokens/{token}/revoke - revocation (204)
- [x] POST /api/v1/share/users/{userId}/tokens/{token}/revoke - non trouve (404)
- [x] GET /api/v1/share/users/{userId}/tokens/{tokenId}/qr - PNG (200)
- [x] GET /api/v1/share/users/{userId}/tokens/{tokenId}/qr - SVG (200)
- [x] GET /api/v1/share/users/{userId}/tokens/{tokenId}/qr/download - PNG
- [x] GET /api/v1/share/users/{userId}/tokens/{tokenId}/qr/download - SVG
- [x] GET /api/v1/share/tokens/{token}/profile - profil retourne (200)
- [x] GET /api/v1/share/tokens/{token}/profile - token non trouve (404)
- [x] POST /api/v1/share/tokens/{token}/scan - scan reussi (200)
- [x] POST /api/v1/share/tokens/{token}/scan - scan bloque (429)
- [x] POST /api/v1/share/tokens/{token}/match - match cree (201)
- [x] GET /api/v1/share/tokens/{token}/verify - signature valide
- [x] GET /api/v1/share/tokens/{token}/verify - signature invalide

**Fichier:** `src/test/java/net/landry/sharemebackend/share/controller/ShareControllerTest.java`

---

## 3. Tests d'Integration avec TestContainers

### 3.1 Configuration
- [x] AbstractIntegrationTest - classe de base avec PostgreSQL container
- [x] application-test.yml - configuration pour les tests

**Fichiers:**
- `src/test/java/net/landry/sharemebackend/integration/AbstractIntegrationTest.java`
- `src/test/resources/application-test.yml`

### 3.2 UserRepositoryIntegrationTest
- [x] findByEmailIgnoreCase - cas exact
- [x] findByEmailIgnoreCase - cas different
- [x] findByEmailIgnoreCase - non trouve
- [x] findByUsernameIgnoreCase - cas exact
- [x] findByUsernameIgnoreCase - cas different
- [x] existsByEmailIgnoreCase - existe
- [x] existsByEmailIgnoreCase - n'existe pas
- [x] existsByUsernameIgnoreCase - existe
- [x] existsByUsernameIgnoreCase - n'existe pas
- [x] CRUD - save and retrieve
- [x] CRUD - update
- [x] CRUD - delete

**Fichier:** `src/test/java/net/landry/sharemebackend/integration/repository/UserRepositoryIntegrationTest.java`

### 3.3 ContactProfileRepositoryIntegrationTest
- [x] findByUserId - profils trouves
- [x] findByUserId - liste vide
- [x] findByUserId - pas de profils d'autres utilisateurs
- [x] countByUserId - comptage correct
- [x] countByUserId - zero profils
- [x] existsByUserIdAndIsDefaultTrue - existe
- [x] existsByUserIdAndIsDefaultTrue - n'existe pas
- [x] existsByUserIdAndIsDefaultTrue - pas de profils
- [x] CRUD - save and retrieve
- [x] CRUD - update
- [x] CRUD - delete

**Fichier:** `src/test/java/net/landry/sharemebackend/integration/repository/ContactProfileRepositoryIntegrationTest.java`

### 3.4 ShareTokenRepositoryIntegrationTest
- [x] findByToken - token trouve
- [x] findByToken - token non trouve
- [x] countByOwnerUserIdAndStatus - tokens ACTIVE
- [x] countByOwnerUserIdAndStatus - tokens REVOKED
- [x] countByOwnerUserIdAndStatus - zero tokens
- [x] countByOwnerUserIdAndStatus - pas de tokens d'autres users
- [x] CRUD - save and retrieve
- [x] CRUD - update status
- [x] CRUD - increment used count

**Fichier:** `src/test/java/net/landry/sharemebackend/integration/repository/ShareTokenRepositoryIntegrationTest.java`

### 3.5 AuthControllerIntegrationTest
- [x] register - nouvel utilisateur avec tokens
- [x] register - compte PRO
- [x] register - conflit email existant
- [x] register - conflit username existant
- [x] login - avec email
- [x] login - avec username
- [x] login - mot de passe incorrect
- [x] login - utilisateur inexistant
- [x] refresh - token valide
- [x] refresh - token invalide

**Fichier:** `src/test/java/net/landry/sharemebackend/integration/controller/AuthControllerIntegrationTest.java`

### 3.6 ShareFlowIntegrationTest
- [x] Flow complet: profil -> token -> QR -> resolve
- [x] Creation et revocation de token
- [x] Creation d'evenement match pour RENCONTRE
- [x] Verification de signature token

**Fichier:** `src/test/java/net/landry/sharemebackend/integration/controller/ShareFlowIntegrationTest.java`

---

## 4. Commandes pour executer les tests

```bash
# Tous les tests
mvn test

# Tests unitaires des services uniquement
mvn test -Dtest="*ServiceTest"

# Tests unitaires des controllers uniquement
mvn test -Dtest="*ControllerTest" -DexcludedGroups=integration

# Tests d'integration uniquement (necessite Docker)
mvn test -Dtest="*IntegrationTest"

# Test specifique
mvn test -Dtest="AuthServiceTest"

# Avec rapport de couverture (si JaCoCo configure)
mvn test jacoco:report
```

---

## 5. Structure des fichiers de tests

```
src/test/
├── java/net/landry/sharemebackend/
│   ├── auth/
│   │   ├── controller/
│   │   │   └── AuthControllerTest.java
│   │   └── service/
│   │       └── AuthServiceTest.java
│   ├── user/
│   │   ├── controller/
│   │   │   └── UserControllerTest.java
│   │   └── service/
│   │       ├── UserServiceTest.java
│   │       ├── AccountPlanServiceTest.java
│   │       ├── AccountUsageServiceTest.java
│   │       └── AccountLimitsServiceTest.java
│   ├── contactprofile/
│   │   ├── controller/
│   │   │   └── ContactProfileControllerTest.java
│   │   └── service/
│   │       └── ContactProfileServiceTest.java
│   ├── device/
│   │   ├── controller/
│   │   │   └── DeviceControllerTest.java
│   │   └── service/
│   │       └── DeviceServiceTest.java
│   ├── share/
│   │   ├── controller/
│   │   │   └── ShareControllerTest.java
│   │   └── service/
│   │       ├── ShareServiceTest.java
│   │       ├── QrCodeServiceTest.java (existant)
│   │       └── ScanTrackingServiceTest.java (existant)
│   ├── audit/
│   │   └── service/
│   │       └── AuditServiceTest.java
│   └── integration/
│       ├── AbstractIntegrationTest.java
│       ├── controller/
│       │   ├── AuthControllerIntegrationTest.java
│       │   └── ShareFlowIntegrationTest.java
│       └── repository/
│           ├── UserRepositoryIntegrationTest.java
│           ├── ContactProfileRepositoryIntegrationTest.java
│           └── ShareTokenRepositoryIntegrationTest.java
└── resources/
    └── application-test.yml
```

---

## 6. Technologies utilisees

- **JUnit 5** - Framework de tests
- **Mockito** - Mocking des dependances
- **AssertJ** - Assertions fluides
- **Spring Boot Test** - Tests d'integration Spring
- **MockMvc** - Tests des controllers REST
- **TestContainers** - Base de donnees PostgreSQL pour tests d'integration
- **H2** - Base de donnees en memoire (alternative)

---

## 7. Notes importantes

1. **Tests d'integration**: Necessitent Docker pour executer le container PostgreSQL
2. **Securite desactivee**: Les tests unitaires des controllers utilisent `@AutoConfigureMockMvc(addFilters = false)`
3. **Transactions**: Les tests d'integration utilisent `@Transactional` pour rollback automatique
4. **Pattern utilise**: Structure Nested avec `@DisplayName` pour une meilleure lisibilite

---

*Document genere le 10/01/2026*
