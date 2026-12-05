-- insert_department.sql
-- Sample (hardcoded) data. Employees are not managed by this use case (that is 4.2),
-- they are seeded here so "select a department -> show its employees" can be demoed.

USE academic_erp;

INSERT INTO departments (department_id, name, capacity) VALUES
    (1, 'Admin',     5),
    (2, 'Accounts',  4),
    (3, 'Faculty',  10),
    (4, 'Outreach',  3),
    (5, 'Estate',    3);

INSERT INTO employees (first_name, last_name, email, title, photograph_path, department) VALUES
    ('Ravi',    'Kumar',  'ravi.kumar@erp.edu',    'Registrar',           'images/ravi.jpg',    1),
    ('Anita',   'Sharma', 'anita.sharma@erp.edu',  'Admin Officer',       'images/anita.jpg',   1),
    ('Suresh',  'Iyer',   'suresh.iyer@erp.edu',   'Accountant',          'images/suresh.jpg',  2),
    ('Meera',   'Nair',   'meera.nair@erp.edu',    'Finance Manager',     'images/meera.jpg',   2),
    ('Arjun',   'Rao',    'arjun.rao@erp.edu',     'Professor',           'images/arjun.jpg',   3),
    ('Kavya',   'Menon',  'kavya.menon@erp.edu',   'Assistant Professor', 'images/kavya.jpg',   3),
    ('Vikram',  'Singh',  'vikram.singh@erp.edu',  'Placement Officer',   'images/vikram.jpg',  4);
