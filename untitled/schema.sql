CREATE TABLE IF NOT EXISTS clothes (
    id         SERIAL PRIMARY KEY,
    type       VARCHAR(20)  NOT NULL,
    name       VARCHAR(100) NOT NULL,
    size       VARCHAR(20)  NOT NULL,
    color      VARCHAR(50)  NOT NULL,
    price      NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    season     VARCHAR(20)  NOT NULL,
    length     DOUBLE PRECISION,
    collar     VARCHAR(50),
    fit        VARCHAR(50),
    print_text VARCHAR(100),
    quantity   INTEGER NOT NULL CHECK (quantity > 0)
    );