# Bitácora de la Memoria

Sistema de gestión de una librería de material histórico.

## 1. Descripción del caso

“Bitácora de la Memoria” es una librería especializada en material histórico y de colección. Vende libros, comics y periódicos tanto contemporáneos como ediciones rescatadas del pasado. Hasta ahora la librería llevaba el registro de su catálogo y de sus ventas de manera física (en cuadernos), lo que dificulta conocer su stock disponible y el historial de compra de cada cliente. Es por esto que es necesario desarrollar una aplicación de escritorio que permita registrar el catálogo, los clientes y las ventas, conservando toda la información en una base de datos relacional.

## 2. Modelo de clases

- Producto (clase abstracta): id, título, año de publicación, precio base y stock.
- Libro (hereda de Producto): autor.
- Comic (hereda de Producto): serie y número de edición.
- Periódico (hereda de Producto): nombre del diario y si es edición rescatada (sí/no).
- Interfaz Coleccionable: método esDeColeccion(), que indica si el producto es actual o antiguo/de colección. La implementan Libro, Comic y Periódico.
- Cliente: id, nombre y correo.
- Venta: id, cliente, producto, cantidad, precio unitario al momento de la venta y fecha.

## 3. Reglas de negocio

### Precio final de un producto

Cada tipo tiene un cálculo diferente:

- Libro: precio base, con un 15% adicional si es anterior a 1950.
- Comic: precio base, con un 25% adicional si es anterior a 1990.
- Periódico: precio base, con un 20% adicional si es una edición rescatada.

El cálculo está sobrecargado, o sea que existe una versión que entrega el precio final de una unidad y otra que entrega el total para una cantidad dada.

### Validaciones de datos

- El título, y el autor, la serie o el nombre del diario según el tipo, no pueden estar vacíos.
- El precio base debe ser mayor que cero y el stock no puede ser negativo.
- El nombre del cliente no puede estar vacío y el correo debe tener un formato válido.
- La cantidad vendida debe ser mayor que cero y no puede superar el stock disponible. Si lo supera, el sistema lo rechaza con un mensaje (excepción StockInsuficienteException).

### Registro de una venta

Al registrar una venta, el sistema guarda la venta y descuenta el stock del producto en una sola operación. Si falla alguna de las dos, no se guarda ninguna. El precio unitario se guarda en la venta, de modo que un cambio posterior de precio del producto no altera las ventas ya realizadas.

## 4. Funcionalidades de la aplicación

- Gestión completa de productos: registrar, editar y eliminar, con una tabla que muestra el catálogo y su precio final calculado.
- Búsqueda en vivo en la tabla: la lista se filtra mientras el usuario escribe.
- Registro y consulta de clientes.
- Registro de ventas en una ventana secundaria, que entrega el resultado a la ventana principal.
- Mensajes claros al usuario ante datos inválidos o errores de conexión, sin que la aplicación se detenga.

## 5. Arquitectura y persistencia

- Aplicación de escritorio en Java con JavaFX, bajo el patrón Modelo-Vista-Controlador.
- Persistencia exclusivamente en una base de datos relacional MySQL, con sentencias SQL parametrizadas.
- Patrón DAO/Repository: una interfaz DAO define el contrato, una implementación concreta accede a MySQL, y un Repository centraliza las operaciones. El controlador solo se comunica con el Repository.
- Control de versiones con Git y GitHub, trabajando ambos integrantes desde sus cuentas.

## 6. Alcance

El sistema no maneja vendedores y cada venta incluye un único producto.