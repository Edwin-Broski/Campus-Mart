# How to Find the Verification Code in Logcat

## Step-by-Step Guide

### 1. **Open Android Studio Logcat**
   - Run the app on an emulator or connected device
   - In Android Studio, go to the bottom panel
   - Click on **"Logcat"** tab (next to "Problems", "Terminal", etc.)
   - Or use keyboard shortcut: **Alt + 6** (on Windows)

### 2. **Filter by Tag "Admin2FA"**
   - In the Logcat panel, you'll see a text field that says "Search" or "Filter"
   - Type: **Admin2FA**
   - This will show only logs from the 2FA process

### 3. **Look for the Verification Code**
   - You should see a log message like:
   ```
   D/Admin2FA: Verification code for admin@example.com: 12345
   ```
   - The number (e.g., `12345`) is your **5-digit verification code**
   - Copy this code

### 4. **Back in the App**
   - The app will have navigated to the "2FA Screen"
   - You should see the message: "Enter the 5-digit code sent to admin@example.com"
   - Paste or type the code from Logcat (e.g., `12345`)
   - Tap "Verify Code"
   - On success → Goes to Admin Dashboard

---

## Alternative: Filter by Log Level

If filtering by tag doesn't work:
1. Click the **"Log Level"** dropdown in Logcat (top right)
2. Select **"Debug"** or **"Verbose"**
3. Then search for "Admin2FA" in the search box

---

## Where the Code is Generated

The verification code is generated and logged in `AdminLoginViewModel.kt`:

```kotlin
// Line 97 - This is where the code is logged
Log.d("Admin2FA", "Verification code for $email: $code")
```

---

## Complete 2FA Flow

```
1. Main Screen
   ↓ (Tap "Admin Login")
2. Admin Login Screen
   ↓ (Enter: admin / admin123)
3. Code Generated & Logged
   ↓ (Check Logcat for code like "12345")
4. 2FA Verification Screen
   ↓ (Enter the 5-digit code from Logcat)
5. Admin Dashboard
   ↓ (Success!)
```

---

## Troubleshooting

### "I don't see the log message"
- Make sure the app is running
- Check if you're filtering by the correct tag "Admin2FA"
- Try searching for "Verification code" in Logcat instead
- Check the log level is set to "Debug" or "Verbose"

### "The code is different each time"
- Yes! The code is randomly generated (0-99999)
- Format: Always 5 digits with leading zeros if needed
- Each code is valid for 10 minutes

### "I see the message but no code number"
- The code is always in the format: `Verification code for [email]: [5-digit-code]`
- Make sure you're reading the entire log line
- Example: `D/Admin2FA: Verification code for admin@example.com: 54321`

---

## Additional Debug Logs

You'll also see these logs during the 2FA process:

```
D/AdminLoginVM: Admin login attempt
D/Admin2FA: Verification code for [email]: [code]
D/AdminLoginVM: Code verified successfully
D/AdminLoginVM: Verification failed (if code is wrong)
```

All logs use the tags: **AdminLoginVM** or **Admin2FA**

