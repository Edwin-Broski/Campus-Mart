# Admin Dashboard Implementation Guide

## **Overview**
The admin dashboard has been fully implemented with all requested features. Admins can login without creating an account and have access to system monitoring and controls.

## **1. Admin Credentials (Hardcoded)**
- **Username**: `admin`
- **Password**: `admin123`

Login with these credentials to access the admin dashboard.

## **2. Database Setup (SQL)**

### Create Admin Table
```sql
CREATE TABLE IF NOT EXISTS admins (
  aid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  username VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  email VARCHAR(255),
  full_name VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default admin
INSERT INTO admins (username, password, email, full_name) 
VALUES ('admin', 'admin123', 'admin@campusmart.com', 'Campus Mart Admin')
ON CONFLICT (username) DO NOTHING;
```

## **3. Architecture**

### Files Created:
1. **Admin.kt** - Data model for admin
2. **AdminDashboardUiState.kt** - UI state management
3. **AdminDashboardViewModel.kt** - Business logic
4. **AdminDashboardScreen.kt** - UI component
5. **AdminDashboardRoute.kt** - Route wrapper

### Modified Files:
1. **LoginViewModel.kt** - Added admin login logic
2. **LoginUiState.kt** - Added admin state tracking
3. **LoginRoute.kt** - Added admin callback handler

## **4. Admin Dashboard Features**

### Analytics Section:
- **Total Users**: Count of all users in the system
- **Active Sellers**: Count of sellers (users with seller profile)
- **Active Buyers**: Total users minus sellers
- **Events Today**: New accounts created today

### Recent New Accounts:
- Shows last 10 newly registered accounts
- Displays user name, role (seller/buyer), and registration time
- Refresh button to reload data

### System Controls:
- **Password Controls**: Send reset / Force change buttons (template)
- **System Logs**: Daily backup status and timestamps

### Additional Features:
- Loading states with spinner
- Error handling and snackbar notifications
- Data refresh capability
- Proper Material Design 3 styling matching app theme

## **5. Login Flow with Admin Support**

The login process now:
1. First checks if credentials match admin credentials (`admin` / `admin123`)
2. If admin credentials match, routes to AdminDashboardRoute
3. If not, attempts regular user authentication
4. Each login type calls a different callback (onAdminLoginClick vs onLoginClick)

## **6. Admin Dashboard Statistics**

### Real-time Calculations:
- Uses Supabase postgrest API to query user data
- Counts sellers from `sellers` table
- Calculates buyers by subtracting sellers from total users
- Filters new accounts by today's date

### Data Updates:
- Loads on initial screen composition
- Can be refreshed manually with "Refresh" button
- Handles loading states gracefully
- Includes error messages for failed data fetches

## **7. Color Scheme**

The admin dashboard uses the same theme as the application:
- **Primary**: #1ABC9C (Teal)
- **Accent Colors**: 
  - Total Users: #1ABC9C
  - Active Sellers: #4CAF50 (Green)
  - Active Buyers: #4A90E2 (Blue)
  - Events Today: #FF9800 (Orange)
- **Background**: #EAF5F1 (Light Green)
- **Surface**: White

## **8. Integration with Navigation**

To integrate the admin dashboard into your navigation:

```kotlin
// In your navigation/AppNavigation.kt or similar:
composable("login") {
    LoginRoute(
        onLoginClick = { 
            navController.navigate("buyer_dashboard") {
                popUpTo("login") { inclusive = true }
            }
        },
        onAdminLoginClick = { 
            navController.navigate("admin_dashboard") {
                popUpTo("login") { inclusive = true }
            }
        },
        // ... other callbacks
    )
}

composable("admin_dashboard") {
    AdminDashboardRoute(
        onLogoutClick = {
            navController.navigate("login") {
                popUpTo(0)
            }
        }
    )
}
```

## **9. Future Enhancements**

- Store admin credentials in database (currently hardcoded)
- Add admin management (create/edit/delete admins)
- More detailed analytics with charts
- User management controls (ban/verify users)
- Report generation
- Activity logs
- Transaction monitoring

## **10. Testing**

To test the admin dashboard:
1. Login with username: `admin`, password: `admin123`
2. You should be routed to the admin dashboard
3. View system statistics
4. Click "Refresh" to reload data
5. Use "Logout" button to return to login


