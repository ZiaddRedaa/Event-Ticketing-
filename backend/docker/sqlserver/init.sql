-- Local demo accounts use the passwords configured in the applications.
USE master;
GO
IF DB_ID('AuthDB') IS NULL
    CREATE DATABASE AuthDB;
GO
IF NOT EXISTS (
    SELECT 1 FROM sys.sql_logins
    WHERE name = 'AuthApp'
)
BEGIN
    CREATE LOGIN AuthApp
    WITH PASSWORD = '112233445566', CHECK_POLICY = OFF;
END
ELSE
BEGIN
    ALTER LOGIN AuthApp WITH CHECK_POLICY = OFF;
    ALTER LOGIN AuthApp
    WITH PASSWORD = '112233445566';
END
GO
USE AuthDB;
GO
IF NOT EXISTS (
    SELECT 1 FROM sys.database_principals
    WHERE name = 'AuthApp'
)
    CREATE USER AuthApp FOR LOGIN AuthApp;
GO
IF IS_ROLEMEMBER('db_datareader', 'AuthApp') = 0
    ALTER ROLE db_datareader ADD MEMBER AuthApp;
IF IS_ROLEMEMBER('db_datawriter', 'AuthApp') = 0
    ALTER ROLE db_datawriter ADD MEMBER AuthApp;
IF IS_ROLEMEMBER('db_ddladmin', 'AuthApp') = 0
    ALTER ROLE db_ddladmin ADD MEMBER AuthApp;
GO
USE master;
GO
IF DB_ID('EventDB') IS NULL
    CREATE DATABASE EventDB;
GO
IF NOT EXISTS (
    SELECT 1 FROM sys.sql_logins
    WHERE name = 'EventApp'
)
BEGIN
    CREATE LOGIN EventApp
    WITH PASSWORD = '112233445566', CHECK_POLICY = OFF;
END
ELSE
BEGIN
    ALTER LOGIN EventApp WITH CHECK_POLICY = OFF;
    ALTER LOGIN EventApp
    WITH PASSWORD = '112233445566';
END
GO
USE EventDB;
GO
IF NOT EXISTS (
    SELECT 1 FROM sys.database_principals
    WHERE name = 'EventApp'
)
    CREATE USER EventApp FOR LOGIN EventApp;
GO
IF IS_ROLEMEMBER('db_datareader', 'EventApp') = 0
    ALTER ROLE db_datareader ADD MEMBER EventApp;
IF IS_ROLEMEMBER('db_datawriter', 'EventApp') = 0
    ALTER ROLE db_datawriter ADD MEMBER EventApp;
IF IS_ROLEMEMBER('db_ddladmin', 'EventApp') = 0
    ALTER ROLE db_ddladmin ADD MEMBER EventApp;
GO
USE master;
GO
IF DB_ID('TicketDB') IS NULL
    CREATE DATABASE TicketDB;
GO
IF NOT EXISTS (
    SELECT 1 FROM sys.sql_logins
    WHERE name = 'TicketApp'
)
BEGIN
    CREATE LOGIN TicketApp
    WITH PASSWORD = '112233445566', CHECK_POLICY = OFF;
END
ELSE
BEGIN
    ALTER LOGIN TicketApp WITH CHECK_POLICY = OFF;
    ALTER LOGIN TicketApp
    WITH PASSWORD = '112233445566';
END
GO
USE TicketDB;
GO
IF NOT EXISTS (
    SELECT 1 FROM sys.database_principals
    WHERE name = 'TicketApp'
)
    CREATE USER TicketApp FOR LOGIN TicketApp;
GO
IF IS_ROLEMEMBER('db_datareader', 'TicketApp') = 0
    ALTER ROLE db_datareader ADD MEMBER TicketApp;
IF IS_ROLEMEMBER('db_datawriter', 'TicketApp') = 0
    ALTER ROLE db_datawriter ADD MEMBER TicketApp;
IF IS_ROLEMEMBER('db_ddladmin', 'TicketApp') = 0
    ALTER ROLE db_ddladmin ADD MEMBER TicketApp;
GO
USE master;
GO
IF DB_ID('BookingDB') IS NULL
    CREATE DATABASE BookingDB;
GO
IF NOT EXISTS (
    SELECT 1 FROM sys.sql_logins
    WHERE name = 'BookingApp'
)
BEGIN
    CREATE LOGIN BookingApp
    WITH PASSWORD = '112233445566', CHECK_POLICY = OFF;
END
ELSE
BEGIN
    ALTER LOGIN BookingApp WITH CHECK_POLICY = OFF;
    ALTER LOGIN BookingApp
    WITH PASSWORD = '112233445566';
END
GO
USE BookingDB;
GO
IF NOT EXISTS (
    SELECT 1 FROM sys.database_principals
    WHERE name = 'BookingApp'
)
    CREATE USER BookingApp FOR LOGIN BookingApp;
GO
IF IS_ROLEMEMBER('db_datareader', 'BookingApp') = 0
    ALTER ROLE db_datareader ADD MEMBER BookingApp;
IF IS_ROLEMEMBER('db_datawriter', 'BookingApp') = 0
    ALTER ROLE db_datawriter ADD MEMBER BookingApp;
IF IS_ROLEMEMBER('db_ddladmin', 'BookingApp') = 0
    ALTER ROLE db_ddladmin ADD MEMBER BookingApp;
GO
