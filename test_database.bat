@echo off
echo ========================================
echo WalletWatch Database Test
echo ========================================
echo.

echo Testing database connection and data persistence...
echo.

java -cp "out;postgresql-42.7.1.jar;jbcrypt-0.4.jar;commons-codec-1.16.0.jar" com.walletwatch.Main

echo.
echo ========================================
echo Test completed!
echo ========================================
echo.
echo Check the output above for:
echo - Database connection status
echo - Table creation messages
echo - Transaction insertion confirmations
echo - Data verification counts
echo.
echo If you see "Total expenses/incomes for user X: Y" 
echo with Y > 0, then data is being saved successfully!
echo.
pause

