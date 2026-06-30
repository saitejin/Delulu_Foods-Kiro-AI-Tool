# Delulu Foods — Complete API Documentation

> Base URL for all requests: `http://localhost:8080`  
> All protected endpoints require: `Authorization: Bearer <access_token>`

---

## Authentication

### POST `/api/v1/auth/signup`
Register a new account.

**Request Body:**
```json
{
  "email": "john@example.com",
  "password": "John@1234",
  "role": "CUSTOMER"
}
```
Roles: `CUSTOMER`, `CHEF`, `RIDER`, `ADMIN`

**Response `201`:**
```json
{
  "success": true,
  "message": "Account created successfully.",
  "data": {
    "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 900,
    "accountId": 1,
    "email": "john@example.com",
    "role": "CUSTOMER"
  }
}
```

---

### POST `/api/v1/auth/login`
**Request Body:**
```json
{ "email": "john@example.com", "password": "John@1234" }
```
**Response `200`:** Same structure as signup response.

---

### POST `/api/v1/auth/refresh-token`
**Request Body:**
```json
{ "refreshToken": "eyJhbGciOiJIUzUxMiJ9..." }
```

---

### POST `/api/v1/auth/logout` 🔒
Invalidates the current session.

---

### PUT `/api/v1/auth/change-password` 🔒
```json
{ "currentPassword": "John@1234", "newPassword": "NewPass@5678" }
```

---

### POST `/api/v1/auth/forgot-password`
```
?email=john@example.com
```

---

### POST `/api/v1/auth/reset-password`
```
?token=<reset_token>&newPassword=NewPass@5678
```

---

## User Profiles

### POST `/api/v1/users/profile` 🔒
Create profile after signup.
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "phone": "9876543210",
  "dateOfBirth": "1995-06-15",
  "gender": "MALE"
}
```

### GET `/api/v1/users/profile` 🔒
Get own profile.

### PUT `/api/v1/users/profile` 🔒
Update profile (same body as create).

---

## Delivery Addresses

### POST `/api/v1/users/addresses` 🔒
```json
{
  "addressLabel": "Home",
  "addressLine1": "42, MG Road",
  "addressLine2": "Near City Mall",
  "city": "Bangalore",
  "state": "Karnataka",
  "pincode": "560001",
  "landmark": "Opposite HDFC Bank",
  "latitude": 12.9716,
  "longitude": 77.5946,
  "isDefault": true
}
```

### GET `/api/v1/users/addresses` 🔒
List all saved addresses.

### PUT `/api/v1/users/addresses/{addressId}` 🔒
Update an address.

### DELETE `/api/v1/users/addresses/{addressId}` 🔒
Remove an address.

---

## Restaurants

### GET `/api/v1/restaurants/browse`
Browse restaurants by city (public).
```
?city=Bangalore&page=0&size=10
```

### GET `/api/v1/restaurants/search`
Search restaurants (public).
```
?city=Bangalore&query=pizza&page=0&size=10
```

### GET `/api/v1/restaurants/top-rated`
Top rated restaurants in a city (public).
```
?city=Bangalore
```

### GET `/api/v1/restaurants/{restaurantId}`
Full restaurant details + menu (public).

### POST `/api/v1/restaurants` 🔒 `(CHEF)`
Register a new restaurant.
```json
{
  "name": "Biryani Palace",
  "description": "Authentic Hyderabadi biryani since 1990",
  "cuisineType": "Biryani, Mughlai",
  "addressLine": "12, Brigade Road",
  "city": "Bangalore",
  "state": "Karnataka",
  "pincode": "560025",
  "latitude": 12.9716,
  "longitude": 77.5946,
  "phone": "9876543210",
  "email": "biryanipalace@example.com",
  "avgDeliveryTimeMinutes": 35,
  "minimumOrderValue": 149.0,
  "deliveryFee": 30.0,
  "opensAt": "10:00:00",
  "closesAt": "23:00:00",
  "isVegOnly": false
}
```

### PUT `/api/v1/restaurants/{restaurantId}` 🔒 `(CHEF)`
Update restaurant details.

### PUT `/api/v1/restaurants/{restaurantId}/toggle-status` 🔒 `(CHEF)`
Toggle restaurant open/closed.

### GET `/api/v1/restaurants/my-restaurants` 🔒 `(CHEF)`
Get chef's own restaurants.

### PUT `/api/v1/restaurants/{restaurantId}/approve` 🔒 `(ADMIN)`
Approve a restaurant for listing.

---

## Menu Management

### GET `/api/v1/menus/public/{restaurantId}/categories`
Get all menu categories with items (public).

### GET `/api/v1/menus/public/{restaurantId}/bestsellers`
Get bestseller items (public).

### GET `/api/v1/menus/public/{restaurantId}/search?query=paneer`
Search menu items (public).

### POST `/api/v1/menus/{restaurantId}/categories` 🔒 `(CHEF)`
Add a menu category.
```json
{ "name": "Starters", "description": "Light bites to begin with", "displayOrder": 1 }
```

### PUT `/api/v1/menus/{restaurantId}/categories/{categoryId}` 🔒 `(CHEF)`
Update a category.

### POST `/api/v1/menus/{restaurantId}/categories/{categoryId}/items` 🔒 `(CHEF)`
Add a menu item.
```json
{
  "name": "Paneer Tikka",
  "description": "Marinated cottage cheese grilled to perfection",
  "price": 249.0,
  "discountedPrice": 199.0,
  "imageUrl": "https://cdn.delulufoods.com/items/paneer-tikka.jpg",
  "foodType": "VEG",
  "isAvailable": true,
  "isBestseller": true,
  "caloriesKcal": 320,
  "prepTimeMinutes": 20,
  "displayOrder": 1
}
```
`foodType`: `VEG`, `NON_VEG`, `EGG`, `VEGAN`

### PUT `/api/v1/menus/{restaurantId}/items/{itemId}` 🔒 `(CHEF)`
Update a menu item.

### PUT `/api/v1/menus/{restaurantId}/items/{itemId}/toggle` 🔒 `(CHEF)`
Toggle item availability.

---

## Cart

### GET `/api/v1/cart` 🔒
View cart with pricing breakdown.

### POST `/api/v1/cart/items` 🔒
Add item to cart.
```json
{ "restaurantId": 1, "menuItemId": 5, "quantity": 2 }
```
> ⚠️ Adding an item from a different restaurant clears the existing cart.

### PUT `/api/v1/cart/items/{menuItemId}?quantity=3` 🔒
Update item quantity. Set to 0 to remove.

### DELETE `/api/v1/cart/items/{menuItemId}` 🔒
Remove a specific item from cart.

### DELETE `/api/v1/cart` 🔒
Clear entire cart.

---

## Orders

### POST `/api/v1/orders` 🔒 `(CUSTOMER)`
Place an order from the current cart.
```
?addressLine=42 MG Road&city=Bangalore&pincode=560001&lat=12.97&lng=77.59
```
**Request Body:**
```json
{
  "deliveryAddressId": 1,
  "paymentMethod": "ONLINE",
  "couponCode": "WELCOME50",
  "cookingInstructions": "Extra spicy please",
  "useWallet": false
}
```
`paymentMethod`: `ONLINE`, `WALLET`, `COD`

### GET `/api/v1/orders/my-orders` 🔒 `(CUSTOMER)`
Order history.
```
?page=0&size=10
```

### GET `/api/v1/orders/{orderId}` 🔒 `(CUSTOMER)`
Order details.

### PUT `/api/v1/orders/{orderId}/cancel` 🔒 `(CUSTOMER)`
Cancel an order (only PENDING or CONFIRMED status).
```
?reason=Changed my mind
```

### GET `/api/v1/orders/restaurant/{restaurantId}` 🔒 `(CHEF)`
Restaurant order dashboard.
```
?status=CONFIRMED&page=0&size=20
```
`status` options: `PENDING`, `CONFIRMED`, `PREPARING`, `READY_FOR_PICKUP`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`

