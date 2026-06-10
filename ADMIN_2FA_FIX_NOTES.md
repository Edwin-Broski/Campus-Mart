# Admin 2FA Fix - Navigation & ViewModel Sharing

## Issue Fixed
The 2FA verification code screen was not accessible after admin login because the ViewModel state was being lost during navigation.

## Root Cause
- AdminLoginRoute and Admin2FARoute each created separate ViewModel instances
- When navigating between screens, the new instance had no state (admin email, code, etc.)
- This made the 2FA screen appear empty with no way to enter the code

## Solution Implemented

### Changes Made:
1. **AdminLoginRoute.kt**
   - Changed viewModel parameter from `viewModel: AdminLoginViewModel = viewModel()` to `viewModel: AdminLoginViewModel` (required parameter)
   - Now accepts the ViewModel from the navigation layer

2. **Admin2FARoute.kt**
   - Changed viewModel parameter from `viewModel: AdminLoginViewModel = viewModel()` to `viewModel: AdminLoginViewModel` (required parameter)
   - Now accepts the ViewModel from the navigation layer

3. **CampusMartNavigation.kt**
   - Both ADMIN_LOGIN_ROUTE and ADMIN_2FA_ROUTE now use `viewModel(key = "admin_login")`
   - This ensures they share the same ViewModel instance across navigation
   - State is preserved as the user moves between login and verification screens

## How to Test

1. **Build and run the app**
   ```bash
   ./gradlew build
   ```

2. **Test the complete 2FA flow:**
   - Open the app and tap "Admin Login" button on the login screen
   - Enter credentials:
     - Username: `admin`
     - Password: `admin123`
   - You should see a message "Verification code sent to [email]"
   - **Check Android Studio's Logcat** for the mock verification code (5 digits, e.g., "12345")
   - The app should automatically navigate to the 2FA screen
   - Enter the 5-digit code from the logs
   - Tap "Verify Code"
   - On success, you should be taken to the Admin Dashboard

3. **Verify the Database:**
   - The verification code should be inserted into `admin_verification_codes` table
   - After verification, the code should be marked as `used = true`

## Expected Behavior

✅ **After Login:**
- User sees message: "Verification code sent to [admin email]"
- Code is logged in Logcat
- Code is inserted into database with 10-minute expiration

✅ **2FA Screen:**
- Admin email is displayed: "Enter the 5-digit code sent to [email]"
- Input field accepts exactly 5 digits
- Resend button shows countdown timer (30 seconds)

✅ **After Code Entry:**
- Valid code: Navigate to Admin Dashboard
- Invalid/Expired code: Show error message "Invalid or expired code"
- Can resend code after 30-second cooldown

## Additional Notes

- The mock implementation logs the code to Logcat instead of sending via email
- RLS policies allow code insertion without authentication for testing
- In production, implement real email sending and hashed password verification
- Session should persist the admin state after 2FA success

