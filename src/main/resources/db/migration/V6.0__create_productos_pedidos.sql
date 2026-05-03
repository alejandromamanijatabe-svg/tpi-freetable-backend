DROP TABLE IF EXISTS productos_pedidos;

CREATE TABLE productos_pedidos (
  id_product int NOT NULL,
  id_order int NOT NULL,
  PRIMARY KEY (id_product,id_order)
);

ALTER TABLE productos_pedidos ADD CONSTRAINT pp_fk FOREIGN KEY (id_product) REFERENCES product(id_product) ON DELETE CASCADE ON UPDATE CASCADE;
ALTER TABLE productos_pedidos ADD CONSTRAINT pp_fk1 FOREIGN KEY (id_order) REFERENCES table_order(id_order) ON DELETE CASCADE ON UPDATE CASCADE;

INSERT INTO productos_pedidos (id_product,id_order) VALUES (18,1);
INSERT INTO productos_pedidos (id_product,id_order) VALUES (21,1);

INSERT INTO productos_pedidos (id_product,id_order) VALUES (18,2);
INSERT INTO productos_pedidos (id_product,id_order) VALUES (21,2);
