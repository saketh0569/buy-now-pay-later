# Buy Now Pay Later (BNPL) – Simplified Problem Statement

This is an in-memory implementation of a **Buy Now, Pay Later (BNPL)** system.

Users can purchase products immediately and pay later within a **30-day window**, as long as they have sufficient BNPL credit limit.

No database is required. Everything is stored in memory.

---

## Core Concepts

- **Inventory** → Products with price and quantity
- **User** → Has a BNPL credit limit
- **Order** → Created when a user buys products
- **BNPL Dues** → Orders paid later, must be cleared within 30 days

---

## Functional Requirements

### 1. Seed Inventory
- Add products to inventory
- Each product has:
  - Name
  - Quantity
  - Price
- Input can be hardcoded, file-based, or via stdin

---

### 2. View Inventory
- Display all available products
- Show price and remaining quantity
- Can be called at any time

---

### 3. Register User
- Create a new user with:
  - Basic user details
  - Initial BNPL credit limit

---

### 4. Buy Products
Users can buy products using one of the following payment methods:

#### a) PREPAID
- Order is placed successfully
- Inventory quantity is reduced
- Order is added to user’s order history

#### b) BNPL
- Order is placed successfully
- Inventory quantity is reduced
- Order is added to user’s order history
- BNPL credit limit is reduced by order amount
- If credit limit is insufficient → order must be rejected

📌 The `buy()` operation must return an **orderId**

---

### 5. Clear Dues
- User can pay BNPL dues at any time
- Payment can be:
  - Partial (selected orders)
  - Complete (all pending orders)
- After clearing dues:
  - Pending amount reduces
  - BNPL credit limit is restored accordingly

---

### 6. View Dues
- Show all unpaid BNPL orders **before a given date**
- For each due, display:
  - Order ID
  - Purchase date
  - Pending amount
  - Order details
  - Due status:
    - **PENDING** → within 30 days
    - **DELAYED** → crossed 30 days
- Sort results by **purchase date (ascending)**

---

### 7. View Order Status
- Display complete order history for a user
- Orders sorted by purchase date (ascending)
- Also show:
  - Current available BNPL credit limit

---

## Constraints & Notes

- All data is stored in memory
- No external database or APIs
- Focus on clean design and correctness
- Handle edge cases:
  - Insufficient inventory
  - Insufficient BNPL credit
  - Overdue dues

---

## One-Line Summary

**Build an in-memory BNPL system that manages inventory, users, orders, credit limits, and 30-day dues.**
