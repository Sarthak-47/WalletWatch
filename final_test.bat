@echo off
echo ========================================
echo WalletWatch Final Test
echo ========================================
echo.

echo Testing the complete application...
echo.

java -cp "out;postgresql-42.7.1.jar;jbcrypt-0.4.jar;commons-codec-1.16.0.jar" com.walletwatch.Main

echo.
echo ========================================
echo Test completed!
echo ========================================
echo.
echo The application should now work properly:
echo - Database connection established
echo - Tables created successfully  
echo - Transactions saved to database
echo - Data encrypted and persisted
echo.
echo Check your PostgreSQL database to verify data is saved!
echo.
pause

