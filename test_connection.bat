@echo off
echo Testing WalletWatch Database Connection...
echo.

java -cp "out;postgresql-42.7.1.jar;jbcrypt-0.4.jar;commons-codec-1.16.0.jar" com.walletwatch.Main

echo.
echo Test completed. Check the output above for any errors.
pause

