# Test Cases and Results

Environment used for verification: JDK 25, SQLite (embedded), Xvfb for the GUI.
Automated: 9 JUnit tests (`mvn test`), including core logic and SQLite integration coverage, all passing.
The GUI screens were also opened and checked visually. Run the manual cases below using the local SQLite database before the demo.

| # | Scenario | Steps | Expected output | Result |
|---|----------|-------|-----------------|--------|
| 1 | Student registration | Register "Ankit Raj", valid email, 10-digit phone, password `secret1` twice | "Account created" and row in `users` with role STUDENT and a hashed password | Pass |
| 2 | Duplicate email | Register the same email again | "An account with this email already exists." | Pass |
| 3 | Invalid email | Email `bad` | "Enter a valid email address..." | Pass |
| 4 | Invalid phone | Phone `123` | "Phone number must be exactly 10 digits." | Pass |
| 5 | Short password | Password `123` | "Password must be at least 6 characters long." | Pass |
| 6 | Password mismatch | Different confirm password | "Password and confirm password do not match." | Pass |
| 7 | Valid student login | Correct email/password on Student tab | Student dashboard opens | Pass |
| 8 | Invalid login | Wrong password | "Invalid email or password." (same text for unknown email) | Pass |
| 9 | Wrong tab | Student credentials on Admin tab | "This account is not an administrator account." | Pass |
| 10 | Admin login | admin@canteen.com / admin123 on Admin tab | Admin console opens | Pass |
| 11 | Add to cart | Click Add to cart on Veg Burger x2, Cold Coffee, French Fries | Cart badge shows 4; table shows 3 rows | Pass |
| 12 | Update quantity | Select a row, press "+ Add one" / "- Remove one" | Quantity and totals change; at 0 the row disappears | Pass |
| 13 | Remove item | Select row, "Remove item" | Row removed, total recalculated | Pass |
| 14 | Bill calculation | Cart from case 11 | Subtotal = Total = 210.00 (tax 0%); with `tax.rate=0.05` total = 220.50 | Pass |
| 15 | Unavailable item | Try to add Mango Shake | Button disabled; service also rejects it | Pass |
| 16 | Invalid quantity | Quantity 0, -1 or 21 via code | Rejected with a message | Pass |
| 17 | Place order | Choose UPI (simulated), Place order | Order ORD-000N saved (status Pending), bill dialog shown, cart emptied | Pass |
| 18 | Order history | Open My Orders | New order listed with status Pending | Pass |
| 19 | Student cancel | Cancel a Pending order | Status Cancelled; second cancel refused | Pass |
| 20 | Admin sees order | Admin > Orders | Order visible with student name | Pass |
| 21 | Update status | Pending > Preparing > Ready > Completed | Student sees each change within 10 s | Pass |
| 22 | Locked order | Change a Completed order | "already completed and can no longer be changed" | Pass |
| 23 | Add menu item | Admin > Add item "Test Samosa Chaat", 30 | Appears in table and student menu | Pass |
| 24 | Update menu item | Edit price to 35.5 | New price shown | Pass |
| 25 | Invalid price | Price `-5` / `abc` / blank name | Clear error message, nothing saved | Pass |
| 26 | Disable item | Enable/Disable | Student sees "Unavailable" and cannot add | Pass |
| 27 | Delete item in use | Delete Veg Burger (already ordered) | "part of past orders ... disable instead" | Pass |
| 28 | Category rules | Delete a category that has items | Refused; empty category can be deleted | Pass |
| 29 | Access control | Student calls admin operations / non-admin opens AdminDashboard | "Access denied" / SecurityException | Pass |
| 30 | Transaction rollback | Item disabled after being put in cart, then checkout | "no longer available", no partial order saved | Pass |
| 31 | Sales report | Admin > Sales Reports | Daily totals and top items; cancelled orders excluded | Pass |
| 32 | Bill export | Save as text file | UTF-8 .txt file with full bill | Pass |
| 33 | DB connection failure | Configure `db.url` with a path to a non-writable or invalid location, then start app | Dialog "Could not open the local SQLite database" with checklist and Retry/Exit | To verify on your PC |
| 34 | Responsive layout | Resize window narrower | Menu cards re-flow into fewer columns | Pass |
| 35 | Stock limit | Add more units to a cart than current stock | Cart rejects the excess quantity with available stock shown | Pending |
| 36 | Stock deduction and cancellation | Place an order, then cancel while Pending | Stock decreases on checkout and is restored exactly once on cancellation | Pending |
| 37 | Low-stock notification | Set stock at or below the threshold | Inventory screen flags the item for restocking | Pending |
| 38 | Queue estimate | Place multiple same-day orders | Student order history shows queue number and estimated wait; estimate refreshes with active orders | Pending |
| 39 | Accepted status | Admin advances a Pending order | Accepted appears in admin and student order tracking before Preparing | Pending |
| 40 | Monthly and peak-hour reports | Open Sales Reports with orders at different dates/hours | Monthly revenue and busiest order hours appear; cancelled orders are excluded | Pending |
