# ShopSense — AI-Powered Inventory & Hyperlocal Promo Assistant

ShopSense is a lightweight retail decision-support prototype for independent neighbourhood stores. It helps a shop owner maintain product stock, identify expiry and replenishment risks, and create ready-to-share local promotions.

## What is included

- **Inventory workspace:** add, edit, search, filter and delete products; capture category, price, stock, minimum stock, best-before date and units sold in the last seven days.
- **Stock triage:** transparent rule-based checks for out-of-stock, near-expiry, low-stock and slow-moving/excess inventory.
- **Hyperlocal Promo Assistant:** generate an offer message from a selected product, discount, offer validity and neighbourhood; copy it, open a pre-filled WhatsApp share, or print it.
- **Reports:** inventory value, units in stock, near-expiry stock exposure and CSV export.
- **Spring Boot REST API:** optional backend with product CRUD, inventory triage and promotion-generation endpoints. H2 is the zero-configuration default; MySQL can be configured through environment variables.

## Run the frontend (fastest demo)

No build step is required. Open a terminal in `frontend` and start a local static server:

```bash
python -m http.server 5500
```

Then visit http://localhost:5500. You can also use VS Code Live Server. The demo stores inventory in the browser's `localStorage`; use the same browser to retain changes. **The current static frontend is a self-contained demo and is not yet wired to persist its CRUD operations through the Spring Boot API.**

## Run the backend API

Requirements: Java 17+ and Maven 3.9+.

```bash
cd backend
mvn spring-boot:run
```

The API starts at http://localhost:8080. The default H2 database is stored under `backend/data/` and created automatically.

### API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Health check |
| GET | `/api/products` | List inventory products |
| POST | `/api/products` | Create product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |
| GET | `/api/inventory/triage` | Return inventory risk recommendations |
| POST | `/api/promotions/generate` | Generate a promotion message |

Example product JSON:

```json
{
  "name": "Fresh Milk 500ml",
  "category": "Dairy",
  "price": 32,
  "stock": 8,
  "minimumStock": 12,
  "expiryDate": "2026-12-01",
  "unitsSoldLast7Days": 24
}
```

Example promotion request:

```json
{"productId":1,"discountPercentage":20,"area":"Andheri West","validity":"Today only"}
```

### Optional MySQL configuration

Set these environment variables before starting the backend:

- `DB_URL=jdbc:mysql://localhost:3306/shopsense`
- `DB_USERNAME=your_database_user`
- `DB_PASSWORD=your_database_password`

Create the `shopsense` database first. Do not commit credentials to GitHub. The default H2 mode is intended for a local demo, not a production deployment.

## Stock triage logic

The current implementation is explainable, deterministic rule-based decision support, not a trained machine-learning model:

1. Stock quantity of zero → **Out of stock / critical**.
2. Expiry today, tomorrow or overdue → **Critical / urgent promotion**.
3. Expiry within three days → **Near expiry / promote**.
4. Quantity at or below the configured minimum → **Low stock / replenish**.
5. Quantity at least 40 with no more than five units sold in the last seven days → **Slow-moving / excess**.
6. Otherwise → **Healthy**.

These are demo thresholds and should be calibrated for each store and product category. The promotion discount is a suggested offer, not a guarantee of margin or profitability. A shop owner should review it before publishing.

## Project structure

```text
ShopSense/
├── frontend/
│   ├── index.html
│   └── assets/ (styles.css, app.js)
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/shopsense/api/
└── docs/
```

## Important limitations before production

- No authentication, user accounts, tenant isolation or role-based authorization yet.
- Static frontend data is browser-local and separate from the backend database; connect the UI to the API before using it as a shared multi-device store system.
- Sales velocity is entered as a simple seven-day units-sold figure; no POS integration or time-series demand forecasting is included.
- WhatsApp sharing opens a user-controlled prefilled share flow. It does not automatically message customers.
- No live geolocation, customer segmentation, WhatsApp Business API integration, barcode scanner or automated expiry notifications are included.
- Validate local food-safety rules and pricing/margin before publishing any discount.

## Hackathon demo flow

1. Open Overview and point out total stock, expiry, low-stock and promotion indicators.
2. Open Inventory and add/edit a product with an expiry date and minimum quantity.
3. Open AI Stock Triage and show the generated reason and recommended action.
4. Select the at-risk product in Promo Assistant, generate a discount message, then copy/share/print it.
5. Export the inventory report as CSV.

Built as a hackathon adaptation of an earlier procurement project. The procurement-specific vendor scoring, fraud, purchase-request and supplier-performance workflows were intentionally excluded from this ShopSense prototype.
