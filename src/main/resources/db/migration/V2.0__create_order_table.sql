DROP TABLE IF EXISTS table_order;
CREATE TABLE table_order (
  id_order int NOT NULL AUTO_INCREMENT,
  total_price double NOT NULL,
  id_mesa int,
  date_order TIMESTAMP NOT NULL,
  status_order VARCHAR(45) NOT NULL,
  PRIMARY KEY (id_order)
);

INSERT INTO table_order (total_price,id_mesa,date_order,status_order) VALUES (300.0,1,'2022-11-18 14:00:00','CONFIRMADO');
INSERT INTO table_order (total_price,id_mesa,date_order,status_order) VALUES (300.0,1,'2022-11-18 14:00:00','PAGADO');
