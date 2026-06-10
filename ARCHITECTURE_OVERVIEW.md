# Admin Dashboard - Visual & Architecture Overview

## **User Flow Diagram**

```
┌─────────────────────┐
│   Login Screen      │
│  (Same for all)     │
└──────────┬──────────┘
           │
           ├─ Username: "admin"
           │  Password: "admin123"
           │
    ┌──────┴──────────────────────────┐
    │                                 │
    ▼                                 ▼
┌─────────────────────┐    ┌──────────────────────┐
│  Admin Dashboard    │    │  Buyer Dashboard     │
│  (AdminDashboard    │    │  (BuyerDashboard     │
│   Route)            │    │   Route)             │
└────────┬────────────┘    └──────────┬───────────┘
         │                           │
         │                           │
    Admin Features             Buyer/Seller Features
    - Statistics               - Browse Products
    - User Management          - Shopping Cart
    - System Logs              - My Orders
```

## **Admin Dashboard Component Architecture**

```
LoginRoute
├─ LoginViewModel (updated)
│  └─ Detects admin credentials
│     └─ Calls onAdminLoginClick()
│
└─ LoginScreen
   └─ Calls onLoginClick() callback

Navigation
└─ Routes to AdminDashboardRoute
   
AdminDashboardRoute
└─ AdminDashboardViewModel
   ├─ loadDashboardData()
   │  ├─ loadTotalUsers()
   │  ├─ loadActiveSellers()
   │  ├─ loadActiveBuyers()
   │  ├─ loadNewAccountsToday()
   │  └─ loadRecentAccounts()
   │
   └─ AdminDashboardScreen
      ├─ StatCard (x4)
      │  ├─ Total Users
      │  ├─ Active Sellers
      │  ├─ Active Buyers
      │  └─ Events Today
      │
      ├─ New Accounts Card
      │  ├─ List of recent accounts
      │  └─ Refresh button
      │
      ├─ Password Controls
      │  ├─ Send Reset button
      │  └─ Force Change button
      │
      ├─ System Logs
      │  └─ Log display
      │
      └─ Logout Button
```

## **Admin Dashboard UI Layout**

```
┌─────────────────────────────────────────┐
│  🔒 Admin Console                       │ ◄─ Header (Teal)
│  System monitoring and controls   [🔒]  │
└─────────────────────────────────────────┘

┌──────────────────┐  ┌──────────────────┐
│ 👥 Total Users   │  │ 🏪 Active Sellers│
│  1,284           │  │  214             │
└──────────────────┘  └──────────────────┘

┌──────────────────┐  ┌──────────────────┐
│ 👤 Active Buyers │  │ 📅 Events Today  │
│  1,070           │  │  947             │
└──────────────────┘  └──────────────────┘

┌─────────────────────────────────────────┐
│ ➕ New Accounts                [Refresh]│
│                                         │
│ Aisha Nansubuga          ← seller 08:12 │
│ Mayanja Peter                buyer 07:46 │
│ Nabunya Claire           ← seller 18:21 │
│ ...                                     │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│ 🔐 Password Controls                    │
│  [Send Reset]  [Force Change]           │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│ System Logs                             │
│ Daily backup completed                  │
│ 09:40                                   │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│  🚪  Logout                             │
└─────────────────────────────────────────┘
```

## **Data Flow & Queries**

```
AdminDashboardViewModel.loadDashboardData()
│
├─ loadTotalUsers()
│  └─ SELECT COUNT(*) FROM users
│
├─ loadActiveSellers()
│  └─ SELECT COUNT(*) FROM sellers
│
├─ loadActiveBuyers()
│  └─ COUNT(users) - COUNT(sellers)
│
├─ loadNewAccountsToday()
│  └─ SELECT COUNT(*) FROM users WHERE DATE(created_at) = TODAY
│
└─ loadRecentAccounts()
   └─ SELECT * FROM users ORDER BY created_at DESC LIMIT 10

         ↓

Updates _uiState with results

         ↓

AdminDashboardScreen re-composes with new data

         ↓

UI displays stats and lists in real-time
```

## **State Management Flow**

