# Sistema de Alquiler de Apartamentos (Proyecto POO - MVC)

# Autor
Pablo Franco

# Tecnologías
- java SE 
- NetBeans IDE
- swing (JFrame, JTable, JOptionPane)

## Estructura del proyecto
- app.AppContext - contexto con la instancia compartida de datos
- dao.AdministradorDeDatos - almacenamiento en memoria (listas)
- modelo- clases: Apartamento, Cliente, Alquiler
- vista-JFrames: MenuPrincipal, vistaApartamentos, vistaClientes, vistaAlquileres
- controlador - controladores para manejar eventos

## Cómo ejecutar
1. Abrir en NetBeans y run project 


## Funcionalidades
- Crear, Leer, Actualizar y Eliminar Apartamentos
-Crear, Leer, Actualizar y Eliminar Clientes
- Crear, Leer, Actualizar y Eliminar Alquileres 

## Notas y limitaciones
- No hay persistencia en disco -datos en memoria-
- Validaciones básicas; fechas en formato YYYY-MM-DD.
- Interfaz realizada con NetBeans GUI.

## Mejoras futuras
- Guardar datos en archivo
- Selector gráfico de fechas.
- Mejor manejo de excepciones y validaciones.
