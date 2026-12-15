CREATE TABLE extra_categories(
    category_id UUID PRIMARY KEY,
    category VARCHAR(50) NOT NULL UNIQUE
);

-- Every extra belongs to a category. The column itself is created with the extras table (V5)
ALTER TABLE extras
    ADD CONSTRAINT fk_extras_category
    FOREIGN KEY (category_id) REFERENCES extra_categories(category_id);