### PUT `/api/v1/orders/{orderId}/status` 🔒 `(CHEF/RIDER/ADMIN)`
Update order status.
```json
{ "status": "PREPARING", "cancellationReason": null }
```

**Valid Status Transitions:**

| Role  | Allowed Transitions                                           |
|-------|---------------------------------------------------------------|
| CHEF  | CONFIRMED → PREPARING → READY_FOR_PICKUP, any → CANCELLED    |
| RIDER | OUT_FOR_DELIVERY → DELIVERED                                  |
| ADMIN | Any → Any                                                     |

### PUT `/api/v1/orders/{orderId}/assign-rider` 🔒 `(ADMIN)`
```
?agentId=3&agentName=Rahul Kumar
```

---

## Coupons

### GET `/api/v1/coupons/active`
View all active coupons (public).

### GET `/api/v1/coupons/validate` 🔒
Validate a coupon before applying.
```
?code=WELCOME50&subtotal=350&deliveryFee=30&restaurantId=1
```

### POST `/api/v1/coupons` 🔒 `(ADMIN)`
Create coupon.
```json
{
  "code": "MONSOON30",
  "description": "30% off during monsoon season",
  "couponType": "PERCENTAGE",
  "discountValue": 30.0,
  "maxDiscountAmount": 150.0,
  "minimumOrderValue": 299.0,
  "totalUsageLimit": 5000,
  "perUserUsageLimit": 2,
  "validFrom": "2024-06-01T00:00:00",
  "validUntil": "2024-09-30T23:59:59"
}
```
`couponType`: `FLAT`, `PERCENTAGE`, `FREE_DELIVERY`

### PUT `/api/v1/coupons/{couponId}/toggle` 🔒 `(ADMIN)`
Enable or disable a coupon.

---

## Payments

### POST `/api/v1/payments/initiate` 🔒
Initiate payment after placing an order.
```json
{ "orderId": 42, "amount": 349.0, "method": "ONLINE" }
```

**Response includes `checkoutUrl` for online payments.**

