# Campus Mart - Project Functionality and Flow Report

## Project Overview
**Campus Mart** is a specialized marketplace application designed for university students to buy and sell products within their campus community. The platform facilitates easy commerce by connecting student sellers with student buyers, all while being monitored by a central administrative system.

---

## 1. Project Functionality by User Role

### A. Buyer Functionality
The Buyer role is designed for a seamless shopping experience tailored to campus life.
*   **Product Discovery**: Buyers can browse products through **Lazy Layouts** (Row and Grid) categorized by type (e.g., Electronics, Stationery, Clothing).
*   **Search & Filter**: Real-time search functionality allows buyers to find specific items quickly.
*   **Featured Products**: A curated section highlighting trending or high-value items using a `LazyRow`.
*   **Direct Contact**: Integration with communication tools allowing buyers to contact sellers directly via **WhatsApp**, **Phone**, or **Email**.
*   **Cart Management**: Ability to add items to a shopping cart for organized purchasing.
*   **Location-Based Browsing**: Filtering products based on campus locations like "Main Campus" or "Kampala Campus".

### B. Seller Functionality
The Seller role provides students with a micro-business management suite.
*   **Product Listing**: Tools to upload products including name, description, category, condition (New/Used), and price.
*   **Media Management**: Integration with the device gallery via `PickVisualMediaRequest` to upload product images to **Supabase Storage**.
*   **Inventory Dashboard**: A comprehensive view of active listings with options to **Edit** or **Delete** products.
*   **Analytics (Product Views)**: Sellers receive notifications and can track which buyers have viewed their products in real-time.
*   **Store Customization**: Sellers can provide store descriptions and link social media handles (Instagram/Twitter).

### C. Admin Functionality
The Admin role ensures system integrity and provides oversight.
*   **System Monitoring**: A high-level dashboard showing total users, active sellers, and active buyers.
*   **Two-Factor Authentication (2FA)**: Enhanced security for admin access via verification codes.
*   **System Logs**: Monitoring system activities including logins, product uploads, and potential risks using **Supabase Postgrest**.
*   **User Management**: Oversight of latest signups and user roles within the platform.

---

## 2. Project Flow

1.  **Authentication Flow**:
    *   Users land on the **Login Screen**.
    *   New users navigate to **Registration**, where they select a role (Buyer or Seller) and provide details.
    *   **Supabase Auth** handles identity management, ensuring secure access.
    *   Admins follow a specialized login path including a **2FA Verification** step.

2.  **Buyer Journey**:
    *   Dashboard -> Browse Categories -> View Product Details -> Contact Seller/Add to Cart.
    *   Interactions are saved to the database, triggering notifications for sellers.

3.  **Seller Journey**:
    *   Dashboard -> Floating Action Button (Add) -> Fill Details & Upload Image -> Product Live on Marketplace.
    *   Dashboard -> "Products Viewed" tab -> See who is interested in their items.

4.  **Data Synchronization**:
    *   All data operations use **Supabase Client** libraries for near-instant updates across the app.

---

## 3. Technical Implementation Highlights

### Jetpack Compose & Material 3 Features
*   **Lazy Layouts**: Utilized `LazyRow` for categories and featured products, and `LazyVerticalGrid` for search results to ensure efficient memory usage with large datasets.
*   **Scaffold**: Used as the base layout structure to manage TopBars, BottomBars, and Snacking consistently.
*   **Material 3 Components**: Implementation of `Card`, `FilterChip`, `FloatingActionButton`, and `TextField` with custom `MaterialTheme` color schemes (Primary: Green/Teal palette).
*   **State Management**: Robust use of `UiState` and `ViewModel` patterns to handle asynchronous data loading and UI transitions.
*   **Animations**: Used `AnimatedVisibility` for smooth UI transitions, such as showing/hiding conditional input fields.
*   **Coil Integration**: Used `AsyncImage` for efficient, asynchronous loading and caching of product images.

### Supabase Integration
*   **Supabase Auth**: Manages user sessions, registration, and secure login.
*   **Supabase Postgrest**: Powers the "Database as an API" for CRUD operations on products, users, and logs.
*   **Supabase Storage**: Hosts all user-uploaded profile photos and product images in dedicated buckets.
*   **Supabase Realtime**: Enables the application to listen for changes in the database, such as new product views or system logs, updating the UI without manual refreshes.
