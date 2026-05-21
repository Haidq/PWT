-- PWT Database Setup for Alibaba Cloud RDS PostgreSQL
-- Run this script as the RDS admin user (e.g., postgres or rds_admin).
-- Connect: psql -h <rds-endpoint> -U <admin-user> -d postgres

-- Step 1: Create the application database
CREATE DATABASE pwtdb
    WITH ENCODING 'UTF8'
    LC_COLLATE 'en_US.UTF-8'
    LC_CTYPE 'en_US.UTF-8'
    TEMPLATE template0;

-- Step 2: Create the application user with a secure password
-- Replace '<secure-password>' with a generated password and store in .env
CREATE USER pwtapp WITH PASSWORD '<secure-password>';

-- Step 3: Grant privileges
-- Application user needs only DML permissions (SELECT, INSERT, UPDATE, DELETE).
-- Flyway migrations: run under a separate admin user or use a CI/CD pipeline user with DDL grants.
GRANT CONNECT ON DATABASE pwtdb TO pwtapp;
GRANT USAGE ON SCHEMA public TO pwtapp;

-- Step 4: Connect to pwtdb before running these grants
\c pwtdb

GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO pwtapp;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO pwtapp;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO pwtapp;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE ON SEQUENCES TO pwtapp;

-- Step 5: Verify
\du pwtapp
\l pwtdb
