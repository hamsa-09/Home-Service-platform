INSERT INTO categories (id, name, description) VALUES (1, 'Cleaning', 'Home cleaning services')
ON CONFLICT (id) DO NOTHING;

-- Bathroom Cleaning service
INSERT INTO services (id, title, category_id, base_price, description) VALUES
  (1, 'Bathroom Cleaning', 1, 250, 'Cleaning of bathroom and fixtures')
ON CONFLICT (id) DO NOTHING;

-- Kitchen Cleaning service
INSERT INTO services (id, title, category_id, base_price, description) VALUES
  (2, 'Kitchen Cleaning', 1, 300, 'Cleaning of kitchen surfaces, counters, and sink')
ON CONFLICT (id) DO NOTHING;

-- Addons (attach to services by service_id)
INSERT INTO addons (id, title, price, service_id) VALUES
  (1, 'Extra Scrub', 50, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO addons (id, title, price, service_id) VALUES
  (2, 'Oven Cleaning', 80, 2)
ON CONFLICT (id) DO NOTHING;
