CREATE TABLE settingUser (
  id_setting_user INT NOT NULL AUTO_INCREMENT,
  nombre_usuario VARCHAR(45) NOT NULL,
  cant_mesas INT NOT NULL DEFAULT 10,
  imagen_data mediumblob ,
  PRIMARY KEY (id_setting_user));

  INSERT INTO settinguser (nombre_usuario,cant_mesas) VALUES ('admin',10);
