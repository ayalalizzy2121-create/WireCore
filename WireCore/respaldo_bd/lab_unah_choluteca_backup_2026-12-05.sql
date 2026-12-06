-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: lab_unah_choluteca
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `areas_laboratorio`
--

DROP TABLE IF EXISTS `areas_laboratorio`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `areas_laboratorio` (
  `id_area` int NOT NULL AUTO_INCREMENT,
  `codigo_area` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre_area` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `edificio` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `descripcion` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_area`),
  UNIQUE KEY `uq_area_codigo` (`codigo_area`),
  UNIQUE KEY `uq_area_nombre` (`nombre_area`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `areas_laboratorio`
--

LOCK TABLES `areas_laboratorio` WRITE;
/*!40000 ALTER TABLE `areas_laboratorio` DISABLE KEYS */;
INSERT INTO `areas_laboratorio` VALUES (1,'AREA-GEN','Laboratorios de Informática, Redes, IoT e Innovación','Campus Choluteca · Edificio A/B','Coordinación centralizada de equipos de red, kits, sensores, servidores, pantallas y aulas.',1),(2,'AREA-IOT','IoT, Sensores y Kits de Clase','Edificio A - Lab 2','Módulos de microcontroladores ESP32/Arduino, actuadores y kits de robótica e IoT.',1),(3,'AREA-INN','Televisores y Pantallas - Área de Innovación','Edificio B - Innovación','Pantallas móviles 4K/UHD y equipamiento audiovisual para defensas y talleres.',1);
/*!40000 ALTER TABLE `areas_laboratorio` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `auditorias_inventario`
--

DROP TABLE IF EXISTS `auditorias_inventario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `auditorias_inventario` (
  `id_auditoria` int NOT NULL AUTO_INCREMENT,
  `codigo_auditoria` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_auditoria` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `auditor_nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `origen_comision` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_custodio_responsable` int DEFAULT NULL,
  `total_recursos_verificados` int NOT NULL DEFAULT '0',
  `total_con_novedades` int NOT NULL DEFAULT '0',
  `observaciones` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_auditoria`),
  UNIQUE KEY `uq_auditoria_codigo` (`codigo_auditoria`),
  KEY `fk_auditoria_custodio` (`id_custodio_responsable`),
  CONSTRAINT `fk_auditoria_custodio` FOREIGN KEY (`id_custodio_responsable`) REFERENCES `custodios` (`id_custodio`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auditorias_inventario`
--

LOCK TABLES `auditorias_inventario` WRITE;
/*!40000 ALTER TABLE `auditorias_inventario` DISABLE KEYS */;
INSERT INTO `auditorias_inventario` VALUES (1,'AUD-20261120-0001','2026-11-21 08:39:49','Ph.D. Wilson Octavio Villanueva Castillo','Control Interno - UNAH Campus Choluteca',1,14,1,'Levantamiento inicial de inventario bajo gestión única; un switch reportado en taller de mantenimiento.');
/*!40000 ALTER TABLE `auditorias_inventario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `carreras`
--

DROP TABLE IF EXISTS `carreras`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `carreras` (
  `id_carrera` int NOT NULL AUTO_INCREMENT,
  `id_facultad` int NOT NULL,
  `codigo_carrera` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `es_carrera_sistemas` tinyint(1) NOT NULL DEFAULT '0',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_carrera`),
  UNIQUE KEY `uq_carrera_codigo` (`codigo_carrera`),
  UNIQUE KEY `uq_carrera_nombre` (`nombre`),
  KEY `fk_carrera_facultad` (`id_facultad`),
  CONSTRAINT `fk_carrera_facultad` FOREIGN KEY (`id_facultad`) REFERENCES `facultades` (`id_facultad`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `carreras`
--

LOCK TABLES `carreras` WRITE;
/*!40000 ALTER TABLE `carreras` DISABLE KEYS */;
INSERT INTO `carreras` VALUES (1,1,'ISC','Ingeniería en Sistemas',1,1),(2,1,'IND','Ingeniería Industrial',0,1),(3,2,'ADE','Administración de Empresas',0,1),(4,2,'CIN','Comercio Internacional',0,1),(5,2,'CPB','Contaduría Pública',0,1);
/*!40000 ALTER TABLE `carreras` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `catalogo_accesorios`
--

DROP TABLE IF EXISTS `catalogo_accesorios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `catalogo_accesorios` (
  `id_accesorio` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tipo_accesorio` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `es_consumible` tinyint(1) NOT NULL DEFAULT '0',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_accesorio`),
  UNIQUE KEY `uq_accesorio_nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `catalogo_accesorios`
--

LOCK TABLES `catalogo_accesorios` WRITE;
/*!40000 ALTER TABLE `catalogo_accesorios` DISABLE KEYS */;
INSERT INTO `catalogo_accesorios` VALUES (1,'Ponchadora RJ45/RJ11 profesional','Herramienta Manual',0,1),(2,'Tester de cableado UTP con remoto','Instrumento de Diagnóstico',0,1),(3,'Pelacables rotativo','Herramienta Manual',0,1),(4,'Juego de destornilladores de precisión','Herramienta Manual',0,1),(5,'Ponchadora RJ45','Herramienta Manual',0,1),(6,'Tester de red UTP','Instrumento de Diagnóstico',0,1),(7,'Multímetro digital','Instrumento de Medición',0,1),(8,'Placa ESP32 DevKit V1','Microcontrolador',0,1),(9,'Sensor de temperatura y humedad DHT22','Sensor Ambiental',0,1),(10,'Protoboard 830 puntos + 40 jumpers','Prototipado',0,1),(11,'Placa Arduino Mega 2560','Microcontrolador',0,1),(12,'Módulo Relé 4 canales + Sensor PIR','Actuador y Sensor',0,1),(13,'Televisor Samsung 55\" 4K','Pantalla',0,1),(14,'Rack metálico móvil con freno','Mobiliario Técnico',0,1),(15,'Control remoto + Cable HDMI 3m + Regleta','Accesorios Audiovisuales',0,1),(16,'Televisor LG 50\" UHD','Pantalla',0,1),(17,'Rack metálico móvil + Cable HDMI 3m','Mobiliario y Cableado',0,1),(18,'cisco','Herramienta / Accesorio de Kit',0,1);
/*!40000 ALTER TABLE `catalogo_accesorios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categorias_recurso`
--

DROP TABLE IF EXISTS `categorias_recurso`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorias_recurso` (
  `id_categoria` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_categoria`),
  UNIQUE KEY `uq_categoria_nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categorias_recurso`
--

LOCK TABLES `categorias_recurso` WRITE;
/*!40000 ALTER TABLE `categorias_recurso` DISABLE KEYS */;
INSERT INTO `categorias_recurso` VALUES (1,'Equipo de Redes','Switches, routers, puntos de acceso y cables de red.',1),(2,'Kits de Herramientas','Paquetes de herramientas para prácticas de redes y mantenimiento.',1),(3,'IoT y Sensores','Placas microcontroladoras, sensores y módulos de Internet de las Cosas.',1),(4,'Computadoras y Servidores','Estaciones de trabajo, laptops y servidores de laboratorio.',1),(5,'Pantallas y Audiovisual','Televisores/pantallas con rack móvil y equipo de proyección.',1),(6,'Espacios de Laboratorio','Aulas y laboratorios físicos asignados para prácticas o proyectos.',1);
/*!40000 ALTER TABLE `categorias_recurso` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `custodios`
--

DROP TABLE IF EXISTS `custodios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `custodios` (
  `id_custodio` int NOT NULL AUTO_INCREMENT,
  `codigo_empleado` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre_completo` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `cargo` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_area` int NOT NULL,
  `id_rol` int NOT NULL,
  `correo` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `usuario_login` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` char(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_salt` char(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_custodio`),
  UNIQUE KEY `uq_custodio_codigo` (`codigo_empleado`),
  UNIQUE KEY `uq_custodio_login` (`usuario_login`),
  KEY `fk_custodio_area` (`id_area`),
  KEY `fk_custodio_rol` (`id_rol`),
  CONSTRAINT `fk_custodio_area` FOREIGN KEY (`id_area`) REFERENCES `areas_laboratorio` (`id_area`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_custodio_rol` FOREIGN KEY (`id_rol`) REFERENCES `roles_sistema` (`id_rol`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `custodios`
--

LOCK TABLES `custodios` WRITE;
/*!40000 ALTER TABLE `custodios` DISABLE KEYS */;
INSERT INTO `custodios` VALUES (1,'EMP-1002','Ph.D. Wilson Octavio Villanueva Castillo','Encargado Único de Laboratorios e Inventario',1,1,'wilson.villanueva@unah.edu.hn','wilson','800f0f5b2a8d58588fff890ee72c89fedcba93570c6bc37d1792de5540ed8fd2','b2c3d4e5f60718293a4b5c6d7e8f90a1',1,'2026-12-05 14:39:49','2026-12-05 14:39:49');
/*!40000 ALTER TABLE `custodios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalle_auditoria_inventario`
--

DROP TABLE IF EXISTS `detalle_auditoria_inventario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_auditoria_inventario` (
  `id_detalle_auditoria` int NOT NULL AUTO_INCREMENT,
  `id_auditoria` int NOT NULL,
  `id_recurso` int NOT NULL,
  `id_estado_fisico_verificado` int NOT NULL,
  `id_estado_operativo_verificado` int NOT NULL,
  `ubicacion_verificada` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `con_novedad` tinyint(1) NOT NULL DEFAULT '0',
  `observacion_hallazgo` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_detalle_auditoria`),
  UNIQUE KEY `uq_det_aud_recurso` (`id_auditoria`,`id_recurso`),
  KEY `fk_det_aud_recurso` (`id_recurso`),
  KEY `fk_det_aud_fisico` (`id_estado_fisico_verificado`),
  KEY `fk_det_aud_operativo` (`id_estado_operativo_verificado`),
  CONSTRAINT `fk_det_aud_auditoria` FOREIGN KEY (`id_auditoria`) REFERENCES `auditorias_inventario` (`id_auditoria`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_det_aud_fisico` FOREIGN KEY (`id_estado_fisico_verificado`) REFERENCES `estados_fisicos` (`id_estado_fisico`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_det_aud_operativo` FOREIGN KEY (`id_estado_operativo_verificado`) REFERENCES `estados_operativos` (`id_estado_operativo`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_det_aud_recurso` FOREIGN KEY (`id_recurso`) REFERENCES `recursos` (`id_recurso`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalle_auditoria_inventario`
--

LOCK TABLES `detalle_auditoria_inventario` WRITE;
/*!40000 ALTER TABLE `detalle_auditoria_inventario` DISABLE KEYS */;
INSERT INTO `detalle_auditoria_inventario` VALUES (1,1,1,1,1,'Rack Principal Lab Redes',0,'Verificado físicamente conforme en inventario'),(2,1,2,2,1,'Rack Principal Lab Redes',0,'Verificado físicamente conforme en inventario'),(3,1,3,2,1,'Gaveta B-02 Lab Redes',0,'Verificado físicamente conforme en inventario'),(4,1,4,1,1,'Estante A-01 Lab Redes',0,'Verificado físicamente conforme en inventario'),(5,1,5,2,2,'Estante A-01 Lab Redes',0,'Verificado físicamente conforme en inventario'),(6,1,6,1,1,'Cuarto de Servidores',0,'Verificado físicamente conforme en inventario'),(7,1,7,2,1,'Gabinete Seguridad Lab 1',0,'Verificado físicamente conforme en inventario'),(8,1,8,1,1,'Edificio A - Planta Alta',0,'Verificado físicamente conforme en inventario'),(9,1,9,4,3,'Taller de Mantenimiento',1,'Puerto 4 y fuente en revisión en Taller de Mantenimiento'),(10,1,10,1,1,'Gabinete IoT - Lab 2',0,'Verificado físicamente conforme en inventario'),(11,1,11,2,2,'Gabinete IoT - Lab 2',0,'Verificado físicamente conforme en inventario'),(12,1,12,1,1,'Gaveta IoT-03',0,'Verificado físicamente conforme en inventario'),(13,1,13,1,1,'Área de Innovación Estudiantil',0,'Verificado físicamente conforme en inventario'),(14,1,14,2,1,'Área de Innovación Estudiantil',0,'Verificado físicamente conforme en inventario');
/*!40000 ALTER TABLE `detalle_auditoria_inventario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalle_prestamo`
--

DROP TABLE IF EXISTS `detalle_prestamo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_prestamo` (
  `id_detalle` int NOT NULL AUTO_INCREMENT,
  `id_prestamo` int NOT NULL,
  `id_recurso` int NOT NULL,
  `cantidad_prestada` int NOT NULL,
  `cantidad_devuelta` int NOT NULL DEFAULT '0',
  `id_estado_fisico_entrega` int NOT NULL,
  `accesorios_verificados_entrega` tinyint(1) NOT NULL DEFAULT '1',
  `observaciones_entrega` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_estado_fisico_devolucion` int DEFAULT NULL,
  `accesorios_verificados_devolucion` tinyint(1) DEFAULT NULL,
  `observaciones_devolucion` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `devuelto` tinyint(1) NOT NULL DEFAULT '0',
  `fecha_devolucion_item` datetime DEFAULT NULL,
  PRIMARY KEY (`id_detalle`),
  UNIQUE KEY `uq_detalle_prestamo_recurso` (`id_prestamo`,`id_recurso`),
  KEY `fk_detalle_recurso` (`id_recurso`),
  KEY `fk_detalle_estado_entrega` (`id_estado_fisico_entrega`),
  KEY `fk_detalle_estado_devolucion` (`id_estado_fisico_devolucion`),
  CONSTRAINT `fk_detalle_estado_devolucion` FOREIGN KEY (`id_estado_fisico_devolucion`) REFERENCES `estados_fisicos` (`id_estado_fisico`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_detalle_estado_entrega` FOREIGN KEY (`id_estado_fisico_entrega`) REFERENCES `estados_fisicos` (`id_estado_fisico`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_detalle_prestamo` FOREIGN KEY (`id_prestamo`) REFERENCES `prestamos` (`id_prestamo`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_detalle_recurso` FOREIGN KEY (`id_recurso`) REFERENCES `recursos` (`id_recurso`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_detalle_cantidades` CHECK (((`cantidad_prestada` >= 1) and (`cantidad_devuelta` >= 0) and (`cantidad_devuelta` <= `cantidad_prestada`)))
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalle_prestamo`
--

LOCK TABLES `detalle_prestamo` WRITE;
/*!40000 ALTER TABLE `detalle_prestamo` DISABLE KEYS */;
INSERT INTO `detalle_prestamo` VALUES (1,1,1,1,0,1,1,'Switch con cable de poder AC',NULL,NULL,NULL,0,NULL),(2,1,3,3,0,2,1,'3 cables UTP Cat6 verificados',NULL,NULL,NULL,0,NULL),(3,1,5,1,0,2,1,'Kit #2 completo; tester ya presentaba marca leve en esquina',NULL,NULL,NULL,0,NULL),(4,2,11,1,0,2,1,'Kit Arduino Mega completo con cable USB',NULL,NULL,NULL,0,NULL),(5,3,13,1,1,1,1,'TV + rack + control + HDMI completos',1,1,'Entregado completo y en perfecto estado',1,'2026-11-29 11:39:49'),(6,4,3,1,0,2,1,'Revisar pestillo RJ45 en entrega/devolución',NULL,NULL,NULL,0,NULL),(7,5,15,1,0,2,1,'Excelente',NULL,NULL,NULL,0,NULL);
/*!40000 ALTER TABLE `detalle_prestamo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `estados_fisicos`
--

DROP TABLE IF EXISTS `estados_fisicos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `estados_fisicos` (
  `id_estado_fisico` int NOT NULL AUTO_INCREMENT,
  `codigo` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nivel_deterioro` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id_estado_fisico`),
  UNIQUE KEY `uq_estado_fisico_codigo` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `estados_fisicos`
--

LOCK TABLES `estados_fisicos` WRITE;
/*!40000 ALTER TABLE `estados_fisicos` DISABLE KEYS */;
INSERT INTO `estados_fisicos` VALUES (1,'OPTIMO','Óptimo',0),(2,'BUENO','Bueno',1),(3,'DESGASTE','Desgaste Normal',2),(4,'DANADO','Dañado',3);
/*!40000 ALTER TABLE `estados_fisicos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `estados_operativos`
--

DROP TABLE IF EXISTS `estados_operativos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `estados_operativos` (
  `id_estado_operativo` int NOT NULL AUTO_INCREMENT,
  `codigo` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `permite_prestamo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_estado_operativo`),
  UNIQUE KEY `uq_estado_operativo_codigo` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `estados_operativos`
--

LOCK TABLES `estados_operativos` WRITE;
/*!40000 ALTER TABLE `estados_operativos` DISABLE KEYS */;
INSERT INTO `estados_operativos` VALUES (1,'DISPONIBLE','Disponible',1),(2,'PRESTADO','Prestado',0),(3,'EN_REPARACION','En Reparación',0),(4,'DADO_DE_BAJA','Dado de Baja',0);
/*!40000 ALTER TABLE `estados_operativos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fabricantes`
--

DROP TABLE IF EXISTS `fabricantes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fabricantes` (
  `id_fabricante` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `pais_origen` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_fabricante`),
  UNIQUE KEY `uq_fabricante_nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fabricantes`
--

LOCK TABLES `fabricantes` WRITE;
/*!40000 ALTER TABLE `fabricantes` DISABLE KEYS */;
INSERT INTO `fabricantes` VALUES (1,'Cisco Systems','Estados Unidos',1),(2,'TP-Link','China',1),(3,'Dell Technologies','Estados Unidos',1),(4,'HP Inc.','Estados Unidos',1),(5,'Espressif / Kit UNAH','China / Honduras',1),(6,'Arduino','Italia',1),(7,'Samsung Electronics','Corea del Sur',1),(8,'LG Electronics','Corea del Sur',1),(9,'Infraestructura y Herramientas UNAH','Honduras',1);
/*!40000 ALTER TABLE `fabricantes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `facultades`
--

DROP TABLE IF EXISTS `facultades`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `facultades` (
  `id_facultad` int NOT NULL AUTO_INCREMENT,
  `codigo_facultad` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_facultad`),
  UNIQUE KEY `uq_facultad_codigo` (`codigo_facultad`),
  UNIQUE KEY `uq_facultad_nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `facultades`
--

LOCK TABLES `facultades` WRITE;
/*!40000 ALTER TABLE `facultades` DISABLE KEYS */;
INSERT INTO `facultades` VALUES (1,'FAC-ING','Facultad de Ingeniería',1),(2,'FAC-CEE','Facultad de Ciencias Económicas, Administrativas y Contables',1);
/*!40000 ALTER TABLE `facultades` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `historial_estado_recurso`
--

DROP TABLE IF EXISTS `historial_estado_recurso`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `historial_estado_recurso` (
  `id_historial` int NOT NULL AUTO_INCREMENT,
  `id_recurso` int NOT NULL,
  `id_estado_operativo_anterior` int DEFAULT NULL,
  `id_estado_operativo_nuevo` int NOT NULL,
  `id_estado_fisico_anterior` int DEFAULT NULL,
  `id_estado_fisico_nuevo` int NOT NULL,
  `motivo` varchar(300) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_custodio` int DEFAULT NULL,
  `fecha_cambio` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_historial`),
  KEY `fk_historial_op_ant` (`id_estado_operativo_anterior`),
  KEY `fk_historial_op_nvo` (`id_estado_operativo_nuevo`),
  KEY `fk_historial_fis_ant` (`id_estado_fisico_anterior`),
  KEY `fk_historial_fis_nvo` (`id_estado_fisico_nuevo`),
  KEY `fk_historial_custodio` (`id_custodio`),
  KEY `idx_historial_recurso_fecha` (`id_recurso`,`fecha_cambio`),
  CONSTRAINT `fk_historial_custodio` FOREIGN KEY (`id_custodio`) REFERENCES `custodios` (`id_custodio`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_historial_fis_ant` FOREIGN KEY (`id_estado_fisico_anterior`) REFERENCES `estados_fisicos` (`id_estado_fisico`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_historial_fis_nvo` FOREIGN KEY (`id_estado_fisico_nuevo`) REFERENCES `estados_fisicos` (`id_estado_fisico`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_historial_op_ant` FOREIGN KEY (`id_estado_operativo_anterior`) REFERENCES `estados_operativos` (`id_estado_operativo`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_historial_op_nvo` FOREIGN KEY (`id_estado_operativo_nuevo`) REFERENCES `estados_operativos` (`id_estado_operativo`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_historial_recurso` FOREIGN KEY (`id_recurso`) REFERENCES `recursos` (`id_recurso`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historial_estado_recurso`
--

LOCK TABLES `historial_estado_recurso` WRITE;
/*!40000 ALTER TABLE `historial_estado_recurso` DISABLE KEYS */;
INSERT INTO `historial_estado_recurso` VALUES (1,1,NULL,1,NULL,1,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(2,2,NULL,1,NULL,2,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(3,3,NULL,1,NULL,2,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(4,4,NULL,1,NULL,1,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(5,5,NULL,2,NULL,2,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(6,6,NULL,1,NULL,1,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(7,7,NULL,1,NULL,2,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(8,8,NULL,1,NULL,1,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(9,9,NULL,3,NULL,4,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(10,10,NULL,1,NULL,1,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(11,11,NULL,2,NULL,2,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(12,12,NULL,1,NULL,1,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(13,13,NULL,1,NULL,1,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(14,14,NULL,1,NULL,2,'Registro inicial en inventario del laboratorio',1,'2026-12-05 08:39:49'),(15,9,1,3,2,4,'Enviado a taller por falla en puerto 4 y fuente de poder (Incidencia #1)',1,'2026-12-02 08:39:49'),(16,9,3,3,4,1,'Actualización de ficha técnica / estado físico del recurso',1,'2026-12-05 11:31:19'),(17,9,3,3,1,2,'Actualización de ficha técnica / estado físico del recurso',1,'2026-12-05 11:32:12'),(18,9,3,1,2,2,'Se reparó correctamente',1,'2026-12-05 11:32:44'),(19,15,NULL,1,NULL,2,'Registro inicial en inventario del laboratorio',1,'2026-12-05 11:38:34');
/*!40000 ALTER TABLE `historial_estado_recurso` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `incidencias`
--

DROP TABLE IF EXISTS `incidencias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `incidencias` (
  `id_incidencia` int NOT NULL AUTO_INCREMENT,
  `id_prestamo` int DEFAULT NULL,
  `id_detalle_prestamo` int DEFAULT NULL,
  `id_recurso` int NOT NULL,
  `id_responsable_usuario` int DEFAULT NULL,
  `id_custodio_registra` int NOT NULL,
  `id_tipo_incidencia` int NOT NULL,
  `severidad` enum('LEVE','MODERADA','GRAVE') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'MODERADA',
  `descripcion` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `accion_inventario` enum('NINGUNA','ENVIAR_REPARACION','DAR_DE_BAJA') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'NINGUNA',
  `resolucion_requerida` enum('NINGUNA','REPOSICION','PAGO','REPARACION_INTERNA') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'NINGUNA',
  `monto_estimado` decimal(10,2) DEFAULT NULL,
  `estado_incidencia` enum('ABIERTA','EN_SEGUIMIENTO','RESUELTA') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ABIERTA',
  `fecha_reporte` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fecha_resolucion` datetime DEFAULT NULL,
  `observaciones_resolucion` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_incidencia`),
  KEY `fk_incidencia_prestamo` (`id_prestamo`),
  KEY `fk_incidencia_detalle` (`id_detalle_prestamo`),
  KEY `fk_incidencia_recurso` (`id_recurso`),
  KEY `fk_incidencia_custodio` (`id_custodio_registra`),
  KEY `idx_incidencia_estado` (`estado_incidencia`),
  KEY `idx_incidencia_tipo` (`id_tipo_incidencia`),
  KEY `idx_incidencia_responsable` (`id_responsable_usuario`),
  CONSTRAINT `fk_incidencia_custodio` FOREIGN KEY (`id_custodio_registra`) REFERENCES `custodios` (`id_custodio`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_incidencia_detalle` FOREIGN KEY (`id_detalle_prestamo`) REFERENCES `detalle_prestamo` (`id_detalle`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_incidencia_prestamo` FOREIGN KEY (`id_prestamo`) REFERENCES `prestamos` (`id_prestamo`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_incidencia_recurso` FOREIGN KEY (`id_recurso`) REFERENCES `recursos` (`id_recurso`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_incidencia_responsable` FOREIGN KEY (`id_responsable_usuario`) REFERENCES `usuarios_solicitantes` (`id_usuario`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_incidencia_tipo` FOREIGN KEY (`id_tipo_incidencia`) REFERENCES `tipos_incidencia` (`id_tipo_incidencia`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_incidencia_monto` CHECK (((`monto_estimado` is null) or (`monto_estimado` >= 0)))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `incidencias`
--

LOCK TABLES `incidencias` WRITE;
/*!40000 ALTER TABLE `incidencias` DISABLE KEYS */;
INSERT INTO `incidencias` VALUES (1,NULL,NULL,9,NULL,1,3,'MODERADA','Falla intermitente en fuente de alimentación y puerto 4 por desgaste de vida útil.','ENVIAR_REPARACION','REPOSICION',850.00,'RESUELTA','2026-12-02 08:39:49','2026-12-05 09:20:06',NULL),(2,3,5,14,2,1,1,'LEVE','Retraso menor de 15 minutos en traslado del rack tras evento.','NINGUNA','NINGUNA',0.00,'RESUELTA','2026-11-27 08:39:49','2026-11-27 08:39:49','Aclarado con la estudiante, sin daños al equipo.');
/*!40000 ALTER TABLE `incidencias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kit_componentes`
--

DROP TABLE IF EXISTS `kit_componentes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kit_componentes` (
  `id_componente` int NOT NULL AUTO_INCREMENT,
  `id_recurso` int NOT NULL,
  `id_accesorio` int NOT NULL,
  `cantidad_incluida` int NOT NULL DEFAULT '1',
  `observaciones` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_componente`),
  UNIQUE KEY `uq_kit_recurso_accesorio` (`id_recurso`,`id_accesorio`),
  KEY `fk_kit_accesorio` (`id_accesorio`),
  CONSTRAINT `fk_kit_accesorio` FOREIGN KEY (`id_accesorio`) REFERENCES `catalogo_accesorios` (`id_accesorio`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_kit_recurso` FOREIGN KEY (`id_recurso`) REFERENCES `recursos` (`id_recurso`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_kit_cantidad` CHECK ((`cantidad_incluida` >= 1))
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kit_componentes`
--

LOCK TABLES `kit_componentes` WRITE;
/*!40000 ALTER TABLE `kit_componentes` DISABLE KEYS */;
INSERT INTO `kit_componentes` VALUES (1,4,1,1,'Mango azul sin holguras'),(2,4,2,1,'Incluye batería 9V'),(3,4,3,1,'Cuchilla en buen estado'),(4,4,4,6,'Estuche completo'),(5,5,5,1,'Operativa'),(6,5,6,1,'Marca leve en carcasa'),(7,5,7,1,'Con puntas roja y negra'),(8,10,8,2,'Con cable micro-USB'),(9,10,9,2,'Con resistencias pull-up'),(10,10,10,1,'Completo'),(11,11,11,1,'Con cable USB tipo B'),(12,11,12,2,'Probados antes de guardar'),(13,13,13,1,'Pantalla sin píxeles muertos'),(14,13,14,1,'4 ruedas operativas'),(15,13,15,1,'Accesorios obligatorios'),(16,14,16,1,'Operativo'),(17,14,17,1,'Base con rayón previo'),(18,2,18,1,NULL);
/*!40000 ALTER TABLE `kit_componentes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mantenimientos_recurso`
--

DROP TABLE IF EXISTS `mantenimientos_recurso`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mantenimientos_recurso` (
  `id_mantenimiento` int NOT NULL AUTO_INCREMENT,
  `id_recurso` int NOT NULL,
  `id_incidencia` int DEFAULT NULL,
  `id_custodio_responsable` int NOT NULL,
  `tipo_mantenimiento` enum('PREVENTIVO','CORRECTIVO','CALIBRACION') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'CORRECTIVO',
  `estado_mantenimiento` enum('PROGRAMADO','EN_PROCESO','COMPLETADO','CANCELADO') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'EN_PROCESO',
  `fecha_ingreso` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fecha_egreso` datetime DEFAULT NULL,
  `diagnostico` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `trabajo_realizado` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `costo_reparacion` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id_mantenimiento`),
  KEY `fk_mant_incidencia` (`id_incidencia`),
  KEY `fk_mant_custodio` (`id_custodio_responsable`),
  KEY `idx_mant_recurso_estado` (`id_recurso`,`estado_mantenimiento`),
  CONSTRAINT `fk_mant_custodio` FOREIGN KEY (`id_custodio_responsable`) REFERENCES `custodios` (`id_custodio`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_mant_incidencia` FOREIGN KEY (`id_incidencia`) REFERENCES `incidencias` (`id_incidencia`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_mant_recurso` FOREIGN KEY (`id_recurso`) REFERENCES `recursos` (`id_recurso`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_mant_costo` CHECK (((`costo_reparacion` is null) or (`costo_reparacion` >= 0)))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mantenimientos_recurso`
--

LOCK TABLES `mantenimientos_recurso` WRITE;
/*!40000 ALTER TABLE `mantenimientos_recurso` DISABLE KEYS */;
INSERT INTO `mantenimientos_recurso` VALUES (1,9,1,1,'CORRECTIVO','EN_PROCESO','2026-12-02 08:39:49',NULL,'Falla en fuente interna 12V y pérdida de enlace en puerto Ethernet 4.','En espera de revisión electrónica y reemplazo de capacitores en fuente.',850.00);
/*!40000 ALTER TABLE `mantenimientos_recurso` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `politicas_prestamo`
--

DROP TABLE IF EXISTS `politicas_prestamo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `politicas_prestamo` (
  `id_politica` int NOT NULL AUTO_INCREMENT,
  `id_categoria` int NOT NULL,
  `horas_maximas_estandar` int NOT NULL DEFAULT '24',
  `permite_excepcion_multidia` tinyint(1) NOT NULL DEFAULT '1',
  `requiere_verificacion_accesorios` tinyint(1) NOT NULL DEFAULT '1',
  `observaciones` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_politica`),
  UNIQUE KEY `uq_politica_categoria` (`id_categoria`),
  CONSTRAINT `fk_politica_categoria` FOREIGN KEY (`id_categoria`) REFERENCES `categorias_recurso` (`id_categoria`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_politica_horas` CHECK ((`horas_maximas_estandar` >= 1))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `politicas_prestamo`
--

LOCK TABLES `politicas_prestamo` WRITE;
/*!40000 ALTER TABLE `politicas_prestamo` DISABLE KEYS */;
INSERT INTO `politicas_prestamo` VALUES (1,1,8,1,1,'Equipos de red para jornada académica o prácticas autorizadas multi-día.'),(2,2,6,1,1,'Verificar ponchadora, tester y juego completo de piezas al entregar y recibir.'),(3,3,12,1,1,'Placas y sensores requieren revisión de pines y módulos completos.'),(4,4,8,1,1,'Laptops y servidores requieren cargador o cables de alimentación verificados.'),(5,5,6,1,1,'Pantallas con rack incluyen control remoto, HDMI y regleta obligatorios.'),(6,6,4,0,0,'Uso por bloques horarios dentro del edificio de laboratorios.');
/*!40000 ALTER TABLE `politicas_prestamo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `prestamos`
--

DROP TABLE IF EXISTS `prestamos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `prestamos` (
  `id_prestamo` int NOT NULL AUTO_INCREMENT,
  `codigo_prestamo` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_solicitante` int NOT NULL,
  `id_docente_responsable` int DEFAULT NULL,
  `id_custodio_autoriza` int NOT NULL,
  `fecha_hora_salida` datetime NOT NULL,
  `fecha_hora_limite` datetime NOT NULL,
  `fecha_hora_devolucion_real` datetime DEFAULT NULL,
  `es_excepcion_multidia` tinyint(1) NOT NULL DEFAULT '0',
  `justificacion_excepcion` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `proposito` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `estado_prestamo` enum('ACTIVO','DEVUELTO','DEVUELTO_CON_INCIDENCIA','VENCIDO','CANCELADO') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVO',
  `observaciones_generales` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_prestamo`),
  UNIQUE KEY `uq_prestamo_codigo` (`codigo_prestamo`),
  KEY `fk_prestamo_docente` (`id_docente_responsable`),
  KEY `fk_prestamo_custodio` (`id_custodio_autoriza`),
  KEY `idx_prestamo_estado` (`estado_prestamo`),
  KEY `idx_prestamo_limite` (`fecha_hora_limite`),
  KEY `idx_prestamo_solicitante` (`id_solicitante`),
  CONSTRAINT `fk_prestamo_custodio` FOREIGN KEY (`id_custodio_autoriza`) REFERENCES `custodios` (`id_custodio`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_prestamo_docente` FOREIGN KEY (`id_docente_responsable`) REFERENCES `usuarios_solicitantes` (`id_usuario`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_prestamo_solicitante` FOREIGN KEY (`id_solicitante`) REFERENCES `usuarios_solicitantes` (`id_usuario`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_prestamo_fechas` CHECK ((`fecha_hora_limite` > `fecha_hora_salida`))
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `prestamos`
--

LOCK TABLES `prestamos` WRITE;
/*!40000 ALTER TABLE `prestamos` DISABLE KEYS */;
INSERT INTO `prestamos` VALUES (1,'PR-20261204-0001',1,NULL,1,'2026-12-05 07:39:49','2026-12-05 10:39:49',NULL,0,NULL,'Práctica de configuración VLAN y trunking en Redes I','VENCIDO','Entrega verificada por Ph.D. Wilson en jornada de la tarde','2026-12-05 14:39:49','2026-12-05 17:28:59'),(2,'PR-20261202-0002',3,NULL,1,'2026-12-03 08:39:49','2026-12-04 08:39:49',NULL,0,NULL,'Prototipo de monitoreo ambiental para proyecto de asignatura','VENCIDO','Préstamo estudiantil vencido pendiente de retorno','2026-12-05 14:39:49','2026-12-05 14:39:49'),(3,'PR-20261128-0003',2,NULL,1,'2026-11-29 08:39:49','2026-11-29 11:39:49','2026-11-29 11:39:49',0,NULL,'Presentación de proyecto final en Área de Innovación','DEVUELTO','Devuelto puntualmente sin daños','2026-12-05 14:39:49','2026-12-05 14:39:49'),(4,'PR-20261205-0004',7,NULL,1,'2026-12-05 09:02:00','2026-12-05 09:03:00',NULL,0,NULL,'Practic','VENCIDO',NULL,'2026-12-05 15:03:24','2026-12-05 15:03:24'),(5,'PR-20261205-0005',7,NULL,1,'2026-12-05 12:13:00','2026-12-05 15:13:00',NULL,0,NULL,'Practica en clase','ACTIVO',NULL,'2026-12-05 18:14:28','2026-12-05 18:14:28');
/*!40000 ALTER TABLE `prestamos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `recurso_imagenes`
--

DROP TABLE IF EXISTS `recurso_imagenes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recurso_imagenes` (
  `id_imagen` int NOT NULL AUTO_INCREMENT,
  `id_recurso` int NOT NULL,
  `ruta_archivo` varchar(260) COLLATE utf8mb4_unicode_ci NOT NULL,
  `titulo` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `es_principal` tinyint(1) NOT NULL DEFAULT '1',
  `orden_visual` tinyint NOT NULL DEFAULT '1',
  `id_custodio_subio` int DEFAULT NULL,
  `fecha_registro` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_imagen`),
  KEY `fk_rec_img_custodio` (`id_custodio_subio`),
  KEY `idx_rec_img_principal` (`id_recurso`,`es_principal`,`orden_visual`),
  CONSTRAINT `fk_rec_img_custodio` FOREIGN KEY (`id_custodio_subio`) REFERENCES `custodios` (`id_custodio`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_rec_img_recurso` FOREIGN KEY (`id_recurso`) REFERENCES `recursos` (`id_recurso`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `recurso_imagenes`
--

LOCK TABLES `recurso_imagenes` WRITE;
/*!40000 ALTER TABLE `recurso_imagenes` DISABLE KEYS */;
INSERT INTO `recurso_imagenes` VALUES (1,1,'imagenes_recursos/UNAH-CH-RED-001.png','Switch Cisco Catalyst 2960-X 24P Gigabit',1,1,1,'2026-12-05 14:39:49'),(2,2,'imagenes_recursos/UNAH-CH-RED-002.png','Router Cisco ISR 4321 Modular',1,1,1,'2026-12-05 14:39:49'),(3,3,'imagenes_recursos/UNAH-CH-RED-003.png','Cables Patch Cord UTP Cat6 2m',1,1,1,'2026-12-05 14:39:49'),(4,4,'imagenes_recursos/UNAH-CH-KIT-001.png','Kit de Herramientas de Redes #1',1,1,1,'2026-12-05 14:39:49'),(5,5,'imagenes_recursos/UNAH-CH-KIT-002.png','Kit de Herramientas de Redes #2 + Multímetro',1,1,1,'2026-12-05 14:39:49'),(6,6,'imagenes_recursos/UNAH-CH-SRV-001.png','Servidor Torre Dell PowerEdge T340',1,1,1,'2026-12-05 14:39:49'),(7,7,'imagenes_recursos/UNAH-CH-CMP-001.png','Portátil HP ProBook 450 + Cargador',1,1,1,'2026-12-05 14:39:49'),(8,8,'imagenes_recursos/UNAH-CH-ESP-001.png','Laboratorio de Redes e Informática 1',1,1,1,'2026-12-05 14:39:49'),(9,9,'imagenes_recursos/UNAH-CH-RED-004.png','Switch TP-Link TL-SG1016D 16 Puertos',1,1,1,'2026-12-05 14:39:49'),(10,10,'imagenes_recursos/UNAH-CH-IOT-001.png','Kit IoT ESP32 DevKit + Sensores DHT22',1,1,1,'2026-12-05 14:39:49'),(11,11,'imagenes_recursos/UNAH-CH-IOT-002.png','Arduino Mega 2560 Rev3 + Actuadores',1,1,1,'2026-12-05 14:39:49'),(12,12,'imagenes_recursos/UNAH-CH-IOT-003.png','Sensor Ultrasónico HC-SR04',1,1,1,'2026-12-05 14:39:49'),(13,13,'imagenes_recursos/UNAH-CH-TV-001.png','Smart TV Samsung 55\" Crystal UHD',1,1,1,'2026-12-05 14:39:49'),(14,14,'imagenes_recursos/UNAH-CH-TV-002.png','Smart TV LG 50\" en Rack Móvil',1,1,1,'2026-12-05 14:39:49'),(15,15,'imagenes_recursos/UNAH-CH-KIT-003_20261205_113834.jpg','Ponchadora',1,1,1,'2026-12-05 17:38:34');
/*!40000 ALTER TABLE `recurso_imagenes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `recursos`
--

DROP TABLE IF EXISTS `recursos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recursos` (
  `id_recurso` int NOT NULL AUTO_INCREMENT,
  `numero_inventario` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `modelo` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `descripcion` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_categoria` int NOT NULL,
  `id_fabricante` int DEFAULT NULL,
  `id_custodio` int NOT NULL,
  `id_ubicacion` int DEFAULT NULL,
  `es_kit` tinyint(1) NOT NULL DEFAULT '0',
  `cantidad_total` int NOT NULL DEFAULT '1',
  `cantidad_disponible` int NOT NULL DEFAULT '1',
  `id_estado_fisico` int NOT NULL,
  `id_estado_operativo` int NOT NULL,
  `fecha_adquisicion` date DEFAULT NULL,
  `vida_util_meses` int DEFAULT NULL,
  `observaciones_fisicas` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_recurso`),
  UNIQUE KEY `uq_recurso_inventario` (`numero_inventario`),
  KEY `fk_recurso_categoria` (`id_categoria`),
  KEY `fk_recurso_fabricante` (`id_fabricante`),
  KEY `fk_recurso_ubicacion` (`id_ubicacion`),
  KEY `fk_recurso_estado_fisico` (`id_estado_fisico`),
  KEY `idx_recurso_custodio` (`id_custodio`),
  KEY `idx_recurso_estado_op` (`id_estado_operativo`),
  KEY `idx_recurso_nombre` (`nombre`),
  CONSTRAINT `fk_recurso_categoria` FOREIGN KEY (`id_categoria`) REFERENCES `categorias_recurso` (`id_categoria`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_recurso_custodio` FOREIGN KEY (`id_custodio`) REFERENCES `custodios` (`id_custodio`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_recurso_estado_fisico` FOREIGN KEY (`id_estado_fisico`) REFERENCES `estados_fisicos` (`id_estado_fisico`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_recurso_estado_operativo` FOREIGN KEY (`id_estado_operativo`) REFERENCES `estados_operativos` (`id_estado_operativo`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_recurso_fabricante` FOREIGN KEY (`id_fabricante`) REFERENCES `fabricantes` (`id_fabricante`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_recurso_ubicacion` FOREIGN KEY (`id_ubicacion`) REFERENCES `ubicaciones_fisicas` (`id_ubicacion`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `chk_recurso_cantidades` CHECK (((`cantidad_total` >= 1) and (`cantidad_disponible` >= 0) and (`cantidad_disponible` <= `cantidad_total`))),
  CONSTRAINT `chk_recurso_vida_util` CHECK (((`vida_util_meses` is null) or (`vida_util_meses` > 0)))
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `recursos`
--

LOCK TABLES `recursos` WRITE;
/*!40000 ALTER TABLE `recursos` DISABLE KEYS */;
INSERT INTO `recursos` VALUES (1,'UNAH-CH-RED-001','Switch Cisco Catalyst 2960-X','WS-C2960X-24TS-L','Switch administrable de 24 puertos Gigabit Ethernet',1,1,1,1,0,4,3,1,1,'2024-03-15',72,'Incluye cable de poder AC',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(2,'UNAH-CH-RED-002','Router Cisco ISR 4321','ISR4321/K9','Router modular para prácticas de enrutamiento WAN/LAN',1,1,1,1,1,2,2,2,1,'2023-08-10',72,'Leve desgaste en pintura superior',1,'2026-12-05 14:39:49','2026-12-05 17:34:56'),(3,'UNAH-CH-RED-003','Cable Patch Cord UTP Cat6 (2m)','Cat6 Snagless UTP 2m','Cables de red certificados para interconexión en prácticas',1,9,1,2,0,30,26,2,1,'2025-01-20',36,'Revisar pestillo RJ45 en entrega/devolución',1,'2026-12-05 14:39:49','2026-12-05 15:03:24'),(4,'UNAH-CH-KIT-001','Kit de Herramientas de Redes #1','Estuche Cableado Estructurado Pro','Kit completo para ponchado y diagnóstico de cableado estructurado',2,9,1,3,1,1,1,1,1,'2025-02-05',48,'Estuche rígido completo',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(5,'UNAH-CH-KIT-002','Kit de Herramientas de Redes #2','Kit Diagnóstico Red + Multímetro','Kit secundario para prácticas de cableado en campo',2,9,1,3,1,1,0,2,2,'2024-06-12',48,'Tester con marca leve en esquina',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(6,'UNAH-CH-SRV-001','Servidor Dell PowerEdge T340','PowerEdge T340 Torre','Servidor torre para virtualización y prácticas de Bases de Datos / Redes',4,3,1,4,0,1,1,1,1,'2024-05-01',60,'Sin novedades físicas',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(7,'UNAH-CH-CMP-001','Computadora Portátil HP ProBook 450','HP ProBook 450 G10','Laptop i7 16GB RAM para prácticas especiales y presentaciones',4,4,1,5,0,3,3,2,1,'2024-02-10',48,'Incluye cargador original',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(8,'UNAH-CH-ESP-001','Laboratorio de Redes e Informática 1','Aula LRI-1 (24 Estaciones)','Espacio físico con 24 estaciones de trabajo y proyector',6,9,1,6,0,1,1,1,1,'2022-01-15',120,'Aire acondicionado revisado',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(9,'UNAH-CH-RED-004','Switch TP-Link 16 Puertos','TL-SG1016D Gigabit','Switch no administrable de escritorio',1,2,1,7,0,1,1,2,1,'2021-11-05',60,'Puerto 4 y fuente de poder en revisión',1,'2026-12-05 14:39:49','2026-12-05 17:32:44'),(10,'UNAH-CH-IOT-001','Kit IoT ESP32 y Sensores #1','ESP32 DevKit V1 + DHT22 Kit','Kit completo de desarrollo IoT para prácticas de sistemas embebidos',3,5,1,8,1,1,1,1,1,'2025-04-10',36,'Caja organizadora transparente sellada',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(11,'UNAH-CH-IOT-002','Kit IoT Arduino Mega + Actuadores #2','Arduino Mega 2560 Rev3 Kit','Kit de sensores ambientales, relés y pantalla LCD',3,6,1,8,1,1,0,2,2,'2024-09-18',36,'Protoboard con desgaste normal por uso',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(12,'UNAH-CH-IOT-003','Sensor Ultrasónico HC-SR04 (Lote)','HC-SR04 40kHz','Sensores de distancia ultrasónicos para proyectos IoT',3,9,1,9,0,10,10,1,1,'2025-05-01',24,'Pines rectos verificados',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(13,'UNAH-CH-TV-001','Smart TV Samsung 55\" con Rack Móvil','Samsung Crystal UHD 55\" + Rack','Televisor 4K sobre pedestal metálico con ruedas y regleta',5,7,1,10,1,1,1,1,1,'2024-07-22',60,'Control remoto y cable HDMI incluidos',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(14,'UNAH-CH-TV-002','Smart TV LG 50\" con Rack Móvil','LG UHD 50\" + Rack Móvil','Televisor para defensa de proyectos y talleres de innovación',5,8,1,10,1,1,1,2,1,'2023-10-12',60,'Pequeño rayón en base del rack',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(15,'UNAH-CH-KIT-003','Ponchadora',NULL,'Ponchadora',1,NULL,1,11,0,1,0,2,2,'2026-12-10',24,'Excelente',1,'2026-12-05 17:38:34','2026-12-05 18:14:28');
/*!40000 ALTER TABLE `recursos` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_recurso_after_insert` AFTER INSERT ON `recursos` FOR EACH ROW BEGIN
    INSERT INTO historial_estado_recurso (
        id_recurso,
        id_estado_operativo_anterior,
        id_estado_operativo_nuevo,
        id_estado_fisico_anterior,
        id_estado_fisico_nuevo,
        motivo,
        id_custodio,
        fecha_cambio
    ) VALUES (
        NEW.id_recurso,
        NULL,
        NEW.id_estado_operativo,
        NULL,
        NEW.id_estado_fisico,
        'Registro inicial en inventario del laboratorio',
        NEW.id_custodio,
        NOW()
    );
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `roles_sistema`
--

DROP TABLE IF EXISTS `roles_sistema`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles_sistema` (
  `id_rol` int NOT NULL AUTO_INCREMENT,
  `codigo_rol` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre_rol` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `puede_operar` tinyint(1) NOT NULL DEFAULT '1',
  `puede_override_bloqueo` tinyint(1) NOT NULL DEFAULT '0',
  `alcance_global` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `uq_rol_codigo` (`codigo_rol`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles_sistema`
--

LOCK TABLES `roles_sistema` WRITE;
/*!40000 ALTER TABLE `roles_sistema` DISABLE KEYS */;
INSERT INTO `roles_sistema` VALUES (1,'JEFE_LABORATORIO','Encargado Único / Jefatura','Control total del laboratorio, autorización de préstamos, inventario, estudiantes, incidencias y reportes.',1,1,1),(2,'CUSTODIO','Custodio Auxiliar','Gestión delegada de inventario y préstamos bajo su área asignada.',1,0,0),(3,'AUDITOR','Auditor Institucional','Solo consulta de reportes, trazabilidad y registro de actas de levantamiento físico.',0,0,1);
/*!40000 ALTER TABLE `roles_sistema` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `seguimiento_incidencias`
--

DROP TABLE IF EXISTS `seguimiento_incidencias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `seguimiento_incidencias` (
  `id_seguimiento` int NOT NULL AUTO_INCREMENT,
  `id_incidencia` int NOT NULL,
  `id_custodio` int NOT NULL,
  `estado_anterior` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado_nuevo` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `comentario` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `monto_registrado` decimal(10,2) DEFAULT NULL,
  `fecha_evento` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_seguimiento`),
  KEY `fk_seg_inc_custodio` (`id_custodio`),
  KEY `idx_seg_inc_fecha` (`id_incidencia`,`fecha_evento`),
  CONSTRAINT `fk_seg_inc_custodio` FOREIGN KEY (`id_custodio`) REFERENCES `custodios` (`id_custodio`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_seg_inc_incidencia` FOREIGN KEY (`id_incidencia`) REFERENCES `incidencias` (`id_incidencia`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `seguimiento_incidencias`
--

LOCK TABLES `seguimiento_incidencias` WRITE;
/*!40000 ALTER TABLE `seguimiento_incidencias` DISABLE KEYS */;
INSERT INTO `seguimiento_incidencias` VALUES (1,1,1,NULL,'ABIERTA','Switch TP-Link 16P retirado de rack y trasladado al taller de mantenimiento.',850.00,'2026-12-02 08:39:49'),(2,2,1,NULL,'ABIERTA','Notificado retraso de 15 minutos al finalizar defensa estudiantil.',0.00,'2026-11-27 08:39:49'),(3,2,1,'ABIERTA','RESUELTA','Rack devuelto completo sin novedades.',0.00,'2026-11-27 08:39:49'),(4,1,1,'ABIERTA','RESUELTA','Actualización de incidencia a estado RESUELTA',850.00,'2026-12-05 09:20:06');
/*!40000 ALTER TABLE `seguimiento_incidencias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tipos_incidencia`
--

DROP TABLE IF EXISTS `tipos_incidencia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tipos_incidencia` (
  `id_tipo_incidencia` int NOT NULL AUTO_INCREMENT,
  `codigo` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `bloquea_prestamos` tinyint(1) NOT NULL DEFAULT '1',
  `descripcion` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_tipo_incidencia`),
  UNIQUE KEY `uq_tipo_incidencia_codigo` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tipos_incidencia`
--

LOCK TABLES `tipos_incidencia` WRITE;
/*!40000 ALTER TABLE `tipos_incidencia` DISABLE KEYS */;
INSERT INTO `tipos_incidencia` VALUES (1,'RETRASO_DEVOLUCION','Retraso en Devolución',1,'Entrega posterior a la fecha y hora límite acordada.'),(2,'DANO_FISICO','Daño Físico al Recurso',1,'Golpe, fractura, cortocircuito o daño atribuible al uso en préstamo.'),(3,'FALLA_DESGASTE','Falla Técnica o Desgaste Natural',1,'Desperfecto derivado de antigüedad o vida útil del equipo.'),(4,'EXTRAVIO_PERDIDA','Extravío o Pérdida',1,'Faltante parcial o pérdida total del recurso o componente de kit.');
/*!40000 ALTER TABLE `tipos_incidencia` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ubicaciones_fisicas`
--

DROP TABLE IF EXISTS `ubicaciones_fisicas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ubicaciones_fisicas` (
  `id_ubicacion` int NOT NULL AUTO_INCREMENT,
  `id_area` int NOT NULL,
  `codigo_ubicacion` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre_ubicacion` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tipo_espacio` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id_ubicacion`),
  UNIQUE KEY `uq_ubicacion_codigo` (`codigo_ubicacion`),
  UNIQUE KEY `uq_ubicacion_nombre` (`nombre_ubicacion`),
  KEY `fk_ubicacion_area` (`id_area`),
  CONSTRAINT `fk_ubicacion_area` FOREIGN KEY (`id_area`) REFERENCES `areas_laboratorio` (`id_area`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ubicaciones_fisicas`
--

LOCK TABLES `ubicaciones_fisicas` WRITE;
/*!40000 ALTER TABLE `ubicaciones_fisicas` DISABLE KEYS */;
INSERT INTO `ubicaciones_fisicas` VALUES (1,1,'UB-RACK-RED','Rack Principal Lab Redes','Gabinete Rack',1),(2,1,'UB-GAV-B02','Gaveta B-02 Lab Redes','Gaveta',1),(3,1,'UB-EST-A01','Estante A-01 Lab Redes','Estantería',1),(4,1,'UB-SRV-01','Cuarto de Servidores','Sala Técnica',1),(5,1,'UB-GAB-LAB1','Gabinete Seguridad Lab 1','Gabinete',1),(6,1,'UB-EDIF-A2','Edificio A - Planta Alta','Aula Laboratorio',1),(7,1,'UB-TALLER','Taller de Mantenimiento','Taller Técnico',1),(8,2,'UB-IOT-LAB2','Gabinete IoT - Lab 2','Gabinete',1),(9,2,'UB-IOT-03','Gaveta IoT-03','Gaveta',1),(10,3,'UB-INNOV','Área de Innovación Estudiantil','Sala de Innovación',1),(11,1,'UB-113834-708','estante 1 ; 5','Ubicación registrada en inventario',1);
/*!40000 ALTER TABLE `ubicaciones_fisicas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios_solicitantes`
--

DROP TABLE IF EXISTS `usuarios_solicitantes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios_solicitantes` (
  `id_usuario` int NOT NULL AUTO_INCREMENT,
  `tipo_usuario` enum('ESTUDIANTE','DOCENTE') COLLATE utf8mb4_unicode_ci NOT NULL,
  `identificador_institucional` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre_completo` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_carrera` int DEFAULT NULL,
  `correo` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `telefono` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `uq_usuario_identificador` (`identificador_institucional`),
  KEY `fk_usuario_carrera` (`id_carrera`),
  KEY `idx_usuario_tipo` (`tipo_usuario`),
  KEY `idx_usuario_nombre` (`nombre_completo`),
  CONSTRAINT `fk_usuario_carrera` FOREIGN KEY (`id_carrera`) REFERENCES `carreras` (`id_carrera`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios_solicitantes`
--

LOCK TABLES `usuarios_solicitantes` WRITE;
/*!40000 ALTER TABLE `usuarios_solicitantes` DISABLE KEYS */;
INSERT INTO `usuarios_solicitantes` VALUES (1,'ESTUDIANTE','20232000145','Carlos Eduardo Mendoza',1,'carlos.mendoza@unah.hn','9845-1122',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(2,'ESTUDIANTE','20222000891','María Fernanda López',1,'maria.lopez@unah.hn','9912-3344',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(3,'ESTUDIANTE','20242000312','José Alejandro Ramos',2,'jose.ramos@unah.hn','9701-5566',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(4,'ESTUDIANTE','20232000774','Sofía Alejandra Turcios',4,'sofia.turcios@unah.hn','9520-7788',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(5,'ESTUDIANTE','20252000418','Diego Fernando Ordoñez',1,'diego.ordonez@unah.hn','8842-6190',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(6,'ESTUDIANTE','20242000625','Valeria Nicole Espinal',3,'valeria.espinal@unah.hn','3319-4820',1,'2026-12-05 14:39:49','2026-12-05 14:39:49'),(7,'ESTUDIANTE','20152302053','Jose C.',1,'jcalix@unah.hn','9890-1212',1,'2026-12-05 14:52:31','2026-12-05 14:52:31');
/*!40000 ALTER TABLE `usuarios_solicitantes` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_usuario_validar_insert` BEFORE INSERT ON `usuarios_solicitantes` FOR EACH ROW BEGIN
    IF NEW.tipo_usuario = 'ESTUDIANTE' AND NEW.id_carrera IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Un estudiante debe tener una carrera universitaria asignada.';
    END IF;
    IF TRIM(NEW.identificador_institucional) = '' OR TRIM(NEW.nombre_completo) = '' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El identificador institucional y nombre completo son obligatorios.';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_usuario_validar_update` BEFORE UPDATE ON `usuarios_solicitantes` FOR EACH ROW BEGIN
    IF NEW.tipo_usuario = 'ESTUDIANTE' AND NEW.id_carrera IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Un estudiante debe tener una carrera universitaria asignada.';
    END IF;
    IF TRIM(NEW.identificador_institucional) = '' OR TRIM(NEW.nombre_completo) = '' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El identificador institucional y nombre completo son obligatorios.';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Temporary view structure for view `vw_auditorias_detalle_completo`
--

DROP TABLE IF EXISTS `vw_auditorias_detalle_completo`;
/*!50001 DROP VIEW IF EXISTS `vw_auditorias_detalle_completo`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_auditorias_detalle_completo` AS SELECT 
 1 AS `id_auditoria`,
 1 AS `codigo_auditoria`,
 1 AS `fecha_auditoria`,
 1 AS `auditor_nombre`,
 1 AS `origen_comision`,
 1 AS `numero_inventario`,
 1 AS `recurso_nombre`,
 1 AS `estado_fisico_verificado`,
 1 AS `estado_operativo_verificado`,
 1 AS `ubicacion_verificada`,
 1 AS `con_novedad`,
 1 AS `observacion_hallazgo`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `vw_incidencias_detalle`
--

DROP TABLE IF EXISTS `vw_incidencias_detalle`;
/*!50001 DROP VIEW IF EXISTS `vw_incidencias_detalle`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_incidencias_detalle` AS SELECT 
 1 AS `id_incidencia`,
 1 AS `id_prestamo`,
 1 AS `codigo_prestamo`,
 1 AS `id_detalle_prestamo`,
 1 AS `id_recurso`,
 1 AS `numero_inventario`,
 1 AS `recurso_nombre`,
 1 AS `id_custodio_recurso`,
 1 AS `id_responsable_usuario`,
 1 AS `responsable_identificador`,
 1 AS `responsable_nombre`,
 1 AS `responsable_tipo`,
 1 AS `responsable_correo`,
 1 AS `id_custodio_registra`,
 1 AS `custodio_registra_nombre`,
 1 AS `tipo_incidencia`,
 1 AS `tipo_incidencia_nombre`,
 1 AS `severidad`,
 1 AS `descripcion`,
 1 AS `accion_inventario`,
 1 AS `resolucion_requerida`,
 1 AS `monto_estimado`,
 1 AS `estado_incidencia`,
 1 AS `fecha_reporte`,
 1 AS `fecha_resolucion`,
 1 AS `observaciones_resolucion`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `vw_inventario_completo`
--

DROP TABLE IF EXISTS `vw_inventario_completo`;
/*!50001 DROP VIEW IF EXISTS `vw_inventario_completo`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_inventario_completo` AS SELECT 
 1 AS `id_recurso`,
 1 AS `numero_inventario`,
 1 AS `nombre`,
 1 AS `modelo`,
 1 AS `descripcion`,
 1 AS `id_categoria`,
 1 AS `categoria_nombre`,
 1 AS `id_fabricante`,
 1 AS `fabricante_nombre`,
 1 AS `id_custodio`,
 1 AS `custodio_nombre`,
 1 AS `custodio_area`,
 1 AS `es_kit`,
 1 AS `cantidad_total`,
 1 AS `cantidad_disponible`,
 1 AS `estado_fisico`,
 1 AS `estado_operativo`,
 1 AS `ubicacion`,
 1 AS `fecha_adquisicion`,
 1 AS `vida_util_meses`,
 1 AS `meses_uso_actual`,
 1 AS `observaciones_fisicas`,
 1 AS `imagen_ruta`,
 1 AS `activo`,
 1 AS `cantidad_componentes_kit`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `vw_mantenimientos_detalle`
--

DROP TABLE IF EXISTS `vw_mantenimientos_detalle`;
/*!50001 DROP VIEW IF EXISTS `vw_mantenimientos_detalle`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_mantenimientos_detalle` AS SELECT 
 1 AS `id_mantenimiento`,
 1 AS `id_recurso`,
 1 AS `numero_inventario`,
 1 AS `recurso_nombre`,
 1 AS `id_incidencia`,
 1 AS `custodio_responsable`,
 1 AS `tipo_mantenimiento`,
 1 AS `estado_mantenimiento`,
 1 AS `fecha_ingreso`,
 1 AS `fecha_egreso`,
 1 AS `diagnostico`,
 1 AS `trabajo_realizado`,
 1 AS `costo_reparacion`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `vw_prestamos_activos_detalle`
--

DROP TABLE IF EXISTS `vw_prestamos_activos_detalle`;
/*!50001 DROP VIEW IF EXISTS `vw_prestamos_activos_detalle`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_prestamos_activos_detalle` AS SELECT 
 1 AS `id_prestamo`,
 1 AS `codigo_prestamo`,
 1 AS `estado_prestamo`,
 1 AS `fecha_hora_salida`,
 1 AS `fecha_hora_limite`,
 1 AS `esta_vencido`,
 1 AS `minutos_retraso`,
 1 AS `id_solicitante`,
 1 AS `solicitante_tipo`,
 1 AS `solicitante_identificador`,
 1 AS `solicitante_nombre`,
 1 AS `solicitante_carrera`,
 1 AS `id_docente_responsable`,
 1 AS `docente_responsable_nombre`,
 1 AS `docente_responsable_codigo`,
 1 AS `id_custodio_autoriza`,
 1 AS `custodio_autoriza_nombre`,
 1 AS `id_detalle`,
 1 AS `id_recurso`,
 1 AS `numero_inventario`,
 1 AS `recurso_nombre`,
 1 AS `categoria_nombre`,
 1 AS `id_custodio_recurso`,
 1 AS `custodio_recurso_nombre`,
 1 AS `cantidad_prestada`,
 1 AS `cantidad_devuelta`,
 1 AS `estado_fisico_entrega`,
 1 AS `observaciones_entrega`,
 1 AS `devuelto`*/;
SET character_set_client = @saved_cs_client;

--
-- Dumping events for database 'lab_unah_choluteca'
--

--
-- Dumping routines for database 'lab_unah_choluteca'
--
/*!50003 DROP PROCEDURE IF EXISTS `sp_auditorias_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_auditorias_listar`()
BEGIN
    SELECT
        a.id_auditoria,
        a.codigo_auditoria,
        a.fecha_auditoria,
        a.auditor_nombre,
        a.origen_comision,
        a.id_custodio_responsable,
        IFNULL(c.nombre_completo, 'Todos los custodios') AS custodio_nombre,
        a.total_recursos_verificados,
        a.total_con_novedades,
        a.observaciones
    FROM auditorias_inventario a
    LEFT JOIN custodios c ON c.id_custodio = a.id_custodio_responsable
    ORDER BY a.fecha_auditoria DESC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_auditoria_registrar_levantamiento` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_auditoria_registrar_levantamiento`(
    IN p_auditor_nombre VARCHAR(120),
    IN p_origen_comision VARCHAR(120),
    IN p_id_custodio_responsable INT,
    IN p_observaciones VARCHAR(500),
    OUT p_id_auditoria INT,
    OUT p_codigo_auditoria VARCHAR(30)
)
BEGIN
    DECLARE v_total_verificados INT DEFAULT 0;
    DECLARE v_total_novedades INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT COUNT(*) INTO v_total_verificados
    FROM recursos
    WHERE p_id_custodio_responsable IS NULL OR p_id_custodio_responsable <= 0 OR id_custodio = p_id_custodio_responsable;

    SELECT COUNT(*) INTO v_total_novedades
    FROM recursos r
    INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
    INNER JOIN estados_fisicos ef ON ef.id_estado_fisico = r.id_estado_fisico
    WHERE (p_id_custodio_responsable IS NULL OR p_id_custodio_responsable <= 0 OR r.id_custodio = p_id_custodio_responsable)
      AND (eo.codigo IN ('EN_REPARACION', 'DADO_DE_BAJA') OR ef.codigo IN ('DESGASTE', 'DANADO'));

    SET p_codigo_auditoria = CONCAT('AUD-', DATE_FORMAT(NOW(), '%Y%m%d-%H%i%s'));

    INSERT INTO auditorias_inventario (
        codigo_auditoria, fecha_auditoria, auditor_nombre, origen_comision,
        id_custodio_responsable, total_recursos_verificados, total_con_novedades, observaciones
    ) VALUES (
        p_codigo_auditoria,
        NOW(),
        TRIM(p_auditor_nombre),
        TRIM(p_origen_comision),
        IF(p_id_custodio_responsable IS NULL OR p_id_custodio_responsable <= 0, NULL, p_id_custodio_responsable),
        v_total_verificados,
        v_total_novedades,
        NULLIF(TRIM(p_observaciones), '')
    );

    SET p_id_auditoria = LAST_INSERT_ID();
    SET p_codigo_auditoria = CONCAT('AUD-', DATE_FORMAT(NOW(), '%Y%m%d'), '-', LPAD(p_id_auditoria, 4, '0'));
    UPDATE auditorias_inventario SET codigo_auditoria = p_codigo_auditoria WHERE id_auditoria = p_id_auditoria;

    INSERT INTO detalle_auditoria_inventario (
        id_auditoria, id_recurso, id_estado_fisico_verificado, id_estado_operativo_verificado,
        ubicacion_verificada, con_novedad, observacion_hallazgo
    )
    SELECT
        p_id_auditoria,
        r.id_recurso,
        r.id_estado_fisico,
        r.id_estado_operativo,
        ub.nombre_ubicacion,
        IF(eo.codigo IN ('EN_REPARACION', 'DADO_DE_BAJA') OR ef.codigo IN ('DESGASTE', 'DANADO'), 1, 0),
        IF(eo.codigo IN ('EN_REPARACION', 'DADO_DE_BAJA') OR ef.codigo IN ('DESGASTE', 'DANADO'),
           IFNULL(r.observaciones_fisicas, 'Con novedad de mantenimiento o desgaste'),
           'Verificado conforme en inventario')
    FROM recursos r
    INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
    INNER JOIN estados_fisicos ef ON ef.id_estado_fisico = r.id_estado_fisico
    LEFT JOIN ubicaciones_fisicas ub ON ub.id_ubicacion = r.id_ubicacion
    WHERE p_id_custodio_responsable IS NULL OR p_id_custodio_responsable <= 0 OR r.id_custodio = p_id_custodio_responsable;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_auth_obtener_custodio` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_auth_obtener_custodio`(
    IN p_usuario_login VARCHAR(60)
)
BEGIN
    SELECT
        c.id_custodio,
        c.codigo_empleado,
        c.nombre_completo,
        c.cargo,
        a.nombre_area AS area_asignada,
        c.correo,
        c.usuario_login,
        c.password_hash,
        c.password_salt,
        rs.codigo_rol AS rol,
        c.activo
    FROM custodios c
    INNER JOIN areas_laboratorio a ON a.id_area = c.id_area
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.usuario_login = TRIM(p_usuario_login)
    LIMIT 1;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_carreras_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_carreras_listar`()
BEGIN
    SELECT id_carrera, codigo_carrera, nombre, es_carrera_sistemas, activo
    FROM carreras
    WHERE activo = 1
    ORDER BY es_carrera_sistemas DESC, nombre ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_categorias_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_categorias_listar`()
BEGIN
    SELECT id_categoria, nombre, descripcion, activo
    FROM categorias_recurso
    WHERE activo = 1
    ORDER BY nombre ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_custodios_guardar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_custodios_guardar`(
    IN p_id_custodio INT,
    IN p_codigo_empleado VARCHAR(30),
    IN p_nombre_completo VARCHAR(120),
    IN p_cargo VARCHAR(100),
    IN p_area_asignada VARCHAR(120),
    IN p_correo VARCHAR(120),
    IN p_usuario_login VARCHAR(60),
    IN p_password_hash CHAR(64),
    IN p_password_salt CHAR(32),
    IN p_rol VARCHAR(30),
    IN p_activo TINYINT,
    OUT p_id_resultado INT
)
BEGIN
    DECLARE v_id_rol INT;
    DECLARE v_id_area INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT id_rol INTO v_id_rol
    FROM roles_sistema
    WHERE codigo_rol = TRIM(p_rol)
    LIMIT 1;

    IF v_id_rol IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El rol especificado no existe en el catálogo del sistema.';
    END IF;

    SELECT id_area INTO v_id_area
    FROM areas_laboratorio
    WHERE LOWER(nombre_area) = LOWER(TRIM(p_area_asignada))
    LIMIT 1;

    IF v_id_area IS NULL THEN
        INSERT INTO areas_laboratorio (codigo_area, nombre_area, edificio, descripcion, activo)
        VALUES (
            CONCAT('AR-', DATE_FORMAT(NOW(), '%H%i%s'), '-', FLOOR(100 + RAND() * 899)),
            TRIM(p_area_asignada),
            'Campus UNAH Choluteca',
            'Área registrada automáticamente desde gestión de custodios',
            1
        );
        SET v_id_area = LAST_INSERT_ID();
    END IF;

    IF p_id_custodio IS NULL OR p_id_custodio <= 0 THEN
        IF p_password_hash IS NULL OR CHAR_LENGTH(TRIM(p_password_hash)) <> 64 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Debe proporcionar una contraseña válida para el nuevo custodio.';
        END IF;

        INSERT INTO custodios (
            codigo_empleado, nombre_completo, cargo, id_area, id_rol, correo,
            usuario_login, password_hash, password_salt, activo
        ) VALUES (
            TRIM(p_codigo_empleado), TRIM(p_nombre_completo), TRIM(p_cargo), v_id_area, v_id_rol,
            NULLIF(TRIM(p_correo), ''), TRIM(p_usuario_login), p_password_hash, p_password_salt, IFNULL(p_activo, 1)
        );
        SET p_id_resultado = LAST_INSERT_ID();
    ELSE
        UPDATE custodios
        SET
            codigo_empleado = TRIM(p_codigo_empleado),
            nombre_completo = TRIM(p_nombre_completo),
            cargo = TRIM(p_cargo),
            id_area = v_id_area,
            id_rol = v_id_rol,
            correo = NULLIF(TRIM(p_correo), ''),
            usuario_login = TRIM(p_usuario_login),
            password_hash = IF(p_password_hash IS NOT NULL AND CHAR_LENGTH(TRIM(p_password_hash)) = 64, p_password_hash, password_hash),
            password_salt = IF(p_password_salt IS NOT NULL AND CHAR_LENGTH(TRIM(p_password_salt)) > 0, p_password_salt, password_salt),
            activo = IFNULL(p_activo, 1)
        WHERE id_custodio = p_id_custodio;

        IF ROW_COUNT() = 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se encontró el custodio indicado para actualizar.';
        END IF;
        SET p_id_resultado = p_id_custodio;
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_custodios_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_custodios_listar`()
BEGIN
    SELECT
        c.id_custodio,
        c.codigo_empleado,
        c.nombre_completo,
        c.cargo,
        a.nombre_area AS area_asignada,
        c.correo,
        c.usuario_login,
        rs.codigo_rol AS rol,
        c.activo
    FROM custodios c
    INNER JOIN areas_laboratorio a ON a.id_area = c.id_area
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    ORDER BY
        CASE rs.codigo_rol
            WHEN 'JEFE_LABORATORIO' THEN 1
            WHEN 'CUSTODIO' THEN 2
            ELSE 3
        END,
        c.nombre_completo ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_dashboard_resumen` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_dashboard_resumen`(
    IN p_id_custodio INT
)
BEGIN
    UPDATE prestamos
    SET estado_prestamo = 'VENCIDO'
    WHERE estado_prestamo = 'ACTIVO'
      AND fecha_hora_limite < NOW();

    SELECT
        (SELECT COUNT(*) FROM recursos r INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo WHERE eo.codigo = 'DISPONIBLE' AND r.activo = 1 AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR r.id_custodio = p_id_custodio)) AS recursos_disponibles,
        (SELECT COUNT(*) FROM recursos r INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo WHERE eo.codigo = 'PRESTADO' AND r.activo = 1 AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR r.id_custodio = p_id_custodio)) AS recursos_prestados,
        (SELECT COUNT(*) FROM recursos r INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo WHERE eo.codigo = 'EN_REPARACION' AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR r.id_custodio = p_id_custodio)) AS recursos_reparacion,
        (SELECT COUNT(*) FROM prestamos p WHERE p.estado_prestamo = 'ACTIVO' AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR p.id_custodio_autoriza = p_id_custodio)) AS prestamos_activos,
        (SELECT COUNT(*) FROM prestamos p WHERE p.estado_prestamo = 'VENCIDO' AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR p.id_custodio_autoriza = p_id_custodio)) AS prestamos_vencidos,
        (SELECT COUNT(*) FROM incidencias i INNER JOIN recursos r ON r.id_recurso = i.id_recurso WHERE i.estado_incidencia <> 'RESUELTA' AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR r.id_custodio = p_id_custodio)) AS incidencias_abiertas;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_incidencias_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_incidencias_listar`(
    IN p_estado_incidencia VARCHAR(30),
    IN p_tipo_incidencia VARCHAR(30),
    IN p_id_custodio INT
)
BEGIN
    SELECT
        id_incidencia,
        id_prestamo,
        codigo_prestamo,
        id_detalle_prestamo,
        id_recurso,
        numero_inventario,
        recurso_nombre,
        id_custodio_recurso,
        id_responsable_usuario,
        responsable_identificador,
        responsable_nombre,
        responsable_tipo,
        responsable_correo,
        id_custodio_registra,
        custodio_registra_nombre,
        tipo_incidencia,
        severidad,
        descripcion,
        accion_inventario,
        resolucion_requerida,
        monto_estimado,
        estado_incidencia,
        fecha_reporte,
        fecha_resolucion,
        observaciones_resolucion
    FROM vw_incidencias_detalle
    WHERE
        (p_estado_incidencia IS NULL OR TRIM(p_estado_incidencia) = '' OR p_estado_incidencia = 'TODOS' OR estado_incidencia = p_estado_incidencia)
        AND (p_tipo_incidencia IS NULL OR TRIM(p_tipo_incidencia) = '' OR p_tipo_incidencia = 'TODOS' OR tipo_incidencia = p_tipo_incidencia)
        AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR id_custodio_recurso = p_id_custodio OR id_custodio_registra = p_id_custodio)
    ORDER BY
        CASE estado_incidencia
            WHEN 'ABIERTA' THEN 1
            WHEN 'EN_SEGUIMIENTO' THEN 2
            ELSE 3
        END,
        fecha_reporte DESC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_incidencia_registrar_manual` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_incidencia_registrar_manual`(
    IN p_id_recurso INT,
    IN p_id_responsable_usuario INT,
    IN p_id_custodio_registra INT,
    IN p_tipo_incidencia VARCHAR(30),
    IN p_severidad VARCHAR(20),
    IN p_descripcion VARCHAR(500),
    IN p_accion_inventario VARCHAR(30),
    IN p_resolucion_requerida VARCHAR(30),
    IN p_monto_estimado DECIMAL(10, 2),
    OUT p_id_incidencia INT
)
BEGIN
    DECLARE v_rol VARCHAR(30);
    DECLARE v_rec_custodio INT;
    DECLARE v_id_op_ant INT;
    DECLARE v_id_fis_ant INT;
    DECLARE v_id_op_nvo INT;
    DECLARE v_id_fis_nvo INT;
    DECLARE v_id_tipo_incidencia INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_registra AND c.activo = 1;

    SELECT id_custodio, id_estado_operativo, id_estado_fisico
    INTO v_rec_custodio, v_id_op_ant, v_id_fis_ant
    FROM recursos WHERE id_recurso = p_id_recurso FOR UPDATE;

    IF v_rec_custodio IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Recurso no encontrado.';
    END IF;

    IF v_rol IS NULL OR v_rol = 'AUDITOR' OR (v_rol = 'CUSTODIO' AND v_rec_custodio <> p_id_custodio_registra) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene autorización para registrar incidencias sobre este recurso.';
    END IF;

    SELECT id_tipo_incidencia INTO v_id_tipo_incidencia
    FROM tipos_incidencia
    WHERE codigo = TRIM(p_tipo_incidencia)
    LIMIT 1;

    IF v_id_tipo_incidencia IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tipo de incidencia no válido.';
    END IF;

    INSERT INTO incidencias (
        id_prestamo, id_detalle_prestamo, id_recurso, id_responsable_usuario, id_custodio_registra,
        id_tipo_incidencia, severidad, descripcion, accion_inventario, resolucion_requerida,
        monto_estimado, estado_incidencia, fecha_reporte
    ) VALUES (
        NULL,
        NULL,
        p_id_recurso,
        IF(p_id_responsable_usuario IS NULL OR p_id_responsable_usuario <= 0, NULL, p_id_responsable_usuario),
        p_id_custodio_registra,
        v_id_tipo_incidencia,
        p_severidad,
        TRIM(p_descripcion),
        IFNULL(NULLIF(TRIM(p_accion_inventario), ''), 'NINGUNA'),
        IFNULL(NULLIF(TRIM(p_resolucion_requerida), ''), 'NINGUNA'),
        p_monto_estimado,
        'ABIERTA',
        NOW()
    );

    SET p_id_incidencia = LAST_INSERT_ID();

    INSERT INTO seguimiento_incidencias (
        id_incidencia, id_custodio, estado_anterior, estado_nuevo, comentario, monto_registrado
    ) VALUES (
        p_id_incidencia, p_id_custodio_registra, NULL, 'ABIERTA', TRIM(p_descripcion), p_monto_estimado
    );

    IF p_accion_inventario IN ('ENVIAR_REPARACION', 'DAR_DE_BAJA') THEN
        SELECT id_estado_operativo INTO v_id_op_nvo
        FROM estados_operativos
        WHERE codigo = IF(p_accion_inventario = 'DAR_DE_BAJA', 'DADO_DE_BAJA', 'EN_REPARACION')
        LIMIT 1;

        IF p_accion_inventario = 'DAR_DE_BAJA' THEN
            SELECT id_estado_fisico INTO v_id_fis_nvo FROM estados_fisicos WHERE codigo = 'DANADO' LIMIT 1;
        ELSE
            SET v_id_fis_nvo = v_id_fis_ant;
        END IF;

        UPDATE recursos
        SET
            id_estado_operativo = v_id_op_nvo,
            id_estado_fisico = v_id_fis_nvo,
            cantidad_disponible = 0,
            activo = IF(p_accion_inventario = 'DAR_DE_BAJA', 0, 1)
        WHERE id_recurso = p_id_recurso;

        INSERT INTO historial_estado_recurso (
            id_recurso, id_estado_operativo_anterior, id_estado_operativo_nuevo,
            id_estado_fisico_anterior, id_estado_fisico_nuevo, motivo, id_custodio, fecha_cambio
        ) VALUES (
            p_id_recurso, v_id_op_ant, v_id_op_nvo, v_id_fis_ant, v_id_fis_nvo,
            CONCAT('Incidencia #', p_id_incidencia, ': ', LEFT(TRIM(p_descripcion), 200)),
            p_id_custodio_registra, NOW()
        );

        IF p_accion_inventario = 'ENVIAR_REPARACION' THEN
            INSERT INTO mantenimientos_recurso (
                id_recurso, id_incidencia, id_custodio_responsable,
                tipo_mantenimiento, estado_mantenimiento, fecha_ingreso, diagnostico, costo_reparacion
            ) VALUES (
                p_id_recurso, p_id_incidencia, p_id_custodio_registra,
                'CORRECTIVO', 'EN_PROCESO', NOW(), LEFT(TRIM(p_descripcion), 500), p_monto_estimado
            );
        END IF;
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_incidencia_resolver` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_incidencia_resolver`(
    IN p_id_incidencia INT,
    IN p_id_custodio_resuelve INT,
    IN p_nuevo_estado VARCHAR(30),
    IN p_resolucion_requerida VARCHAR(30),
    IN p_monto_estimado DECIMAL(10, 2),
    IN p_observaciones_resolucion VARCHAR(500),
    IN p_restaurar_recurso_disponible TINYINT
)
BEGIN
    DECLARE v_rol VARCHAR(30);
    DECLARE v_id_recurso INT;
    DECLARE v_rec_custodio INT;
    DECLARE v_estado_inc_ant VARCHAR(30);
    DECLARE v_id_op_ant INT;
    DECLARE v_op_ant_cod VARCHAR(30);
    DECLARE v_id_fis_ant INT;
    DECLARE v_id_op_disp INT;
    DECLARE v_id_fis_bueno INT;
    DECLARE v_rec_total INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_resuelve AND c.activo = 1;

    SELECT i.id_recurso, i.estado_incidencia, r.id_custodio, r.id_estado_operativo, eo.codigo, r.id_estado_fisico, r.cantidad_total
    INTO v_id_recurso, v_estado_inc_ant, v_rec_custodio, v_id_op_ant, v_op_ant_cod, v_id_fis_ant, v_rec_total
    FROM incidencias i
    INNER JOIN recursos r ON r.id_recurso = i.id_recurso
    INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
    WHERE i.id_incidencia = p_id_incidencia
    FOR UPDATE;

    IF v_id_recurso IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Incidencia no encontrada.';
    END IF;

    IF v_rol IS NULL OR v_rol = 'AUDITOR' OR (v_rol = 'CUSTODIO' AND v_rec_custodio <> p_id_custodio_resuelve) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene autorización para resolver incidencias de este recurso.';
    END IF;

    UPDATE incidencias
    SET
        estado_incidencia = p_nuevo_estado,
        resolucion_requerida = IFNULL(NULLIF(TRIM(p_resolucion_requerida), ''), resolucion_requerida),
        monto_estimado = p_monto_estimado,
        observaciones_resolucion = NULLIF(TRIM(p_observaciones_resolucion), ''),
        fecha_resolucion = IF(p_nuevo_estado = 'RESUELTA', NOW(), NULL)
    WHERE id_incidencia = p_id_incidencia;

    INSERT INTO seguimiento_incidencias (
        id_incidencia, id_custodio, estado_anterior, estado_nuevo, comentario, monto_registrado
    ) VALUES (
        p_id_incidencia,
        p_id_custodio_resuelve,
        v_estado_inc_ant,
        p_nuevo_estado,
        IFNULL(NULLIF(TRIM(p_observaciones_resolucion), ''), CONCAT('Actualización de incidencia a estado ', p_nuevo_estado)),
        p_monto_estimado
    );

    IF IFNULL(p_restaurar_recurso_disponible, 0) = 1 AND v_op_ant_cod = 'EN_REPARACION' THEN
        SELECT id_estado_operativo INTO v_id_op_disp FROM estados_operativos WHERE codigo = 'DISPONIBLE' LIMIT 1;
        SELECT id_estado_fisico INTO v_id_fis_bueno FROM estados_fisicos WHERE codigo = 'BUENO' LIMIT 1;

        UPDATE recursos
        SET
            id_estado_operativo = v_id_op_disp,
            id_estado_fisico = v_id_fis_bueno,
            cantidad_disponible = v_rec_total,
            activo = 1
        WHERE id_recurso = v_id_recurso;

        UPDATE mantenimientos_recurso
        SET
            estado_mantenimiento = 'COMPLETADO',
            fecha_egreso = NOW(),
            trabajo_realizado = IFNULL(NULLIF(TRIM(p_observaciones_resolucion), ''), 'Mantenimiento completado y recurso habilitado'),
            costo_reparacion = IFNULL(p_monto_estimado, costo_reparacion)
        WHERE id_recurso = v_id_recurso
          AND estado_mantenimiento = 'EN_PROCESO';

        INSERT INTO historial_estado_recurso (
            id_recurso, id_estado_operativo_anterior, id_estado_operativo_nuevo,
            id_estado_fisico_anterior, id_estado_fisico_nuevo, motivo, id_custodio, fecha_cambio
        ) VALUES (
            v_id_recurso, v_id_op_ant, v_id_op_disp, v_id_fis_ant, v_id_fis_bueno,
            CONCAT('Recurso reparado y reincorporado al resolver incidencia #', p_id_incidencia),
            p_id_custodio_resuelve, NOW()
        );
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_kit_componentes_agregar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_kit_componentes_agregar`(
    IN p_id_recurso INT,
    IN p_nombre_componente VARCHAR(120),
    IN p_cantidad_incluida INT,
    IN p_observaciones VARCHAR(255),
    IN p_id_custodio_ejecuta INT,
    OUT p_id_componente INT
)
BEGIN
    DECLARE v_rol_ejecuta VARCHAR(30);
    DECLARE v_custodio_recurso INT;
    DECLARE v_id_accesorio INT DEFAULT NULL;
    DECLARE v_comp_existente INT DEFAULT NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol_ejecuta
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_ejecuta AND c.activo = 1;

    SELECT id_custodio INTO v_custodio_recurso FROM recursos WHERE id_recurso = p_id_recurso;

    IF v_custodio_recurso IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Recurso/Kit no encontrado.';
    END IF;

    IF v_rol_ejecuta IS NULL OR v_rol_ejecuta = 'AUDITOR' OR (v_rol_ejecuta = 'CUSTODIO' AND v_custodio_recurso <> p_id_custodio_ejecuta) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene autorización para editar componentes de este recurso.';
    END IF;

    UPDATE recursos SET es_kit = 1 WHERE id_recurso = p_id_recurso AND es_kit = 0;

    SELECT id_accesorio INTO v_id_accesorio
    FROM catalogo_accesorios
    WHERE LOWER(nombre) = LOWER(TRIM(p_nombre_componente))
    LIMIT 1;

    IF v_id_accesorio IS NULL THEN
        INSERT INTO catalogo_accesorios (nombre, tipo_accesorio, es_consumible, activo)
        VALUES (TRIM(p_nombre_componente), 'Herramienta / Accesorio de Kit', 0, 1);
        SET v_id_accesorio = LAST_INSERT_ID();
    END IF;

    SELECT id_componente INTO v_comp_existente
    FROM kit_componentes
    WHERE id_recurso = p_id_recurso AND id_accesorio = v_id_accesorio
    LIMIT 1;

    IF v_comp_existente IS NOT NULL THEN
        UPDATE kit_componentes
        SET
            cantidad_incluida = cantidad_incluida + GREATEST(1, IFNULL(p_cantidad_incluida, 1)),
            observaciones = IFNULL(NULLIF(TRIM(p_observaciones), ''), observaciones)
        WHERE id_componente = v_comp_existente;
        SET p_id_componente = v_comp_existente;
    ELSE
        INSERT INTO kit_componentes (id_recurso, id_accesorio, cantidad_incluida, observaciones)
        VALUES (p_id_recurso, v_id_accesorio, GREATEST(1, IFNULL(p_cantidad_incluida, 1)), NULLIF(TRIM(p_observaciones), ''));
        SET p_id_componente = LAST_INSERT_ID();
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_kit_componentes_eliminar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_kit_componentes_eliminar`(
    IN p_id_componente INT,
    IN p_id_custodio_ejecuta INT
)
BEGIN
    DECLARE v_rol_ejecuta VARCHAR(30);
    DECLARE v_custodio_recurso INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol_ejecuta
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_ejecuta AND c.activo = 1;

    SELECT r.id_custodio INTO v_custodio_recurso
    FROM kit_componentes kc
    INNER JOIN recursos r ON r.id_recurso = kc.id_recurso
    WHERE kc.id_componente = p_id_componente;

    IF v_custodio_recurso IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Componente de kit no encontrado.';
    END IF;

    IF v_rol_ejecuta IS NULL OR v_rol_ejecuta = 'AUDITOR' OR (v_rol_ejecuta = 'CUSTODIO' AND v_custodio_recurso <> p_id_custodio_ejecuta) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene autorización para eliminar componentes de este kit.';
    END IF;

    DELETE FROM kit_componentes WHERE id_componente = p_id_componente;
    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_kit_componentes_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_kit_componentes_listar`(
    IN p_id_recurso INT
)
BEGIN
    SELECT
        kc.id_componente,
        kc.id_recurso,
        ca.nombre AS nombre_componente,
        kc.cantidad_incluida,
        kc.observaciones
    FROM kit_componentes kc
    INNER JOIN catalogo_accesorios ca ON ca.id_accesorio = kc.id_accesorio
    WHERE kc.id_recurso = p_id_recurso
    ORDER BY ca.nombre ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_prestamos_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_prestamos_listar`(
    IN p_filtro VARCHAR(120),
    IN p_estado_prestamo VARCHAR(30),
    IN p_id_custodio INT
)
BEGIN
    DECLARE v_like VARCHAR(130);
    SET v_like = CONCAT('%', IFNULL(TRIM(p_filtro), ''), '%');

    UPDATE prestamos
    SET estado_prestamo = 'VENCIDO'
    WHERE estado_prestamo = 'ACTIVO'
      AND fecha_hora_limite < NOW();

    SELECT
        p.id_prestamo,
        p.codigo_prestamo,
        p.id_solicitante,
        sol.tipo_usuario AS solicitante_tipo,
        sol.identificador_institucional AS solicitante_identificador,
        sol.nombre_completo AS solicitante_nombre,
        sol.correo AS solicitante_correo,
        IFNULL(car.nombre, 'Docente / Planta') AS solicitante_carrera,
        p.id_docente_responsable,
        doc.nombre_completo AS docente_responsable_nombre,
        doc.correo AS docente_responsable_correo,
        p.id_custodio_autoriza,
        cus.nombre_completo AS custodio_autoriza_nombre,
        p.fecha_hora_salida,
        p.fecha_hora_limite,
        p.fecha_hora_devolucion_real,
        p.es_excepcion_multidia,
        p.justificacion_excepcion,
        p.proposito,
        p.estado_prestamo,
        p.observaciones_generales,
        (SELECT COUNT(*) FROM detalle_prestamo dp WHERE dp.id_prestamo = p.id_prestamo) AS total_items,
        (SELECT COUNT(*) FROM detalle_prestamo dp WHERE dp.id_prestamo = p.id_prestamo AND dp.devuelto = 0) AS items_pendientes
    FROM prestamos p
    INNER JOIN usuarios_solicitantes sol ON sol.id_usuario = p.id_solicitante
    LEFT JOIN carreras car ON car.id_carrera = sol.id_carrera
    LEFT JOIN usuarios_solicitantes doc ON doc.id_usuario = p.id_docente_responsable
    INNER JOIN custodios cus ON cus.id_custodio = p.id_custodio_autoriza
    WHERE
        (p_estado_prestamo IS NULL OR TRIM(p_estado_prestamo) = '' OR p_estado_prestamo = 'TODOS' OR p.estado_prestamo = p_estado_prestamo)
        AND (
            p_id_custodio IS NULL OR p_id_custodio <= 0
            OR p.id_custodio_autoriza = p_id_custodio
            OR EXISTS (
                SELECT 1 FROM detalle_prestamo dp2
                INNER JOIN recursos r2 ON r2.id_recurso = dp2.id_recurso
                WHERE dp2.id_prestamo = p.id_prestamo AND r2.id_custodio = p_id_custodio
            )
        )
        AND (
            IFNULL(TRIM(p_filtro), '') = ''
            OR p.codigo_prestamo LIKE v_like
            OR sol.nombre_completo LIKE v_like
            OR sol.identificador_institucional LIKE v_like
            OR p.proposito LIKE v_like
            OR IFNULL(doc.nombre_completo, '') LIKE v_like
        )
    ORDER BY
        CASE p.estado_prestamo
            WHEN 'VENCIDO' THEN 1
            WHEN 'ACTIVO' THEN 2
            ELSE 3
        END,
        p.fecha_hora_salida DESC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_prestamo_detalle_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_prestamo_detalle_listar`(
    IN p_id_prestamo INT
)
BEGIN
    SELECT
        dp.id_detalle,
        dp.id_prestamo,
        dp.id_recurso,
        r.numero_inventario,
        r.nombre AS recurso_nombre,
        cat.nombre AS categoria_nombre,
        r.id_custodio AS id_custodio_recurso,
        cus.nombre_completo AS custodio_recurso_nombre,
        dp.cantidad_prestada,
        dp.cantidad_devuelta,
        ef_ent.codigo AS estado_fisico_entrega,
        dp.accesorios_verificados_entrega,
        dp.observaciones_entrega,
        ef_dev.codigo AS estado_fisico_devolucion,
        dp.accesorios_verificados_devolucion,
        dp.observaciones_devolucion,
        dp.devuelto,
        dp.fecha_devolucion_item
    FROM detalle_prestamo dp
    INNER JOIN estados_fisicos ef_ent ON ef_ent.id_estado_fisico = dp.id_estado_fisico_entrega
    LEFT JOIN estados_fisicos ef_dev ON ef_dev.id_estado_fisico = dp.id_estado_fisico_devolucion
    INNER JOIN recursos r ON r.id_recurso = dp.id_recurso
    INNER JOIN categorias_recurso cat ON cat.id_categoria = r.id_categoria
    INNER JOIN custodios cus ON cus.id_custodio = r.id_custodio
    WHERE dp.id_prestamo = p_id_prestamo
    ORDER BY dp.id_detalle ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_prestamo_devolver_item` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_prestamo_devolver_item`(
    IN p_id_detalle INT,
    IN p_id_custodio_recibe INT,
    IN p_cantidad_devuelta INT,
    IN p_estado_fisico_devolucion VARCHAR(20),
    IN p_accesorios_verificados TINYINT,
    IN p_observaciones_devolucion VARCHAR(500),
    IN p_registrar_incidencia TINYINT,
    IN p_tipo_incidencia VARCHAR(30),
    IN p_severidad VARCHAR(20),
    IN p_descripcion_incidencia VARCHAR(500),
    IN p_accion_inventario VARCHAR(30),
    IN p_resolucion_requerida VARCHAR(30),
    IN p_monto_estimado DECIMAL(10, 2)
)
BEGIN
    DECLARE v_rol_custodio VARCHAR(30);
    DECLARE v_id_prestamo INT;
    DECLARE v_id_recurso INT;
    DECLARE v_cant_prestada INT;
    DECLARE v_ya_devuelto TINYINT;
    DECLARE v_fecha_limite DATETIME;
    DECLARE v_id_solicitante INT;
    DECLARE v_id_docente_resp INT;
    DECLARE v_id_responsable_final INT;

    DECLARE v_rec_custodio INT;
    DECLARE v_rec_total INT;
    DECLARE v_rec_disp INT;
    DECLARE v_id_op_ant INT;
    DECLARE v_id_fis_ant INT;

    DECLARE v_id_fis_dev INT;
    DECLARE v_id_tipo_retraso INT;
    DECLARE v_id_tipo_rep INT;
    DECLARE v_id_incidencia_nueva INT;

    DECLARE v_nueva_disp INT;
    DECLARE v_nuevo_total INT;
    DECLARE v_nuevo_op_cod VARCHAR(30);
    DECLARE v_id_nuevo_op INT;
    DECLARE v_id_nuevo_fis INT;
    DECLARE v_nuevo_activo TINYINT DEFAULT 1;
    DECLARE v_pendientes INT DEFAULT 0;
    DECLARE v_total_incidencias_prestamo INT DEFAULT 0;
    DECLARE v_retraso_min INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol_custodio
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_recibe AND c.activo = 1;

    IF v_rol_custodio IS NULL OR v_rol_custodio = 'AUDITOR' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene permisos para recibir devoluciones.';
    END IF;

    SELECT
        dp.id_prestamo, dp.id_recurso, dp.cantidad_prestada, dp.devuelto,
        p.fecha_hora_limite, p.id_solicitante, p.id_docente_responsable
    INTO
        v_id_prestamo, v_id_recurso, v_cant_prestada, v_ya_devuelto,
        v_fecha_limite, v_id_solicitante, v_id_docente_resp
    FROM detalle_prestamo dp
    INNER JOIN prestamos p ON p.id_prestamo = dp.id_prestamo
    WHERE dp.id_detalle = p_id_detalle
    FOR UPDATE;

    IF v_id_prestamo IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Detalle de préstamo no encontrado.';
    END IF;

    IF v_ya_devuelto = 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Este ítem ya fue devuelto previamente.';
    END IF;

    SELECT id_custodio, cantidad_total, cantidad_disponible, id_estado_operativo, id_estado_fisico
    INTO v_rec_custodio, v_rec_total, v_rec_disp, v_id_op_ant, v_id_fis_ant
    FROM recursos
    WHERE id_recurso = v_id_recurso
    FOR UPDATE;

    IF v_rol_custodio = 'CUSTODIO' AND v_rec_custodio <> p_id_custodio_recibe THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Acceso denegado: solo el custodio responsable del recurso o Jefatura puede validar su devolución.';
    END IF;

    IF p_cantidad_devuelta IS NULL OR p_cantidad_devuelta < 0 OR p_cantidad_devuelta > v_cant_prestada THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad devuelta debe estar entre 0 y la cantidad prestada.';
    END IF;

    SELECT id_estado_fisico INTO v_id_fis_dev
    FROM estados_fisicos
    WHERE codigo = TRIM(p_estado_fisico_devolucion)
    LIMIT 1;

    IF v_id_fis_dev IS NULL THEN
        SET v_id_fis_dev = v_id_fis_ant;
    END IF;

    SET v_id_responsable_final = v_id_solicitante;

    UPDATE detalle_prestamo
    SET
        cantidad_devuelta = p_cantidad_devuelta,
        id_estado_fisico_devolucion = v_id_fis_dev,
        accesorios_verificados_devolucion = IFNULL(p_accesorios_verificados, 1),
        observaciones_devolucion = NULLIF(TRIM(p_observaciones_devolucion), ''),
        devuelto = 1,
        fecha_devolucion_item = NOW()
    WHERE id_detalle = p_id_detalle;

    SET v_retraso_min = TIMESTAMPDIFF(MINUTE, v_fecha_limite, NOW());
    IF v_retraso_min > 0 THEN
        SELECT id_tipo_incidencia INTO v_id_tipo_retraso
        FROM tipos_incidencia
        WHERE codigo = 'RETRASO_DEVOLUCION'
        LIMIT 1;

        INSERT INTO incidencias (
            id_prestamo, id_detalle_prestamo, id_recurso, id_responsable_usuario, id_custodio_registra,
            id_tipo_incidencia, severidad, descripcion, accion_inventario, resolucion_requerida,
            estado_incidencia, fecha_reporte
        ) VALUES (
            v_id_prestamo, p_id_detalle, v_id_recurso, v_id_responsable_final, p_id_custodio_recibe,
            v_id_tipo_retraso,
            IF(v_retraso_min > 180, 'MODERADA', 'LEVE'),
            CONCAT('Devolución fuera de horario límite con ', v_retraso_min, ' minuto(s) de retraso.'),
            'NINGUNA',
            'NINGUNA',
            'RESUELTA',
            NOW()
        );
        SET v_id_incidencia_nueva = LAST_INSERT_ID();
        INSERT INTO seguimiento_incidencias (
            id_incidencia, id_custodio, estado_anterior, estado_nuevo, comentario
        ) VALUES (
            v_id_incidencia_nueva, p_id_custodio_recibe, NULL, 'RESUELTA',
            CONCAT('Retraso registrado automáticamente al devolver el recurso (', v_retraso_min, ' min).')
        );
    END IF;

    IF IFNULL(p_registrar_incidencia, 0) = 1 THEN
        SELECT id_tipo_incidencia INTO v_id_tipo_rep
        FROM tipos_incidencia
        WHERE codigo = IFNULL(NULLIF(TRIM(p_tipo_incidencia), ''), 'DANO_FISICO')
        LIMIT 1;

        INSERT INTO incidencias (
            id_prestamo, id_detalle_prestamo, id_recurso, id_responsable_usuario, id_custodio_registra,
            id_tipo_incidencia, severidad, descripcion, accion_inventario, resolucion_requerida,
            monto_estimado, estado_incidencia, fecha_reporte
        ) VALUES (
            v_id_prestamo,
            p_id_detalle,
            v_id_recurso,
            v_id_responsable_final,
            p_id_custodio_recibe,
            v_id_tipo_rep,
            IFNULL(NULLIF(TRIM(p_severidad), ''), 'MODERADA'),
            IFNULL(NULLIF(TRIM(p_descripcion_incidencia), ''), 'Novedad detectada durante inspección física de devolución.'),
            IFNULL(NULLIF(TRIM(p_accion_inventario), ''), 'NINGUNA'),
            IFNULL(NULLIF(TRIM(p_resolucion_requerida), ''), 'REPOSICION'),
            p_monto_estimado,
            'ABIERTA',
            NOW()
        );
        SET v_id_incidencia_nueva = LAST_INSERT_ID();
        INSERT INTO seguimiento_incidencias (
            id_incidencia, id_custodio, estado_anterior, estado_nuevo, comentario, monto_registrado
        ) VALUES (
            v_id_incidencia_nueva, p_id_custodio_recibe, NULL, 'ABIERTA',
            IFNULL(NULLIF(TRIM(p_descripcion_incidencia), ''), 'Incidencia reportada en devolución física'),
            p_monto_estimado
        );
    END IF;

    SET v_nuevo_total = v_rec_total;
    SET v_nueva_disp = LEAST(v_rec_total, v_rec_disp + p_cantidad_devuelta);
    SET v_nuevo_op_cod = IF(v_nueva_disp > 0, 'DISPONIBLE', 'PRESTADO');
    SET v_id_nuevo_fis = v_id_fis_dev;

    IF IFNULL(p_registrar_incidencia, 0) = 1 AND p_accion_inventario = 'ENVIAR_REPARACION' THEN
        IF v_rec_total = 1 THEN
            SET v_nueva_disp = 0;
            SET v_nuevo_op_cod = 'EN_REPARACION';
        ELSE
            SET v_nueva_disp = v_rec_disp;
            IF v_nueva_disp = 0 THEN
                SET v_nuevo_op_cod = 'EN_REPARACION';
            END IF;
        END IF;

        INSERT INTO mantenimientos_recurso (
            id_recurso, id_incidencia, id_custodio_responsable,
            tipo_mantenimiento, estado_mantenimiento, fecha_ingreso, diagnostico, costo_reparacion
        ) VALUES (
            v_id_recurso, v_id_incidencia_nueva, p_id_custodio_recibe,
            'CORRECTIVO', 'EN_PROCESO', NOW(),
            IFNULL(NULLIF(TRIM(p_descripcion_incidencia), ''), 'Daño reportado en devolución de préstamo'),
            p_monto_estimado
        );
    ELSEIF IFNULL(p_registrar_incidencia, 0) = 1 AND p_accion_inventario = 'DAR_DE_BAJA' THEN
        IF v_rec_total = 1 OR (v_rec_total - v_cant_prestada) <= 0 THEN
            SET v_nueva_disp = 0;
            SET v_nuevo_op_cod = 'DADO_DE_BAJA';
            SELECT id_estado_fisico INTO v_id_nuevo_fis FROM estados_fisicos WHERE codigo = 'DANADO' LIMIT 1;
            SET v_nuevo_activo = 0;
        ELSE
            SET v_nuevo_total = GREATEST(1, v_rec_total - (v_cant_prestada - p_cantidad_devuelta));
            SET v_nueva_disp = LEAST(v_nuevo_total, v_rec_disp + p_cantidad_devuelta);
            SET v_nuevo_op_cod = IF(v_nueva_disp > 0, 'DISPONIBLE', 'PRESTADO');
        END IF;
    ELSEIF p_cantidad_devuelta < v_cant_prestada THEN
        IF v_rec_total = 1 AND p_cantidad_devuelta = 0 THEN
            SET v_nueva_disp = 0;
            SET v_nuevo_op_cod = 'DADO_DE_BAJA';
            SET v_nuevo_activo = 0;
        END IF;
    END IF;

    SELECT id_estado_operativo INTO v_id_nuevo_op
    FROM estados_operativos
    WHERE codigo = v_nuevo_op_cod
    LIMIT 1;

    UPDATE recursos
    SET
        cantidad_total = v_nuevo_total,
        cantidad_disponible = v_nueva_disp,
        id_estado_operativo = v_id_nuevo_op,
        id_estado_fisico = v_id_nuevo_fis,
        activo = v_nuevo_activo
    WHERE id_recurso = v_id_recurso;

    IF v_id_op_ant <> v_id_nuevo_op OR v_id_fis_ant <> v_id_nuevo_fis THEN
        INSERT INTO historial_estado_recurso (
            id_recurso, id_estado_operativo_anterior, id_estado_operativo_nuevo,
            id_estado_fisico_anterior, id_estado_fisico_nuevo, motivo, id_custodio, fecha_cambio
        ) VALUES (
            v_id_recurso, v_id_op_ant, v_id_nuevo_op, v_id_fis_ant, v_id_nuevo_fis,
            CONCAT('Devolución de préstamo #', v_id_prestamo, IF(IFNULL(p_registrar_incidencia, 0) = 1, ' (con incidencia)', '')),
            p_id_custodio_recibe, NOW()
        );
    END IF;

    SELECT COUNT(*) INTO v_pendientes
    FROM detalle_prestamo
    WHERE id_prestamo = v_id_prestamo AND devuelto = 0;

    IF v_pendientes = 0 THEN
        SELECT COUNT(*) INTO v_total_incidencias_prestamo
        FROM incidencias
        WHERE id_prestamo = v_id_prestamo;

        UPDATE prestamos
        SET
            estado_prestamo = IF(v_total_incidencias_prestamo > 0, 'DEVUELTO_CON_INCIDENCIA', 'DEVUELTO'),
            fecha_hora_devolucion_real = NOW()
        WHERE id_prestamo = v_id_prestamo;
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_prestamo_registrar_completo` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_prestamo_registrar_completo`(
    IN p_id_solicitante INT,
    IN p_id_docente_responsable INT,
    IN p_id_custodio_autoriza INT,
    IN p_fecha_hora_salida DATETIME,
    IN p_fecha_hora_limite DATETIME,
    IN p_es_excepcion_multidia TINYINT,
    IN p_justificacion_excepcion VARCHAR(300),
    IN p_proposito VARCHAR(255),
    IN p_observaciones VARCHAR(500),
    IN p_permitir_override_bloqueo TINYINT,
    IN p_items_json JSON,
    OUT p_id_prestamo INT,
    OUT p_codigo_prestamo VARCHAR(30)
)
BEGIN
    DECLARE v_rol_custodio VARCHAR(30);
    DECLARE v_puede_operar TINYINT DEFAULT 0;
    DECLARE v_puede_override TINYINT DEFAULT 0;
    DECLARE v_sol_tipo VARCHAR(20);
    DECLARE v_sol_activo TINYINT;
    DECLARE v_es_sistemas TINYINT DEFAULT 0;
    DECLARE v_doc_tipo VARCHAR(20);
    DECLARE v_doc_activo TINYINT;
    DECLARE v_vencidos INT DEFAULT 0;
    DECLARE v_incidencias_abiertas INT DEFAULT 0;
    DECLARE v_horas_duracion INT DEFAULT 0;

    DECLARE v_total_items INT DEFAULT 0;
    DECLARE v_idx INT DEFAULT 0;
    DECLARE v_id_recurso INT;
    DECLARE v_cantidad INT;
    DECLARE v_estado_fis_entrega VARCHAR(20);
    DECLARE v_id_estado_fis_entrega INT;
    DECLARE v_acc_verificados TINYINT;
    DECLARE v_obs_entrega VARCHAR(500);

    DECLARE v_rec_custodio INT;
    DECLARE v_rec_disp INT;
    DECLARE v_rec_op VARCHAR(30);
    DECLARE v_rec_permite TINYINT DEFAULT 0;
    DECLARE v_rec_activo TINYINT;
    DECLARE v_rec_nombre VARCHAR(120);
    DECLARE v_nueva_disp INT;
    DECLARE v_id_op_disponible INT;
    DECLARE v_id_op_prestado INT;
    DECLARE v_msg VARCHAR(300);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    UPDATE prestamos
    SET estado_prestamo = 'VENCIDO'
    WHERE estado_prestamo = 'ACTIVO'
      AND fecha_hora_limite < NOW();

    START TRANSACTION;

    
    SELECT rs.codigo_rol, rs.puede_operar, rs.puede_override_bloqueo
    INTO v_rol_custodio, v_puede_operar, v_puede_override
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_autoriza AND c.activo = 1;

    IF v_rol_custodio IS NULL OR v_puede_operar = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El usuario actual no está autorizado para aprobar entregas de préstamos.';
    END IF;

    
    SELECT u.tipo_usuario, u.activo, IFNULL(c.es_carrera_sistemas, 0)
    INTO v_sol_tipo, v_sol_activo, v_es_sistemas
    FROM usuarios_solicitantes u
    LEFT JOIN carreras c ON c.id_carrera = u.id_carrera
    WHERE u.id_usuario = p_id_solicitante;

    IF v_sol_tipo IS NULL OR v_sol_activo = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El estudiante solicitante no existe o se encuentra inactivo.';
    END IF;

    IF v_sol_tipo <> 'ESTUDIANTE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Los préstamos están habilitados únicamente para estudiantes registrados de la UNAH.';
    END IF;

    
    SELECT COUNT(*) INTO v_vencidos
    FROM prestamos
    WHERE id_solicitante = p_id_solicitante
      AND estado_prestamo = 'VENCIDO';

    SELECT COUNT(*) INTO v_incidencias_abiertas
    FROM incidencias i
    INNER JOIN tipos_incidencia ti ON ti.id_tipo_incidencia = i.id_tipo_incidencia
    WHERE i.id_responsable_usuario = p_id_solicitante
      AND i.estado_incidencia <> 'RESUELTA'
      AND ti.bloquea_prestamos = 1;

    IF (v_vencidos > 0 OR v_incidencias_abiertas > 0) THEN
        IF IFNULL(p_permitir_override_bloqueo, 0) = 0 OR v_puede_override = 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Préstamo bloqueado: solicitante con vencidos o incidencias pendientes (solo Jefatura autoriza excepción).';
        END IF;
    END IF;

    
    IF p_fecha_hora_salida IS NULL OR p_fecha_hora_limite IS NULL OR p_fecha_hora_limite <= p_fecha_hora_salida THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha y hora límite de devolución debe ser posterior a la salida.';
    END IF;

    SET v_horas_duracion = TIMESTAMPDIFF(HOUR, p_fecha_hora_salida, p_fecha_hora_limite);
    IF (v_horas_duracion > 24 OR DATE(p_fecha_hora_limite) > DATE(p_fecha_hora_salida)) AND IFNULL(p_es_excepcion_multidia, 0) = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Un préstamo que supera la jornada diaria debe marcarse como excepción multi-día con justificación.';
    END IF;

    IF IFNULL(p_es_excepcion_multidia, 0) = 1 AND IFNULL(TRIM(p_justificacion_excepcion), '') = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Debe indicar la justificación para la excepción de préstamo de varios días.';
    END IF;

    IF IFNULL(TRIM(p_proposito), '') = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Debe especificar el propósito o práctica académica del préstamo.';
    END IF;

    
    IF p_items_json IS NULL OR NOT JSON_VALID(p_items_json) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La lista de recursos del préstamo no tiene un formato válido.';
    END IF;

    SET v_total_items = JSON_LENGTH(p_items_json);
    IF v_total_items IS NULL OR v_total_items = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Debe agregar al menos un recurso al préstamo.';
    END IF;

    SELECT id_estado_operativo INTO v_id_op_disponible FROM estados_operativos WHERE codigo = 'DISPONIBLE' LIMIT 1;
    SELECT id_estado_operativo INTO v_id_op_prestado FROM estados_operativos WHERE codigo = 'PRESTADO' LIMIT 1;

    
    SET p_codigo_prestamo = CONCAT('PR-', DATE_FORMAT(NOW(), '%Y%m%d-%H%i%s'), '-', LPAD(FLOOR(RAND() * 1000), 3, '0'));

    INSERT INTO prestamos (
        codigo_prestamo, id_solicitante, id_docente_responsable, id_custodio_autoriza,
        fecha_hora_salida, fecha_hora_limite, es_excepcion_multidia, justificacion_excepcion,
        proposito, estado_prestamo, observaciones_generales
    ) VALUES (
        p_codigo_prestamo,
        p_id_solicitante,
        NULL,
        p_id_custodio_autoriza,
        p_fecha_hora_salida,
        p_fecha_hora_limite,
        IFNULL(p_es_excepcion_multidia, 0),
        NULLIF(TRIM(p_justificacion_excepcion), ''),
        TRIM(p_proposito),
        'ACTIVO',
        NULLIF(TRIM(p_observaciones), '')
    );

    SET p_id_prestamo = LAST_INSERT_ID();
    SET p_codigo_prestamo = CONCAT('PR-', DATE_FORMAT(NOW(), '%Y%m%d'), '-', LPAD(p_id_prestamo, 4, '0'));
    UPDATE prestamos SET codigo_prestamo = p_codigo_prestamo WHERE id_prestamo = p_id_prestamo;

    
    SET v_idx = 0;
    WHILE v_idx < v_total_items DO
        SET v_id_recurso = CAST(JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_idx, '].idRecurso'))) AS UNSIGNED);
        SET v_cantidad = CAST(JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_idx, '].cantidad'))) AS UNSIGNED);
        SET v_estado_fis_entrega = JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_idx, '].estadoFisicoEntrega')));
        SET v_acc_verificados = CASE
            WHEN LOWER(JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_idx, '].accesoriosVerificados')))) IN ('true', '1') THEN 1
            ELSE 0
        END;
        SET v_obs_entrega = NULLIF(TRIM(JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_idx, '].observacionesEntrega')))), 'null');

        IF v_id_recurso IS NULL OR v_cantidad IS NULL OR v_cantidad < 1 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cada ítem del préstamo debe indicar recurso y cantidad >= 1.';
        END IF;

        SET v_rec_custodio = NULL;
        SELECT r.id_custodio, r.cantidad_disponible, eo.codigo, eo.permite_prestamo, r.activo, r.nombre
        INTO v_rec_custodio, v_rec_disp, v_rec_op, v_rec_permite, v_rec_activo, v_rec_nombre
        FROM recursos r
        INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
        WHERE r.id_recurso = v_id_recurso
        FOR UPDATE;

        IF v_rec_custodio IS NULL OR v_rec_activo = 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Uno de los recursos seleccionados no existe o fue dado de baja.';
        END IF;

        IF v_rol_custodio = 'CUSTODIO' AND v_rec_custodio <> p_id_custodio_autoriza THEN
            SET v_msg = LEFT(CONCAT('No está autorizado para prestar "', v_rec_nombre, '" porque pertenece a otro custodio.'), 128);
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_msg;
        END IF;

        IF v_rec_permite = 0 OR v_rec_op <> 'DISPONIBLE' OR v_rec_disp < v_cantidad THEN
            SET v_msg = LEFT(CONCAT('Stock insuficiente o no disponible: "', v_rec_nombre, '" (disp: ', v_rec_disp, ').'), 128);
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_msg;
        END IF;

        SELECT id_estado_fisico INTO v_id_estado_fis_entrega
        FROM estados_fisicos
        WHERE codigo = IFNULL(NULLIF(TRIM(v_estado_fis_entrega), ''), 'OPTIMO')
        LIMIT 1;

        IF v_id_estado_fis_entrega IS NULL THEN
            SELECT id_estado_fisico INTO v_id_estado_fis_entrega FROM estados_fisicos WHERE codigo = 'OPTIMO' LIMIT 1;
        END IF;

        INSERT INTO detalle_prestamo (
            id_prestamo, id_recurso, cantidad_prestada, cantidad_devuelta,
            id_estado_fisico_entrega, accesorios_verificados_entrega, observaciones_entrega, devuelto
        ) VALUES (
            p_id_prestamo,
            v_id_recurso,
            v_cantidad,
            0,
            v_id_estado_fis_entrega,
            v_acc_verificados,
            NULLIF(TRIM(v_obs_entrega), ''),
            0
        );

        SET v_nueva_disp = v_rec_disp - v_cantidad;
        UPDATE recursos
        SET
            cantidad_disponible = v_nueva_disp,
            id_estado_operativo = IF(v_nueva_disp = 0, v_id_op_prestado, v_id_op_disponible)
        WHERE id_recurso = v_id_recurso;

        SET v_idx = v_idx + 1;
    END WHILE;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_recursos_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_recursos_actualizar`(
    IN p_id_recurso INT,
    IN p_numero_inventario VARCHAR(50),
    IN p_nombre VARCHAR(120),
    IN p_descripcion VARCHAR(500),
    IN p_id_categoria INT,
    IN p_id_custodio INT,
    IN p_es_kit TINYINT,
    IN p_cantidad_total INT,
    IN p_estado_fisico VARCHAR(20),
    IN p_ubicacion VARCHAR(120),
    IN p_fecha_adquisicion DATE,
    IN p_vida_util_meses INT,
    IN p_observaciones_fisicas VARCHAR(500),
    IN p_imagen_ruta VARCHAR(260),
    IN p_id_custodio_ejecuta INT
)
BEGIN
    DECLARE v_rol_ejecuta VARCHAR(30);
    DECLARE v_custodio_actual INT;
    DECLARE v_id_area_custodio INT;
    DECLARE v_cant_total_actual INT;
    DECLARE v_cant_disp_actual INT;
    DECLARE v_prestados INT;
    DECLARE v_nueva_disp INT;
    DECLARE v_id_op_actual INT;
    DECLARE v_id_fis_actual INT;
    DECLARE v_op_codigo VARCHAR(30);
    DECLARE v_id_fis_nuevo INT;
    DECLARE v_id_ubicacion INT DEFAULT NULL;
    DECLARE v_existe INT DEFAULT 0;
    DECLARE v_id_img_existente INT DEFAULT NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol_ejecuta
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_ejecuta AND c.activo = 1;

    IF v_rol_ejecuta IS NULL OR v_rol_ejecuta = 'AUDITOR' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene permisos para modificar recursos del inventario.';
    END IF;

    SELECT r.id_custodio, r.cantidad_total, r.cantidad_disponible, r.id_estado_operativo, r.id_estado_fisico, eo.codigo
    INTO v_custodio_actual, v_cant_total_actual, v_cant_disp_actual, v_id_op_actual, v_id_fis_actual, v_op_codigo
    FROM recursos r
    INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
    WHERE r.id_recurso = p_id_recurso
    FOR UPDATE;

    IF v_custodio_actual IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Recurso no encontrado.';
    END IF;

    IF v_rol_ejecuta = 'CUSTODIO' AND v_custodio_actual <> p_id_custodio_ejecuta THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Acceso denegado: este recurso pertenece a otro custodio autorizado.';
    END IF;

    SELECT COUNT(*) INTO v_existe
    FROM recursos
    WHERE numero_inventario = TRIM(p_numero_inventario)
      AND id_recurso <> p_id_recurso;

    IF v_existe > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Otro recurso ya posee ese número de inventario.';
    END IF;

    SET v_prestados = v_cant_total_actual - v_cant_disp_actual;
    IF p_cantidad_total < v_prestados THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad total no puede ser menor a las unidades actualmente prestadas o fuera de stock.';
    END IF;

    SET v_nueva_disp = p_cantidad_total - v_prestados;
    IF v_op_codigo IN ('EN_REPARACION', 'DADO_DE_BAJA') THEN
        SET v_nueva_disp = 0;
    END IF;

    SELECT id_estado_fisico INTO v_id_fis_nuevo
    FROM estados_fisicos
    WHERE codigo = TRIM(p_estado_fisico)
    LIMIT 1;

    IF v_id_fis_nuevo IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado físico no válido en catálogo.';
    END IF;

    SELECT id_area INTO v_id_area_custodio
    FROM custodios
    WHERE id_custodio = IF(v_rol_ejecuta = 'JEFE_LABORATORIO', p_id_custodio, v_custodio_actual);

    IF NULLIF(TRIM(p_ubicacion), '') IS NOT NULL THEN
        SELECT id_ubicacion INTO v_id_ubicacion
        FROM ubicaciones_fisicas
        WHERE LOWER(nombre_ubicacion) = LOWER(TRIM(p_ubicacion))
        LIMIT 1;

        IF v_id_ubicacion IS NULL THEN
            INSERT INTO ubicaciones_fisicas (id_area, codigo_ubicacion, nombre_ubicacion, tipo_espacio, activo)
            VALUES (
                v_id_area_custodio,
                CONCAT('UB-', DATE_FORMAT(NOW(), '%H%i%s'), '-', FLOOR(100 + RAND() * 899)),
                TRIM(p_ubicacion),
                'Ubicación registrada en inventario',
                1
            );
            SET v_id_ubicacion = LAST_INSERT_ID();
        END IF;
    END IF;

    UPDATE recursos
    SET
        numero_inventario = TRIM(p_numero_inventario),
        nombre = TRIM(p_nombre),
        descripcion = NULLIF(TRIM(p_descripcion), ''),
        id_categoria = p_id_categoria,
        id_custodio = IF(v_rol_ejecuta = 'JEFE_LABORATORIO', p_id_custodio, v_custodio_actual),
        id_ubicacion = v_id_ubicacion,
        es_kit = IFNULL(p_es_kit, 0),
        cantidad_total = p_cantidad_total,
        cantidad_disponible = v_nueva_disp,
        id_estado_fisico = v_id_fis_nuevo,
        fecha_adquisicion = p_fecha_adquisicion,
        vida_util_meses = p_vida_util_meses,
        observaciones_fisicas = NULLIF(TRIM(p_observaciones_fisicas), '')
    WHERE id_recurso = p_id_recurso;

    UPDATE recurso_imagenes
    SET es_principal = 0
    WHERE id_recurso = p_id_recurso;

    IF NULLIF(TRIM(p_imagen_ruta), '') IS NOT NULL THEN
        SELECT id_imagen INTO v_id_img_existente
        FROM recurso_imagenes
        WHERE id_recurso = p_id_recurso
          AND ruta_archivo = TRIM(p_imagen_ruta)
        ORDER BY id_imagen ASC
        LIMIT 1;

        IF v_id_img_existente IS NOT NULL THEN
            UPDATE recurso_imagenes SET es_principal = 1 WHERE id_imagen = v_id_img_existente;
        ELSE
            INSERT INTO recurso_imagenes (id_recurso, ruta_archivo, titulo, es_principal, orden_visual, id_custodio_subio)
            VALUES (p_id_recurso, TRIM(p_imagen_ruta), TRIM(p_nombre), 1, 1, p_id_custodio_ejecuta);
        END IF;
    END IF;

    IF v_id_fis_actual <> v_id_fis_nuevo THEN
        INSERT INTO historial_estado_recurso (
            id_recurso, id_estado_operativo_anterior, id_estado_operativo_nuevo,
            id_estado_fisico_anterior, id_estado_fisico_nuevo, motivo, id_custodio, fecha_cambio
        ) VALUES (
            p_id_recurso, v_id_op_actual, v_id_op_actual,
            v_id_fis_actual, v_id_fis_nuevo,
            'Actualización de ficha técnica / estado físico del recurso',
            p_id_custodio_ejecuta, NOW()
        );
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_recursos_cambiar_estado` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_recursos_cambiar_estado`(
    IN p_id_recurso INT,
    IN p_nuevo_estado_operativo VARCHAR(30),
    IN p_nuevo_estado_fisico VARCHAR(20),
    IN p_motivo VARCHAR(300),
    IN p_id_custodio_ejecuta INT
)
BEGIN
    DECLARE v_rol_ejecuta VARCHAR(30);
    DECLARE v_custodio_actual INT;
    DECLARE v_id_op_anterior INT;
    DECLARE v_id_fis_anterior INT;
    DECLARE v_id_op_nuevo INT;
    DECLARE v_id_fis_nuevo INT;
    DECLARE v_total INT;
    DECLARE v_en_prestamo_activo INT DEFAULT 0;
    DECLARE v_nueva_disp INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol_ejecuta
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_ejecuta AND c.activo = 1;

    IF v_rol_ejecuta IS NULL OR v_rol_ejecuta = 'AUDITOR' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene permisos para cambiar el estado de recursos.';
    END IF;

    SELECT id_custodio, id_estado_operativo, id_estado_fisico, cantidad_total
    INTO v_custodio_actual, v_id_op_anterior, v_id_fis_anterior, v_total
    FROM recursos
    WHERE id_recurso = p_id_recurso
    FOR UPDATE;

    IF v_custodio_actual IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Recurso no encontrado.';
    END IF;

    IF v_rol_ejecuta = 'CUSTODIO' AND v_custodio_actual <> p_id_custodio_ejecuta THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el custodio responsable o Jefatura pueden cambiar el estado de este recurso.';
    END IF;

    SELECT id_estado_operativo INTO v_id_op_nuevo
    FROM estados_operativos
    WHERE codigo = TRIM(p_nuevo_estado_operativo)
    LIMIT 1;

    IF v_id_op_nuevo IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado operativo no válido.';
    END IF;

    IF NULLIF(TRIM(p_nuevo_estado_fisico), '') IS NOT NULL THEN
        SELECT id_estado_fisico INTO v_id_fis_nuevo
        FROM estados_fisicos
        WHERE codigo = TRIM(p_nuevo_estado_fisico)
        LIMIT 1;
    ELSE
        SET v_id_fis_nuevo = v_id_fis_anterior;
    END IF;

    SELECT IFNULL(SUM(dp.cantidad_prestada - dp.cantidad_devuelta), 0)
    INTO v_en_prestamo_activo
    FROM detalle_prestamo dp
    INNER JOIN prestamos p ON p.id_prestamo = dp.id_prestamo
    WHERE dp.id_recurso = p_id_recurso
      AND dp.devuelto = 0
      AND p.estado_prestamo IN ('ACTIVO', 'VENCIDO');

    IF v_en_prestamo_activo > 0 AND p_nuevo_estado_operativo IN ('DISPONIBLE', 'DADO_DE_BAJA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El recurso tiene unidades actualmente en préstamo activo. Registre primero su devolución.';
    END IF;

    SET v_nueva_disp = CASE
        WHEN p_nuevo_estado_operativo = 'DISPONIBLE' THEN GREATEST(0, v_total - v_en_prestamo_activo)
        ELSE 0
    END;

    UPDATE recursos
    SET
        id_estado_operativo = v_id_op_nuevo,
        id_estado_fisico = IFNULL(v_id_fis_nuevo, v_id_fis_anterior),
        cantidad_disponible = v_nueva_disp,
        activo = IF(p_nuevo_estado_operativo = 'DADO_DE_BAJA', 0, 1)
    WHERE id_recurso = p_id_recurso;

    INSERT INTO historial_estado_recurso (
        id_recurso, id_estado_operativo_anterior, id_estado_operativo_nuevo,
        id_estado_fisico_anterior, id_estado_fisico_nuevo, motivo, id_custodio, fecha_cambio
    ) VALUES (
        p_id_recurso,
        v_id_op_anterior,
        v_id_op_nuevo,
        v_id_fis_anterior,
        IFNULL(v_id_fis_nuevo, v_id_fis_anterior),
        IFNULL(NULLIF(TRIM(p_motivo), ''), 'Cambio de estado operativo'),
        p_id_custodio_ejecuta,
        NOW()
    );

    IF p_nuevo_estado_operativo = 'EN_REPARACION' THEN
        INSERT INTO mantenimientos_recurso (
            id_recurso, id_incidencia, id_custodio_responsable,
            tipo_mantenimiento, estado_mantenimiento, fecha_ingreso, diagnostico
        ) VALUES (
            p_id_recurso, NULL, p_id_custodio_ejecuta,
            'CORRECTIVO', 'EN_PROCESO', NOW(),
            IFNULL(NULLIF(TRIM(p_motivo), ''), 'Enviado a mantenimiento desde gestión de inventario')
        );
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_recursos_crear` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_recursos_crear`(
    IN p_numero_inventario VARCHAR(50),
    IN p_nombre VARCHAR(120),
    IN p_descripcion VARCHAR(500),
    IN p_id_categoria INT,
    IN p_id_custodio INT,
    IN p_es_kit TINYINT,
    IN p_cantidad_total INT,
    IN p_estado_fisico VARCHAR(20),
    IN p_ubicacion VARCHAR(120),
    IN p_fecha_adquisicion DATE,
    IN p_vida_util_meses INT,
    IN p_observaciones_fisicas VARCHAR(500),
    IN p_imagen_ruta VARCHAR(260),
    IN p_id_custodio_ejecuta INT,
    OUT p_id_recurso INT
)
BEGIN
    DECLARE v_rol_ejecuta VARCHAR(30);
    DECLARE v_id_area_custodio INT;
    DECLARE v_id_estado_fisico INT;
    DECLARE v_id_estado_op INT;
    DECLARE v_id_ubicacion INT DEFAULT NULL;
    DECLARE v_existe INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol_ejecuta
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_ejecuta AND c.activo = 1;

    IF v_rol_ejecuta IS NULL OR v_rol_ejecuta = 'AUDITOR' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene permisos para registrar recursos en inventario.';
    END IF;

    IF v_rol_ejecuta = 'CUSTODIO' AND p_id_custodio <> p_id_custodio_ejecuta THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Un custodio solo puede registrar recursos asignados a su propia custodia.';
    END IF;

    SELECT COUNT(*) INTO v_existe FROM recursos WHERE numero_inventario = TRIM(p_numero_inventario);
    IF v_existe > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El número de inventario institucional ya está asignado a otro bien.';
    END IF;

    IF p_cantidad_total IS NULL OR p_cantidad_total < 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad total debe ser mayor o igual a 1.';
    END IF;

    SELECT id_estado_fisico INTO v_id_estado_fisico
    FROM estados_fisicos
    WHERE codigo = IFNULL(NULLIF(TRIM(p_estado_fisico), ''), 'OPTIMO')
    LIMIT 1;

    IF v_id_estado_fisico IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado físico no válido en catálogo.';
    END IF;

    SELECT id_estado_operativo INTO v_id_estado_op
    FROM estados_operativos
    WHERE codigo = 'DISPONIBLE'
    LIMIT 1;

    SELECT id_area INTO v_id_area_custodio
    FROM custodios
    WHERE id_custodio = p_id_custodio;

    IF NULLIF(TRIM(p_ubicacion), '') IS NOT NULL THEN
        SELECT id_ubicacion INTO v_id_ubicacion
        FROM ubicaciones_fisicas
        WHERE LOWER(nombre_ubicacion) = LOWER(TRIM(p_ubicacion))
        LIMIT 1;

        IF v_id_ubicacion IS NULL THEN
            INSERT INTO ubicaciones_fisicas (id_area, codigo_ubicacion, nombre_ubicacion, tipo_espacio, activo)
            VALUES (
                v_id_area_custodio,
                CONCAT('UB-', DATE_FORMAT(NOW(), '%H%i%s'), '-', FLOOR(100 + RAND() * 899)),
                TRIM(p_ubicacion),
                'Ubicación registrada en inventario',
                1
            );
            SET v_id_ubicacion = LAST_INSERT_ID();
        END IF;
    END IF;

    INSERT INTO recursos (
        numero_inventario, nombre, descripcion, id_categoria, id_custodio, id_ubicacion,
        es_kit, cantidad_total, cantidad_disponible, id_estado_fisico, id_estado_operativo,
        fecha_adquisicion, vida_util_meses, observaciones_fisicas, activo
    ) VALUES (
        TRIM(p_numero_inventario),
        TRIM(p_nombre),
        NULLIF(TRIM(p_descripcion), ''),
        p_id_categoria,
        p_id_custodio,
        v_id_ubicacion,
        IFNULL(p_es_kit, 0),
        p_cantidad_total,
        p_cantidad_total,
        v_id_estado_fisico,
        v_id_estado_op,
        p_fecha_adquisicion,
        p_vida_util_meses,
        NULLIF(TRIM(p_observaciones_fisicas), ''),
        1
    );

    SET p_id_recurso = LAST_INSERT_ID();

    IF NULLIF(TRIM(p_imagen_ruta), '') IS NOT NULL THEN
        INSERT INTO recurso_imagenes (id_recurso, ruta_archivo, titulo, es_principal, orden_visual, id_custodio_subio)
        VALUES (p_id_recurso, TRIM(p_imagen_ruta), TRIM(p_nombre), 1, 1, p_id_custodio_ejecuta);
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_recursos_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_recursos_listar`(
    IN p_filtro VARCHAR(120),
    IN p_id_categoria INT,
    IN p_id_custodio INT,
    IN p_estado_operativo VARCHAR(30),
    IN p_solo_activos TINYINT
)
BEGIN
    DECLARE v_like VARCHAR(130);
    SET v_like = CONCAT('%', IFNULL(TRIM(p_filtro), ''), '%');

    SELECT
        v.id_recurso,
        v.numero_inventario,
        v.nombre,
        v.descripcion,
        v.id_categoria,
        v.categoria_nombre,
        v.id_custodio,
        v.custodio_nombre,
        v.custodio_area,
        v.es_kit,
        v.cantidad_total,
        v.cantidad_disponible,
        v.estado_fisico,
        v.estado_operativo,
        v.ubicacion,
        v.fecha_adquisicion,
        v.vida_util_meses,
        v.meses_uso_actual,
        v.observaciones_fisicas,
        v.imagen_ruta,
        v.activo,
        v.cantidad_componentes_kit
    FROM vw_inventario_completo v
    WHERE
        (p_solo_activos IS NULL OR p_solo_activos = 0 OR v.activo = 1)
        AND (p_id_categoria IS NULL OR p_id_categoria <= 0 OR v.id_categoria = p_id_categoria)
        AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR v.id_custodio = p_id_custodio)
        AND (p_estado_operativo IS NULL OR TRIM(p_estado_operativo) = '' OR p_estado_operativo = 'TODOS' OR v.estado_operativo = p_estado_operativo)
        AND (
            IFNULL(TRIM(p_filtro), '') = ''
            OR v.numero_inventario LIKE v_like
            OR v.nombre LIKE v_like
            OR IFNULL(v.descripcion, '') LIKE v_like
            OR IFNULL(v.ubicacion, '') LIKE v_like
            OR v.custodio_nombre LIKE v_like
        )
    ORDER BY v.categoria_nombre ASC, v.nombre ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_recurso_historial_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_recurso_historial_listar`(
    IN p_id_recurso INT
)
BEGIN
    SELECT
        h.id_historial,
        h.id_recurso,
        eo_ant.codigo AS estado_operativo_anterior,
        eo_nvo.codigo AS estado_operativo_nuevo,
        ef_ant.codigo AS estado_fisico_anterior,
        ef_nvo.codigo AS estado_fisico_nuevo,
        h.motivo,
        h.id_custodio,
        IFNULL(c.nombre_completo, 'Sistema') AS custodio_nombre,
        h.fecha_cambio
    FROM historial_estado_recurso h
    INNER JOIN estados_operativos eo_nvo ON eo_nvo.id_estado_operativo = h.id_estado_operativo_nuevo
    INNER JOIN estados_fisicos ef_nvo ON ef_nvo.id_estado_fisico = h.id_estado_fisico_nuevo
    LEFT JOIN estados_operativos eo_ant ON eo_ant.id_estado_operativo = h.id_estado_operativo_anterior
    LEFT JOIN estados_fisicos ef_ant ON ef_ant.id_estado_fisico = h.id_estado_fisico_anterior
    LEFT JOIN custodios c ON c.id_custodio = h.id_custodio
    WHERE h.id_recurso = p_id_recurso
    ORDER BY h.fecha_cambio DESC, h.id_historial DESC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_reporte_auditoria_inventario` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_reporte_auditoria_inventario`(
    IN p_id_custodio INT,
    IN p_estado_operativo VARCHAR(30)
)
BEGIN
    SELECT
        id_recurso,
        numero_inventario,
        nombre,
        categoria_nombre,
        custodio_nombre,
        custodio_area,
        cantidad_total,
        cantidad_disponible,
        estado_fisico,
        estado_operativo,
        ubicacion,
        fecha_adquisicion,
        vida_util_meses,
        meses_uso_actual,
        observaciones_fisicas
    FROM vw_inventario_completo
    WHERE
        (p_id_custodio IS NULL OR p_id_custodio <= 0 OR id_custodio = p_id_custodio)
        AND (p_estado_operativo IS NULL OR TRIM(p_estado_operativo) = '' OR p_estado_operativo = 'TODOS' OR estado_operativo = p_estado_operativo)
    ORDER BY numero_inventario ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_reporte_disponibilidad_por_custodio` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_reporte_disponibilidad_por_custodio`(
    IN p_id_categoria INT,
    IN p_id_custodio INT
)
BEGIN
    SELECT
        id_recurso,
        numero_inventario,
        nombre,
        categoria_nombre,
        custodio_nombre,
        custodio_area,
        es_kit,
        cantidad_total,
        cantidad_disponible,
        estado_fisico,
        estado_operativo,
        ubicacion,
        imagen_ruta
    FROM vw_inventario_completo
    WHERE
        activo = 1
        AND (p_id_categoria IS NULL OR p_id_categoria <= 0 OR id_categoria = p_id_categoria)
        AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR id_custodio = p_id_custodio)
    ORDER BY custodio_nombre ASC, categoria_nombre ASC, nombre ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_reporte_prestamos_activos_quien_tiene` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_reporte_prestamos_activos_quien_tiene`(
    IN p_solo_vencidos TINYINT,
    IN p_id_custodio INT
)
BEGIN
    UPDATE prestamos
    SET estado_prestamo = 'VENCIDO'
    WHERE estado_prestamo = 'ACTIVO'
      AND fecha_hora_limite < NOW();

    SELECT
        id_prestamo,
        codigo_prestamo,
        estado_prestamo,
        fecha_hora_salida,
        fecha_hora_limite,
        esta_vencido,
        minutos_retraso,
        solicitante_tipo,
        solicitante_identificador,
        solicitante_nombre,
        solicitante_carrera,
        docente_responsable_nombre,
        numero_inventario,
        recurso_nombre,
        categoria_nombre,
        custodio_recurso_nombre,
        cantidad_prestada,
        estado_fisico_entrega
    FROM vw_prestamos_activos_detalle
    WHERE
        devuelto = 0
        AND (IFNULL(p_solo_vencidos, 0) = 0 OR esta_vencido = 1)
        AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR id_custodio_recurso = p_id_custodio OR id_custodio_autoriza = p_id_custodio)
    ORDER BY esta_vencido DESC, fecha_hora_limite ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_usuarios_actualizar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_usuarios_actualizar`(
    IN p_id_usuario INT,
    IN p_tipo_usuario VARCHAR(20),
    IN p_identificador VARCHAR(30),
    IN p_nombre_completo VARCHAR(120),
    IN p_id_carrera INT,
    IN p_correo VARCHAR(120),
    IN p_telefono VARCHAR(30),
    IN p_activo TINYINT
)
BEGIN
    DECLARE v_existe INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF p_tipo_usuario <> 'ESTUDIANTE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se permiten estudiantes activos de la UNAH.';
    END IF;

    IF p_identificador IS NULL OR TRIM(p_identificador) NOT REGEXP '^(19|20)[0-9]{9}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El Número de Cuenta UNAH debe tener exactamente 11 dígitos (ej. 20232000145).';
    END IF;

    IF p_id_carrera IS NULL OR p_id_carrera <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Todo estudiante debe tener una carrera asignada.';
    END IF;

    IF NULLIF(TRIM(p_telefono), '') IS NOT NULL AND TRIM(p_telefono) NOT REGEXP '^[23789][0-9]{3}-?[0-9]{4}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El teléfono de Honduras debe tener 8 dígitos e iniciar con 2, 3, 7, 8 o 9 (ej. 9845-1122).';
    END IF;

    IF NULLIF(TRIM(p_correo), '') IS NOT NULL AND TRIM(p_correo) NOT REGEXP '^[^[:space:]@]+@[^[:space:]@]+\\.[^[:space:]@]{2,}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingrese un correo electrónico institucional válido.';
    END IF;

    SELECT COUNT(*) INTO v_existe
    FROM usuarios_solicitantes
    WHERE identificador_institucional = TRIM(p_identificador)
      AND id_usuario <> p_id_usuario;

    IF v_existe > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Otro estudiante ya utiliza ese Número de Cuenta UNAH.';
    END IF;

    UPDATE usuarios_solicitantes
    SET
        tipo_usuario = 'ESTUDIANTE',
        identificador_institucional = TRIM(p_identificador),
        nombre_completo = TRIM(p_nombre_completo),
        id_carrera = p_id_carrera,
        correo = NULLIF(TRIM(p_correo), ''),
        telefono = NULLIF(TRIM(p_telefono), ''),
        activo = IFNULL(p_activo, 1)
    WHERE id_usuario = p_id_usuario;

    IF ROW_COUNT() = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Usuario solicitante no encontrado.';
    END IF;

    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_usuarios_crear` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_usuarios_crear`(
    IN p_tipo_usuario VARCHAR(20),
    IN p_identificador VARCHAR(30),
    IN p_nombre_completo VARCHAR(120),
    IN p_id_carrera INT,
    IN p_correo VARCHAR(120),
    IN p_telefono VARCHAR(30),
    OUT p_id_usuario INT
)
BEGIN
    DECLARE v_existe INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF p_tipo_usuario <> 'ESTUDIANTE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se permiten estudiantes activos de la UNAH con Número de Cuenta.';
    END IF;

    IF p_identificador IS NULL OR TRIM(p_identificador) NOT REGEXP '^(19|20)[0-9]{9}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El Número de Cuenta UNAH debe tener exactamente 11 dígitos (ej. 20232000145).';
    END IF;

    IF p_id_carrera IS NULL OR p_id_carrera <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Todo estudiante debe tener una carrera universitaria asignada.';
    END IF;

    IF NULLIF(TRIM(p_telefono), '') IS NOT NULL AND TRIM(p_telefono) NOT REGEXP '^[23789][0-9]{3}-?[0-9]{4}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El teléfono de Honduras debe tener 8 dígitos e iniciar con 2, 3, 7, 8 o 9 (ej. 9845-1122).';
    END IF;

    IF NULLIF(TRIM(p_correo), '') IS NOT NULL AND TRIM(p_correo) NOT REGEXP '^[^[:space:]@]+@[^[:space:]@]+\\.[^[:space:]@]{2,}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingrese un correo electrónico institucional válido.';
    END IF;

    SELECT COUNT(*) INTO v_existe
    FROM usuarios_solicitantes
    WHERE identificador_institucional = TRIM(p_identificador);

    IF v_existe > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un estudiante registrado con ese Número de Cuenta UNAH.';
    END IF;

    INSERT INTO usuarios_solicitantes (
        tipo_usuario, identificador_institucional, nombre_completo, id_carrera, correo, telefono, activo
    ) VALUES (
        'ESTUDIANTE',
        TRIM(p_identificador),
        TRIM(p_nombre_completo),
        p_id_carrera,
        NULLIF(TRIM(p_correo), ''),
        NULLIF(TRIM(p_telefono), ''),
        1
    );

    SET p_id_usuario = LAST_INSERT_ID();
    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_usuarios_listar` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_usuarios_listar`(
    IN p_filtro VARCHAR(120),
    IN p_tipo_usuario VARCHAR(20),
    IN p_solo_activos TINYINT
)
BEGIN
    DECLARE v_like VARCHAR(130);
    SET v_like = CONCAT('%', IFNULL(TRIM(p_filtro), ''), '%');

    SELECT
        u.id_usuario,
        u.tipo_usuario,
        u.identificador_institucional,
        u.nombre_completo,
        u.id_carrera,
        IFNULL(c.nombre, 'N/A (Docente)') AS carrera_nombre,
        IFNULL(c.es_carrera_sistemas, 0) AS es_carrera_sistemas,
        u.correo,
        u.telefono,
        u.activo,
        (SELECT COUNT(*) FROM prestamos p WHERE p.id_solicitante = u.id_usuario AND p.estado_prestamo = 'ACTIVO') AS prestamos_activos,
        (SELECT COUNT(*) FROM prestamos p WHERE p.id_solicitante = u.id_usuario AND (p.estado_prestamo = 'VENCIDO' OR (p.estado_prestamo = 'ACTIVO' AND p.fecha_hora_limite < NOW()))) AS prestamos_vencidos,
        (
            SELECT COUNT(*)
            FROM incidencias i
            INNER JOIN tipos_incidencia ti ON ti.id_tipo_incidencia = i.id_tipo_incidencia
            WHERE i.id_responsable_usuario = u.id_usuario
              AND i.estado_incidencia <> 'RESUELTA'
              AND ti.bloquea_prestamos = 1
        ) AS incidencias_pendientes
    FROM usuarios_solicitantes u
    LEFT JOIN carreras c ON c.id_carrera = u.id_carrera
    WHERE
        (p_solo_activos IS NULL OR p_solo_activos = 0 OR u.activo = 1)
        AND (p_tipo_usuario IS NULL OR TRIM(p_tipo_usuario) = '' OR p_tipo_usuario = 'TODOS' OR u.tipo_usuario = p_tipo_usuario)
        AND (
            IFNULL(TRIM(p_filtro), '') = ''
            OR u.identificador_institucional LIKE v_like
            OR u.nombre_completo LIKE v_like
            OR IFNULL(c.nombre, '') LIKE v_like
        )
    ORDER BY u.tipo_usuario ASC, u.nombre_completo ASC;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_usuarios_verificar_elegibilidad` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_usuarios_verificar_elegibilidad`(
    IN p_id_usuario INT
)
BEGIN
    UPDATE prestamos
    SET estado_prestamo = 'VENCIDO'
    WHERE estado_prestamo = 'ACTIVO'
      AND fecha_hora_limite < NOW();

    SELECT
        u.id_usuario,
        u.tipo_usuario,
        u.identificador_institucional,
        u.nombre_completo,
        u.activo,
        IFNULL(c.nombre, 'Sin carrera asignada') AS carrera_nombre,
        IFNULL(c.es_carrera_sistemas, 0) AS es_carrera_sistemas,
        0 AS requiere_docente_responsable,
        (SELECT COUNT(*) FROM prestamos p WHERE p.id_solicitante = u.id_usuario AND p.estado_prestamo = 'ACTIVO') AS prestamos_activos,
        (SELECT COUNT(*) FROM prestamos p WHERE p.id_solicitante = u.id_usuario AND p.estado_prestamo = 'VENCIDO') AS prestamos_vencidos,
        (
            SELECT COUNT(*)
            FROM incidencias i
            INNER JOIN tipos_incidencia ti ON ti.id_tipo_incidencia = i.id_tipo_incidencia
            WHERE i.id_responsable_usuario = u.id_usuario
              AND i.estado_incidencia <> 'RESUELTA'
              AND ti.bloquea_prestamos = 1
        ) AS incidencias_abiertas
    FROM usuarios_solicitantes u
    LEFT JOIN carreras c ON c.id_carrera = u.id_carrera
    WHERE u.id_usuario = p_id_usuario;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Final view structure for view `vw_auditorias_detalle_completo`
--

/*!50001 DROP VIEW IF EXISTS `vw_auditorias_detalle_completo`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_auditorias_detalle_completo` AS select `a`.`id_auditoria` AS `id_auditoria`,`a`.`codigo_auditoria` AS `codigo_auditoria`,`a`.`fecha_auditoria` AS `fecha_auditoria`,`a`.`auditor_nombre` AS `auditor_nombre`,`a`.`origen_comision` AS `origen_comision`,`r`.`numero_inventario` AS `numero_inventario`,`r`.`nombre` AS `recurso_nombre`,`ef`.`codigo` AS `estado_fisico_verificado`,`eo`.`codigo` AS `estado_operativo_verificado`,`da`.`ubicacion_verificada` AS `ubicacion_verificada`,`da`.`con_novedad` AS `con_novedad`,`da`.`observacion_hallazgo` AS `observacion_hallazgo` from ((((`detalle_auditoria_inventario` `da` join `auditorias_inventario` `a` on((`a`.`id_auditoria` = `da`.`id_auditoria`))) join `recursos` `r` on((`r`.`id_recurso` = `da`.`id_recurso`))) join `estados_fisicos` `ef` on((`ef`.`id_estado_fisico` = `da`.`id_estado_fisico_verificado`))) join `estados_operativos` `eo` on((`eo`.`id_estado_operativo` = `da`.`id_estado_operativo_verificado`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `vw_incidencias_detalle`
--

/*!50001 DROP VIEW IF EXISTS `vw_incidencias_detalle`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_incidencias_detalle` AS select `i`.`id_incidencia` AS `id_incidencia`,`i`.`id_prestamo` AS `id_prestamo`,`p`.`codigo_prestamo` AS `codigo_prestamo`,`i`.`id_detalle_prestamo` AS `id_detalle_prestamo`,`i`.`id_recurso` AS `id_recurso`,`r`.`numero_inventario` AS `numero_inventario`,`r`.`nombre` AS `recurso_nombre`,`r`.`id_custodio` AS `id_custodio_recurso`,`i`.`id_responsable_usuario` AS `id_responsable_usuario`,`u`.`identificador_institucional` AS `responsable_identificador`,`u`.`nombre_completo` AS `responsable_nombre`,`u`.`tipo_usuario` AS `responsable_tipo`,`u`.`correo` AS `responsable_correo`,`i`.`id_custodio_registra` AS `id_custodio_registra`,`c`.`nombre_completo` AS `custodio_registra_nombre`,`ti`.`codigo` AS `tipo_incidencia`,`ti`.`nombre` AS `tipo_incidencia_nombre`,`i`.`severidad` AS `severidad`,`i`.`descripcion` AS `descripcion`,`i`.`accion_inventario` AS `accion_inventario`,`i`.`resolucion_requerida` AS `resolucion_requerida`,`i`.`monto_estimado` AS `monto_estimado`,`i`.`estado_incidencia` AS `estado_incidencia`,`i`.`fecha_reporte` AS `fecha_reporte`,`i`.`fecha_resolucion` AS `fecha_resolucion`,`i`.`observaciones_resolucion` AS `observaciones_resolucion` from (((((`incidencias` `i` join `tipos_incidencia` `ti` on((`ti`.`id_tipo_incidencia` = `i`.`id_tipo_incidencia`))) join `recursos` `r` on((`r`.`id_recurso` = `i`.`id_recurso`))) join `custodios` `c` on((`c`.`id_custodio` = `i`.`id_custodio_registra`))) left join `prestamos` `p` on((`p`.`id_prestamo` = `i`.`id_prestamo`))) left join `usuarios_solicitantes` `u` on((`u`.`id_usuario` = `i`.`id_responsable_usuario`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `vw_inventario_completo`
--

/*!50001 DROP VIEW IF EXISTS `vw_inventario_completo`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_inventario_completo` AS select `r`.`id_recurso` AS `id_recurso`,`r`.`numero_inventario` AS `numero_inventario`,`r`.`nombre` AS `nombre`,`r`.`modelo` AS `modelo`,`r`.`descripcion` AS `descripcion`,`r`.`id_categoria` AS `id_categoria`,`cat`.`nombre` AS `categoria_nombre`,`r`.`id_fabricante` AS `id_fabricante`,`fab`.`nombre` AS `fabricante_nombre`,`r`.`id_custodio` AS `id_custodio`,`cus`.`nombre_completo` AS `custodio_nombre`,`ar`.`nombre_area` AS `custodio_area`,`r`.`es_kit` AS `es_kit`,`r`.`cantidad_total` AS `cantidad_total`,`r`.`cantidad_disponible` AS `cantidad_disponible`,`ef`.`codigo` AS `estado_fisico`,`eo`.`codigo` AS `estado_operativo`,`ub`.`nombre_ubicacion` AS `ubicacion`,`r`.`fecha_adquisicion` AS `fecha_adquisicion`,`r`.`vida_util_meses` AS `vida_util_meses`,(case when (`r`.`fecha_adquisicion` is null) then NULL else timestampdiff(MONTH,`r`.`fecha_adquisicion`,curdate()) end) AS `meses_uso_actual`,`r`.`observaciones_fisicas` AS `observaciones_fisicas`,(select `ri`.`ruta_archivo` from `recurso_imagenes` `ri` where ((`ri`.`id_recurso` = `r`.`id_recurso`) and (`ri`.`es_principal` = 1)) order by `ri`.`orden_visual`,`ri`.`id_imagen` limit 1) AS `imagen_ruta`,`r`.`activo` AS `activo`,(select count(0) from `kit_componentes` `kc` where (`kc`.`id_recurso` = `r`.`id_recurso`)) AS `cantidad_componentes_kit` from (((((((`recursos` `r` join `categorias_recurso` `cat` on((`cat`.`id_categoria` = `r`.`id_categoria`))) join `custodios` `cus` on((`cus`.`id_custodio` = `r`.`id_custodio`))) join `areas_laboratorio` `ar` on((`ar`.`id_area` = `cus`.`id_area`))) join `estados_fisicos` `ef` on((`ef`.`id_estado_fisico` = `r`.`id_estado_fisico`))) join `estados_operativos` `eo` on((`eo`.`id_estado_operativo` = `r`.`id_estado_operativo`))) left join `fabricantes` `fab` on((`fab`.`id_fabricante` = `r`.`id_fabricante`))) left join `ubicaciones_fisicas` `ub` on((`ub`.`id_ubicacion` = `r`.`id_ubicacion`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `vw_mantenimientos_detalle`
--

/*!50001 DROP VIEW IF EXISTS `vw_mantenimientos_detalle`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_mantenimientos_detalle` AS select `m`.`id_mantenimiento` AS `id_mantenimiento`,`m`.`id_recurso` AS `id_recurso`,`r`.`numero_inventario` AS `numero_inventario`,`r`.`nombre` AS `recurso_nombre`,`m`.`id_incidencia` AS `id_incidencia`,`c`.`nombre_completo` AS `custodio_responsable`,`m`.`tipo_mantenimiento` AS `tipo_mantenimiento`,`m`.`estado_mantenimiento` AS `estado_mantenimiento`,`m`.`fecha_ingreso` AS `fecha_ingreso`,`m`.`fecha_egreso` AS `fecha_egreso`,`m`.`diagnostico` AS `diagnostico`,`m`.`trabajo_realizado` AS `trabajo_realizado`,`m`.`costo_reparacion` AS `costo_reparacion` from ((`mantenimientos_recurso` `m` join `recursos` `r` on((`r`.`id_recurso` = `m`.`id_recurso`))) join `custodios` `c` on((`c`.`id_custodio` = `m`.`id_custodio_responsable`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `vw_prestamos_activos_detalle`
--

/*!50001 DROP VIEW IF EXISTS `vw_prestamos_activos_detalle`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_prestamos_activos_detalle` AS select `p`.`id_prestamo` AS `id_prestamo`,`p`.`codigo_prestamo` AS `codigo_prestamo`,`p`.`estado_prestamo` AS `estado_prestamo`,`p`.`fecha_hora_salida` AS `fecha_hora_salida`,`p`.`fecha_hora_limite` AS `fecha_hora_limite`,(case when ((`p`.`estado_prestamo` in ('ACTIVO','VENCIDO')) and (now() > `p`.`fecha_hora_limite`)) then 1 else 0 end) AS `esta_vencido`,timestampdiff(MINUTE,`p`.`fecha_hora_limite`,now()) AS `minutos_retraso`,`sol`.`id_usuario` AS `id_solicitante`,`sol`.`tipo_usuario` AS `solicitante_tipo`,`sol`.`identificador_institucional` AS `solicitante_identificador`,`sol`.`nombre_completo` AS `solicitante_nombre`,ifnull(`car`.`nombre`,'Docente / Planta') AS `solicitante_carrera`,`doc`.`id_usuario` AS `id_docente_responsable`,`doc`.`nombre_completo` AS `docente_responsable_nombre`,`doc`.`identificador_institucional` AS `docente_responsable_codigo`,`cus`.`id_custodio` AS `id_custodio_autoriza`,`cus`.`nombre_completo` AS `custodio_autoriza_nombre`,`dp`.`id_detalle` AS `id_detalle`,`dp`.`id_recurso` AS `id_recurso`,`r`.`numero_inventario` AS `numero_inventario`,`r`.`nombre` AS `recurso_nombre`,`cat`.`nombre` AS `categoria_nombre`,`r`.`id_custodio` AS `id_custodio_recurso`,`cus_rec`.`nombre_completo` AS `custodio_recurso_nombre`,`dp`.`cantidad_prestada` AS `cantidad_prestada`,`dp`.`cantidad_devuelta` AS `cantidad_devuelta`,`ef_ent`.`codigo` AS `estado_fisico_entrega`,`dp`.`observaciones_entrega` AS `observaciones_entrega`,`dp`.`devuelto` AS `devuelto` from (((((((((`prestamos` `p` join `detalle_prestamo` `dp` on((`dp`.`id_prestamo` = `p`.`id_prestamo`))) join `estados_fisicos` `ef_ent` on((`ef_ent`.`id_estado_fisico` = `dp`.`id_estado_fisico_entrega`))) join `recursos` `r` on((`r`.`id_recurso` = `dp`.`id_recurso`))) join `categorias_recurso` `cat` on((`cat`.`id_categoria` = `r`.`id_categoria`))) join `custodios` `cus_rec` on((`cus_rec`.`id_custodio` = `r`.`id_custodio`))) join `usuarios_solicitantes` `sol` on((`sol`.`id_usuario` = `p`.`id_solicitante`))) left join `carreras` `car` on((`car`.`id_carrera` = `sol`.`id_carrera`))) left join `usuarios_solicitantes` `doc` on((`doc`.`id_usuario` = `p`.`id_docente_responsable`))) join `custodios` `cus` on((`cus`.`id_custodio` = `p`.`id_custodio_autoriza`))) where (`p`.`estado_prestamo` in ('ACTIVO','VENCIDO')) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-05 17:09:34
