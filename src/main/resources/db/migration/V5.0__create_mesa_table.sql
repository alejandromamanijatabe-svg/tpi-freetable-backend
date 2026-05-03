DROP TABLE IF EXISTS mesa;

CREATE TABLE mesa (
  id_mesa int NOT NULL AUTO_INCREMENT,
  estado_mesa varchar(500) DEFAULT 'disponible',
  position_mesa INT NOT NULL,
  numero_mesa INT NOT NULL,
  PRIMARY KEY (id_mesa)
) ;

INSERT INTO mesa (estado_mesa,position_mesa,numero_mesa) VALUES ('No Disponible', 1, 1);
INSERT INTO mesa (estado_mesa,position_mesa,numero_mesa) VALUES ('Reservada', 2, 2);
INSERT INTO mesa (estado_mesa,position_mesa,numero_mesa) VALUES ('Disponible', 3, 3);
INSERT INTO mesa (estado_mesa,position_mesa,numero_mesa) VALUES ('Ocupada', 4, 4);