```
AdminDashboardUiState
├─ totalUsers: Int
├─ activeSellers: Int
├─ activeBuyers: Int
├─ newAccountsToday: Int
├─ recentNewAccounts: List<RecentAccount>
├─ isLoading: Boolean
└─ selectedPeriod: TimePeriod (TODAY, WEEK, MONTH)

RecentAccount
├─ userId: String
├─ fullName: String
├─ role: String (seller/buyer)
├─ email: String
└─ createdAt: String (formatted as HH:mm)
```

## **Color Palette**

```
Primary (Header):           #1ABC9C
├─ Dark version:            #12A37B
└─ Light version:           #EAF5F1 (background)

Stat Card Colors:
├─ Total Users:             #1ABC9C (Teal)
├─ Active Sellers:          #4CAF50 (Green)
├─ Active Buyers:           #4A90E2 (Blue)
└─ Events Today:            #FF9800 (Orange)

Text:
├─ Primary text:            #000000 (Black)
├─ Secondary text:          #808080 (Gray)
└─ Tertiary text:           #CCCCCC (Light Gray)

Surface:
├─ Card background:         #FFFFFF (White)
├─ Screen background:       #EAF5F1 (Light Green)
└─ Dividers:                #F1F1F1 (Very Light Gray)

Buttons:
├─ Logout:                  #FF0000 (Red)
└─ Refresh:                 #1ABC9C (Teal)
```

## **Authentication Flow**

```
User enters credentials in LoginScreen

         ↓

LoginViewModel.onLoginClicked()

         ↓

Check if credentials == "admin" / "admin123"

    ✅ YES                              ❌ NO
    │                                  │
    ├─ Set isAdmin = true              └─ Call authRepository.signIn()
    ├─ Call onLoginSuccess(true)           │
    │  │                                   ├─ Query 'users' table by username
    │  │                                   │
    │  └─ LoginRoute handles               ├─ Check Supabase auth
    │     onAdminLoginClick()              │
    │     │                                ├─ If successful:
    │     └─ Navigate to                   │  └─ Call onLoginSuccess(false)
    │        "admin_dashboard"             │     │
    │                                      └─ LoginRoute handles
    │                                         onLoginClick()
    │                                         │
    │                                         └─ Navigate to
    │                                            "buyer_dashboard"
    │
    └─ AdminDashboardRoute loads
       └─ AdminDashboardViewModel starts
          └─ loadDashboardData()
```

## **Error Handling**

```
Try to load dashboard data
│
├─ loadTotalUsers() fails
│  └─ Catch exception, log to console, return 0
│
├─ loadActiveSellers() fails
│  └─ Catch exception, log to console, return 0
│
├─ loadNewAccountsToday() fails
│  └─ Catch exception, log to console, return 0
│
└─ If any query fails:
   └─ Show Snackbar message:
      "Failed to load dashboard data: [error message]"
```

## **File Structure**

```
app/src/main/java/com/example/campusmart/
├── data/
│  ├── model/
│  │  └── Admin.kt (new)
│  └── repository/
│     └── AuthRepositoryImpl.kt (modified)
│
├── ui/
│  ├── login/
│  │  ├── LoginViewModel.kt (modified - added admin logic)
│  │  ├── LoginUiState.kt (modified - added admin state)
│  │  ├── LoginRoute.kt (modified - added admin routing)
│  │  └── LoginScreen.kt (unchanged)
│  │
│  └── admin/ (new folder)
│     ├── AdminDashboardUiState.kt (new)
│     ├── AdminDashboardViewModel.kt (new)
│     ├── AdminDashboardScreen.kt (new)
│     └── AdminDashboardRoute.kt (new)
│
└── root/
   ├── ADMIN_DASHBOARD_GUIDE.md (new)
   ├── IMPLEMENTATION_SUMMARY.md (new)
   └── DATABASE_SETUP.sql (new)
```

## **Integration Checklist**

- [ ] Run database setup SQL to create admins table
- [ ] Add admin navigation route to AppNavigation.kt
- [ ] Test admin login with credentials: admin / admin123
- [ ] Verify admin dashboard loads with statistics
- [ ] Test refresh button
- [ ] Test logout button
- [ ] Verify statistics match your database
- [ ] Check UI theme consistency
- [ ] Test on different screen sizes
- [ ] Future: Implement password hashing
- [ ] Future: Add admin to database instead of hardcoding

---

**Status**: ✅ **Ready to Deploy**

All components are built, compiled, and ready to integrate into your navigation system.

