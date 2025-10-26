@echo off
echo ========================================
echo Direct Database Check
echo ========================================
echo.

echo Checking if PostgreSQL is running and accessible...
psql -U postgres -d walletwatch -c "SELECT version();"

echo.
echo Checking users table...
psql -U postgres -d walletwatch -c "SELECT id, name, email FROM users;"

echo.
echo Checking expenses table...
psql -U postgres -d walletwatch -c "SELECT * FROM expenses;"

echo.
echo Checking incomes table...
psql -U postgres -d walletwatch -c "SELECT * FROM incomes;"

echo.
echo ========================================
echo Database check completed!
echo ========================================
pause

