package Ejemplo_4_tema_3_acceso_datos;

public class Alumno {
   private String dni, nombre, apellidos, numero_matricula;
   
   public Alumno(String dni, String nombre, String apellidos, String numero_matricula) {
	super();
	this.dni = dni;
	this.nombre = nombre;
	this.apellidos = apellidos;
	this.numero_matricula = numero_matricula;
   }

   public String getDni() {
	return dni;
   }

   public void setDni(String dni) {
	this.dni = dni;
   }

   public String getNombre() {
	return nombre;
   }

   public void setNombre(String nombre) {
	this.nombre = nombre;
   }

   public String getApellidos() {
	return apellidos;
   }

   public void setApellidos(String apellidos) {
	this.apellidos = apellidos;
   }

   public String getNumero_matricula() {
	return numero_matricula;
   }

   public void setNumero_matricula(String numero_matricula) {
	this.numero_matricula = numero_matricula;
   }
   
}