### POST `/api/v1/payments/webhook`
Payment gateway callback (no auth required).
```json
{
  "gatewayTransactionRef": "GW-A1B2C3D4",
  "internalTransactionId": "PAY-20240601-00001",
  "status": "SUCCESS",
  "failureReason": null
}
```

### POST `/api/v1/payments/refund/{orderId}` 🔒 `(ADMIN)`
Process refund for a cancelled order.

### GET `/api/v1/payments/order/{orderId}` 🔒
All payment attempts for an order.

### GET `/api/v1/payments/my-payments` 🔒
Customer's full payment history.

---

## Delivery & Tracking

### POST `/api/v1/delivery/agents/register` 🔒 `(RIDER)`
Register as a delivery agent.
```json
{
  "fullName": "Rahul Kumar",
  "phone": "9876543210",
  "vehicleNumber": "KA01AB1234",
  "vehicleType": "MOTORCYCLE"
}
```
`vehicleType`: `BICYCLE`, `MOTORCYCLE`, `CAR`

### PUT `/api/v1/delivery/agents/status` 🔒 `(RIDER)`
Go online or offline.
```
?status=ONLINE
```
`status`: `ONLINE`, `OFFLINE`

### PUT `/api/v1/delivery/agents/location` 🔒 `(RIDER)`
Update real-time GPS location.
```json
{ "latitude": 12.9716, "longitude": 77.5946 }
```

### GET `/api/v1/delivery/agents/me` 🔒 `(RIDER)`
Get own agent profile.

### GET `/api/v1/delivery/agents/available` 🔒 `(ADMIN)`
List all online agents.

### GET `/api/v1/delivery/tracking/{orderId}`
Track an order in real-time (public).

### POST `/api/v1/delivery/tracking` 🔒 `(ADMIN/CHEF)`
Create tracking record for a new order.
```json
{
  "orderId": 42,
  "orderNumber": "DLF-20240601-00042",
  "destinationLatitude": 12.9716,
  "destinationLongitude": 77.5946,
  "destinationAddress": "42, MG Road, Bangalore"
}
```

### PUT `/api/v1/delivery/tracking/{orderId}/status` 🔒
Advance tracking status.
```
?status=ORDER_PICKED_UP&agentName=Rahul Kumar
```

**Tracking Status Flow:**
```
ORDER_PLACED → ORDER_CONFIRMED → PREPARING → READY_FOR_PICKUP
→ RIDER_ASSIGNED → ORDER_PICKED_UP → OUT_FOR_DELIVERY → ARRIVING_SOON → DELIVERED
```

---

## Reviews

### GET `/api/v1/restaurants/{restaurantId}/reviews`
Get paginated reviews (public).
```
?page=0&size=10
```

### POST `/api/v1/restaurants/{restaurantId}/reviews` 🔒 `(CUSTOMER)`
Submit a review.
```json
{
  "orderId": 42,
  "rating": 5,
  "reviewText": "Absolutely delicious! Will definitely order again."
}
```

### DELETE `/api/v1/restaurants/{restaurantId}/reviews/{reviewId}` 🔒 `(ADMIN)`
Hide a review.

---

## Notifications

### GET `/api/v1/notifications` 🔒
Get notification inbox.
```
?page=0&size=20
```

### GET `/api/v1/notifications/unread-count` 🔒
Get count of unread notifications.
**Response:** `{ "unreadCount": 3 }`

### PUT `/api/v1/notifications/{notificationId}/read` 🔒
Mark one notification as read.

### PUT `/api/v1/notifications/mark-all-read` 🔒
Mark all notifications as read.

### POST `/api/v1/notifications/send` 🔒 `(ADMIN)`
Push a custom notification.
```json
{
  "recipientId": 1,
  "type": "PROMOTIONAL",
  "title": "Weekend Special Offer!",
  "message": "Get 20% off all weekend orders. Use code WEEKEND20.",
  "referenceId": null,
  "referenceType": null
}
```

### POST `/api/v1/notifications/email/send` 🔒 `(ADMIN)`
Send a direct email.
```json
{
  "recipientEmail": "customer@example.com",
  "subject": "Special offer just for you!",
  "templateName": "welcome",
  "templateVariables": { "firstName": "John" }
}
```

---

## Common Response Format

**Success:**
```json
{
  "success": true,
  "message": "Operation completed.",
  "data": { ... },
  "statusCode": 200,
  "timestamp": "2024-06-01T12:00:00"
}
```

**Error:**
```json
{
  "success": false,
  "message": "Error description.",
  "statusCode": 400,
  "timestamp": "2024-06-01T12:00:00"
}
```

**Validation Error:**
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "email": "Please provide a valid email address",
    "password": "Password must be at least 8 characters"
  },
  "statusCode": 400
}
```

---

## HTTP Status Codes Used

| Code | Meaning                          |
|------|----------------------------------|
| 200  | OK                               |
| 201  | Created                          |
| 400  | Bad Request / Validation Error   |
| 401  | Unauthorized (missing/bad token) |
| 403  | Forbidden (wrong role)           |
| 404  | Resource Not Found               |
| 409  | Conflict (duplicate resource)    |
| 500  | Internal Server Error            |
| 503  | Service Unavailable (circuit breaker) |
