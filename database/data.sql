-- DML

INSERT INTO vehicle_categories (name, description, daily_rate) VALUES
('Económico', 'Autos compactos y de bajo consumo', 450.00),
('Sedán', 'Autos cómodos para ciudad y carretera', 700.00),
('SUV', 'Camionetas espaciosas familiares', 1100.00);

INSERT INTO employees (employee_number, full_name, birth_date, phone_number, password_hash, role) VALUES
('EMP001', 'Carlos Pérez López', '1990-05-15', '5512345678', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'EMPLOYEE');

INSERT INTO vehicles (brand, model, year, license_plate, category_id, daily_rate, status) VALUES
('Nissan', 'March', 2023, 'ABC-123-A', 1, 450.00, 'AVAILABLE'),
('Toyota', 'Corolla', 2024, 'XYZ-456-B', 2, 700.00, 'AVAILABLE'),
('Honda', 'CR-V', 2023, 'SUV-789-C', 3, 1100.00, 'MAINTENANCE');

INSERT INTO customers (full_name, address, birth_date, phone_number) VALUES
('Ana García Ruiz', 'Av. Reforma 123, CDMX', '1995-08-20', '5598765432'),
('Luis Mendoza Soto', 'Calle Juárez 45, Edo. de México', '1988-11-03', '5587654321');