La APP:

VitaRecord es una aplicación Android orientada a brindar una solucion la gestión de la salud y la administración de información asociada. 
El proyecto fue desarrollado como una solución full-stack, integrando una aplicación móvil con un backend propio expuesto mediante una API REST y una BBDD en Mongodb.

El objetivo principal del proyecto es aplicar y consolidar conocimientos de desarrollo móvil y backend, trabajando con una arquitectura cliente-servidor real, manejo de datos y buenas prácticas de configuración y seguridad.

La aplicación Android se comunica con el backend mediante solicitudes HTTP. El backend procesa las peticiones y gestiona los datos en MongoDB Atlas.

Tecnologías utilizadas

Frontend: 

	Kotlin

	XML para layouts

	Android Studio

	Retrofit 

Backend:

	Node.js

	Express

	MongoDB Atlas

	Mongoose

Configuración de la aplicación Android

	Abrir Android Studio

	Seleccionar la opción “Open”

	Abrir la carpeta raíz del proyecto VitaRecord

	Esperar a que finalice la sincronización de Gradle

	Ejecutar la aplicación en un emulador o dispositivo físico


Configuración del backend

	Clonar el repositorio: git clone https://github.com/Camilo-Barila/VitaRecord.git luego: cd VitaRecord/api-vitarecord

	Instalar dependencias: npm install

	Configurar variables de entorno: Crear un archivo .env tomando como base el archivo .env.example.

		Ejemplo de configuración:

		PORT=3000
		MONGODB_URI=mongodb+srv://camilobarila:camilo1@cluster0.dn5cn9j.mongodb.net/VitaRecord?retryWrites=true&w=majority&appName=Cluster0

	Ejecutar el servidor: npm run dev

	El backend quedará disponible en el puerto configurado.

	IMPORTANTE:
	Para conectarse a la BBDD: 
	- Node.js 18+
	- Acceso a un cluster activo de MongoDB Atlas
	- Variables de entorno configuradas mediante archivo .env


El proyecto se encuentra funcional en entorno de desarrollo. Fue concebido como una base sobre la cual se pueden incorporar mejoras futuras, como autenticación de usuarios, control de roles, validaciones adicionales y manejo avanzado de errores.

Camilo Barilà