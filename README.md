# Shop Owner App - Case 4

Android application for shop owner with SQLite database.

## Features

1. Register shop owner account
2. Login shop owner
3. Add product: name, type, quantity, price, and image (from gallery)
4. Set discount for a product, example: 10% for oranges
5. View product list: name, image, quantity, normal price, and discount price (if there is a discount)
6. Time-based discount: discount is only active on a specific date range.
   Example: 10% for oranges on 12-12-2024.
   In the main page, change the transaction date to 12-12-2024 to see the discount price.

## How to try the time-based discount

1. Register a new account, for example shop name "MyShop".
2. Login and tap "Add Product".
3. Fill the form: name "Oranges", type "Fruit", quantity 50, price 15000.
4. Fill discount percent "10", check "Discount only on specific date",
   then set Start Date and End Date to 12-12-2024. Save.
5. In the main page the transaction date is today, so the normal price is shown.
6. Tap "Change Date", pick 12-12-2024. The discount price Rp 13500 will be shown.

## Database

Database file: `shop.db` (SQLite)

Tables:

- `users`: id, shop_name, owner_name, email, password
- `products`: id, owner_email, name, type, quantity, price, image_uri
- `discounts`: id, product_id, percent, start_date, end_date
