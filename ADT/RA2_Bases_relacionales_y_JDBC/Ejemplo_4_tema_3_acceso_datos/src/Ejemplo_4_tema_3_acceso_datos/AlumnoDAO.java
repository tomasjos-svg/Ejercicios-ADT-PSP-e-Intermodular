package Ejemplo_4_tema_3_acceso_datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class AlumnoDAO {
	public Conector conector;
	public static Connection conexion;
    public AlumnoDAO() {
    	conector=new Conector();    	
    }
    public void iniciar_conexion() {
    	conexion=conector.conexion_BD();  
    }
    public void terminar_conexion() {
    	try {
			conexion.close();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
    public void insertar_registro(String dni, String nombre, String apellidos, String numero_matricula) {
     
     String dml = "INSERT INTO ALUMNOS "
             + "(dni, nombre, apellidos, numero_matricula) "
             + "VALUES ('" + dni + "', '" + nombre + "', '"
             + apellidos + "', '" + numero_matricula + "')";
     try {
    	
    	Statement sentencia;
        sentencia = conexion.createStatement();
        int registros = sentencia.executeUpdate(dml);
        System.out.println("Reg. Afectados: " + registros);
        sentencia.close();
        
	 } catch (SQLException e) {
		// TODO Auto-generated catch block
	   e.printStackTrace();
	 }
  }
  public ArrayList<Alumno> cargar_registros(ArrayList<Alumno>alumnos) {
    Statement s;
    ResultSet rs=null;
	try {
		s = conexion.createStatement();
		rs = s.executeQuery("SELECT * FROM ALUMNOS");
		while (rs.next())  {
		  System.out.println("nombre: " +rs.getString (2) + "apellido: " + rs.getString (3)+ "departamento: " + rs.getString(4) +"DNI:" + rs.getString(1));
		  alumnos.add(new Alumno(rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4)));
		}             
		s.close();
		System.out.println("Fin de carga de registros");
	} catch (SQLException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}   
	return alumnos;    	
  }
  
  public void actualizar_registro(String nombre, String dni) {
	  try {
		 
          String dml = "UPDATE ALUMNOS SET NOMBRE = ? WHERE DNI = ?";
          PreparedStatement sentenciaPreparada = conexion.prepareStatement(dml);
          sentenciaPreparada.setString(2, nombre);
          sentenciaPreparada.setString(1, dni);
          System.out.println("Sentencia final: " + sentenciaPreparada.toString());
          int registrosAfectados = sentenciaPreparada.executeUpdate();
          System.out.println("Registros Afectados: " + registrosAfectados);
          sentenciaPreparada.close();    
       } catch (SQLException ex) {
          System.out.println("Error SQL: " + ex.getMessage());
      }
  }
  public void borrar_registro(String dni) {
	  try {
		  String sql = "DELETE FROM ALUMNOS WHERE DNI = ?";
          PreparedStatement s = conexion.prepareStatement(sql);
          s.setString(1, dni);
          int resultado = s.executeUpdate();
          if (resultado == 1) {
            //  conexion.commit();
              System.out.println("ALumno eliminado correctamente");
          } else {
           //   conexion.rollback();
              System.out.println("No se encontro ningun Alumno con ese DNI");
          }
          s.close();
      } catch (SQLException ex) {
          System.out.println("Error SQL: " + ex.getMessage());
      }
  }
  public static void borrar_todo() {
	  try {
		  String sql = "DELETE FROM ALUMNOS";
          PreparedStatement s = conexion.prepareStatement(sql);
          int resultado = s.executeUpdate();
          if (resultado == 1) {
             // conexion.commit();
              System.out.println("ALumnos eliminado correctamente");
          } else {
            //  conexion.rollback();
              System.out.println("No se encontraron alumnos");
          }
          s.close();
      } catch (SQLException ex) {
          System.out.println("Error SQL: " + ex.getMessage());
      }
  }
  public void guardar_registros(String dni, String nombre, String apellidos, String numero_matricula) {
	  String dml = "INSERT INTO ALUMNOS "
	             + "(dni, nombre, apellidos, numero_matricula) "
	             + "VALUES ('" + dni + "', '" + nombre + "', '"
	             + apellidos + "', '" + numero_matricula + "')";
	     try {
	    	Statement sentencia;
	        sentencia = conexion.createStatement();
	        int registros = sentencia.executeUpdate(dml);
	        System.out.println("Reg. Afectados: " + registros);
	        sentencia.close();
	    } catch (SQLException e) {
			// TODO Auto-generated catch block
		   e.printStackTrace();
		 }
  }
}
