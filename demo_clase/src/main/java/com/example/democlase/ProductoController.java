package com.example.democlase;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/productos")
public class ProductoController {
	private List<Producto> productos=new ArrayList<>();
	private AtomicLong contadorIds =new AtomicLong(0);
	@Autowired
	private ProductoRepository productoRepo;
	@Autowired
    private CargaProductosService carga;
	@Autowired
	private OpenAIService openai;
	@Autowired
	private ProcesamientoRestService procesamientoRest;

	public ProductoController() {
		/*
		productos.add(new Producto(contadorIds.incrementAndGet(),"Surface Book",2500.0));
		productos.add(new Producto(contadorIds.incrementAndGet(), "Oppo A20", 240.0));
		productos.add(new Producto(contadorIds.incrementAndGet(),"Televisión LG50",450.0));
		*/		
	}
	// Campo nuevo:
	
	@GetMapping("/procesando")
	public Map<String, Boolean> procesando() {
	    return Map.of("procesando",
	        procesamientoRest.estaProcesando());
	}

	@PostMapping("/{id}/analisis-real")
	public ResponseEntity<?> analisisReal(@PathVariable Long id) throws Exception {
	    Producto p = productoRepo.findById(id).orElse(null);
	    if (p == null) return ResponseEntity.notFound().build();
	    String prompt = "Redacta en 2 frases una descripcion comercial sin inventar prestaciones para el producto "
	          + p.getNombre() + " cuyo precio es " + p.getPrecio();
	    return ResponseEntity.ok(Map.of("id", id, "respuesta", openai.analizar(prompt)));
	}
	
	@PostMapping("/analisis-todos")
	public ResponseEntity<?> analizarTodos() throws Exception {
	    List<Producto> productos = productoRepo.findAll();
	    List<Map<String, Object>> resultados = new ArrayList<>();
	    for (Producto p : productos) {
	        String prompt =
	            "Redacta en dos frases una descripcion comercial "
	            + "sin inventar prestaciones para el producto "
	            + p.getNombre()
	            + " cuyo precio es " + p.getPrecio()
	            + " euros.";
	        String respuesta = openai.analizar(prompt);
	        Map<String, Object> resultado = Map.of(
	            "id", p.getId(),
	            "nombre", p.getNombre(),
	            "precio", p.getPrecio(),
	            "respuesta", respuesta
	        );
	        resultados.add(resultado);
	    }
	    return ResponseEntity.ok(resultados);
	}

	@PostMapping("/procesar")
	public ResponseEntity<String> procesar() {
	    if (!procesamientoRest.iniciarProcesamiento())
	        return ResponseEntity.status(409)
	            .body("Ya existe un lote en ejecucion");
	    return ResponseEntity.accepted()
	        .body("Procesamiento iniciado");
	}

	@PostMapping("/analizar-prueba")
	public ResponseEntity<?> analizarPrueba(
	        @RequestBody java.util.Map<String, Long> entrada) {
	    Long id = entrada.get("id");
	    if (id == null) return ResponseEntity.badRequest().body("Falta id");
	    return productoRepo.findById(id)
	        .<ResponseEntity<?>>map(p -> ResponseEntity.ok(
	            java.util.Map.of("resultado", java.util.Map.of(
	                "id", p.getId(),
	                "contenido", java.util.List.of(java.util.Map.of(
	                    "tipo", "texto",
	                    "valor", "Producto " + p.getNombre() + " analizado"))))))
	        .orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping("/error-prueba/{codigo}")
	public ResponseEntity<String> errorPrueba(@PathVariable int codigo) {
	    if (codigo == 429) return ResponseEntity.status(429).body("Limite temporal simulado");
	    if (codigo == 401) return ResponseEntity.status(401).body("No autorizado - simulacion");
	    if (codigo == 500) return ResponseEntity.status(500).body("Error remoto simulado");
	    return ResponseEntity.badRequest().body("Codigo no previsto");
	}


	@PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ResultadoImportacion> importarCsv(
	        @RequestParam("fichero") MultipartFile fichero) {
	    return ResponseEntity.ok(carga.importar(fichero));
	}

	@GetMapping
	public List<Producto> listarProductos(){
		String hilo = Thread.currentThread().getName();
	    long inicio = System.currentTimeMillis();

	    List<Producto> datos = productoRepo.findAll();

	    long duracion = System.currentTimeMillis() - inicio;
	    System.out.println("Hilo: " + hilo + " - " + duracion + " ms");
	    for (Producto p : datos) {
	        System.out.println("Producto " + p.getId() + " - Estado: " + p.getEstado() );
	    }
	    return datos;
		//return productoRepo.findAll();
		//return productos;
	}
	@GetMapping("/{id}")
	public ResponseEntity<Producto> obtenerProducto(@PathVariable long id){
	/*
		for(Producto p: productos) {
			if(p.getId()==id) {
				return ResponseEntity.ok(p);
			}
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
		*/
		return productoRepo.findById(id).map(prod->ResponseEntity.ok(prod))
				.orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
			
	}
	@PostMapping
	public ResponseEntity<Producto> crearProducto(@RequestBody Producto nuevoProducto){
	/*
		nuevoProducto.setId(contadorIds.incrementAndGet());
		productos.add(nuevoProducto);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProducto);
		*/
		Producto prodGuardado =productoRepo.save(nuevoProducto);
		return ResponseEntity.status(HttpStatus.CREATED).body(prodGuardado);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<Producto> actualizarProducto(@PathVariable long id, @RequestBody Producto productoactualizado){
		/*for (Producto p: productos) {
			if(p.getId()==id) {
				p.setNombre(productoactualizado.getNombre());
				p.setPrecio(productoactualizado.getPrecio());
				return ResponseEntity.ok(p);
			}
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
		*/
		return productoRepo.findById(id).map(prod->{
			prod.setNombre(productoactualizado.getNombre());
			prod.setPrecio(productoactualizado.getPrecio()); 
			productoRepo.save(prod);
			return ResponseEntity.ok(prod);
		}).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());				
	}
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminarProducto(@PathVariable long id){
		/*Iterator<Producto> it=productos.iterator();
		while(it.hasNext()) {
			if(it.next().getId()==id) {
				it.remove();
				return ResponseEntity.noContent().build();
			}
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);*/
		if(productoRepo.existsById(id)) {
			productoRepo.deleteById(id);
			return ResponseEntity.noContent().build();
		} else {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
	}
	@Autowired
	private javax.sql.DataSource dataSource;

	@GetMapping("/diagnostico-bd")
	public Map<String, Object> diagnosticoBD() throws Exception {

	    try (java.sql.Connection conexion =
	            dataSource.getConnection()) {

	        Map<String, Object> resultado =
	            new java.util.HashMap<>();

	        resultado.put("url",
	            conexion.getMetaData().getURL());

	        resultado.put("usuario",
	            conexion.getMetaData().getUserName());

	        resultado.put("productos",
	            productoRepo.count());

	        return resultado;
	    }
	}
}
