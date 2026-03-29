# 📦 Gestion du Parc Informatique - Province de Larache

Une application backend Spring Boot permettant de gérer le parc informatique d’une administration : matériel, utilisateurs, affectations, tickets de maintenance, interventions et statistiques.

---

## 🛠️ Fonctionnalités principales

### 🔧 Gestion du matériel
- Ajout, modification, suppression, consultation
- Attributs dynamiques selon la catégorie (clé/valeur)
- Catégories prises en charge : Unité centrale, Écran, Vidéoprojecteur, Imprimante, etc.
- Suivi de l'état de santé : `NEW`, `VERY_GOOD_CONDITION`, `FUNCTIONAL`, etc.

### 👤 Fonctionnaires
- CRUD complet des fonctionnaires
- Recherche par nom complet, email, CIN, téléphone, fonction, division

### 📦 Affectation
- Affectation de matériel à un fonctionnaire
- Retour en stock
- Réaffectation avec historique
- Suivi de l’état du stock (`inStock`)

### 🧾 Tickets de maintenance
- Création de tickets avec statut `OUVERT`, `EN_COURS`, `CLOS`
- Ajout d'interventions avec technicien, date et description
- Clôture de tickets
- Export PDF ticket + interventions

### 📊 Statistiques
- Génération de graphiques Excel : par statut, par division, par technicien, durée moyenne de résolution

---

## 🔍 Recherches multicritères

- 📦 **Matériel** : inventaire, type, marque, état, division, disponibilité
- 👤 **Fonctionnaire** : nom complet, CIN, email, division
- 🧾 **Tickets** : date de création, statut, utilisateur, matériel

---

## 📚 Technologies utilisées

| Technologie        | Version     |
|--------------------|-------------|
| Java               | 17          |
| Spring Boot        | 3.x         |
| Spring Data JPA    | ✅          |
| Hibernate          | ✅          |
| Lombok             | ✅          |
| Swagger/OpenAPI    | ✅          |
| iText              | PDF export  |
| Apache POI         | Excel export|
| PostgreSQL (ou MySQL)| 🎯        |


<h1>Boumhamdi Seddik</h1>