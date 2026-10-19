package Ejemplo_4_tema_3_acceso_datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conector {
	Connection conexion;
   public Conector() {
	   try {
		Class.forName("oracle.jdbc.driver.OracleDriver");
	   } catch (ClassNotFoundException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	   }             
   }
   public Connection conexion_BD() {	   
      try {
		conexion = DriverManager.getConnection( "jdbc:oracle:thin:@//localhost:1522/XEPDB1","alumno", System.getenv().getOrDefault("DB_PASSWORD", "password"));
	  } catch (SQLException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	  }    
	return conexion;	   
   }
}
