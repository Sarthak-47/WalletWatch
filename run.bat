@echo off
echo Starting WalletWatch Application...
echo.
echo Make sure PostgreSQL is running and the database is configured.
echo.

java -cp "out;postgresql-42.7.1.jar;jbcrypt-0.4.jar;commons-codec-1.16.0.jar" com.walletwatch.Main

pause
