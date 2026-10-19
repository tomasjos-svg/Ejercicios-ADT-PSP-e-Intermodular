package Ejemplo_4_tema_3_acceso_datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Scanner;

public class Ejemplo {
	static ArrayList<Alumno> alumnos;
	static Scanner sc;
	
public static void main(String[] args) {
	alumnos=new ArrayList<Alumno>();	
	sc=new Scanner(System.in);
    /* Class.forName("oracle.jdbc.driver.OracleDriver");
	 Connection conexion = DriverManager.getConnection( "jdbc:oracle:thin:@//localhost:1522/XEPDB1",
			 "alumno", System.getenv().getOrDefault("DB_PASSWORD", "password"));        */
	/* Conector conector= new Conector();
	 
	 Connection conexion=conector.conexion_BD();
	 Statement sentencia = conexion.createStatement();
	 String dml = "insert into ALUMNOS (dni, nombre, apellidos, numero_matricula)"
	 		+ " values ('1211','JUAN_M',  'GOMEZ',1287)";
	 int registros = sentencia.executeUpdate(dml);*/
	 AlumnoDAO alumnoDAO=new AlumnoDAO();
	 alumnoDAO.iniciar_conexion();
	/* Scanner sc=new Scanner(System.in);
	 System.out.println("Insertar nombre de usuario");
	 String nombre= sc.nextLine();
	 System.out.println("Insertar apellidos de usuario");
	 String apellidos= sc.nextLine();
	 System.out.println("Insertar dni de usuario");
	 String dni= sc.nextLine();
	 System.out.println("Insertar numero de matricula de usuario");
	 String numero_matricula= sc.nextLine();
	 alumnoDAO.insertar_registro(dni, nombre, apellidos, numero_matricula);*/
	// System.out.println("Reg. Afectados: " + registros);
      //  Statement s = conexion.createStatement();
	// ResultSet rs = s.executeQuery("select * from profesor");
	 //ResultSet rs=alumnoDAO.cargar_registros();
	 cargar_registros(alumnoDAO);
	 insertar_registro(alumnoDAO);
	 actualizar_registro(alumnoDAO);
	 borrar_registro(alumnoDAO);
	 guardar_registros(alumnoDAO);
	 alumnoDAO.terminar_conexion();
	 /*
	 while (rs.next()){
		System.out.println("nombre: " +rs.getString (2) +  "apellido: " + rs.getString (3)+ "departamento: " + rs.getString(4) + "DNI:" + rs.getString(1));
		alumnos.add(new Alumno(rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4)));
	 } 
	 */
  }
  public static void insertar_registro(AlumnoDAO alumnoDAO) {
	  System.out.println("Inserción de alumno");
	  System.out.println("Insertar nombre de usuario");
	  String nombre= sc.nextLine();
	  System.out.println("Insertar apellidos de usuario");
	  String apellidos= sc.nextLine();
	  System.out.println("Insertar dni de usuario");
	  String dni= sc.nextLine();
	  System.out.println("Insertar numero de matricula de usuario");
	  String numero_matricula= sc.nextLine();
	  alumnoDAO.insertar_registro(dni, nombre, apellidos, numero_matricula);
  }
  
  public static void cargar_registros(AlumnoDAO alumnoDAO) {
      alumnos=alumnoDAO.cargar_registros(alumnos);
      for (Alumno alumno:alumnos) {
    	  alumno.toString();
      }
  }
  
  public static void actualizar_registro(AlumnoDAO alumnoDAO) {
	  System.out.println("Insertar nombre de usuario");
	  String nombre= sc.nextLine();
	  System.out.println("Insertar dni de usuario");
	  String dni= sc.nextLine();
	  alumnoDAO.actualizar_registro(dni, nombre);
  }
  
  public static void borrar_registro(AlumnoDAO alumnoDAO){
	  System.out.println("Insertar dni de usuario");
	  String dni= sc.nextLine();
	  alumnoDAO.borrar_registro(dni);  
  }
  
  public static void guardar_registros(AlumnoDAO alumnoDAO) {
	  alumnoDAO.borrar_todo();
	  for (Alumno alumno: alumnos) {
		  alumnoDAO.guardar_registros(alumno.getDni(),alumno.getNombre(), alumno.getApellidos(), alumno.getNumero_matricula());
	  }
  }
  
}
