# WalletWatch Setup Guide

## 🚀 Quick Start

### **Step 1: Database Setup**
1. **Start PostgreSQL** (if not running):
   ```bash
   # Windows (if installed as service)
   net start postgresql
   
   # Or start manually from Start Menu
   ```

2. **Create Database**:
   ```sql
   -- Connect to PostgreSQL
   psql -U postgres
   
   -- Create database
   CREATE DATABASE walletwatch;
   
   -- Exit
   \q
   ```

3. **Verify Database**:
   ```bash
   psql -U postgres -d walletwatch -c "SELECT version();"
   ```

### **Step 2: Configure Database Connection**
Edit `database.properties`:
```properties
db.url=jdbc:postgresql://localhost:5432/walletwatch
db.username=postgres
db.password=Vamp@2102
```

### **Step 3: Run the Application**

**Option A: Using Batch File**
```bash
# Double-click run.bat or run from command line
run.bat
```

**Option B: Manual Command**
```bash
java -cp "out;postgresql-42.7.1.jar;jbcrypt-0.4.jar;commons-codec-1.16.0.jar" com.walletwatch.Main
```

**Option C: Test Connection First**
```bash
test_connection.bat
```

## 🔧 Troubleshooting

### **Database Connection Issues**

1. **PostgreSQL Not Running**:
   ```
   Error: Connection refused
   Solution: Start PostgreSQL service
   ```

2. **Wrong Credentials**:
   ```
   Error: FATAL: password authentication failed
   Solution: Check database.properties password
   ```

3. **Database Doesn't Exist**:
   ```
   Error: database "walletwatch" does not exist
   Solution: Create database (see Step 1)
   ```

### **Application Issues**

1. **Class Not Found Errors**:
   ```
   Error: java.lang.ClassNotFoundException
   Solution: Ensure all JAR files are in classpath
   ```

2. **Compilation Errors**:
   ```bash
   # Recompile with all dependencies
   javac -cp "src\main\java;postgresql-42.7.1.jar;jbcrypt-0.4.jar;commons-codec-1.16.0.jar" -d "out" src\main\java\com\walletwatch\*.java src\main\java\com\walletwatch\*\*.java
   ```

## 🎯 Testing the Application

### **Login Test**
1. **Demo User**: `demo@wallet.watch` / `demo123`
2. **Create New User**: Register with your own credentials

### **Transaction Test**
1. **Add Income**: Go to "Add Transaction" → Select "Income" → Fill details
2. **Add Expense**: Go to "Add Transaction" → Select "Expense" → Fill details
3. **Check Dashboard**: Verify transactions appear in dashboard

### **Security Test**
1. **Password Hashing**: Check database - passwords should be hashed
2. **Data Encryption**: Check database - categories/notes should be encrypted
3. **User Profile**: Should show current user in top-right corner

## 📊 Database Verification

### **Check Tables Created**
```sql
psql -U postgres -d walletwatch -c "\dt"
```

### **Check User Data**
```sql
psql -U postgres -d walletwatch -c "SELECT id, name, email, created_at FROM users;"
```

### **Check Transaction Data**
```sql
psql -U postgres -d walletwatch -c "SELECT * FROM expenses LIMIT 5;"
psql -U postgres -d walletwatch -c "SELECT * FROM incomes LIMIT 5;"
```

## 🔍 Debug Information

The application now includes debug logging:
- Database connection status
- User authentication
- Transaction saving
- Data encryption/decryption

Check console output for:
```
Database connection established for expense
Expense inserted successfully. Rows affected: 1
Adding expense for user: 1
Expense added successfully
```

## 🎉 Success Indicators

✅ **Application starts without errors**
✅ **Login works with demo user**
✅ **User profile shows in header**
✅ **Transactions save to database**
✅ **Dashboard shows saved transactions**
✅ **Data is encrypted in database**
✅ **Passwords are hashed**

## 🆘 Common Issues & Solutions

| Issue | Solution |
|-------|----------|
| PostgreSQL not running | Start PostgreSQL service |
| Wrong password | Update database.properties |
| Database not found | Create walletwatch database |
| Class not found | Check JAR files in classpath |
| No transactions showing | Check user ID in database |
| Encryption errors | Verify SecurityUtils compilation |

## 📞 Support

If you encounter issues:
1. Check console output for error messages
2. Verify PostgreSQL is running
3. Check database.properties configuration
4. Ensure all JAR files are present
5. Try recompiling the application

