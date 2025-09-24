    INSERT INTO roles (name, description) VALUES
    ('admin', 'Administrador del sistema'),
    ('profesor', 'Profesor del sistema'),
    ('alumno', 'Alumno del sistema');

    -- Nota: ajusta el password hash si usas otro!
    INSERT INTO usuarios (username, email, password, nombre, apellido, activo, role_id, fecha_creacion, fecha_actualizacion)
    VALUES (
        'admin',
        'admin@test.com',
        '$2a$10$oSm77KsxnUyHn8owRtwggOhAGUgNLfuNjK2ZkOrQ1J8gvTlZThpzS',
        'Admin',
        'Principal',
        TRUE,
        1,
        NOW(),
        NOW()
    );