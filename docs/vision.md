# Visión del proyecto

---

## Problematica

Actualmente las empresas se encuentran con que un sistema de gestión digital para su negocio ya nos es un lujo, sino una necesidad. Sin embargo, al intentar implementar uno, suelen encontrarse con 3 obstáculos principales:

- Barrera economica: Los sistemas de gestión reconocidos pueden representar un costo elevado, especialmente para pequeñas y medianas empresas. Muchas soluciones funcionan mediante licencias o suscripciones mensuales que pueden aumentar considerablemente según las funcionalidades, usuarios o servicios requeridos.

- Funcionalidad fragmentada: Muchas aplicaciones de gestión empresarial se centran en aspectos específicos del negocio, obligando a las empresas a utilizar diferentes plataformas para cubrir sus necesidades y dificultando la centralización de la información.

- Curva de aprendizaje compleja: Algunos sistemas de gestión poseen interfaces confusas o poco intuitivas, lo que puede requerir capacitaciones técnicas y dificultar su adopción por parte de los empleados, provocando que en algunos casos se vuelva al uso de herramientas tradicionales como las hojas de cálculo.

---

## Objetivo

Para solucionar esta problematica, se propone un sistema de gestión personalizado que se adapte a las necesidades de Valora Group, sea economica de mantener e intuitivo al momento de utilizarse, permitiendo a la empresa avanzar en su proceso de transformación y ampliación tecnologica.

---

## Usuarios

Todos los usuarios serán administrados mediante roles y permisos.

En el sistema, un Usuario representará una cuenta de acceso, un Empleado representará a una persona que trabaja para Valora Group y un Cliente representará a la persona o entidad para la cual se desarrollan uno o varios proyectos.

Cada Empleado tendrá una cuenta de Usuario. Cada Cliente podrá tener como máximo una cuenta de Usuario para acceder al sistema, aunque podrá existir sin una cuenta asociada.

Por razones de mantenimiento, gestión y optimización de los recursos del sistema, los clientes tendrán credenciales de acceso temporales, cuya vigencia será de hasta 10 días después de finalizado su último proyecto, salvo que se determine lo contrario. Si un cliente tiene varios proyectos, este plazo comenzará cuando no tenga otro proyecto activo.

### Jefes y directivos

El personal encargado de la empresa tendrá acceso a las funciones administrativas de la aplicación, incluyendo la gestión de empleados, usuarios, permisos y demás funcionalidades correspondientes a su rol.

### Empleados

Los empleados tendrán acceso únicamente a la información y funcionalidades que les sean asignadas por los jefes y directivos mediante sus respectivos roles y permisos.

### Clientes

Los clientes tendrán acceso únicamente a la información correspondiente al desarrollo de sus proyectos.

No tendrán acceso a toda la información interna del proyecto, ya que esta puede contener información técnica, administrativa o sensible. Podrán consultar una vista limitada con el nombre, la descripción general, el estado, el porcentaje de avance y las fechas generales del proyecto.
