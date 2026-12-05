MarketSoft NRUS
Sistema de gestión de ventas e inventario para bodegas y minimarkets bajo el Nuevo RUS (Perú).
Aplicación de escritorio en Java que reemplaza el cuaderno de la bodega: registra ventas rápidas (efectivo, Yape y Plin), controla el inventario aunque se compre por caja y se venda por unidad, avisa de productos por acabarse o por vencer, calcula la ganancia real y vigila cuánto falta para el tope mensual del NRUS (S/ 8,000, categoría 1). Funciona 100% sin internet: los datos viven en el propio equipo.
Funcionalidades
Área	Qué hace
Venta Express	Búsqueda por nombre o código de barras, carrito, cálculo de vuelto, pago en Efectivo, Yape o Plin, cliente opcional (DNI y nombre), atajos de teclado
Boleta	Comprobante interno de la venta: se descarga en PDF (ancho de ticket de 80 mm) o se imprime
Inventario	Productos con conversión de caja a unidad, categorías, stock mínimo, fecha de vencimiento, ingreso de stock, retiro por merma y retiro lógico de productos
Dashboard	Ventas del día, efectivo y digital (arqueo), ganancia estimada, alertas de stock bajo y por vencer, y medidor del tope NRUS con semáforo
Historial	Consulta de ventas con filtros por cliente o DNI, método de pago, fecha y hora; el administrador puede eliminar una venta y se restituye el stock
Reportes	Ganancias por producto y pérdidas por merma en un rango de fechas, con exportación a CSV
Respaldos	Exportación e importación de la base de datos en un archivo cifrado (AES-256-GCM)
Seguridad	Roles Administrador y Cajero, contraseñas con BCrypt, consultas con PreparedStatement

Tecnologías
    • Java 21 y Swing con el tema FlatLaf 3.4.1
    • SQLite embebida (sqlite-jdbc 3.45.3.0), sin servidor
    • JCalendar 1.4 (selector de fechas), Ikonli 12.3.1 (iconos FontAwesome 5), jBCrypt 0.4 (contraseñas)
    • Maven (con maven-shade-plugin para generar un jar único)
    • JUnit 5.10.2 y Maven Surefire 3.2.5 para las pruebas
Arquitectura
Arquitectura en capas con MVC, patrón DAO y principios SOLID. Los controladores dependen de interfaces (IxxxDAO) que reciben por constructor (inversión de dependencias), lo que permite probarlos sin base de datos.
flowchart LR
    V[view<br/>pantallas Swing] --> C[controller<br/>reglas de negocio]
    C --> I[dao<br/>interfaces IxxxDAO]
    I --> D[dao<br/>implementaciones]
    D --> S[(SQLite)]
    M[model<br/>entidades] -.-> V
    M -.-> C
    M -.-> D
marketsoft_nrus
├── pom.xml
└── src
    ├── main
    │   ├── java/marketsoft
    │   │   ├── Main.java
    │   │   ├── config/       AppConfig, ConexionSQLite
    │   │   ├── model/        Producto, Venta, DetalleVenta, Usuario, Categoria, Merma, ...
    │   │   ├── dao/          interfaces IxxxDAO e implementaciones (JDBC)
    │   │   ├── controller/   Login, Usuario, Producto, Venta, Boleta, Merma, Categoria, Reporte, Respaldo
    │   │   ├── view/         LoginView, SetupInicialView, MainView, paneles y BoletaDialog
    │   │   └── util/         HashUtil, CifradorUtil, FechaUtil, PdfTicket, ImpresoraTicket, Iconos
    │   └── resources/        schema.sql (esquema de la base de datos)
    └── test/java/marketsoft  fakes, controller, util
Requisitos
    • JDK 21
    • Maven 3.8 o superior
    • Windows 10 u 11 (la ruta de datos y el instalador están pensados para Windows)
Cómo ejecutarlo
git clone https://github.com/Josueaeiou/Marketsoft_nrus.git
cd Marketsoft

# Compilar y generar el jar único
mvn clean package

# Ejecutar
java -jar target/marketsoft_nrus-1.0-SNAPSHOT.jar
También se puede abrir el proyecto en NetBeans, IntelliJ o Eclipse y ejecutar la clase marketsoft.Main.
Instalador para Windows (.exe): [COMPLETAR: enlace de descarga, por ejemplo la sección Releases del repositorio].
Primer uso
    1. Al abrir la aplicación por primera vez aparece la Configuración inicial.
    2. Crea las cuentas de Administrador y de Cajero (usuario de 3 o más caracteres sin espacios; contraseña de 8 o más caracteres y distinta del usuario).
    3. Acepta los términos y condiciones y confirma la donación de uso.
    4. Inicia sesión con el usuario y el rol que corresponda.
No existen usuarios ni contraseñas por defecto.
Datos y base de datos
    • El archivo de la base de datos es %APPDATA%\MarketSoftNRUS\marketsoft.db (si no existe APPDATA, se usa la carpeta del usuario).
    • El esquema se crea automáticamente desde schema.sql al abrir la aplicación.
    • Las fechas se guardan en UTC y se muestran en hora de Lima (UTC−5).
    • Para respaldar o restaurar los datos usa Reportes → Exportar / Importar Base de Datos. El respaldo queda cifrado con una contraseña que elige el usuario; si se pierde, el archivo no se puede recuperar.
Pruebas
El proyecto sigue desarrollo guiado por pruebas (TDD) sobre los controladores y las utilidades: 83 pruebas con JUnit 5, usando DAO falsos en lugar de SQLite.
mvn test
Clase de prueba	Pruebas
LoginControllerTest	5
UsuarioControllerTest	4
CategoriaControllerTest	4
ProductoControllerTest	14
MermaControllerTest	6
VentaControllerTest	14
ReporteControllerTest	2
BoletaControllerTest	11
PdfTicketTest	5
FechaUtilTest	5
HashUtilTest	9
CifradorUtilTest	4

Equipo
Proyecto del curso Curso Integrador I: Sistemas Software · Universidad Tecnológica del Perú (UTP) · Ingeniería de Sistemas e Informática · 2026-II.
Integrante
Allauja Anyoza, Josué David
Coello Balbuena, Flavio
Damas Garcia, Bruno Alexander
Lopez Medrano, Benjamin Rafael
Rayme Ramos, Juan Luis

Docente: Parodi Manrique, Carlos Fernando


