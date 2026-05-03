# TPI FreeTable Backend

Este proyecto es el backend de la aplicación FreeTable, un sistema de gestión para restaurantes que permite administrar mesas, pedidos, productos y usuarios de manera eficiente.

## Descripción Teórica

FreeTable es una solución software para la gestión integral de restaurantes, enfocada en la optimización de procesos operativos. El backend proporciona una API RESTful que maneja la lógica de negocio, autenticación y persistencia de datos.

### Arquitectura

- **Modelo de Dominio**: Incluye entidades como Usuario, Rol, Mesa, Pedido, Producto, Configuración de Usuario.
- **Seguridad**: Implementa JWT para autenticación y autorización.
- **Persistencia**: Utiliza JPA/Hibernate con migraciones Flyway.
- **Controladores**: Endpoints para operaciones CRUD en las entidades principales.

### Tecnologías

- Java 11+
- Spring Boot
- Spring Security
- JWT
- Flyway
- Maven

## Badges

[![CircleCI](https://dl.circleci.com/status-badge/img/gh/Alejandro214/tpi-freetable-backend/tree/main.svg?style=svg&circle-token=4adaa41c80ef39314feb857fefd02066ffe233f9)](https://dl.circleci.com/status-badge/redirect/gh/Alejandro214/tpi-freetable-backend/tree/main)
[![codecov](https://codecov.io/gh/Alejandro214/tpi-freetable-backend/branch/main/graph/badge.svg?token=T7F9VJ6YOA)](https://codecov.io/gh/Alejandro214/tpi-freetable-backend)
