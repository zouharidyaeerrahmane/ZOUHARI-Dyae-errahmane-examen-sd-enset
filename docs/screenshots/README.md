# Captures d'écran

Captures réalisées sur l'application réelle (services Spring Boot, Eureka, Axon/JPA, frontend React)
avec Microsoft Edge en mode headless via Playwright.

| Fichier | Description |
|---|---|
| `ui-beneficiaries.png` | page Bénéficiaires avec données de démonstration |
| `ui-beneficiary-form.png` | formulaire de création d'un bénéficiaire |
| `ui-validation-rib.png` | rejet d'un RIB invalide (clé modulo 97) |
| `ui-event-history.png` | flux d'événements d'un bénéficiaire (Event Sourcing) |
| `ui-transfers.png` | page Virements avec filtres et transitions d'état |
| `ui-chatbot.png` | assistant conversationnel et outil MCP invoqué |
| `eureka-dashboard.png` | tableau de bord Eureka avec les services enregistrés |
| `swagger-beneficiary.png` | documentation OpenAPI du service bénéficiaires |
| `swagger-transfer.png` | documentation OpenAPI du service virements |
| `api-statistics.png` | réponse JSON des statistiques via la passerelle |
| `api-event-history.png` | réponse JSON de l'historique d'un virement |
| `tests-beneficiary.png` | rapport Surefire complet (bénéficiaires) |
| `tests-transfer.png` | rapport Surefire complet (virements) |
| `tests-chatbot.png` | rapport Surefire complet (assistant) |
| `tests-*-summary.png` | extraits des rapports utilisés dans le rapport LaTeX |

## Régénération

Les captures d'interface peuvent être reproduites avec Playwright et Microsoft Edge :

```javascript
const { chromium } = require('playwright');
const browser = await chromium.launch({ channel: 'msedge', headless: true });
const page = await browser.newPage({ viewport: { width: 1440, height: 900 }, deviceScaleFactor: 2 });
await page.goto('http://localhost:5173/beneficiaries');
await page.waitForSelector('table tbody tr');
await page.screenshot({ path: 'ui-beneficiaries.png' });
```
