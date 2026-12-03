INSERT INTO tbl_menu (menu_id, name, parent_id, is_active, created_date, updated_date)
SELECT 37, 'Fee Engine Settings', '1', 1, UNIX_TIMESTAMP(), UNIX_TIMESTAMP()
    WHERE NOT EXISTS (
    SELECT 1 FROM tbl_menu WHERE name = 'Fee Engine Settings'
);