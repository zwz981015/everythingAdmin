-- Migration: Rename remove to delete for existing databases
-- Run: docker exec -i <mysql-container> mysql -uroot -proot everything_admin < migrate_remove_to_delete.sql

UPDATE sys_menu SET code = REPLACE(code, ':remove', ':delete')
WHERE code LIKE '%:remove';

-- Verify no remove entries remain
-- SELECT code FROM sys_menu WHERE code LIKE '%:remove';
